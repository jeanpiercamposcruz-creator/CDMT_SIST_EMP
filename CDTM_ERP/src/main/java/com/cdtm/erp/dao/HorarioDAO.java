package com.cdtm.erp.dao;

import com.cdtm.erp.model.Horario;
import com.cdtm.erp.config.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** DAO JDBC para Horario (incluye dias_semana, cupo_maximo y relación N:M horario_profesor). */
public class HorarioDAO {

    private static final String SELECT_COLS = "SELECT id, sede_id, deporte_id, categoria, hora_inicio, "
            + "hora_fin, dias_semana, cupo_maximo FROM horario ";

    public List<Horario> listarTodos() throws SQLException {
        String sql = SELECT_COLS + "ORDER BY rowid ASC";
        List<Horario> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(conn, rs));
            }
        }
        return lista;
    }

    public Horario buscarPorId(String id) throws SQLException {
        if (id == null) {
            return null;
        }
        String sql = SELECT_COLS + "WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(conn, rs) : null;
            }
        }
    }

    public List<Horario> listarPorEntrenador(String personalId) throws SQLException {
        String sql = "SELECT h.id, h.sede_id, h.deporte_id, h.categoria, h.hora_inicio, h.hora_fin, "
                + "h.dias_semana, h.cupo_maximo "
                + "FROM horario h "
                + "INNER JOIN horario_profesor hp ON hp.horario_id = h.id "
                + "WHERE hp.personal_id = ? ORDER BY h.rowid ASC";
        List<Horario> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, personalId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(conn, rs));
                }
            }
        }
        return lista;
    }

    public List<Horario> listarPorSedeDeporteCategoria(String sedeId, String deporteId, int categoria) throws SQLException {
        String sql = categoria == 0
                ? SELECT_COLS + "WHERE sede_id = ? AND deporte_id = ? ORDER BY categoria, hora_inicio"
                : SELECT_COLS + "WHERE sede_id = ? AND deporte_id = ? AND categoria = ? ORDER BY hora_inicio";
        List<Horario> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, sedeId);
            ps.setString(2, deporteId);
            if (categoria != 0) {
                ps.setInt(3, categoria);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(conn, rs));
                }
            }
        }
        return lista;
    }

    public int obtenerMaximoCorrelativo() throws SQLException {
        String sql = "SELECT id FROM horario";
        int max = 0;
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String id = rs.getString("id");
                try {
                    int n = Integer.parseInt(id.substring(id.lastIndexOf('-') + 1));
                    if (n > max) {
                        max = n;
                    }
                } catch (RuntimeException ex) {
                    // ignora formato no estándar
                }
            }
        }
        return max;
    }

    public void insertar(Horario h) throws SQLException {
        String sql = "INSERT INTO horario (id, sede_id, deporte_id, categoria, hora_inicio, hora_fin, "
                + "dias_semana, cupo_maximo) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionDB.getConnection()) {
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, h.getId());
                    ps.setString(2, h.getSedeId());
                    ps.setString(3, h.getDeporteId());
                    ps.setInt(4, h.getCategoria());
                    ps.setString(5, h.getHoraInicio());
                    ps.setString(6, h.getHoraFin());
                    ps.setString(7, h.getDiasSemana());
                    ps.setInt(8, h.getCupoMaximo());
                    ps.executeUpdate();
                }
                insertarProfesores(conn, h.getId(), h.getProfesores());
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(auto);
            }
        }
    }

    public boolean actualizar(Horario h) throws SQLException {
        String sql = "UPDATE horario SET sede_id = ?, deporte_id = ?, categoria = ?, hora_inicio = ?, "
                + "hora_fin = ?, dias_semana = ?, cupo_maximo = ? WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection()) {
            boolean auto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try {
                int filas;
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, h.getSedeId());
                    ps.setString(2, h.getDeporteId());
                    ps.setInt(3, h.getCategoria());
                    ps.setString(4, h.getHoraInicio());
                    ps.setString(5, h.getHoraFin());
                    ps.setString(6, h.getDiasSemana());
                    ps.setInt(7, h.getCupoMaximo());
                    ps.setString(8, h.getId());
                    filas = ps.executeUpdate();
                }
                try (PreparedStatement del = conn.prepareStatement("DELETE FROM horario_profesor WHERE horario_id = ?")) {
                    del.setString(1, h.getId());
                    del.executeUpdate();
                }
                insertarProfesores(conn, h.getId(), h.getProfesores());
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

    public boolean eliminar(String id) throws SQLException {
        String sql = "DELETE FROM horario WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public int contar() throws SQLException {
        String sql = "SELECT COUNT(*) FROM horario";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private static Horario mapear(Connection conn, ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        return new Horario(
                id,
                rs.getString("sede_id"),
                rs.getString("deporte_id"),
                rs.getInt("categoria"),
                rs.getString("hora_inicio"),
                rs.getString("hora_fin"),
                listarProfesores(conn, id),
                rs.getString("dias_semana"),
                rs.getInt("cupo_maximo"));
    }

    private static List<String> listarProfesores(Connection conn, String horarioId) throws SQLException {
        String sql = "SELECT personal_id FROM horario_profesor WHERE horario_id = ? ORDER BY rowid ASC";
        List<String> profes = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, horarioId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    profes.add(rs.getString("personal_id"));
                }
            }
        }
        return profes;
    }

    private static void insertarProfesores(Connection conn, String horarioId, List<String> profesores) throws SQLException {
        if (profesores == null || profesores.isEmpty()) {
            return;
        }
        String sql = "INSERT OR IGNORE INTO horario_profesor (horario_id, personal_id) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (String pid : profesores) {
                if (pid != null && !pid.trim().isEmpty()) {
                    ps.setString(1, horarioId);
                    ps.setString(2, pid);
                    ps.executeUpdate();
                }
            }
        }
    }
}