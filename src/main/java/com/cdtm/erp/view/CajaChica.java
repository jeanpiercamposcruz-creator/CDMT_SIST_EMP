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
 * (Ingresos, Egresos, Saldo disponible), tablas aireadas con hover y badges de tipo y medio de pago. Ya no es un
 * formulario de NetBeans.
 */
public class CajaChica extends javax.swing.JFrame {

    private static final String[] MEDIOS_PAGO = {"Efectivo", "Tarjeta", "Yape / Plin", "Transferencia"};

    private ModeloSoloLectura modelo;
    private ModeloSoloLectura resumen;
    private boolean cargando;
    /** Movimiento de cada fila de {@code tblMov}, en el mismo orden. */
    private final java.util.List<MovimientoCaja> movimientosVisibles = new java.util.ArrayList<>();

    public CajaChica() {
        initComponents();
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
        setTitle("ERP · Consorcio Deportivo Madrid Trujillo — Caja Chica y Finanzas");
        setMinimumSize(new java.awt.Dimension(1100, 680));

        lblTitulo = Tema.titulo("Caja Chica y Finanzas", "caja");
        lblTitulo.setName("lblTitulo");

        // ---- tarjetas de resumen de la sede elegida
        tarjIngresos = new Tema.TarjetaResumen("ingreso", "Ingresos", Tema.VERDE, Tema.MENTA);
        tarjEgresos = new Tema.TarjetaResumen("egreso", "Egresos", Tema.TEXTO_CORAL, Tema.CORAL);
        tarjSaldo = new Tema.TarjetaResumen("caja", "Saldo disponible", Tema.DORADO_OSC, Tema.CREMA);
        tarjSaldo.setColorIcono(Tema.DORADO);
        javax.swing.JPanel kpis = new javax.swing.JPanel(new java.awt.GridLayout(1, 3, 14, 0));
        kpis.setOpaque(false);
        kpis.add(tarjIngresos);
        kpis.add(tarjEgresos);
        kpis.add(tarjSaldo);

        // ---- tarjeta del formulario de nuevo movimiento
        lblHForm = Tema.tituloSeccion("Nuevo movimiento");
        lblEtSede = Tema.etiqueta("Sede");
        cmbSede = new javax.swing.JComboBox<>();
        cmbSede.setName("cmbSede");
        cmbSede.addActionListener(this::cmbSedeActionPerformed);
        lblEtTipo = Tema.etiqueta("Tipo");
        cmbTipo = new javax.swing.JComboBox<>();
        cmbTipo.setName("cmbTipo");
        cmbTipo.addActionListener(this::cmbTipoActionPerformed);
        lblEtConcepto = Tema.etiqueta("Concepto");
        cmbConcepto = new javax.swing.JComboBox<>();
        cmbConcepto.setName("cmbConcepto");
        cmbConcepto.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Otros" }));
        lblEtDetalle = Tema.etiqueta("Detalle");
        txtDetalle = new com.cdtm.erp.util.Campo();
        txtDetalle.setName("txtDetalle");
        lblEtMedio = Tema.etiqueta("Medio de pago");
        cmbMedio = new javax.swing.JComboBox<>(MEDIOS_PAGO);
        cmbMedio.setName("cmbMedio");
        lblEtMonto = Tema.etiqueta("Monto (S/)");
        txtMonto = new com.cdtm.erp.util.Campo().decimal();
        txtMonto.setName("txtMonto");
        btnRegistrar = Tema.botonRelleno("Registrar movimiento", Tema.VERDE);
        btnRegistrar.setName("btnRegistrar");
        btnRegistrar.addActionListener(this::btnRegistrarActionPerformed);
        btnRegistrar.setPreferredSize(new java.awt.Dimension(190, 36));

        pnlTarjetaForm = new Tema.Tarjeta(new java.awt.GridBagLayout());
        pnlTarjetaForm.setName("tarjetaForm");
        pnlTarjetaForm.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 16, 18));
        java.awt.GridBagConstraints g = new java.awt.GridBagConstraints();
        g.fill = java.awt.GridBagConstraints.HORIZONTAL;
        g.anchor = java.awt.GridBagConstraints.NORTHWEST;
        g.gridx = 0;
        g.gridy = 0;
        g.gridwidth = 6;
        g.weightx = 1;
        g.insets = new java.awt.Insets(0, 0, 10, 0);
        pnlTarjetaForm.add(lblHForm, g);
        g.gridwidth = 1;
        g.gridy = 1;
        javax.swing.JLabel[] et = {lblEtSede, lblEtTipo, lblEtConcepto, lblEtDetalle, lblEtMedio, lblEtMonto};
        javax.swing.JComponent[] cp = {cmbSede, cmbTipo, cmbConcepto, txtDetalle, cmbMedio, txtMonto};
        double[] pesos = {1.0, 0.7, 1.3, 1.3, 0.9, 0.7};
        for (int i = 0; i < et.length; i++) {
            g.gridx = i;
            g.weightx = pesos[i];
            g.insets = new java.awt.Insets(0, 0, 0, 12);
            pnlTarjetaForm.add(campo(et[i], cp[i]), g);
        }
        // botón alineado con la fila de campos (deja el hueco de la etiqueta arriba)
        javax.swing.JPanel colBoton = new javax.swing.JPanel(new java.awt.BorderLayout(0, 3));
        colBoton.setOpaque(false);
        colBoton.add(Tema.etiqueta(" "), java.awt.BorderLayout.NORTH);
        colBoton.add(btnRegistrar, java.awt.BorderLayout.CENTER);
        g.gridx = et.length;
        g.weightx = 0;
        g.fill = java.awt.GridBagConstraints.NONE;
        g.insets = new java.awt.Insets(0, 0, 0, 0);
        pnlTarjetaForm.add(colBoton, g);

        // ---- tarjeta de movimientos
        lblHMov = Tema.tituloSeccion("Movimientos de la sede (los más recientes primero)");
        tblMov = new javax.swing.JTable();
        tblMov.setName("tblMov");
        scrMov = new javax.swing.JScrollPane(tblMov);
        scrMov.setPreferredSize(new java.awt.Dimension(560, 220));
        btnCopiar = Tema.botonContorno("Copiar para Excel", Tema.DORADO_OSC);
        btnCopiar.setName("btnCopiar");
        btnCopiar.addActionListener(this::btnCopiarActionPerformed);
        btnRecibo = Tema.botonContorno("Recibo PDF", Tema.VERDE);
        btnRecibo.setName("btnRecibo");
        btnRecibo.setToolTipText("Recibo de Ingreso en PDF del ingreso seleccionado");
        btnRecibo.addActionListener(this::btnReciboActionPerformed);
        javax.swing.JPanel pieMov = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        pieMov.setOpaque(false);
        pieMov.add(btnCopiar);
        pieMov.add(btnRecibo);
        pnlTarjetaMov = new Tema.Tarjeta(new java.awt.BorderLayout(0, 10));
        pnlTarjetaMov.setName("tarjetaMov");
        pnlTarjetaMov.add(Tema.barraSeccion("Movimientos de la sede (los más recientes primero)", null),
                java.awt.BorderLayout.NORTH);
        pnlTarjetaMov.add(scrMov, java.awt.BorderLayout.CENTER);
        pnlTarjetaMov.add(pieMov, java.awt.BorderLayout.SOUTH);

        // ---- tarjeta de reporte de saldo por sede
        tblResumen = new javax.swing.JTable();
        tblResumen.setName("tblResumen");
        scrResumen = new javax.swing.JScrollPane(tblResumen);
        scrResumen.setPreferredSize(new java.awt.Dimension(360, 220));
        lblNegTotal = new Tema.PildoraLabel("Saldo total: S/ 0.00", Tema.CREMA, Tema.DORADO_OSC);
        javax.swing.JPanel pieRes = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        pieRes.setOpaque(false);
        pieRes.add(lblNegTotal);
        pnlTarjetaRes = new Tema.Tarjeta(new java.awt.BorderLayout(0, 10));
        pnlTarjetaRes.setName("tarjetaRes");
        pnlTarjetaRes.setPreferredSize(new java.awt.Dimension(400, 300));
        pnlTarjetaRes.add(Tema.barraSeccion("Reporte de saldo por sede", null), java.awt.BorderLayout.NORTH);
        pnlTarjetaRes.add(scrResumen, java.awt.BorderLayout.CENTER);
        pnlTarjetaRes.add(pieRes, java.awt.BorderLayout.SOUTH);

        javax.swing.JPanel tablas = new javax.swing.JPanel(new java.awt.BorderLayout(14, 0));
        tablas.setOpaque(false);
        tablas.add(pnlTarjetaMov, java.awt.BorderLayout.CENTER);
        tablas.add(pnlTarjetaRes, java.awt.BorderLayout.EAST);

        // ---- composición: hoja transparente dentro de un scroll vertical con 20 px libres al pie
        javax.swing.JPanel hoja = new javax.swing.JPanel(new java.awt.BorderLayout(0, 14));
        hoja.setOpaque(false);
        javax.swing.JPanel arriba = new javax.swing.JPanel(new java.awt.BorderLayout(0, 14));
        arriba.setOpaque(false);
        arriba.add(kpis, java.awt.BorderLayout.NORTH);
        arriba.add(pnlTarjetaForm, java.awt.BorderLayout.CENTER);
        hoja.add(arriba, java.awt.BorderLayout.NORTH);
        hoja.add(tablas, java.awt.BorderLayout.CENTER);

        pnlContenido = new javax.swing.JPanel(new java.awt.BorderLayout(0, 12));
        pnlContenido.setName("pnlContenido");
        pnlContenido.setOpaque(false);
        pnlContenido.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 22, 0, 22));
        javax.swing.JPanel norte = new javax.swing.JPanel(new java.awt.BorderLayout());
        norte.setOpaque(false);
        norte.setBorder(javax.swing.BorderFactory.createEmptyBorder(2, 0, 0, 0));
        norte.add(lblTitulo, java.awt.BorderLayout.CENTER);
        pnlContenido.add(norte, java.awt.BorderLayout.NORTH);
        pnlContenido.add(Tema.envolverEnScroll(hoja), java.awt.BorderLayout.CENTER);

        fondo.add(pnlCabecera, java.awt.BorderLayout.NORTH);
        fondo.add(pnlContenido, java.awt.BorderLayout.CENTER);
        getContentPane().setLayout(new java.awt.BorderLayout());
        getContentPane().add(fondo, java.awt.BorderLayout.CENTER);
        setSize(1300, 840);
        setLocationRelativeTo(null);
    }

    /** Etiqueta arriba y campo debajo, sobre el fondo transparente de la tarjeta. */
    private static javax.swing.JPanel campo(javax.swing.JLabel etiqueta, javax.swing.JComponent comp) {
        javax.swing.JPanel p = new javax.swing.JPanel(new java.awt.BorderLayout(0, 3));
        p.setOpaque(false);
        p.add(etiqueta, java.awt.BorderLayout.NORTH);
        comp.setPreferredSize(new java.awt.Dimension(comp.getPreferredSize().width, 36));
        p.add(comp, java.awt.BorderLayout.CENTER);
        return p;
    }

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

    private javax.swing.JButton btnCopiar;
    private javax.swing.JButton btnMenu;
    private javax.swing.JButton btnRecibo;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JButton btnSalir;
    private javax.swing.JComboBox<String> cmbConcepto;
    private javax.swing.JComboBox<String> cmbMedio;
    private javax.swing.JComboBox<Opcion> cmbSede;
    private javax.swing.JComboBox<Opcion> cmbTipo;
    private javax.swing.JPanel fondo;
    private javax.swing.JLabel lblEtConcepto;
    private javax.swing.JLabel lblEtDetalle;
    private javax.swing.JLabel lblEtMedio;
    private javax.swing.JLabel lblEtMonto;
    private javax.swing.JLabel lblEtSede;
    private javax.swing.JLabel lblEtTipo;
    private javax.swing.JLabel lblHForm;
    private javax.swing.JLabel lblHMov;
    private javax.swing.JLabel lblLogo;
    private Tema.PildoraLabel lblNegTotal;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblUsuario;
    private javax.swing.JPanel pnlCabecera;
    private javax.swing.JPanel pnlContenido;
    private javax.swing.JPanel pnlTarjetaForm;
    private javax.swing.JPanel pnlTarjetaMov;
    private javax.swing.JPanel pnlTarjetaRes;
    private javax.swing.JScrollPane scrMov;
    private javax.swing.JScrollPane scrResumen;
    private javax.swing.JTable tblMov;
    private javax.swing.JTable tblResumen;
    private Tema.TarjetaResumen tarjEgresos;
    private Tema.TarjetaResumen tarjIngresos;
    private Tema.TarjetaResumen tarjSaldo;
    private javax.swing.JTextField txtDetalle;
    private javax.swing.JTextField txtMonto;
}
