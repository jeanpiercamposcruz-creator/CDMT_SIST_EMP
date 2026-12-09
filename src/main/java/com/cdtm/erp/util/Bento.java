package com.cdtm.erp.util;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager2;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.ToolTipManager;

/**
 * Componentes del menú principal con estilo Bento cálido: tarjetas de blanco hueso (#FAF9F5) sobre un lienzo
 * marfil/arena (#F3F0E8), con esquinas redondeadas, borde fino (#E2DDD2) y sombra apenas insinuada, dibujadas por
 * completo con Graphics2D, sin depender del Look and Feel. Los iconos son SVG
 * ({@link IconoSvg}). Las tarjetas clicables y las píldoras animan su hover (elevación y realce de borde) con un
 * {@link Timer} de ~60 FPS.
 */
public final class Bento {

    // ------------------------------------------------------------------ paleta cálida del Consorcio
    // Lienzo marfil/arena, tarjetas de blanco hueso con borde fino, verde esmeralda y dorado del escudo CDMT.
    // Los valores base vienen de Tema (fuente única de la paleta cálida).
    public static final Color FONDO = Tema.FONDO_LIENZO;
    public static final Color FONDO_2 = Tema.FONDO_LIENZO;
    /** Superficie de las tarjetas: blanco hueso cálido (#FAF9F5). */
    public static final Color TARJETA = Tema.FONDO_TARJETA;
    public static final Color TARJETA_HOVER = new Color(0xFDFCF8);
    /** Borde fino de las tarjetas (#E2DDD2). */
    public static final Color BORDE = Tema.BORDE_TARJETA;
    public static final Color BORDE_HOVER = new Color(0xC9C2B0);
    public static final Color SEPARADOR = Tema.SEPARADOR;
    public static final Color VERDE = Tema.VERDE;
    public static final Color VERDE_OSC = Tema.VERDE_OSC;
    public static final Color VERDE_SUAVE = Tema.MENTA;
    /** Verde esmeralda para rellenos con texto blanco (botones primarios). */
    public static final Color VERDE_BOTON = Tema.VERDE;
    public static final Color VERDE_BOTON_HOVER = Tema.VERDE_HOVER;
    public static final Color DORADO = Tema.DORADO;
    public static final Color DORADO_OSC = Tema.DORADO_OSC;
    public static final Color DORADO_SUAVE = Tema.CREMA;
    public static final Color ROJO = Tema.TEXTO_CORAL;
    public static final Color ROJO_SUAVE = Tema.CORAL;
    public static final Color AMBAR = new Color(0xB7791F);
    public static final Color AMBAR_SUAVE = Tema.CREMA;
    public static final Color TEXTO = Tema.TEXTO;
    public static final Color MUTED = Tema.TEXTO_SUAVE;
    public static final Color GRIS_SUAVE = Tema.ARENA;
    public static final Color FILA_HOVER = Tema.HOVER_ARENA;
    /** Chevrones y marcas apagadas sobre el lienzo claro. */
    static final Color APAGADO = new Color(0xA39E8F);

    /** Margen transparente alrededor de cada tarjeta: aquí se pinta la sombra y se eleva en hover. */
    public static final int M = 6;

    private Bento() {
    }

    // ------------------------------------------------------------------ utilidades de dibujo

    public static Color mezclar(Color a, Color b, double t) {
        t = Math.max(0, Math.min(1, t));
        return new Color(
                (int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t),
                (int) Math.round(a.getAlpha() + (b.getAlpha() - a.getAlpha()) * t));
    }

    static void calidad(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
    }

    /** Recorta con "…" para que el texto quepa en {@code max} píxeles. */
    static String recortar(FontMetrics fm, String s, int max) {
        if (s == null) {
            return "";
        }
        if (max <= 0) {
            return "";
        }
        if (fm.stringWidth(s) <= max) {
            return s;
        }
        String e = "…";
        int n = s.length();
        while (n > 0 && fm.stringWidth(s.substring(0, n) + e) > max) {
            n--;
        }
        return n == 0 ? e : s.substring(0, n).trim() + e;
    }

    static void texto(Graphics2D g, String s, Font f, Color c, double x, double base) {
        g.setFont(f);
        g.setColor(c);
        g.drawString(s, (float) x, (float) base);
    }

    static int ancho(Graphics2D g, Font f, String s) {
        return g.getFontMetrics(f).stringWidth(s);
    }

    /** Cápsula de color suave con un icono SVG centrado. */
    static void capsula(Graphics2D g, double x, double y, double lado, double arco, Color fondo, String icono,
            Color color, double tamIcono) {
        g.setColor(fondo);
        g.fill(new RoundRectangle2D.Double(x, y, lado, lado, arco, arco));
        IconoSvg.de(icono).pintar(g, x + (lado - tamIcono) / 2, y + (lado - tamIcono) / 2, tamIcono, color);
    }

    /** Sombra suave en capas, sin imágenes: crece y baja un poco con la elevación (0..1). */
    static void sombra(Graphics2D g, Rectangle2D r, double arco, float elev) {
        for (int i = 0; i < 5; i++) {
            double e = i * 1.15 + elev * i * 0.5;
            int alfa = Math.round((9 + 9 * elev) * (5 - i) / 5f);
            g.setColor(new Color(110, 90, 50, Math.min(255, Math.max(1, alfa))));
            g.fill(new RoundRectangle2D.Double(r.getX() - e, r.getY() - e + 1.6 + i * 0.5 + elev * 1.6,
                    r.getWidth() + 2 * e, r.getHeight() + 2 * e, arco + 2 * e, arco + 2 * e));
        }
    }

    // ------------------------------------------------------------------ tarjeta base

    private static final class Zona {
        final Rectangle2D area;
        final Object clave;
        final Runnable accion;
        final String tip;

        Zona(Rectangle2D area, Object clave, Runnable accion, String tip) {
            this.area = area;
            this.clave = clave;
            this.accion = accion;
            this.tip = tip;
        }
    }

    /**
     * Tarjeta Bento cálida: blanco hueso, borde fino y sombra suave. Las subclases dibujan su contenido en
     * {@link #dibujar} y registran las zonas clicables con {@link #zona}.
     */
    public abstract static class Tarjeta extends JComponent {

        protected float arc = 22f;
        /** Si es true, la tarjeta se eleva y resalta su borde cuando el mouse la toca. */
        protected boolean elevable;
        protected Runnable accionPrincipal;
        protected Color acentoHover = VERDE;

        private float hover;
        private float objetivo;
        private Timer reloj;
        private long marca;
        private final List<Zona> zonas = new ArrayList<Zona>();
        private Object sobre;

        protected Tarjeta() {
            setOpaque(false);
            ToolTipManager.sharedInstance().registerComponent(this);
            MouseAdapter m = new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    actualizarSobre(e.getPoint());
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    actualizarSobre(e.getPoint());
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    actualizarSobre(null);
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    if (e.getButton() != MouseEvent.BUTTON1) {
                        return;
                    }
                    Zona z = zonaEn(e.getPoint());
                    if (z != null && z.accion != null) {
                        z.accion.run();
                    }
                }
            };
            addMouseListener(m);
            addMouseMotionListener(m);
        }

        /** JComponent no expone contexto de accesibilidad por sí solo: las tarjetas clicables se anuncian como botones. */
        @Override
        public javax.accessibility.AccessibleContext getAccessibleContext() {
            if (accessibleContext == null) {
                accessibleContext = new AccessibleJComponent() {
                    @Override
                    public javax.accessibility.AccessibleRole getAccessibleRole() {
                        return accionPrincipal != null ? javax.accessibility.AccessibleRole.PUSH_BUTTON
                                : javax.accessibility.AccessibleRole.PANEL;
                    }
                };
            }
            return accessibleContext;
        }

        /** Hace la tarjeta alcanzable con Tab y activable con Enter / Espacio. */
        protected final void permitirTeclado() {
            setFocusable(true);
            getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "activar");
            getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "activar");
            getActionMap().put("activar", new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (accionPrincipal != null) {
                        accionPrincipal.run();
                    }
                }
            });
            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    repaint();
                }

                @Override
                public void focusLost(FocusEvent e) {
                    repaint();
                }
            });
        }

        private Zona zonaEn(Point p) {
            if (p == null) {
                return null;
            }
            for (int i = zonas.size() - 1; i >= 0; i--) {
                if (zonas.get(i).area.contains(p)) {
                    return zonas.get(i);
                }
            }
            return null;
        }

        private void actualizarSobre(Point p) {
            Zona z = zonaEn(p);
            Object nueva = z == null ? null : z.clave;
            boolean clicable = z != null && z.accion != null;
            setCursor(Cursor.getPredefinedCursor(clicable ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            if (nueva == null ? sobre != null : !nueva.equals(sobre)) {
                sobre = nueva;
                repaint();
            }
            animar(elevable && clicable ? 1f : 0f);
        }

        @Override
        public String getToolTipText(MouseEvent e) {
            Zona z = zonaEn(e.getPoint());
            return z == null ? null : z.tip;
        }

        private void animar(float destino) {
            objetivo = destino;
            if (hover == objetivo) {
                return;
            }
            if (reloj == null) {
                reloj = new Timer(16, e -> {
                    long ahora = System.nanoTime();
                    float paso = (ahora - marca) / 1_000_000f / 150f;   // 150 ms de punta a punta
                    marca = ahora;
                    hover = hover < objetivo ? Math.min(objetivo, hover + paso) : Math.max(objetivo, hover - paso);
                    repaint();
                    if (hover == objetivo) {
                        reloj.stop();
                    }
                });
                reloj.setCoalesce(true);
            }
            marca = System.nanoTime();
            if (!reloj.isRunning()) {
                reloj.start();
            }
        }

        @Override
        public void removeNotify() {
            if (reloj != null) {
                reloj.stop();
            }
            super.removeNotify();
        }

        /** Progreso del hover con suavizado (0..1). */
        protected final float h() {
            return hover * hover * (3 - 2 * hover);
        }

        protected Color fondo(float h) {
            return mezclar(TARJETA, TARJETA_HOVER, h);
        }

        protected Color borde(float h) {
            return mezclar(BORDE, mezclar(BORDE_HOVER, acentoHover, 0.55), h);
        }

        protected double arco(Rectangle2D r) {
            return arc;
        }

        protected final void zona(Rectangle2D area, Object clave, Runnable accion, String tip) {
            zonas.add(new Zona(area, clave, accion, tip));
        }

        protected final boolean sobre(Object clave) {
            return sobre != null && sobre.equals(clave);
        }

        /** Dibuja el contenido dentro de {@code r} (rectángulo visible de la tarjeta, sin el margen de sombra). */
        protected abstract void dibujar(Graphics2D g, Rectangle2D.Double r);

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            calidad(g);
            zonas.clear();
            float h = elevable ? h() : 0f;
            Rectangle2D.Double r = new Rectangle2D.Double(M, M, getWidth() - 2.0 * M, getHeight() - 2.0 * M);
            g.translate(0, -h * 2.0);
            double a = arco(r);
            RoundRectangle2D.Double forma = new RoundRectangle2D.Double(r.x, r.y, r.width, r.height, a, a);
            // La sombra no debe verse a través del relleno: se recorta la silueta de la tarjeta.
            Graphics2D gs = (Graphics2D) g.create();
            Area fuera = new Area(new Rectangle2D.Double(-40, -40, getWidth() + 80, getHeight() + 80));
            fuera.subtract(new Area(forma));
            gs.clip(fuera);
            sombra(gs, r, a, h);
            gs.dispose();
            g.setColor(fondo(h));
            g.fill(forma);
            dibujar(g, r);
            g.setStroke(new BasicStroke(1f));
            g.setColor(borde(h));
            g.draw(new RoundRectangle2D.Double(r.x + 0.5, r.y + 0.5, r.width - 1, r.height - 1, a, a));
            if (isFocusOwner() && isFocusable()) {
                g.setStroke(new BasicStroke(2f));
                g.setColor(new Color(0x1B, 0x65, 0x35, 150));
                g.draw(new RoundRectangle2D.Double(r.x - 2, r.y - 2, r.width + 4, r.height + 4, a + 4, a + 4));
            }
            g.dispose();
        }

        /**
         * Encabezado común: cápsula con icono, título, chip opcional y enlace opcional a la derecha.
         *
         * @return alto ocupado por el encabezado.
         */
        protected final int cabecera(Graphics2D g, Rectangle2D.Double r, String icono, Color fgIcono, Color bgIcono,
                String titulo, String chip, Color fgChip, Color bgChip, String enlace, Runnable accionEnlace) {
            int alto = 52;
            double cy = r.y + alto / 2.0 - 1;
            capsula(g, r.x + 16, cy - 15, 30, 10, bgIcono, icono, fgIcono, 17);
            Font ft = Estilo.negrita(14.5f);
            FontMetrics fm = g.getFontMetrics(ft);
            texto(g, titulo, ft, TEXTO, r.x + 16 + 30 + 11, cy + (fm.getAscent() - fm.getDescent()) / 2.0);
            double xd = r.x + r.width - 18;
            if (enlace != null) {
                Font fe = Estilo.negrita(12f);
                int w = ancho(g, fe, enlace);
                int wi = 14;
                double x = xd - w - wi - 3;
                boolean on = sobre("enlace");
                texto(g, enlace, fe, on ? VERDE_OSC : VERDE, x, cy + 4.5);
                IconoSvg.de("flecha").pintar(g, x + w + 3, cy - 7, wi, on ? VERDE_OSC : VERDE);
                if (on) {
                    g.setColor(VERDE_OSC);
                    g.fill(new Rectangle2D.Double(x, cy + 7, w, 1));
                }
                zona(new Rectangle2D.Double(x - 6, cy - 14, w + wi + 12, 28), "enlace", accionEnlace, null);
                xd = x - 12;
            }
            if (chip != null) {
                Font fc = Estilo.negrita(11.5f);
                int w = ancho(g, fc, chip) + 18;
                g.setColor(bgChip);
                g.fill(new RoundRectangle2D.Double(xd - w, cy - 11, w, 22, 22, 22));
                texto(g, chip, fc, fgChip, xd - w + 9, cy + 4);
            }
            g.setColor(SEPARADOR);
            g.fill(new Rectangle2D.Double(r.x + 16, r.y + alto, r.width - 32, 1));
            return alto;
        }
    }

    // ------------------------------------------------------------------ KPI

    /** Tarjeta de indicador (~82 px): cápsula con icono SVG, cifra destacada y etiqueta; clicable hacia su módulo. */
    public static final class Kpi extends Tarjeta {

        private final String etiqueta;
        private String icono;
        private String valor = "—";
        private Color acento;
        private Color suave;

        public Kpi(String icono, String etiqueta, Color acento, Color suave, Runnable accion, String tip) {
            this.icono = icono;
            this.etiqueta = etiqueta;
            this.acento = acento;
            this.suave = suave;
            this.arc = 20f;
            this.elevable = true;
            this.accionPrincipal = accion;
            this.acentoHover = acento;
            setToolTipText(tip);
            if (accion != null) {
                permitirTeclado();
            }
            getAccessibleContext().setAccessibleName(etiqueta);
        }

        public void setDatos(String valor, String icono, Color acento, Color suave) {
            this.valor = valor;
            this.icono = icono;
            this.acento = acento;
            this.suave = suave;
            this.acentoHover = acento;
            getAccessibleContext().setAccessibleDescription(etiqueta + ": " + valor);
            repaint();
        }

        private final String tipTexto() {
            return getToolTipText();
        }

        @Override
        protected void dibujar(Graphics2D g, Rectangle2D.Double r) {
            float h = h();
            double lado = 46;
            double x = r.x + 16;
            double y = r.y + (r.height - lado) / 2;
            capsula(g, x, y, lado, 15, suave, icono, acento, 23);
            double xt = x + lado + 14;
            double libre = r.x + r.width - 34 - xt;
            float tam = 26f;
            Font fv = Estilo.negrita(tam);
            while (tam > 15f && ancho(g, fv, valor) > libre) {
                tam -= 1f;
                fv = Estilo.negrita(tam);
            }
            Font fe = Estilo.normal(12.5f);
            FontMetrics mv = g.getFontMetrics(fv);
            FontMetrics me = g.getFontMetrics(fe);
            double total = mv.getAscent() + mv.getDescent() * 0.4 + me.getHeight();
            double top = r.y + (r.height - total) / 2;
            // Cifras en blanco suave; el saldo de caja, en dorado suave.
            texto(g, valor, fv, acento == DORADO_OSC ? DORADO_OSC : TEXTO, xt, top + mv.getAscent());
            texto(g, recortar(me, etiqueta, (int) libre), fe, MUTED, xt,
                    top + mv.getAscent() + mv.getDescent() * 0.4 + me.getAscent());
            Color cc = mezclar(APAGADO, acento, h);
            IconoSvg.de("chevron").pintar(g, r.x + r.width - 30 + h * 2, r.y + (r.height - 18) / 2, 18, cc);
            zona(r, "kpi", accionPrincipal, tipTexto());
        }
    }

    // ------------------------------------------------------------------ píldora de atajo

    /** Botón compacto horizontal (42 px) con icono SVG y texto; hover animado con elevación y borde verde/dorado. */
    public static final class Pildora extends Tarjeta {

        private final String texto;
        private final String icono;
        private final boolean primaria;

        public Pildora(String texto, String icono, boolean primaria, Runnable accion, String tip) {
            this.texto = texto;
            this.icono = icono;
            this.primaria = primaria;
            this.elevable = true;
            this.accionPrincipal = accion;
            this.acentoHover = primaria ? DORADO : VERDE;
            setToolTipText(tip);
            permitirTeclado();
            getAccessibleContext().setAccessibleName(texto);
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fm = getFontMetrics(Estilo.negrita(13f));
            return new Dimension(16 + 18 + 8 + fm.stringWidth(texto) + 18 + 2 * M, 42 + 2 * M);
        }

        @Override
        protected Color fondo(float h) {
            return primaria ? mezclar(VERDE_BOTON, VERDE_BOTON_HOVER, h) : mezclar(TARJETA, TARJETA_HOVER, h);
        }

        @Override
        protected Color borde(float h) {
            if (primaria) {
                return mezclar(new Color(VERDE.getRed(), VERDE.getGreen(), VERDE.getBlue(), 150), DORADO, h);
            }
            return mezclar(BORDE, BORDE_HOVER, h);
        }

        @Override
        protected double arco(Rectangle2D r) {
            return r.getHeight();
        }

        @Override
        protected void dibujar(Graphics2D g, Rectangle2D.Double r) {
            float h = h();
            Color fg = primaria ? Color.WHITE : mezclar(TEXTO, VERDE_OSC, h);
            Color ic = primaria ? mezclar(Color.WHITE, new Color(0xF4DC7A), h) : mezclar(MUTED, VERDE, h);
            IconoSvg.de(icono).pintar(g, r.x + 16, r.y + (r.height - 18) / 2, 18, ic);
            Font f = Estilo.negrita(13f);
            FontMetrics fm = g.getFontMetrics(f);
            texto(g, texto, f, fg, r.x + 16 + 18 + 8, r.y + (r.height + fm.getAscent() - fm.getDescent()) / 2.0);
            zona(r, "pildora", accionPrincipal, getToolTipText());
        }
    }

    // ------------------------------------------------------------------ bienvenida

    /** Chip de estado del encabezado de bienvenida. */
    public static final class Chip {
        final String texto;
        final String icono;
        final Color fg;
        final Color bg;

        public Chip(String texto, String icono, Color fg, Color bg) {
            this.texto = texto;
            this.icono = icono;
            this.fg = fg;
            this.bg = bg;
        }
    }

    /** Saludo institucional con la fecha y el estado rápido del club. */
    public static final class Bienvenida extends JComponent {

        private String saludo = "";
        private String fecha = "";
        private List<Chip> chips = new ArrayList<Chip>();

        public Bienvenida() {
            setOpaque(false);
        }

        public void setDatos(String saludo, String fecha, List<Chip> chips) {
            this.saludo = saludo;
            this.fecha = fecha;
            this.chips = chips;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            calidad(g);
            int w = getWidth();
            int h = getHeight();
            // Marca dorada institucional
            g.setColor(DORADO);
            g.fill(new RoundRectangle2D.Double(0, 8, 4, h - 16, 4, 4));
            Font f1 = Estilo.negrita(21f);
            Font f2 = Estilo.normal(13f);
            FontMetrics m1 = g.getFontMetrics(f1);
            FontMetrics m2 = g.getFontMetrics(f2);
            double total = m1.getHeight() + m2.getHeight();
            double top = (h - total) / 2;
            // Los chips ocupan el lado derecho; el saludo se recorta para no tocarlos.
            Font fc = Estilo.negrita(12f);
            double x = w;
            double libreChips = 0;
            for (int i = chips.size() - 1; i >= 0; i--) {
                Chip c = chips.get(i);
                int cw = 14 + (c.icono == null ? 0 : 20) + ancho(g, fc, c.texto) + 14;
                x -= cw;
                g.setColor(c.bg);
                g.fill(new RoundRectangle2D.Double(x, (h - 32) / 2.0, cw, 32, 32, 32));
                double tx = x + 14;
                if (c.icono != null) {
                    if ("punto".equals(c.icono)) {
                        g.setColor(c.fg);
                        g.fill(new Ellipse2D.Double(tx, h / 2.0 - 4, 8, 8));
                        tx += 14;
                    } else {
                        IconoSvg.de(c.icono).pintar(g, tx, h / 2.0 - 8, 16, c.fg);
                        tx += 22;
                    }
                }
                texto(g, c.texto, fc, c.fg, tx - (c.icono == null ? 0 : 0), h / 2.0 + 4.3);
                x -= 8;
                libreChips = w - x;
            }
            int max = (int) (w - 18 - libreChips - 12);
            texto(g, recortar(m1, saludo, max), f1, TEXTO, 18, top + m1.getAscent());
            IconoSvg.de("calendario").pintar(g, 18, top + m1.getHeight() + (m2.getHeight() - 14) / 2.0 - 0.5, 14,
                    MUTED);
            texto(g, recortar(m2, fecha, max - 20), f2, MUTED, 38, top + m1.getHeight() + m2.getAscent());
            g.dispose();
        }
    }

    // ------------------------------------------------------------------ clases de hoy

    /** Una clase programada para hoy. */
    public static final class FilaClase {
        public static final int EN_CURSO = 0;
        public static final int PROXIMA = 1;
        public static final int FINALIZADA = 2;

        public String horarioId;
        public String sedeId;
        public String inicio;
        public String fin;
        public String titulo;
        public String detalle;
        public int estado;
    }

    /** Clases y horarios de hoy, con botón rápido hacia la toma de asistencia. */
    public static final class PanelClases extends Tarjeta {

        private static final int ALTO_FILA = 56;

        private List<FilaClase> filas = new ArrayList<FilaClase>();
        private String fechaCorta = "";
        private java.util.function.Consumer<FilaClase> alAsistir;
        private Runnable alVerHorarios;

        public PanelClases() {
            this.arc = 22f;
        }

        public void setDatos(List<FilaClase> filas, String fechaCorta, java.util.function.Consumer<FilaClase> alAsistir,
                Runnable alVerHorarios) {
            this.filas = filas;
            this.fechaCorta = fechaCorta;
            this.alAsistir = alAsistir;
            this.alVerHorarios = alVerHorarios;
            repaint();
        }

        @Override
        protected void dibujar(Graphics2D g, Rectangle2D.Double r) {
            String chip = filas.isEmpty() ? fechaCorta : filas.size() + (filas.size() == 1 ? " clase" : " clases");
            int hc = cabecera(g, r, "calendario", VERDE, VERDE_SUAVE, "Clases y horarios de hoy", chip, VERDE,
                    VERDE_SUAVE, alVerHorarios == null ? null : "Horarios", alVerHorarios);
            double y0 = r.y + hc + 6;
            double libre = r.height - hc - 12;
            if (filas.isEmpty()) {
                vacio(g, r, y0, libre);
                return;
            }
            int caben = Math.max(1, (int) (libre / ALTO_FILA));
            int n = Math.min(filas.size(), caben);
            boolean compacto = r.width < 500;
            Font fh = Estilo.negrita(15f);
            Font fm = Estilo.normal(11.5f);
            Font ft = Estilo.negrita(13.5f);
            Font fd = Estilo.normal(12f);
            Font fb = Estilo.negrita(12f);
            for (int i = 0; i < n; i++) {
                FilaClase c = filas.get(i);
                double y = y0 + i * ALTO_FILA;
                Rectangle2D.Double fila = new Rectangle2D.Double(r.x + 8, y, r.width - 16, ALTO_FILA - 4);
                boolean puede = alAsistir != null;
                Object kf = "fila" + i;
                Object kb = "btn" + i;
                if (puede) {
                    zona(fila, kf, () -> alAsistir.accept(c), "Abrir la toma de asistencia de este horario");
                }
                boolean encima = sobre(kf) || sobre(kb);
                if (encima) {
                    g.setColor(FILA_HOVER);
                    g.fill(new RoundRectangle2D.Double(fila.x, fila.y, fila.width, fila.height, 14, 14));
                }
                double cy = fila.y + fila.height / 2;
                Color acento = c.estado == FilaClase.EN_CURSO ? VERDE
                        : c.estado == FilaClase.PROXIMA ? DORADO : APAGADO;
                g.setColor(acento);
                g.fill(new RoundRectangle2D.Double(fila.x + 10, cy - 18, 4, 36, 4, 4));
                FontMetrics mh = g.getFontMetrics(fh);
                FontMetrics mm = g.getFontMetrics(fm);
                texto(g, c.inicio, fh, c.estado == FilaClase.FINALIZADA ? MUTED : TEXTO, fila.x + 24, cy - 2);
                texto(g, c.fin, fm, MUTED, fila.x + 24, cy + 13);
                double xt = fila.x + 24 + Math.max(ancho(g, fh, c.inicio), ancho(g, fm, c.fin)) + 18;
                // Zona derecha: botón y estado
                double xr = fila.x + fila.width - 10;
                if (puede) {
                    String tb = compacto ? "Asistencia" : "Tomar asistencia";
                    int wb = ancho(g, fb, tb) + 14 + 8 + 22;
                    Rectangle2D.Double rb = new Rectangle2D.Double(xr - wb, cy - 16, wb, 32);
                    boolean eb = sobre(kb);
                    g.setColor(eb ? VERDE_BOTON_HOVER : VERDE_SUAVE);
                    g.fill(new RoundRectangle2D.Double(rb.x, rb.y, rb.width, rb.height, 32, 32));
                    g.setStroke(new BasicStroke(1f));
                    g.setColor(eb ? VERDE : mezclar(BORDE, VERDE, encima ? 0.5 : 0));
                    g.draw(new RoundRectangle2D.Double(rb.x + 0.5, rb.y + 0.5, rb.width - 1, rb.height - 1, 32, 32));
                    IconoSvg.de("asistencia").pintar(g, rb.x + 11, cy - 7.5, 15, eb ? Color.WHITE : VERDE);
                    texto(g, tb, fb, eb ? Color.WHITE : VERDE_OSC, rb.x + 11 + 15 + 6, cy + 4.3);
                    zona(rb, kb, () -> alAsistir.accept(c), "Tomar asistencia de este horario");
                    xr = rb.x - 10;
                }
                if (!compacto) {
                    String te = c.estado == FilaClase.EN_CURSO ? "En curso"
                            : c.estado == FilaClase.PROXIMA ? "Próxima" : "Finalizada";
                    Color fg = c.estado == FilaClase.EN_CURSO ? VERDE
                            : c.estado == FilaClase.PROXIMA ? DORADO_OSC : MUTED;
                    Color bg = c.estado == FilaClase.EN_CURSO ? VERDE_SUAVE
                            : c.estado == FilaClase.PROXIMA ? DORADO_SUAVE : GRIS_SUAVE;
                    Font fe = Estilo.negrita(11f);
                    int we = ancho(g, fe, te) + 20;
                    g.setColor(bg);
                    g.fill(new RoundRectangle2D.Double(xr - we, cy - 10, we, 20, 20, 20));
                    texto(g, te, fe, fg, xr - we + 10, cy + 3.8);
                    xr -= we + 12;
                }
                FontMetrics mt = g.getFontMetrics(ft);
                int disp = (int) (xr - xt);
                texto(g, recortar(mt, c.titulo, disp), ft, c.estado == FilaClase.FINALIZADA ? MUTED : TEXTO, xt,
                        cy - 3);
                IconoSvg.de("sedes").pintar(g, xt - 1, cy + 4, 13, MUTED);
                FontMetrics md = g.getFontMetrics(fd);
                texto(g, recortar(md, c.detalle, disp - 16), fd, MUTED, xt + 15, cy + 15);
                if (i < n - 1 && !encima) {
                    g.setColor(SEPARADOR);
                    g.fill(new Rectangle2D.Double(fila.x + 24, fila.y + fila.height + 1, fila.width - 48, 1));
                }
            }
            if (filas.size() > n) {
                String mas = "+" + (filas.size() - n) + " más en Horarios";
                Font fx = Estilo.negrita(11.5f);
                texto(g, mas, fx, MUTED, r.x + r.width - 18 - ancho(g, fx, mas), r.y + r.height - 9);
            }
        }

        private void vacio(Graphics2D g, Rectangle2D.Double r, double y0, double libre) {
            double cx = r.x + r.width / 2;
            double cy = y0 + libre / 2 - 14;
            g.setColor(VERDE_SUAVE);
            g.fill(new Ellipse2D.Double(cx - 30, cy - 44, 60, 60));
            IconoSvg.de("calendario").pintar(g, cx - 14, cy - 28, 28, VERDE);
            Font f1 = Estilo.negrita(15f);
            Font f2 = Estilo.normal(12.5f);
            String t1 = "Hoy no hay clases programadas";
            String t2 = "Los horarios registrados para este día aparecerán aquí.";
            texto(g, t1, f1, TEXTO, cx - ancho(g, f1, t1) / 2.0, cy + 36);
            texto(g, t2, f2, MUTED, cx - ancho(g, f2, t2) / 2.0, cy + 56);
            if (alVerHorarios != null) {
                Font fb = Estilo.negrita(12.5f);
                String tb = "Ir a Horarios y Categorías";
                int wb = ancho(g, fb, tb) + 16 + 8 + 16 + 16;
                Rectangle2D.Double rb = new Rectangle2D.Double(cx - wb / 2.0, cy + 70, wb, 34);
                boolean on = sobre("vacioEnlace");
                g.setColor(on ? VERDE_BOTON_HOVER : VERDE_SUAVE);
                g.fill(new RoundRectangle2D.Double(rb.x, rb.y, rb.width, rb.height, 34, 34));
                g.setStroke(new BasicStroke(1f));
                g.setColor(on ? VERDE : mezclar(BORDE, VERDE, 0.55));
                g.draw(new RoundRectangle2D.Double(rb.x + 0.5, rb.y + 0.5, rb.width - 1, rb.height - 1, 34, 34));
                texto(g, tb, fb, on ? Color.WHITE : VERDE_OSC, rb.x + 16, rb.y + 21.5);
                IconoSvg.de("flecha").pintar(g, rb.x + rb.width - 32, rb.y + 9, 16, on ? Color.WHITE : VERDE_OSC);
                zona(rb, "vacioEnlace", alVerHorarios, "Abrir Horarios y Categorías");
            }
        }
    }

    // ------------------------------------------------------------------ listas (atención y actividad)

    /** Fila de una lista: cápsula con icono, título, detalle y un valor a la derecha. */
    public static final class Item {
        public String icono;
        public Color fg;
        public Color bg;
        public String titulo;
        public String detalle;
        public String derecha;
        public Color colorDerecha = TEXTO;
        public Runnable accion;
        public String tip;
    }

    /** Tarjeta con encabezado y una lista de filas clicables (Requiere atención / Actividad reciente). */
    public static final class PanelLista extends Tarjeta {

        private final String titulo;
        private final String iconoTitulo;
        private final Color fgTitulo;
        private final Color bgTitulo;
        private final int altoFila;
        private final String vacioTitulo;
        private final String vacioDetalle;
        private List<Item> items = new ArrayList<Item>();
        private String chip;
        private Color fgChip = VERDE;
        private Color bgChip = VERDE_SUAVE;
        private String enlace;
        private Runnable alEnlace;
        private boolean flechas;

        public PanelLista(String titulo, String iconoTitulo, Color fgTitulo, Color bgTitulo, int altoFila,
                boolean flechas, String vacioTitulo, String vacioDetalle) {
            this.titulo = titulo;
            this.iconoTitulo = iconoTitulo;
            this.fgTitulo = fgTitulo;
            this.bgTitulo = bgTitulo;
            this.altoFila = altoFila;
            this.flechas = flechas;
            this.vacioTitulo = vacioTitulo;
            this.vacioDetalle = vacioDetalle;
            this.arc = 22f;
        }

        /** Alto que necesita la tarjeta para mostrar todas las filas (cabecera de 52 px + filas + margen). */
        public int altoSugerido() {
            return items.isEmpty() ? 0 : 52 + 8 + items.size() * altoFila;
        }

        public void setDatos(List<Item> items, String chip, Color fgChip, Color bgChip, String enlace,
                Runnable alEnlace) {
            boolean cambioAlto = this.items.size() != items.size();
            this.items = items;
            if (cambioAlto) {
                revalidate(); // la columna derecha reparte el alto según las filas
            }
            this.chip = chip;
            this.fgChip = fgChip;
            this.bgChip = bgChip;
            this.enlace = enlace;
            this.alEnlace = alEnlace;
            repaint();
        }

        @Override
        protected void dibujar(Graphics2D g, Rectangle2D.Double r) {
            int hc = cabecera(g, r, iconoTitulo, fgTitulo, bgTitulo, titulo, chip, fgChip, bgChip, enlace, alEnlace);
            double y0 = r.y + hc + 4;
            double libre = r.height - hc - 8;
            if (items.isEmpty()) {
                double cy = y0 + libre / 2;
                g.setColor(VERDE_SUAVE);
                g.fill(new Ellipse2D.Double(r.x + 16, cy - 17, 34, 34));
                IconoSvg.de("ok").pintar(g, r.x + 16 + 8, cy - 9, 18, VERDE);
                Font f1 = Estilo.negrita(13.5f);
                Font f2 = Estilo.normal(12f);
                FontMetrics m1 = g.getFontMetrics(f1);
                texto(g, recortar(m1, vacioTitulo, (int) (r.width - 80)), f1, TEXTO, r.x + 60, cy - 2);
                texto(g, recortar(g.getFontMetrics(f2), vacioDetalle, (int) (r.width - 80)), f2, MUTED, r.x + 60,
                        cy + 15);
                return;
            }
            int caben = Math.max(1, (int) (libre / altoFila));
            int n = Math.min(items.size(), caben);
            Font ft = Estilo.negrita(13f);
            Font fd = Estilo.normal(11.5f);
            Font fv = Estilo.negrita(12.5f);
            for (int i = 0; i < n; i++) {
                Item it = items.get(i);
                double y = y0 + i * altoFila;
                Rectangle2D.Double fila = new Rectangle2D.Double(r.x + 8, y, r.width - 16, altoFila - 2);
                Object k = "it" + i;
                if (it.accion != null) {
                    zona(fila, k, it.accion, it.tip);
                }
                boolean encima = sobre(k);
                if (encima) {
                    g.setColor(FILA_HOVER);
                    g.fill(new RoundRectangle2D.Double(fila.x, fila.y, fila.width, fila.height, 14, 14));
                }
                double cy = fila.y + fila.height / 2;
                double lado = Math.min(34, altoFila - 10);
                capsula(g, fila.x + 8, cy - lado / 2, lado, 11, it.bg, it.icono, it.fg, lado * 0.55);
                double xt = fila.x + 8 + lado + 11;
                double xr = fila.x + fila.width - 10;
                if (flechas && it.accion != null) {
                    IconoSvg.de("chevron").pintar(g, xr - 16 + (encima ? 2 : 0), cy - 8, 16,
                            encima ? VERDE : APAGADO);
                    xr -= 22;
                }
                if (it.derecha != null) {
                    int wd = ancho(g, fv, it.derecha);
                    texto(g, it.derecha, fv, it.colorDerecha, xr - wd, cy + 4.3);
                    xr -= wd + 12;
                }
                int disp = (int) (xr - xt);
                FontMetrics mt = g.getFontMetrics(ft);
                FontMetrics md = g.getFontMetrics(fd);
                boolean dos = it.detalle != null && !it.detalle.isEmpty() && altoFila >= 34;
                if (dos) {
                    texto(g, recortar(mt, it.titulo, disp), ft, TEXTO, xt, cy - 2);
                    texto(g, recortar(md, it.detalle, disp), fd, MUTED, xt, cy + 13);
                } else {
                    texto(g, recortar(mt, it.titulo, disp), ft, TEXTO, xt, cy + 4.5);
                }
            }
        }
    }

    // ------------------------------------------------------------------ distribución

    /**
     * Distribución del menú: bienvenida, tira de KPIs, píldoras y panel inferior en dos columnas (~58 % / ~42 %).
     * Los alturas fijas son las del diseño; el panel inferior toma todo el espacio restante, así que se adapta a
     * pantallas de laptop (1366x768) y de escritorio (1920x1080) sin recortes.
     */
    public static final class Distribucion implements LayoutManager2 {

        public static final int PAD_X = 22;
        public static final int PAD_Y = 12;
        public static final int GAP = 12;
        public static final int ALTO_BIENVENIDA = 54;
        public static final int ALTO_KPI = 82;
        public static final int ALTO_PILDORA = 42;
        public static final int ALTO_ATENCION = 156;
        public static final int ALTO_BAJO_MIN = 300;

        private Component bienvenida;
        private Component izquierda;
        private Component derechaArriba;
        private Component derechaAbajo;
        private final List<Component> kpis = new ArrayList<Component>();
        private final List<Component> pildoras = new ArrayList<Component>();

        @Override
        public void addLayoutComponent(Component c, Object rol) {
            if ("bienvenida".equals(rol)) {
                bienvenida = c;
            } else if ("kpi".equals(rol)) {
                kpis.add(c);
            } else if ("pildora".equals(rol)) {
                pildoras.add(c);
            } else if ("izquierda".equals(rol)) {
                izquierda = c;
            } else if ("derechaArriba".equals(rol)) {
                derechaArriba = c;
            } else if ("derechaAbajo".equals(rol)) {
                derechaAbajo = c;
            }
        }

        @Override
        public void addLayoutComponent(String nombre, Component c) {
            addLayoutComponent(c, nombre);
        }

        @Override
        public void removeLayoutComponent(Component c) {
            kpis.remove(c);
            pildoras.remove(c);
            if (c == bienvenida) {
                bienvenida = null;
            }
            if (c == izquierda) {
                izquierda = null;
            }
            if (c == derechaArriba) {
                derechaArriba = null;
            }
            if (c == derechaAbajo) {
                derechaAbajo = null;
            }
        }

        private int altoFijo() {
            int h = PAD_Y * 2;
            if (bienvenida != null) {
                h += ALTO_BIENVENIDA + GAP;
            }
            if (!kpis.isEmpty()) {
                h += ALTO_KPI + GAP;
            }
            if (!pildoras.isEmpty()) {
                h += ALTO_PILDORA + GAP;
            }
            return h;
        }

        @Override
        public Dimension preferredLayoutSize(Container p) {
            boolean hayBajo = izquierda != null || derechaArriba != null || derechaAbajo != null;
            return new Dimension(980, altoFijo() + (hayBajo ? ALTO_BAJO_MIN + 40 : 0));
        }

        @Override
        public Dimension minimumLayoutSize(Container p) {
            boolean hayBajo = izquierda != null || derechaArriba != null || derechaAbajo != null;
            return new Dimension(900, altoFijo() + (hayBajo ? ALTO_BAJO_MIN : 0));
        }

        @Override
        public Dimension maximumLayoutSize(Container p) {
            return new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE);
        }

        @Override
        public float getLayoutAlignmentX(Container p) {
            return 0.5f;
        }

        @Override
        public float getLayoutAlignmentY(Container p) {
            return 0.5f;
        }

        @Override
        public void invalidateLayout(Container p) {
        }

        private static void visual(Component c, int x, int y, int w, int h) {
            c.setBounds(x - M, y - M, w + 2 * M, h + 2 * M);
        }

        @Override
        public void layoutContainer(Container p) {
            int w = p.getWidth() - 2 * PAD_X;
            int y = PAD_Y;
            if (bienvenida != null) {
                bienvenida.setBounds(PAD_X, y, w, ALTO_BIENVENIDA);
                y += ALTO_BIENVENIDA + GAP;
            }
            if (!kpis.isEmpty()) {
                int n = kpis.size();
                int util = w - GAP * (n - 1);
                int x = PAD_X;
                for (int i = 0; i < n; i++) {
                    int cw = util / n + (i < util % n ? 1 : 0);
                    visual(kpis.get(i), x, y, cw, ALTO_KPI);
                    x += cw + GAP;
                }
                y += ALTO_KPI + GAP;
            }
            if (!pildoras.isEmpty()) {
                int x = PAD_X;
                for (Component c : pildoras) {
                    int cw = c.getPreferredSize().width - 2 * M;
                    visual(c, x, y, cw, ALTO_PILDORA);
                    x += cw + 10;
                }
                y += ALTO_PILDORA + GAP;
            }
            int bajo = Math.max(ALTO_BAJO_MIN, p.getHeight() - PAD_Y - y);
            boolean derecha = derechaArriba != null || derechaAbajo != null;
            if (izquierda != null && derecha) {
                int wi = (int) Math.round((w - GAP) * 0.58);
                int wd = w - GAP - wi;
                visual(izquierda, PAD_X, y, wi, bajo);
                columnaDerecha(PAD_X + wi + GAP, y, wd, bajo);
            } else if (izquierda != null) {
                visual(izquierda, PAD_X, y, w, bajo);
            } else if (derecha) {
                columnaDerecha(PAD_X, y, w, bajo);
            }
        }

        private void columnaDerecha(int x, int y, int w, int alto) {
            if (derechaArriba != null && derechaAbajo != null) {
                int hA = Math.max(ALTO_ATENCION, (int) ((alto - GAP) * 0.42));
                if (derechaArriba instanceof PanelLista) {
                    // Con más avisos (morosos, fichas, contratos) la tarjeta crece para que se vean todos.
                    hA = Math.max(hA, ((PanelLista) derechaArriba).altoSugerido());
                }
                hA = Math.min(hA, alto - GAP - 120);
                visual(derechaArriba, x, y, w, hA);
                visual(derechaAbajo, x, y + hA + GAP, w, alto - hA - GAP);
            } else if (derechaArriba != null) {
                visual(derechaArriba, x, y, w, alto);
            } else if (derechaAbajo != null) {
                visual(derechaAbajo, x, y, w, alto);
            }
        }
    }

    /** Contenedor que acompaña el ancho de la ventana y solo desplaza en vertical si la altura no alcanza. */
    public static final class Contenido extends JPanel implements Scrollable {

        public Contenido() {
            super(new Distribucion());
            setOpaque(false);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visible, int orientation, int direction) {
            return 24;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visible, int orientation, int direction) {
            return orientation == SwingConstants.VERTICAL ? Math.max(48, visible.height - 48) : visible.width;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            Container padre = getParent();
            return padre != null && padre.getHeight() >= getMinimumSize().height;
        }
    }
}
