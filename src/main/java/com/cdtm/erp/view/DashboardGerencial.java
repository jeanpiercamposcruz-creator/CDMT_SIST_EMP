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
 * Los cálculos siguen saliendo de {@link Finanzas} y de {@link DatosCompartidos} (Supabase).
 *
 * <p>Formulario de NetBeans (JFrame Form): el diseño vive en {@code DashboardGerencial.form} y se ve en la pestaña
 * <b>Design</b>; {@code initComponents()} es el código generado a partir de él y no se edita a mano.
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
        // Detalles que el diseñador no puede representar: iconos SVG generados y fuentes de tamaño fraccionario.
        lblTitulo.setIcon(Tema.icono("dashboard", 26, Tema.VERDE));
        lblSubtitulo.putClientProperty("tema.fuente", Estilo.normal(13f));
        lblEtMes.setFont(Estilo.negrita(12.5f));
        lblEtMes.putClientProperty("tema.fuente", Estilo.negrita(12.5f));
        lblFormula.setFont(Estilo.normal(12.5f));
        lblFormula.putClientProperty("tema.fuente", Estilo.normal(12.5f));
        lblHBalance.setIcon(Tema.marcaSeccion(Tema.DORADO));
        lblHBalance.putClientProperty("tema.fuente", Estilo.negrita(15f));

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
        encabezado = new javax.swing.JPanel();
        titulos = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        ladoSelector = new javax.swing.JPanel();
        selector = new com.cdtm.erp.util.Tema.Tarjeta();
        lblEtMes = new javax.swing.JLabel();
        cmbMes = new javax.swing.JComboBox<>();
        filaFormula = new javax.swing.JPanel();
        lblFormula = new com.cdtm.erp.util.Tema.PildoraLabel();
        scroll = new javax.swing.JScrollPane();
        contenedor = new com.cdtm.erp.util.Tema.HojaScroll();
        hoja = new javax.swing.JPanel();
        filaKpi = new javax.swing.JPanel();
        kpiIngresos = new com.cdtm.erp.util.GraficosGerencial.Kpi();
        kpiAlquileres = new com.cdtm.erp.util.GraficosGerencial.Kpi();
        kpiPlanilla = new com.cdtm.erp.util.GraficosGerencial.Kpi();
        kpiUtilidad = new com.cdtm.erp.util.GraficosGerencial.Kpi();
        fila2 = new javax.swing.JPanel();
        cardBalance = new com.cdtm.erp.util.Tema.Tarjeta();
        barraBalance = new javax.swing.JPanel();
        lblHBalance = new javax.swing.JLabel();
        lblMesBalance = new com.cdtm.erp.util.Tema.PildoraLabel();
        scrBalance = new javax.swing.JScrollPane();
        tblBalance = new javax.swing.JTable();
        pieBalance = new javax.swing.JPanel();
        lblNegTotal = new com.cdtm.erp.util.Tema.PildoraLabel();
        arcoCategorias = new com.cdtm.erp.util.GraficosGerencial.Categorias();
        fila3 = new javax.swing.JPanel();
        grafUtilidad = new com.cdtm.erp.util.GraficosGerencial.UtilidadPorMes();
        grafMatriculas = new com.cdtm.erp.util.GraficosGerencial.MatriculasPorMes();

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        setTitle("ERP · Consorcio Deportivo Madrid Trujillo — Dashboard Gerencial");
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

        encabezado.setOpaque(false);
        encabezado.setLayout(new java.awt.BorderLayout(16, 0));

        titulos.setOpaque(false);
        titulos.setLayout(new java.awt.BorderLayout());

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(31, 42, 34));
        lblTitulo.setText("Dashboard Gerencial");
        lblTitulo.setIconTextGap(12);
        lblTitulo.setName("lblTitulo"); // NOI18N
        titulos.add(lblTitulo, java.awt.BorderLayout.NORTH);

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSubtitulo.setForeground(new java.awt.Color(107, 111, 99));
        lblSubtitulo.setText("Métricas clave y balance financiero del club");
        lblSubtitulo.setBorder(javax.swing.BorderFactory.createEmptyBorder(2, 38, 0, 0));
        lblSubtitulo.setName("lblSubtituloTema"); // NOI18N
        titulos.add(lblSubtitulo, java.awt.BorderLayout.CENTER);

        encabezado.add(titulos, java.awt.BorderLayout.CENTER);

        ladoSelector.setOpaque(false);
        ladoSelector.setLayout(new java.awt.GridBagLayout());

        selector.setArc(50);
        selector.setBorder(javax.swing.BorderFactory.createEmptyBorder(7, 20, 9, 8));
        selector.setName("selectorMes"); // NOI18N
        selector.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

        lblEtMes.setForeground(new java.awt.Color(107, 111, 99));
        lblEtMes.setText("Mes a analizar:");
        lblEtMes.setName("lblEtTema"); // NOI18N
        selector.add(lblEtMes);

        cmbMes.setName("cmbMes"); // NOI18N
        cmbMes.setPreferredSize(new java.awt.Dimension(190, 34));
        cmbMes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbMesActionPerformed(evt);
            }
        });
        selector.add(cmbMes);

        ladoSelector.add(selector, new java.awt.GridBagConstraints());

        encabezado.add(ladoSelector, java.awt.BorderLayout.EAST);

        norte.add(encabezado, java.awt.BorderLayout.CENTER);

        filaFormula.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 0, 0, 0));
        filaFormula.setOpaque(false);
        filaFormula.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));

        lblFormula.setForeground(new java.awt.Color(138, 95, 12));
        lblFormula.setText("Utilidad neta = Ingresos - Alquileres - Planilla - Costo de kits - Otros egresos");
        lblFormula.setFondo(new java.awt.Color(247, 238, 215));
        lblFormula.setName("lblFormula"); // NOI18N
        filaFormula.add(lblFormula);

        norte.add(filaFormula, java.awt.BorderLayout.SOUTH);

        pnlContenido.add(norte, java.awt.BorderLayout.NORTH);

        scroll.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scroll.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setOpaque(false);
        scroll.setPreferredSize(new java.awt.Dimension(1100, 620));

        contenedor.setLayout(new java.awt.BorderLayout());

        hoja.setOpaque(false);
        hoja.setLayout(new java.awt.GridBagLayout());

        filaKpi.setOpaque(false);
        filaKpi.setLayout(new java.awt.GridLayout(1, 4, 14, 0));

        kpiIngresos.setEtiqueta("Ingresos totales");
        kpiIngresos.setIcono("ingreso");
        filaKpi.add(kpiIngresos);

        kpiAlquileres.setEtiqueta("Alquileres y sedes");
        kpiAlquileres.setIcono("sedes");
        filaKpi.add(kpiAlquileres);

        kpiPlanilla.setEtiqueta("Planillas y personal");
        kpiPlanilla.setIcono("personal");
        filaKpi.add(kpiPlanilla);

        kpiUtilidad.setEtiqueta("Utilidad neta total");
        kpiUtilidad.setIcono("caja");
        filaKpi.add(kpiUtilidad);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        hoja.add(filaKpi, gridBagConstraints);

        fila2.setOpaque(false);
        fila2.setLayout(new java.awt.GridBagLayout());

        cardBalance.setAnchoFijo(496);
        cardBalance.setName("cardBalance"); // NOI18N
        cardBalance.setLayout(new java.awt.BorderLayout(0, 8));

        barraBalance.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 10, 0));
        barraBalance.setOpaque(false);
        barraBalance.setLayout(new java.awt.BorderLayout(10, 0));

        lblHBalance.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblHBalance.setForeground(new java.awt.Color(31, 42, 34));
        lblHBalance.setText("Balance de utilidad por sede");
        lblHBalance.setIconTextGap(10);
        lblHBalance.setName("lblNegSeccion"); // NOI18N
        barraBalance.add(lblHBalance, java.awt.BorderLayout.WEST);

        lblMesBalance.setForeground(new java.awt.Color(107, 111, 99));
        lblMesBalance.setText("");
        lblMesBalance.setFondo(new java.awt.Color(232, 228, 218));
        barraBalance.add(lblMesBalance, java.awt.BorderLayout.EAST);

        cardBalance.add(barraBalance, java.awt.BorderLayout.NORTH);

        scrBalance.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrBalance.setVerticalScrollBarPolicy(javax.swing.ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);

        tblBalance.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "Sede", "Ingresos", "Alquiler", "Planilla", "Kits/Otros", "Utilidad Neta", "Rendimiento"
            }
        ));
        tblBalance.setName("tblBalance"); // NOI18N
        scrBalance.setViewportView(tblBalance);

        cardBalance.add(scrBalance, java.awt.BorderLayout.CENTER);

        pieBalance.setOpaque(false);
        pieBalance.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 0, 0));

        lblNegTotal.setForeground(new java.awt.Color(18, 71, 37));
        lblNegTotal.setText("Utilidad neta total del mes: S/ 0.00");
        lblNegTotal.setFondo(new java.awt.Color(227, 239, 231));
        lblNegTotal.setName("lblNegTotal"); // NOI18N
        pieBalance.add(lblNegTotal);

        cardBalance.add(pieBalance, java.awt.BorderLayout.SOUTH);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 0.62;
        gridBagConstraints.weighty = 1.0;
        fila2.add(cardBalance, gridBagConstraints);

        arcoCategorias.setPreferredSize(new java.awt.Dimension(304, 330));

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 0.38;
        gridBagConstraints.weighty = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 14, 0, 0);
        fila2.add(arcoCategorias, gridBagConstraints);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 0.55;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 14, 0);
        hoja.add(fila2, gridBagConstraints);

        fila3.setOpaque(false);
        fila3.setLayout(new java.awt.GridLayout(1, 2, 14, 0));
        fila3.add(grafUtilidad);
        fila3.add(grafMatriculas);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.BOTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 0.45;
        hoja.add(fila3, gridBagConstraints);

        contenedor.add(hoja, java.awt.BorderLayout.CENTER);

        scroll.setViewportView(contenedor);

        pnlContenido.add(scroll, java.awt.BorderLayout.CENTER);

        fondo.add(pnlContenido, java.awt.BorderLayout.CENTER);

        getContentPane().add(fondo, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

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
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private com.cdtm.erp.util.GraficosGerencial.Categorias arcoCategorias;
    private javax.swing.JPanel barraBalance;
    private javax.swing.JButton btnMenu;
    private javax.swing.JButton btnSalir;
    private com.cdtm.erp.util.Tema.Tarjeta cardBalance;
    private javax.swing.JComboBox<com.cdtm.erp.util.Opcion> cmbMes;
    private com.cdtm.erp.util.Tema.HojaScroll contenedor;
    private javax.swing.JPanel encabezado;
    private javax.swing.JPanel fila2;
    private javax.swing.JPanel fila3;
    private javax.swing.JPanel filaFormula;
    private javax.swing.JPanel filaKpi;
    private javax.swing.JPanel fondo;
    private com.cdtm.erp.util.GraficosGerencial.MatriculasPorMes grafMatriculas;
    private com.cdtm.erp.util.GraficosGerencial.UtilidadPorMes grafUtilidad;
    private javax.swing.JPanel hoja;
    private com.cdtm.erp.util.GraficosGerencial.Kpi kpiAlquileres;
    private com.cdtm.erp.util.GraficosGerencial.Kpi kpiIngresos;
    private com.cdtm.erp.util.GraficosGerencial.Kpi kpiPlanilla;
    private com.cdtm.erp.util.GraficosGerencial.Kpi kpiUtilidad;
    private javax.swing.JPanel ladoSelector;
    private javax.swing.JLabel lblEtMes;
    private com.cdtm.erp.util.Tema.PildoraLabel lblFormula;
    private javax.swing.JLabel lblHBalance;
    private javax.swing.JLabel lblLogo;
    private com.cdtm.erp.util.Tema.PildoraLabel lblMesBalance;
    private com.cdtm.erp.util.Tema.PildoraLabel lblNegTotal;
    private javax.swing.JLabel lblSubtitulo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblUsuario;
    private javax.swing.JPanel norte;
    private javax.swing.JPanel pieBalance;
    private javax.swing.JPanel pnlCabecera;
    private javax.swing.JPanel pnlCabeceraDer;
    private javax.swing.JPanel pnlContenido;
    private javax.swing.JScrollPane scrBalance;
    private javax.swing.JScrollPane scroll;
    private com.cdtm.erp.util.Tema.Tarjeta selector;
    private javax.swing.JTable tblBalance;
    private javax.swing.JPanel titulos;
    // End of variables declaration//GEN-END:variables
}
