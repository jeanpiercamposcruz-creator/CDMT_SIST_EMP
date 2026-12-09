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

    /**
     * Construye la interfaz a mano con el tema Bento cálido de {@link Tema}: lienzo {@code #F3F0E8}, tarjetas
     * {@code #FAF9F5} redondeadas (arc 20) con borde {@code #E2DDD2}, pestañas de píldora deslizante y cada pestaña
     * en un {@code JScrollPane} vertical para pantallas de 1366x768. Ya no es un formulario de NetBeans.
     */
    private void initComponents() {
        fondo = Tema.lienzo();
        fondo.setName("fondo");

        lblLogo = new javax.swing.JLabel();
        lblLogo.setName("lblLogo");
        lblLogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/logo_cabecera.png")));
        lblUsuario = new javax.swing.JLabel("usuario · ADM");
        lblUsuario.setName("lblUsuario");
        lblUsuario.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        btnSalir = Tema.botonContorno("Salir", Tema.VERDE);
        btnSalir.setName("btnSalir");
        btnSalir.addActionListener(this::btnSalirActionPerformed);
        btnMenu = Tema.botonContorno("← Menú", Tema.VERDE);
        btnMenu.setName("btnMenu");
        btnMenu.addActionListener(this::btnMenuActionPerformed);
        pnlCabecera = Tema.cabecera(lblLogo, lblUsuario, btnMenu, btnSalir);

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        setTitle("ERP · Consorcio Deportivo Madrid Trujillo — Gestión de Sedes y Centros de Costo");
        setMinimumSize(new java.awt.Dimension(1100, 680));

        lblTitulo = Tema.titulo("Gestión de Sedes y Centros de Costo", "sedes");
        lblTitulo.setName("lblTitulo");

        construirTabSedes();
        construirTabContratos();
        construirTabCentros();

        tabs = new Tema.Pestanas();
        tabs.setName("tabs");
        tabs.addTab("Sedes", Tema.envolverEnScroll(pnlTabSedes));
        tabs.addTab("Contratos de Alquiler", Tema.envolverEnScroll(pnlTabContratos));
        tabs.addTab("Centros de Costo", Tema.envolverEnScroll(pnlTabCentros));

        pnlContenido = new javax.swing.JPanel(new java.awt.BorderLayout(0, 12));
        pnlContenido.setName("pnlContenido");
        pnlContenido.setOpaque(false);
        pnlContenido.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 22, 0, 22));
        javax.swing.JPanel norte = new javax.swing.JPanel(new java.awt.BorderLayout());
        norte.setOpaque(false);
        norte.setBorder(javax.swing.BorderFactory.createEmptyBorder(2, 0, 0, 0));
        norte.add(lblTitulo, java.awt.BorderLayout.CENTER);
        pnlContenido.add(norte, java.awt.BorderLayout.NORTH);
        pnlContenido.add(tabs, java.awt.BorderLayout.CENTER);

        fondo.add(pnlCabecera, java.awt.BorderLayout.NORTH);
        fondo.add(pnlContenido, java.awt.BorderLayout.CENTER);
        getContentPane().setLayout(new java.awt.BorderLayout());
        getContentPane().add(fondo, java.awt.BorderLayout.CENTER);
    }

    // ------------------------------------------------------------------ pestaña Sedes

    private void construirTabSedes() {
        lblHDatos = Tema.tituloSeccion("Datos de la sede");
        lblEtCodigo = etiquetaObligatoria("Código de sede", true);
        txtCodigo = new com.cdtm.erp.util.Campo().mayusculas(3);
        txtCodigo.setName("txtCodigo");
        lblEtNombre = etiquetaObligatoria("Nombre de la sede", true);
        txtNombre = new javax.swing.JTextField();
        txtNombre.setName("txtNombre");
        lblEtDireccion = etiquetaObligatoria("Dirección", true);
        txtDireccion = new javax.swing.JTextField();
        txtDireccion.setName("txtDireccion");
        lblEtContacto = etiquetaObligatoria("Contacto", true);
        txtContacto = new com.cdtm.erp.util.Campo().digitos(9);
        txtContacto.setName("txtContacto");
        lblEtCentro = etiquetaObligatoria("Centro de costo", true);
        cmbCentro = new javax.swing.JComboBox<>();
        cmbCentro.setName("cmbCentro");
        lblEtEstado = etiquetaObligatoria("Estado", true);
        cmbEstado = new javax.swing.JComboBox<>();
        cmbEstado.setName("cmbEstado");
        cmbEstado.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Activa", "Inactiva" }));
        btnGuardar = Tema.botonRelleno("Guardar sede", Tema.VERDE);
        btnGuardar.setName("btnGuardar");
        btnGuardar.addActionListener(this::btnGuardarActionPerformed);
        btnCancelar = Tema.botonContorno("Cancelar", Tema.VERDE);
        btnCancelar.setName("btnCancelar");
        btnCancelar.addActionListener(this::btnCancelarActionPerformed);

        // ---- tarjeta de datos
        pnlTarjetaDatos = new Tema.Tarjeta(new java.awt.GridBagLayout());
        pnlTarjetaDatos.setName("tarjetaDatos");
        pnlTarjetaDatos.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 16, 18));
        java.awt.GridBagConstraints g = new java.awt.GridBagConstraints();
        g.fill = java.awt.GridBagConstraints.HORIZONTAL;
        g.anchor = java.awt.GridBagConstraints.NORTHWEST;
        g.gridx = 0;
        g.gridy = 0;
        g.gridwidth = 3;
        g.weightx = 1;
        g.insets = new java.awt.Insets(0, 0, 10, 0);
        pnlTarjetaDatos.add(lblHDatos, g);
        g.gridwidth = 1;
        double[] pesos = {0.8, 1.3, 1.7};
        javax.swing.JLabel[] et1 = {lblEtCodigo, lblEtNombre, lblEtDireccion};
        javax.swing.JComponent[] cp1 = {txtCodigo, txtNombre, txtDireccion};
        javax.swing.JLabel[] et2 = {lblEtContacto, lblEtCentro, lblEtEstado};
        javax.swing.JComponent[] cp2 = {txtContacto, cmbCentro, cmbEstado};
        for (int i = 0; i < 3; i++) {
            g.weightx = pesos[i];
            g.insets = new java.awt.Insets(0, 0, 8, i == 2 ? 0 : 14);
            g.gridx = i;
            g.gridy = 1;
            pnlTarjetaDatos.add(campo(et1[i], cp1[i]), g);
            g.gridy = 2;
            pnlTarjetaDatos.add(campo(et2[i], cp2[i]), g);
        }
        g.gridx = 0;
        g.gridy = 3;
        g.gridwidth = 3;
        g.weightx = 1;
        g.insets = new java.awt.Insets(6, 0, 0, 0);
        pnlTarjetaDatos.add(filaBotones(btnGuardar, btnCancelar), g);

        // ---- tarjeta de resumen del contrato vigente
        lblHResumen = Tema.tituloSeccion("Contrato de alquiler");
        lblEtCostoV = Tema.etiqueta("Costo de alquiler vigente");
        lblEtCostoV.setName("lblEtCostoV");
        lblGrandeCosto = new javax.swing.JLabel("—");
        lblGrandeCosto.setName("lblGrandeCosto");
        lblGrandeCosto.setFont(Estilo.negrita(20));
        lblGrandeCosto.setForeground(Tema.VERDE);
        lblEtVig = Tema.etiqueta("Vigencia del contrato");
        lblEtVig.setName("lblEtVig");
        lblNegVigencia = new javax.swing.JLabel("—");
        lblNegVigencia.setName("lblNegVigencia");
        lblNegVigencia.setForeground(Tema.TEXTO);
        btnVerContrato = Tema.botonContorno("Ver contrato", Tema.DORADO_OSC);
        btnVerContrato.setName("btnVerContrato");
        btnVerContrato.addActionListener(this::btnVerContratoActionPerformed);

        pnlTarjetaResumen = new Tema.Tarjeta(new java.awt.GridBagLayout());
        pnlTarjetaResumen.setName("tarjetaResumen");
        pnlTarjetaResumen.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 16, 18));
        pnlTarjetaResumen.setPreferredSize(new java.awt.Dimension(350, 200));
        java.awt.GridBagConstraints r = new java.awt.GridBagConstraints();
        r.gridx = 0;
        r.weightx = 1;
        r.fill = java.awt.GridBagConstraints.HORIZONTAL;
        r.anchor = java.awt.GridBagConstraints.NORTHWEST;
        r.gridy = 0;
        r.insets = new java.awt.Insets(0, 0, 12, 0);
        pnlTarjetaResumen.add(lblHResumen, r);
        r.gridy = 1;
        r.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlTarjetaResumen.add(lblEtCostoV, r);
        r.gridy = 2;
        r.insets = new java.awt.Insets(0, 0, 10, 0);
        pnlTarjetaResumen.add(lblGrandeCosto, r);
        r.gridy = 3;
        r.insets = new java.awt.Insets(0, 0, 2, 0);
        pnlTarjetaResumen.add(lblEtVig, r);
        r.gridy = 4;
        r.insets = new java.awt.Insets(0, 0, 8, 0);
        pnlTarjetaResumen.add(lblNegVigencia, r);
        r.gridy = 5;
        r.weighty = 1;
        r.fill = java.awt.GridBagConstraints.NONE;
        r.anchor = java.awt.GridBagConstraints.SOUTHWEST;
        r.insets = new java.awt.Insets(0, 0, 0, 0);
        pnlTarjetaResumen.add(btnVerContrato, r);

        // ---- tarjeta de la tabla de sedes
        lblHTabla = Tema.tituloSeccion("Sedes registradas");
        btnFiltros = Tema.botonContorno("Filtros", Tema.VERDE);
        btnFiltros.setName("btnFiltros");
        btnFiltros.addActionListener(this::btnFiltrosActionPerformed);
        txtBuscar = new javax.swing.JTextField();
        txtBuscar.setName("txtBuscar");
        txtBuscar.setToolTipText("Busca por código, nombre o dirección mientras escribes");
        txtBuscar.setPreferredSize(new java.awt.Dimension(260, 36));
        tblSedes = new javax.swing.JTable();
        tblSedes.setName("tblSedes");
        scrSedes = new javax.swing.JScrollPane(tblSedes);
        scrSedes.setPreferredSize(new java.awt.Dimension(400, 300));
        btnNuevo = Tema.botonRelleno("+ Nuevo", Tema.VERDE);
        btnNuevo.setName("btnNuevo");
        btnNuevo.addActionListener(this::btnNuevoActionPerformed);
        btnModificar = Tema.botonContorno("Modificar", Tema.VERDE);
        btnModificar.setName("btnModificar");
        btnModificar.addActionListener(this::btnModificarActionPerformed);
        btnDesactivar = Tema.botonContorno("Desactivar", Tema.TEXTO_CORAL);
        btnDesactivar.setName("btnDesactivar");
        btnDesactivar.addActionListener(this::btnDesactivarActionPerformed);
        btnExportar = Tema.botonContorno("Exportar a Excel", Tema.DORADO_OSC);
        btnExportar.setName("btnExportar");
        btnExportar.addActionListener(this::btnExportarActionPerformed);
        lblNegTotal = new Tema.PildoraLabel("Total de alquileres activos: S/ 0.00 / mes", Tema.MENTA, Tema.VERDE);

        javax.swing.JPanel herramientas = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 0));
        herramientas.setOpaque(false);
        herramientas.add(txtBuscar);
        herramientas.add(btnFiltros);
        pnlTarjetaTabla = tarjetaTabla(lblHTabla, herramientas, scrSedes,
                filaBotones(btnNuevo, btnModificar, btnDesactivar, btnExportar), lblNegTotal);

        // ---- composición de la pestaña
        javax.swing.JPanel arriba = new javax.swing.JPanel(new java.awt.BorderLayout(14, 0));
        arriba.setOpaque(false);
        arriba.add(pnlTarjetaDatos, java.awt.BorderLayout.CENTER);
        arriba.add(pnlTarjetaResumen, java.awt.BorderLayout.EAST);
        pnlTabSedes = new javax.swing.JPanel(new java.awt.BorderLayout(0, 14));
        pnlTabSedes.setName("pnlTabSedes");
        pnlTabSedes.setOpaque(false);
        pnlTabSedes.add(arriba, java.awt.BorderLayout.NORTH);
        pnlTabSedes.add(pnlTarjetaTabla, java.awt.BorderLayout.CENTER);
    }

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

    // Componentes de la interfaz
    private javax.swing.JButton btnCancelar;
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
    private Tema.Pestanas tabs;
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
}
