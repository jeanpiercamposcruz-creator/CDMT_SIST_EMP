package com.cdtm.erp.util;

import com.cdtm.erp.service.Permisos;
import com.cdtm.erp.view.Ventanas;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * Panel lateral de atajos: aparece a la izquierda de todos los modulos para saltar de uno a otro sin volver al menu.
 * Empieza replegado (solo iconos); el boton de las tres rayas lo expande y la preferencia se recuerda.
 */
public final class PanelLateral extends JPanel {

    static final int ANCHO_REPLEGADO = 60;
    static final int ANCHO_EXPANDIDO = 232;
    private static boolean expandido = false;

    /** clave, titulo, icono (SVG de /icons, ver {@link IconoSvg}). */
    private static final String[][] ITEMS = {
        {"menu", "Inicio", "inicio"},
        {"sedes", "Sedes y Alquileres", "sedes"},
        {"personal", "Personal y Planillas", "personal"},
        {"horarios", "Horarios y Categor\u00edas", "calendario"},
        {"mat", "Matr\u00edculas y Alumnos", "matricula"},
        {"dir", "Directorio de Alumnos", "directorio"},
        {"asis", "Toma de Asistencias", "asistencia"},
        {"kits", "Ventas de Indumentaria", "indumentaria"},
        {"caja", "Caja Chica y Finanzas", "caja"},
        {"ger", "Dashboard Gerencial", "dashboard"}};

    /** Clave interna del botón de mensajería (no es un módulo: abre el panel flotante). */
    private static final String CLAVE_MENSAJES = "#mensajes";
    /** Clave interna del botón de pre-registro web (abre la bandeja de solicitudes de padres). */
    private static final String CLAVE_PREREG = "#prereg";

    private final JFrame ventana;
    private final String claveActiva;
    private final Runnable alMensajes;
    private int insigniaMensajes;
    private boolean mensajesAbierto;
    private int insigniaPrereg;
    private boolean ayudaPrereg;

    private PanelLateral(JFrame ventana, Runnable alMensajes) {
        this.ventana = ventana;
        this.alMensajes = alMensajes;
        this.claveActiva = claveDe(ventana);
        setBackground(new Color(0x0A2619));
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        reconstruir();
    }

    private static String claveDe(JFrame f) {
        switch (f.getClass().getSimpleName()) {
            case "Sedes":
                return "sedes";
            case "Personal":
                return "personal";
            case "Horarios":
                return "horarios";
            case "Matricula":
                return "mat";
            case "RegistroAlumnos":
                return "dir";
            case "Asistencia":
                return "asis";
            case "VentasIndumentaria":
                return "kits";
            case "CajaChica":
                return "caja";
            case "DashboardGerencial":
                return "ger";
            case "MenuPrincipal":
                return "menu";
            default:
                return "";
        }
    }

    private void reconstruir() {
        removeAll();
        add(new Elemento(null, "", null));
        for (String[] it : ITEMS) {
            if ("menu".equals(it[0]) || Permisos.puedeAbrir(it[0])) {
                add(new Elemento(it[0], it[1], it[2]));
            }
        }
        add(javax.swing.Box.createVerticalGlue());
        if (Permisos.puedeAbrir("mat")) {
            add(new Elemento(CLAVE_PREREG, "Pre-registro (QR padres)", "matricula"));
        }
        if (alMensajes != null) {
            add(new Elemento(CLAVE_MENSAJES, "Mensajes a apoderados", "mensajes"));
            add(javax.swing.Box.createVerticalStrut(8));
        }
        setPreferredSize(new Dimension(expandido ? ANCHO_EXPANDIDO : ANCHO_REPLEGADO, 10));
        revalidate();
        repaint();
    }

    /** Envuelve el contenido de la ventana con el panel lateral. Debe llamarse antes de mostrarla. */
    public static void instalar(JFrame f) {
        instalar(f, null);
    }

    /**
     * Igual que {@link #instalar(JFrame)}; si {@code alMensajes} no es nulo añade al pie el botón de mensajería
     * (icono de chat con insignia de pendientes) que ejecuta esa acción. Devuelve el panel para actualizar la insignia.
     */
    public static PanelLateral instalar(JFrame f, Runnable alMensajes) {
        Container original = f.getContentPane();
        JPanel envoltura = new JPanel(new BorderLayout());
        PanelLateral panel = new PanelLateral(f, alMensajes);
        envoltura.add(panel, BorderLayout.WEST);
        envoltura.add(original, BorderLayout.CENTER);
        f.setContentPane(envoltura);
        f.pack();
        f.setLocationRelativeTo(null);
        return panel;
    }

    /** Número que muestra la insignia roja del botón de mensajería (0 la oculta). */
    public void setInsigniaMensajes(int n) {
        if (n != insigniaMensajes) {
            insigniaMensajes = n;
            repaint();
        }
    }

    /** Pendientes del pre-registro web; {@code ayuda} pinta la insignia naranja (algún padre pidió ayuda). */
    public void setInsigniaPreRegistro(int n, boolean ayuda) {
        if (n != insigniaPrereg || ayuda != ayudaPrereg) {
            insigniaPrereg = n;
            ayudaPrereg = ayuda;
            repaint();
        }
    }

    /** Resalta el botón de mensajería mientras el panel flotante está abierto. */
    public void setMensajesAbierto(boolean abierto) {
        if (abierto != mensajesAbierto) {
            mensajesAbierto = abierto;
            repaint();
        }
    }

    private void alternar() {
        expandido = !expandido;
        int delta = ANCHO_EXPANDIDO - ANCHO_REPLEGADO;
        int pantalla = Toolkit.getDefaultToolkit().getScreenSize().width;
        int nuevo = ventana.getWidth() + (expandido ? delta : -delta);
        if ((ventana.getExtendedState() & JFrame.MAXIMIZED_BOTH) == 0) {
            ventana.setSize(Math.max(1100, Math.min(pantalla, nuevo)), ventana.getHeight());
        }
        reconstruir();
    }

    /** Una fila del panel: el boton de menu (clave nula) o un modulo. */
    private final class Elemento extends JComponent {

        private final String clave;
        private final String titulo;
        private final String icono;
        private boolean encima;

        Elemento(String clave, String titulo, String icono) {
            this.clave = clave;
            this.titulo = titulo;
            this.icono = icono;
            setPreferredSize(new Dimension(10, 46));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(clave == null ? (expandido ? "Replegar panel" : "Expandir panel") : titulo);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    encima = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    encima = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    pulsado();
                }
            });
        }

        private void pulsado() {
            if (clave == null) {
                alternar();
            } else if (CLAVE_MENSAJES.equals(clave)) {
                alMensajes.run();
            } else if (CLAVE_PREREG.equals(clave)) {
                com.cdtm.erp.view.PreRegistroDialog.abrir(ventana);
            } else if (clave.equals(claveActiva)) {
                return;
            } else if ("menu".equals(clave)) {
                Ventanas.volverAlMenu(ventana);
            } else {
                Ventanas.irA(clave, ventana);
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            boolean esMensajes = CLAVE_MENSAJES.equals(clave);
            boolean activo = esMensajes ? mensajesAbierto : clave != null && clave.equals(claveActiva);
            if (activo || encima) {
                g2.setColor(activo ? new Color(0x14633F) : new Color(255, 255, 255, 22));
                g2.fillRoundRect(6, 3, w - 12, h - 6, 10, 10);
                if (activo) {
                    g2.setColor(new Color(0x34B37A));
                    g2.setStroke(new BasicStroke(1.4f));
                    g2.drawRoundRect(6, 3, w - 13, h - 7, 10, 10);
                }
            }
            int x = 18;
            int cy = h / 2;
            if (clave == null) {
                g2.setColor(new Color(0xE8EFE9));
                g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                for (int i = -1; i <= 1; i++) {
                    g2.drawLine(x, cy + i * 6, x + 20, cy + i * 6);
                }
                if (expandido) {
                    g2.setFont(Estilo.negrita(13));
                    g2.setColor(new Color(0xA9BBB0));
                    g2.drawString("ATAJOS", x + 34, cy + 5);
                }
            } else {
                if (icono != null) {
                    Color ci = activo || encima ? Color.WHITE : new Color(0xC9D6CD);
                    IconoSvg.de(icono).pintar(g2, x - 1, cy - 11, 22, ci);
                }
                if (esMensajes && insigniaMensajes > 0) {
                    pintarInsignia(g2, x + 20, cy - 11, insigniaMensajes, new Color(0xE5484D));
                }
                if (CLAVE_PREREG.equals(clave) && insigniaPrereg > 0) {
                    pintarInsignia(g2, x + 20, cy - 11, insigniaPrereg, ayudaPrereg ? new Color(0xF59E0B) : new Color(0xE5484D));
                }
                if (expandido) {
                    g2.setFont(Estilo.negrita(13));
                    g2.setColor(activo ? Color.WHITE : new Color(0xC9D6CD));
                    g2.drawString(titulo, x + 34, cy + 5);
                }
            }
            g2.dispose();
        }

        /** Círculo rojo con el número de pendientes (99+ como máximo) anclado a la esquina del icono. */
        private void pintarInsignia(Graphics2D g2, int cx, int cy, int n, Color fondo) {
            String txt = n > 99 ? "99+" : String.valueOf(n);
            g2.setFont(Estilo.negrita(10f));
            java.awt.FontMetrics fm = g2.getFontMetrics();
            int w = Math.max(17, fm.stringWidth(txt) + 9);
            int h = 17;
            int x0 = cx - w / 2;
            int y0 = cy - h / 2;
            g2.setColor(new Color(0x0A2619));
            g2.fillRoundRect(x0 - 2, y0 - 2, w + 4, h + 4, h + 4, h + 4);
            g2.setColor(fondo);
            g2.fillRoundRect(x0, y0, w, h, h, h);
            g2.setColor(Color.WHITE);
            g2.drawString(txt, x0 + (w - fm.stringWidth(txt)) / 2, y0 + (h + fm.getAscent() - fm.getDescent()) / 2);
        }
    }
}
