package com.cdtm.erp.view;

import com.cdtm.erp.model.Sede;
import com.cdtm.erp.model.Venta;
import com.cdtm.erp.model.VentaDetalle;
import com.cdtm.erp.service.DatosCompartidos;
import com.cdtm.erp.util.Estilo;
import com.cdtm.erp.util.Formato;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.File;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Vista previa, impresión (ticket/A4/PDF) y exportación PNG del comprobante de pago POS.
 */
public class ComprobantePagoDialog extends JDialog {

    private static final DateTimeFormatter FMT_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final Venta venta;
    private final BufferedImage imagenComprobante;

    public ComprobantePagoDialog(Window padre, Venta venta) {
        super(padre, "Comprobante de Pago \u2014 " + venta.getComprobanteCompleto(), ModalityType.APPLICATION_MODAL);
        this.venta = venta;
        this.imagenComprobante = renderizar(venta);
        construir();
        setSize(520, Math.min(760, Math.max(540, imagenComprobante.getHeight() + 120)));
        setLocationRelativeTo(padre);
    }

    private void construir() {
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(Estilo.FONDO);

        JLabel lblImagen = new JLabel(new ImageIcon(imagenComprobante), SwingConstants.CENTER);
        lblImagen.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        JScrollPane sp = new JScrollPane(lblImagen);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Estilo.FONDO);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        add(sp, BorderLayout.CENTER);

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        sur.setBackground(Color.WHITE);
        sur.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Estilo.BORDE));

        JButton btnImprimir = crearBotonRelleno("Imprimir / Guardar PDF", Estilo.VERDE);
        JButton btnPng = crearBotonContorno("Guardar PNG", Estilo.AZUL);
        JButton btnCerrar = crearBotonContorno("Cerrar", Estilo.TEXTO);

        btnImprimir.addActionListener(e -> imprimir());
        btnPng.addActionListener(e -> guardarPng());
        btnCerrar.addActionListener(e -> dispose());

        sur.add(btnImprimir);
        sur.add(btnPng);
        sur.add(btnCerrar);
        add(sur, BorderLayout.SOUTH);

        Estilo.aplicar(getContentPane());
    }

    private void imprimir() {
        PrinterJob pj = PrinterJob.getPrinterJob();
        pj.setJobName("Comprobante_" + venta.getComprobanteCompleto());
        pj.setPrintable(new Printable() {
            @Override
            public int print(Graphics g, PageFormat pf, int pageIndex) throws PrinterException {
                if (pageIndex > 0) {
                    return NO_SUCH_PAGE;
                }
                Graphics2D g2 = (Graphics2D) g;
                g2.translate(pf.getImageableX(), pf.getImageableY());
                double escX = pf.getImageableWidth() / imagenComprobante.getWidth();
                double escY = pf.getImageableHeight() / imagenComprobante.getHeight();
                double escala = Math.min(1.0, Math.min(escX, escY));
                double x = Math.max(0, (pf.getImageableWidth() - imagenComprobante.getWidth() * escala) / 2.0);
                g2.translate(x, 8);
                g2.scale(escala, escala);
                g2.drawImage(imagenComprobante, 0, 0, null);
                return PAGE_EXISTS;
            }
        });
        if (pj.printDialog()) {
            try {
                pj.print();
            } catch (PrinterException ex) {
                JOptionPane.showMessageDialog(this, "No se pudo imprimir el comprobante: " + ex.getMessage(),
                        "Impresi\u00f3n", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void guardarPng() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Guardar comprobante como imagen PNG");
        fc.setFileFilter(new FileNameExtensionFilter("Imagen PNG (*.png)", "png"));
        fc.setSelectedFile(new File("comprobante_" + venta.getComprobanteCompleto() + ".png"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = fc.getSelectedFile();
            if (!f.getName().toLowerCase().endsWith(".png")) {
                f = new File(f.getParentFile(), f.getName() + ".png");
            }
            try {
                ImageIO.write(imagenComprobante, "png", f);
                JOptionPane.showMessageDialog(this, "Comprobante guardado:\n" + f.getAbsolutePath(),
                        "Comprobante de Pago", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "No se pudo guardar el archivo: " + ex.getMessage(),
                        "Comprobante de Pago", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /** Renderiza el comprobante completo en alta nitidez para pantalla, impresión y exportación. */
    public static BufferedImage renderizar(Venta v) {
        int w = 440;
        int nItems = v.getDetalles() == null ? 0 : v.getDetalles().size();
        int h = 435 + Math.max(1, nItems) * 24 + (v.getDescuento() > 0.005 ? 22 : 0);

        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Hoja blanca con borde
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, w - 1, h - 1, 14, 14);
        g2.setColor(Estilo.VERDE);
        g2.fillRoundRect(0, 0, w, 10, 14, 14);
        g2.fillRect(0, 5, w, 5);

        int y = 26;
        ImageIcon logo = Estilo.logo(42);
        if (logo != null) {
            logo.paintIcon(null, g2, (w - logo.getIconWidth()) / 2, y);
            y += 54;
        }

        // Razón social y datos de sede
        y = centrar(g2, "CONSORCIO DEPORTIVO MADRID TRUJILLO", Estilo.negrita(14), Estilo.VERDE_OSC, w, y);
        Sede sede = DatosCompartidos.buscarSede(v.getSedeId());
        String dirSede = sede != null && !sede.getDireccion().isEmpty() ? sede.getDireccion() : "Trujillo, La Libertad - Per\u00fa";
        y = centrar(g2, "RUC: 20600000001  \u00b7  Sede: " + DatosCompartidos.nombreSede(v.getSedeId()),
                Estilo.normal(11.5f), Estilo.MUTED, w, y + 4);
        y = centrar(g2, dirSede, Estilo.normal(11), Estilo.MUTED, w, y + 3);

        // Recuadro del número de comprobante
        y += 12;
        g2.setColor(v.isAnulada() ? Estilo.ROJO_CLARO : Estilo.VERDE_CLARO);
        g2.fillRoundRect(46, y, w - 92, 46, 10, 10);
        g2.setColor(v.isAnulada() ? Estilo.ROJO : Estilo.VERDE);
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(46, y, w - 92, 46, 10, 10);
        centrar(g2, "BOLETA / COMPROBANTE DE PAGO", Estilo.negrita(11),
                v.isAnulada() ? Estilo.ROJO : Estilo.VERDE_OSC, w, y + 17);
        centrar(g2, "N\u00b0 " + v.getComprobanteCompleto() + (v.isAnulada() ? "  [ANULADA]" : ""),
                Estilo.negrita(15), v.isAnulada() ? Estilo.ROJO : Estilo.VERDE_OSC, w, y + 37);
        y += 64;

        // Metadatos de la transacción
        int izq = 26;
        int der = w - 26;
        lineaPunteada(g2, izq, der, y);
        y += 18;
        String fechaTxt = v.getFechaHora() == null ? "\u2014" : v.getFechaHora().format(FMT_FECHA_HORA);
        y = parDato(g2, "Fecha y hora:", fechaTxt, izq, der, y);
        y = parDato(g2, "Cajero:", v.getCajero().isEmpty() ? "Admin" : v.getCajero(), izq, der, y);
        String cliente = v.getClienteNombre() + (v.getClienteDoc().isEmpty() ? "" : " (" + v.getClienteDoc() + ")");
        y = parDato(g2, "Cliente:", cortar(cliente, 34), izq, der, y);
        y = parDato(g2, "Medio de pago:", v.getMedioPago(), izq, der, y);

        y += 4;
        lineaPunteada(g2, izq, der, y);
        y += 18;

        // Encabezado de detalle
        g2.setFont(Estilo.negrita(11.5f));
        g2.setColor(Estilo.VERDE_OSC);
        g2.drawString("CANT", izq, y);
        g2.drawString("DESCRIPCI\u00d3N", izq + 44, y);
        derecha(g2, "P.UNIT", der - 78, y);
        derecha(g2, "IMPORTE", der, y);
        y += 8;
        g2.setColor(Estilo.BORDE);
        g2.setStroke(new BasicStroke(1f));
        g2.drawLine(izq, y, der, y);
        y += 18;

        // Líneas de productos
        g2.setFont(Estilo.normal(12));
        g2.setColor(Estilo.TEXTO);
        if (v.getDetalles() != null) {
            for (VentaDetalle d : v.getDetalles()) {
                g2.drawString(String.valueOf(d.getCantidad()), izq + 8, y);
                g2.drawString(cortar(d.getProductoNombre(), 26), izq + 44, y);
                derecha(g2, Formato.dinero(d.getPrecioUnitario()), der - 78, y);
                derecha(g2, Formato.dinero(d.getSubtotal()), der, y);
                y += 22;
            }
        }

        lineaPunteada(g2, izq, der, y);
        y += 20;

        // Totales
        y = parDato(g2, "Subtotal:", Formato.dinero(v.getSubtotal()), izq, der, y);
        if (v.getDescuento() > 0.005) {
            y = parDatoColor(g2, "Descuento:", "- " + Formato.dinero(v.getDescuento()), Estilo.ROJO, izq, der, y);
        }

        g2.setColor(Estilo.VERDE_CLARO);
        g2.fillRoundRect(izq - 4, y - 14, der - izq + 8, 30, 8, 8);
        g2.setFont(Estilo.negrita(15));
        g2.setColor(Estilo.VERDE_OSC);
        g2.drawString("TOTAL A PAGAR:", izq + 4, y + 6);
        derecha(g2, Formato.dinero(v.getTotal()), der - 4, y + 6);
        y += 32;

        y = parDato(g2, "Monto recibido:", Formato.dinero(v.getMontoRecibido()), izq, der, y);
        y = parDato(g2, "Vuelto:", Formato.dinero(v.getVuelto()), izq, der, y);

        y += 8;
        lineaPunteada(g2, izq, der, y);
        y += 20;
        y = centrar(g2, "\u00a1Gracias por su compra!", Estilo.negrita(12.5f), Estilo.VERDE_OSC, w, y);
        centrar(g2, "Conserve este comprobante \u00b7 Generado por CDTM_ERP", Estilo.normal(10.5f), Estilo.MUTED, w, y + 5);

        // Sello diagonal si la venta está anulada
        if (v.isAnulada()) {
            Graphics2D gs = (Graphics2D) g2.create();
            gs.rotate(Math.toRadians(-25), w / 2.0, h / 2.0);
            gs.setColor(new Color(192, 38, 45, 55));
            gs.setFont(Estilo.negrita(48));
            FontMetrics fm = gs.getFontMetrics();
            String sello = "ANULADO";
            gs.drawString(sello, (w - fm.stringWidth(sello)) / 2, h / 2);
            gs.dispose();
        }

        g2.setColor(Estilo.BORDE_CAMPO);
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(0, 0, w - 1, h - 1, 14, 14);
        g2.dispose();
        return img;
    }

    private static int centrar(Graphics2D g2, String txt, Font f, Color c, int w, int y) {
        g2.setFont(f);
        g2.setColor(c);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(txt, (w - fm.stringWidth(txt)) / 2, y);
        return y + fm.getHeight() - 2;
    }

    private static int parDato(Graphics2D g2, String et, String val, int izq, int der, int y) {
        return parDatoColor(g2, et, val, Estilo.TEXTO, izq, der, y);
    }

    private static int parDatoColor(Graphics2D g2, String et, String val, Color colVal, int izq, int der, int y) {
        g2.setFont(Estilo.normal(12));
        g2.setColor(Estilo.MUTED);
        g2.drawString(et, izq, y);
        g2.setFont(Estilo.negrita(12));
        g2.setColor(colVal);
        derecha(g2, val, der, y);
        return y + 19;
    }

    private static void derecha(Graphics2D g2, String txt, int xDer, int y) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(txt, xDer - fm.stringWidth(txt), y);
    }

    private static void lineaPunteada(Graphics2D g2, int x1, int x2, int y) {
        Graphics2D gd = (Graphics2D) g2.create();
        gd.setColor(Estilo.BORDE_CAMPO);
        gd.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                10f, new float[]{4f, 4f}, 0f));
        gd.drawLine(x1, y, x2, y);
        gd.dispose();
    }

    private static String cortar(String s, int max) {
        if (s == null) {
            return "";
        }
        return s.length() <= max ? s : s.substring(0, max - 1) + "\u2026";
    }

    private static JButton crearBotonRelleno(String texto, Color fondo) {
        JButton b = new JButton(texto);
        b.setOpaque(true);
        b.setBackground(fondo);
        b.setForeground(Color.WHITE);
        return b;
    }

    private static JButton crearBotonContorno(String texto, Color color) {
        JButton b = new JButton(texto);
        b.setOpaque(false);
        b.setBackground(Color.WHITE);
        b.setForeground(color);
        return b;
    }
}