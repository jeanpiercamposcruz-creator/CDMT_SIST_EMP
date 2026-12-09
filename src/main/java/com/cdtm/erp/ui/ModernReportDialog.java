package com.cdtm.erp.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Vista previa Bento de reportes: banda verde, tarjetas KPI, tabla moderna y barra de acciones. */
public final class ModernReportDialog {

    public static final Color VERDE = new Color(0x1B5E3A);
    public static final Color CREMA = new Color(0xFAF9F5);
    private static final Color BORDE = new Color(0xE5E2D8);

    private ModernReportDialog() {
    }

    /**
     * @param kpis    pares {etiqueta, valor}; puede ser vacío
     * @param columnas encabezados de la tabla
     * @param filas   datos; una celda que empiece por "• " se pinta como badge de estado
     */
    public static void show(Window owner, String titulo, String subtitulo, String codigo,
            String[][] kpis, String[] columnas, Object[][] filas) {
        JDialog d = new JDialog(owner, titulo, JDialog.DEFAULT_MODALITY_TYPE);
        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setBackground(Color.WHITE);

        // Encabezado
        JPanel head = new JPanel(new BorderLayout());
        head.setBackground(VERDE);
        head.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        JPanel txt = new JPanel(new GridLayout(0, 1));
        txt.setOpaque(false);
        txt.add(label(titulo, Font.BOLD, 20, Color.WHITE));
        txt.add(label(subtitulo, Font.PLAIN, 13, new Color(0xD1E7DA)));
        head.add(txt, BorderLayout.CENTER);
        if (codigo != null && !codigo.isEmpty()) {
            JLabel badge = label(codigo, Font.BOLD, 12, VERDE);
            badge.setOpaque(true);
            badge.setBackground(new Color(0xDCFCE7));
            badge.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
            JPanel bw = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
            bw.setOpaque(false);
            bw.add(badge);
            head.add(bw, BorderLayout.EAST);
        }
        raiz.add(head, BorderLayout.NORTH);

        JPanel centro = new JPanel(new BorderLayout(0, 12));
        centro.setOpaque(false);
        centro.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));

        // KPIs
        if (kpis != null && kpis.length > 0) {
            JPanel fila = new JPanel(new GridLayout(1, kpis.length, 10, 0));
            fila.setOpaque(false);
            for (String[] k : kpis) {
                JPanel c = new JPanel(new GridLayout(0, 1, 0, 2));
                c.setBackground(CREMA);
                c.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDE),
                        BorderFactory.createEmptyBorder(10, 14, 10, 14)));
                c.add(label(k[0], Font.PLAIN, 12, new Color(0x6B7280)));
                c.add(label(k[1], Font.BOLD, 20, VERDE));
                fila.add(c);
            }
            centro.add(fila, BorderLayout.NORTH);
        }

        // Tabla
        DefaultTableModel m = new DefaultTableModel(filas, columnas) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable t = new JTable(m);
        t.setRowHeight(30);
        t.setShowVerticalLines(false);
        t.setGridColor(BORDE);
        t.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        t.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(tb, v, sel, foc, r, c);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                setBackground(r % 2 == 0 ? Color.WHITE : CREMA);
                setForeground(new Color(0x374151));
                setFont(getFont().deriveFont(Font.PLAIN));
                String s = String.valueOf(v);
                if (s.startsWith("• ")) {
                    boolean ok = s.contains("Activo") && !s.contains("Inactivo");
                    setForeground(ok ? new Color(0x166534) : new Color(0x991B1B));
                    setFont(getFont().deriveFont(Font.BOLD));
                }
                return this;
            }
        });
        t.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(tb, v, sel, foc, r, c);
                setBackground(VERDE);
                setForeground(Color.WHITE);
                setFont(new Font("Segoe UI", Font.BOLD, 12));
                setHorizontalAlignment(SwingConstants.LEFT);
                setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
                return this;
            }
        });
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(BorderFactory.createLineBorder(BORDE));
        sp.getViewport().setBackground(Color.WHITE);
        centro.add(sp, BorderLayout.CENTER);
        raiz.add(centro, BorderLayout.CENTER);

        // Acciones
        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        sur.setOpaque(false);
        JButton imp = boton("Imprimir", VERDE, Color.WHITE);
        JButton cer = boton("Cerrar", Color.WHITE, new Color(0x374151));
        imp.addActionListener(e -> {
            try {
                t.print(JTable.PrintMode.FIT_WIDTH, new java.text.MessageFormat(titulo), null);
            } catch (java.awt.print.PrinterException ex) {
                ModernDialog.message(d, "No se pudo imprimir: " + ex.getMessage(), titulo,
                        javax.swing.JOptionPane.WARNING_MESSAGE);
            }
        });
        cer.addActionListener(e -> d.dispose());
        sur.add(imp);
        sur.add(cer);
        raiz.add(sur, BorderLayout.SOUTH);

        d.setContentPane(raiz);
        d.setSize(820, 560);
        d.setLocationRelativeTo(owner);
        d.setVisible(true);
    }

    /** Imprime un componente (la vista previa) escalado al ancho de página. */
    public static void print(Component c) throws java.awt.print.PrinterException {
        java.awt.print.PrinterJob job = java.awt.print.PrinterJob.getPrinterJob();
        job.setPrintable((g, pf, page) -> {
            if (page > 0) {
                return java.awt.print.Printable.NO_SUCH_PAGE;
            }
            double k = Math.min(1, pf.getImageableWidth() / c.getWidth());
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g;
            g2.translate(pf.getImageableX(), pf.getImageableY());
            g2.scale(k, k);
            c.printAll(g2);
            return java.awt.print.Printable.PAGE_EXISTS;
        });
        if (job.printDialog()) {
            job.print();
        }
    }

    private static JLabel label(String s, int estilo, int tam, Color c) {
        JLabel l = new JLabel(s);
        l.setFont(new Font("Segoe UI", estilo, tam));
        l.setForeground(c);
        return l;
    }

    private static JButton boton(String s, Color fondo, Color texto) {
        JButton b = new JButton(s) {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.setColor(VERDE);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setFocusPainted(false);
        b.setBackground(fondo);
        b.setForeground(texto);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        return b;
    }
}
