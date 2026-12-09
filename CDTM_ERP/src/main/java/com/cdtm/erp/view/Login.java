package com.cdtm.erp.view;

import com.cdtm.erp.util.*;
import com.cdtm.erp.service.DatosCompartidos;

/**
 * Inicio de sesión: un solo usuario administrador, con contraseña cifrada (PBKDF2).
 *
 * Formulario NetBeans (JFrame Form): diseño en la pestaña Design ({@code Login.form}) y lógica en la pestaña Source.
 */
public class Login extends javax.swing.JFrame {

    private char ecoOriginal;
    private boolean claveVisible;
    private int intentos;

    public Login() {
        initComponents();
        setIconImage(Estilo.iconoApp());
        Estilo.aplicar(getContentPane());
        ecoOriginal = txtClave.getEchoChar();
        getRootPane().setDefaultButton(btnIngresar);
        java.awt.EventQueue.invokeLater(() -> txtUsuario.requestFocusInWindow());
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        fondo = new com.cdtm.erp.util.FondoDegradado();
        pnlTarjetaLogin = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        lblEtUsuario = new javax.swing.JLabel();
        txtUsuario = new javax.swing.JTextField();
        lblEtClave = new javax.swing.JLabel();
        btnOjo = new javax.swing.JButton();
        txtClave = new javax.swing.JPasswordField();
        btnIngresar = new javax.swing.JButton();
        lblMensaje = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Iniciar sesión · ERP Consorcio Deportivo Madrid Trujillo");
        setMinimumSize(new java.awt.Dimension(620, 600));

        fondo.setName("fondo"); // NOI18N
        fondo.setBackground(new java.awt.Color(11, 61, 42));
        javax.swing.GroupLayout fondoLayout = new javax.swing.GroupLayout(fondo);
        fondo.setLayout(fondoLayout);
        fondoLayout.setHorizontalGroup(
            fondoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(fondoLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(pnlTarjetaLogin, javax.swing.GroupLayout.PREFERRED_SIZE, 410, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(0, 0, Short.MAX_VALUE))
        );
        fondoLayout.setVerticalGroup(
            fondoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(fondoLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(pnlTarjetaLogin, javax.swing.GroupLayout.PREFERRED_SIZE, 450, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(0, 0, Short.MAX_VALUE))
        );

        pnlTarjetaLogin.setName("pnlTarjetaLogin"); // NOI18N
        pnlTarjetaLogin.setBackground(new java.awt.Color(255, 255, 255));
        javax.swing.GroupLayout pnlTarjetaLoginLayout = new javax.swing.GroupLayout(pnlTarjetaLogin);
        pnlTarjetaLogin.setLayout(pnlTarjetaLoginLayout);
        pnlTarjetaLoginLayout.setHorizontalGroup(
            pnlTarjetaLoginLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaLoginLayout.createSequentialGroup().addGap(19, 19, 19).addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 372, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaLoginLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(lblEtUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 370, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaLoginLayout.createSequentialGroup().addGap(19, 19, 19).addComponent(txtUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 372, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaLoginLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(lblEtClave, javax.swing.GroupLayout.PREFERRED_SIZE, 370, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaLoginLayout.createSequentialGroup().addGap(346, 346, 346).addComponent(btnOjo, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaLoginLayout.createSequentialGroup().addGap(19, 19, 19).addComponent(txtClave, javax.swing.GroupLayout.PREFERRED_SIZE, 372, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaLoginLayout.createSequentialGroup().addGap(19, 19, 19).addComponent(btnIngresar, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaLoginLayout.createSequentialGroup().addGap(19, 19, 19).addComponent(lblMensaje, javax.swing.GroupLayout.PREFERRED_SIZE, 372, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlTarjetaLoginLayout.setVerticalGroup(
            pnlTarjetaLoginLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaLoginLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaLoginLayout.createSequentialGroup().addGap(184, 184, 184).addComponent(lblEtUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaLoginLayout.createSequentialGroup().addGap(206, 206, 206).addComponent(txtUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaLoginLayout.createSequentialGroup().addGap(258, 258, 258).addComponent(lblEtClave, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaLoginLayout.createSequentialGroup().addGap(284, 284, 284).addComponent(btnOjo, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaLoginLayout.createSequentialGroup().addGap(280, 280, 280).addComponent(txtClave, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaLoginLayout.createSequentialGroup().addGap(342, 342, 342).addComponent(btnIngresar, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaLoginLayout.createSequentialGroup().addGap(396, 396, 396).addComponent(lblMensaje, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        lblLogo.setName("lblLogo"); // NOI18N
        lblLogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/logo_login.png")));
        lblLogo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        lblEtUsuario.setName("lblEtUsuario"); // NOI18N
        lblEtUsuario.setText("Usuario");
        lblEtUsuario.setForeground(new java.awt.Color(98, 112, 95));

        txtUsuario.setName("txtUsuario"); // NOI18N
        txtUsuario.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtUsuarioActionPerformed(evt);
            }
        });

        lblEtClave.setName("lblEtClave"); // NOI18N
        lblEtClave.setText("Contraseña");
        lblEtClave.setForeground(new java.awt.Color(98, 112, 95));

        btnOjo.setName("btnOjo"); // NOI18N
        btnOjo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/ojo_tachado.png")));
        btnOjo.setOpaque(false);
        btnOjo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnOjoActionPerformed(evt);
            }
        });

        txtClave.setName("txtClave"); // NOI18N
        txtClave.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtClaveActionPerformed(evt);
            }
        });

        btnIngresar.setName("btnIngresar"); // NOI18N
        btnIngresar.setText("Iniciar sesión");
        btnIngresar.setBackground(new java.awt.Color(20, 99, 63));
        btnIngresar.setForeground(new java.awt.Color(255, 255, 255));
        btnIngresar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnIngresarActionPerformed(evt);
            }
        });

        lblMensaje.setName("lblMensaje"); // NOI18N
        lblMensaje.setText(" ");
        lblMensaje.setForeground(new java.awt.Color(192, 38, 45));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(fondo, javax.swing.GroupLayout.DEFAULT_SIZE, 1000, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(fondo, javax.swing.GroupLayout.DEFAULT_SIZE, 680, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void txtUsuarioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtUsuarioActionPerformed
        txtClave.requestFocusInWindow();
    }//GEN-LAST:event_txtUsuarioActionPerformed

    private void btnOjoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnOjoActionPerformed
        claveVisible = !claveVisible;
        txtClave.setEchoChar(claveVisible ? (char) 0 : ecoOriginal);
        btnOjo.setIcon(new javax.swing.ImageIcon(getClass().getResource(
                claveVisible ? "/recursos/ojo.png" : "/recursos/ojo_tachado.png")));
        txtClave.requestFocusInWindow();
    }//GEN-LAST:event_btnOjoActionPerformed

    private void txtClaveActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtClaveActionPerformed
        btnIngresarActionPerformed(evt);
    }//GEN-LAST:event_txtClaveActionPerformed

    private void btnIngresarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnIngresarActionPerformed
        String usuario = txtUsuario.getText().trim();
        String clave = new String(txtClave.getPassword());
        if (usuario.isEmpty() || clave.isEmpty()) {
            lblMensaje.setText("Ingresa tu usuario y tu contrase\u00f1a.");
            return;
        }
        if (Seguridad.verificarCredenciales(usuario, clave)) {
            DatosCompartidos.iniciarSesion(usuario);
            dispose();
            Ventanas.iniciar();
            return;
        }
        intentos++;
        txtClave.setText("");
        lblMensaje.setText("Usuario o contrase\u00f1a incorrectos.");
        if (intentos >= 5) {
            bloquear();
        }
    }//GEN-LAST:event_btnIngresarActionPerformed


    /** Tras 5 intentos fallidos el boton se bloquea 20 segundos. */
    private void bloquear() {
        btnIngresar.setEnabled(false);
        lblMensaje.setText("Demasiados intentos. Espera 20 segundos.");
        javax.swing.Timer t = new javax.swing.Timer(20000, e -> {
            btnIngresar.setEnabled(true);
            intentos = 0;
            lblMensaje.setText(" ");
        });
        t.setRepeats(false);
        t.start();
    }

    public static void main(String[] args) {
        Estilo.instalar();
        DatosCompartidos.seed();
        java.awt.EventQueue.invokeLater(() -> new Login().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnIngresar;
    private javax.swing.JButton btnOjo;
    private javax.swing.JPanel fondo;
    private javax.swing.JLabel lblEtClave;
    private javax.swing.JLabel lblEtUsuario;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblMensaje;
    private javax.swing.JPanel pnlTarjetaLogin;
    private javax.swing.JPasswordField txtClave;
    private javax.swing.JTextField txtUsuario;
    // End of variables declaration//GEN-END:variables
}
