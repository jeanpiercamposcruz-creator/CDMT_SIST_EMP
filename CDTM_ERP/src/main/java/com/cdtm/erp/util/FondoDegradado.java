package com.cdtm.erp.util;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;

/** Fondo verde degradado con halos y ondas, igual al del ERP original. */
public class FondoDegradado extends JPanel {

    private BufferedImage cache;
    private int cw;
    private int ch;

    public FondoDegradado() {
        super(new BorderLayout());
        setOpaque(true);
        setBackground(new Color(0x0B3D2A));
    }

    @Override
    protected void paintComponent(Graphics g) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        if (cache == null || cw != w || ch != h) {
            cache = dibujar(w, h);
            cw = w;
            ch = h;
        }
        g.drawImage(cache, 0, 0, null);
    }

    private static BufferedImage dibujar(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new LinearGradientPaint(0, 0, w, h,
                new float[] {0f, 0.40f, 0.68f, 1f},
                new Color[] {new Color(0x052A1B), new Color(0x0F5A38), new Color(0x1D9159), new Color(0x0A3A26)}));
        g.fillRect(0, 0, w, h);
        float radio = Math.max(w, h) * 0.45f;
        g.setPaint(new RadialGradientPaint(new Point2D.Float(w * 0.12f, h * 0.05f), radio,
                new float[] {0f, 1f}, new Color[] {new Color(0x4B, 0xE0, 0x8F, 90), new Color(0x4B, 0xE0, 0x8F, 0)}));
        g.fillRect(0, 0, w, h);
        g.setPaint(new RadialGradientPaint(new Point2D.Float(w * 0.62f, h * 0.75f), radio,
                new float[] {0f, 1f}, new Color[] {new Color(0x4B, 0xE0, 0x8F, 70), new Color(0x4B, 0xE0, 0x8F, 0)}));
        g.fillRect(0, 0, w, h);
        onda(g, w, h, 0.34f, 0.0, 1.6, new Color(0x5A, 0xF0, 0xA0, 0x22));
        onda(g, w, h, 0.24f, 1.7, 2.4, new Color(0x5A, 0xF0, 0xA0, 0x1A));
        g.dispose();
        return img;
    }

    private static void onda(Graphics2D g, int w, int h, float banda, double fase, double ciclos, Color c) {
        double alto = h * banda;
        double base = h - alto * 0.55;
        double amp = alto * 0.38;
        Path2D.Double p = new Path2D.Double();
        p.moveTo(0, h);
        for (int x = 0; x <= w; x += 6) {
            double y = base + amp * Math.sin(fase + ciclos * 2 * Math.PI * x / Math.max(w, 1));
            p.lineTo(x, y);
        }
        p.lineTo(w, h);
        p.closePath();
        g.setColor(c);
        g.fill(p);
    }
}
