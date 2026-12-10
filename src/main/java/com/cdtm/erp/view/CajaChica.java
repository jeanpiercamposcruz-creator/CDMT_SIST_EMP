package com.cdtm.erp.view;

import com.cdtm.erp.util.*;
import com.cdtm.erp.service.DatosCompartidos;
import com.cdtm.erp.model.MovimientoCaja;
import com.cdtm.erp.model.Sede;
import java.awt.Color;
import java.awt.Component;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Control de ingresos y egresos y reporte de saldo por sede, con el tema Bento cálido de {@link Tema}: lienzo
 * {@code #F3F0E8}, tarjetas {@code #FAF9F5} redondeadas (arc 20) con borde {@code #E2DDD2}, tarjetas de resumen
 * (Ingresos, Egresos, Saldo disponible), tablas aireadas con hover y badges de tipo y medio de pago.
 *
 * <p>Formulario de NetBeans (JFrame Form): el diseño vive en {@code CajaChica.form} y se ve en la pestaña
 * <b>Design</b>; {@code initComponents()} es el código generado a partir de él y no se edita a mano.
 */
public class CajaChica extends javax.swing.JFrame {

    private ModeloSoloLectura modelo;
    private ModeloSoloLectura resumen;
    private boolean cargando;
    /** Movimiento de cada fila de {@code tblMov}, en el mismo orden. */
    private final java.util.List<MovimientoCaja> movimientosVisibles = new java.util.ArrayList<>();

    public CajaChica() {
        initComponents();
        txtMonto.decimal();
        tarjSaldo.setColorIcono(Tema.DORADO);
        // Detalles que el diseñador no puede representar: iconos SVG generados y propiedades de cliente.
        lblTitulo.setIcon(Tema.icono("caja", 26, Tema.VERDE));
        for (javax.swing.JLabel l : new javax.swing.JLabel[]{lblHForm, lblHMov, lblHRes}) {
            l.setIcon(Tema.marcaSeccion(Tema.DORADO));
            l.putClientProperty("tema.fuente", Estilo.negrita(15f));
        }
        scrHoja.getViewport().setOpaque(false);
        scrHoja.getVerticalScrollBar().setUnitIncrement(16);
        setSize(1300, 840);
        setLocationRelativeTo(null);

        modelo = new ModeloSoloLectura("Fecha", "Tipo", "Concepto", "Detalle", "Medio de pago", "Monto");
        resumen = new ModeloSoloLectura("Sede", "Ingresos", "Egresos", "Saldo");
        tblMov.setModel(modelo);
        tblResumen.setModel(resumen);
        java.util.List<Opcion> tipos = new java.util.ArrayList<>();
        tipos.add(new Opcion(MovimientoCaja.INGRESO, "Ingreso"));
        tipos.add(new Opcion(MovimientoCaja.EGRESO, "Egreso"));
        Combos.llenar(cmbTipo, tipos, MovimientoCaja.INGRESO);
        Marco.instalar(this, btnMenu, btnSalir, lblLogo, lblUsuario, this::refrescar);
        // Marco.instalar aplica el estilo antiguo a todo el árbol: aquí se impone la paleta cálida.
        Tema.pulir(getContentPane());
        Tema.tabla(tblMov, 40);
        Tema.tabla(tblResumen, 40);
        Estilo.anchos(tblMov, 100, 112, 170, 190, 135, 112);
        // Las columnas con badge o cifra no se angostan: ceden las de texto libre (Concepto y Detalle)
        int[] minimos = {98, 110, 70, 70, 130, 110};
        for (int i = 0; i < minimos.length; i++) {
            tblMov.getColumnModel().getColumn(i).setMinWidth(minimos[i]);
        }
        Estilo.anchos(tblResumen, 120, 90, 90, 90);
        int[] minimosRes = {70, 92, 92, 92};
        for (int i = 0; i < minimosRes.length; i++) {
            tblResumen.getColumnModel().getColumn(i).setMinWidth(minimosRes[i]);
        }
        tblMov.getColumnModel().getColumn(1).setCellRenderer(new Tema.InsigniaCelda());
        tblMov.getColumnModel().getColumn(4).setCellRenderer(new Tema.InsigniaCelda());
        tblMov.getColumnModel().getColumn(5).setCellRenderer(new CeldaMonto(CeldaMonto.POR_SIGNO_PREFIJO));
        tblResumen.getColumnModel().getColumn(1).setCellRenderer(new CeldaMonto(CeldaMonto.VERDE));
        tblResumen.getColumnModel().getColumn(2).setCellRenderer(new CeldaMonto(CeldaMonto.CORAL));
        tblResumen.getColumnModel().getColumn(3).setCellRenderer(new CeldaMonto(CeldaMonto.POR_VALOR));
        cargarConceptos();
        refrescar();
    }

    /** Monto alineado a la derecha y en negrita: verde para ingresos / saldos a favor, coral para egresos o negativos. */
    private static final class CeldaMonto extends DefaultTableCellRenderer {

        static final int POR_SIGNO_PREFIJO = 0;
        static final int VERDE = 1;
        static final int CORAL = 2;
        static final int POR_VALOR = 3;

        private final int modo;

        CeldaMonto(int modo) {
            this.modo = modo;
        }

        @Override
        public Component getTableCellRendererComponent(javax.swing.JTable t, Object v, boolean sel, boolean foco,
                int fila, int col) {
            super.getTableCellRendererComponent(t, v, false, false, fila, col);
            String s = v == null ? "" : String.valueOf(v);
            Color c;
            switch (modo) {
                case VERDE:
                    c = Tema.VERDE;
                    break;
                case CORAL:
                    c = Tema.TEXTO_CORAL;
                    break;
                case POR_VALOR:
                    c = s.contains("-") ? Tema.TEXTO_CORAL : Tema.VERDE;
                    break;
                default:
                    c = s.startsWith("-") ? Tema.TEXTO_CORAL : Tema.VERDE;
                    break;
            }
            setOpaque(true);
            setBackground(Tema.fondoFila(t, fila, sel));
            setForeground(c);
            setFont(Estilo.negrita(13));
            setHorizontalAlignment(RIGHT);
            setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 12, 0, 16));
            return this;
        }
    }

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
        lblTitulo = new javax.swing.JLabel();
        scrHoja = new javax.swing.JScrollPane();
        contenedor = new com.cdtm.erp.util.Tema.HojaScroll();
        hoja = new javax.swing.JPanel();
        arriba = new javax.swing.JPanel();
        kpis = new javax.swing.JPanel();
        tarjIngresos = new com.cdtm.erp.util.Tema.TarjetaResumen();
        tarjEgresos = new com.cdtm.erp.util.Tema.TarjetaResumen();
        tarjSaldo = new com.cdtm.erp.util.Tema.TarjetaResumen();
        pnlTarjetaForm = new com.cdtm.erp.util.Tema.Tarjeta();
        lblHForm = new javax.swing.JLabel();
        colSede = new javax.swing.JPanel();
        lblEtSede = new javax.swing.JLabel();
        cmbSede = new javax.swing.JComboBox<>();
        colTipo = new javax.swing.JPanel();
        lblEtTipo = new javax.swing.JLabel();
        cmbTipo = new javax.swing.JComboBox<>();
        colConcepto = new javax.swing.JPanel();
        lblEtConcepto = new javax.swing.JLabel();
        cmbConcepto = new javax.swing.JComboBox<>();
        colDetalle = new javax.swing.JPanel();
        lblEtDetalle = new javax.swing.JLabel();
        txtDetalle = new com.cdtm.erp.util.Campo();
        colMedio = new javax.swing.JPanel();
        lblEtMedio = new javax.swing.JLabel();
        cmbMedio = new javax.swing.JComboBox<>();
        colMonto = new javax.swing.JPanel();
        lblEtMonto = new javax.swing.JLabel();
        txtMonto = new com.cdtm.erp.util.Campo();
        colBoton = new javax.swing.JPanel();
        lblEtBoton = new javax.swing.JLabel();
        btnRegistrar = new javax.swing.JButton();
        tablas = new javax.swing.JPanel();
        pnlTarjetaMov = new com.cdtm.erp.util.Tema.Tarjeta();
        barraMov = new javax.swing.JPanel();
        lblHMov = new javax.swing.JLabel();
        scrMov = new javax.swing.JScrollPane();
        tblMov = new javax.swing.JTable();
        pieMov = new javax.swing.JPanel();
        btnCopiar = new javax.swing.JButton();
        btnRecibo = new javax.swing.JButton();
        pnlTarjetaRes = new com.cdtm.erp.util.Tema.Tarjeta();
        barraRes = new javax.swing.JPanel();
        lblHRes = new javax.swing.JLabel();
        scrResumen = new javax.swing.JScrollPane();
        tblResumen = new javax.swing.JTable();
        pieRes = new javax.swing.JPanel();
        lblNegTotal = new com.cdtm.erp.util.Tema.PildoraLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        setTitle("ERP · Consorcio Deportivo Madrid Trujillo — Caja Chica y Finanzas");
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

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(31, 42, 34));
        lblTitulo.setText("Caja Chica y Finanzas");
        lblTitulo.setIconTextGap(12);
        lblTitulo.setName("lblTitulo"); // NOI18N
        norte.add(lblTitulo, java.awt.BorderLayout.CENTER);

        pnlContenido.add(norte, java.awt.BorderLayout.NORTH);

        scrHoja.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));
        scrHoja.setHorizontalScrollBarPolicy(javax.swing.ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrHoja.setOpaque(false);

        contenedor.setLayout(new java.awt.BorderLayout());

        hoja.setOpaque(false);
        hoja.setLayout(new java.awt.BorderLayout(0, 14));

        arriba.setOpaque(false);
        arriba.setLayout(new java.awt.BorderLayout(0, 14));

        kpis.setOpaque(false);
        kpis.setLayout(new java.awt.GridLayout(1, 3, 14, 0));

        tarjIngresos.setAcento(new java.awt.Color(27, 101, 53));
        tarjIngresos.setEtiqueta("Ingresos");
        tarjIngresos.setIcono("ingreso");
        tarjIngresos.setSuave(new java.awt.Color(227, 239, 231));
        kpis.add(tarjIngresos);

        tarjEgresos.setAcento(new java.awt.Color(178, 58, 51));
        tarjEgresos.setEtiqueta("Egresos");
        tarjEgresos.setIcono("egreso");
        tarjEgresos.setSuave(new java.awt.Color(249, 228, 226));
        kpis.add(tarjEgresos);

        tarjSaldo.setAcento(new java.awt.Color(143, 106, 28));
        tarjSaldo.setEtiqueta("Saldo disponible");
        tarjSaldo.setIcono("caja");
        tarjSaldo.setSuave(new java.awt.Color(247, 238, 215));
        kpis.add(tarjSaldo);

        arriba.add(kpis, java.awt.BorderLayout.NORTH);

        pnlTarjetaForm.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 16, 18));
        pnlTarjetaForm.setName("tarjetaForm"); // NOI18N
        pnlTarjetaForm.setLayout(new java.awt.GridBagLayout());

        lblHForm.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblHForm.setForeground(new java.awt.Color(31, 42, 34));
        lblHForm.setText("Nuevo movimiento");
        lblHForm.setIconTextGap(10);
        lblHForm.setName("lblNegSeccion"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 10, 0);
        pnlTarjetaForm.add(lblHForm, gridBagConstraints);

        colSede.setOpaque(false);
        colSede.setLayout(new java.awt.BorderLayout(0, 3));

        lblEtSede.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtSede.setForeground(new java.awt.Color(107, 111, 99));
        lblEtSede.setText("Sede");
        lblEtSede.setName("lblEtTema"); // NOI18N
        colSede.add(lblEtSede, java.awt.BorderLayout.NORTH);

        cmbSede.setName("cmbSede"); // NOI18N
        cmbSede.setPreferredSize(new java.awt.Dimension(31, 36));
        cmbSede.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbSedeActionPerformed(evt);
            }
        });
        colSede.add(cmbSede, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 12);
        pnlTarjetaForm.add(colSede, gridBagConstraints);

        colTipo.setOpaque(false);
        colTipo.setLayout(new java.awt.BorderLayout(0, 3));

        lblEtTipo.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtTipo.setForeground(new java.awt.Color(107, 111, 99));
        lblEtTipo.setText("Tipo");
        lblEtTipo.setName("lblEtTema"); // NOI18N
        colTipo.add(lblEtTipo, java.awt.BorderLayout.NORTH);

        cmbTipo.setName("cmbTipo"); // NOI18N
        cmbTipo.setPreferredSize(new java.awt.Dimension(31, 36));
        cmbTipo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbTipoActionPerformed(evt);
            }
        });
        colTipo.add(cmbTipo, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 0.7;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 12);
        pnlTarjetaForm.add(colTipo, gridBagConstraints);

        colConcepto.setOpaque(false);
        colConcepto.setLayout(new java.awt.BorderLayout(0, 3));

        lblEtConcepto.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtConcepto.setForeground(new java.awt.Color(107, 111, 99));
        lblEtConcepto.setText("Concepto");
        lblEtConcepto.setName("lblEtTema"); // NOI18N
        colConcepto.add(lblEtConcepto, java.awt.BorderLayout.NORTH);

        cmbConcepto.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Otros" }));
        cmbConcepto.setName("cmbConcepto"); // NOI18N
        cmbConcepto.setPreferredSize(new java.awt.Dimension(60, 36));
        colConcepto.add(cmbConcepto, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.3;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 12);
        pnlTarjetaForm.add(colConcepto, gridBagConstraints);

        colDetalle.setOpaque(false);
        colDetalle.setLayout(new java.awt.BorderLayout(0, 3));

        lblEtDetalle.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtDetalle.setForeground(new java.awt.Color(107, 111, 99));
        lblEtDetalle.setText("Detalle");
        lblEtDetalle.setName("lblEtTema"); // NOI18N
        colDetalle.add(lblEtDetalle, java.awt.BorderLayout.NORTH);

        txtDetalle.setName("txtDetalle"); // NOI18N
        txtDetalle.setPreferredSize(new java.awt.Dimension(19, 36));
        colDetalle.add(txtDetalle, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 1.3;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 12);
        pnlTarjetaForm.add(colDetalle, gridBagConstraints);

        colMedio.setOpaque(false);
        colMedio.setLayout(new java.awt.BorderLayout(0, 3));

        lblEtMedio.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtMedio.setForeground(new java.awt.Color(107, 111, 99));
        lblEtMedio.setText("Medio de pago");
        lblEtMedio.setName("lblEtTema"); // NOI18N
        colMedio.add(lblEtMedio, java.awt.BorderLayout.NORTH);

        cmbMedio.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Efectivo", "Tarjeta", "Yape / Plin", "Transferencia" }));
        cmbMedio.setName("cmbMedio"); // NOI18N
        cmbMedio.setPreferredSize(new java.awt.Dimension(108, 36));
        colMedio.add(cmbMedio, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 4;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 0.9;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 12);
        pnlTarjetaForm.add(colMedio, gridBagConstraints);

        colMonto.setOpaque(false);
        colMonto.setLayout(new java.awt.BorderLayout(0, 3));

        lblEtMonto.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtMonto.setForeground(new java.awt.Color(107, 111, 99));
        lblEtMonto.setText("Monto (S/)");
        lblEtMonto.setName("lblEtTema"); // NOI18N
        colMonto.add(lblEtMonto, java.awt.BorderLayout.NORTH);

        txtMonto.setName("txtMonto"); // NOI18N
        txtMonto.setPreferredSize(new java.awt.Dimension(19, 36));
        colMonto.add(txtMonto, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 5;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.weightx = 0.7;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 12);
        pnlTarjetaForm.add(colMonto, gridBagConstraints);

        colBoton.setOpaque(false);
        colBoton.setLayout(new java.awt.BorderLayout(0, 3));

        lblEtBoton.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtBoton.setForeground(new java.awt.Color(107, 111, 99));
        lblEtBoton.setText(" ");
        lblEtBoton.setName("lblEtTema"); // NOI18N
        colBoton.add(lblEtBoton, java.awt.BorderLayout.NORTH);

        btnRegistrar.setBackground(new java.awt.Color(27, 101, 53));
        btnRegistrar.setForeground(new java.awt.Color(255, 255, 255));
        btnRegistrar.setText("Registrar movimiento");
        btnRegistrar.setName("btnRegistrar"); // NOI18N
        btnRegistrar.setPreferredSize(new java.awt.Dimension(190, 36));
        btnRegistrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistrarActionPerformed(evt);
            }
        });
        colBoton.add(btnRegistrar, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 6;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        pnlTarjetaForm.add(colBoton, gridBagConstraints);

        arriba.add(pnlTarjetaForm, java.awt.BorderLayout.CENTER);

        hoja.add(arriba, java.awt.BorderLayout.NORTH);

        tablas.setOpaque(false);
        tablas.setLayout(new java.awt.BorderLayout(14, 0));

        pnlTarjetaMov.setName("tarjetaMov"); // NOI18N
        pnlTarjetaMov.setLayout(new java.awt.BorderLayout(0, 10));

        barraMov.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 10, 0));
        barraMov.setOpaque(false);
        barraMov.setLayout(new java.awt.BorderLayout(10, 0));

        lblHMov.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblHMov.setForeground(new java.awt.Color(31, 42, 34));
        lblHMov.setText("Movimientos de la sede (los más recientes primero)");
        lblHMov.setIconTextGap(10);
        lblHMov.setName("lblNegSeccion"); // NOI18N
        barraMov.add(lblHMov, java.awt.BorderLayout.WEST);

        pnlTarjetaMov.add(barraMov, java.awt.BorderLayout.NORTH);

        scrMov.setPreferredSize(new java.awt.Dimension(560, 220));

        tblMov.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Fecha", "Tipo", "Concepto", "Detalle", "Medio de pago", "Monto"
            }
        ));
        tblMov.setName("tblMov"); // NOI18N
        scrMov.setViewportView(tblMov);

        pnlTarjetaMov.add(scrMov, java.awt.BorderLayout.CENTER);

        pieMov.setOpaque(false);
        pieMov.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));

        btnCopiar.setBackground(new java.awt.Color(250, 249, 245));
        btnCopiar.setForeground(new java.awt.Color(143, 106, 28));
        btnCopiar.setText("Copiar para Excel");
        btnCopiar.setName("btnCopiar"); // NOI18N
        btnCopiar.setOpaque(false);
        btnCopiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCopiarActionPerformed(evt);
            }
        });
        pieMov.add(btnCopiar);

        btnRecibo.setBackground(new java.awt.Color(250, 249, 245));
        btnRecibo.setForeground(new java.awt.Color(27, 101, 53));
        btnRecibo.setText("Recibo PDF");
        btnRecibo.setToolTipText("Recibo de Ingreso en PDF del ingreso seleccionado");
        btnRecibo.setName("btnRecibo"); // NOI18N
        btnRecibo.setOpaque(false);
        btnRecibo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnReciboActionPerformed(evt);
            }
        });
        pieMov.add(btnRecibo);

        pnlTarjetaMov.add(pieMov, java.awt.BorderLayout.SOUTH);

        tablas.add(pnlTarjetaMov, java.awt.BorderLayout.CENTER);

        pnlTarjetaRes.setName("tarjetaRes"); // NOI18N
        pnlTarjetaRes.setPreferredSize(new java.awt.Dimension(400, 300));
        pnlTarjetaRes.setLayout(new java.awt.BorderLayout(0, 10));

        barraRes.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 10, 0));
        barraRes.setOpaque(false);
        barraRes.setLayout(new java.awt.BorderLayout(10, 0));

        lblHRes.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblHRes.setForeground(new java.awt.Color(31, 42, 34));
        lblHRes.setText("Reporte de saldo por sede");
        lblHRes.setIconTextGap(10);
        lblHRes.setName("lblNegSeccion"); // NOI18N
        barraRes.add(lblHRes, java.awt.BorderLayout.WEST);

        pnlTarjetaRes.add(barraRes, java.awt.BorderLayout.NORTH);

        scrResumen.setPreferredSize(new java.awt.Dimension(360, 220));

        tblResumen.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Sede", "Ingresos", "Egresos", "Saldo"
            }
        ));
        tblResumen.setName("tblResumen"); // NOI18N
        scrResumen.setViewportView(tblResumen);

        pnlTarjetaRes.add(scrResumen, java.awt.BorderLayout.CENTER);

        pieRes.setOpaque(false);
        pieRes.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));

        lblNegTotal.setText("Saldo total: S/ 0.00");
        pieRes.add(lblNegTotal);

        pnlTarjetaRes.add(pieRes, java.awt.BorderLayout.SOUTH);

        tablas.add(pnlTarjetaRes, java.awt.BorderLayout.EAST);

        hoja.add(tablas, java.awt.BorderLayout.CENTER);

        contenedor.add(hoja, java.awt.BorderLayout.CENTER);

        scrHoja.setViewportView(contenedor);

        pnlContenido.add(scrHoja, java.awt.BorderLayout.CENTER);

        fondo.add(pnlContenido, java.awt.BorderLayout.CENTER);

        getContentPane().add(fondo, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnSalirActionPerformed(java.awt.event.ActionEvent evt) {
        Ventanas.cerrarSesion();
    }

    private void btnMenuActionPerformed(java.awt.event.ActionEvent evt) {
        Ventanas.volverAlMenu(this);
    }

    private void cmbSedeActionPerformed(java.awt.event.ActionEvent evt) {
        if (!cargando) {
            refrescar();
        }
    }

    private void cmbTipoActionPerformed(java.awt.event.ActionEvent evt) {
        if (!cargando) {
            cargarConceptos();
        }
    }

    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {
        String sede = Combos.clave(cmbSede);
        double monto = Formato.numero(txtMonto.getText());
        if (sede.isEmpty()) {
            aviso("Elige una sede.");
            return;
        }
        if (monto <= 0) {
            aviso("Escribe un monto mayor que cero.");
            return;
        }
        DatosCompartidos.CAJA.add(new MovimientoCaja(java.time.LocalDate.now(), sede, Combos.clave(cmbTipo),
                String.valueOf(cmbConcepto.getSelectedItem()), txtDetalle.getText().trim(), monto, "",
                String.valueOf(cmbMedio.getSelectedItem())));
        txtDetalle.setText("");
        txtMonto.setText("");
        DatosCompartidos.notificarCambio();
    }

    private void btnCopiarActionPerformed(java.awt.event.ActionEvent evt) {
        Exportador.copiar(tblMov, this);
    }

    private void btnReciboActionPerformed(java.awt.event.ActionEvent evt) {
        int f = tblMov.getSelectedRow();
        if (f < 0) {
            aviso("Selecciona un ingreso de la tabla para emitir su recibo.");
            return;
        }
        int i = tblMov.convertRowIndexToModel(f);
        AccionesPdf.recibo(this, i < movimientosVisibles.size() ? movimientosVisibles.get(i) : null);
    }

    private void aviso(String m) {
        com.cdtm.erp.ui.ModernDialog.message(this, m, "Caja chica", javax.swing.JOptionPane.WARNING_MESSAGE);
    }

    private void cargarConceptos() {
        boolean ingreso = MovimientoCaja.INGRESO.equals(Combos.clave(cmbTipo));
        String[] c = ingreso
                ? new String[]{"Matrícula / mensualidad", "Pago de campo", "Venta de indumentaria", "Otros ingresos"}
                : new String[]{Finanzas.CONCEPTO_ALQUILER, Finanzas.CONCEPTO_PLANILLA, "Compra de materiales", "Mantenimiento", "Otros egresos"};
        cmbConcepto.setModel(new javax.swing.DefaultComboBoxModel<>(c));
    }

    private void refrescar() {
        if (modelo == null) {
            return;
        }
        cargando = true;
        java.util.List<Opcion> sedes = new java.util.ArrayList<>();
        for (Sede s : DatosCompartidos.SEDES) {
            sedes.add(new Opcion(s.getId(), s.getNombre()));
        }
        Combos.llenar(cmbSede, sedes, Combos.clave(cmbSede));
        cargando = false;
        String sede = Combos.clave(cmbSede);
        java.util.List<Object[]> filas = new java.util.ArrayList<>();
        movimientosVisibles.clear();
        double ingSede = 0;
        double egrSede = 0;
        int nIng = 0;
        int nEgr = 0;
        for (int i = DatosCompartidos.CAJA.size() - 1; i >= 0; i--) {
            MovimientoCaja m = DatosCompartidos.CAJA.get(i);
            if (m.getSedeId().equals(sede)) {
                if (m.isIngreso()) {
                    ingSede += m.getMonto();
                    nIng++;
                } else {
                    egrSede += m.getMonto();
                    nEgr++;
                }
                movimientosVisibles.add(m);
                filas.add(new Object[]{Formato.fecha(m.getFecha()), m.isIngreso() ? "Ingreso" : "Egreso", m.getConcepto(),
                    m.getDetalle(), m.getMedioPago(), (m.isIngreso() ? "+ " : "- ") + Formato.dinero(m.getMonto())});
            }
        }
        modelo.setFilas(filas);
        double saldo = Finanzas.saldoSede(sede);
        String nombreSede = DatosCompartidos.nombreSede(sede);
        tarjIngresos.setDatos(Formato.dinero(ingSede), nIng + (nIng == 1 ? " movimiento" : " movimientos"), Tema.VERDE);
        tarjEgresos.setDatos(Formato.dinero(egrSede), nEgr + (nEgr == 1 ? " movimiento" : " movimientos"),
                Tema.TEXTO_CORAL);
        tarjSaldo.setDatos(Formato.dinero(saldo), "Sede: " + nombreSede,
                saldo < 0 ? Tema.TEXTO_CORAL : Tema.DORADO_OSC);
        java.util.List<Object[]> rs = new java.util.ArrayList<>();
        double total = 0;
        for (Sede s : DatosCompartidos.SEDES) {
            double ing = 0;
            double egr = 0;
            for (MovimientoCaja m : DatosCompartidos.CAJA) {
                if (m.getSedeId().equals(s.getId())) {
                    if (m.isIngreso()) {
                        ing += m.getMonto();
                    } else {
                        egr += m.getMonto();
                    }
                }
            }
            total += ing - egr;
            rs.add(new Object[]{s.getNombre(), Formato.dinero(ing), Formato.dinero(egr), Formato.dinero(ing - egr)});
        }
        resumen.setFilas(rs);
        if (total < 0) {
            lblNegTotal.setEstilo("Saldo total: " + Formato.dinero(total), Tema.CORAL, Tema.TEXTO_CORAL);
        } else {
            lblNegTotal.setEstilo("Saldo total: " + Formato.dinero(total), Tema.CREMA, Tema.DORADO_OSC);
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel arriba;
    private javax.swing.JPanel barraMov;
    private javax.swing.JPanel barraRes;
    private javax.swing.JButton btnCopiar;
    private javax.swing.JButton btnMenu;
    private javax.swing.JButton btnRecibo;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JButton btnSalir;
    private javax.swing.JComboBox<String> cmbConcepto;
    private javax.swing.JComboBox<String> cmbMedio;
    private javax.swing.JComboBox<com.cdtm.erp.util.Opcion> cmbSede;
    private javax.swing.JComboBox<com.cdtm.erp.util.Opcion> cmbTipo;
    private javax.swing.JPanel colBoton;
    private javax.swing.JPanel colConcepto;
    private javax.swing.JPanel colDetalle;
    private javax.swing.JPanel colMedio;
    private javax.swing.JPanel colMonto;
    private javax.swing.JPanel colSede;
    private javax.swing.JPanel colTipo;
    private com.cdtm.erp.util.Tema.HojaScroll contenedor;
    private javax.swing.JPanel fondo;
    private javax.swing.JPanel hoja;
    private javax.swing.JPanel kpis;
    private javax.swing.JLabel lblEtBoton;
    private javax.swing.JLabel lblEtConcepto;
    private javax.swing.JLabel lblEtDetalle;
    private javax.swing.JLabel lblEtMedio;
    private javax.swing.JLabel lblEtMonto;
    private javax.swing.JLabel lblEtSede;
    private javax.swing.JLabel lblEtTipo;
    private javax.swing.JLabel lblHForm;
    private javax.swing.JLabel lblHMov;
    private javax.swing.JLabel lblHRes;
    private javax.swing.JLabel lblLogo;
    private com.cdtm.erp.util.Tema.PildoraLabel lblNegTotal;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblUsuario;
    private javax.swing.JPanel norte;
    private javax.swing.JPanel pieMov;
    private javax.swing.JPanel pieRes;
    private javax.swing.JPanel pnlCabecera;
    private javax.swing.JPanel pnlCabeceraDer;
    private javax.swing.JPanel pnlContenido;
    private com.cdtm.erp.util.Tema.Tarjeta pnlTarjetaForm;
    private com.cdtm.erp.util.Tema.Tarjeta pnlTarjetaMov;
    private com.cdtm.erp.util.Tema.Tarjeta pnlTarjetaRes;
    private javax.swing.JScrollPane scrHoja;
    private javax.swing.JScrollPane scrMov;
    private javax.swing.JScrollPane scrResumen;
    private javax.swing.JPanel tablas;
    private com.cdtm.erp.util.Tema.TarjetaResumen tarjEgresos;
    private com.cdtm.erp.util.Tema.TarjetaResumen tarjIngresos;
    private com.cdtm.erp.util.Tema.TarjetaResumen tarjSaldo;
    private javax.swing.JTable tblMov;
    private javax.swing.JTable tblResumen;
    private com.cdtm.erp.util.Campo txtDetalle;
    private com.cdtm.erp.util.Campo txtMonto;
    // End of variables declaration//GEN-END:variables
}
