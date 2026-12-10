package com.cdtm.erp.service;

import com.cdtm.erp.model.Horario;
import com.cdtm.erp.util.Formato;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Sesiones del escáner móvil de asistencia. El ERP crea la sesión; en producción el celular registra con la RPC
 * {@code escaner_registrar_codigo} de {@code database/escaner_postgres.sql}. {@link #registrar} aplica las mismas
 * reglas sobre SQLite y es la que cubren las pruebas unitarias: si cambia una, cambiar la otra.
 */
public final class EscanerService {

    public static final String TIPO_ALUMNOS = "ALUMNOS";
    public static final String TIPO_PERSONAL = "PERSONAL";
    /** Marca en observaciones de lo que llegó desde el celular (la tabla lo resalta en verde). */
    public static final String OBS_ESCANER = "Escaner celular";
    public static final String OBS_SALIDA = "Salida QR";
    /** Una segunda lectura antes de estos minutos es un duplicado accidental, no una salida. */
    public static final int MINUTOS_ANTIRREBOTE = 10;
    public static final int HORAS_VIGENCIA = 4;
    /** Sin 0/O ni 1/I: el código corto se escribe a mano. */
    private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final DateTimeFormatter HHMM = DateTimeFormatter.ofPattern("HH:mm");
    private static final SecureRandom AZAR = new SecureRandom();

    private EscanerService() {
    }

    public static String generarToken() {
        StringBuilder b = new StringBuilder(32);
        for (int i = 0; i < 32; i++) {
            b.append(ALFABETO.charAt(AZAR.nextInt(ALFABETO.length())));
        }
        return b.toString();
    }

    public static String codigoCorto(String token) {
        return token.substring(0, 6);
    }

    public static String enlace(String urlBase, String token) {
        return urlBase.replaceAll("/+$", "") + "/escaner.html?token=" + token;
    }

    /** Crea una sesión válida por {@link #HORAS_VIGENCIA} horas y devuelve su token. */
    public static String crearSesion(Connection c, String sedeId, int usuarioId, String tipo, OffsetDateTime ahora)
            throws SQLException {
        String token = generarToken();
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO asistencia_sesiones_escaner "
                + "(token, sede_id, usuario_id, tipo, fecha, expira_en, activa) VALUES (?, ?, ?, ?, ?, ?, 1)")) {
            ps.setString(1, token);
            ps.setString(2, sedeId);
            ps.setInt(3, usuarioId);
            ps.setString(4, tipo);
            ps.setString(5, Formato.fecha(ahora.toLocalDate()));
            ps.setString(6, ahora.plusHours(HORAS_VIGENCIA).toString());
            ps.executeUpdate();
        }
        return token;
    }

    /** Resultado de una lectura; los mismos campos que el JSON de la RPC. */
    public static final class Lectura {
        public final boolean ok;
        /** ENTRADA, DUPLICADO o SALIDA; vacío si no se aceptó. */
        public final String accion;
        public final String nombre;
        public final String estado;
        public final String hora;
        public final String mensaje;

        private Lectura(boolean ok, String accion, String nombre, String estado, String hora, String mensaje) {
            this.ok = ok;
            this.accion = accion;
            this.nombre = nombre;
            this.estado = estado;
            this.hora = hora;
            this.mensaje = mensaje;
        }

        private static Lectura error(String nombre, String mensaje) {
            return new Lectura(false, "", nombre, "", "", mensaje);
        }
    }

    /** {sede, tipo} de la sesión vigente (token completo o código corto), o {@code null}. Solo SQLite. */
    public static String[] validarSesion(Connection c, String tokenOCodigo, OffsetDateTime ahora) throws SQLException {
        String v = tokenOCodigo == null ? "" : tokenOCodigo.trim().toUpperCase(Locale.ROOT);
        try (PreparedStatement ps = c.prepareStatement("SELECT sede_id, tipo, fecha, expira_en "
                + "FROM asistencia_sesiones_escaner WHERE activa = 1 AND (token = ? OR substr(token, 1, 6) = ?) "
                + "ORDER BY id DESC")) {
            ps.setString(1, v);
            ps.setString(2, v);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    if (OffsetDateTime.parse(rs.getString("expira_en")).isAfter(ahora)
                            && Formato.fecha(ahora.toLocalDate()).equals(rs.getString("fecha"))) {
                        return new String[]{rs.getString("sede_id"), rs.getString("tipo")};
                    }
                }
            }
        }
        return null;
    }

    /** La fila fue escrita (entrada o salida) por el escáner del celular. */
    public static boolean esDelEscaner(String observaciones) {
        return observaciones != null
                && (observaciones.contains(OBS_ESCANER) || observaciones.contains(OBS_SALIDA));
    }

    /** "CDTM:260001", "CDTM-ALU-260001" o "260001" dan "260001"; "CDTM-PER-ADM-0001" da "PER-ADM-0001". */
    static String normalizar(String codigo) {
        return codigo == null ? "" : codigo.replaceAll("\\s", "").toUpperCase(Locale.ROOT)
                .replaceFirst("^CDTM[^A-Z0-9]{0,2}", "");
    }

    /** Tardanza desde el minuto 11 respecto al inicio del turno. */
    public static String estadoPorHora(String horaInicio, LocalTime ahora) {
        return PlanillaService.minutosTardanza(horaInicio, ahora.format(HHMM)) > PlanillaService.TOLERANCIA_MIN
                ? "Tardanza" : "Presente";
    }

    public static Lectura registrar(Connection c, String token, String codigo, OffsetDateTime ahora)
            throws SQLException {
        String[] sesion = validarSesion(c, token, ahora);
        if (sesion == null) {
            return Lectura.error("", "La sesion no existe o ya vencio");
        }
        boolean alumnos = TIPO_ALUMNOS.equals(sesion[1]);
        String cod = normalizar(codigo);
        String sin = cod.replaceFirst("^(ALU|PER)-", "");
        String[] quien = alumnos
                ? fila(c, "SELECT id, nombres || ' ' || apellidos, estado = 'Activo' FROM alumno "
                        + "WHERE upper(id) IN (?, ?) OR dni = ?", cod, sin, sin)
                : fila(c, "SELECT id, nombre, activo FROM personal WHERE upper(id) IN (?, ?, ?) OR dni = ?",
                        cod, sin, "PER-" + sin, sin);
        if (quien == null) {
            return Lectura.error("", "Codigo no reconocido");
        }
        if (!"1".equals(quien[2])) {
            return Lectura.error(quien[1], "Registro inactivo");
        }
        String hhmm = ahora.format(HHMM);
        String fecha = Formato.fecha(ahora.toLocalDate());
        String tipo = alumnos ? "A" : "P";
        List<String[]> turnos = filas(c, "SELECT h.id, h.hora_inicio, h.hora_fin, h.dias_semana, "
                + "coalesce(x.hora_entrada, ''), coalesce(x.hora_salida, ''), x.estado FROM horario h "
                + "LEFT JOIN asistencia x ON x.horario_id = h.id AND x.fecha = ? AND x.tipo = ? AND x.ref = ? "
                + "WHERE h.sede_id = ? AND h.id IN ("
                + (alumnos ? "SELECT horario_id FROM alumno WHERE id = ?"
                        : "SELECT horario_id FROM horario_profesor WHERE personal_id = ?") + ")",
                fecha, tipo, quien[0], sesion[0], quien[0]);
        if (turnos.isEmpty()) {
            return Lectura.error(quien[1], "No tiene horario en esta sede");
        }
        // Primero el que tiene la entrada abierta, luego el no marcado; entre iguales, el de inicio mas cercano.
        turnos.sort(Comparator.<String[]>comparingInt(t -> !t[5].isEmpty() ? 2 : t[4].isEmpty() ? 1 : 0)
                .thenComparingInt(t -> Math.abs(minutos(t[1]) - minutos(hhmm))));
        String[] turno = null;
        String bloqueo = null;
        for (String[] t : turnos) {
            String error = HorarioService.validarVentanaAsistencia(
                    new Horario(t[0], sesion[0], "", 0, t[1], t[2], null, t[3], 0), ahora.toLocalDateTime());
            if (error == null) {
                turno = t;
                break;
            }
            bloqueo = bloqueo == null ? error : bloqueo;
        }
        if (turno == null) {
            return new Lectura(false, "", quien[1], "FUERA_HORARIO", "", bloqueo);
        }
        String entrada = turno[4];
        if (entrada.isEmpty()) {
            String estado = estadoPorHora(turno[1], ahora.toLocalTime());
            ejecutar(c, "INSERT INTO asistencia (fecha, tipo, ref, horario_id, asistio, estado, hora_entrada, "
                    + "observaciones) VALUES (?, ?, ?, ?, 1, ?, ?, ?) ON CONFLICT(fecha, tipo, ref, horario_id) "
                    + "DO UPDATE SET asistio = 1, estado = excluded.estado, hora_entrada = excluded.hora_entrada, "
                    + "observaciones = CASE WHEN asistencia.observaciones = '' THEN excluded.observaciones "
                    + "ELSE asistencia.observaciones END", fecha, tipo, quien[0], turno[0], estado, hhmm, OBS_ESCANER);
            return new Lectura(true, "ENTRADA", quien[1], estado, hhmm, "Entrada registrada");
        }
        if (!turno[5].isEmpty()) {
            return new Lectura(false, "", quien[1], "COMPLETO", "",
                    "Jornada ya completada hoy (Entrada " + entrada + " - Salida " + turno[5] + ")");
        }
        int permanencia = minutos(hhmm) - minutos(entrada);
        if (permanencia < MINUTOS_ANTIRREBOTE) {
            return new Lectura(true, "DUPLICADO", quien[1], turno[6], entrada,
                    "Entrada ya registrada hace unos minutos (salida habilitada 10 min despues del ingreso)");
        }
        ejecutar(c, "UPDATE asistencia SET hora_salida = ?, minutos_trabajados = " + permanencia + ", "
                + "observaciones = CASE WHEN observaciones = '' THEN ? ELSE observaciones || ' - ' || ? END "
                + "WHERE fecha = ? AND tipo = ? AND ref = ? AND horario_id = ?",
                hhmm, OBS_SALIDA, OBS_SALIDA, fecha, tipo, quien[0], turno[0]);
        return new Lectura(true, "SALIDA", quien[1], "SALIDA", hhmm, "Salida registrada (Entrada: " + entrada + ")");
    }

    private static int minutos(String hhmm) {
        return LocalTime.parse(hhmm).toSecondOfDay() / 60;
    }

    private static void ejecutar(Connection c, String sql, String... parametros) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setString(i + 1, parametros[i]);
            }
            ps.executeUpdate();
        }
    }

    /** Primera fila de la consulta como textos, o {@code null}. */
    private static String[] fila(Connection c, String sql, String... parametros) throws SQLException {
        List<String[]> r = filas(c, sql, parametros);
        return r.isEmpty() ? null : r.get(0);
    }

    private static List<String[]> filas(Connection c, String sql, String... parametros) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setString(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<String[]> todas = new ArrayList<>();
                while (rs.next()) {
                    String[] r = new String[rs.getMetaData().getColumnCount()];
                    for (int i = 0; i < r.length; i++) {
                        r[i] = rs.getString(i + 1);
                    }
                    todas.add(r);
                }
                return todas;
            }
        }
    }
}
