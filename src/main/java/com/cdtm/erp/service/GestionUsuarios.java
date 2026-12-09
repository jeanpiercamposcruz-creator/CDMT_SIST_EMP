package com.cdtm.erp.service;

import com.cdtm.erp.dao.ReglaUsuarioException;
import com.cdtm.erp.dao.UsuarioDAO;
import com.cdtm.erp.model.Usuario;
import com.cdtm.erp.util.Seguridad;
import java.sql.SQLException;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Administración de cuentas. {@code adminId} es la cuenta que ejecuta la operación: se vuelve a
 * comprobar en la base que siga siendo un administrador activo.
 */
public final class GestionUsuarios {

    public static final int LARGO_MINIMO_CLAVE = 6;

    private static final UsuarioDAO DAO = new UsuarioDAO();
    private static final Pattern CORREO = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");

    private GestionUsuarios() {
    }

    public static List<Usuario> listar(int adminId) throws SQLException {
        Usuario admin = DAO.buscarPorId(adminId);
        if (admin == null || !admin.isActivo() || !Usuario.ROL_ADMIN.equals(admin.getRol())) {
            throw new ReglaUsuarioException("Tu cuenta ya no tiene permisos de administrador.");
        }
        return DAO.listarTodos();
    }

    public static void crear(int adminId, String correo, String nombre, String rol, String personalId,
            String claveTemporal, String confirmacion) throws SQLException {
        String email = correo == null ? "" : correo.trim().toLowerCase();
        if (!CORREO.matcher(email).matches()) {
            throw new ReglaUsuarioException("Escribe un correo válido.");
        }
        validarDatos(nombre, rol);
        validarClave(claveTemporal, confirmacion);
        Usuario u = new Usuario();
        u.setUsuario(email);
        u.setNombre(nombre.trim());
        u.setRol(rol);
        u.setPersonalId(personalId);
        u.setSal(Seguridad.nuevaSal());
        u.setClaveHash(Autenticacion.huella(claveTemporal, u.getSal()));
        DAO.crearPorAdmin(adminId, u);
    }

    public static void editar(int adminId, int id, String nombre, String rol, String personalId)
            throws SQLException {
        validarDatos(nombre, rol);
        DAO.editarPorAdmin(adminId, id, nombre.trim(), rol, personalId);
    }

    public static void cambiarEstado(int adminId, int id, boolean activo) throws SQLException {
        DAO.cambiarEstadoPorAdmin(adminId, id, activo);
    }

    public static void restablecerClave(int adminId, int id, String claveTemporal, String confirmacion)
            throws SQLException {
        validarClave(claveTemporal, confirmacion);
        String sal = Seguridad.nuevaSal();
        DAO.restablecerClavePorAdmin(adminId, id, Autenticacion.huella(claveTemporal, sal), sal);
    }

    static void validarClave(String clave, String confirmacion) throws ReglaUsuarioException {
        if (clave == null || clave.trim().length() < LARGO_MINIMO_CLAVE) {
            throw new ReglaUsuarioException(
                    "La contraseña debe tener al menos " + LARGO_MINIMO_CLAVE + " caracteres.");
        }
        if (!clave.equals(confirmacion)) {
            throw new ReglaUsuarioException("La confirmación no coincide con la contraseña.");
        }
    }

    private static void validarDatos(String nombre, String rol) throws ReglaUsuarioException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ReglaUsuarioException("Escribe el nombre del usuario.");
        }
        if (!Usuario.ROL_ADMIN.equals(rol) && !Usuario.ROL_RECEPCION.equals(rol)
                && !Usuario.ROL_ENTRENADOR.equals(rol)) {
            throw new ReglaUsuarioException("Elige un rol válido.");
        }
    }
}
