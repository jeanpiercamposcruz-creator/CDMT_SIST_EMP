package com.cdtm.erp.dao;

import com.cdtm.erp.model.CertificacionPersonal;
import com.cdtm.erp.config.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** DAO JDBC para las certificaciones y acreditaciones del personal. */
public class CertificacionPersonalDAO {

    private static final String SELECT_COLS = "SELECT id, personal_id, nombre, entidad, fecha_vencimiento, estado "
            + "FROM certificacion_personal ";

    public List<CertificacionPersonal> listarTodos() throws SQLException {
        String sql = SELECT_COLS + "ORDER BY id ASC";
        List<CertificacionPersonal> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public List<CertificacionPersonal> listarPorPersonal(String personalId) throws SQLException {
        String sql = SELECT_COLS + "WHERE personal_id = ? ORDER BY fecha_vencimiento ASC, id ASC";
        List<CertificacionPersonal> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, personalId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public CertificacionPersonal buscarPorId(int id) throws SQLException {
        String sql = SELECT_COLS + "WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public int insertar(CertificacionPersonal c) throws SQLException {
        String sql = "INSERT INTO certificacion_personal (personal_id, nombre, entidad, fecha_vencimiento, estado) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            enlazarCampos(ps, c);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    c.setId(id);
                    return id;
                }
                return -1;
            }
        }
    }

    public boolean actualizar(CertificacionPersonal c) throws SQLException {
        String sql = "UPDATE certificacion_personal SET personal_id = ?, nombre = ?, entidad = ?, "
                + "fecha_vencimiento = ?, estado = ? WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            enlazarCampos(ps, c);
            ps.setInt(6, c.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM certificacion_personal WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public int contar() throws SQLException {
        String sql = "SELECT COUNT(*) FROM certificacion_personal";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private static void enlazarCampos(PreparedStatement ps, CertificacionPersonal c) throws SQLException {
        ps.setString(1, c.getPersonalId());
        ps.setString(2, nz(c.getNombre()).trim());
        ps.setString(3, nz(c.getEntidad()).trim());
        if (c.getFechaVencimiento() == null) {
            ps.setNull(4, Types.VARCHAR);
        } else {
            ps.setString(4, c.getFechaVencimiento().toString());
        }
        ps.setString(5, c.getEstado());
    }

    private static CertificacionPersonal mapear(ResultSet rs) throws SQLException {
        String fv = rs.getString("fecha_vencimiento");
        return new CertificacionPersonal(
                rs.getInt("id"),
                rs.getString("personal_id"),
                rs.getString("nombre"),
                nz(rs.getString("entidad")),
                fv == null || fv.isEmpty() ? null : LocalDate.parse(fv),
                rs.getString("estado"));
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}