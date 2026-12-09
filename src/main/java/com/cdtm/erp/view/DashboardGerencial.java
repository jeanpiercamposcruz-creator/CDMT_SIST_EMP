package com.cdtm.erp.view;

import com.cdtm.erp.model.Alumno;
import com.cdtm.erp.model.MovimientoCaja;
import com.cdtm.erp.model.Personal;
import com.cdtm.erp.model.Sede;
import com.cdtm.erp.service.DatosCompartidos;
import com.cdtm.erp.util.Combos;
import com.cdtm.erp.util.Estilo;
import com.cdtm.erp.util.Finanzas;
import com.cdtm.erp.util.Formato;
import com.cdtm.erp.util.GraficosGerencial;
import com.cdtm.erp.util.Marco;
import com.cdtm.erp.util.ModeloSoloLectura;
import com.cdtm.erp.util.Opcion;
import com.cdtm.erp.util.Tema;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GraphicsEnvironment;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.geom.RoundRectangle2D;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;

/**
 * Dashboard gerencial con el tema Bento cálido ({@link Tema}): lienzo {@code #F3F0E8}, cabecera blanca unificada y panel
 * lateral, tarjetas marfil {@code #FAF9F5} (arc 20, borde {@code #E2DDD2}) y visualización de datos dibujada con
 * {@code Graphics2D} ({@link GraficosGerencial}). Estructura: KPI con sparklines, balance por sede junto al arco de
 * categorías y dos gráficos mensuales, todo dentro de un {@link JScrollPane} vertical para laptops de 1366×768.
 * Los cálculos siguen saliendo de {@link Finanzas} y de {@link DatosCompartidos} (Supabase). Ya no es un formulario de
 * NetBeans.
 */
public class DashboardGerencial extends javax.swing.JFrame {

    private static final Locale ES = Locale.forLanguageTag("es-PE");
    private static final DateTimeFormatter FMT_LARGO = DateTimeFormatter.ofPattern("MMMM yyyy", ES);
    private static final DateTimeFormatter FMT_CORTO = DateTimeFormatter.ofPattern("MMM", ES);
    private static final Color SEPARADOR_FILA = new Color(0xEAE5DA);

    private ModeloSoloLectura modelo;
    private boolean cargando;
    /** Resumen por sede de cada mes ya calculado en este refresco (Finanzas.resumenMes recorre todos los datos). */
    private final Map<YearMonth, List<Finanzas.ResumenSede>> cache = new HashMap<>();
    private List<YearMonth> ultimosSeis = new ArrayList<>();

    public DashboardGerencial() {
        initComponents();
        modelo = new ModeloSoloLectura("Sede", "Ingresos", "Alquiler", "Planilla", "Kits/Otros", "Utilidad Neta",
                "Rendimiento");
        tblBalance.setModel(modelo);
        java.util.List<Opcion> opc = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            YearMonth m = YearMonth.now().minusMonths(i);
            opc.add(new Opcion(m.toString(), mayuscula(m.format(FMT_LARGO))));
        }
        Combos.llenar(cmbMes, opc, YearMonth.now().toString());
        Marco.instalar(this, btnMenu, btnSalir, lblLogo, lblUsuario, this::refrescar);
        // Marco.instalar aplica el estilo antiguo a todo el árbol: aquí se impone la paleta cálida.
        Tema.pulir(getContentPane());
        configurarTabla();
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setOpaque(false);
        scroll.setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        grafUtilidad.setAlElegir(i -> {
            if (i >= 0 && i < ultimosSeis.size()) {
                seleccionarMes(ultimosSeis.get(i));
            }
        });
        // la ventana cabe en una laptop de 1366x768 (el resto se recorre con el scroll) y crece en Full HD
        Rectangle pantalla = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setSize(Math.min(1320, pantalla.width), Math.min(880, pantalla.height));
        setLocationRelativeTo(null);
        refrescar();
    }

    // ------------------------------------------------------------------ construcción

    private void initComponents() {
        fondo = Tema.lienzo();
        fondo.setName("fondo");

        lblLogo = new JLabel();
        lblLogo.setName("lblLogo");
        lblLogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/logo_cabecera.png")));
        lblUsuario = new JLabel("usuario · ADM");
        lblUsuario.setName("lblUsuario");
        lblUsuario.setHorizontalAlignment(SwingConstants.RIGHT);
        btnSalir = Tema.botonContorno("Salir", Tema.VERDE);
        btnSalir.setName("btnSalir");
        btnSalir.addActionListener(this::btnSalirActionPerformed);
        btnMenu = Tema.botonContorno("← Menú", Tema.VERDE);
        btnMenu.setName("btnMenu");
        btnMenu.addActionListener(this::btnMenuActionPerformed);
        pnlCabecera = Tema.cabecera(lblLogo, lblUsuario, btnMenu, btnSalir);

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        setTitle("ERP · Consorcio Deportivo Madrid Trujillo — Dashboard Gerencial");
        setMinimumSize(new Dimension(1100, 680));

        // ---- encabezado: título + subtítulo, selector redondeado de mes y píldora con la fórmula
        lblTitulo = Tema.titulo("Dashboard Gerencial", "dashboard");
        lblTitulo.setName("lblTitulo");
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblSubtitulo = new JLabel("Métricas clave y balance financiero del club");
        lblSubtitulo.setName("lblSubtituloTema");
        lblSubtitulo.setFont(Estilo.normal(13f));
        lblSubtitulo.putClientProperty("tema.fuente", Estilo.normal(13f));
        lblSubtitulo.setForeground(Tema.TEXTO_SUAVE);
        lblSubtitulo.setBorder(BorderFactory.createEmptyBorder(2, 38, 0, 0));
        lblSubtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel titulos = new JPanel();
        titulos.setOpaque(false);
        titulos.setLayout(new BoxLayout(titulos, BoxLayout.Y_AXIS));
        titulos.add(lblTitulo);
        titulos.add(lblSubtitulo);

        lblEtMes = Tema.etiqueta("Mes a analizar:");
        lblEtMes.setFont(Estilo.negrita(12.5f));
        lblEtMes.putClientProperty("tema.fuente", Estilo.negrita(12.5f));
        cmbMes = new javax.swing.JComboBox<>();
        cmbMes.setName("cmbMes");
        cmbMes.setPreferredSize(new Dimension(190, 34));
        cmbMes.addActionListener(this::cmbMesActionPerformed);
        JPanel selector = new Tema.Tarjeta(new FlowLayout(FlowLayout.LEFT, 10, 0), 50);
        selector.setName("selectorMes");
        selector.setBorder(BorderFactory.createEmptyBorder(7, 20, 9, 8));
        selector.add(lblEtMes);
        selector.add(cmbMes);
        JPanel ladoSelector = new JPanel(new GridBagLayout());
        ladoSelector.setOpaque(false);
        ladoSelector.add(selector);

        JPanel encabezado = new JPanel(new BorderLayout(16, 0));
        encabezado.setOpaque(false);
        encabezado.add(titulos, BorderLayout.CENTER);
        encabezado.add(ladoSelector, BorderLayout.EAST);

        lblFormula = new Tema.PildoraLabel("Utilidad neta = Ingresos - Alquileres - Planilla - Costo de kits - Otros egresos",
                Tema.CREMA, Tema.TEXTO_CREMA);
        lblFormula.setName("lblFormula");
        lblFormula.setFont(Estilo.normal(12.5f));
        lblFormula.putClientProperty("tema.fuente", Estilo.normal(12.5f));
        JPanel filaFormula = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        filaFormula.setOpaque(false);
        filaFormula.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        filaFormula.add(lblFormula);

        JPanel norte = new JPanel(new BorderLayout());
        norte.setOpaque(false);
        norte.setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0));
        norte.add(encabezado, BorderLayout.CENTER);
        norte.add(filaFormula, BorderLayout.SOUTH);

        // ---- fila 1: cuatro KPI con sparkline
        kpiIngresos = new GraficosGerencial.Kpi("Ingresos totales", "ingreso");
        kpiAlquileres = new GraficosGerencial.Kpi("Alquileres y sedes", "sedes");
        kpiPlanilla = new GraficosGerencial.Kpi("Planillas y personal", "personal");
        kpiUtilidad = new GraficosGerencial.Kpi("Utilidad neta total", "caja");
        JPanel filaKpi = new JPanel(new GridLayout(1, 4, 14, 0));
        filaKpi.setOpaque(false);
        filaKpi.add(kpiIngresos);
        filaKpi.add(kpiAlquileres);
        filaKpi.add(kpiPlanilla);
        filaKpi.add(kpiUtilidad);

        // ---- fila 2: balance por sede (~62 %) y arco de categorías (~38 %)
        tblBalance = new JTable();
        tblBalance.setName("tblBalance");
        scrBalance = new JScrollPane(tblBalance, JScrollPane.VERTICAL_SCROLLBAR_NEVER,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        lblMesBalance = new Tema.PildoraLabel("", Tema.ARENA, Tema.TEXTO_SUAVE);
        lblNegTotal = new Tema.PildoraLabel("Utilidad neta total del mes: S/ 0.00", Tema.MENTA, Tema.VERDE_OSC);
        lblNegTotal.setName("lblNegTotal");
        JPanel pieBalance = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        pieBalance.setOpaque(false);
        pieBalance.add(lblNegTotal);
        cardBalance = new Tema.Tarjeta(new BorderLayout(0, 8)) {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(496, super.getPreferredSize().height);
            }
        };
        cardBalance.setName("cardBalance");
        cardBalance.add(Tema.barraSeccion("Balance de utilidad por sede", lblMesBalance), BorderLayout.NORTH);
        cardBalance.add(scrBalance, BorderLayout.CENTER);
        cardBalance.add(pieBalance, BorderLayout.SOUTH);

        arcoCategorias = new GraficosGerencial.Categorias();
        arcoCategorias.setPreferredSize(new Dimension(304, 330));

        JPanel fila2 = new JPanel(new GridBagLayout());
        fila2.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;
        c.gridy = 0;
        c.gridx = 0;
        c.weightx = 0.62;
        fila2.add(cardBalance, c);
        c.gridx = 1;
        c.weightx = 0.38;
        c.insets = new Insets(0, 14, 0, 0);
        fila2.add(arcoCategorias, c);

        // ---- fila 3: gráficos mensuales
        grafUtilidad = new GraficosGerencial.UtilidadPorMes();
        grafMatriculas = new GraficosGerencial.MatriculasPorMes();
        JPanel fila3 = new JPanel(new GridLayout(1, 2, 14, 0));
        fila3.setOpaque(false);
        fila3.add(grafUtilidad);
        fila3.add(grafMatriculas);

        // ---- hoja: las tres filas reparten la altura sobrante cuando la ventana es alta (Full HD)
        JPanel hoja = new JPanel(new GridBagLayout());
        hoja.setOpaque(false);
        GridBagConstraints h = new GridBagConstraints();
        h.gridx = 0;
        h.weightx = 1;
        h.fill = GridBagConstraints.BOTH;
        h.gridy = 0;
        h.weighty = 0;
        h.insets = new Insets(0, 0, 14, 0);
        hoja.add(filaKpi, h);
        h.gridy = 1;
        h.weighty = 0.55;
        hoja.add(fila2, h);
        h.gridy = 2;
        h.weighty = 0.45;
        h.insets = new Insets(0, 0, 0, 0);
        hoja.add(fila3, h);

        // scroll vertical transparente (unitIncrement 16) con 20 px libres al pie
        scroll = Tema.envolverEnScroll(hoja);
        scroll.setPreferredSize(new Dimension(1100, 620));

        pnlContenido = new JPanel(new BorderLayout(0, 12));
        pnlContenido.setName("pnlContenido");
        pnlContenido.setOpaque(false);
        pnlContenido.setBorder(BorderFactory.createEmptyBorder(14, 22, 0, 22));
        pnlContenido.add(norte, BorderLayout.NORTH);
        pnlContenido.add(scroll, BorderLayout.CENTER);

        fondo.add(pnlCabecera, BorderLayout.NORTH);
        fondo.add(pnlContenido, BorderLayout.CENTER);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(fondo, BorderLayout.CENTER);
    }

    /** Tabla aireada: filas de 38 px, encabezado claro, separadores finos (#EAE5DA) y barra de rendimiento. */
    private void configurarTabla() {
        Tema.tabla(tblBalance, 38);
        tblBalance.setGridColor(SEPARADOR_FILA);
        tblBalance.setRowSelectionAllowed(false);
        tblBalance.setFocusable(false);
        tblBalance.getTableHeader().setDefaultRenderer(new EncabezadoBalance());
        tblBalance.getTableHeader().setPreferredSize(new Dimension(0, 38));
        Estilo.anchos(tblBalance, 130, 92, 86, 84, 90, 104, 150);
        // la suma de mínimos cabe en la tarjeta izquierda de una ventana de 1100 px (≈ 560 px útiles)
        int[] minimos = {96, 64, 64, 62, 72, 88, 100};
        for (int i = 0; i < minimos.length; i++) {
            tblBalance.getColumnModel().getColumn(i).setMinWidth(minimos[i]);
        }
        tblBalance.getColumnModel().getColumn(0).setCellRenderer(new CeldaBalance(CeldaBalance.SEDE));
        for (int i = 1; i <= 4; i++) {
            tblBalance.getColumnModel().getColumn(i).setCellRenderer(new CeldaBalance(CeldaBalance.CIFRA));
        }
        tblBalance.getColumnModel().getColumn(5).setCellRenderer(new CeldaBalance(CeldaBalance.UTILIDAD));
        tblBalance.getColumnModel().getColumn(6).setCellRenderer(new BarraRendimiento());
        scrBalance.setViewportBorder(null);
    }

    private void btnSalirActionPerformed(java.awt.event.ActionEvent evt) {
        Ventanas.cerrarSesion();
    }

    private void btnMenuActionPerformed(java.awt.event.ActionEvent evt) {
        Ventanas.volverAlMenu(this);
    }

    private void cmbMesActionPerformed(java.awt.event.ActionEvent evt) {
        if (!cargando) {
            refrescar();
        }
    }

    // ------------------------------------------------------------------ datos

    private static String mayuscula(String t) {
        return t.isEmpty() ? t : Character.toUpperCase(t.charAt(0)) + t.substring(1);
    }

    private static String etiquetaCorta(YearMonth m) {
        return mayuscula(m.format(FMT_CORTO).replace(".", ""));
    }

    private static String dinero(double v) {
        return v < -0.005 ? "-" + Formato.dinero(-v) : Formato.dinero(Math.abs(v));
    }

    private void seleccionarMes(YearMonth m) {
        for (int k = 0; k < cmbMes.getItemCount(); k++) {
            if (cmbMes.getItemAt(k).clave.equals(m.toString())) {
                cmbMes.setSelectedIndex(k);
                return;
            }
        }
    }

    private List<Finanzas.ResumenSede> resumen(YearMonth m) {
        List<Finanzas.ResumenSede> r = cache.get(m);
        if (r == null) {
            r = Finanzas.resumenMes(m);
            cache.put(m, r);
        }
        return r;
    }

    /** {ingresos, alquiler, planilla, kits + otros egresos, utilidad neta} del mes, sumando todas las sedes. */
    private double[] totales(YearMonth m) {
        double[] t = new double[5];
        for (Finanzas.ResumenSede r : resumen(m)) {
            t[0] += r.ingresos;
            t[1] += r.alquiler;
            t[2] += r.planilla;
            t[3] += r.costoKits + r.otrosEgresos;
            t[4] += r.utilidad;
        }
        return t;
    }

    private void refrescar() {
        if (modelo == null || cmbMes == null || scroll == null) {
            return;
        }
        String clave = Combos.clave(cmbMes);
        if (clave == null) {
            return;
        }
        cache.clear();
        YearMonth mes = YearMonth.parse(clave);

        // ---- series de 6 meses que terminan en el mes analizado (KPI) y de los últimos 6 meses (gráficos)
        double[][] serie = new double[5][6];
        for (int k = 0; k < 6; k++) {
            double[] t = totales(mes.minusMonths(5 - k));
            for (int j = 0; j < 5; j++) {
                serie[j][k] = t[j];
            }
        }
        double[] actual = totales(mes);

        actualizarKpi(mes, actual, serie);
        actualizarTabla(mes);
        actualizarCategorias();
        actualizarGraficos(mes);
    }

    private void actualizarKpi(YearMonth mes, double[] actual, double[][] serie) {
        // Ingresos: variación frente al mes anterior o, sin mes anterior, número de movimientos
        double ing = actual[0];
        double prev = serie[0][4];
        String pil;
        String corta;
        Color fondoP;
        Color fgP;
        int flecha;
        if (prev > 0.005) {
            double v = (ing - prev) / prev * 100;
            flecha = v >= 0.05 ? 1 : v <= -0.05 ? -1 : 0;
            String n = String.format(Locale.US, "%.1f%%", Math.abs(v));
            pil = n + " vs mes anterior";
            corta = n;
            fondoP = flecha < 0 ? Tema.CORAL : Tema.MENTA;
            fgP = flecha < 0 ? Tema.TEXTO_CORAL : Tema.VERDE;
        } else {
            int mov = 0;
            for (MovimientoCaja m : DatosCompartidos.CAJA) {
                if (m.isIngreso() && Finanzas.enMes(m.getFecha(), mes)) {
                    mov++;
                }
            }
            flecha = 0;
            pil = mov + (mov == 1 ? " movimiento" : " movimientos");
            corta = mov + " mov.";
            fondoP = Tema.MENTA;
            fgP = Tema.VERDE;
        }
        kpiIngresos.setDatos("ingreso", Tema.MENTA, Tema.VERDE, dinero(ing), Tema.TEXTO, pil, corta, fondoP, fgP, flecha,
                serie[0], Tema.VERDE);

        int activas = 0;
        for (Sede s : DatosCompartidos.SEDES) {
            if (s.isActiva()) {
                activas++;
            }
        }
        kpiAlquileres.setDatos("sedes", Tema.AZUL_SUAVE, Tema.TEXTO_AZUL, dinero(actual[1]), Tema.TEXTO,
                activas + (activas == 1 ? " sede activa" : " sedes activas"), activas + (activas == 1 ? " sede" : " sedes"),
                Tema.AZUL_SUAVE, Tema.TEXTO_AZUL, 0, serie[1], GraficosGerencial.AZUL);

        int entrenadores = 0;
        for (Personal p : DatosCompartidos.PERSONAL) {
            if (p.isActivo() && Personal.ROL_ENT.equals(p.getRol())) {
                entrenadores++;
            }
        }
        kpiPlanilla.setDatos("personal", Tema.CREMA, Tema.DORADO_OSC, dinero(actual[2]), Tema.TEXTO,
                entrenadores + (entrenadores == 1 ? " entrenador" : " entrenadores"), entrenadores + " entren.",
                Tema.CREMA, Tema.DORADO_OSC, 0, serie[2], Tema.DORADO);

        double util = actual[4];
        boolean pierde = util < -0.005;
        String pu;
        String pc;
        int fl;
        if (ing > 0.005) {
            double margen = util / ing * 100;
            String n = String.format(Locale.US, "%.1f%%", Math.abs(margen));
            pu = (margen < 0 ? "Margen -" : "Margen ") + n;
            pc = (margen < 0 ? "-" : "") + n;
            fl = pierde ? -1 : 1;
        } else {
            pu = "Sin ingresos";
            pc = "Sin ingresos";
            fl = 0;
        }
        Color suave = pierde ? Tema.CORAL : Tema.MENTA;
        Color fuerte = pierde ? Tema.TEXTO_CORAL : Tema.VERDE;
        kpiUtilidad.setDatos(pierde ? "egreso" : "ingreso", suave, fuerte, dinero(util), fuerte, pu, pc,
                fl == 0 ? Tema.ARENA : suave, fl == 0 ? Tema.TEXTO_SUAVE : fuerte, fl, serie[4], fuerte);
    }

    private void actualizarTabla(YearMonth mes) {
        List<Finanzas.ResumenSede> rs = resumen(mes);
        List<Object[]> filas = new ArrayList<>();
        double total = 0;
        for (Finanzas.ResumenSede r : rs) {
            total += r.utilidad;
            filas.add(new Object[] {
                r.sede.getNombre(),
                Double.valueOf(r.ingresos),
                Double.valueOf(r.alquiler),
                Double.valueOf(r.planilla),
                Double.valueOf(r.costoKits + r.otrosEgresos),
                Double.valueOf(r.utilidad),
                r.ingresos > 0.005 ? Double.valueOf(r.utilidad / r.ingresos) : null
            });
        }
        modelo.setFilas(filas);
        // la tarjeta muestra todas las sedes sin scroll propio: el scroll del dashboard absorbe la altura
        int alto = 38 + Math.max(3, filas.size()) * 38 + 2;
        scrBalance.setPreferredSize(new Dimension(10, alto));
        scrBalance.setMinimumSize(new Dimension(10, alto));
        cardBalance.revalidate();
        lblMesBalance.setText(mayuscula(mes.format(FMT_LARGO)));
        boolean pierde = total < -0.005;
        lblNegTotal.setEstilo("Utilidad neta total del mes: " + dinero(total), pierde ? Tema.CORAL : Tema.MENTA,
                pierde ? Tema.TEXTO_CORAL : Tema.VERDE_OSC);
    }

    private void actualizarCategorias() {
        int total = DatosCompartidos.ALUMNOS.size();
        int alDia = 0;
        Map<String, Integer> porDeporte = new LinkedHashMap<>();
        for (Alumno a : DatosCompartidos.ALUMNOS) {
            if (Alumno.ESTADO_ACTIVO.equals(a.getEstado())) {
                if (!a.isMoroso()) {
                    alDia++;
                }
                String id = a.getDeporteId() == null ? "" : a.getDeporteId();
                porDeporte.merge(id, 1, Integer::sum);
            }
        }
        List<Map.Entry<String, Integer>> orden = new ArrayList<>(porDeporte.entrySet());
        Collections.sort(orden, (x, y) -> y.getValue() - x.getValue());
        Color[] colores = {Tema.VERDE, Tema.DORADO, GraficosGerencial.SALVIA, GraficosGerencial.GRIS_ARENA};
        List<GraficosGerencial.Segmento> seg = new ArrayList<>();
        int conNombre = orden.size() > colores.length ? colores.length - 1 : orden.size();
        for (int i = 0; i < conNombre; i++) {
            Map.Entry<String, Integer> e = orden.get(i);
            String nombre = e.getKey().isEmpty() ? "Sin deporte" : DatosCompartidos.nombreDeporte(e.getKey());
            seg.add(new GraficosGerencial.Segmento(nombre, e.getValue(), colores[i]));
        }
        if (orden.size() > conNombre) {
            int resto = 0;
            for (int i = conNombre; i < orden.size(); i++) {
                resto += orden.get(i).getValue();
            }
            seg.add(new GraficosGerencial.Segmento("Otros deportes", resto, colores[colores.length - 1]));
        }
        arcoCategorias.setDatos(seg, total == 0 ? 0 : alDia / (double) total, total);
    }

    private void actualizarGraficos(YearMonth mes) {
        YearMonth hoy = YearMonth.now();
        ultimosSeis = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            ultimosSeis.add(hoy.minusMonths(i));
        }
        int n = ultimosSeis.size();
        String[] corto = new String[n];
        String[] largo = new String[n];
        double[] utilidad = new double[n];
        double[] ingresos = new double[n];
        int[] matriculas = new int[n];
        int seleccion = -1;
        for (int i = 0; i < n; i++) {
            YearMonth m = ultimosSeis.get(i);
            corto[i] = etiquetaCorta(m);
            largo[i] = mayuscula(m.format(FMT_LARGO));
            double[] t = totales(m);
            ingresos[i] = t[0];
            utilidad[i] = t[4];
            for (Alumno a : DatosCompartidos.ALUMNOS) {
                if (a.getFechaRegistro() != null && YearMonth.from(a.getFechaRegistro()).equals(m)) {
                    matriculas[i]++;
                }
            }
            if (m.equals(mes)) {
                seleccion = i;
            }
        }
        grafUtilidad.setDatos(corto, largo, utilidad, ingresos, seleccion);
        grafMatriculas.setDatos(corto, largo, matriculas, seleccion);
    }

    // ------------------------------------------------------------------ tabla: encabezado y celdas

    /** Encabezado claro: texto atenuado en negrita sobre el fondo de la tarjeta y un filo inferior sutil. */
    private static final class EncabezadoBalance extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int fila, int col) {
            super.getTableCellRendererComponent(t, v, false, false, fila, col);
            int m = t.convertColumnIndexToModel(col);
            setOpaque(true);
            setBackground(Tema.FONDO_TARJETA);
            setForeground(Tema.TEXTO_SUAVE);
            setFont(Estilo.negrita(11.5f));
            boolean cifra = m >= 1 && m <= 5;
            setHorizontalAlignment(cifra ? RIGHT : LEFT);
            setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, SEPARADOR_FILA),
                    BorderFactory.createEmptyBorder(0, m == 0 ? 16 : (cifra ? 4 : 12), 0, cifra ? 12 : 6)));
            return this;
        }
    }

    private static String dineroCelda(Object v) {
        return v instanceof Number ? dinero(((Number) v).doubleValue()) : "";
    }

    /** Celdas de texto y cifra con el aire de la tarjeta; la utilidad va en verde esmeralda o coral según el signo. */
    private static final class CeldaBalance extends DefaultTableCellRenderer {

        static final int SEDE = 0;
        static final int CIFRA = 1;
        static final int UTILIDAD = 2;
        /** Ancho de tabla desde el cual caben las cifras con el prefijo "S/". */
        static final int ANCHO_CON_MONEDA = 680;

        private final int modo;

        CeldaBalance(int modo) {
            this.modo = modo;
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int fila, int col) {
            super.getTableCellRendererComponent(t, "", false, false, fila, col);
            setOpaque(true);
            setBackground(Tema.fondoFila(t, fila, false));
            if (modo == SEDE) {
                setText(v == null ? "" : String.valueOf(v));
                setFont(Estilo.negrita(13f));
                setForeground(Tema.TEXTO);
                setHorizontalAlignment(LEFT);
                setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 6));
            } else {
                setHorizontalAlignment(RIGHT);
                setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 12));
                if (modo == UTILIDAD) {
                    boolean neg = v instanceof Number && ((Number) v).doubleValue() < -0.005;
                    setFont(Estilo.negrita(13f));
                    setForeground(neg ? Tema.TEXTO_CORAL : Tema.VERDE);
                } else {
                    setFont(Estilo.normal(12.5f));
                    setForeground(Tema.TEXTO);
                }
                // con la tabla angosta (ventana de 1100 px) se omite el prefijo "S/ " en todas las cifras, para que ninguna
                // quede recortada con "…" y la tabla se vea uniforme
                String s = dineroCelda(v);
                if (t.getWidth() < ANCHO_CON_MONEDA) {
                    s = s.replace("S/ ", "");
                }
                setText(s);
            }
            return this;
        }
    }

    /** Rendimiento = utilidad / ingresos: barra redondeada dibujada con Graphics2D y el porcentaje a la derecha. */
    private static final class BarraRendimiento extends JComponent implements TableCellRenderer {

        private Double ratio;
        private Color fondo = Tema.FONDO_TARJETA;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foco, int fila, int col) {
            ratio = v instanceof Double ? (Double) v : null;
            fondo = Tema.fondoFila(t, fila, false);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.calidad(g);
            g.setColor(fondo);
            g.fillRect(0, 0, getWidth(), getHeight());
            Font f = Estilo.negrita(12f);
            g.setFont(f);
            FontMetrics fm = g.getFontMetrics();
            int anchoTexto = 46;
            double x = 12;
            double bw = Math.max(24, getWidth() - x - 8 - anchoTexto - 6);
            double bh = 8;
            double y = (getHeight() - bh) / 2.0;
            g.setColor(new Color(0xEAE5DA));
            g.fill(new RoundRectangle2D.Double(x, y, bw, bh, bh, bh));
            String txt = "—";
            Color color = Tema.TEXTO_SUAVE;
            if (ratio != null) {
                double r = ratio;
                boolean neg = r < -0.0005;
                color = neg ? Tema.TEXTO_CORAL : Tema.VERDE;
                double mag = Math.min(1.0, Math.abs(r));
                if (mag > 0.0005) {
                    double w = Math.max(bh, mag * bw);
                    g.setColor(color);
                    g.fill(new RoundRectangle2D.Double(x, y, w, bh, bh, bh));
                }
                txt = Math.round(r * 100) + "%";
            }
            g.setColor(color);
            g.drawString(txt, (float) (x + bw + 8), (float) ((getHeight() + fm.getAscent() - fm.getDescent()) / 2.0));
            g.dispose();
        }
    }

    // Componentes
    private javax.swing.JButton btnMenu;
    private javax.swing.JButton btnSalir;
    private javax.swing.JComboBox<Opcion> cmbMes;
    private JPanel fondo;
    private JLabel lblEtMes;
    private JLabel lblFormula;
    private JLabel lblLogo;
    private JLabel lblMesBalance;
    private Tema.PildoraLabel lblNegTotal;
    private JLabel lblSubtitulo;
    private JLabel lblTitulo;
    private JLabel lblUsuario;
    private JPanel pnlCabecera;
    private JPanel pnlContenido;
    private JPanel cardBalance;
    private JScrollPane scroll;
    private JScrollPane scrBalance;
    private JTable tblBalance;
    private GraficosGerencial.Kpi kpiIngresos;
    private GraficosGerencial.Kpi kpiAlquileres;
    private GraficosGerencial.Kpi kpiPlanilla;
    private GraficosGerencial.Kpi kpiUtilidad;
    private GraficosGerencial.Categorias arcoCategorias;
    private GraficosGerencial.UtilidadPorMes grafUtilidad;
    private GraficosGerencial.MatriculasPorMes grafMatriculas;
}
