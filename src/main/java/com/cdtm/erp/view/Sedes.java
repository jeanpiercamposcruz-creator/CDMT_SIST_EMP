package com.cdtm.erp.view;

import com.cdtm.erp.util.*;
import com.cdtm.erp.dao.ContratoSolapadoException;
import com.cdtm.erp.dao.Correlativos;
import com.cdtm.erp.service.DatosCompartidos;
import com.cdtm.erp.model.Alumno;
import com.cdtm.erp.model.CentroCosto;
import com.cdtm.erp.model.ContratoAlquiler;
import com.cdtm.erp.model.Horario;
import com.cdtm.erp.model.Sede;

/**
 * Gestión de sedes, contratos de alquiler y centros de costo.
 *
 * Formulario NetBeans (JFrame Form): diseño en la pestaña Design ({@code Sedes.form}) y lógica en la pestaña Source.
 */
public class Sedes extends javax.swing.JFrame {

    private ModeloSoloLectura modSedes;
    private ModeloSoloLectura modContratos;
    private ModeloSoloLectura modCentros;
    private final java.util.List<Sede> sedesVisibles = new java.util.ArrayList<>();
    private final java.util.List<ContratoAlquiler> contratosVisibles = new java.util.ArrayList<>();
    private final java.util.List<CentroCosto> centrosVisibles = new java.util.ArrayList<>();
    private String editandoSede;
    private Integer editandoContrato;
    private String editandoCentro;
    private String filtroEstado = "";
    private String filtroCentro = "";
    private boolean cargando;

    public Sedes() {
        initComponents();
        txtCodigo.mayusculas(3);
        txtContacto.digitos(9);
        // Detalles que el diseñador no puede representar: iconos SVG generados.
        lblTitulo.setIcon(Tema.icono("sedes", 26, Tema.VERDE));
        for (javax.swing.JLabel l : new javax.swing.JLabel[]{lblHDatos, lblHResumen, lblHTabla}) {
            l.setIcon(Tema.marcaSeccion(Tema.DORADO));
            l.putClientProperty("tema.fuente", Estilo.negrita(15f));
        }
        // Las otras dos pestañas se arman aquí: el control de píldoras no es un JTabbedPane y el diseñador solo
        // puede mostrar una a la vez, así que en Design se ve la primera, que es la que aparece al abrir.
        construirTabContratos();
        construirTabCentros();
        tabs = new Tema.Pestanas();
        tabs.setName("tabs");
        pnlContenido.remove(pnlTabSedes);
        tabs.addTab("Sedes", Tema.envolverEnScroll(pnlTabSedes));
        tabs.addTab("Contratos de Alquiler", Tema.envolverEnScroll(pnlTabContratos));
        tabs.addTab("Centros de Costo", Tema.envolverEnScroll(pnlTabCentros));
        pnlContenido.add(tabs, java.awt.BorderLayout.CENTER);

        modSedes = new ModeloSoloLectura("Código", "Sede", "Centro de costo", "Dirección", "Contacto",
                "Costo de alquiler", "Estado", "Acciones");
        tblSedes.setModel(modSedes);
        modContratos = new ModeloSoloLectura("Sede", "Inicio", "Fin", "Monto mensual", "Arrendador", "Estado",
                "Observaciones", "Acciones");
        tblContratos.setModel(modContratos);
        modCentros = new ModeloSoloLectura("C\u00f3digo", "Nombre", "Descripci\u00f3n", "Sedes asignadas", "Estado");
        tblCentros.setModel(modCentros);
        Marco.instalar(this, btnMenu, btnSalir, lblLogo, lblUsuario, this::refrescar);
        // Marco.instalar aplica el estilo antiguo a todo el árbol: aquí se impone la paleta cálida.
        Tema.pulir(getContentPane());
        Tema.tabla(tblSedes, 40);
        Tema.tabla(tblContratos, 40);
        Tema.tabla(tblCentros, 40);
        Estilo.anchos(tblSedes, 80, 120, 125, 170, 110, 135, 115, 125);
        Estilo.anchos(tblContratos, 120, 90, 90, 120, 150, 115, 200, 90);
        Estilo.anchos(tblCentros, 90, 180, 330, 150, 150);
        tblSedes.getColumnModel().getColumn(6).setCellRenderer(new Tema.InsigniaCelda());
        tblContratos.getColumnModel().getColumn(5).setCellRenderer(new Tema.InsigniaCelda());
        tblCentros.getColumnModel().getColumn(4).setCellRenderer(new Tema.InsigniaCelda());
        CeldaAcciones.Proveedor acciones = fila -> new CeldaAcciones.Icono[]{CeldaAcciones.Icono.EDITAR,
            CeldaAcciones.Icono.DOCUMENTO,
            sedesVisibles.get(fila).isActiva() ? CeldaAcciones.Icono.BLOQUEAR : CeldaAcciones.Icono.ACTIVAR};
        tblSedes.getColumnModel().getColumn(7).setCellRenderer(new CeldaAcciones(acciones));
        CeldaAcciones.instalar(tblSedes, 7, acciones, (fila, icono) -> {
            Sede s = sedesVisibles.get(fila);
            if (icono == CeldaAcciones.Icono.EDITAR) {
                cargarSede(s);
            } else if (icono == CeldaAcciones.Icono.DOCUMENTO) {
                abrirPdfContrato(s);
            } else {
                alternarEstadoSede(s);
            }
        });
        CeldaAcciones.Proveedor accionesContrato = fila -> new CeldaAcciones.Icono[]{CeldaAcciones.Icono.DOCUMENTO};
        tblContratos.getColumnModel().getColumn(7).setCellRenderer(new CeldaAcciones(accionesContrato));
        CeldaAcciones.instalar(tblContratos, 7, accionesContrato, (fila, icono) -> {
            if (fila >= 0 && fila < contratosVisibles.size()) {
                AccionesPdf.contrato(this, contratosVisibles.get(fila));
            }
        });
        tblContratos.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    ContratoAlquiler c = contratoSeleccionado();
                    if (c != null) {
                        AccionesPdf.contrato(Sedes.this, c);
                    }
                }
            }
        });
        txtBuscar.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                llenarTablaSedes();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                llenarTablaSedes();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                llenarTablaSedes();
            }
        });
        tblSedes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                Sede s = sedeSeleccionada();
                actualizarResumen(s);
                btnDesactivar.setText(s != null && !s.isActiva() ? "Activar" : "Desactivar");
            }
        });
        cmbCFiltro.addActionListener(e -> {
            if (!cargando) {
                llenarTablaContratos();
            }
        });
        limpiarSede();
        limpiarContrato();
        limpiarCentro();
        setSize(1300, 840);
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
        pnlContenido = new javax.swing.JPanel();
        norte = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        pnlTabSedes = new javax.swing.JPanel();
        arriba = new javax.swing.JPanel();
        pnlTarjetaDatos = new com.cdtm.erp.util.Tema.Tarjeta();
        lblHDatos = new javax.swing.JLabel();
        colCodigo = new javax.swing.JPanel();
        lblEtCodigo = new javax.swing.JLabel();
        txtCodigo = new com.cdtm.erp.util.Campo();
        colNombre = new javax.swing.JPanel();
        lblEtNombre = new javax.swing.JLabel();
        txtNombre = new javax.swing.JTextField();
        colDireccion = new javax.swing.JPanel();
        lblEtDireccion = new javax.swing.JLabel();
        txtDireccion = new javax.swing.JTextField();
        colContacto = new javax.swing.JPanel();
        lblEtContacto = new javax.swing.JLabel();
        txtContacto = new com.cdtm.erp.util.Campo();
        colCentro = new javax.swing.JPanel();
        lblEtCentro = new javax.swing.JLabel();
        cmbCentro = new javax.swing.JComboBox<>();
        colEstado = new javax.swing.JPanel();
        lblEtEstado = new javax.swing.JLabel();
        cmbEstado = new javax.swing.JComboBox<>();
        filaBotonesDatos = new javax.swing.JPanel();
        btnGuardar = new javax.swing.JButton();
        btnCancelar = new javax.swing.JButton();
        pnlTarjetaResumen = new com.cdtm.erp.util.Tema.Tarjeta();
        lblHResumen = new javax.swing.JLabel();
        lblEtCostoV = new javax.swing.JLabel();
        lblGrandeCosto = new javax.swing.JLabel();
        lblEtVig = new javax.swing.JLabel();
        lblNegVigencia = new javax.swing.JLabel();
        btnVerContrato = new javax.swing.JButton();
        pnlTarjetaTabla = new com.cdtm.erp.util.Tema.Tarjeta();
        cabTabla = new javax.swing.JPanel();
        lblHTabla = new javax.swing.JLabel();
        herramientas = new javax.swing.JPanel();
        txtBuscar = new javax.swing.JTextField();
        btnFiltros = new javax.swing.JButton();
        scrSedes = new javax.swing.JScrollPane();
        tblSedes = new javax.swing.JTable();
        pieTabla = new javax.swing.JPanel();
        filaBotonesTabla = new javax.swing.JPanel();
        btnNuevo = new javax.swing.JButton();
        btnModificar = new javax.swing.JButton();
        btnDesactivar = new javax.swing.JButton();
        btnExportar = new javax.swing.JButton();
        lblNegTotal = new com.cdtm.erp.util.Tema.PildoraLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        setTitle("ERP · Consorcio Deportivo Madrid Trujillo — Gestión de Sedes y Centros de Costo");
        setMinimumSize(new java.awt.Dimension(1100, 680));

        fondo.setBackground(new java.awt.Color(243, 240, 232));
        fondo.setName("fondo"); // NOI18N
        fondo.setLayout(new java.awt.BorderLayout());

        pnlCabecera.setBackground(new java.awt.Color(250, 249, 245));
        pnlCabecera.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 2, 0, new java.awt.Color(221, 194, 136)), javax.swing.BorderFactory.createEmptyBorder(8, 18, 8, 18)));
        pnlCabecera.setName("pnlCabeceraTema"); // NOI18N
        pnlCabecera.setLayout(new java.awt.BorderLayout(12, 0));

        lblLogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/logo_cabecera.png"))); // NOI18N
        lblLogo.setName("lblLogo"); // NOI18N
        pnlCabecera.add(lblLogo, java.awt.BorderLayout.WEST);

        pnlCabeceraDer.setOpaque(false);
        pnlCabeceraDer.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 4));

        lblUsuario.setForeground(new java.awt.Color(107, 111, 99));
        lblUsuario.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblUsuario.setText("usuario · ADM");
        lblUsuario.setName("lblUsuario"); // NOI18N
        pnlCabeceraDer.add(lblUsuario);

        btnMenu.setBackground(new java.awt.Color(250, 249, 245));
        btnMenu.setForeground(new java.awt.Color(27, 101, 53));
        btnMenu.setText("← Menú");
        btnMenu.setName("btnMenu"); // NOI18N
        btnMenu.setOpaque(false);
        btnMenu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMenuActionPerformed(evt);
            }
        });
        pnlCabeceraDer.add(btnMenu);

        btnSalir.setBackground(new java.awt.Color(250, 249, 245));
        btnSalir.setForeground(new java.awt.Color(27, 101, 53));
        btnSalir.setText("Salir");
        btnSalir.setName("btnSalir"); // NOI18N
        btnSalir.setOpaque(false);
        btnSalir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSalirActionPerformed(evt);
            }
        });
        pnlCabeceraDer.add(btnSalir);

        pnlCabecera.add(pnlCabeceraDer, java.awt.BorderLayout.EAST);

        fondo.add(pnlCabecera, java.awt.BorderLayout.NORTH);

        pnlContenido.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 22, 0, 22));
        pnlContenido.setName("pnlContenido"); // NOI18N
        pnlContenido.setOpaque(false);
        pnlContenido.setLayout(new java.awt.BorderLayout(0, 12));

        norte.setBorder(javax.swing.BorderFactory.createEmptyBorder(2, 0, 0, 0));
        norte.setOpaque(false);
        norte.setLayout(new java.awt.BorderLayout());

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(31, 42, 34));
        lblTitulo.setText("Gestión de Sedes y Centros de Costo");
        lblTitulo.setIconTextGap(12);
        lblTitulo.setName("lblTitulo"); // NOI18N
        norte.add(lblTitulo, java.awt.BorderLayout.CENTER);

        pnlContenido.add(norte, java.awt.BorderLayout.NORTH);

        pnlTabSedes.setName("pnlTabSedes"); // NOI18N
        pnlTabSedes.setOpaque(false);
        pnlTabSedes.setLayout(new java.awt.BorderLayout(0, 14));

        arriba.setOpaque(false);
        arriba.setLayout(new java.awt.BorderLayout(14, 0));

        pnlTarjetaDatos.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 16, 18));
        pnlTarjetaDatos.setName("tarjetaDatos"); // NOI18N
        pnlTarjetaDatos.setLayout(new java.awt.GridBagLayout());

        lblHDatos.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblHDatos.setForeground(new java.awt.Color(31, 42, 34));
        lblHDatos.setText("Datos de la sede");
        lblHDatos.setIconTextGap(10);
        lblHDatos.setName("lblNegSeccion"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 10, 0);
        pnlTarjetaDatos.add(lblHDatos, gridBagConstraints);

        colCodigo.setOpaque(false);
        colCodigo.setLayout(new java.awt.BorderLayout(0, 4));

        lblEtCodigo.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtCodigo.setForeground(new java.awt.Color(107, 111, 99));
        lblEtCodigo.setText("<html>Código de sede <font color=\"#B23A33\">*</font></html>");
        lblEtCodigo.setName("lblEtTema"); // NOI18N
        colCodigo.add(lblEtCodigo, java.awt.BorderLayout.NORTH);

        txtCodigo.setName("txtCodigo"); // NOI18N
        txtCodigo.setPreferredSize(new java.awt.Dimension(60, 36));
        colCodigo.add(txtCodigo, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 0.8;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 14);
        pnlTarjetaDatos.add(colCodigo, gridBagConstraints);

        colNombre.setOpaque(false);
        colNombre.setLayout(new java.awt.BorderLayout(0, 4));

        lblEtNombre.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtNombre.setForeground(new java.awt.Color(107, 111, 99));
        lblEtNombre.setText("<html>Nombre de la sede <font color=\"#B23A33\">*</font></html>");
        lblEtNombre.setName("lblEtTema"); // NOI18N
        colNombre.add(lblEtNombre, java.awt.BorderLayout.NORTH);

        txtNombre.setName("txtNombre"); // NOI18N
        txtNombre.setPreferredSize(new java.awt.Dimension(60, 36));
        colNombre.add(txtNombre, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.3;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 14);
        pnlTarjetaDatos.add(colNombre, gridBagConstraints);

        colDireccion.setOpaque(false);
        colDireccion.setLayout(new java.awt.BorderLayout(0, 4));

        lblEtDireccion.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtDireccion.setForeground(new java.awt.Color(107, 111, 99));
        lblEtDireccion.setText("<html>Dirección <font color=\"#B23A33\">*</font></html>");
        lblEtDireccion.setName("lblEtTema"); // NOI18N
        colDireccion.add(lblEtDireccion, java.awt.BorderLayout.NORTH);

        txtDireccion.setName("txtDireccion"); // NOI18N
        txtDireccion.setPreferredSize(new java.awt.Dimension(60, 36));
        colDireccion.add(txtDireccion, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.7;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlTarjetaDatos.add(colDireccion, gridBagConstraints);

        colContacto.setOpaque(false);
        colContacto.setLayout(new java.awt.BorderLayout(0, 4));

        lblEtContacto.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtContacto.setForeground(new java.awt.Color(107, 111, 99));
        lblEtContacto.setText("<html>Contacto <font color=\"#B23A33\">*</font></html>");
        lblEtContacto.setName("lblEtTema"); // NOI18N
        colContacto.add(lblEtContacto, java.awt.BorderLayout.NORTH);

        txtContacto.setName("txtContacto"); // NOI18N
        txtContacto.setPreferredSize(new java.awt.Dimension(60, 36));
        colContacto.add(txtContacto, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 0.8;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 14);
        pnlTarjetaDatos.add(colContacto, gridBagConstraints);

        colCentro.setOpaque(false);
        colCentro.setLayout(new java.awt.BorderLayout(0, 4));

        lblEtCentro.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtCentro.setForeground(new java.awt.Color(107, 111, 99));
        lblEtCentro.setText("<html>Centro de costo <font color=\"#B23A33\">*</font></html>");
        lblEtCentro.setName("lblEtTema"); // NOI18N
        colCentro.add(lblEtCentro, java.awt.BorderLayout.NORTH);

        cmbCentro.setName("cmbCentro"); // NOI18N
        cmbCentro.setPreferredSize(new java.awt.Dimension(60, 36));
        colCentro.add(cmbCentro, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.3;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 14);
        pnlTarjetaDatos.add(colCentro, gridBagConstraints);

        colEstado.setOpaque(false);
        colEstado.setLayout(new java.awt.BorderLayout(0, 4));

        lblEtEstado.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtEstado.setForeground(new java.awt.Color(107, 111, 99));
        lblEtEstado.setText("<html>Estado <font color=\"#B23A33\">*</font></html>");
        lblEtEstado.setName("lblEtTema"); // NOI18N
        colEstado.add(lblEtEstado, java.awt.BorderLayout.NORTH);

        cmbEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Activa", "Inactiva" }));
        cmbEstado.setName("cmbEstado"); // NOI18N
        cmbEstado.setPreferredSize(new java.awt.Dimension(60, 36));
        colEstado.add(cmbEstado, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.7;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlTarjetaDatos.add(colEstado, gridBagConstraints);

        filaBotonesDatos.setOpaque(false);
        filaBotonesDatos.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

        btnGuardar.setBackground(new java.awt.Color(27, 101, 53));
        btnGuardar.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardar.setText("Guardar sede");
        btnGuardar.setName("btnGuardar"); // NOI18N
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });
        filaBotonesDatos.add(btnGuardar);

        btnCancelar.setBackground(new java.awt.Color(250, 249, 245));
        btnCancelar.setForeground(new java.awt.Color(27, 101, 53));
        btnCancelar.setText("Cancelar");
        btnCancelar.setName("btnCancelar"); // NOI18N
        btnCancelar.setOpaque(false);
        btnCancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelarActionPerformed(evt);
            }
        });
        filaBotonesDatos.add(btnCancelar);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(6, 0, 0, 0);
        pnlTarjetaDatos.add(filaBotonesDatos, gridBagConstraints);

        arriba.add(pnlTarjetaDatos, java.awt.BorderLayout.CENTER);

        pnlTarjetaResumen.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 16, 18));
        pnlTarjetaResumen.setName("tarjetaResumen"); // NOI18N
        pnlTarjetaResumen.setPreferredSize(new java.awt.Dimension(350, 200));
        pnlTarjetaResumen.setLayout(new java.awt.GridBagLayout());

        lblHResumen.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblHResumen.setForeground(new java.awt.Color(31, 42, 34));
        lblHResumen.setText("Contrato de alquiler");
        lblHResumen.setIconTextGap(10);
        lblHResumen.setName("lblNegSeccion"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlTarjetaResumen.add(lblHResumen, gridBagConstraints);

        lblEtCostoV.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtCostoV.setForeground(new java.awt.Color(107, 111, 99));
        lblEtCostoV.setText("Costo de alquiler vigente");
        lblEtCostoV.setName("lblEtCostoV"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlTarjetaResumen.add(lblEtCostoV, gridBagConstraints);

        lblGrandeCosto.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblGrandeCosto.setForeground(new java.awt.Color(27, 101, 53));
        lblGrandeCosto.setText("—");
        lblGrandeCosto.setName("lblGrandeCosto"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 10, 0);
        pnlTarjetaResumen.add(lblGrandeCosto, gridBagConstraints);

        lblEtVig.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtVig.setForeground(new java.awt.Color(107, 111, 99));
        lblEtVig.setText("Vigencia del contrato");
        lblEtVig.setName("lblEtVig"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlTarjetaResumen.add(lblEtVig, gridBagConstraints);

        lblNegVigencia.setForeground(new java.awt.Color(31, 42, 34));
        lblNegVigencia.setText("—");
        lblNegVigencia.setName("lblNegVigencia"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlTarjetaResumen.add(lblNegVigencia, gridBagConstraints);

        btnVerContrato.setBackground(new java.awt.Color(250, 249, 245));
        btnVerContrato.setForeground(new java.awt.Color(143, 106, 28));
        btnVerContrato.setText("Ver contrato");
        btnVerContrato.setName("btnVerContrato"); // NOI18N
        btnVerContrato.setOpaque(false);
        btnVerContrato.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVerContratoActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.SOUTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        pnlTarjetaResumen.add(btnVerContrato, gridBagConstraints);

        arriba.add(pnlTarjetaResumen, java.awt.BorderLayout.EAST);

        pnlTabSedes.add(arriba, java.awt.BorderLayout.NORTH);

        pnlTarjetaTabla.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        pnlTarjetaTabla.setName("tarjetaTabla"); // NOI18N
        pnlTarjetaTabla.setLayout(new java.awt.BorderLayout(0, 10));

        cabTabla.setOpaque(false);
        cabTabla.setLayout(new java.awt.BorderLayout(10, 0));

        lblHTabla.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblHTabla.setForeground(new java.awt.Color(31, 42, 34));
        lblHTabla.setText("Sedes registradas");
        lblHTabla.setIconTextGap(10);
        lblHTabla.setName("lblNegSeccion"); // NOI18N
        cabTabla.add(lblHTabla, java.awt.BorderLayout.WEST);

        herramientas.setOpaque(false);
        herramientas.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));

        txtBuscar.setToolTipText("Busca por código, nombre o dirección mientras escribes");
        txtBuscar.setName("txtBuscar"); // NOI18N
        txtBuscar.setPreferredSize(new java.awt.Dimension(260, 36));
        herramientas.add(txtBuscar);

        btnFiltros.setBackground(new java.awt.Color(250, 249, 245));
        btnFiltros.setForeground(new java.awt.Color(27, 101, 53));
        btnFiltros.setText("Filtros");
        btnFiltros.setName("btnFiltros"); // NOI18N
        btnFiltros.setOpaque(false);
        btnFiltros.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFiltrosActionPerformed(evt);
            }
        });
        herramientas.add(btnFiltros);

        cabTabla.add(herramientas, java.awt.BorderLayout.EAST);

        pnlTarjetaTabla.add(cabTabla, java.awt.BorderLayout.NORTH);

        scrSedes.setPreferredSize(new java.awt.Dimension(400, 300));

        tblSedes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Código", "Sede", "Centro de costo", "Dirección", "Contacto", "Costo de alquiler", "Estado", "Acciones"
            }
        ));
        tblSedes.setName("tblSedes"); // NOI18N
        scrSedes.setViewportView(tblSedes);

        pnlTarjetaTabla.add(scrSedes, java.awt.BorderLayout.CENTER);

        pieTabla.setOpaque(false);
        pieTabla.setLayout(new java.awt.BorderLayout(10, 0));

        filaBotonesTabla.setOpaque(false);
        filaBotonesTabla.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

        btnNuevo.setBackground(new java.awt.Color(27, 101, 53));
        btnNuevo.setForeground(new java.awt.Color(255, 255, 255));
        btnNuevo.setText("+ Nuevo");
        btnNuevo.setName("btnNuevo"); // NOI18N
        btnNuevo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevoActionPerformed(evt);
            }
        });
        filaBotonesTabla.add(btnNuevo);

        btnModificar.setBackground(new java.awt.Color(250, 249, 245));
        btnModificar.setForeground(new java.awt.Color(27, 101, 53));
        btnModificar.setText("Modificar");
        btnModificar.setName("btnModificar"); // NOI18N
        btnModificar.setOpaque(false);
        btnModificar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnModificarActionPerformed(evt);
            }
        });
        filaBotonesTabla.add(btnModificar);

        btnDesactivar.setBackground(new java.awt.Color(250, 249, 245));
        btnDesactivar.setForeground(new java.awt.Color(178, 58, 51));
        btnDesactivar.setText("Desactivar");
        btnDesactivar.setName("btnDesactivar"); // NOI18N
        btnDesactivar.setOpaque(false);
        btnDesactivar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDesactivarActionPerformed(evt);
            }
        });
        filaBotonesTabla.add(btnDesactivar);

        btnExportar.setBackground(new java.awt.Color(250, 249, 245));
        btnExportar.setForeground(new java.awt.Color(143, 106, 28));
        btnExportar.setText("Exportar a Excel");
        btnExportar.setName("btnExportar"); // NOI18N
        btnExportar.setOpaque(false);
        btnExportar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportarActionPerformed(evt);
            }
        });
        filaBotonesTabla.add(btnExportar);

        pieTabla.add(filaBotonesTabla, java.awt.BorderLayout.WEST);

        lblNegTotal.setForeground(new java.awt.Color(27, 101, 53));
        lblNegTotal.setText("Total de alquileres activos: S/ 0.00 / mes");
        lblNegTotal.setFondo(new java.awt.Color(227, 239, 231));
        pieTabla.add(lblNegTotal, java.awt.BorderLayout.EAST);

        pnlTarjetaTabla.add(pieTabla, java.awt.BorderLayout.SOUTH);

        pnlTabSedes.add(pnlTarjetaTabla, java.awt.BorderLayout.CENTER);

        pnlContenido.add(pnlTabSedes, java.awt.BorderLayout.CENTER);

        fondo.add(pnlContenido, java.awt.BorderLayout.CENTER);

        getContentPane().add(fondo, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    // ------------------------------------------------------------------ pestaña Contratos de Alquiler

    private void construirTabContratos() {
        lblHCForm = Tema.tituloSeccion("Datos del contrato");
        lblEtCSede = etiquetaObligatoria("Sede", true);
        cmbCSede = new javax.swing.JComboBox<>();
        cmbCSede.setName("cmbCSede");
        lblEtCInicio = etiquetaObligatoria("Inicio de vigencia", true);
        txtCInicio = new com.cdtm.erp.util.CampoFecha();
        txtCInicio.setName("txtCInicio");
        lblEtCFin = etiquetaObligatoria("Fin de vigencia", true);
        txtCFin = new com.cdtm.erp.util.CampoFecha();
        txtCFin.setName("txtCFin");
        lblEtCMonto = etiquetaObligatoria("Monto mensual (S/)", true);
        txtCMonto = new com.cdtm.erp.util.Campo().decimal();
        txtCMonto.setName("txtCMonto");
        lblEtCArrendador = etiquetaObligatoria("Arrendador / propietario", false);
        txtCArrendador = new com.cdtm.erp.util.Campo();
        txtCArrendador.setName("txtCArrendador");
        lblEtCObs = etiquetaObligatoria("Observaciones", false);
        txtCObs = new com.cdtm.erp.util.Campo();
        txtCObs.setName("txtCObs");
        btnCGuardar = Tema.botonRelleno("Guardar contrato", Tema.VERDE);
        btnCGuardar.setName("btnCGuardar");
        btnCGuardar.addActionListener(this::btnCGuardarActionPerformed);
        btnCCancelar = Tema.botonContorno("Cancelar", Tema.VERDE);
        btnCCancelar.setName("btnCCancelar");
        btnCCancelar.addActionListener(this::btnCCancelarActionPerformed);

        pnlTarjetaCForm = new Tema.Tarjeta(new java.awt.GridBagLayout());
        pnlTarjetaCForm.setName("tarjetaCForm");
        pnlTarjetaCForm.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 16, 18));
        java.awt.GridBagConstraints g = new java.awt.GridBagConstraints();
        g.fill = java.awt.GridBagConstraints.HORIZONTAL;
        g.anchor = java.awt.GridBagConstraints.NORTHWEST;
        g.gridx = 0;
        g.gridy = 0;
        g.gridwidth = 3;
        g.weightx = 1;
        g.insets = new java.awt.Insets(0, 0, 10, 0);
        pnlTarjetaCForm.add(lblHCForm, g);
        g.gridwidth = 1;
        javax.swing.JLabel[] et1 = {lblEtCSede, lblEtCInicio, lblEtCFin};
        javax.swing.JComponent[] cp1 = {cmbCSede, txtCInicio, txtCFin};
        javax.swing.JLabel[] et2 = {lblEtCMonto, lblEtCArrendador, lblEtCObs};
        javax.swing.JComponent[] cp2 = {txtCMonto, txtCArrendador, txtCObs};
        double[] pesos = {1.2, 1, 1};
        double[] pesos2 = {1.2, 1, 1};
        for (int i = 0; i < 3; i++) {
            g.weightx = pesos[i];
            g.insets = new java.awt.Insets(0, 0, 8, i == 2 ? 0 : 14);
            g.gridx = i;
            g.gridy = 1;
            pnlTarjetaCForm.add(campo(et1[i], cp1[i]), g);
            g.weightx = pesos2[i];
            g.gridy = 2;
            pnlTarjetaCForm.add(campo(et2[i], cp2[i]), g);
        }
        g.gridx = 0;
        g.gridy = 3;
        g.gridwidth = 3;
        g.weightx = 1;
        g.insets = new java.awt.Insets(6, 0, 0, 0);
        pnlTarjetaCForm.add(filaBotones(btnCGuardar, btnCCancelar), g);

        lblHCTabla = Tema.tituloSeccion("Contratos de alquiler");
        cmbCFiltro = new javax.swing.JComboBox<>();
        cmbCFiltro.setName("cmbCFiltro");
        cmbCFiltro.setPreferredSize(new java.awt.Dimension(240, 36));
        tblContratos = new javax.swing.JTable();
        tblContratos.setName("tblContratos");
        scrContratos = new javax.swing.JScrollPane(tblContratos);
        scrContratos.setPreferredSize(new java.awt.Dimension(400, 280));
        btnCModificar = Tema.botonContorno("Modificar", Tema.VERDE);
        btnCModificar.setName("btnCModificar");
        btnCModificar.addActionListener(this::btnCModificarActionPerformed);
        btnCRescindir = Tema.botonContorno("Rescindir", Tema.TEXTO_CORAL);
        btnCRescindir.setName("btnCRescindir");
        btnCRescindir.addActionListener(this::btnCRescindirActionPerformed);
        btnCEliminar = Tema.botonContorno("Eliminar", Tema.TEXTO_CORAL);
        btnCEliminar.setName("btnCEliminar");
        btnCEliminar.addActionListener(this::btnCEliminarActionPerformed);
        btnCExportar = Tema.botonContorno("Exportar a Excel", Tema.DORADO_OSC);
        btnCExportar.setName("btnCExportar");
        btnCExportar.addActionListener(this::btnCExportarActionPerformed);
        btnCPdf = Tema.botonContorno("Contrato PDF", Tema.VERDE);
        btnCPdf.setName("btnCPdf");
        btnCPdf.setToolTipText("Contrato de Alquiler en PDF del contrato seleccionado");
        btnCPdf.addActionListener(e -> {
            ContratoAlquiler c = contratoSeleccionado();
            if (c == null) {
                aviso("Selecciona un contrato de la tabla.");
                return;
            }
            AccionesPdf.contrato(this, c);
        });
        lblNegCResumen = new Tema.PildoraLabel("Contratos vigentes: 0", Tema.MENTA, Tema.VERDE);

        javax.swing.JPanel herramientas = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
        herramientas.setOpaque(false);
        herramientas.add(cmbCFiltro);
        pnlTarjetaCTabla = tarjetaTabla(lblHCTabla, herramientas, scrContratos,
                filaBotones(btnCModificar, btnCRescindir, btnCEliminar, btnCPdf, btnCExportar), lblNegCResumen);

        pnlTabContratos = new javax.swing.JPanel(new java.awt.BorderLayout(0, 14));
        pnlTabContratos.setName("pnlTabContratos");
        pnlTabContratos.setOpaque(false);
        pnlTabContratos.add(pnlTarjetaCForm, java.awt.BorderLayout.NORTH);
        pnlTabContratos.add(pnlTarjetaCTabla, java.awt.BorderLayout.CENTER);
    }

    // ------------------------------------------------------------------ pestaña Centros de Costo

    private void construirTabCentros() {
        lblHCcForm = Tema.tituloSeccion("Datos del centro de costo");
        lblEtCcCodigo = etiquetaObligatoria("Código", true);
        txtCcCodigo = new com.cdtm.erp.util.Campo().longitud(6);
        txtCcCodigo.setName("txtCcCodigo");
        lblEtCcNombre = etiquetaObligatoria("Nombre", true);
        txtCcNombre = new javax.swing.JTextField();
        txtCcNombre.setName("txtCcNombre");
        lblEtCcDesc = etiquetaObligatoria("Descripción", false);
        txtCcDescripcion = new javax.swing.JTextField();
        txtCcDescripcion.setName("txtCcDescripcion");
        lblEtCcEstado = etiquetaObligatoria("Estado", true);
        cmbCcEstado = new javax.swing.JComboBox<>();
        cmbCcEstado.setName("cmbCcEstado");
        cmbCcEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Activo", "Inactivo" }));
        btnCcGuardar = Tema.botonRelleno("Guardar centro", Tema.VERDE);
        btnCcGuardar.setName("btnCcGuardar");
        btnCcGuardar.addActionListener(this::btnCcGuardarActionPerformed);
        btnCcCancelar = Tema.botonContorno("Cancelar", Tema.VERDE);
        btnCcCancelar.setName("btnCcCancelar");
        btnCcCancelar.addActionListener(this::btnCcCancelarActionPerformed);

        pnlTarjetaCcForm = new Tema.Tarjeta(new java.awt.GridBagLayout());
        pnlTarjetaCcForm.setName("tarjetaCcForm");
        pnlTarjetaCcForm.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 16, 18));
        java.awt.GridBagConstraints g = new java.awt.GridBagConstraints();
        g.fill = java.awt.GridBagConstraints.HORIZONTAL;
        g.anchor = java.awt.GridBagConstraints.NORTHWEST;
        g.gridx = 0;
        g.gridy = 0;
        g.gridwidth = 4;
        g.weightx = 1;
        g.insets = new java.awt.Insets(0, 0, 10, 0);
        pnlTarjetaCcForm.add(lblHCcForm, g);
        g.gridwidth = 1;
        javax.swing.JLabel[] et = {lblEtCcCodigo, lblEtCcNombre, lblEtCcDesc, lblEtCcEstado};
        javax.swing.JComponent[] cp = {txtCcCodigo, txtCcNombre, txtCcDescripcion, cmbCcEstado};
        double[] pesos = {0.7, 1.3, 2.2, 0.8};
        for (int i = 0; i < 4; i++) {
            g.weightx = pesos[i];
            g.insets = new java.awt.Insets(0, 0, 8, i == 3 ? 0 : 14);
            g.gridx = i;
            g.gridy = 1;
            pnlTarjetaCcForm.add(campo(et[i], cp[i]), g);
        }
        g.gridx = 0;
        g.gridy = 2;
        g.gridwidth = 4;
        g.weightx = 1;
        g.insets = new java.awt.Insets(6, 0, 0, 0);
        pnlTarjetaCcForm.add(filaBotones(btnCcGuardar, btnCcCancelar), g);

        lblHCcTabla = Tema.tituloSeccion("Centros de costo registrados");
        tblCentros = new javax.swing.JTable();
        tblCentros.setName("tblCentros");
        scrCentros = new javax.swing.JScrollPane(tblCentros);
        scrCentros.setPreferredSize(new java.awt.Dimension(400, 300));
        btnCcModificar = Tema.botonContorno("Modificar", Tema.VERDE);
        btnCcModificar.setName("btnCcModificar");
        btnCcModificar.addActionListener(this::btnCcModificarActionPerformed);
        btnCcEliminar = Tema.botonContorno("Eliminar", Tema.TEXTO_CORAL);
        btnCcEliminar.setName("btnCcEliminar");
        btnCcEliminar.addActionListener(this::btnCcEliminarActionPerformed);
        btnCcExportar = Tema.botonContorno("Exportar a Excel", Tema.DORADO_OSC);
        btnCcExportar.setName("btnCcExportar");
        btnCcExportar.addActionListener(this::btnCcExportarActionPerformed);
        lblNegCcResumen = new Tema.PildoraLabel("Total de centros: 0", Tema.MENTA, Tema.VERDE);

        pnlTarjetaCcTabla = tarjetaTabla(lblHCcTabla, null, scrCentros,
                filaBotones(btnCcModificar, btnCcEliminar, btnCcExportar), lblNegCcResumen);

        pnlTabCentros = new javax.swing.JPanel(new java.awt.BorderLayout(0, 14));
        pnlTabCentros.setName("pnlTabCentros");
        pnlTabCentros.setOpaque(false);
        pnlTabCentros.add(pnlTarjetaCcForm, java.awt.BorderLayout.NORTH);
        pnlTabCentros.add(pnlTarjetaCcTabla, java.awt.BorderLayout.CENTER);
    }

    // ------------------------------------------------------------------ piezas de construcción

    /** Etiqueta de campo con asterisco rojo si es obligatorio (texto 12 px atenuado, como el resto del tema). */
    private static javax.swing.JLabel etiquetaObligatoria(String texto, boolean obligatorio) {
        javax.swing.JLabel l = new javax.swing.JLabel(obligatorio
                ? "<html>" + texto + " <font color=\"#B23A33\">*</font></html>" : texto);
        l.setName("lblEtTema");
        l.setFont(Estilo.normal(12f));
        l.setForeground(Tema.TEXTO_SUAVE);
        return l;
    }

    /** Etiqueta encima del control, que se estira a todo el ancho de su celda con altura uniforme de 36 px. */
    private static javax.swing.JPanel campo(javax.swing.JLabel etiqueta, javax.swing.JComponent control) {
        javax.swing.JPanel p = new javax.swing.JPanel(new java.awt.BorderLayout(0, 4));
        p.setOpaque(false);
        control.setPreferredSize(new java.awt.Dimension(60, 36));
        p.add(etiqueta, java.awt.BorderLayout.NORTH);
        p.add(control, java.awt.BorderLayout.CENTER);
        return p;
    }

    private static javax.swing.JPanel filaBotones(javax.swing.JButton... botones) {
        javax.swing.JPanel p = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));
        p.setOpaque(false);
        for (javax.swing.JButton b : botones) {
            p.add(b);
        }
        return p;
    }

    /** Tarjeta con título (y herramientas a la derecha), tabla en el centro y botones + resumen en cápsula al pie. */
    private static javax.swing.JPanel tarjetaTabla(javax.swing.JLabel titulo, javax.swing.JComponent herramientas,
            javax.swing.JScrollPane tabla, javax.swing.JComponent botones, javax.swing.JComponent resumen) {
        javax.swing.JPanel c = new Tema.Tarjeta(new java.awt.BorderLayout(0, 10));
        c.setName("tarjetaTabla");
        c.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 14, 18));
        javax.swing.JPanel cab = new javax.swing.JPanel(new java.awt.BorderLayout(10, 0));
        cab.setOpaque(false);
        cab.add(titulo, java.awt.BorderLayout.WEST);
        if (herramientas != null) {
            cab.add(herramientas, java.awt.BorderLayout.EAST);
        }
        c.add(cab, java.awt.BorderLayout.NORTH);
        c.add(tabla, java.awt.BorderLayout.CENTER);
        javax.swing.JPanel pie = new javax.swing.JPanel(new java.awt.BorderLayout(10, 0));
        pie.setOpaque(false);
        pie.add(botones, java.awt.BorderLayout.WEST);
        pie.add(resumen, java.awt.BorderLayout.EAST);
        c.add(pie, java.awt.BorderLayout.SOUTH);
        return c;
    }


    private void btnSalirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSalirActionPerformed
        Ventanas.cerrarSesion();
    }//GEN-LAST:event_btnSalirActionPerformed

    private void btnMenuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMenuActionPerformed
        Ventanas.volverAlMenu(this);
    }//GEN-LAST:event_btnMenuActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        guardarSede();
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
        limpiarSede();
    }//GEN-LAST:event_btnCancelarActionPerformed

    private void btnVerContratoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVerContratoActionPerformed
        Sede s = sedeSeleccionada();
        if (s == null && editandoSede != null) {
            s = DatosCompartidos.buscarSede(editandoSede);
        }
        if (s == null) {
            aviso("Selecciona una sede de la tabla para ver su contrato.");
            return;
        }
        abrirPdfContrato(s);
    //GEN-LAST:event_btnVerContratoActionPerformed
    }//GEN-LAST:event_btnVerContratoActionPerformed

    private void btnFiltrosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFiltrosActionPerformed
        javax.swing.JPopupMenu menu = new javax.swing.JPopupMenu();
        menu.add(Estilo.texto("Estado", java.awt.Font.BOLD, 12f, Estilo.MUTED));
        javax.swing.ButtonGroup g1 = new javax.swing.ButtonGroup();
        for (String e : new String[]{"", "Activa", "Inactiva"}) {
            javax.swing.JRadioButtonMenuItem it = new javax.swing.JRadioButtonMenuItem(e.isEmpty() ? "Todas" : e, e.equals(filtroEstado));
            final String valor = e;
            it.addActionListener(a -> {
                filtroEstado = valor;
                llenarTablaSedes();
            });
            g1.add(it);
            menu.add(it);
        }
        menu.addSeparator();
        menu.add(Estilo.texto("Centro de costo", java.awt.Font.BOLD, 12f, Estilo.MUTED));
        javax.swing.ButtonGroup g2 = new javax.swing.ButtonGroup();
        javax.swing.JRadioButtonMenuItem todos = new javax.swing.JRadioButtonMenuItem("Todos", filtroCentro.isEmpty());
        todos.addActionListener(a -> {
            filtroCentro = "";
            llenarTablaSedes();
        });
        g2.add(todos);
        menu.add(todos);
        for (CentroCosto c : DatosCompartidos.CENTROS) {
            javax.swing.JRadioButtonMenuItem it = new javax.swing.JRadioButtonMenuItem(c.getId() + " - " + c.getNombre(), c.getId().equals(filtroCentro));
            final String valor = c.getId();
            it.addActionListener(a -> {
                filtroCentro = valor;
                llenarTablaSedes();
            });
            g2.add(it);
            menu.add(it);
        }
        menu.show(btnFiltros, 0, btnFiltros.getHeight());
    }//GEN-LAST:event_btnFiltrosActionPerformed

    private void btnNuevoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevoActionPerformed
        tblSedes.clearSelection();
        limpiarSede();
        txtCodigo.requestFocusInWindow();
    }//GEN-LAST:event_btnNuevoActionPerformed

    private void btnModificarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnModificarActionPerformed
        Sede s = sedeSeleccionada();
        if (s == null) {
            aviso("Selecciona una sede de la tabla.");
            return;
        }
        cargarSede(s);
    }//GEN-LAST:event_btnModificarActionPerformed

    private void btnDesactivarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDesactivarActionPerformed
        Sede s = sedeSeleccionada();
        if (s == null) {
            aviso("Selecciona una sede de la tabla.");
            return;
        }
        alternarEstadoSede(s);
    }//GEN-LAST:event_btnDesactivarActionPerformed

    private void btnExportarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExportarActionPerformed
        Exportador.guardarExcel(tblSedes, this, "sedes");
    }//GEN-LAST:event_btnExportarActionPerformed

    private void btnCGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCGuardarActionPerformed
        guardarContrato();
    }//GEN-LAST:event_btnCGuardarActionPerformed

    private void btnCCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCCancelarActionPerformed
        limpiarContrato();
    }//GEN-LAST:event_btnCCancelarActionPerformed

    private void btnCModificarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCModificarActionPerformed
        ContratoAlquiler c = contratoSeleccionado();
        if (c == null) {
            aviso("Selecciona un contrato de la tabla.");
            return;
        }
        editandoContrato = DatosCompartidos.idContrato(c);
        lblHCForm.setText("Editando contrato de " + DatosCompartidos.nombreSede(c.getSedeId()));
        Combos.llenar(cmbCSede, opciones(cmbCSede), c.getSedeId());
        ((CampoFecha) txtCInicio).setFecha(c.getFechaInicio());
        ((CampoFecha) txtCFin).setFecha(c.getFechaFin());
        txtCMonto.setText(String.valueOf(c.getMontoMensual()));
        txtCArrendador.setText(c.getArrendador());
        txtCObs.setText(c.getObservaciones());
        cmbCSede.setEnabled(false);
        btnCGuardar.setText("Guardar cambios");
    }//GEN-LAST:event_btnCModificarActionPerformed

    private void btnCRescindirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCRescindirActionPerformed
        ContratoAlquiler c = contratoSeleccionado();
        if (c == null) {
            aviso("Selecciona un contrato de la tabla.");
            return;
        }
        if (c.isRescindido()) {
            aviso("Ese contrato ya está rescindido.");
            return;
        }
        if (confirmar("¿Rescindir el contrato de " + DatosCompartidos.nombreSede(c.getSedeId()) + "?\nYa no contará como alquiler.")) {
            c.setRescindido(true);
            DatosCompartidos.sincronizarCostosConContratos();
            DatosCompartidos.notificarCambio();
        }
    }//GEN-LAST:event_btnCRescindirActionPerformed

    private void btnCEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCEliminarActionPerformed
        ContratoAlquiler c = contratoSeleccionado();
        if (c == null) {
            aviso("Selecciona un contrato de la tabla.");
            return;
        }
        if (confirmar("¿Eliminar definitivamente este contrato?")) {
            DatosCompartidos.CONTRATOS.remove(c);
            DatosCompartidos.sincronizarCostosConContratos();
            DatosCompartidos.notificarCambio();
        }
    }//GEN-LAST:event_btnCEliminarActionPerformed

    private void btnCExportarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCExportarActionPerformed
        Exportador.guardarExcel(tblContratos, this, "contratos_alquiler");
    }//GEN-LAST:event_btnCExportarActionPerformed

    private void btnCcGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCcGuardarActionPerformed
        guardarCentro();
    }//GEN-LAST:event_btnCcGuardarActionPerformed

    private void btnCcCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCcCancelarActionPerformed
        limpiarCentro();
    }//GEN-LAST:event_btnCcCancelarActionPerformed

    private void btnCcModificarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCcModificarActionPerformed
        CentroCosto c = centroSeleccionado();
        if (c == null) {
            aviso("Selecciona un centro de costo de la tabla.");
            return;
        }
        editandoCentro = c.getId();
        lblHCcForm.setText("Editando el centro " + c.getId());
        txtCcCodigo.setText(c.getId());
        txtCcCodigo.setEnabled(false);
        txtCcNombre.setText(c.getNombre());
        txtCcDescripcion.setText(c.getDescripcion());
        cmbCcEstado.setSelectedItem(c.isActivo() ? "Activo" : "Inactivo");
        btnCcGuardar.setText("Guardar cambios");
    }//GEN-LAST:event_btnCcModificarActionPerformed

    private void btnCcEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCcEliminarActionPerformed
        CentroCosto c = centroSeleccionado();
        if (c == null) {
            aviso("Selecciona un centro de costo de la tabla.");
            return;
        }
        if (sedesDelCentro(c.getId()) > 0) {
            aviso("No se puede eliminar: " + sedesDelCentro(c.getId()) + " sede(s) usan este centro de costo.");
            return;
        }
        if (confirmar("¿Eliminar el centro de costo " + c.getId() + "?")) {
            DatosCompartidos.CENTROS.remove(c);
            DatosCompartidos.notificarCambio();
        }
    }//GEN-LAST:event_btnCcEliminarActionPerformed

    private void btnCcExportarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCcExportarActionPerformed
        Exportador.guardarExcel(tblCentros, this, "centros_de_costo");
    }//GEN-LAST:event_btnCcExportarActionPerformed


    // =====================================================================  utilidades

    private void aviso(String m) {
        com.cdtm.erp.ui.ModernDialog.message(this, m, "Sedes", javax.swing.JOptionPane.WARNING_MESSAGE);
    }

    private void info(String m) {
        com.cdtm.erp.ui.ModernDialog.message(this, m, "Sedes", javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }

    private boolean confirmar(String m) {
        return com.cdtm.erp.ui.ModernDialog.option(this, m, "Sedes", javax.swing.JOptionPane.YES_NO_OPTION)
                == javax.swing.JOptionPane.YES_OPTION;
    }

    private static double costoVigente(Sede s) {
        ContratoAlquiler c = DatosCompartidos.contratoVigente(s.getId());
        return c != null ? c.getMontoMensual() : s.getCostoMensual();
    }

    private Sede sedeSeleccionada() {
        int f = tblSedes.getSelectedRow();
        return f < 0 || f >= sedesVisibles.size() ? null : sedesVisibles.get(tblSedes.convertRowIndexToModel(f));
    }

    private void refrescar() {
        if (modSedes == null) {
            return;
        }
        cargando = true;
        java.util.List<Opcion> centros = new java.util.ArrayList<>();
        Sede enEdicion = editandoSede == null ? null : DatosCompartidos.buscarSede(editandoSede);
        for (CentroCosto c : DatosCompartidos.CENTROS) {
            if (c.isActivo() || (enEdicion != null && c.getId().equals(enEdicion.getCentroCostoId()))) {
                centros.add(new Opcion(c.getId(), c.getId() + " - " + c.getNombre()));
            }
        }
        Combos.llenar(cmbCentro, centros, Combos.clave(cmbCentro));
        java.util.List<Opcion> sedes = new java.util.ArrayList<>();
        java.util.List<Opcion> filtro = new java.util.ArrayList<>();
        filtro.add(new Opcion("", "Todas las sedes"));
        for (Sede s : DatosCompartidos.SEDES) {
            sedes.add(new Opcion(s.getId(), s.getId().substring(4) + " - " + s.getNombre()));
            filtro.add(new Opcion(s.getId(), s.getNombre()));
        }
        Combos.llenar(cmbCSede, sedes, Combos.clave(cmbCSede));
        Combos.llenar(cmbCFiltro, filtro, Combos.clave(cmbCFiltro));
        cargando = false;
        llenarTablaSedes();
        llenarTablaContratos();
        llenarTablaCentros();
    }

    // =====================================================================  pestaña Sedes

    private void llenarTablaSedes() {
        if (modSedes == null) {
            return;
        }
        String q = txtBuscar.getText().trim().toLowerCase();
        String idSel = sedeSeleccionada() == null ? null : sedeSeleccionada().getId();
        sedesVisibles.clear();
        java.util.List<Object[]> filas = new java.util.ArrayList<>();
        double total = 0;
        int activas = 0;
        for (Sede s : DatosCompartidos.SEDES) {
            if (s.isActiva()) {
                total += costoVigente(s);
                activas++;
            }
            String cod = s.getId().substring(4);
            boolean coincide = q.isEmpty() || cod.toLowerCase().contains(q) || s.getNombre().toLowerCase().contains(q)
                    || s.getDireccion().toLowerCase().contains(q);
            if (!coincide || (!filtroEstado.isEmpty() && !filtroEstado.equals(s.isActiva() ? "Activa" : "Inactiva"))
                    || (!filtroCentro.isEmpty() && !filtroCentro.equals(s.getCentroCostoId()))) {
                continue;
            }
            sedesVisibles.add(s);
            filas.add(new Object[]{cod, s.getNombre(), DatosCompartidos.nombreCentro(s.getCentroCostoId()), s.getDireccion(),
                s.getContacto(), Formato.dinero(costoVigente(s)), s.isActiva() ? "Activa" : "Inactiva", ""});
        }
        modSedes.setFilas(filas);
        if (idSel != null) {
            for (int i = 0; i < sedesVisibles.size(); i++) {
                if (sedesVisibles.get(i).getId().equals(idSel)) {
                    tblSedes.setRowSelectionInterval(i, i);
                }
            }
        }
        lblNegTotal.setText("Total de alquileres activos: " + Formato.dinero(total) + " / mes  (" + activas + " sedes)");
        btnFiltros.setText(filtroEstado.isEmpty() && filtroCentro.isEmpty() ? "Filtros" : "Filtros (activos)");
    }

    private void actualizarResumen(Sede s) {
        ContratoAlquiler c = s == null ? null : DatosCompartidos.contratoVigente(s.getId());
        if (s == null) {
            lblGrandeCosto.setText("—");
            lblNegVigencia.setText("Elige o crea una sede");
            lblNegVigencia.setForeground(Tema.TEXTO);
        } else if (c == null) {
            lblGrandeCosto.setText(Formato.dinero(s.getCostoMensual()) + " / mes");
            lblNegVigencia.setText("Sin contrato vigente");
            lblNegVigencia.setForeground(Tema.TEXTO_CORAL);
        } else {
            lblGrandeCosto.setText(Formato.dinero(c.getMontoMensual()) + " / mes");
            lblNegVigencia.setText(Formato.fecha(c.getFechaInicio()) + " - " + Formato.fecha(c.getFechaFin())
                    + "  (" + c.estado(java.time.LocalDate.now()) + ")");
            lblNegVigencia.setForeground(Tema.TEXTO);
        }
    }

    private void limpiarSede() {
        editandoSede = null;
        lblHDatos.setText("Datos de la sede");
        txtCodigo.setText("");
        txtCodigo.setEnabled(true);
        txtNombre.setText("");
        txtDireccion.setText("");
        txtContacto.setText("");
        cmbEstado.setSelectedIndex(0);
        if (cmbCentro.getItemCount() > 0) {
            cmbCentro.setSelectedIndex(0);
        }
        btnGuardar.setText("Guardar sede");
        actualizarResumen(null);
    }

    private void cargarSede(Sede s) {
        editandoSede = s.getId();
        lblHDatos.setText("Editando la sede " + s.getNombre());
        txtCodigo.setText(s.getId().substring(4));
        txtCodigo.setEnabled(false);
        txtNombre.setText(s.getNombre());
        txtDireccion.setText(s.getDireccion());
        txtContacto.setText(s.getContacto());
        cmbEstado.setSelectedItem(s.isActiva() ? "Activa" : "Inactiva");
        refrescarCentros(s.getCentroCostoId());
        btnGuardar.setText("Guardar cambios");
        actualizarResumen(s);
        tabs.setSelectedIndex(0);
    }

    private void refrescarCentros(String seleccion) {
        java.util.List<Opcion> centros = new java.util.ArrayList<>();
        for (CentroCosto c : DatosCompartidos.CENTROS) {
            if (c.isActivo() || c.getId().equals(seleccion)) {
                centros.add(new Opcion(c.getId(), c.getId() + " - " + c.getNombre()));
            }
        }
        Combos.llenar(cmbCentro, centros, seleccion);
    }

    private void verContrato(Sede s) {
        tabs.setSelectedIndex(1);
        cargando = true;
        Combos.llenar(cmbCFiltro, opciones(cmbCFiltro), s.getId());
        Combos.llenar(cmbCSede, opciones(cmbCSede), s.getId());
        cargando = false;
        llenarTablaContratos();
    }
    private void abrirPdfContrato(Sede s) {
        ContratoAlquiler c = DatosCompartidos.contratoVigente(s.getId());
        if (c == null) {
            for (ContratoAlquiler x : DatosCompartidos.CONTRATOS) {
                if (s.getId().equals(x.getSedeId())) {
                    c = x;
                }
            }
        }
        if (c != null) {
            AccionesPdf.contrato(this, c);
        } else {
            aviso("La sede " + s.getNombre() + " a\u00fan no tiene contratos registrados. Reg\u00edstralo en la pesta\u00f1a Contratos.");
            verContrato(s);
        }
    }
    private static java.util.List<Opcion> opciones(javax.swing.JComboBox<Opcion> c) {
        java.util.List<Opcion> l = new java.util.ArrayList<>();
        for (int i = 0; i < c.getItemCount(); i++) {
            l.add(c.getItemAt(i));
        }
        return l;
    }

    private void alternarEstadoSede(Sede s) {
        if (s.isActiva()) {
            int alumnos = 0;
            for (Alumno a : DatosCompartidos.ALUMNOS) {
                if (s.getId().equals(a.getSedeId()) && Alumno.ESTADO_ACTIVO.equals(a.getEstado())) {
                    alumnos++;
                }
            }
            int horarios = 0;
            for (Horario h : DatosCompartidos.HORARIOS) {
                horarios += s.getId().equals(h.getSedeId()) ? 1 : 0;
            }
            String extra = alumnos + horarios > 0
                    ? "\nTiene " + alumnos + " alumnos activos y " + horarios + " horarios asignados." : "";
            if (!confirmar("¿Desactivar la sede " + s.getNombre() + "?" + extra
                    + "\nDeja de contar en el alquiler mensual desde este mes.")) {
                return;
            }
        }
        s.setActiva(!s.isActiva());
        DatosCompartidos.notificarCambio();
    }

    private void guardarSede() {
        String cod = txtCodigo.getText().trim().toUpperCase();
        String nom = txtNombre.getText().trim();
        String dir = txtDireccion.getText().trim();
        String con = txtContacto.getText().trim();
        String cc = Combos.clave(cmbCentro);
        boolean activa = "Activa".equals(cmbEstado.getSelectedItem());
        if (editandoSede == null && !cod.matches("[A-Z0-9]{3}")) {
            aviso("El código de sede debe tener 3 letras o números (ej. CSJ).");
            return;
        }
        if (nom.isEmpty() || dir.isEmpty() || con.isEmpty()) {
            aviso("Completa los campos obligatorios (*): nombre, dirección y contacto.");
            return;
        }
        if (con.matches("\\d+") && con.length() != 9) {
            aviso("El teléfono de contacto debe tener 9 dígitos.");
            return;
        }
        if (cc.isEmpty()) {
            aviso("Elige el centro de costo de la sede. Si no existe, créalo en la pestaña «Centros de Costo».");
            return;
        }
        String id = editandoSede == null ? "SED-" + cod : editandoSede;
        if (editandoSede == null && DatosCompartidos.buscarSede(id) != null) {
            aviso("Ya existe una sede con el código " + cod + ".");
            return;
        }
        for (Sede o : DatosCompartidos.SEDES) {
            if (!o.getId().equals(id) && o.getNombre().equalsIgnoreCase(nom)) {
                aviso("Ya existe otra sede llamada «" + nom + "».");
                return;
            }
        }
        boolean nueva = editandoSede == null;
        Sede s = nueva ? new Sede(id, nom, dir, con, "Mensual", 0) : DatosCompartidos.buscarSede(id);
        if (s == null) {
            return;
        }
        if (!nueva && s.isActiva() && !activa) {
            alternarEstadoSede(s);
            if (s.isActiva()) {
                return;
            }
        }
        s.setNombre(nom);
        s.setDireccion(dir);
        s.setContacto(con);
        s.setCentroCostoId(cc);
        s.setActiva(activa);
        if (nueva) {
            DatosCompartidos.SEDES.add(s);
        }
        DatosCompartidos.notificarCambio();
        limpiarSede();
        if (nueva && confirmar("Sede " + nom + " guardada.\n¿Registrar ahora su contrato de alquiler?")) {
            Sede creada = DatosCompartidos.buscarSede(id);
            if (creada != null) {
                verContrato(creada);
            }
        } else if (!nueva) {
            info("Cambios guardados.");
        }
    }

    // =====================================================================  pestaña Contratos

    private ContratoAlquiler contratoSeleccionado() {
        int f = tblContratos.getSelectedRow();
        return f < 0 || f >= contratosVisibles.size() ? null : contratosVisibles.get(tblContratos.convertRowIndexToModel(f));
    }

    private void llenarTablaContratos() {
        if (modContratos == null) {
            return;
        }
        String sede = Combos.clave(cmbCFiltro);
        java.time.LocalDate hoy = java.time.LocalDate.now();
        contratosVisibles.clear();
        java.util.List<Object[]> filas = new java.util.ArrayList<>();
        double vigente = 0;
        int n = 0;
        for (ContratoAlquiler c : DatosCompartidos.CONTRATOS) {
            Sede s = DatosCompartidos.buscarSede(c.getSedeId());
            if (c.estaCorriendo(hoy) && s != null && s.isActiva()) {
                vigente += c.getMontoMensual();
                n++;
            }
            if (!sede.isEmpty() && !sede.equals(c.getSedeId())) {
                continue;
            }
            contratosVisibles.add(c);
            filas.add(new Object[]{DatosCompartidos.nombreSede(c.getSedeId()), Formato.fecha(c.getFechaInicio()),
                Formato.fecha(c.getFechaFin()), Formato.dinero(c.getMontoMensual()),
                c.getArrendador().isEmpty() ? "—" : c.getArrendador(), c.estado(hoy),
                c.getObservaciones().isEmpty() ? "—" : c.getObservaciones(), ""});
        }
        modContratos.setFilas(filas);
        lblNegCResumen.setText("Contratos vigentes: " + n + "  ·  Alquiler mensual vigente: " + Formato.dinero(vigente));
    }

    private void limpiarContrato() {
        editandoContrato = null;
        lblHCForm.setText("Datos del contrato");
        ((CampoFecha) txtCInicio).setFecha(null);
        ((CampoFecha) txtCFin).setFecha(null);
        txtCMonto.setText("");
        txtCArrendador.setText("");
        txtCObs.setText("");
        cmbCSede.setEnabled(true);
        btnCGuardar.setText("Guardar contrato");
    }

    private void guardarContrato() {
        String sede = Combos.clave(cmbCSede);
        java.time.LocalDate ini = ((CampoFecha) txtCInicio).getFecha();
        java.time.LocalDate fin = ((CampoFecha) txtCFin).getFecha();
        double monto = Formato.numero(txtCMonto.getText());
        if (sede.isEmpty()) {
            aviso("Elige la sede del contrato.");
            return;
        }
        if (ini == null || fin == null) {
            aviso("Escribe las fechas de inicio y fin completas (dd/mm/aaaa).");
            return;
        }
        if (!fin.isAfter(ini)) {
            aviso("La fecha de fin debe ser posterior a la de inicio.");
            return;
        }
        if (monto <= 0) {
            aviso("Escribe el monto mensual del alquiler.");
            return;
        }
        ContratoAlquiler original = editandoContrato == null ? null
                : DatosCompartidos.buscarContrato(editandoContrato);
        if (editandoContrato != null && original == null) {
            aviso("El contrato que estabas editando ya no existe.");
            limpiarContrato();
            return;
        }
        // Copia aparte: la lista en memoria no cambia hasta que la base acepte el contrato.
        ContratoAlquiler datos = new ContratoAlquiler(sede, ini, fin, monto, txtCArrendador.getText().trim(),
                txtCObs.getText().trim(), original != null && original.isRescindido());
        try {
            if (!DatosCompartidos.guardarContrato(editandoContrato, datos)) {
                return;
            }
        } catch (ContratoSolapadoException ex) {
            mostrarCruce(ex);
            return;
        }
        limpiarContrato();
        info("Contrato guardado. El costo de alquiler de la sede se actualizó.");
    }

    /** Explica el cruce y deja a la vista los contratos de la sede; el formulario no se toca. */
    private void mostrarCruce(ContratoSolapadoException ex) {
        cargando = true;
        Combos.llenar(cmbCFiltro, opciones(cmbCFiltro), ex.getSedeId());
        cargando = false;
        llenarTablaContratos();
        String conflicto = "";
        if (ex.getInicioExistente() != null) {
            conflicto = "\nContrato existente: " + Formato.fecha(ex.getInicioExistente()) + " al "
                    + Formato.fecha(ex.getFinExistente())
                    + (ex.getArrendadorExistente().isEmpty() ? "" : " (" + ex.getArrendadorExistente() + ")");
        }
        aviso("No se guardó: el periodo se cruza con otro contrato de la sede "
                + DatosCompartidos.nombreSede(ex.getSedeId()) + "." + conflicto
                + "\nAjusta las fechas o rescinde el contrato anterior.");
    }

    // =====================================================================  pestaña Centros de costo

    private CentroCosto centroSeleccionado() {
        int f = tblCentros.getSelectedRow();
        return f < 0 || f >= centrosVisibles.size() ? null : centrosVisibles.get(tblCentros.convertRowIndexToModel(f));
    }

    private static int sedesDelCentro(String id) {
        int n = 0;
        for (Sede s : DatosCompartidos.SEDES) {
            n += id.equals(s.getCentroCostoId()) ? 1 : 0;
        }
        return n;
    }

    private void llenarTablaCentros() {
        if (modCentros == null) {
            return;
        }
        centrosVisibles.clear();
        centrosVisibles.addAll(DatosCompartidos.CENTROS);
        java.util.List<Object[]> filas = new java.util.ArrayList<>();
        int activos = 0;
        for (CentroCosto c : centrosVisibles) {
            activos += c.isActivo() ? 1 : 0;
            filas.add(new Object[]{c.getId(), c.getNombre(), c.getDescripcion().isEmpty() ? "—" : c.getDescripcion(),
                sedesDelCentro(c.getId()), c.isActivo() ? "Activo" : "Inactivo"});
        }
        modCentros.setFilas(filas);
        lblNegCcResumen.setText("Total de centros: " + centrosVisibles.size() + "  |  Activos: " + activos
                + "  |  Inactivos: " + (centrosVisibles.size() - activos));
    }

    private void limpiarCentro() {
        editandoCentro = null;
        lblHCcForm.setText("Datos del centro de costo");
        // El código ya no se escribe: se quita el límite de 6 caracteres para mostrar el aviso.
        ((javax.swing.text.AbstractDocument) txtCcCodigo.getDocument()).setDocumentFilter(null);
        txtCcCodigo.setText(Correlativos.PENDIENTE);
        txtCcCodigo.setEnabled(false);
        txtCcNombre.setText("");
        txtCcDescripcion.setText("");
        cmbCcEstado.setSelectedIndex(0);
        btnCcGuardar.setText("Guardar centro");
    }

    private void guardarCentro() {
        String nom = txtCcNombre.getText().trim();
        boolean activo = "Activo".equals(cmbCcEstado.getSelectedItem());
        if (nom.isEmpty()) {
            aviso("Escribe el nombre del centro de costo.");
            return;
        }
        CentroCosto c = editandoCentro == null ? new CentroCosto("", nom, "", true) : DatosCompartidos.buscarCentro(editandoCentro);
        if (c == null) {
            return;
        }
        if (editandoCentro != null && c.isActivo() && !activo && sedesDelCentro(c.getId()) > 0) {
            aviso("No se puede desactivar: " + sedesDelCentro(c.getId()) + " sede(s) usan este centro de costo.");
            return;
        }
        c.setNombre(nom);
        c.setDescripcion(txtCcDescripcion.getText().trim());
        c.setActivo(activo);
        if (editandoCentro == null) {
            if (DatosCompartidos.registrarCentro(c)) {
                limpiarCentro();
                info("Centro de costo registrado con el código " + c.getId() + ".");
            }
            return;
        }
        DatosCompartidos.notificarCambio();
        limpiarCentro();
    }

    // Componentes de las pestañas Contratos y Centros de Costo, que se arman en código.
    private javax.swing.JButton btnCCancelar;
    private javax.swing.JButton btnCcCancelar;
    private javax.swing.JButton btnCcEliminar;
    private javax.swing.JButton btnCcExportar;
    private javax.swing.JButton btnCcGuardar;
    private javax.swing.JButton btnCcModificar;
    private javax.swing.JButton btnCEliminar;
    private javax.swing.JButton btnCExportar;
    private javax.swing.JButton btnCPdf;
    private javax.swing.JButton btnCGuardar;
    private javax.swing.JButton btnCModificar;
    private javax.swing.JButton btnCRescindir;
    private javax.swing.JComboBox<String> cmbCcEstado;
    private javax.swing.JComboBox<Opcion> cmbCFiltro;
    private javax.swing.JComboBox<Opcion> cmbCSede;
    private javax.swing.JLabel lblEtCArrendador;
    private javax.swing.JLabel lblEtCcCodigo;
    private javax.swing.JLabel lblEtCcDesc;
    private javax.swing.JLabel lblEtCcEstado;
    private javax.swing.JLabel lblEtCcNombre;
    private javax.swing.JLabel lblEtCFin;
    private javax.swing.JLabel lblEtCInicio;
    private javax.swing.JLabel lblEtCMonto;
    private javax.swing.JLabel lblEtCObs;
    private javax.swing.JLabel lblEtCSede;
    private javax.swing.JLabel lblHCcForm;
    private javax.swing.JLabel lblHCcTabla;
    private javax.swing.JLabel lblHCForm;
    private javax.swing.JLabel lblHCTabla;
    private javax.swing.JLabel lblNegCcResumen;
    private javax.swing.JLabel lblNegCResumen;
    private javax.swing.JPanel pnlTabCentros;
    private javax.swing.JPanel pnlTabContratos;
    private javax.swing.JPanel pnlTarjetaCcForm;
    private javax.swing.JPanel pnlTarjetaCcTabla;
    private javax.swing.JPanel pnlTarjetaCForm;
    private javax.swing.JPanel pnlTarjetaCTabla;
    private javax.swing.JScrollPane scrCentros;
    private javax.swing.JScrollPane scrContratos;
    private Tema.Pestanas tabs;
    private javax.swing.JTable tblCentros;
    private javax.swing.JTable tblContratos;
    private javax.swing.JTextField txtCArrendador;
    private javax.swing.JTextField txtCcCodigo;
    private javax.swing.JTextField txtCcDescripcion;
    private javax.swing.JTextField txtCcNombre;
    private javax.swing.JFormattedTextField txtCFin;
    private javax.swing.JFormattedTextField txtCInicio;
    private javax.swing.JTextField txtCMonto;
    private javax.swing.JTextField txtCObs;

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel arriba;
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnDesactivar;
    private javax.swing.JButton btnExportar;
    private javax.swing.JButton btnFiltros;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnMenu;
    private javax.swing.JButton btnModificar;
    private javax.swing.JButton btnNuevo;
    private javax.swing.JButton btnSalir;
    private javax.swing.JButton btnVerContrato;
    private javax.swing.JPanel cabTabla;
    private javax.swing.JComboBox<com.cdtm.erp.util.Opcion> cmbCentro;
    private javax.swing.JComboBox<String> cmbEstado;
    private javax.swing.JPanel colCentro;
    private javax.swing.JPanel colCodigo;
    private javax.swing.JPanel colContacto;
    private javax.swing.JPanel colDireccion;
    private javax.swing.JPanel colEstado;
    private javax.swing.JPanel colNombre;
    private javax.swing.JPanel filaBotonesDatos;
    private javax.swing.JPanel filaBotonesTabla;
    private javax.swing.JPanel fondo;
    private javax.swing.JPanel herramientas;
    private javax.swing.JLabel lblEtCentro;
    private javax.swing.JLabel lblEtCodigo;
    private javax.swing.JLabel lblEtContacto;
    private javax.swing.JLabel lblEtCostoV;
    private javax.swing.JLabel lblEtDireccion;
    private javax.swing.JLabel lblEtEstado;
    private javax.swing.JLabel lblEtNombre;
    private javax.swing.JLabel lblEtVig;
    private javax.swing.JLabel lblGrandeCosto;
    private javax.swing.JLabel lblHDatos;
    private javax.swing.JLabel lblHResumen;
    private javax.swing.JLabel lblHTabla;
    private javax.swing.JLabel lblLogo;
    private com.cdtm.erp.util.Tema.PildoraLabel lblNegTotal;
    private javax.swing.JLabel lblNegVigencia;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblUsuario;
    private javax.swing.JPanel norte;
    private javax.swing.JPanel pieTabla;
    private javax.swing.JPanel pnlCabecera;
    private javax.swing.JPanel pnlCabeceraDer;
    private javax.swing.JPanel pnlContenido;
    private javax.swing.JPanel pnlTabSedes;
    private com.cdtm.erp.util.Tema.Tarjeta pnlTarjetaDatos;
    private com.cdtm.erp.util.Tema.Tarjeta pnlTarjetaResumen;
    private com.cdtm.erp.util.Tema.Tarjeta pnlTarjetaTabla;
    private javax.swing.JScrollPane scrSedes;
    private javax.swing.JTable tblSedes;
    private javax.swing.JTextField txtBuscar;
    private com.cdtm.erp.util.Campo txtCodigo;
    private com.cdtm.erp.util.Campo txtContacto;
    private javax.swing.JTextField txtDireccion;
    private javax.swing.JTextField txtNombre;
    // End of variables declaration//GEN-END:variables
}
