package com.cdtm.erp.service;

import com.cdtm.erp.config.ConexionDB;
import com.cdtm.erp.dao.ReglaUsuarioException;
import com.cdtm.erp.dao.UsuarioDAO;
import com.cdtm.erp.model.Usuario;
import com.cdtm.erp.util.Seguridad;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Autenticación contra la tabla {@code usuario} de SQLite.
 * El login ya no depende de constantes en el código: las cuentas se pueden consultar,
 * crear o desactivar desde cualquier cliente SQLite (por ejemplo, DB Browser).
 */
public final class Autenticacion {

    private static final UsuarioDAO USUARIO_DAO = new UsuarioDAO();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private Autenticacion() {
    }

    /**
     * Valida usuario y contraseña. Devuelve la cuenta cuando las credenciales son correctas
     * y la cuenta está activa; en cualquier otro caso devuelve {@code null}.
     */
    public static Usuario autenticar(String usuario, String clave) {
        if (usuario == null || usuario.trim().isEmpty() || clave == null || clave.isEmpty()) {
            return null;
        }
        try {
            ConexionDB.inicializarEsquema();
            Usuario cuenta = USUARIO_DAO.buscarPorUsuario(usuario);
            // Si la cuenta no existe se verifica igual contra la sal de demostración,
            // para que un usuario inexistente tarde lo mismo que uno válido.
            String sal = cuenta == null ? Seguridad.SAL_DEMO : cuenta.getSal();
            String huella = cuenta == null ? Seguridad.HUELLA_CLAVE_DEMO : cuenta.getClaveHash();
            boolean claveOk = Seguridad.verificarClave(clave, sal, huella);
            if (cuenta == null || !cuenta.isActivo() || !claveOk) {
                return null;
            }
            USUARIO_DAO.actualizarUltimoAcceso(cuenta.getId(), LocalDateTime.now().format(FMT));
            return cuenta;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return null;
        }
    }

    /** Variante booleana usada por pruebas o utilidades de línea de comandos. */
    public static boolean verificarCredenciales(String usuario, String clave) {
        return autenticar(usuario, clave) != null;
    }

    /**
     * Cambia la contraseña propia después de validar la actual.
     *
     * @throws ReglaUsuarioException si los datos no son válidos; el mensaje es para el usuario.
     */
    public static void cambiarClave(int usuarioId, String claveActual, String nuevaClave,
            String confirmacion) throws SQLException {
        Usuario cuenta = USUARIO_DAO.buscarPorId(usuarioId);
        if (cuenta == null || !cuenta.isActivo()) {
            throw new ReglaUsuarioException("Tu cuenta ya no está activa. Consulta con un administrador.");
        }
        if (!Seguridad.verificarClave(claveActual, cuenta.getSal(), cuenta.getClaveHash())) {
            throw new ReglaUsuarioException("La contraseña actual no es correcta.");
        }
        GestionUsuarios.validarClave(nuevaClave, confirmacion);
        if (nuevaClave.equals(claveActual)) {
            throw new ReglaUsuarioException("La nueva contraseña debe ser distinta de la actual.");
        }
        String sal = Seguridad.nuevaSal();
        if (!USUARIO_DAO.reemplazarClave(usuarioId, cuenta.getClaveHash(), huella(nuevaClave, sal), sal)) {
            throw new ReglaUsuarioException("La cuenta cambió desde otro equipo. Vuelve a intentarlo.");
        }
    }

    /** Huella PBKDF2 lista para guardar; nunca devuelve vacío. */
    static String huella(String clave, String sal) throws SQLException {
        String huella = Seguridad.derivarClave(clave, sal);
        if (huella.isEmpty()) {
            throw new SQLException("No se pudo cifrar la contraseña.");
        }
        return huella;
    }
}
