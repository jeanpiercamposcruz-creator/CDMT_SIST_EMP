package com.cdtm.erp.view;

import com.cdtm.erp.model.CertificacionPersonal;
import com.cdtm.erp.model.Deporte;
import com.cdtm.erp.model.Horario;
import com.cdtm.erp.model.MovimientoCaja;
import com.cdtm.erp.model.Sede;
import com.cdtm.erp.service.DatosCompartidos;
import com.cdtm.erp.util.Campo;
import com.cdtm.erp.util.CampoFecha;
import com.cdtm.erp.util.CeldaAcciones;
import com.cdtm.erp.util.Combos;
import com.cdtm.erp.util.Estilo;
import com.cdtm.erp.util.ExportadorXlsx;
import com.cdtm.erp.util.Finanzas;
import com.cdtm.erp.util.FondoDegradado;
import com.cdtm.erp.util.Formato;
import com.cdtm.erp.util.Insignia;
import com.cdtm.erp.util.Marco;
import com.cdtm.erp.util.ModeloSoloLectura;
import com.cdtm.erp.util.Opcion;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Gestión de Personal y Entrenadores (6 pestañas integradas con Marco, PanelLateral, PestanasUI,
 * Insignia, CeldaAcciones y ExportadorXlsx).
 */
public class Personal extends JFrame {

    // Cabecera común
    private final JLabel lblLogo = new JLabel();
    private final JLabel lblUsuario = new JLabel();
    private final JButton btnMenu = crearBotonContorno("\u2190 Men\u00fa", Estilo.VERDE);
    private final JButton btnSalir = crearBotonContorno("Salir", Estilo.TEXTO);
    private final JTabbedPane tabs = new JTabbedPane();

    // Estado de edición / selección en Datos Generales
    private String editPersonalId;
    private String personalSeleccionadoId;
    private String rutaFotoActual = "";

    // Formulario Datos Generales
    private final JLabel lblFoto = new JLabel("", SwingConstants.CENTER);
    private final JButton btnSubirFoto = crearBotonContorno("Subir foto", Estilo.TEXTO);
    private final Campo txtDni = new Campo().digitos(8);
    private final JButton btnBuscarDni = crearBotonContorno("Buscar", Estilo.AZUL);
    private final Campo txtNombre = new Campo().longitud(70);
    private final Campo txtTelefono = new Campo().longitud(20);
    private final Campo txtCorreo = new Campo().longitud(70);
    private final JComboBox<Opcion> cmbRol = new JComboBox<>();
    private final JComboBox<String> cmbEspecialidad = new JComboBox<>(new String[]{
        "F\u00fatbol", "V\u00f3ley", "Gesti\u00f3n", "Recepci\u00f3n", "Preparaci\u00f3n f\u00edsica", "Arqueros", "Administraci\u00f3n"
    });
    private final JComboBox<String> cmbTipoContrato = new JComboBox<>(new String[]{
        "Planilla", "Locaci\u00f3n de servicios", "Recibo por honorarios", "Pr\u00e1cticas"
    });
    private final CampoFecha txtFechaInicio = new CampoFecha();
    private final CampoFecha txtFechaFin = new CampoFecha();
    private final Campo txtSueldoFijo = new Campo("0.00").decimal();
    private final Campo txtTarifaHora = new Campo("0.00").decimal();
    private final JComboBox<String> cmbJornada = new JComboBox<>(new String[]{
        "Tiempo completo", "Tiempo parcial", "Por horas"
    });
    private final JComboBox<String> cmbEstado = new JComboBox<>(new String[]{"Activo", "Inactivo"});
    private final JCheckBox chkMultisede = new JCheckBox("Permite dictar en varias sedes");
    private final JButton btnGuardar = crearBotonRelleno("Guardar personal", Estilo.VERDE);
    private final JButton btnCancelar = crearBotonContorno("Cancelar", Estilo.TEXTO);

    // Subtabla 1: Sedes asignadas del personal seleccionado
    private final ModeloSoloLectura modSedesAsig = new ModeloSoloLectura(
            "Sede", "Deporte / Cat.", "Horario", "Horas sem.", "Acciones");
    private final JTable tblSedesAsig = new JTable(modSedesAsig);
    private final List<Horario> sedesAsigVisibles = new ArrayList<>();
    private final JLabel lblTotalHorasSem = new JLabel("Total horas semanales: 0.0 h");

    // Subtabla 2: Certificaciones del personal seleccionado
    private final ModeloSoloLectura modCertsSub = new ModeloSoloLectura(
            "Certificaci\u00f3n", "Entidad", "Vencimiento", "Estado", "Acciones");
    private final JTable tblCertsSub = new JTable(modCertsSub);
    private final List<CertificacionPersonal> certsSubVisibles = new ArrayList<>();

    // Tabla principal: Personal registrado
    private final JTextField txtBuscarPersonal = new JTextField();
    private final JComboBox<String> cmbFiltroRol = new JComboBox<>(new String[]{
        "Todos los roles", "Administrador", "Recepcionista", "Entrenador"
    });
    private final JComboBox<String> cmbFiltroEstado = new JComboBox<>(new String[]{
        "Todos", "Activo", "Inactivo"
    });
    private final ModeloSoloLectura modPersonal = new ModeloSoloLectura(
            "C\u00f3digo", "DNI", "Nombres y apellidos", "Rol / Cargo", "Especialidad",
            "Sedes", "Contrato", "Tarifa (S/)", "Estado", "Acciones");
    private final JTable tblPersonal = new JTable(modPersonal);
    private final List<com.cdtm.erp.model.Personal> personalVisible = new ArrayList<>();
    private final JLabel lblResumenConteo = new JLabel("Total de personal: 0   \u00b7   Activos: 0   \u00b7   Inactivos: 0");

    // Pestaña 2: Contratos
    private final JComboBox<String> cmbFiltroContratoTipo = new JComboBox<>(new String[]{
        "Todos los contratos", "Planilla", "Locaci\u00f3n de servicios", "Recibo por honorarios", "Pr\u00e1cticas"
    });
    private final ModeloSoloLectura modContratos = new ModeloSoloLectura(
            "C\u00f3digo", "Nombres y apellidos", "Rol", "Tipo de contrato", "Jornada",
            "Inicio", "Fin", "Sueldo fijo", "Tarifa/h", "Estado", "Acciones");
    private final JTable tblContratos = new JTable(modContratos);
    private final List<com.cdtm.erp.model.Personal> contratosVisibles = new ArrayList<>();

    // Pestaña 3: Asignación de Sedes
    private final JComboBox<Opcion> cmbFiltroAsigEnt = new JComboBox<>();
    private final JComboBox<Opcion> cmbFiltroAsigSede = new JComboBox<>();
    private final ModeloSoloLectura modAsignaciones = new ModeloSoloLectura(
            "Entrenador", "Sede", "Deporte / Cat.", "D\u00edas", "Horario", "Horas/sem", "Cupo", "Acciones");
    private final JTable tblAsignaciones = new JTable(modAsignaciones);
    private final List<Object[]> asignacionesVisibles = new ArrayList<>(); // [Horario, Personal]

    // Pestaña 4: Certificaciones globales
    private final JComboBox<Opcion> cmbFiltroCertPers = new JComboBox<>();
    private final JComboBox<String> cmbFiltroCertEstado = new JComboBox<>(new String[]{
        "Todos", "Vigente", "Por vencer", "Vencido"
    });
    private final ModeloSoloLectura modCertsGlobal = new ModeloSoloLectura(
            "Personal", "Certificaci\u00f3n", "Entidad", "Vencimiento", "Estado", "Acciones");
    private final JTable tblCertsGlobal = new JTable(modCertsGlobal);
    private final List<CertificacionPersonal> certsGlobalesVisibles = new ArrayList<>();

    // Pestaña 5: Asistencia del personal
    private final JComboBox<Opcion> cmbFiltroAsisPers = new JComboBox<>();
    private final JComboBox<Opcion> cmbFiltroAsisMes = new JComboBox<>();
    private final ModeloSoloLectura modAsisPers = new ModeloSoloLectura(
            "Fecha", "Personal", "Sede", "Horario", "Entrada", "Salida", "Horas", "Estado", "Observaciones");
    private final JTable tblAsisPers = new JTable(modAsisPers);
    private final JLabel lblResumenAsis = new JLabel("Registros: 0   \u00b7   Horas acumuladas: 0.0 h");

    // Pestaña 6: Pagos y Liquidaciones
    private final JComboBox<Opcion> cmbMesPago = new JComboBox<>();
    private final ModeloSoloLectura modPagos = new ModeloSoloLectura(
            "C\u00f3digo", "Personal", "Rol", "Contrato", "Sueldo fijo",
            "Horas mes", "Tarifa/h", "Pago horas", "Total a pagar", "Acciones");
    private final JTable tblPagos = new JTable(modPagos);
    private final List<PagoFila> pagosVisibles = new ArrayList<>();
    private final JLabel lblTotalPlanilla = new JLabel("Total planilla del mes: S/ 0.00");

    public Personal() {
        super("ERP \u00b7 Consorcio Deportivo Madrid Trujillo \u2014 Gesti\u00f3n de Personal y Entrenadores");
        construirInterfaz();
        Marco.instalar(this, btnMenu, btnSalir, lblLogo, lblUsuario, this::refrescar);
        configurarTablas();
        limpiarFormulario();
        setSize(1300, 840);
        setMinimumSize(new Dimension(1140, 720));
        setLocationRelativeTo(null);
    }

    // =========================================================================
    // CONSTRUCCIÓN DE LA INTERFAZ
    // =========================================================================

    private void construirInterfaz() {
        FondoDegradado fondo = new FondoDegradado();
        fondo.add(crearCabecera(), BorderLayout.NORTH);

        JPanel cuerpo = new JPanel(new BorderLayout(0, 8));
        cuerpo.setOpaque(false);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(8, 22, 16, 22));
        cuerpo.add(crearBarraTitulo(), BorderLayout.NORTH);

        tabs.addTab("Datos Generales", crearTabDatosGenerales());
        tabs.addTab("Contratos", crearTabContratos());
        tabs.addTab("Asignaci\u00f3n de Sedes", crearTabAsignacionSedes());
        tabs.addTab("Certificaciones", crearTabCertificaciones());
        tabs.addTab("Asistencia", crearTabAsistencia());
        tabs.addTab("Pagos y Liquidaciones", crearTabPagos());

        cuerpo.add(tabs, BorderLayout.CENTER);
        fondo.add(cuerpo, BorderLayout.CENTER);
        setContentPane(fondo);
    }

    private JPanel crearCabecera() {
        JPanel cab = new JPanel(new BorderLayout(12, 0));
        cab.setName("pnlCabecera");
        cab.setBackground(Color.WHITE);
        cab.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));

        lblLogo.setIcon(Estilo.logo(40));
        cab.add(lblLogo, BorderLayout.WEST);

        JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        der.setOpaque(false);
        lblUsuario.setForeground(Estilo.MUTED);
        der.add(lblUsuario);
        der.add(btnMenu);
        der.add(btnSalir);
        cab.add(der, BorderLayout.EAST);
        return cab;
    }

    private JPanel crearBarraTitulo() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        p.setOpaque(false);
        BufferedImage ic = Estilo.cargar("/recursos/mini_personal.png");
        if (ic != null) {
            p.add(new JLabel(new ImageIcon(Estilo.escalar(ic, 28, 28))));
        }
        JLabel tit = new JLabel("Gesti\u00f3n de Personal y Entrenadores");
        tit.setName("lblTituloPersonal");
        tit.setForeground(Color.WHITE);
        p.add(tit);
        return p;
    }

    // -------------------------------------------------------------------------
    // TAB 1: DATOS GENERALES
    // -------------------------------------------------------------------------

    private JPanel crearTabDatosGenerales() {
        JPanel hoja = new JPanel(new BorderLayout(0, 10));
        hoja.setName("pnlTarjetaHoja");
        hoja.setBackground(Color.WHITE);
        hoja.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        // 1) Tarjeta superior: Información del personal
        JPanel pnlForm = new JPanel(new BorderLayout(14, 8));
        pnlForm.setName("pnlTarjetaForm");
        pnlForm.setBackground(Estilo.FONDO);
        pnlForm.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JLabel hInfo = new JLabel("Informaci\u00f3n del personal");
        hInfo.setName("lblHInfo");
        hInfo.setForeground(Estilo.TEXTO);
        pnlForm.add(hInfo, BorderLayout.NORTH);

        // Panel foto a la izquierda
        JPanel pnlFoto = new JPanel(new BorderLayout(0, 6));
        pnlFoto.setOpaque(false);
        pnlFoto.setPreferredSize(new Dimension(126, 154));
        lblFoto.setOpaque(true);
        lblFoto.setBackground(Color.WHITE);
        lblFoto.setBorder(BorderFactory.createLineBorder(Estilo.BORDE_CAMPO));
        lblFoto.setPreferredSize(new Dimension(122, 118));
        btnSubirFoto.addActionListener(e -> elegirFoto());
        pnlFoto.add(lblFoto, BorderLayout.CENTER);
        pnlFoto.add(btnSubirFoto, BorderLayout.SOUTH);
        pnlForm.add(pnlFoto, BorderLayout.WEST);

        // Campos a la derecha
        Combos.llenar(cmbRol, Arrays.asList(
                new Opcion(com.cdtm.erp.model.Personal.ROL_ENT, "Entrenador"),
                new Opcion(com.cdtm.erp.model.Personal.ROL_ADM, "Administrador"),
                new Opcion(com.cdtm.erp.model.Personal.ROL_REC, "Recepcionista")),
                com.cdtm.erp.model.Personal.ROL_ENT);
        cmbEspecialidad.setEditable(true);
        chkMultisede.setOpaque(false);
        chkMultisede.setForeground(Estilo.TEXTO);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(3, 5, 3, 5);
        g.weightx = 1.0;

        // Fila 0: DNI + Buscar, Nombres y apellidos, Teléfono, Correo
        JPanel pDni = new JPanel(new BorderLayout(4, 0));
        pDni.setOpaque(false);
        pDni.add(txtDni, BorderLayout.CENTER);
        btnBuscarDni.addActionListener(e -> buscarPorDni());
        pDni.add(btnBuscarDni, BorderLayout.EAST);

        g.gridy = 0;
        g.gridx = 0;
        grid.add(campo("DNI (8 d\u00edgitos)", false, pDni), g);
        g.gridx = 1;
        g.gridwidth = 2;
        grid.add(campo("Nombres y apellidos", true, txtNombre), g);
        g.gridwidth = 1;
        g.gridx = 3;
        grid.add(campo("Tel\u00e9fono", false, txtTelefono), g);
        g.gridx = 4;
        grid.add(campo("Correo", false, txtCorreo), g);

        // Fila 1: Rol, Especialidad, Tipo contrato, Fecha inicio, Fecha fin
        g.gridy = 1;
        g.gridx = 0;
        grid.add(campo("Rol / Cargo", true, cmbRol), g);
        g.gridx = 1;
        grid.add(campo("Especialidad", true, cmbEspecialidad), g);
        g.gridx = 2;
        grid.add(campo("Tipo de contrato", true, cmbTipoContrato), g);
        g.gridx = 3;
        grid.add(campo("Fecha de inicio", false, txtFechaInicio), g);
        g.gridx = 4;
        grid.add(campo("Fecha de fin", false, txtFechaFin), g);

        // Fila 2: Sueldo fijo, Tarifa hora, Jornada, Estado, Multisede
        g.gridy = 2;
        g.gridx = 0;
        grid.add(campo("Sueldo fijo (S/)", false, txtSueldoFijo), g);
        g.gridx = 1;
        grid.add(campo("Tarifa por hora (S/)", true, txtTarifaHora), g);
        g.gridx = 2;
        grid.add(campo("Jornada / R\u00e9gimen", false, cmbJornada), g);
        g.gridx = 3;
        grid.add(campo("Estado", true, cmbEstado), g);
        g.gridx = 4;
        JPanel pChk = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 14));
        pChk.setOpaque(false);
        pChk.add(chkMultisede);
        grid.add(pChk, g);

        pnlForm.add(grid, BorderLayout.CENTER);

        JPanel pBotonesForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        pBotonesForm.setOpaque(false);
        btnGuardar.addActionListener(e -> guardarPersonal());
        btnCancelar.addActionListener(e -> limpiarFormulario());
        pBotonesForm.add(btnGuardar);
        pBotonesForm.add(btnCancelar);
        pnlForm.add(pBotonesForm, BorderLayout.SOUTH);

        hoja.add(pnlForm, BorderLayout.NORTH);

        // 2) Centro: Subtablas (Sedes asignadas | Certificaciones) + Tabla principal
        JPanel centro = new JPanel(new BorderLayout(0, 10));
        centro.setOpaque(false);

        JPanel splitSub = new JPanel(new GridLayout(1, 2, 12, 0));
        splitSub.setOpaque(false);
        splitSub.setPreferredSize(new Dimension(100, 175));

        // Subtarjeta izquierda: Sedes asignadas
        JPanel cardSedes = new JPanel(new BorderLayout(0, 0));
        cardSedes.setName("pnlTarjetaSedesAsig");
        cardSedes.setBackground(Color.WHITE);
        JButton btnAsigSede = crearBotonContorno("+ Asignar sede", Estilo.VERDE);
        btnAsigSede.addActionListener(e -> abrirDialogoAsignarHorario(personalSeleccionadoId));
        cardSedes.add(barraVerdeSeccion("Sedes asignadas", btnAsigSede), BorderLayout.NORTH);
        tblSedesAsig.setName("tblSedesAsig");
        cardSedes.add(Estilo.scroll(tblSedesAsig, 110), BorderLayout.CENTER);
        JPanel pieHoras = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        pieHoras.setBackground(Estilo.VERDE_CLARO);
        lblTotalHorasSem.setName("lblNegHorasSem");
        lblTotalHorasSem.setForeground(Estilo.VERDE_OSC);
        pieHoras.add(lblTotalHorasSem);
        cardSedes.add(pieHoras, BorderLayout.SOUTH);
        splitSub.add(cardSedes);

        // Subtarjeta derecha: Certificaciones y acreditaciones
        JPanel cardCerts = new JPanel(new BorderLayout(0, 0));
        cardCerts.setName("pnlTarjetaCertsSub");
        cardCerts.setBackground(Color.WHITE);
        JButton btnAddCert = crearBotonContorno("+ Agregar", Estilo.VERDE);
        btnAddCert.addActionListener(e -> abrirDialogoCertificacion(personalSeleccionadoId, null));
        cardCerts.add(barraVerdeSeccion("Certificaciones y acreditaciones", btnAddCert), BorderLayout.NORTH);
        tblCertsSub.setName("tblCertsSub");
        cardCerts.add(Estilo.scroll(tblCertsSub, 130), BorderLayout.CENTER);
        splitSub.add(cardCerts);

        centro.add(splitSub, BorderLayout.NORTH);

        // Tabla principal: Personal registrado
        JPanel cardPersonal = new JPanel(new BorderLayout(0, 0));
        cardPersonal.setName("pnlTarjetaPersonal");
        cardPersonal.setBackground(Color.WHITE);

        JPanel filtrosDer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        filtrosDer.setOpaque(false);
        txtBuscarPersonal.setPreferredSize(new Dimension(240, 30));
        txtBuscarPersonal.setToolTipText("Buscar por DNI, nombre, cargo o especialidad");
        cmbFiltroRol.setPreferredSize(new Dimension(145, 30));
        cmbFiltroEstado.setPreferredSize(new Dimension(105, 30));
        filtrosDer.add(etiquetaBlanca("Buscar:"));
        filtrosDer.add(txtBuscarPersonal);
        filtrosDer.add(cmbFiltroRol);
        filtrosDer.add(cmbFiltroEstado);
        cardPersonal.add(barraVerdeSeccion("Personal registrado", filtrosDer), BorderLayout.NORTH);

        tblPersonal.setName("tblPersonal");
        tblPersonal.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int f = tblPersonal.getSelectedRow();
                if (f >= 0) {
                    int m = tblPersonal.convertRowIndexToModel(f);
                    if (m >= 0 && m < personalVisible.size()) {
                        personalSeleccionadoId = personalVisible.get(m).getId();
                        cargarSubtablasPersonal();
                    }
                }
            }
        });
        tblPersonal.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tblPersonal.getSelectedRow() >= 0) {
                    editarPersonalFila(tblPersonal.convertRowIndexToModel(tblPersonal.getSelectedRow()));
                }
            }
        });
        cardPersonal.add(Estilo.scroll(tblPersonal, 190), BorderLayout.CENTER);
        centro.add(cardPersonal, BorderLayout.CENTER);

        hoja.add(centro, BorderLayout.CENTER);

        // 3) Barra inferior
        JPanel pie = new JPanel(new BorderLayout(10, 0));
        pie.setOpaque(false);

        JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        izq.setOpaque(false);
        JButton btnNuevo = crearBotonRelleno("+ Nuevo", Estilo.VERDE);
        JButton btnMod = crearBotonContorno("Modificar", Estilo.AZUL);
        JButton btnDesact = crearBotonContorno("Activar / Desactivar", Estilo.ROJO);
        JButton btnReporte = crearBotonContorno("Reporte de Personal", Estilo.TEXTO);
        JButton btnExcel = crearBotonContorno("Exportar a Excel", Estilo.AZUL);

        btnNuevo.addActionListener(e -> {
            limpiarFormulario();
            txtDni.requestFocusInWindow();
        });
        btnMod.addActionListener(e -> {
            int f = tblPersonal.getSelectedRow();
            if (f < 0) {
                aviso("Selecciona una persona de la tabla.");
            } else {
                editarPersonalFila(tblPersonal.convertRowIndexToModel(f));
            }
        });
        btnDesact.addActionListener(e -> {
            int f = tblPersonal.getSelectedRow();
            if (f < 0) {
                aviso("Selecciona una persona de la tabla.");
            } else {
                alternarEstadoPersonal(tblPersonal.convertRowIndexToModel(f));
            }
        });
        btnReporte.addActionListener(e -> mostrarReportePersonal());
        btnExcel.addActionListener(e -> ExportadorXlsx.guardar(tblPersonal, this, "personal"));

        izq.add(btnNuevo);
        izq.add(btnMod);
        izq.add(btnDesact);
        izq.add(btnReporte);
        izq.add(btnExcel);
        pie.add(izq, BorderLayout.WEST);

        JPanel derConteo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        derConteo.setBackground(Estilo.FONDO);
        derConteo.setBorder(BorderFactory.createLineBorder(Estilo.BORDE));
        lblResumenConteo.setName("lblNegConteo");
        lblResumenConteo.setForeground(Estilo.TEXTO);
        derConteo.add(lblResumenConteo);
        pie.add(derConteo, BorderLayout.EAST);

        hoja.add(pie, BorderLayout.SOUTH);

        // Listeners de búsqueda/filtro
        txtBuscarPersonal.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                cargarTablaPersonal();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                cargarTablaPersonal();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                cargarTablaPersonal();
            }
        });
        cmbFiltroRol.addActionListener(e -> cargarTablaPersonal());
        cmbFiltroEstado.addActionListener(e -> cargarTablaPersonal());

        return hoja;
    }

    // -------------------------------------------------------------------------
    // TAB 2: CONTRATOS
    // -------------------------------------------------------------------------

    private JPanel crearTabContratos() {
        JPanel hoja = new JPanel(new BorderLayout(0, 10));
        hoja.setName("pnlTarjetaContratos");
        hoja.setBackground(Color.WHITE);
        hoja.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filtros.setOpaque(false);
        cmbFiltroContratoTipo.setPreferredSize(new Dimension(210, 30));
        cmbFiltroContratoTipo.addActionListener(e -> cargarTabContratos());
        filtros.add(etiquetaBlanca("Tipo:"));
        filtros.add(cmbFiltroContratoTipo);

        hoja.add(barraVerdeSeccion("Contratos vigentes y condiciones laborales", filtros), BorderLayout.NORTH);
        tblContratos.setName("tblContratos");
        hoja.add(Estilo.scroll(tblContratos, 420), BorderLayout.CENTER);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pie.setOpaque(false);
        JButton btnExcel = crearBotonContorno("Exportar a Excel", Estilo.AZUL);
        btnExcel.addActionListener(e -> ExportadorXlsx.guardar(tblContratos, this, "contratos_personal"));
        pie.add(btnExcel);
        hoja.add(pie, BorderLayout.SOUTH);
        return hoja;
    }

    // -------------------------------------------------------------------------
    // TAB 3: ASIGNACIÓN DE SEDES
    // -------------------------------------------------------------------------

    private JPanel crearTabAsignacionSedes() {
        JPanel hoja = new JPanel(new BorderLayout(0, 10));
        hoja.setName("pnlTarjetaAsigGlobal");
        hoja.setBackground(Color.WHITE);
        hoja.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filtros.setOpaque(false);
        cmbFiltroAsigEnt.setPreferredSize(new Dimension(200, 30));
        cmbFiltroAsigSede.setPreferredSize(new Dimension(170, 30));
        cmbFiltroAsigEnt.addActionListener(e -> cargarTabAsignaciones());
        cmbFiltroAsigSede.addActionListener(e -> cargarTabAsignaciones());
        JButton btnAsig = crearBotonContorno("+ Asignar horario", Estilo.VERDE);
        btnAsig.addActionListener(e -> abrirDialogoAsignarHorario(Combos.clave(cmbFiltroAsigEnt)));
        filtros.add(etiquetaBlanca("Entrenador:"));
        filtros.add(cmbFiltroAsigEnt);
        filtros.add(etiquetaBlanca("Sede:"));
        filtros.add(cmbFiltroAsigSede);
        filtros.add(btnAsig);

        hoja.add(barraVerdeSeccion("Asignaci\u00f3n de sedes y horarios por entrenador", filtros), BorderLayout.NORTH);
        tblAsignaciones.setName("tblAsignaciones");
        hoja.add(Estilo.scroll(tblAsignaciones, 420), BorderLayout.CENTER);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pie.setOpaque(false);
        JButton btnIrHorarios = crearBotonContorno("Abrir m\u00f3dulo de Horarios", Estilo.VERDE);
        btnIrHorarios.addActionListener(e -> Ventanas.irA("horarios", this));
        JButton btnExcel = crearBotonContorno("Exportar a Excel", Estilo.AZUL);
        btnExcel.addActionListener(e -> ExportadorXlsx.guardar(tblAsignaciones, this, "asignacion_sedes_personal"));
        pie.add(btnIrHorarios);
        pie.add(btnExcel);
        hoja.add(pie, BorderLayout.SOUTH);
        return hoja;
    }

    // -------------------------------------------------------------------------
    // TAB 4: CERTIFICACIONES
    // -------------------------------------------------------------------------

    private JPanel crearTabCertificaciones() {
        JPanel hoja = new JPanel(new BorderLayout(0, 10));
        hoja.setName("pnlTarjetaCertsGlobal");
        hoja.setBackground(Color.WHITE);
        hoja.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filtros.setOpaque(false);
        cmbFiltroCertPers.setPreferredSize(new Dimension(200, 30));
        cmbFiltroCertEstado.setPreferredSize(new Dimension(130, 30));
        cmbFiltroCertPers.addActionListener(e -> cargarTabCertificaciones());
        cmbFiltroCertEstado.addActionListener(e -> cargarTabCertificaciones());
        JButton btnNueva = crearBotonContorno("+ Nueva certificaci\u00f3n", Estilo.VERDE);
        btnNueva.addActionListener(e -> abrirDialogoCertificacion(Combos.clave(cmbFiltroCertPers), null));
        filtros.add(etiquetaBlanca("Personal:"));
        filtros.add(cmbFiltroCertPers);
        filtros.add(etiquetaBlanca("Estado:"));
        filtros.add(cmbFiltroCertEstado);
        filtros.add(btnNueva);

        hoja.add(barraVerdeSeccion("Registro general de certificaciones y licencias", filtros), BorderLayout.NORTH);
        tblCertsGlobal.setName("tblCertsGlobal");
        hoja.add(Estilo.scroll(tblCertsGlobal, 420), BorderLayout.CENTER);

        JPanel pie = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pie.setOpaque(false);
        JButton btnExcel = crearBotonContorno("Exportar a Excel", Estilo.AZUL);
        btnExcel.addActionListener(e -> ExportadorXlsx.guardar(tblCertsGlobal, this, "certificaciones_personal"));
        pie.add(btnExcel);
        hoja.add(pie, BorderLayout.SOUTH);
        return hoja;
    }

    // -------------------------------------------------------------------------
    // TAB 5: ASISTENCIA DEL PERSONAL
    // -------------------------------------------------------------------------

    private JPanel crearTabAsistencia() {
        JPanel hoja = new JPanel(new BorderLayout(0, 10));
        hoja.setName("pnlTarjetaAsisPers");
        hoja.setBackground(Color.WHITE);
        hoja.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filtros.setOpaque(false);
        cmbFiltroAsisPers.setPreferredSize(new Dimension(210, 30));
        cmbFiltroAsisMes.setPreferredSize(new Dimension(170, 30));
        cmbFiltroAsisPers.addActionListener(e -> cargarTabAsistencia());
        cmbFiltroAsisMes.addActionListener(e -> cargarTabAsistencia());
        filtros.add(etiquetaBlanca("Personal:"));
        filtros.add(cmbFiltroAsisPers);
        filtros.add(etiquetaBlanca("Mes:"));
        filtros.add(cmbFiltroAsisMes);

        hoja.add(barraVerdeSeccion("Historial de asistencias del personal", filtros), BorderLayout.NORTH);
        tblAsisPers.setName("tblAsisPers");
        hoja.add(Estilo.scroll(tblAsisPers, 420), BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout(10, 0));
        pie.setOpaque(false);
        JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        izq.setOpaque(false);
        JButton btnIrAsis = crearBotonRelleno("Ir a Toma de Asistencias", Estilo.VERDE);
        btnIrAsis.addActionListener(e -> Ventanas.irA("asis", this));
        JButton btnExcel = crearBotonContorno("Exportar a Excel", Estilo.AZUL);
        btnExcel.addActionListener(e -> ExportadorXlsx.guardar(tblAsisPers, this, "asistencia_personal"));
        izq.add(btnIrAsis);
        izq.add(btnExcel);
        pie.add(izq, BorderLayout.WEST);

        lblResumenAsis.setName("lblNegAsis");
        lblResumenAsis.setForeground(Estilo.TEXTO);
        pie.add(lblResumenAsis, BorderLayout.EAST);
        hoja.add(pie, BorderLayout.SOUTH);
        return hoja;
    }

    // -------------------------------------------------------------------------
    // TAB 6: PAGOS Y LIQUIDACIONES
    // -------------------------------------------------------------------------

    private JPanel crearTabPagos() {
        JPanel hoja = new JPanel(new BorderLayout(0, 10));
        hoja.setName("pnlTarjetaPagos");
        hoja.setBackground(Color.WHITE);
        hoja.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filtros.setOpaque(false);
        cmbMesPago.setPreferredSize(new Dimension(180, 30));
        cmbMesPago.addActionListener(e -> cargarTabPagos());
        filtros.add(etiquetaBlanca("Periodo:"));
        filtros.add(cmbMesPago);

        hoja.add(barraVerdeSeccion("C\u00e1lculo mensual de planilla y liquidaciones", filtros), BorderLayout.NORTH);
        tblPagos.setName("tblPagos");
        hoja.add(Estilo.scroll(tblPagos, 420), BorderLayout.CENTER);

        JPanel pie = new JPanel(new BorderLayout(10, 0));
        pie.setOpaque(false);
        JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        izq.setOpaque(false);
        JButton btnPagarCaja = crearBotonRelleno("Registrar pago en Caja Chica", Estilo.VERDE);
        btnPagarCaja.addActionListener(e -> registrarPagoEnCaja());
        JButton btnExcel = crearBotonContorno("Exportar a Excel", Estilo.AZUL);
        btnExcel.addActionListener(e -> ExportadorXlsx.guardar(tblPagos, this, "planilla_personal"));
        izq.add(btnPagarCaja);
        izq.add(btnExcel);
        pie.add(izq, BorderLayout.WEST);

        JPanel totPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        totPanel.setBackground(Estilo.VERDE_CLARO);
        totPanel.setBorder(BorderFactory.createLineBorder(Estilo.VERDE));
        lblTotalPlanilla.setName("lblNegPlanilla");
        lblTotalPlanilla.setForeground(Estilo.VERDE_OSC);
        totPanel.add(lblTotalPlanilla);
        pie.add(totPanel, BorderLayout.EAST);

        hoja.add(pie, BorderLayout.SOUTH);
        return hoja;
    }

    // =========================================================================
    // CONFIGURACIÓN DE TABLAS (INSIGNIAS, BOTONES DE ACCIÓN Y ANCHOS)
    // =========================================================================

    private void configurarTablas() {
        for (JTable t : Arrays.asList(tblSedesAsig, tblCertsSub, tblPersonal, tblContratos,
                tblAsignaciones, tblCertsGlobal, tblAsisPers, tblPagos)) {
            t.setRowHeight(34);
        }

        // Subtabla Sedes asignadas
        Estilo.anchos(tblSedesAsig, 110, 120, 145, 75, 85);
        CeldaAcciones.Proveedor provSede = f -> new CeldaAcciones.Icono[]{
            CeldaAcciones.Icono.ELIMINAR
        };
        tblSedesAsig.getColumnModel().getColumn(4).setCellRenderer(new CeldaAcciones(provSede));
        CeldaAcciones.instalar(tblSedesAsig, 4, provSede, (f, ic) -> quitarHorarioDePersonal(f));

        // Subtabla Certificaciones
        Estilo.anchos(tblCertsSub, 170, 95, 90, 95, 85);
        tblCertsSub.getColumnModel().getColumn(3).setCellRenderer(new Insignia());
        CeldaAcciones.Proveedor provCertSub = f -> new CeldaAcciones.Icono[]{
            CeldaAcciones.Icono.EDITAR, CeldaAcciones.Icono.ELIMINAR
        };
        tblCertsSub.getColumnModel().getColumn(4).setCellRenderer(new CeldaAcciones(provCertSub));
        CeldaAcciones.instalar(tblCertsSub, 4, provCertSub, (f, ic) -> {
            if (f < 0 || f >= certsSubVisibles.size()) {
                return;
            }
            CertificacionPersonal c = certsSubVisibles.get(f);
            if (ic == CeldaAcciones.Icono.EDITAR) {
                abrirDialogoCertificacion(c.getPersonalId(), c);
            } else {
                eliminarCertificacion(c);
            }
        });

        // Tabla principal Personal registrado
        Estilo.anchos(tblPersonal, 100, 82, 165, 105, 100, 145, 110, 80, 95, 145);
        tblPersonal.getColumnModel().getColumn(8).setCellRenderer(new Insignia());
        CeldaAcciones.Proveedor provPers = f -> {
            boolean act = f >= 0 && f < personalVisible.size() && personalVisible.get(f).isActivo();
            return new CeldaAcciones.Icono[]{
                CeldaAcciones.Icono.VER,
                CeldaAcciones.Icono.EDITAR,
                CeldaAcciones.Icono.ASIGNAR,
                act ? CeldaAcciones.Icono.BLOQUEAR : CeldaAcciones.Icono.ACTIVAR
            };
        };
        tblPersonal.getColumnModel().getColumn(9).setCellRenderer(new CeldaAcciones(provPers));
        CeldaAcciones.instalar(tblPersonal, 9, provPers, (f, ic) -> {
            if (f < 0 || f >= personalVisible.size()) {
                return;
            }
            if (ic == CeldaAcciones.Icono.VER) {
                verFichaPersonal(personalVisible.get(f));
            } else if (ic == CeldaAcciones.Icono.EDITAR) {
                editarPersonalFila(f);
            } else if (ic == CeldaAcciones.Icono.ASIGNAR) {
                personalSeleccionadoId = personalVisible.get(f).getId();
                abrirDialogoAsignarHorario(personalSeleccionadoId);
            } else {
                alternarEstadoPersonal(f);
            }
        });

        // Tabla Contratos
        Estilo.anchos(tblContratos, 105, 165, 95, 140, 115, 88, 88, 90, 80, 95, 65);
        tblContratos.getColumnModel().getColumn(9).setCellRenderer(new Insignia());
        CeldaAcciones.Proveedor provCont = f -> new CeldaAcciones.Icono[]{CeldaAcciones.Icono.EDITAR};
        tblContratos.getColumnModel().getColumn(10).setCellRenderer(new CeldaAcciones(provCont));
        CeldaAcciones.instalar(tblContratos, 10, provCont, (f, ic) -> {
            if (f >= 0 && f < contratosVisibles.size()) {
                cargarEnFormulario(contratosVisibles.get(f));
                tabs.setSelectedIndex(0);
            }
        });

        // Tabla Asignación de Sedes
        Estilo.anchos(tblAsignaciones, 165, 120, 130, 130, 105, 80, 75, 65);
        CeldaAcciones.Proveedor provAsig = f -> new CeldaAcciones.Icono[]{CeldaAcciones.Icono.ELIMINAR};
        tblAsignaciones.getColumnModel().getColumn(7).setCellRenderer(new CeldaAcciones(provAsig));
        CeldaAcciones.instalar(tblAsignaciones, 7, provAsig, (f, ic) -> {
            if (f >= 0 && f < asignacionesVisibles.size()) {
                Horario h = (Horario) asignacionesVisibles.get(f)[0];
                com.cdtm.erp.model.Personal p = (com.cdtm.erp.model.Personal) asignacionesVisibles.get(f)[1];
                desasignarProfesorDeHorario(h, p);
            }
        });

        // Tabla Certificaciones globales
        Estilo.anchos(tblCertsGlobal, 175, 220, 140, 100, 100, 90);
        tblCertsGlobal.getColumnModel().getColumn(4).setCellRenderer(new Insignia());
        CeldaAcciones.Proveedor provCertG = f -> new CeldaAcciones.Icono[]{
            CeldaAcciones.Icono.EDITAR, CeldaAcciones.Icono.ELIMINAR
        };
        tblCertsGlobal.getColumnModel().getColumn(5).setCellRenderer(new CeldaAcciones(provCertG));
        CeldaAcciones.instalar(tblCertsGlobal, 5, provCertG, (f, ic) -> {
            if (f < 0 || f >= certsGlobalesVisibles.size()) {
                return;
            }
            CertificacionPersonal c = certsGlobalesVisibles.get(f);
            if (ic == CeldaAcciones.Icono.EDITAR) {
                abrirDialogoCertificacion(c.getPersonalId(), c);
            } else {
                eliminarCertificacion(c);
            }
        });

        // Tabla Asistencia del personal
        Estilo.anchos(tblAsisPers, 90, 160, 115, 135, 72, 72, 75, 95, 220);
        tblAsisPers.getColumnModel().getColumn(7).setCellRenderer(new Insignia());

        // Tabla Pagos y Liquidaciones
        Estilo.anchos(tblPagos, 105, 165, 95, 135, 92, 82, 82, 92, 100, 65);
        CeldaAcciones.Proveedor provPago = f -> new CeldaAcciones.Icono[]{CeldaAcciones.Icono.DOCUMENTO};
        tblPagos.getColumnModel().getColumn(9).setCellRenderer(new CeldaAcciones(provPago));
        CeldaAcciones.instalar(tblPagos, 9, provPago, (f, ic) -> {
            if (f >= 0 && f < pagosVisibles.size()) {
                mostrarBoletaPago(pagosVisibles.get(f));
            }
        });
    }

    // =========================================================================
    // LÓGICA DE FORMULARIO Y CRUD DE PERSONAL
    // =========================================================================

    private void limpiarFormulario() {
        editPersonalId = null;
        rutaFotoActual = "";
        actualizarVistaFoto("");
        txtDni.setText("");
        txtNombre.setText("");
        txtTelefono.setText("");
        txtCorreo.setText("");
        Combos.llenar(cmbRol, Arrays.asList(
                new Opcion(com.cdtm.erp.model.Personal.ROL_ENT, "Entrenador"),
                new Opcion(com.cdtm.erp.model.Personal.ROL_ADM, "Administrador"),
                new Opcion(com.cdtm.erp.model.Personal.ROL_REC, "Recepcionista")),
                com.cdtm.erp.model.Personal.ROL_ENT);
        cmbEspecialidad.setSelectedItem("F\u00fatbol");
        cmbTipoContrato.setSelectedItem("Locaci\u00f3n de servicios");
        txtFechaInicio.setFecha(LocalDate.now());
        txtFechaFin.setFecha(null);
        txtSueldoFijo.setText("0.00");
        txtTarifaHora.setText("20.00");
        cmbJornada.setSelectedItem("Tiempo parcial");
        cmbEstado.setSelectedItem("Activo");
        chkMultisede.setSelected(false);
        btnGuardar.setText("Guardar personal");
    }

    private void editarPersonalFila(int filaModelo) {
        if (filaModelo < 0 || filaModelo >= personalVisible.size()) {
            return;
        }
        cargarEnFormulario(personalVisible.get(filaModelo));
    }

    private void cargarEnFormulario(com.cdtm.erp.model.Personal p) {
        editPersonalId = p.getId();
        personalSeleccionadoId = p.getId();
        rutaFotoActual = p.getFoto();
        actualizarVistaFoto(rutaFotoActual);
        txtDni.setText(p.getDni() == null ? "" : p.getDni());
        txtNombre.setText(p.getNombre() == null ? "" : p.getNombre());
        txtTelefono.setText(p.getTelefono() == null ? "" : p.getTelefono());
        txtCorreo.setText(p.getCorreo());
        Combos.llenar(cmbRol, Arrays.asList(
                new Opcion(com.cdtm.erp.model.Personal.ROL_ENT, "Entrenador"),
                new Opcion(com.cdtm.erp.model.Personal.ROL_ADM, "Administrador"),
                new Opcion(com.cdtm.erp.model.Personal.ROL_REC, "Recepcionista")), p.getRol());
        cmbEspecialidad.setSelectedItem(p.getEspecialidad() == null ? "" : p.getEspecialidad());
        cmbTipoContrato.setSelectedItem(p.getTipoContrato());
        txtFechaInicio.setFecha(p.getFechaInicio());
        txtFechaFin.setFecha(p.getFechaFin());
        txtSueldoFijo.setText(String.format(Locale.US, "%.2f", p.getSueldoFijo()));
        txtTarifaHora.setText(String.format(Locale.US, "%.2f", p.getPrecioHora()));
        cmbJornada.setSelectedItem(p.getJornada());
        cmbEstado.setSelectedItem(p.isActivo() ? "Activo" : "Inactivo");
        chkMultisede.setSelected(p.isPermiteMultisede());
        btnGuardar.setText("Guardar cambios");
        cargarSubtablasPersonal();
    }

    private void buscarPorDni() {
        String dni = txtDni.getText().trim();
        if (dni.isEmpty()) {
            aviso("Ingresa un DNI de 8 d\u00edgitos para buscar.");
            return;
        }
        com.cdtm.erp.model.Personal p = DatosCompartidos.buscarPersonalPorDni(dni);
        if (p == null) {
            JOptionPane.showMessageDialog(this, "No se encontr\u00f3 personal registrado con el DNI " + dni + ".",
                    "B\u00fasqueda por DNI", JOptionPane.INFORMATION_MESSAGE);
        } else {
            cargarEnFormulario(p);
        }
    }

    private void elegirFoto() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Seleccionar foto del personal");
        fc.setFileFilter(new FileNameExtensionFilter("Im\u00e1genes (JPG, PNG)", "jpg", "jpeg", "png"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            rutaFotoActual = fc.getSelectedFile().getAbsolutePath();
            actualizarVistaFoto(rutaFotoActual);
        }
    }

    private void actualizarVistaFoto(String ruta) {
        if (ruta != null && !ruta.trim().isEmpty()) {
            File f = new File(ruta);
            if (f.isFile()) {
                try {
                    BufferedImage img = ImageIO.read(f);
                    if (img != null) {
                        lblFoto.setText("");
                        lblFoto.setIcon(new ImageIcon(Estilo.escalar(img, 114, 110)));
                        return;
                    }
                } catch (IOException ex) {
                    // usa avatar por defecto
                }
            }
        }
        lblFoto.setText("");
        lblFoto.setIcon(new ImageIcon(crearAvatarSilueta(114, 110)));
    }

    private static BufferedImage crearAvatarSilueta(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(0xF4F7F5));
        g2.fillRect(0, 0, w, h);
        g2.setColor(new Color(0x9BA89F));
        g2.setStroke(new java.awt.BasicStroke(2.2f));
        g2.drawOval(w / 2 - 18, 22, 36, 36);
        g2.drawArc(w / 2 - 32, 62, 64, 54, 0, 180);
        g2.dispose();
        return img;
    }

    private void guardarPersonal() {
        String nombre = txtNombre.getText().trim();
        String dni = txtDni.getText().trim();
        if (nombre.isEmpty()) {
            aviso("Ingresa los nombres y apellidos del personal.");
            return;
        }
        if (!dni.isEmpty() && !dni.matches("\\d{8}")) {
            aviso("El DNI debe tener exactamente 8 d\u00edgitos (o quedar vac\u00edo).");
            return;
        }
        if (!dni.isEmpty()) {
            com.cdtm.erp.model.Personal dup = DatosCompartidos.buscarPersonalPorDni(dni);
            if (dup != null && !dup.getId().equals(editPersonalId)) {
                aviso("Ya existe otro personal registrado con el DNI " + dni + " (" + dup.getNombre() + ").");
                return;
            }
        }
        LocalDate fi = txtFechaInicio.getFecha();
        LocalDate ff = txtFechaFin.getFecha();
        if (fi != null && ff != null && ff.isBefore(fi)) {
            aviso("La fecha de fin del contrato no puede ser anterior a la fecha de inicio.");
            return;
        }
        double sueldoFijo = Math.max(0.0, Formato.numero(txtSueldoFijo.getText()));
        double tarifaHora = Math.max(0.0, Formato.numero(txtTarifaHora.getText()));
        String rol = Combos.clave(cmbRol);
        Object espObj = cmbEspecialidad.getEditor().getItem();
        String especialidad = espObj == null ? "" : espObj.toString().trim();
        String tipoContrato = String.valueOf(cmbTipoContrato.getSelectedItem());
        String jornada = String.valueOf(cmbJornada.getSelectedItem());
        boolean activo = "Activo".equals(cmbEstado.getSelectedItem());
        boolean multisede = chkMultisede.isSelected();

        if (editPersonalId == null) {
            String nuevoId = DatosCompartidos.nuevoIdPersonal(rol);
            com.cdtm.erp.model.Personal nuevo = new com.cdtm.erp.model.Personal(
                    nuevoId, nombre, dni, txtTelefono.getText().trim(), especialidad,
                    rol, tarifaHora, activo, "", "");
            nuevo.setFoto(rutaFotoActual);
            nuevo.setCorreo(txtCorreo.getText().trim());
            nuevo.setTipoContrato(tipoContrato);
            nuevo.setFechaInicio(fi);
            nuevo.setFechaFin(ff);
            nuevo.setSueldoFijo(sueldoFijo);
            nuevo.setJornada(jornada);
            nuevo.setPermiteMultisede(multisede);
            DatosCompartidos.PERSONAL.add(nuevo);
            personalSeleccionadoId = nuevoId;
        } else {
            com.cdtm.erp.model.Personal p = DatosCompartidos.buscarPersonal(editPersonalId);
            if (p != null) {
                p.setNombre(nombre);
                p.setDni(dni);
                p.setTelefono(txtTelefono.getText().trim());
                p.setCorreo(txtCorreo.getText().trim());
                p.setRol(rol);
                p.setEspecialidad(especialidad);
                p.setTipoContrato(tipoContrato);
                p.setFechaInicio(fi);
                p.setFechaFin(ff);
                p.setSueldoFijo(sueldoFijo);
                p.setPrecioHora(tarifaHora);
                p.setJornada(jornada);
                p.setActivo(activo);
                p.setPermiteMultisede(multisede);
                p.setFoto(rutaFotoActual);
            }
        }
        DatosCompartidos.notificarCambio();
        limpiarFormulario();
    }

    private void alternarEstadoPersonal(int filaModelo) {
        if (filaModelo < 0 || filaModelo >= personalVisible.size()) {
            return;
        }
        com.cdtm.erp.model.Personal p = personalVisible.get(filaModelo);
        String accion = p.isActivo() ? "desactivar" : "reactivar";
        if (JOptionPane.showConfirmDialog(this, "\u00bfDeseas " + accion + " a " + p.getNombre() + "?",
                "Estado de personal", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            p.setActivo(!p.isActivo());
            DatosCompartidos.notificarCambio();
        }
    }

    private void verFichaPersonal(com.cdtm.erp.model.Personal p) {
        StringBuilder sb = new StringBuilder();
        sb.append("FICHA DE PERSONAL — ").append(p.getId()).append("\n");
        sb.append("================================================\n");
        sb.append("Nombre:           ").append(p.getNombre()).append("\n");
        sb.append("DNI:              ").append(p.getDni().isEmpty() ? "\u2014" : p.getDni()).append("\n");
        sb.append("Rol / Cargo:      ").append(p.getRolEtiqueta()).append("\n");
        sb.append("Especialidad:     ").append(p.getEspecialidad()).append("\n");
        sb.append("Tel\u00e9fono:         ").append(p.getTelefono().isEmpty() ? "\u2014" : p.getTelefono()).append("\n");
        sb.append("Correo:           ").append(p.getCorreo().isEmpty() ? "\u2014" : p.getCorreo()).append("\n");
        sb.append("Contrato:         ").append(p.getTipoContrato()).append(" (").append(p.getJornada()).append(")\n");
        sb.append("Vigencia:         ").append(fmtFecha(p.getFechaInicio())).append(" al ").append(fmtFecha(p.getFechaFin())).append("\n");
        sb.append("Sueldo fijo:      ").append(Formato.dinero(p.getSueldoFijo())).append("\n");
        sb.append("Tarifa por hora:  ").append(Formato.dinero(p.getPrecioHora())).append("\n");
        sb.append("Multisede:        ").append(p.isPermiteMultisede() ? "S\u00ed" : "No").append("\n");
        sb.append("Estado:           ").append(p.isActivo() ? "Activo" : "Inactivo").append("\n");
        sb.append("Sedes asignadas:  ").append(resumenSedesDe(p)).append("\n");
        sb.append("Horas semana act: ").append(String.format(Locale.US, "%.1f h", Finanzas.horasSemana(p))).append("\n");

        List<CertificacionPersonal> certs = DatosCompartidos.listarCertificacionesPersonal(p.getId());
        sb.append("\nCERTIFICACIONES (").append(certs.size()).append("):\n");
        if (certs.isEmpty()) {
            sb.append("  (Sin certificaciones registradas)\n");
        } else {
            for (CertificacionPersonal c : certs) {
                sb.append("  \u2022 ").append(c.getNombre()).append(" [").append(c.getEntidad())
                        .append("] — Vence: ").append(fmtFecha(c.getFechaVencimiento()))
                        .append(" (").append(c.getEstado()).append(")\n");
            }
        }
        mostrarDialogoTexto("Ficha de Personal", sb.toString());
    }

    // =========================================================================
    // ASIGNACIÓN DE HORARIOS Y CERTIFICACIONES (DIÁLOGOS)
    // =========================================================================

    private void abrirDialogoAsignarHorario(String personalIdInicial) {
        List<Opcion> entrenadores = new ArrayList<>();
        for (com.cdtm.erp.model.Personal p : DatosCompartidos.PERSONAL) {
            if (p.isActivo()) {
                entrenadores.add(new Opcion(p.getId(), p.getNombre() + " (" + p.getRolEtiqueta() + ")"));
            }
        }
        if (entrenadores.isEmpty() || DatosCompartidos.HORARIOS.isEmpty()) {
            aviso("Debe existir al menos un personal activo y un horario programado.");
            return;
        }
        JComboBox<Opcion> cmbPers = new JComboBox<>();
        Combos.llenar(cmbPers, entrenadores, personalIdInicial);
        JComboBox<Opcion> cmbHor = new JComboBox<>();
        List<Opcion> opsHor = new ArrayList<>();
        for (Horario h : DatosCompartidos.HORARIOS) {
            opsHor.add(new Opcion(h.getId(), DatosCompartidos.nombreSede(h.getSedeId()) + " \u00b7 "
                    + DatosCompartidos.nombreDeporte(h.getDeporteId()) + " " + h.getCategoria()
                    + " \u00b7 " + h.getDiasSemana() + " (" + h.getRango() + ")"));
        }
        Combos.llenar(cmbHor, opsHor, null);

        JPanel p = new JPanel(new GridLayout(0, 1, 6, 6));
        p.add(new JLabel("Personal / Entrenador:"));
        p.add(cmbPers);
        p.add(new JLabel("Horario y Sede a asignar:"));
        p.add(cmbHor);

        if (JOptionPane.showConfirmDialog(this, p, "Asignar sede y horario",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            String pid = Combos.clave(cmbPers);
            String hid = Combos.clave(cmbHor);
            com.cdtm.erp.model.Personal pers = DatosCompartidos.buscarPersonal(pid);
            Horario hor = DatosCompartidos.buscarHorario(hid);
            if (pers == null || hor == null) {
                return;
            }
            if (hor.getProfesores() == null) {
                hor.setProfesores(new ArrayList<>());
            }
            if (hor.getProfesores().contains(pid)) {
                aviso(pers.getNombre() + " ya est\u00e1 asignado a este horario.");
                return;
            }
            // Valida política multisede si ya dicta en otra sede
            Set<String> sedesActuales = sedesIdsDe(pid);
            if (!pers.isPermiteMultisede() && !sedesActuales.isEmpty() && !sedesActuales.contains(hor.getSedeId())) {
                int r = JOptionPane.showConfirmDialog(this,
                        pers.getNombre() + " no tiene marcada la opci\u00f3n 'Permite dictar en varias sedes'.\n"
                        + "\u00bfDeseas habilitarle multisede y completar la asignaci\u00f3n?",
                        "Pol\u00edtica multisede", JOptionPane.YES_NO_OPTION);
                if (r != JOptionPane.YES_OPTION) {
                    return;
                }
                pers.setPermiteMultisede(true);
            }
            hor.getProfesores().add(pid);
            personalSeleccionadoId = pid;
            DatosCompartidos.notificarCambio();
        }
    }

    private void quitarHorarioDePersonal(int filaModelo) {
        if (filaModelo < 0 || filaModelo >= sedesAsigVisibles.size() || personalSeleccionadoId == null) {
            return;
        }
        Horario h = sedesAsigVisibles.get(filaModelo);
        com.cdtm.erp.model.Personal p = DatosCompartidos.buscarPersonal(personalSeleccionadoId);
        desasignarProfesorDeHorario(h, p);
    }

    private void desasignarProfesorDeHorario(Horario h, com.cdtm.erp.model.Personal p) {
        if (h == null || p == null) {
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "\u00bfQuitar a " + p.getNombre() + " del horario "
                + DatosCompartidos.describirHorario(h) + "?", "Desasignar horario",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            if (h.getProfesores() != null) {
                h.getProfesores().remove(p.getId());
                DatosCompartidos.notificarCambio();
            }
        }
    }

    private void abrirDialogoCertificacion(String personalIdDefecto, CertificacionPersonal existente) {
        List<Opcion> opsPers = new ArrayList<>();
        for (com.cdtm.erp.model.Personal p : DatosCompartidos.PERSONAL) {
            opsPers.add(new Opcion(p.getId(), p.getNombre() + " (" + p.getId() + ")"));
        }
        if (opsPers.isEmpty()) {
            aviso("Registra primero un miembro del personal.");
            return;
        }
        JComboBox<Opcion> cmbPers = new JComboBox<>();
        Combos.llenar(cmbPers, opsPers, existente != null ? existente.getPersonalId() : personalIdDefecto);
        cmbPers.setEnabled(existente == null);
        Campo txtNomCert = new Campo().longitud(80);
        Campo txtEntidad = new Campo().longitud(60);
        CampoFecha txtVenc = new CampoFecha();
        if (existente != null) {
            txtNomCert.setText(existente.getNombre());
            txtEntidad.setText(existente.getEntidad());
            txtVenc.setFecha(existente.getFechaVencimiento());
        } else {
            txtVenc.setFecha(LocalDate.now().plusYears(1));
        }

        JPanel p = new JPanel(new GridLayout(0, 1, 6, 5));
        p.add(new JLabel("Personal:"));
        p.add(cmbPers);
        p.add(new JLabel("Certificaci\u00f3n o licencia (*):"));
        p.add(txtNomCert);
        p.add(new JLabel("Entidad emisora:"));
        p.add(txtEntidad);
        p.add(new JLabel("Fecha de vencimiento (dd/mm/aaaa):"));
        p.add(txtVenc);

        String tit = existente == null ? "Agregar certificaci\u00f3n" : "Editar certificaci\u00f3n";
        if (JOptionPane.showConfirmDialog(this, p, tit, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE)
                == JOptionPane.OK_OPTION) {
            String nom = txtNomCert.getText().trim();
            if (nom.isEmpty()) {
                aviso("Ingresa el nombre de la certificaci\u00f3n.");
                return;
            }
            CertificacionPersonal c = existente == null ? new CertificacionPersonal() : existente;
            c.setPersonalId(Combos.clave(cmbPers));
            c.setNombre(nom);
            c.setEntidad(txtEntidad.getText().trim());
            c.setFechaVencimiento(txtVenc.getFecha());
            c.setEstado(c.getEstado());
            DatosCompartidos.guardarCertificacion(c);
        }
    }

    private void eliminarCertificacion(CertificacionPersonal c) {
        if (c == null) {
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "\u00bfEliminar la certificaci\u00f3n \"" + c.getNombre() + "\"?",
                "Certificaciones", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            DatosCompartidos.eliminarCertificacion(c.getId());
        }
    }

    // =========================================================================
    // REPORTES Y PAGOS / LIQUIDACIONES
    // =========================================================================

    private void mostrarReportePersonal() {
        int tot = DatosCompartidos.PERSONAL.size();
        int act = 0;
        int ent = 0;
        int adm = 0;
        int rec = 0;
        int certVenc = 0;
        for (com.cdtm.erp.model.Personal p : DatosCompartidos.PERSONAL) {
            if (p.isActivo()) {
                act++;
            }
            if (com.cdtm.erp.model.Personal.ROL_ENT.equals(p.getRol())) {
                ent++;
            } else if (com.cdtm.erp.model.Personal.ROL_ADM.equals(p.getRol())) {
                adm++;
            } else {
                rec++;
            }
        }
        for (CertificacionPersonal c : DatosCompartidos.CERTIFICACIONES) {
            if (CertificacionPersonal.ESTADO_VENCIDA.equals(c.getEstado())
                    || CertificacionPersonal.ESTADO_POR_VENCER.equals(c.getEstado())) {
                certVenc++;
            }
        }
        StringBuilder sb = new StringBuilder();
        sb.append("REPORTE EJECUTIVO DE PERSONAL Y ENTRENADORES — CDTM\n");
        sb.append("Fecha de emisi\u00f3n: ").append(Formato.fecha(LocalDate.now())).append("\n");
        sb.append("===================================================================\n");
        sb.append(String.format("Total personal: %d  |  Activos: %d  |  Inactivos: %d%n", tot, act, tot - act));
        sb.append(String.format("Distribuci\u00f3n:   %d Entrenadores  |  %d Administradores  |  %d Recepci\u00f3n%n", ent, adm, rec));
        sb.append(String.format("Certificaciones vencidas o por vencer (30 d\u00edas): %d%n%n", certVenc));
        sb.append(String.format("%-13s %-24s %-14s %-18s %-10s%n",
                "C\u00d3DIGO", "NOMBRE", "ROL", "CONTRATO", "ESTADO"));
        sb.append("-------------------------------------------------------------------\n");
        for (com.cdtm.erp.model.Personal p : DatosCompartidos.PERSONAL) {
            sb.append(String.format("%-13s %-24s %-14s %-18s %-10s%n",
                    p.getId(), cortar(p.getNombre(), 23), p.getRolEtiqueta(),
                    cortar(p.getTipoContrato(), 17), p.isActivo() ? "Activo" : "Inactivo"));
        }
        mostrarDialogoTexto("Reporte de Personal", sb.toString());
    }

    private void mostrarBoletaPago(PagoFila f) {
        StringBuilder sb = new StringBuilder();
        sb.append("BOLETA DE LIQUIDACI\u00d3N MENSUAL — CDTM\n");
        sb.append("================================================\n");
        sb.append("Periodo:          ").append(f.mes).append("\n");
        sb.append("C\u00f3digo:           ").append(f.personal.getId()).append("\n");
        sb.append("Personal:         ").append(f.personal.getNombre()).append("\n");
        sb.append("DNI:              ").append(f.personal.getDni().isEmpty() ? "\u2014" : f.personal.getDni()).append("\n");
        sb.append("Cargo / Contrato: ").append(f.personal.getRolEtiqueta()).append(" / ").append(f.personal.getTipoContrato()).append("\n");
        sb.append("------------------------------------------------\n");
        sb.append(String.format("Sueldo fijo mensual:      %12s%n", Formato.dinero(f.sueldoFijo)));
        sb.append(String.format("Horas dictadas en el mes: %10.2f h%n", f.horasMes));
        sb.append(String.format("Tarifa por hora:          %12s%n", Formato.dinero(f.personal.getPrecioHora())));
        sb.append(String.format("Subtotal por horas:       %12s%n", Formato.dinero(f.pagoHoras)));
        sb.append("================================================\n");
        sb.append(String.format("TOTAL A PAGAR:            %12s%n", Formato.dinero(f.total)));
        mostrarDialogoTexto("Boleta de Liquidaci\u00f3n", sb.toString());
    }

    private void registrarPagoEnCaja() {
        int filaVista = tblPagos.getSelectedRow();
        if (filaVista < 0) {
            aviso("Selecciona una persona de la tabla de liquidaciones.");
            return;
        }
        PagoFila pf = pagosVisibles.get(tblPagos.convertRowIndexToModel(filaVista));
        if (pf.total <= 0) {
            aviso("El monto a pagar de " + pf.personal.getNombre() + " en este mes es S/ 0.00.");
            return;
        }
        if (DatosCompartidos.SEDES.isEmpty()) {
            aviso("No hay sedes registradas para imputar el egreso.");
            return;
        }
        List<Opcion> opsSede = new ArrayList<>();
        String sedeDef = null;
        Set<String> sedesPers = sedesIdsDe(pf.personal.getId());
        if (!sedesPers.isEmpty()) {
            sedeDef = sedesPers.iterator().next();
        }
        for (Sede s : DatosCompartidos.SEDES) {
            opsSede.add(new Opcion(s.getId(), s.getNombre()));
        }
        JComboBox<Opcion> cmbSede = new JComboBox<>();
        Combos.llenar(cmbSede, opsSede, sedeDef);
        JComboBox<String> cmbMedio = new JComboBox<>(new String[]{"Transferencia", "Efectivo", "Yape / Plin"});

        JPanel panel = new JPanel(new GridLayout(0, 1, 6, 5));
        panel.add(new JLabel("Personal: " + pf.personal.getNombre() + " — Total: " + Formato.dinero(pf.total)));
        panel.add(new JLabel("Sede a imputar el egreso:"));
        panel.add(cmbSede);
        panel.add(new JLabel("Medio de pago:"));
        panel.add(cmbMedio);

        if (JOptionPane.showConfirmDialog(this, panel, "Registrar pago de planilla en Caja Chica",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            DatosCompartidos.CAJA.add(new MovimientoCaja(
                    LocalDate.now(),
                    Combos.clave(cmbSede),
                    MovimientoCaja.EGRESO,
                    Finanzas.CONCEPTO_PLANILLA,
                    pf.personal.getNombre() + " (" + pf.mes + ")",
                    pf.total,
                    "planilla|" + pf.mes + "|" + pf.personal.getId(),
                    String.valueOf(cmbMedio.getSelectedItem())));
            DatosCompartidos.notificarCambio();
            JOptionPane.showMessageDialog(this, "Pago registrado en Caja Chica correctamente.",
                    "Planilla", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void mostrarDialogoTexto(String titulo, String contenido) {
        JDialog d = new JDialog(this, titulo, true);
        d.setLayout(new BorderLayout(8, 8));
        JTextArea area = new JTextArea(contenido);
        area.setEditable(false);
        area.setFont(new java.awt.Font("Consolas", java.awt.Font.PLAIN, 13));
        area.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        d.add(new JScrollPane(area), BorderLayout.CENTER);
        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        JButton btnImp = crearBotonRelleno("Imprimir", Estilo.VERDE);
        JButton btnCerrar = crearBotonContorno("Cerrar", Estilo.TEXTO);
        btnImp.addActionListener(e -> {
            try {
                area.print();
            } catch (Exception ex) {
                aviso("No se pudo imprimir: " + ex.getMessage());
            }
        });
        btnCerrar.addActionListener(e -> d.dispose());
        sur.add(btnImp);
        sur.add(btnCerrar);
        d.add(sur, BorderLayout.SOUTH);
        Estilo.aplicar(d.getContentPane());
        d.setSize(660, 480);
        d.setLocationRelativeTo(this);
        d.setVisible(true);
    }

    // =========================================================================
    // REFRESCO DE TODAS LAS PESTAÑAS
    // =========================================================================

    private void refrescar() {
        llenarCombosFiltros();
        cargarTablaPersonal();
        if (personalSeleccionadoId == null && !DatosCompartidos.PERSONAL.isEmpty()) {
            personalSeleccionadoId = DatosCompartidos.PERSONAL.get(0).getId();
        }
        cargarSubtablasPersonal();
        cargarTabContratos();
        cargarTabAsignaciones();
        cargarTabCertificaciones();
        cargarTabAsistencia();
        cargarTabPagos();
    }

    private void llenarCombosFiltros() {
        List<Opcion> opsPersTodos = new ArrayList<>();
        opsPersTodos.add(new Opcion("", "Todo el personal"));
        for (com.cdtm.erp.model.Personal p : DatosCompartidos.PERSONAL) {
            opsPersTodos.add(new Opcion(p.getId(), p.getNombre()));
        }
        Combos.llenar(cmbFiltroAsigEnt, opsPersTodos, Combos.clave(cmbFiltroAsigEnt));
        Combos.llenar(cmbFiltroCertPers, opsPersTodos, Combos.clave(cmbFiltroCertPers));
        Combos.llenar(cmbFiltroAsisPers, opsPersTodos, Combos.clave(cmbFiltroAsisPers));

        List<Opcion> opsSedes = new ArrayList<>();
        opsSedes.add(new Opcion("", "Todas las sedes"));
        for (Sede s : DatosCompartidos.SEDES) {
            opsSedes.add(new Opcion(s.getId(), s.getNombre()));
        }
        Combos.llenar(cmbFiltroAsigSede, opsSedes, Combos.clave(cmbFiltroAsigSede));

        List<Opcion> opsMeses = new ArrayList<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMMM yyyy", new Locale("es", "PE"));
        for (int i = 0; i < 12; i++) {
            YearMonth ym = YearMonth.now().minusMonths(i);
            String txt = ym.format(fmt);
            opsMeses.add(new Opcion(ym.toString(), Character.toUpperCase(txt.charAt(0)) + txt.substring(1)));
        }
        String mesAsisActual = Combos.clave(cmbFiltroAsisMes);
        Combos.llenar(cmbFiltroAsisMes, opsMeses, mesAsisActual.isEmpty() ? YearMonth.now().toString() : mesAsisActual);
        String mesPagoActual = Combos.clave(cmbMesPago);
        Combos.llenar(cmbMesPago, opsMeses, mesPagoActual.isEmpty() ? YearMonth.now().toString() : mesPagoActual);
    }

    private void cargarTablaPersonal() {
        String q = txtBuscarPersonal.getText().trim().toLowerCase();
        String rolFiltro = String.valueOf(cmbFiltroRol.getSelectedItem());
        String estFiltro = String.valueOf(cmbFiltroEstado.getSelectedItem());

        personalVisible.clear();
        List<Object[]> filas = new ArrayList<>();
        int total = DatosCompartidos.PERSONAL.size();
        int activos = 0;

        for (com.cdtm.erp.model.Personal p : DatosCompartidos.PERSONAL) {
            if (p.isActivo()) {
                activos++;
            }
            if (!"Todos los roles".equals(rolFiltro) && !rolFiltro.equals(p.getRolEtiqueta())) {
                continue;
            }
            String est = p.isActivo() ? "Activo" : "Inactivo";
            if (!"Todos".equals(estFiltro) && !estFiltro.equals(est)) {
                continue;
            }
            if (!q.isEmpty()
                    && !p.getId().toLowerCase().contains(q)
                    && !nz(p.getDni()).toLowerCase().contains(q)
                    && !nz(p.getNombre()).toLowerCase().contains(q)
                    && !p.getRolEtiqueta().toLowerCase().contains(q)
                    && !nz(p.getEspecialidad()).toLowerCase().contains(q)) {
                continue;
            }
            personalVisible.add(p);
            filas.add(new Object[]{
                p.getId(),
                nz(p.getDni()).isEmpty() ? "\u2014" : p.getDni(),
                p.getNombre(),
                p.getRolEtiqueta(),
                nz(p.getEspecialidad()).isEmpty() ? "\u2014" : p.getEspecialidad(),
                resumenSedesDe(p),
                p.getTipoContrato(),
                p.getPrecioHora() > 0 ? Formato.dinero(p.getPrecioHora()) : "\u2014",
                est,
                ""
            });
        }
        modPersonal.setFilas(filas);
        lblResumenConteo.setText("Total de personal: " + total
                + "   \u00b7   Activos: " + activos
                + "   \u00b7   Inactivos: " + (total - activos));
    }

    private void cargarSubtablasPersonal() {
        sedesAsigVisibles.clear();
        List<Object[]> fSedes = new ArrayList<>();
        double totalHoras = 0.0;
        if (personalSeleccionadoId != null) {
            for (Horario h : DatosCompartidos.HORARIOS) {
                if (h.getProfesores() != null && h.getProfesores().contains(personalSeleccionadoId)) {
                    sedesAsigVisibles.add(h);
                    double hs = h.getHorasSemanales();
                    totalHoras += hs;
                    fSedes.add(new Object[]{
                        DatosCompartidos.nombreSede(h.getSedeId()),
                        DatosCompartidos.nombreDeporte(h.getDeporteId()) + " " + h.getCategoria(),
                        h.getDiasSemana() + " (" + h.getRango() + ")",
                        String.format(Locale.US, "%.1f", hs),
                        ""
                    });
                }
            }
        }
        modSedesAsig.setFilas(fSedes);
        lblTotalHorasSem.setText(String.format(Locale.US, "Total horas semanales: %.1f h", totalHoras));

        certsSubVisibles.clear();
        List<Object[]> fCerts = new ArrayList<>();
        if (personalSeleccionadoId != null) {
            for (CertificacionPersonal c : DatosCompartidos.listarCertificacionesPersonal(personalSeleccionadoId)) {
                certsSubVisibles.add(c);
                fCerts.add(new Object[]{
                    c.getNombre(),
                    c.getEntidad().isEmpty() ? "\u2014" : c.getEntidad(),
                    fmtFecha(c.getFechaVencimiento()),
                    c.getEstado(),
                    ""
                });
            }
        }
        modCertsSub.setFilas(fCerts);
    }

    private void cargarTabContratos() {
        String filtroTipo = String.valueOf(cmbFiltroContratoTipo.getSelectedItem());
        contratosVisibles.clear();
        List<Object[]> filas = new ArrayList<>();
        LocalDate hoy = LocalDate.now();
        for (com.cdtm.erp.model.Personal p : DatosCompartidos.PERSONAL) {
            if (!"Todos los contratos".equals(filtroTipo) && !filtroTipo.equals(p.getTipoContrato())) {
                continue;
            }
            contratosVisibles.add(p);
            String estContrato;
            if (!p.isActivo()) {
                estContrato = "Inactivo";
            } else if (p.getFechaFin() == null) {
                estContrato = "Vigente";
            } else if (p.getFechaFin().isBefore(hoy)) {
                estContrato = "Vencido";
            } else if (!p.getFechaFin().isAfter(hoy.plusDays(30))) {
                estContrato = "Por vencer";
            } else {
                estContrato = "Vigente";
            }
            filas.add(new Object[]{
                p.getId(),
                p.getNombre(),
                p.getRolEtiqueta(),
                p.getTipoContrato(),
                p.getJornada(),
                fmtFecha(p.getFechaInicio()),
                fmtFecha(p.getFechaFin()),
                Formato.dinero(p.getSueldoFijo()),
                p.getPrecioHora() > 0 ? Formato.dinero(p.getPrecioHora()) : "\u2014",
                estContrato,
                ""
            });
        }
        modContratos.setFilas(filas);
    }

    private void cargarTabAsignaciones() {
        String pidFiltro = Combos.clave(cmbFiltroAsigEnt);
        String sidFiltro = Combos.clave(cmbFiltroAsigSede);
        asignacionesVisibles.clear();
        List<Object[]> filas = new ArrayList<>();
        for (Horario h : DatosCompartidos.HORARIOS) {
            if (!sidFiltro.isEmpty() && !sidFiltro.equals(h.getSedeId())) {
                continue;
            }
            if (h.getProfesores() == null) {
                continue;
            }
            for (String pid : h.getProfesores()) {
                if (!pidFiltro.isEmpty() && !pidFiltro.equals(pid)) {
                    continue;
                }
                com.cdtm.erp.model.Personal p = DatosCompartidos.buscarPersonal(pid);
                if (p == null) {
                    continue;
                }
                asignacionesVisibles.add(new Object[]{h, p});
                int oc = DatosCompartidos.contarAlumnosEnHorario(h.getId());
                filas.add(new Object[]{
                    p.getNombre(),
                    DatosCompartidos.nombreSede(h.getSedeId()),
                    DatosCompartidos.nombreDeporte(h.getDeporteId()) + " " + h.getCategoria(),
                    h.getDiasSemana(),
                    h.getRango(),
                    String.format(Locale.US, "%.1f h", h.getHorasSemanales()),
                    oc + " / " + h.getCupoMaximo(),
                    ""
                });
            }
        }
        modAsignaciones.setFilas(filas);
    }

    private void cargarTabCertificaciones() {
        String pidFiltro = Combos.clave(cmbFiltroCertPers);
        String estFiltro = String.valueOf(cmbFiltroCertEstado.getSelectedItem());
        certsGlobalesVisibles.clear();
        List<Object[]> filas = new ArrayList<>();
        for (CertificacionPersonal c : DatosCompartidos.CERTIFICACIONES) {
            if (!pidFiltro.isEmpty() && !pidFiltro.equals(c.getPersonalId())) {
                continue;
            }
            String est = c.getEstado();
            if (!"Todos".equals(estFiltro) && !estFiltro.equals(est)) {
                continue;
            }
            certsGlobalesVisibles.add(c);
            filas.add(new Object[]{
                DatosCompartidos.nombrePersonal(c.getPersonalId()),
                c.getNombre(),
                c.getEntidad().isEmpty() ? "\u2014" : c.getEntidad(),
                fmtFecha(c.getFechaVencimiento()),
                est,
                ""
            });
        }
        modCertsGlobal.setFilas(filas);
    }

    private void cargarTabAsistencia() {
        String pidFiltro = Combos.clave(cmbFiltroAsisPers);
        String mesKey = Combos.clave(cmbFiltroAsisMes);
        YearMonth mes = mesKey.isEmpty() ? YearMonth.now() : YearMonth.parse(mesKey);
        List<Object[]> filas = new ArrayList<>();
        double horasAcum = 0.0;

        for (com.cdtm.erp.model.Asistencia a : DatosCompartidos.ASISTENCIAS) {
            if (!com.cdtm.erp.model.Asistencia.TIPO_PERSONAL.equals(a.getTipo())) {
                continue;
            }
            if (!Finanzas.enMes(a.getFecha(), mes)) {
                continue;
            }
            if (!pidFiltro.isEmpty() && !pidFiltro.equals(a.getRef())) {
                continue;
            }
            Horario h = DatosCompartidos.buscarHorario(a.getHorarioId());
            double hrs = a.getMinutosTrabajados() > 0 ? a.getHorasReales()
                    : (Boolean.TRUE.equals(a.getAsistio()) && h != null ? h.getHoras() : 0.0);
            if (Boolean.TRUE.equals(a.getAsistio())) {
                horasAcum += hrs;
            }
            filas.add(new Object[]{
                fmtFecha(a.getFecha()),
                DatosCompartidos.nombrePersonal(a.getRef()),
                h == null ? "\u2014" : DatosCompartidos.nombreSede(h.getSedeId()),
                h == null ? a.getHorarioId() : h.getRango(),
                a.getHoraEntrada().isEmpty() ? "\u2014" : a.getHoraEntrada(),
                a.getHoraSalida().isEmpty() ? "\u2014" : a.getHoraSalida(),
                hrs > 0 ? String.format(Locale.US, "%.2f h", hrs) : "\u2014",
                a.getEstado().isEmpty() ? "Sin marcar" : a.getEstado(),
                a.getObservaciones().isEmpty() ? "\u2014" : a.getObservaciones()
            });
        }
        modAsisPers.setFilas(filas);
        lblResumenAsis.setText(String.format(Locale.US, "Registros: %d   \u00b7   Horas acumuladas: %.1f h",
                filas.size(), horasAcum));
    }

    private void cargarTabPagos() {
        String mesKey = Combos.clave(cmbMesPago);
        YearMonth mes = mesKey.isEmpty() ? YearMonth.now() : YearMonth.parse(mesKey);
        pagosVisibles.clear();
        List<Object[]> filas = new ArrayList<>();
        double totalGeneral = 0.0;

        for (com.cdtm.erp.model.Personal p : DatosCompartidos.PERSONAL) {
            double horasMes = 0.0;
            for (com.cdtm.erp.model.Asistencia a : DatosCompartidos.ASISTENCIAS) {
                if (com.cdtm.erp.model.Asistencia.TIPO_PERSONAL.equals(a.getTipo())
                        && p.getId().equals(a.getRef())
                        && Boolean.TRUE.equals(a.getAsistio())
                        && Finanzas.enMes(a.getFecha(), mes)) {
                    if (a.getMinutosTrabajados() > 0) {
                        horasMes += a.getHorasReales();
                    } else {
                        Horario h = DatosCompartidos.buscarHorario(a.getHorarioId());
                        if (h != null) {
                            horasMes += h.getHoras();
                        }
                    }
                }
            }
            double fijo = p.isActivo() ? p.getSueldoFijo() : 0.0;
            double pagoHoras = horasMes * p.getPrecioHora();
            double total = fijo + pagoHoras;
            totalGeneral += total;

            PagoFila pf = new PagoFila(p, mes, fijo, horasMes, pagoHoras, total);
            pagosVisibles.add(pf);
            filas.add(new Object[]{
                p.getId(),
                p.getNombre(),
                p.getRolEtiqueta(),
                p.getTipoContrato(),
                Formato.dinero(fijo),
                String.format(Locale.US, "%.2f h", horasMes),
                p.getPrecioHora() > 0 ? Formato.dinero(p.getPrecioHora()) : "\u2014",
                Formato.dinero(pagoHoras),
                Formato.dinero(total),
                ""
            });
        }
        modPagos.setFilas(filas);
        lblTotalPlanilla.setText("Total planilla del mes: " + Formato.dinero(totalGeneral));
    }

    // =========================================================================
    // AYUDANTES VISUALES Y DE DATOS
    // =========================================================================

    private Set<String> sedesIdsDe(String personalId) {
        Set<String> ids = new LinkedHashSet<>();
        for (Horario h : DatosCompartidos.HORARIOS) {
            if (h.getProfesores() != null && h.getProfesores().contains(personalId)) {
                ids.add(h.getSedeId());
            }
        }
        return ids;
    }

    private String resumenSedesDe(com.cdtm.erp.model.Personal p) {
        Set<String> nombres = new LinkedHashSet<>();
        for (String sid : sedesIdsDe(p.getId())) {
            nombres.add(DatosCompartidos.nombreSede(sid));
        }
        if (nombres.isEmpty()) {
            return com.cdtm.erp.model.Personal.ROL_ADM.equals(p.getRol()) ? "Sede Central" : "\u2014";
        }
        return String.join(", ", nombres);
    }

    private static JPanel barraVerdeSeccion(String titulo, JComponent derecha) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setBackground(Estilo.VERDE);
        p.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 10));
        JLabel l = new JLabel(titulo);
        l.setName("lblNegBarra");
        l.setForeground(Color.WHITE);
        p.add(l, BorderLayout.WEST);
        if (derecha != null) {
            p.add(derecha, BorderLayout.EAST);
        }
        return p;
    }

    private static JLabel etiquetaBlanca(String t) {
        JLabel l = new JLabel(t);
        l.setName("lblEtBlanca");
        l.setForeground(Color.WHITE);
        return l;
    }

    private static JPanel campo(String etiqueta, boolean obligatorio, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.setOpaque(false);
        JLabel l = new JLabel(obligatorio
                ? "<html><span style='color:#17231C'>" + etiqueta + "</span> <span style='color:#C0262D'>*</span></html>"
                : etiqueta);
        l.setName("lblEtCampo");
        l.setForeground(Estilo.MUTED);
        p.add(l, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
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

    private static String fmtFecha(LocalDate f) {
        return f == null ? "\u2014" : Formato.fecha(f);
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }

    private static String cortar(String s, int max) {
        if (s == null) {
            return "";
        }
        return s.length() <= max ? s : s.substring(0, max - 1) + "\u2026";
    }

    private void aviso(String m) {
        JOptionPane.showMessageDialog(this, m, "Gesti\u00f3n de Personal", JOptionPane.WARNING_MESSAGE);
    }

    private static class PagoFila {
        final com.cdtm.erp.model.Personal personal;
        final YearMonth mes;
        final double sueldoFijo;
        final double horasMes;
        final double pagoHoras;
        final double total;

        PagoFila(com.cdtm.erp.model.Personal p, YearMonth m, double f, double h, double ph, double t) {
            this.personal = p;
            this.mes = m;
            this.sueldoFijo = f;
            this.horasMes = h;
            this.pagoHoras = ph;
            this.total = t;
        }
    }
}