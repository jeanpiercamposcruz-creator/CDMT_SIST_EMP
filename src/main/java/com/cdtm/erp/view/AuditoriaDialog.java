package com.cdtm.erp.view;

import com.cdtm.erp.model.Sede;
import com.cdtm.erp.service.AuditoriaService;
import com.cdtm.erp.service.AuditoriaService.Evento;
import com.cdtm.erp.service.DatosCompartidos;
import com.cdtm.erp.util.Combos;
import com.cdtm.erp.util.Estilo;
import com.cdtm.erp.util.Exportador;
import com.cdtm.erp.util.Formato;
import com.cdtm.erp.util.ModeloSoloLectura;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Font;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Window;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Visor de la bitácora de auditoría de todas las PC, con filtros y exportación a CSV y PDF (solo admin). */
public class AuditoriaDialog extends JDialog {

    private static final String[] COLUMNAS = {"Fecha y hora", "Usuario", "Rol", "PC", "Sede", "Módulo", "Acción",
        "Detalle"};
    private static final String[] MODULOS = {"Todos", AuditoriaService.MOD_SESION, AuditoriaService.MOD_CAJA,
        AuditoriaService.MOD_VENTAS, AuditoriaService.MOD_MATRICULA, AuditoriaService.MOD_ALUMNOS,
        AuditoriaService.MOD_PERSONAL, AuditoriaService.MOD_ASISTENCIA};

    private static final java.time.format.DateTimeFormatter FMT_FILTRO = java.time.format.DateTimeFormatter
            .ofPattern("dd/MM/uuuu").withResolverStyle(java.time.format.ResolverStyle.STRICT);

    private final ModeloSoloLectura modelo = new ModeloSoloLectura(COLUMNAS);
    private final JTable tabla = new JTable(modelo);
    private final JTextField txtDesde = new JTextField(Formato.fecha(LocalDate.now().minusDays(7)), 9);
    private final JTextField txtHasta = new JTextField(Formato.fecha(LocalDate.now()), 9);
    private final JComboBox<String> cmbSede;
    private final JComboBox<String> cmbModulo = Combos.textos(MODULOS);
    private final JTextField txtUsuario = new JTextField(14);
    private final List<Evento> visibles = new ArrayList<>();

    public AuditoriaDialog(Window padre) {
        super(padre, "Bitácora de auditoría", ModalityType.APPLICATION_MODAL);
        List<String> sedes = new ArrayList<>();
        sedes.add("Todas");
        for (Sede s : DatosCompartidos.SEDES) {
            sedes.add(s.getId());
        }
        cmbSede = Combos.textos(sedes.toArray(new String[0]));
        construir();
        setSize(1180, 600);
        setLocationRelativeTo(padre);
        buscar();
    }

    private void construir() {
        getContentPane().setBackground(Estilo.FONDO);
        JPanel norte = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        norte.setBackground(Color.WHITE);
        txtDesde.setToolTipText("DD/MM/AAAA");
        txtHasta.setToolTipText("DD/MM/AAAA");
        norte.add(Estilo.etiqueta("Desde"));
        norte.add(txtDesde);
        norte.add(Estilo.etiqueta("Hasta"));
        norte.add(txtHasta);
        norte.add(Estilo.etiqueta("Sede"));
        norte.add(cmbSede);
        norte.add(Estilo.etiqueta("Módulo"));
        norte.add(cmbModulo);
        norte.add(Estilo.etiqueta("Usuario"));
        norte.add(txtUsuario);
        JButton btnBuscar = boton("Buscar", true);
        btnBuscar.addActionListener(e -> buscar());
        txtUsuario.addActionListener(e -> buscar());
        norte.add(btnBuscar);
        add(norte, BorderLayout.NORTH);

        tabla.setName("tblAuditoria");
        Estilo.tabla(tabla);
        Estilo.anchos(tabla, 135, 190, 80, 120, 70, 90, 170, 320);
        JScrollPane sp = new JScrollPane(tabla);
        sp.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        sp.getViewport().setBackground(Color.WHITE);
        add(sp, BorderLayout.CENTER);

        JButton btnCsv = boton("Exportar CSV", false);
        JButton btnPdf = boton("Exportar PDF", false);
        JButton btnCerrar = boton("Cerrar", false);
        btnCsv.addActionListener(e -> Exportador.guardarCsv(tabla, this, "auditoria"));
        btnPdf.addActionListener(e -> exportarPdf());
        btnCerrar.addActionListener(e -> dispose());
        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        sur.setBackground(Color.WHITE);
        sur.add(btnCsv);
        sur.add(btnPdf);
        sur.add(btnCerrar);
        add(sur, BorderLayout.SOUTH);
    }

    private static JButton boton(String texto, boolean relleno) {
        JButton b = new JButton(texto);
        b.setOpaque(relleno);
        if (relleno) {
            b.setBackground(Estilo.VERDE);
        }
        b.setForeground(relleno ? Color.WHITE : Estilo.TEXTO);
        Estilo.boton(b);
        return b;
    }

    private void buscar() {
        final LocalDate desde;
        final LocalDate hasta;
        try {
            desde = txtDesde.getText().trim().isEmpty() ? null : LocalDate.parse(txtDesde.getText().trim(), FMT_FILTRO);
            hasta = txtHasta.getText().trim().isEmpty() ? null : LocalDate.parse(txtHasta.getText().trim(), FMT_FILTRO);
        } catch (DateTimeParseException ex) {
            com.cdtm.erp.ui.ModernDialog.message(this, "Use fechas con el formato DD/MM/AAAA.", "Fecha no válida",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        final String sede = "Todas".equals(cmbSede.getSelectedItem()) ? null : (String) cmbSede.getSelectedItem();
        final String modulo = cmbModulo.getSelectedIndex() == 0 ? null : (String) cmbModulo.getSelectedItem();
        final String usuario = txtUsuario.getText();
        new SwingWorker<List<Evento>, Void>() {
            @Override
            protected List<Evento> doInBackground() throws SQLException {
                return AuditoriaService.listar(desde, hasta, sede, modulo, usuario);
            }

            @Override
            protected void done() {
                try {
                    mostrar(get());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (java.util.concurrent.ExecutionException ex) {
                    Throwable causa = ex.getCause() == null ? ex : ex.getCause();
                    causa.printStackTrace();
                    boolean red = com.cdtm.erp.service.OfflineSyncManager.esFalloDeRed(causa);
                    if (red || String.valueOf(causa.getMessage()).contains("Connection is not available")) {
                        com.cdtm.erp.ui.ModernDialog.warning(AuditoriaDialog.this, "Sin conexión",
                                "Sin conexión a internet. La bitácora en la nube se cargará automáticamente cuando vuelvas a conectarte.");
                    } else {
                        com.cdtm.erp.ui.ModernDialog.error(AuditoriaDialog.this, "Auditoría",
                                "No se pudo consultar la bitácora. Inténtalo nuevamente.");
                    }
                }
            }
        }.execute();
    }

    private void mostrar(List<Evento> eventos) {
        visibles.clear();
        visibles.addAll(eventos);
        List<Object[]> filas = new ArrayList<>();
        for (Evento e : eventos) {
            // Filas antiguas en ISO se muestran también como dd/MM/yyyy HH:mm:ss.
            e.fechaHora = Formato.fechaHora(Formato.leerFechaHora(e.fechaHora));
            filas.add(new Object[]{e.fechaHora, e.usuarioEmail, e.rol, e.nombrePc, e.sede, e.modulo, e.accion,
                e.detalle});
        }
        modelo.setFilas(filas);
        // Tras el relayout de la tabla: deja visible el evento más reciente (última fila).
        javax.swing.SwingUtilities.invokeLater(() -> {
            int ultima = tabla.getRowCount() - 1;
            if (ultima >= 0) {
                tabla.scrollRectToVisible(tabla.getCellRect(ultima, 0, true));
            }
        });
    }

    private void exportarPdf() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Exportar a PDF");
        fc.setFileFilter(new FileNameExtensionFilter("Documento PDF", "pdf"));
        fc.setSelectedFile(new File("auditoria_" + Formato.fecha(LocalDate.now()).replace('/', '-') + ".pdf"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".pdf")) {
            f = new File(f.getParentFile(), f.getName() + ".pdf");
        }
        Document doc = new Document(PageSize.A4.rotate(), 24, 24, 28, 24);
        try (FileOutputStream out = new FileOutputStream(f)) {
            PdfWriter.getInstance(doc, out);
            doc.open();
            doc.add(new Paragraph("Bitácora de auditoría · CDMT ERP", new Font(Font.HELVETICA, 14, Font.BOLD)));
            doc.add(new Paragraph("Generado el " + Formato.fecha(LocalDate.now()) + " · " + visibles.size() + " eventos",
                    new Font(Font.HELVETICA, 9)));
            PdfPTable t = new PdfPTable(new float[]{1.6f, 2.2f, 1f, 1.4f, 0.8f, 1.1f, 1.8f, 3.6f});
            t.setWidthPercentage(100);
            t.setSpacingBefore(8);
            t.setHeaderRows(1);
            Font fh = new Font(Font.HELVETICA, 8, Font.BOLD, Color.WHITE);
            for (String c : COLUMNAS) {
                com.lowagie.text.pdf.PdfPCell h = new com.lowagie.text.pdf.PdfPCell(new Phrase(c, fh));
                h.setBackgroundColor(Estilo.VERDE);
                t.addCell(h);
            }
            Font fc2 = new Font(Font.HELVETICA, 7);
            for (Evento e : visibles) {
                for (String v : new String[]{e.fechaHora, e.usuarioEmail, e.rol, e.nombrePc, e.sede, e.modulo,
                    e.accion, e.detalle}) {
                    t.addCell(new Phrase(v == null ? "" : v, fc2));
                }
            }
            doc.add(t);
            doc.close();
            com.cdtm.erp.ui.ModernDialog.message(this, "Archivo guardado:\n" + f.getAbsolutePath(), "Exportar a PDF",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException | DocumentException ex) {
            com.cdtm.erp.ui.ModernDialog.message(this, "No se pudo guardar el PDF: " + ex.getMessage(), "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
