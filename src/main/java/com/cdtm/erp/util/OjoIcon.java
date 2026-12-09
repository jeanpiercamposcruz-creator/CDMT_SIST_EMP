package com.cdtm.erp.util;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import javax.swing.Icon;

/**
 * Ícono vectorial de ojo para mostrar/ocultar la contraseña.
 * Usa trazados SVG (atributo {@code d}, lienzo de 24x24) dibujados con Java2D, sin librerías externas.
 */
public final class OjoIcon implements Icon {

    private static final int TAMANO = 24;

    private static final Path2D CONTORNO = trazado(
            "M 2 12 C 5 6.5 8.5 5 12 5 C 15.5 5 19 6.5 22 12 "
            + "C 19 17.5 15.5 19 12 19 C 8.5 19 5 17.5 2 12 Z");
    private static final Path2D PUPILA = trazado(
            "M 15 12 C 15 13.66 13.66 15 12 15 C 10.34 15 9 13.66 9 12 "
            + "C 9 10.34 10.34 9 12 9 C 13.66 9 15 10.34 15 12 Z");
    private static final Path2D TACHADO = trazado("M 4 4 L 20 20");

    private final boolean visible;
    private final Color color;

    public OjoIcon(boolean visible) {
        this(visible, new Color(98, 112, 95));
    }

    public OjoIcon(boolean visible, Color color) {
        this.visible = visible;
        this.color = color;
    }

    /** Convierte un trazado SVG con comandos absolutos M, L, C y Z (separados por espacios). */
    private static Path2D trazado(String d) {
        Path2D ruta = new Path2D.Double();
        String[] t = d.trim().split("\\s+");
        int i = 0;
        while (i < t.length) {
            String comando = t[i++];
            if (comando.equals("M")) {
                ruta.moveTo(num(t[i++]), num(t[i++]));
            } else if (comando.equals("L")) {
                ruta.lineTo(num(t[i++]), num(t[i++]));
            } else if (comando.equals("C")) {
                ruta.curveTo(num(t[i++]), num(t[i++]), num(t[i++]), num(t[i++]), num(t[i++]), num(t[i++]));
            } else if (comando.equals("Z")) {
                ruta.closePath();
            } else {
                throw new IllegalArgumentException("Comando SVG no admitido: " + comando);
            }
        }
        return ruta;
    }

    private static double num(String valor) {
        return Double.parseDouble(valor);
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.translate(x, y);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(CONTORNO);
            g2.draw(PUPILA);
            if (!visible) {
                g2.draw(TACHADO);
            }
        } finally {
            g2.dispose();
        }
    }

    @Override
    public int getIconWidth() {
        return TAMANO;
    }

    @Override
    public int getIconHeight() {
        return TAMANO;
    }
}
