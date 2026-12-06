package com.cdtm.erp.dao;

import com.cdtm.erp.model.CuotaPension;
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

/** DAO JDBC para el cronograma de cuotas de pensión por alumno. */
public class CuotaPensionDAO {

    private static final String SELECT_COLS = "SELECT id, alumno_id, numero_cuota, fecha_vencimiento, "
            + "monto, estado, fecha_pago, medio_pago FROM cuota_pension ";

    public List<CuotaPension> listarTodos() throws SQLException {
        String sql = SELECT_COLS + "ORDER BY alumno_id ASC, numero_cuota ASC";
        List<CuotaPension> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public List<CuotaPension> listarPorAlumno(String alumnoId) throws SQLException {
        String sql = SELECT_COLS + "WHERE alumno_id = ? ORDER BY numero_cuota ASC";
        List<CuotaPension> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, alumnoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public CuotaPension buscarPorId(int id) throws SQLException {
        String sql = SELECT_COLS + "WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public int insertar(CuotaPension c) throws SQLException {
        String sql = "INSERT INTO cuota_pension (alumno_id, numero_cuota, fecha_vencimiento, monto, "
                + "estado, fecha_pago, medio_pago) VALUES (?, ?, ?, ?, ?, ?, ?)";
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

    public boolean actualizar(CuotaPension c) throws SQLException {
        String sql = "UPDATE cuota_pension SET alumno_id = ?, numero_cuota = ?, fecha_vencimiento = ?, "
                + "monto = ?, estado = ?, fecha_pago = ?, medio_pago = ? WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            enlazarCampos(ps, c);
            ps.setInt(8, c.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean marcarPagada(int id, LocalDate fechaPago, String medioPago) throws SQLException {
        String sql = "UPDATE cuota_pension SET estado = ?, fecha_pago = ?, medio_pago = ? WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, CuotaPension.ESTADO_PAGADA);
            ps.setString(2, (fechaPago == null ? LocalDate.now() : fechaPago).toString());
            ps.setString(3, nz(medioPago).isEmpty() ? "Efectivo" : medioPago);
            ps.setInt(4, id);
            return ps.executeUpdate() > 0;
        }
    }

    /** Reemplaza todo el cronograma de un alumno dentro de una sola transacción. */
    public void reemplazarCuotasDeAlumno(String alumnoId, List<CuotaPension> cuotas) throws SQLException {
        String delSql = "DELETE FROM cuota_pension WHERE alumno_id = ?";
        String insSql = "INSERT INTO cuota_pension (alumno_id, numero_cuota, fecha_vencimiento, monto, "
                + "estado, fecha_pago, medio_pago) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionDB.getConnection()) {
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement del = conn.prepareStatement(delSql)) {
                    del.setString(1, alumnoId);
                    del.executeUpdate();
                }
                if (cuotas != null) {
                    try (PreparedStatement ins = conn.prepareStatement(insSql, Statement.RETURN_GENERATED_KEYS)) {
                        for (CuotaPension c : cuotas) {
                            c.setAlumnoId(alumnoId);
                            enlazarCampos(ins, c);
                            ins.executeUpdate();
                            try (ResultSet keys = ins.getGeneratedKeys()) {
                                if (keys.next()) {
                                    c.setId(keys.getInt(1));
                                }
                            }
                        }
                    }
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(auto);
            }
        }
    }

    public boolean eliminar(int id) throws SQLException {
        String sql = "DELETE FROM cuota_pension WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public int contar() throws SQLException {
        String sql = "SELECT COUNT(*) FROM cuota_pension";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private static void enlazarCampos(PreparedStatement ps, CuotaPension c) throws SQLException {
        ps.setString(1, c.getAlumnoId());
        ps.setInt(2, Math.max(1, c.getNumeroCuota()));
        ps.setString(3, (c.getFechaVencimiento() == null ? LocalDate.now() : c.getFechaVencimiento()).toString());
        ps.setDouble(4, c.getMonto());
        ps.setString(5, c.getEstado());
        if (c.getFechaPago() == null) {
            ps.setNull(6, Types.VARCHAR);
        } else {
            ps.setString(6, c.getFechaPago().toString());
        }
        ps.setString(7, nz(c.getMedioPago()));
    }

    private static CuotaPension mapear(ResultSet rs) throws SQLException {
        String fv = rs.getString("fecha_vencimiento");
        String fp = rs.getString("fecha_pago");
        return new CuotaPension(
                rs.getInt("id"),
                rs.getString("alumno_id"),
                rs.getInt("numero_cuota"),
                fv == null || fv.isEmpty() ? null : LocalDate.parse(fv),
                rs.getDouble("monto"),
                rs.getString("estado"),
                fp == null || fp.isEmpty() ? null : LocalDate.parse(fp),
                nz(rs.getString("medio_pago")));
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }
}