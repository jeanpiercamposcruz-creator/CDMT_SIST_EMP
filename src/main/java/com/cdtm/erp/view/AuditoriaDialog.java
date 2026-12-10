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

/**
 * Visor de la bitácora de auditoría de todas las PC, con filtros y exportación a CSV y PDF (solo admin).
 *
 * <p>Formulario de NetBeans (JDialog Form): el diseño vive en {@code AuditoriaDialog.form} y se ve en la pestaña
 * <b>Design</b>; {@code initComponents()} es el código generado a partir de él y no se edita a mano.
 */
public class AuditoriaDialog extends JDialog {

    private static final String[] COLUMNAS = {"Fecha y hora", "Usuario", "Rol", "PC", "Sede", "Módulo", "Acción",
        "Detalle"};
    private static final String[] MODULOS = {"Todos", AuditoriaService.MOD_SESION, AuditoriaService.MOD_CAJA,
        AuditoriaService.MOD_VENTAS, AuditoriaService.MOD_MATRICULA, AuditoriaService.MOD_ALUMNOS,
        AuditoriaService.MOD_PERSONAL, AuditoriaService.MOD_ASISTENCIA};

    private static final java.time.format.DateTimeFormatter FMT_FILTRO = java.time.format.DateTimeFormatter
            .ofPattern("dd/MM/uuuu").withResolverStyle(java.time.format.ResolverStyle.STRICT);

    private final ModeloSoloLectura modelo = new ModeloSoloLectura(COLUMNAS);
    private final List<Evento> visibles = new ArrayList<>();

    public AuditoriaDialog(Window padre) {
        super(padre, "Bitácora de auditoría", ModalityType.APPLICATION_MODAL);
        initComponents();
        // Detalles que el diseñador no puede representar: estilos propios, sedes del día y anchos de columna.
        List<String> sedes = new ArrayList<>();
        sedes.add("Todas");
        for (Sede s : DatosCompartidos.SEDES) {
            sedes.add(s.getId());
        }
        cmbSede.setModel(new javax.swing.DefaultComboBoxModel<>(sedes.toArray(new String[0])));
        cmbModulo.setModel(new javax.swing.DefaultComboBoxModel<>(MODULOS));
        Estilo.combo(cmbSede);
        Estilo.combo(cmbModulo);
        for (JButton b : new JButton[]{btnBuscar, btnCsv, btnPdf, btnCerrar}) {
            Estilo.boton(b);
        }
        txtDesde.setText(Formato.fecha(LocalDate.now().minusDays(7)));
        txtHasta.setText(Formato.fecha(LocalDate.now()));
        getContentPane().setBackground(Estilo.FONDO);
        tabla.setModel(modelo);
        Estilo.tabla(tabla);
        Estilo.anchos(tabla, 135, 190, 80, 120, 70, 90, 170, 320);
        sp.getViewport().setBackground(Color.WHITE);
        setSize(1180, 600);
        setLocationRelativeTo(padre);
        buscar();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        norte = new javax.swing.JPanel();
        lblDesde = new javax.swing.JLabel();
        txtDesde = new javax.swing.JTextField();
        lblHasta = new javax.swing.JLabel();
        txtHasta = new javax.swing.JTextField();
        lblSede = new javax.swing.JLabel();
        cmbSede = new javax.swing.JComboBox<>();
        lblModulo = new javax.swing.JLabel();
        cmbModulo = new javax.swing.JComboBox<>();
        lblUsuario = new javax.swing.JLabel();
        txtUsuario = new javax.swing.JTextField();
        btnBuscar = new javax.swing.JButton();
        sp = new javax.swing.JScrollPane();
        tabla = new javax.swing.JTable();
        sur = new javax.swing.JPanel();
        btnCsv = new javax.swing.JButton();
        btnPdf = new javax.swing.JButton();
        btnCerrar = new javax.swing.JButton();

        setTitle("Bitácora de auditoría");

        norte.setBackground(new java.awt.Color(255, 255, 255));
        norte.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 10));

        lblDesde.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblDesde.setForeground(new java.awt.Color(98, 112, 95));
        lblDesde.setText("Desde");
        norte.add(lblDesde);

        txtDesde.setColumns(9);
        txtDesde.setToolTipText("DD/MM/AAAA");
        norte.add(txtDesde);

        lblHasta.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblHasta.setForeground(new java.awt.Color(98, 112, 95));
        lblHasta.setText("Hasta");
        norte.add(lblHasta);

        txtHasta.setColumns(9);
        txtHasta.setToolTipText("DD/MM/AAAA");
        norte.add(txtHasta);

        lblSede.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblSede.setForeground(new java.awt.Color(98, 112, 95));
        lblSede.setText("Sede");
        norte.add(lblSede);

        cmbSede.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todas" }));
        norte.add(cmbSede);

        lblModulo.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblModulo.setForeground(new java.awt.Color(98, 112, 95));
        lblModulo.setText("Módulo");
        norte.add(lblModulo);

        cmbModulo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todos", "Sesión", "Caja", "Ventas", "Matrícula", "Alumnos", "Personal", "Asistencia" }));
        norte.add(cmbModulo);

        lblUsuario.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblUsuario.setForeground(new java.awt.Color(98, 112, 95));
        lblUsuario.setText("Usuario");
        norte.add(lblUsuario);

        txtUsuario.setColumns(14);
        txtUsuario.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtUsuarioActionPerformed(evt);
            }
        });
        norte.add(txtUsuario);

        btnBuscar.setBackground(new java.awt.Color(20, 99, 63));
        btnBuscar.setForeground(new java.awt.Color(255, 255, 255));
        btnBuscar.setText("Buscar");
        btnBuscar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscarActionPerformed(evt);
            }
        });
        norte.add(btnBuscar);

        getContentPane().add(norte, java.awt.BorderLayout.NORTH);

        sp.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 12, 8, 12));

        tabla.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Fecha y hora", "Usuario", "Rol", "PC", "Sede", "Módulo", "Acción", "Detalle"
            }
        ));
        tabla.setName("tblAuditoria"); // NOI18N
        sp.setViewportView(tabla);

        getContentPane().add(sp, java.awt.BorderLayout.CENTER);

        sur.setBackground(new java.awt.Color(255, 255, 255));
        sur.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 10));

        btnCsv.setForeground(new java.awt.Color(23, 35, 28));
        btnCsv.setText("Exportar CSV");
        btnCsv.setOpaque(false);
        btnCsv.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCsvActionPerformed(evt);
            }
        });
        sur.add(btnCsv);

        btnPdf.setForeground(new java.awt.Color(23, 35, 28));
        btnPdf.setText("Exportar PDF");
        btnPdf.setOpaque(false);
        btnPdf.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPdfActionPerformed(evt);
            }
        });
        sur.add(btnPdf);

        btnCerrar.setForeground(new java.awt.Color(23, 35, 28));
        btnCerrar.setText("Cerrar");
        btnCerrar.setOpaque(false);
        btnCerrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCerrarActionPerformed(evt);
            }
        });
        sur.add(btnCerrar);

        getContentPane().add(sur, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarActionPerformed
        buscar();
    }//GEN-LAST:event_btnBuscarActionPerformed

    private void txtUsuarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtUsuarioActionPerformed
        buscar();
    }//GEN-LAST:event_txtUsuarioActionPerformed

    private void btnCsvActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCsvActionPerformed
        Exportador.guardarCsv(tabla, this, "auditoria");
    }//GEN-LAST:event_btnCsvActionPerformed

    private void btnPdfActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPdfActionPerformed
        exportarPdf();
    }//GEN-LAST:event_btnPdfActionPerformed

    private void btnCerrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCerrarActionPerformed
        dispose();
    }//GEN-LAST:event_btnCerrarActionPerformed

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

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnCerrar;
    private javax.swing.JButton btnCsv;
    private javax.swing.JButton btnPdf;
    private javax.swing.JComboBox<String> cmbModulo;
    private javax.swing.JComboBox<String> cmbSede;
    private javax.swing.JLabel lblDesde;
    private javax.swing.JLabel lblHasta;
    private javax.swing.JLabel lblModulo;
    private javax.swing.JLabel lblSede;
    private javax.swing.JLabel lblUsuario;
    private javax.swing.JPanel norte;
    private javax.swing.JScrollPane sp;
    private javax.swing.JPanel sur;
    private javax.swing.JTable tabla;
    private javax.swing.JTextField txtDesde;
    private javax.swing.JTextField txtHasta;
    private javax.swing.JTextField txtUsuario;
    // End of variables declaration//GEN-END:variables
}
