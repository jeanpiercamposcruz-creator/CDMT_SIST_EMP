package com.cdtm.erp.view;

import com.cdtm.erp.model.Alumno;
import com.cdtm.erp.model.Horario;
import com.cdtm.erp.model.MovimientoCaja;
import com.cdtm.erp.model.Personal;
import com.cdtm.erp.model.Usuario;
import com.cdtm.erp.service.AutomatizacionService;
import com.cdtm.erp.service.DatosCompartidos;
import com.cdtm.erp.service.NotificacionPadresService;
import com.cdtm.erp.service.Permisos;
import com.cdtm.erp.util.Bento;
import com.cdtm.erp.util.Formato;
import com.cdtm.erp.util.Marco;
import com.cdtm.erp.util.PanelLateral;
import com.cdtm.erp.util.Tema;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.JScrollPane;
import javax.swing.Timer;

/**
 * Menú principal: Centro de Mando Operativo con diseño Bento.
 *
 * <p>Paleta cálida (ver {@link Tema}): lienzo marfil/arena {@code #F3F0E8}, tarjetas de blanco hueso {@code #FAF9F5}
 * con borde {@code #E2DDD2} y acentos verde esmeralda y dorado del escudo del club. Saludo con la fecha y el estado del club, tira de
 * cuatro indicadores (alumnos activos, datos pendientes, morosos y saldo de Caja Chica), atajos rápidos en
 * píldora y, abajo, las clases de hoy (a la izquierda) junto a "Requiere atención" y "Actividad reciente" (a la
 * derecha). Todos los módulos siguen accesibles desde el panel lateral de iconos.
 *
 * <p>Los componentes visuales viven en {@link Bento}; los iconos son SVG de {@code /icons}. Esta clase es código
 * escrito a mano (ya no es un formulario de NetBeans), igual que el resto de los módulos.
 */
public class MenuPrincipal extends javax.swing.JFrame {

    private static final Locale ES = new Locale("es", "PE");
    private static final int MAX_ACTIVIDAD = 5;

    private final Bento.Bienvenida bienvenida = new Bento.Bienvenida();
    private Bento.Kpi kpiActivos;
    private Bento.Kpi kpiPendientes;
    private Bento.Kpi kpiMorosos;
    private Bento.Kpi kpiCaja;
    private Bento.PanelClases panelClases;
    private Bento.PanelLista panelAtencion;
    private Bento.PanelLista panelActividad;
    private Timer relojMinuto;
    private PanelLateral panelLateral;
    private PanelMensajeriaFlotante mensajeria;

    public MenuPrincipal() {
        initComponents();
        construirBento();
        Marco.instalar(this, null, btnSalir, lblLogo, lblUsuario, this::refrescar);
        afinarEstilo();
        // Mensajería a apoderados: solo para quien puede ver el directorio de alumnos.
        boolean conMensajeria = Permisos.puedeAbrir("dir");
        panelLateral = PanelLateral.instalar(this, conMensajeria ? this::alternarMensajeria : null);
        if (conMensajeria) {
            instalarMensajeria();
        }
        ajustarVentana();
        iniciarReloj();
        actualizarMensajeria();
    }

    // ------------------------------------------------------------------ mensajería flotante

    /** Añade el panel tipo smartphone a la capa superior de la ventana, sin tocar el contenido del menú. */
    private void instalarMensajeria() {
        mensajeria = new PanelMensajeriaFlotante();
        mensajeria.alCambiarEstado(() -> panelLateral.setMensajesAbierto(mensajeria.estaAbierto()));
        getLayeredPane().add(mensajeria, javax.swing.JLayeredPane.PALETTE_LAYER);
        java.awt.event.ComponentAdapter reubicar = new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                reubicarMensajeria();
            }
        };
        getLayeredPane().addComponentListener(reubicar);
        panelLateral.addComponentListener(reubicar);   // el panel lateral se expande y se repliega
    }

    private void reubicarMensajeria() {
        if (mensajeria != null && getLayeredPane().getWidth() > 0) {
            mensajeria.reubicar(panelLateral.getWidth(), getLayeredPane().getWidth(), getLayeredPane().getHeight());
        }
    }

    private void alternarMensajeria() {
        reubicarMensajeria();
        mensajeria.alternar();
    }

    /** Insignia con los pendientes totales y lista al día mientras el panel está abierto. */
    private void actualizarMensajeria() {
        actualizarPreRegistro();
        if (mensajeria == null || panelLateral == null) {
            return;
        }
        panelLateral.setInsigniaMensajes(NotificacionPadresService.contarPendientes());
        if (mensajeria.isVisible()) {
            mensajeria.recargar();
        }
    }

    /** Contador de pre-registros web pendientes en segundo plano (la BD puede estar en la nube). */
    private void actualizarPreRegistro() {
        if (panelLateral == null || !Permisos.puedeAbrir("mat")) {
            return;
        }
        new javax.swing.SwingWorker<int[], Void>() {
            @Override
            protected int[] doInBackground() throws Exception {
                return new com.cdtm.erp.dao.PreRegistroDAO().contarPendientes();
            }

            @Override
            protected void done() {
                try {
                    int[] n = get();
                    panelLateral.setInsigniaPreRegistro(n[0], n[1] > 0);
                } catch (Exception sinConexion) {
                    panelLateral.setInsigniaPreRegistro(0, false);
                }
            }
        }.execute();
    }

    // ------------------------------------------------------------------ construcción

    private void initComponents() {
        fondo = new javax.swing.JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                pintarLienzo((java.awt.Graphics2D) g, getWidth(), getHeight());
            }
        };
        pnlCabecera = new javax.swing.JPanel() {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                pintarCabecera((java.awt.Graphics2D) g, getWidth(), getHeight());
            }
        };
        lblLogo = new javax.swing.JLabel();
        btnSalir = new javax.swing.JButton();
        lblUsuario = new javax.swing.JLabel();
        pnlSincronizacion = Marco.controlesSincronizacion(this, false);

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        setTitle("ERP · Consorcio Deportivo Madrid Trujillo");
        setMinimumSize(new Dimension(1100, 680));

        fondo.setName("fondo");
        fondo.setBackground(Tema.FONDO_LIENZO);

        // Cabecera marfil (misma superficie que las tarjetas), con el indicador de sincronización junto al usuario.
        pnlCabecera.setName("pnlCabecera");
        pnlCabecera.setBackground(Tema.FONDO_TARJETA);
        pnlCabecera.setPreferredSize(new Dimension(100, 72));
        javax.swing.GroupLayout cab = new javax.swing.GroupLayout(pnlCabecera);
        pnlCabecera.setLayout(cab);
        cab.setHorizontalGroup(
            cab.createSequentialGroup()
            .addGap(18, 18, 18)
            .addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addGap(0, 0, Short.MAX_VALUE)
            .addComponent(pnlSincronizacion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addGap(18, 18, 18)
            .addComponent(lblUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addGap(14, 14, 14)
            .addComponent(btnSalir, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE)
            .addGap(18, 18, 18)
        );
        // Los espacios elásticos arriba y abajo centran la fila dentro de la cabecera de 72 px.
        cab.setVerticalGroup(
            cab.createSequentialGroup()
            .addGap(0, 0, Short.MAX_VALUE)
            .addGroup(cab.createParallelGroup(javax.swing.GroupLayout.Alignment.CENTER)
                .addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(pnlSincronizacion, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(lblUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addComponent(btnSalir, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGap(0, 0, Short.MAX_VALUE)
        );

        lblLogo.setName("lblLogo");
        lblLogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/logo_cabecera.png")));

        btnSalir.setName("btnSalir");
        btnSalir.setText("Salir");
        btnSalir.setForeground(Tema.VERDE);
        btnSalir.setOpaque(false);
        btnSalir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSalirActionPerformed(evt);
            }
        });

        lblUsuario.setName("lblUsuario");
        lblUsuario.setText("usuario · ADM");
        lblUsuario.setForeground(Tema.TEXTO_SUAVE);
        lblUsuario.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        contenido = new Bento.Contenido();
        contenido.setName("pnlContenido");
        scroll = new JScrollPane(contenido, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);

        fondo.add(pnlCabecera, BorderLayout.NORTH);
        fondo.add(scroll, BorderLayout.CENTER);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(fondo, BorderLayout.CENTER);
    }

    /** Lienzo principal: gris-beige cálido plano (#F3F0E8), sin blanco puro que encandile. */
    private static void pintarLienzo(java.awt.Graphics2D g0, int w, int h) {
        g0.setColor(Tema.FONDO_LIENZO);
        g0.fillRect(0, 0, w, h);
    }

    /** Cabecera de blanco hueso, igual que las tarjetas; el filo dorado lo pone el borde inferior. */
    private static void pintarCabecera(java.awt.Graphics2D g0, int w, int h) {
        g0.setColor(Tema.FONDO_TARJETA);
        g0.fillRect(0, 0, w, h);
    }

    /** Arma las tarjetas según los módulos que el rol puede abrir; sin permisos, la tarjeta no se muestra. */
    private void construirBento() {
        boolean dir = Permisos.puedeAbrir("dir");
        boolean caja = Permisos.puedeAbrir("caja");
        boolean mat = Permisos.puedeAbrir("mat");
        boolean asis = Permisos.puedeAbrir("asis");

        contenido.add(bienvenida, "bienvenida");

        if (dir) {
            kpiActivos = new Bento.Kpi("alumnos", "Alumnos activos", Bento.VERDE, Bento.VERDE_SUAVE,
                    () -> Ventanas.abrirDirectorio("Activo", null), "Ver los alumnos activos en el directorio");
            kpiPendientes = new Bento.Kpi("alerta", "Datos pendientes", Bento.AMBAR, Bento.AMBAR_SUAVE,
                    () -> Ventanas.abrirDirectorio("Incompleto", null), "Ver las fichas con datos incompletos");
            kpiMorosos = new Bento.Kpi("morosos", "Morosos", Bento.ROJO, Bento.ROJO_SUAVE,
                    () -> Ventanas.abrirDirectorio("Activo", "Moroso"), "Ver los alumnos con pagos pendientes");
            contenido.add(kpiActivos, "kpi");
            contenido.add(kpiPendientes, "kpi");
            contenido.add(kpiMorosos, "kpi");
        }
        if (caja) {
            kpiCaja = new Bento.Kpi("caja", "Saldo en Caja Chica", Bento.DORADO_OSC, Bento.DORADO_SUAVE,
                    () -> Ventanas.abrirModulo("caja"), "Abrir Caja Chica y Finanzas");
            contenido.add(kpiCaja, "kpi");
        }

        if (mat) {
            contenido.add(new Bento.Pildora("Nueva matrícula", "mas", true,
                    () -> Ventanas.abrirModulo("mat"), "Registrar una nueva matrícula"), "pildora");
        }
        if (asis) {
            contenido.add(new Bento.Pildora("Tomar asistencia", "asistencia", false,
                    () -> Ventanas.abrirModulo("asis"), "Abrir la toma de asistencias"), "pildora");
        }
        if (caja) {
            contenido.add(new Bento.Pildora("Registrar movimiento", "caja", false,
                    () -> Ventanas.abrirModulo("caja"), "Registrar un ingreso o egreso en Caja Chica"), "pildora");
        }
        if (Permisos.puedeAbrir("kits")) {
            contenido.add(new Bento.Pildora("Venta de kit", "indumentaria", false,
                    () -> Ventanas.abrirModulo("kits"), "Abrir Ventas de Indumentaria"), "pildora");
        }
        if (dir) {
            contenido.add(new Bento.Pildora("Directorio", "directorio", false,
                    () -> Ventanas.abrirModulo("dir"), "Abrir el directorio de alumnos"), "pildora");
        }

        if (asis) {
            panelClases = new Bento.PanelClases();
            contenido.add(panelClases, "izquierda");
        }
        if (dir) {
            panelAtencion = new Bento.PanelLista("Requiere atención", "alerta", Bento.AMBAR, Bento.AMBAR_SUAVE,
                    56, true, "Todo al día", "No hay morosos, fichas pendientes ni contratos por vencer.");
            contenido.add(panelAtencion, "derechaArriba");
        }
        if (caja || mat) {
            panelActividad = new Bento.PanelLista("Actividad reciente", "reloj", Bento.VERDE, Bento.VERDE_SUAVE,
                    38, false, "Sin actividad reciente", "Los movimientos y matrículas aparecerán aquí.");
            contenido.add(panelActividad, "derechaAbajo");
        }
    }

    /** Marco.instalar aplica el estilo de formularios a todo el árbol; aquí se restablece lo que no corresponde. */
    private void afinarEstilo() {
        scroll.setBorder(null);
        scroll.setOpaque(false);
        // Transparente para que se vea el lienzo; sin blit para que no queden restos al desplazar.
        scroll.getViewport().setOpaque(false);
        scroll.getViewport().setScrollMode(javax.swing.JViewport.SIMPLE_SCROLL_MODE);
        // Estilo.aplicar pinta una línea verde gruesa bajo la cabecera: aquí es un filo dorado suave.
        pnlCabecera.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(200, 155, 60, 150)));
        Tema.scrollbars(scroll);
    }

    /** Ajusta la ventana a la pantalla disponible (laptop 1366x768 o escritorio 1920x1080) sin salirse de ella. */
    private void ajustarVentana() {
        Rectangle util = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setMinimumSize(new Dimension(Math.min(1100, util.width), Math.min(680, util.height)));
        setSize(Math.min(util.width, 1500), Math.min(util.height, 860));
        setLocationRelativeTo(null);
    }

    /** Las clases "en curso / próxima" y el saludo cambian con la hora: se recalculan cada 30 segundos. */
    private void iniciarReloj() {
        relojMinuto = new Timer(30_000, e -> refrescar());
        relojMinuto.setRepeats(true);
        relojMinuto.start();
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                relojMinuto.stop();
            }
        });
    }

    private void btnSalirActionPerformed(java.awt.event.ActionEvent evt) {
        Ventanas.cerrarSesion();
    }

    // ------------------------------------------------------------------ datos

    /** Recalcula todo cada vez que cambian los datos (matrículas, pagos, horarios, sincronización...). */
    private void refrescar() {
        int activos = 0;
        int pendientes = 0;
        int morosos = 0;
        double deuda = 0;
        Map<String, Integer> faltantes = new LinkedHashMap<String, Integer>();
        for (Alumno a : DatosCompartidos.ALUMNOS) {
            boolean activo = Alumno.ESTADO_ACTIVO.equals(a.getEstado());
            if (activo) {
                activos++;
            }
            if (a.isIncompleto()) {
                pendientes++;
                for (String f : a.getFaltantes()) {
                    faltantes.merge(f, 1, Integer::sum);
                }
            }
            if (activo && a.isMoroso()) {
                morosos++;
                deuda += a.getDeuda();
            }
        }
        double saldo = 0;
        for (MovimientoCaja m : DatosCompartidos.CAJA) {
            saldo += m.isIngreso() ? m.getMonto() : -m.getMonto();
        }

        if (kpiActivos != null) {
            kpiActivos.setDatos(String.valueOf(activos), "alumnos", Bento.VERDE, Bento.VERDE_SUAVE);
            kpiPendientes.setDatos(String.valueOf(pendientes), pendientes > 0 ? "alerta" : "ok",
                    pendientes > 0 ? Bento.AMBAR : Bento.VERDE, pendientes > 0 ? Bento.AMBAR_SUAVE : Bento.VERDE_SUAVE);
            kpiMorosos.setDatos(String.valueOf(morosos), morosos > 0 ? "morosos" : "ok",
                    morosos > 0 ? Bento.ROJO : Bento.VERDE, morosos > 0 ? Bento.ROJO_SUAVE : Bento.VERDE_SUAVE);
        }
        if (kpiCaja != null) {
            kpiCaja.setDatos(Formato.dinero(saldo), "caja", saldo < 0 ? Bento.ROJO : Bento.DORADO_OSC,
                    saldo < 0 ? Bento.ROJO_SUAVE : Bento.DORADO_SUAVE);
        }

        List<Bento.FilaClase> clases = clasesDeHoy();
        if (panelClases != null) {
            LocalDate hoy = LocalDate.now();
            panelClases.setDatos(clases, diaCorto(hoy), c -> Ventanas.abrirAsistencia(c.sedeId, c.horarioId),
                    Permisos.puedeAbrir("horarios") ? () -> Ventanas.abrirModulo("horarios") : null);
        }
        // Contratos que vencen en 15 días o ya vencieron; solo para quien puede abrir ese módulo (Administrador).
        LocalDate hoyContratos = LocalDate.now();
        List<AutomatizacionService.AvisoContrato> contratosSedes = Permisos.puedeAbrir("sedes")
                ? AutomatizacionService.contratosDeSedesPorVencer(hoyContratos)
                : new ArrayList<AutomatizacionService.AvisoContrato>();
        List<AutomatizacionService.AvisoContrato> contratosPersonal = Permisos.puedeAbrir("personal")
                ? AutomatizacionService.contratosDePersonalPorVencer(hoyContratos)
                : new ArrayList<AutomatizacionService.AvisoContrato>();
        if (panelAtencion != null) {
            cargarAtencion(pendientes, morosos, deuda, faltantes, contratosSedes, contratosPersonal);
        }
        if (panelActividad != null) {
            cargarActividad();
        }
        cargarBienvenida(clases.size(), pendientes + morosos + contratosSedes.size() + contratosPersonal.size());
        actualizarMensajeria();
    }

    private void cargarBienvenida(int clases, int alertas) {
        LocalDateTime ahora = LocalDateTime.now();
        int hora = ahora.getHour();
        String saludo = hora < 12 ? "Buenos días" : hora < 19 ? "Buenas tardes" : "Buenas noches";
        String nombre = nombreSesion();
        String fecha = ahora.toLocalDate().format(DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM 'de' yyyy", ES));
        fecha = Character.toUpperCase(fecha.charAt(0)) + fecha.substring(1);

        List<Bento.Chip> chips = new ArrayList<Bento.Chip>();
        if (panelClases != null) {
            chips.add(new Bento.Chip(clases == 0 ? "Sin clases hoy" : clases + (clases == 1 ? " clase hoy" : " clases hoy"),
                    "calendario", Bento.VERDE, Bento.VERDE_SUAVE));
        }
        if (panelAtencion != null) {
            chips.add(alertas == 0
                    ? new Bento.Chip("Club al día", "punto", Bento.VERDE, Bento.VERDE_SUAVE)
                    : new Bento.Chip(alertas + (alertas == 1 ? " alerta activa" : " alertas activas"), "alerta",
                            Bento.AMBAR, Bento.AMBAR_SUAVE));
        }
        bienvenida.setDatos(saludo + (nombre.isEmpty() ? "" : ", " + nombre), fecha, chips);
    }

    /** Nombre del personal vinculado al correo de la sesión; si no hay, la parte local del correo. */
    private static String nombreSesion() {
        String correo = DatosCompartidos.getEmailSesion();
        if (correo.isEmpty()) {
            return "";
        }
        for (Personal p : DatosCompartidos.PERSONAL) {
            if (correo.equalsIgnoreCase(p.getCorreo()) || correo.equalsIgnoreCase(p.getUsuario())) {
                if (p.getNombre() != null && !p.getNombre().trim().isEmpty()) {
                    return p.getNombre().trim();
                }
            }
        }
        String local = correo.contains("@") ? correo.substring(0, correo.indexOf('@')) : correo;
        return local.isEmpty() ? "" : Character.toUpperCase(local.charAt(0)) + local.substring(1);
    }

    private static String diaCorto(LocalDate d) {
        String s = d.format(DateTimeFormatter.ofPattern("EEE d MMM", ES));
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    // ------------------------------------------------------------------ clases de hoy

    /** Horarios registrados cuyo texto de días incluye el día actual, ordenados por hora (las finalizadas, al final). */
    private List<Bento.FilaClase> clasesDeHoy() {
        java.time.DayOfWeek dia = LocalDate.now().getDayOfWeek();
        LocalTime ahora = LocalTime.now();
        Personal propio = null;
        if (Usuario.ROL_ENTRENADOR.equals(DatosCompartidos.getRolSesion())) {
            for (Personal p : DatosCompartidos.PERSONAL) {
                if (DatosCompartidos.getEmailSesion().equalsIgnoreCase(p.getCorreo())
                        || DatosCompartidos.getEmailSesion().equalsIgnoreCase(p.getUsuario())) {
                    propio = p;
                }
            }
        }
        List<Bento.FilaClase> filas = new ArrayList<Bento.FilaClase>();
        for (Horario h : DatosCompartidos.HORARIOS) {
            if (!h.ocurreEn(dia)) {
                continue;
            }
            // Un entrenador ve sus turnos; si no se lo puede identificar, ve todos (como en Asistencias).
            if (propio != null && (h.getProfesores() == null || !h.getProfesores().contains(propio.getId()))) {
                continue;
            }
            Bento.FilaClase f = new Bento.FilaClase();
            f.horarioId = h.getId();
            f.sedeId = h.getSedeId();
            f.inicio = h.getHoraInicio();
            f.fin = h.getHoraFin();
            f.titulo = DatosCompartidos.nombreDeporte(h.getDeporteId()) + " CAT-" + h.getCategoria();
            f.detalle = DatosCompartidos.nombreSede(h.getSedeId()) + " · " + entrenadores(h);
            LocalTime ini = hora(h.getHoraInicio());
            LocalTime fin = hora(h.getHoraFin());
            f.estado = ini == null || fin == null || ahora.isBefore(ini) ? Bento.FilaClase.PROXIMA
                    : ahora.isBefore(fin) ? Bento.FilaClase.EN_CURSO : Bento.FilaClase.FINALIZADA;
            filas.add(f);
        }
        filas.sort(Comparator.<Bento.FilaClase>comparingInt(f -> f.estado == Bento.FilaClase.FINALIZADA ? 1 : 0)
                .thenComparing(f -> f.inicio == null ? "" : f.inicio)
                .thenComparing(f -> f.titulo));
        return filas;
    }

    private static String entrenadores(Horario h) {
        List<String> ids = h.getProfesores();
        if (ids == null || ids.isEmpty()) {
            return "Sin entrenador asignado";
        }
        String primero = DatosCompartidos.nombrePersonal(ids.get(0));
        return primero + (ids.size() > 1 ? " +" + (ids.size() - 1) : "");
    }

    private static LocalTime hora(String hhmm) {
        try {
            String[] p = hhmm.trim().split(":");
            return LocalTime.of(Integer.parseInt(p[0]), Integer.parseInt(p[1]));
        } catch (RuntimeException ex) {
            return null;
        }
    }

    // ------------------------------------------------------------------ requiere atención

    private void cargarAtencion(int pendientes, int morosos, double deuda, Map<String, Integer> faltantes,
            List<AutomatizacionService.AvisoContrato> contratosSedes,
            List<AutomatizacionService.AvisoContrato> contratosPersonal) {
        List<Bento.Item> items = new ArrayList<Bento.Item>();
        if (morosos > 0) {
            Bento.Item it = new Bento.Item();
            it.icono = "morosos";
            it.fg = Bento.ROJO;
            it.bg = Bento.ROJO_SUAVE;
            it.titulo = morosos + (morosos == 1 ? " alumno moroso" : " alumnos morosos");
            it.detalle = "Deuda pendiente: " + Formato.dinero(deuda);
            it.accion = () -> Ventanas.abrirDirectorio("Activo", "Moroso");
            it.tip = "Ver los alumnos morosos en el directorio";
            items.add(it);
        }
        if (pendientes > 0) {
            Bento.Item it = new Bento.Item();
            it.icono = "alerta";
            it.fg = Bento.AMBAR;
            it.bg = Bento.AMBAR_SUAVE;
            it.titulo = pendientes + (pendientes == 1 ? " ficha con datos incompletos" : " fichas con datos incompletos");
            it.detalle = resumenFaltantes(faltantes);
            it.accion = () -> Ventanas.abrirDirectorio("Incompleto", null);
            it.tip = "Ver las fichas incompletas en el directorio";
            items.add(it);
        }
        if (!contratosSedes.isEmpty()) {
            items.add(avisoContratos(contratosSedes, "contrato de sede", "contratos de sedes", "sedes",
                    "Abrir Sedes para renovar los contratos de alquiler"));
        }
        if (!contratosPersonal.isEmpty()) {
            items.add(avisoContratos(contratosPersonal, "contrato del personal", "contratos del personal",
                    "personal", "Abrir Personal para renovar los contratos"));
        }
        int total = items.size();
        panelAtencion.setDatos(items,
                total == 0 ? "Al día" : total + (total == 1 ? " aviso" : " avisos"),
                total == 0 ? Bento.VERDE : Bento.AMBAR, total == 0 ? Bento.VERDE_SUAVE : Bento.AMBAR_SUAVE,
                "Directorio", () -> Ventanas.abrirModulo("dir"));
    }

    /**
     * Fila de contratos por vencer (dorado suave). Un solo aviso por módulo: el título cuenta los contratos, el
     * detalle nombra los más urgentes y el clic abre el módulo ({@code sedes} o {@code personal}).
     */
    private static Bento.Item avisoContratos(List<AutomatizacionService.AvisoContrato> avisos, String singular,
            String plural, String modulo, String tip) {
        int vencidos = 0;
        StringBuilder detalle = new StringBuilder();
        for (int i = 0; i < avisos.size(); i++) {
            AutomatizacionService.AvisoContrato a = avisos.get(i);
            vencidos += a.isVencido() ? 1 : 0;
            if (i < 2) {
                detalle.append(i == 0 ? "" : "  ·  ").append(a.getEtiqueta());
            }
        }
        if (avisos.size() > 2) {
            detalle.append("  ·  +").append(avisos.size() - 2);
        }
        int n = avisos.size();
        Bento.Item it = new Bento.Item();
        it.icono = modulo;
        it.fg = Bento.DORADO_OSC;
        it.bg = Bento.DORADO_SUAVE;
        it.titulo = n + " " + (n == 1 ? singular : plural)
                + (vencidos == n ? (n == 1 ? " vencido" : " vencidos")
                        : vencidos == 0 ? " por vencer" : " por vencer o vencidos");
        it.detalle = detalle.toString();
        // Insignia con el caso más urgente (la lista llega ordenada): "Vencido", "Hoy" o "12 d".
        long urgente = avisos.get(0).getDias();
        it.derecha = urgente < 0 ? "Vencido" : urgente == 0 ? "Hoy" : urgente + " d";
        it.colorDerecha = Bento.DORADO_OSC;
        it.accion = () -> Ventanas.abrirModulo(modulo);
        it.tip = tip;
        return it;
    }

    /** "Falta: DNI (3), Foto (2)": los dos datos que más faltan. */
    private static String resumenFaltantes(Map<String, Integer> faltantes) {
        List<Map.Entry<String, Integer>> orden = new ArrayList<Map.Entry<String, Integer>>(faltantes.entrySet());
        orden.sort((a, b) -> b.getValue() - a.getValue());
        StringBuilder sb = new StringBuilder("Falta: ");
        for (int i = 0; i < Math.min(3, orden.size()); i++) {
            sb.append(i == 0 ? "" : ", ").append(orden.get(i).getKey()).append(" (").append(orden.get(i).getValue())
                    .append(')');
        }
        return sb.toString();
    }

    // ------------------------------------------------------------------ actividad reciente

    private static final class Evento {
        LocalDate fecha;
        long orden;
        Bento.Item item;
    }

    /** Últimos movimientos de caja y matrículas; una matrícula ya cobrada en caja no se repite. */
    private void cargarActividad() {
        boolean verCaja = Permisos.puedeAbrir("caja");
        boolean verMat = Permisos.puedeAbrir("mat");
        LocalDate hoy = LocalDate.now();
        List<Evento> eventos = new ArrayList<Evento>();

        List<MovimientoCaja> caja = DatosCompartidos.CAJA;
        if (verCaja) {
            // La lista llega ordenada por id: lo último agregado es lo más reciente.
            for (int i = caja.size() - 1; i >= 0 && i >= caja.size() - 40; i--) {
                MovimientoCaja m = caja.get(i);
                if (m.getFecha() == null) {
                    continue;
                }
                Evento e = new Evento();
                e.fecha = m.getFecha();
                e.orden = 1_000_000L + i;
                Bento.Item it = new Bento.Item();
                boolean ing = m.isIngreso();
                it.icono = ing ? "ingreso" : "egreso";
                it.fg = ing ? Bento.VERDE : Bento.ROJO;
                it.bg = ing ? Bento.VERDE_SUAVE : Bento.ROJO_SUAVE;
                it.titulo = vacio(m.getConcepto()) ? (ing ? "Ingreso" : "Egreso") : m.getConcepto();
                it.detalle = cuando(m.getFecha(), hoy) + " · "
                        + (vacio(m.getDetalle()) ? DatosCompartidos.nombreSede(m.getSedeId()) : m.getDetalle());
                it.derecha = (ing ? "+" : "-") + Formato.dinero(Math.abs(m.getMonto()));
                it.colorDerecha = ing ? Bento.VERDE : Bento.ROJO;
                it.accion = () -> Ventanas.abrirModulo("caja");
                it.tip = "Abrir Caja Chica y Finanzas";
                e.item = it;
                eventos.add(e);
            }
        }
        if (verMat) {
            List<Alumno> recientes = new ArrayList<Alumno>();
            List<Alumno> todos = DatosCompartidos.ALUMNOS;
            for (int i = todos.size() - 1; i >= 0 && recientes.size() < 8; i--) {
                if (todos.get(i).getFechaRegistro() != null) {
                    recientes.add(todos.get(i));
                }
            }
            for (int i = 0; i < recientes.size(); i++) {
                Alumno a = recientes.get(i);
                if (verCaja && cobradaEnCaja(a, caja)) {
                    continue;
                }
                Evento e = new Evento();
                e.fecha = a.getFechaRegistro();
                e.orden = i == 0 ? 999_999L : 999_999L - i;
                Bento.Item it = new Bento.Item();
                it.icono = "matricula";
                it.fg = Bento.VERDE;
                it.bg = Bento.VERDE_SUAVE;
                it.titulo = "Matrícula · " + a.getNombreCompleto();
                it.detalle = cuando(a.getFechaRegistro(), hoy) + " · " + DatosCompartidos.nombreSede(a.getSedeId());
                final String id = a.getId();
                it.accion = () -> Ventanas.abrirMatricula(id);
                it.tip = "Abrir la ficha del alumno";
                e.item = it;
                eventos.add(e);
            }
        }
        eventos.sort((a, b) -> {
            int c = b.fecha.compareTo(a.fecha);
            return c != 0 ? c : Long.compare(b.orden, a.orden);
        });
        List<Bento.Item> items = new ArrayList<Bento.Item>();
        for (int i = 0; i < Math.min(MAX_ACTIVIDAD, eventos.size()); i++) {
            items.add(eventos.get(i).item);
        }
        panelActividad.setDatos(items, null, Bento.VERDE, Bento.VERDE_SUAVE,
                verCaja ? "Caja" : null, verCaja ? () -> Ventanas.abrirModulo("caja") : null);
    }

    private static boolean cobradaEnCaja(Alumno a, List<MovimientoCaja> caja) {
        for (MovimientoCaja m : caja) {
            if (m.getDetalle() != null && m.getDetalle().startsWith(a.getId())) {
                return true;
            }
        }
        return false;
    }

    private static boolean vacio(String s) {
        return s == null || s.trim().isEmpty();
    }

    /** "Hoy", "Ayer" o "9 dic". */
    private static String cuando(LocalDate f, LocalDate hoy) {
        if (f.equals(hoy)) {
            return "Hoy";
        }
        if (f.equals(hoy.minusDays(1))) {
            return "Ayer";
        }
        String s = f.format(DateTimeFormatter.ofPattern(f.getYear() == hoy.getYear() ? "d MMM" : "d MMM yyyy", ES));
        return s.replace(".", "");
    }

    private javax.swing.JButton btnSalir;
    private javax.swing.JPanel pnlSincronizacion;
    private javax.swing.JPanel fondo;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblUsuario;
    private javax.swing.JPanel pnlCabecera;
    private Bento.Contenido contenido;
    private JScrollPane scroll;
}
