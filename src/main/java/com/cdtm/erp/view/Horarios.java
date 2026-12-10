package com.cdtm.erp.view;

import com.cdtm.erp.model.Alumno;
import com.cdtm.erp.model.Deporte;
import com.cdtm.erp.model.Horario;
import com.cdtm.erp.model.Sede;
import com.cdtm.erp.dao.Correlativos;
import com.cdtm.erp.service.DatosCompartidos;
import com.cdtm.erp.service.HorarioService;
import com.cdtm.erp.util.Campo;
import com.cdtm.erp.util.CampoHora;
import com.cdtm.erp.util.Categorias;
import com.cdtm.erp.util.CeldaAcciones;
import com.cdtm.erp.util.Combos;
import com.cdtm.erp.util.Estilo;
import com.cdtm.erp.util.Exportador;
import com.cdtm.erp.util.ExportadorXlsx;
import com.cdtm.erp.util.Formato;
import com.cdtm.erp.util.Marco;
import com.cdtm.erp.util.ModeloSoloLectura;
import com.cdtm.erp.util.Opcion;
import com.cdtm.erp.util.Tema;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;

/**
 * Gestión de Horarios, Categorías y Deportes (días de entrenamiento, cupo máximo y edición de turnos).
 *
 * <p>Formulario de NetBeans (JFrame Form): el diseño vive en {@code Horarios.form} y se ve en la pestaña
 * <b>Design</b>; {@code initComponents()} es el código generado a partir de él y no se edita a mano. Las cápsulas de
 * categoría se crean al vuelo en {@link #refrescar()}, porque dependen del año en curso.
 */
public class Horarios extends JFrame {

    private String editHorarioId;
    private final DefaultListModel<Opcion> modeloProfes = new DefaultListModel<>();
    private final ModeloSoloLectura modelo = new ModeloSoloLectura(
            "Código", "Sede", "Deporte", "Categoría", "Días", "Horario",
            "Horas/sem", "Cupo", "Profesores", "Acciones");
    private final List<Horario> filas = new ArrayList<>();

    public Horarios() {
        initComponents();
        lblHInfo.setText("Categorías " + Categorias.anio() + " (U-5 a U-17) y deportes");
        // Detalles que el diseñador no puede representar: iconos SVG generados, filtros de escritura y modelos.
        lblTitulo.setIcon(Tema.icono("calendario", 26, Tema.VERDE));
        for (JLabel l : new JLabel[]{lblHInfo, lblHForm, lblHTabla}) {
            l.setIcon(Tema.marcaSeccion(Tema.DORADO));
            l.putClientProperty("tema.fuente", Estilo.negrita(15f));
        }
        txtDepNombre.longitud(35);
        txtDepCodigo.mayusculas(3);
        txtCupo.digitos(3);
        lstProfesores.setModel(modeloProfes);
        tblHorarios.setModel(modelo);
        scrHorarios.getViewport().setBackground(Color.WHITE);
        scrHoja.getViewport().setOpaque(false);
        scrHoja.getVerticalScrollBar().setUnitIncrement(16);
        Marco.instalar(this, btnMenu, btnSalir, lblLogo, lblUsuario, this::refrescar);
        // Marco.instalar aplica el estilo antiguo a todo el árbol: aquí se impone la paleta cálida.
        Tema.pulir(getContentPane());
        Tema.lista(lstProfesores, spProfesores);
        configurarTabla();
        limpiarHorario();
        setSize(1260, 800);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        fondo = new javax.swing.JPanel();
        pnlCabecera = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        pnlCabeceraDer = new javax.swing.JPanel();
        lblUsuario = new javax.swing.JLabel();
        btnMenu = new javax.swing.JButton();
        btnSalir = new javax.swing.JButton();
        cuerpo = new javax.swing.JPanel();
        barraTitulo = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        scrHoja = new javax.swing.JScrollPane();
        contenedor = new com.cdtm.erp.util.Tema.HojaScroll();
        hoja = new javax.swing.JPanel();
        norte = new javax.swing.JPanel();
        cardInfo = new com.cdtm.erp.util.Tema.Tarjeta();
        barraInfo = new javax.swing.JPanel();
        lblHInfo = new javax.swing.JLabel();
        cuerpoInfo = new javax.swing.JPanel();
        pnlCategorias = new javax.swing.JPanel();
        filaDeportes = new javax.swing.JPanel();
        pDep = new javax.swing.JPanel();
        lblEtNuevoDep = new javax.swing.JLabel();
        txtDepNombre = new com.cdtm.erp.util.Campo();
        lblEtCodDep = new javax.swing.JLabel();
        txtDepCodigo = new com.cdtm.erp.util.Campo();
        btnAddDep = new javax.swing.JButton();
        btnDelDep = new javax.swing.JButton();
        pildoraDep = new javax.swing.JPanel();
        lblDeportes = new com.cdtm.erp.util.Tema.PildoraLabel();
        formCard = new com.cdtm.erp.util.Tema.Tarjeta();
        barraForm = new javax.swing.JPanel();
        lblHForm = new javax.swing.JLabel();
        pildoraCodigo = new javax.swing.JPanel();
        lblCodigo = new com.cdtm.erp.util.Tema.PildoraLabel();
        camposIzq = new javax.swing.JPanel();
        colSede = new javax.swing.JPanel();
        lblEtSede = new javax.swing.JLabel();
        cmbSede = new javax.swing.JComboBox<>();
        colDeporte = new javax.swing.JPanel();
        lblEtDeporte = new javax.swing.JLabel();
        cmbDeporte = new javax.swing.JComboBox<>();
        colCategoria = new javax.swing.JPanel();
        lblEtCategoria = new javax.swing.JLabel();
        cmbCategoria = new javax.swing.JComboBox<>();
        colDias = new javax.swing.JPanel();
        lblEtDias = new javax.swing.JLabel();
        cmbDias = new javax.swing.JComboBox<>();
        colInicio = new javax.swing.JPanel();
        lblEtInicio = new javax.swing.JLabel();
        txtInicio = new com.cdtm.erp.util.CampoHora();
        colFin = new javax.swing.JPanel();
        lblEtFin = new javax.swing.JLabel();
        txtFin = new com.cdtm.erp.util.CampoHora();
        colCupo = new javax.swing.JPanel();
        lblEtCupo = new javax.swing.JLabel();
        txtCupo = new com.cdtm.erp.util.Campo();
        celdaBotones = new javax.swing.JPanel();
        btnsForm = new javax.swing.JPanel();
        btnGuardar = new javax.swing.JButton();
        btnCancelar = new javax.swing.JButton();
        colProfesores = new javax.swing.JPanel();
        lblEtProfesores = new javax.swing.JLabel();
        spProfesores = new javax.swing.JScrollPane();
        lstProfesores = new javax.swing.JList<>();
        cardTabla = new com.cdtm.erp.util.Tema.Tarjeta();
        barraTabla = new javax.swing.JPanel();
        lblHTabla = new javax.swing.JLabel();
        lblTotal = new com.cdtm.erp.util.Tema.PildoraLabel();
        scrHorarios = new javax.swing.JScrollPane();
        tblHorarios = new javax.swing.JTable();
        pie = new javax.swing.JPanel();
        btnNuevo = new javax.swing.JButton();
        btnCopiar = new javax.swing.JButton();
        btnExcel = new javax.swing.JButton();

        setTitle("ERP · Consorcio Deportivo Madrid Trujillo — Horarios y Categorías");

        fondo.setBackground(new java.awt.Color(243, 240, 232));
        fondo.setLayout(new java.awt.BorderLayout());

        pnlCabecera.setBackground(new java.awt.Color(250, 249, 245));
        pnlCabecera.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 2, 0, new java.awt.Color(221, 194, 136)), javax.swing.BorderFactory.createEmptyBorder(8, 18, 8, 18)));
        pnlCabecera.setName("pnlCabeceraTema"); // NOI18N
        pnlCabecera.setLayout(new java.awt.BorderLayout(12, 0));

        lblLogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/logo_40.png"))); // NOI18N
        pnlCabecera.add(lblLogo, java.awt.BorderLayout.WEST);

        pnlCabeceraDer.setOpaque(false);
        pnlCabeceraDer.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 4));

        lblUsuario.setForeground(new java.awt.Color(107, 111, 99));
        lblUsuario.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        pnlCabeceraDer.add(lblUsuario);

        btnMenu.setBackground(new java.awt.Color(250, 249, 245));
        btnMenu.setForeground(new java.awt.Color(27, 101, 53));
        btnMenu.setText("← Menú");
        btnMenu.setOpaque(false);
        pnlCabeceraDer.add(btnMenu);

        btnSalir.setBackground(new java.awt.Color(250, 249, 245));
        btnSalir.setForeground(new java.awt.Color(27, 101, 53));
        btnSalir.setText("Salir");
        btnSalir.setOpaque(false);
        pnlCabeceraDer.add(btnSalir);

        pnlCabecera.add(pnlCabeceraDer, java.awt.BorderLayout.EAST);

        fondo.add(pnlCabecera, java.awt.BorderLayout.NORTH);

        cuerpo.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 22, 0, 22));
        cuerpo.setOpaque(false);
        cuerpo.setLayout(new java.awt.BorderLayout(0, 12));

        barraTitulo.setBorder(javax.swing.BorderFactory.createEmptyBorder(2, 0, 0, 0));
        barraTitulo.setOpaque(false);
        barraTitulo.setLayout(new java.awt.BorderLayout());

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(31, 42, 34));
        lblTitulo.setText("Horarios y Categorías");
        lblTitulo.setIconTextGap(12);
        lblTitulo.setName("lblTituloTema"); // NOI18N
        barraTitulo.add(lblTitulo, java.awt.BorderLayout.CENTER);

        cuerpo.add(barraTitulo, java.awt.BorderLayout.NORTH);

        scrHoja.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrHoja.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrHoja.setOpaque(false);

        contenedor.setLayout(new java.awt.BorderLayout());

        hoja.setName("pnlHoja"); // NOI18N
        hoja.setOpaque(false);
        hoja.setLayout(new java.awt.BorderLayout(0, 14));

        norte.setOpaque(false);
        norte.setLayout(new java.awt.BorderLayout(0, 14));

        cardInfo.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 16, 18));
        cardInfo.setName("tarjetaInfo"); // NOI18N
        cardInfo.setLayout(new java.awt.BorderLayout(0, 8));

        barraInfo.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 10, 0));
        barraInfo.setOpaque(false);
        barraInfo.setLayout(new java.awt.BorderLayout(10, 0));

        lblHInfo.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblHInfo.setForeground(new java.awt.Color(31, 42, 34));
        lblHInfo.setText("Categorías (U-5 a U-17) y deportes");
        lblHInfo.setIconTextGap(10);
        lblHInfo.setName("lblNegSeccion"); // NOI18N
        barraInfo.add(lblHInfo, java.awt.BorderLayout.WEST);

        cardInfo.add(barraInfo, java.awt.BorderLayout.NORTH);

        cuerpoInfo.setOpaque(false);
        cuerpoInfo.setLayout(new java.awt.BorderLayout(0, 12));

        pnlCategorias.setOpaque(false);
        pnlCategorias.setLayout(new java.awt.GridLayout(0, 7, 8, 8));
        cuerpoInfo.add(pnlCategorias, java.awt.BorderLayout.NORTH);

        filaDeportes.setOpaque(false);
        filaDeportes.setLayout(new java.awt.BorderLayout(0, 8));

        pDep.setOpaque(false);
        pDep.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));

        lblEtNuevoDep.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtNuevoDep.setForeground(new java.awt.Color(107, 111, 99));
        lblEtNuevoDep.setText("Nuevo deporte:");
        lblEtNuevoDep.setName("lblEtTema"); // NOI18N
        pDep.add(lblEtNuevoDep);

        txtDepNombre.setPreferredSize(new java.awt.Dimension(170, 36));
        pDep.add(txtDepNombre);

        lblEtCodDep.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtCodDep.setForeground(new java.awt.Color(107, 111, 99));
        lblEtCodDep.setText("Código (3 letras):");
        lblEtCodDep.setName("lblEtTema"); // NOI18N
        pDep.add(lblEtCodDep);

        txtDepCodigo.setPreferredSize(new java.awt.Dimension(70, 36));
        pDep.add(txtDepCodigo);

        btnAddDep.setBackground(new java.awt.Color(143, 106, 28));
        btnAddDep.setForeground(new java.awt.Color(255, 255, 255));
        btnAddDep.setText("+ Agregar deporte");
        btnAddDep.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAddDepActionPerformed(evt);
            }
        });
        pDep.add(btnAddDep);

        btnDelDep.setBackground(new java.awt.Color(250, 249, 245));
        btnDelDep.setForeground(new java.awt.Color(178, 58, 51));
        btnDelDep.setText("Quitar deporte");
        btnDelDep.setOpaque(false);
        btnDelDep.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDelDepActionPerformed(evt);
            }
        });
        pDep.add(btnDelDep);

        filaDeportes.add(pDep, java.awt.BorderLayout.NORTH);

        pildoraDep.setOpaque(false);
        pildoraDep.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));

        lblDeportes.setForeground(new java.awt.Color(31, 42, 34));
        lblDeportes.setText("Registrados: ");
        lblDeportes.setFondo(new java.awt.Color(232, 228, 218));
        pildoraDep.add(lblDeportes);

        filaDeportes.add(pildoraDep, java.awt.BorderLayout.CENTER);

        cuerpoInfo.add(filaDeportes, java.awt.BorderLayout.CENTER);

        cardInfo.add(cuerpoInfo, java.awt.BorderLayout.CENTER);

        norte.add(cardInfo, java.awt.BorderLayout.NORTH);

        formCard.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 16, 18));
        formCard.setName("tarjetaForm"); // NOI18N
        formCard.setLayout(new java.awt.BorderLayout(16, 8));

        barraForm.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 10, 0));
        barraForm.setOpaque(false);
        barraForm.setLayout(new java.awt.BorderLayout(10, 0));

        lblHForm.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblHForm.setForeground(new java.awt.Color(31, 42, 34));
        lblHForm.setText("Programar horario");
        lblHForm.setIconTextGap(10);
        lblHForm.setName("lblNegSeccion"); // NOI18N
        barraForm.add(lblHForm, java.awt.BorderLayout.WEST);

        pildoraCodigo.setOpaque(false);
        pildoraCodigo.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 0, 0));

        lblCodigo.setForeground(new java.awt.Color(31, 42, 34));
        lblCodigo.setText("Código: (Se asigna al guardar)");
        lblCodigo.setFondo(new java.awt.Color(232, 228, 218));
        pildoraCodigo.add(lblCodigo);

        barraForm.add(pildoraCodigo, java.awt.BorderLayout.EAST);

        formCard.add(barraForm, java.awt.BorderLayout.NORTH);

        camposIzq.setOpaque(false);
        camposIzq.setLayout(new java.awt.GridBagLayout());

        colSede.setOpaque(false);
        colSede.setLayout(new java.awt.BorderLayout(0, 4));

        lblEtSede.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtSede.setForeground(new java.awt.Color(107, 111, 99));
        lblEtSede.setText("<html><span style='color:#1F2A22'>Sede</span> <span style='color:#B23A33'>*</span></html>");
        lblEtSede.setName("lblEtTema"); // NOI18N
        colSede.add(lblEtSede, java.awt.BorderLayout.NORTH);

        cmbSede.setMinimumSize(new java.awt.Dimension(130, 36));
        cmbSede.setPreferredSize(new java.awt.Dimension(31, 36));
        colSede.add(cmbSede, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 12);
        camposIzq.add(colSede, gridBagConstraints);

        colDeporte.setOpaque(false);
        colDeporte.setLayout(new java.awt.BorderLayout(0, 4));

        lblEtDeporte.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtDeporte.setForeground(new java.awt.Color(107, 111, 99));
        lblEtDeporte.setText("<html><span style='color:#1F2A22'>Deporte</span> <span style='color:#B23A33'>*</span></html>");
        lblEtDeporte.setName("lblEtTema"); // NOI18N
        colDeporte.add(lblEtDeporte, java.awt.BorderLayout.NORTH);

        cmbDeporte.setMinimumSize(new java.awt.Dimension(130, 36));
        cmbDeporte.setPreferredSize(new java.awt.Dimension(31, 36));
        colDeporte.add(cmbDeporte, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 12);
        camposIzq.add(colDeporte, gridBagConstraints);

        colCategoria.setOpaque(false);
        colCategoria.setLayout(new java.awt.BorderLayout(0, 4));

        lblEtCategoria.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtCategoria.setForeground(new java.awt.Color(107, 111, 99));
        lblEtCategoria.setText("<html><span style='color:#1F2A22'>Categoría</span> <span style='color:#B23A33'>*</span></html>");
        lblEtCategoria.setName("lblEtTema"); // NOI18N
        colCategoria.add(lblEtCategoria, java.awt.BorderLayout.NORTH);

        cmbCategoria.setMinimumSize(new java.awt.Dimension(178, 36));
        cmbCategoria.setPreferredSize(new java.awt.Dimension(31, 36));
        colCategoria.add(cmbCategoria, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 12);
        camposIzq.add(colCategoria, gridBagConstraints);

        colDias.setOpaque(false);
        colDias.setLayout(new java.awt.BorderLayout(0, 4));

        lblEtDias.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtDias.setForeground(new java.awt.Color(107, 111, 99));
        lblEtDias.setText("<html><span style='color:#1F2A22'>Días de entrenamiento</span> <span style='color:#B23A33'>*</span></html>");
        lblEtDias.setName("lblEtTema"); // NOI18N
        colDias.add(lblEtDias, java.awt.BorderLayout.NORTH);

        cmbDias.setEditable(true);
        cmbDias.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Lun - Mié - Vie", "Mar - Jue", "Lun - Mié", "Mar - Jue - Sáb", "Lun a Vie", "Sáb - Dom" }));
        cmbDias.setMinimumSize(new java.awt.Dimension(150, 36));
        cmbDias.setPreferredSize(new java.awt.Dimension(129, 36));
        colDias.add(cmbDias, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 12);
        camposIzq.add(colDias, gridBagConstraints);

        colInicio.setOpaque(false);
        colInicio.setLayout(new java.awt.BorderLayout(0, 4));

        lblEtInicio.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtInicio.setForeground(new java.awt.Color(107, 111, 99));
        lblEtInicio.setText("<html><span style='color:#1F2A22'>Hora inicio (HH:mm)</span> <span style='color:#B23A33'>*</span></html>");
        lblEtInicio.setName("lblEtTema"); // NOI18N
        colInicio.add(lblEtInicio, java.awt.BorderLayout.NORTH);

        txtInicio.setPreferredSize(new java.awt.Dimension(89, 36));
        colInicio.add(txtInicio, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 12);
        camposIzq.add(colInicio, gridBagConstraints);

        colFin.setOpaque(false);
        colFin.setLayout(new java.awt.BorderLayout(0, 4));

        lblEtFin.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtFin.setForeground(new java.awt.Color(107, 111, 99));
        lblEtFin.setText("<html><span style='color:#1F2A22'>Hora fin (HH:mm)</span> <span style='color:#B23A33'>*</span></html>");
        lblEtFin.setName("lblEtTema"); // NOI18N
        colFin.add(lblEtFin, java.awt.BorderLayout.NORTH);

        txtFin.setPreferredSize(new java.awt.Dimension(89, 36));
        colFin.add(txtFin, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 12);
        camposIzq.add(colFin, gridBagConstraints);

        colCupo.setOpaque(false);
        colCupo.setLayout(new java.awt.BorderLayout(0, 4));

        lblEtCupo.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtCupo.setForeground(new java.awt.Color(107, 111, 99));
        lblEtCupo.setText("<html><span style='color:#1F2A22'>Cupo máximo</span> <span style='color:#B23A33'>*</span></html>");
        lblEtCupo.setName("lblEtTema"); // NOI18N
        colCupo.add(lblEtCupo, java.awt.BorderLayout.NORTH);

        txtCupo.setText("25");
        txtCupo.setPreferredSize(new java.awt.Dimension(35, 36));
        colCupo.add(txtCupo, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 12);
        camposIzq.add(colCupo, gridBagConstraints);

        celdaBotones.setOpaque(false);
        celdaBotones.setLayout(new java.awt.BorderLayout());

        btnsForm.setOpaque(false);
        btnsForm.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));

        btnGuardar.setBackground(new java.awt.Color(27, 101, 53));
        btnGuardar.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardar.setText("Guardar horario");
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });
        btnsForm.add(btnGuardar);

        btnCancelar.setBackground(new java.awt.Color(250, 249, 245));
        btnCancelar.setForeground(new java.awt.Color(27, 101, 53));
        btnCancelar.setText("Cancelar");
        btnCancelar.setOpaque(false);
        btnCancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelarActionPerformed(evt);
            }
        });
        btnsForm.add(btnCancelar);

        celdaBotones.add(btnsForm, java.awt.BorderLayout.SOUTH);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 0);
        camposIzq.add(celdaBotones, gridBagConstraints);

        formCard.add(camposIzq, java.awt.BorderLayout.CENTER);

        colProfesores.setOpaque(false);
        colProfesores.setLayout(new java.awt.BorderLayout(0, 4));

        lblEtProfesores.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtProfesores.setForeground(new java.awt.Color(107, 111, 99));
        lblEtProfesores.setText("<html><span style='color:#1F2A22'>Profesores (Ctrl para varios)</span> <span style='color:#B23A33'>*</span></html>");
        lblEtProfesores.setName("lblEtTema"); // NOI18N
        colProfesores.add(lblEtProfesores, java.awt.BorderLayout.NORTH);

        spProfesores.setPreferredSize(new java.awt.Dimension(220, 112));

        lstProfesores.setSelectionMode(javax.swing.ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        spProfesores.setViewportView(lstProfesores);

        colProfesores.add(spProfesores, java.awt.BorderLayout.CENTER);

        formCard.add(colProfesores, java.awt.BorderLayout.EAST);

        norte.add(formCard, java.awt.BorderLayout.CENTER);

        hoja.add(norte, java.awt.BorderLayout.NORTH);

        cardTabla.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        cardTabla.setName("tarjetaTabla"); // NOI18N
        cardTabla.setLayout(new java.awt.BorderLayout(0, 10));

        barraTabla.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 10, 0));
        barraTabla.setOpaque(false);
        barraTabla.setLayout(new java.awt.BorderLayout(10, 0));

        lblHTabla.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblHTabla.setForeground(new java.awt.Color(31, 42, 34));
        lblHTabla.setText("Turnos y horarios programados");
        lblHTabla.setIconTextGap(10);
        lblHTabla.setName("lblNegSeccion"); // NOI18N
        barraTabla.add(lblHTabla, java.awt.BorderLayout.WEST);

        lblTotal.setForeground(new java.awt.Color(31, 42, 34));
        lblTotal.setText("0 horarios");
        lblTotal.setFondo(new java.awt.Color(232, 228, 218));
        barraTabla.add(lblTotal, java.awt.BorderLayout.EAST);

        cardTabla.add(barraTabla, java.awt.BorderLayout.NORTH);

        scrHorarios.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(221, 227, 217)));
        scrHorarios.setPreferredSize(new java.awt.Dimension(400, 260));

        tblHorarios.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Código", "Sede", "Deporte", "Categoría", "Días", "Horario", "Horas/sem", "Cupo", "Profesores", "Acciones"
            }
        ));
        tblHorarios.setName("tblHorarios"); // NOI18N
        scrHorarios.setViewportView(tblHorarios);

        cardTabla.add(scrHorarios, java.awt.BorderLayout.CENTER);

        pie.setOpaque(false);
        pie.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));

        btnNuevo.setBackground(new java.awt.Color(27, 101, 53));
        btnNuevo.setForeground(new java.awt.Color(255, 255, 255));
        btnNuevo.setText("+ Nuevo horario");
        btnNuevo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevoActionPerformed(evt);
            }
        });
        pie.add(btnNuevo);

        btnCopiar.setBackground(new java.awt.Color(250, 249, 245));
        btnCopiar.setForeground(new java.awt.Color(31, 42, 34));
        btnCopiar.setText("Copiar tabla");
        btnCopiar.setOpaque(false);
        btnCopiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCopiarActionPerformed(evt);
            }
        });
        pie.add(btnCopiar);

        btnExcel.setBackground(new java.awt.Color(250, 249, 245));
        btnExcel.setForeground(new java.awt.Color(143, 106, 28));
        btnExcel.setText("Exportar a Excel");
        btnExcel.setOpaque(false);
        btnExcel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExcelActionPerformed(evt);
            }
        });
        pie.add(btnExcel);

        cardTabla.add(pie, java.awt.BorderLayout.SOUTH);

        hoja.add(cardTabla, java.awt.BorderLayout.CENTER);

        contenedor.add(hoja, java.awt.BorderLayout.CENTER);

        scrHoja.setViewportView(contenedor);

        cuerpo.add(scrHoja, java.awt.BorderLayout.CENTER);

        fondo.add(cuerpo, java.awt.BorderLayout.CENTER);

        getContentPane().add(fondo, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnAddDepActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAddDepActionPerformed
        agregarDeporte();
    }//GEN-LAST:event_btnAddDepActionPerformed

    private void btnDelDepActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDelDepActionPerformed
        quitarDeporte();
    }//GEN-LAST:event_btnDelDepActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        guardarHorario();
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        limpiarHorario();
    }//GEN-LAST:event_btnCancelarActionPerformed

    private void btnNuevoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoActionPerformed
        limpiarHorario();
    }//GEN-LAST:event_btnNuevoActionPerformed

    private void btnCopiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCopiarActionPerformed
        Exportador.copiar(tblHorarios, this);
    }//GEN-LAST:event_btnCopiarActionPerformed

    private void btnExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExcelActionPerformed
        ExportadorXlsx.guardar(tblHorarios, this, "horarios");
    }//GEN-LAST:event_btnExcelActionPerformed

    private void configurarTabla() {
        Tema.tabla(tblHorarios, 40);
        Estilo.anchos(tblHorarios, 85, 115, 95, 95, 130, 105, 80, 95, 210, 90);
        // Categoría en cápsula dorada y Cupo en cápsula menta / crema / coral según lo lleno que esté
        tblHorarios.getColumnModel().getColumn(3).setCellRenderer(
                new Tema.InsigniaCelda(t -> new Color[]{Tema.CREMA, Tema.TEXTO_CREMA}));
        tblHorarios.getColumnModel().getColumn(7).setCellRenderer(new Tema.InsigniaCelda(Horarios::coloresCupo));
        CeldaAcciones.Proveedor prov = f -> new CeldaAcciones.Icono[]{
            CeldaAcciones.Icono.EDITAR, CeldaAcciones.Icono.ELIMINAR
        };
        tblHorarios.getColumnModel().getColumn(9).setCellRenderer(new CeldaAcciones(prov));
        CeldaAcciones.instalar(tblHorarios, 9, prov, (f, ic) -> {
            if (ic == CeldaAcciones.Icono.EDITAR) {
                editarFila(f);
            } else {
                quitarFila(f);
            }
        });
    }

    /** Colores (fondo, texto) de la cápsula de cupo "ocupados / máximo": lleno = coral, casi lleno = crema. */
    private static Color[] coloresCupo(String texto) {
        try {
            String[] p = texto.split("/");
            int ocupados = Integer.parseInt(p[0].trim());
            int maximo = Integer.parseInt(p[1].trim());
            if (maximo > 0 && ocupados >= maximo) {
                return new Color[]{Tema.CORAL, Tema.TEXTO_CORAL};
            }
            if (maximo > 0 && ocupados * 10 >= maximo * 8) {
                return new Color[]{Tema.CREMA, Tema.TEXTO_CREMA};
            }
        } catch (RuntimeException ex) {
            return new Color[]{Tema.ARENA, Tema.TEXTO};
        }
        return new Color[]{Tema.MENTA, Tema.VERDE};
    }

    private void agregarDeporte() {
        String nombre = txtDepNombre.getText().trim();
        String cod = txtDepCodigo.getText().trim().toUpperCase();
        if (nombre.isEmpty() || !cod.matches("[A-Z0-9]{3}")) {
            aviso("Escribe el nombre del deporte y un c\u00f3digo de 3 letras.");
            return;
        }
        if (DatosCompartidos.buscarDeporte("DEP-" + cod) != null) {
            aviso("Ya existe un deporte con el c\u00f3digo " + cod + ".");
            return;
        }
        for (Deporte d : DatosCompartidos.DEPORTES) {
            if (d.getNombre() != null && d.getNombre().trim().equalsIgnoreCase(nombre)) {
                aviso("Ya existe un deporte registrado con el nombre \"" + d.getNombre() + "\".");
                return;
            }
        }
        DatosCompartidos.DEPORTES.add(new Deporte("DEP-" + cod, nombre));
        txtDepNombre.setText("");
        txtDepCodigo.setText("");
        DatosCompartidos.notificarCambio();
    }

    private void quitarDeporte() {
        if (DatosCompartidos.DEPORTES.isEmpty()) {
            aviso("No hay deportes registrados para eliminar.");
            return;
        }
        JComboBox<Opcion> cmbSel = new JComboBox<>();
        Combos.llenar(cmbSel, opcionesDeportes(), Combos.clave(cmbDeporte));
        int r = com.cdtm.erp.ui.ModernDialog.option(this, cmbSel, "Selecciona el deporte a eliminar",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) {
            return;
        }
        String depId = Combos.clave(cmbSel);
        Deporte d = DatosCompartidos.buscarDeporte(depId);
        if (d == null) {
            return;
        }
        for (Horario h : DatosCompartidos.HORARIOS) {
            if (depId.equals(h.getDeporteId())) {
                aviso("No se puede eliminar \"" + d.getNombre() + "\": tiene horarios programados.");
                return;
            }
        }
        for (Alumno a : DatosCompartidos.ALUMNOS) {
            if (depId.equals(a.getDeporteId())) {
                aviso("No se puede eliminar \"" + d.getNombre() + "\": hay alumnos matriculados en este deporte.");
                return;
            }
        }
        if (com.cdtm.erp.ui.ModernDialog.option(this, "\u00bfEliminar definitivamente el deporte \"" + d.getNombre() + "\"?",
                "Quitar deporte", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            DatosCompartidos.DEPORTES.remove(d);
            DatosCompartidos.notificarCambio();
        }
    }

    private void limpiarHorario() {
        editHorarioId = null;
        lblCodigo.setText("C\u00f3digo: " + Correlativos.PENDIENTE);
        txtInicio.setHora("16:00");
        txtFin.setHora("18:00");
        txtCupo.setText("25");
        cmbDias.setSelectedIndex(0);
        lstProfesores.clearSelection();
        btnGuardar.setText("Guardar horario");
    }

    private void editarFila(int filaModelo) {
        if (filaModelo < 0 || filaModelo >= filas.size()) {
            return;
        }
        Horario h = filas.get(filaModelo);
        editHorarioId = h.getId();
        lblCodigo.setText("C\u00f3digo: " + h.getId());
        Combos.llenar(cmbSede, opcionesSedes(), h.getSedeId());
        Combos.llenar(cmbDeporte, opcionesDeportes(), h.getDeporteId());
        Combos.llenar(cmbCategoria, opcionesCategorias(), String.valueOf(h.getCategoria()));
        cmbDias.setSelectedItem(h.getDiasSemana());
        txtInicio.setHora(h.getHoraInicio());
        txtFin.setHora(h.getHoraFin());
        txtCupo.setText(String.valueOf(h.getCupoMaximo()));
        seleccionarProfesores(h.getProfesores());
        btnGuardar.setText("Guardar cambios");
    }

    private void quitarFila(int filaModelo) {
        if (filaModelo < 0 || filaModelo >= filas.size()) {
            return;
        }
        Horario hr = filas.get(filaModelo);
        for (Alumno a : DatosCompartidos.ALUMNOS) {
            if (hr.getId().equals(a.getHorarioId())) {
                aviso("No se puede quitar: hay alumnos asignados a este horario.");
                return;
            }
        }
        if (com.cdtm.erp.ui.ModernDialog.option(this, "\u00bfQuitar el horario " + hr.getId() + "?",
                "Horarios", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            DatosCompartidos.HORARIOS.remove(hr);
            limpiarHorario();
            DatosCompartidos.notificarCambio();
        }
    }

    private void guardarHorario() {
        String sede = Combos.clave(cmbSede);
        String dep = Combos.clave(cmbDeporte);
        String cat = Combos.clave(cmbCategoria);
        Object diasObj = cmbDias.getEditor().getItem();
        String dias = diasObj == null ? "" : diasObj.toString().trim();
        String ini = txtInicio.getHora();
        String fin = txtFin.getHora();
        int cupo = Formato.entero(txtCupo.getText());

        if (sede.isEmpty() || dep.isEmpty() || cat.isEmpty()) {
            aviso("Elige la sede, el deporte y la categor\u00eda.");
            return;
        }
        if (dias.isEmpty()) {
            aviso("Indica los d\u00edas de entrenamiento (ej. Lun - Mi\u00e9 - Vie).");
            return;
        }
        if (ini == null || fin == null || ini.compareTo(fin) >= 0) {
            aviso("Escribe una hora de inicio y fin v\u00e1lidas (fin debe ser mayor que inicio).");
            return;
        }
        if (cupo <= 0) {
            aviso("El cupo m\u00e1ximo debe ser mayor que cero.");
            return;
        }
        List<String> profes = new ArrayList<>();
        for (Opcion o : lstProfesores.getSelectedValuesList()) {
            profes.add(o.clave);
        }
        if (profes.isEmpty()) {
            aviso("Selecciona al menos un profesor.");
            return;
        }
        Horario candidato = new Horario(editHorarioId, sede, dep, Integer.parseInt(cat), ini, fin, profes, dias, cupo);
        for (String pid : profes) {
            com.cdtm.erp.model.Personal pers = DatosCompartidos.buscarPersonal(pid);
            String bloqueo = pers == null ? null : HorarioService.validarAsignacion(candidato,
                    DatosCompartidos.nombreDeporte(dep), pers, DatosCompartidos.HORARIOS, DatosCompartidos.CERTIFICACIONES);
            if (bloqueo != null) {
                aviso(bloqueo);
                return;
            }
        }
        if (editHorarioId == null) {
            Horario nuevo = new Horario("", sede, dep, Integer.parseInt(cat), ini, fin, profes, dias, cupo);
            if (DatosCompartidos.registrarHorario(nuevo)) {
                limpiarHorario();
                com.cdtm.erp.ui.ModernDialog.message(this, "Horario registrado con el c\u00f3digo " + nuevo.getId() + ".",
                        "Horarios", JOptionPane.INFORMATION_MESSAGE);
            }
            return;
        } else {
            Horario h = DatosCompartidos.buscarHorario(editHorarioId);
            if (h != null) {
                h.setSedeId(sede);
                h.setDeporteId(dep);
                h.setCategoria(Integer.parseInt(cat));
                h.setDiasSemana(dias);
                h.setHoraInicio(ini);
                h.setHoraFin(fin);
                h.setCupoMaximo(cupo);
                h.setProfesores(profes);
            }
        }
        limpiarHorario();
        DatosCompartidos.notificarCambio();
    }

    private void refrescar() {
        pnlCategorias.removeAll();
        for (int y : Categorias.lista()) {
            pnlCategorias.add(new Tema.PildoraLabel("CAT-" + y, Tema.MENTA, Tema.VERDE));
        }
        pnlCategorias.revalidate();
        pnlCategorias.repaint();

        StringBuilder dp = new StringBuilder("Registrados: ");
        for (int i = 0; i < DatosCompartidos.DEPORTES.size(); i++) {
            Deporte d = DatosCompartidos.DEPORTES.get(i);
            dp.append(i > 0 ? "  \u00b7  " : "").append(d.getNombre());
        }
        lblDeportes.setText(dp.toString());

        Combos.llenar(cmbSede, opcionesSedes(), Combos.clave(cmbSede));
        Combos.llenar(cmbDeporte, opcionesDeportes(), Combos.clave(cmbDeporte));
        Combos.llenar(cmbCategoria, opcionesCategorias(), Combos.clave(cmbCategoria));

        List<String> selActual = new ArrayList<>();
        for (Opcion o : lstProfesores.getSelectedValuesList()) {
            selActual.add(o.clave);
        }
        modeloProfes.clear();
        for (com.cdtm.erp.model.Personal p : DatosCompartidos.PERSONAL) {
            if (com.cdtm.erp.model.Personal.ROL_ENT.equals(p.getRol()) && p.isActivo()) {
                modeloProfes.addElement(new Opcion(p.getId(), p.getNombre()));
            }
        }
        seleccionarProfesores(selActual);

        filas.clear();
        filas.addAll(DatosCompartidos.HORARIOS);
        List<Object[]> r = new ArrayList<>();
        for (Horario hr : filas) {
            StringBuilder pr = new StringBuilder();
            if (hr.getProfesores() != null) {
                for (String id : hr.getProfesores()) {
                    pr.append(pr.length() == 0 ? "" : ", ").append(DatosCompartidos.nombrePersonal(id));
                }
            }
            int ocupados = DatosCompartidos.contarAlumnosEnHorario(hr.getId());
            r.add(new Object[]{
                hr.getId(),
                DatosCompartidos.nombreSede(hr.getSedeId()),
                DatosCompartidos.nombreDeporte(hr.getDeporteId()),
                "CAT-" + hr.getCategoria(),
                hr.getDiasSemana(),
                hr.getRango(),
                String.format(Locale.US, "%.1f h", hr.getHorasSemanales()),
                ocupados + " / " + hr.getCupoMaximo(),
                pr.toString(),
                ""
            });
        }
        modelo.setFilas(r);
        lblTotal.setText(filas.size() + (filas.size() == 1 ? " horario" : " horarios"));
    }

    private void seleccionarProfesores(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            lstProfesores.clearSelection();
            return;
        }
        List<Integer> idx = new ArrayList<>();
        for (int i = 0; i < modeloProfes.size(); i++) {
            if (ids.contains(modeloProfes.getElementAt(i).clave)) {
                idx.add(i);
            }
        }
        int[] arr = new int[idx.size()];
        for (int i = 0; i < arr.length; i++) {
            arr[i] = idx.get(i);
        }
        lstProfesores.setSelectedIndices(arr);
    }

    private List<Opcion> opcionesSedes() {
        List<Opcion> l = new ArrayList<>();
        for (Sede s : DatosCompartidos.SEDES) {
            if (s.isActiva() || (editHorarioId != null && s.getId().equals(Combos.clave(cmbSede)))) {
                l.add(new Opcion(s.getId(), s.getNombre()));
            }
        }
        return l;
    }

    private List<Opcion> opcionesDeportes() {
        List<Opcion> l = new ArrayList<>();
        for (Deporte d : DatosCompartidos.DEPORTES) {
            l.add(new Opcion(d.getId(), d.getNombre()));
        }
        return l;
    }

    private List<Opcion> opcionesCategorias() {
        List<Opcion> l = new ArrayList<>();
        for (int y : Categorias.lista()) {
            l.add(new Opcion(String.valueOf(y), Categorias.etiqueta(y)));
        }
        return l;
    }

    private void aviso(String m) {
        com.cdtm.erp.ui.ModernDialog.message(this, m, "Horarios y Categor\u00edas", JOptionPane.WARNING_MESSAGE);
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel barraForm;
    private javax.swing.JPanel barraInfo;
    private javax.swing.JPanel barraTabla;
    private javax.swing.JPanel barraTitulo;
    private javax.swing.JButton btnAddDep;
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnCopiar;
    private javax.swing.JButton btnDelDep;
    private javax.swing.JButton btnExcel;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnMenu;
    private javax.swing.JButton btnNuevo;
    private javax.swing.JButton btnSalir;
    private javax.swing.JPanel btnsForm;
    private javax.swing.JPanel camposIzq;
    private com.cdtm.erp.util.Tema.Tarjeta cardInfo;
    private com.cdtm.erp.util.Tema.Tarjeta cardTabla;
    private javax.swing.JPanel celdaBotones;
    private javax.swing.JComboBox<com.cdtm.erp.util.Opcion> cmbCategoria;
    private javax.swing.JComboBox<com.cdtm.erp.util.Opcion> cmbDeporte;
    private javax.swing.JComboBox<String> cmbDias;
    private javax.swing.JComboBox<com.cdtm.erp.util.Opcion> cmbSede;
    private javax.swing.JPanel colCategoria;
    private javax.swing.JPanel colCupo;
    private javax.swing.JPanel colDeporte;
    private javax.swing.JPanel colDias;
    private javax.swing.JPanel colFin;
    private javax.swing.JPanel colInicio;
    private javax.swing.JPanel colProfesores;
    private javax.swing.JPanel colSede;
    private com.cdtm.erp.util.Tema.HojaScroll contenedor;
    private javax.swing.JPanel cuerpo;
    private javax.swing.JPanel cuerpoInfo;
    private javax.swing.JPanel filaDeportes;
    private javax.swing.JPanel fondo;
    private com.cdtm.erp.util.Tema.Tarjeta formCard;
    private javax.swing.JPanel hoja;
    private com.cdtm.erp.util.Tema.PildoraLabel lblCodigo;
    private com.cdtm.erp.util.Tema.PildoraLabel lblDeportes;
    private javax.swing.JLabel lblEtCategoria;
    private javax.swing.JLabel lblEtCodDep;
    private javax.swing.JLabel lblEtCupo;
    private javax.swing.JLabel lblEtDeporte;
    private javax.swing.JLabel lblEtDias;
    private javax.swing.JLabel lblEtFin;
    private javax.swing.JLabel lblEtInicio;
    private javax.swing.JLabel lblEtNuevoDep;
    private javax.swing.JLabel lblEtProfesores;
    private javax.swing.JLabel lblEtSede;
    private javax.swing.JLabel lblHForm;
    private javax.swing.JLabel lblHInfo;
    private javax.swing.JLabel lblHTabla;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblTitulo;
    private com.cdtm.erp.util.Tema.PildoraLabel lblTotal;
    private javax.swing.JLabel lblUsuario;
    private javax.swing.JList<com.cdtm.erp.util.Opcion> lstProfesores;
    private javax.swing.JPanel norte;
    private javax.swing.JPanel pDep;
    private javax.swing.JPanel pie;
    private javax.swing.JPanel pildoraCodigo;
    private javax.swing.JPanel pildoraDep;
    private javax.swing.JPanel pnlCabecera;
    private javax.swing.JPanel pnlCabeceraDer;
    private javax.swing.JPanel pnlCategorias;
    private javax.swing.JScrollPane scrHoja;
    private javax.swing.JScrollPane scrHorarios;
    private javax.swing.JScrollPane spProfesores;
    private javax.swing.JTable tblHorarios;
    private com.cdtm.erp.util.Campo txtCupo;
    private com.cdtm.erp.util.Campo txtDepCodigo;
    private com.cdtm.erp.util.Campo txtDepNombre;
    private com.cdtm.erp.util.CampoHora txtFin;
    private com.cdtm.erp.util.CampoHora txtInicio;
    // End of variables declaration//GEN-END:variables
}