package com.cdtm.erp.util;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.util.function.BiConsumer;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;

/** Columna "Acciones": dibuja botones-icono por fila (editar, contrato, bloquear...) y detecta cual se pulsa. */
public class CeldaAcciones implements TableCellRenderer {

    public enum Icono { EDITAR, DOCUMENTO, VER, ELIMINAR, BLOQUEAR, ACTIVAR, ASIGNAR }

    /** Indica que iconos mostrar en cada fila (indice de fila del modelo). */
    public interface Proveedor {
        Icono[] iconos(int filaModelo);
    }

    static final int ANCHO = 30;
    static final int ALTO = 26;
    static final int HUECO = 5;

    private final Proveedor proveedor;
    private final Panel panel = new Panel();

    public CeldaAcciones(Proveedor proveedor) {
        this.proveedor = proveedor;
    }

    @Override
    public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int fila, int col) {
        panel.iconos = proveedor.iconos(t.convertRowIndexToModel(fila));
        panel.tema = Boolean.TRUE.equals(t.getClientProperty("tema"));
        panel.fondo = Boolean.TRUE.equals(t.getClientProperty("tema")) ? Tema.fondoFila(t, fila, sel)
                : sel ? t.getSelectionBackground() : (fila % 2 == 0 ? Color.WHITE : new Color(0xF7FAF6));
        return panel;
    }

    /** Indice del icono bajo el cursor dentro de la celda, o -1. */
    public static int indiceEn(int xCelda, int anchoCelda, int cantidad) {
        int total = cantidad * ANCHO + (cantidad - 1) * HUECO;
        int x0 = (anchoCelda - total) / 2;
        for (int i = 0; i < cantidad; i++) {
            int x = x0 + i * (ANCHO + HUECO);
            if (xCelda >= x && xCelda < x + ANCHO) {
                return i;
            }
        }
        return -1;
    }

    /** Instala el clic: alClic recibe (filaModelo, icono) cuando se pulsa un icono de la columna. */
    public static void instalar(final JTable tabla, final int columnaModelo, final Proveedor p,
            final BiConsumer<Integer, Icono> alClic) {
        tabla.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int f = tabla.rowAtPoint(e.getPoint());
                int c = tabla.columnAtPoint(e.getPoint());
                if (f < 0 || c < 0 || tabla.convertColumnIndexToModel(c) != columnaModelo) {
                    return;
                }
                java.awt.Rectangle r = tabla.getCellRect(f, c, false);
                int m = tabla.convertRowIndexToModel(f);
                Icono[] ic = p.iconos(m);
                int i = indiceEn(e.getX() - r.x, r.width, ic.length);
                if (i >= 0) {
                    tabla.setRowSelectionInterval(f, f);
                    alClic.accept(m, ic[i]);
                }
            }
        });
        tabla.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int f = tabla.rowAtPoint(e.getPoint());
                int c = tabla.columnAtPoint(e.getPoint());
                boolean sobre = false;
                if (f >= 0 && c >= 0 && tabla.convertColumnIndexToModel(c) == columnaModelo) {
                    java.awt.Rectangle r = tabla.getCellRect(f, c, false);
                    Icono[] ic = p.iconos(tabla.convertRowIndexToModel(f));
                    sobre = indiceEn(e.getX() - r.x, r.width, ic.length) >= 0;
                }
                tabla.setCursor(Cursor.getPredefinedCursor(sobre ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
        });
    }

    private static class Panel extends JComponent {

        Icono[] iconos = new Icono[0];
        Color fondo = Color.WHITE;
        /** Tablas con la paleta cálida (ver {@link Tema}) usan acentos esmeralda / dorado / coral. */
        boolean tema;

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setColor(fondo);
            g2.fillRect(0, 0, getWidth(), getHeight());
            int total = iconos.length * ANCHO + Math.max(0, iconos.length - 1) * HUECO;
            int x0 = (getWidth() - total) / 2;
            int y = (getHeight() - ALTO) / 2;
            for (int i = 0; i < iconos.length; i++) {
                dibujar(g2, iconos[i], x0 + i * (ANCHO + HUECO), y);
            }
            g2.dispose();
        }

        private void dibujar(Graphics2D g2, Icono ic, int x, int y) {
            Color c = tema ? colorTema(ic) : color(ic);
            g2.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 28));
            g2.fillRoundRect(x, y, ANCHO, ALTO, 8, 8);
            g2.setColor(c);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(x, y, ANCHO - 1, ALTO - 1, 8, 8);
            g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            double cx = x + ANCHO / 2.0;
            double cy = y + ALTO / 2.0;
            switch (ic) {
                case EDITAR: {
                    Path2D.Double p = new Path2D.Double();
                    p.moveTo(cx - 5, cy + 5);
                    p.lineTo(cx - 5, cy + 2);
                    p.lineTo(cx + 3, cy - 6);
                    p.lineTo(cx + 6, cy - 3);
                    p.lineTo(cx - 2, cy + 5);
                    p.closePath();
                    g2.draw(p);
                    break;
                }
                case DOCUMENTO: {
                    g2.drawRect((int) cx - 5, (int) cy - 7, 10, 14);
                    g2.drawLine((int) cx - 2, (int) cy - 2, (int) cx + 2, (int) cy - 2);
                    g2.drawLine((int) cx - 2, (int) cy + 2, (int) cx + 2, (int) cy + 2);
                    break;
                }
                case VER: {
                    g2.draw(new java.awt.geom.Ellipse2D.Double(cx - 7, cy - 4, 14, 8));
                    g2.fill(new Ellipse2D.Double(cx - 2, cy - 2, 4, 4));
                    break;
                }
                case ELIMINAR: {
                    g2.drawLine((int) cx - 5, (int) cy - 4, (int) cx + 5, (int) cy - 4);
                    g2.drawRect((int) cx - 4, (int) cy - 3, 8, 9);
                    g2.drawLine((int) cx - 2, (int) cy - 6, (int) cx + 2, (int) cy - 6);
                    break;
                }
                case BLOQUEAR: {
                    g2.draw(new Ellipse2D.Double(cx - 6, cy - 6, 12, 12));
                    g2.drawLine((int) cx - 4, (int) cy + 4, (int) cx + 4, (int) cy - 4);
                    break;
                }
                case ACTIVAR: {
                    g2.draw(new Ellipse2D.Double(cx - 6, cy - 6, 12, 12));
                    g2.drawLine((int) cx - 3, (int) cy, (int) cx - 1, (int) cy + 3);
                    g2.drawLine((int) cx - 1, (int) cy + 3, (int) cx + 3, (int) cy - 3);
                    break;
                }
                default: {
                    g2.draw(new Ellipse2D.Double(cx - 3, cy - 6, 6, 6));
                    g2.drawArc((int) cx - 6, (int) cy + 1, 12, 9, 0, 180);
                    break;
                }
            }
        }

        private static Color colorTema(Icono ic) {
            switch (ic) {
                case EDITAR:
                    return Tema.DORADO_OSC;
                case VER:
                case ACTIVAR:
                    return Tema.VERDE;
                case DOCUMENTO:
                    return new Color(0x5E6358);
                case ASIGNAR:
                    return new Color(0x5F7A52);
                default:
                    return Tema.TEXTO_CORAL;
            }
        }

        private static Color color(Icono ic) {
            switch (ic) {
                case EDITAR:
                case VER:
                    return new Color(0x1B5E9B);
                case DOCUMENTO:
                    return new Color(0x4B5A66);
                case ACTIVAR:
                    return new Color(0x14633F);
                case ASIGNAR:
                    return new Color(0x6A3FA0);
                default:
                    return new Color(0xC0262D);
            }
        }
    }
}
