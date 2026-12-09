package com.cdtm.erp.view;

import com.cdtm.erp.util.*;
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
    private String editandoContrato;
    private String editandoCentro;
    private String filtroEstado = "";
    private String filtroCentro = "";
    private boolean cargando;

    public Sedes() {
        initComponents();
        modSedes = new ModeloSoloLectura("Código", "Sede", "Centro de costo", "Dirección", "Contacto",
                "Costo de alquiler", "Estado", "Acciones");
        tblSedes.setModel(modSedes);
        modContratos = new ModeloSoloLectura("Sede", "Inicio", "Fin", "Monto mensual", "Arrendador", "Estado",
                "Observaciones", "Acciones");
        tblContratos.setModel(modContratos);
        modCentros = new ModeloSoloLectura("C\u00f3digo", "Nombre", "Descripci\u00f3n", "Sedes asignadas", "Estado");
        tblCentros.setModel(modCentros);
        Marco.instalar(this, btnMenu, btnSalir, lblLogo, lblUsuario, this::refrescar);
        Estilo.anchos(tblSedes, 70, 130, 110, 260, 120, 130, 120, 160);
        Estilo.anchos(tblContratos, 130, 95, 95, 120, 185, 110, 275, 90);
        Estilo.anchos(tblCentros, 90, 220, 450, 150, 190);
        tblSedes.getColumnModel().getColumn(6).setCellRenderer(new Insignia());
        tblContratos.getColumnModel().getColumn(5).setCellRenderer(new Insignia());
        tblCentros.getColumnModel().getColumn(4).setCellRenderer(new Insignia());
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
                ContratoAlquilerDialog.mostrar(this, contratosVisibles.get(fila));
            }
        });
        tblContratos.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    ContratoAlquiler c = contratoSeleccionado();
                    if (c != null) {
                        ContratoAlquilerDialog.mostrar(Sedes.this, c);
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
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        fondo = new com.cdtm.erp.util.FondoDegradado();
        pnlCabecera = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        btnSalir = new javax.swing.JButton();
        btnMenu = new javax.swing.JButton();
        lblUsuario = new javax.swing.JLabel();
        pnlContenido = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        tabs = new javax.swing.JTabbedPane();
        pnlTabSedes = new javax.swing.JPanel();
        pnlTarjetaDatos = new javax.swing.JPanel();
        lblHDatos = new javax.swing.JLabel();
        lblEtCodigo = new javax.swing.JLabel();
        txtCodigo = new com.cdtm.erp.util.Campo().mayusculas(3);
        lblEtNombre = new javax.swing.JLabel();
        txtNombre = new javax.swing.JTextField();
        lblEtDireccion = new javax.swing.JLabel();
        txtDireccion = new javax.swing.JTextField();
        lblEtContacto = new javax.swing.JLabel();
        txtContacto = new com.cdtm.erp.util.Campo().digitos(9);
        lblEtCentro = new javax.swing.JLabel();
        cmbCentro = new javax.swing.JComboBox<>();
        lblEtEstado = new javax.swing.JLabel();
        cmbEstado = new javax.swing.JComboBox<>();
        btnGuardar = new javax.swing.JButton();
        btnCancelar = new javax.swing.JButton();
        pnlTarjetaResumen = new javax.swing.JPanel();
        lblHResumen = new javax.swing.JLabel();
        lblEtCostoV = new javax.swing.JLabel();
        lblGrandeCosto = new javax.swing.JLabel();
        lblEtVig = new javax.swing.JLabel();
        lblNegVigencia = new javax.swing.JLabel();
        btnVerContrato = new javax.swing.JButton();
        pnlTarjetaTabla = new javax.swing.JPanel();
        lblHTabla = new javax.swing.JLabel();
        btnFiltros = new javax.swing.JButton();
        txtBuscar = new javax.swing.JTextField();
        scrSedes = new javax.swing.JScrollPane();
        tblSedes = new javax.swing.JTable();
        btnNuevo = new javax.swing.JButton();
        btnModificar = new javax.swing.JButton();
        btnDesactivar = new javax.swing.JButton();
        btnExportar = new javax.swing.JButton();
        lblNegTotal = new javax.swing.JLabel();
        pnlTabContratos = new javax.swing.JPanel();
        pnlTarjetaCForm = new javax.swing.JPanel();
        lblHCForm = new javax.swing.JLabel();
        lblEtCSede = new javax.swing.JLabel();
        cmbCSede = new javax.swing.JComboBox<>();
        lblEtCInicio = new javax.swing.JLabel();
        txtCInicio = new com.cdtm.erp.util.CampoFecha();
        lblEtCFin = new javax.swing.JLabel();
        txtCFin = new com.cdtm.erp.util.CampoFecha();
        lblEtCMonto = new javax.swing.JLabel();
        txtCMonto = new com.cdtm.erp.util.Campo().decimal();
        lblEtCArrendador = new javax.swing.JLabel();
        txtCArrendador = new com.cdtm.erp.util.Campo();
        lblEtCObs = new javax.swing.JLabel();
        txtCObs = new com.cdtm.erp.util.Campo();
        btnCGuardar = new javax.swing.JButton();
        btnCCancelar = new javax.swing.JButton();
        pnlTarjetaCTabla = new javax.swing.JPanel();
        lblHCTabla = new javax.swing.JLabel();
        cmbCFiltro = new javax.swing.JComboBox<>();
        scrContratos = new javax.swing.JScrollPane();
        tblContratos = new javax.swing.JTable();
        btnCModificar = new javax.swing.JButton();
        btnCRescindir = new javax.swing.JButton();
        btnCEliminar = new javax.swing.JButton();
        btnCExportar = new javax.swing.JButton();
        lblNegCResumen = new javax.swing.JLabel();
        pnlTabCentros = new javax.swing.JPanel();
        pnlTarjetaCcForm = new javax.swing.JPanel();
        lblHCcForm = new javax.swing.JLabel();
        lblEtCcCodigo = new javax.swing.JLabel();
        txtCcCodigo = new com.cdtm.erp.util.Campo().longitud(6);
        lblEtCcNombre = new javax.swing.JLabel();
        txtCcNombre = new javax.swing.JTextField();
        lblEtCcDesc = new javax.swing.JLabel();
        txtCcDescripcion = new javax.swing.JTextField();
        lblEtCcEstado = new javax.swing.JLabel();
        cmbCcEstado = new javax.swing.JComboBox<>();
        btnCcGuardar = new javax.swing.JButton();
        btnCcCancelar = new javax.swing.JButton();
        pnlTarjetaCcTabla = new javax.swing.JPanel();
        lblHCcTabla = new javax.swing.JLabel();
        scrCentros = new javax.swing.JScrollPane();
        tblCentros = new javax.swing.JTable();
        btnCcModificar = new javax.swing.JButton();
        btnCcEliminar = new javax.swing.JButton();
        btnCcExportar = new javax.swing.JButton();
        lblNegCcResumen = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        setTitle("ERP · Consorcio Deportivo Madrid Trujillo — Gestión de Sedes y Centros de Costo");
        setMinimumSize(new java.awt.Dimension(1100, 680));

        fondo.setName("fondo"); // NOI18N
        fondo.setBackground(new java.awt.Color(11, 61, 42));
        javax.swing.GroupLayout fondoLayout = new javax.swing.GroupLayout(fondo);
        fondo.setLayout(fondoLayout);
        fondoLayout.setHorizontalGroup(
            fondoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(fondoLayout.createSequentialGroup().addComponent(pnlCabecera, javax.swing.GroupLayout.DEFAULT_SIZE, 1220, Short.MAX_VALUE))
            .addGroup(fondoLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(pnlContenido, javax.swing.GroupLayout.PREFERRED_SIZE, 1140, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(0, 0, Short.MAX_VALUE))
        );
        fondoLayout.setVerticalGroup(
            fondoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(fondoLayout.createSequentialGroup().addComponent(pnlCabecera, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(fondoLayout.createSequentialGroup().addGap(72, 72, 72).addComponent(pnlContenido, javax.swing.GroupLayout.DEFAULT_SIZE, 640, Short.MAX_VALUE))
        );

        pnlCabecera.setName("pnlCabecera"); // NOI18N
        pnlCabecera.setBackground(new java.awt.Color(255, 255, 255));
        javax.swing.GroupLayout pnlCabeceraLayout = new javax.swing.GroupLayout(pnlCabecera);
        pnlCabecera.setLayout(pnlCabeceraLayout);
        pnlCabeceraLayout.setHorizontalGroup(
            pnlCabeceraLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCabeceraLayout.createSequentialGroup().addGap(18, 18, 18).addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlCabeceraLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(btnSalir, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(18, 18, 18))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlCabeceraLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(btnMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(116, 116, 116))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlCabeceraLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(lblUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(234, 234, 234))
        );
        pnlCabeceraLayout.setVerticalGroup(
            pnlCabeceraLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCabeceraLayout.createSequentialGroup().addGap(12, 12, 12).addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlCabeceraLayout.createSequentialGroup().addGap(18, 18, 18).addComponent(btnSalir, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlCabeceraLayout.createSequentialGroup().addGap(18, 18, 18).addComponent(btnMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlCabeceraLayout.createSequentialGroup().addGap(26, 26, 26).addComponent(lblUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        lblLogo.setName("lblLogo"); // NOI18N
        lblLogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/logo_cabecera.png")));

        btnSalir.setName("btnSalir"); // NOI18N
        btnSalir.setText("Salir");
        btnSalir.setForeground(new java.awt.Color(20, 99, 63));
        btnSalir.setOpaque(false);
        btnSalir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSalirActionPerformed(evt);
            }
        });

        btnMenu.setName("btnMenu"); // NOI18N
        btnMenu.setText("← Menú");
        btnMenu.setForeground(new java.awt.Color(20, 99, 63));
        btnMenu.setOpaque(false);
        btnMenu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMenuActionPerformed(evt);
            }
        });

        lblUsuario.setName("lblUsuario"); // NOI18N
        lblUsuario.setText("usuario · ADM");
        lblUsuario.setForeground(new java.awt.Color(98, 112, 95));
        lblUsuario.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        pnlContenido.setName("pnlContenido"); // NOI18N
        pnlContenido.setOpaque(false);
        javax.swing.GroupLayout pnlContenidoLayout = new javax.swing.GroupLayout(pnlContenido);
        pnlContenido.setLayout(pnlContenidoLayout);
        pnlContenidoLayout.setHorizontalGroup(
            pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlContenidoLayout.createSequentialGroup().addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 800, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addComponent(tabs, javax.swing.GroupLayout.PREFERRED_SIZE, 1140, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlContenidoLayout.setVerticalGroup(
            pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(6, 6, 6).addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(52, 52, 52).addComponent(tabs, javax.swing.GroupLayout.DEFAULT_SIZE, 588, Short.MAX_VALUE))
        );

        lblTitulo.setName("lblTitulo"); // NOI18N
        lblTitulo.setText("Gestión de Sedes y Centros de Costo");
        lblTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblTitulo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/mini_sedes.png")));
        lblTitulo.setIconTextGap(12);

        tabs.setName("tabs"); // NOI18N
        tabs.addTab("Sedes", pnlTabSedes);
        tabs.addTab("Contratos de Alquiler", pnlTabContratos);
        tabs.addTab("Centros de Costo", pnlTabCentros);

        pnlTabSedes.setName("pnlTabSedes"); // NOI18N
        pnlTabSedes.setOpaque(false);
        javax.swing.GroupLayout pnlTabSedesLayout = new javax.swing.GroupLayout(pnlTabSedes);
        pnlTabSedes.setLayout(pnlTabSedesLayout);
        pnlTabSedesLayout.setHorizontalGroup(
            pnlTabSedesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabSedesLayout.createSequentialGroup().addComponent(pnlTarjetaDatos, javax.swing.GroupLayout.PREFERRED_SIZE, 760, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTabSedesLayout.createSequentialGroup().addGap(776, 776, 776).addComponent(pnlTarjetaResumen, javax.swing.GroupLayout.PREFERRED_SIZE, 364, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTabSedesLayout.createSequentialGroup().addComponent(pnlTarjetaTabla, javax.swing.GroupLayout.DEFAULT_SIZE, 1140, Short.MAX_VALUE))
        );
        pnlTabSedesLayout.setVerticalGroup(
            pnlTabSedesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabSedesLayout.createSequentialGroup().addGap(8, 8, 8).addComponent(pnlTarjetaDatos, javax.swing.GroupLayout.PREFERRED_SIZE, 214, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTabSedesLayout.createSequentialGroup().addGap(8, 8, 8).addComponent(pnlTarjetaResumen, javax.swing.GroupLayout.PREFERRED_SIZE, 214, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTabSedesLayout.createSequentialGroup().addGap(234, 234, 234).addComponent(pnlTarjetaTabla, javax.swing.GroupLayout.DEFAULT_SIZE, 314, Short.MAX_VALUE))
        );

        pnlTarjetaDatos.setName("pnlTarjetaDatos"); // NOI18N
        pnlTarjetaDatos.setBackground(new java.awt.Color(255, 255, 255));
        javax.swing.GroupLayout pnlTarjetaDatosLayout = new javax.swing.GroupLayout(pnlTarjetaDatos);
        pnlTarjetaDatos.setLayout(pnlTarjetaDatosLayout);
        pnlTarjetaDatosLayout.setHorizontalGroup(
            pnlTarjetaDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaDatosLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(lblHDatos, javax.swing.GroupLayout.PREFERRED_SIZE, 700, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaDatosLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(lblEtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaDatosLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaDatosLayout.createSequentialGroup().addGap(176, 176, 176).addComponent(lblEtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaDatosLayout.createSequentialGroup().addGap(176, 176, 176).addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaDatosLayout.createSequentialGroup().addGap(382, 382, 382).addComponent(lblEtDireccion, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaDatosLayout.createSequentialGroup().addGap(382, 382, 382).addComponent(txtDireccion, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaDatosLayout.createSequentialGroup().addGap(608, 608, 608).addComponent(lblEtContacto, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaDatosLayout.createSequentialGroup().addGap(608, 608, 608).addComponent(txtContacto, javax.swing.GroupLayout.PREFERRED_SIZE, 132, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaDatosLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(lblEtCentro, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaDatosLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(cmbCentro, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaDatosLayout.createSequentialGroup().addGap(336, 336, 336).addComponent(lblEtEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaDatosLayout.createSequentialGroup().addGap(336, 336, 336).addComponent(cmbEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaDatosLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaDatosLayout.createSequentialGroup().addGap(180, 180, 180).addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlTarjetaDatosLayout.setVerticalGroup(
            pnlTarjetaDatosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaDatosLayout.createSequentialGroup().addGap(10, 10, 10).addComponent(lblHDatos, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaDatosLayout.createSequentialGroup().addGap(44, 44, 44).addComponent(lblEtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaDatosLayout.createSequentialGroup().addGap(64, 64, 64).addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaDatosLayout.createSequentialGroup().addGap(44, 44, 44).addComponent(lblEtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaDatosLayout.createSequentialGroup().addGap(64, 64, 64).addComponent(txtNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaDatosLayout.createSequentialGroup().addGap(44, 44, 44).addComponent(lblEtDireccion, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaDatosLayout.createSequentialGroup().addGap(64, 64, 64).addComponent(txtDireccion, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaDatosLayout.createSequentialGroup().addGap(44, 44, 44).addComponent(lblEtContacto, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaDatosLayout.createSequentialGroup().addGap(64, 64, 64).addComponent(txtContacto, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaDatosLayout.createSequentialGroup().addGap(104, 104, 104).addComponent(lblEtCentro, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaDatosLayout.createSequentialGroup().addGap(124, 124, 124).addComponent(cmbCentro, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaDatosLayout.createSequentialGroup().addGap(104, 104, 104).addComponent(lblEtEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaDatosLayout.createSequentialGroup().addGap(124, 124, 124).addComponent(cmbEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaDatosLayout.createSequentialGroup().addGap(168, 168, 168).addComponent(btnGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaDatosLayout.createSequentialGroup().addGap(168, 168, 168).addComponent(btnCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        lblHDatos.setName("lblHDatos"); // NOI18N
        lblHDatos.setText("Datos de la sede");
        lblHDatos.setForeground(new java.awt.Color(23, 35, 28));

        lblEtCodigo.setName("lblEtCodigo"); // NOI18N
        lblEtCodigo.setText("<html>Código de sede <font color=\"#C0262D\">*</font></html>");
        lblEtCodigo.setForeground(new java.awt.Color(98, 112, 95));

        txtCodigo.setName("txtCodigo"); // NOI18N

        lblEtNombre.setName("lblEtNombre"); // NOI18N
        lblEtNombre.setText("<html>Nombre de la sede <font color=\"#C0262D\">*</font></html>");
        lblEtNombre.setForeground(new java.awt.Color(98, 112, 95));

        txtNombre.setName("txtNombre"); // NOI18N

        lblEtDireccion.setName("lblEtDireccion"); // NOI18N
        lblEtDireccion.setText("<html>Dirección <font color=\"#C0262D\">*</font></html>");
        lblEtDireccion.setForeground(new java.awt.Color(98, 112, 95));

        txtDireccion.setName("txtDireccion"); // NOI18N

        lblEtContacto.setName("lblEtContacto"); // NOI18N
        lblEtContacto.setText("<html>Contacto <font color=\"#C0262D\">*</font></html>");
        lblEtContacto.setForeground(new java.awt.Color(98, 112, 95));

        txtContacto.setName("txtContacto"); // NOI18N

        lblEtCentro.setName("lblEtCentro"); // NOI18N
        lblEtCentro.setText("<html>Centro de costo <font color=\"#C0262D\">*</font></html>");
        lblEtCentro.setForeground(new java.awt.Color(98, 112, 95));

        cmbCentro.setName("cmbCentro"); // NOI18N

        lblEtEstado.setName("lblEtEstado"); // NOI18N
        lblEtEstado.setText("<html>Estado <font color=\"#C0262D\">*</font></html>");
        lblEtEstado.setForeground(new java.awt.Color(98, 112, 95));

        cmbEstado.setName("cmbEstado"); // NOI18N
        cmbEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Activa", "Inactiva" }));

        btnGuardar.setName("btnGuardar"); // NOI18N
        btnGuardar.setText("Guardar sede");
        btnGuardar.setBackground(new java.awt.Color(20, 99, 63));
        btnGuardar.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });

        btnCancelar.setName("btnCancelar"); // NOI18N
        btnCancelar.setText("Cancelar");
        btnCancelar.setForeground(new java.awt.Color(20, 99, 63));
        btnCancelar.setOpaque(false);
        btnCancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCancelarActionPerformed(evt);
            }
        });

        pnlTarjetaResumen.setName("pnlTarjetaResumen"); // NOI18N
        pnlTarjetaResumen.setBackground(new java.awt.Color(255, 255, 255));
        javax.swing.GroupLayout pnlTarjetaResumenLayout = new javax.swing.GroupLayout(pnlTarjetaResumen);
        pnlTarjetaResumen.setLayout(pnlTarjetaResumenLayout);
        pnlTarjetaResumenLayout.setHorizontalGroup(
            pnlTarjetaResumenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaResumenLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(lblHResumen, javax.swing.GroupLayout.PREFERRED_SIZE, 320, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaResumenLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(lblEtCostoV, javax.swing.GroupLayout.PREFERRED_SIZE, 320, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaResumenLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(lblGrandeCosto, javax.swing.GroupLayout.PREFERRED_SIZE, 320, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaResumenLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(lblEtVig, javax.swing.GroupLayout.PREFERRED_SIZE, 320, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaResumenLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(lblNegVigencia, javax.swing.GroupLayout.PREFERRED_SIZE, 330, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaResumenLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(btnVerContrato, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlTarjetaResumenLayout.setVerticalGroup(
            pnlTarjetaResumenLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaResumenLayout.createSequentialGroup().addGap(10, 10, 10).addComponent(lblHResumen, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaResumenLayout.createSequentialGroup().addGap(46, 46, 46).addComponent(lblEtCostoV, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaResumenLayout.createSequentialGroup().addGap(66, 66, 66).addComponent(lblGrandeCosto, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaResumenLayout.createSequentialGroup().addGap(110, 110, 110).addComponent(lblEtVig, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaResumenLayout.createSequentialGroup().addGap(130, 130, 130).addComponent(lblNegVigencia, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaResumenLayout.createSequentialGroup().addGap(168, 168, 168).addComponent(btnVerContrato, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        lblHResumen.setName("lblHResumen"); // NOI18N
        lblHResumen.setText("Contrato de alquiler");
        lblHResumen.setForeground(new java.awt.Color(23, 35, 28));

        lblEtCostoV.setName("lblEtCostoV"); // NOI18N
        lblEtCostoV.setText("Costo de alquiler vigente");
        lblEtCostoV.setForeground(new java.awt.Color(98, 112, 95));

        lblGrandeCosto.setName("lblGrandeCosto"); // NOI18N
        lblGrandeCosto.setText("—");
        lblGrandeCosto.setForeground(new java.awt.Color(20, 99, 63));

        lblEtVig.setName("lblEtVig"); // NOI18N
        lblEtVig.setText("Vigencia del contrato");
        lblEtVig.setForeground(new java.awt.Color(98, 112, 95));

        lblNegVigencia.setName("lblNegVigencia"); // NOI18N
        lblNegVigencia.setText("—");
        lblNegVigencia.setForeground(new java.awt.Color(23, 35, 28));

        btnVerContrato.setName("btnVerContrato"); // NOI18N
        btnVerContrato.setText("Ver contrato");
        btnVerContrato.setForeground(new java.awt.Color(27, 94, 155));
        btnVerContrato.setOpaque(false);
        btnVerContrato.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnVerContratoActionPerformed(evt);
            }
        });

        pnlTarjetaTabla.setName("pnlTarjetaTabla"); // NOI18N
        pnlTarjetaTabla.setBackground(new java.awt.Color(255, 255, 255));
        javax.swing.GroupLayout pnlTarjetaTablaLayout = new javax.swing.GroupLayout(pnlTarjetaTabla);
        pnlTarjetaTabla.setLayout(pnlTarjetaTablaLayout);
        pnlTarjetaTablaLayout.setHorizontalGroup(
            pnlTarjetaTablaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaTablaLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(lblHTabla, javax.swing.GroupLayout.PREFERRED_SIZE, 400, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaTablaLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(btnFiltros, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(20, 20, 20))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaTablaLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 340, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(164, 164, 164))
            .addGroup(pnlTarjetaTablaLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(scrSedes, javax.swing.GroupLayout.DEFAULT_SIZE, 1100, Short.MAX_VALUE).addGap(20, 20, 20))
            .addGroup(pnlTarjetaTablaLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(btnNuevo, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaTablaLayout.createSequentialGroup().addGap(140, 140, 140).addComponent(btnModificar, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaTablaLayout.createSequentialGroup().addGap(280, 280, 280).addComponent(btnDesactivar, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaTablaLayout.createSequentialGroup().addGap(430, 430, 430).addComponent(btnExportar, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaTablaLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(lblNegTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 560, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(20, 20, 20))
        );
        pnlTarjetaTablaLayout.setVerticalGroup(
            pnlTarjetaTablaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaTablaLayout.createSequentialGroup().addGap(10, 10, 10).addComponent(lblHTabla, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaTablaLayout.createSequentialGroup().addGap(8, 8, 8).addComponent(btnFiltros, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaTablaLayout.createSequentialGroup().addGap(8, 8, 8).addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaTablaLayout.createSequentialGroup().addGap(52, 52, 52).addComponent(scrSedes, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE).addGap(64, 64, 64))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaTablaLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(btnNuevo, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(14, 14, 14))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaTablaLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(btnModificar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(14, 14, 14))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaTablaLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(btnDesactivar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(14, 14, 14))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaTablaLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(btnExportar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(14, 14, 14))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaTablaLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(lblNegTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(20, 20, 20))
        );

        lblHTabla.setName("lblHTabla"); // NOI18N
        lblHTabla.setText("Sedes registradas");
        lblHTabla.setForeground(new java.awt.Color(23, 35, 28));

        btnFiltros.setName("btnFiltros"); // NOI18N
        btnFiltros.setText("Filtros");
        btnFiltros.setForeground(new java.awt.Color(20, 99, 63));
        btnFiltros.setOpaque(false);
        btnFiltros.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFiltrosActionPerformed(evt);
            }
        });

        txtBuscar.setName("txtBuscar"); // NOI18N

        tblSedes.setName("tblSedes"); // NOI18N
        tblSedes.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "Código", "Sede", "Centro de costo", "Dirección", "Contacto", "Costo de alquiler", "Estado", "Acciones"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrSedes.setViewportView(tblSedes);

        btnNuevo.setName("btnNuevo"); // NOI18N
        btnNuevo.setText("+ Nuevo");
        btnNuevo.setBackground(new java.awt.Color(20, 99, 63));
        btnNuevo.setForeground(new java.awt.Color(255, 255, 255));
        btnNuevo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevoActionPerformed(evt);
            }
        });

        btnModificar.setName("btnModificar"); // NOI18N
        btnModificar.setText("Modificar");
        btnModificar.setForeground(new java.awt.Color(20, 99, 63));
        btnModificar.setOpaque(false);
        btnModificar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnModificarActionPerformed(evt);
            }
        });

        btnDesactivar.setName("btnDesactivar"); // NOI18N
        btnDesactivar.setText("Desactivar");
        btnDesactivar.setForeground(new java.awt.Color(192, 38, 45));
        btnDesactivar.setOpaque(false);
        btnDesactivar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDesactivarActionPerformed(evt);
            }
        });

        btnExportar.setName("btnExportar"); // NOI18N
        btnExportar.setText("Exportar a Excel");
        btnExportar.setForeground(new java.awt.Color(27, 94, 155));
        btnExportar.setOpaque(false);
        btnExportar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExportarActionPerformed(evt);
            }
        });

        lblNegTotal.setName("lblNegTotal"); // NOI18N
        lblNegTotal.setText("Total de alquileres activos: S/ 0.00 / mes");
        lblNegTotal.setForeground(new java.awt.Color(23, 35, 28));
        lblNegTotal.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        pnlTabContratos.setName("pnlTabContratos"); // NOI18N
        pnlTabContratos.setOpaque(false);
        javax.swing.GroupLayout pnlTabContratosLayout = new javax.swing.GroupLayout(pnlTabContratos);
        pnlTabContratos.setLayout(pnlTabContratosLayout);
        pnlTabContratosLayout.setHorizontalGroup(
            pnlTabContratosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabContratosLayout.createSequentialGroup().addComponent(pnlTarjetaCForm, javax.swing.GroupLayout.DEFAULT_SIZE, 1140, Short.MAX_VALUE))
            .addGroup(pnlTabContratosLayout.createSequentialGroup().addComponent(pnlTarjetaCTabla, javax.swing.GroupLayout.DEFAULT_SIZE, 1140, Short.MAX_VALUE))
        );
        pnlTabContratosLayout.setVerticalGroup(
            pnlTabContratosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabContratosLayout.createSequentialGroup().addGap(8, 8, 8).addComponent(pnlTarjetaCForm, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTabContratosLayout.createSequentialGroup().addGap(200, 200, 200).addComponent(pnlTarjetaCTabla, javax.swing.GroupLayout.DEFAULT_SIZE, 348, Short.MAX_VALUE))
        );

        pnlTarjetaCForm.setName("pnlTarjetaCForm"); // NOI18N
        pnlTarjetaCForm.setBackground(new java.awt.Color(255, 255, 255));
        javax.swing.GroupLayout pnlTarjetaCFormLayout = new javax.swing.GroupLayout(pnlTarjetaCForm);
        pnlTarjetaCForm.setLayout(pnlTarjetaCFormLayout);
        pnlTarjetaCFormLayout.setHorizontalGroup(
            pnlTarjetaCFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaCFormLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(lblHCForm, javax.swing.GroupLayout.PREFERRED_SIZE, 700, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCFormLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(lblEtCSede, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCFormLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(cmbCSede, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCFormLayout.createSequentialGroup().addGap(296, 296, 296).addComponent(lblEtCInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCFormLayout.createSequentialGroup().addGap(296, 296, 296).addComponent(txtCInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCFormLayout.createSequentialGroup().addGap(462, 462, 462).addComponent(lblEtCFin, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCFormLayout.createSequentialGroup().addGap(462, 462, 462).addComponent(txtCFin, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCFormLayout.createSequentialGroup().addGap(628, 628, 628).addComponent(lblEtCMonto, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCFormLayout.createSequentialGroup().addGap(628, 628, 628).addComponent(txtCMonto, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCFormLayout.createSequentialGroup().addGap(794, 794, 794).addComponent(lblEtCArrendador, javax.swing.GroupLayout.PREFERRED_SIZE, 326, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCFormLayout.createSequentialGroup().addGap(794, 794, 794).addComponent(txtCArrendador, javax.swing.GroupLayout.PREFERRED_SIZE, 326, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCFormLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(lblEtCObs, javax.swing.GroupLayout.PREFERRED_SIZE, 700, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCFormLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(txtCObs, javax.swing.GroupLayout.PREFERRED_SIZE, 760, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCFormLayout.createSequentialGroup().addGap(796, 796, 796).addComponent(btnCGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCFormLayout.createSequentialGroup().addGap(976, 976, 976).addComponent(btnCCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 144, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlTarjetaCFormLayout.setVerticalGroup(
            pnlTarjetaCFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaCFormLayout.createSequentialGroup().addGap(10, 10, 10).addComponent(lblHCForm, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCFormLayout.createSequentialGroup().addGap(44, 44, 44).addComponent(lblEtCSede, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCFormLayout.createSequentialGroup().addGap(64, 64, 64).addComponent(cmbCSede, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCFormLayout.createSequentialGroup().addGap(44, 44, 44).addComponent(lblEtCInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCFormLayout.createSequentialGroup().addGap(64, 64, 64).addComponent(txtCInicio, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCFormLayout.createSequentialGroup().addGap(44, 44, 44).addComponent(lblEtCFin, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCFormLayout.createSequentialGroup().addGap(64, 64, 64).addComponent(txtCFin, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCFormLayout.createSequentialGroup().addGap(44, 44, 44).addComponent(lblEtCMonto, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCFormLayout.createSequentialGroup().addGap(64, 64, 64).addComponent(txtCMonto, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCFormLayout.createSequentialGroup().addGap(44, 44, 44).addComponent(lblEtCArrendador, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCFormLayout.createSequentialGroup().addGap(64, 64, 64).addComponent(txtCArrendador, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCFormLayout.createSequentialGroup().addGap(108, 108, 108).addComponent(lblEtCObs, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCFormLayout.createSequentialGroup().addGap(128, 128, 128).addComponent(txtCObs, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCFormLayout.createSequentialGroup().addGap(128, 128, 128).addComponent(btnCGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCFormLayout.createSequentialGroup().addGap(128, 128, 128).addComponent(btnCCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        lblHCForm.setName("lblHCForm"); // NOI18N
        lblHCForm.setText("Datos del contrato");
        lblHCForm.setForeground(new java.awt.Color(23, 35, 28));

        lblEtCSede.setName("lblEtCSede"); // NOI18N
        lblEtCSede.setText("<html>Sede <font color=\"#C0262D\">*</font></html>");
        lblEtCSede.setForeground(new java.awt.Color(98, 112, 95));

        cmbCSede.setName("cmbCSede"); // NOI18N

        lblEtCInicio.setName("lblEtCInicio"); // NOI18N
        lblEtCInicio.setText("<html>Inicio de vigencia <font color=\"#C0262D\">*</font></html>");
        lblEtCInicio.setForeground(new java.awt.Color(98, 112, 95));

        txtCInicio.setName("txtCInicio"); // NOI18N

        lblEtCFin.setName("lblEtCFin"); // NOI18N
        lblEtCFin.setText("<html>Fin de vigencia <font color=\"#C0262D\">*</font></html>");
        lblEtCFin.setForeground(new java.awt.Color(98, 112, 95));

        txtCFin.setName("txtCFin"); // NOI18N

        lblEtCMonto.setName("lblEtCMonto"); // NOI18N
        lblEtCMonto.setText("<html>Monto mensual (S/) <font color=\"#C0262D\">*</font></html>");
        lblEtCMonto.setForeground(new java.awt.Color(98, 112, 95));

        txtCMonto.setName("txtCMonto"); // NOI18N

        lblEtCArrendador.setName("lblEtCArrendador"); // NOI18N
        lblEtCArrendador.setText("Arrendador / propietario");
        lblEtCArrendador.setForeground(new java.awt.Color(98, 112, 95));

        txtCArrendador.setName("txtCArrendador"); // NOI18N

        lblEtCObs.setName("lblEtCObs"); // NOI18N
        lblEtCObs.setText("Observaciones");
        lblEtCObs.setForeground(new java.awt.Color(98, 112, 95));

        txtCObs.setName("txtCObs"); // NOI18N

        btnCGuardar.setName("btnCGuardar"); // NOI18N
        btnCGuardar.setText("Guardar contrato");
        btnCGuardar.setBackground(new java.awt.Color(20, 99, 63));
        btnCGuardar.setForeground(new java.awt.Color(255, 255, 255));
        btnCGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCGuardarActionPerformed(evt);
            }
        });

        btnCCancelar.setName("btnCCancelar"); // NOI18N
        btnCCancelar.setText("Cancelar");
        btnCCancelar.setForeground(new java.awt.Color(20, 99, 63));
        btnCCancelar.setOpaque(false);
        btnCCancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCCancelarActionPerformed(evt);
            }
        });

        pnlTarjetaCTabla.setName("pnlTarjetaCTabla"); // NOI18N
        pnlTarjetaCTabla.setBackground(new java.awt.Color(255, 255, 255));
        javax.swing.GroupLayout pnlTarjetaCTablaLayout = new javax.swing.GroupLayout(pnlTarjetaCTabla);
        pnlTarjetaCTabla.setLayout(pnlTarjetaCTablaLayout);
        pnlTarjetaCTablaLayout.setHorizontalGroup(
            pnlTarjetaCTablaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaCTablaLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(lblHCTabla, javax.swing.GroupLayout.PREFERRED_SIZE, 400, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaCTablaLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(cmbCFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(20, 20, 20))
            .addGroup(pnlTarjetaCTablaLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(scrContratos, javax.swing.GroupLayout.DEFAULT_SIZE, 1100, Short.MAX_VALUE).addGap(20, 20, 20))
            .addGroup(pnlTarjetaCTablaLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(btnCModificar, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCTablaLayout.createSequentialGroup().addGap(160, 160, 160).addComponent(btnCRescindir, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCTablaLayout.createSequentialGroup().addGap(300, 300, 300).addComponent(btnCEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCTablaLayout.createSequentialGroup().addGap(440, 440, 440).addComponent(btnCExportar, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaCTablaLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(lblNegCResumen, javax.swing.GroupLayout.PREFERRED_SIZE, 560, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(20, 20, 20))
        );
        pnlTarjetaCTablaLayout.setVerticalGroup(
            pnlTarjetaCTablaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaCTablaLayout.createSequentialGroup().addGap(10, 10, 10).addComponent(lblHCTabla, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCTablaLayout.createSequentialGroup().addGap(8, 8, 8).addComponent(cmbCFiltro, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCTablaLayout.createSequentialGroup().addGap(52, 52, 52).addComponent(scrContratos, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE).addGap(64, 64, 64))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaCTablaLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(btnCModificar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(14, 14, 14))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaCTablaLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(btnCRescindir, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(14, 14, 14))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaCTablaLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(btnCEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(14, 14, 14))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaCTablaLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(btnCExportar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(14, 14, 14))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaCTablaLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(lblNegCResumen, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(20, 20, 20))
        );

        lblHCTabla.setName("lblHCTabla"); // NOI18N
        lblHCTabla.setText("Contratos de alquiler");
        lblHCTabla.setForeground(new java.awt.Color(23, 35, 28));

        cmbCFiltro.setName("cmbCFiltro"); // NOI18N

        tblContratos.setName("tblContratos"); // NOI18N
        tblContratos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "Sede", "Inicio", "Fin", "Monto mensual", "Arrendador", "Estado", "Observaciones"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrContratos.setViewportView(tblContratos);

        btnCModificar.setName("btnCModificar"); // NOI18N
        btnCModificar.setText("Modificar");
        btnCModificar.setForeground(new java.awt.Color(20, 99, 63));
        btnCModificar.setOpaque(false);
        btnCModificar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCModificarActionPerformed(evt);
            }
        });

        btnCRescindir.setName("btnCRescindir"); // NOI18N
        btnCRescindir.setText("Rescindir");
        btnCRescindir.setForeground(new java.awt.Color(192, 38, 45));
        btnCRescindir.setOpaque(false);
        btnCRescindir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCRescindirActionPerformed(evt);
            }
        });

        btnCEliminar.setName("btnCEliminar"); // NOI18N
        btnCEliminar.setText("Eliminar");
        btnCEliminar.setForeground(new java.awt.Color(192, 38, 45));
        btnCEliminar.setOpaque(false);
        btnCEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCEliminarActionPerformed(evt);
            }
        });

        btnCExportar.setName("btnCExportar"); // NOI18N
        btnCExportar.setText("Exportar a Excel");
        btnCExportar.setForeground(new java.awt.Color(27, 94, 155));
        btnCExportar.setOpaque(false);
        btnCExportar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCExportarActionPerformed(evt);
            }
        });

        lblNegCResumen.setName("lblNegCResumen"); // NOI18N
        lblNegCResumen.setText("Contratos vigentes: 0");
        lblNegCResumen.setForeground(new java.awt.Color(23, 35, 28));
        lblNegCResumen.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        pnlTabCentros.setName("pnlTabCentros"); // NOI18N
        pnlTabCentros.setOpaque(false);
        javax.swing.GroupLayout pnlTabCentrosLayout = new javax.swing.GroupLayout(pnlTabCentros);
        pnlTabCentros.setLayout(pnlTabCentrosLayout);
        pnlTabCentrosLayout.setHorizontalGroup(
            pnlTabCentrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabCentrosLayout.createSequentialGroup().addComponent(pnlTarjetaCcForm, javax.swing.GroupLayout.DEFAULT_SIZE, 1140, Short.MAX_VALUE))
            .addGroup(pnlTabCentrosLayout.createSequentialGroup().addComponent(pnlTarjetaCcTabla, javax.swing.GroupLayout.DEFAULT_SIZE, 1140, Short.MAX_VALUE))
        );
        pnlTabCentrosLayout.setVerticalGroup(
            pnlTabCentrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTabCentrosLayout.createSequentialGroup().addGap(8, 8, 8).addComponent(pnlTarjetaCcForm, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTabCentrosLayout.createSequentialGroup().addGap(180, 180, 180).addComponent(pnlTarjetaCcTabla, javax.swing.GroupLayout.DEFAULT_SIZE, 368, Short.MAX_VALUE))
        );

        pnlTarjetaCcForm.setName("pnlTarjetaCcForm"); // NOI18N
        pnlTarjetaCcForm.setBackground(new java.awt.Color(255, 255, 255));
        javax.swing.GroupLayout pnlTarjetaCcFormLayout = new javax.swing.GroupLayout(pnlTarjetaCcForm);
        pnlTarjetaCcForm.setLayout(pnlTarjetaCcFormLayout);
        pnlTarjetaCcFormLayout.setHorizontalGroup(
            pnlTarjetaCcFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaCcFormLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(lblHCcForm, javax.swing.GroupLayout.PREFERRED_SIZE, 700, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCcFormLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(lblEtCcCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCcFormLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(txtCcCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCcFormLayout.createSequentialGroup().addGap(186, 186, 186).addComponent(lblEtCcNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCcFormLayout.createSequentialGroup().addGap(186, 186, 186).addComponent(txtCcNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCcFormLayout.createSequentialGroup().addGap(502, 502, 502).addComponent(lblEtCcDesc, javax.swing.GroupLayout.PREFERRED_SIZE, 400, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCcFormLayout.createSequentialGroup().addGap(502, 502, 502).addComponent(txtCcDescripcion, javax.swing.GroupLayout.PREFERRED_SIZE, 400, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCcFormLayout.createSequentialGroup().addGap(918, 918, 918).addComponent(lblEtCcEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCcFormLayout.createSequentialGroup().addGap(918, 918, 918).addComponent(cmbCcEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 202, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCcFormLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(btnCcGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCcFormLayout.createSequentialGroup().addGap(200, 200, 200).addComponent(btnCcCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlTarjetaCcFormLayout.setVerticalGroup(
            pnlTarjetaCcFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaCcFormLayout.createSequentialGroup().addGap(10, 10, 10).addComponent(lblHCcForm, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCcFormLayout.createSequentialGroup().addGap(44, 44, 44).addComponent(lblEtCcCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCcFormLayout.createSequentialGroup().addGap(64, 64, 64).addComponent(txtCcCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCcFormLayout.createSequentialGroup().addGap(44, 44, 44).addComponent(lblEtCcNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCcFormLayout.createSequentialGroup().addGap(64, 64, 64).addComponent(txtCcNombre, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCcFormLayout.createSequentialGroup().addGap(44, 44, 44).addComponent(lblEtCcDesc, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCcFormLayout.createSequentialGroup().addGap(64, 64, 64).addComponent(txtCcDescripcion, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCcFormLayout.createSequentialGroup().addGap(44, 44, 44).addComponent(lblEtCcEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCcFormLayout.createSequentialGroup().addGap(64, 64, 64).addComponent(cmbCcEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCcFormLayout.createSequentialGroup().addGap(110, 110, 110).addComponent(btnCcGuardar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCcFormLayout.createSequentialGroup().addGap(110, 110, 110).addComponent(btnCcCancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        lblHCcForm.setName("lblHCcForm"); // NOI18N
        lblHCcForm.setText("Datos del centro de costo");
        lblHCcForm.setForeground(new java.awt.Color(23, 35, 28));

        lblEtCcCodigo.setName("lblEtCcCodigo"); // NOI18N
        lblEtCcCodigo.setText("<html>Código <font color=\"#C0262D\">*</font></html>");
        lblEtCcCodigo.setForeground(new java.awt.Color(98, 112, 95));

        txtCcCodigo.setName("txtCcCodigo"); // NOI18N

        lblEtCcNombre.setName("lblEtCcNombre"); // NOI18N
        lblEtCcNombre.setText("<html>Nombre <font color=\"#C0262D\">*</font></html>");
        lblEtCcNombre.setForeground(new java.awt.Color(98, 112, 95));

        txtCcNombre.setName("txtCcNombre"); // NOI18N

        lblEtCcDesc.setName("lblEtCcDesc"); // NOI18N
        lblEtCcDesc.setText("Descripción");
        lblEtCcDesc.setForeground(new java.awt.Color(98, 112, 95));

        txtCcDescripcion.setName("txtCcDescripcion"); // NOI18N

        lblEtCcEstado.setName("lblEtCcEstado"); // NOI18N
        lblEtCcEstado.setText("<html>Estado <font color=\"#C0262D\">*</font></html>");
        lblEtCcEstado.setForeground(new java.awt.Color(98, 112, 95));

        cmbCcEstado.setName("cmbCcEstado"); // NOI18N
        cmbCcEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Activo", "Inactivo" }));

        btnCcGuardar.setName("btnCcGuardar"); // NOI18N
        btnCcGuardar.setText("Guardar centro");
        btnCcGuardar.setBackground(new java.awt.Color(20, 99, 63));
        btnCcGuardar.setForeground(new java.awt.Color(255, 255, 255));
        btnCcGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCcGuardarActionPerformed(evt);
            }
        });

        btnCcCancelar.setName("btnCcCancelar"); // NOI18N
        btnCcCancelar.setText("Cancelar");
        btnCcCancelar.setForeground(new java.awt.Color(20, 99, 63));
        btnCcCancelar.setOpaque(false);
        btnCcCancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCcCancelarActionPerformed(evt);
            }
        });

        pnlTarjetaCcTabla.setName("pnlTarjetaCcTabla"); // NOI18N
        pnlTarjetaCcTabla.setBackground(new java.awt.Color(255, 255, 255));
        javax.swing.GroupLayout pnlTarjetaCcTablaLayout = new javax.swing.GroupLayout(pnlTarjetaCcTabla);
        pnlTarjetaCcTabla.setLayout(pnlTarjetaCcTablaLayout);
        pnlTarjetaCcTablaLayout.setHorizontalGroup(
            pnlTarjetaCcTablaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaCcTablaLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(lblHCcTabla, javax.swing.GroupLayout.PREFERRED_SIZE, 500, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCcTablaLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(scrCentros, javax.swing.GroupLayout.DEFAULT_SIZE, 1100, Short.MAX_VALUE).addGap(20, 20, 20))
            .addGroup(pnlTarjetaCcTablaLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(btnCcModificar, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCcTablaLayout.createSequentialGroup().addGap(160, 160, 160).addComponent(btnCcEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCcTablaLayout.createSequentialGroup().addGap(300, 300, 300).addComponent(btnCcExportar, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaCcTablaLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(lblNegCcResumen, javax.swing.GroupLayout.PREFERRED_SIZE, 560, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(20, 20, 20))
        );
        pnlTarjetaCcTablaLayout.setVerticalGroup(
            pnlTarjetaCcTablaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaCcTablaLayout.createSequentialGroup().addGap(10, 10, 10).addComponent(lblHCcTabla, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaCcTablaLayout.createSequentialGroup().addGap(44, 44, 44).addComponent(scrCentros, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE).addGap(64, 64, 64))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaCcTablaLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(btnCcModificar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(14, 14, 14))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaCcTablaLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(btnCcEliminar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(14, 14, 14))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaCcTablaLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(btnCcExportar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(14, 14, 14))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaCcTablaLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(lblNegCcResumen, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(20, 20, 20))
        );

        lblHCcTabla.setName("lblHCcTabla"); // NOI18N
        lblHCcTabla.setText("Centros de costo registrados");
        lblHCcTabla.setForeground(new java.awt.Color(23, 35, 28));

        tblCentros.setName("tblCentros"); // NOI18N
        tblCentros.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "Código", "Nombre", "Descripción", "Sedes asignadas", "Estado"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrCentros.setViewportView(tblCentros);

        btnCcModificar.setName("btnCcModificar"); // NOI18N
        btnCcModificar.setText("Modificar");
        btnCcModificar.setForeground(new java.awt.Color(20, 99, 63));
        btnCcModificar.setOpaque(false);
        btnCcModificar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCcModificarActionPerformed(evt);
            }
        });

        btnCcEliminar.setName("btnCcEliminar"); // NOI18N
        btnCcEliminar.setText("Eliminar");
        btnCcEliminar.setForeground(new java.awt.Color(192, 38, 45));
        btnCcEliminar.setOpaque(false);
        btnCcEliminar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCcEliminarActionPerformed(evt);
            }
        });

        btnCcExportar.setName("btnCcExportar"); // NOI18N
        btnCcExportar.setText("Exportar a Excel");
        btnCcExportar.setForeground(new java.awt.Color(27, 94, 155));
        btnCcExportar.setOpaque(false);
        btnCcExportar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCcExportarActionPerformed(evt);
            }
        });

        lblNegCcResumen.setName("lblNegCcResumen"); // NOI18N
        lblNegCcResumen.setText("Total de centros: 0");
        lblNegCcResumen.setForeground(new java.awt.Color(23, 35, 28));
        lblNegCcResumen.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(fondo, javax.swing.GroupLayout.DEFAULT_SIZE, 1220, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(fondo, javax.swing.GroupLayout.DEFAULT_SIZE, 712, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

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
        editandoContrato = claveContrato(c);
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
        javax.swing.JOptionPane.showMessageDialog(this, m, "Sedes", javax.swing.JOptionPane.WARNING_MESSAGE);
    }

    private void info(String m) {
        javax.swing.JOptionPane.showMessageDialog(this, m, "Sedes", javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }

    private boolean confirmar(String m) {
        return javax.swing.JOptionPane.showConfirmDialog(this, m, "Sedes", javax.swing.JOptionPane.YES_NO_OPTION)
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
            lblNegVigencia.setForeground(Estilo.TEXTO);
        } else if (c == null) {
            lblGrandeCosto.setText(Formato.dinero(s.getCostoMensual()) + " / mes");
            lblNegVigencia.setText("Sin contrato vigente");
            lblNegVigencia.setForeground(Estilo.ROJO);
        } else {
            lblGrandeCosto.setText(Formato.dinero(c.getMontoMensual()) + " / mes");
            lblNegVigencia.setText(Formato.fecha(c.getFechaInicio()) + " - " + Formato.fecha(c.getFechaFin())
                    + "  (" + c.estado(java.time.LocalDate.now()) + ")");
            lblNegVigencia.setForeground(Estilo.TEXTO);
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
            ContratoAlquilerDialog.mostrar(this, c);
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

    private static String claveContrato(ContratoAlquiler c) {
        return c.getSedeId() + "|" + c.getFechaInicio();
    }

    private ContratoAlquiler buscarContrato(String clave) {
        for (ContratoAlquiler c : DatosCompartidos.CONTRATOS) {
            if (claveContrato(c).equals(clave)) {
                return c;
            }
        }
        return null;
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
        for (ContratoAlquiler o : DatosCompartidos.CONTRATOS) {
            if (!claveContrato(o).equals(editandoContrato) && o.getSedeId().equals(sede) && !o.isRescindido()
                    && o.seCruzaCon(ini, fin)) {
                aviso("Se cruza con otro contrato de esta sede (" + Formato.fecha(o.getFechaInicio()) + " al "
                        + Formato.fecha(o.getFechaFin()) + "). Ajusta las fechas o rescinde el anterior.");
                return;
            }
        }
        ContratoAlquiler c = editandoContrato == null ? null : buscarContrato(editandoContrato);
        boolean nuevo = c == null;
        if (nuevo) {
            c = new ContratoAlquiler();
        }
        c.setSedeId(sede);
        c.setFechaInicio(ini);
        c.setFechaFin(fin);
        c.setMontoMensual(monto);
        c.setArrendador(txtCArrendador.getText().trim());
        c.setObservaciones(txtCObs.getText().trim());
        if (nuevo) {
            DatosCompartidos.CONTRATOS.add(c);
        }
        DatosCompartidos.sincronizarCostosConContratos();
        DatosCompartidos.notificarCambio();
        limpiarContrato();
        info("Contrato guardado. El costo de alquiler de la sede se actualizó.");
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
        txtCcCodigo.setText(DatosCompartidos.nuevoIdCentro());
        txtCcCodigo.setEnabled(true);
        txtCcNombre.setText("");
        txtCcDescripcion.setText("");
        cmbCcEstado.setSelectedIndex(0);
        btnCcGuardar.setText("Guardar centro");
    }

    private void guardarCentro() {
        String cod = txtCcCodigo.getText().trim().toUpperCase();
        String nom = txtCcNombre.getText().trim();
        boolean activo = "Activo".equals(cmbCcEstado.getSelectedItem());
        if (editandoCentro == null && !cod.matches("CC-\\d{3}")) {
            aviso("El código debe tener el formato CC-001.");
            return;
        }
        if (nom.isEmpty()) {
            aviso("Escribe el nombre del centro de costo.");
            return;
        }
        if (editandoCentro == null && DatosCompartidos.buscarCentro(cod) != null) {
            aviso("Ya existe el centro de costo " + cod + ".");
            return;
        }
        CentroCosto c = editandoCentro == null ? new CentroCosto(cod, nom, "", true) : DatosCompartidos.buscarCentro(editandoCentro);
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
            DatosCompartidos.CENTROS.add(c);
        }
        DatosCompartidos.notificarCambio();
        limpiarCentro();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnCCancelar;
    private javax.swing.JButton btnCcCancelar;
    private javax.swing.JButton btnCcEliminar;
    private javax.swing.JButton btnCcExportar;
    private javax.swing.JButton btnCcGuardar;
    private javax.swing.JButton btnCcModificar;
    private javax.swing.JButton btnCEliminar;
    private javax.swing.JButton btnCExportar;
    private javax.swing.JButton btnCGuardar;
    private javax.swing.JButton btnCModificar;
    private javax.swing.JButton btnCRescindir;
    private javax.swing.JButton btnDesactivar;
    private javax.swing.JButton btnExportar;
    private javax.swing.JButton btnFiltros;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnMenu;
    private javax.swing.JButton btnModificar;
    private javax.swing.JButton btnNuevo;
    private javax.swing.JButton btnSalir;
    private javax.swing.JButton btnVerContrato;
    private javax.swing.JComboBox<String> cmbCcEstado;
    private javax.swing.JComboBox<Opcion> cmbCentro;
    private javax.swing.JComboBox<Opcion> cmbCFiltro;
    private javax.swing.JComboBox<Opcion> cmbCSede;
    private javax.swing.JComboBox<String> cmbEstado;
    private javax.swing.JPanel fondo;
    private javax.swing.JLabel lblEtCArrendador;
    private javax.swing.JLabel lblEtCcCodigo;
    private javax.swing.JLabel lblEtCcDesc;
    private javax.swing.JLabel lblEtCcEstado;
    private javax.swing.JLabel lblEtCcNombre;
    private javax.swing.JLabel lblEtCentro;
    private javax.swing.JLabel lblEtCFin;
    private javax.swing.JLabel lblEtCInicio;
    private javax.swing.JLabel lblEtCMonto;
    private javax.swing.JLabel lblEtCObs;
    private javax.swing.JLabel lblEtCodigo;
    private javax.swing.JLabel lblEtContacto;
    private javax.swing.JLabel lblEtCostoV;
    private javax.swing.JLabel lblEtCSede;
    private javax.swing.JLabel lblEtDireccion;
    private javax.swing.JLabel lblEtEstado;
    private javax.swing.JLabel lblEtNombre;
    private javax.swing.JLabel lblEtVig;
    private javax.swing.JLabel lblGrandeCosto;
    private javax.swing.JLabel lblHCcForm;
    private javax.swing.JLabel lblHCcTabla;
    private javax.swing.JLabel lblHCForm;
    private javax.swing.JLabel lblHCTabla;
    private javax.swing.JLabel lblHDatos;
    private javax.swing.JLabel lblHResumen;
    private javax.swing.JLabel lblHTabla;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblNegCcResumen;
    private javax.swing.JLabel lblNegCResumen;
    private javax.swing.JLabel lblNegTotal;
    private javax.swing.JLabel lblNegVigencia;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblUsuario;
    private javax.swing.JPanel pnlCabecera;
    private javax.swing.JPanel pnlContenido;
    private javax.swing.JPanel pnlTabCentros;
    private javax.swing.JPanel pnlTabContratos;
    private javax.swing.JPanel pnlTabSedes;
    private javax.swing.JPanel pnlTarjetaCcForm;
    private javax.swing.JPanel pnlTarjetaCcTabla;
    private javax.swing.JPanel pnlTarjetaCForm;
    private javax.swing.JPanel pnlTarjetaCTabla;
    private javax.swing.JPanel pnlTarjetaDatos;
    private javax.swing.JPanel pnlTarjetaResumen;
    private javax.swing.JPanel pnlTarjetaTabla;
    private javax.swing.JScrollPane scrCentros;
    private javax.swing.JScrollPane scrContratos;
    private javax.swing.JScrollPane scrSedes;
    private javax.swing.JTabbedPane tabs;
    private javax.swing.JTable tblCentros;
    private javax.swing.JTable tblContratos;
    private javax.swing.JTable tblSedes;
    private javax.swing.JTextField txtBuscar;
    private javax.swing.JTextField txtCArrendador;
    private javax.swing.JTextField txtCcCodigo;
    private javax.swing.JTextField txtCcDescripcion;
    private javax.swing.JTextField txtCcNombre;
    private javax.swing.JFormattedTextField txtCFin;
    private javax.swing.JFormattedTextField txtCInicio;
    private javax.swing.JTextField txtCMonto;
    private javax.swing.JTextField txtCObs;
    private javax.swing.JTextField txtCodigo;
    private javax.swing.JTextField txtContacto;
    private javax.swing.JTextField txtDireccion;
    private javax.swing.JTextField txtNombre;
    // End of variables declaration//GEN-END:variables
}
