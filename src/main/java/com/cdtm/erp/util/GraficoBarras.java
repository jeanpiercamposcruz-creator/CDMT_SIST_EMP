package com.cdtm.erp.util;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComponent;

/** Grafico de barras simple (valores positivos en verde, negativos en rojo). Click = seleccionar. */
public class GraficoBarras extends JComponent {

    /** Una barra del grafico. */
    public static class Barra {
        public final String etiqueta;
        public final String nombre;
        public final double valor;
        public final String texto;

        public Barra(String etiqueta, String nombre, double valor, String texto) {
            this.etiqueta = etiqueta;
            this.nombre = nombre;
            this.valor = valor;
            this.texto = texto;
        }
    }

    /** Se invoca al seleccionar o deseleccionar una barra (indice -1 = ninguna). */
    public interface Seleccion {
        void alSeleccionar(int indice);
    }

    private List<Barra> barras = new ArrayList<Barra>();
    private int seleccion = -1;
    private Seleccion oyente;

    public GraficoBarras() {
        setPreferredSize(new Dimension(420, 230));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int i = indiceEn(e.getX());
                seleccion = (i == seleccion) ? -1 : i;
                repaint();
                if (oyente != null) {
                    oyente.alSeleccionar(seleccion);
                }
            }
        });
        setToolTipText("");
    }

    public void setOyente(Seleccion s) {
        this.oyente = s;
    }

    public void setBarras(List<Barra> b) {
        this.barras = b;
        this.seleccion = -1;
        repaint();
    }

    public int getSeleccion() {
        return seleccion;
    }

    private int indiceEn(int x) {
        if (barras.isEmpty()) {
            return -1;
        }
        int i = x * barras.size() / Math.max(1, getWidth());
        return (i < 0 || i >= barras.size()) ? -1 : i;
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        int i = indiceEn(e.getX());
        return i < 0 ? null : barras.get(i).nombre + ": " + barras.get(i).texto;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight() - 22;
        if (barras.isEmpty() || w <= 0 || h <= 20) {
            g2.dispose();
            return;
        }
        double max = 0;
        double min = 0;
        for (Barra b : barras) {
            max = Math.max(max, b.valor);
            min = Math.min(min, b.valor);
        }
        double rango = (max - min) == 0 ? 1 : (max - min);
        double cero = 15 + max / rango * (h - 30);
        double ancho = (double) w / barras.size();
        g2.setColor(Estilo.BORDE);
        g2.drawLine(0, (int) cero, w, (int) cero);
        g2.setFont(Estilo.normal(11));
        FontMetrics fm = g2.getFontMetrics();
        for (int i = 0; i < barras.size(); i++) {
            Barra b = barras.get(i);
            double alto = Math.abs(b.valor) / rango * (h - 30);
            double y = b.valor >= 0 ? cero - alto : cero;
            Color base = b.valor < 0 ? Estilo.ROJO : Estilo.VERDE;
            int alfa = (seleccion == i || seleccion < 0) ? 255 : 150;
            g2.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), alfa));
            g2.fillRoundRect((int) (i * ancho + ancho * 0.14), (int) y, (int) (ancho * 0.72), (int) Math.max(alto, 2), 6, 6);
            if (seleccion == i) {
                g2.setColor(Estilo.TEXTO);
                g2.drawRoundRect((int) (i * ancho + ancho * 0.14), (int) y, (int) (ancho * 0.72), (int) Math.max(alto, 2), 6, 6);
            }
            g2.setColor(Estilo.MUTED);
            g2.drawString(b.etiqueta, (int) (i * ancho + ancho / 2 - fm.stringWidth(b.etiqueta) / 2.0), h + 15);
        }
        g2.dispose();
    }
}
