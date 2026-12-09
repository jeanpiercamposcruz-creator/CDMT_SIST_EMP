package com.cdtm.erp.service;

import com.cdtm.erp.config.ConexionDB;
import com.cdtm.erp.config.TransaccionBD;
import com.cdtm.erp.dao.AsistenciaDAO;
import com.cdtm.erp.dao.MovimientoCajaDAO;
import com.cdtm.erp.model.Asistencia;
import com.cdtm.erp.model.MovimientoCaja;
import com.cdtm.erp.model.Venta;
import java.io.IOException;
import java.lang.reflect.Type;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javax.swing.SwingUtilities;

/**
 * Resiliencia offline: caché JSON local de lectura ({@code %USERPROFILE%\.cdtm_erp\cache\}) y cola de
 * escrituras críticas ({@code pending_sync.json}: asistencias, cobros de caja, ventas POS y auditoría).
 * Un hilo cada 20 s comprueba la base y, al volver la conexión, sube la cola en orden cronológico.
 * Cada operación lleva un id único; se borra de la cola solo después de subirse con éxito.
 */
public final class OfflineSyncManager {

    public static final String ASISTENCIA = "ASISTENCIA";
    public static final String CAJA = "CAJA";
    public static final String VENTA = "VENTA";
    public static final String AUDITORIA = "AUDITORIA";

    public enum Estado { EN_LINEA, OFFLINE, SINCRONIZANDO }

    private static final long PERIODO_SEG = 20;
    private static final long CACHE_CADA_MS = 60_000;

    private static final Path RAIZ = Paths.get(System.getProperty("user.home"), ".cdtm_erp");
    private static final Path CACHE = RAIZ.resolve("cache");
    private static final Path COLA = RAIZ.resolve("pending_sync.json");
    private static final Path RECHAZADAS = RAIZ.resolve("pending_sync_rechazadas.json");

    private static final List<Runnable> OYENTES = new CopyOnWriteArrayList<>();
    private static final ScheduledExecutorService HILO = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "offline-sync");
        t.setDaemon(true);
        return t;
    });

    private static volatile boolean offline;
    private static volatile boolean sincronizando;
    private static volatile boolean iniciado;
    private static volatile long ultimoCache;
    private static int pendientes = -1;

    private OfflineSyncManager() {
    }

    /** Entrada de la cola; {@code payload} es el JSON del objeto a reenviar. */
    public static final class Operacion {
        public String id;
        public String tipo;
        public String fecha;
        public String payload;
        /** Motivo por el que la base rechazó la operación (solo en pending_sync_rechazadas.json). */
        public String error;
    }

    /** Contenedor de la cola en disco. */
    public static final class Cola {
        public List<Operacion> items = new ArrayList<>();
    }

    /** Asistencias de una misma acción (un QR o un guardado manual). */
    public static final class LoteAsistencias {
        public List<Asistencia> items = new ArrayList<>();
    }

    // ------------------------------------------------------------------ estado

    public static synchronized void iniciar() {
        if (iniciado) {
            return;
        }
        iniciado = true;
        HILO.scheduleWithFixedDelay(OfflineSyncManager::ciclo, PERIODO_SEG, PERIODO_SEG, TimeUnit.SECONDS);
    }

    public static boolean estaOffline() {
        return offline;
    }

    public static synchronized int pendientes() {
        if (pendientes < 0) {
            pendientes = leerCola().items.size();
        }
        return pendientes;
    }

    public static Estado estado() {
        if (sincronizando || (!offline && pendientes() > 0)) {
            return Estado.SINCRONIZANDO;
        }
        return offline ? Estado.OFFLINE : Estado.EN_LINEA;
    }

    public static void agregarOyente(Runnable r) {
        OYENTES.add(r);
    }

    public static void quitarOyente(Runnable r) {
        OYENTES.remove(r);
    }

    private static void avisar() {
        for (Runnable r : OYENTES) {
            SwingUtilities.invokeLater(r);
        }
    }

    /** {@code true} si la excepción indica que no hay red o la base no respondió (no un error de datos). */
    public static boolean esFalloDeRed(Throwable t) {
        for (int n = 0; t != null && n < 10; t = t.getCause(), n++) {
            String estado = t instanceof SQLException ? ((SQLException) t).getSQLState() : null;
            String nombre = t.getClass().getName();
            if (t instanceof IOException || t instanceof SocketTimeoutException
                    || (estado != null && (estado.startsWith("08") || estado.startsWith("57P")))
                    || nombre.contains("TransientConnection") || nombre.contains("NonTransientConnection")
                    || nombre.contains("ConnectException") || nombre.contains("UnknownHost")) {
                return true;
            }
        }
        return false;
    }

    /** Si el fallo es de red marca el modo offline; el resto de errores no lo cambia. */
    public static void avisarFallo(Throwable t) {
        if (esFalloDeRed(t) && !offline) {
            offline = true;
            avisar();
        }
    }

    // ------------------------------------------------------------------ cola

    public static synchronized void encolar(String tipo, Object payload) {
        Operacion op = new Operacion();
        op.id = UUID.randomUUID().toString();
        op.tipo = tipo;
        op.fecha = com.cdtm.erp.util.Formato.fechaHora(LocalDateTime.now());
        op.payload = JsonLocal.escribir(payload);
        Cola c = leerCola();
        c.items.add(op);
        guardarCola(c);
        avisar();
    }

    private static Cola leerCola() {
        try {
            if (Files.exists(COLA)) {
                Cola c = (Cola) JsonLocal.leer(new String(Files.readAllBytes(COLA), StandardCharsets.UTF_8),
                        Cola.class);
                if (c != null && c.items != null) {
                    return c;
                }
            }
        } catch (IOException | RuntimeException ex) {
            ex.printStackTrace();
        }
        return new Cola();
    }

    private static void guardarCola(Cola c) {
        escribirArchivo(COLA, JsonLocal.escribir(c));
        pendientes = c.items.size();
    }

    private static void escribirArchivo(Path destino, String contenido) {
        try {
            Files.createDirectories(destino.getParent());
            Path tmp = destino.resolveSibling(destino.getFileName() + ".tmp");
            Files.write(tmp, contenido.getBytes(StandardCharsets.UTF_8));
            Files.move(tmp, destino, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    // ------------------------------------------------------------------ caché de lectura

    /** Guarda la última lectura buena (como máximo una vez por minuto, es un volcado completo). */
    public static void guardarCache(String nombre, Object datos) {
        long ahora = System.currentTimeMillis();
        if (ahora - ultimoCache < CACHE_CADA_MS) {
            return;
        }
        ultimoCache = ahora;
        escribirArchivo(CACHE.resolve(nombre + ".json"), JsonLocal.escribir(datos));
    }

    /** Última lectura guardada, o {@code null} si no hay caché legible. */
    public static Object leerCache(String nombre, Type tipo) {
        try {
            Path p = CACHE.resolve(nombre + ".json");
            return Files.exists(p)
                    ? JsonLocal.leer(new String(Files.readAllBytes(p), StandardCharsets.UTF_8), tipo) : null;
        } catch (IOException | RuntimeException ex) {
            ex.printStackTrace();
            return null;
        }
    }

    // ------------------------------------------------------------------ sincronización

    /** Fuerza ya la comprobación y el envío de la cola (clic en la píldora). */
    public static void sincronizarAhora() {
        iniciar();
        HILO.execute(OfflineSyncManager::ciclo);
    }

    private static void ciclo() {
        if (sincronizando) {
            return;
        }
        try {
            ConexionDB.probarConexion();
        } catch (SQLException | RuntimeException ex) {
            if (!offline) {
                offline = true;
                avisar();
            }
            return;
        }
        boolean volvio = offline;
        offline = false;
        if (pendientes() == 0) {
            if (volvio) {
                avisar();
                SwingUtilities.invokeLater(Sincronizador::sincronizarEnSilencio);
            }
            return;
        }
        sincronizando = true;
        avisar();
        try {
            vaciarCola();
        } catch (Throwable t) { // nunca dejar la píldora colgada en "Sincronizando"
            t.printStackTrace();
        } finally {
            sincronizando = false;
            avisar();
        }
        SwingUtilities.invokeLater(Sincronizador::sincronizarEnSilencio);
    }

    /** Sube la cola en orden cronológico; se detiene al caer la red y aparta lo que la base rechaza. */
    private static void vaciarCola() {
        while (true) {
            Operacion op;
            synchronized (OfflineSyncManager.class) {
                List<Operacion> items = leerCola().items;
                if (items.isEmpty()) {
                    return;
                }
                op = items.get(0);
            }
            try {
                reproducir(op);
            } catch (SQLException | RuntimeException ex) {
                if (esFalloDeRed(ex)) {
                    offline = true;
                    return;
                }
                System.err.println("[offline-sync] " + op.tipo + " rechazada por la base: " + ex);
                ex.printStackTrace();
                op.error = String.valueOf(ex.getMessage());
                apartar(op);
                continue;
            }
            quitarPrimera(op);
        }
    }

    private static synchronized void quitarPrimera(Operacion op) {
        Cola c = leerCola();
        c.items.removeIf(o -> o.id.equals(op.id));
        guardarCola(c);
    }

    /** Operación que la base rechaza (p. ej. stock agotado): sale de la cola para no bloquear el resto. */
    private static synchronized void apartar(Operacion op) {
        Cola r = new Cola();
        try {
            if (Files.exists(RECHAZADAS)) {
                r = (Cola) JsonLocal.leer(new String(Files.readAllBytes(RECHAZADAS), StandardCharsets.UTF_8),
                        Cola.class);
            }
        } catch (IOException | RuntimeException ex) {
            r = new Cola();
        }
        r.items.add(op);
        escribirArchivo(RECHAZADAS, JsonLocal.escribir(r));
        quitarPrimera(op);
    }

    private static void reproducir(Operacion op) throws SQLException {
        switch (op.tipo) {
            case ASISTENCIA:
                new AsistenciaDAO().guardarVarias(
                        ((LoteAsistencias) JsonLocal.leer(op.payload, LoteAsistencias.class)).items);
                break;
            case CAJA:
                new MovimientoCajaDAO().insertar((MovimientoCaja) JsonLocal.leer(op.payload, MovimientoCaja.class));
                break;
            case VENTA:
                Venta v = (Venta) JsonLocal.leer(op.payload, Venta.class);
                TransaccionBD.ejecutar(conn -> {
                    DatosCompartidos.insertarVentaConCaja(conn, v);
                    return null;
                });
                AuditoriaService.registrar(v.getSedeId(), AuditoriaService.MOD_VENTAS, "Venta sincronizada",
                        "Comprobante asignado: " + v.getComprobanteCompleto() + " · S/ " + v.getTotal()
                        + " · " + v.getMedioPago());
                break;
            case AUDITORIA:
                AuditoriaService.insertar(
                        (AuditoriaService.Evento) JsonLocal.leer(op.payload, AuditoriaService.Evento.class));
                break;
            default:
                throw new IllegalStateException("Tipo de operación desconocido: " + op.tipo);
        }
    }
}
