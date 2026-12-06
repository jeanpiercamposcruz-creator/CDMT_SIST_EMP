package com.cdtm.erp.dao;

import com.cdtm.erp.model.Sede;
import com.cdtm.erp.config.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO JDBC para la entidad Sede. */
public class SedeDAO {

    private static final String COLUMNAS =
            "id, nombre, direccion, contacto, tipo_alquiler, costo_mensual, centro_costo_id, activa";

    public List<Sede> listarTodos() throws SQLException {
        String sql = "SELECT " + COLUMNAS + " FROM sede ORDER BY rowid ASC";
        List<Sede> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public Sede buscarPorId(String id) throws SQLException {
        if (id == null) {
            return null;
        }
        String sql = "SELECT " + COLUMNAS + " FROM sede WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public void insertar(Sede s) throws SQLException {
        String sql = "INSERT INTO sede (id, nombre, direccion, contacto, tipo_alquiler, costo_mensual, "
                + "centro_costo_id, activa) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getId());
            ps.setString(2, nz(s.getNombre()));
            ps.setString(3, nz(s.getDireccion()));
            ps.setString(4, nz(s.getContacto()));
            ps.setString(5, tipo(s));
            ps.setDouble(6, s.getCostoMensual());
            ps.setString(7, nz(s.getCentroCostoId()));
            ps.setInt(8, s.isActiva() ? 1 : 0);
            ps.executeUpdate();
        }
    }

    public boolean actualizar(Sede s) throws SQLException {
        String sql = "UPDATE sede SET nombre = ?, direccion = ?, contacto = ?, tipo_alquiler = ?, costo_mensual = ?, "
                + "centro_costo_id = ?, activa = ? WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nz(s.getNombre()));
            ps.setString(2, nz(s.getDireccion()));
            ps.setString(3, nz(s.getContacto()));
            ps.setString(4, tipo(s));
            ps.setDouble(5, s.getCostoMensual());
            ps.setString(6, nz(s.getCentroCostoId()));
            ps.setInt(7, s.isActiva() ? 1 : 0);
            ps.setString(8, s.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(String id) throws SQLException {
        String sql = "DELETE FROM sede WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean estaEnUso(String sedeId) throws SQLException {
        String sql = "SELECT ("
                + "(SELECT COUNT(*) FROM horario WHERE sede_id = ?) + "
                + "(SELECT COUNT(*) FROM alumno WHERE sede_id = ?) + "
                + "(SELECT COUNT(*) FROM movimiento_caja WHERE sede_id = ?) + "
                + "(SELECT COUNT(*) FROM kit_venta WHERE sede_id = ?)"
                + ") AS total";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 1; i <= 4; i++) {
                ps.setString(i, sedeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt("total") > 0;
            }
        }
    }

    public int contar() throws SQLException {
        String sql = "SELECT COUNT(*) FROM sede";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private static Sede mapear(ResultSet rs) throws SQLException {
        Sede s = new Sede(
                rs.getString("id"),
                rs.getString("nombre"),
                rs.getString("direccion"),
                rs.getString("contacto"),
                rs.getString("tipo_alquiler"),
                rs.getDouble("costo_mensual"));
        s.setCentroCostoId(rs.getString("centro_costo_id"));
        s.setActiva(rs.getInt("activa") == 1);
        return s;
    }

    /** La columna tipo_alquiler (Mensual/Por hora/Anual) sigue existiendo por compatibilidad. */
    private static String tipo(Sede s) {
        String t = s.getTipoAlquiler();
        return "Por hora".equals(t) || "Anual".equals(t) ? t : "Mensual";
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}
