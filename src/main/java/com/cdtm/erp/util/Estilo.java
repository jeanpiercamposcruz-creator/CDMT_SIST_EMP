package com.cdtm.erp.util;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.text.JTextComponent;

/**
 * Paleta institucional (verdes y azules del ERP original), fuentes y fabricas de componentes.
 */
public final class Estilo {

    public static final Color VERDE = new Color(0x14633F);
    public static final Color VERDE_OSC = new Color(0x0B3D2A);
    public static final Color VERDE_CLARO = new Color(0xE3F1E8);
    public static final Color AZUL = new Color(0x1B5E9B);
    public static final Color AZUL_OSC = new Color(0x0E3A66);
    public static final Color AZUL_CLARO = new Color(0xE6EFF8);
    public static final Color ROJO = new Color(0xC0262D);
    public static final Color ROJO_CLARO = new Color(0xFDE8E8);
    public static final Color AMBAR = new Color(0xE8A21A);
    public static final Color AMBAR_OSC = new Color(0xB7791F);
    public static final Color FONDO = new Color(0xF3F5F1);
    public static final Color BORDE = new Color(0xDDE3D9);
    public static final Color BORDE_CAMPO = new Color(0xB4C0B2);
    public static final Color TEXTO = new Color(0x17231C);
    public static final Color MUTED = new Color(0x62705F);
    public static final Color CEBRA = new Color(0xF8FAF7);

    public static final String FAMILIA = "Segoe UI";

    private static final Map<String, ImageIcon> CACHE = new HashMap<String, ImageIcon>();

    private Estilo() {
    }

    public static Font fuente(int estilo, float tam) {
        return new Font(FAMILIA, estilo, 12).deriveFont(tam);
    }

    public static Font normal(float tam) {
        return fuente(Font.PLAIN, tam);
    }

    public static Font negrita(float tam) {
        return fuente(Font.BOLD, tam);
    }

    /** Tema Metal en verde institucional. */
    private static class TemaVerde extends DefaultMetalTheme {
        private final ColorUIResource p1 = new ColorUIResource(VERDE);
        private final ColorUIResource p2 = new ColorUIResource(new Color(0x7FB896));
        private final ColorUIResource p3 = new ColorUIResource(VERDE_CLARO);
        private final ColorUIResource s1 = new ColorUIResource(new Color(0x8A9A8C));
        private final ColorUIResource s2 = new ColorUIResource(new Color(0xC9D3C9));
        private final ColorUIResource s3 = new ColorUIResource(FONDO);

        @Override
        public String getName() {
            return "CDTM Verde";
        }

        @Override
        protected ColorUIResource getPrimary1() {
            return p1;
        }

        @Override
        protected ColorUIResource getPrimary2() {
            return p2;
        }

        @Override
        protected ColorUIResource getPrimary3() {
            return p3;
        }

        @Override
        protected ColorUIResource getSecondary1() {
            return s1;
        }

        @Override
        protected ColorUIResource getSecondary2() {
            return s2;
        }

        @Override
        protected ColorUIResource getSecondary3() {
            return s3;
        }
    }

    /** Debe llamarse una sola vez al iniciar la aplicacion, antes de crear ventanas. */
    public static void instalar() {
        Locale es = new Locale("es", "PE");
        Locale.setDefault(es);
        JComponent.setDefaultLocale(es);
        try {
            UIManager.put("swing.boldMetal", Boolean.FALSE);
            MetalLookAndFeel.setCurrentTheme(new TemaVerde());
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception ex) {
            // se usa el aspecto por defecto
        }
        Font base = normal(13);
        Enumeration<Object> claves = UIManager.getDefaults().keys();
        while (claves.hasMoreElements()) {
            Object k = claves.nextElement();
            if (UIManager.get(k) instanceof FontUIResource) {
                UIManager.put(k, new FontUIResource(base));
            }
        }
        UIManager.put("OptionPane.messageFont", new FontUIResource(normal(14)));
        UIManager.put("OptionPane.buttonFont", new FontUIResource(negrita(13)));
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("OptionPane.messageForeground", TEXTO);
        UIManager.put("OptionPane.yesButtonText", "S\u00ed");
        UIManager.put("OptionPane.noButtonText", "No");
        UIManager.put("OptionPane.okButtonText", "Aceptar");
        UIManager.put("OptionPane.cancelButtonText", "Cancelar");
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.selectionBackground", VERDE_CLARO);
        UIManager.put("ComboBox.selectionForeground", TEXTO);
        UIManager.put("List.selectionBackground", VERDE_CLARO);
        UIManager.put("List.selectionForeground", TEXTO);
        UIManager.put("TextField.selectionBackground", new Color(0xBFE0CC));
        UIManager.put("TextField.selectionForeground", TEXTO);
        UIManager.put("ToolTip.font", new FontUIResource(normal(12)));
    }

    // ------------------------------------------------------------------ imagenes

    public static BufferedImage cargar(String ruta) {
        try {
            URL u = Estilo.class.getResource(ruta);
            if (u != null) {
                return ImageIO.read(u);
            }
            // Respaldo: cuando NetBeans ejecuta con "Run File" no siempre copia los recursos a build/classes.
            String[] bases = {"src", ".", "..", "../src"};
            for (String b : bases) {
                java.io.File f = new java.io.File(b, ruta);
                if (f.isFile()) {
                    return ImageIO.read(f);
                }
            }
        } catch (IOException ex) {
            return null;
        }
        return null;
    }

    private static BufferedImage paso(BufferedImage s, int w, int h) {
        BufferedImage d = new BufferedImage(Math.max(1, w), Math.max(1, h), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = d.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(s, 0, 0, Math.max(1, w), Math.max(1, h), null);
        g.dispose();
        return d;
    }

    /** Reduccion progresiva para conservar la nitidez. */
    public static BufferedImage escalar(BufferedImage src, int w, int h) {
        BufferedImage img = src;
        int cw = src.getWidth();
        int ch = src.getHeight();
        while (cw / 2 >= w && ch / 2 >= h) {
            cw /= 2;
            ch /= 2;
            img = paso(img, cw, ch);
        }
        return paso(img, w, h);
    }

    /** Icono cuadrado del paquete recursos (icono_NOMBRE.png). */
    public static ImageIcon icono(String nombre, int tam) {
        String clave = nombre + "@" + tam;
        ImageIcon ic = CACHE.get(clave);
        if (ic != null) {
            return ic;
        }
        BufferedImage img = cargar("/recursos/icono_" + nombre + ".png");
        if (img == null) {
            img = new BufferedImage(tam, tam, BufferedImage.TYPE_INT_ARGB);
        }
        ic = new ImageIcon(escalar(img, tam, tam));
        CACHE.put(clave, ic);
        return ic;
    }

    /** Logo institucional escalado a la altura indicada. */
    public static ImageIcon logo(int alto) {
        String clave = "logo@" + alto;
        ImageIcon ic = CACHE.get(clave);
        if (ic != null) {
            return ic;
        }
        BufferedImage img = cargar("/recursos/logo.png");
        if (img == null) {
            return new ImageIcon(new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB));
        }
        int ancho = Math.round(img.getWidth() * (float) alto / img.getHeight());
        ic = new ImageIcon(escalar(img, ancho, alto));
        CACHE.put(clave, ic);
        return ic;
    }

    public static Image iconoApp() {
        return cargar("/recursos/icono_app.png");
    }

    // ------------------------------------------------------------------ componentes

    public static JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(normal(12));
        l.setForeground(MUTED);
        return l;
    }

    public static JLabel texto(String texto, int estilo, float tam, Color color) {
        JLabel l = new JLabel(texto);
        l.setFont(fuente(estilo, tam));
        l.setForeground(color);
        return l;
    }

    public static Border bordeCampo(boolean error) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(error ? ROJO : BORDE_CAMPO, 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8));
    }

    public static void campo(JTextComponent c) {
        c.setFont(normal(14));
        c.setForeground(TEXTO);
        c.setBackground(Color.WHITE);
        c.setBorder(bordeCampo(false));
        c.setCaretColor(TEXTO);
    }

    public static void combo(JComboBox<?> c) {
        c.setFont(normal(14));
        c.setBackground(Color.WHITE);
        c.setForeground(TEXTO);
    }

    public static JScrollPane scroll(Component c, int alto) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createLineBorder(BORDE));
        sp.getViewport().setBackground(Color.WHITE);
        sp.setPreferredSize(new Dimension(400, alto));
        return sp;
    }

    // ------------------------------------------------------------------ tablas

    /** Renderizador de celdas con filas alternadas; las subclases pueden pintar filas especiales. */
    public static class CeldaRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int fila, int col) {
            super.getTableCellRendererComponent(t, v, sel, foco, fila, col);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            setHorizontalAlignment(LEFT);
            setFont(normal(13));
            Color fondo = fondoFila(t, fila);
            if (sel) {
                setBackground(fondo != null ? fondo.darker() : VERDE_CLARO);
            } else if (fondo != null) {
                setBackground(fondo);
            } else {
                setBackground(fila % 2 == 0 ? Color.WHITE : CEBRA);
            }
            Color c = colorTexto(t, fila, col, v);
            setForeground(c != null ? c : TEXTO);
            return this;
        }

        protected Color fondoFila(JTable t, int filaVista) {
            return null;
        }

        protected Color colorTexto(JTable t, int filaVista, int colVista, Object valor) {
            return null;
        }
    }

    private static class EncabezadoRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int fila, int col) {
            super.getTableCellRendererComponent(t, v, false, false, fila, col);
            setOpaque(true);
            setBackground(VERDE);
            setForeground(Color.WHITE);
            setFont(negrita(13));
            setHorizontalAlignment(LEFT);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 0, 1, VERDE_OSC),
                    BorderFactory.createEmptyBorder(0, 10, 0, 10)));
            return this;
        }
    }

    public static void tabla(JTable t) {
        t.setRowHeight(30);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(BORDE);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setFont(normal(13));
        t.setForeground(TEXTO);
        t.setSelectionBackground(VERDE_CLARO);
        t.setSelectionForeground(TEXTO);
        t.setFillsViewportHeight(true);
        t.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        JTableHeader h = t.getTableHeader();
        h.setReorderingAllowed(false);
        h.setDefaultRenderer(new EncabezadoRenderer());
        h.setPreferredSize(new Dimension(0, 34));
        CeldaRenderer r = new CeldaRenderer();
        t.setDefaultRenderer(Object.class, r);
        t.setDefaultRenderer(Number.class, r);
    }

    /** Fija anchos relativos de columnas (proporcionales). */
    public static void anchos(JTable t, int... w) {
        for (int i = 0; i < w.length && i < t.getColumnModel().getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        }
    }

    // ------------------------------------------------------------------ estilo automatico de formularios

    /** Convierte un JButton al estilo redondeado: opaque = relleno con su color; no opaque = solo contorno. */
    public static void boton(javax.swing.JButton b) {
        boolean relleno = b.isOpaque();
        b.setUI(new BotonUI());
        b.putClientProperty("cdtm.relleno", relleno);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        boolean html = b.getText() != null && b.getText().startsWith("<html>");
        if (!html) {
            b.setFont(negrita(13));
        } else {
            b.setFont(normal(15));
        }
        b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        boolean tile = b.getName() != null && b.getName().startsWith("tile");
        boolean plano = b.getName() != null && b.getName().startsWith("btnOjo");
        b.setBorder(plano ? BorderFactory.createEmptyBorder(0, 0, 0, 0)
                : tile ? BorderFactory.createEmptyBorder(10, 10, 10, 10) : BorderFactory.createEmptyBorder(6, 14, 6, 14));
    }

    private static void etiquetaPorNombre(JLabel l) {
        String n = l.getName() == null ? "" : l.getName();
        if (n.startsWith("lblTitulo")) {
            l.setFont(negrita(24));
        } else if (n.startsWith("lblH")) {
            l.setFont(negrita(17));
        } else if (n.startsWith("lblEt")) {
            l.setFont(normal(12));
        } else if (n.startsWith("lblGrande")) {
            l.setFont(negrita(20));
        } else if (n.startsWith("lblNeg")) {
            l.setFont(negrita(14));
        } else {
            l.setFont(normal(14));
        }
    }

    /** Aplica el estilo institucional a todos los componentes de un formulario segun su tipo y nombre. */
    public static void aplicar(java.awt.Container c) {
        for (Component k : c.getComponents()) {
            String n = k.getName() == null ? "" : k.getName();
            if (k instanceof javax.swing.JButton) {
                boton((javax.swing.JButton) k);
            } else if (k instanceof JTable) {
                if (n.startsWith("tbl")) {
                    tabla((JTable) k);
                }
            } else if (k instanceof javax.swing.JList) {
                ((javax.swing.JList<?>) k).setFont(normal(14));
            } else if (k instanceof JScrollPane) {
                ((JScrollPane) k).setBorder(BorderFactory.createLineBorder(BORDE));
                ((JScrollPane) k).getViewport().setBackground(Color.WHITE);
            } else if (k instanceof JTextComponent) {
                if (!(k instanceof Campo) && !(k instanceof CampoFecha) && !(k instanceof CampoHora)) {
                    campo((JTextComponent) k);
                }
            } else if (k instanceof JComboBox) {
                combo((JComboBox<?>) k);
            } else if (k instanceof JLabel) {
                etiquetaPorNombre((JLabel) k);
            }
            if (k instanceof javax.swing.JPanel && n.startsWith("pnlTarjeta")) {
                ((javax.swing.JPanel) k).setBorder(BorderFactory.createLineBorder(BORDE));
            }
            if (k instanceof javax.swing.JPanel && n.equals("pnlCabecera")) {
                ((javax.swing.JPanel) k).setBorder(BorderFactory.createMatteBorder(0, 0, 4, 0, VERDE));
            }
            if (k instanceof javax.swing.JTabbedPane) {
                PestanasUI.aplicar((javax.swing.JTabbedPane) k);
            }
            if (k instanceof javax.swing.JPanel || k instanceof JScrollPane || k instanceof javax.swing.JViewport
                    || k instanceof javax.swing.JTabbedPane) {
                aplicar((java.awt.Container) k);
            }
        }
    }
}
