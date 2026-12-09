package com.cdtm.erp.service;

import com.cdtm.erp.model.Usuario;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Módulos que puede abrir cada rol. El administrador entra a todos; para cambiar lo que ven los
 * demás roles basta con editar estas listas (claves de {@code Ventanas}).
 */
public final class Permisos {

    private static final Set<String> RECEPCION = new HashSet<>(
            Arrays.asList("mat", "dir", "asis", "kits", "caja"));
    private static final Set<String> ENTRENADOR = new HashSet<>(Arrays.asList("asis"));

    private Permisos() {
    }

    public static boolean puedeAbrir(String rol, String modulo) {
        if (Usuario.ROL_ADMIN.equals(rol)) {
            return true;
        }
        if (Usuario.ROL_RECEPCION.equals(rol)) {
            return RECEPCION.contains(modulo);
        }
        return Usuario.ROL_ENTRENADOR.equals(rol) && ENTRENADOR.contains(modulo);
    }

    /** Dentro de Asistencias: marcar profesores y cambiar la tarifa de pago de campo. */
    public static boolean puedeAdministrarAsistencia(String rol) {
        return Usuario.ROL_ADMIN.equals(rol) || Usuario.ROL_RECEPCION.equals(rol);
    }

    /** Según el rol de la sesión actual. */
    public static boolean puedeAbrir(String modulo) {
        return puedeAbrir(DatosCompartidos.getRolSesion(), modulo);
    }
}
