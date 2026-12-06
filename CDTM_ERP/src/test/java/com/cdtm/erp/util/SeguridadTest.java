package com.cdtm.erp.util;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Pruebas del inicio de sesion (credenciales de demostracion del README). */
public class SeguridadTest {

    @Test
    public void aceptaLasCredencialesDeDemostracion() {
        assertTrue(Seguridad.verificarCredenciales("admin@cdmt.com", "fuerzagreen"));
    }

    @Test
    public void ignoraMayusculasYEspaciosEnElUsuario() {
        assertTrue(Seguridad.verificarCredenciales("  ADMIN@cdmt.com ", "fuerzagreen"));
    }

    @Test
    public void rechazaContrasenaIncorrecta() {
        assertFalse(Seguridad.verificarCredenciales("admin@cdmt.com", "otraClave"));
    }

    @Test
    public void rechazaUsuarioIncorrecto() {
        assertFalse(Seguridad.verificarCredenciales("otro@cdmt.com", "fuerzagreen"));
    }

    @Test
    public void rechazaValoresNulos() {
        assertFalse(Seguridad.verificarCredenciales(null, null));
    }
}
