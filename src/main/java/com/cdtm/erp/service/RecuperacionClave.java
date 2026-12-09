package com.cdtm.erp.service;

import com.cdtm.erp.config.ConexionDB;
import com.cdtm.erp.dao.ReglaUsuarioException;
import com.cdtm.erp.dao.UsuarioDAO;
import com.cdtm.erp.model.Usuario;
import com.cdtm.erp.util.Seguridad;
import jakarta.mail.MessagingException;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Recuperación de contraseña con un código de 6 dígitos enviado al correo de la cuenta.
 * Los códigos viven en memoria: valen en esta PC y mientras la aplicación siga abierta.
 * Los métodos acceden a la base y a la red: llamar fuera del hilo de Swing.
 */
public final class RecuperacionClave {

    /** Cuenta única con la que se opera el sistema. */
    public static final String CUENTA_INSTITUCIONAL = "admin@cdmt.com";

    private static final UsuarioDAO DAO = new UsuarioDAO();
    private static final Map<Integer, CodigoTemporal> PENDIENTES = new ConcurrentHashMap<>();

    private RecuperacionClave() {
    }

    /**
     * Envía un código nuevo al correo de la cuenta.
     *
     * @return 0 si se envió; si ya se envió uno hace muy poco, no envía otro y devuelve los
     *         segundos que faltan para poder reenviar.
     */
    public static synchronized long solicitarCodigo(String correo, ServicioCorreo servicio)
            throws SQLException, MessagingException {
        Usuario cuenta = cuentaActiva(resolverCuenta(correo, servicio));
        CodigoTemporal anterior = PENDIENTES.get(cuenta.getId());
        if (anterior != null && anterior.intentosRestantes() > 0) {
            long espera = anterior.segundosParaReenviar(Instant.now());
            if (espera > 0) {
                return espera;
            }
        }
        String codigo = CodigoTemporal.nuevoCodigo();
        // El dominio de la cuenta institucional es ficticio: el código va al buzón real configurado.
        servicio.enviarHtml(destinoCodigo(cuenta, servicio), "Código para restablecer tu contraseña · CDTM ERP",
                EmailTemplateService.codigoRecuperacion(cuenta.getNombre(), codigo,
                        CodigoTemporal.VIGENCIA.toMinutes()));
        // Se guarda después de enviar: un envío fallido no deja un código que nadie recibió.
        PENDIENTES.put(cuenta.getId(), new CodigoTemporal(codigo, cuenta.getClaveHash(), Instant.now()));
        return 0;
    }

    /**
     * Cambia la contraseña si el código es el último enviado y sigue vigente.
     *
     * @throws ReglaUsuarioException si los datos no son válidos; el mensaje es para el usuario.
     */
    public static synchronized void restablecer(String correo, String codigo, String nuevaClave,
            String confirmacion) throws SQLException {
        restablecer(correo, codigo, nuevaClave, confirmacion, null);
    }

    /** Igual que {@link #restablecer(String, String, String, String)}, reconociendo también el buzón real. */
    public static synchronized void restablecer(String correo, String codigo, String nuevaClave,
            String confirmacion, ServicioCorreo servicio) throws SQLException {
        GestionUsuarios.validarClave(nuevaClave, confirmacion);
        Usuario cuenta = cuentaActiva(resolverCuenta(correo, servicio));
        CodigoTemporal pendiente = PENDIENTES.get(cuenta.getId());
        if (pendiente == null) {
            throw new ReglaUsuarioException("No hay un código vigente. Pide uno nuevo.");
        }
        switch (pendiente.verificar(codigo == null ? "" : codigo.trim(), Instant.now())) {
            case VENCIDO:
                PENDIENTES.remove(cuenta.getId());
                throw new ReglaUsuarioException("El código venció. Pide uno nuevo.");
            case AGOTADO:
                throw new ReglaUsuarioException("Demasiados intentos con este código. Pide uno nuevo.");
            case INCORRECTO:
                throw new ReglaUsuarioException("El código no es correcto. Te quedan "
                        + pendiente.intentosRestantes() + " intentos.");
            default:
                break;
        }
        String sal = Seguridad.nuevaSal();
        boolean cambiada = DAO.reemplazarClave(cuenta.getId(), pendiente.getHuellaClaveAnterior(),
                Autenticacion.huella(nuevaClave, sal), sal);
        PENDIENTES.remove(cuenta.getId());
        if (!cambiada) {
            throw new ReglaUsuarioException("La cuenta cambió desde que pediste el código. Pide uno nuevo.");
        }
    }

    /** Si escriben el buzón real (smtp.user / smtp.recovery.to), se trata de la cuenta institucional. */
    public static String resolverCuenta(String correo, ServicioCorreo servicio) {
        String c = correo == null ? "" : correo.trim();
        if (servicio != null && !c.isEmpty()
                && (c.equalsIgnoreCase(servicio.usuario) || c.equalsIgnoreCase(servicio.destinoInstitucional))) {
            return CUENTA_INSTITUCIONAL;
        }
        return c;
    }

    /** La cuenta institucional recibe el código en el buzón real; otras, en su propio correo. */
    private static String destinoCodigo(Usuario cuenta, ServicioCorreo servicio) {
        if (CUENTA_INSTITUCIONAL.equalsIgnoreCase(cuenta.getUsuario())
                && !servicio.getDestinoInstitucional().isEmpty()) {
            return servicio.getDestinoInstitucional();
        }
        return cuenta.getUsuario();
    }

    private static Usuario cuentaActiva(String correo) throws SQLException {
        ConexionDB.inicializarEsquema();
        Usuario cuenta = DAO.buscarPorUsuario(correo);
        if (cuenta == null || !cuenta.isActivo()) {
            throw new ReglaUsuarioException("No hay una cuenta activa con ese correo.");
        }
        return cuenta;
    }
}
