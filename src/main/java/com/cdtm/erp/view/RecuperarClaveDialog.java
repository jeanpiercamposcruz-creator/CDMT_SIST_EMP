package com.cdtm.erp.view;

import com.cdtm.erp.dao.ReglaUsuarioException;
import com.cdtm.erp.service.RecuperacionClave;
import com.cdtm.erp.service.ServicioCorreo;
import com.cdtm.erp.util.CampoClave;
import com.cdtm.erp.util.Estilo;
import jakarta.mail.AuthenticationFailedException;
import jakarta.mail.MessagingException;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.sql.SQLException;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingWorker;

/** "¿Olvidaste tu contraseña?": pide el correo, envía el código y fija la nueva contraseña. */
final class RecuperarClaveDialog extends JDialog {

    private static final String TITULO = "Recuperar contraseña";

    private final ServicioCorreo correoSmtp;
    private final JTextField txtCorreo = new JTextField();
    private final JTextField txtCodigo = new JTextField();
    private final CampoClave txtNueva = new CampoClave();
    private final CampoClave txtConfirmacion = new CampoClave();
    private final JPanel pasoClave = columna();
    private final JTextArea estado = new JTextArea(3, 30);
    private final JButton btnPrincipal = new JButton("Enviar código");
    private final JButton btnReenviar = new JButton("Reenviar código");
    private final JButton btnCancelar = new JButton("Cancelar");
    private String correoCambiado;

    /**
     * Abre el diálogo, o avisa que esta PC no tiene correo configurado.
     *
     * @return el correo de la cuenta cuya contraseña se cambió, o {@code null}.
     */
    static String mostrar(Window padre, String correoSugerido) {
        ServicioCorreo servicio;
        try {
            servicio = ServicioCorreo.desdeConfiguracion();
        } catch (SQLException ex) {
            ex.printStackTrace();
            com.cdtm.erp.ui.ModernDialog.message(padre, ex.getMessage(), TITULO, JOptionPane.WARNING_MESSAGE);
            return null;
        }
        if (!servicio.estaConfigurado()) {
            com.cdtm.erp.ui.ModernDialog.message(padre, "El envío de correo no está configurado en esta PC.\n"
                    + "Pide a un Administrador que restablezca tu contraseña desde \"Usuarios\".",
                    TITULO, JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        RecuperarClaveDialog dialogo = new RecuperarClaveDialog(padre, servicio, correoSugerido);
        dialogo.setVisible(true);
        return dialogo.correoCambiado;
    }

    private RecuperarClaveDialog(Window padre, ServicioCorreo servicio, String correoSugerido) {
        super(padre, TITULO, ModalityType.APPLICATION_MODAL);
        this.correoSmtp = servicio;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        txtCorreo.setText(correoSugerido);

        JPanel pasoCorreo = columna();
        agregar(pasoCorreo, "Correo registrado", txtCorreo);
        agregar(pasoClave, "Código de 6 dígitos", txtCodigo);
        agregar(pasoClave, "Nueva contraseña", txtNueva);
        agregar(pasoClave, "Confirmar nueva contraseña", txtConfirmacion);
        pasoClave.setVisible(false);

        estado.setEditable(false);
        estado.setFocusable(false);
        estado.setLineWrap(true);
        estado.setWrapStyleWord(true);
        estado.setOpaque(false);
        estado.setFont(Estilo.normal(12));

        JPanel centro = new JPanel(new BorderLayout(0, 8));
        centro.setBackground(Color.WHITE);
        centro.setBorder(BorderFactory.createEmptyBorder(14, 16, 4, 16));
        centro.add(pasoCorreo, BorderLayout.NORTH);
        centro.add(pasoClave, BorderLayout.CENTER);
        centro.add(estado, BorderLayout.SOUTH);
        add(centro, BorderLayout.CENTER);

        btnPrincipal.setOpaque(true);
        btnPrincipal.setBackground(Estilo.VERDE);
        btnPrincipal.setForeground(Color.WHITE);
        btnReenviar.setOpaque(false);
        btnReenviar.setForeground(Estilo.AZUL);
        btnReenviar.setVisible(false);
        btnCancelar.setOpaque(false);
        btnCancelar.setForeground(Estilo.TEXTO);
        btnPrincipal.addActionListener(e -> {
            if (pasoClave.isVisible()) {
                restablecer();
            } else {
                enviarCodigo();
            }
        });
        btnReenviar.addActionListener(e -> enviarCodigo());
        btnCancelar.addActionListener(e -> dispose());

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        sur.setBackground(Color.WHITE);
        for (JButton b : new JButton[]{btnReenviar, btnCancelar, btnPrincipal}) {
            Estilo.boton(b);
            sur.add(b);
        }
        add(sur, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(btnPrincipal);

        pack();
        setResizable(false);
        setLocationRelativeTo(padre);
    }

    private static JPanel columna() {
        JPanel p = new JPanel(new GridLayout(0, 1, 0, 4));
        p.setBackground(Color.WHITE);
        return p;
    }

    private static void agregar(JPanel panel, String etiqueta, JComponent campo) {
        panel.add(Estilo.etiqueta(etiqueta));
        campo.setPreferredSize(new Dimension(360, 32));
        if (campo instanceof JTextField) {
            Estilo.campo((JTextField) campo);
        }
        panel.add(campo);
    }

    private void enviarCodigo() {
        String correo = txtCorreo.getText().trim();
        if (correo.isEmpty()) {
            avisar("Escribe el correo con el que ingresas.", Estilo.ROJO);
            return;
        }
        enSegundoPlano("Enviando el código…",
                () -> RecuperacionClave.solicitarCodigo(correo, correoSmtp),
                espera -> {
                    txtCorreo.setEditable(false);
                    pasoClave.setVisible(true);
                    btnReenviar.setVisible(true);
                    btnPrincipal.setText("Cambiar contraseña");
                    String destino = correoSmtp.destinoEnmascarado();
                    if (destino.isEmpty() || !esCuentaInstitucional(correo)) {
                        destino = correo;
                    }
                    avisar(espera == 0
                            ? "Código enviado a " + destino + ". Revisa también la carpeta de spam."
                            : "Ya se envió un código hace poco. Úsalo, o espera " + espera
                            + " s para pedir otro.", Estilo.VERDE);
                    pack();
                    txtCodigo.requestFocusInWindow();
                });
    }

    private boolean esCuentaInstitucional(String correo) {
        return RecuperacionClave.CUENTA_INSTITUCIONAL
                .equals(RecuperacionClave.resolverCuenta(correo, correoSmtp));
    }

    private void restablecer() {
        String correo = txtCorreo.getText().trim();
        String codigo = txtCodigo.getText().trim();
        String nueva = new String(txtNueva.getPassword());
        String confirmacion = new String(txtConfirmacion.getPassword());
        enSegundoPlano("Guardando la nueva contraseña…",
                () -> {
                    RecuperacionClave.restablecer(correo, codigo, nueva, confirmacion, correoSmtp);
                    return RecuperacionClave.resolverCuenta(correo, correoSmtp);
                },
                cambiado -> {
                    correoCambiado = cambiado;
                    com.cdtm.erp.ui.ModernDialog.message(this, "Tu contraseña se actualizó. Ya puedes iniciar sesión.",
                            TITULO, JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                });
    }

    private <T> void enSegundoPlano(String mensaje, Callable<T> tarea, Consumer<T> alTerminar) {
        ocupado(true);
        avisar(mensaje, Estilo.MUTED);
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return tarea.call();
            }

            @Override
            protected void done() {
                if (!isDisplayable()) {
                    return; // El diálogo se cerró mientras se trabajaba.
                }
                ocupado(false);
                try {
                    alTerminar.accept(get());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    avisar(explicar(ex.getCause()), Estilo.ROJO);
                }
            }
        }.execute();
    }

    private void ocupado(boolean si) {
        btnPrincipal.setEnabled(!si);
        btnReenviar.setEnabled(!si);
    }

    private void avisar(String texto, Color color) {
        estado.setForeground(color);
        estado.setText(texto);
    }

    private static String explicar(Throwable causa) {
        if (causa instanceof ReglaUsuarioException) {
            return causa.getMessage();
        }
        causa.printStackTrace();
        if (causa instanceof AuthenticationFailedException) {
            return "El servidor de correo rechazó el acceso. Revisa smtp.user y smtp.pass "
                    + "(contraseña de aplicación) en config.properties.";
        }
        if (causa instanceof MessagingException) {
            return "No se pudo enviar el correo. Revisa la conexión a internet y los datos smtp.* "
                    + "de config.properties.";
        }
        return "No se pudo completar la operación. Revisa la conexión con la base de datos.";
    }
}
