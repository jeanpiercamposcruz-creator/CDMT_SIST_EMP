package com.cdtm.erp.util;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

/**
 * Cargador de iconos SVG vectoriales (carpeta {@code /icons/NOMBRE.svg} del classpath), sin librerías externas.
 *
 * <p>Interpreta el subconjunto de SVG que usan los iconos del ERP (viewBox, g, path con M L H V C S Q T A Z,
 * circle, ellipse, rect, line, polyline, polygon, fill / stroke / stroke-width / linecap / linejoin / opacity) y
 * los dibuja directamente con {@link Graphics2D}: al ser vectorial queda nítido a cualquier tamaño y densidad de
 * pantalla. El valor {@code currentColor} se sustituye por el color con que se pinta, de modo que un mismo archivo
 * sirve para todos los estados (reposo, hover, activo).
 */
public final class IconoSvg {

    private static final Map<String, IconoSvg> CACHE = new HashMap<String, IconoSvg>();
    private static final Map<String, ImageIcon> CACHE_IMAGENES = new HashMap<String, ImageIcon>();

    /** Un trazo o relleno del archivo, ya convertido a forma Java2D en coordenadas del viewBox. */
    private static final class Pieza {
        Shape forma;
        boolean relleno;
        boolean trazo;
        Color colorRelleno;   // null = currentColor
        Color colorTrazo;     // null = currentColor
        float grosor = 1f;
        int cap = BasicStroke.CAP_ROUND;
        int unir = BasicStroke.JOIN_ROUND;
        float opacidadRelleno = 1f;
        float opacidadTrazo = 1f;
    }

    /** Valores heredados de svg / g hacia sus hijos. */
    private static final class Heredado {
        String fill = "black";
        String stroke = "none";
        float grosor = 1f;
        String cap = "butt";
        String unir = "miter";
        float opacidad = 1f;
        float opRelleno = 1f;
        float opTrazo = 1f;

        Heredado copia() {
            Heredado h = new Heredado();
            h.fill = fill;
            h.stroke = stroke;
            h.grosor = grosor;
            h.cap = cap;
            h.unir = unir;
            h.opacidad = opacidad;
            h.opRelleno = opRelleno;
            h.opTrazo = opTrazo;
            return h;
        }
    }

    private final List<Pieza> piezas = new ArrayList<Pieza>();
    private double ancho = 24;
    private double alto = 24;
    private double origenX = 0;
    private double origenY = 0;

    private IconoSvg() {
    }

    // ------------------------------------------------------------------ API

    /** Icono {@code /icons/nombre.svg}; si no existe devuelve uno vacío (nunca null). */
    public static synchronized IconoSvg de(String nombre) {
        IconoSvg ic = CACHE.get(nombre);
        if (ic == null) {
            ic = cargar(nombre);
            CACHE.put(nombre, ic);
        }
        return ic;
    }

    /** Dibuja el icono dentro del cuadrado (x, y, tam, tam) con el color indicado. */
    public void pintar(Graphics2D g0, double x, double y, double tam, Color color) {
        pintar(g0, x, y, tam, color, 1f);
    }

    public void pintar(Graphics2D g0, double x, double y, double tam, Color color, float opacidad) {
        if (piezas.isEmpty() || tam <= 0) {
            return;
        }
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        double escala = tam / Math.max(ancho, alto);
        g.translate(x, y);
        g.scale(escala, escala);
        g.translate(-origenX, -origenY);
        for (Pieza p : piezas) {
            if (p.relleno) {
                Color c = p.colorRelleno == null ? color : p.colorRelleno;
                g.setComposite(AlphaComposite.SrcOver.derive(clamp(p.opacidadRelleno * opacidad)));
                g.setColor(c);
                g.fill(p.forma);
            }
            if (p.trazo && p.grosor > 0) {
                Color c = p.colorTrazo == null ? color : p.colorTrazo;
                g.setComposite(AlphaComposite.SrcOver.derive(clamp(p.opacidadTrazo * opacidad)));
                g.setColor(c);
                g.setStroke(new BasicStroke(p.grosor, p.cap, p.unir, 4f));
                g.draw(p.forma);
            }
        }
        g.dispose();
    }

    private static float clamp(float v) {
        return Math.max(0f, Math.min(1f, v));
    }

    /** Icono Swing de tamaño fijo (cuadrado) y color fijo, para botones, etiquetas y menús. */
    public Icon comoIcono(final int tam, final Color color) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                pintar((Graphics2D) g, x, y, tam, color);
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

    /**
     * Rasteriza el icono a una imagen de {@code tam x tam} píxeles multiplicada por {@code densidad} (2 = pantalla
     * de alta densidad) y la devuelve como {@link ImageIcon} escalado a {@code tam}. Útil para APIs que solo
     * aceptan imágenes.
     */
    public static synchronized ImageIcon imagen(String nombre, int tam, Color color, int densidad) {
        String clave = nombre + "@" + tam + "x" + densidad + "#" + color.getRGB();
        ImageIcon ic = CACHE_IMAGENES.get(clave);
        if (ic == null) {
            int px = tam * Math.max(1, densidad);
            BufferedImage img = new BufferedImage(px, px, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            de(nombre).pintar(g, 0, 0, px, color);
            g.dispose();
            ic = new ImageIcon(img);
            CACHE_IMAGENES.put(clave, ic);
        }
        return ic;
    }

    // ------------------------------------------------------------------ carga

    private static IconoSvg cargar(String nombre) {
        IconoSvg ic = new IconoSvg();
        try {
            InputStream in = IconoSvg.class.getResourceAsStream("/icons/" + nombre + ".svg");
            if (in == null) {
                // Respaldo: NetBeans no siempre copia los recursos a build/classes con "Run File".
                String[] bases = {"src/main/resources", "src", ".", "../src/main/resources"};
                for (String b : bases) {
                    File f = new File(b, "icons/" + nombre + ".svg");
                    if (f.isFile()) {
                        in = new java.io.FileInputStream(f);
                        break;
                    }
                }
            }
            if (in == null) {
                return ic;
            }
            try {
                DocumentBuilderFactory fab = DocumentBuilderFactory.newInstance();
                fab.setNamespaceAware(false);
                fab.setValidating(false);
                fab.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
                fab.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
                DocumentBuilder db = fab.newDocumentBuilder();
                Document doc = db.parse(in);
                ic.leer(doc.getDocumentElement());
            } finally {
                in.close();
            }
        } catch (Exception ex) {
            System.err.println("No se pudo cargar el icono SVG '" + nombre + "': " + ex.getMessage());
        }
        return ic;
    }

    private void leer(Element svg) {
        String vb = svg.getAttribute("viewBox");
        if (!vb.isEmpty()) {
            double[] v = numeros(vb);
            if (v.length == 4 && v[2] > 0 && v[3] > 0) {
                origenX = v[0];
                origenY = v[1];
                ancho = v[2];
                alto = v[3];
            }
        } else {
            ancho = numeroAttr(svg, "width", 24);
            alto = numeroAttr(svg, "height", 24);
        }
        recorrer(svg, new Heredado());
    }

    private void recorrer(Element el, Heredado padre) {
        Heredado h = padre.copia();
        aplicarAtributos(el, h);
        String tag = el.getTagName();
        Shape forma = null;
        switch (tag) {
            case "path":
                forma = Trazado.parsear(el.getAttribute("d"));
                break;
            case "circle": {
                double r = numeroAttr(el, "r", 0);
                forma = new Ellipse2D.Double(numeroAttr(el, "cx", 0) - r, numeroAttr(el, "cy", 0) - r, 2 * r, 2 * r);
                break;
            }
            case "ellipse": {
                double rx = numeroAttr(el, "rx", 0);
                double ry = numeroAttr(el, "ry", 0);
                forma = new Ellipse2D.Double(numeroAttr(el, "cx", 0) - rx, numeroAttr(el, "cy", 0) - ry, 2 * rx, 2 * ry);
                break;
            }
            case "rect": {
                double x = numeroAttr(el, "x", 0);
                double y = numeroAttr(el, "y", 0);
                double w = numeroAttr(el, "width", 0);
                double hh = numeroAttr(el, "height", 0);
                double rx = numeroAttr(el, "rx", -1);
                double ry = numeroAttr(el, "ry", -1);
                if (rx < 0 && ry < 0) {
                    forma = new Rectangle2D.Double(x, y, w, hh);
                } else {
                    if (rx < 0) {
                        rx = ry;
                    }
                    if (ry < 0) {
                        ry = rx;
                    }
                    forma = new RoundRectangle2D.Double(x, y, w, hh, rx * 2, ry * 2);
                }
                break;
            }
            case "line":
                forma = new Line2D.Double(numeroAttr(el, "x1", 0), numeroAttr(el, "y1", 0),
                        numeroAttr(el, "x2", 0), numeroAttr(el, "y2", 0));
                break;
            case "polyline":
            case "polygon": {
                double[] v = numeros(el.getAttribute("points"));
                if (v.length >= 4) {
                    Path2D.Double p = new Path2D.Double();
                    p.moveTo(v[0], v[1]);
                    for (int i = 2; i + 1 < v.length; i += 2) {
                        p.lineTo(v[i], v[i + 1]);
                    }
                    if ("polygon".equals(tag)) {
                        p.closePath();
                    }
                    forma = p;
                }
                break;
            }
            default:
                break;
        }
        if (forma != null) {
            agregar(forma, h);
        }
        NodeList hijos = el.getChildNodes();
        for (int i = 0; i < hijos.getLength(); i++) {
            Node n = hijos.item(i);
            if (n instanceof Element) {
                recorrer((Element) n, h);
            }
        }
    }

    private void agregar(Shape forma, Heredado h) {
        Pieza p = new Pieza();
        p.forma = forma;
        p.relleno = !"none".equals(h.fill);
        p.trazo = !"none".equals(h.stroke);
        p.colorRelleno = color(h.fill);
        p.colorTrazo = color(h.stroke);
        p.grosor = h.grosor;
        p.cap = "round".equals(h.cap) ? BasicStroke.CAP_ROUND : "square".equals(h.cap) ? BasicStroke.CAP_SQUARE
                : BasicStroke.CAP_BUTT;
        p.unir = "round".equals(h.unir) ? BasicStroke.JOIN_ROUND : "bevel".equals(h.unir) ? BasicStroke.JOIN_BEVEL
                : BasicStroke.JOIN_MITER;
        p.opacidadRelleno = h.opacidad * h.opRelleno;
        p.opacidadTrazo = h.opacidad * h.opTrazo;
        piezas.add(p);
    }

    private static void aplicarAtributos(Element el, Heredado h) {
        String s = valor(el, "fill");
        if (s != null) {
            h.fill = s;
        }
        s = valor(el, "stroke");
        if (s != null) {
            h.stroke = s;
        }
        s = valor(el, "stroke-width");
        if (s != null) {
            h.grosor = (float) numero(s, h.grosor);
        }
        s = valor(el, "stroke-linecap");
        if (s != null) {
            h.cap = s;
        }
        s = valor(el, "stroke-linejoin");
        if (s != null) {
            h.unir = s;
        }
        s = valor(el, "opacity");
        if (s != null) {
            h.opacidad = (float) numero(s, 1);
        }
        s = valor(el, "fill-opacity");
        if (s != null) {
            h.opRelleno = (float) numero(s, 1);
        }
        s = valor(el, "stroke-opacity");
        if (s != null) {
            h.opTrazo = (float) numero(s, 1);
        }
    }

    /** Atributo o propiedad dentro de style="..."; null si no está. */
    private static String valor(Element el, String nombre) {
        if (el.hasAttribute(nombre)) {
            return el.getAttribute(nombre).trim();
        }
        String style = el.getAttribute("style");
        if (!style.isEmpty()) {
            for (String par : style.split(";")) {
                int i = par.indexOf(':');
                if (i > 0 && par.substring(0, i).trim().equals(nombre)) {
                    return par.substring(i + 1).trim();
                }
            }
        }
        return null;
    }

    /** Color explícito, o null cuando es currentColor / none (se usa el color de pintado). */
    private static Color color(String s) {
        if (s == null || s.isEmpty() || "none".equals(s) || "currentColor".equalsIgnoreCase(s)) {
            return null;
        }
        try {
            if (s.startsWith("#")) {
                String hex = s.substring(1);
                if (hex.length() == 3) {
                    hex = "" + hex.charAt(0) + hex.charAt(0) + hex.charAt(1) + hex.charAt(1) + hex.charAt(2)
                            + hex.charAt(2);
                }
                return new Color(Integer.parseInt(hex, 16));
            }
        } catch (NumberFormatException ex) {
            return Color.BLACK;
        }
        switch (s) {
            case "white":
                return Color.WHITE;
            case "black":
                return Color.BLACK;
            default:
                return Color.BLACK;
        }
    }

    private static double numeroAttr(Element el, String nombre, double defecto) {
        String s = el.getAttribute(nombre);
        return s.isEmpty() ? defecto : numero(s, defecto);
    }

    private static double numero(String s, double defecto) {
        try {
            return Double.parseDouble(s.replaceAll("[a-zA-Z%]+$", "").trim());
        } catch (NumberFormatException ex) {
            return defecto;
        }
    }

    private static double[] numeros(String s) {
        List<Double> l = new ArrayList<Double>();
        Trazado.Lector lec = new Trazado.Lector(s);
        while (lec.hayNumero()) {
            l.add(lec.numero());
        }
        double[] r = new double[l.size()];
        for (int i = 0; i < r.length; i++) {
            r[i] = l.get(i);
        }
        return r;
    }

    // ------------------------------------------------------------------ atributo d= de los path

    /** Intérprete de datos de trazado SVG (M L H V C S Q T A Z, absolutos y relativos). */
    static final class Trazado {

        private Trazado() {
        }

        /** Lector de números sobre texto con separadores flexibles ("1.5.5", "-2-3", "1e-2"). */
        static final class Lector {
            private final String s;
            private int i;

            Lector(String s) {
                this.s = s == null ? "" : s;
            }

            void saltar() {
                while (i < s.length() && (s.charAt(i) == ' ' || s.charAt(i) == ',' || s.charAt(i) == '\n'
                        || s.charAt(i) == '\t' || s.charAt(i) == '\r')) {
                    i++;
                }
            }

            boolean fin() {
                saltar();
                return i >= s.length();
            }

            boolean hayNumero() {
                saltar();
                if (i >= s.length()) {
                    return false;
                }
                char c = s.charAt(i);
                return c == '-' || c == '+' || c == '.' || (c >= '0' && c <= '9');
            }

            char comando() {
                saltar();
                return s.charAt(i++);
            }

            boolean esComando() {
                saltar();
                return i < s.length() && Character.isLetter(s.charAt(i)) && s.charAt(i) != 'e'
                        && s.charAt(i) != 'E';
            }

            double numero() {
                saltar();
                int ini = i;
                if (i < s.length() && (s.charAt(i) == '-' || s.charAt(i) == '+')) {
                    i++;
                }
                boolean punto = false;
                while (i < s.length()) {
                    char c = s.charAt(i);
                    if (c >= '0' && c <= '9') {
                        i++;
                    } else if (c == '.' && !punto) {
                        punto = true;
                        i++;
                    } else if ((c == 'e' || c == 'E') && i + 1 < s.length()
                            && (Character.isDigit(s.charAt(i + 1)) || s.charAt(i + 1) == '-'
                            || s.charAt(i + 1) == '+')) {
                        i += 2;
                    } else {
                        break;
                    }
                }
                return Double.parseDouble(s.substring(ini, i));
            }

            /** Las banderas del arco son un solo dígito y pueden ir pegadas al número siguiente. */
            boolean bandera() {
                saltar();
                return s.charAt(i++) == '1';
            }
        }

        static Path2D.Double parsear(String d) {
            Path2D.Double p = new Path2D.Double();
            Lector l = new Lector(d);
            double cx = 0;
            double cy = 0;
            double ix = 0;
            double iy = 0;
            double ux = 0;   // último punto de control (para S y T)
            double uy = 0;
            char cmd = 0;
            char previo = 0;
            while (!l.fin()) {
                if (l.esComando()) {
                    cmd = l.comando();
                } else if (cmd == 'M') {
                    cmd = 'L';
                } else if (cmd == 'm') {
                    cmd = 'l';
                }
                boolean rel = Character.isLowerCase(cmd);
                switch (Character.toUpperCase(cmd)) {
                    case 'M': {
                        double x = l.numero();
                        double y = l.numero();
                        cx = rel ? cx + x : x;
                        cy = rel ? cy + y : y;
                        p.moveTo(cx, cy);
                        ix = cx;
                        iy = cy;
                        break;
                    }
                    case 'L': {
                        double x = l.numero();
                        double y = l.numero();
                        cx = rel ? cx + x : x;
                        cy = rel ? cy + y : y;
                        p.lineTo(cx, cy);
                        break;
                    }
                    case 'H': {
                        double x = l.numero();
                        cx = rel ? cx + x : x;
                        p.lineTo(cx, cy);
                        break;
                    }
                    case 'V': {
                        double y = l.numero();
                        cy = rel ? cy + y : y;
                        p.lineTo(cx, cy);
                        break;
                    }
                    case 'C': {
                        double x1 = l.numero();
                        double y1 = l.numero();
                        double x2 = l.numero();
                        double y2 = l.numero();
                        double x = l.numero();
                        double y = l.numero();
                        if (rel) {
                            x1 += cx;
                            y1 += cy;
                            x2 += cx;
                            y2 += cy;
                            x += cx;
                            y += cy;
                        }
                        p.curveTo(x1, y1, x2, y2, x, y);
                        ux = x2;
                        uy = y2;
                        cx = x;
                        cy = y;
                        break;
                    }
                    case 'S': {
                        double x2 = l.numero();
                        double y2 = l.numero();
                        double x = l.numero();
                        double y = l.numero();
                        if (rel) {
                            x2 += cx;
                            y2 += cy;
                            x += cx;
                            y += cy;
                        }
                        boolean enc = previo == 'C' || previo == 'S';
                        double x1 = enc ? 2 * cx - ux : cx;
                        double y1 = enc ? 2 * cy - uy : cy;
                        p.curveTo(x1, y1, x2, y2, x, y);
                        ux = x2;
                        uy = y2;
                        cx = x;
                        cy = y;
                        break;
                    }
                    case 'Q': {
                        double x1 = l.numero();
                        double y1 = l.numero();
                        double x = l.numero();
                        double y = l.numero();
                        if (rel) {
                            x1 += cx;
                            y1 += cy;
                            x += cx;
                            y += cy;
                        }
                        p.quadTo(x1, y1, x, y);
                        ux = x1;
                        uy = y1;
                        cx = x;
                        cy = y;
                        break;
                    }
                    case 'T': {
                        double x = l.numero();
                        double y = l.numero();
                        if (rel) {
                            x += cx;
                            y += cy;
                        }
                        boolean enc = previo == 'Q' || previo == 'T';
                        double x1 = enc ? 2 * cx - ux : cx;
                        double y1 = enc ? 2 * cy - uy : cy;
                        p.quadTo(x1, y1, x, y);
                        ux = x1;
                        uy = y1;
                        cx = x;
                        cy = y;
                        break;
                    }
                    case 'A': {
                        double rx = l.numero();
                        double ry = l.numero();
                        double rot = l.numero();
                        boolean grande = l.bandera();
                        boolean barrido = l.bandera();
                        double x = l.numero();
                        double y = l.numero();
                        if (rel) {
                            x += cx;
                            y += cy;
                        }
                        arco(p, cx, cy, rx, ry, rot, grande, barrido, x, y);
                        cx = x;
                        cy = y;
                        break;
                    }
                    case 'Z':
                        p.closePath();
                        cx = ix;
                        cy = iy;
                        break;
                    default:
                        return p;
                }
                previo = Character.toUpperCase(cmd);
            }
            return p;
        }

        /** Arco elíptico SVG (parametrización por extremos, apéndice F.6 de la especificación). */
        private static void arco(Path2D.Double p, double x1, double y1, double rx, double ry, double rotGrados,
                boolean grande, boolean barrido, double x2, double y2) {
            if ((x1 == x2 && y1 == y2)) {
                return;
            }
            rx = Math.abs(rx);
            ry = Math.abs(ry);
            if (rx == 0 || ry == 0) {
                p.lineTo(x2, y2);
                return;
            }
            double phi = Math.toRadians(rotGrados % 360);
            double cosPhi = Math.cos(phi);
            double sinPhi = Math.sin(phi);
            double dx = (x1 - x2) / 2;
            double dy = (y1 - y2) / 2;
            double x1p = cosPhi * dx + sinPhi * dy;
            double y1p = -sinPhi * dx + cosPhi * dy;
            double lambda = (x1p * x1p) / (rx * rx) + (y1p * y1p) / (ry * ry);
            if (lambda > 1) {
                double s = Math.sqrt(lambda);
                rx *= s;
                ry *= s;
            }
            double num = rx * rx * ry * ry - rx * rx * y1p * y1p - ry * ry * x1p * x1p;
            double den = rx * rx * y1p * y1p + ry * ry * x1p * x1p;
            double coef = den == 0 ? 0 : Math.sqrt(Math.max(0, num / den));
            if (grande == barrido) {
                coef = -coef;
            }
            double cxp = coef * (rx * y1p / ry);
            double cyp = coef * -(ry * x1p / rx);
            double cx = cosPhi * cxp - sinPhi * cyp + (x1 + x2) / 2;
            double cy = sinPhi * cxp + cosPhi * cyp + (y1 + y2) / 2;
            double ang1 = Math.atan2((y1p - cyp) / ry, (x1p - cxp) / rx);
            double ang2 = Math.atan2((-y1p - cyp) / ry, (-x1p - cxp) / rx);
            double delta = ang2 - ang1;
            if (!barrido && delta > 0) {
                delta -= 2 * Math.PI;
            } else if (barrido && delta < 0) {
                delta += 2 * Math.PI;
            }
            // Arc2D mide los ángulos en sentido antihorario con Y hacia arriba; SVG es horario con Y hacia abajo.
            Arc2D.Double arco = new Arc2D.Double(cx - rx, cy - ry, 2 * rx, 2 * ry,
                    -Math.toDegrees(ang1), -Math.toDegrees(delta), Arc2D.OPEN);
            AffineTransform at = AffineTransform.getRotateInstance(phi, cx, cy);
            p.append(arco.getPathIterator(at), true);
            p.lineTo(x2, y2);
        }
    }
}
