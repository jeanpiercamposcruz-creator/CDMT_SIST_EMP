package com.cdtm.erp.dao;

import com.cdtm.erp.util.Formato;
import com.cdtm.erp.model.KitVenta;
import com.cdtm.erp.config.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** DAO JDBC para la entidad KitVenta (clave primaria subrogada AUTOINCREMENT). */
public class KitVentaDAO {

    private static final String SELECT_COLS = "SELECT id, codigo, alumno_id, alumno_nombre, sede_id, prenda, talla, "
            + "nombre_camiseta, numero, fecha_pedido, fecha_entrega, precio_publico, costo_confeccion "
            + "FROM kit_venta ";

    public List<KitVenta> listarTodos() throws SQLException {
        return new ArrayList<>(listarTodosConId().values());
    }

    public Map<Integer, KitVenta> listarTodosConId() throws SQLException {
        return consultaTodosConId().ejecutar();
    }

    Consulta<Map<Integer, KitVenta>> consultaTodosConId() {
        return Consulta.porId(SELECT_COLS + "ORDER BY id ASC",
                KitVentaDAO::mapear);
    }

    public KitVenta buscarPorId(int id) throws SQLException {
        String sql = SELECT_COLS + "WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public List<KitVenta> listarPorSedeYMes(String sedeId, YearMonth mes) throws SQLException {
        String sql = SELECT_COLS + "WHERE sede_id = ? AND " + ConexionDB.fechaOrden("fecha_pedido") + " >= ? AND "
                + ConexionDB.fechaOrden("fecha_pedido") + " < ? ORDER BY id ASC";
        List<KitVenta> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sedeId);
            ps.setString(2, mes.atDay(1).toString());
            ps.setString(3, mes.plusMonths(1).atDay(1).toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public int insertar(KitVenta k) throws SQLException {
        String sql = "INSERT INTO kit_venta ("
                + "codigo, alumno_id, alumno_nombre, sede_id, prenda, talla, "
                + "nombre_camiseta, numero, fecha_pedido, fecha_entrega, precio_publico, costo_confeccion"
                + ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            enlazarCampos(ps, k);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    public boolean actualizar(int id, KitVenta k) throws SQLException {
        String sql = "UPDATE kit_venta SET "
                + "codigo = ?, alumno_id = ?, alumno_nombre = ?, sede_id = ?, prenda = ?, talla = ?, "
                + "nombre_camiseta = ?, numero = ?, fecha_pedido = ?, fecha_entrega = ?, "
                + "precio_publico = ?, costo_confeccion = ? "
                + "WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            enlazarCampos(ps, k);
            ps.setInt(13, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean marcarEntregado(int id, LocalDate fechaEntrega) throws SQLException {
        String sql = "UPDATE kit_venta SET fecha_entrega = ? WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (fechaEntrega == null) {
                ps.setNull(1, Types.VARCHAR);
            } else {
                ps.setString(1, Formato.fecha(fechaEntrega));
            }
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM kit_venta WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private static void enlazarCampos(PreparedStatement ps, KitVenta k) throws SQLException {
        ps.setString(1, nz(k.getCodigo()));
        ps.setString(2, k.getAlumnoId());
        ps.setString(3, nz(k.getAlumnoNombre()));
        ps.setString(4, k.getSedeId());
        ps.setString(5, nz(k.getPrenda()));
        ps.setString(6, nz(k.getTalla()));
        ps.setString(7, nz(k.getNombreCamiseta()));
        ps.setString(8, nz(k.getNumero()));
        ps.setString(9, Formato.fecha(k.getFechaPedido() == null ? LocalDate.now() : k.getFechaPedido()));
        if (k.getFechaEntrega() == null) {
            ps.setNull(10, Types.VARCHAR);
        } else {
            ps.setString(10, Formato.fecha(k.getFechaEntrega()));
        }
        ps.setDouble(11, k.getPrecioPublico());
        ps.setDouble(12, k.getCostoConfeccion());
    }

    private static KitVenta mapear(ResultSet rs) throws SQLException {
        KitVenta k = new KitVenta();
        k.setCodigo(rs.getString("codigo"));
        k.setAlumnoId(rs.getString("alumno_id"));
        k.setAlumnoNombre(rs.getString("alumno_nombre"));
        k.setSedeId(rs.getString("sede_id"));
        k.setPrenda(rs.getString("prenda"));
        k.setTalla(rs.getString("talla"));
        k.setNombreCamiseta(nz(rs.getString("nombre_camiseta")));
        k.setNumero(nz(rs.getString("numero")));
        String fp = rs.getString("fecha_pedido");
        k.setFechaPedido(fp == null || fp.isEmpty() ? null : Formato.leerFecha(fp));
        String fe = rs.getString("fecha_entrega");
        k.setFechaEntrega(fe == null || fe.isEmpty() ? null : Formato.leerFecha(fe));
        k.setPrecioPublico(rs.getDouble("precio_publico"));
        k.setCostoConfeccion(rs.getDouble("costo_confeccion"));
        return k;
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}