package com.cdtm.erp.view;

import com.cdtm.erp.util.*;
import com.cdtm.erp.service.DatosCompartidos;
import com.cdtm.erp.model.Alumno;

/**
 * Menú principal: indicadores y acceso a los 9 módulos.
 *
 * Formulario NetBeans (JFrame Form): diseño en la pestaña Design ({@code MenuPrincipal.form}) y lógica en la pestaña Source.
 */
public class MenuPrincipal extends javax.swing.JFrame {

    public MenuPrincipal() {
        initComponents();
        Marco.instalar(this, null, btnSalir, lblLogo, lblUsuario, this::refrescar);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        fondo = new com.cdtm.erp.util.FondoDegradado();
        pnlCabecera = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        btnSalir = new javax.swing.JButton();
        lblUsuario = new javax.swing.JLabel();
        pnlContenido = new javax.swing.JPanel();
        tileKpiActivos = new javax.swing.JButton();
        tileKpiPendientes = new javax.swing.JButton();
        tileKpiMorosos = new javax.swing.JButton();
        tileSedes = new javax.swing.JButton();
        tilePersonal = new javax.swing.JButton();
        tileHorarios = new javax.swing.JButton();
        tileMat = new javax.swing.JButton();
        tileDir = new javax.swing.JButton();
        tileAsis = new javax.swing.JButton();
        tileKits = new javax.swing.JButton();
        tileCaja = new javax.swing.JButton();
        tileGer = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        setTitle("ERP · Consorcio Deportivo Madrid Trujillo");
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
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlCabeceraLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(lblUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(120, 120, 120))
        );
        pnlCabeceraLayout.setVerticalGroup(
            pnlCabeceraLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCabeceraLayout.createSequentialGroup().addGap(12, 12, 12).addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlCabeceraLayout.createSequentialGroup().addGap(18, 18, 18).addComponent(btnSalir, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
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
            .addGroup(pnlContenidoLayout.createSequentialGroup().addComponent(tileKpiActivos, javax.swing.GroupLayout.PREFERRED_SIZE, 368, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(386, 386, 386).addComponent(tileKpiPendientes, javax.swing.GroupLayout.PREFERRED_SIZE, 368, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(772, 772, 772).addComponent(tileKpiMorosos, javax.swing.GroupLayout.PREFERRED_SIZE, 368, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addComponent(tileSedes, javax.swing.GroupLayout.PREFERRED_SIZE, 368, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(386, 386, 386).addComponent(tilePersonal, javax.swing.GroupLayout.PREFERRED_SIZE, 368, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(772, 772, 772).addComponent(tileHorarios, javax.swing.GroupLayout.PREFERRED_SIZE, 368, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addComponent(tileMat, javax.swing.GroupLayout.PREFERRED_SIZE, 368, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(386, 386, 386).addComponent(tileDir, javax.swing.GroupLayout.PREFERRED_SIZE, 368, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(772, 772, 772).addComponent(tileAsis, javax.swing.GroupLayout.PREFERRED_SIZE, 368, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addComponent(tileKits, javax.swing.GroupLayout.PREFERRED_SIZE, 368, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(386, 386, 386).addComponent(tileCaja, javax.swing.GroupLayout.PREFERRED_SIZE, 368, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(772, 772, 772).addComponent(tileGer, javax.swing.GroupLayout.PREFERRED_SIZE, 368, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlContenidoLayout.setVerticalGroup(
            pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(10, 10, 10).addComponent(tileKpiActivos, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(10, 10, 10).addComponent(tileKpiPendientes, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(10, 10, 10).addComponent(tileKpiMorosos, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(124, 124, 124).addComponent(tileSedes, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(124, 124, 124).addComponent(tilePersonal, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(124, 124, 124).addComponent(tileHorarios, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(276, 276, 276).addComponent(tileMat, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(276, 276, 276).addComponent(tileDir, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(276, 276, 276).addComponent(tileAsis, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(428, 428, 428).addComponent(tileKits, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(428, 428, 428).addComponent(tileCaja, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(428, 428, 428).addComponent(tileGer, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        tileKpiActivos.setName("tileKpiActivos"); // NOI18N
        tileKpiActivos.setText("<html><center><span style='font-size:30px;color:#4fc58a'>6</span><br><b>Alumnos activos</b></center></html>");
        tileKpiActivos.setBackground(new java.awt.Color(27, 42, 32));
        tileKpiActivos.setForeground(new java.awt.Color(232, 239, 233));
        tileKpiActivos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tileKpiActivosActionPerformed(evt);
            }
        });

        tileKpiPendientes.setName("tileKpiPendientes"); // NOI18N
        tileKpiPendientes.setText("<html><center><span style='font-size:30px;color:#ff7a80'>5</span><br><b>Con datos pendientes</b></center></html>");
        tileKpiPendientes.setBackground(new java.awt.Color(27, 42, 32));
        tileKpiPendientes.setForeground(new java.awt.Color(232, 239, 233));
        tileKpiPendientes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tileKpiPendientesActionPerformed(evt);
            }
        });

        tileKpiMorosos.setName("tileKpiMorosos"); // NOI18N
        tileKpiMorosos.setText("<html><center><span style='font-size:30px;color:#ff7a80'>2</span><br><b>Morosos</b></center></html>");
        tileKpiMorosos.setBackground(new java.awt.Color(27, 42, 32));
        tileKpiMorosos.setForeground(new java.awt.Color(232, 239, 233));
        tileKpiMorosos.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tileKpiMorososActionPerformed(evt);
            }
        });

        tileSedes.setName("tileSedes"); // NOI18N
        tileSedes.setText("<html><center><b>Sedes y Alquileres</b></center></html>");
        tileSedes.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/icono_sedes.png")));
        tileSedes.setBackground(new java.awt.Color(27, 42, 32));
        tileSedes.setForeground(new java.awt.Color(232, 239, 233));
        tileSedes.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        tileSedes.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        tileSedes.setIconTextGap(10);
        tileSedes.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tileSedesActionPerformed(evt);
            }
        });

        tilePersonal.setName("tilePersonal"); // NOI18N
        tilePersonal.setText("<html><center><b>Personal y Planillas</b></center></html>");
        tilePersonal.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/icono_personal.png")));
        tilePersonal.setBackground(new java.awt.Color(27, 42, 32));
        tilePersonal.setForeground(new java.awt.Color(232, 239, 233));
        tilePersonal.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        tilePersonal.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        tilePersonal.setIconTextGap(10);
        tilePersonal.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tilePersonalActionPerformed(evt);
            }
        });

        tileHorarios.setName("tileHorarios"); // NOI18N
        tileHorarios.setText("<html><center><b>Horarios y Categorías</b></center></html>");
        tileHorarios.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/icono_horarios.png")));
        tileHorarios.setBackground(new java.awt.Color(27, 42, 32));
        tileHorarios.setForeground(new java.awt.Color(232, 239, 233));
        tileHorarios.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        tileHorarios.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        tileHorarios.setIconTextGap(10);
        tileHorarios.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tileHorariosActionPerformed(evt);
            }
        });

        tileMat.setName("tileMat"); // NOI18N
        tileMat.setText("<html><center><b>Matrículas y Alumnos</b></center></html>");
        tileMat.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/icono_mat.png")));
        tileMat.setBackground(new java.awt.Color(27, 42, 32));
        tileMat.setForeground(new java.awt.Color(232, 239, 233));
        tileMat.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        tileMat.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        tileMat.setIconTextGap(10);
        tileMat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tileMatActionPerformed(evt);
            }
        });

        tileDir.setName("tileDir"); // NOI18N
        tileDir.setText("<html><center><b>Directorio de Alumnos</b></center></html>");
        tileDir.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/icono_dir.png")));
        tileDir.setBackground(new java.awt.Color(27, 42, 32));
        tileDir.setForeground(new java.awt.Color(232, 239, 233));
        tileDir.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        tileDir.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        tileDir.setIconTextGap(10);
        tileDir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tileDirActionPerformed(evt);
            }
        });

        tileAsis.setName("tileAsis"); // NOI18N
        tileAsis.setText("<html><center><b>Toma de Asistencias</b></center></html>");
        tileAsis.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/icono_asis.png")));
        tileAsis.setBackground(new java.awt.Color(27, 42, 32));
        tileAsis.setForeground(new java.awt.Color(232, 239, 233));
        tileAsis.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        tileAsis.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        tileAsis.setIconTextGap(10);
        tileAsis.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tileAsisActionPerformed(evt);
            }
        });

        tileKits.setName("tileKits"); // NOI18N
        tileKits.setText("<html><center><b>Ventas de Indumentaria</b></center></html>");
        tileKits.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/icono_kits.png")));
        tileKits.setBackground(new java.awt.Color(27, 42, 32));
        tileKits.setForeground(new java.awt.Color(232, 239, 233));
        tileKits.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        tileKits.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        tileKits.setIconTextGap(10);
        tileKits.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tileKitsActionPerformed(evt);
            }
        });

        tileCaja.setName("tileCaja"); // NOI18N
        tileCaja.setText("<html><center><b>Caja Chica y Finanzas</b></center></html>");
        tileCaja.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/icono_caja.png")));
        tileCaja.setBackground(new java.awt.Color(27, 42, 32));
        tileCaja.setForeground(new java.awt.Color(232, 239, 233));
        tileCaja.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        tileCaja.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        tileCaja.setIconTextGap(10);
        tileCaja.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tileCajaActionPerformed(evt);
            }
        });

        tileGer.setName("tileGer"); // NOI18N
        tileGer.setText("<html><center><b>Dashboard Gerencial</b></center></html>");
        tileGer.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/icono_ger.png")));
        tileGer.setBackground(new java.awt.Color(27, 42, 32));
        tileGer.setForeground(new java.awt.Color(232, 239, 233));
        tileGer.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        tileGer.setVerticalTextPosition(javax.swing.SwingConstants.BOTTOM);
        tileGer.setIconTextGap(10);
        tileGer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                tileGerActionPerformed(evt);
            }
        });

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

    private void tileKpiActivosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tileKpiActivosActionPerformed
        Ventanas.abrirDirectorio("Activo", null);
    }//GEN-LAST:event_tileKpiActivosActionPerformed

    private void tileKpiPendientesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tileKpiPendientesActionPerformed
        Ventanas.abrirDirectorio("Incompleto", null);
    }//GEN-LAST:event_tileKpiPendientesActionPerformed

    private void tileKpiMorososActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tileKpiMorososActionPerformed
        Ventanas.abrirDirectorio("Activo", "Moroso");
    }//GEN-LAST:event_tileKpiMorososActionPerformed

    private void tileSedesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tileSedesActionPerformed
        Ventanas.abrirModulo("sedes");
    }//GEN-LAST:event_tileSedesActionPerformed

    private void tilePersonalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tilePersonalActionPerformed
        Ventanas.abrirModulo("personal");
    }//GEN-LAST:event_tilePersonalActionPerformed

    private void tileHorariosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tileHorariosActionPerformed
        Ventanas.abrirModulo("horarios");
    }//GEN-LAST:event_tileHorariosActionPerformed

    private void tileMatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tileMatActionPerformed
        Ventanas.abrirModulo("mat");
    }//GEN-LAST:event_tileMatActionPerformed

    private void tileDirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tileDirActionPerformed
        Ventanas.abrirModulo("dir");
    }//GEN-LAST:event_tileDirActionPerformed

    private void tileAsisActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tileAsisActionPerformed
        Ventanas.abrirModulo("asis");
    }//GEN-LAST:event_tileAsisActionPerformed

    private void tileKitsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tileKitsActionPerformed
        Ventanas.abrirModulo("kits");
    }//GEN-LAST:event_tileKitsActionPerformed

    private void tileCajaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tileCajaActionPerformed
        Ventanas.abrirModulo("caja");
    }//GEN-LAST:event_tileCajaActionPerformed

    private void tileGerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tileGerActionPerformed
        Ventanas.abrirModulo("ger");
    }//GEN-LAST:event_tileGerActionPerformed


    private static String kpi(int numero, String color, String texto) {
        return "<html><center><span style='font-size:30px;color:" + color + "'>" + numero
                + "</span><br><b>" + texto + "</b></center></html>";
    }

    /** Actualiza los contadores cada vez que cambian los datos (matriculas, pagos, etc.). */
    private void refrescar() {
        int activos = 0;
        int pendientes = 0;
        int morosos = 0;
        for (Alumno a : DatosCompartidos.ALUMNOS) {
            boolean activo = Alumno.ESTADO_ACTIVO.equals(a.getEstado());
            if (activo) {
                activos++;
            }
            if (a.isIncompleto()) {
                pendientes++;
            }
            if (activo && a.isMoroso()) {
                morosos++;
            }
        }
        tileKpiActivos.setText(kpi(activos, "#4fc58a", "Alumnos activos"));
        tileKpiPendientes.setText(kpi(pendientes, pendientes > 0 ? "#ff7a80" : "#4fc58a", "Con datos pendientes"));
        tileKpiMorosos.setText(kpi(morosos, morosos > 0 ? "#ff7a80" : "#4fc58a", "Morosos"));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnSalir;
    private javax.swing.JPanel fondo;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblUsuario;
    private javax.swing.JPanel pnlCabecera;
    private javax.swing.JPanel pnlContenido;
    private javax.swing.JButton tileAsis;
    private javax.swing.JButton tileCaja;
    private javax.swing.JButton tileDir;
    private javax.swing.JButton tileGer;
    private javax.swing.JButton tileHorarios;
    private javax.swing.JButton tileKits;
    private javax.swing.JButton tileKpiActivos;
    private javax.swing.JButton tileKpiMorosos;
    private javax.swing.JButton tileKpiPendientes;
    private javax.swing.JButton tileMat;
    private javax.swing.JButton tilePersonal;
    private javax.swing.JButton tileSedes;
    // End of variables declaration//GEN-END:variables
}
