package com.cdtm.erp.view;

import com.cdtm.erp.service.DatosCompartidos;
import java.awt.Frame;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JFrame;

/** Navegacion entre pantallas: una sola ventana abierta por modulo, todas conectadas a DatosCompartidos. */
public final class Ventanas {

    private static final Map<String, JFrame> ABIERTAS = new HashMap<String, JFrame>();
    private static JFrame menu;

    private Ventanas() {
    }

    public static void mostrarMenu() {
        if (menu == null || !menu.isDisplayable()) {
            menu = new MenuPrincipal();
        }
        menu.setVisible(true);
        menu.setState(Frame.NORMAL);
        menu.toFront();
    }

    public static void iniciar() {
        mostrarMenu();
    }

    private static JFrame crear(String clave) {
        switch (clave) {
            case "sedes":
                return new Sedes();
            case "personal":
                return new Personal();
            case "horarios":
                return new Horarios();
            case "mat":
                return new Matricula();
            case "dir":
                return new RegistroAlumnos();
            case "asis":
                return new Asistencia();
            case "kits":
                return new VentasIndumentaria();
            case "caja":
                return new CajaChica();
            case "ger":
                return new DashboardGerencial();
            default:
                return null;
        }
    }

    public static JFrame abrirModulo(final String clave) {
        JFrame v = ABIERTAS.get(clave);
        if (v == null || !v.isDisplayable()) {
            v = crear(clave);
            if (v == null) {
                return null;
            }
            ABIERTAS.put(clave, v);
            v.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosed(java.awt.event.WindowEvent e) {
                    ABIERTAS.remove(clave);
                }
            });
        }
        v.setVisible(true);
        v.setState(Frame.NORMAL);
        v.toFront();
        return v;
    }

    /** Abre la ficha de un alumno existente en Matriculas. */
    public static void abrirMatricula(String idAlumno) {
        JFrame v = ABIERTAS.get("mat");
        if (v != null) {
            v.dispose();
        }
        final Matricula m = new Matricula(idAlumno);
        ABIERTAS.put("mat", m);
        m.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                ABIERTAS.remove("mat");
            }
        });
        m.setVisible(true);
        m.toFront();
    }

    /** Abre el directorio con filtros ya aplicados (estado: Activo/Incompleto, pago: Moroso). */
    public static void abrirDirectorio(String estado, String pago) {
        JFrame v = abrirModulo("dir");
        if (v instanceof RegistroAlumnos) {
            ((RegistroAlumnos) v).aplicarFiltros(estado, pago);
        }
    }

    /** Atajo del panel lateral: abre otro modulo en la misma posicion y tamano y cierra el actual. */
    public static void irA(String clave, JFrame actual) {
        java.awt.Rectangle lim = actual == null ? null : actual.getBounds();
        int estado = actual == null ? Frame.NORMAL : actual.getExtendedState();
        JFrame v = abrirModulo(clave);
        if (v == null || v == actual) {
            return;
        }
        if (lim != null) {
            v.setExtendedState(estado);
            if ((estado & Frame.MAXIMIZED_BOTH) == 0) {
                v.setBounds(lim);
            }
        }
        if (actual != null) {
            actual.dispose();
        }
    }

    public static void volverAlMenu(JFrame actual) {
        if (actual != null) {
            actual.dispose();
        }
        mostrarMenu();
    }

    public static void cerrarSesion() {
        DatosCompartidos.cerrarSesion();
        Login l = new Login();
        l.setVisible(true);
        for (Frame f : Frame.getFrames()) {
            if (f != l && f.isDisplayable()) {
                f.dispose();
            }
        }
        ABIERTAS.clear();
        menu = null;
    }
}
