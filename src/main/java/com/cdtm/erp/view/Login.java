package com.cdtm.erp.view;

import com.cdtm.erp.dao.ReglaUsuarioException;
import com.cdtm.erp.model.Usuario;
import com.cdtm.erp.service.Autenticacion;
import com.cdtm.erp.service.AutomatizacionService;
import com.cdtm.erp.service.ControlAcceso;
import com.cdtm.erp.service.DatosCompartidos;
import com.cdtm.erp.service.RecuperacionClave;
import com.cdtm.erp.service.ServicioCorreo;
import com.cdtm.erp.util.Estilo;
import com.cdtm.erp.view.ComponentesLogin.BotonOjo;
import com.cdtm.erp.view.ComponentesLogin.BotonProgreso;
import com.cdtm.erp.view.ComponentesLogin.CampoRedondeado;
import com.cdtm.erp.view.ComponentesLogin.Enlace;
import jakarta.mail.AuthenticationFailedException;
import jakarta.mail.MessagingException;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.sql.SQLException;
import java.time.Instant;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.WindowConstants;

/**
 * Inicio de sesión contra la tabla {@code usuario}, con contraseña cifrada (PBKDF2).
 *
 * La tarjeta central tiene tres vistas que se alternan con un crossfade sin salir de ella: inicio de sesión,
 * recuperación (paso 1: correo) y recuperación (paso 2: código y nueva contraseña). Las piezas visuales
 * viven en {@link ComponentesLogin}; aquí queda la lógica de autenticación, bloqueo y recuperación.
 *
 * <p>Formulario de NetBeans (JFrame Form): el fondo, la tarjeta y la vista de inicio de sesión se diseñan en
 * {@code Login.form} y se ven en la pestaña <b>Design</b>; {@code initComponents()} es el código generado a
 * partir de ese diseño y no se edita a mano. Las dos vistas de recuperación se siguen armando por código
 * ({@link #construirVistaCorreo()} y {@link #construirVistaCodigo()}) porque van superpuestas a la primera
 * dentro del {@link ComponentesLogin.Crossfade} y el diseñador solo puede mostrar una.
 */
public class Login extends JFrame {

    private static final int INTENTOS_PARA_ALERTA = 3;
    private static final Color ROJO = ComponentesLogin.ROJO;
    private static final Color VERDE = ComponentesLogin.ESMERALDA;
    private static final Color MUTED = ComponentesLogin.MUTED;

    private static final String MENSAJE_SIN_CORREO = "El envío de correo no está configurado en esta PC.\n"
            + "Pide a un Administrador que restablezca tu contraseña desde \"Usuarios\".";

    // Vista: recuperación, paso 1 (correo)
    private final JTextField txtCorreo = new JTextField();
    private final BotonProgreso btnEnviarCodigo = new BotonProgreso("Enviar código de recuperación");
    private final JLabel lblEstadoCorreo = ComponentesLogin.zonaMensaje(48);
    private final Enlace lnkVolverCorreo = new Enlace("← Volver al inicio de sesión");
    private JPanel vistaCorreo;

    // Vista: recuperación, paso 2 (código y nueva contraseña)
    private final JLabel lblDestino = ComponentesLogin.parrafo(" ");
    private final JTextField txtCodigo = new JTextField();
    private final JPasswordField txtNueva = new JPasswordField();
    private final JPasswordField txtConfirmacion = new JPasswordField();
    private final BotonOjo ojoNueva = new BotonOjo(txtNueva);
    private final BotonOjo ojoConfirmacion = new BotonOjo(txtConfirmacion);
    private final BotonProgreso btnCambiar = new BotonProgreso("Cambiar contraseña");
    private final JLabel lblEstadoCodigo = ComponentesLogin.zonaMensaje(48);
    private final Enlace lnkReenviar = new Enlace("Reenviar código");
    private final Enlace lnkVolverCodigo = new Enlace("← Volver al inicio de sesión");
    private JPanel vistaCodigo;

    private Timer temporizadorBloqueo;
    private int fallosConsecutivos;
    private boolean autenticando;
    private boolean recuperando;
    private volatile ServicioCorreo correoSmtp;
    private String correoRecuperacion = "";

    public Login() {
        initComponents();
        // El diseño coloca cada campo dentro de su contenedor redondeado; aquí se enlazan uno con otro.
        campoUsuario.enlazar(txtUsuario);
        campoClave.enlazar(txtClave);
        ojoClave.enlazar(txtClave);
        lblMensaje.setFont(Estilo.normal(12.5f));
        setIconImage(Estilo.iconoApp());

        // Las otras dos vistas van superpuestas a la del diseño, dentro del mismo crossfade.
        vistas.establecerActual(vistaLogin);
        vistaCorreo = construirVistaCorreo();
        vistaCodigo = construirVistaCodigo();
        vistas.agregarVista(vistaCorreo, false);
        vistas.agregarVista(vistaCodigo, false);

        conectarEventos();
        getRootPane().setDefaultButton(btnIngresar);
        getRootPane().registerKeyboardAction(e -> volverAlInicio(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        // Las vistas de recuperación son más altas que la de inicio: se vuelve a medir con las tres dentro.
        pack();
        Dimension t = tarjeta.getPreferredSize();
        setMinimumSize(new Dimension(Math.max(560, t.width + 40), t.height + 80));
        setLocationRelativeTo(null);

        restaurarBloqueoPendiente();

        // Entrada suave: la tarjeta aparece desde opacidad 0 con un desplazamiento vertical de 14 px.
        tarjeta.fotograma(0f, 14);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                animarEntrada();
            }
        });
    }

    // ------------------------------------------------------------------ construcción de vistas

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        fondo = new com.cdtm.erp.view.ComponentesLogin.Fondo();
        tarjeta = new com.cdtm.erp.view.ComponentesLogin.Tarjeta();
        vistas = new com.cdtm.erp.view.ComponentesLogin.Crossfade();
        vistaLogin = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        acento = new com.cdtm.erp.view.ComponentesLogin.AcentoDorado();
        lblBienvenido = new javax.swing.JLabel();
        lblSubtitulo = new javax.swing.JLabel();
        lblEtUsuario = new javax.swing.JLabel();
        campoUsuario = new com.cdtm.erp.view.ComponentesLogin.CampoRedondeado();
        txtUsuario = new javax.swing.JTextField();
        lblEtClave = new javax.swing.JLabel();
        campoClave = new com.cdtm.erp.view.ComponentesLogin.CampoRedondeado();
        txtClave = new javax.swing.JPasswordField();
        ojoClave = new com.cdtm.erp.view.ComponentesLogin.BotonOjo();
        btnOlvide = new com.cdtm.erp.view.ComponentesLogin.Enlace();
        btnIngresar = new com.cdtm.erp.view.ComponentesLogin.BotonProgreso();
        lblMensaje = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Iniciar sesión · ERP Consorcio Deportivo Madrid Trujillo");

        fondo.setPreferredSize(new java.awt.Dimension(1000, 680));
        fondo.setLayout(new java.awt.GridBagLayout());

        tarjeta.setBorder(javax.swing.BorderFactory.createEmptyBorder(72, 76, 72, 76));
        tarjeta.setLayout(new java.awt.BorderLayout());

        vistas.setLayout(new java.awt.BorderLayout());

        vistaLogin.setOpaque(false);
        vistaLogin.setLayout(new java.awt.GridBagLayout());

        lblLogo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblLogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/logo_login_88.png"))); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.weightx = 1.0;
        vistaLogin.add(lblLogo, gridBagConstraints);
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(12, 0, 0, 0);
        vistaLogin.add(acento, gridBagConstraints);

        lblBienvenido.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblBienvenido.setForeground(new java.awt.Color(15, 61, 32));
        lblBienvenido.setText("Bienvenido");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(14, 0, 0, 0);
        vistaLogin.add(lblBienvenido, gridBagConstraints);

        lblSubtitulo.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblSubtitulo.setForeground(new java.awt.Color(98, 112, 95));
        lblSubtitulo.setText("Ingresa tus credenciales para continuar");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 3;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(2, 0, 0, 0);
        vistaLogin.add(lblSubtitulo, gridBagConstraints);

        lblEtUsuario.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblEtUsuario.setForeground(new java.awt.Color(63, 80, 70));
        lblEtUsuario.setText("Usuario");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(20, 0, 0, 0);
        vistaLogin.add(lblEtUsuario, gridBagConstraints);

        campoUsuario.setLayout(new java.awt.BorderLayout(8, 0));

        txtUsuario.setName("txtUsuario"); // NOI18N
        campoUsuario.add(txtUsuario, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 5;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 0, 0);
        vistaLogin.add(campoUsuario, gridBagConstraints);

        lblEtClave.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblEtClave.setForeground(new java.awt.Color(63, 80, 70));
        lblEtClave.setText("Contraseña");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(14, 0, 0, 0);
        vistaLogin.add(lblEtClave, gridBagConstraints);

        campoClave.setLayout(new java.awt.BorderLayout(8, 0));

        txtClave.setName("txtClave"); // NOI18N
        campoClave.add(txtClave, java.awt.BorderLayout.CENTER);
        campoClave.add(ojoClave, java.awt.BorderLayout.EAST);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 7;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 0, 0);
        vistaLogin.add(campoClave, gridBagConstraints);

        btnOlvide.setText("¿Olvidaste tu contraseña?");
        btnOlvide.setName("btnOlvide"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 8;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.EAST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(8, 0, 0, 0);
        vistaLogin.add(btnOlvide, gridBagConstraints);

        btnIngresar.setText("Iniciar sesión");
        btnIngresar.setName("btnIngresar"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 9;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(16, 0, 0, 0);
        vistaLogin.add(btnIngresar, gridBagConstraints);

        lblMensaje.setForeground(new java.awt.Color(192, 38, 45));
        lblMensaje.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lblMensaje.setText(" ");
        lblMensaje.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        lblMensaje.setPreferredSize(new java.awt.Dimension(360, 36));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 10;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(8, 0, 0, 0);
        vistaLogin.add(lblMensaje, gridBagConstraints);

        vistas.add(vistaLogin, java.awt.BorderLayout.CENTER);

        tarjeta.add(vistas, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        fondo.add(tarjeta, gridBagConstraints);

        getContentPane().add(fondo, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private static JPanel nuevaVista() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        return p;
    }

    /** Agrega componentes uno bajo otro, cada uno con su separación superior. */
    private static final class Filas {

        private final JPanel panel;
        private int fila;

        Filas(JPanel panel) {
            this.panel = panel;
        }

        void agregar(Component c, int arriba, int anclaje, int relleno) {
            GridBagConstraints g = new GridBagConstraints();
            g.gridx = 0;
            g.gridy = fila++;
            g.weightx = 1;
            g.anchor = anclaje;
            g.fill = relleno;
            g.insets = new Insets(arriba, 0, 0, 0);
            panel.add(c, g);
        }

        void ancho(Component c, int arriba) {
            agregar(c, arriba, GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL);
        }

        void centrado(Component c, int arriba) {
            agregar(c, arriba, GridBagConstraints.CENTER, GridBagConstraints.NONE);
        }

        void izquierda(Component c, int arriba) {
            agregar(c, arriba, GridBagConstraints.WEST, GridBagConstraints.NONE);
        }

        void derecha(Component c, int arriba) {
            agregar(c, arriba, GridBagConstraints.EAST, GridBagConstraints.NONE);
        }
    }

    private JPanel construirVistaCorreo() {
        JPanel p = nuevaVista();
        Filas f = new Filas(p);
        f.izquierda(ComponentesLogin.acentoDorado(), 0);
        f.izquierda(ComponentesLogin.etiqueta("Recuperar contraseña", Estilo.negrita(22),
                ComponentesLogin.PROFUNDO), 12);
        f.ancho(ComponentesLogin.parrafo("Escribe el correo con el que ingresas y te enviaremos un código "
                + "de 6 dígitos para restablecer tu contraseña."), 6);
        f.ancho(ComponentesLogin.etiquetaCampo("Correo registrado"), 24);
        f.ancho(new CampoRedondeado(txtCorreo, null), 4);
        f.ancho(btnEnviarCodigo, 20);
        f.ancho(lblEstadoCorreo, 8);
        f.izquierda(lnkVolverCorreo, 6);
        return p;
    }

    private JPanel construirVistaCodigo() {
        JPanel p = nuevaVista();
        Filas f = new Filas(p);
        f.izquierda(ComponentesLogin.acentoDorado(), 0);
        f.izquierda(ComponentesLogin.etiqueta("Nueva contraseña", Estilo.negrita(22),
                ComponentesLogin.PROFUNDO), 12);
        f.ancho(lblDestino, 6);
        f.ancho(ComponentesLogin.etiquetaCampo("Código de 6 dígitos"), 16);
        f.ancho(new CampoRedondeado(txtCodigo, null), 4);
        f.ancho(ComponentesLogin.etiquetaCampo("Nueva contraseña"), 10);
        f.ancho(new CampoRedondeado(txtNueva, ojoNueva), 4);
        f.ancho(ComponentesLogin.etiquetaCampo("Confirmar nueva contraseña"), 10);
        f.ancho(new CampoRedondeado(txtConfirmacion, ojoConfirmacion), 4);
        f.ancho(btnCambiar, 16);
        f.ancho(lblEstadoCodigo, 8);

        JPanel enlaces = new JPanel(new java.awt.BorderLayout());
        enlaces.setOpaque(false);
        enlaces.add(lnkVolverCodigo, java.awt.BorderLayout.WEST);
        enlaces.add(lnkReenviar, java.awt.BorderLayout.EAST);
        f.ancho(enlaces, 6);
        return p;
    }

    private void conectarEventos() {
        // Inicio de sesión
        txtUsuario.addActionListener(e -> txtClave.requestFocusInWindow());
        txtClave.addActionListener(e -> ingresar());
        btnIngresar.addActionListener(e -> ingresar());
        btnOlvide.addActionListener(e -> abrirRecuperacion());
        // Recuperación
        btnEnviarCodigo.addActionListener(e -> solicitarCodigo(false));
        lnkReenviar.addActionListener(e -> solicitarCodigo(true));
        btnCambiar.addActionListener(e -> restablecer());
        lnkVolverCorreo.addActionListener(e -> volverAlInicio());
        lnkVolverCodigo.addActionListener(e -> volverAlInicio());
    }

    // ------------------------------------------------------------------ animaciones de la ventana

    private void animarEntrada() {
        ComponentesLogin.animar(260, t -> {
            double e = ComponentesLogin.suavizar(t);
            tarjeta.fotograma((float) e, (int) Math.round(14 * (1 - e)));
        }, () -> {
            tarjeta.liberar();
            txtUsuario.requestFocusInWindow();
        });
    }

    /** Desvanece la tarjeta y abre el menú principal. */
    private void animarSalida() {
        ComponentesLogin.animar(200, t -> {
            double e = ComponentesLogin.suavizar(t);
            tarjeta.fotograma((float) (1 - e), (int) Math.round(-10 * e));
        }, () -> {
            dispose();
            Ventanas.iniciar();
        });
    }

    // ------------------------------------------------------------------ inicio de sesión

    private void ingresar() {
        if (bloqueoActivo() || autenticando) {
            return;
        }
        String usuario = txtUsuario.getText().trim();
        String clave = new String(txtClave.getPassword());
        if (usuario.isEmpty() || clave.isEmpty()) {
            ComponentesLogin.mensaje(lblMensaje, "Ingresa tu usuario y tu contraseña.", ROJO);
            return;
        }
        iniciarAutenticacion(usuario, clave);
    }

    /** Verifica las credenciales en segundo plano mientras el botón muestra una barra de progreso. */
    private void iniciarAutenticacion(String usuario, String clave) {
        autenticando = true;
        ComponentesLogin.mensaje(lblMensaje, " ", ROJO);
        txtUsuario.setEnabled(false);
        txtClave.setEnabled(false);
        btnIngresar.iniciarCarga("Iniciando sesión…");
        new SwingWorker<Usuario, Void>() {
            @Override
            protected Usuario doInBackground() {
                return Autenticacion.autenticar(usuario, clave);
            }

            @Override
            protected void done() {
                Usuario cuenta = null;
                boolean errorConexion = false;
                try {
                    cuenta = get();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    errorConexion = true;
                } catch (ExecutionException ex) {
                    ex.getCause().printStackTrace();
                    errorConexion = true;
                }
                if (cuenta != null) {
                    completarYEntrar(cuenta);
                } else {
                    btnIngresar.detenerCarga();
                    restaurarFormulario();
                    procesarFallo(usuario, errorConexion);
                }
            }
        }.execute();
    }

    private void completarYEntrar(Usuario cuenta) {
        btnIngresar.completar(() -> {
            Timer pausa = new Timer(140, ev -> {
                try {
                    ControlAcceso.registrarExito();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
                fallosConsecutivos = 0;
                DatosCompartidos.iniciarSesion(cuenta);
                com.cdtm.erp.service.PresenciaService.getInstance().iniciar(cuenta.getUsuario());
                // Cuotas del mes y cuotas vencidas: en segundo plano y sin avisos, no retrasa la entrada.
                AutomatizacionService.ejecutarEnSegundoPlano();
                animarSalida();
            });
            pausa.setRepeats(false);
            pausa.start();
        });
    }

    private void restaurarFormulario() {
        autenticando = false;
        txtUsuario.setEnabled(true);
        txtClave.setEnabled(true);
        btnIngresar.setEnabled(true);
    }

    /** Registra un intento fallido: mensaje, alerta silenciosa tras 3 fallos y bloqueo si corresponde. */
    private void procesarFallo(String usuario, boolean errorConexion) {
        txtClave.setText("");
        ComponentesLogin.mensaje(lblMensaje, errorConexion
                ? "No se pudo conectar. Verifica tu conexión e inténtalo de nuevo."
                : "Usuario o contraseña incorrectos.", ROJO);
        if (errorConexion) {
            txtClave.requestFocusInWindow();
            return;
        }
        txtClave.requestFocusInWindow();
        fallosConsecutivos++;
        if (fallosConsecutivos % INTENTOS_PARA_ALERTA == 0) {
            enviarAlertaSilenciosa(usuario, fallosConsecutivos);
        }
        try {
            ControlAcceso.Resultado resultado = ControlAcceso.registrarFallo(usuario, Instant.now());
            if (resultado.isBloqueado()) {
                iniciarCuentaRegresiva(resultado.getSegundosRestantes());
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    /** Envía la alerta al buzón institucional en segundo plano, sin mostrar nada al usuario. */
    private void enviarAlertaSilenciosa(String usuarioIntentado, int intentos) {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                ServicioCorreo.desdeConfiguracion().enviarAlertaSeguridad(usuarioIntentado, intentos);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    ex.getCause().printStackTrace(); // Sin diálogo: la alerta es silenciosa.
                }
            }
        }.execute();
    }

    // ------------------------------------------------------------------ bloqueo por intentos

    /** Si al abrir la ventana ya había un bloqueo vigente, reanuda la cuenta regresiva. */
    private void restaurarBloqueoPendiente() {
        try {
            Instant ahora = Instant.now();
            int restantes = ControlAcceso.segundosRestantes(ahora);
            if (restantes > 0) {
                iniciarCuentaRegresiva(restantes);
            } else {
                ControlAcceso.limpiarBloqueoVencido(ahora);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    /** Comprueba el estado persistido y evita iniciar sesión mientras la espera esté activa. */
    private boolean bloqueoActivo() {
        try {
            int restantes = ControlAcceso.segundosRestantes(Instant.now());
            if (restantes > 0) {
                iniciarCuentaRegresiva(restantes);
                return true;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return false;
    }

    /** Deshabilita el botón y muestra la espera en formato m:ss, actualizada cada segundo. */
    private void iniciarCuentaRegresiva(int segundos) {
        if (temporizadorBloqueo != null) {
            temporizadorBloqueo.stop();
        }
        btnIngresar.setEnabled(false);
        ComponentesLogin.mensaje(lblMensaje, mensajeEspera(segundos), ROJO);
        temporizadorBloqueo = new Timer(200, e -> actualizarCuentaRegresiva());
        temporizadorBloqueo.start();
    }

    private void actualizarCuentaRegresiva() {
        int restantes = 0;
        try {
            restantes = ControlAcceso.segundosRestantes(Instant.now());
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        if (restantes <= 0) {
            finalizarBloqueo();
            return;
        }
        ComponentesLogin.mensaje(lblMensaje, mensajeEspera(restantes), ROJO);
    }

    private void finalizarBloqueo() {
        if (temporizadorBloqueo != null) {
            temporizadorBloqueo.stop();
            temporizadorBloqueo = null;
        }
        try {
            ControlAcceso.limpiarBloqueoVencido(Instant.now());
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        btnIngresar.setEnabled(true);
        ComponentesLogin.mensaje(lblMensaje, "Ya puedes iniciar sesión.", VERDE);
        txtClave.requestFocusInWindow();
    }

    private static String mensajeEspera(int segundos) {
        return "Demasiados intentos. Espera " + ControlAcceso.formatearTiempo(segundos) + ".";
    }

    // ------------------------------------------------------------------ recuperación de contraseña

    /** Pasa, dentro de la misma tarjeta, a la vista de recuperación (paso 1: correo). */
    private void abrirRecuperacion() {
        if (autenticando || vistas.estaAnimando()) {
            return;
        }
        txtCorreo.setText(txtUsuario.getText().trim());
        ComponentesLogin.mensaje(lblEstadoCorreo, " ", ROJO);
        irA(vistaCorreo, btnEnviarCodigo, txtCorreo);
    }

    /** Vuelve a la vista de inicio de sesión desde cualquiera de los pasos de recuperación. */
    private void volverAlInicio() {
        JComponent actual = vistas.vistaActual();
        if (actual == vistaLogin || recuperando || vistas.estaAnimando()) {
            return;
        }
        limpiarCamposRecuperacion();
        irA(vistaLogin, btnIngresar, txtUsuario.getText().trim().isEmpty() ? txtUsuario : txtClave);
    }

    private void irA(JComponent destino, JButton porDefecto, Component foco) {
        vistas.mostrar(destino, () -> {
            getRootPane().setDefaultButton(porDefecto);
            if (foco != null) {
                foco.requestFocusInWindow();
            }
        });
    }

    private void limpiarCamposRecuperacion() {
        txtCodigo.setText("");
        txtNueva.setText("");
        txtConfirmacion.setText("");
        ojoNueva.ocultar();
        ojoConfirmacion.ocultar();
        ComponentesLogin.mensaje(lblEstadoCodigo, " ", ROJO);
    }

    /**
     * Envía el código al correo. Desde el paso 1 avanza al paso 2; desde el paso 2 ("Reenviar código")
     * solo informa el resultado.
     */
    private void solicitarCodigo(boolean reenvio) {
        final String correo = reenvio ? correoRecuperacion : txtCorreo.getText().trim();
        final JLabel estado = reenvio ? lblEstadoCodigo : lblEstadoCorreo;
        final BotonProgreso boton = reenvio ? btnCambiar : btnEnviarCodigo;
        if (correo.isEmpty()) {
            ComponentesLogin.mensaje(estado, "Escribe el correo con el que ingresas.", ROJO);
            return;
        }
        ejecutarRecuperacion(boton, reenvio ? "Reenviando…" : "Enviando código…", estado, () -> {
            ServicioCorreo servicio = servicioConfigurado();
            correoSmtp = servicio;
            return RecuperacionClave.solicitarCodigo(correo, servicio);
        }, espera -> {
            correoRecuperacion = correo;
            String destino = correoSmtp.destinoEnmascarado();
            if (destino.isEmpty() || !esCuentaInstitucional(correo)) {
                destino = correo;
            }
            String aviso = espera == 0
                    ? "Código enviado a " + destino + ". Revisa también la carpeta de spam."
                    : "Ya se envió un código hace poco. Úsalo, o espera " + espera + " s para pedir otro.";
            ComponentesLogin.asignarParrafo(lblDestino, aviso);
            ComponentesLogin.mensaje(lblEstadoCodigo, " ", ROJO);
            if (reenvio) {
                ComponentesLogin.mensaje(lblEstadoCodigo, aviso, VERDE);
                txtCodigo.requestFocusInWindow();
            } else {
                limpiarCamposRecuperacion();
                irA(vistaCodigo, btnCambiar, txtCodigo);
            }
        });
    }

    /** Lee la configuración de correo; si esta PC no tiene SMTP configurado, no hay recuperación por código. */
    private static ServicioCorreo servicioConfigurado() throws SQLException {
        ServicioCorreo servicio;
        try {
            servicio = ServicioCorreo.desdeConfiguracion();
        } catch (SQLException ex) {
            ex.printStackTrace();
            throw new ReglaUsuarioException(ex.getMessage());
        }
        if (!servicio.estaConfigurado()) {
            throw new ReglaUsuarioException(MENSAJE_SIN_CORREO);
        }
        return servicio;
    }

    private boolean esCuentaInstitucional(String correo) {
        return RecuperacionClave.CUENTA_INSTITUCIONAL
                .equals(RecuperacionClave.resolverCuenta(correo, correoSmtp));
    }

    private void restablecer() {
        final String correo = correoRecuperacion;
        final String codigo = txtCodigo.getText().trim();
        final String nueva = new String(txtNueva.getPassword());
        final String confirmacion = new String(txtConfirmacion.getPassword());
        final ServicioCorreo servicio = correoSmtp;
        ejecutarRecuperacion(btnCambiar, "Guardando…", lblEstadoCodigo, () -> {
            RecuperacionClave.restablecer(correo, codigo, nueva, confirmacion, servicio);
            return RecuperacionClave.resolverCuenta(correo, servicio);
        }, cambiado -> {
            txtUsuario.setText(cambiado);
            txtClave.setText("");
            limpiarCamposRecuperacion();
            ComponentesLogin.mensaje(lblMensaje, "Tu contraseña se actualizó. Ya puedes iniciar sesión.", VERDE);
            irA(vistaLogin, btnIngresar, txtClave);
        });
    }

    /** Ejecuta una tarea de red/BD fuera del hilo de Swing con el botón en estado de carga. */
    private <T> void ejecutarRecuperacion(BotonProgreso boton, String textoCarga, JLabel estado,
            Callable<T> tarea, Consumer<T> alTerminar) {
        if (recuperando) {
            return;
        }
        recuperando = true;
        ComponentesLogin.mensaje(estado, " ", MUTED);
        boton.iniciarCarga(textoCarga);
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return tarea.call();
            }

            @Override
            protected void done() {
                boton.detenerCarga();
                recuperando = false;
                try {
                    alTerminar.accept(get());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    ComponentesLogin.mensaje(estado, explicar(ex.getCause()), ROJO);
                }
            }
        }.execute();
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

    public static void main(String[] args) {
        Estilo.instalar();
        DatosCompartidos.seed();
        java.awt.EventQueue.invokeLater(() -> new Login().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private com.cdtm.erp.view.ComponentesLogin.AcentoDorado acento;
    private com.cdtm.erp.view.ComponentesLogin.BotonProgreso btnIngresar;
    private com.cdtm.erp.view.ComponentesLogin.Enlace btnOlvide;
    private com.cdtm.erp.view.ComponentesLogin.CampoRedondeado campoClave;
    private com.cdtm.erp.view.ComponentesLogin.CampoRedondeado campoUsuario;
    private com.cdtm.erp.view.ComponentesLogin.Fondo fondo;
    private javax.swing.JLabel lblBienvenido;
    private javax.swing.JLabel lblEtClave;
    private javax.swing.JLabel lblEtUsuario;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblMensaje;
    private javax.swing.JLabel lblSubtitulo;
    private com.cdtm.erp.view.ComponentesLogin.BotonOjo ojoClave;
    private com.cdtm.erp.view.ComponentesLogin.Tarjeta tarjeta;
    private javax.swing.JPasswordField txtClave;
    private javax.swing.JTextField txtUsuario;
    private javax.swing.JPanel vistaLogin;
    private com.cdtm.erp.view.ComponentesLogin.Crossfade vistas;
    // End of variables declaration//GEN-END:variables
}
