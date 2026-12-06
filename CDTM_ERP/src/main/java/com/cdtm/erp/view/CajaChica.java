package com.cdtm.erp.view;

import com.cdtm.erp.util.*;
import com.cdtm.erp.service.DatosCompartidos;
import com.cdtm.erp.model.MovimientoCaja;
import com.cdtm.erp.model.Sede;

/**
 * Control de ingresos y egresos y reporte de saldo por sede.
 *
 * Formulario NetBeans (JFrame Form): diseño en la pestaña Design ({@code CajaChica.form}) y lógica en la pestaña Source.
 */
public class CajaChica extends javax.swing.JFrame {

    private ModeloSoloLectura modelo;
    private ModeloSoloLectura resumen;
    private boolean cargando;

    public CajaChica() {
        initComponents();
        modelo = new ModeloSoloLectura("Fecha", "Tipo", "Concepto", "Detalle", "Monto");
        resumen = new ModeloSoloLectura("Sede", "Ingresos", "Egresos", "Saldo");
        tblMov.setModel(modelo);
        tblResumen.setModel(resumen);
        java.util.List<Opcion> tipos = new java.util.ArrayList<>();
        tipos.add(new Opcion(MovimientoCaja.INGRESO, "Ingreso"));
        tipos.add(new Opcion(MovimientoCaja.EGRESO, "Egreso"));
        Combos.llenar(cmbTipo, tipos, MovimientoCaja.INGRESO);
        Marco.instalar(this, btnMenu, btnSalir, lblLogo, lblUsuario, this::refrescar);
        Estilo.anchos(tblMov, 90, 80, 170, 220, 100);
        Estilo.anchos(tblResumen, 120, 90, 90, 84);
        tblMov.setDefaultRenderer(Object.class, new Estilo.CeldaRenderer() {
            @Override
            protected java.awt.Color colorTexto(javax.swing.JTable t, int fv, int cv, Object valor) {
                String s = String.valueOf(valor);
                return s.equals("Ingreso") ? Estilo.VERDE : s.equals("Egreso") ? Estilo.ROJO : null;
            }
        });
        cargarConceptos();
        refrescar();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        fondo = new com.cdtm.erp.util.FondoDegradado();
        pnlCabecera = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        btnSalir = new javax.swing.JButton();
        btnMenu = new javax.swing.JButton();
        lblUsuario = new javax.swing.JLabel();
        pnlContenido = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        pnlTarjetaForm = new javax.swing.JPanel();
        lblHForm = new javax.swing.JLabel();
        lblNegSaldo = new javax.swing.JLabel();
        lblEtSede = new javax.swing.JLabel();
        cmbSede = new javax.swing.JComboBox<>();
        lblEtTipo = new javax.swing.JLabel();
        cmbTipo = new javax.swing.JComboBox<>();
        lblEtConcepto = new javax.swing.JLabel();
        cmbConcepto = new javax.swing.JComboBox<>();
        lblEtDetalle = new javax.swing.JLabel();
        txtDetalle = new com.cdtm.erp.util.Campo();
        lblEtMonto = new javax.swing.JLabel();
        txtMonto = new com.cdtm.erp.util.Campo().decimal();
        btnRegistrar = new javax.swing.JButton();
        pnlTarjetaMov = new javax.swing.JPanel();
        lblHMov = new javax.swing.JLabel();
        scrMov = new javax.swing.JScrollPane();
        tblMov = new javax.swing.JTable();
        btnCopiar = new javax.swing.JButton();
        pnlTarjetaRes = new javax.swing.JPanel();
        lblHRes = new javax.swing.JLabel();
        scrResumen = new javax.swing.JScrollPane();
        tblResumen = new javax.swing.JTable();
        lblNegTotal = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        setTitle("ERP · Consorcio Deportivo Madrid Trujillo — Caja Chica y Finanzas");
        setMinimumSize(new java.awt.Dimension(1100, 680));

        fondo.setName("fondo"); // NOI18N
        fondo.setBackground(new java.awt.Color(11, 61, 42));
        javax.swing.GroupLayout fondoLayout = new javax.swing.GroupLayout(fondo);
        fondo.setLayout(fondoLayout);
        fondoLayout.setHorizontalGroup(
            fondoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(fondoLayout.createSequentialGroup().addComponent(pnlCabecera, javax.swing.GroupLayout.DEFAULT_SIZE, 1220, Short.MAX_VALUE))
            .addGroup(fondoLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(pnlContenido, javax.swing.GroupLayout.PREFERRED_SIZE, 1140, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(0, 0, Short.MAX_VALUE))
        );
        fondoLayout.setVerticalGroup(
            fondoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(fondoLayout.createSequentialGroup().addComponent(pnlCabecera, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(fondoLayout.createSequentialGroup().addGap(72, 72, 72).addComponent(pnlContenido, javax.swing.GroupLayout.DEFAULT_SIZE, 640, Short.MAX_VALUE))
        );

        pnlCabecera.setName("pnlCabecera"); // NOI18N
        pnlCabecera.setBackground(new java.awt.Color(255, 255, 255));
        javax.swing.GroupLayout pnlCabeceraLayout = new javax.swing.GroupLayout(pnlCabecera);
        pnlCabecera.setLayout(pnlCabeceraLayout);
        pnlCabeceraLayout.setHorizontalGroup(
            pnlCabeceraLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCabeceraLayout.createSequentialGroup().addGap(18, 18, 18).addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlCabeceraLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(btnSalir, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(18, 18, 18))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlCabeceraLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(btnMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(116, 116, 116))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlCabeceraLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(lblUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(234, 234, 234))
        );
        pnlCabeceraLayout.setVerticalGroup(
            pnlCabeceraLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCabeceraLayout.createSequentialGroup().addGap(12, 12, 12).addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlCabeceraLayout.createSequentialGroup().addGap(18, 18, 18).addComponent(btnSalir, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlCabeceraLayout.createSequentialGroup().addGap(18, 18, 18).addComponent(btnMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlCabeceraLayout.createSequentialGroup().addGap(26, 26, 26).addComponent(lblUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        lblLogo.setName("lblLogo"); // NOI18N
        lblLogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/logo_cabecera.png")));

        btnSalir.setName("btnSalir"); // NOI18N
        btnSalir.setText("Salir");
        btnSalir.setForeground(new java.awt.Color(20, 99, 63));
        btnSalir.setOpaque(false);
        btnSalir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSalirActionPerformed(evt);
            }
        });

        btnMenu.setName("btnMenu"); // NOI18N
        btnMenu.setText("← Menú");
        btnMenu.setForeground(new java.awt.Color(20, 99, 63));
        btnMenu.setOpaque(false);
        btnMenu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMenuActionPerformed(evt);
            }
        });

        lblUsuario.setName("lblUsuario"); // NOI18N
        lblUsuario.setText("usuario · ADM");
        lblUsuario.setForeground(new java.awt.Color(98, 112, 95));
        lblUsuario.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        pnlContenido.setName("pnlContenido"); // NOI18N
        pnlContenido.setOpaque(false);
        javax.swing.GroupLayout pnlContenidoLayout = new javax.swing.GroupLayout(pnlContenido);
        pnlContenido.setLayout(pnlContenidoLayout);
        pnlContenidoLayout.setHorizontalGroup(
            pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlContenidoLayout.createSequentialGroup().addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 800, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addComponent(pnlTarjetaForm, javax.swing.GroupLayout.DEFAULT_SIZE, 1140, Short.MAX_VALUE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addComponent(pnlTarjetaMov, javax.swing.GroupLayout.PREFERRED_SIZE, 700, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(716, 716, 716).addComponent(pnlTarjetaRes, javax.swing.GroupLayout.PREFERRED_SIZE, 424, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlContenidoLayout.setVerticalGroup(
            pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(6, 6, 6).addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(52, 52, 52).addComponent(pnlTarjetaForm, javax.swing.GroupLayout.PREFERRED_SIZE, 148, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(212, 212, 212).addComponent(pnlTarjetaMov, javax.swing.GroupLayout.DEFAULT_SIZE, 428, Short.MAX_VALUE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(212, 212, 212).addComponent(pnlTarjetaRes, javax.swing.GroupLayout.DEFAULT_SIZE, 428, Short.MAX_VALUE))
        );

        lblTitulo.setName("lblTitulo"); // NOI18N
        lblTitulo.setText("Caja Chica y Finanzas");
        lblTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblTitulo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/mini_caja.png")));
        lblTitulo.setIconTextGap(12);

        pnlTarjetaForm.setName("pnlTarjetaForm"); // NOI18N
        pnlTarjetaForm.setBackground(new java.awt.Color(255, 255, 255));
        javax.swing.GroupLayout pnlTarjetaFormLayout = new javax.swing.GroupLayout(pnlTarjetaForm);
        pnlTarjetaForm.setLayout(pnlTarjetaFormLayout);
        pnlTarjetaFormLayout.setHorizontalGroup(
            pnlTarjetaFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaFormLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(lblHForm, javax.swing.GroupLayout.PREFERRED_SIZE, 400, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaFormLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(lblNegSaldo, javax.swing.GroupLayout.PREFERRED_SIZE, 600, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(20, 20, 20))
            .addGroup(pnlTarjetaFormLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(lblEtSede, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFormLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(cmbSede, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFormLayout.createSequentialGroup().addGap(256, 256, 256).addComponent(lblEtTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFormLayout.createSequentialGroup().addGap(256, 256, 256).addComponent(cmbTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFormLayout.createSequentialGroup().addGap(412, 412, 412).addComponent(lblEtConcepto, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFormLayout.createSequentialGroup().addGap(412, 412, 412).addComponent(cmbConcepto, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFormLayout.createSequentialGroup().addGap(688, 688, 688).addComponent(lblEtDetalle, javax.swing.GroupLayout.PREFERRED_SIZE, 250, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFormLayout.createSequentialGroup().addGap(688, 688, 688).addComponent(txtDetalle, javax.swing.GroupLayout.PREFERRED_SIZE, 260, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFormLayout.createSequentialGroup().addGap(964, 964, 964).addComponent(lblEtMonto, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFormLayout.createSequentialGroup().addGap(964, 964, 964).addComponent(txtMonto, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFormLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(btnRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlTarjetaFormLayout.setVerticalGroup(
            pnlTarjetaFormLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaFormLayout.createSequentialGroup().addGap(10, 10, 10).addComponent(lblHForm, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFormLayout.createSequentialGroup().addGap(12, 12, 12).addComponent(lblNegSaldo, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFormLayout.createSequentialGroup().addGap(42, 42, 42).addComponent(lblEtSede, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFormLayout.createSequentialGroup().addGap(62, 62, 62).addComponent(cmbSede, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFormLayout.createSequentialGroup().addGap(42, 42, 42).addComponent(lblEtTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFormLayout.createSequentialGroup().addGap(62, 62, 62).addComponent(cmbTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFormLayout.createSequentialGroup().addGap(42, 42, 42).addComponent(lblEtConcepto, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFormLayout.createSequentialGroup().addGap(62, 62, 62).addComponent(cmbConcepto, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFormLayout.createSequentialGroup().addGap(42, 42, 42).addComponent(lblEtDetalle, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFormLayout.createSequentialGroup().addGap(62, 62, 62).addComponent(txtDetalle, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFormLayout.createSequentialGroup().addGap(42, 42, 42).addComponent(lblEtMonto, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFormLayout.createSequentialGroup().addGap(62, 62, 62).addComponent(txtMonto, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFormLayout.createSequentialGroup().addGap(104, 104, 104).addComponent(btnRegistrar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        lblHForm.setName("lblHForm"); // NOI18N
        lblHForm.setText("Nuevo movimiento");
        lblHForm.setForeground(new java.awt.Color(23, 35, 28));

        lblNegSaldo.setName("lblNegSaldo"); // NOI18N
        lblNegSaldo.setText("Saldo: S/ 0.00");
        lblNegSaldo.setForeground(new java.awt.Color(20, 99, 63));
        lblNegSaldo.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        lblEtSede.setName("lblEtSede"); // NOI18N
        lblEtSede.setText("Sede");
        lblEtSede.setForeground(new java.awt.Color(98, 112, 95));

        cmbSede.setName("cmbSede"); // NOI18N
        cmbSede.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbSedeActionPerformed(evt);
            }
        });

        lblEtTipo.setName("lblEtTipo"); // NOI18N
        lblEtTipo.setText("Tipo");
        lblEtTipo.setForeground(new java.awt.Color(98, 112, 95));

        cmbTipo.setName("cmbTipo"); // NOI18N
        cmbTipo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbTipoActionPerformed(evt);
            }
        });

        lblEtConcepto.setName("lblEtConcepto"); // NOI18N
        lblEtConcepto.setText("Concepto");
        lblEtConcepto.setForeground(new java.awt.Color(98, 112, 95));

        cmbConcepto.setName("cmbConcepto"); // NOI18N
        cmbConcepto.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Otros" }));

        lblEtDetalle.setName("lblEtDetalle"); // NOI18N
        lblEtDetalle.setText("Detalle");
        lblEtDetalle.setForeground(new java.awt.Color(98, 112, 95));

        txtDetalle.setName("txtDetalle"); // NOI18N

        lblEtMonto.setName("lblEtMonto"); // NOI18N
        lblEtMonto.setText("Monto (S/)");
        lblEtMonto.setForeground(new java.awt.Color(98, 112, 95));

        txtMonto.setName("txtMonto"); // NOI18N

        btnRegistrar.setName("btnRegistrar"); // NOI18N
        btnRegistrar.setText("Registrar movimiento");
        btnRegistrar.setBackground(new java.awt.Color(20, 99, 63));
        btnRegistrar.setForeground(new java.awt.Color(255, 255, 255));
        btnRegistrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistrarActionPerformed(evt);
            }
        });

        pnlTarjetaMov.setName("pnlTarjetaMov"); // NOI18N
        pnlTarjetaMov.setBackground(new java.awt.Color(255, 255, 255));
        javax.swing.GroupLayout pnlTarjetaMovLayout = new javax.swing.GroupLayout(pnlTarjetaMov);
        pnlTarjetaMov.setLayout(pnlTarjetaMovLayout);
        pnlTarjetaMovLayout.setHorizontalGroup(
            pnlTarjetaMovLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaMovLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(lblHMov, javax.swing.GroupLayout.PREFERRED_SIZE, 600, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaMovLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(scrMov, javax.swing.GroupLayout.DEFAULT_SIZE, 660, Short.MAX_VALUE).addGap(20, 20, 20))
            .addGroup(pnlTarjetaMovLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(btnCopiar, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlTarjetaMovLayout.setVerticalGroup(
            pnlTarjetaMovLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaMovLayout.createSequentialGroup().addGap(10, 10, 10).addComponent(lblHMov, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaMovLayout.createSequentialGroup().addGap(42, 42, 42).addComponent(scrMov, javax.swing.GroupLayout.DEFAULT_SIZE, 300, Short.MAX_VALUE).addGap(62, 62, 62))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaMovLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(btnCopiar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(14, 14, 14))
        );

        lblHMov.setName("lblHMov"); // NOI18N
        lblHMov.setText("Movimientos de la sede (los más recientes primero)");
        lblHMov.setForeground(new java.awt.Color(23, 35, 28));

        tblMov.setName("tblMov"); // NOI18N
        tblMov.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "Fecha", "Tipo", "Concepto", "Detalle", "Monto"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrMov.setViewportView(tblMov);

        btnCopiar.setName("btnCopiar"); // NOI18N
        btnCopiar.setText("Copiar para Excel");
        btnCopiar.setForeground(new java.awt.Color(27, 94, 155));
        btnCopiar.setOpaque(false);
        btnCopiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCopiarActionPerformed(evt);
            }
        });

        pnlTarjetaRes.setName("pnlTarjetaRes"); // NOI18N
        pnlTarjetaRes.setBackground(new java.awt.Color(255, 255, 255));
        javax.swing.GroupLayout pnlTarjetaResLayout = new javax.swing.GroupLayout(pnlTarjetaRes);
        pnlTarjetaRes.setLayout(pnlTarjetaResLayout);
        pnlTarjetaResLayout.setHorizontalGroup(
            pnlTarjetaResLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaResLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(lblHRes, javax.swing.GroupLayout.PREFERRED_SIZE, 340, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaResLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(scrResumen, javax.swing.GroupLayout.DEFAULT_SIZE, 384, Short.MAX_VALUE).addGap(20, 20, 20))
            .addGroup(pnlTarjetaResLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(lblNegTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 384, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlTarjetaResLayout.setVerticalGroup(
            pnlTarjetaResLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaResLayout.createSequentialGroup().addGap(10, 10, 10).addComponent(lblHRes, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaResLayout.createSequentialGroup().addGap(42, 42, 42).addComponent(scrResumen, javax.swing.GroupLayout.DEFAULT_SIZE, 300, Short.MAX_VALUE).addGap(62, 62, 62))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaResLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(lblNegTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(22, 22, 22))
        );

        lblHRes.setName("lblHRes"); // NOI18N
        lblHRes.setText("Reporte de saldo por sede");
        lblHRes.setForeground(new java.awt.Color(23, 35, 28));

        tblResumen.setName("tblResumen"); // NOI18N
        tblResumen.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "Sede", "Ingresos", "Egresos", "Saldo"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrResumen.setViewportView(tblResumen);

        lblNegTotal.setName("lblNegTotal"); // NOI18N
        lblNegTotal.setText("Saldo total: S/ 0.00");
        lblNegTotal.setForeground(new java.awt.Color(23, 35, 28));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(fondo, javax.swing.GroupLayout.DEFAULT_SIZE, 1220, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(fondo, javax.swing.GroupLayout.DEFAULT_SIZE, 712, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnSalirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSalirActionPerformed
        Ventanas.cerrarSesion();
    }//GEN-LAST:event_btnSalirActionPerformed

    private void btnMenuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMenuActionPerformed
        Ventanas.volverAlMenu(this);
    }//GEN-LAST:event_btnMenuActionPerformed

    private void cmbSedeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbSedeActionPerformed
        if (!cargando) {
            refrescar();
        }
    }//GEN-LAST:event_cmbSedeActionPerformed

    private void cmbTipoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbTipoActionPerformed
        if (!cargando) {
            cargarConceptos();
        }
    }//GEN-LAST:event_cmbTipoActionPerformed

    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarActionPerformed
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
                String.valueOf(cmbConcepto.getSelectedItem()), txtDetalle.getText().trim(), monto, ""));
        txtDetalle.setText("");
        txtMonto.setText("");
        DatosCompartidos.notificarCambio();
    }//GEN-LAST:event_btnRegistrarActionPerformed

    private void btnCopiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCopiarActionPerformed
        Exportador.copiar(tblMov, this);
    }//GEN-LAST:event_btnCopiarActionPerformed


    private void aviso(String m) {
        javax.swing.JOptionPane.showMessageDialog(this, m, "Caja chica", javax.swing.JOptionPane.WARNING_MESSAGE);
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
        double saldo = Finanzas.saldoSede(sede);
        lblNegSaldo.setText("Saldo de " + DatosCompartidos.nombreSede(sede) + ": " + Formato.dinero(saldo));
        lblNegSaldo.setForeground(saldo < 0 ? Estilo.ROJO : Estilo.VERDE);
        java.util.List<Object[]> filas = new java.util.ArrayList<>();
        for (int i = DatosCompartidos.CAJA.size() - 1; i >= 0; i--) {
            MovimientoCaja m = DatosCompartidos.CAJA.get(i);
            if (m.getSedeId().equals(sede)) {
                filas.add(new Object[]{Formato.fecha(m.getFecha()), m.isIngreso() ? "Ingreso" : "Egreso", m.getConcepto(),
                    m.getDetalle(), (m.isIngreso() ? "+ " : "- ") + Formato.dinero(m.getMonto())});
            }
        }
        modelo.setFilas(filas);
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
        lblNegTotal.setText("Saldo total: " + Formato.dinero(total));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCopiar;
    private javax.swing.JButton btnMenu;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JButton btnSalir;
    private javax.swing.JComboBox<String> cmbConcepto;
    private javax.swing.JComboBox<Opcion> cmbSede;
    private javax.swing.JComboBox<Opcion> cmbTipo;
    private javax.swing.JPanel fondo;
    private javax.swing.JLabel lblEtConcepto;
    private javax.swing.JLabel lblEtDetalle;
    private javax.swing.JLabel lblEtMonto;
    private javax.swing.JLabel lblEtSede;
    private javax.swing.JLabel lblEtTipo;
    private javax.swing.JLabel lblHForm;
    private javax.swing.JLabel lblHMov;
    private javax.swing.JLabel lblHRes;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblNegSaldo;
    private javax.swing.JLabel lblNegTotal;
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
    private javax.swing.JTextField txtDetalle;
    private javax.swing.JTextField txtMonto;
    // End of variables declaration//GEN-END:variables
}
