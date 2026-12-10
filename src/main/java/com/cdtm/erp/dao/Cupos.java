package com.cdtm.erp.dao;

import com.cdtm.erp.config.ConexionDB;
import com.cdtm.erp.model.Alumno;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * Control de cupos por horario. No hay un contador guardado: los ocupados son siempre los alumnos
 * activos que la base tiene en ese horario, así que dar de baja, mover o eliminar a un alumno libera
 * su cupo en la misma transacción.
 * <p>
 * Para reservar sin carreras se llama a {@link #bloquear} y luego a {@link #verificar} dentro de
 * {@code TransaccionBD.ejecutar(...)}, antes de guardar al alumno.
 */
public final class Cupos {

    /** Clave de configuracion: "true" bloquea matriculas sobre cupo_maximo; por defecto solo se advierte. */
    public static final String CLAVE_BLOQUEAR_SOBRECUPO = "horario.bloquear.sobrecupo";

    private Cupos() {
    }

    /** Lee horario.bloquear.sobrecupo de la tabla configuracion (false si no existe). */
    public static boolean bloquearSobrecupo() {
        try {
            return Boolean.parseBoolean(ConexionDB.leerConfiguracion(CLAVE_BLOQUEAR_SOBRECUPO, "false").trim());
        } catch (SQLException ex) {
            return false;
        }
    }

    private static boolean bloquearSobrecupo(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT valor FROM configuracion WHERE clave = ?")) {
            ps.setString(1, CLAVE_BLOQUEAR_SOBRECUPO);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && Boolean.parseBoolean(rs.getString(1).trim());
            }
        }
    }

    /** Se rechaza la matricula solo si el horario esta completo y la validacion estricta esta activa. */
    static boolean rechaza(int ocupados, int maximo, boolean bloquear) {
        return bloquear && ocupados >= maximo;
    }

    /**
     * Retiene la fila del horario hasta el COMMIT con una escritura sin cambios: en PostgreSQL bloquea
     * esa fila y en SQLite toma el bloqueo de escritura. Debe ir antes de cualquier lectura de la
     * transacción, para que quien espere cuente ya con los alumnos que confirmó el anterior.
     */
    static void bloquear(Connection conn, String horarioId) throws SQLException {
        if (conn.getAutoCommit()) {
            throw new SQLException("El cupo se reserva dentro de una transacción (TransaccionBD).");
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE horario SET dias_semana = dias_semana WHERE id = ?")) {
            ps.setString(1, horarioId);
            if (ps.executeUpdate() == 0) {
                throw new SQLException("El horario " + horarioId + " ya no existe.");
            }
        }
    }

    /**
     * @param alumnoId alumno que va a ocupar el cupo (no se cuenta a sí mismo); vacío si es nuevo.
     * @throws SinCupoException si el horario ya está completo y horario.bloquear.sobrecupo=true.
     */
    static void verificar(Connection conn, String horarioId, String alumnoId) throws SQLException {
        String sql = "SELECT h.cupo_maximo, (SELECT COUNT(*) FROM alumno a "
                + "WHERE a.horario_id = h.id AND a.estado = ? AND a.id <> ?) "
                + "FROM horario h WHERE h.id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, Alumno.ESTADO_ACTIVO);
            ps.setString(2, alumnoId == null ? "" : alumnoId);
            ps.setString(3, horarioId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rechaza(rs.getInt(2), rs.getInt(1), bloquearSobrecupo(conn))) {
                    throw new SinCupoException(horarioId, rs.getInt(1));
                }
            }
        }
    }

    /** Cupo de un horario según la base: ocupados y capacidad. */
    public static final class Estado {

        private final int ocupados;
        private final int maximo;

        private Estado(int ocupados, int maximo) {
            this.ocupados = ocupados;
            this.maximo = maximo;
        }

        public int getMaximo() {
            return maximo;
        }

        public int getDisponibles() {
            return Math.max(0, maximo - ocupados);
        }

        public int getOcupados() {
            return ocupados;
        }
    }

    /** Estado actual de todos los horarios, leído en una sola consulta. */
    public static Map<String, Estado> consultar() throws SQLException {
        String sql = "SELECT h.id, h.cupo_maximo, COUNT(a.id) FROM horario h "
                + "LEFT JOIN alumno a ON a.horario_id = h.id AND a.estado = ? "
                + "GROUP BY h.id, h.cupo_maximo";
        Map<String, Estado> estados = new HashMap<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, Alumno.ESTADO_ACTIVO);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    estados.put(rs.getString(1), new Estado(rs.getInt(3), rs.getInt(2)));
                }
            }
        }
        return estados;
    }
}
