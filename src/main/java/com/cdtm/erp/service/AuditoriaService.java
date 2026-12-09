package com.cdtm.erp.service;

import com.cdtm.erp.config.ConexionDB;
import java.net.InetAddress;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Bitácora de auditoría multi-PC en la tabla {@code auditoria_eventos}. Registrar nunca bloquea ni rompe
 * la interfaz: la escritura corre en un hilo aparte y, si la base no responde, el evento pasa a la cola
 * offline ({@link OfflineSyncManager}) y se sube al volver la conexión.
 */
public final class AuditoriaService {

    public static final String MOD_SESION = "Sesión";
    public static final String MOD_CAJA = "Caja";
    public static final String MOD_VENTAS = "Ventas";
    public static final String MOD_MATRICULA = "Matrícula";
    public static final String MOD_ALUMNOS = "Alumnos";
    public static final String MOD_PERSONAL = "Personal";
    public static final String MOD_ASISTENCIA = "Asistencia";

    private static final ExecutorService HILO = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "auditoria");
        t.setDaemon(true);
        return t;
    });
    private static final String PC = nombrePc();
    private static volatile boolean tablaLista;
    /** Nombre con el que se ve la tabla: en Supabase puede estar en "public" aunque la app use el esquema cdtm. */
    private static volatile String tabla = "auditoria_eventos";

    private AuditoriaService() {
    }

    /** Fila de la bitácora; campos públicos porque también se serializa a la cola offline. */
    public static final class Evento {
        public String opId;
        public String fechaHora;
        public String usuarioEmail;
        public String rol;
        public String nombrePc;
        public String sede;
        public String modulo;
        public String accion;
        public String detalle;
    }

    public static void registrar(String modulo, String accion, String detalle) {
        registrar("-", modulo, accion, detalle);
    }

    public static void registrar(String sede, String modulo, String accion, String detalle) {
        final Evento e = evento(sede, modulo, accion, detalle);
        HILO.execute(() -> guardar(e));
    }

    /** Igual que {@link #registrar} pero espera la escritura: para salir de la app sin perder el evento. */
    public static void registrarAhora(String modulo, String accion, String detalle) {
        guardar(evento("-", modulo, accion, detalle));
    }

    private static void guardar(Evento e) {
        try {
            if (OfflineSyncManager.estaOffline()) {
                OfflineSyncManager.encolar(OfflineSyncManager.AUDITORIA, e);
            } else {
                insertar(e);
            }
        } catch (SQLException | RuntimeException ex) {
            OfflineSyncManager.avisarFallo(ex);
            OfflineSyncManager.encolar(OfflineSyncManager.AUDITORIA, e);
        }
    }

    private static Evento evento(String sede, String modulo, String accion, String detalle) {
        final Evento e = new Evento();
        e.opId = UUID.randomUUID().toString();
        e.fechaHora = com.cdtm.erp.util.Formato.fechaHora(LocalDateTime.now());
        e.usuarioEmail = DatosCompartidos.getEmailSesion();
        e.rol = DatosCompartidos.getRolSesion();
        e.nombrePc = PC;
        e.sede = sede == null || sede.isEmpty() ? "-" : sede;
        e.modulo = modulo;
        e.accion = accion;
        e.detalle = detalle == null ? "" : detalle;
        return e;
    }

    /** Inserta el evento; es idempotente por {@code op_id}, así que la cola puede reintentar sin duplicar. */
    public static void insertar(Evento e) throws SQLException {
        asegurarTabla();
        String sql = "INSERT INTO " + tabla + " (op_id, fecha_hora, usuario_email, rol, nombre_pc, sede, "
                + "modulo, accion, detalle) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) ON CONFLICT (op_id) DO NOTHING";
        try (Connection conn = ConexionDB.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, e.opId);
            ps.setString(2, e.fechaHora);
            ps.setString(3, e.usuarioEmail);
            ps.setString(4, e.rol);
            ps.setString(5, e.nombrePc);
            ps.setString(6, e.sede);
            ps.setString(7, e.modulo);
            ps.setString(8, e.accion);
            ps.setString(9, e.detalle);
            ps.executeUpdate();
        }
    }

    /** Filtros vacíos o {@code null} no filtran; el usuario busca por coincidencia parcial. */
    public static List<Evento> listar(LocalDate desde, LocalDate hasta, String sede, String modulo,
            String usuario) throws SQLException {
        asegurarTabla();
        String orden = ConexionDB.fechaOrdenTexto("fecha_hora");
        StringBuilder sql = new StringBuilder("SELECT id, op_id, fecha_hora, usuario_email, rol, nombre_pc, sede, "
                + "modulo, accion, detalle, " + orden + " AS orden FROM " + tabla + " WHERE 1 = 1");
        List<String> params = new ArrayList<>();
        if (desde != null) {
            sql.append(" AND ").append(orden).append(" >= ?");
            params.add(desde + " 00:00:00");
        }
        if (hasta != null) {
            sql.append(" AND ").append(orden).append(" <= ?");
            params.add(hasta + " 23:59:59");
        }
        if (sede != null && !sede.isEmpty()) {
            sql.append(" AND sede = ?");
            params.add(sede);
        }
        if (modulo != null && !modulo.isEmpty()) {
            sql.append(" AND modulo = ?");
            params.add(modulo);
        }
        if (usuario != null && !usuario.trim().isEmpty()) {
            sql.append(" AND LOWER(usuario_email) LIKE ?");
            params.add("%" + usuario.trim().toLowerCase() + "%");
        }
        // Los 5000 más recientes, mostrados en orden cronológico: el primero arriba, el último abajo.
        sql.insert(0, "SELECT op_id, fecha_hora, usuario_email, rol, nombre_pc, sede, modulo, accion, detalle FROM (")
                .append(" ORDER BY orden DESC, id DESC LIMIT 5000) t ORDER BY orden ASC, id ASC");
        List<Evento> r = new ArrayList<>();
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Evento e = new Evento();
                    e.opId = rs.getString(1);
                    e.fechaHora = rs.getString(2);
                    e.usuarioEmail = rs.getString(3);
                    e.rol = rs.getString(4);
                    e.nombrePc = rs.getString(5);
                    e.sede = rs.getString(6);
                    e.modulo = rs.getString(7);
                    e.accion = rs.getString(8);
                    e.detalle = rs.getString(9);
                    r.add(e);
                }
            }
        }
        return r;
    }

    /**
     * Equipos conectados según la bitácora (misma tabla/conexión que la ventana de auditoría): eventos de
     * sesión de HOY (fecha local, sin NOW() del servidor), recorridos de más antiguo a más nuevo; el último
     * estado de cada PC decide ("inicio" = conectado, "cierre" = desconectado). Devuelve "PC · usuario · desde HH:mm".
     */
    public static List<String> equiposConectados() throws SQLException {
        asegurarTabla();
        java.util.Map<String, String> conectados = new java.util.LinkedHashMap<>();
        String sql = "SELECT fecha_hora, usuario_email, nombre_pc, modulo, accion FROM " + tabla
                + " WHERE " + ConexionDB.fechaOrdenTexto("fecha_hora") + " >= ? ORDER BY "
                + ConexionDB.fechaOrdenTexto("fecha_hora") + " ASC, id ASC";
        try (Connection conn = ConexionDB.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, LocalDate.now() + " 00:00:00");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String pc = rs.getString(3);
                    if (pc == null || !normal(rs.getString(4)).contains("ses")) {
                        continue;
                    }
                    String accion = normal(rs.getString(5));
                    if (accion.startsWith("inicio")) {
                        String f = rs.getString(1);
                        conectados.put(pc, pc + " · " + rs.getString(2) + " · desde "
                                + (f != null && f.length() >= 16 ? f.substring(11, 16) : "--:--"));
                    } else if (accion.startsWith("cierre")) {
                        conectados.remove(pc);
                    }
                }
            }
        }
        // La PC local la añade PresenciaService.conLocal (la bitácora se escribe en otro hilo).
        return new ArrayList<>(conectados.values());
    }

    /** Minúsculas sin tildes, para no depender de "Sesión" vs "Sesion". */
    private static String normal(String t) {
        return t == null ? "" : java.text.Normalizer.normalize(t, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase();
    }

    public static String getPc() {
        return PC;
    }

    /** Crea la tabla si falta (mismo SQL que database/auditoria_eventos.sql, sin tocar schema.sql). */
    private static synchronized void asegurarTabla() throws SQLException {
        if (tablaLista) {
            return;
        }
        if (ConexionDB.esPostgres()) {
            // La tabla vive en public; el usuario JDBC no tiene permisos sobre el esquema cdtm.
            tabla = "public.auditoria_eventos";
            tablaLista = true;
            return;
        }
        String id = ConexionDB.esPostgres() ? "BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY"
                : "INTEGER PRIMARY KEY AUTOINCREMENT";
        try (Connection conn = ConexionDB.getConnection(); Statement st = conn.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS auditoria_eventos (id " + id + ", "
                    + "op_id TEXT NOT NULL UNIQUE, fecha_hora TEXT NOT NULL, usuario_email TEXT NOT NULL DEFAULT '', "
                    + "rol TEXT NOT NULL DEFAULT '', nombre_pc TEXT NOT NULL DEFAULT '', "
                    + "sede TEXT NOT NULL DEFAULT '-', modulo TEXT NOT NULL, accion TEXT NOT NULL, "
                    + "detalle TEXT NOT NULL DEFAULT '')");
            st.execute("CREATE INDEX IF NOT EXISTS idx_auditoria_fecha ON auditoria_eventos (fecha_hora)");
        }
        tablaLista = true;
    }

    private static String nombrePc() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (java.io.IOException ex) {
            String n = System.getenv("COMPUTERNAME");
            return n == null ? "desconocida" : n;
        }
    }
}
