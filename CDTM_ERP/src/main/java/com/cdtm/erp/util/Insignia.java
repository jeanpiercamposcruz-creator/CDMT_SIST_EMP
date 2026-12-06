package com.cdtm.erp.util;

import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;

/** Renderer de tabla que dibuja el estado como una insignia de color (Activa, Vigente, Presente, Pendiente...). */
public class Insignia implements TableCellRenderer {

    private final Pastilla pastilla = new Pastilla();

    @Override
    public Component getTableCellRendererComponent(JTable t, Object valor, boolean sel, boolean foco, int fila, int col) {
        pastilla.texto = valor == null ? "" : String.valueOf(valor);
        pastilla.fondo = sel ? t.getSelectionBackground() : (fila % 2 == 0 ? Color.WHITE : new Color(0xF7FAF6));
        return pastilla;
    }

    /** Colores (fondo, texto) según el texto del estado. */
    static Color[] colores(String t) {
        switch (t) {
            case "Activa":
            case "Activo":
            case "Vigente":
            case "Al d\u00eda":
            case "Presente":
            case "Pagada":
            case "Registrada":
                return new Color[]{new Color(0xDFF3E6), new Color(0x14633F)};
            case "Vencido":
            case "Vencida":
            case "Moroso":
            case "Rescindido":
            case "Falta":
            case "Anulada":
                return new Color[]{new Color(0xFDE8E8), new Color(0xC0262D)};
            case "Por vencer":
            case "Pendiente":
            case "Tardanza":
                return new Color[]{new Color(0xFFF1CC), new Color(0x8A5A00)};
            case "Por iniciar":
            case "Permiso":
            case "Licencia":
                return new Color[]{new Color(0xE3EEF8), new Color(0x1B5E9B)};
            default:
                return new Color[]{new Color(0xE7E9EB), new Color(0x5A6670)};
        }
    }

    private static class Pastilla extends JComponent {

        String texto = "";
        Color fondo = Color.WHITE;

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(fondo);
            g2.fillRect(0, 0, getWidth(), getHeight());
            if (!texto.isEmpty()) {
                g2.setFont(Estilo.negrita(12));
                int tw = g2.getFontMetrics().stringWidth(texto);
                int w = tw + 30;
                int h = Math.min(getHeight() - 6, 22);
                int x = (getWidth() - w) / 2;
                int y = (getHeight() - h) / 2;
                Color[] c = colores(texto);
                g2.setColor(c[0]);
                g2.fillRoundRect(x, y, w, h, h, h);
                g2.setColor(c[1]);
                g2.fillOval(x + 9, y + h / 2 - 3, 6, 6);
                g2.drawString(texto, x + 20, y + (h + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2);
            }
            g2.dispose();
        }
    }
}