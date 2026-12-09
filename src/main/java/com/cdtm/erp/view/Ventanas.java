package com.cdtm.erp.view;

import com.cdtm.erp.service.DatosCompartidos;
import com.cdtm.erp.service.Permisos;
import java.awt.Frame;
import java.awt.Rectangle;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JFrame;

/** Navegacion entre pantallas: una sola ventana abierta por modulo, todas conectadas a DatosCompartidos. */
public final class Ventanas {

    private static final Map<String, JFrame> ABIERTAS = new HashMap<String, JFrame>();
    private static JFrame menu;

    private Ventanas() {
    }

    /** Última ventana de módulo (o menú) mostrada por esta clase: es el "origen" de la siguiente navegación. */
    private static JFrame actual;

    /** Ventana desde la que se navega: la que tiene el foco o, si ninguna, la última mostrada. */
    private static JFrame origen() {
        JFrame foco = null;
        if (menu != null && menu.isDisplayable() && menu.isActive()) {
            foco = menu;
        }
        for (JFrame v : ABIERTAS.values()) {
            if (v.isDisplayable() && v.isActive()) {
                foco = v;
            }
        }
        if (foco != null) {
            return foco;
        }
        return actual != null && actual.isDisplayable() && actual.isShowing() ? actual : null;
    }

    /**
     * Muestra {@code destino} heredando el estado ({@code extendedState}) y los límites de {@code origen} antes de
     * hacerlo visible, y después cierra {@code origen}. Si destino y origen son la misma ventana solo la trae al frente.
     */
    private static void mostrar(JFrame destino, JFrame origen) {
        if (destino == origen) {
            destino.setVisible(true);
            destino.toFront();
            return;
        }
        if (origen == null && (destino.getExtendedState() & Frame.ICONIFIED) != 0) {
            destino.setState(Frame.NORMAL);
        }
        if (origen != null) {
            Rectangle lim = origen.getBounds();
            int estado = origen.getExtendedState();
            destino.setBounds(lim);
            destino.setExtendedState(estado);
        }
        destino.setVisible(true);
        destino.toFront();
        actual = destino;
        if (origen != null) {
            origen.dispose();
        }
    }

    private static void registrar(final String clave, final JFrame v) {
        ABIERTAS.put(clave, v);
        v.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                // windowClosed llega de forma asincrona: solo se quita si sigue siendo esta misma ventana.
                ABIERTAS.remove(clave, v);
            }
        });
    }

    /** Muestra el menú principal (lo crea si hace falta) heredando tamaño y estado de la ventana actual, que se cierra. */
    public static void mostrarMenu() {
        volverAlMenu(origen());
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

    /** Abre un módulo heredando tamaño y estado de la ventana actual, y cierra esa ventana. */
    public static JFrame abrirModulo(String clave) {
        return abrirModulo(clave, origen());
    }

    private static JFrame abrirModulo(String clave, JFrame desde) {
        if (!Permisos.puedeAbrir(clave)) {
            return null;
        }
        JFrame v = ABIERTAS.get(clave);
        if (v == null || !v.isDisplayable()) {
            v = crear(clave);
            if (v == null) {
                return null;
            }
            registrar(clave, v);
        }
        mostrar(v, desde);
        return v;
    }

    /** Abre la ficha de un alumno existente en Matriculas. */
    public static void abrirMatricula(String idAlumno) {
        if (!Permisos.puedeAbrir("mat")) {
            return;
        }
        JFrame desde = origen();
        JFrame previa = ABIERTAS.get("mat");
        Matricula m = new Matricula(idAlumno);
        registrar("mat", m);
        mostrar(m, desde);
        if (previa != null && previa != desde) {
            previa.dispose();
        }
    }

    /** Abre Matrículas en modo nueva matrícula, precargada desde un pre-registro web. */
    public static boolean abrirMatriculaPreRegistro(com.cdtm.erp.model.PreRegistro p) {
        if (!Permisos.puedeAbrir("mat")) {
            return false;
        }
        JFrame desde = origen();
        JFrame previa = ABIERTAS.get("mat");
        Matricula m = new Matricula();
        m.precargar(p);
        registrar("mat", m);
        mostrar(m, desde);
        if (previa != null && previa != desde) {
            previa.dispose();
        }
        return true;
    }

    /** Abre el directorio con filtros ya aplicados (estado: Activo/Incompleto, pago: Moroso). */
    public static void abrirDirectorio(String estado, String pago) {
        JFrame v = abrirModulo("dir");
        if (v instanceof RegistroAlumnos) {
            ((RegistroAlumnos) v).aplicarFiltros(estado, pago);
        }
    }

    /** Abre la toma de asistencias ya posicionada en la sede y el horario indicados (fecha de hoy). */
    public static void abrirAsistencia(String sedeId, String horarioId) {
        JFrame v = abrirModulo("asis");
        if (v instanceof Asistencia) {
            ((Asistencia) v).seleccionarHorario(sedeId, horarioId);
        }
    }

    /** Atajo del panel lateral: abre otro modulo en la misma posicion y tamano y cierra el actual. */
    public static void irA(String clave, JFrame desde) {
        abrirModulo(clave, desde);
    }

    /** Vuelve al menu principal con el mismo tamano y estado de la ventana actual, y cierra esa ventana. */
    public static void volverAlMenu(JFrame desde) {
        if (menu == null || !menu.isDisplayable()) {
            menu = new MenuPrincipal();
        }
        mostrar(menu, desde);
    }

    /** Gestión de cuentas: solo para administradores. */
    public static void gestionarUsuarios(JFrame actual) {
        if (DatosCompartidos.esAdmin()) {
            new GestionUsuariosDialog(actual).setVisible(true);
        }
    }

    /** Bitácora de auditoría de todas las PC: solo para administradores. */
    public static void verAuditoria(JFrame actual) {
        if (DatosCompartidos.esAdmin()) {
            new AuditoriaDialog(actual).setVisible(true);
        }
    }

    public static void cambiarClave(JFrame actual) {
        if (DatosCompartidos.haySesion()) {
            CambiarClaveDialog.mostrar(actual);
        }
    }

    public static void cerrarSesion() {
        com.cdtm.erp.service.PresenciaService.getInstance().detener();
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
        actual = null;
    }
}
