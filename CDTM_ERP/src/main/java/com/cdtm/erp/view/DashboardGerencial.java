package com.cdtm.erp.view;

import com.cdtm.erp.util.*;
import com.cdtm.erp.service.DatosCompartidos;
import com.cdtm.erp.model.Alumno;

/**
 * Balance de utilidad neta: descuenta alquileres, planillas y costos de confección.
 *
 * Formulario NetBeans (JFrame Form): diseño en la pestaña Design ({@code DashboardGerencial.form}) y lógica en la pestaña Source.
 */
public class DashboardGerencial extends javax.swing.JFrame {

    private ModeloSoloLectura modelo;
    private final GraficoBarras grafUtilidad = new GraficoBarras();
    private final GraficoBarras grafMatriculas = new GraficoBarras();
    private final java.util.List<java.time.YearMonth> meses = new java.util.ArrayList<>();
    private boolean cargando;

    public DashboardGerencial() {
        initComponents();
        modelo = new ModeloSoloLectura("Sede", "Ingresos", "Alquiler", "Planilla", "Costo kits", "Otros egresos",
                "Utilidad neta", "Rendimiento");
        tblBalance.setModel(modelo);
        pnlGrafUtilidad.setLayout(new java.awt.BorderLayout());
        pnlGrafUtilidad.add(grafUtilidad, java.awt.BorderLayout.CENTER);
        pnlGrafMatriculas.setLayout(new java.awt.BorderLayout());
        pnlGrafMatriculas.add(grafMatriculas, java.awt.BorderLayout.CENTER);
        java.util.List<Opcion> opc = new java.util.ArrayList<>();
        java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("MMMM yyyy", new java.util.Locale("es", "PE"));
        for (int i = 0; i < 12; i++) {
            java.time.YearMonth m = java.time.YearMonth.now().minusMonths(i);
            meses.add(m);
            String t = m.format(fmt);
            opc.add(new Opcion(m.toString(), Character.toUpperCase(t.charAt(0)) + t.substring(1)));
        }
        Combos.llenar(cmbMes, opc, java.time.YearMonth.now().toString());
        Marco.instalar(this, btnMenu, btnSalir, lblLogo, lblUsuario, this::refrescar);
     Estilo.anchos(tblBalance, 130, 120, 120, 120, 120, 130, 130, 230);
        tblBalance.setDefaultRenderer(Object.class, new Estilo.CeldaRenderer() {
            @Override
            protected java.awt.Color colorTexto(javax.swing.JTable t, int fv, int cv, Object valor) {
                int col = t.convertColumnIndexToModel(cv);
                if (col == 6 || col == 7) {
                    Object u = t.getValueAt(fv, t.convertColumnIndexToView(6));
                    return String.valueOf(u).contains("-") ? Estilo.ROJO : Estilo.VERDE;
                }
                return null;
            }
        });
        tblBalance.getColumnModel().getColumn(7).setCellRenderer(new BarraRendimientoRenderer());
        grafUtilidad.setOyente(i -> {
            java.util.List<java.time.YearMonth> seis = ultimosSeis();
            if (i >= 0 && i < seis.size()) {
                for (int k = 0; k < cmbMes.getItemCount(); k++) {
                    if (cmbMes.getItemAt(k).clave.equals(seis.get(i).toString())) {
                        cmbMes.setSelectedIndex(k);
                    }
                }
            }
        });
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
        pnlTarjetaMes = new javax.swing.JPanel();
        lblEtMes = new javax.swing.JLabel();
        cmbMes = new javax.swing.JComboBox<>();
        lblFormula = new javax.swing.JLabel();
        pnlTarjetaBalance = new javax.swing.JPanel();
        lblHBalance = new javax.swing.JLabel();
        scrBalance = new javax.swing.JScrollPane();
        tblBalance = new javax.swing.JTable();
        lblNegTotal = new javax.swing.JLabel();
        pnlTarjetaGraf1 = new javax.swing.JPanel();
        lblHGraf1 = new javax.swing.JLabel();
        pnlGrafUtilidad = new javax.swing.JPanel();
        pnlTarjetaGraf2 = new javax.swing.JPanel();
        lblHGraf2 = new javax.swing.JLabel();
        pnlGrafMatriculas = new javax.swing.JPanel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        setTitle("ERP · Consorcio Deportivo Madrid Trujillo — Dashboard Gerencial");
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
            .addGroup(pnlContenidoLayout.createSequentialGroup().addComponent(pnlTarjetaMes, javax.swing.GroupLayout.DEFAULT_SIZE, 1140, Short.MAX_VALUE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addComponent(pnlTarjetaBalance, javax.swing.GroupLayout.DEFAULT_SIZE, 1140, Short.MAX_VALUE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addComponent(pnlTarjetaGraf1, javax.swing.GroupLayout.PREFERRED_SIZE, 560, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(580, 580, 580).addComponent(pnlTarjetaGraf2, javax.swing.GroupLayout.PREFERRED_SIZE, 560, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlContenidoLayout.setVerticalGroup(
            pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(6, 6, 6).addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(52, 52, 52).addComponent(pnlTarjetaMes, javax.swing.GroupLayout.PREFERRED_SIZE, 68, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(130, 130, 130).addComponent(pnlTarjetaBalance, javax.swing.GroupLayout.PREFERRED_SIZE, 262, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(402, 402, 402).addComponent(pnlTarjetaGraf1, javax.swing.GroupLayout.DEFAULT_SIZE, 238, Short.MAX_VALUE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(402, 402, 402).addComponent(pnlTarjetaGraf2, javax.swing.GroupLayout.DEFAULT_SIZE, 238, Short.MAX_VALUE))
        );

        lblTitulo.setName("lblTitulo"); // NOI18N
        lblTitulo.setText("Dashboard Gerencial");
        lblTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblTitulo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/mini_ger.png")));
        lblTitulo.setIconTextGap(12);

        pnlTarjetaMes.setName("pnlTarjetaMes"); // NOI18N
        pnlTarjetaMes.setBackground(new java.awt.Color(255, 255, 255));
        javax.swing.GroupLayout pnlTarjetaMesLayout = new javax.swing.GroupLayout(pnlTarjetaMes);
        pnlTarjetaMes.setLayout(pnlTarjetaMesLayout);
        pnlTarjetaMesLayout.setHorizontalGroup(
            pnlTarjetaMesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaMesLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(lblEtMes, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaMesLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(cmbMes, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaMesLayout.createSequentialGroup().addGap(240, 240, 240).addComponent(lblFormula, javax.swing.GroupLayout.PREFERRED_SIZE, 880, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlTarjetaMesLayout.setVerticalGroup(
            pnlTarjetaMesLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaMesLayout.createSequentialGroup().addGap(8, 8, 8).addComponent(lblEtMes, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaMesLayout.createSequentialGroup().addGap(28, 28, 28).addComponent(cmbMes, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaMesLayout.createSequentialGroup().addGap(30, 30, 30).addComponent(lblFormula, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        lblEtMes.setName("lblEtMes"); // NOI18N
        lblEtMes.setText("Mes a analizar");
        lblEtMes.setForeground(new java.awt.Color(98, 112, 95));

        cmbMes.setName("cmbMes"); // NOI18N
        cmbMes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmbMesActionPerformed(evt);
            }
        });

        lblFormula.setName("lblFormula"); // NOI18N
        lblFormula.setText("Utilidad neta = Ingresos − Alquileres − Planilla − Costo de kits − Otros egresos");
        lblFormula.setForeground(new java.awt.Color(98, 112, 95));

        pnlTarjetaBalance.setName("pnlTarjetaBalance"); // NOI18N
        pnlTarjetaBalance.setBackground(new java.awt.Color(255, 255, 255));
        javax.swing.GroupLayout pnlTarjetaBalanceLayout = new javax.swing.GroupLayout(pnlTarjetaBalance);
        pnlTarjetaBalance.setLayout(pnlTarjetaBalanceLayout);
        pnlTarjetaBalanceLayout.setHorizontalGroup(
            pnlTarjetaBalanceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaBalanceLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(lblHBalance, javax.swing.GroupLayout.PREFERRED_SIZE, 500, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaBalanceLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(scrBalance, javax.swing.GroupLayout.DEFAULT_SIZE, 1100, Short.MAX_VALUE).addGap(20, 20, 20))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaBalanceLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(lblNegTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 700, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(20, 20, 20))
        );
        pnlTarjetaBalanceLayout.setVerticalGroup(
            pnlTarjetaBalanceLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaBalanceLayout.createSequentialGroup().addGap(8, 8, 8).addComponent(lblHBalance, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaBalanceLayout.createSequentialGroup().addGap(36, 36, 36).addComponent(scrBalance, javax.swing.GroupLayout.DEFAULT_SIZE, 190, Short.MAX_VALUE).addGap(40, 40, 40))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaBalanceLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(lblNegTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(10, 10, 10))
        );

        lblHBalance.setName("lblHBalance"); // NOI18N
        lblHBalance.setText("Balance de utilidad por sede");
        lblHBalance.setForeground(new java.awt.Color(23, 35, 28));

        tblBalance.setName("tblBalance"); // NOI18N
        tblBalance.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "Sede", "Ingresos", "Alquiler", "Planilla", "Costo kits", "Otros egresos", "Utilidad neta", "Rendimiento"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrBalance.setViewportView(tblBalance);

        lblNegTotal.setName("lblNegTotal"); // NOI18N
        lblNegTotal.setText("Utilidad neta total del mes: S/ 0.00");
        lblNegTotal.setForeground(new java.awt.Color(23, 35, 28));
        lblNegTotal.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        pnlTarjetaGraf1.setName("pnlTarjetaGraf1"); // NOI18N
        pnlTarjetaGraf1.setBackground(new java.awt.Color(255, 255, 255));
        javax.swing.GroupLayout pnlTarjetaGraf1Layout = new javax.swing.GroupLayout(pnlTarjetaGraf1);
        pnlTarjetaGraf1.setLayout(pnlTarjetaGraf1Layout);
        pnlTarjetaGraf1Layout.setHorizontalGroup(
            pnlTarjetaGraf1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaGraf1Layout.createSequentialGroup().addGap(20, 20, 20).addComponent(lblHGraf1, javax.swing.GroupLayout.PREFERRED_SIZE, 520, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaGraf1Layout.createSequentialGroup().addGap(20, 20, 20).addComponent(pnlGrafUtilidad, javax.swing.GroupLayout.DEFAULT_SIZE, 520, Short.MAX_VALUE).addGap(20, 20, 20))
        );
        pnlTarjetaGraf1Layout.setVerticalGroup(
            pnlTarjetaGraf1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaGraf1Layout.createSequentialGroup().addGap(8, 8, 8).addComponent(lblHGraf1, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaGraf1Layout.createSequentialGroup().addGap(36, 36, 36).addComponent(pnlGrafUtilidad, javax.swing.GroupLayout.DEFAULT_SIZE, 190, Short.MAX_VALUE).addGap(12, 12, 12))
        );

        lblHGraf1.setName("lblHGraf1"); // NOI18N
        lblHGraf1.setText("Utilidad neta por mes (clic en una barra para ver ese mes)");
        lblHGraf1.setForeground(new java.awt.Color(23, 35, 28));

        pnlGrafUtilidad.setName("pnlGrafUtilidad"); // NOI18N
        pnlGrafUtilidad.setBackground(new java.awt.Color(255, 255, 255));
        javax.swing.GroupLayout pnlGrafUtilidadLayout = new javax.swing.GroupLayout(pnlGrafUtilidad);
        pnlGrafUtilidad.setLayout(pnlGrafUtilidadLayout);
        pnlGrafUtilidadLayout.setHorizontalGroup(
            pnlGrafUtilidadLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 520, Short.MAX_VALUE)
        );
        pnlGrafUtilidadLayout.setVerticalGroup(
            pnlGrafUtilidadLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 190, Short.MAX_VALUE)
        );

        pnlTarjetaGraf2.setName("pnlTarjetaGraf2"); // NOI18N
        pnlTarjetaGraf2.setBackground(new java.awt.Color(255, 255, 255));
        javax.swing.GroupLayout pnlTarjetaGraf2Layout = new javax.swing.GroupLayout(pnlTarjetaGraf2);
        pnlTarjetaGraf2.setLayout(pnlTarjetaGraf2Layout);
        pnlTarjetaGraf2Layout.setHorizontalGroup(
            pnlTarjetaGraf2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaGraf2Layout.createSequentialGroup().addGap(20, 20, 20).addComponent(lblHGraf2, javax.swing.GroupLayout.PREFERRED_SIZE, 520, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaGraf2Layout.createSequentialGroup().addGap(20, 20, 20).addComponent(pnlGrafMatriculas, javax.swing.GroupLayout.DEFAULT_SIZE, 520, Short.MAX_VALUE).addGap(20, 20, 20))
        );
        pnlTarjetaGraf2Layout.setVerticalGroup(
            pnlTarjetaGraf2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaGraf2Layout.createSequentialGroup().addGap(8, 8, 8).addComponent(lblHGraf2, javax.swing.GroupLayout.PREFERRED_SIZE, 24, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaGraf2Layout.createSequentialGroup().addGap(36, 36, 36).addComponent(pnlGrafMatriculas, javax.swing.GroupLayout.DEFAULT_SIZE, 190, Short.MAX_VALUE).addGap(12, 12, 12))
        );

        lblHGraf2.setName("lblHGraf2"); // NOI18N
        lblHGraf2.setText("Matrículas registradas por mes");
        lblHGraf2.setForeground(new java.awt.Color(23, 35, 28));

        pnlGrafMatriculas.setName("pnlGrafMatriculas"); // NOI18N
        pnlGrafMatriculas.setBackground(new java.awt.Color(255, 255, 255));
        javax.swing.GroupLayout pnlGrafMatriculasLayout = new javax.swing.GroupLayout(pnlGrafMatriculas);
        pnlGrafMatriculas.setLayout(pnlGrafMatriculasLayout);
        pnlGrafMatriculasLayout.setHorizontalGroup(
            pnlGrafMatriculasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 520, Short.MAX_VALUE)
        );
        pnlGrafMatriculasLayout.setVerticalGroup(
            pnlGrafMatriculasLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 190, Short.MAX_VALUE)
        );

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

    private void cmbMesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbMesActionPerformed
        if (!cargando) {
            refrescar();
        }
    }//GEN-LAST:event_cmbMesActionPerformed


    private java.util.List<java.time.YearMonth> ultimosSeis() {
        java.util.List<java.time.YearMonth> l = new java.util.ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            l.add(java.time.YearMonth.now().minusMonths(i));
        }
        return l;
    }

    private void refrescar() {
        if (modelo == null) {
            return;
        }
        java.time.YearMonth mes = java.time.YearMonth.parse(Combos.clave(cmbMes));
        java.util.List<Finanzas.ResumenSede> rs = Finanzas.resumenMes(mes);
        double max = 1;
        for (Finanzas.ResumenSede r : rs) {
            max = Math.max(max, Math.abs(r.utilidad));
        }
        java.util.List<Object[]> filas = new java.util.ArrayList<>();
        double total = 0;
       for (Finanzas.ResumenSede r : rs) {
            total += r.utilidad;
            double ratio = max == 0 ? 0 : (r.utilidad / max);
            filas.add(new Object[]{
                r.sede.getNombre(),
                Formato.dinero(r.ingresos),
                Formato.dinero(r.alquiler),
                Formato.dinero(r.planilla),
                Formato.dinero(r.costoKits),
                Formato.dinero(r.otrosEgresos),
                r.utilidad < 0 ? "-" + Formato.dinero(-r.utilidad) : Formato.dinero(r.utilidad),
                Double.valueOf(ratio)
            });
        }
        modelo.setFilas(filas);
        lblNegTotal.setText("Utilidad neta total del mes: " + (total < 0 ? "-" + Formato.dinero(-total) : Formato.dinero(total)));
        lblNegTotal.setForeground(total < 0 ? Estilo.ROJO : Estilo.VERDE);

        java.util.List<GraficoBarras.Barra> b1 = new java.util.ArrayList<>();
        java.time.format.DateTimeFormatter corto = java.time.format.DateTimeFormatter.ofPattern("MMM", new java.util.Locale("es", "PE"));
        for (java.time.YearMonth m : ultimosSeis()) {
            double u = Finanzas.utilidadMes(m);
            b1.add(new GraficoBarras.Barra(m.format(corto), m.toString(), u, (u < 0 ? "-" : "") + Formato.dinero(Math.abs(u))));
        }
        grafUtilidad.setBarras(b1);
        java.util.List<GraficoBarras.Barra> b2 = new java.util.ArrayList<>();
        int anio = java.time.LocalDate.now().getYear();
        for (int mm = 1; mm <= 12; mm++) {
            int c = 0;
            for (Alumno a : DatosCompartidos.ALUMNOS) {
                if (a.getFechaRegistro() != null && a.getFechaRegistro().getYear() == anio && a.getFechaRegistro().getMonthValue() == mm) {
                    c++;
                }
            }
            java.time.YearMonth m = java.time.YearMonth.of(anio, mm);
            b2.add(new GraficoBarras.Barra(m.format(corto), m.toString(), c, c + (c == 1 ? " matrícula" : " matrículas")));
        }
        grafMatriculas.setBarras(b2);
    }
/** Pinta una barra horizontal proporcional sin depender de glifos Unicode de la fuente. */
    private static class BarraRendimientoRenderer extends javax.swing.JComponent
            implements javax.swing.table.TableCellRenderer {

        private double ratio;
        private java.awt.Color fondo = java.awt.Color.WHITE;

        @Override
        public java.awt.Component getTableCellRendererComponent(javax.swing.JTable t, Object v,
                boolean sel, boolean foco, int fila, int col) {
            ratio = v instanceof Number ? ((Number) v).doubleValue() : 0.0;
            fondo = sel ? Estilo.VERDE_CLARO : (fila % 2 == 0 ? java.awt.Color.WHITE : Estilo.CEBRA);
            return this;
        }

        @Override
        protected void paintComponent(java.awt.Graphics g) {
            java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fondo);
            g2.fillRect(0, 0, getWidth(), getHeight());

            int margenX = 12;
            int anchoTotal = Math.max(20, getWidth() - margenX * 2);
            int altoBarra = 10;
            int y = (getHeight() - altoBarra) / 2;

            // Pista de fondo
            g2.setColor(new java.awt.Color(0xE8EEEA));
            g2.fillRoundRect(margenX, y, anchoTotal, altoBarra, 8, 8);

            // Barra proporcional (verde positiva, roja negativa)
            double mag = Math.min(1.0, Math.abs(ratio));
            if (mag > 0.001) {
                int w = Math.max(8, (int) Math.round(mag * anchoTotal));
                g2.setColor(ratio < 0 ? Estilo.ROJO : Estilo.VERDE);
                g2.fillRoundRect(margenX, y, w, altoBarra, 8, 8);
            }
            g2.dispose();
        }
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnMenu;
    private javax.swing.JButton btnSalir;
    private javax.swing.JComboBox<Opcion> cmbMes;
    private javax.swing.JPanel fondo;
    private javax.swing.JLabel lblEtMes;
    private javax.swing.JLabel lblFormula;
    private javax.swing.JLabel lblHBalance;
    private javax.swing.JLabel lblHGraf1;
    private javax.swing.JLabel lblHGraf2;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblNegTotal;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblUsuario;
    private javax.swing.JPanel pnlCabecera;
    private javax.swing.JPanel pnlContenido;
    private javax.swing.JPanel pnlGrafMatriculas;
    private javax.swing.JPanel pnlGrafUtilidad;
    private javax.swing.JPanel pnlTarjetaBalance;
    private javax.swing.JPanel pnlTarjetaGraf1;
    private javax.swing.JPanel pnlTarjetaGraf2;
    private javax.swing.JPanel pnlTarjetaMes;
    private javax.swing.JScrollPane scrBalance;
    private javax.swing.JTable tblBalance;
    // End of variables declaration//GEN-END:variables
}
