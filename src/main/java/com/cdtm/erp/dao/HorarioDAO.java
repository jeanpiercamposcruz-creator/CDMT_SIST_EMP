package com.cdtm.erp.dao;

import com.cdtm.erp.model.Horario;
import com.cdtm.erp.config.ConexionDB;
import com.cdtm.erp.config.TransaccionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** DAO JDBC para Horario (incluye dias_semana, cupo_maximo y relación N:M horario_profesor). */
public class HorarioDAO {

    private static final String SELECT_COLS = "SELECT id, sede_id, deporte_id, categoria, hora_inicio, "
            + "hora_fin, dias_semana, cupo_maximo FROM horario ";

    public List<Horario> listarTodos() throws SQLException {
        Consulta<List<Horario>> horarios = consultaTodos();
        Consulta<Map<String, List<String>>> profesores = consultaProfesores();
        Consulta.leerJuntas(horarios, profesores);
        return unir(horarios.valor(), profesores.valor());
    }

    Consulta<List<Horario>> consultaTodos() {
        return Consulta.lista(SELECT_COLS + "ORDER BY id ASC", rs -> mapear(rs, new ArrayList<>()));
    }

    Consulta<Map<String, List<String>>> consultaProfesores() {
        return Consulta.agrupada("SELECT horario_id, personal_id FROM horario_profesor ORDER BY personal_id ASC",
                rs -> rs.getString("horario_id"), rs -> rs.getString("personal_id"));
    }

    static List<Horario> unir(List<Horario> horarios, Map<String, List<String>> profesores) {
        for (Horario h : horarios) {
            h.setProfesores(profesores.getOrDefault(h.getId(), new ArrayList<>()));
        }
        return horarios;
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
                + "WHERE hp.personal_id = ? ORDER BY h.id ASC";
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

    public void insertar(Horario h) throws SQLException {
        TransaccionBD.ejecutar(conn -> {
            insertar(conn, h);
            return null;
        });
    }

    /** Inserta dentro de una transacción abierta; si el horario no trae código, se lo asigna aquí. */
    public void insertar(Connection conn, Horario h) throws SQLException {
        String sql = "INSERT INTO horario (id, sede_id, deporte_id, categoria, hora_inicio, hora_fin, "
                + "dias_semana, cupo_maximo) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        if (h.getId() == null || h.getId().isEmpty()) {
            h.setId(Correlativos.siguiente(conn, Correlativos.HORARIO));
        }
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
    }

    public boolean actualizar(Horario h) throws SQLException {
        String sql = "UPDATE horario SET sede_id = ?, deporte_id = ?, categoria = ?, hora_inicio = ?, "
                + "hora_fin = ?, dias_semana = ?, cupo_maximo = ? WHERE id = ?";
        return TransaccionBD.ejecutar(conn -> {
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
            return filas > 0;
        });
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
        return mapear(rs, listarProfesores(conn, rs.getString("id")));
    }

    private static Horario mapear(ResultSet rs, List<String> profesores) throws SQLException {
        return new Horario(
                rs.getString("id"),
                rs.getString("sede_id"),
                rs.getString("deporte_id"),
                rs.getInt("categoria"),
                rs.getString("hora_inicio"),
                rs.getString("hora_fin"),
                profesores,
                rs.getString("dias_semana"),
                rs.getInt("cupo_maximo"));
    }

    private static List<String> listarProfesores(Connection conn, String horarioId) throws SQLException {
        String sql = "SELECT personal_id FROM horario_profesor WHERE horario_id = ? ORDER BY personal_id ASC";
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
        String sql = "INSERT INTO horario_profesor (horario_id, personal_id) VALUES (?, ?) ON CONFLICT DO NOTHING";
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