package com.cdtm.erp.view;

import com.cdtm.erp.model.Alumno;
import com.cdtm.erp.model.Horario;
import com.cdtm.erp.model.MovimientoCaja;
import com.cdtm.erp.model.Sede;
import com.cdtm.erp.service.CarnetQrService;
import com.cdtm.erp.service.DatosCompartidos;
import com.cdtm.erp.service.HorarioService;
import com.cdtm.erp.service.NotificacionPadresService;
import com.cdtm.erp.service.Permisos;
import com.cdtm.erp.service.Sincronizador;
import com.cdtm.erp.util.Campo;
import com.cdtm.erp.util.CampoFecha;
import com.cdtm.erp.util.Combos;
import com.cdtm.erp.util.Estilo;
import com.cdtm.erp.util.ExportadorXlsx;
import com.cdtm.erp.util.Formato;
import com.cdtm.erp.util.Marco;
import com.cdtm.erp.util.Opcion;
import com.cdtm.erp.util.Tema;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.Area;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import com.cdtm.erp.config.ConexionDB;
import com.cdtm.erp.service.EscanerService;
import com.cdtm.erp.service.PreRegistroService;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.border.AbstractBorder;
import javax.swing.table.AbstractTableModel;

/**
 * Gestión de Asistencia (Alumnos y Profesores): selector de fecha, marcación rápida por Código/PIN,
 * control de entrada/salida con horas trabajadas automáticas, 4 estados con atajos de teclado
 * y registro de pago de campo sincronizado con Caja Chica.
 */
public class Asistencia extends JFrame {

    private static final DateTimeFormatter FMT_HORA = DateTimeFormatter.ofPattern("HH:mm");

    // Cabecera común
    private final JLabel lblLogo = new JLabel();
    private final JLabel lblUsuario = new JLabel();
    private final JButton btnMenu = crearBotonContorno("\u2190 Men\u00fa", Tema.VERDE);
    private final JButton btnSalir = crearBotonContorno("Salir", Tema.VERDE);

    // Tarjeta única: lector USB (teclado + Enter), código / DNI / PIN escrito o cámara QR; marca Presente al instante
    private final CampoEscaner txtEscaner = new CampoEscaner();
    private final JButton btnCamara = crearBotonRelleno("C\u00e1mara QR", Tema.VERDE);
    private final JButton btnMarcar = crearBotonContorno("Marcar", Tema.VERDE);
    private final JCheckBox chkNotificar = new JCheckBox("Notificar asistencia/falta al apoderado");
    private final Tema.PildoraLabel lblConfirmacion = new Tema.PildoraLabel(" ", Tema.MENTA, Tema.VERDE);
    private final CardLayout cartasEscaner = new CardLayout();
    private final JPanel filaTituloEscaner = new JPanel(cartasEscaner);
    private final Timer tmrConfirmacion = new Timer(3500, e -> cartasEscaner.show(filaTituloEscaner, "titulo"));

    // Filtros superiores
    private final JComboBox<Opcion> cmbSede = new JComboBox<>();
    private final CampoFecha txtFecha = new CampoFecha();
    private final JButton btnDiaAnt = crearBotonContorno("<", Tema.VERDE);
    private final JButton btnHoy = crearBotonContorno("Hoy", Tema.VERDE);
    private final JButton btnDiaSig = crearBotonContorno(">", Tema.VERDE);
    private final JComboBox<Opcion> cmbHorario = new JComboBox<>();

    // Pago de campo (solo visible en la pestaña de alumnos)
    private final Tema.Tarjeta pnlPagoCampo = new Tema.Tarjeta(new FlowLayout(FlowLayout.LEFT, 10, 0));
    private final Campo txtPagoCampo = new Campo("5.0").decimal();
    private final JButton btnAplicarCampo = crearBotonContorno("Aplicar tarifa", Tema.VERDE);
    private final JLabel lblResumenCampo = new JLabel("Recaudado campo hoy: S/ 0.00");

    // Pestañas (píldora deslizante) y tablas
    private final Tema.Pestanas tabs = new Tema.Pestanas();
    /** Sin este permiso no se cargan profesores (ni en la marcación rápida) ni se cambia la tarifa. */
    private final boolean administra =
            Permisos.puedeAdministrarAsistencia(DatosCompartidos.getRolSesion());
    private final ModeloAsistencia modAlumnos = new ModeloAsistencia(true);
    private final JTable tblAlumnos = crearTablaAsistencia(modAlumnos);
    private final ModeloAsistencia modProfesores = new ModeloAsistencia(false);
    private final JTable tblProfesores = crearTablaAsistencia(modProfesores);

    // Botones de estado y pie
    private final JButton btnPresente = crearBotonRelleno("Presente (F2)", Tema.VERDE);
    private final JButton btnTardanza = crearBotonRelleno("Tardanza (F3)", Tema.DORADO);
    private final JButton btnFalta = crearBotonRelleno("Falta (F4)", Tema.TEXTO_CORAL);
    private final JButton btnPermiso = crearBotonRelleno("Permiso (F5)", Tema.TEXTO_AZUL);
    private final JButton btnSalida = crearBotonContorno("Salida (F6)", Tema.VERDE);
    private final JButton btnGuardar = crearBotonRelleno("Guardar Asistencia", Tema.VERDE_OSC);
    private final JButton btnExcel = crearBotonContorno("Exportar a Excel", Tema.DORADO_OSC);
    private final JLabel lblNota = new JLabel("Listo para registrar asistencias.");
    private final Tema.PildoraLabel lblContadores = new Tema.PildoraLabel(
            "Presentes: 0  \u00b7  Tardanzas: 0  \u00b7  Faltas: 0  \u00b7  Permisos: 0", Tema.MENTA, Tema.VERDE);

    private boolean cargando = false;
    private boolean cambiosPendientes = false;
    private LocalDate fechaCargada;

    /** Fondo de las filas que llegaron desde el celular. */
    private static final Color VERDE_ESCANER = new Color(0xC8EBD0);
    private final JButton btnCelular = crearBotonContorno("Esc\u00e1ner celular (QR)", Tema.VERDE);
    private final JLabel lblEscuchando = new JLabel("Escuchando lecturas del celular...", javax.swing.SwingConstants.CENTER);
    private final Timer tmrCelular = new Timer(2500, e -> consultarLecturasCelular());
    private String tokenCelular = "";
    private String claveSesionCelular = "";
    private java.time.OffsetDateTime expiraCelular;
    private boolean consultandoCelular;
    private boolean recargaPendiente;

    private static final String SOLO_LECTURA = "Solo lectura: fuera del d\u00eda y horario de entrenamiento";
    private final JComboBox<String> cmbModo = new JComboBox<>(new String[] {
        "En curso ahora (seg\u00fan hora actual)", "Ver todos (solo consulta)"});
    private final Tema.PildoraLabel lblSoloLectura = new Tema.PildoraLabel(SOLO_LECTURA, Tema.CORAL, Tema.TEXTO_CORAL);
    /** Turnos abiertos la ultima vez que se pinto: si cambian con la hora, se recargan los filtros. */
    private String turnosAbiertos = "";
    private final java.util.Set<String> horariosConPendientes = new java.util.HashSet<>();
    private final Timer tmrVentana = new Timer(30000, e -> revisarVentana());

    public Asistencia() {
        super("ERP \u00b7 Consorcio Deportivo Madrid Trujillo \u2014 Gesti\u00f3n de Asistencia");
        txtFecha.setFecha(LocalDate.now());
        construirInterfaz();
        Marco.instalar(this, btnMenu, btnSalir, lblLogo, lblUsuario, this::refrescar);
        // Marco.instalar aplica el estilo antiguo a todo el árbol: aquí se impone la paleta cálida.
        Tema.pulir(getContentPane());
        txtEscaner.setBorder(new BordeEscaner());
        configurarTablas();
        registrarAtajosTeclado();
        configurarFocoEscaner();
        setSize(1280, 820);
        setMinimumSize(new Dimension(1120, 700));
        setLocationRelativeTo(null);
        tmrVentana.start();
    }

    // =========================================================================
    // VENTANA HORARIA: SOLO SE MARCA HOY Y DENTRO DEL TURNO
    // =========================================================================

    private boolean enCurso() {
        return cmbModo.getSelectedIndex() == 0;
    }

    private static boolean abiertoAhora(Horario h) {
        return HorarioService.validarVentanaAsistencia(h, java.time.LocalDateTime.now()) == null;
    }

    private boolean puedeEditar(Horario h) {
        return !HorarioService.horarioEstricto() || LocalDate.now().equals(fechaActual()) && abiertoAhora(h);
    }

    private boolean mostrable(Horario h) {
        return !enCurso() || abiertoAhora(h) || horariosConPendientes.contains(h.getId());
    }

    private static String idsAbiertos() {
        StringBuilder b = new StringBuilder();
        for (Horario h : DatosCompartidos.HORARIOS) {
            if (abiertoAhora(h)) {
                b.append(h.getId()).append(',');
            }
        }
        return b.toString();
    }

    private void revisarVentana() {
        if (!isShowing() || tblAlumnos.isEditing() || tblProfesores.isEditing()) {
            return;
        }
        if (!cambiosPendientes && !idsAbiertos().equals(turnosAbiertos)) {
            refrescar();
        }
    }

    /** Banner y botones segun haya o no algun turno editable en pantalla. */
    private void actualizarBloqueo(List<Horario> enPantalla) {
        boolean bloqueado = HorarioService.horarioEstricto() && enPantalla.stream().noneMatch(this::puedeEditar);
        lblSoloLectura.setVisible(bloqueado);
        for (JButton b : new JButton[] {btnCelular, btnPresente, btnTardanza, btnFalta, btnPermiso, btnSalida}) {
            b.setEnabled(!bloqueado);
        }
    }

    private boolean seleccionEditable(JTable tabla, ModeloAsistencia mod) {
        for (int vista : tabla.getSelectedRows()) {
            if (!puedeEditar(mod.getFila(tabla.convertRowIndexToModel(vista)).horario)) {
                aviso(SOLO_LECTURA + ".");
                return false;
            }
        }
        return true;
    }

    // =========================================================================
    // CONSTRUCCIÓN DE LA INTERFAZ
    // =========================================================================

    private void construirInterfaz() {
        JPanel fondo = Tema.lienzo();
        fondo.add(crearCabecera(), BorderLayout.NORTH);

        JPanel cuerpo = new JPanel(new BorderLayout(0, 12));
        cuerpo.setOpaque(false);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(12, 22, 0, 22));

        // Franja superior: título a la izquierda + Marcación Rápida a la derecha
        cuerpo.add(crearBarraSuperior(), BorderLayout.NORTH);

        // Hoja transparente: cada bloque (filtros, tabla, acciones) es su propia tarjeta Bento
        JPanel hoja = new JPanel(new BorderLayout(0, 12));
        hoja.setOpaque(false);

        // Tarjeta de filtros (Sede, Fecha, Horario) + franja de Pago de campo
        JPanel norteHoja = new JPanel(new BorderLayout(0, 10));
        norteHoja.setOpaque(false);
        norteHoja.add(crearBarraFiltros(), BorderLayout.NORTH);
        norteHoja.add(crearBarraPagoCampo(), BorderLayout.SOUTH);
        hoja.add(norteHoja, BorderLayout.NORTH);

        // Pestañas Asistencia de Alumnos / Asistencia de Personal (píldora deslizante)
        tblAlumnos.setName("tblAlumnos");
        tblProfesores.setName("tblProfesores");
        tabs.addTab("Asistencia de Alumnos", crearTarjetaTabla("Registro de asistencia de alumnos",
                Estilo.scroll(tblAlumnos, 160)));
        if (administra) {
            tabs.addTab("Asistencia de Personal", crearTarjetaTabla("Registro de asistencia del personal",
                    Estilo.scroll(tblProfesores, 160)));
        }
        tabs.addChangeListener(e -> {
            if (!cargando) {
                actualizarVisibilidadPagoCampo();
                actualizarContadores();
            }
        });
        hoja.add(tabs, BorderLayout.CENTER);

        // Tarjeta inferior de acciones + estado + atajos
        hoja.add(crearPanelInferior(), BorderLayout.SOUTH);

        // Se desplaza solo si la altura no alcanza (portátil 1366x768) y deja 20 px transparentes al pie
        cuerpo.add(Tema.envolverEnScroll(hoja), BorderLayout.CENTER);
        fondo.add(cuerpo, BorderLayout.CENTER);
        setContentPane(fondo);
    }

    private JPanel crearTarjetaTabla(String titulo, JComponent tabla) {
        JPanel card = new Tema.Tarjeta(new BorderLayout(0, 6));
        card.add(Tema.barraSeccion(titulo, null), BorderLayout.NORTH);
        card.add(tabla, BorderLayout.CENTER);
        return card;
    }

    private JPanel crearCabecera() {
        lblLogo.setIcon(Estilo.logo(40));
        return Tema.cabecera(lblLogo, lblUsuario, btnMenu, btnSalir);
    }

    private JPanel crearBarraSuperior() {
        JPanel barra = new JPanel(new BorderLayout(16, 0));
        barra.setOpaque(false);
        barra.add(Tema.titulo("Gesti\u00f3n de Asistencia", "asistencia"), BorderLayout.CENTER);

        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        derecha.setOpaque(false);
        derecha.add(crearTarjetaEscaner());
        barra.add(derecha, BorderLayout.EAST);
        return barra;
    }

    /** Tarjeta única de marcación: campo con foco automático, botón de cámara, "Marcar" y aviso al apoderado. */
    private JPanel crearTarjetaEscaner() {
        JPanel pnl = new Tema.Tarjeta(new BorderLayout(8, 6));
        pnl.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));

        // La cápsula de confirmación reemplaza unos segundos al título, sin mover nada de lugar.
        filaTituloEscaner.setOpaque(false);
        filaTituloEscaner.add(Tema.tituloSeccion("Marcaci\u00f3n de Asistencia"), "titulo");
        filaTituloEscaner.add(lblConfirmacion, "confirmacion");
        cartasEscaner.show(filaTituloEscaner, "titulo");
        tmrConfirmacion.setRepeats(false);
        pnl.add(filaTituloEscaner, BorderLayout.NORTH);

        txtEscaner.setPreferredSize(new Dimension(260, 38));
        txtEscaner.setToolTipText("Pasa el carnet por el lector, o escribe c\u00f3digo, DNI o PIN y presiona Enter");
        txtEscaner.addActionListener(e -> procesarEntrada());
        btnMarcar.addActionListener(e -> procesarEntrada());
        btnMarcar.setPreferredSize(new Dimension(80, 38));
        btnCamara.setIcon(Tema.icono("camara", 18, Color.WHITE));
        btnCamara.setIconTextGap(8);
        btnCamara.setPreferredSize(new Dimension(130, 38));
        btnCamara.addActionListener(e -> abrirCamara());
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botones.setOpaque(false);
        botones.add(btnCamara);
        botones.add(btnMarcar);
        btnCelular.setPreferredSize(new Dimension(180, 38));
        btnCelular.setToolTipText("Registrar asistencia escaneando los carnets con un celular");
        btnCelular.addActionListener(e -> abrirEscanerCelular());
        botones.add(btnCelular);
        JPanel fila = new JPanel(new BorderLayout(8, 0));
        fila.setOpaque(false);
        fila.add(txtEscaner, BorderLayout.CENTER);
        fila.add(botones, BorderLayout.EAST);
        pnl.add(fila, BorderLayout.CENTER);

        chkNotificar.setOpaque(false);
        chkNotificar.setFocusable(false);
        chkNotificar.setForeground(Tema.TEXTO_SUAVE);
        chkNotificar.setFont(Estilo.normal(12f));
        chkNotificar.setToolTipText("Env\u00eda un correo al apoderado cuando se registra la asistencia por QR o se marca Falta");
        chkNotificar.addActionListener(e -> enfocarEscaner());
        pnl.add(chkNotificar, BorderLayout.SOUTH);
        return pnl;
    }

    private JPanel crearBarraFiltros() {
        JPanel bar = new Tema.Tarjeta(new BorderLayout(14, 8));
        bar.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        cmbSede.setPreferredSize(new Dimension(170, 34));
        txtFecha.setPreferredSize(new Dimension(115, 34));
        cmbHorario.setPreferredSize(new Dimension(200, 34));
        for (JButton b : new JButton[] {btnDiaAnt, btnHoy, btnDiaSig}) {
            b.setPreferredSize(new Dimension(b == btnHoy ? 60 : 40, 34));
        }

        btnDiaAnt.setToolTipText("D\u00eda anterior");
        btnDiaSig.setToolTipText("D\u00eda siguiente");
        btnHoy.setToolTipText("Ir a hoy");

        cmbSede.addActionListener(e -> {
            if (!cargando) {
                if (confirmarCambioConPendientes()) {
                    cargarHorariosPorSede(null);
                    consultarAsistencia();
                }
            }
        });
        cmbHorario.addActionListener(e -> {
            if (!cargando) {
                if (confirmarCambioConPendientes()) {
                    consultarAsistencia();
                }
            }
        });
        btnDiaAnt.addActionListener(e -> moverFecha(-1));
        btnDiaSig.addActionListener(e -> moverFecha(1));
        btnHoy.addActionListener(e -> establecerFecha(LocalDate.now()));
        txtFecha.addActionListener(e -> {
            if (confirmarCambioConPendientes()) {
                consultarAsistencia();
            }
        });

        JButton btnCargarFecha = crearBotonRelleno("Consultar", Tema.VERDE);
        btnCargarFecha.addActionListener(e -> {
            if (confirmarCambioConPendientes()) {
                consultarAsistencia();
            }
        });

        JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        izq.setOpaque(false);
        izq.add(etiquetaFiltro("Sede:"));
        izq.add(cmbSede);
        izq.add(etiquetaFiltro("Fecha:"));
        izq.add(btnDiaAnt);
        izq.add(txtFecha);
        izq.add(btnDiaSig);
        izq.add(btnHoy);
        bar.add(izq, BorderLayout.WEST);

        JPanel horario = new JPanel(new BorderLayout(8, 0));
        horario.setOpaque(false);
        horario.add(etiquetaFiltro("Horario / Grupo:"), BorderLayout.WEST);
        horario.add(cmbHorario, BorderLayout.CENTER);
        bar.add(horario, BorderLayout.CENTER);
        bar.add(btnCargarFecha, BorderLayout.EAST);

        cmbModo.setPreferredSize(new Dimension(270, 34));
        cmbModo.addActionListener(e -> cambiarModo());
        JPanel modo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        modo.setOpaque(false);
        modo.add(etiquetaFiltro("Mostrar:"));
        modo.add(cmbModo);
        modo.add(lblSoloLectura);
        bar.add(modo, BorderLayout.SOUTH);
        return bar;
    }

    private JPanel crearBarraPagoCampo() {
        pnlPagoCampo.setBackground(Tema.MENTA);
        pnlPagoCampo.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));

        JLabel lTarifa = new JLabel("Pago de campo por alumno (S/):");
        lTarifa.setName("lblNegTarifa");
        lTarifa.setForeground(Tema.VERDE_OSC);
        txtPagoCampo.setPreferredSize(new Dimension(78, 32));
        btnAplicarCampo.addActionListener(e -> aplicarPagoCampo());

        lblResumenCampo.setName("lblNegCampo");
        lblResumenCampo.setForeground(Tema.VERDE_OSC);

        if (administra) {
            pnlPagoCampo.add(lTarifa);
            pnlPagoCampo.add(txtPagoCampo);
            pnlPagoCampo.add(btnAplicarCampo);
            JLabel sep = new JLabel("|");
            sep.setForeground(Tema.TEXTO_SUAVE);
            pnlPagoCampo.add(sep);
        }
        pnlPagoCampo.add(lblResumenCampo);
        return pnlPagoCampo;
    }

    private JPanel crearPanelInferior() {
        JPanel sur = new Tema.Tarjeta(new BorderLayout(0, 10));
        sur.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        // Fila 1: botones principales de marcación + Guardar
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        botones.setOpaque(false);

        btnTardanza.setForeground(Tema.TEXTO);
        btnPresente.setToolTipText("Marcar Entrada / Presente (F2)");
        btnTardanza.setToolTipText("Registrar Tardanza (F3)");
        btnFalta.setToolTipText("Registrar Falta (F4)");
        btnPermiso.setToolTipText("Registrar Permiso / Licencia (F5)");
        btnSalida.setToolTipText("Marcar hora de salida (F6)");
        btnPresente.addActionListener(e -> marcarEstadoSeleccionado(com.cdtm.erp.model.Asistencia.ESTADO_PRESENTE));
        btnTardanza.addActionListener(e -> marcarEstadoSeleccionado(com.cdtm.erp.model.Asistencia.ESTADO_TARDANZA));
        btnFalta.addActionListener(e -> marcarEstadoSeleccionado(com.cdtm.erp.model.Asistencia.ESTADO_FALTA));
        btnPermiso.addActionListener(e -> marcarEstadoSeleccionado(com.cdtm.erp.model.Asistencia.ESTADO_PERMISO));
        btnSalida.addActionListener(e -> marcarSalidaSeleccionado());
        btnGuardar.addActionListener(e -> guardarAsistencia());
        btnExcel.addActionListener(e -> {
            JTable t = esTabAlumnos() ? tblAlumnos : tblProfesores;
            String nombre = (esTabAlumnos() ? "asistencia_alumnos_" : "asistencia_profesores_") + fechaActual();
            ExportadorXlsx.guardar(t, this, nombre);
        });

        botones.add(btnPresente);
        botones.add(btnTardanza);
        botones.add(btnFalta);
        botones.add(btnPermiso);
        botones.add(btnSalida);
        botones.add(btnGuardar);
        botones.add(btnExcel);
        sur.add(botones, BorderLayout.NORTH);

        // Fila 2: contadores (cápsula) + mensaje de estado + leyenda de atajos
        JPanel estadoBar = new JPanel(new BorderLayout(0, 6));
        estadoBar.setOpaque(false);

        lblNota.setForeground(Tema.VERDE_OSC);

        JLabel lblAtajos = new JLabel("Atajos habilitados: F2 Presente \u00b7 F3 Tardanza \u00b7 F4 Falta \u00b7 F5 Permiso \u00b7 F6 Salida \u00b7 Ctrl+S Guardar");
        lblAtajos.setName("lblEtTema");
        lblAtajos.setForeground(Tema.TEXTO_SUAVE);

        JPanel filaSup = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filaSup.setOpaque(false);
        filaSup.add(lblContadores);
        filaSup.add(lblNota);

        estadoBar.add(filaSup, BorderLayout.NORTH);
        estadoBar.add(lblAtajos, BorderLayout.SOUTH);
        sur.add(estadoBar, BorderLayout.SOUTH);

        return sur;
    }

    private void configurarTablas() {
        Tema.tabla(tblAlumnos, 40);
        Tema.tabla(tblProfesores, 40);
        tblAlumnos.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        tblProfesores.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);

        // Tabla Alumnos: Código, Nombre, Horario/Grupo, Entrada, Salida, Pagó campo, Estado, Observaciones
        Estilo.anchos(tblAlumnos, 78, 190, 170, 105, 105, 100, 120, 200);
        tblAlumnos.getColumnModel().getColumn(6).setCellRenderer(new Tema.InsigniaCelda());

        // Tabla Profesores: Código, Nombre, Rol/Área, Horario, Entrada, Salida, Horas Trabajadas, Estado, Observaciones
        Estilo.anchos(tblProfesores, 115, 155, 105, 150, 110, 110, 125, 115, 165);
        tblProfesores.getColumnModel().getColumn(7).setCellRenderer(new Tema.InsigniaCelda());

        actualizarVisibilidadPagoCampo();
    }

    private void registrarAtajosTeclado() {
        javax.swing.InputMap im = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        javax.swing.ActionMap am = getRootPane().getActionMap();

        vincularTecla(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0), "f2_presente",
                () -> marcarEstadoSeleccionado(com.cdtm.erp.model.Asistencia.ESTADO_PRESENTE));
        vincularTecla(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_F3, 0), "f3_tardanza",
                () -> marcarEstadoSeleccionado(com.cdtm.erp.model.Asistencia.ESTADO_TARDANZA));
        vincularTecla(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_F4, 0), "f4_falta",
                () -> marcarEstadoSeleccionado(com.cdtm.erp.model.Asistencia.ESTADO_FALTA));
        vincularTecla(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "f5_permiso",
                () -> marcarEstadoSeleccionado(com.cdtm.erp.model.Asistencia.ESTADO_PERMISO));
        vincularTecla(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_F6, 0), "f6_salida",
                this::marcarSalidaSeleccionado);
        vincularTecla(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_S, InputEvent.CTRL_DOWN_MASK), "ctrl_s_guardar",
                this::guardarAsistencia);
    }

    private static void vincularTecla(javax.swing.InputMap im, javax.swing.ActionMap am,
            KeyStroke ks, String nombre, Runnable accion) {
        im.put(ks, nombre);
        am.put(nombre, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                accion.run();
            }
        });
    }

    // =========================================================================
    // CARGA DE FILTROS Y DATOS
    // =========================================================================

    private void refrescar() {
        if (cargando) {
            return;
        }
        cargando = true;
        try {
            if (!txtPagoCampo.isFocusOwner()) {
                txtPagoCampo.setText(String.format(Locale.US, "%.2f", DatosCompartidos.pagoCampo));
            }
            String sedeActual = Combos.clave(cmbSede);
            String horarioActual = Combos.clave(cmbHorario);

            turnosAbiertos = idsAbiertos();
            Combos.llenar(cmbSede, opcionesDeSedes(sedeActual), sedeActual);
            cargarHorariosPorSede(horarioActual);
            recargarTablasConservandoCambios();
        } finally {
            cargando = false;
        }
    }

    /** Trae los datos nuevos sin descartar las marcas que aún no se guardaron. */
    private void recargarTablasConservandoCambios() {
        detenerEdicion(tblAlumnos);
        detenerEdicion(tblProfesores);
        if (!cambiosPendientes) {
            cargarTablasFechaActual();
            return;
        }
        if (!fechaActual().equals(fechaCargada)) {
            return;
        }
        java.util.Map<String, FilaAsistencia> editadas = new java.util.HashMap<>();
        for (ModeloAsistencia mod : Arrays.asList(modAlumnos, modProfesores)) {
            for (int i = 0; i < mod.getRowCount(); i++) {
                FilaAsistencia f = mod.getFila(i);
                if (f.modificada) {
                    editadas.put(f.tipo + "|" + f.ref + "|" + f.horario.getId(), f);
                }
            }
        }
        // Un turno que se cerro con marcas sin guardar sigue en pantalla hasta guardarlas.
        for (FilaAsistencia f : editadas.values()) {
            horariosConPendientes.add(f.horario.getId());
        }
        cargarTablasFechaActual();
        horariosConPendientes.clear();
        for (ModeloAsistencia mod : Arrays.asList(modAlumnos, modProfesores)) {
            for (int i = 0; i < mod.getRowCount(); i++) {
                FilaAsistencia f = mod.getFila(i);
                FilaAsistencia previa = editadas.get(f.tipo + "|" + f.ref + "|" + f.horario.getId());
                if (previa != null) {
                    f.horaEntrada = previa.horaEntrada;
                    f.horaSalida = previa.horaSalida;
                    f.minutosTrabajados = previa.minutosTrabajados;
                    f.pagoCampo = previa.pagoCampo;
                    f.estado = previa.estado;
                    f.observaciones = previa.observaciones;
                    f.modificada = true;
                    mod.fireTableRowsUpdated(i, i);
                    cambiosPendientes = true;
                }
            }
        }
        actualizarContadores();
    }

    /**
     * Deja la pantalla en la sede y el horario indicados, con la fecha de hoy. Lo usa el menú principal en
     * "Clases de hoy"; si hay marcas sin guardar pregunta antes de cambiar, como al usar los filtros.
     */
    public void seleccionarHorario(String sedeId, String horarioId) {
        if (!confirmarCambioConPendientes()) {
            return;
        }
        cargando = true;
        try {
            for (Horario h : DatosCompartidos.HORARIOS) {
                if (h.getId().equals(horarioId) && !abiertoAhora(h)) {
                    cmbModo.setSelectedIndex(1);
                }
            }
            Combos.llenar(cmbSede, opcionesDeSedes(Combos.clave(cmbSede)), sedeId == null ? "" : sedeId);
            cargarHorariosPorSede(horarioId);
            if (!LocalDate.now().equals(fechaActual())) {
                txtFecha.setFecha(LocalDate.now());
            }
        } finally {
            cargando = false;
        }
        consultarAsistencia();
    }

    private List<Opcion> opcionesDeSedes(String sedeActual) {
        List<Opcion> ops = new ArrayList<>();
        for (Sede s : DatosCompartidos.SEDES) {
            boolean sirve = enCurso()
                    ? DatosCompartidos.HORARIOS.stream().anyMatch(h -> s.getId().equals(h.getSedeId()) && mostrable(h))
                    : s.isActiva() || s.getId().equals(sedeActual);
            if (sirve) {
                ops.add(new Opcion(s.getId(), s.getNombre()));
            }
        }
        return ops;
    }

    private void cargarHorariosPorSede(String preferido) {
        String sedeId = Combos.clave(cmbSede);
        List<Opcion> ops = new ArrayList<>();
        ops.add(new Opcion("", "Todos los horarios de la sede"));
        for (Horario h : DatosCompartidos.HORARIOS) {
            if ((sedeId.isEmpty() || sedeId.equals(h.getSedeId())) && mostrable(h)) {
                String texto = DatosCompartidos.nombreDeporte(h.getDeporteId()) + " CAT-" + h.getCategoria()
                        + " \u00b7 " + h.getDiasSemana() + " (" + h.getRango() + ")";
                ops.add(new Opcion(h.getId(), texto));
            }
        }
        Combos.llenar(cmbHorario, ops, preferido == null ? "" : preferido);
    }

    /** Muestra al instante lo que hay en memoria y pide en segundo plano lo guardado en otros equipos. */
    private void consultarAsistencia() {
        // "En curso ahora" es siempre hoy: pedir otra fecha pasa a modo consulta.
        if (enCurso() && !LocalDate.now().equals(fechaActual())) {
            cargando = true;
            cmbModo.setSelectedIndex(1);
            cargando = false;
            recargarFiltros();
        }
        cargarTablasFechaActual();
        Sincronizador.sincronizar(false);
    }

    private void cambiarModo() {
        if (cargando) {
            return;
        }
        if (!confirmarCambioConPendientes()) {
            cargando = true;
            cmbModo.setSelectedIndex(enCurso() ? 1 : 0);
            cargando = false;
            return;
        }
        if (enCurso()) {
            txtFecha.setFecha(LocalDate.now());
        }
        recargarFiltros();
        consultarAsistencia();
    }

    private void recargarFiltros() {
        cargando = true;
        try {
            String sede = Combos.clave(cmbSede);
            String horario = Combos.clave(cmbHorario);
            turnosAbiertos = idsAbiertos();
            Combos.llenar(cmbSede, opcionesDeSedes(sede), sede);
            cargarHorariosPorSede(horario);
        } finally {
            cargando = false;
        }
    }

    private void cargarTablasFechaActual() {
        detenerEdicion(tblAlumnos);
        detenerEdicion(tblProfesores);
        LocalDate fecha = fechaActual();
        fechaCargada = fecha;
        String sedeId = Combos.clave(cmbSede);
        String horarioFiltro = Combos.clave(cmbHorario);

        List<Horario> horariosObjetivo = new ArrayList<>();
        for (Horario h : DatosCompartidos.HORARIOS) {
            if (!sedeId.isEmpty() && !sedeId.equals(h.getSedeId())) {
                continue;
            }
            if (!horarioFiltro.isEmpty() && !horarioFiltro.equals(h.getId()) || !mostrable(h)) {
                continue;
            }
            horariosObjetivo.add(h);
        }

        // 1) Filas de Alumnos activos en los horarios filtrados
        List<FilaAsistencia> filasAlum = new ArrayList<>();
        for (Horario h : horariosObjetivo) {
            String descHor = DatosCompartidos.nombreDeporte(h.getDeporteId()) + " " + h.getCategoria()
                    + " (" + h.getRango() + ")";
            for (Alumno a : DatosCompartidos.ALUMNOS) {
                if (Alumno.ESTADO_ACTIVO.equals(a.getEstado()) && h.getId().equals(a.getHorarioId())) {
                    com.cdtm.erp.model.Asistencia reg = DatosCompartidos.buscarAsistencia(
                            fecha, com.cdtm.erp.model.Asistencia.TIPO_ALUMNO, a.getId(), h.getId());
                    FilaAsistencia fa = new FilaAsistencia(
                            com.cdtm.erp.model.Asistencia.TIPO_ALUMNO,
                            a.getId(),
                            nz(a.getDni()),
                            a.getNombreCompleto(),
                            "Alumno",
                            h,
                            descHor);
                    cargarDesdeModelo(fa, reg);
                    filasAlum.add(fa);
                }
            }
        }
        modAlumnos.setFilas(filasAlum);

        // 2) Filas de Profesores asignados a los horarios filtrados
        List<FilaAsistencia> filasProf = new ArrayList<>();
        for (Horario h : horariosObjetivo) {
            String descHor = DatosCompartidos.nombreDeporte(h.getDeporteId()) + " " + h.getCategoria()
                    + " (" + h.getRango() + ")";
            if (!administra || h.getProfesores() == null) {
                continue;
            }
            for (String pid : h.getProfesores()) {
                com.cdtm.erp.model.Personal p = DatosCompartidos.buscarPersonal(pid);
                if (p == null || !p.isActivo()) {
                    continue;
                }
                com.cdtm.erp.model.Asistencia reg = DatosCompartidos.buscarAsistencia(
                        fecha, com.cdtm.erp.model.Asistencia.TIPO_PERSONAL, p.getId(), h.getId());
                FilaAsistencia fp = new FilaAsistencia(
                        com.cdtm.erp.model.Asistencia.TIPO_PERSONAL,
                        p.getId(),
                        nz(p.getDni()),
                        p.getNombre(),
                        p.getRolEtiqueta() + (nz(p.getEspecialidad()).isEmpty() ? "" : " \u00b7 " + p.getEspecialidad()),
                        h,
                        descHor);
                cargarDesdeModelo(fp, reg);
                filasProf.add(fp);
            }
        }
        modProfesores.setFilas(filasProf);

        cambiosPendientes = false;
        actualizarBloqueo(horariosObjetivo);
        actualizarVisibilidadPagoCampo();
        actualizarContadores();
    }

    private static void cargarDesdeModelo(FilaAsistencia f, com.cdtm.erp.model.Asistencia reg) {
        if (reg == null) {
            return;
        }
        f.horaEntrada = reg.getHoraEntrada();
        f.horaSalida = reg.getHoraSalida();
        f.minutosTrabajados = reg.getMinutosTrabajados();
        f.pagoCampo = Boolean.TRUE.equals(reg.getPagoCampo());
        f.estado = reg.getEstado();
        f.observaciones = reg.getObservaciones();
        if (f.minutosTrabajados <= 0 && !f.horaEntrada.isEmpty() && !f.horaSalida.isEmpty()) {
            f.recalcularMinutos();
        }
    }

    // =========================================================================
    // ACCIONES DE MARCACIÓN, SALIDA, PIN Y GUARDADO
    // =========================================================================

    private void marcarEstadoSeleccionado(String estado) {
        JTable tabla = tablaActiva();
        ModeloAsistencia mod = modeloActivo();
        detenerEdicion(tabla);
        int[] sel = tabla.getSelectedRows();
        if (sel.length == 0) {
            aviso("Selecciona al menos una fila en la tabla para marcar \"" + estado + "\".");
            return;
        }
        if (!seleccionEditable(tabla, mod)) {
            return;
        }
        String ahora = LocalTime.now().format(FMT_HORA);
        for (int vista : sel) {
            int m = tabla.convertRowIndexToModel(vista);
            FilaAsistencia f = mod.getFila(m);
            f.estado = estado;
            if (com.cdtm.erp.model.Asistencia.ESTADO_PRESENTE.equals(estado)
                    || com.cdtm.erp.model.Asistencia.ESTADO_TARDANZA.equals(estado)) {
                if (f.horaEntrada.isEmpty()) {
                    f.horaEntrada = ahora;
                }
            } else {
                // Falta o Permiso: limpia pago de campo y horas trabajadas
                f.pagoCampo = false;
                f.horaEntrada = "";
                f.horaSalida = "";
                f.minutosTrabajados = 0;
            }
            f.modificada = true;
            mod.fireTableRowsUpdated(m, m);
        }
        cambiosPendientes = true;
        lblNota.setText("Marcado \"" + estado + "\" en " + sel.length + " registro(s). Pulsa Guardar Asistencia (Ctrl+S).");
        actualizarContadores();
        if (chkNotificar.isSelected() && esTabAlumnos()
                && com.cdtm.erp.model.Asistencia.ESTADO_FALTA.equals(estado)) {
            avisarFaltas(tabla, sel, mod);
        }
    }

    /** Con "Notificar" activo, pide confirmación y avisa a los apoderados de los alumnos marcados con Falta. */
    private void avisarFaltas(JTable tabla, int[] sel, ModeloAsistencia mod) {
        List<Alumno> alumnos = new ArrayList<>();
        String horario = "";
        for (int vista : sel) {
            FilaAsistencia f = mod.getFila(tabla.convertRowIndexToModel(vista));
            Alumno a = DatosCompartidos.buscarAlumno(f.ref);
            if (a != null) {
                alumnos.add(a);
                horario = f.horarioTexto;
            }
        }
        if (alumnos.isEmpty()) {
            return;
        }
        int r = com.cdtm.erp.ui.ModernDialog.option(this,
                "\u00bfEnviar aviso de falta por correo a los apoderados de " + alumnos.size() + " alumno(s)?",
                "Notificar falta", JOptionPane.YES_NO_OPTION);
        if (r == JOptionPane.YES_OPTION) {
            avisarApoderados(alumnos, false, fechaActual(), "", alumnos.size() == 1 ? horario : "");
        }
    }

    private void marcarSalidaSeleccionado() {
        JTable tabla = tablaActiva();
        ModeloAsistencia mod = modeloActivo();
        detenerEdicion(tabla);
        int[] sel = tabla.getSelectedRows();
        if (sel.length == 0) {
            aviso("Selecciona al menos una fila para marcar la hora de salida.");
            return;
        }
        if (!seleccionEditable(tabla, mod)) {
            return;
        }
        String ahora = LocalTime.now().format(FMT_HORA);
        for (int vista : sel) {
            int m = tabla.convertRowIndexToModel(vista);
            FilaAsistencia f = mod.getFila(m);
            if (f.horaEntrada.isEmpty()) {
                f.horaEntrada = f.horario.getHoraInicio();
            }
            f.horaSalida = ahora;
            if (f.estado.isEmpty()) {
                f.estado = com.cdtm.erp.model.Asistencia.ESTADO_PRESENTE;
            }
            f.recalcularMinutos();
            f.modificada = true;
            mod.fireTableRowsUpdated(m, m);
        }
        cambiosPendientes = true;
        lblNota.setText("Hora de salida registrada (" + ahora + "). Pulsa Guardar Asistencia (Ctrl+S).");
        actualizarContadores();
    }

    /** Entrada única: QR del lector, código, DNI o PIN. Alumno por ID/DNI = Presente; PIN/correlativo = entrada/salida. */
    private void procesarEntrada() {
        String texto = txtEscaner.getText().trim();
        if (texto.isEmpty()) {
            aviso("Escanea un QR o ingresa un c\u00f3digo, DNI o PIN.");
            enfocarEscaner();
            return;
        }
        txtEscaner.setText("");
        registrarLectura(texto);
        enfocarEscaner();
    }

    /** Despacha una lectura (texto o cámara) y deja el resultado en la cápsula de confirmación. */
    private EscanerCamaraDialog.Resultado registrarLectura(String lectura) {
        String id = CarnetQrService.idDesdeLectura(lectura);
        if (id.isEmpty()) {
            return new EscanerCamaraDialog.Resultado(false, "Lectura vac\u00eda");
        }
        boolean esAlumno = buscarFilaEscaneada(id) >= 0 || DatosCompartidos.buscarAlumno(id) != null
                || DatosCompartidos.buscarAlumnoPorDni(id) != null;
        if (!esAlumno && (buscarFilaPorPin(modAlumnos, id) >= 0 || buscarFilaPorPin(modProfesores, id) >= 0)) {
            return marcarPorPin(id);
        }
        return procesarCodigo(id);
    }

    /** Abre el visor de cámara; cada QR leído pasa por {@link #registrarLectura(String)}. */
    private void abrirCamara() {
        new EscanerCamaraDialog(this, this::registrarLectura).setVisible(true);
        enfocarEscaner();
    }

    // =========================================================================
    // ESCÁNER DEL CELULAR (web-preregistro/escaner.html -> Supabase -> esta tabla)
    // =========================================================================

    private void abrirEscanerCelular() {
        String sedeId = Combos.clave(cmbSede);
        if (sedeId.isEmpty()) {
            aviso("Elige una sede antes de conectar el celular.");
            return;
        }
        String tipo = esTabAlumnos() ? EscanerService.TIPO_ALUMNOS : EscanerService.TIPO_PERSONAL;
        java.time.OffsetDateTime ahora = java.time.OffsetDateTime.now();
        String clave = sedeId + "|" + tipo + "|" + ahora.toLocalDate();
        try {
            if (!ConexionDB.esPostgres()) {
                aviso("El esc\u00e1ner del celular necesita la base en la nube (db.motor=postgres en config.properties).");
                return;
            }
            // Reabrir el cuadro reutiliza la sesi\u00f3n: el celular ya conectado sigue sirviendo.
            if (!clave.equals(claveSesionCelular) || !ahora.isBefore(expiraCelular)) {
                try (java.sql.Connection c = ConexionDB.getConnection()) {
                    tokenCelular = EscanerService.crearSesion(c, sedeId, DatosCompartidos.getIdSesion(), tipo, ahora);
                }
                claveSesionCelular = clave;
                expiraCelular = ahora.plusHours(EscanerService.HORAS_VIGENCIA);
            }
        } catch (java.sql.SQLException ex) {
            aviso("No se pudo crear la sesi\u00f3n del esc\u00e1ner: " + ex.getMessage());
            return;
        }
        lblEscuchando.setText("Escuchando lecturas del celular...");
        tmrCelular.start();
        mostrarQrCelular(EscanerService.enlace(PreRegistroService.enlaceFormulario(), tokenCelular),
                DatosCompartidos.nombreSede(sedeId) + " \u00b7 " + (esTabAlumnos() ? "Alumnos" : "Personal"));
    }

    /** No es modal: la tabla se sigue viendo y actualizando detr\u00e1s. */
    private void mostrarQrCelular(String url, String detalle) {
        javax.swing.JDialog d = new javax.swing.JDialog(this, "Esc\u00e1ner celular (QR)", false);
        d.setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        JPanel p = new JPanel();
        p.setLayout(new javax.swing.BoxLayout(p, javax.swing.BoxLayout.Y_AXIS));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createEmptyBorder(14, 24, 16, 24));
        JLabel codigo = new JLabel("C\u00f3digo: " + EscanerService.codigoCorto(tokenCelular));
        codigo.setFont(Estilo.negrita(24f));
        codigo.setForeground(Tema.VERDE_OSC);
        lblEscuchando.setForeground(Tema.VERDE);
        for (JComponent c : new JComponent[] {new JLabel(detalle + " \u00b7 v\u00e1lido por 4 horas"),
            new JLabel(new javax.swing.ImageIcon(CarnetQrService.generarQr(url, 280))), codigo, lblEscuchando}) {
            c.setAlignmentX(CENTER_ALIGNMENT);
            p.add(c);
            p.add(javax.swing.Box.createVerticalStrut(8));
        }
        d.setContentPane(p);
        d.pack();
        d.setLocationRelativeTo(this);
        d.setVisible(true);
    }

    private void consultarLecturasCelular() {
        if (!java.time.OffsetDateTime.now().isBefore(expiraCelular)) {
            tmrCelular.stop();
            lblEscuchando.setText("La sesi\u00f3n venci\u00f3. Cierra y vuelve a abrir el esc\u00e1ner.");
            return;
        }
        if (consultandoCelular || !isDisplayable() || !DatosCompartidos.haySesion()) {
            return;
        }
        consultandoCelular = true;
        new SwingWorker<List<com.cdtm.erp.model.Asistencia>, Void>() {
            @Override
            protected List<com.cdtm.erp.model.Asistencia> doInBackground() throws Exception {
                return new com.cdtm.erp.dao.AsistenciaDAO().listarPorFecha(LocalDate.now());
            }

            @Override
            protected void done() {
                consultandoCelular = false;
                try {
                    List<com.cdtm.erp.model.Asistencia> llegadas =
                            DatosCompartidos.incorporarAsistenciasExternas(get());
                    if (!llegadas.isEmpty()) {
                        recargaPendiente = true;
                        Alumno a = DatosCompartidos.buscarAlumno(llegadas.get(llegadas.size() - 1).getRef());
                        String texto = llegadas.size() + " lectura(s) nueva(s) del celular"
                                + (a == null ? "" : ": " + a.getNombreCompleto());
                        lblNota.setText(texto);
                        lblEscuchando.setText("Escuchando lecturas del celular...");
                    }
                    // Si se est\u00e1 escribiendo en una celda, la tabla se refresca en la siguiente vuelta.
                    if (recargaPendiente && !tblAlumnos.isEditing() && !tblProfesores.isEditing()) {
                        recargaPendiente = false;
                        recargarTablasConservandoCambios();
                    }
                } catch (Exception ex) {
                    lblEscuchando.setText("Sin conexi\u00f3n con la base. Reintentando...");
                }
            }
        }.execute();
    }

    private static JTable crearTablaAsistencia(ModeloAsistencia modelo) {
        return new JTable(modelo) {
            @Override
            public java.awt.Component prepareRenderer(javax.swing.table.TableCellRenderer r, int fila, int col) {
                java.awt.Component c = super.prepareRenderer(r, fila, col);
                if (!isRowSelected(fila) && EscanerService
                        .esDelEscaner(modelo.getFila(convertRowIndexToModel(fila)).observaciones)) {
                    c.setBackground(VERDE_ESCANER);
                }
                return c;
            }
        };
    }

    private EscanerCamaraDialog.Resultado marcarPorPin(String codigo) {
        detenerEdicion(tblAlumnos);
        detenerEdicion(tblProfesores);

        // Busca primero en la pestaña activa y luego en la otra pestaña
        int tabBuscado = tabs.getSelectedIndex();
        int idx = buscarFilaPorPin(modeloActivo(), codigo);
        if (idx < 0) {
            ModeloAsistencia otro = esTabAlumnos() ? modProfesores : modAlumnos;
            idx = buscarFilaPorPin(otro, codigo);
            if (idx >= 0) {
                tabBuscado = esTabAlumnos() ? 1 : 0;
                tabs.setSelectedIndex(tabBuscado);
            }
        }
        if (idx < 0) {
            mostrarConfirmacion(Tono.ERROR, "C\u00f3digo no reconocido: " + codigo);
            return new EscanerCamaraDialog.Resultado(false, "C\u00f3digo no reconocido: " + codigo);
        }

        ModeloAsistencia mod = tabBuscado == 0 ? modAlumnos : modProfesores;
        JTable tabla = tabBuscado == 0 ? tblAlumnos : tblProfesores;
        FilaAsistencia f = mod.getFila(idx);
        if (!puedeEditar(f.horario)) {
            return responder(Tono.AVISO, SOLO_LECTURA);
        }
        String ahora = LocalTime.now().format(FMT_HORA);
        String accion;

        if (f.horaEntrada.isEmpty()) {
            f.horaEntrada = ahora;
            f.estado = com.cdtm.erp.model.Asistencia.ESTADO_PRESENTE;
            accion = "Entrada marcada a las " + ahora;
        } else {
            f.horaSalida = ahora;
            if (f.estado.isEmpty()) {
                f.estado = com.cdtm.erp.model.Asistencia.ESTADO_PRESENTE;
            }
            f.recalcularMinutos();
            accion = "Salida marcada a las " + ahora
                    + (f.minutosTrabajados > 0 ? " (" + f.getHorasTexto() + ")" : "");
        }
        f.modificada = true;
        mod.fireTableRowsUpdated(idx, idx);

        int vista = tabla.convertRowIndexToView(idx);
        if (vista >= 0) {
            tabla.setRowSelectionInterval(vista, vista);
            tabla.scrollRectToVisible(tabla.getCellRect(vista, 0, true));
        }
        persistirFilaEnMemoria(f, fechaActual());
        cambiosPendientes = false;
        DatosCompartidos.notificarCambio();

        lblNota.setText("Marcaci\u00f3n r\u00e1pida guardada: " + f.nombre + " \u2014 " + accion + ".");
        actualizarContadores();
        mostrarConfirmacion(Tono.OK, f.nombre + " \u2014 " + accion);
        return new EscanerCamaraDialog.Resultado(true, "Lectura exitosa: " + f.nombre);
    }

    // =========================================================================
    // ESCÁNER QR / CÓDIGO: PRESENTE INMEDIATO
    // =========================================================================

    private enum Tono { OK, AVISO, ERROR }

    /** El lector deja el foco en el campo: así cada lectura cae ahí sin tocar el mouse. */
    private void configurarFocoEscaner() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                enfocarEscaner();
            }

            @Override
            public void windowActivated(WindowEvent e) {
                java.awt.Component dueno = java.awt.KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
                boolean editando = tblAlumnos.isEditing() || tblProfesores.isEditing()
                        || dueno instanceof javax.swing.text.JTextComponent;
                if (!editando) {
                    enfocarEscaner();
                }
            }
        });
        SwingUtilities.invokeLater(this::enfocarEscaner);
    }

    private void enfocarEscaner() {
        txtEscaner.requestFocusInWindow();
    }

    /** Fila de la tabla de alumnos que corresponde al ID (código exacto o DNI); {@code -1} si no está en la lista. */
    private int buscarFilaEscaneada(String id) {
        for (int i = 0; i < modAlumnos.getRowCount(); i++) {
            if (modAlumnos.getFila(i).ref.equalsIgnoreCase(id)) {
                return i;
            }
        }
        for (int i = 0; i < modAlumnos.getRowCount(); i++) {
            if (!modAlumnos.getFila(i).dni.isEmpty() && modAlumnos.getFila(i).dni.equals(id)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Lee un {@code CDTM:<ID>} (o un código / DNI) y marca Presente al instante en la tabla y en la base. Todo ocurre en
     * memoria salvo el guardado, y la cápsula se pinta antes de él para que la respuesta sea inmediata.
     */
    private EscanerCamaraDialog.Resultado procesarCodigo(String id) {
        detenerEdicion(tblAlumnos);
        LocalDate hoy = LocalDate.now();
        if (!hoy.equals(fechaActual())) {
            return responder(Tono.AVISO, "Cambia la fecha a hoy para registrar por QR");
        }
        int idx = buscarFilaEscaneada(id);
        if (idx < 0) {
            Alumno a = DatosCompartidos.buscarAlumno(id);
            if (a == null) {
                a = DatosCompartidos.buscarAlumnoPorDni(id);
            }
            if (a == null) {
                return responder(Tono.ERROR, "C\u00f3digo no reconocido: " + id);
            } else if (!Alumno.ESTADO_ACTIVO.equals(a.getEstado())) {
                return responder(Tono.ERROR, a.getNombreCompleto() + " est\u00e1 inactivo");
            }
            return responder(Tono.AVISO, a.getNombreCompleto() + " no est\u00e1 en la sede/horario elegido");
        }

        if (!esTabAlumnos()) {
            tabs.setSelectedIndex(0);
        }
        FilaAsistencia f = modAlumnos.getFila(idx);
        if (!puedeEditar(f.horario)) {
            return responder(Tono.AVISO, SOLO_LECTURA);
        }
        final String refAlumno = f.ref;
        final String nombre = f.nombre;
        final String horarioTexto = f.horarioTexto;
        final boolean yaRegistrada = com.cdtm.erp.model.Asistencia.ESTADO_PRESENTE.equals(f.estado)
                || com.cdtm.erp.model.Asistencia.ESTADO_TARDANZA.equals(f.estado);
        seleccionarFilaAlumno(idx);
        if (yaRegistrada) {
            return responder(Tono.AVISO, "Ya registrada: " + nombre);
        }

        String ahora = LocalTime.now().format(FMT_HORA);
        f.estado = com.cdtm.erp.model.Asistencia.ESTADO_PRESENTE;
        f.horaEntrada = ahora;
        f.horaSalida = "";
        f.minutosTrabajados = 0;
        f.modificada = true;
        modAlumnos.fireTableRowsUpdated(idx, idx);
        actualizarContadores();
        mostrarConfirmacion(Tono.OK, "Asistencia registrada: " + nombre);
        paintImmediately(filaTituloEscaner);
        paintImmediately(tblAlumnos);

        boolean otrasPendientes = false;
        persistirFilaEnMemoria(f, hoy);
        f.modificada = false;
        for (ModeloAsistencia mod : Arrays.asList(modAlumnos, modProfesores)) {
            for (int i = 0; i < mod.getRowCount(); i++) {
                otrasPendientes |= mod.getFila(i).modificada;
            }
        }
        cambiosPendientes = otrasPendientes;
        DatosCompartidos.notificarCambio();

        int nueva = buscarFilaEscaneada(refAlumno);
        if (nueva >= 0) {
            seleccionarFilaAlumno(nueva);
        }
        lblNota.setText("Escaneo guardado: " + nombre + " \u2014 Presente a las " + ahora + ".");
        if (chkNotificar.isSelected()) {
            avisarApoderados(java.util.Collections.singletonList(DatosCompartidos.buscarAlumno(refAlumno)), true,
                    hoy, ahora, horarioTexto);
        }
        return new EscanerCamaraDialog.Resultado(true, "Lectura exitosa: " + nombre);
    }

    private EscanerCamaraDialog.Resultado responder(Tono tono, String texto) {
        mostrarConfirmacion(tono, texto);
        return new EscanerCamaraDialog.Resultado(false, texto);
    }

    private static void paintImmediately(JComponent c) {
        c.paintImmediately(0, 0, c.getWidth(), c.getHeight());
    }

    private void seleccionarFilaAlumno(int filaModelo) {
        int vista = tblAlumnos.convertRowIndexToView(filaModelo);
        if (vista >= 0) {
            tblAlumnos.setRowSelectionInterval(vista, vista);
            tblAlumnos.scrollRectToVisible(tblAlumnos.getCellRect(vista, 0, true));
        }
    }

    /** Cápsula de confirmación sobre el campo del escáner: verde si se registró, ámbar o coral si no. */
    private void mostrarConfirmacion(Tono tono, String texto) {
        switch (tono) {
            case OK:
                lblConfirmacion.setEstilo(texto, Tema.MENTA, Tema.VERDE);
                break;
            case AVISO:
                lblConfirmacion.setEstilo(texto, Tema.CREMA, Tema.TEXTO_CREMA);
                break;
            default:
                lblConfirmacion.setEstilo(texto, Tema.CORAL, Tema.TEXTO_CORAL);
        }
        // El tipo de letra de la interfaz no trae los signos de check/cruz: se dibujan como icono.
        lblConfirmacion.setIcon(tono == Tono.AVISO ? null : new IconoSigno(tono == Tono.OK, lblConfirmacion.getForeground()));
        lblConfirmacion.setIconTextGap(8);
        lblConfirmacion.setToolTipText(texto);
        cartasEscaner.show(filaTituloEscaner, "confirmacion");
        tmrConfirmacion.restart();
    }

    /**
     * Avisa por correo a los apoderados (en segundo plano, sin frenar el escaneo). Los alumnos sin correo válido se
     * omiten y se cuentan en la nota de estado.
     */
    private void avisarApoderados(List<Alumno> alumnos, boolean presente, LocalDate fecha, String hora,
            String horarioTexto) {
        final List<Alumno> destinos = new ArrayList<>();
        for (Alumno a : alumnos) {
            if (NotificacionPadresService.puedeAvisarPorCorreo(a)) {
                destinos.add(a);
            }
        }
        final int sinCorreo = alumnos.size() - destinos.size();
        if (destinos.isEmpty()) {
            lblNota.setText(lblNota.getText() + "  (Sin correo de apoderado: no se envi\u00f3 aviso.)");
            return;
        }
        final LocalTime ahora = LocalTime.now();
        new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() {
                int enviados = 0;
                String error = "";
                for (Alumno a : destinos) {
                    try {
                        NotificacionPadresService.enviarCorreo(a.getCorreo().trim(),
                                NotificacionPadresService.asuntoAsistencia(a, presente),
                                NotificacionPadresService.redactarAvisoAsistenciaHtml(a, presente, fecha, hora,
                                        horarioTexto, ahora));
                        enviados++;
                    } catch (Exception ex) {
                        error = ex.getMessage() == null ? ex.toString() : ex.getMessage();
                    }
                }
                return enviados + "|" + error;
            }

            @Override
            protected void done() {
                try {
                    String[] r = get().split("\\|", 2);
                    int enviados = Integer.parseInt(r[0]);
                    String error = r.length > 1 ? r[1] : "";
                    String resumen = "Aviso al apoderado: " + enviados + " enviado(s)"
                            + (sinCorreo > 0 ? ", " + sinCorreo + " sin correo" : "")
                            + (error.isEmpty() ? "." : ". No se pudo enviar algunos: " + error);
                    lblNota.setText(resumen);
                } catch (Exception ex) {
                    lblNota.setText("No se pudo avisar al apoderado: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private static int buscarFilaPorPin(ModeloAsistencia mod, String pin) {
        String p = pin.trim().toLowerCase();
        String pSinCeros = p.replaceFirst("^0+(?!$)", "");
        for (int i = 0; i < mod.getRowCount(); i++) {
            FilaAsistencia f = mod.getFila(i);
            String ref = f.ref.toLowerCase();
            String dni = f.dni.toLowerCase();
            if (ref.equals(p) || dni.equals(p)) {
                return i;
            }
            // Permite PIN corto como "1", "3" o "0001" coincidiendo con sufijo numérico de ID o DNI
            String sufRef = extraerSufijoNumerico(ref).replaceFirst("^0+(?!$)", "");
            String sufDni = dni.replaceFirst("^0+(?!$)", "");
            if (!pSinCeros.isEmpty() && (sufRef.equals(pSinCeros) || sufDni.equals(pSinCeros))) {
                return i;
            }
        }
        return -1;
    }

    private static String extraerSufijoNumerico(String id) {
        int i = id.length() - 1;
        while (i >= 0 && Character.isDigit(id.charAt(i))) {
            i--;
        }
        return id.substring(i + 1);
    }

    private void guardarAsistencia() {
        detenerEdicion(tblAlumnos);
        detenerEdicion(tblProfesores);
        LocalDate fecha = fechaActual();
        int guardados = 0;

        for (ModeloAsistencia mod : Arrays.asList(modAlumnos, modProfesores)) {
            for (int i = 0; i < mod.getRowCount(); i++) {
                FilaAsistencia f = mod.getFila(i);
                if (f.modificada || puedeEditar(f.horario)
                        && (!f.estado.isEmpty() || f.pagoCampo || !f.observaciones.isEmpty())) {
                    persistirFilaEnMemoria(f, fecha);
                    f.modificada = false;
                    guardados++;
                }
            }
        }
        cambiosPendientes = false;
        DatosCompartidos.notificarCambio();
        lblNota.setText("Asistencia del " + Formato.fecha(fecha) + " guardada correctamente ("
                + guardados + " registro(s)).");
        com.cdtm.erp.ui.ModernDialog.message(this, "Asistencia guardada correctamente en la base de datos.",
                "Gesti\u00f3n de Asistencia", JOptionPane.INFORMATION_MESSAGE);
    }

    private void persistirFilaEnMemoria(FilaAsistencia f, LocalDate fecha) {
        com.cdtm.erp.model.Asistencia reg = DatosCompartidos.buscarAsistencia(
                fecha, f.tipo, f.ref, f.horario.getId());
        if (reg == null) {
            reg = new com.cdtm.erp.model.Asistencia(fecha, f.tipo, f.ref, f.horario.getId(), null, null);
            DatosCompartidos.ASISTENCIAS.add(reg);
        }
        reg.setEstado(f.estado);
        reg.setHoraEntrada(f.horaEntrada);
        reg.setHoraSalida(f.horaSalida);
        if (f.minutosTrabajados > 0) {
            reg.setMinutosTrabajados(f.minutosTrabajados);
        } else {
            reg.setMinutosTrabajados(0);
        }
        reg.setObservaciones(f.observaciones);
        reg.setPagoCampo(com.cdtm.erp.model.Asistencia.TIPO_ALUMNO.equals(f.tipo) ? Boolean.valueOf(f.pagoCampo) : null);

        // Sincroniza ingreso de Pago de campo en Caja Chica
        if (com.cdtm.erp.model.Asistencia.TIPO_ALUMNO.equals(f.tipo)) {
            String origen = "campo|" + fecha + "|" + f.ref + "|" + f.horario.getId();
            sincronizarPagoCampoEnCaja(origen, f, fecha);
        }
    }

    private void sincronizarPagoCampoEnCaja(String origen, FilaAsistencia f, LocalDate fecha) {
        MovimientoCaja existente = null;
        for (MovimientoCaja m : DatosCompartidos.CAJA) {
            if (origen.equals(m.getOrigen())) {
                existente = m;
                break;
            }
        }
        if (f.pagoCampo && DatosCompartidos.pagoCampo > 0) {
            if (existente == null) {
                DatosCompartidos.CAJA.add(new MovimientoCaja(
                        fecha,
                        f.horario.getSedeId(),
                        MovimientoCaja.INGRESO,
                        "Pago de campo",
                        f.nombre + " (" + f.ref + ")",
                        DatosCompartidos.pagoCampo,
                        origen,
                        "Efectivo"));
            }
        } else if (existente != null) {
            Iterator<MovimientoCaja> it = DatosCompartidos.CAJA.iterator();
            while (it.hasNext()) {
                if (origen.equals(it.next().getOrigen())) {
                    it.remove();
                }
            }
        }
    }

    private void aplicarPagoCampo() {
        double v = Formato.numero(txtPagoCampo.getText());
        if (v < 0) {
            v = 0;
        }
        DatosCompartidos.guardarPagoCampo(v);
        txtPagoCampo.setText(String.format(Locale.US, "%.2f", v));
        lblNota.setText("Tarifa de pago de campo actualizada a " + Formato.dinero(v) + " por alumno.");
        actualizarContadores();
    }

    // =========================================================================
    // NAVEGACIÓN DE FECHAS Y UTILIDADES
    // =========================================================================

    private void moverFecha(int dias) {
        if (!confirmarCambioConPendientes()) {
            return;
        }
        establecerFecha(fechaActual().plusDays(dias));
    }

    private void establecerFecha(LocalDate nueva) {
        if (!confirmarCambioConPendientes()) {
            return;
        }
        txtFecha.setFecha(nueva == null ? LocalDate.now() : nueva);
        consultarAsistencia();
    }

    private LocalDate fechaActual() {
        LocalDate f = txtFecha.getFecha();
        if (f == null) {
            f = LocalDate.now();
            txtFecha.setFecha(f);
        }
        return f;
    }

    private boolean confirmarCambioConPendientes() {
        if (!cambiosPendientes) {
            return true;
        }
        int r = com.cdtm.erp.ui.ModernDialog.option(this,
                "Tienes cambios de asistencia sin guardar.\n\u00bfDeseas guardarlos antes de continuar?",
                "Cambios pendientes", JOptionPane.YES_NO_CANCEL_OPTION);
        if (r == JOptionPane.CANCEL_OPTION || r == JOptionPane.CLOSED_OPTION) {
            return false;
        }
        if (r == JOptionPane.YES_OPTION) {
            guardarAsistencia();
        } else {
            cambiosPendientes = false;
        }
        return true;
    }

    private boolean esTabAlumnos() {
        return tabs.getSelectedIndex() == 0;
    }

    private JTable tablaActiva() {
        return esTabAlumnos() ? tblAlumnos : tblProfesores;
    }

    private ModeloAsistencia modeloActivo() {
        return esTabAlumnos() ? modAlumnos : modProfesores;
    }

    private void actualizarVisibilidadPagoCampo() {
        pnlPagoCampo.setVisible(esTabAlumnos());
    }

    private void actualizarContadores() {
        ModeloAsistencia mod = modeloActivo();
        int pres = 0;
        int tard = 0;
        int falt = 0;
        int perm = 0;
        for (int i = 0; i < mod.getRowCount(); i++) {
            String e = mod.getFila(i).estado;
            if (com.cdtm.erp.model.Asistencia.ESTADO_PRESENTE.equals(e)) {
                pres++;
            } else if (com.cdtm.erp.model.Asistencia.ESTADO_TARDANZA.equals(e)) {
                tard++;
            } else if (com.cdtm.erp.model.Asistencia.ESTADO_FALTA.equals(e)) {
                falt++;
            } else if (com.cdtm.erp.model.Asistencia.ESTADO_PERMISO.equals(e)) {
                perm++;
            }
        }
        lblContadores.setText("Presentes: " + pres
                + "  \u00b7  Tardanzas: " + tard
                + "  \u00b7  Faltas: " + falt
                + "  \u00b7  Permisos: " + perm);

        int pagaron = 0;
        for (int i = 0; i < modAlumnos.getRowCount(); i++) {
            if (modAlumnos.getFila(i).pagoCampo) {
                pagaron++;
            }
        }
        lblResumenCampo.setText("Pagaron campo: " + pagaron + " ("
                + Formato.dinero(pagaron * DatosCompartidos.pagoCampo) + ")");
    }

    private static void detenerEdicion(JTable t) {
        if (t != null && t.isEditing() && t.getCellEditor() != null) {
            t.getCellEditor().stopCellEditing();
        }
    }

    private static JLabel etiquetaFiltro(String t) {
        return Tema.etiqueta(t);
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

    private static String nz(String s) {
        return s == null ? "" : s;
    }

    private static boolean esHoraValida(String s) {
        if (s == null || !s.matches("\\d{2}:\\d{2}")) {
            return false;
        }
        int hh = Integer.parseInt(s.substring(0, 2));
        int mm = Integer.parseInt(s.substring(3, 5));
        return hh >= 0 && hh <= 23 && mm >= 0 && mm <= 59;
    }

    private void aviso(String m) {
        com.cdtm.erp.ui.ModernDialog.message(this, m, "Gesti\u00f3n de Asistencia", JOptionPane.WARNING_MESSAGE);
    }

    // =========================================================================
    // MODELO DE DATOS Y TABLA EDITABLE
    // =========================================================================

    private static class FilaAsistencia {
        final String tipo;
        final String ref;
        final String dni;
        final String nombre;
        final String rolArea;
        final Horario horario;
        final String horarioTexto;
        String horaEntrada = "";
        String horaSalida = "";
        int minutosTrabajados = 0;
        boolean pagoCampo = false;
        String estado = "";
        String observaciones = "";
        boolean modificada = false;

        FilaAsistencia(String tipo, String ref, String dni, String nombre,
                String rolArea, Horario horario, String horarioTexto) {
            this.tipo = tipo;
            this.ref = ref;
            this.dni = dni;
            this.nombre = nombre;
            this.rolArea = rolArea;
            this.horario = horario;
            this.horarioTexto = horarioTexto;
        }

        void recalcularMinutos() {
            if (!esHoraValida(horaEntrada) || !esHoraValida(horaSalida)) {
                minutosTrabajados = 0;
                return;
            }
            int ini = Integer.parseInt(horaEntrada.substring(0, 2)) * 60
                    + Integer.parseInt(horaEntrada.substring(3, 5));
            int fin = Integer.parseInt(horaSalida.substring(0, 2)) * 60
                    + Integer.parseInt(horaSalida.substring(3, 5));
            minutosTrabajados = Math.max(0, fin - ini);
        }

        String getHorasTexto() {
            if (minutosTrabajados <= 0) {
                return "\u2014";
            }
            int h = minutosTrabajados / 60;
            int m = minutosTrabajados % 60;
            return m == 0 ? (h + "h") : (h + "h " + m + "m");
        }
    }

    /** Campo del escáner con texto de ayuda mientras está vacío. */
    private static final class CampoEscaner extends javax.swing.JTextField {

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty()) {
                Graphics2D g2 = (Graphics2D) g.create();
                Tema.calidad(g2);
                g2.setColor(Tema.TEXTO_SUAVE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                Insets in = getInsets();
                g2.drawString("Escanear QR, código ID o DNI...", in.left, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
                g2.dispose();
            }
        }
    }

    /** Check (✓) o cruz (✗) dibujado con trazos, para la cápsula de confirmación. */
    private static final class IconoSigno implements javax.swing.Icon {

        private final boolean check;
        private final Color color;

        IconoSigno(boolean check, Color color) {
            this.check = check;
            this.color = color;
        }

        @Override
        public void paintIcon(Component c, Graphics g0, int x, int y) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.calidad(g);
            g.setColor(color);
            g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            if (check) {
                g.drawPolyline(new int[] {x + 1, x + 5, x + 12}, new int[] {y + 7, y + 11, y + 3}, 3);
            } else {
                g.drawLine(x + 2, y + 2, x + 11, y + 11);
                g.drawLine(x + 11, y + 2, x + 2, y + 11);
            }
            g.dispose();
        }

        @Override
        public int getIconWidth() {
            return 14;
        }

        @Override
        public int getIconHeight() {
            return 14;
        }
    }

    /** Borde esmeralda permanente (2 px, esquinas redondeadas) del campo del escáner. */
    private static final class BordeEscaner extends AbstractBorder {

        @Override
        public void paintBorder(Component c, Graphics g0, int x, int y, int w, int h) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.calidad(g);
            Area esquinas = new Area(new Rectangle2D.Double(x, y, w, h));
            esquinas.subtract(new Area(new RoundRectangle2D.Double(x, y, w - 1, h - 1, 14, 14)));
            g.setColor(Tema.FONDO_TARJETA);
            g.fill(esquinas);
            g.setColor(Tema.VERDE);
            g.setStroke(new BasicStroke(2f));
            g.draw(new RoundRectangle2D.Double(x + 1, y + 1, w - 3, h - 3, 14, 14));
            g.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(6, 13, 6, 13);
        }

        @Override
        public Insets getBorderInsets(Component c, Insets i) {
            i.set(6, 13, 6, 13);
            return i;
        }
    }

    private class ModeloAsistencia extends AbstractTableModel {

        private final boolean esAlumnos;
        private final String[] cols;
        private List<FilaAsistencia> filas = new ArrayList<>();

        ModeloAsistencia(boolean esAlumnos) {
            this.esAlumnos = esAlumnos;
            this.cols = esAlumnos
                    ? new String[]{"C\u00f3digo", "Nombre", "Horario / Grupo", "Hora Entrada",
                        "Hora Salida", "Pag\u00f3 campo", "Estado", "Observaciones / Sustento"}
                    : new String[]{"C\u00f3digo", "Nombre", "Rol / \u00c1rea", "Horario",
                        "Hora Entrada", "Hora Salida", "Horas Trabajadas", "Estado", "Observaciones / Sustento"};
        }

        void setFilas(List<FilaAsistencia> nuevas) {
            this.filas = nuevas;
            fireTableDataChanged();
        }

        FilaAsistencia getFila(int row) {
            return filas.get(row);
        }

        @Override
        public int getRowCount() {
            return filas.size();
        }

        @Override
        public int getColumnCount() {
            return cols.length;
        }

        @Override
        public String getColumnName(int c) {
            return cols[c];
        }

        @Override
        public Class<?> getColumnClass(int c) {
            if (esAlumnos && c == 5) {
                return Boolean.class;
            }
            return String.class;
        }

        @Override
        public boolean isCellEditable(int r, int c) {
            if (!puedeEditar(filas.get(r).horario)) {
                return false;
            }
            if (esAlumnos) {
                return c == 3 || c == 4 || c == 5 || c == 7;
            }
            return c == 4 || c == 5 || c == 8;
        }

        @Override
        public Object getValueAt(int r, int c) {
            FilaAsistencia f = filas.get(r);
            if (esAlumnos) {
                switch (c) {
                    case 0: return f.ref;
                    case 1: return f.nombre;
                    case 2: return f.horarioTexto;
                    case 3: return f.horaEntrada;
                    case 4: return f.horaSalida;
                    case 5: return f.pagoCampo;
                    case 6: return f.estado.isEmpty() ? "Sin marcar" : f.estado;
                    case 7: return f.observaciones;
                    default: return "";
                }
            }
            switch (c) {
                case 0: return f.ref;
                case 1: return f.nombre;
                case 2: return f.rolArea;
                case 3: return f.horarioTexto;
                case 4: return f.horaEntrada;
                case 5: return f.horaSalida;
                case 6: return f.getHorasTexto();
                case 7: return f.estado.isEmpty() ? "Sin marcar" : f.estado;
                case 8: return f.observaciones;
                default: return "";
            }
        }

        @Override
        public void setValueAt(Object val, int r, int c) {
            FilaAsistencia f = filas.get(r);
            if (esAlumnos) {
                if (c == 3 || c == 4) {
                    actualizarHora(f, r, c == 3, val == null ? "" : val.toString().trim());
                } else if (c == 5) {
                    boolean pago = Boolean.TRUE.equals(val);
                    f.pagoCampo = pago;
                    if (pago && f.estado.isEmpty()) {
                        f.estado = com.cdtm.erp.model.Asistencia.ESTADO_PRESENTE;
                        if (f.horaEntrada.isEmpty()) {
                            f.horaEntrada = LocalTime.now().format(FMT_HORA);
                        }
                    }
                    f.modificada = true;
                    cambiosPendientes = true;
                    fireTableRowsUpdated(r, r);
                    actualizarContadores();
                } else if (c == 7) {
                    f.observaciones = val == null ? "" : val.toString().trim();
                    f.modificada = true;
                    cambiosPendientes = true;
                }
            } else {
                if (c == 4 || c == 5) {
                    actualizarHora(f, r, c == 4, val == null ? "" : val.toString().trim());
                } else if (c == 8) {
                    f.observaciones = val == null ? "" : val.toString().trim();
                    f.modificada = true;
                    cambiosPendientes = true;
                }
            }
        }

        private void actualizarHora(FilaAsistencia f, int r, boolean esEntrada, String texto) {
            if (!texto.isEmpty() && !esHoraValida(texto)) {
                aviso("Formato de hora inv\u00e1lido. Usa HH:mm en 24 horas (ejemplo: 16:00).");
                return;
            }
            if (esEntrada) {
                f.horaEntrada = texto;
                if (!texto.isEmpty() && f.estado.isEmpty()) {
                    f.estado = com.cdtm.erp.model.Asistencia.ESTADO_PRESENTE;
                }
            } else {
                f.horaSalida = texto;
            }
            f.recalcularMinutos();
            f.modificada = true;
            cambiosPendientes = true;
            fireTableRowsUpdated(r, r);
            actualizarContadores();
        }
    }
}