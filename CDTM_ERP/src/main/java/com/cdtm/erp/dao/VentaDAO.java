package com.cdtm.erp.dao;

import com.cdtm.erp.model.Producto;
import com.cdtm.erp.model.Venta;
import com.cdtm.erp.model.VentaDetalle;
import com.cdtm.erp.config.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** DAO JDBC transaccional para las ventas POS, sus comprobantes de pago y control de stock. */
public class VentaDAO {

    private static final String SELECT_VENTA = "SELECT id, serie_comprobante, numero_comprobante, fecha_hora, "
            + "sede_id, cajero, cliente_nombre, cliente_doc, medio_pago, subtotal, descuento, total, "
            + "monto_recibido, vuelto, estado FROM venta ";

    public List<Venta> listarTodos() throws SQLException {
        String sql = SELECT_VENTA + "ORDER BY id DESC";
        List<Venta> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Venta v = mapearVenta(rs);
                v.setDetalles(listarDetalles(conn, v.getId()));
                lista.add(v);
            }
        }
        return lista;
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
        String sql = SELECT_VENTA + "WHERE fecha_hora LIKE ? ORDER BY id DESC";
        List<Venta> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fecha.toString() + "%");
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
        String sql = SELECT_VENTA + "WHERE sede_id = ? AND fecha_hora LIKE ? AND estado = ? ORDER BY id ASC";
        List<Venta> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sedeId);
            ps.setString(2, mes.toString() + "-%");
            ps.setString(3, Venta.ESTADO_REGISTRADA);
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
        String sql = filtrarSede
                ? "SELECT COALESCE(SUM(total), 0.0) FROM venta WHERE fecha_hora LIKE ? AND sede_id = ? AND estado = ?"
                : "SELECT COALESCE(SUM(total), 0.0) FROM venta WHERE fecha_hora LIKE ? AND estado = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fecha.toString() + "%");
            if (filtrarSede) {
                ps.setString(2, sedeId);
                ps.setString(3, Venta.ESTADO_REGISTRADA);
            } else {
                ps.setString(2, Venta.ESTADO_REGISTRADA);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0.0;
            }
        }
    }

    public String siguienteNumeroComprobante(String serie) throws SQLException {
        try (Connection conn = ConexionDB.getConnection()) {
            return siguienteNumeroComprobante(conn, serie);
        }
    }

    private static String siguienteNumeroComprobante(Connection conn, String serie) throws SQLException {
        String s = (serie == null || serie.isEmpty()) ? Venta.SERIE_DEFECTO : serie;
        String sql = "SELECT COALESCE(MAX(CAST(numero_comprobante AS INTEGER)), 0) FROM venta WHERE serie_comprobante = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s);
            try (ResultSet rs = ps.executeQuery()) {
                int max = rs.next() ? rs.getInt(1) : 0;
                return String.format("%06d", max + 1);
            }
        }
    }

    /** Inserta cabecera, asigna correlativo de comprobante si falta, guarda detalles y descuenta stock. */
    public int insertar(Venta v) throws SQLException {
        String insVenta = "INSERT INTO venta (serie_comprobante, numero_comprobante, fecha_hora, sede_id, "
                + "cajero, cliente_nombre, cliente_doc, medio_pago, subtotal, descuento, total, "
                + "monto_recibido, vuelto, estado) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String insDet = "INSERT INTO venta_detalle (venta_id, producto_id, producto_nombre, cantidad, "
                + "precio_unitario, costo_unitario, subtotal) VALUES (?, ?, ?, ?, ?, ?, ?)";
        String descStock = "UPDATE producto SET stock = MAX(0, stock - ?) WHERE id = ? AND categoria <> ?";

        try (Connection conn = ConexionDB.getConnection()) {
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                if (v.getNumeroComprobante().isEmpty()) {
                    v.setNumeroComprobante(siguienteNumeroComprobante(conn, v.getSerieComprobante()));
                }
                int ventaId = -1;
                try (PreparedStatement ps = conn.prepareStatement(insVenta, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, v.getSerieComprobante());
                    ps.setString(2, v.getNumeroComprobante());
                    ps.setString(3, (v.getFechaHora() == null ? LocalDateTime.now() : v.getFechaHora()).toString());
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
                    try (PreparedStatement psDet = conn.prepareStatement(insDet, Statement.RETURN_GENERATED_KEYS);
                         PreparedStatement psStk = conn.prepareStatement(descStock)) {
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
                            if (d.getProductoId() != null) {
                                psStk.setInt(1, Math.max(1, d.getCantidad()));
                                psStk.setInt(2, d.getProductoId());
                                psStk.setString(3, Producto.CAT_SERVICIOS);
                                psStk.executeUpdate();
                            }
                        }
                    }
                }
                conn.commit();
                return ventaId;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(auto);
            }
        }
    }

    /** Anula una venta registrada y devuelve el stock de sus productos físicos. */
    public boolean anular(int ventaId) throws SQLException {
        String updEstado = "UPDATE venta SET estado = ? WHERE id = ? AND estado = ?";
        String repStock = "UPDATE producto SET stock = stock + ? WHERE id = ? AND categoria <> ?";
        try (Connection conn = ConexionDB.getConnection()) {
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                int filas;
                try (PreparedStatement ps = conn.prepareStatement(updEstado)) {
                    ps.setString(1, Venta.ESTADO_ANULADA);
                    ps.setInt(2, ventaId);
                    ps.setString(3, Venta.ESTADO_REGISTRADA);
                    filas = ps.executeUpdate();
                }
                if (filas > 0) {
                    List<VentaDetalle> detalles = listarDetalles(conn, ventaId);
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
                conn.commit();
                return filas > 0;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(auto);
            }
        }
    }

    private static List<VentaDetalle> listarDetalles(Connection conn, int ventaId) throws SQLException {
        String sql = "SELECT id, venta_id, producto_id, producto_nombre, cantidad, precio_unitario, "
                + "costo_unitario, subtotal FROM venta_detalle WHERE venta_id = ? ORDER BY id ASC";
        List<VentaDetalle> lista = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ventaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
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
                    lista.add(d);
                }
            }
        }
        return lista;
    }

    private static Venta mapearVenta(ResultSet rs) throws SQLException {
        Venta v = new Venta();
        v.setId(rs.getInt("id"));
        v.setSerieComprobante(rs.getString("serie_comprobante"));
        v.setNumeroComprobante(rs.getString("numero_comprobante"));
        String fh = rs.getString("fecha_hora");
        v.setFechaHora(fh == null || fh.isEmpty() ? LocalDateTime.now() : LocalDateTime.parse(fh));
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