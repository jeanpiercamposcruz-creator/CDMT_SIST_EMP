package com.cdtm.erp.view;

import com.cdtm.erp.dao.PreRegistroDAO;
import com.cdtm.erp.model.PreRegistro;
import com.cdtm.erp.service.CarnetQrService;
import com.cdtm.erp.service.PreRegistroService;
import com.cdtm.erp.ui.ModernDialog;
import com.cdtm.erp.util.Estilo;
import com.cdtm.erp.util.Tema;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.datatransfer.StringSelection;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/**
 * Bandeja de pre-registros enviados por los padres (QR / enlace web), con prioridad presencial.
 *
 * <p>Formulario de NetBeans (JDialog Form): el diseño vive en {@code PreRegistroDialog.form} y se ve en la pestaña
 * <b>Design</b>; {@code initComponents()} es el código generado a partir de él y no se edita a mano.
 */
public class PreRegistroDialog extends JDialog {

    private static PreRegistroDialog abierto;

    private static final String[] COLUMNAS = {"Prioridad", "Código", "Modalidad", "Alumno", "DNI",
        "Apoderado", "Celular", "Deporte", "Sede", "Enviado"};

    private final PreRegistroDAO dao = new PreRegistroDAO();
    private final DefaultTableModel modelo = new DefaultTableModel(COLUMNAS, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final Timer refresco = new Timer(5_000, e -> recargar());
    private List<PreRegistro> todos = new ArrayList<>();
    private List<PreRegistro> visibles = new ArrayList<>();
    private boolean cargandoAhora;

    /** Abre (o trae al frente) la bandeja de pre-registros. */
    public static void abrir(Window dueno) {
        if (abierto == null || !abierto.isDisplayable()) {
            abierto = new PreRegistroDialog(dueno);
        }
        abierto.setVisible(true);
        abierto.toFront();
    }

    private PreRegistroDialog(Window dueno) {
        super(dueno, "Pre-registro de alumnos (QR y enlace web)", ModalityType.MODELESS);
        initComponents();
        // Detalles que el diseñador no puede representar: modelo de filas, columnas y escucha de escritura.
        tabla.setModel(modelo);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(140);
        tabla.getColumnModel().getColumn(0).setCellRenderer(new Insignia());
        tabla.getColumnModel().getColumn(3).setPreferredWidth(200);
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filtrar(); }
            public void removeUpdate(DocumentEvent e) { filtrar(); }
            public void changedUpdate(DocumentEvent e) { filtrar(); }
        });

        setSize(1150, 600);
        setLocationRelativeTo(dueno);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                refresco.stop();
            }
        });

        new SwingWorker<Void, Void>() {   // limpieza automática de presenciales de días anteriores
            @Override
            protected Void doInBackground() throws Exception {
                dao.purgarDiasAnteriores();
                return null;
            }

            @Override
            protected void done() {
                recargar();
            }
        }.execute();
        refresco.start();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        arriba = new javax.swing.JPanel();
        btnQr = new javax.swing.JButton();
        lblModalidad = new javax.swing.JLabel();
        cmbModalidad = new javax.swing.JComboBox<>();
        lblBuscar = new javax.swing.JLabel();
        txtBuscar = new javax.swing.JTextField();
        btnLimpiar = new javax.swing.JButton();
        scrTabla = new javax.swing.JScrollPane();
        tabla = new javax.swing.JTable();
        abajo = new javax.swing.JPanel();
        lblEstado = new javax.swing.JLabel();
        btnAceptar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Pre-registro de alumnos (QR y enlace web)");

        arriba.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 8));

        btnQr.setBackground(new java.awt.Color(20, 99, 63));
        btnQr.setForeground(new java.awt.Color(255, 255, 255));
        btnQr.setText("QR y enlace para padres");
        btnQr.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnQrActionPerformed(evt);
            }
        });
        arriba.add(btnQr);

        lblModalidad.setText("Modalidad:");
        arriba.add(lblModalidad);

        cmbModalidad.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Todas", "Presencial", "Virtual" }));
        cmbModalidad.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbModalidadActionPerformed(evt);
            }
        });
        arriba.add(cmbModalidad);

        lblBuscar.setText("Buscar:");
        arriba.add(lblBuscar);

        txtBuscar.setColumns(18);
        txtBuscar.setToolTipText("Buscar por nombre, DNI o apoderado");
        arriba.add(txtBuscar);

        btnLimpiar.setBackground(new java.awt.Color(250, 249, 245));
        btnLimpiar.setForeground(new java.awt.Color(180, 69, 47));
        btnLimpiar.setText("Limpiar presenciales del día");
        btnLimpiar.setOpaque(false);
        btnLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarActionPerformed(evt);
            }
        });
        arriba.add(btnLimpiar);

        getContentPane().add(arriba, java.awt.BorderLayout.NORTH);

        tabla.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Prioridad", "Código", "Modalidad", "Alumno", "DNI", "Apoderado", "Celular", "Deporte", "Sede", "Enviado"
            }
        ));
        tabla.setRowHeight(30);
        tabla.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        tabla.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tablaMouseClicked(evt);
            }
        });
        scrTabla.setViewportView(tabla);

        getContentPane().add(scrTabla, java.awt.BorderLayout.CENTER);

        abajo.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 10, 10, 10));
        abajo.setLayout(new java.awt.BorderLayout());

        lblEstado.setText(" ");
        abajo.add(lblEstado, java.awt.BorderLayout.CENTER);

        btnAceptar.setBackground(new java.awt.Color(20, 99, 63));
        btnAceptar.setForeground(new java.awt.Color(255, 255, 255));
        btnAceptar.setText("Aceptar y pasar a Matrícula");
        btnAceptar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAceptarActionPerformed(evt);
            }
        });
        abajo.add(btnAceptar, java.awt.BorderLayout.EAST);

        getContentPane().add(abajo, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnQrActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnQrActionPerformed
        mostrarQr();
    }//GEN-LAST:event_btnQrActionPerformed

    private void cmbModalidadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbModalidadActionPerformed
        filtrar();
    }//GEN-LAST:event_cmbModalidadActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiarPresenciales();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnAceptarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAceptarActionPerformed
        aceptar();
    }//GEN-LAST:event_btnAceptarActionPerformed

    private void tablaMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tablaMouseClicked
        if (evt.getClickCount() == 2) {
            aceptar();
        }
    }//GEN-LAST:event_tablaMouseClicked

    // ------------------------------------------------------------------ datos

    private void recargar() {
        if (cargandoAhora) {
            return;
        }
        cargandoAhora = true;
        new SwingWorker<List<PreRegistro>, Void>() {
            @Override
            protected List<PreRegistro> doInBackground() throws Exception {
                return dao.listarPendientes();
            }

            @Override
            protected void done() {
                cargandoAhora = false;
                try {
                    todos = get();
                    filtrar();
                } catch (Exception ex) {
                    lblEstado.setText("Sin conexión con la base de pre-registros: " + causa(ex));
                }
            }
        }.execute();
    }

    private void filtrar() {
        String mod = (String) cmbModalidad.getSelectedItem();
        String q = txtBuscar.getText().trim().toLowerCase(Locale.ROOT);
        String sel = filaSeleccionada() == null ? null : filaSeleccionada().codigo;
        visibles = new ArrayList<>();
        modelo.setRowCount(0);
        for (PreRegistro p : todos) {
            if (!"Todas".equals(mod) && !mod.equals(p.modalidad)) {
                continue;
            }
            String texto = (p.nombreCompleto() + " " + p.dni + " " + p.apoderado).toLowerCase(Locale.ROOT);
            if (!q.isEmpty() && !texto.contains(q)) {
                continue;
            }
            visibles.add(p);
            modelo.addRow(new Object[]{p, p.codigo, p.modalidad, p.nombreCompleto(), p.dni, p.apoderado,
                p.celular, p.deporteId, p.sedeId, p.creadoEn});
        }
        for (int i = 0; i < visibles.size(); i++) {
            if (visibles.get(i).codigo.equals(sel)) {
                tabla.setRowSelectionInterval(i, i);
            }
        }
        long ayuda = todos.stream().filter(p -> p.requiereAyuda).count();
        lblEstado.setText(todos.size() + " pendiente(s)" + (ayuda > 0 ? " · " + ayuda + " requiere(n) ayuda" : "")
                + " · se actualiza cada 5 s");
    }

    private PreRegistro filaSeleccionada() {
        int f = tabla.getSelectedRow();
        return f < 0 || f >= visibles.size() ? null : visibles.get(tabla.convertRowIndexToModel(f));
    }

    // ------------------------------------------------------------------ acciones

    private void aceptar() {
        PreRegistro p = filaSeleccionada();
        if (p == null) {
            ModernDialog.warning(this, "Pre-registro", "Seleccione una solicitud de la lista.");
            return;
        }
        try {
            if (!Ventanas.abrirMatriculaPreRegistro(p)) {
                ModernDialog.warning(this, "Pre-registro", "Su usuario no tiene acceso al módulo de Matrícula.");
                return;
            }
            dao.marcarAtendido(p.id);
            recargar();
        } catch (Exception ex) {
            ModernDialog.error(this, "Pre-registro", "No se pudo marcar como atendido: " + causa(ex));
        }
    }

    private void limpiarPresenciales() {
        if (!ModernDialog.confirm(this, "Limpiar presenciales",
                "Se borrarán las solicitudes PRESENCIALES pendientes (temporales).\n"
                + "No afecta a ningún alumno matriculado. ¿Continuar?", "Limpiar", "Cancelar", true)) {
            return;
        }
        try {
            int n = dao.limpiarPresencialesDelDia();
            ModernDialog.success(this, "Pre-registro", n + " solicitud(es) presencial(es) eliminada(s).");
            recargar();
        } catch (Exception ex) {
            ModernDialog.error(this, "Pre-registro", "No se pudo limpiar: " + causa(ex));
        }
    }

    private void mostrarQr() {
        String url = PreRegistroService.enlaceFormulario();
        JDialog d = new JDialog(this, "QR y enlace para padres", ModalityType.APPLICATION_MODAL);
        JLabel qr = new JLabel(new ImageIcon(CarnetQrService.generarQr(url, 320)));
        qr.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel guia = new JLabel("Escanee con la cámara del celular para pre-registrar a su hijo(a)", SwingConstants.CENTER);
        guia.setFont(Estilo.negrita(15));
        JTextField campo = new JTextField(url);
        campo.setEditable(false);
        JButton copiar = Tema.botonRelleno("Copiar enlace", Estilo.VERDE);
        JButton navegador = Tema.botonContorno("Abrir en el navegador", Estilo.VERDE);
        copiar.addActionListener(e -> {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(url), null);
            copiar.setText("¡Copiado!");
        });
        navegador.addActionListener(e -> {
            try {
                Desktop.getDesktop().browse(new URI(url));
            } catch (Exception ex) {
                ModernDialog.error(d, "Pre-registro", "No se pudo abrir el navegador: " + causa(ex));
            }
        });
        JPanel botones = new JPanel(new FlowLayout());
        botones.add(copiar);
        botones.add(navegador);
        JPanel sur = new JPanel(new BorderLayout(6, 6));
        sur.setBorder(BorderFactory.createEmptyBorder(6, 14, 12, 14));
        sur.add(campo, BorderLayout.NORTH);
        sur.add(botones, BorderLayout.SOUTH);
        d.getContentPane().add(guia, BorderLayout.NORTH);
        d.getContentPane().add(qr, BorderLayout.CENTER);
        d.getContentPane().add(sur, BorderLayout.SOUTH);
        d.setSize(460, 520);
        d.setLocationRelativeTo(this);
        d.setVisible(true);
    }

    private static String causa(Exception ex) {
        Throwable t = ex.getCause() != null ? ex.getCause() : ex;
        return t.getMessage() == null ? t.getClass().getSimpleName() : t.getMessage();
    }

    /** Columna de prioridad: insignia roja si el padre pidió ayuda. */
    private static final class Insignia extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int r, int c) {
            PreRegistro p = (PreRegistro) v;
            String txt = p.requiereAyuda ? (p.esPresencial() ? "REQUIERE AYUDA" : "AYUDA VIRTUAL")
                    : (p.esPresencial() ? "Presencial" : "Virtual");
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, txt, sel, foco, r, c);
            l.setHorizontalAlignment(SwingConstants.CENTER);
            l.setFont(Estilo.negrita(12));
            if (p.requiereAyuda && !sel) {
                l.setBackground(p.esPresencial() ? new Color(0xE5484D) : new Color(0xF59E0B));
                l.setForeground(Color.WHITE);
            } else if (!sel) {
                l.setBackground(Color.WHITE);
                l.setForeground(p.esPresencial() ? Estilo.VERDE : new Color(0x5B6B62));
            }
            return l;
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel abajo;
    private javax.swing.JPanel arriba;
    private javax.swing.JButton btnAceptar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnQr;
    private javax.swing.JComboBox<String> cmbModalidad;
    private javax.swing.JLabel lblBuscar;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JLabel lblModalidad;
    private javax.swing.JScrollPane scrTabla;
    private javax.swing.JTable tabla;
    private javax.swing.JTextField txtBuscar;
    // End of variables declaration//GEN-END:variables
}
