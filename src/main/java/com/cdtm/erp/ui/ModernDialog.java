package com.cdtm.erp.ui;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;

/** Diálogos y notificaciones modernos (estética Bento) que reemplazan a JOptionPane. */
public final class ModernDialog {

    private static final Color VERDE = new Color(0x1B5E3A);
    private static final Color AMBAR = new Color(0xD97706);
    private static final Color ROJO = new Color(0xDC2626);
    private static final Color CREMA = new Color(0xFFFDF8);
    private static final Color TEXTO = new Color(0x17231C);
    private static final Color MUTED = new Color(0x62705F);
    private static final Color BORDE = new Color(0xE7E1D3);

    private enum Tipo { INFO, SUCCESS, WARNING, ERROR }

    private ModernDialog() { }

    // ------------------------------------------------------------------ API pública

    public static void info(Component parent, String titulo, String mensaje) {
        mostrar(parent, titulo, mensaje, Tipo.INFO, new String[] {"Entendido"}, false);
    }

    public static void success(Component parent, String titulo, String mensaje) {
        mostrar(parent, titulo, mensaje, Tipo.SUCCESS, new String[] {"Aceptar"}, false);
    }

    public static void warning(Component parent, String titulo, String mensaje) {
        mostrar(parent, titulo, mensaje, Tipo.WARNING, new String[] {"Entendido"}, false);
    }

    public static void error(Component parent, String titulo, String mensaje) {
        mostrar(parent, titulo, humanizar(mensaje), Tipo.ERROR, new String[] {"Cerrar"}, false);
    }

    /** @return true si el usuario pulsó el botón de confirmar. */
    public static boolean confirm(Component parent, String titulo, String mensaje,
            String textoConfirmar, String textoCancelar, boolean esDestructivo) {
        return mostrar(parent, titulo, mensaje, esDestructivo ? Tipo.ERROR : Tipo.INFO,
                new String[] {textoConfirmar, textoCancelar}, esDestructivo) == 0;
    }

    // ------------------------------------------------------------------ compatibles con JOptionPane

    public static void message(Component parent, Object msg) {
        message(parent, msg, "Información", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void message(Component parent, Object msg, String titulo, int tipoJop) {
        Tipo t = tipoJop == JOptionPane.ERROR_MESSAGE ? Tipo.ERROR
                : tipoJop == JOptionPane.WARNING_MESSAGE ? Tipo.WARNING : Tipo.INFO;
        String ok = t == Tipo.ERROR ? "Cerrar" : "Entendido";
        mostrar(parent, titulo, t == Tipo.ERROR ? humanizar(msg) : msg, t, new String[] {ok}, false);
    }

    public static int option(Component parent, Object msg, String titulo, int optionType) {
        return option(parent, msg, titulo, optionType, JOptionPane.QUESTION_MESSAGE);
    }

    /** Devuelve las constantes de JOptionPane (YES_OPTION, NO_OPTION, CANCEL_OPTION, OK_OPTION, CLOSED_OPTION). */
    public static int option(Component parent, Object msg, String titulo, int optionType, int msgType) {
        String[] b;
        switch (optionType) {
            case JOptionPane.YES_NO_CANCEL_OPTION: b = new String[] {"Sí", "No", "Cancelar"}; break;
            case JOptionPane.OK_CANCEL_OPTION: b = new String[] {"Aceptar", "Cancelar"}; break;
            default: b = new String[] {"Sí", "No"};
        }
        String txt = (titulo + " " + (msg instanceof String ? msg : "")).toLowerCase();
        boolean destructivo = txt.matches(".*(eliminar|anular|quitar|desasignar|desactivar|cancelar la venta).*");
        int r = mostrar(parent, titulo, msg, destructivo ? Tipo.ERROR : Tipo.INFO, b, destructivo);
        if (r < 0) {
            return JOptionPane.CLOSED_OPTION;
        }
        return r; // 0=YES/OK, 1=NO (o CANCEL si OK_CANCEL), 2=CANCEL: coincide con JOptionPane
    }

    /** Botones a medida: devuelve el índice del botón pulsado, o -1 si se cierra con X/Esc. */
    public static int options(Component parent, String titulo, String mensaje, String... botones) {
        return mostrar(parent, titulo, mensaje, Tipo.INFO, botones, false);
    }

    public static String input(Component parent, Object msg, String inicial) {
        JTextField tf = new JTextField(inicial == null ? "" : inicial, 18);
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setOpaque(false);
        p.add(new JLabel("<html>" + String.valueOf(msg).replace("\n", "<br>") + "</html>"), BorderLayout.NORTH);
        p.add(tf, BorderLayout.CENTER);
        int r = mostrar(parent, "Ingresar dato", p, Tipo.INFO, new String[] {"Aceptar", "Cancelar"}, false);
        return r == 0 ? tf.getText() : null;
    }

    // ------------------------------------------------------------------ interno

    /** Oculta trazas técnicas (Hikari, SQLException, etc.) tras un texto humano. */
    private static Object humanizar(Object msg) {
        if (!(msg instanceof String)) {
            return msg;
        }
        String s = (String) msg;
        String l = s.toLowerCase();
        if (l.contains("connection is not available") || l.contains("hikaripool") || l.contains("timeout")
                || l.contains("communications link") || l.contains("08001") || l.contains("08006")) {
            return "Sin conexión a internet. Inténtalo de nuevo cuando vuelvas a conectarte.";
        }
        if (l.contains("sqlexception") || l.contains("psqlexception") || l.contains("org.postgresql")
                || l.contains("exception")) {
            int i = s.indexOf(":\n");
            String cabecera = i > 0 ? s.substring(0, i) : "Ocurrió un problema";
            return cabecera + ".\nNo se pudo completar la operación. Inténtalo nuevamente; "
                    + "si el problema continúa, contacta al administrador.";
        }
        return s;
    }

    private static int mostrar(Component parent, String titulo, Object msg, Tipo tipo, String[] botones,
            boolean destructivo) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        if (owner == null && parent instanceof Window) {
            owner = (Window) parent;
        }
        final JDialog d = new JDialog(owner, Dialog.ModalityType.APPLICATION_MODAL);
        d.setUndecorated(true);
        d.setBackground(new Color(0, 0, 0, 0));
        final int[] res = {-1};

        Color acento = tipo == Tipo.SUCCESS ? VERDE : tipo == Tipo.WARNING ? AMBAR
                : tipo == Tipo.ERROR ? ROJO : VERDE;
        Color primario = destructivo ? ROJO : (tipo == Tipo.WARNING ? AMBAR : (tipo == Tipo.ERROR ? ROJO : VERDE));

        JPanel card = new JPanel(new BorderLayout(16, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                for (int i = 6; i >= 1; i--) { // sombra sutil
                    g2.setColor(new Color(0, 0, 0, 6));
                    g2.fill(new RoundRectangle2D.Float(6 - i, 8 - i, getWidth() - 12 + 2 * i,
                            getHeight() - 12 + 2 * i, 16 + 2 * i, 16 + 2 * i));
                }
                g2.setColor(CREMA);
                g2.fill(new RoundRectangle2D.Float(6, 4, getWidth() - 12, getHeight() - 12, 16, 16));
                g2.setColor(BORDE);
                g2.draw(new RoundRectangle2D.Float(6, 4, getWidth() - 13, getHeight() - 13, 16, 16));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(26, 30, 24, 30));

        JComponent icono = icono(tipo, acento, destructivo);
        JPanel izq = new JPanel(new BorderLayout());
        izq.setOpaque(false);
        izq.add(icono, BorderLayout.NORTH);
        card.add(izq, BorderLayout.WEST);

        JPanel centro = new JPanel(new BorderLayout(0, 8));
        centro.setOpaque(false);
        JLabel lt = new JLabel(titulo == null ? "" : titulo);
        lt.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lt.setForeground(TEXTO);
        centro.add(lt, BorderLayout.NORTH);
        if (msg instanceof Component) {
            centro.add((Component) msg, BorderLayout.CENTER);
        } else {
            String t = String.valueOf(msg).replace("&", "&amp;").replace("<", "&lt;")
                    .replace(">", "&gt;").replace("\n", "<br>");
            JLabel ta = new JLabel("<html><div style='width: 400px; font-family: Segoe UI, sans-serif; "
                    + "font-size: 13px; color: #374151; line-height: 1.4;'>" + t + "</div></html>");
            JPanel caja = new JPanel(new BorderLayout());
            caja.setOpaque(false);
            caja.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 16));
            caja.add(ta, BorderLayout.CENTER);
            centro.add(caja, BorderLayout.CENTER);
        }
        card.add(centro, BorderLayout.CENTER);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pie.setOpaque(false);
        pie.setBorder(BorderFactory.createEmptyBorder(18, 0, 0, 0));
        JButton defecto = null;
        for (int i = 0; i < botones.length; i++) {
            final int idx = i;
            boolean prim = i == 0;
            JButton b = boton(botones[i], prim, primario);
            b.addActionListener(e -> { res[0] = idx; d.dispose(); });
            pie.add(b);
            if (prim) {
                defecto = b;
            }
        }
        card.add(pie, BorderLayout.SOUTH);

        d.setContentPane(card);
        d.getRootPane().registerKeyboardAction(e -> d.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        if (defecto != null) {
            d.getRootPane().setDefaultButton(defecto);
        }
        d.pack();
        d.setLocationRelativeTo(owner);
        d.setVisible(true);
        return res[0];
    }

    private static JButton boton(String texto, boolean primario, Color color) {
        JButton b = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fondo = primario ? color : Color.WHITE;
                if (getModel().isRollover()) {
                    fondo = primario ? color.darker() : new Color(0xF3EFE6);
                }
                g2.setColor(fondo);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                if (!primario) {
                    g2.setColor(BORDE);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setOpaque(false);
        b.setForeground(primario ? Color.WHITE : TEXTO);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(9, 20, 9, 20));
        return b;
    }

    /** Ícono vectorial: círculo de acento con glifo dibujado. */
    private static JComponent icono(Tipo tipo, Color acento, boolean destructivo) {
        JComponent c = new JComponent() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(acento.getRed(), acento.getGreen(), acento.getBlue(), 30));
                g2.fill(new Ellipse2D.Float(0, 0, 48, 48));
                g2.setColor(acento);
                g2.fill(new Ellipse2D.Float(8, 8, 32, 32));
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                if (tipo == Tipo.SUCCESS) {
                    g2.drawPolyline(new int[] {16, 22, 33}, new int[] {25, 31, 18}, 3);
                } else if (tipo == Tipo.ERROR && !destructivo) {
                    g2.drawLine(17, 17, 31, 31);
                    g2.drawLine(31, 17, 17, 31);
                } else if (tipo == Tipo.INFO) {
                    g2.drawLine(24, 22, 24, 33);
                    g2.fillOval(22, 14, 4, 4);
                } else { // WARNING y confirmación destructiva: signo de exclamación
                    g2.drawLine(24, 15, 24, 27);
                    g2.fillOval(22, 31, 4, 4);
                }
                g2.dispose();
            }
        };
        c.setPreferredSize(new Dimension(48, 48));
        return c;
    }
}
