package com.cdtm.erp.dao;

import com.cdtm.erp.model.Producto;
import com.cdtm.erp.config.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** DAO JDBC para el catálogo de productos y servicios del Punto de Venta (POS). */
public class ProductoDAO {

    private static final String SELECT_COLS = "SELECT id, codigo, nombre, categoria, precio_venta, "
            + "costo_unitario, stock, imagen, activo FROM producto ";

    public List<Producto> listarTodos() throws SQLException {
        return consultaTodos().ejecutar();
    }

    Consulta<List<Producto>> consultaTodos() {
        return Consulta.lista(SELECT_COLS + "ORDER BY categoria ASC, nombre ASC",
                ProductoDAO::mapear);
    }

    public List<Producto> listarActivos() throws SQLException {
        String sql = SELECT_COLS + "WHERE activo = 1 ORDER BY categoria ASC, nombre ASC";
        List<Producto> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public List<Producto> listarActivosPorCategoria(String categoria) throws SQLException {
        String sql = SELECT_COLS + "WHERE activo = 1 AND categoria = ? ORDER BY nombre ASC";
        List<Producto> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, categoria);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public Producto buscarPorId(int id) throws SQLException {
        String sql = SELECT_COLS + "WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public Producto buscarPorCodigo(String codigo) throws SQLException {
        if (codigo == null || codigo.trim().isEmpty()) {
            return null;
        }
        String sql = SELECT_COLS + "WHERE UPPER(codigo) = UPPER(?)";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public int insertar(Producto p) throws SQLException {
        String sql = "INSERT INTO producto (codigo, nombre, categoria, precio_venta, costo_unitario, "
                + "stock, imagen, activo) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            enlazarCampos(ps, p);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    p.setId(id);
                    return id;
                }
                return -1;
            }
        }
    }

    public boolean actualizar(Producto p) throws SQLException {
        String sql = "UPDATE producto SET codigo = ?, nombre = ?, categoria = ?, precio_venta = ?, "
                + "costo_unitario = ?, stock = ?, imagen = ?, activo = ? WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            enlazarCampos(ps, p);
            ps.setInt(9, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean ajustarStock(int productoId, int delta) throws SQLException {
        String sql = "UPDATE producto SET stock = CASE WHEN stock + ? > 0 THEN stock + ? ELSE 0 END "
                + "WHERE id = ? AND categoria <> ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, delta);
            ps.setInt(2, delta);
            ps.setInt(3, productoId);
            ps.setString(4, Producto.CAT_SERVICIOS);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Descuenta unidades solo si alcanzan, en una única sentencia: dos cajas no pueden vender la misma
     * unidad. Los servicios no manejan stock y se aceptan sin descontar.
     *
     * @param conn   transacción de la venta.
     * @param nombre nombre a mostrar si el producto ya no existe en el catálogo.
     * @throws StockInsuficienteException si no quedan unidades suficientes.
     */
    public void descontarStock(Connection conn, int productoId, int cantidad, String nombre) throws SQLException {
        String sql = "UPDATE producto SET stock = stock - ? WHERE id = ? AND stock >= ? AND categoria <> ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cantidad);
            ps.setInt(2, productoId);
            ps.setInt(3, cantidad);
            ps.setString(4, Producto.CAT_SERVICIOS);
            if (ps.executeUpdate() > 0) {
                return;
            }
        }
        // Ninguna fila cambió: es un servicio, falta stock o el producto fue eliminado.
        try (PreparedStatement ps = conn.prepareStatement(SELECT_COLS + "WHERE id = ?")) {
            ps.setInt(1, productoId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new StockInsuficienteException(nombre, 0, cantidad);
                }
                Producto p = mapear(rs);
                if (!Producto.CAT_SERVICIOS.equals(p.getCategoria())) {
                    throw new StockInsuficienteException(p.getNombre(), p.getStock(), cantidad);
                }
            }
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM producto WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public int contar() throws SQLException {
        String sql = "SELECT COUNT(*) FROM producto";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private static void enlazarCampos(PreparedStatement ps, Producto p) throws SQLException {
        ps.setString(1, nz(p.getCodigo()).trim().toUpperCase());
        ps.setString(2, nz(p.getNombre()).trim());
        ps.setString(3, nz(p.getCategoria()));
        ps.setDouble(4, p.getPrecioVenta());
        ps.setDouble(5, p.getCostoUnitario());
        ps.setInt(6, Math.max(0, p.getStock()));
        ps.setString(7, nz(p.getImagen()));
        ps.setInt(8, p.isActivo() ? 1 : 0);
    }

    private static Producto mapear(ResultSet rs) throws SQLException {
        return new Producto(
                rs.getInt("id"),
                rs.getString("codigo"),
                rs.getString("nombre"),
                rs.getString("categoria"),
                rs.getDouble("precio_venta"),
                rs.getDouble("costo_unitario"),
                rs.getInt("stock"),
                nz(rs.getString("imagen")),
                rs.getInt("activo") != 0);
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}