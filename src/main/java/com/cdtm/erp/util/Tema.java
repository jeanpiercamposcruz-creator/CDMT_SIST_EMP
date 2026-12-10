package com.cdtm.erp.util;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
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
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.AbstractBorder;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;

/**
 * Paleta cálida centralizada (marfil / arena con el verde esmeralda y el dorado del escudo CDMT) y los componentes
 * que la usan: lienzo, tarjetas Bento redondeadas, tablas con badges, campos redondeados y pestañas tipo píldora
 * deslizante. Todo se dibuja con Graphics2D, sin depender del Look and Feel. La paleta de {@link Estilo} (usada por
 * los demás módulos) no se toca.
 */
public final class Tema {

    // ------------------------------------------------------------------ paleta
    /** Lienzo general: gris-beige cálido, sin blanco puro. */
    public static final Color FONDO_LIENZO = new Color(0xF3F0E8);
    /** Superficie de tarjetas: blanco hueso cálido. */
    public static final Color FONDO_TARJETA = new Color(0xFAF9F5);
    public static final Color BORDE_TARJETA = new Color(0xE2DDD2);
    /** Superficies secundarias e inputs. */
    public static final Color FONDO_INPUT = new Color(0xEFECE4);
    public static final Color BORDE_INPUT = new Color(0xD9D3C5);
    public static final Color FONDO_PESTANAS = new Color(0xE8E4DA);
    public static final Color HOVER_ARENA = new Color(0xF4F1EA);
    public static final Color SEPARADOR = new Color(0xE9E4D9);

    public static final Color VERDE = new Color(0x1B6535);
    public static final Color VERDE_OSC = new Color(0x124725);
    public static final Color VERDE_HOVER = new Color(0x23804A);
    public static final Color DORADO = new Color(0xC89B3C);
    /** Dorado oscurecido para texto sobre fondos claros. */
    public static final Color DORADO_OSC = new Color(0x8F6A1C);

    /** Fondos de cápsula suaves. */
    public static final Color MENTA = new Color(0xE3EFE7);
    public static final Color CREMA = new Color(0xF7EED7);
    public static final Color CORAL = new Color(0xF9E4E2);
    public static final Color ARENA = new Color(0xE8E4DA);
    /** Azul/gris suave para estados informativos (Permiso, Justificado, Tarjeta). */
    public static final Color AZUL_SUAVE = new Color(0xE4ECF3);
    public static final Color TEXTO_AZUL = new Color(0x3A5876);

    public static final Color TEXTO = new Color(0x1F2A22);
    public static final Color TEXTO_SUAVE = new Color(0x6B6F63);
    public static final Color TEXTO_CREMA = new Color(0x8A5F0C);
    public static final Color TEXTO_CORAL = new Color(0xB23A33);

    /** Radio de las tarjetas. */
    public static final int ARC = 20;
    /** Margen inferior de las tarjetas respecto del borde de la ventana. */
    public static final int MARGEN_INFERIOR = 20;

    private Tema() {
    }

    // ------------------------------------------------------------------ utilidades

    public static void calidad(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    public static Color mezclar(Color a, Color b, double t) {
        t = Math.max(0, Math.min(1, t));
        return new Color(
                (int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
                (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
                (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t));
    }

    /** Traduce un color de la paleta antigua (Estilo) a su equivalente cálido, para reutilizar fábricas de botones. */
    public static Color acento(Color antiguo) {
        if (antiguo == Estilo.VERDE) {
            return VERDE;
        }
        if (antiguo == Estilo.AZUL) {
            return DORADO_OSC;
        }
        if (antiguo == Estilo.ROJO) {
            return TEXTO_CORAL;
        }
        if (antiguo == Estilo.TEXTO) {
            return TEXTO;
        }
        return antiguo;
    }

    /** Icono SVG ({@code /icons}) como {@link Icon} del color indicado. */
    public static Icon icono(final String nombre, final int tam, final Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                calidad(g2);
                IconoSvg.de(nombre).pintar(g2, x, y, tam, color);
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
        };
    }

    /** Barrita vertical redondeada (verde por omisión) que antecede a los títulos de sección. */
    public static Icon marcaSeccion(final Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                calidad(g2);
                g2.setColor(color);
                g2.fill(new RoundRectangle2D.Double(x, y, 4, 18, 4, 4));
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return 4;
            }

            @Override
            public int getIconHeight() {
                return 18;
            }
        };
    }

    /** Color de fondo "real" detrás de un componente: la tarjeta o el primer ancestro opaco. */
    private static Color fondoDetras(Component c) {
        for (Component p = c.getParent(); p != null; p = p.getParent()) {
            if (p instanceof Tarjeta) {
                return p.getBackground();
            }
            if (p.isOpaque() && p.getBackground() != null) {
                return p.getBackground();
            }
        }
        return FONDO_TARJETA;
    }

    // ------------------------------------------------------------------ lienzo, cabecera y títulos

    /** Panel de fondo de una ventana: lienzo cálido plano. */
    public static JPanel lienzo() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(true);
        p.setBackground(FONDO_LIENZO);
        return p;
    }

    /**
     * Cabecera común de los módulos: logo a la izquierda; usuario, Menú y Salir a la derecha. Se llama
     * {@code pnlCabeceraTema} para que {@link Estilo#aplicar} no le imponga el filo verde antiguo.
     */
    public static JPanel cabecera(JLabel lblLogo, JLabel lblUsuario, JButton btnMenu, JButton btnSalir) {
        JPanel cab = new JPanel(new BorderLayout(12, 0));
        cab.setName("pnlCabeceraTema");
        cab.setOpaque(true);
        cab.setBackground(FONDO_TARJETA);
        cab.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(200, 155, 60, 150)),
                BorderFactory.createEmptyBorder(8, 18, 8, 18)));
        cab.add(lblLogo, BorderLayout.WEST);
        JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        der.setOpaque(false);
        lblUsuario.setForeground(TEXTO_SUAVE);
        der.add(lblUsuario);
        if (btnMenu != null) {
            der.add(btnMenu);
        }
        der.add(btnSalir);
        cab.add(der, BorderLayout.EAST);
        return cab;
    }

    /** Título de página (24 px, el prefijo {@code lblTitulo} lo deja a Estilo) con icono SVG verde. */
    public static JLabel titulo(String texto, String iconoSvg) {
        JLabel l = new JLabel(texto);
        l.setName("lblTituloTema");
        // la fuente se fija ya (no solo por nombre) para que el tamaño preferido no quede calculado con otra
        l.setFont(Estilo.negrita(24));
        l.setForeground(TEXTO);
        if (iconoSvg != null) {
            l.setIcon(icono(iconoSvg, 26, VERDE));
            l.setIconTextGap(12);
        }
        return l;
    }

    /** Título de sección dentro de una tarjeta: barrita verde y texto en negrita. */
    public static JLabel tituloSeccion(String texto) {
        JLabel l = new JLabel(texto);
        l.setName("lblNegSeccion");
        l.putClientProperty("tema.fuente", Estilo.negrita(15f));
        l.setFont(Estilo.negrita(15f));
        l.setForeground(TEXTO);
        l.setIcon(marcaSeccion(DORADO));
        l.setIconTextGap(10);
        return l;
    }

    /** Barra superior de una tarjeta: título de sección a la izquierda y controles opcionales a la derecha. */
    public static JPanel barraSeccion(String titulo, JComponent derecha) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        p.add(tituloSeccion(titulo), BorderLayout.WEST);
        if (derecha != null) {
            p.add(derecha, BorderLayout.EAST);
        }
        return p;
    }

    /** Etiqueta de campo/filtro (texto atenuado, 12 px). */
    public static JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setName("lblEtTema");
        l.setFont(Estilo.normal(12f));
        l.setForeground(TEXTO_SUAVE);
        return l;
    }

    // ------------------------------------------------------------------ botones

    public static JButton botonRelleno(String texto, Color fondo) {
        JButton b = new JButton(texto);
        b.setOpaque(true);
        b.setBackground(fondo);
        b.setForeground(Color.WHITE);
        return b;
    }

    public static JButton botonContorno(String texto, Color color) {
        JButton b = new JButton(texto);
        b.setOpaque(false);
        b.setBackground(FONDO_TARJETA);
        b.setForeground(color);
        return b;
    }

    // ------------------------------------------------------------------ tarjeta Bento

    /** Tarjeta marfil redondeada con borde fino y una sombra apenas insinuada. Rellena con {@code getBackground()}. */
    public static class Tarjeta extends JPanel {

        private int arc;
        private int anchoFijo;

        public Tarjeta() {
            this(new BorderLayout());
        }

        public Tarjeta(LayoutManager lm) {
            this(lm, ARC);
        }

        public Tarjeta(LayoutManager lm, int arc) {
            super(lm);
            this.arc = arc;
            setOpaque(false);
            setBackground(FONDO_TARJETA);
            setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        }

        public int getArc() {
            return arc;
        }

        /** Radio de las esquinas (20 por defecto; 50 deja la tarjeta en forma de cápsula). */
        public void setArc(int arc) {
            this.arc = arc;
            repaint();
        }

        public int getAnchoFijo() {
            return anchoFijo;
        }

        /** Ancho preferido fijo en px; 0 (por defecto) deja que lo calcule el contenido. */
        public void setAnchoFijo(int anchoFijo) {
            this.anchoFijo = anchoFijo;
            revalidate();
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return anchoFijo > 0 ? new Dimension(anchoFijo, d.height) : d;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            calidad(g);
            int w = getWidth();
            int h = getHeight();
            g.setColor(new Color(110, 90, 50, 16));
            g.fill(new RoundRectangle2D.Double(1, 2, w - 2, h - 2, arc, arc));
            g.setColor(getBackground());
            g.fill(new RoundRectangle2D.Double(0, 0, w - 1, h - 2, arc, arc));
            g.setColor(BORDE_TARJETA);
            g.setStroke(new BasicStroke(1f));
            g.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 2, h - 3, arc, arc));
            g.dispose();
        }
    }

    /**
     * Tarjeta de resumen (Ingresos, Egresos, Saldo...): cápsula con icono SVG a la izquierda, etiqueta atenuada, cifra
     * grande en el color de la familia y un detalle opcional debajo.
     */
    public static final class TarjetaResumen extends Tarjeta {

        private String icono;
        private String etiqueta;
        private Color suave;
        private Color acento;
        private Color colorIcono;
        private String valor = "\u2014";
        private String detalle = "";

        public TarjetaResumen(String icono, String etiqueta, Color acento, Color suave) {
            super(new BorderLayout());
            this.icono = icono;
            this.etiqueta = etiqueta;
            this.acento = acento;
            this.suave = suave;
            setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
            getAccessibleContext().setAccessibleName(etiqueta);
        }

        /** Constructor sin argumentos: el diseñador la crea así y luego fija icono, etiqueta y colores. */
        public TarjetaResumen() {
            this("caja", "", VERDE, MENTA);
        }

        public String getIcono() {
            return icono;
        }

        /** Nombre del icono SVG de la cápsula izquierda (ver {@link IconoSvg}). */
        public void setIcono(String icono) {
            this.icono = icono;
            repaint();
        }

        public String getEtiqueta() {
            return etiqueta;
        }

        public void setEtiqueta(String etiqueta) {
            this.etiqueta = etiqueta;
            getAccessibleContext().setAccessibleName(etiqueta);
            repaint();
        }

        public Color getAcento() {
            return acento;
        }

        /** Color de la cifra (y del icono, si no se fijó uno propio). */
        public void setAcento(Color acento) {
            this.acento = acento;
            repaint();
        }

        public Color getSuave() {
            return suave;
        }

        /** Color de fondo de la cápsula del icono. */
        public void setSuave(Color suave) {
            this.suave = suave;
            repaint();
        }

        /** Color propio del icono cuando difiere del de la cifra (p. ej. dorado de marca vs dorado legible). */
        public void setColorIcono(Color c) {
            this.colorIcono = c;
            repaint();
        }

        public void setDatos(String valor, String detalle, Color acento) {
            this.valor = valor;
            this.detalle = detalle == null ? "" : detalle;
            this.acento = acento;
            getAccessibleContext().setAccessibleDescription(etiqueta + ": " + valor);
            repaint();
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(220, 92);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0.create();
            calidad(g);
            int h = getHeight() - 2;
            double lado = 48;
            double x = 18;
            double y = (h - lado) / 2.0;
            g.setColor(suave);
            g.fill(new RoundRectangle2D.Double(x, y, lado, lado, 16, 16));
            IconoSvg.de(icono).pintar(g, x + (lado - 24) / 2, y + (lado - 24) / 2, 24,
                    colorIcono != null ? colorIcono : acento);
            double xt = x + lado + 14;
            double libre = getWidth() - xt - 16;
            Font fe = Estilo.normal(12.5f);
            Font fd = Estilo.normal(11.5f);
            float tam = 26f;
            Font fv = Estilo.negrita(tam);
            while (tam > 15f && g.getFontMetrics(fv).stringWidth(valor) > libre) {
                tam -= 1f;
                fv = Estilo.negrita(tam);
            }
            FontMetrics me = g.getFontMetrics(fe);
            FontMetrics mv = g.getFontMetrics(fv);
            FontMetrics md = g.getFontMetrics(fd);
            boolean conDetalle = !detalle.isEmpty();
            double total = me.getHeight() + mv.getHeight() * 0.95 + (conDetalle ? md.getHeight() : 0);
            double top = (h - total) / 2.0;
            g.setFont(fe);
            g.setColor(TEXTO_SUAVE);
            g.drawString(recortar(me, etiqueta, (int) libre), (float) xt, (float) (top + me.getAscent()));
            g.setFont(fv);
            g.setColor(acento);
            g.drawString(valor, (float) xt, (float) (top + me.getHeight() + mv.getAscent() * 0.95));
            if (conDetalle) {
                g.setFont(fd);
                g.setColor(TEXTO_SUAVE);
                g.drawString(recortar(md, detalle, (int) libre), (float) xt,
                        (float) (top + me.getHeight() + mv.getHeight() * 0.95 + md.getAscent()));
            }
            g.dispose();
        }
    }

    /** Etiqueta en cápsula (resúmenes y totales): fondo suave, texto del tono de la familia. */
    /** Campo del lector de carnets: muestra su ayuda en gris mientras esta vacio. */
    public static class CampoEscaner extends javax.swing.JTextField {

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty()) {
                Graphics2D g2 = (Graphics2D) g.create();
                calidad(g2);
                g2.setColor(TEXTO_SUAVE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                Insets in = getInsets();
                g2.drawString("Escanear QR, c\u00f3digo ID o DNI...", in.left, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        }
    }

    /** Caja de foto con el mismo marco redondeado que los campos de texto. */
    public static class FotoRedondeada extends JLabel {

        public FotoRedondeada() {
            super("", SwingConstants.CENTER);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            calidad(g);
            g.setColor(FONDO_INPUT);
            g.fill(new java.awt.geom.RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 18, 18));
            g.setColor(BORDE_INPUT);
            g.draw(new java.awt.geom.RoundRectangle2D.Double(0.5, 0.5, getWidth() - 2, getHeight() - 2, 18, 18));
            g.dispose();
            super.paintComponent(g0);
        }
    }

    public static class PildoraLabel extends JLabel {

        private Color fondo;

        /** Constructor sin argumentos para que el disenador de formularios pueda instanciarla. */
        public PildoraLabel() {
            this(" ", ARENA, TEXTO);
        }

        public PildoraLabel(String texto, Color fondo, Color fg) {
            super(texto, SwingConstants.CENTER);
            this.fondo = fondo;
            setOpaque(false);
            setForeground(fg);
            setName("lblNegPildora");
            putClientProperty("tema.fuente", Estilo.negrita(12.5f));
            setFont(Estilo.negrita(12.5f));
            setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        }

        public Color getFondo() {
            return fondo;
        }

        /** Color de la cápsula (el del texto es la propiedad {@code foreground}). */
        public void setFondo(Color fondo) {
            this.fondo = fondo;
            repaint();
        }

        public void setEstilo(String texto, Color fondo, Color fg) {
            this.fondo = fondo;
            setForeground(fg);
            setText(texto);
            repaint();
        }

        /** Un poco de holgura: la cápsula nunca debe recortar el texto por diferencias de métricas. */
        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(d.width + 10, d.height);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            calidad(g);
            g.setColor(fondo);
            g.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), getHeight(), getHeight()));
            g.dispose();
            super.paintComponent(g0);
        }
    }

    // ------------------------------------------------------------------ campos redondeados

    /** Borde redondeado de inputs: tapa las esquinas con el fondo de la tarjeta y se pinta verde con el foco. */
    public static final class BordeCampo extends AbstractBorder {

        private final int arc;
        private final Insets insets;
        private final boolean error;

        public BordeCampo(int arc, Insets insets) {
            this(arc, insets, false);
        }

        public BordeCampo(int arc, Insets insets, boolean error) {
            this.arc = arc;
            this.insets = insets;
            this.error = error;
        }

        @Override
        public void paintBorder(Component c, Graphics g0, int x, int y, int w, int h) {
            Graphics2D g = (Graphics2D) g0.create();
            calidad(g);
            Area esquinas = new Area(new Rectangle2D.Double(x, y, w, h));
            esquinas.subtract(new Area(new RoundRectangle2D.Double(x, y, w - 1, h - 1, arc, arc)));
            g.setColor(fondoDetras(c));
            g.fill(esquinas);
            boolean foco = tieneFoco(c);
            g.setColor(error ? TEXTO_CORAL : foco ? VERDE : BORDE_INPUT);
            g.setStroke(new BasicStroke(foco || error ? 1.8f : 1f));
            double d = foco || error ? 0.9 : 0.5;
            g.draw(new RoundRectangle2D.Double(x + d, y + d, w - 1 - 2 * d, h - 1 - 2 * d, arc, arc));
            g.dispose();
        }

        private static boolean tieneFoco(Component c) {
            if (c.hasFocus()) {
                return true;
            }
            if (c instanceof JComboBox) {
                JComboBox<?> cb = (JComboBox<?>) c;
                return cb.isPopupVisible() || cb.getEditor().getEditorComponent().hasFocus();
            }
            return false;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return (Insets) insets.clone();
        }

        @Override
        public Insets getBorderInsets(Component c, Insets i) {
            i.set(insets.top, insets.left, insets.bottom, insets.right);
            return i;
        }
    }

    private static void repintarConFoco(final JComponent c) {
        if (c.getClientProperty("tema.foco") != null) {
            return;
        }
        c.putClientProperty("tema.foco", Boolean.TRUE);
        c.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                c.repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                c.repaint();
            }
        });
    }

    /** Campo de texto redondeado sobre {@link #FONDO_INPUT} con foco esmeralda. */
    public static void campo(JTextField c) {
        c.setOpaque(true);
        c.setFont(Estilo.normal(14));
        c.setForeground(TEXTO);
        c.setBackground(FONDO_INPUT);
        c.setCaretColor(TEXTO);
        c.setSelectionColor(new Color(0xBFE0CC));
        c.setSelectedTextColor(TEXTO);
        c.setBorder(bordeTexto(false));
        c.putClientProperty("tema.campo", Boolean.TRUE);
        repintarConFoco(c);
        if (c instanceof Campo) {
            // un Campo con validación conserva su estado de error, ahora con el estilo cálido
            ((Campo) c).setError(((Campo) c).isError());
        }
    }

    /** Borde redondeado de un campo de texto; con {@code error} el contorno es coral. */
    public static Border bordeTexto(boolean error) {
        return BorderFactory.createCompoundBorder(new BordeCampo(14, new Insets(1, 1, 1, 1), error),
                BorderFactory.createEmptyBorder(4, 11, 4, 11));
    }

    /** Lista de selección (p. ej. profesores) sobre un fondo de input redondeado, con selección menta. */
    public static void lista(JList<?> lista, JScrollPane sp) {
        lista.setFont(Estilo.normal(14));
        lista.setForeground(TEXTO);
        lista.setBackground(FONDO_INPUT);
        lista.setSelectionBackground(MENTA);
        lista.setSelectionForeground(VERDE_OSC);
        lista.setFixedCellHeight(30);
        lista.setCellRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object valor, int indice, boolean sel,
                    boolean foco) {
                super.getListCellRendererComponent(l, valor, indice, false, false);
                setOpaque(true);
                setForeground(sel ? VERDE_OSC : TEXTO);
                setBackground(sel ? MENTA : FONDO_INPUT);
                setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
                return this;
            }
        });
        sp.setOpaque(false);
        sp.getViewport().setOpaque(true);
        sp.getViewport().setBackground(FONDO_INPUT);
        sp.setBackground(FONDO_INPUT);
        sp.setBorder(new BordeCampo(14, new Insets(3, 3, 3, 3)));
        scrollbars(sp);
    }

    /** Lista desplegable plana y redondeada con la misma apariencia que {@link #campo}. */
    public static void combo(JComboBox<?> c) {
        c.setUI(new ComboUI());
        c.setOpaque(true);
        c.setFont(Estilo.normal(14));
        c.setForeground(TEXTO);
        c.setBackground(FONDO_INPUT);
        c.setBorder(new BordeCampo(14, new Insets(5, 10, 5, 4)));
        c.setRenderer(new RenderCombo());
        c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (c.isEditable() && c.getEditor().getEditorComponent() instanceof JComponent) {
            JComponent ed = (JComponent) c.getEditor().getEditorComponent();
            ed.setOpaque(false);
            ed.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 2));
            ed.setForeground(TEXTO);
        }
        repintarConFoco(c);
    }

    private static final class RenderCombo extends javax.swing.DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object valor, int indice, boolean sel,
                boolean foco) {
            super.getListCellRendererComponent(list, valor, indice, false, false);
            setForeground(TEXTO);
            setFont(Estilo.normal(14));
            if (indice < 0) {
                setOpaque(false);
                setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 2));
            } else {
                setOpaque(true);
                setBackground(sel ? MENTA : FONDO_TARJETA);
                setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
            }
            return this;
        }
    }

    private static final class ComboUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            JButton b = new JButton() {
                @Override
                protected void paintComponent(Graphics g0) {
                    Graphics2D g = (Graphics2D) g0.create();
                    calidad(g);
                    g.setColor(TEXTO_SUAVE);
                    g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    double cx = getWidth() / 2.0;
                    double cy = getHeight() / 2.0;
                    g.draw(new java.awt.geom.Path2D.Double() {
                        {
                            moveTo(cx - 4, cy - 2);
                            lineTo(cx, cy + 2);
                            lineTo(cx + 4, cy - 2);
                        }
                    });
                    g.dispose();
                }
            };
            b.setName("ComboBox.arrowButton");
            b.setOpaque(false);
            b.setContentAreaFilled(false);
            b.setBorderPainted(false);
            b.setFocusPainted(false);
            b.setBorder(BorderFactory.createEmptyBorder());
            b.setPreferredSize(new Dimension(22, 22));
            return b;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, java.awt.Rectangle bounds, boolean hasFocus) {
            // el fondo ya lo pinta el propio combo
        }
    }

    // ------------------------------------------------------------------ barras de desplazamiento

    private static final class ScrollUI extends BasicScrollBarUI {
        @Override
        protected void configureScrollBarColors() {
            thumbColor = new Color(0xD3CCBC);
            trackColor = FONDO_LIENZO;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return sinBoton();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return sinBoton();
        }

        private static JButton sinBoton() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, java.awt.Rectangle r) {
            // pista transparente
        }

        @Override
        protected void paintThumb(Graphics g0, JComponent c, java.awt.Rectangle r) {
            if (r.isEmpty()) {
                return;
            }
            Graphics2D g = (Graphics2D) g0.create();
            calidad(g);
            g.setColor(isThumbRollover() || isDragging ? new Color(0xB3AB99) : thumbColor);
            boolean vert = scrollbar.getOrientation() == JScrollBar.VERTICAL;
            int m = 2;
            g.fill(new RoundRectangle2D.Double(r.x + (vert ? m : 0), r.y + (vert ? 0 : m),
                    r.width - (vert ? 2 * m : 0), r.height - (vert ? 0 : 2 * m), 10, 10));
            g.dispose();
        }

        @Override
        public Dimension getPreferredSize(JComponent c) {
            return new Dimension(12, 12);
        }
    }

    public static void scrollbars(JScrollPane sp) {
        for (JScrollBar sb : new JScrollBar[] {sp.getVerticalScrollBar(), sp.getHorizontalScrollBar()}) {
            if (sb != null) {
                sb.setUI(new ScrollUI());
                sb.setOpaque(false);
                sb.setUnitIncrement(16);
            }
        }
    }

    // ------------------------------------------------------------------ tablas

    /** Fondo de una fila: selección menta, hover arena o la superficie de la tarjeta. */
    public static Color fondoFila(JTable t, int fila, boolean seleccionada) {
        if (seleccionada) {
            return MENTA;
        }
        Object h = t.getClientProperty("tema.fila");
        return h instanceof Integer && ((Integer) h) == fila ? HOVER_ARENA : FONDO_TARJETA;
    }

    private static final class CeldaTema extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int fila, int col) {
            super.getTableCellRendererComponent(t, v, false, false, fila, col);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            setHorizontalAlignment(LEFT);
            setFont(Estilo.normal(13));
            setOpaque(true);
            setBackground(fondoFila(t, fila, sel));
            setForeground(TEXTO);
            return this;
        }
    }

    /** Casilla de verificación centrada que respeta el hover y la selección de la fila. */
    private static final class CeldaCheck extends javax.swing.JCheckBox implements TableCellRenderer {
        CeldaCheck() {
            setHorizontalAlignment(SwingConstants.CENTER);
            setOpaque(true);
            setBorderPainted(false);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int fila, int col) {
            setSelected(Boolean.TRUE.equals(v));
            setBackground(fondoFila(t, fila, sel));
            setForeground(TEXTO);
            return this;
        }
    }

    private static final class EncabezadoTema extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int fila, int col) {
            super.getTableCellRendererComponent(t, v, false, false, fila, col);
            setOpaque(true);
            setBackground(VERDE);
            setForeground(Color.WHITE);
            setFont(Estilo.negrita(12.5f));
            setHorizontalAlignment(LEFT);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            return this;
        }
    }

    /** Tabla aireada: encabezado esmeralda, filas separadas por una línea fina, hover arena y selección menta. */
    public static void tabla(final JTable t, int altoFila) {
        t.putClientProperty("tema", Boolean.TRUE);
        t.setRowHeight(altoFila);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(SEPARADOR);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setFont(Estilo.normal(13));
        t.setForeground(TEXTO);
        t.setBackground(FONDO_TARJETA);
        t.setSelectionBackground(MENTA);
        t.setSelectionForeground(TEXTO);
        t.setFillsViewportHeight(true);
        t.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setDefaultRenderer(new EncabezadoTema());
        h.setPreferredSize(new Dimension(0, 38));
        h.setBackground(VERDE);
        CeldaTema r = new CeldaTema();
        t.setDefaultRenderer(Object.class, r);
        t.setDefaultRenderer(Number.class, r);
        t.setDefaultRenderer(Boolean.class, new CeldaCheck());
        if (t.getClientProperty("tema.hover") == null) {
            t.putClientProperty("tema.hover", Boolean.TRUE);
            MouseAdapter m = new MouseAdapter() {
                private void fijar(int fila) {
                    Object actual = t.getClientProperty("tema.fila");
                    Integer nuevo = fila < 0 ? null : fila;
                    if (nuevo == null ? actual != null : !nuevo.equals(actual)) {
                        t.putClientProperty("tema.fila", nuevo);
                        t.repaint();
                    }
                }

                @Override
                public void mouseMoved(MouseEvent e) {
                    fijar(t.rowAtPoint(e.getPoint()));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    fijar(-1);
                }
            };
            t.addMouseMotionListener(m);
            t.addMouseListener(m);
        }
    }

    /** Colores (fondo, texto) de una cápsula de estado según su texto. */
    public static Color[] coloresEstado(String t) {
        switch (t) {
            case "Activa":
            case "Activo":
            case "Vigente":
            case "Al día":
            case "Completa":
            case "Presente":
            case "Pagada":
            case "Pagado":
            case "Registrada":
            case "Ingreso":
            case "Efectivo":
            case "Disponible":
                return new Color[] {MENTA, VERDE};
            case "Vencido":
            case "Vencida":
            case "Moroso":
            case "Rescindido":
            case "Falta":
            case "Anulada":
            case "Egreso":
            case "Agotado":
                return new Color[] {CORAL, TEXTO_CORAL};
            case "Por vencer":
            case "Pendiente":
            case "Tardanza":
            case "Incompleto":
            case "Yape / Plin":
            case "Stock bajo":
                return new Color[] {CREMA, TEXTO_CREMA};
            case "Permiso":
            case "Licencia":
            case "Justificado":
            case "Por iniciar":
            case "Tarjeta":
            case "Transferencia":
                return new Color[] {AZUL_SUAVE, TEXTO_AZUL};
            default:
                break;
        }
        if (t.startsWith("Moroso")) {
            return new Color[] {CORAL, TEXTO_CORAL};
        }
        if (t.startsWith("Falta")) {
            return new Color[] {CREMA, TEXTO_CREMA};
        }
        return new Color[] {ARENA, new Color(0x5E6358)};
    }

    /** Disponibilidad de un producto según su stock ("∞" = servicio sin control de stock). */
    public static String estadoStock(String stock) {
        if (stock == null || stock.isEmpty() || "\u221e".equals(stock)) {
            return "Disponible";
        }
        int n;
        try {
            n = Integer.parseInt(stock.trim());
        } catch (NumberFormatException e) {
            return "Disponible";
        }
        return n <= 0 ? "Agotado" : n <= 5 ? "Stock bajo" : "Disponible";
    }

    /** Renderer que dibuja el texto de la celda como una cápsula de color (Graphics2D) con un puntito de estado. */
    public static class InsigniaCelda implements TableCellRenderer {

        private final Pastilla pastilla = new Pastilla();

        public InsigniaCelda() {
            this(null);
        }

        /** Con {@code colores} la cápsula toma (fondo, texto) de esa función en lugar de {@link #coloresEstado}. */
        public InsigniaCelda(java.util.function.Function<String, Color[]> colores) {
            pastilla.colores = colores;
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel, boolean foco, int fila,
                int col) {
            pastilla.texto = valor == null ? "" : String.valueOf(valor);
            pastilla.fondo = fondoFila(t, fila, sel);
            pastilla.setToolTipText(pastilla.texto.length() > 18 ? pastilla.texto : null);
            return pastilla;
        }

        private static final class Pastilla extends JComponent {

            String texto = "";
            Color fondo = FONDO_TARJETA;
            java.util.function.Function<String, Color[]> colores;

            @Override
            protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                calidad(g);
                g.setColor(fondo);
                g.fillRect(0, 0, getWidth(), getHeight());
                if (!texto.isEmpty()) {
                    Font f = Estilo.negrita(12f);
                    g.setFont(f);
                    FontMetrics fm = g.getFontMetrics();
                    int h = Math.min(getHeight() - 8, 24);
                    int margen = 8;
                    int maxTexto = getWidth() - 2 * margen - 12 - 20;
                    String t = recortar(fm, texto, maxTexto);
                    int w = fm.stringWidth(t) + 12 + 20;
                    int x = margen;
                    int y = (getHeight() - h) / 2;
                    Color[] c = colores != null ? colores.apply(texto) : coloresEstado(texto);
                    g.setColor(c[0]);
                    g.fill(new RoundRectangle2D.Double(x, y, w, h, h, h));
                    g.setColor(c[1]);
                    g.fill(new Ellipse2D.Double(x + 10, y + h / 2.0 - 3, 6, 6));
                    g.drawString(t, x + 22, y + (h + fm.getAscent() - fm.getDescent()) / 2f);
                }
                g.dispose();
            }
        }
    }

    static String recortar(FontMetrics fm, String s, int max) {
        if (max <= 0) {
            return "";
        }
        if (fm.stringWidth(s) <= max) {
            return s;
        }
        int n = s.length();
        while (n > 0 && fm.stringWidth(s.substring(0, n) + "…") > max) {
            n--;
        }
        return n == 0 ? "…" : s.substring(0, n).trim() + "…";
    }

    // ------------------------------------------------------------------ pulido final de una ventana

    /**
     * Repasa el árbol de una ventana ya construida y aplica la paleta cálida: tablas {@code tbl*}, scrolls de tabla,
     * campos de texto, listas desplegables y fuentes de las etiquetas de {@code Tema}. Debe llamarse DESPUÉS de
     * {@code Marco.instalar}, que aplica el estilo antiguo a todo el árbol.
     */
    public static void pulir(Container c) {
        for (Component k : c.getComponents()) {
            if (k instanceof JLabel && ((JLabel) k).getClientProperty("tema.fuente") instanceof Font) {
                k.setFont((Font) ((JLabel) k).getClientProperty("tema.fuente"));
            } else if (k instanceof JLabel && "lblEtTema".equals(k.getName())) {
                k.setFont(Estilo.normal(12f));
            }
            if (k instanceof JTable) {
                continue;
            }
            if (k instanceof JComboBox) {
                combo((JComboBox<?>) k);
                continue;
            }
            if (k instanceof JTextField) {
                campo((JTextField) k);
                continue;
            }
            if (k instanceof JScrollPane) {
                JScrollPane sp = (JScrollPane) k;
                scrollbars(sp);
                Component vista = sp.getViewport().getView();
                if (vista instanceof JTable) {
                    sp.setBorder(BorderFactory.createEmptyBorder());
                    sp.getViewport().setOpaque(true);
                    sp.getViewport().setBackground(FONDO_TARJETA);
                    sp.setBackground(FONDO_TARJETA);
                } else if (vista instanceof Container) {
                    pulir((Container) vista);
                }
                continue;
            }
            if (k instanceof Container) {
                pulir((Container) k);
            }
        }
    }

    // ------------------------------------------------------------------ pestañas tipo píldora deslizante

    /**
     * Pestañas en un contenedor redondeado {@link #FONDO_PESTANAS} con una píldora esmeralda activa que se desliza al
     * cambiar de pestaña (animación con {@link Timer} a ~60 FPS). El contenido se alterna con un CardLayout.
     */
    public static final class Pestanas extends JPanel {

        private final BarraPildora barra = new BarraPildora();
        private final CardLayout cartas = new CardLayout();
        private final JPanel contenido = new JPanel(cartas);
        private final List<String> titulos = new ArrayList<String>();
        private int seleccion = -1;
        private final List<javax.swing.event.ChangeListener> oyentes = new ArrayList<javax.swing.event.ChangeListener>();

        public Pestanas() {
            super(new BorderLayout(0, 14));
            setOpaque(false);
            JPanel fila = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            fila.setOpaque(false);
            fila.add(barra);
            add(fila, BorderLayout.NORTH);
            contenido.setOpaque(false);
            add(contenido, BorderLayout.CENTER);
        }

        public void addTab(String titulo, Component c) {
            titulos.add(titulo);
            contenido.add(c, String.valueOf(titulos.size() - 1));
            barra.actualizarTitulos(titulos);
            if (seleccion < 0) {
                setSelectedIndex(0);
            }
        }

        public int getSelectedIndex() {
            return seleccion;
        }

        /**
         * Deja solo la barra de píldoras (sin el área de contenido ni su separación): sirve como selector de
         * categorías cuando el contenido de abajo lo gestiona el propio módulo.
         */
        public void ocultarContenido() {
            contenido.setVisible(false);
        }

        /** Avisa cada vez que cambia la pestaña activa (igual que {@code JTabbedPane}). */
        public void addChangeListener(javax.swing.event.ChangeListener l) {
            oyentes.add(l);
        }

        public void setSelectedIndex(int i) {
            if (i < 0 || i >= titulos.size() || i == seleccion) {
                return;
            }
            boolean primera = seleccion < 0;
            seleccion = i;
            cartas.show(contenido, String.valueOf(i));
            barra.mover(i, !primera);
            contenido.revalidate();
            contenido.repaint();
            javax.swing.event.ChangeEvent ev = new javax.swing.event.ChangeEvent(this);
            for (javax.swing.event.ChangeListener l : new ArrayList<javax.swing.event.ChangeListener>(oyentes)) {
                l.stateChanged(ev);
            }
        }

        private final class BarraPildora extends JComponent {

            private static final int ALTO = 46;
            private static final int PAD = 4;
            private static final int RELLENO_TEXTO = 24;
            private static final int DURACION_MS = 260;

            private List<String> textos = new ArrayList<String>();
            private double[] xs = new double[0];
            private double[] ws = new double[0];
            private double pildoraX;
            private double pildoraW;
            private double desdeX;
            private double desdeW;
            private double haciaX;
            private double haciaW;
            private long inicio;
            private int indice = -1;
            private int sobre = -1;
            private Timer reloj;

            BarraPildora() {
                setOpaque(false);
                setFocusable(true);
                setName("barraPestanas");
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                getAccessibleContext().setAccessibleName("Pestañas");
                MouseAdapter m = new MouseAdapter() {
                    @Override
                    public void mouseMoved(MouseEvent e) {
                        int i = enPunto(e.getX());
                        if (i != sobre) {
                            sobre = i;
                            repaint();
                        }
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        sobre = -1;
                        repaint();
                    }

                    @Override
                    public void mousePressed(MouseEvent e) {
                        int i = enPunto(e.getX());
                        if (i >= 0) {
                            requestFocusInWindow();
                            setSelectedIndex(i);
                        }
                    }
                };
                addMouseListener(m);
                addMouseMotionListener(m);
                getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "sig");
                getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "ant");
                getActionMap().put("sig", new AbstractAction() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        setSelectedIndex(Math.min(titulos.size() - 1, seleccion + 1));
                    }
                });
                getActionMap().put("ant", new AbstractAction() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        setSelectedIndex(Math.max(0, seleccion - 1));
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

            /** JComponent no trae contexto de accesibilidad: la barra se anuncia como lista de pestañas. */
            @Override
            public javax.accessibility.AccessibleContext getAccessibleContext() {
                if (accessibleContext == null) {
                    accessibleContext = new AccessibleJComponent() {
                        @Override
                        public javax.accessibility.AccessibleRole getAccessibleRole() {
                            return javax.accessibility.AccessibleRole.PAGE_TAB_LIST;
                        }
                    };
                }
                return accessibleContext;
            }

            private Font fuente() {
                return Estilo.negrita(13.5f);
            }

            void actualizarTitulos(List<String> nuevos) {
                textos = new ArrayList<String>(nuevos);
                FontMetrics fm = getFontMetrics(fuente());
                xs = new double[textos.size()];
                ws = new double[textos.size()];
                double x = PAD;
                for (int i = 0; i < textos.size(); i++) {
                    ws[i] = fm.stringWidth(textos.get(i)) + 2 * RELLENO_TEXTO;
                    xs[i] = x;
                    x += ws[i];
                }
                if (indice >= 0) {
                    pildoraX = xs[indice];
                    pildoraW = ws[indice];
                }
                revalidate();
                repaint();
            }

            @Override
            public Dimension getPreferredSize() {
                double total = PAD;
                for (double w : ws) {
                    total += w;
                }
                return new Dimension((int) Math.ceil(total + PAD), ALTO);
            }

            @Override
            public Dimension getMinimumSize() {
                return getPreferredSize();
            }

            private int enPunto(int px) {
                for (int i = 0; i < xs.length; i++) {
                    if (px >= xs[i] && px < xs[i] + ws[i]) {
                        return i;
                    }
                }
                return -1;
            }

            /** Lleva la píldora a la pestaña {@code i}; con {@code animar} se desliza, si no salta. */
            void mover(int i, boolean animar) {
                indice = i;
                if (i >= xs.length) {
                    return;
                }
                haciaX = xs[i];
                haciaW = ws[i];
                if (!animar) {
                    pildoraX = haciaX;
                    pildoraW = haciaW;
                    repaint();
                    return;
                }
                desdeX = pildoraX;
                desdeW = pildoraW;
                inicio = System.nanoTime();
                if (reloj == null) {
                    reloj = new Timer(16, e -> {
                        double t = (System.nanoTime() - inicio) / 1_000_000.0 / DURACION_MS;
                        if (t >= 1) {
                            t = 1;
                            reloj.stop();
                        }
                        double k = 1 - Math.pow(1 - t, 3);   // ease-out cúbico
                        pildoraX = desdeX + (haciaX - desdeX) * k;
                        pildoraW = desdeW + (haciaW - desdeW) * k;
                        repaint();
                    });
                    reloj.setCoalesce(true);
                }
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

            @Override
            protected void paintComponent(Graphics g0) {
                Graphics2D g = (Graphics2D) g0.create();
                calidad(g);
                int w = getWidth();
                int h = getHeight();
                g.setColor(FONDO_PESTANAS);
                g.fill(new RoundRectangle2D.Double(0, 0, w, h, h, h));
                double ph = h - 2.0 * PAD;
                // píldora activa
                RoundRectangle2D.Double pil = new RoundRectangle2D.Double(pildoraX, PAD, pildoraW, ph, ph, ph);
                if (indice >= 0) {
                    g.setColor(new Color(18, 71, 37, 40));
                    g.fill(new RoundRectangle2D.Double(pildoraX, PAD + 1.5, pildoraW, ph, ph, ph));
                    g.setColor(VERDE);
                    g.fill(pil);
                }
                // etiquetas: texto oscuro fuera de la píldora y blanco dentro (recortado por su silueta mientras se desliza)
                Font f = fuente();
                g.setFont(f);
                FontMetrics fm = g.getFontMetrics();
                for (int i = 0; i < textos.size(); i++) {
                    if (i == sobre && i != indice) {
                        g.setColor(new Color(255, 255, 255, 120));
                        g.fill(new RoundRectangle2D.Double(xs[i], PAD, ws[i], ph, ph, ph));
                    }
                }
                Area dentro = indice < 0 ? new Area() : new Area(pil);
                Area fuera = new Area(new Rectangle2D.Double(0, 0, w, h));
                fuera.subtract(dentro);
                for (int pasada = 0; pasada < 2; pasada++) {
                    Graphics2D gt = (Graphics2D) g.create();
                    gt.clip(pasada == 0 ? fuera : dentro);
                    for (int i = 0; i < textos.size(); i++) {
                        gt.setColor(pasada == 0 ? (i == sobre ? TEXTO : new Color(0x4F5648)) : Color.WHITE);
                        String t = textos.get(i);
                        double tx = xs[i] + (ws[i] - fm.stringWidth(t)) / 2.0;
                        gt.drawString(t, (float) tx, (float) ((h + fm.getAscent() - fm.getDescent()) / 2.0));
                    }
                    gt.dispose();
                }
                if (isFocusOwner() && indice >= 0) {
                    g.setColor(new Color(200, 155, 60, 200));
                    g.setStroke(new BasicStroke(2f));
                    g.draw(new RoundRectangle2D.Double(pildoraX - 1, PAD - 1, pildoraW + 2, ph + 2, ph + 2, ph + 2));
                }
                g.dispose();
            }
        }
    }

    // ------------------------------------------------------------------ hoja desplazable

    /**
     * Envuelve la hoja de un módulo en un {@link JScrollPane} vertical transparente (unitIncrement 16): la hoja sigue el
     * ancho del viewport, se estira con la ventana cuando su altura preferida cabe y solo desplaza cuando no cabe (p. ej.
     * en un portátil de 1366×768). Deja el margen inferior transparente de {@link #MARGEN_INFERIOR} bajo las tarjetas.
     */
    /**
     * Hoja de contenido dentro de un scroll vertical: sigue el ancho del viewport y deja
     * {@link #MARGEN_INFERIOR} px libres al pie. Es una clase con nombre para poder colocarla desde el diseñador.
     */
    public static class HojaScroll extends JPanel implements javax.swing.Scrollable {

        public HojaScroll() {
            super(new BorderLayout());
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(0, 0, MARGEN_INFERIOR, 0));
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int d) {
            return 16;
        }

        @Override
        public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int d) {
            return Math.max(16, r.height - 32);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            Container p = getParent();
            return p != null && p.getHeight() >= getPreferredSize().height;
        }
    }

    public static JScrollPane envolverEnScroll(final JComponent hoja) {
        HojaScroll contenedor = new HojaScroll();
        contenedor.add(hoja, BorderLayout.CENTER);
        JScrollPane sp = new JScrollPane(contenedor,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    /** Borde exterior vacío (para márgenes de tarjetas dentro de contenedores). */
    public static Border margen(int arriba, int izq, int abajo, int der) {
        return BorderFactory.createEmptyBorder(arriba, izq, abajo, der);
    }
}
