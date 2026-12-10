package com.cdtm.erp.util;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.IntConsumer;
import javax.swing.BorderFactory;

/**
 * Tarjetas Bento del Dashboard Gerencial dibujadas por completo con {@link Graphics2D}: KPI con mini-sparkline, arco
 * semicircular de categorías, barras de utilidad (verde esmeralda) frente a ingresos (dorado) y barras de matrículas con
 * curva de tendencia suavizada. Todas heredan la tarjeta marfil de {@link Tema.Tarjeta} (#FAF9F5, borde #E2DDD2,
 * arc 20) y no dependen del Look and Feel ni de glifos Unicode de la fuente.
 */
public final class GraficosGerencial {

    /** Verde salvia (tercer color institucional de las leyendas). */
    public static final Color SALVIA = new Color(0x8FB39A);
    /** Gris arena (cuarto color de las leyendas). */
    public static final Color GRIS_ARENA = new Color(0xBFB8A5);
    /** Dorado suave de las barras comparativas. */
    public static final Color DORADO_BARRA = new Color(0xD4AF37);
    /** Azul de la familia de alquileres (sparkline). */
    public static final Color AZUL = new Color(0x4F7FA8);

    private static final Color GUIA = new Color(0xDDD7C8);
    private static final Color BASE = new Color(0xCFC8B8);
    private static final Color CORAL_BARRA = new Color(0xC9564E);
    private static final Color OSCURO = new Color(0x1F2A22);
    private static final Color SOBRE_SLOT = new Color(0xF0ECE0);
    private static final Color PISTA = new Color(0xEAE5DA);

    private GraficosGerencial() {
    }

    // ------------------------------------------------------------------ utilidades

    private static Font negrita(float t) {
        return Estilo.negrita(t);
    }

    private static Font normal(float t) {
        return Estilo.normal(t);
    }

    private static void texto(Graphics2D g, String s, Font f, Color c, double x, double y) {
        g.setFont(f);
        g.setColor(c);
        g.drawString(s, (float) x, (float) y);
    }

    private static int ancho(Graphics2D g, Font f, String s) {
        return g.getFontMetrics(f).stringWidth(s);
    }

    private static Color alfa(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, a)));
    }

    private static String dinero(double v) {
        return v < -0.005 ? "-" + Formato.dinero(-v) : Formato.dinero(Math.abs(v));
    }

    private static String redondear(double x) {
        double r = Math.round(x * 10) / 10.0;
        return r == Math.floor(r) ? String.valueOf((long) r) : String.format(Locale.US, "%.1f", r);
    }

    /** Cifra compacta para los ejes: 1.2k, 3M, 850. */
    static String corto(double v) {
        double a = Math.abs(v);
        String s = a >= 1_000_000 ? redondear(a / 1_000_000) + "M" : a >= 1000 ? redondear(a / 1000) + "k" : redondear(a);
        return (v < -0.0001 ? "-" : "") + s;
    }

    private static double pasoNice(double bruto) {
        if (bruto <= 0) {
            return 1;
        }
        double mag = Math.pow(10, Math.floor(Math.log10(bruto)));
        double r = bruto / mag;
        double n = r <= 1 ? 1 : r <= 2 ? 2 : r <= 5 ? 5 : 10;
        return n * mag;
    }

    /** Escala vertical con límites "redondos" para que las guías horizontales caigan en valores legibles. */
    private static final class Escala {
        double bot;
        double top;
        double paso;

        static Escala de(double min, double max, boolean enteros) {
            min = Math.min(0, min);
            max = Math.max(0, max);
            if (max - min < 1e-9) {
                max = 4;
            }
            Escala e = new Escala();
            double p = pasoNice((max - min) / 4);
            e.paso = enteros ? Math.max(1, p) : p;
            e.top = Math.ceil(max / e.paso - 1e-9) * e.paso;
            e.bot = Math.floor(min / e.paso + 1e-9) * e.paso;
            if (e.top <= e.bot) {
                e.top = e.bot + e.paso;
            }
            return e;
        }

        double y(double v, double y0, double y1) {
            return y1 - (v - bot) / (top - bot) * (y1 - y0);
        }
    }

    /** Curva cúbica suavizada (Catmull-Rom → Bézier) que no se sale del rango vertical de cada tramo. */
    static Path2D.Double suave(double[] x, double[] y) {
        Path2D.Double p = new Path2D.Double();
        int n = x.length;
        if (n == 0) {
            return p;
        }
        p.moveTo(x[0], y[0]);
        for (int i = 0; i < n - 1; i++) {
            double x0 = i > 0 ? x[i - 1] : x[i];
            double y0 = i > 0 ? y[i - 1] : y[i];
            double x1 = x[i];
            double y1 = y[i];
            double x2 = x[i + 1];
            double y2 = y[i + 1];
            double x3 = i + 2 < n ? x[i + 2] : x2;
            double y3 = i + 2 < n ? y[i + 2] : y2;
            double c1y = y1 + (y2 - y0) / 6;
            double c2y = y2 - (y3 - y1) / 6;
            double lo = Math.min(y1, y2);
            double hi = Math.max(y1, y2);
            c1y = Math.max(lo, Math.min(hi, c1y));
            c2y = Math.max(lo, Math.min(hi, c2y));
            p.curveTo(x1 + (x2 - x0) / 6, c1y, x2 - (x3 - x1) / 6, c2y, x2, y2);
        }
        return p;
    }

    /** Barra con las dos esquinas del extremo libre redondeadas (arc px) y la base recta sobre la línea cero. */
    private static Shape barra(double x, double yBase, double w, double yEnd, double arc) {
        double top = Math.min(yBase, yEnd);
        double alto = Math.max(Math.abs(yEnd - yBase), 1);
        boolean arriba = yEnd <= yBase;
        Area a = new Area(new RoundRectangle2D.Double(x, arriba ? top : top - arc, w, alto + arc, arc, arc));
        a.intersect(new Area(new Rectangle2D.Double(x, top, w, alto)));
        return a;
    }

    private static void triangulo(Graphics2D g, double cx, double cy, double lado, boolean arriba, Color c) {
        Path2D.Double t = new Path2D.Double();
        double m = lado / 2;
        if (arriba) {
            t.moveTo(cx - m, cy + m * 0.6);
            t.lineTo(cx + m, cy + m * 0.6);
            t.lineTo(cx, cy - m * 0.7);
        } else {
            t.moveTo(cx - m, cy - m * 0.6);
            t.lineTo(cx + m, cy - m * 0.6);
            t.lineTo(cx, cy + m * 0.7);
        }
        t.closePath();
        g.setColor(c);
        g.fill(t);
    }

    /** Globo oscuro con título y líneas con punto de color; se ubica a la derecha de {@code xDer} o a la izquierda de {@code xIzq}. */
    private static void globo(Graphics2D g, int w, int h, double xDer, double xIzq, double y, String titulo,
            String[] lineas, Color[] puntos) {
        Font ft = negrita(12f);
        Font fl = normal(12f);
        double tw = ancho(g, ft, titulo);
        for (String l : lineas) {
            tw = Math.max(tw, 14 + ancho(g, fl, l));
        }
        double bw = tw + 26;
        double bh = 14 + 18 + lineas.length * 18 + 4;
        double x = xDer + bw <= w - 6 ? xDer : xIzq - bw;
        x = Math.max(6, x);
        y = Math.max(6, Math.min(h - bh - 6, y));
        g.setColor(new Color(60, 50, 20, 36));
        g.fill(new RoundRectangle2D.Double(x + 1, y + 3, bw, bh, 14, 14));
        g.setColor(alfa(OSCURO, 242));
        g.fill(new RoundRectangle2D.Double(x, y, bw, bh, 14, 14));
        texto(g, titulo, ft, Color.WHITE, x + 13, y + 22);
        for (int i = 0; i < lineas.length; i++) {
            double by = y + 22 + 18 * (i + 1);
            g.setColor(puntos[i]);
            g.fill(new Ellipse2D.Double(x + 13, by - 8, 7, 7));
            texto(g, lineas[i], fl, new Color(0xF3F0E8), x + 27, by);
        }
    }

    /** Base de las tarjetas dibujadas: tarjeta marfil sin hijos cuyo contenido se pinta en {@link #dibujar}. */
    public abstract static class Base extends Tema.Tarjeta {

        protected Base() {
            super(new BorderLayout());
            setBorder(BorderFactory.createEmptyBorder());
        }

        /** Dibuja el contenido; {@code w} y {@code h} son el área visible de la tarjeta (sin sombra). */
        protected abstract void dibujar(Graphics2D g, int w, int h);

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0.create();
            Tema.calidad(g);
            g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            dibujar(g, getWidth() - 1, getHeight() - 2);
            g.dispose();
        }

        /** Marca dorada + título de sección (+ subtítulo atenuado). */
        static void titulo(Graphics2D g, double x, double y, String t, String sub) {
            g.setColor(Tema.DORADO);
            g.fill(new RoundRectangle2D.Double(x, y, 4, 18, 4, 4));
            texto(g, t, negrita(15f), Tema.TEXTO, x + 14, y + 14);
            if (sub != null) {
                texto(g, sub, normal(11.5f), Tema.TEXTO_SUAVE, x + 14, y + 33);
            }
        }
    }

    // ------------------------------------------------------------------ KPI con sparkline

    /**
     * Tarjeta ejecutiva de indicador: cápsula con icono SVG, etiqueta, cifra grande, píldora (variación o contador) y
     * mini-sparkline de los últimos meses.
     */
    public static final class Kpi extends Base {

        private String etiqueta;
        private String icono;
        private Color fondoIcono;
        private Color colorIcono;
        private String valor = "—";
        private Color colorValor = Tema.TEXTO;
        private String pildora = "";
        private String pildoraCorta = "";
        private Color fondoPildora = Tema.ARENA;
        private Color colorPildora = Tema.TEXTO_SUAVE;
        /** -1 = baja, 0 = sin flecha, 1 = sube. */
        private int flecha;
        private double[] serie = new double[0];
        private Color colorLinea = Tema.VERDE;

        public Kpi(String etiqueta, String icono) {
            this.etiqueta = etiqueta;
            this.icono = icono;
            this.fondoIcono = Tema.MENTA;
            this.colorIcono = Tema.VERDE;
            setPreferredSize(new Dimension(220, 140));
            setMinimumSize(new Dimension(150, 140));
            getAccessibleContext().setAccessibleName(etiqueta);
        }

        /** Constructor sin argumentos: el diseñador lo crea así y luego fija etiqueta e icono. */
        public Kpi() {
            this("", "caja");
        }

        public String getEtiqueta() {
            return etiqueta;
        }

        /** Rótulo pequeño sobre la cifra. */
        public void setEtiqueta(String etiqueta) {
            this.etiqueta = etiqueta;
            getAccessibleContext().setAccessibleName(etiqueta);
            repaint();
        }

        public String getIcono() {
            return icono;
        }

        /** Nombre del icono SVG de la cápsula (ver {@link IconoSvg}). */
        public void setIcono(String icono) {
            this.icono = icono;
            repaint();
        }

        public void setDatos(String icono, Color fondoIcono, Color colorIcono, String valor, Color colorValor,
                String pildora, String pildoraCorta, Color fondoPildora, Color colorPildora, int flecha,
                double[] serie, Color colorLinea) {
            this.icono = icono;
            this.fondoIcono = fondoIcono;
            this.colorIcono = colorIcono;
            this.valor = valor;
            this.colorValor = colorValor;
            this.pildora = pildora;
            this.pildoraCorta = pildoraCorta;
            this.fondoPildora = fondoPildora;
            this.colorPildora = colorPildora;
            this.flecha = flecha;
            this.serie = serie == null ? new double[0] : serie;
            this.colorLinea = colorLinea;
            setToolTipText(etiqueta + ": " + valor + (pildora.isEmpty() ? "" : " · " + pildora));
            getAccessibleContext().setAccessibleDescription(etiqueta + ": " + valor);
            repaint();
        }

        @Override
        protected void dibujar(Graphics2D g, int w, int h) {
            double x = 16;
            double lado = 40;
            double y = 14;
            g.setColor(fondoIcono);
            g.fill(new RoundRectangle2D.Double(x, y, lado, lado, 14, 14));
            IconoSvg.de(icono).pintar(g, x + (lado - 21) / 2, y + (lado - 21) / 2, 21, colorIcono);

            Font fe = negrita(13f);
            FontMetrics me = g.getFontMetrics(fe);
            double xt = x + lado + 11;
            texto(g, Bento.recortar(me, etiqueta, (int) (w - 16 - xt)), fe, Tema.TEXTO_SUAVE, xt,
                    y + lado / 2 + (me.getAscent() - me.getDescent()) / 2.0);

            float tam = 27f;
            Font fv = negrita(tam);
            while (tam > 16f && ancho(g, fv, valor) > w - 32) {
                tam -= 1f;
                fv = negrita(tam);
            }
            texto(g, valor, fv, colorValor, 16, 92);

            double filaY = h - 28;
            double sw = Math.max(60, Math.min(112, (w - 32) * 0.40));
            double sx = w - 16 - sw;
            dibujarSparkline(g, sx, filaY - 16, sw, 32);

            Font fp = negrita(11f);
            double libre = sx - 8 - 16;
            String t = pildora;
            double extra = flecha != 0 ? 14 : 0;
            if (ancho(g, fp, t) + 20 + extra > libre) {
                t = pildoraCorta;
            }
            if (t != null && !t.isEmpty() && ancho(g, fp, t) + 20 + extra <= libre + 6) {
                double pw = ancho(g, fp, t) + 20 + extra;
                g.setColor(fondoPildora);
                g.fill(new RoundRectangle2D.Double(16, filaY - 12, pw, 24, 24, 24));
                double tx = 16 + 10;
                if (flecha != 0) {
                    triangulo(g, tx + 4, filaY, 8, flecha > 0, colorPildora);
                    tx += 14;
                }
                texto(g, t, fp, colorPildora, tx, filaY + 4);
            }
        }

        private void dibujarSparkline(Graphics2D g, double x, double y, double w, double h) {
            int n = serie.length;
            if (n < 2) {
                return;
            }
            double min = Double.MAX_VALUE;
            double max = -Double.MAX_VALUE;
            for (double v : serie) {
                min = Math.min(min, v);
                max = Math.max(max, v);
            }
            double rango = max - min;
            double[] px = new double[n];
            double[] py = new double[n];
            double pad = 4;
            for (int i = 0; i < n; i++) {
                px[i] = x + pad + i * (w - 2 * pad) / (n - 1);
                py[i] = rango < 1e-9 ? y + h / 2 : y + h - pad - (serie[i] - min) / rango * (h - 2 * pad);
            }
            Path2D.Double linea = suave(px, py);
            Path2D.Double area = new Path2D.Double(linea);
            area.lineTo(px[n - 1], y + h);
            area.lineTo(px[0], y + h);
            area.closePath();
            g.setPaint(new GradientPaint(0, (float) y, alfa(colorLinea, 60), 0, (float) (y + h), alfa(colorLinea, 0)));
            g.fill(area);
            g.setPaint(null);
            g.setColor(colorLinea);
            g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(linea);
            g.setStroke(new BasicStroke(1f));
            g.setColor(Color.WHITE);
            g.fill(new Ellipse2D.Double(px[n - 1] - 4.5, py[n - 1] - 4.5, 9, 9));
            g.setColor(colorLinea);
            g.fill(new Ellipse2D.Double(px[n - 1] - 3, py[n - 1] - 3, 6, 6));
        }
    }

    // ------------------------------------------------------------------ arco de categorías

    /** Un tramo del arco: deporte o categoría con su cantidad de alumnos y su color de leyenda. */
    public static final class Segmento {
        public final String nombre;
        public final int cantidad;
        public final Color color;

        public Segmento(String nombre, int cantidad, Color color) {
            this.nombre = nombre;
            this.cantidad = cantidad;
            this.color = color;
        }
    }

    /**
     * Arco semicircular con puntas redondeadas: el trazo grueso reparte los alumnos activos por deporte (mismos colores
     * que la leyenda) y el trazo fino interior marca el porcentaje de alumnos activos al día, que se lee en el centro.
     */
    public static final class Categorias extends Base {

        private List<Segmento> segmentos = new ArrayList<Segmento>();
        private double pctAlDia;
        private int totalAlumnos;
        private int hover = -1;
        private double gcx;
        private double gcy;
        private double gR;
        private double gTrazo;
        private final List<Rectangle2D.Double> celdas = new ArrayList<Rectangle2D.Double>();

        public Categorias() {
            setPreferredSize(new Dimension(340, 330));
            setMinimumSize(new Dimension(220, 330));
            MouseAdapter m = new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int i = indiceEn(e.getPoint());
                    if (i != hover) {
                        hover = i;
                        repaint();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    if (hover != -1) {
                        hover = -1;
                        repaint();
                    }
                }
            };
            addMouseListener(m);
            addMouseMotionListener(m);
        }

        public void setDatos(List<Segmento> segmentos, double pctAlDia, int totalAlumnos) {
            this.segmentos = segmentos;
            this.pctAlDia = Math.max(0, Math.min(1, pctAlDia));
            this.totalAlumnos = totalAlumnos;
            this.hover = -1;
            repaint();
        }

        private int suma() {
            int s = 0;
            for (Segmento sg : segmentos) {
                s += sg.cantidad;
            }
            return s;
        }

        private int indiceEn(Point p) {
            for (int i = 0; i < celdas.size(); i++) {
                if (celdas.get(i).contains(p)) {
                    return i;
                }
            }
            int total = suma();
            if (total > 0 && gR > 0) {
                double dx = p.x - gcx;
                double dy = gcy - p.y;
                double r = Math.hypot(dx, dy);
                if (dy >= -4 && Math.abs(r - gR) <= gTrazo / 2 + 3) {
                    double ang = Math.toDegrees(Math.atan2(Math.max(dy, 0), -dx));   // 0 = izquierda, 180 = derecha
                    double acum = 0;
                    for (int i = 0; i < segmentos.size(); i++) {
                        acum += 180.0 * segmentos.get(i).cantidad / total;
                        if (ang <= acum) {
                            return i;
                        }
                    }
                    return segmentos.size() - 1;
                }
            }
            return -1;
        }

        @Override
        protected void dibujar(Graphics2D g, int w, int h) {
            titulo(g, 18, 16, "Rendimiento de categorías", "Alumnos activos por deporte");
            int n = segmentos.size();
            int filas = Math.max(1, (n + 1) / 2);
            double leyH = filas * 26;
            double yLey = h - 14 - leyH;
            double pilH = 28;
            double yPil = yLey - 12 - pilH;
            double base = yPil - 14;
            double trazo = 18;
            double r = Math.min((w - 36 - trazo) / 2.0, base - 66 - trazo / 2);
            r = Math.max(46, r);
            gTrazo = trazo;
            gR = r;
            gcx = w / 2.0;
            gcy = base;
            int total = suma();
            double capDeg = Math.toDegrees((trazo / 2) / r);

            // pista base
            g.setStroke(new BasicStroke((float) trazo, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(total == 0 ? PISTA : alfa(PISTA, 0));
            if (total == 0) {
                g.draw(new Arc2D.Double(gcx - r, gcy - r, 2 * r, 2 * r, 180 - capDeg, -(180 - 2 * capDeg), Arc2D.OPEN));
            }
            // tramos por deporte
            double acum = 0;
            for (int i = 0; i < n && total > 0; i++) {
                Segmento s = segmentos.get(i);
                double span = 180.0 * s.cantidad / total;
                double ini = acum;
                acum += span;
                if (s.cantidad <= 0) {
                    continue;
                }
                double pad = capDeg + 1.2;
                double ext = span - 2 * pad;
                double start = 180 - (ini + pad);
                boolean activo = i == hover;
                float grosor = (float) (activo ? trazo + 4 : trazo);
                g.setStroke(new BasicStroke(grosor, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(hover >= 0 && !activo ? alfa(s.color, 110) : s.color);
                g.draw(new Arc2D.Double(gcx - r, gcy - r, 2 * r, 2 * r, start, -Math.max(ext, 0.01), Arc2D.OPEN));
            }
            // trazo fino interior: alumnos activos al día
            double r2 = r - trazo / 2 - 13;
            double cap2 = Math.toDegrees(3.0 / r2);
            g.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(PISTA);
            g.draw(new Arc2D.Double(gcx - r2, gcy - r2, 2 * r2, 2 * r2, 180 - cap2, -(180 - 2 * cap2), Arc2D.OPEN));
            double extP = (180 - 2 * cap2) * pctAlDia;
            if (extP > 0.3) {
                g.setColor(Tema.VERDE);
                g.draw(new Arc2D.Double(gcx - r2, gcy - r2, 2 * r2, 2 * r2, 180 - cap2, -extP, Arc2D.OPEN));
            }
            g.setStroke(new BasicStroke(1f));

            // centro: porcentaje (o el del tramo señalado)
            String grande;
            String chico;
            Color cg = Tema.TEXTO;
            if (hover >= 0 && hover < n && total > 0) {
                Segmento s = segmentos.get(hover);
                grande = Math.round(100.0 * s.cantidad / total) + "%";
                chico = s.nombre + " · " + s.cantidad;
                cg = s.color == GRIS_ARENA ? Tema.TEXTO : s.color;
            } else {
                grande = Math.round(pctAlDia * 100) + "%";
                chico = "activos al día";
            }
            Font fg = negrita(34f);
            Font fc = normal(12f);
            texto(g, grande, fg, cg, gcx - ancho(g, fg, grande) / 2.0, gcy - 24);
            FontMetrics mc = g.getFontMetrics(fc);
            String cr = Bento.recortar(mc, chico, (int) (r2 * 1.5));
            texto(g, cr, fc, Tema.TEXTO_SUAVE, gcx - mc.stringWidth(cr) / 2.0, gcy - 6);

            // píldora con el total
            Font fp = negrita(12.5f);
            String tp = "Total: " + totalAlumnos + (totalAlumnos == 1 ? " Alumno" : " Alumnos");
            double pw = ancho(g, fp, tp) + 30;
            g.setColor(Tema.MENTA);
            g.fill(new RoundRectangle2D.Double(gcx - pw / 2, yPil, pw, pilH, pilH, pilH));
            texto(g, tp, fp, Tema.VERDE_OSC, gcx - pw / 2 + 15, yPil + 18.5);

            // leyenda a 2 columnas
            celdas.clear();
            double colW = (w - 36) / 2.0;
            Font fl = normal(12.5f);
            Font fn = negrita(12.5f);
            for (int i = 0; i < n; i++) {
                Segmento s = segmentos.get(i);
                double cx = 18 + (i % 2) * colW;
                double cy = yLey + (i / 2) * 26;
                Rectangle2D.Double celda = new Rectangle2D.Double(cx - 4, cy, colW - 4, 24);
                celdas.add(celda);
                if (i == hover) {
                    g.setColor(Tema.HOVER_ARENA);
                    g.fill(new RoundRectangle2D.Double(celda.x, celda.y, celda.width, celda.height, 12, 12));
                }
                g.setColor(s.color);
                g.fill(new Ellipse2D.Double(cx + 4, cy + 7, 10, 10));
                String num = String.valueOf(s.cantidad);
                int wn = ancho(g, fn, num);
                texto(g, num, fn, Tema.TEXTO, cx + colW - 12 - wn, cy + 16.5);
                FontMetrics ml = g.getFontMetrics(fl);
                texto(g, Bento.recortar(ml, s.nombre, (int) (colW - 12 - wn - 30)), fl, Tema.TEXTO_SUAVE, cx + 22,
                        cy + 16.5);
            }
            if (n == 0) {
                String vacio = "Sin alumnos activos registrados";
                texto(g, vacio, normal(12.5f), Tema.TEXTO_SUAVE, gcx - ancho(g, normal(12.5f), vacio) / 2.0, yLey + 16);
            }
        }
    }

    // ------------------------------------------------------------------ utilidad neta por mes

    /**
     * Barras verticales (esquina superior redondeada de 8 px): utilidad neta en verde esmeralda frente a los ingresos
     * en dorado suave, con guías punteadas, resalte y globo al pasar el cursor, y clic para elegir el mes analizado.
     */
    public static final class UtilidadPorMes extends Base {

        private String[] etiquetas = new String[0];
        private String[] nombres = new String[0];
        private double[] utilidad = new double[0];
        private double[] ingresos = new double[0];
        private int seleccion = -1;
        private int hover = -1;
        private IntConsumer alElegir;
        private double px0;
        private double px1;
        private double py0;
        private double py1;

        public UtilidadPorMes() {
            setPreferredSize(new Dimension(440, 310));
            setMinimumSize(new Dimension(260, 310));
            MouseAdapter m = new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    mover(indiceEn(e.getPoint()));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    mover(-1);
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    if (e.getButton() != MouseEvent.BUTTON1) {
                        return;
                    }
                    int i = indiceEn(e.getPoint());
                    if (i >= 0 && alElegir != null) {
                        alElegir.accept(i);
                    }
                }
            };
            addMouseListener(m);
            addMouseMotionListener(m);
        }

        private void mover(int i) {
            if (i != hover) {
                hover = i;
                setCursor(Cursor.getPredefinedCursor(i >= 0 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                repaint();
            }
        }

        public void setAlElegir(IntConsumer c) {
            this.alElegir = c;
        }

        public void setDatos(String[] etiquetas, String[] nombres, double[] utilidad, double[] ingresos, int seleccion) {
            this.etiquetas = etiquetas;
            this.nombres = nombres;
            this.utilidad = utilidad;
            this.ingresos = ingresos;
            this.seleccion = seleccion;
            this.hover = -1;
            repaint();
        }

        private int indiceEn(Point p) {
            int n = utilidad.length;
            if (n == 0 || px1 <= px0 || p.x < px0 || p.x > px1 || p.y < py0 - 8 || p.y > py1 + 32) {
                return -1;
            }
            return Math.min(n - 1, (int) ((p.x - px0) / ((px1 - px0) / n)));
        }

        @Override
        protected void dibujar(Graphics2D g, int w, int h) {
            titulo(g, 18, 16, "Utilidad neta por mes", "Últimos 6 meses · clic en una barra para analizar ese mes");
            // leyenda
            Font fl = normal(12f);
            String[] nom = {"Utilidad neta", "Ingresos"};
            Color[] col = {Tema.VERDE, DORADO_BARRA};
            double xl = w - 18;
            for (int i = 1; i >= 0; i--) {
                int tw = ancho(g, fl, nom[i]);
                xl -= tw;
                texto(g, nom[i], fl, Tema.TEXTO_SUAVE, xl, 30);
                xl -= 14;
                g.setColor(col[i]);
                g.fill(new RoundRectangle2D.Double(xl, 21, 10, 10, 4, 4));
                xl -= 14;
            }
            int n = utilidad.length;
            if (n == 0) {
                return;
            }
            double min = 0;
            double max = 0;
            for (int i = 0; i < n; i++) {
                min = Math.min(min, Math.min(utilidad[i], ingresos[i]));
                max = Math.max(max, Math.max(utilidad[i], ingresos[i]));
            }
            Escala e = Escala.de(min, max, false);
            Font fa = normal(11f);
            FontMetrics ma = g.getFontMetrics(fa);
            double aw = 0;
            for (double t = e.bot; t <= e.top + 1e-9; t += e.paso) {
                aw = Math.max(aw, ma.stringWidth(corto(t)));
            }
            px0 = 18 + aw + 10;
            px1 = w - 18;
            py0 = 70;
            py1 = h - 36;
            if (py1 - py0 < 40 || px1 - px0 < 60) {
                return;
            }
            BasicStroke punteado = new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f,
                    new float[] {2f, 4f}, 0f);
            for (double t = e.bot; t <= e.top + 1e-9; t += e.paso) {
                double y = e.y(t, py0, py1);
                g.setStroke(punteado);
                g.setColor(GUIA);
                g.draw(new Line2D.Double(px0, y, px1, y));
                String s = corto(t);
                texto(g, s, fa, Tema.TEXTO_SUAVE, px0 - 8 - ma.stringWidth(s), y + 4);
            }
            double y0 = e.y(0, py0, py1);
            g.setStroke(new BasicStroke(1.2f));
            g.setColor(BASE);
            g.draw(new Line2D.Double(px0, y0, px1, y0));

            double slot = (px1 - px0) / n;
            double bw = Math.max(8, Math.min(30, slot * 0.26));
            double sep = 4;
            Font fm = normal(12f);
            Font fmb = negrita(12f);
            for (int i = 0; i < n; i++) {
                double sx = px0 + i * slot;
                double cx = sx + slot / 2;
                if (i == seleccion) {
                    g.setColor(alfa(Tema.MENTA, 120));
                    g.fill(new RoundRectangle2D.Double(sx + 4, py0 - 6, slot - 8, py1 - py0 + 12, 14, 14));
                }
                if (i == hover) {
                    g.setColor(alfa(SOBRE_SLOT, 200));
                    g.fill(new RoundRectangle2D.Double(sx + 4, py0 - 6, slot - 8, py1 - py0 + 12, 14, 14));
                }
                boolean tenue = hover >= 0 && hover != i;
                double xu = cx - (2 * bw + sep) / 2;
                double xi = xu + bw + sep;
                Color cu = utilidad[i] < 0 ? CORAL_BARRA : Tema.VERDE;
                dibujarBarra(g, xu, y0, bw, e.y(utilidad[i], py0, py1), utilidad[i], cu, tenue);
                dibujarBarra(g, xi, y0, bw, e.y(ingresos[i], py0, py1), ingresos[i], alfa(DORADO_BARRA, 215), tenue);

                String et = i < etiquetas.length ? etiquetas[i] : "";
                boolean sel = i == seleccion;
                Font f = sel || i == hover ? fmb : fm;
                int tw = ancho(g, f, et);
                if (sel || i == hover) {
                    g.setColor(sel ? Tema.MENTA : SOBRE_SLOT);
                    g.fill(new RoundRectangle2D.Double(cx - tw / 2.0 - 9, py1 + 9, tw + 18, 22, 22, 22));
                }
                texto(g, et, f, sel ? Tema.VERDE_OSC : (i == hover ? Tema.TEXTO : Tema.TEXTO_SUAVE), cx - tw / 2.0,
                        py1 + 24);
            }
            g.setStroke(new BasicStroke(1f));
            if (hover >= 0 && hover < n) {
                double cx = px0 + hover * slot + slot / 2;
                String nm = hover < nombres.length ? nombres[hover] : "";
                globo(g, w, h, cx + bw + sep / 2 + 14, cx - bw - sep / 2 - 14, py0 + 2, nm,
                        new String[] {"Utilidad neta  " + dinero(utilidad[hover]), "Ingresos  " + dinero(ingresos[hover])},
                        new Color[] {utilidad[hover] < 0 ? CORAL_BARRA : SALVIA, DORADO_BARRA});
            }
        }

        private void dibujarBarra(Graphics2D g, double x, double y0, double bw, double yv, double valor, Color c,
                boolean tenue) {
            Color cc = tenue ? alfa(c, Math.round(c.getAlpha() * 0.45f)) : c;
            if (Math.abs(valor) < 0.005) {
                g.setColor(alfa(BASE, tenue ? 90 : 190));
                g.fill(new RoundRectangle2D.Double(x, y0 - 3, bw, 3, 3, 3));
                return;
            }
            double fin = valor >= 0 ? Math.min(yv, y0 - 3) : Math.max(yv, y0 + 3);
            g.setColor(cc);
            g.fill(barra(x, y0, bw, fin, 8));
        }
    }

    // ------------------------------------------------------------------ matrículas por mes

    /**
     * Barras suaves de matrículas con una curva de tendencia suavizada (Path2D cúbico) y puntos destacados en dorado
     * (esmeralda para el mes analizado o bajo el cursor).
     */
    public static final class MatriculasPorMes extends Base {

        private String[] etiquetas = new String[0];
        private String[] nombres = new String[0];
        private int[] valores = new int[0];
        private int seleccion = -1;
        private int hover = -1;
        private double px0;
        private double px1;
        private double py0;
        private double py1;

        public MatriculasPorMes() {
            setPreferredSize(new Dimension(440, 310));
            setMinimumSize(new Dimension(260, 310));
            MouseAdapter m = new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    mover(indiceEn(e.getPoint()));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    mover(-1);
                }
            };
            addMouseListener(m);
            addMouseMotionListener(m);
        }

        private void mover(int i) {
            if (i != hover) {
                hover = i;
                repaint();
            }
        }

        public void setDatos(String[] etiquetas, String[] nombres, int[] valores, int seleccion) {
            this.etiquetas = etiquetas;
            this.nombres = nombres;
            this.valores = valores;
            this.seleccion = seleccion;
            this.hover = -1;
            repaint();
        }

        private int indiceEn(Point p) {
            int n = valores.length;
            if (n == 0 || px1 <= px0 || p.x < px0 || p.x > px1 || p.y < py0 - 8 || p.y > py1 + 32) {
                return -1;
            }
            return Math.min(n - 1, (int) ((p.x - px0) / ((px1 - px0) / n)));
        }

        @Override
        protected void dibujar(Graphics2D g, int w, int h) {
            titulo(g, 18, 16, "Matrículas registradas por mes", "Últimos 6 meses · evolución de inscripciones");
            int n = valores.length;
            int total = 0;
            int max = 0;
            for (int v : valores) {
                total += v;
                max = Math.max(max, v);
            }
            Font fc = negrita(11.5f);
            String chip = "Total: " + total;
            double cw = ancho(g, fc, chip) + 22;
            g.setColor(Tema.CREMA);
            g.fill(new RoundRectangle2D.Double(w - 18 - cw, 17, cw, 24, 24, 24));
            texto(g, chip, fc, Tema.DORADO_OSC, w - 18 - cw + 11, 33);
            if (n == 0) {
                return;
            }
            Escala e = Escala.de(0, max, true);
            Font fa = normal(11f);
            FontMetrics ma = g.getFontMetrics(fa);
            double aw = 0;
            for (double t = e.bot; t <= e.top + 1e-9; t += e.paso) {
                aw = Math.max(aw, ma.stringWidth(corto(t)));
            }
            px0 = 18 + aw + 10;
            px1 = w - 18;
            py0 = 70;
            py1 = h - 36;
            if (py1 - py0 < 40 || px1 - px0 < 60) {
                return;
            }
            BasicStroke punteado = new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f,
                    new float[] {2f, 4f}, 0f);
            for (double t = e.bot; t <= e.top + 1e-9; t += e.paso) {
                double y = e.y(t, py0, py1);
                g.setStroke(punteado);
                g.setColor(GUIA);
                g.draw(new Line2D.Double(px0, y, px1, y));
                String s = corto(t);
                texto(g, s, fa, Tema.TEXTO_SUAVE, px0 - 8 - ma.stringWidth(s), y + 4);
            }
            double y0 = e.y(0, py0, py1);
            g.setStroke(new BasicStroke(1.2f));
            g.setColor(BASE);
            g.draw(new Line2D.Double(px0, y0, px1, y0));

            double slot = (px1 - px0) / n;
            double bw = Math.max(10, Math.min(38, slot * 0.42));
            double[] cx = new double[n];
            double[] cy = new double[n];
            for (int i = 0; i < n; i++) {
                cx[i] = px0 + i * slot + slot / 2;
                cy[i] = e.y(valores[i], py0, py1);
            }
            // barras suaves
            for (int i = 0; i < n; i++) {
                double t = i == hover ? 0.50 : i == seleccion ? 0.34 : 0.20;
                g.setColor(Bento.mezclar(Tema.FONDO_TARJETA, Tema.VERDE, t));
                double fin = valores[i] <= 0 ? y0 - 3 : Math.min(cy[i], y0 - 3);
                g.fill(barra(cx[i] - bw / 2, y0, bw, fin, 8));
            }
            // área y curva de tendencia
            if (n >= 2) {
                Path2D.Double linea = suave(cx, cy);
                Path2D.Double area = new Path2D.Double(linea);
                area.lineTo(cx[n - 1], y0);
                area.lineTo(cx[0], y0);
                area.closePath();
                g.setPaint(new GradientPaint(0, (float) py0, alfa(Tema.DORADO, 46), 0, (float) y0, alfa(Tema.DORADO, 0)));
                g.fill(area);
                g.setPaint(null);
                g.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(alfa(Tema.DORADO, 34));
                g.draw(linea);
                g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(Tema.DORADO);
                g.draw(linea);
            }
            g.setStroke(new BasicStroke(1f));
            // puntos destacados
            Font fv = negrita(12f);
            Font fm = normal(12f);
            Font fmb = negrita(12f);
            for (int i = 0; i < n; i++) {
                boolean fuerte = i == hover || i == seleccion;
                double r = fuerte ? 6 : 4.5;
                if (fuerte) {
                    g.setColor(alfa(Tema.VERDE, 40));
                    g.fill(new Ellipse2D.Double(cx[i] - r - 5, cy[i] - r - 5, 2 * (r + 5), 2 * (r + 5)));
                }
                g.setColor(Color.WHITE);
                g.fill(new Ellipse2D.Double(cx[i] - r - 2.5, cy[i] - r - 2.5, 2 * (r + 2.5), 2 * (r + 2.5)));
                g.setColor(fuerte ? Tema.VERDE : Tema.DORADO);
                g.fill(new Ellipse2D.Double(cx[i] - r, cy[i] - r, 2 * r, 2 * r));
                if (fuerte) {
                    String s = String.valueOf(valores[i]);
                    texto(g, s, fv, Tema.VERDE_OSC, cx[i] - ancho(g, fv, s) / 2.0, cy[i] - r - 9);
                }
                String et = i < etiquetas.length ? etiquetas[i] : "";
                boolean sel = i == seleccion;
                Font f = sel || i == hover ? fmb : fm;
                int tw = ancho(g, f, et);
                if (sel || i == hover) {
                    g.setColor(sel ? Tema.MENTA : SOBRE_SLOT);
                    g.fill(new RoundRectangle2D.Double(cx[i] - tw / 2.0 - 9, py1 + 9, tw + 18, 22, 22, 22));
                }
                texto(g, et, f, sel ? Tema.VERDE_OSC : (i == hover ? Tema.TEXTO : Tema.TEXTO_SUAVE), cx[i] - tw / 2.0,
                        py1 + 24);
            }
            if (hover >= 0 && hover < n) {
                String nm = hover < nombres.length ? nombres[hover] : "";
                String l = valores[hover] + (valores[hover] == 1 ? " matrícula" : " matrículas");
                globo(g, w, h, cx[hover] + 16, cx[hover] - 16, Math.max(py0 + 2, cy[hover] - 20), nm,
                        new String[] {l}, new Color[] {Tema.DORADO});
            }
        }
    }
}
