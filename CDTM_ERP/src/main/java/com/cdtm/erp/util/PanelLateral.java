package com.cdtm.erp.util;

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
import javax.swing.ImageIcon;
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

    /** clave, titulo, icono (mini_*.png del paquete recursos). */
    private static final String[][] ITEMS = {
        {"menu", "Inicio", "app"},
        {"sedes", "Sedes y Alquileres", "sedes"},
        {"personal", "Personal y Planillas", "personal"},
        {"horarios", "Horarios y Categor\u00edas", "horarios"},
        {"mat", "Matr\u00edculas y Alumnos", "mat"},
        {"dir", "Directorio de Alumnos", "dir"},
        {"asis", "Toma de Asistencias", "asis"},
        {"kits", "Ventas de Indumentaria", "kits"},
        {"caja", "Caja Chica y Finanzas", "caja"},
        {"ger", "Dashboard Gerencial", "ger"}};

    private final JFrame ventana;
    private final String claveActiva;

    private PanelLateral(JFrame ventana) {
        this.ventana = ventana;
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
            default:
                return "";
        }
    }

    private void reconstruir() {
        removeAll();
        add(new Elemento(null, "", null));
        for (String[] it : ITEMS) {
            add(new Elemento(it[0], it[1], it[2]));
        }
        add(javax.swing.Box.createVerticalGlue());
        setPreferredSize(new Dimension(expandido ? ANCHO_EXPANDIDO : ANCHO_REPLEGADO, 10));
        revalidate();
        repaint();
    }

    /** Envuelve el contenido de la ventana con el panel lateral. Debe llamarse antes de mostrarla. */
    public static void instalar(JFrame f) {
        Container original = f.getContentPane();
        JPanel envoltura = new JPanel(new BorderLayout());
        envoltura.add(new PanelLateral(f), BorderLayout.WEST);
        envoltura.add(original, BorderLayout.CENTER);
        f.setContentPane(envoltura);
        f.pack();
        f.setLocationRelativeTo(null);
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
        private final ImageIcon icono;
        private boolean encima;

        Elemento(String clave, String titulo, String icono) {
            this.clave = clave;
            this.titulo = titulo;
            this.icono = icono == null ? null : "app".equals(icono) ? Estilo.icono("app", 24) : miniIcono(icono);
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

        private ImageIcon miniIcono(String nombre) {
            java.awt.image.BufferedImage img = Estilo.cargar("/recursos/mini_" + nombre + ".png");
            return img == null ? null : new ImageIcon(Estilo.escalar(img, 24, 24));
        }

        private void pulsado() {
            if (clave == null) {
                alternar();
            } else if ("menu".equals(clave)) {
                Ventanas.volverAlMenu(ventana);
            } else if (!clave.equals(claveActiva)) {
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
            boolean activo = clave != null && clave.equals(claveActiva);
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
                    icono.paintIcon(this, g2, x - 2, cy - 12);
                }
                if (expandido) {
                    g2.setFont(Estilo.negrita(13));
                    g2.setColor(activo ? Color.WHITE : new Color(0xC9D6CD));
                    g2.drawString(titulo, x + 34, cy + 5);
                }
            }
            g2.dispose();
        }
    }
}
