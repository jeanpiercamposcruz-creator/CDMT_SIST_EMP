package com.cdtm.erp.view;

import com.cdtm.erp.model.Alumno;
import com.cdtm.erp.model.Horario;
import com.cdtm.erp.model.MovimientoCaja;
import com.cdtm.erp.model.Sede;
import com.cdtm.erp.service.DatosCompartidos;
import com.cdtm.erp.util.Campo;
import com.cdtm.erp.util.CampoFecha;
import com.cdtm.erp.util.Combos;
import com.cdtm.erp.util.Estilo;
import com.cdtm.erp.util.ExportadorXlsx;
import com.cdtm.erp.util.FondoDegradado;
import com.cdtm.erp.util.Formato;
import com.cdtm.erp.util.Insignia;
import com.cdtm.erp.util.Marco;
import com.cdtm.erp.util.Opcion;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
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
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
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
    private final JButton btnMenu = crearBotonContorno("\u2190 Men\u00fa", Estilo.VERDE);
    private final JButton btnSalir = crearBotonContorno("Salir", Estilo.TEXTO);

    // Marcación rápida por Código / PIN
    private final JTextField txtPin = new JTextField();
    private final JButton btnMarcacionRapida = crearBotonRelleno("Registrar Marcaci\u00f3n", Estilo.VERDE);

    // Filtros superiores
    private final JComboBox<Opcion> cmbSede = new JComboBox<>();
    private final CampoFecha txtFecha = new CampoFecha();
    private final JButton btnDiaAnt = crearBotonContorno("<", Color.WHITE);
    private final JButton btnHoy = crearBotonContorno("Hoy", Color.WHITE);
    private final JButton btnDiaSig = crearBotonContorno(">", Color.WHITE);
    private final JComboBox<Opcion> cmbHorario = new JComboBox<>();

    // Pago de campo (solo visible en pestaña Alumnos)
    private final JPanel pnlPagoCampo = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
    private final Campo txtPagoCampo = new Campo("5.0").decimal();
    private final JButton btnAplicarCampo = crearBotonContorno("Aplicar tarifa", Estilo.VERDE);
    private final JLabel lblResumenCampo = new JLabel("Recaudado campo hoy: S/ 0.00");

    // Pestañas y tablas
    private final JTabbedPane tabs = new JTabbedPane();
    private final ModeloAsistencia modAlumnos = new ModeloAsistencia(true);
    private final JTable tblAlumnos = new JTable(modAlumnos);
    private final ModeloAsistencia modProfesores = new ModeloAsistencia(false);
    private final JTable tblProfesores = new JTable(modProfesores);

    // Botones de estado y pie
    private final JButton btnPresente = crearBotonRelleno("Marcar Entrada / Presente (F2)", Estilo.VERDE);
    private final JButton btnTardanza = crearBotonRelleno("Registrar Tardanza (F3)", Estilo.AMBAR);
    private final JButton btnFalta = crearBotonRelleno("Registrar Falta (F4)", Estilo.ROJO);
    private final JButton btnPermiso = crearBotonRelleno("Registrar Permiso / Licencia (F5)", Estilo.AZUL);
    private final JButton btnSalida = crearBotonContorno("Marcar Salida (F6)", Estilo.VERDE_OSC);
    private final JButton btnGuardar = crearBotonRelleno("Guardar Asistencia", Estilo.VERDE_OSC);
    private final JButton btnExcel = crearBotonContorno("Exportar a Excel", Estilo.AZUL);
    private final JLabel lblNota = new JLabel("Listo para registrar asistencias.");
    private final JLabel lblContadores = new JLabel("Presentes: 0  \u00b7  Tardanzas: 0  \u00b7  Faltas: 0  \u00b7  Permisos: 0");

    private boolean cargando = false;
    private boolean cambiosPendientes = false;

    public Asistencia() {
        super("ERP \u00b7 Consorcio Deportivo Madrid Trujillo \u2014 Gesti\u00f3n de Asistencia");
        txtFecha.setFecha(LocalDate.now());
        construirInterfaz();
        Marco.instalar(this, btnMenu, btnSalir, lblLogo, lblUsuario, this::refrescar);
        configurarTablas();
        registrarAtajosTeclado();
        setSize(1280, 820);
        setMinimumSize(new Dimension(1120, 700));
        setLocationRelativeTo(null);
    }

    // =========================================================================
    // CONSTRUCCIÓN DE LA INTERFAZ
    // =========================================================================

    private void construirInterfaz() {
        FondoDegradado fondo = new FondoDegradado();
        fondo.add(crearCabecera(), BorderLayout.NORTH);

        JPanel cuerpo = new JPanel(new BorderLayout(0, 10));
        cuerpo.setOpaque(false);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(8, 22, 16, 22));

        // Franja superior: Título a la izquierda + Marcación Rápida a la derecha
        cuerpo.add(crearBarraSuperior(), BorderLayout.NORTH);

        // Hoja blanca principal
        JPanel hoja = new JPanel(new BorderLayout(0, 10));
        hoja.setName("pnlTarjetaAsis");
        hoja.setBackground(Color.WHITE);
        hoja.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        // Barra verde de filtros (Sede, Fecha, Horario) + panel de Pago de campo
        JPanel norteHoja = new JPanel(new BorderLayout(0, 8));
        norteHoja.setOpaque(false);
        norteHoja.add(crearBarraFiltros(), BorderLayout.NORTH);
        norteHoja.add(crearBarraPagoCampo(), BorderLayout.SOUTH);
        hoja.add(norteHoja, BorderLayout.NORTH);

        // Pestañas Alumnos / Profesores
        tblAlumnos.setName("tblAlumnos");
        tblProfesores.setName("tblProfesores");
        tabs.addTab("Alumnos", Estilo.scroll(tblAlumnos, 340));
        tabs.addTab("Profesores", Estilo.scroll(tblProfesores, 340));
        tabs.addChangeListener(e -> {
            if (!cargando) {
                actualizarVisibilidadPagoCampo();
                actualizarContadores();
            }
        });
        hoja.add(tabs, BorderLayout.CENTER);

        // Barra inferior de acciones + estado + atajos
        hoja.add(crearPanelInferior(), BorderLayout.SOUTH);

        cuerpo.add(hoja, BorderLayout.CENTER);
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

    private JPanel crearBarraSuperior() {
        JPanel barra = new JPanel(new BorderLayout(16, 0));
        barra.setOpaque(false);

        JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        izq.setOpaque(false);
        BufferedImage ic = Estilo.cargar("/recursos/mini_asis.png");
        if (ic != null) {
            izq.add(new JLabel(new ImageIcon(Estilo.escalar(ic, 28, 28))));
        }
        JLabel tit = new JLabel("Gesti\u00f3n de Asistencia");
        tit.setName("lblTituloAsis");
        tit.setForeground(Color.WHITE);
        izq.add(tit);
        barra.add(izq, BorderLayout.WEST);

        // Tarjeta compacta de Marcación Rápida por Código / PIN
        JPanel pnlPin = new JPanel(new BorderLayout(8, 4));
        pnlPin.setBackground(new Color(0x0B3D2A));
        pnlPin.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x34B37A)),
                BorderFactory.createEmptyBorder(6, 12, 8, 12)));

        JLabel lPin = new JLabel("Marcaci\u00f3n R\u00e1pida por C\u00f3digo / DNI / PIN");
        lPin.setName("lblEtPin");
        lPin.setForeground(new Color(0xDFF3E6));
        pnlPin.add(lPin, BorderLayout.NORTH);

        JPanel filaPin = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filaPin.setOpaque(false);
        txtPin.setPreferredSize(new Dimension(190, 32));
        txtPin.setToolTipText("Escribe c\u00f3digo, DNI o n\u00famero correlativo y presiona Enter");
        txtPin.addActionListener(e -> ejecutarMarcacionRapida());
        btnMarcacionRapida.addActionListener(e -> ejecutarMarcacionRapida());
        filaPin.add(txtPin);
        filaPin.add(btnMarcacionRapida);
        pnlPin.add(filaPin, BorderLayout.CENTER);

        barra.add(pnlPin, BorderLayout.EAST);
        return barra;
    }

    private JPanel crearBarraFiltros() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        bar.setBackground(Estilo.VERDE_OSC);
        bar.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        cmbSede.setPreferredSize(new Dimension(180, 32));
        txtFecha.setPreferredSize(new Dimension(115, 32));
        cmbHorario.setPreferredSize(new Dimension(340, 32));

        btnDiaAnt.setToolTipText("D\u00eda anterior");
        btnDiaSig.setToolTipText("D\u00eda siguiente");
        btnHoy.setToolTipText("Ir a hoy");

        cmbSede.addActionListener(e -> {
            if (!cargando) {
                if (confirmarCambioConPendientes()) {
                    cargarHorariosPorSede(null);
                    cargarTablasFechaActual();
                }
            }
        });
        cmbHorario.addActionListener(e -> {
            if (!cargando) {
                if (confirmarCambioConPendientes()) {
                    cargarTablasFechaActual();
                }
            }
        });
        btnDiaAnt.addActionListener(e -> moverFecha(-1));
        btnDiaSig.addActionListener(e -> moverFecha(1));
        btnHoy.addActionListener(e -> establecerFecha(LocalDate.now()));
        txtFecha.addActionListener(e -> {
            if (confirmarCambioConPendientes()) {
                cargarTablasFechaActual();
            }
        });

        JButton btnCargarFecha = crearBotonRelleno("Consultar", Estilo.VERDE);
        btnCargarFecha.addActionListener(e -> {
            if (confirmarCambioConPendientes()) {
                cargarTablasFechaActual();
            }
        });

        bar.add(etiquetaBlanca("Sede:"));
        bar.add(cmbSede);
        bar.add(etiquetaBlanca("Fecha:"));
        bar.add(btnDiaAnt);
        bar.add(txtFecha);
        bar.add(btnDiaSig);
        bar.add(btnHoy);
        bar.add(etiquetaBlanca("Horario / Grupo:"));
        bar.add(cmbHorario);
        bar.add(btnCargarFecha);
        return bar;
    }

    private JPanel crearBarraPagoCampo() {
        pnlPagoCampo.setBackground(Estilo.VERDE_CLARO);
        pnlPagoCampo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));

        JLabel lTarifa = new JLabel("Pago de campo por alumno (S/):");
        lTarifa.setName("lblNegTarifa");
        lTarifa.setForeground(Estilo.VERDE_OSC);
        txtPagoCampo.setPreferredSize(new Dimension(78, 30));
        btnAplicarCampo.addActionListener(e -> aplicarPagoCampo());

        lblResumenCampo.setName("lblNegCampo");
        lblResumenCampo.setForeground(Estilo.VERDE_OSC);

        pnlPagoCampo.add(lTarifa);
        pnlPagoCampo.add(txtPagoCampo);
        pnlPagoCampo.add(btnAplicarCampo);
        pnlPagoCampo.add(new JLabel("   |   "));
        pnlPagoCampo.add(lblResumenCampo);
        return pnlPagoCampo;
    }

    private JPanel crearPanelInferior() {
        JPanel sur = new JPanel(new BorderLayout(0, 8));
        sur.setOpaque(false);

        // Fila 1: Botones principales de marcación + Guardar
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        botones.setOpaque(false);

        btnTardanza.setForeground(Estilo.TEXTO);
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

       // Fila 2: Contadores + Mensaje de estado + leyenda de atajos (en 2 líneas sin solapamiento)
        JPanel estadoBar = new JPanel(new BorderLayout(0, 3));
        estadoBar.setBackground(Estilo.FONDO);
        estadoBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));

        lblNota.setForeground(Estilo.VERDE_OSC);
        lblContadores.setName("lblNegContadores");
        lblContadores.setForeground(Estilo.TEXTO);

        JLabel lblAtajos = new JLabel("Atajos habilitados: F2 Presente \u00b7 F3 Tardanza \u00b7 F4 Falta \u00b7 F5 Permiso \u00b7 F6 Salida \u00b7 Ctrl+S Guardar");
        lblAtajos.setName("lblEtAtajos");
        lblAtajos.setForeground(Estilo.MUTED);

        JPanel filaSup = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filaSup.setOpaque(false);
        filaSup.add(lblContadores);
        filaSup.add(new JLabel("|"));
        filaSup.add(lblNota);

        JPanel filaInf = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        filaInf.setOpaque(false);
        filaInf.add(lblAtajos);

        estadoBar.add(filaSup, BorderLayout.NORTH);
        estadoBar.add(filaInf, BorderLayout.SOUTH);
        sur.add(estadoBar, BorderLayout.SOUTH);

        return sur;
    }

    private void configurarTablas() {
        tblAlumnos.setRowHeight(34);
        tblProfesores.setRowHeight(34);
        tblAlumnos.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        tblProfesores.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);

        // Tabla Alumnos: Código, Nombre, Horario/Grupo, Entrada, Salida, Pagó campo, Estado, Observaciones
        Estilo.anchos(tblAlumnos, 78, 195, 185, 85, 85, 88, 108, 250);
        tblAlumnos.getColumnModel().getColumn(6).setCellRenderer(new Insignia());

        // Tabla Profesores: Código, Nombre, Rol/Área, Horario, Entrada, Salida, Horas Trabajadas, Estado, Observaciones
        Estilo.anchos(tblProfesores, 95, 185, 115, 175, 82, 82, 95, 108, 230);
        tblProfesores.getColumnModel().getColumn(7).setCellRenderer(new Insignia());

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
            txtPagoCampo.setText(String.format(Locale.US, "%.2f", DatosCompartidos.pagoCampo));
            String sedeActual = Combos.clave(cmbSede);
            String horarioActual = Combos.clave(cmbHorario);

            List<Opcion> opsSede = new ArrayList<>();
            for (Sede s : DatosCompartidos.SEDES) {
                if (s.isActiva() || s.getId().equals(sedeActual)) {
                    opsSede.add(new Opcion(s.getId(), s.getNombre()));
                }
            }
            Combos.llenar(cmbSede, opsSede, sedeActual);
            cargarHorariosPorSede(horarioActual);
            cargarTablasFechaActual();
        } finally {
            cargando = false;
        }
    }

    private void cargarHorariosPorSede(String preferido) {
        String sedeId = Combos.clave(cmbSede);
        List<Opcion> ops = new ArrayList<>();
        ops.add(new Opcion("", "Todos los horarios de la sede"));
        for (Horario h : DatosCompartidos.HORARIOS) {
            if (sedeId.isEmpty() || sedeId.equals(h.getSedeId())) {
                String texto = DatosCompartidos.nombreDeporte(h.getDeporteId()) + " CAT-" + h.getCategoria()
                        + " \u00b7 " + h.getDiasSemana() + " (" + h.getRango() + ")";
                ops.add(new Opcion(h.getId(), texto));
            }
        }
        Combos.llenar(cmbHorario, ops, preferido == null ? "" : preferido);
    }

    private void cargarTablasFechaActual() {
        detenerEdicion(tblAlumnos);
        detenerEdicion(tblProfesores);
        LocalDate fecha = fechaActual();
        String sedeId = Combos.clave(cmbSede);
        String horarioFiltro = Combos.clave(cmbHorario);

        List<Horario> horariosObjetivo = new ArrayList<>();
        for (Horario h : DatosCompartidos.HORARIOS) {
            if (!sedeId.isEmpty() && !sedeId.equals(h.getSedeId())) {
                continue;
            }
            if (!horarioFiltro.isEmpty() && !horarioFiltro.equals(h.getId())) {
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
            if (h.getProfesores() == null) {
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

    private void ejecutarMarcacionRapida() {
        String codigo = txtPin.getText().trim();
        if (codigo.isEmpty()) {
            aviso("Ingresa un c\u00f3digo, DNI o PIN para la marcaci\u00f3n r\u00e1pida.");
            txtPin.requestFocusInWindow();
            return;
        }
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
            aviso("No se encontr\u00f3 ning\u00fan alumno o profesor con el c\u00f3digo/DNI \"" + codigo
                    + "\" en la sede y horario seleccionados.");
            txtPin.selectAll();
            txtPin.requestFocusInWindow();
            return;
        }

        ModeloAsistencia mod = tabBuscado == 0 ? modAlumnos : modProfesores;
        JTable tabla = tabBuscado == 0 ? tblAlumnos : tblProfesores;
        FilaAsistencia f = mod.getFila(idx);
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

        txtPin.setText("");
        txtPin.requestFocusInWindow();
        lblNota.setText("Marcaci\u00f3n r\u00e1pida guardada: " + f.nombre + " \u2014 " + accion + ".");
        actualizarContadores();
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
                if (f.modificada || !f.estado.isEmpty() || f.pagoCampo || !f.observaciones.isEmpty()) {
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
        JOptionPane.showMessageDialog(this, "Asistencia guardada correctamente en la base de datos.",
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
        cargarTablasFechaActual();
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
        int r = JOptionPane.showConfirmDialog(this,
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

    private static JLabel etiquetaBlanca(String t) {
        JLabel l = new JLabel(t);
        l.setName("lblEtBlanca");
        l.setForeground(Color.WHITE);
        return l;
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
        JOptionPane.showMessageDialog(this, m, "Gesti\u00f3n de Asistencia", JOptionPane.WARNING_MESSAGE);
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