package com.cdtm.erp.view;

import com.cdtm.erp.service.NotificacionPadresService.Contacto;
import com.cdtm.erp.util.Estilo;
import com.cdtm.erp.util.IconoSvg;
import com.cdtm.erp.util.Tema;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/** Piezas visuales del centro de mensajería (todas dibujadas con Graphics2D, sin depender del Look and Feel). */
final class ComponentesMensajeria {

    static final Color VERDE = Tema.VERDE;                       // #1B6535
    static final Color CUERPO = Tema.FONDO_TARJETA;              // #FAF9F5
    static final Color BORDE = Tema.BORDE_INPUT;
    static final Color TEXTO = Tema.TEXTO;
    static final Color SUAVE = Tema.TEXTO_SUAVE;
    static final Color HOVER = new Color(0xEEF4EF);

    private ComponentesMensajeria() {
    }

    /** Fuente para los estados del chat: Segoe UI no trae ✓ ni ✕, así que se usa una con esos símbolos. */
    static java.awt.Font fuenteEstado(int tam) {
        java.awt.Font f = new java.awt.Font("Segoe UI Symbol", java.awt.Font.BOLD, tam);
        return f.canDisplay('✓') && f.canDisplay('✕') ? f : new java.awt.Font(java.awt.Font.DIALOG, java.awt.Font.BOLD, tam);
    }

    static String elipsis(String s, FontMetrics fm, int ancho) {
        if (s == null) {
            return "";
        }
        if (fm.stringWidth(s) <= ancho) {
            return s;
        }
        String punto = "…";
        int n = s.length();
        while (n > 0 && fm.stringWidth(s.substring(0, n) + punto) > ancho) {
            n--;
        }
        return s.substring(0, Math.max(0, n)).trim() + punto;
    }

    /** Insignias "WhatsApp" / "Correo" (o "Sin contacto") desde x; devuelve el x donde terminan. */
    static int pintarInsignias(Graphics2D g, int x, int baseY, Contacto c) {
        g.setFont(Estilo.negrita(11f));
        FontMetrics fm = g.getFontMetrics();
        int fin = x;
        if (c.tieneCelular()) {
            fin = insignia(g, fin, baseY, "WhatsApp", new Color(0xDFF3E6), new Color(0x14633F)) + 5;
        }
        if (c.tieneCorreo()) {
            fin = insignia(g, fin, baseY, "Correo", Tema.AZUL_SUAVE, Tema.TEXTO_AZUL) + 5;
        }
        if (!c.tieneCelular() && !c.tieneCorreo()) {
            fin = insignia(g, fin, baseY, "Sin contacto", Tema.CORAL, Tema.TEXTO_CORAL) + 5;
        }
        return fin - 5;
    }

    private static int insignia(Graphics2D g, int x, int baseY, String texto, Color fondo, Color letra) {
        FontMetrics fm = g.getFontMetrics();
        int w = fm.stringWidth(texto) + 14;
        int h = 17;
        g.setColor(fondo);
        g.fillRoundRect(x, baseY - 12, w, h, h, h);
        g.setColor(letra);
        g.drawString(texto, x + 7, baseY);
        return x + w;
    }

    // ------------------------------------------------------------------ contenedor redondeado

    /** Panel transparente que dibuja un fondo redondeado con borde fino. */
    static class Redondeado extends JPanel {

        private final Color fondo;
        private final int arco;

        Redondeado(Color fondo, int arco) {
            this.fondo = fondo;
            this.arco = arco;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.calidad(g);
            RoundRectangle2D.Float f = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, arco, arco);
            g.setColor(fondo);
            g.fill(f);
            g.setColor(BORDE);
            g.draw(f);
            g.dispose();
        }
    }

    // ------------------------------------------------------------------ botones

    /** Botón circular de la cabecera: flecha de regreso o cruz de cierre. */
    static final class BotonCabecera extends JComponent {

        enum Tipo { ATRAS, CERRAR }

        private final Tipo tipo;
        private boolean encima;
        private final List<Runnable> acciones = new ArrayList<Runnable>();

        BotonCabecera(Tipo tipo, String tip) {
            this.tipo = tipo;
            setPreferredSize(new Dimension(36, 36));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(tip);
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
                    for (Runnable r : new ArrayList<Runnable>(acciones)) {
                        r.run();
                    }
                }
            });
        }

        void alPulsar(Runnable r) {
            acciones.add(r);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.calidad(g);
            int w = getWidth();
            int h = getHeight();
            if (encima) {
                g.setColor(new Color(255, 255, 255, 40));
                g.fillOval(0, 0, w, h);
            }
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int cx = w / 2;
            int cy = h / 2;
            if (tipo == Tipo.CERRAR) {
                g.drawLine(cx - 5, cy - 5, cx + 5, cy + 5);
                g.drawLine(cx - 5, cy + 5, cx + 5, cy - 5);
            } else {
                g.drawLine(cx + 5, cy, cx - 5, cy);
                g.drawLine(cx - 5, cy, cx, cy - 5);
                g.drawLine(cx - 5, cy, cx, cy + 5);
            }
            g.dispose();
        }
    }

    /** Botón esmeralda en forma de píldora, con icono SVG opcional. */
    static final class BotonPildora extends JComponent {

        private final String texto;
        private final String icono;
        private boolean encima;
        private final List<Runnable> acciones = new ArrayList<Runnable>();

        BotonPildora(String texto, String icono) {
            this.texto = texto;
            this.icono = icono;
            setPreferredSize(new Dimension(104, 38));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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
                    if (isEnabled()) {
                        for (Runnable r : new ArrayList<Runnable>(acciones)) {
                            r.run();
                        }
                    }
                }
            });
        }

        void alPulsar(Runnable r) {
            acciones.add(r);
        }

        @Override
        public void setEnabled(boolean b) {
            super.setEnabled(b);
            setCursor(Cursor.getPredefinedCursor(b ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.calidad(g);
            int w = getWidth();
            int h = getHeight();
            Color fondo = !isEnabled() ? new Color(0xBBC7BE) : encima ? Tema.VERDE_HOVER : VERDE;
            g.setColor(fondo);
            g.fillRoundRect(0, 0, w, h, h, h);
            g.setFont(Estilo.negrita(13f));
            FontMetrics fm = g.getFontMetrics();
            int ancho = fm.stringWidth(texto) + (icono == null ? 0 : 24);
            int x = (w - ancho) / 2;
            if (icono != null) {
                IconoSvg.de(icono).pintar(g, x, h / 2.0 - 9, 18, Color.WHITE);
                x += 24;
            }
            g.setColor(Color.WHITE);
            g.drawString(texto, x, (h + fm.getAscent() - fm.getDescent()) / 2);
            g.dispose();
        }
    }

    /** Interruptor tipo "switch" con su rótulo a la derecha. */
    static final class Interruptor extends JComponent {

        private final String texto;
        private boolean marcado;
        private final List<ChangeListener> oyentes = new ArrayList<ChangeListener>();

        Interruptor(String texto) {
            this.texto = texto;
            setPreferredSize(new Dimension(170, 28));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (isEnabled()) {
                        setSelected(!marcado);
                    }
                }
            });
        }

        boolean isSelected() {
            return marcado;
        }

        void setSelected(boolean b) {
            if (marcado != b) {
                marcado = b;
                repaint();
                for (ChangeListener l : oyentes) {
                    l.stateChanged(new ChangeEvent(this));
                }
            }
        }

        void alCambiar(ChangeListener l) {
            oyentes.add(l);
        }

        @Override
        public void setEnabled(boolean b) {
            super.setEnabled(b);
            setCursor(Cursor.getPredefinedCursor(b ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.calidad(g);
            int h = getHeight();
            int pw = 38;
            int ph = 22;
            int y = (h - ph) / 2;
            boolean on = isEnabled();
            Color pista = !on ? new Color(0xD9D3C5) : marcado ? Tema.VERDE_HOVER : new Color(0xB9B3A4);
            g.setColor(pista);
            g.fillRoundRect(0, y, pw, ph, ph, ph);
            g.setColor(Color.WHITE);
            int kx = marcado ? pw - ph + 2 : 2;
            g.fillOval(kx, y + 2, ph - 4, ph - 4);
            g.setFont(Estilo.normal(13f));
            g.setColor(on ? TEXTO : SUAVE);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(texto, pw + 9, (h + fm.getAscent() - fm.getDescent()) / 2);
            g.dispose();
        }
    }

    /** Píldora de filtro seleccionable (Deuda, Incompleto, Inasistencia) con su contador. */
    static final class Pildora extends JComponent {

        private final String texto;
        private int cuenta;
        private boolean activa;
        private boolean encima;
        private final List<Runnable> acciones = new ArrayList<Runnable>();

        Pildora(String texto) {
            this.texto = texto;
            setPreferredSize(new Dimension(100, 32));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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
                    for (Runnable r : new ArrayList<Runnable>(acciones)) {
                        r.run();
                    }
                }
            });
        }

        void alPulsar(Runnable r) {
            acciones.add(r);
        }

        void setActiva(boolean b) {
            activa = b;
            repaint();
        }

        void setCuenta(int n) {
            cuenta = n;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.calidad(g);
            int w = getWidth();
            int h = getHeight();
            g.setColor(activa ? VERDE : encima ? new Color(0xDDD8CB) : Tema.ARENA);
            g.fillRoundRect(0, 0, w, h, h, h);
            g.setFont(Estilo.negrita(12f));
            FontMetrics fm = g.getFontMetrics();
            String num = String.valueOf(cuenta);
            Color letra = activa ? Color.WHITE : TEXTO;
            int baseY = (h + fm.getAscent() - fm.getDescent()) / 2;
            int ancho = fm.stringWidth(texto);
            int bw = fm.stringWidth(num) + 10;
            int total = ancho + 6 + bw;
            int x = Math.max(6, (w - total) / 2);
            g.setColor(letra);
            g.drawString(texto, x, baseY);
            g.setColor(activa ? new Color(255, 255, 255, 60) : new Color(0, 0, 0, 22));
            g.fillRoundRect(x + ancho + 6, h / 2 - 8, bw, 16, 16, 16);
            g.setColor(letra);
            g.setFont(Estilo.negrita(11f));
            g.drawString(num, x + ancho + 11, baseY - 0);
            g.dispose();
        }
    }

    /** Campo de búsqueda redondeado con lupa SVG y texto de ayuda. */
    static final class CampoBusqueda extends JTextField {

        private final String ayuda;

        CampoBusqueda(String ayuda) {
            this.ayuda = ayuda;
            setOpaque(false);
            setFont(Estilo.normal(13f));
            setForeground(TEXTO);
            setCaretColor(VERDE);
            setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 38, 0, 12));
            setPreferredSize(new Dimension(100, 38));
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.calidad(g);
            int w = getWidth();
            int h = getHeight();
            g.setColor(Color.WHITE);
            g.fillRoundRect(0, 0, w - 1, h - 1, h, h);
            g.setColor(hasFocus() ? VERDE : BORDE);
            g.setStroke(new BasicStroke(hasFocus() ? 1.6f : 1f));
            g.drawRoundRect(0, 0, w - 1, h - 1, h, h);
            IconoSvg.de("buscar").pintar(g, 13, h / 2.0 - 9, 18, hasFocus() ? VERDE : SUAVE);
            if (getText().isEmpty()) {
                g.setFont(getFont());
                g.setColor(new Color(0x9A9C92));
                FontMetrics fm = g.getFontMetrics();
                g.drawString(ayuda, 38, (h + fm.getAscent() - fm.getDescent()) / 2);
            }
            g.dispose();
            super.paintComponent(g0);
        }
    }
}
