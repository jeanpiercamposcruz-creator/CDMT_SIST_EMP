package com.cdtm.erp.util;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.AbstractButton;
import javax.swing.ButtonModel;
import javax.swing.JComponent;
import javax.swing.plaf.basic.BasicButtonUI;

/**
 * Pinta cualquier JButton con esquinas redondeadas: relleno con su color de fondo (opaque = true)
 * o solo contorno con su color de texto (opaque = false). Los botones "tile..." son las tarjetas del menu; con la
 * propiedad {@code cdtm.pildora} el botón es una píldora (extremos totalmente redondeados).
 */
public class BotonUI extends BasicButtonUI {

    static Color mezclar(Color a, Color b, double t) {
        int r = (int) Math.round(a.getRed() + (b.getRed() - a.getRed()) * t);
        int g = (int) Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t);
        int bl = (int) Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t);
        return new Color(r, g, bl);
    }

    @Override
    public void update(Graphics g, JComponent c) {
        AbstractButton b = (AbstractButton) c;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        boolean relleno = !Boolean.FALSE.equals(b.getClientProperty("cdtm.relleno"));
        boolean tile = b.getName() != null && b.getName().startsWith("tile");
        ButtonModel m = b.getModel();
        int w = c.getWidth();
        int h = c.getHeight();
        boolean pildora = Boolean.TRUE.equals(b.getClientProperty("cdtm.pildora"));
        int arc = pildora ? h : tile ? 12 : 10;
        if (!b.isEnabled()) {
            g2.setComposite(AlphaComposite.SrcOver.derive(0.45f));
        }
        if (relleno) {
            Color base = b.getBackground();
            Color f = base;
            if (m.isPressed()) {
                f = mezclar(base, Color.BLACK, 0.18);
            } else if (m.isRollover()) {
                f = tile ? mezclar(base, Color.WHITE, 0.10) : mezclar(base, Color.BLACK, 0.10);
            }
            g2.setColor(f);
            g2.fillRoundRect(0, 0, w, h, arc, arc);
            if (tile) {
                g2.setColor(new Color(255, 255, 255, 38));
                g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
            }
        } else {
            Color fg = b.getForeground();
            if (m.isRollover() || m.isPressed()) {
                g2.setColor(new Color(fg.getRed(), fg.getGreen(), fg.getBlue(), 30));
                g2.fillRoundRect(0, 0, w, h, arc, arc);
            }
            boolean plano = b.getName() != null && b.getName().startsWith("btnOjo");
            if (plano) {
                g2.dispose();
                paint(g, c);
                return;
            }
            g2.setColor(fg);
            g2.setStroke(new BasicStroke(1.4f));
            g2.drawRoundRect(1, 1, w - 3, h - 3, arc, arc);
        }
        g2.dispose();
        paint(g, c);
    }
}
