package com.cdtm.erp.dao;

import com.cdtm.erp.model.Producto;
import com.cdtm.erp.model.Venta;
import com.cdtm.erp.model.VentaDetalle;
import com.cdtm.erp.config.ConexionDB;
import com.cdtm.erp.config.TransaccionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** DAO JDBC transaccional para las ventas POS, sus comprobantes de pago y control de stock. */
public class VentaDAO {

    private static final String SELECT_VENTA = "SELECT id, serie_comprobante, numero_comprobante, fecha_hora, "
            + "sede_id, cajero, cliente_nombre, cliente_doc, medio_pago, subtotal, descuento, total, "
            + "monto_recibido, vuelto, estado FROM venta ";

    private static final String SELECT_DETALLE = "SELECT id, venta_id, producto_id, producto_nombre, cantidad, "
            + "precio_unitario, costo_unitario, subtotal FROM venta_detalle ";

    /** Sin fracciones de segundo: la columna de PostgreSQL es TIMESTAMP(0) y redondearía. */
    private static final DateTimeFormatter FMT_FECHA_HORA =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    public List<Venta> listarTodos() throws SQLException {
        Consulta<List<Venta>> ventas = consultaTodos();
        Consulta<Map<Integer, List<VentaDetalle>>> detalles = consultaDetalles();
        Consulta.leerJuntas(ventas, detalles);
        return unir(ventas.valor(), detalles.valor());
    }

    Consulta<List<Venta>> consultaTodos() {
        return Consulta.lista(SELECT_VENTA + "ORDER BY id DESC", VentaDAO::mapearVenta);
    }

    Consulta<Map<Integer, List<VentaDetalle>>> consultaDetalles() {
        return Consulta.agrupada(SELECT_DETALLE + "ORDER BY id ASC",
                rs -> rs.getInt("venta_id"), VentaDAO::mapearDetalle);
    }

    static List<Venta> unir(List<Venta> ventas, Map<Integer, List<VentaDetalle>> detalles) {
        for (Venta v : ventas) {
            v.setDetalles(detalles.getOrDefault(v.getId(), new ArrayList<>()));
        }
        return ventas;
    }

    public Venta buscarPorId(int id) throws SQLException {
        String sql = SELECT_VENTA + "WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Venta v = mapearVenta(rs);
                v.setDetalles(listarDetalles(conn, v.getId()));
                return v;
            }
        }
    }

    public Venta buscarPorComprobante(String serie, String numero) throws SQLException {
        String sql = SELECT_VENTA + "WHERE serie_comprobante = ? AND numero_comprobante = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, serie);
            ps.setString(2, numero);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Venta v = mapearVenta(rs);
                v.setDetalles(listarDetalles(conn, v.getId()));
                return v;
            }
        }
    }

    public List<Venta> listarPorFecha(LocalDate fecha) throws SQLException {
        String sql = SELECT_VENTA + "WHERE fecha_hora >= ? AND fecha_hora < ? ORDER BY id DESC";
        List<Venta> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fecha.toString());
            ps.setString(2, fecha.plusDays(1).toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Venta v = mapearVenta(rs);
                    v.setDetalles(listarDetalles(conn, v.getId()));
                    lista.add(v);
                }
            }
        }
        return lista;
    }

    public List<Venta> listarPorSedeYMes(String sedeId, YearMonth mes) throws SQLException {
        String sql = SELECT_VENTA + "WHERE sede_id = ? AND fecha_hora >= ? AND fecha_hora < ? "
                + "AND estado = ? ORDER BY id ASC";
        List<Venta> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sedeId);
            ps.setString(2, mes.atDay(1).toString());
            ps.setString(3, mes.plusMonths(1).atDay(1).toString());
            ps.setString(4, Venta.ESTADO_REGISTRADA);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Venta v = mapearVenta(rs);
                    v.setDetalles(listarDetalles(conn, v.getId()));
                    lista.add(v);
                }
            }
        }
        return lista;
    }

    /** Suma total de ventas registradas (no anuladas) del día; si sedeId es vacío suma todas las sedes. */
    public double totalVentasDelDia(LocalDate fecha, String sedeId) throws SQLException {
        boolean filtrarSede = sedeId != null && !sedeId.isEmpty();
        String sql = "SELECT COALESCE(SUM(total), 0.0) FROM venta "
                + "WHERE fecha_hora >= ? AND fecha_hora < ? AND estado = ?"
                + (filtrarSede ? " AND sede_id = ?" : "");
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fecha.toString());
            ps.setString(2, fecha.plusDays(1).toString());
            ps.setString(3, Venta.ESTADO_REGISTRADA);
            if (filtrarSede) {
                ps.setString(4, sedeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0.0;
            }
        }
    }

    /**
     * Inserta cabecera, asigna correlativo de comprobante si falta, descuenta stock y guarda detalles.
     *
     * @throws StockInsuficienteException si algún producto ya no alcanza; no se guarda nada.
     */
    public int insertar(Venta v) throws SQLException {
        return TransaccionBD.ejecutar(conn -> insertar(conn, v));
    }

    /** Igual que {@link #insertar(Venta)}, dentro de una transacción abierta por quien llama. */
    public int insertar(Connection conn, Venta v) throws SQLException {
        String insVenta = "INSERT INTO venta (serie_comprobante, numero_comprobante, fecha_hora, sede_id, "
                + "cajero, cliente_nombre, cliente_doc, medio_pago, subtotal, descuento, total, "
                + "monto_recibido, vuelto, estado) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String insDet = "INSERT INTO venta_detalle (venta_id, producto_id, producto_nombre, cantidad, "
                + "precio_unitario, costo_unitario, subtotal) VALUES (?, ?, ?, ?, ?, ?, ?)";

        if (v.getNumeroComprobante().isEmpty()) {
            v.setNumeroComprobante(Correlativos.siguiente(conn, v.getSerieComprobante()));
        }
        descontarStock(conn, v.getDetalles());
        int ventaId = -1;
        try (PreparedStatement ps = conn.prepareStatement(insVenta, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, v.getSerieComprobante());
            ps.setString(2, v.getNumeroComprobante());
            ps.setString(3, (v.getFechaHora() == null ? LocalDateTime.now() : v.getFechaHora())
                    .format(FMT_FECHA_HORA));
            ps.setString(4, v.getSedeId());
            ps.setString(5, nz(v.getCajero()));
            ps.setString(6, v.getClienteNombre());
            ps.setString(7, v.getClienteDoc());
            ps.setString(8, v.getMedioPago());
            ps.setDouble(9, v.getSubtotal());
            ps.setDouble(10, v.getDescuento());
            ps.setDouble(11, v.getTotal());
            ps.setDouble(12, v.getMontoRecibido());
            ps.setDouble(13, v.getVuelto());
            ps.setString(14, v.getEstado());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    ventaId = keys.getInt(1);
                    v.setId(ventaId);
                }
            }
        }
        if (ventaId > 0 && v.getDetalles() != null) {
            try (PreparedStatement psDet = conn.prepareStatement(insDet, Statement.RETURN_GENERATED_KEYS)) {
                for (VentaDetalle d : v.getDetalles()) {
                    d.setVentaId(ventaId);
                    psDet.setInt(1, ventaId);
                    if (d.getProductoId() == null) {
                        psDet.setNull(2, Types.INTEGER);
                    } else {
                        psDet.setInt(2, d.getProductoId());
                    }
                    psDet.setString(3, nz(d.getProductoNombre()));
                    psDet.setInt(4, Math.max(1, d.getCantidad()));
                    psDet.setDouble(5, d.getPrecioUnitario());
                    psDet.setDouble(6, d.getCostoUnitario());
                    psDet.setDouble(7, d.getSubtotal());
                    psDet.executeUpdate();
                    try (ResultSet keys = psDet.getGeneratedKeys()) {
                        if (keys.next()) {
                            d.setId(keys.getInt(1));
                        }
                    }
                }
            }
        }
        return ventaId;
    }

    /**
     * Descuenta el stock del carrito en orden de {@code producto_id}: así dos cajas que venden los mismos
     * productos bloquean las filas en el mismo orden y no se produce un interbloqueo.
     */
    private static void descontarStock(Connection conn, List<VentaDetalle> detalles) throws SQLException {
        if (detalles == null) {
            return;
        }
        Map<Integer, Integer> cantidades = new TreeMap<>();
        Map<Integer, String> nombres = new HashMap<>();
        for (VentaDetalle d : detalles) {
            if (d.getProductoId() != null) {
                cantidades.merge(d.getProductoId(), Math.max(1, d.getCantidad()), Integer::sum);
                nombres.put(d.getProductoId(), nz(d.getProductoNombre()));
            }
        }
        ProductoDAO productos = new ProductoDAO();
        for (Map.Entry<Integer, Integer> e : cantidades.entrySet()) {
            productos.descontarStock(conn, e.getKey(), e.getValue(), nombres.get(e.getKey()));
        }
    }

    /** Anula una venta registrada y devuelve el stock de sus productos físicos. */
    public boolean anular(int ventaId) throws SQLException {
        String updEstado = "UPDATE venta SET estado = ? WHERE id = ? AND estado = ?";
        String repStock = "UPDATE producto SET stock = stock + ? WHERE id = ? AND categoria <> ?";
        return TransaccionBD.ejecutar(conn -> {
            int filas;
            try (PreparedStatement ps = conn.prepareStatement(updEstado)) {
                ps.setString(1, Venta.ESTADO_ANULADA);
                ps.setInt(2, ventaId);
                ps.setString(3, Venta.ESTADO_REGISTRADA);
                filas = ps.executeUpdate();
            }
            if (filas > 0) {
                List<VentaDetalle> detalles = listarDetalles(conn, ventaId);
                // Mismo orden de bloqueo que al vender.
                detalles.sort(Comparator.comparing(VentaDetalle::getProductoId,
                        Comparator.nullsLast(Comparator.naturalOrder())));
                try (PreparedStatement psStk = conn.prepareStatement(repStock)) {
                    for (VentaDetalle d : detalles) {
                        if (d.getProductoId() != null) {
                            psStk.setInt(1, d.getCantidad());
                            psStk.setInt(2, d.getProductoId());
                            psStk.setString(3, Producto.CAT_SERVICIOS);
                            psStk.executeUpdate();
                        }
                    }
                }
            }
            return filas > 0;
        });
    }

    private static List<VentaDetalle> listarDetalles(Connection conn, int ventaId) throws SQLException {
        String sql = SELECT_DETALLE + "WHERE venta_id = ? ORDER BY id ASC";
        List<VentaDetalle> lista = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ventaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearDetalle(rs));
                }
            }
        }
        return lista;
    }

    private static VentaDetalle mapearDetalle(ResultSet rs) throws SQLException {
        Object pidObj = rs.getObject("producto_id");
        Integer pid = pidObj == null ? null : ((Number) pidObj).intValue();
        VentaDetalle d = new VentaDetalle(
                rs.getInt("id"),
                rs.getInt("venta_id"),
                pid,
                rs.getString("producto_nombre"),
                rs.getInt("cantidad"),
                rs.getDouble("precio_unitario"),
                rs.getDouble("costo_unitario"));
        d.setSubtotal(rs.getDouble("subtotal"));
        return d;
    }

    private static Venta mapearVenta(ResultSet rs) throws SQLException {
        Venta v = new Venta();
        v.setId(rs.getInt("id"));
        v.setSerieComprobante(rs.getString("serie_comprobante"));
        v.setNumeroComprobante(rs.getString("numero_comprobante"));
        String fh = rs.getString("fecha_hora");
        // PostgreSQL devuelve "fecha hora" con espacio; SQLite guarda el formato ISO con "T".
        v.setFechaHora(fh == null || fh.isEmpty() ? LocalDateTime.now()
                : LocalDateTime.parse(fh.replace(' ', 'T')));
        v.setSedeId(rs.getString("sede_id"));
        v.setCajero(nz(rs.getString("cajero")));
        v.setClienteNombre(rs.getString("cliente_nombre"));
        v.setClienteDoc(nz(rs.getString("cliente_doc")));
        v.setMedioPago(rs.getString("medio_pago"));
        v.setSubtotal(rs.getDouble("subtotal"));
        v.setDescuento(rs.getDouble("descuento"));
        v.setTotal(rs.getDouble("total"));
        v.setMontoRecibido(rs.getDouble("monto_recibido"));
        v.setVuelto(rs.getDouble("vuelto"));
        v.setEstado(rs.getString("estado"));
        return v;
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}