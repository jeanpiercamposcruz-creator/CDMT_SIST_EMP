package com.cdtm.erp.view;

import com.cdtm.erp.model.CentroCosto;
import com.cdtm.erp.model.ContratoAlquiler;
import com.cdtm.erp.model.Sede;
import com.cdtm.erp.service.DatosCompartidos;
import com.cdtm.erp.util.Estilo;
import com.cdtm.erp.util.Formato;
import com.cdtm.erp.util.GeneradorPdfContrato;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JEditorPane;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Vista previa formal del Contrato de Alquiler con exportación directa a PDF e impresión.
 */
public class ContratoAlquilerDialog extends JDialog {

    private static final DateTimeFormatter FMT_LARGO =
            DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", new Locale("es", "PE"));

    private final ContratoAlquiler contrato;
    private final Sede sede;
    private final CentroCosto centroCosto;
    private final JEditorPane visor = new JEditorPane("text/html", "");

    public ContratoAlquilerDialog(Window padre, ContratoAlquiler contrato) {
        super(padre, "Contrato de Alquiler \u2014 " + GeneradorPdfContrato.codigoDocumento(contrato),
                ModalityType.APPLICATION_MODAL);
        this.contrato = contrato;
        this.sede = DatosCompartidos.buscarSede(contrato.getSedeId());
        this.centroCosto = (sede == null || sede.getCentroCostoId().isEmpty())
                ? null : DatosCompartidos.buscarCentro(sede.getCentroCostoId());
        construir();
        setSize(820, 760);
        setLocationRelativeTo(padre);
    }

    /** Atajo estático para abrir el visor/PDF desde cualquier pantalla. */
    public static void mostrar(Window padre, ContratoAlquiler contrato) {
        if (contrato == null) {
            JOptionPane.showMessageDialog(padre, "No hay un contrato seleccionado o vigente para mostrar.",
                    "Contrato de Alquiler", JOptionPane.WARNING_MESSAGE);
            return;
        }
        new ContratoAlquilerDialog(padre, contrato).setVisible(true);
    }

    private void construir() {
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(Estilo.FONDO);

        visor.setEditable(false);
        visor.setBackground(Color.WHITE);
        visor.setText(construirHtml());
        visor.setCaretPosition(0);

        JScrollPane sp = new JScrollPane(visor);
        sp.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        sp.getViewport().setBackground(Estilo.FONDO);
        sp.getVerticalScrollBar().setUnitIncrement(18);
        add(sp, BorderLayout.CENTER);

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        sur.setBackground(Color.WHITE);
        sur.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Estilo.BORDE));

        JButton btnPdf = crearBotonRelleno("Exportar y abrir PDF", Estilo.VERDE);
        JButton btnImprimir = crearBotonContorno("Imprimir", Estilo.AZUL);
        JButton btnCerrar = crearBotonContorno("Cerrar", Estilo.TEXTO);

        btnPdf.addActionListener(e -> exportarPdf());
        btnImprimir.addActionListener(e -> imprimir());
        btnCerrar.addActionListener(e -> dispose());

        sur.add(btnPdf);
        sur.add(btnImprimir);
        sur.add(btnCerrar);
        add(sur, BorderLayout.SOUTH);

        Estilo.aplicar(getContentPane());
    }

    private void exportarPdf() {
        String codigo = GeneradorPdfContrato.codigoDocumento(contrato);
        String nomSede = sede == null ? contrato.getSedeId()
                : sede.getNombre().replaceAll("[^a-zA-Z0-9_-]", "_");

        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Guardar Contrato de Alquiler en PDF");
        fc.setFileFilter(new FileNameExtensionFilter("Documento PDF (*.pdf)", "pdf"));
        fc.setSelectedFile(new File(codigo + "_" + nomSede + ".pdf"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File destino = fc.getSelectedFile();
        if (!destino.getName().toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            destino = new File(destino.getParentFile(), destino.getName() + ".pdf");
        }
        if (destino.exists() && JOptionPane.showConfirmDialog(this,
                "El archivo ya existe. \u00bfDeseas reemplazarlo?", "Confirmar",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            GeneradorPdfContrato.generar(contrato, destino);
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                Desktop.getDesktop().open(destino);
            } else {
                JOptionPane.showMessageDialog(this, "PDF generado correctamente:\n" + destino.getAbsolutePath(),
                        "Contrato PDF", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo generar o abrir el PDF:\n" + ex.getMessage(),
                    "Error al exportar PDF", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void imprimir() {
        try {
            visor.print();
        } catch (PrinterException ex) {
            JOptionPane.showMessageDialog(this, "No se pudo imprimir el contrato:\n" + ex.getMessage(),
                    "Impresi\u00f3n", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String construirHtml() {
        String codigo = GeneradorPdfContrato.codigoDocumento(contrato);
        String estado = contrato.estado(LocalDate.now());
        String nomSede = sede == null ? contrato.getSedeId() : sede.getNombre();
        String dirSede = (sede == null || sede.getDireccion().trim().isEmpty())
                ? "Trujillo, La Libertad" : sede.getDireccion();
        String arrendador = contrato.getArrendador().trim().isEmpty()
                ? "Propietario / Arrendador registrado" : contrato.getArrendador().trim();
        String ccTxt = centroCosto == null ? "\u2014" : (centroCosto.getId() + " - " + centroCosto.getNombre());
        long meses = GeneradorPdfContrato.mesesDuracion(contrato);
        LocalDate fechaFirma = contrato.getFechaInicio() == null ? LocalDate.now() : contrato.getFechaInicio();
        List<String[]> clausulas = GeneradorPdfContrato.construirClausulas(contrato, sede, centroCosto);

        StringBuilder sb = new StringBuilder();
        sb.append("<html><body style='font-family:Segoe UI, Arial, sans-serif; color:#17231C; "
                + "background:#FFFFFF; margin:24px 30px; font-size:11px;'>");

        // Encabezado
        sb.append("<table width='100%' cellpadding='12' cellspacing='0' style='background:#14633F; color:#FFFFFF;'>")
          .append("<tr><td>")
          .append("<div style='font-size:15px; font-weight:bold;'>CONSORCIO DEPORTIVO MADRID TRUJILLO</div>")
          .append("<div style='font-size:11px; color:#DCECE3;'>CONTRATO PRIVADO DE ARRENDAMIENTO DE SEDE DEPORTIVA</div>")
          .append("</td><td align='right' style='background:#0B3D2A; width:175px;'>")
          .append("<div style='font-size:9px; color:#BFE0CC;'>DOCUMENTO N\u00b0</div>")
          .append("<div style='font-size:13px; font-weight:bold;'>").append(esc(codigo)).append("</div>")
          .append("<div style='font-size:10px; color:").append(contrato.isRescindido() ? "#FCA5A5" : "#A7F3D0")
          .append(";'>Estado: ").append(esc(estado.toUpperCase(Locale.ROOT))).append("</div>")
          .append("</td></tr></table><br>");

        if (contrato.isRescindido()) {
            sb.append("<div style='background:#FDE8E8; border:1px solid #C0262D; color:#C0262D; "
                    + "padding:8px 12px; font-weight:bold; margin-bottom:10px;'>")
              .append("AVISO: ESTE CONTRATO FIGURA COMO RESCINDIDO EN EL SISTEMA ERP.</div>");
        }

        // Cuadro resumen
        sb.append("<table width='100%' cellpadding='6' cellspacing='0' style='border:1px solid #CFDAD3; background:#F4F7F5;'>")
          .append("<tr><td colspan='4' style='background:#E3F1E8; color:#0B3D2A; font-weight:bold;'>"
                  + "DATOS GENERALES DEL CONTRATO</td></tr>")
          .append("<tr><td><b>Sede:</b></td><td>").append(esc(nomSede)).append("</td>")
          .append("<td><b>Arrendador:</b></td><td>").append(esc(arrendador)).append("</td></tr>")
          .append("<tr><td><b>Direcci\u00f3n:</b></td><td>").append(esc(dirSede)).append("</td>")
          .append("<td><b>Vigencia:</b></td><td>")
          .append(esc(Formato.fecha(contrato.getFechaInicio()) + " al " + Formato.fecha(contrato.getFechaFin())))
          .append("</td></tr>")
          .append("<tr><td><b>Centro de costo:</b></td><td>").append(esc(ccTxt)).append("</td>")
          .append("<td><b>Renta mensual:</b></td><td><b>")
          .append(esc(Formato.dinero(contrato.getMontoMensual()))).append("</b> (").append(meses).append(" meses)</td></tr>")
          .append("<tr><td><b>Estado:</b></td><td>").append(esc(estado)).append("</td>")
          .append("<td><b>Total estimado:</b></td><td><b>")
          .append(esc(Formato.dinero(contrato.getMontoMensual() * meses))).append("</b></td></tr>")
          .append("</table><br>");

        // Preámbulo
        sb.append("<p style='text-align:justify; line-height:1.45;'>Conste por el presente documento privado el "
                + "<b>CONTRATO DE ARRENDAMIENTO DE INSTALACIONES DEPORTIVAS</b> que celebran, de una parte, <b>")
          .append(esc(arrendador)).append("</b> (EL ARRENDADOR), y de la otra parte, <b>CONSORCIO DEPORTIVO MADRID TRUJILLO</b> "
                + "(EL ARRENDATARIO), bajo las cl\u00e1usulas siguientes:</p>");

        // Cláusulas
        for (String[] cl : clausulas) {
            sb.append("<div style='color:#14633F; font-weight:bold; margin-top:10px;'>")
              .append(esc(cl[0])).append("</div>")
              .append("<p style='text-align:justify; margin-top:3px; margin-bottom:6px; line-height:1.45;'>")
              .append(esc(cl[1])).append("</p>");
        }

        // Cierre y firmas
        sb.append("<p style='margin-top:12px;'>En se\u00f1al de conformidad, las partes suscriben el presente documento "
                + "en la ciudad de Trujillo, el ").append(esc(fechaFirma.format(FMT_LARGO))).append(".</p><br><br>");

        sb.append("<table width='100%' cellpadding='6' cellspacing='0'><tr>")
          .append("<td width='50%' align='center'>______________________________<br><b>EL ARRENDADOR</b><br>")
          .append("<span style='color:#62705F;'>").append(esc(arrendador)).append("</span></td>")
          .append("<td width='50%' align='center'>______________________________<br><b>EL ARRENDATARIO</b><br>")
          .append("<span style='color:#62705F;'>Consorcio Deportivo Madrid Trujillo</span></td>")
          .append("</tr></table></body></html>");
        return sb.toString();
    }

    private static String esc(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&").replace("<", "<").replace(">", ">");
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