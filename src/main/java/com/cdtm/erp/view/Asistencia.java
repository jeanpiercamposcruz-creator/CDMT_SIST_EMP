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


    // Tarjeta única: lector USB (teclado + Enter), código / DNI / PIN escrito o cámara QR; marca Presente al instante
    private final Tema.PildoraLabel lblConfirmacion = new Tema.PildoraLabel(" ", Tema.MENTA, Tema.VERDE);
    private final CardLayout cartasEscaner = new CardLayout();
    private final JPanel filaTituloEscaner = new JPanel(cartasEscaner);
    private final Timer tmrConfirmacion = new Timer(3500, e -> cartasEscaner.show(filaTituloEscaner, "titulo"));



    // Pestañas (píldora deslizante) y tablas
    private final Tema.Pestanas tabs = new Tema.Pestanas();
    /** Sin este permiso no se cargan profesores (ni en la marcación rápida) ni se cambia la tarifa. */
    private final boolean administra =
            Permisos.puedeAdministrarAsistencia(DatosCompartidos.getRolSesion());
    private final ModeloAsistencia modAlumnos = new ModeloAsistencia(true);
    private final JTable tblAlumnos = crearTablaAsistencia(modAlumnos);
    private final ModeloAsistencia modProfesores = new ModeloAsistencia(false);
    private final JTable tblProfesores = crearTablaAsistencia(modProfesores);


    private boolean cargando = false;
    private boolean cambiosPendientes = false;
    private LocalDate fechaCargada;

    /** Fondo de las filas que llegaron desde el celular. */
    private static final Color VERDE_ESCANER = new Color(0xC8EBD0);
    private final JLabel lblEscuchando = new JLabel("Escuchando lecturas del celular...", javax.swing.SwingConstants.CENTER);
    private final Timer tmrCelular = new Timer(2500, e -> consultarLecturasCelular());
    private String tokenCelular = "";
    private String claveSesionCelular = "";
    private java.time.OffsetDateTime expiraCelular;
    private boolean consultandoCelular;
    private boolean recargaPendiente;

    private static final String SOLO_LECTURA = "Solo lectura: fuera del d\u00eda y horario de entrenamiento";
    /** Turnos abiertos la ultima vez que se pinto: si cambian con la hora, se recargan los filtros. */
    private String turnosAbiertos = "";
    private final java.util.Set<String> horariosConPendientes = new java.util.HashSet<>();
    private final Timer tmrVentana = new Timer(30000, e -> revisarVentana());

    public Asistencia() {
        initComponents();
        // Detalles que el diseñador no puede representar: iconos SVG generados, el borde del escáner,
        // los filtros de escritura y los bloques que dependen del permiso o del CardLayout.
        lblLogo.setIcon(Estilo.logo(40));
        lblTitulo.setIcon(Tema.icono("asistencia", 26, Tema.VERDE));
        btnCamara.setIcon(Tema.icono("camara", 18, Color.WHITE));
        txtPagoCampo.decimal();
        txtFecha.setFecha(LocalDate.now());

        // La cápsula de confirmación reemplaza unos segundos al título, sin mover nada de lugar.
        filaTituloEscaner.setOpaque(false);
        filaTituloEscaner.add(Tema.tituloSeccion("Marcación de Asistencia"), "titulo");
        filaTituloEscaner.add(lblConfirmacion, "confirmacion");
        cartasEscaner.show(filaTituloEscaner, "titulo");
        tmrConfirmacion.setRepeats(false);
        pnlEscaner.add(filaTituloEscaner, BorderLayout.NORTH);

        // Sin permiso de administración no se cambia la tarifa: sólo queda el recaudado del día.
        if (!administra) {
            for (JComponent c : new JComponent[] {lblEtTarifa, txtPagoCampo, btnAplicarCampo, lblSepCampo}) {
                pnlPagoCampo.remove(c);
            }
        }

        // Las pestañas se arman aquí: el control de píldoras no es un JTabbedPane, el diseñador sólo
        // puede mostrar una a la vez y la de Personal depende del permiso de quien entra.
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
        // Tema.envolverEnScroll deja el viewport transparente; el diseñador sólo llega al JScrollPane.
        scrHoja.getViewport().setOpaque(false);
        scrHoja.getVerticalScrollBar().setUnitIncrement(16);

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

    private JPanel crearTarjetaTabla(String titulo, JComponent tabla) {
        JPanel card = new Tema.Tarjeta(new BorderLayout(0, 6));
        card.add(Tema.barraSeccion(titulo, null), BorderLayout.NORTH);
        card.add(tabla, BorderLayout.CENTER);
        return card;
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

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        fondo = new javax.swing.JPanel();
        pnlCabecera = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        pnlCabeceraDer = new javax.swing.JPanel();
        lblUsuario = new javax.swing.JLabel();
        btnMenu = new javax.swing.JButton();
        btnSalir = new javax.swing.JButton();
        cuerpo = new javax.swing.JPanel();
        barraSuperior = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        derechaSup = new javax.swing.JPanel();
        pnlEscaner = new com.cdtm.erp.util.Tema.Tarjeta();
        filaEscaner = new javax.swing.JPanel();
        txtEscaner = new com.cdtm.erp.util.Tema.CampoEscaner();
        botonesEscaner = new javax.swing.JPanel();
        btnCamara = new javax.swing.JButton();
        btnMarcar = new javax.swing.JButton();
        btnCelular = new javax.swing.JButton();
        chkNotificar = new javax.swing.JCheckBox();
        scrHoja = new javax.swing.JScrollPane();
        contenedor = new com.cdtm.erp.util.Tema.HojaScroll();
        hoja = new javax.swing.JPanel();
        norteHoja = new javax.swing.JPanel();
        barFiltros = new com.cdtm.erp.util.Tema.Tarjeta();
        izqFiltros = new javax.swing.JPanel();
        lblEtSede = new javax.swing.JLabel();
        cmbSede = new javax.swing.JComboBox<com.cdtm.erp.util.Opcion>();
        lblEtFecha = new javax.swing.JLabel();
        btnDiaAnt = new javax.swing.JButton();
        txtFecha = new com.cdtm.erp.util.CampoFecha();
        btnDiaSig = new javax.swing.JButton();
        btnHoy = new javax.swing.JButton();
        pnlHorario = new javax.swing.JPanel();
        lblEtHorario = new javax.swing.JLabel();
        cmbHorario = new javax.swing.JComboBox<com.cdtm.erp.util.Opcion>();
        btnCargarFecha = new javax.swing.JButton();
        pnlModo = new javax.swing.JPanel();
        lblEtModo = new javax.swing.JLabel();
        cmbModo = new javax.swing.JComboBox<>();
        lblSoloLectura = new com.cdtm.erp.util.Tema.PildoraLabel();
        pnlPagoCampo = new com.cdtm.erp.util.Tema.Tarjeta();
        lblEtTarifa = new javax.swing.JLabel();
        txtPagoCampo = new com.cdtm.erp.util.Campo();
        btnAplicarCampo = new javax.swing.JButton();
        lblSepCampo = new javax.swing.JLabel();
        lblResumenCampo = new javax.swing.JLabel();
        panelInferior = new com.cdtm.erp.util.Tema.Tarjeta();
        botonesEstado = new javax.swing.JPanel();
        btnPresente = new javax.swing.JButton();
        btnTardanza = new javax.swing.JButton();
        btnFalta = new javax.swing.JButton();
        btnPermiso = new javax.swing.JButton();
        btnSalida = new javax.swing.JButton();
        btnGuardar = new javax.swing.JButton();
        btnExcel = new javax.swing.JButton();
        estadoBar = new javax.swing.JPanel();
        filaSup = new javax.swing.JPanel();
        lblContadores = new com.cdtm.erp.util.Tema.PildoraLabel();
        lblNota = new javax.swing.JLabel();
        lblAtajos = new javax.swing.JLabel();

        setTitle("ERP · Consorcio Deportivo Madrid Trujillo — Gestión de Asistencia");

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

        cuerpo.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 22, 0, 22));
        cuerpo.setOpaque(false);
        cuerpo.setLayout(new java.awt.BorderLayout(0, 12));

        barraSuperior.setOpaque(false);
        barraSuperior.setLayout(new java.awt.BorderLayout(16, 0));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(31, 42, 34));
        lblTitulo.setText("Gestión de Asistencia");
        lblTitulo.setIconTextGap(12);
        lblTitulo.setName("lblTituloTema"); // NOI18N
        barraSuperior.add(lblTitulo, java.awt.BorderLayout.CENTER);

        derechaSup.setOpaque(false);
        derechaSup.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 0, 0));

        pnlEscaner.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 14, 8, 14));
        pnlEscaner.setLayout(new java.awt.BorderLayout(8, 6));

        filaEscaner.setOpaque(false);
        filaEscaner.setLayout(new java.awt.BorderLayout(8, 0));

        txtEscaner.setToolTipText("Pasa el carnet por el lector, o escribe código, DNI o PIN y presiona Enter");
        txtEscaner.setPreferredSize(new java.awt.Dimension(260, 38));
        txtEscaner.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtEscanerActionPerformed(evt);
            }
        });
        filaEscaner.add(txtEscaner, java.awt.BorderLayout.CENTER);

        botonesEscaner.setOpaque(false);
        botonesEscaner.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));

        btnCamara.setBackground(new java.awt.Color(27, 101, 53));
        btnCamara.setForeground(new java.awt.Color(255, 255, 255));
        btnCamara.setText("Cámara QR");
        btnCamara.setIconTextGap(8);
        btnCamara.setPreferredSize(new java.awt.Dimension(130, 38));
        btnCamara.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCamaraActionPerformed(evt);
            }
        });
        botonesEscaner.add(btnCamara);

        btnMarcar.setBackground(new java.awt.Color(250, 249, 245));
        btnMarcar.setForeground(new java.awt.Color(27, 101, 53));
        btnMarcar.setText("Marcar");
        btnMarcar.setOpaque(false);
        btnMarcar.setPreferredSize(new java.awt.Dimension(80, 38));
        btnMarcar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMarcarActionPerformed(evt);
            }
        });
        botonesEscaner.add(btnMarcar);

        btnCelular.setBackground(new java.awt.Color(250, 249, 245));
        btnCelular.setForeground(new java.awt.Color(27, 101, 53));
        btnCelular.setText("Escáner celular (QR)");
        btnCelular.setToolTipText("Registrar asistencia escaneando los carnets con un celular");
        btnCelular.setOpaque(false);
        btnCelular.setPreferredSize(new java.awt.Dimension(180, 38));
        btnCelular.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCelularActionPerformed(evt);
            }
        });
        botonesEscaner.add(btnCelular);

        filaEscaner.add(botonesEscaner, java.awt.BorderLayout.EAST);

        pnlEscaner.add(filaEscaner, java.awt.BorderLayout.CENTER);

        chkNotificar.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        chkNotificar.setForeground(new java.awt.Color(107, 111, 99));
        chkNotificar.setText("Notificar asistencia/falta al apoderado");
        chkNotificar.setToolTipText("Envía un correo al apoderado cuando se registra la asistencia por QR o se marca Falta");
        chkNotificar.setFocusable(false);
        chkNotificar.setOpaque(false);
        chkNotificar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chkNotificarActionPerformed(evt);
            }
        });
        pnlEscaner.add(chkNotificar, java.awt.BorderLayout.SOUTH);

        derechaSup.add(pnlEscaner);

        barraSuperior.add(derechaSup, java.awt.BorderLayout.EAST);

        cuerpo.add(barraSuperior, java.awt.BorderLayout.NORTH);

        scrHoja.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrHoja.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrHoja.setOpaque(false);

        contenedor.setLayout(new java.awt.BorderLayout());

        hoja.setOpaque(false);
        hoja.setLayout(new java.awt.BorderLayout(0, 12));

        norteHoja.setOpaque(false);
        norteHoja.setLayout(new java.awt.BorderLayout(0, 10));

        barFiltros.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 16, 10, 16));
        barFiltros.setLayout(new java.awt.BorderLayout(14, 8));

        izqFiltros.setOpaque(false);
        izqFiltros.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));

        lblEtSede.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtSede.setForeground(new java.awt.Color(107, 111, 99));
        lblEtSede.setText("Sede:");
        lblEtSede.setName("lblEtTema"); // NOI18N
        izqFiltros.add(lblEtSede);

        cmbSede.setPreferredSize(new java.awt.Dimension(170, 34));
        cmbSede.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbSedeActionPerformed(evt);
            }
        });
        izqFiltros.add(cmbSede);

        lblEtFecha.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtFecha.setForeground(new java.awt.Color(107, 111, 99));
        lblEtFecha.setText("Fecha:");
        lblEtFecha.setName("lblEtTema"); // NOI18N
        izqFiltros.add(lblEtFecha);

        btnDiaAnt.setBackground(new java.awt.Color(250, 249, 245));
        btnDiaAnt.setForeground(new java.awt.Color(27, 101, 53));
        btnDiaAnt.setText("<");
        btnDiaAnt.setToolTipText("Día anterior");
        btnDiaAnt.setOpaque(false);
        btnDiaAnt.setPreferredSize(new java.awt.Dimension(40, 34));
        btnDiaAnt.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDiaAntActionPerformed(evt);
            }
        });
        izqFiltros.add(btnDiaAnt);

        txtFecha.setPreferredSize(new java.awt.Dimension(115, 34));
        txtFecha.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtFechaActionPerformed(evt);
            }
        });
        izqFiltros.add(txtFecha);

        btnDiaSig.setBackground(new java.awt.Color(250, 249, 245));
        btnDiaSig.setForeground(new java.awt.Color(27, 101, 53));
        btnDiaSig.setText(">");
        btnDiaSig.setToolTipText("Día siguiente");
        btnDiaSig.setOpaque(false);
        btnDiaSig.setPreferredSize(new java.awt.Dimension(40, 34));
        btnDiaSig.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDiaSigActionPerformed(evt);
            }
        });
        izqFiltros.add(btnDiaSig);

        btnHoy.setBackground(new java.awt.Color(250, 249, 245));
        btnHoy.setForeground(new java.awt.Color(27, 101, 53));
        btnHoy.setText("Hoy");
        btnHoy.setToolTipText("Ir a hoy");
        btnHoy.setOpaque(false);
        btnHoy.setPreferredSize(new java.awt.Dimension(60, 34));
        btnHoy.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHoyActionPerformed(evt);
            }
        });
        izqFiltros.add(btnHoy);

        barFiltros.add(izqFiltros, java.awt.BorderLayout.WEST);

        pnlHorario.setOpaque(false);
        pnlHorario.setLayout(new java.awt.BorderLayout(8, 0));

        lblEtHorario.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtHorario.setForeground(new java.awt.Color(107, 111, 99));
        lblEtHorario.setText("Horario / Grupo:");
        lblEtHorario.setName("lblEtTema"); // NOI18N
        pnlHorario.add(lblEtHorario, java.awt.BorderLayout.WEST);

        cmbHorario.setPreferredSize(new java.awt.Dimension(200, 34));
        cmbHorario.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbHorarioActionPerformed(evt);
            }
        });
        pnlHorario.add(cmbHorario, java.awt.BorderLayout.CENTER);

        barFiltros.add(pnlHorario, java.awt.BorderLayout.CENTER);

        btnCargarFecha.setBackground(new java.awt.Color(27, 101, 53));
        btnCargarFecha.setForeground(new java.awt.Color(255, 255, 255));
        btnCargarFecha.setText("Consultar");
        btnCargarFecha.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCargarFechaActionPerformed(evt);
            }
        });
        barFiltros.add(btnCargarFecha, java.awt.BorderLayout.EAST);

        pnlModo.setOpaque(false);
        pnlModo.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));

        lblEtModo.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtModo.setForeground(new java.awt.Color(107, 111, 99));
        lblEtModo.setText("Mostrar:");
        lblEtModo.setName("lblEtTema"); // NOI18N
        pnlModo.add(lblEtModo);

        cmbModo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "En curso ahora (según hora actual)", "Ver todos (solo consulta)" }));
        cmbModo.setPreferredSize(new java.awt.Dimension(270, 34));
        cmbModo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbModoActionPerformed(evt);
            }
        });
        pnlModo.add(cmbModo);

        lblSoloLectura.setForeground(new java.awt.Color(178, 58, 51));
        lblSoloLectura.setText("Solo lectura: fuera del día y horario de entrenamiento");
        lblSoloLectura.setFondo(new java.awt.Color(249, 228, 226));
        pnlModo.add(lblSoloLectura);

        barFiltros.add(pnlModo, java.awt.BorderLayout.SOUTH);

        norteHoja.add(barFiltros, java.awt.BorderLayout.NORTH);

        pnlPagoCampo.setBackground(new java.awt.Color(227, 239, 231));
        pnlPagoCampo.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 16, 8, 16));
        pnlPagoCampo.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

        lblEtTarifa.setForeground(new java.awt.Color(18, 71, 37));
        lblEtTarifa.setText("Pago de campo por alumno (S/):");
        lblEtTarifa.setName("lblNegTarifa"); // NOI18N
        pnlPagoCampo.add(lblEtTarifa);

        txtPagoCampo.setText("5.0");
        txtPagoCampo.setPreferredSize(new java.awt.Dimension(78, 32));
        pnlPagoCampo.add(txtPagoCampo);

        btnAplicarCampo.setBackground(new java.awt.Color(250, 249, 245));
        btnAplicarCampo.setForeground(new java.awt.Color(27, 101, 53));
        btnAplicarCampo.setText("Aplicar tarifa");
        btnAplicarCampo.setOpaque(false);
        btnAplicarCampo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAplicarCampoActionPerformed(evt);
            }
        });
        pnlPagoCampo.add(btnAplicarCampo);

        lblSepCampo.setForeground(new java.awt.Color(107, 111, 99));
        lblSepCampo.setText("|");
        pnlPagoCampo.add(lblSepCampo);

        lblResumenCampo.setForeground(new java.awt.Color(18, 71, 37));
        lblResumenCampo.setText("Recaudado campo hoy: S/ 0.00");
        lblResumenCampo.setName("lblNegCampo"); // NOI18N
        pnlPagoCampo.add(lblResumenCampo);

        norteHoja.add(pnlPagoCampo, java.awt.BorderLayout.SOUTH);

        hoja.add(norteHoja, java.awt.BorderLayout.NORTH);

        panelInferior.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 16, 12, 16));
        panelInferior.setLayout(new java.awt.BorderLayout(0, 10));

        botonesEstado.setOpaque(false);
        botonesEstado.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));

        btnPresente.setBackground(new java.awt.Color(27, 101, 53));
        btnPresente.setForeground(new java.awt.Color(255, 255, 255));
        btnPresente.setText("Presente (F2)");
        btnPresente.setToolTipText("Marcar Entrada / Presente (F2)");
        btnPresente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPresenteActionPerformed(evt);
            }
        });
        botonesEstado.add(btnPresente);

        btnTardanza.setBackground(new java.awt.Color(200, 155, 60));
        btnTardanza.setForeground(new java.awt.Color(31, 42, 34));
        btnTardanza.setText("Tardanza (F3)");
        btnTardanza.setToolTipText("Registrar Tardanza (F3)");
        btnTardanza.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnTardanzaActionPerformed(evt);
            }
        });
        botonesEstado.add(btnTardanza);

        btnFalta.setBackground(new java.awt.Color(178, 58, 51));
        btnFalta.setForeground(new java.awt.Color(255, 255, 255));
        btnFalta.setText("Falta (F4)");
        btnFalta.setToolTipText("Registrar Falta (F4)");
        btnFalta.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFaltaActionPerformed(evt);
            }
        });
        botonesEstado.add(btnFalta);

        btnPermiso.setBackground(new java.awt.Color(58, 88, 118));
        btnPermiso.setForeground(new java.awt.Color(255, 255, 255));
        btnPermiso.setText("Permiso (F5)");
        btnPermiso.setToolTipText("Registrar Permiso / Licencia (F5)");
        btnPermiso.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPermisoActionPerformed(evt);
            }
        });
        botonesEstado.add(btnPermiso);

        btnSalida.setBackground(new java.awt.Color(250, 249, 245));
        btnSalida.setForeground(new java.awt.Color(27, 101, 53));
        btnSalida.setText("Salida (F6)");
        btnSalida.setToolTipText("Marcar hora de salida (F6)");
        btnSalida.setOpaque(false);
        btnSalida.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSalidaActionPerformed(evt);
            }
        });
        botonesEstado.add(btnSalida);

        btnGuardar.setBackground(new java.awt.Color(18, 71, 37));
        btnGuardar.setForeground(new java.awt.Color(255, 255, 255));
        btnGuardar.setText("Guardar Asistencia");
        btnGuardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGuardarActionPerformed(evt);
            }
        });
        botonesEstado.add(btnGuardar);

        btnExcel.setBackground(new java.awt.Color(250, 249, 245));
        btnExcel.setForeground(new java.awt.Color(143, 106, 28));
        btnExcel.setText("Exportar a Excel");
        btnExcel.setOpaque(false);
        btnExcel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnExcelActionPerformed(evt);
            }
        });
        botonesEstado.add(btnExcel);

        panelInferior.add(botonesEstado, java.awt.BorderLayout.NORTH);

        estadoBar.setOpaque(false);
        estadoBar.setLayout(new java.awt.BorderLayout(0, 6));

        filaSup.setOpaque(false);
        filaSup.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 12, 0));

        lblContadores.setForeground(new java.awt.Color(27, 101, 53));
        lblContadores.setText("Presentes: 0  ·  Tardanzas: 0  ·  Faltas: 0  ·  Permisos: 0");
        lblContadores.setFondo(new java.awt.Color(227, 239, 231));
        filaSup.add(lblContadores);

        lblNota.setForeground(new java.awt.Color(18, 71, 37));
        lblNota.setText("Listo para registrar asistencias.");
        filaSup.add(lblNota);

        estadoBar.add(filaSup, java.awt.BorderLayout.NORTH);

        lblAtajos.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblAtajos.setForeground(new java.awt.Color(107, 111, 99));
        lblAtajos.setText("Atajos habilitados: F2 Presente · F3 Tardanza · F4 Falta · F5 Permiso · F6 Salida · Ctrl+S Guardar");
        lblAtajos.setName("lblEtTema"); // NOI18N
        estadoBar.add(lblAtajos, java.awt.BorderLayout.SOUTH);

        panelInferior.add(estadoBar, java.awt.BorderLayout.SOUTH);

        hoja.add(panelInferior, java.awt.BorderLayout.SOUTH);

        contenedor.add(hoja, java.awt.BorderLayout.CENTER);

        scrHoja.setViewportView(contenedor);

        cuerpo.add(scrHoja, java.awt.BorderLayout.CENTER);

        fondo.add(cuerpo, java.awt.BorderLayout.CENTER);

        getContentPane().add(fondo, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtEscanerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtEscanerActionPerformed
        procesarEntrada();
    }//GEN-LAST:event_txtEscanerActionPerformed

    private void btnMarcarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMarcarActionPerformed
        procesarEntrada();
    }//GEN-LAST:event_btnMarcarActionPerformed

    private void btnCamaraActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCamaraActionPerformed
        abrirCamara();
    }//GEN-LAST:event_btnCamaraActionPerformed

    private void btnCelularActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCelularActionPerformed
        abrirEscanerCelular();
    }//GEN-LAST:event_btnCelularActionPerformed

    private void chkNotificarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_chkNotificarActionPerformed
        enfocarEscaner();
    }//GEN-LAST:event_chkNotificarActionPerformed

    private void cmbSedeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbSedeActionPerformed
        if (!cargando && confirmarCambioConPendientes()) {
            cargarHorariosPorSede(null);
            consultarAsistencia();
        }
    }//GEN-LAST:event_cmbSedeActionPerformed

    private void cmbHorarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbHorarioActionPerformed
        if (!cargando && confirmarCambioConPendientes()) {
            consultarAsistencia();
        }
    }//GEN-LAST:event_cmbHorarioActionPerformed

    private void btnDiaAntActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDiaAntActionPerformed
        moverFecha(-1);
    }//GEN-LAST:event_btnDiaAntActionPerformed

    private void btnDiaSigActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDiaSigActionPerformed
        moverFecha(1);
    }//GEN-LAST:event_btnDiaSigActionPerformed

    private void btnHoyActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHoyActionPerformed
        establecerFecha(LocalDate.now());
    }//GEN-LAST:event_btnHoyActionPerformed

    private void txtFechaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtFechaActionPerformed
        if (confirmarCambioConPendientes()) {
            consultarAsistencia();
        }
    }//GEN-LAST:event_txtFechaActionPerformed

    private void btnCargarFechaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCargarFechaActionPerformed
        if (confirmarCambioConPendientes()) {
            consultarAsistencia();
        }
    }//GEN-LAST:event_btnCargarFechaActionPerformed

    private void cmbModoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbModoActionPerformed
        cambiarModo();
    }//GEN-LAST:event_cmbModoActionPerformed

    private void btnAplicarCampoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAplicarCampoActionPerformed
        aplicarPagoCampo();
    }//GEN-LAST:event_btnAplicarCampoActionPerformed

    private void btnPresenteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPresenteActionPerformed
        marcarEstadoSeleccionado(com.cdtm.erp.model.Asistencia.ESTADO_PRESENTE);
    }//GEN-LAST:event_btnPresenteActionPerformed

    private void btnTardanzaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTardanzaActionPerformed
        marcarEstadoSeleccionado(com.cdtm.erp.model.Asistencia.ESTADO_TARDANZA);
    }//GEN-LAST:event_btnTardanzaActionPerformed

    private void btnFaltaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFaltaActionPerformed
        marcarEstadoSeleccionado(com.cdtm.erp.model.Asistencia.ESTADO_FALTA);
    }//GEN-LAST:event_btnFaltaActionPerformed

    private void btnPermisoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPermisoActionPerformed
        marcarEstadoSeleccionado(com.cdtm.erp.model.Asistencia.ESTADO_PERMISO);
    }//GEN-LAST:event_btnPermisoActionPerformed

    private void btnSalidaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSalidaActionPerformed
        marcarSalidaSeleccionado();
    }//GEN-LAST:event_btnSalidaActionPerformed

    private void btnGuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGuardarActionPerformed
        guardarAsistencia();
    }//GEN-LAST:event_btnGuardarActionPerformed

    private void btnExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnExcelActionPerformed
        JTable t = esTabAlumnos() ? tblAlumnos : tblProfesores;
        String nombre = (esTabAlumnos() ? "asistencia_alumnos_" : "asistencia_profesores_") + fechaActual();
        ExportadorXlsx.guardar(t, this, nombre);
    }//GEN-LAST:event_btnExcelActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private com.cdtm.erp.util.Tema.Tarjeta barFiltros;
    private javax.swing.JPanel barraSuperior;
    private javax.swing.JPanel botonesEscaner;
    private javax.swing.JPanel botonesEstado;
    private javax.swing.JButton btnAplicarCampo;
    private javax.swing.JButton btnCamara;
    private javax.swing.JButton btnCargarFecha;
    private javax.swing.JButton btnCelular;
    private javax.swing.JButton btnDiaAnt;
    private javax.swing.JButton btnDiaSig;
    private javax.swing.JButton btnExcel;
    private javax.swing.JButton btnFalta;
    private javax.swing.JButton btnGuardar;
    private javax.swing.JButton btnHoy;
    private javax.swing.JButton btnMarcar;
    private javax.swing.JButton btnMenu;
    private javax.swing.JButton btnPermiso;
    private javax.swing.JButton btnPresente;
    private javax.swing.JButton btnSalida;
    private javax.swing.JButton btnSalir;
    private javax.swing.JButton btnTardanza;
    private javax.swing.JCheckBox chkNotificar;
    private javax.swing.JComboBox<com.cdtm.erp.util.Opcion> cmbHorario;
    private javax.swing.JComboBox<String> cmbModo;
    private javax.swing.JComboBox<com.cdtm.erp.util.Opcion> cmbSede;
    private com.cdtm.erp.util.Tema.HojaScroll contenedor;
    private javax.swing.JPanel cuerpo;
    private javax.swing.JPanel derechaSup;
    private javax.swing.JPanel estadoBar;
    private javax.swing.JPanel filaEscaner;
    private javax.swing.JPanel filaSup;
    private javax.swing.JPanel fondo;
    private javax.swing.JPanel hoja;
    private javax.swing.JPanel izqFiltros;
    private javax.swing.JLabel lblAtajos;
    private com.cdtm.erp.util.Tema.PildoraLabel lblContadores;
    private javax.swing.JLabel lblEtFecha;
    private javax.swing.JLabel lblEtHorario;
    private javax.swing.JLabel lblEtModo;
    private javax.swing.JLabel lblEtSede;
    private javax.swing.JLabel lblEtTarifa;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblNota;
    private javax.swing.JLabel lblResumenCampo;
    private javax.swing.JLabel lblSepCampo;
    private com.cdtm.erp.util.Tema.PildoraLabel lblSoloLectura;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblUsuario;
    private javax.swing.JPanel norteHoja;
    private javax.swing.JPanel panelInferior;
    private javax.swing.JPanel pnlCabecera;
    private javax.swing.JPanel pnlCabeceraDer;
    private com.cdtm.erp.util.Tema.Tarjeta pnlEscaner;
    private javax.swing.JPanel pnlHorario;
    private javax.swing.JPanel pnlModo;
    private com.cdtm.erp.util.Tema.Tarjeta pnlPagoCampo;
    private javax.swing.JScrollPane scrHoja;
    private com.cdtm.erp.util.Tema.CampoEscaner txtEscaner;
    private com.cdtm.erp.util.CampoFecha txtFecha;
    private com.cdtm.erp.util.Campo txtPagoCampo;
    // End of variables declaration//GEN-END:variables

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