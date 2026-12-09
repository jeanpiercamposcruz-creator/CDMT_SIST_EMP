package com.cdtm.erp.util;

import com.cdtm.erp.service.DatosCompartidos;
import com.cdtm.erp.service.OfflineSyncManager;
import com.cdtm.erp.service.PresenciaService;
import com.cdtm.erp.service.Sincronizador;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;
import java.awt.geom.Path2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.util.List;
import com.cdtm.erp.view.Ventanas;

/** Indicador compacto de sincronización para la cabecera blanca de todos los módulos. */
final class BarraSincronizacion {

    private BarraSincronizacion() {
    }

    /**
     * Indicador discreto para la cabecera blanca del menú principal: punto verde, estado
     * ("Al día HH:mm:ss" / motivo del fallo) y un botón de refresco sutil. Usa la misma lógica
     * de {@link Sincronizador} que la franja superior.
     */
    static JPanel controlesCabecera(final JFrame f) {
        return controlesCabecera(f, false);
    }

    /** {@code oscuro}: para una cabecera de fondo azul noche (texto gris azulado claro, punto verde luminoso). */
    static JPanel controlesCabecera(final JFrame f, final boolean oscuro) {
        final Color verde = oscuro ? new Color(0x4ADE80) : Estilo.VERDE;
        final Color gris = oscuro ? new Color(0x94A3B8) : Estilo.MUTED;
        final Color borde = oscuro ? new Color(96, 145, 185, 110) : new Color(0xB4C0B2);
        final IconoRefrescar icono = new IconoRefrescar(16, verde, gris);
        final JButton btnRefrescar = new JButton(icono);
        btnRefrescar.setName("btnSincronizar");
        btnRefrescar.setToolTipText("Sincronizar ahora");
        btnRefrescar.setDisabledIcon(icono);
        btnRefrescar.setContentAreaFilled(false);
        btnRefrescar.setFocusPainted(false);
        btnRefrescar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        // Gris en reposo; verde institucional con el mouse encima o mientras sincroniza.
        final Runnable estilo = () -> {
            Color c = icono.activo() ? verde : borde;
            btnRefrescar.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(c), BorderFactory.createEmptyBorder(4, 6, 4, 6)));
            btnRefrescar.repaint();
        };
        estilo.run();
        btnRefrescar.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                icono.hover = true;
                estilo.run();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                icono.hover = false;
                estilo.run();
            }
        });
        btnRefrescar.addActionListener(e -> {
            PresenciaService.getInstance().refrescar();
            Sincronizador.sincronizar(true);
        });

        JPanel fila = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        fila.setOpaque(false);
        fila.add(capsulaEquipos(f));
        if (DatosCompartidos.esAdmin()) {
            JButton btnAuditoria = new JButton("Auditor\u00eda");
            btnAuditoria.setName("btnAuditoria");
            btnAuditoria.setFont(Estilo.normal(11));
            btnAuditoria.setForeground(gris);
            btnAuditoria.setContentAreaFilled(false);
            btnAuditoria.setFocusPainted(false);
            btnAuditoria.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btnAuditoria.addActionListener(e -> Ventanas.verAuditoria(f));
            fila.add(btnAuditoria);
        }
        final PildoraEstado pildora = new PildoraEstado();
        fila.add(pildora);
        fila.add(btnRefrescar);

        final Runnable indicador = () -> {
            pildora.setToolTipText(Sincronizador.estado());
            btnRefrescar.setEnabled(!Sincronizador.enCurso());
            icono.sincronizando = Sincronizador.enCurso();
            estilo.run();
            fila.revalidate();
            fila.repaint();
        };
        indicador.run();
        OfflineSyncManager.iniciar();
        Sincronizador.agregarOyente(indicador);
        OfflineSyncManager.agregarOyente(pildora::actualizar);
        f.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                Sincronizador.quitarOyente(indicador);
                OfflineSyncManager.quitarOyente(pildora::actualizar);
            }
        });
        return fila;
    }

    /**
     * Píldora de estado de conexión: verde en línea, ámbar sin conexión con pendientes, azul mientras sube
     * la cola. Pulsable: fuerza la sincronización inmediata.
     */
    private static final class PildoraEstado extends JButton {

        private Color fondo = new Color(0xE3F1E8);
        private Color borde = new Color(0xB7D9C3);

        PildoraEstado() {
            setName("pildoraEstado");
            setFont(Estilo.negrita(11));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
            addActionListener(e -> {
                OfflineSyncManager.sincronizarAhora();
                if (!OfflineSyncManager.estaOffline()) {
                    Sincronizador.sincronizar(true);
                }
            });
            actualizar();
        }

        void actualizar() {
            int n = OfflineSyncManager.pendientes();
            switch (OfflineSyncManager.estado()) {
                case OFFLINE:
                    setText("\u25cf Modo Offline \u00b7 " + n + (n == 1 ? " pendiente" : " pendientes"));
                    setForeground(Estilo.AMBAR_OSC);
                    fondo = new Color(0xFDF3DC);
                    borde = new Color(0xF0D58C);
                    break;
                case SINCRONIZANDO:
                    setText("\u21bb Sincronizando " + n + (n == 1 ? " registro..." : " registros..."));
                    setForeground(Estilo.AZUL);
                    fondo = Estilo.AZUL_CLARO;
                    borde = new Color(0xB5CDE6);
                    break;
                default:
                    setText("\u25cf En l\u00ednea \u00b7 Sincronizado");
                    setForeground(Estilo.VERDE);
                    fondo = new Color(0xE3F1E8);
                    borde = new Color(0xB7D9C3);
            }
            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fondo);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
            g2.setColor(borde);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }


    /**
     * Cápsula con el monitor y el número de equipos conectados; el tooltip lista sus nombres. Se actualiza
     * con {@link PresenciaService} y se desuscribe al cerrar la ventana (la sesión de presencia es una sola).
     */
    private static JPanel capsulaEquipos(final JFrame f) {
        final Color fondo = new Color(0xEFECE4);
        final Color borde = new Color(0xE2DDD2);
        final Color esmeralda = new Color(0x1B6535);
        final IconoSvg monitor = IconoSvg.de("monitor");
        final JLabel lblNumero = new JLabel("0");
        lblNumero.setFont(Estilo.negrita(12));
        lblNumero.setForeground(esmeralda);

        final JPanel capsula = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(fondo);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
                g2.setColor(borde);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, getHeight(), getHeight());
                g2.dispose();
            }
        };
        capsula.setOpaque(false);
        capsula.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        capsula.setName("capsulaEquipos");
        JLabel lblIcono = new JLabel(monitor.comoIcono(16, esmeralda));
        capsula.add(lblIcono);
        capsula.add(lblNumero);

        final Runnable actualizar = () -> {
            List<String> eq = PresenciaService.getInstance().getEquipos();
            int n = eq.size();
            lblNumero.setText(String.valueOf(n));
            capsula.setToolTipText("Equipos conectados (" + n + "): "
                    + (eq.isEmpty() ? "-" : String.join(", ", eq)));
            capsula.repaint();
        };
        actualizar.run();
        capsula.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        capsula.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                PresenciaService.getInstance().refrescar();
                List<String> eq = PresenciaService.getInstance().getEquipos();
                javax.swing.JOptionPane.showMessageDialog(f,
                        "Equipos conectados (" + eq.size() + "):\n" + String.join("\n", eq),
                        "Equipos conectados", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            }
        });
        PresenciaService.getInstance().agregarOyente(actualizar);
        f.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                PresenciaService.getInstance().quitarOyente(actualizar);
            }
        });
        return capsula;
    }

    /** Flecha circular de recarga (sentido horario) dibujada con Graphics2D; gris en reposo, verde activa. */
    private static final class IconoRefrescar implements Icon {

        private final int tam;
        volatile boolean hover;
        volatile boolean sincronizando;

        private final Color colorActivo;
        private final Color colorReposo;

        IconoRefrescar(int tam, Color colorActivo, Color colorReposo) {
            this.tam = tam;
            this.colorActivo = colorActivo;
            this.colorReposo = colorReposo;
        }

        boolean activo() {
            return hover || sincronizando;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setColor(activo() ? colorActivo : colorReposo);
            g2.setStroke(new BasicStroke(tam / 9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            double cx = x + tam / 2.0;
            double cy = y + tam / 2.0;
            double r = tam * 0.34;
            double inicio = 40; // el hueco queda arriba a la derecha
            g2.draw(new Arc2D.Double(cx - r, cy - r, 2 * r, 2 * r, inicio, 280, Arc2D.OPEN));

            // Punta triangular al final del trazo horario (extremo superior derecho).
            double a = Math.toRadians(inicio);
            double px = cx + r * Math.cos(a);
            double py = cy - r * Math.sin(a);
            double dx = Math.sin(a);   // dirección de avance en sentido horario
            double dy = Math.cos(a);
            double nx = -dy;
            double ny = dx;
            double largo = tam * 0.22;
            double ancho = tam * 0.20;
            Path2D punta = new Path2D.Double();
            punta.moveTo(px + dx * largo, py + dy * largo);
            punta.lineTo(px + nx * ancho, py + ny * ancho);
            punta.lineTo(px - nx * ancho, py - ny * ancho);
            punta.closePath();
            g2.fill(punta);
            g2.draw(punta);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return tam;
        }

        @Override
        public int getIconHeight() {
            return tam;
        }
    }
}
