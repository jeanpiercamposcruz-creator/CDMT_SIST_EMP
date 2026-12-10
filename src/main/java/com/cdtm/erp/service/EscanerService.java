package com.cdtm.erp.service;

import com.cdtm.erp.util.Formato;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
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
        public final String nombre;
        public final String estado;
        public final String hora;
        public final String mensaje;

        private Lectura(boolean ok, String nombre, String estado, String hora, String mensaje) {
            this.ok = ok;
            this.nombre = nombre;
            this.estado = estado;
            this.hora = hora;
            this.mensaje = mensaje;
        }

        private static Lectura error(String nombre, String mensaje) {
            return new Lectura(false, nombre, "", "", mensaje);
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
        // shortcut: en SQLite el turno del personal se elige solo por cercania de hora; la RPC prioriza el dia.
        String[] turno = alumnos
                ? fila(c, "SELECT h.id, h.hora_inicio FROM alumno a JOIN horario h ON h.id = a.horario_id "
                        + "WHERE a.id = ? AND h.sede_id = ?", quien[0], sesion[0])
                : fila(c, "SELECT h.id, h.hora_inicio FROM horario_profesor hp JOIN horario h ON h.id = hp.horario_id "
                        + "WHERE hp.personal_id = ? AND h.sede_id = ? "
                        + "ORDER BY abs(strftime('%s', h.hora_inicio) - strftime('%s', ?))", quien[0], sesion[0], hhmm);
        if (turno == null) {
            return Lectura.error(quien[1], "No tiene horario en esta sede");
        }
        String estado = estadoPorHora(turno[1], ahora.toLocalTime());
        String fecha = Formato.fecha(ahora.toLocalDate());
        String tipo = alumnos ? "A" : "P";
        int cambios;
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO asistencia "
                + "(fecha, tipo, ref, horario_id, asistio, estado, hora_entrada, observaciones) "
                + "VALUES (?, ?, ?, ?, 1, ?, ?, ?) ON CONFLICT(fecha, tipo, ref, horario_id) DO UPDATE SET "
                + "asistio = 1, estado = excluded.estado, hora_entrada = excluded.hora_entrada, "
                + "observaciones = CASE WHEN asistencia.observaciones = '' THEN excluded.observaciones "
                + "ELSE asistencia.observaciones END WHERE asistencia.estado NOT IN ('Presente', 'Tardanza')")) {
            String[] valores = {fecha, tipo, quien[0], turno[0], estado, hhmm, OBS_ESCANER};
            for (int i = 0; i < valores.length; i++) {
                ps.setString(i + 1, valores[i]);
            }
            cambios = ps.executeUpdate();
        }
        if (cambios == 0) {
            String[] previa = fila(c, "SELECT estado, hora_entrada FROM asistencia "
                    + "WHERE fecha = ? AND tipo = ? AND ref = ? AND horario_id = ?", fecha, tipo, quien[0], turno[0]);
            return new Lectura(true, quien[1], previa[0], previa[1], "Ya estaba registrado");
        }
        return new Lectura(true, quien[1], estado, hhmm, "Asistencia registrada");
    }

    /** Primera fila de la consulta como textos, o {@code null}. */
    private static String[] fila(Connection c, String sql, String... parametros) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setString(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                String[] r = new String[rs.getMetaData().getColumnCount()];
                for (int i = 0; i < r.length; i++) {
                    r[i] = rs.getString(i + 1);
                }
                return r;
            }
        }
    }
}
