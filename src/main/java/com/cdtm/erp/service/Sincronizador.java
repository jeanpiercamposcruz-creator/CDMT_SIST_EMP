package com.cdtm.erp.service;

import java.awt.Dialog;
import java.awt.Window;
import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutionException;
import javax.swing.JOptionPane;
import javax.swing.SwingWorker;
import javax.swing.Timer;

/**
 * Trae en segundo plano los cambios hechos desde otros equipos. La lectura corre en un
 * {@link SwingWorker}; las listas se reemplazan en el hilo de Swing, nunca con un diálogo modal
 * abierto (quien lo abrió todavía tiene en la mano objetos de esas listas).
 * Todos sus métodos deben llamarse desde el hilo de Swing.
 */
public final class Sincronizador {

    /** Separación mínima entre dos recargas automáticas. */
    private static final long PAUSA_AUTOMATICA_MS = 3000;

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final List<Runnable> OYENTES = new CopyOnWriteArrayList<>();

    private static boolean enCurso = false;
    private static boolean pedidaPorUsuario = false;
    private static boolean repetirAlTerminar = false;
    private static long ultimoIntento = 0;
    private static String estado = "";

    private Sincronizador() {
    }

    /**
     * @param manual {@code true} si la pidió el usuario: no espera la pausa mínima y avisa si falla.
     */
    public static void sincronizar(boolean manual) {
        pedidaPorUsuario |= manual;
        if (enCurso || (!manual && System.currentTimeMillis() - ultimoIntento < PAUSA_AUTOMATICA_MS)) {
            return;
        }
        enCurso = true;
        publicar("Sincronizando\u2026");
        leer();
    }

    /**
     * Pide una lectura sin esperar la pausa mínima y sin avisos si falla; la usan las automatizaciones que
     * escriben en la base. Si ya hay una lectura en curso (que pudo empezar antes del cambio), se repite
     * apenas termine para no dejar datos viejos en memoria.
     */
    public static void sincronizarEnSilencio() {
        if (enCurso) {
            repetirAlTerminar = true;
            return;
        }
        enCurso = true;
        publicar("Sincronizando…");
        leer();
    }

    public static boolean enCurso() {
        return enCurso;
    }

    /** Texto del indicador: última actualización o motivo del fallo. */
    public static String estado() {
        return estado;
    }

    public static void agregarOyente(Runnable r) {
        OYENTES.add(r);
    }

    public static void quitarOyente(Runnable r) {
        OYENTES.remove(r);
    }

    private static void leer() {
        final long versionInicial = DatosCompartidos.version();
        new SwingWorker<DatosCompartidos.Instantanea, Void>() {
            @Override
            protected DatosCompartidos.Instantanea doInBackground() throws SQLException {
                return DatosCompartidos.leerDesdeBD();
            }

            @Override
            protected void done() {
                try {
                    entregar(get(), versionInicial);
                } catch (ExecutionException ex) {
                    fallar(ex.getCause());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    fallar(ex);
                }
            }
        }.execute();
    }

    private static void entregar(DatosCompartidos.Instantanea datos, long versionInicial) {
        if (hayDialogoModal()) {
            esperarDialogo();
        } else if (versionInicial != DatosCompartidos.version()) {
            // Se guardó algo mientras se leía: esta copia ya es vieja.
            leer();
        } else {
            boolean cambio;
            try {
                cambio = DatosCompartidos.aplicarSiCambio(datos);
            } catch (RuntimeException ex) {
                fallar(ex);
                return;
            }
            terminar((cambio ? "Datos actualizados " : "Al d\u00eda ") + LocalTime.now().format(HORA));
        }
    }

    /** Cuando se cierra el diálogo se vuelve a leer, para no instalar datos atrasados. */
    private static void esperarDialogo() {
        Timer espera = new Timer(500, null);
        espera.addActionListener(e -> {
            if (!hayDialogoModal()) {
                espera.stop();
                leer();
            }
        });
        espera.start();
    }

    private static boolean hayDialogoModal() {
        for (Window w : Window.getWindows()) {
            if (w instanceof Dialog && ((Dialog) w).isModal() && w.isShowing()) {
                return true;
            }
        }
        return false;
    }

    private static void fallar(Throwable causa) {
        causa.printStackTrace();
        boolean avisar = pedidaPorUsuario;
        terminar("No se pudo sincronizar " + LocalTime.now().format(HORA));
        if (avisar) {
            com.cdtm.erp.ui.ModernDialog.message(null, "No se pudieron traer los datos:\n" + causa.getMessage(),
                    "Sincronizar", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void terminar(String texto) {
        enCurso = false;
        pedidaPorUsuario = false;
        ultimoIntento = System.currentTimeMillis();
        publicar(texto);
        if (repetirAlTerminar) {
            repetirAlTerminar = false;
            sincronizarEnSilencio();
        }
    }

    private static void publicar(String texto) {
        estado = texto;
        OYENTES.forEach(Runnable::run);
    }
}
