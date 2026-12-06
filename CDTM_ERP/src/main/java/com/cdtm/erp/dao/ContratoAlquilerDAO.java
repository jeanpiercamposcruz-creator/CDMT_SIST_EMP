package com.cdtm.erp.dao;

import com.cdtm.erp.model.ContratoAlquiler;
import com.cdtm.erp.config.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

/** DAO JDBC para contratos de alquiler (clave autonumerica). */
public class ContratoAlquilerDAO {

    public Map<Integer, ContratoAlquiler> listarTodosConId() throws SQLException {
        String sql = "SELECT id, sede_id, fecha_inicio, fecha_fin, monto_mensual, arrendador, observaciones, rescindido "
                + "FROM contrato_alquiler ORDER BY sede_id, fecha_inicio";
        Map<Integer, ContratoAlquiler> m = new LinkedHashMap<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                m.put(rs.getInt("id"), new ContratoAlquiler(rs.getString("sede_id"),
                        LocalDate.parse(rs.getString("fecha_inicio")), LocalDate.parse(rs.getString("fecha_fin")),
                        rs.getDouble("monto_mensual"), rs.getString("arrendador"), rs.getString("observaciones"),
                        rs.getInt("rescindido") == 1));
            }
        }
        return m;
    }

    public int insertar(ContratoAlquiler c) throws SQLException {
        String sql = "INSERT INTO contrato_alquiler (sede_id, fecha_inicio, fecha_fin, monto_mensual, arrendador, "
                + "observaciones, rescindido) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            poner(ps, c, false);
            ps.executeUpdate();
            try (ResultSet k = ps.getGeneratedKeys()) {
                if (k.next()) {
                    return k.getInt(1);
                }
            }
        }
        throw new SQLException("No se obtuvo el id del contrato insertado.");
    }

    public boolean actualizar(int id, ContratoAlquiler c) throws SQLException {
        String sql = "UPDATE contrato_alquiler SET sede_id = ?, fecha_inicio = ?, fecha_fin = ?, monto_mensual = ?, "
                + "arrendador = ?, observaciones = ?, rescindido = ? WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            poner(ps, c, true);
            ps.setInt(8, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int id) throws SQLException {
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM contrato_alquiler WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private static void poner(PreparedStatement ps, ContratoAlquiler c, boolean actualizar) throws SQLException {
        ps.setString(1, c.getSedeId());
        ps.setString(2, c.getFechaInicio().toString());
        ps.setString(3, c.getFechaFin().toString());
        ps.setDouble(4, c.getMontoMensual());
        ps.setString(5, c.getArrendador());
        ps.setString(6, c.getObservaciones());
        ps.setInt(7, c.isRescindido() ? 1 : 0);
    }
}
