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
import com.cdtm.erp.view.ComponentesLogin.Crossfade;
import com.cdtm.erp.view.ComponentesLogin.Enlace;
import com.cdtm.erp.view.ComponentesLogin.Fondo;
import com.cdtm.erp.view.ComponentesLogin.Tarjeta;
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
import java.awt.image.BufferedImage;
import java.sql.SQLException;
import java.time.Instant;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.WindowConstants;

/**
 * Inicio de sesión contra la tabla {@code usuario}, con contraseña cifrada (PBKDF2).
 *
 * La tarjeta central tiene tres vistas que se alternan con un crossfade sin salir de ella: inicio de sesión,
 * recuperación (paso 1: correo) y recuperación (paso 2: código y nueva contraseña). Las piezas visuales
 * viven en {@link ComponentesLogin}; aquí queda la lógica de autenticación, bloqueo y recuperación.
 */
public class Login extends JFrame {

    private static final int INTENTOS_PARA_ALERTA = 3;
    private static final Color ROJO = ComponentesLogin.ROJO;
    private static final Color VERDE = ComponentesLogin.ESMERALDA;
    private static final Color MUTED = ComponentesLogin.MUTED;

    private static final String MENSAJE_SIN_CORREO = "El envío de correo no está configurado en esta PC.\n"
            + "Pide a un Administrador que restablezca tu contraseña desde \"Usuarios\".";

    private final Fondo fondo = new Fondo();
    private final Tarjeta tarjeta = new Tarjeta();
    private final Crossfade vistas = new Crossfade();

    // Vista: inicio de sesión
    private final JTextField txtUsuario = new JTextField();
    private final JPasswordField txtClave = new JPasswordField();
    private final BotonProgreso btnIngresar = new BotonProgreso("Iniciar sesión");
    private final Enlace btnOlvide = new Enlace("¿Olvidaste tu contraseña?");
    private final JLabel lblMensaje = ComponentesLogin.zonaMensaje(36);
    private final BotonOjo ojoClave = new BotonOjo(txtClave);
    private JPanel vistaLogin;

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
        setTitle("Iniciar sesión · ERP Consorcio Deportivo Madrid Trujillo");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setIconImage(Estilo.iconoApp());

        vistaLogin = construirVistaLogin();
        vistaCorreo = construirVistaCorreo();
        vistaCodigo = construirVistaCodigo();
        vistas.agregarVista(vistaLogin, true);
        vistas.agregarVista(vistaCorreo, false);
        vistas.agregarVista(vistaCodigo, false);

        tarjeta.setBorder(BorderFactory.createEmptyBorder(Tarjeta.SOMBRA + 36, Tarjeta.SOMBRA + 40,
                Tarjeta.SOMBRA + 36, Tarjeta.SOMBRA + 40));
        tarjeta.add(vistas);
        fondo.add(tarjeta, new GridBagConstraints());
        fondo.setPreferredSize(new Dimension(1000, 680));
        setContentPane(fondo);

        conectarEventos();
        getRootPane().setDefaultButton(btnIngresar);
        getRootPane().registerKeyboardAction(e -> volverAlInicio(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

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

    private JPanel construirVistaLogin() {
        JPanel p = nuevaVista();
        Filas f = new Filas(p);

        JLabel logo = new JLabel();
        BufferedImage img = Estilo.cargar("/recursos/logo_login.png");
        if (img != null) {
            int alto = 88;
            int ancho = Math.round(img.getWidth() * (float) alto / img.getHeight());
            logo.setIcon(new ImageIcon(Estilo.escalar(img, ancho, alto)));
        } else {
            logo.setText("CDMT");
        }
        logo.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel titulo = ComponentesLogin.etiqueta("Bienvenido", Estilo.negrita(22), ComponentesLogin.PROFUNDO);
        JLabel subtitulo = ComponentesLogin.etiqueta("Ingresa tus credenciales para continuar",
                Estilo.normal(13), MUTED);

        txtUsuario.setName("txtUsuario");
        txtClave.setName("txtClave");
        btnIngresar.setName("btnIngresar");
        btnOlvide.setName("btnOlvide");

        f.centrado(logo, 0);
        f.centrado(ComponentesLogin.acentoDorado(), 12);
        f.centrado(titulo, 14);
        f.centrado(subtitulo, 2);
        f.ancho(ComponentesLogin.etiquetaCampo("Usuario"), 20);
        f.ancho(new CampoRedondeado(txtUsuario, null), 4);
        f.ancho(ComponentesLogin.etiquetaCampo("Contraseña"), 14);
        f.ancho(new CampoRedondeado(txtClave, ojoClave), 4);
        f.derecha(btnOlvide, 8);
        f.ancho(btnIngresar, 16);
        f.ancho(lblMensaje, 8);
        return p;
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
}
