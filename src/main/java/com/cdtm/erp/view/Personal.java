package com.cdtm.erp.view;

import com.cdtm.erp.model.CertificacionPersonal;
import com.cdtm.erp.model.Deporte;
import com.cdtm.erp.model.Horario;
import com.cdtm.erp.model.MovimientoCaja;
import com.cdtm.erp.model.Sede;
import com.cdtm.erp.dao.Correlativos;
import com.cdtm.erp.service.DatosCompartidos;
import com.cdtm.erp.service.HorarioService;
import com.cdtm.erp.service.PlanillaService;
import com.cdtm.erp.util.Campo;
import com.cdtm.erp.util.CampoFecha;
import com.cdtm.erp.util.CeldaAcciones;
import com.cdtm.erp.util.Combos;
import com.cdtm.erp.util.Estilo;
import com.cdtm.erp.util.ExportadorXlsx;
import com.cdtm.erp.util.Finanzas;
import com.cdtm.erp.util.Formato;
import com.cdtm.erp.util.Tema;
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
    private final Tema.Pestanas tabs = new Tema.Pestanas();

    // Estado de edición / selección en Datos Generales
    private String editPersonalId;
    private final JLabel lblCodigo = new JLabel();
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
    private final Tema.PildoraLabel lblTotalHorasSem = new Tema.PildoraLabel("Total horas semanales: 0.0 h", Tema.MENTA, Tema.VERDE);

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
    private final Tema.PildoraLabel lblResumenConteo = new Tema.PildoraLabel(
            "Total de personal: 0   \u00b7   Activos: 0   \u00b7   Inactivos: 0", Tema.CREMA, Tema.TEXTO_CREMA);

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
    private final Tema.PildoraLabel lblResumenAsis = new Tema.PildoraLabel(
            "Registros: 0   \u00b7   Horas acumuladas: 0.0 h", Tema.ARENA, Tema.TEXTO);

    // Pestaña 6: Pagos y Liquidaciones
    private final JComboBox<Opcion> cmbMesPago = new JComboBox<>();
    private final ModeloSoloLectura modPagos = new ModeloSoloLectura(
            "C\u00f3digo", "Personal", "Rol", "Jornada", "Horas mes",
            "Sueldo base / Pago horas", "Horas extras (+)", "Descuentos (-)", "Total neto a pagar", "Acciones");
    private final JTable tblPagos = new JTable(modPagos);
    private final List<PagoFila> pagosVisibles = new ArrayList<>();
    private final Tema.PildoraLabel lblTotalPlanilla = new Tema.PildoraLabel("Total planilla del mes: S/ 0.00", Tema.MENTA, Tema.VERDE);

    public Personal() {
        super("ERP \u00b7 Consorcio Deportivo Madrid Trujillo \u2014 Gesti\u00f3n de Personal y Entrenadores");
        construirInterfaz();
        Marco.instalar(this, btnMenu, btnSalir, lblLogo, lblUsuario, this::refrescar);
        // Marco.instalar aplica el estilo antiguo a todo el árbol: aquí se impone la paleta cálida.
        Tema.pulir(getContentPane());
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
        JPanel fondo = Tema.lienzo();
        fondo.add(crearCabecera(), BorderLayout.NORTH);

        JPanel cuerpo = new JPanel(new BorderLayout(0, 12));
        cuerpo.setOpaque(false);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(12, 22, Tema.MARGEN_INFERIOR, 22));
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
        lblLogo.setIcon(Estilo.logo(40));
        return Tema.cabecera(lblLogo, lblUsuario, btnMenu, btnSalir);
    }

    private JPanel crearBarraTitulo() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0));
        p.add(Tema.titulo("Gesti\u00f3n de Personal y Entrenadores", "personal"), BorderLayout.CENTER);
        return p;
    }

    // -------------------------------------------------------------------------
    // TAB 1: DATOS GENERALES
    // -------------------------------------------------------------------------

    private JScrollPane crearTabDatosGenerales() {
        // La hoja es transparente: cada bloque (formulario, subtablas, tabla principal) es su propia tarjeta Bento.
        JPanel hoja = new JPanel(new BorderLayout(0, 14));
        hoja.setName("pnlHoja");
        hoja.setOpaque(false);

        // 1) Tarjeta superior: Información del personal
        JPanel pnlForm = new Tema.Tarjeta(new BorderLayout(14, 10));
        pnlForm.setName("tarjetaForm");
        pnlForm.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        pnlForm.add(Tema.tituloSeccion("Informaci\u00f3n del personal"), BorderLayout.NORTH);

        // Panel foto a la izquierda
        JPanel pnlFoto = new JPanel(new BorderLayout(0, 6));
        pnlFoto.setOpaque(false);
        pnlFoto.setPreferredSize(new Dimension(126, 154));
        lblFoto.setOpaque(true);
        lblFoto.setBackground(Tema.FONDO_INPUT);
        lblFoto.setBorder(BorderFactory.createLineBorder(Tema.BORDE_INPUT));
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
        cmbJornada.addActionListener(e -> aplicarJornada());
        btnCancelar.addActionListener(e -> limpiarFormulario());
        pBotonesForm.add(btnGuardar);
        pBotonesForm.add(btnCancelar);
        lblCodigo.setForeground(Estilo.TEXTO);
        pBotonesForm.add(lblCodigo);
        pnlForm.add(pBotonesForm, BorderLayout.SOUTH);

        hoja.add(pnlForm, BorderLayout.NORTH);

        // 2) Centro: tabla principal (Sedes y Certificaciones tienen sus pestañas propias)
        JPanel centro = new JPanel(new BorderLayout(0, 10));
        centro.setOpaque(false);

        // Tabla principal: Personal registrado
        JPanel cardPersonal = new Tema.Tarjeta(new BorderLayout(0, 0));
        cardPersonal.setName("tarjetaPersonal");

        JPanel filtrosDer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        filtrosDer.setOpaque(false);
        txtBuscarPersonal.setPreferredSize(new Dimension(240, 34));
        txtBuscarPersonal.setToolTipText("Buscar por DNI, nombre, cargo o especialidad");
        cmbFiltroRol.setPreferredSize(new Dimension(150, 34));
        cmbFiltroEstado.setPreferredSize(new Dimension(110, 34));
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
        JScrollPane spPersonal = Estilo.scroll(tblPersonal, 220);
        spPersonal.setMinimumSize(new Dimension(400, 190));
        cardPersonal.add(spPersonal, BorderLayout.CENTER);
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
        JButton btnFotocheck = crearBotonContorno("Fotocheck QR", Estilo.VERDE);
        btnFotocheck.addActionListener(e -> {
            int f = tblPersonal.getSelectedRow();
            if (f < 0) {
                aviso("Selecciona una persona de la tabla.");
            } else {
                CarnetQrDialog.abrirFotocheck(this, personalVisible.get(tblPersonal.convertRowIndexToModel(f)));
            }
        });
        btnReporte.addActionListener(e -> mostrarReportePersonal());
        btnExcel.addActionListener(e -> ExportadorXlsx.guardar(tblPersonal, this, "personal"));

        izq.add(btnNuevo);
        izq.add(btnMod);
        izq.add(btnDesact);
        izq.add(btnFotocheck);
        izq.add(btnReporte);
        izq.add(btnExcel);
        pie.add(izq, BorderLayout.WEST);

        pie.add(lblResumenConteo, BorderLayout.EAST);

        hoja.add(pie, BorderLayout.SOUTH);

        // Altura mínima garantizada para la tabla principal (siempre varias filas visibles)
        Dimension altoPersonal = new Dimension(400, 220);
        tblPersonal.setPreferredScrollableViewportSize(altoPersonal);
        cardPersonal.setMinimumSize(new Dimension(400, 280));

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

        return envolverEnScroll(hoja);
    }

    /**
     * Envuelve la hoja en un JScrollPane vertical transparente. La hoja sigue el ancho del viewport
     * y solo se desplaza cuando su altura preferida supera la visible; deja un margen inferior
     * transparente de 20 px bajo la tarjeta.
     */
    private static JScrollPane envolverEnScroll(JPanel hoja) {
        class Contenedor extends JPanel implements javax.swing.Scrollable {
            Contenedor() {
                super(new BorderLayout());
                setOpaque(false);
                setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
                add(hoja, BorderLayout.CENTER);
            }

            @Override
            public Dimension getPreferredScrollableViewportSize() {
                return getPreferredSize();
            }

            @Override
            public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int d) {
                return 16;
            }

            @Override
            public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int d) {
                return Math.max(16, r.height - 32);
            }

            @Override
            public boolean getScrollableTracksViewportWidth() {
                return true;
            }

            @Override
            public boolean getScrollableTracksViewportHeight() {
                java.awt.Container p = getParent();
                return p != null && p.getHeight() >= getPreferredSize().height;
            }
        }
        JScrollPane sp = new JScrollPane(new Contenedor(),
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    // -------------------------------------------------------------------------
    // TAB 2: CONTRATOS
    // -------------------------------------------------------------------------

    private JPanel crearTabContratos() {
        JPanel hoja = new Tema.Tarjeta(new BorderLayout(0, 10));
        hoja.setName("tarjetaContratos");

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filtros.setOpaque(false);
        cmbFiltroContratoTipo.setPreferredSize(new Dimension(210, 34));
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
        return conMargen(hoja);
    }

    // -------------------------------------------------------------------------
    // TAB 3: ASIGNACIÓN DE SEDES
    // -------------------------------------------------------------------------

    private JPanel crearTabAsignacionSedes() {
        JPanel hoja = new Tema.Tarjeta(new BorderLayout(0, 10));
        hoja.setName("tarjetaAsigGlobal");

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filtros.setOpaque(false);
        cmbFiltroAsigEnt.setPreferredSize(new Dimension(200, 34));
        cmbFiltroAsigSede.setPreferredSize(new Dimension(170, 34));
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
        return conMargen(hoja);
    }

    // -------------------------------------------------------------------------
    // TAB 4: CERTIFICACIONES
    // -------------------------------------------------------------------------

    private JPanel crearTabCertificaciones() {
        JPanel hoja = new Tema.Tarjeta(new BorderLayout(0, 10));
        hoja.setName("tarjetaCertsGlobal");

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filtros.setOpaque(false);
        cmbFiltroCertPers.setPreferredSize(new Dimension(200, 34));
        cmbFiltroCertEstado.setPreferredSize(new Dimension(130, 34));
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
        return conMargen(hoja);
    }

    // -------------------------------------------------------------------------
    // TAB 5: ASISTENCIA DEL PERSONAL
    // -------------------------------------------------------------------------

    private JPanel crearTabAsistencia() {
        JPanel hoja = new Tema.Tarjeta(new BorderLayout(0, 10));
        hoja.setName("tarjetaAsisPers");

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filtros.setOpaque(false);
        cmbFiltroAsisPers.setPreferredSize(new Dimension(210, 34));
        cmbFiltroAsisMes.setPreferredSize(new Dimension(170, 34));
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

        pie.add(lblResumenAsis, BorderLayout.EAST);
        hoja.add(pie, BorderLayout.SOUTH);
        return conMargen(hoja);
    }

    // -------------------------------------------------------------------------
    // TAB 6: PAGOS Y LIQUIDACIONES
    // -------------------------------------------------------------------------

    private JPanel crearTabPagos() {
        JPanel hoja = new Tema.Tarjeta(new BorderLayout(0, 10));
        hoja.setName("tarjetaPagos");

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filtros.setOpaque(false);
        cmbMesPago.setPreferredSize(new Dimension(180, 34));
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

        pie.add(lblTotalPlanilla, BorderLayout.EAST);

        hoja.add(pie, BorderLayout.SOUTH);
        return conMargen(hoja);
    }

    // =========================================================================
    // CONFIGURACIÓN DE TABLAS (INSIGNIAS, BOTONES DE ACCIÓN Y ANCHOS)
    // =========================================================================

    private void configurarTablas() {
        for (JTable t : Arrays.asList(tblSedesAsig, tblCertsSub, tblPersonal, tblContratos,
                tblAsignaciones, tblCertsGlobal, tblAsisPers, tblPagos)) {
            Tema.tabla(t, t == tblSedesAsig || t == tblCertsSub ? 36 : 40);
        }

        // Subtabla Sedes asignadas
        Estilo.anchos(tblSedesAsig, 110, 120, 145, 75, 85);
        CeldaAcciones.Proveedor provSede = f -> new CeldaAcciones.Icono[]{
            CeldaAcciones.Icono.ELIMINAR
        };
        tblSedesAsig.getColumnModel().getColumn(4).setCellRenderer(new CeldaAcciones(provSede));
        CeldaAcciones.instalar(tblSedesAsig, 4, provSede, (f, ic) -> quitarHorarioDePersonal(f));

        // Subtabla Certificaciones
        Estilo.anchos(tblCertsSub, 150, 85, 90, 115, 85);
        tblCertsSub.getColumnModel().getColumn(3).setCellRenderer(new Tema.InsigniaCelda());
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
        Estilo.anchos(tblPersonal, 100, 82, 165, 105, 100, 145, 110, 80, 105, 145);
        tblPersonal.getColumnModel().getColumn(8).setCellRenderer(new Tema.InsigniaCelda());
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
        Estilo.anchos(tblContratos, 105, 165, 95, 140, 115, 88, 88, 90, 80, 105, 65);
        tblContratos.getColumnModel().getColumn(9).setCellRenderer(new Tema.InsigniaCelda());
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
        Estilo.anchos(tblCertsGlobal, 175, 220, 140, 100, 120, 90);
        tblCertsGlobal.getColumnModel().getColumn(4).setCellRenderer(new Tema.InsigniaCelda());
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
        Estilo.anchos(tblAsisPers, 90, 160, 115, 135, 72, 72, 75, 105, 210);
        tblAsisPers.getColumnModel().getColumn(7).setCellRenderer(new Tema.InsigniaCelda());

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
        lblCodigo.setText("C\u00f3digo: " + Correlativos.PENDIENTE);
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
        cmbJornada.setSelectedItem(PlanillaService.JORNADA_POR_HORAS);
        txtSueldoFijo.setText("0.00");
        txtTarifaHora.setText("20.00");
        cmbEstado.setSelectedItem("Activo");
        chkMultisede.setSelected(false);
        btnGuardar.setText("Guardar personal");
    }

    /** Tiempo completo / parcial: sueldo fijo; Por horas: tarifa por hora. El campo que no aplica queda en 0.00. */
    private void aplicarJornada() {
        boolean porHoras = PlanillaService.esPorHoras(String.valueOf(cmbJornada.getSelectedItem()));
        txtSueldoFijo.setEnabled(!porHoras);
        txtTarifaHora.setEnabled(porHoras);
        if (porHoras) {
            txtSueldoFijo.setText("0.00");
            txtTarifaHora.setToolTipText(null);
        } else {
            txtTarifaHora.setText("0.00");
            double hs = PlanillaService.horasSemanaPorDefecto(String.valueOf(cmbJornada.getSelectedItem()));
            if (editPersonalId != null) {
                double asignadas = horasSemanalesDe(editPersonalId);
                hs = asignadas > 0 ? asignadas : hs;
            }
            txtTarifaHora.setToolTipText(String.format(Locale.US,
                    "Valor hora de referencia: S/ %.2f (%.1f h semanales)",
                    PlanillaService.valorHora(Formato.numero(txtSueldoFijo.getText()), hs), hs));
        }
    }

    private double horasSemanalesDe(String personalId) {
        double hs = 0.0;
        for (Horario h : DatosCompartidos.HORARIOS) {
            if (h.getProfesores() != null && h.getProfesores().contains(personalId)) {
                hs += h.getHorasSemanales();
            }
        }
        return hs;
    }

    private void editarPersonalFila(int filaModelo) {
        if (filaModelo < 0 || filaModelo >= personalVisible.size()) {
            return;
        }
        cargarEnFormulario(personalVisible.get(filaModelo));
    }

    private void cargarEnFormulario(com.cdtm.erp.model.Personal p) {
        editPersonalId = p.getId();
        lblCodigo.setText("C\u00f3digo: " + p.getId());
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
        aplicarJornada();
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
            com.cdtm.erp.ui.ModernDialog.message(this, "No se encontr\u00f3 personal registrado con el DNI " + dni + ".",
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
        double[] pago = PlanillaService.normalizar(String.valueOf(cmbJornada.getSelectedItem()),
                Formato.numero(txtSueldoFijo.getText()), Formato.numero(txtTarifaHora.getText()));
        double sueldoFijo = pago[0];
        double tarifaHora = pago[1];
        if (sueldoFijo <= 0 && tarifaHora <= 0) {
            aviso(PlanillaService.esPorHoras(String.valueOf(cmbJornada.getSelectedItem()))
                    ? "Indica la tarifa por hora del personal 'Por horas'."
                    : "Indica el sueldo fijo mensual del personal a tiempo completo o parcial.");
            return;
        }
        String rol = Combos.clave(cmbRol);
        Object espObj = cmbEspecialidad.getEditor().getItem();
        String especialidad = espObj == null ? "" : espObj.toString().trim();
        String tipoContrato = String.valueOf(cmbTipoContrato.getSelectedItem());
        String jornada = String.valueOf(cmbJornada.getSelectedItem());
        boolean activo = "Activo".equals(cmbEstado.getSelectedItem());
        boolean multisede = chkMultisede.isSelected();

        if (editPersonalId == null) {
            com.cdtm.erp.model.Personal nuevo = new com.cdtm.erp.model.Personal(
                    "", nombre, dni, txtTelefono.getText().trim(), especialidad,
                    rol, tarifaHora, activo, "", "");
            nuevo.setFoto(rutaFotoActual);
            nuevo.setCorreo(txtCorreo.getText().trim());
            nuevo.setTipoContrato(tipoContrato);
            nuevo.setFechaInicio(fi);
            nuevo.setFechaFin(ff);
            nuevo.setSueldoFijo(sueldoFijo);
            nuevo.setJornada(jornada);
            nuevo.setPermiteMultisede(multisede);
            if (!DatosCompartidos.registrarPersonal(nuevo)) {
                return;
            }
            personalSeleccionadoId = nuevo.getId();
            limpiarFormulario();
            refrescar();
            com.cdtm.erp.ui.ModernDialog.message(this, "Personal registrado con el c\u00f3digo " + nuevo.getId() + ".",
                    "Personal", JOptionPane.INFORMATION_MESSAGE);
            return;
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
        if (com.cdtm.erp.ui.ModernDialog.option(this, "\u00bfDeseas " + accion + " a " + p.getNombre() + "?",
                "Estado de personal", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            p.setActivo(!p.isActivo());
            DatosCompartidos.notificarCambio();
        }
    }

    private void verFichaPersonal(com.cdtm.erp.model.Personal p) {
        List<CertificacionPersonal> certs = DatosCompartidos.listarCertificacionesPersonal(p.getId());
        mostrarFichaBento(p, certs);
    }

    private static final java.awt.Color FICHA_VERDE = new java.awt.Color(0x1B5E3A);
    private static final java.awt.Color FICHA_CREMA = new java.awt.Color(0xFAF9F5);

    private static String vacio(String s) {
        return s == null || s.isEmpty() ? "—" : s;
    }

    private JPanel fichaTarjeta(String titulo, String[][] filas) {
        JPanel t = new JPanel(new BorderLayout(0, 8));
        t.setBackground(FICHA_CREMA);
        t.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new java.awt.Color(0xE5E2D8)),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        JLabel lt = new JLabel(titulo);
        lt.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        lt.setForeground(FICHA_VERDE);
        t.add(lt, BorderLayout.NORTH);
        JPanel g = new JPanel(new GridLayout(0, 2, 10, 6));
        g.setOpaque(false);
        for (String[] f : filas) {
            JLabel k = new JLabel(f[0]);
            k.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 12));
            k.setForeground(new java.awt.Color(0x6B7280));
            JLabel v = new JLabel("<html>" + f[1].replace("&", "&amp;").replace("<", "&lt;") + "</html>");
            v.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
            v.setForeground(new java.awt.Color(0x374151));
            g.add(k);
            g.add(v);
        }
        t.add(g, BorderLayout.CENTER);
        return t;
    }

    private void mostrarFichaBento(com.cdtm.erp.model.Personal p, List<CertificacionPersonal> certs) {
        JDialog d = new JDialog(this, "Ficha de Personal", true);
        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setBackground(java.awt.Color.WHITE);

        JPanel head = new JPanel(new BorderLayout());
        head.setBackground(FICHA_VERDE);
        head.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        JLabel nom = new JLabel(p.getNombre());
        nom.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 20));
        nom.setForeground(java.awt.Color.WHITE);
        JLabel sub = new JLabel(p.getId() + "  ·  " + p.getRolEtiqueta());
        sub.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13));
        sub.setForeground(new java.awt.Color(0xD1E7DA));
        JPanel txt = new JPanel(new GridLayout(0, 1));
        txt.setOpaque(false);
        txt.add(nom);
        txt.add(sub);
        head.add(txt, BorderLayout.CENTER);
        JLabel badge = new JLabel(p.isActivo() ? "• Activo" : "• Inactivo", JLabel.CENTER);
        badge.setOpaque(true);
        badge.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 12));
        badge.setBackground(p.isActivo() ? new java.awt.Color(0xDCFCE7) : new java.awt.Color(0xFEE2E2));
        badge.setForeground(p.isActivo() ? new java.awt.Color(0x166534) : new java.awt.Color(0x991B1B));
        badge.setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
        JPanel bw = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bw.setOpaque(false);
        bw.add(badge);
        head.add(bw, BorderLayout.EAST);
        raiz.add(head, BorderLayout.NORTH);

        JPanel cols = new JPanel(new GridLayout(1, 2, 12, 0));
        cols.setOpaque(false);
        cols.add(fichaTarjeta("Datos Personales y Contacto", new String[][]{
            {"DNI", vacio(p.getDni())}, {"Especialidad", vacio(p.getEspecialidad())},
            {"Teléfono", vacio(p.getTelefono())}, {"Correo", vacio(p.getCorreo())}}));
        cols.add(fichaTarjeta("Contrato y Asignación", new String[][]{
            {"Tipo de contrato", p.getTipoContrato() + " (" + p.getJornada() + ")"},
            {"Vigencia", fmtFecha(p.getFechaInicio()) + " al " + fmtFecha(p.getFechaFin())},
            {"Sueldo fijo", Formato.dinero(p.getSueldoFijo())},
            {"Tarifa por hora", Formato.dinero(p.getPrecioHora())},
            {"Multisede", p.isPermiteMultisede() ? "Sí" : "No"},
            {"Sedes asignadas", resumenSedesDe(p)},
            {"Horas semana act.", String.format(Locale.US, "%.1f h", Finanzas.horasSemana(p))}}));

        String[][] cf = new String[certs.size()][];
        for (int i = 0; i < cf.length; i++) {
            CertificacionPersonal c = certs.get(i);
            cf[i] = new String[]{c.getNombre() + " [" + c.getEntidad() + "]",
                "Vence " + fmtFecha(c.getFechaVencimiento()) + " (" + c.getEstado() + ")"};
        }
        JPanel certP = cf.length == 0
                ? fichaTarjeta("Certificaciones", new String[0][])
                : fichaTarjeta("Certificaciones (" + cf.length + ")", cf);
        if (cf.length == 0) {
            JLabel vac = new JLabel("Sin certificaciones registradas");
            vac.setFont(new java.awt.Font("Segoe UI", java.awt.Font.ITALIC, 12));
            vac.setForeground(new java.awt.Color(0x9CA3AF));
            certP.add(vac, BorderLayout.CENTER);
        }
        JPanel centro = new JPanel(new BorderLayout(0, 12));
        centro.setOpaque(false);
        centro.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        centro.add(cols, BorderLayout.NORTH);
        centro.add(certP, BorderLayout.CENTER);
        raiz.add(centro, BorderLayout.CENTER);

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        sur.setOpaque(false);
        sur.setBorder(BorderFactory.createEmptyBorder(0, 12, 6, 12));
        JButton btnImp = crearBotonRelleno("Imprimir", Estilo.VERDE);
        JButton btnCerrar = crearBotonContorno("Cerrar", Estilo.TEXTO);
        btnImp.addActionListener(e -> {
            try {
                com.cdtm.erp.ui.ModernReportDialog.print(raiz);
            } catch (Exception ex) {
                aviso("No se pudo imprimir: " + ex.getMessage());
            }
        });
        btnCerrar.addActionListener(e -> d.dispose());
        sur.add(btnImp);
        sur.add(btnCerrar);
        raiz.add(sur, BorderLayout.SOUTH);

        d.setContentPane(raiz);
        d.setSize(760, 560);
        d.setLocationRelativeTo(this);
        d.setVisible(true);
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

        if (com.cdtm.erp.ui.ModernDialog.option(this, p, "Asignar sede y horario",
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
            String bloqueo = HorarioService.validarAsignacion(hor, DatosCompartidos.nombreDeporte(hor.getDeporteId()),
                    pers, DatosCompartidos.HORARIOS, DatosCompartidos.CERTIFICACIONES);
            if (bloqueo != null) {
                aviso(bloqueo);
                return;
            }
            // Valida política multisede si ya dicta en otra sede
            Set<String> sedesActuales = sedesIdsDe(pid);
            if (!pers.isPermiteMultisede() && !sedesActuales.isEmpty() && !sedesActuales.contains(hor.getSedeId())) {
                int r = com.cdtm.erp.ui.ModernDialog.option(this,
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
        if (com.cdtm.erp.ui.ModernDialog.option(this, "\u00bfQuitar a " + p.getNombre() + " del horario "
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
        if (com.cdtm.erp.ui.ModernDialog.option(this, p, tit, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE)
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
        if (com.cdtm.erp.ui.ModernDialog.option(this, "\u00bfEliminar la certificaci\u00f3n \"" + c.getNombre() + "\"?",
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
        Object[][] filas = new Object[DatosCompartidos.PERSONAL.size()][];
        int i = 0;
        for (com.cdtm.erp.model.Personal p : DatosCompartidos.PERSONAL) {
            filas[i++] = new Object[]{p.getId(), p.getNombre(), p.getRolEtiqueta(), p.getTipoContrato(),
                p.isActivo() ? "• Activo" : "• Inactivo"};
        }
        com.cdtm.erp.ui.ModernReportDialog.show(this, "Reporte de Personal",
                "Fecha de emisión: " + Formato.fecha(LocalDate.now()), "CDTM",
                new String[][]{{"Total personal", String.valueOf(tot)}, {"Activos", String.valueOf(act)},
                    {"Inactivos", String.valueOf(tot - act)}, {"Entrenadores", String.valueOf(ent)},
                    {"Administradores", String.valueOf(adm)}, {"Recepción", String.valueOf(rec)},
                    {"Certif. por vencer", String.valueOf(certVenc)}},
                new String[]{"CÓDIGO", "NOMBRE", "ROL", "CONTRATO", "ESTADO"}, filas);
    }

    private void mostrarBoletaPago(PagoFila f) {
        PlanillaService.Liquidacion l = f.liq;
        boolean porHoras = PlanillaService.esPorHoras(f.personal.getJornada());
        AccionesPdf.boleta(this, f.personal, f.mes, l.horas, porHoras ? f.personal.getPrecioHora() : l.valorHora,
                porHoras ? 0.0 : l.base, porHoras ? l.base : 0.0, l.extras, l.descuentos, f.total);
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

        if (com.cdtm.erp.ui.ModernDialog.option(this, panel, "Registrar pago de planilla en Caja Chica",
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
            com.cdtm.erp.ui.ModernDialog.message(this, "Pago registrado en Caja Chica correctamente.",
                    "Planilla", JOptionPane.INFORMATION_MESSAGE);
        }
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
            List<com.cdtm.erp.model.Asistencia> delMes = new ArrayList<>();
            for (com.cdtm.erp.model.Asistencia a : DatosCompartidos.ASISTENCIAS) {
                if (com.cdtm.erp.model.Asistencia.TIPO_PERSONAL.equals(a.getTipo())
                        && p.getId().equals(a.getRef()) && Finanzas.enMes(a.getFecha(), mes)) {
                    delMes.add(a);
                }
            }
            PlanillaService.Liquidacion l = PlanillaService.liquidar(p, delMes,
                    DatosCompartidos::buscarHorario, horasSemanalesDe(p.getId()));
            double total = l.getNeto();
            totalGeneral += total;

            pagosVisibles.add(new PagoFila(p, mes, l, total));
            filas.add(new Object[]{
                p.getId(),
                p.getNombre(),
                p.getRolEtiqueta(),
                p.getJornada(),
                String.format(Locale.US, "%.2f h", l.horas),
                Formato.dinero(l.base),
                Formato.dinero(l.extras),
                Formato.dinero(l.descuentos),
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

    /** Encabezado de una tarjeta: título de sección con marca dorada y, a la derecha, filtros o acciones. */
    private static JPanel barraVerdeSeccion(String titulo, JComponent derecha) {
        return Tema.barraSeccion(titulo, derecha);
    }

    private static JLabel etiquetaBlanca(String t) {
        return Tema.etiqueta(t);
    }

    /** Envuelve una tarjeta con el margen inferior de 20 px bajo ella. */
    private static JPanel conMargen(JComponent tarjeta) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(0, 0, Tema.MARGEN_INFERIOR, 0));
        p.add(tarjeta, BorderLayout.CENTER);
        return p;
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
        b.setBackground(Tema.acento(fondo));
        b.setForeground(Color.WHITE);
        return b;
    }

    private static JButton crearBotonContorno(String texto, Color color) {
        JButton b = new JButton(texto);
        b.setOpaque(false);
        b.setBackground(Tema.FONDO_TARJETA);
        b.setForeground(Tema.acento(color));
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
        com.cdtm.erp.ui.ModernDialog.message(this, m, "Gesti\u00f3n de Personal", JOptionPane.WARNING_MESSAGE);
    }

    private static class PagoFila {
        final com.cdtm.erp.model.Personal personal;
        final YearMonth mes;
        final PlanillaService.Liquidacion liq;
        final double total;

        PagoFila(com.cdtm.erp.model.Personal p, YearMonth m, PlanillaService.Liquidacion l, double t) {
            this.personal = p;
            this.mes = m;
            this.liq = l;
            this.total = t;
        }
    }
}