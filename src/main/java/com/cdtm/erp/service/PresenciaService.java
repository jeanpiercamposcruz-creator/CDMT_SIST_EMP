package com.cdtm.erp.service;

import com.cdtm.erp.config.ConexionDB;
import java.net.InetAddress;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.TreeSet;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.SwingUtilities;

/**
 * Presencia en tiempo real: cuántas computadoras tienen el ERP abierto.
 *
 * <p>Cada sesión de Login registra una fila en {@code sesiones_activas} (session_id, usuario, equipo,
 * ultimo_latido) y la renueva cada {@link #PERIODO_SEG} segundos desde un hilo daemon. Se consideran conectadas
 * las filas con latido de los últimos {@link #VIGENCIA_SEG} segundos. Al salir se borra la fila (botón Salir,
 * cierre del sistema o shutdown hook) para que el descuento sea inmediato en las demás PCs.
 *
 * <p>El session_id es único por proceso y se conserva al navegar entre módulos: {@link #iniciar} es idempotente.
 * La hora se toma del servidor en PostgreSQL para evitar desfases entre relojes de las PCs.
 */
public final class PresenciaService {

    static final int PERIODO_SEG = 8;
    static final int VIGENCIA_SEG = 25;
    /** Filas con más de este tiempo sin latido se purgan (PC apagada a la fuerza). */
    private static final int PURGA_SEG = 120;

    private static final PresenciaService INSTANCIA = new PresenciaService();

    private final List<Runnable> oyentes = new CopyOnWriteArrayList<>();
    private volatile List<String> equipos = Collections.emptyList();
    private volatile boolean tablaLista;
    /** Último error al consultar equipos; null si la última consulta fue bien. */
    private volatile String error;
    private String sessionId;
    private String usuario = "";
    private String equipo = "";
    private ScheduledExecutorService planificador;
    private Thread gancho;
    /** true cuando la sesión ya se cerró por la vía normal; el shutdown hook no repite el cierre. */
    private final AtomicBoolean sesionCerrada = new AtomicBoolean(true);

    private PresenciaService() {
    }

    public static PresenciaService getInstance() {
        return INSTANCIA;
    }

    /** Arranca la presencia de esta PC. Si ya hay una sesión activa no crea otra (sin conteo duplicado). */
    public synchronized void iniciar(String nombreUsuario) {
        if (sessionId != null) {
            return;
        }
        sessionId = UUID.randomUUID().toString();
        usuario = nombreUsuario == null ? "" : nombreUsuario;
        equipo = nombreEquipo();
        final String id = sessionId;
        sesionCerrada.set(false);
        equipos = conLocal(Collections.emptyList(), id); // al menos esta PC, sin esperar al primer latido
        notificar();

        planificador = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "presencia");
            t.setDaemon(true);
            return t;
        });
        planificador.scheduleWithFixedDelay(() -> latir(id), 0, PERIODO_SEG, TimeUnit.SECONDS);

        // Respaldo si la JVM termina sin pasar por Salir/X (apagado de Windows, Ctrl+C, taskkill sin /F).
        gancho = new Thread(() -> {
            if (sesionCerrada.compareAndSet(false, true)) {
                DatosCompartidos.cerrarSesion();
                borrarSesion();
            }
        }, "presencia-salida");
        try {
            Runtime.getRuntime().addShutdownHook(gancho);
        } catch (IllegalStateException ignorado) {
            gancho = null;
        }
    }

    /** Cierra la presencia: detiene el latido y borra la fila de inmediato. */
    public void detener() {
        ScheduledExecutorService ex;
        Thread g;
        synchronized (this) {
            if (sessionId == null) {
                return;
            }
            sesionCerrada.set(true);
            ex = planificador;
            planificador = null;
            g = gancho;
            gancho = null;
        }
        if (ex != null) {
            ex.shutdownNow();
        }
        borrarSesion();
        synchronized (this) {
            sessionId = null;
        }
        if (g != null) {
            try {
                Runtime.getRuntime().removeShutdownHook(g);
            } catch (IllegalStateException ignorado) {
                // JVM ya en cierre.
            }
        }
        equipos = Collections.emptyList();
        notificar();
    }

    /** Nombres de los equipos conectados (sin repetir), ordenados. */
    public List<String> getEquipos() {
        return equipos;
    }

    /** Fuerza un latido + lectura inmediata (badge del monitor y botón de sincronizar). */
    public void refrescar() {
        final String id;
        synchronized (this) {
            id = sessionId;
        }
        if (id != null) {
            Thread t = new Thread(() -> latir(id), "presencia-refresco");
            t.setDaemon(true);
            t.start();
        }
    }

    public String getError() {
        return error;
    }

    public int getConectados() {
        return equipos.size();
    }

    public void agregarOyente(Runnable r) {
        oyentes.add(r);
    }

    public void quitarOyente(Runnable r) {
        oyentes.remove(r);
    }

    // ------------------------------------------------------------------ interno

    private void latir(String id) {
        // La bitácora decide quién está conectado; un fallo del latido (p. ej. sesiones_activas con otro
        // esquema) no debe impedir leerla, así que se consulta aparte.
        List<String> latidos = null;
        String fallo = null;
        try {
            latidos = latidosVigentes(id);
        } catch (SQLException | RuntimeException ex) {
            System.err.println("Presencia (latido): " + ex.getMessage());
            fallo = "Error: " + ex.getMessage();
        }
        List<String> lista;
        try {
            lista = AuditoriaService.equiposConectados();
            if (latidos != null) {
                lista = conLatido(lista, latidos); // PC sin latido reciente = apagón / proceso matado
            }
            error = fallo;
        } catch (SQLException | RuntimeException ex) {
            System.err.println("Presencia (bitácora): " + ex.getMessage());
            error = "Error: " + ex.getMessage();
            // Sin bitácora: se usan los latidos, o el último conteo conocido si tampoco hay latidos.
            lista = latidos != null ? latidos : equipos;
        }
        equipos = Collections.unmodifiableList(conLocal(lista, id));
        notificar();
    }

    /** Renueva el latido de esta PC y devuelve los equipos con latido vigente. */
    private List<String> latidosVigentes(String id) throws SQLException {
        try (Connection c = ConexionDB.getConnection()) {
            asegurarTabla(c);
            boolean pg = ConexionDB.esPostgres();
            String ahora = pg ? "(extract(epoch from clock_timestamp()) * 1000)::bigint" : "?";
            long ms = System.currentTimeMillis();

            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO sesiones_activas (session_id, usuario, equipo, ultimo_latido) VALUES (?, ?, ?, "
                    + ahora + ") ON CONFLICT (session_id) DO UPDATE SET usuario = excluded.usuario, "
                    + "equipo = excluded.equipo, ultimo_latido = excluded.ultimo_latido")) {
                ps.setString(1, id);
                ps.setString(2, usuario);
                ps.setString(3, equipo);
                if (!pg) {
                    ps.setLong(4, ms);
                }
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "DELETE FROM sesiones_activas WHERE ultimo_latido < " + ahora + " - ?")) {
                int i = 1;
                if (!pg) {
                    ps.setLong(i++, ms);
                }
                ps.setLong(i, PURGA_SEG * 1000L);
                ps.executeUpdate();
            }
            TreeSet<String> nombres = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT equipo FROM sesiones_activas WHERE ultimo_latido >= " + ahora + " - ?")) {
                int i = 1;
                if (!pg) {
                    ps.setLong(i++, ms);
                }
                ps.setLong(i, VIGENCIA_SEG * 1000L);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        nombres.add(rs.getString(1));
                    }
                }
            }
            return new ArrayList<>(nombres);
        }
    }

    /** Deja solo las entradas "PC · ..." de la bitácora cuyo equipo tiene latido vigente. */
    static List<String> conLatido(List<String> bitacora, List<String> latidos) {
        TreeSet<String> vivos = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        vivos.addAll(latidos);
        List<String> r = new ArrayList<>();
        for (String x : bitacora) {
            int i = x.indexOf(" ·");
            if (vivos.contains(i < 0 ? x : x.substring(0, i))) {
                r.add(x);
            }
        }
        return r;
    }

    /** La PC local siempre figura mientras su sesión siga abierta (la bitácora se escribe en otro hilo). */
    private List<String> conLocal(List<String> lista, String id) {
        boolean abierta;
        synchronized (this) {
            abierta = id.equals(sessionId);
        }
        String pc = AuditoriaService.getPc();
        List<String> r = new ArrayList<>(lista);
        if (abierta && r.stream().noneMatch(x -> x.toLowerCase().startsWith(pc.toLowerCase() + " ·"))) {
            r.add(pc + " · " + usuario);
            r.sort(String.CASE_INSENSITIVE_ORDER);
        }
        return r;
    }

    private void borrarSesion() {
        String id;
        synchronized (this) {
            id = sessionId;
        }
        if (id == null) {
            return;
        }
        try (Connection c = ConexionDB.getConnection();
                PreparedStatement ps = c.prepareStatement("DELETE FROM sesiones_activas WHERE session_id = ?")) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException | RuntimeException ex) {
            System.err.println("Presencia (salida): " + ex.getMessage());
        }
    }

    /** Crea la tabla si falta (la app puede no tener permiso de DDL: entonces se usa la creada por script). */
    private void asegurarTabla(Connection c) {
        if (tablaLista) {
            return;
        }
        try (Statement st = c.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS sesiones_activas ("
                    + "session_id TEXT PRIMARY KEY, "
                    + "usuario TEXT NOT NULL DEFAULT '', "
                    + "equipo TEXT NOT NULL DEFAULT '', "
                    + "ultimo_latido BIGINT NOT NULL)");
        } catch (SQLException ex) {
            // Si ya existe y falta permiso de DDL, los INSERT posteriores funcionarán igual.
        }
        tablaLista = true;
    }

    private void notificar() {
        if (oyentes.isEmpty()) {
            return;
        }
        SwingUtilities.invokeLater(() -> {
            for (Runnable r : oyentes) {
                r.run();
            }
        });
    }

    private static String nombreEquipo() {
        try {
            String n = InetAddress.getLocalHost().getHostName();
            if (n != null && !n.trim().isEmpty()) {
                return n.trim();
            }
        } catch (Exception ignorado) {
            // se usa el valor de entorno
        }
        String env = System.getenv("COMPUTERNAME");
        return env == null || env.isEmpty() ? "EQUIPO" : env;
    }
}
