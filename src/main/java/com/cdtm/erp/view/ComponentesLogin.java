package com.cdtm.erp.view;

import com.cdtm.erp.util.Estilo;
import com.cdtm.erp.util.OjoIcon;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsConfiguration;
import java.awt.FontMetrics;
import java.awt.GridBagLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.TextAttribute;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.plaf.basic.BasicButtonUI;

/**
 * Piezas visuales de la pantalla de inicio de sesión: fondo con ondas, tarjeta con sombra,
 * campos redondeados, botón con barra de progreso y la transición crossfade entre vistas.
 * Todo se dibuja con Java2D (sin librerías externas) y se anima con {@link javax.swing.Timer} a ~60 FPS.
 */
public final class ComponentesLogin {

    // Paleta institucional
    static final Color ESMERALDA = new Color(0x1B6535);
    static final Color PROFUNDO = new Color(0x0F3D20);
    static final Color DORADO = new Color(0xD4AF37);
    static final Color SUPERFICIE = new Color(0xF4F7F5);
    static final Color CAMPO = new Color(0xF5F8F6);
    static final Color VERDE_CLARO = new Color(0xDCEFE4);
    static final Color BORDE_CAMPO = new Color(0xD3DDD6);
    static final Color BORDE_TARJETA = new Color(0xE1E8E3);
    static final Color TEXTO = new Color(0x17231C);
    static final Color ETIQUETA = new Color(0x3F5046);
    static final Color MUTED = new Color(0x62705F);
    static final Color ROJO = new Color(0xC0262D);

    static final int ANCHO_CONTENIDO = 360;
    static final int ARCO_TARJETA = 24;
    static final int ARCO_CAMPO = 12;
    private static final int PERIODO_MS = 16; // ~60 FPS

    private ComponentesLogin() {
    }

    // ------------------------------------------------------------------ utilidades

    static Color mezclar(Color a, Color b, float t) {
        float u = Math.max(0f, Math.min(1f, t));
        return new Color(
                Math.round(a.getRed() + (b.getRed() - a.getRed()) * u),
                Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * u),
                Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * u));
    }

    static Color conAlfa(Color c, int alfa) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, alfa)));
    }

    /** Easing de salida suave (cúbico). */
    static double suavizar(double t) {
        double u = 1 - Math.max(0, Math.min(1, t));
        return 1 - u * u * u;
    }

    /** Anima de 0 a 1 durante {@code duracionMs}; llama a {@code fotograma} en cada tick y a {@code fin} al terminar. */
    static Timer animar(int duracionMs, DoubleConsumer fotograma, Runnable fin) {
        final long inicio = System.nanoTime();
        final Timer timer = new Timer(PERIODO_MS, null);
        timer.addActionListener(e -> {
            double t = Math.min(1.0, (System.nanoTime() - inicio) / (duracionMs * 1_000_000.0));
            fotograma.accept(t);
            if (t >= 1.0) {
                timer.stop();
                if (fin != null) {
                    fin.run();
                }
            }
        });
        timer.setInitialDelay(0);
        timer.start();
        return timer;
    }

    private static void suavizarGraficos(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    /**
     * Foto de un componente a la resolución real de la pantalla (escala de Windows incluida), para que el texto
     * de las animaciones coincida con el dibujo normal y no se vea recortado ni borroso.
     */
    static BufferedImage foto(Component c, Consumer<Graphics2D> pintar) {
        GraphicsConfiguration gc = c.getGraphicsConfiguration();
        double ex = gc == null ? 1.0 : gc.getDefaultTransform().getScaleX();
        double ey = gc == null ? 1.0 : gc.getDefaultTransform().getScaleY();
        int w = Math.max(1, c.getWidth());
        int h = Math.max(1, c.getHeight());
        BufferedImage img = new BufferedImage((int) Math.ceil(w * ex), (int) Math.ceil(h * ey),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.scale(ex, ey);
        pintar.accept(g);
        g.dispose();
        return img;
    }

    private static void forzarLayout(Component c) {
        if (c instanceof java.awt.Container) {
            java.awt.Container k = (java.awt.Container) c;
            k.doLayout();
            for (Component h : k.getComponents()) {
                forzarLayout(h);
            }
        }
    }

    // ------------------------------------------------------------------ etiquetas

    static JLabel etiqueta(String texto, Font fuente, Color color) {
        JLabel l = new JLabel(texto);
        l.setFont(fuente);
        l.setForeground(color);
        return l;
    }

    static JLabel etiquetaCampo(String texto) {
        return etiqueta(texto, Estilo.negrita(12), ETIQUETA);
    }

    /** Texto de apoyo que se ajusta al ancho del contenido. */
    static JLabel parrafo(String texto) {
        JLabel l = etiqueta("", Estilo.normal(13), MUTED);
        l.setVerticalAlignment(SwingConstants.TOP);
        asignarParrafo(l, texto);
        return l;
    }

    static void asignarParrafo(JLabel l, String texto) {
        l.setText("<html><div style='width:" + ANCHO_CONTENIDO + "px'>" + escapar(texto) + "</div></html>");
    }

    /** Zona de mensajes de estado: reserva {@code alto} px para que la tarjeta no salte al aparecer un texto. */
    static JLabel zonaMensaje(int alto) {
        JLabel l = etiqueta(" ", Estilo.normal(12.5f), ROJO);
        l.setVerticalAlignment(SwingConstants.TOP);
        l.setHorizontalAlignment(SwingConstants.CENTER);
        l.setPreferredSize(new Dimension(ANCHO_CONTENIDO, alto));
        return l;
    }

    static void mensaje(JLabel l, String texto, Color color) {
        String clave = color.getRGB() + "|" + texto;
        if (clave.equals(l.getClientProperty("cdtm.mensaje"))) {
            return; // la cuenta regresiva repite el mismo texto: evita recomponer el HTML
        }
        l.putClientProperty("cdtm.mensaje", clave);
        l.setForeground(color);
        if (texto == null || texto.trim().isEmpty()) {
            l.setText(" ");
        } else {
            l.setText("<html><div style='width:" + ANCHO_CONTENIDO + "px;text-align:center'>"
                    + escapar(texto) + "</div></html>");
        }
    }

    private static String escapar(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br>");
    }

    /** Pequeña barra dorada, acento institucional bajo el logo o el título. */
    static JComponent acentoDorado() {
        return new AcentoDorado();
    }

    /** La barra dorada como clase con nombre, para poder colocarla desde el diseñador de formularios. */
    public static final class AcentoDorado extends JComponent {

        public AcentoDorado() {
            setPreferredSize(new Dimension(40, 3));
            setMinimumSize(new Dimension(40, 3));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            suavizarGraficos(g2);
            g2.setColor(DORADO);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), getHeight(), getHeight()));
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------ transición numérica

    /** Lleva un valor entre 0 y 1 hacia una meta de forma gradual (hover, foco). */
    static final class Transicion {

        private final Timer timer;
        private final float paso;
        private float valor;
        private float meta;

        Transicion(int duracionMs, Runnable repintar) {
            paso = (float) PERIODO_MS / duracionMs;
            timer = new Timer(PERIODO_MS, e -> {
                if (valor < meta) {
                    valor = Math.min(meta, valor + paso);
                } else {
                    valor = Math.max(meta, valor - paso);
                }
                repintar.run();
                if (valor == meta) {
                    ((Timer) e.getSource()).stop();
                }
            });
        }

        void hacia(float nueva) {
            meta = nueva;
            if (valor != meta && !timer.isRunning()) {
                timer.start();
            }
        }

        float valor() {
            return valor;
        }
    }

    // ------------------------------------------------------------------ fondo

    /** Degradado institucional con ondas y curvas vectoriales sutiles, cacheado por tamaño. */
    public static final class Fondo extends JPanel {

        private BufferedImage cache;

        public Fondo() {
            super(new GridBagLayout());
            setOpaque(true);
            setBackground(PROFUNDO);
        }

        @Override
        protected void paintComponent(Graphics g) {
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) {
                return;
            }
            if (cache == null || cache.getWidth() != w || cache.getHeight() != h) {
                cache = dibujar(w, h);
            }
            g.drawImage(cache, 0, 0, null);
        }

        private static BufferedImage dibujar(int w, int h) {
            BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = img.createGraphics();
            suavizarGraficos(g);
            g.setPaint(new LinearGradientPaint(0, 0, w, h, new float[] {0f, 0.55f, 1f},
                    new Color[] {PROFUNDO, mezclar(PROFUNDO, ESMERALDA, 0.55f), ESMERALDA}));
            g.fillRect(0, 0, w, h);

            // Halo de luz arriba a la derecha.
            float radio = Math.max(w, h) * 0.6f;
            g.setPaint(new RadialGradientPaint(new Point2D.Float(w * 0.82f, h * 0.08f), radio,
                    new float[] {0f, 1f}, new Color[] {new Color(255, 255, 255, 30), new Color(255, 255, 255, 0)}));
            g.fillRect(0, 0, w, h);

            // Arcos concéntricos muy tenues que dan profundidad.
            g.setStroke(new BasicStroke(1.2f));
            for (int i = 0; i < 4; i++) {
                float r = Math.min(w, h) * (0.38f + 0.12f * i);
                g.setColor(new Color(255, 255, 255, 15 - i * 3));
                g.draw(new Ellipse2D.Float(w * 0.82f - r, h * 0.08f - r, 2 * r, 2 * r));
            }

            // Ondas apiladas (de atrás hacia adelante) y dos hilos dorados.
            relleno(g, w, h, 0.66f, 0.060f, 1.15, 0.4, new Color(255, 255, 255, 12));
            relleno(g, w, h, 0.77f, 0.050f, 1.70, 1.6, new Color(255, 255, 255, 14));
            relleno(g, w, h, 0.88f, 0.040f, 2.20, 2.9, conAlfa(PROFUNDO, 110));
            hilo(g, w, h, 0.66f, 0.060f, 1.15, 0.4, conAlfa(DORADO, 38), 1.0f);
            hilo(g, w, h, 0.77f, 0.050f, 1.70, 1.6, conAlfa(DORADO, 90), 1.6f);
            g.dispose();
            return img;
        }

        private static double y(int x, int w, int h, float base, float amp, double ciclos, double fase) {
            double u = 2 * Math.PI * x / Math.max(w, 1);
            double onda = Math.sin(fase + ciclos * u) + 0.35 * Math.sin(2 * fase + ciclos * 2.7 * u);
            return h * base + h * amp * onda;
        }

        private static void relleno(Graphics2D g, int w, int h, float base, float amp, double ciclos, double fase,
                Color c) {
            Path2D.Double p = new Path2D.Double();
            p.moveTo(0, h);
            for (int x = 0; x <= w + 4; x += 4) {
                p.lineTo(x, y(x, w, h, base, amp, ciclos, fase));
            }
            p.lineTo(w + 4, h);
            p.closePath();
            g.setColor(c);
            g.fill(p);
        }

        private static void hilo(Graphics2D g, int w, int h, float base, float amp, double ciclos, double fase,
                Color c, float grosor) {
            Path2D.Double p = new Path2D.Double();
            p.moveTo(0, y(0, w, h, base, amp, ciclos, fase));
            for (int x = 4; x <= w + 4; x += 4) {
                p.lineTo(x, y(x, w, h, base, amp, ciclos, fase));
            }
            g.setStroke(new BasicStroke(grosor, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(c);
            g.draw(p);
        }
    }

    // ------------------------------------------------------------------ tarjeta

    /**
     * Tarjeta central: sombra difusa, borde fino y esquinas redondeadas. Admite una animación de
     * entrada/salida (opacidad + desplazamiento vertical) dibujando una foto de sí misma.
     */
    public static final class Tarjeta extends JPanel {

        static final int SOMBRA = 36;
        private static final int CAPAS_SOMBRA = 18;

        private boolean congelada;
        private float opacidad = 1f;
        private int desplazamiento;
        private BufferedImage foto;
        private int fotoAncho;
        private int fotoAlto;

        public Tarjeta() {
            super(new BorderLayout());
            setOpaque(false);
        }

        /** Muestra la tarjeta con la opacidad y el desplazamiento indicados. */
        void fotograma(float nuevaOpacidad, int dy) {
            congelada = true;
            opacidad = Math.max(0f, Math.min(1f, nuevaOpacidad));
            desplazamiento = dy;
            repaint();
        }

        /** Vuelve al dibujo normal (con componentes vivos). */
        void liberar() {
            congelada = false;
            foto = null;
            repaint();
        }

        @Override
        public void paint(Graphics g) {
            if (!congelada) {
                super.paint(g);
                return;
            }
            if (foto == null || fotoAncho != getWidth() || fotoAlto != getHeight()) {
                foto = capturar();
                fotoAncho = getWidth();
                fotoAlto = getHeight();
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setComposite(AlphaComposite.SrcOver.derive(opacidad));
            g2.drawImage(foto, 0, desplazamiento, getWidth(), getHeight(), null);
            g2.dispose();
        }

        private BufferedImage capturar() {
            congelada = false;
            try {
                return foto(this, gi -> super.paint(gi));
            } finally {
                congelada = true;
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            suavizarGraficos(g2);
            int x = SOMBRA;
            int y = SOMBRA;
            int w = getWidth() - 2 * SOMBRA;
            int h = getHeight() - 2 * SOMBRA;
            for (int k = CAPAS_SOMBRA - 1; k >= 0; k--) {
                float e = k * 1.2f;
                int alfa = Math.round(255 * 0.028f * (1f - k / (float) CAPAS_SOMBRA));
                g2.setColor(new Color(0, 0, 0, alfa));
                g2.fill(new RoundRectangle2D.Float(x - e, y - e + 10, w + 2 * e, h + 2 * e,
                        ARCO_TARJETA + 2 * e, ARCO_TARJETA + 2 * e));
            }
            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Float(x, y, w, h, ARCO_TARJETA, ARCO_TARJETA));
            g2.setColor(BORDE_TARJETA);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, w - 1, h - 1, ARCO_TARJETA, ARCO_TARJETA));
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------ crossfade

    /**
     * Contenedor de vistas superpuestas: solo una es visible y el cambio entre ellas se hace con un
     * crossfade (con un leve desplazamiento vertical) sin salir de la tarjeta.
     */
    public static final class Crossfade extends JPanel {

        private JComponent actual;
        private BufferedImage fotoSaliente;
        private BufferedImage fotoEntrante;
        private double avance;
        private boolean animando;

        public Crossfade() {
            super(null);
            setOpaque(false);
        }

        /** Marca como vista activa una que ya viene colocada desde el diseño del formulario. */
        void establecerActual(JComponent vista) {
            actual = vista;
        }

        void agregarVista(JComponent vista, boolean activa) {
            add(vista);
            vista.setVisible(activa);
            if (activa) {
                actual = vista;
            }
        }

        boolean estaAnimando() {
            return animando;
        }

        JComponent vistaActual() {
            return actual;
        }

        @Override
        public void doLayout() {
            for (Component c : getComponents()) {
                c.setBounds(0, 0, getWidth(), getHeight());
            }
        }

        @Override
        public Dimension getPreferredSize() {
            int w = 0;
            int h = 0;
            for (Component c : getComponents()) {
                Dimension d = c.getPreferredSize();
                w = Math.max(w, d.width);
                h = Math.max(h, d.height);
            }
            return new Dimension(w, h);
        }

        @Override
        public Dimension getMinimumSize() {
            return getPreferredSize();
        }

        void mostrar(JComponent destino, Runnable alTerminar) {
            if (animando || destino == actual) {
                return;
            }
            final JComponent saliente = actual;
            if (saliente == null || !isShowing() || getWidth() <= 0 || getHeight() <= 0) {
                if (saliente != null) {
                    saliente.setVisible(false);
                }
                destino.setVisible(true);
                actual = destino;
                revalidate();
                repaint();
                if (alTerminar != null) {
                    alTerminar.run();
                }
                return;
            }
            destino.setVisible(true);
            destino.setBounds(0, 0, getWidth(), getHeight());
            forzarLayout(destino);
            fotoSaliente = capturar(saliente);
            fotoEntrante = capturar(destino);
            saliente.setVisible(false);
            destino.setVisible(false);
            animando = true;
            avance = 0;
            repaint();
            animar(260, t -> {
                avance = t;
                repaint();
            }, () -> {
                animando = false;
                fotoSaliente = null;
                fotoEntrante = null;
                destino.setVisible(true);
                actual = destino;
                revalidate();
                repaint();
                if (alTerminar != null) {
                    alTerminar.run();
                }
            });
        }

        private static BufferedImage capturar(JComponent c) {
            return foto(c, g -> c.paint(g));
        }

        @Override
        protected void paintChildren(Graphics g) {
            if (!animando) {
                super.paintChildren(g);
                return;
            }
            double e = suavizar(avance);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setComposite(AlphaComposite.SrcOver.derive((float) (1 - e)));
            g2.drawImage(fotoSaliente, 0, (int) Math.round(-6 * e), getWidth(), getHeight(), null);
            g2.setComposite(AlphaComposite.SrcOver.derive((float) e));
            g2.drawImage(fotoEntrante, 0, (int) Math.round(8 * (1 - e)), getWidth(), getHeight(), null);
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------ campos

    /**
     * Envuelve un campo de texto en un contenedor redondeado (arco 12) con fondo suave, padding cómodo y un
     * borde que cambia suavemente a verde esmeralda al recibir el foco. Admite un accesorio a la derecha.
     */
    public static final class CampoRedondeado extends JPanel {

        private JTextField campo;
        private final Transicion foco = new Transicion(170, this::repaint);

        public CampoRedondeado() {
            super(new BorderLayout(8, 0));
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(11, 14, 11, 12));
        }

        CampoRedondeado(JTextField campo, JComponent accesorio) {
            this();
            add(campo, BorderLayout.CENTER);
            if (accesorio != null) {
                add(accesorio, BorderLayout.EAST);
            }
            enlazar(campo);
        }

        /**
         * Da estilo al campo y escucha su foco. Lo usa el formulario, que ya coloca el campo (y el ojo) dentro
         * del contenedor desde el diseño.
         */
        void enlazar(JTextField campo) {
            this.campo = campo;
            campo.setOpaque(false);
            campo.setBorder(null);
            campo.setFont(Estilo.normal(14));
            campo.setForeground(TEXTO);
            campo.setCaretColor(ESMERALDA);
            campo.setSelectionColor(new Color(0xBFE0CC));
            campo.setSelectedTextColor(TEXTO);
            campo.setDisabledTextColor(MUTED);
            campo.addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    foco.hacia(1f);
                }

                @Override
                public void focusLost(FocusEvent e) {
                    foco.hacia(0f);
                }
            });
            campo.addPropertyChangeListener("enabled", e -> repaint());
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    campo.requestFocusInWindow();
                }
            });
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(ANCHO_CONTENIDO, super.getPreferredSize().height);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            suavizarGraficos(g2);
            int w = getWidth();
            int h = getHeight();
            float f = foco.valor();
            boolean activo = campo == null || campo.isEnabled();
            Color fondo = mezclar(CAMPO, Color.WHITE, 0.6f * f);
            Color borde = mezclar(BORDE_CAMPO, ESMERALDA, f);
            if (!activo) {
                fondo = mezclar(CAMPO, SUPERFICIE, 0.7f);
                borde = mezclar(BORDE_CAMPO, Color.WHITE, 0.4f);
            }
            g2.setColor(fondo);
            g2.fillRoundRect(0, 0, w, h, ARCO_CAMPO, ARCO_CAMPO);
            if (f > 0f) {
                g2.setColor(conAlfa(ESMERALDA, Math.round(46 * f)));
                g2.setStroke(new BasicStroke(3f));
                g2.drawRoundRect(1, 1, w - 3, h - 3, ARCO_CAMPO, ARCO_CAMPO);
            }
            g2.setStroke(new BasicStroke(1f));
            g2.setColor(borde);
            g2.drawRoundRect(0, 0, w - 1, h - 1, ARCO_CAMPO, ARCO_CAMPO);
            g2.dispose();
        }
    }

    /** Ícono vectorial (Graphics2D) para mostrar u ocultar el contenido de un campo de contraseña. */
    public static final class BotonOjo extends JComponent {

        private static final int TAM = 20;

        private JPasswordField campo;
        private char ecoOriginal;
        private final Transicion hover = new Transicion(130, this::repaint);
        private boolean claveVisible;

        public BotonOjo() {
            setOpaque(false);
            setFocusable(false);
            setPreferredSize(new Dimension(24, 24));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText("Mostrar contraseña");
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover.hacia(1f);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover.hacia(0f);
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    if (SwingUtilities.isLeftMouseButton(e) && contains(e.getPoint())) {
                        alternar();
                    }
                }
            });
        }

        BotonOjo(JPasswordField campo) {
            this();
            enlazar(campo);
        }

        /** Enlaza el campo de contraseña que este ojo muestra u oculta. */
        void enlazar(JPasswordField campo) {
            this.campo = campo;
            this.ecoOriginal = campo.getEchoChar();
        }

        private void alternar() {
            if (campo == null) {
                return;
            }
            claveVisible = !claveVisible;
            campo.setEchoChar(claveVisible ? (char) 0 : ecoOriginal);
            setToolTipText(claveVisible ? "Ocultar contraseña" : "Mostrar contraseña");
            campo.requestFocusInWindow();
            repaint();
        }

        /** Vuelve a ocultar el contenido (al limpiar o salir del formulario). */
        void ocultar() {
            if (claveVisible && campo != null) {
                claveVisible = false;
                campo.setEchoChar(ecoOriginal);
                setToolTipText("Mostrar contraseña");
                repaint();
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            suavizarGraficos(g2);
            g2.translate((getWidth() - TAM) / 2.0, (getHeight() - TAM) / 2.0);
            g2.scale(TAM / 24.0, TAM / 24.0);
            Color color = mezclar(MUTED, ESMERALDA, hover.valor());
            new OjoIcon(claveVisible, color).paintIcon(this, g2, 0, 0);
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------ botones

    /**
     * Botón principal: hover suave y, al "cargar", una barra de progreso interna (fondo verde claro que se rellena
     * de izquierda a derecha en esmeralda).
     */
    public static final class BotonProgreso extends JButton {

        private final Transicion hover = new Transicion(150, this::repaint);
        private double progreso;
        private boolean cargando;
        private String textoOriginal;
        private Timer temporizador;

        public BotonProgreso() {
            this("");
        }

        BotonProgreso(String texto) {
            super(texto);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
            setFont(Estilo.negrita(14));
            setForeground(Color.WHITE);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (isEnabled()) {
                        hover.hacia(1f);
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover.hacia(0f);
                }
            });
        }

        @Override
        public void setEnabled(boolean b) {
            super.setEnabled(b);
            if (!b) {
                hover.hacia(0f);
            }
            repaint();
        }

        /** Empieza la barra: avanza rápido y se frena cerca del 90 % hasta que se llame a {@link #completar}. */
        void iniciarCarga(String texto) {
            detenerTemporizador();
            textoOriginal = getText();
            setText(texto);
            cargando = true;
            progreso = 0;
            setEnabled(false);
            temporizador = new Timer(PERIODO_MS, e -> {
                progreso += (0.90 - progreso) * 0.035;
                repaint();
            });
            temporizador.start();
        }

        /** Lleva la barra al 100 % y avisa al terminar. */
        void completar(Runnable fin) {
            detenerTemporizador();
            final double desde = progreso;
            temporizador = animar(240, t -> {
                progreso = desde + (1 - desde) * suavizar(t);
                repaint();
            }, fin);
        }

        /** Cancela la barra y devuelve el botón a su estado normal. */
        void detenerCarga() {
            detenerTemporizador();
            cargando = false;
            progreso = 0;
            if (textoOriginal != null) {
                setText(textoOriginal);
                textoOriginal = null;
            }
            setEnabled(true);
            repaint();
        }

        private void detenerTemporizador() {
            if (temporizador != null) {
                temporizador.stop();
                temporizador = null;
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            suavizarGraficos(g2);
            int w = getWidth();
            int h = getHeight();
            int arco = ARCO_CAMPO;
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            String texto = getText();
            int tx = (w - fm.stringWidth(texto)) / 2;
            int ty = (h - fm.getHeight()) / 2 + fm.getAscent();
            Shape forma = new RoundRectangle2D.Float(0, 0, w, h, arco, arco);

            if (cargando) {
                g2.setColor(conAlfa(VERDE_CLARO, 235));
                g2.fill(forma);
                int ancho = (int) Math.round(w * Math.max(0, Math.min(1, progreso)));
                Area relleno = new Area(forma);
                relleno.intersect(new Area(new Rectangle2D.Float(0, 0, ancho, h)));
                Area restante = new Area(forma);
                restante.subtract(new Area(new Rectangle2D.Float(0, 0, ancho, h)));
                g2.setColor(ESMERALDA);
                g2.fill(relleno);
                Shape clipOriginal = g2.getClip();
                g2.setClip(relleno);
                g2.setColor(Color.WHITE);
                g2.drawString(texto, tx, ty);
                g2.setClip(restante);
                g2.setColor(ESMERALDA);
                g2.drawString(texto, tx, ty);
                g2.setClip(clipOriginal);
            } else {
                float f = hover.valor();
                Color color = mezclar(ESMERALDA, PROFUNDO, 0.55f * f);
                if (getModel().isPressed()) {
                    color = mezclar(color, PROFUNDO, 0.5f);
                }
                if (!isEnabled()) {
                    color = mezclar(color, Color.WHITE, 0.55f);
                }
                g2.setColor(color);
                g2.fill(forma);
                if (f > 0f && isEnabled()) {
                    Shape clipOriginal = g2.getClip();
                    g2.setClip(forma);
                    g2.setColor(conAlfa(DORADO, Math.round(255 * f)));
                    g2.fillRect(0, h - 3, w, 3);
                    g2.setClip(clipOriginal);
                }
                g2.setColor(isEnabled() ? Color.WHITE : new Color(255, 255, 255, 235));
                g2.drawString(texto, tx, ty);
            }
            g2.dispose();
        }
    }

    /** Enlace discreto: sin borde ni fondo, se subraya al pasar el cursor o recibir el foco. */
    public static final class Enlace extends JButton {

        public Enlace() {
            this("");
        }

        Enlace(String texto) {
            super(texto);
            final Font normal = Estilo.normal(12.5f);
            final Map<TextAttribute, Object> subrayado = new HashMap<>();
            subrayado.put(TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON);
            final Font subrayada = normal.deriveFont(subrayado);
            setUI(new BasicButtonUI());
            setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
            setMargin(new java.awt.Insets(0, 0, 0, 0));
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setHorizontalAlignment(SwingConstants.LEADING);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setFont(normal);
            setForeground(ESMERALDA);
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    setFont(subrayada);
                    setForeground(PROFUNDO);
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (!hasFocus()) {
                        setFont(normal);
                        setForeground(ESMERALDA);
                    }
                }
            });
            addFocusListener(new FocusAdapter() {
                @Override
                public void focusGained(FocusEvent e) {
                    setFont(subrayada);
                    setForeground(PROFUNDO);
                }

                @Override
                public void focusLost(FocusEvent e) {
                    setFont(normal);
                    setForeground(ESMERALDA);
                }
            });
        }
    }
}
