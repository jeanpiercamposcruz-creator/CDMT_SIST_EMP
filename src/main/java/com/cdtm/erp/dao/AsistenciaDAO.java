package com.cdtm.erp.dao;

import com.cdtm.erp.util.Formato;
import com.cdtm.erp.model.Asistencia;
import com.cdtm.erp.config.ConexionDB;
import com.cdtm.erp.config.TransaccionBD;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** DAO JDBC para Asistencia (incluye estado, hora_entrada, hora_salida, minutos_trabajados y observaciones). */
public class AsistenciaDAO {

    private static final String SELECT_COLS = "SELECT fecha, tipo, ref, horario_id, asistio, pago_campo, "
            + "estado, hora_entrada, hora_salida, minutos_trabajados, observaciones FROM asistencia ";

    public List<Asistencia> listarTodos() throws SQLException {
        return consultaTodos().ejecutar();
    }

    Consulta<List<Asistencia>> consultaTodos() {
        return Consulta.lista(SELECT_COLS + "ORDER BY " + ConexionDB.fechaOrden("fecha") + " ASC, horario_id ASC, tipo ASC, ref ASC",
                AsistenciaDAO::mapear);
    }

    public List<Asistencia> listarPorFecha(LocalDate fecha) throws SQLException {
        List<Asistencia> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_COLS + "WHERE fecha = ?")) {
            ps.setString(1, Formato.fecha(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public Asistencia buscarPorId(LocalDate fecha, String tipo, String ref, String horarioId) throws SQLException {
        if (fecha == null || tipo == null || ref == null || horarioId == null) {
            return null;
        }
        String sql = SELECT_COLS + "WHERE fecha = ? AND tipo = ? AND ref = ? AND horario_id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, Formato.fecha(fecha));
            ps.setString(2, tipo);
            ps.setString(3, ref);
            ps.setString(4, horarioId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public List<Asistencia> listarPorFechaTipoYHorario(LocalDate fecha, String tipo, String horarioId) throws SQLException {
        String sql = SELECT_COLS + "WHERE fecha = ? AND tipo = ? AND horario_id = ?";
        List<Asistencia> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, Formato.fecha(fecha));
            ps.setString(2, tipo);
            ps.setString(3, horarioId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public List<Asistencia> listarAsistenciasPersonalDesde(String personalId, LocalDate desde) throws SQLException {
        String sql = SELECT_COLS + "WHERE tipo = ? AND ref = ? AND asistio = 1 AND " + ConexionDB.fechaOrden("fecha") + " >= ?";
        List<Asistencia> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, Asistencia.TIPO_PERSONAL);
            ps.setString(2, personalId);
            ps.setString(3, desde.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public List<Asistencia> listarAsistenciasPersonalEnMes(YearMonth mes) throws SQLException {
        String sql = SELECT_COLS + "WHERE tipo = ? AND asistio = 1 AND " + ConexionDB.fechaOrden("fecha") + " >= ? AND "
                + ConexionDB.fechaOrden("fecha") + " < ?";
        List<Asistencia> lista = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, Asistencia.TIPO_PERSONAL);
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

    public void insertar(Asistencia a) throws SQLException {
        String sql = "INSERT INTO asistencia (fecha, tipo, ref, horario_id, asistio, pago_campo, "
                + "estado, hora_entrada, hora_salida, minutos_trabajados, observaciones) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, Formato.fecha(a.getFecha()));
            ps.setString(2, a.getTipo());
            ps.setString(3, a.getRef());
            ps.setString(4, a.getHorarioId());
            enlazarDetalle(ps, a, 5);
            ps.executeUpdate();
        }
    }

    public boolean actualizar(Asistencia a) throws SQLException {
        String sql = "UPDATE asistencia SET asistio = ?, pago_campo = ?, estado = ?, hora_entrada = ?, "
                + "hora_salida = ?, minutos_trabajados = ?, observaciones = ? "
                + "WHERE fecha = ? AND tipo = ? AND ref = ? AND horario_id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            enlazarDetalle(ps, a, 1);
            ps.setString(8, Formato.fecha(a.getFecha()));
            ps.setString(9, a.getTipo());
            ps.setString(10, a.getRef());
            ps.setString(11, a.getHorarioId());
            return ps.executeUpdate() > 0;
        }
    }

    private static final String UPSERT = "INSERT INTO asistencia (fecha, tipo, ref, horario_id, asistio, pago_campo, "
            + "estado, hora_entrada, hora_salida, minutos_trabajados, observaciones) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) "
            + "ON CONFLICT(fecha, tipo, ref, horario_id) DO UPDATE SET "
            + "asistio = excluded.asistio, pago_campo = excluded.pago_campo, estado = excluded.estado, "
            + "hora_entrada = excluded.hora_entrada, hora_salida = excluded.hora_salida, "
            + "minutos_trabajados = excluded.minutos_trabajados, observaciones = excluded.observaciones";

    public void guardarOActualizar(Asistencia a) throws SQLException {
        guardarVarias(Collections.singletonList(a));
    }

    /** Inserta o actualiza todas en una transacción y en un solo envío a la base. */
    public void guardarVarias(List<Asistencia> asistencias) throws SQLException {
        if (asistencias.isEmpty()) {
            return;
        }
        TransaccionBD.ejecutar(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(UPSERT)) {
                for (Asistencia a : asistencias) {
                    ps.setString(1, Formato.fecha(a.getFecha()));
                    ps.setString(2, a.getTipo());
                    ps.setString(3, a.getRef());
                    ps.setString(4, a.getHorarioId());
                    enlazarDetalle(ps, a, 5);
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            return null;
        });
    }

    public boolean eliminar(LocalDate fecha, String tipo, String ref, String horarioId) throws SQLException {
        String sql = "DELETE FROM asistencia WHERE fecha = ? AND tipo = ? AND ref = ? AND horario_id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, Formato.fecha(fecha));
            ps.setString(2, tipo);
            ps.setString(3, ref);
            ps.setString(4, horarioId);
            return ps.executeUpdate() > 0;
        }
    }

    private static void enlazarDetalle(PreparedStatement ps, Asistencia a, int i) throws SQLException {
        enlazarBoolean(ps, i++, a.getAsistio());
        enlazarBoolean(ps, i++, a.getPagoCampo());
        ps.setString(i++, a.getEstado());
        ps.setString(i++, a.getHoraEntrada());
        ps.setString(i++, a.getHoraSalida());
        ps.setInt(i++, a.getMinutosTrabajados());
        ps.setString(i, a.getObservaciones());
    }

    private static void enlazarBoolean(PreparedStatement ps, int idx, Boolean valor) throws SQLException {
        if (valor == null) {
            ps.setNull(idx, Types.INTEGER);
        } else {
            ps.setInt(idx, valor ? 1 : 0);
        }
    }

    private static Boolean leerBoolean(ResultSet rs, String col) throws SQLException {
        Object obj = rs.getObject(col);
        return obj == null ? null : (((Number) obj).intValue() != 0);
    }

    private static Asistencia mapear(ResultSet rs) throws SQLException {
        Asistencia a = new Asistencia(
                Formato.leerFecha(rs.getString("fecha")),
                rs.getString("tipo"),
                rs.getString("ref"),
                rs.getString("horario_id"),
                leerBoolean(rs, "asistio"),
                leerBoolean(rs, "pago_campo"));
        String est = rs.getString("estado");
        if (est != null && !est.isEmpty()) {
            a.setEstado(est);
        }
        a.setHoraEntrada(rs.getString("hora_entrada"));
        a.setHoraSalida(rs.getString("hora_salida"));
        int min = rs.getInt("minutos_trabajados");
        if (min > 0) {
            a.setMinutosTrabajados(min);
        }
        a.setObservaciones(rs.getString("observaciones"));
        return a;
    }
}