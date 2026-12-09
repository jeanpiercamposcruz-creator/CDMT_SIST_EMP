package com.cdtm.erp.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** Pruebas de la criptografía del inicio de sesión (PBKDF2 + sal). */
public class SeguridadTest {

    @Test
    public void derivaLaClaveDeDemostracion() {
        assertEquals(Seguridad.HUELLA_CLAVE_DEMO,
                Seguridad.derivarClave(Seguridad.CLAVE_DEMO, Seguridad.SAL_DEMO));
    }

    @Test
    public void verificaLaClaveCorrecta() {
        assertTrue(Seguridad.verificarClave(Seguridad.CLAVE_DEMO, Seguridad.SAL_DEMO,
                Seguridad.HUELLA_CLAVE_DEMO));
    }

    @Test
    public void rechazaContrasenaIncorrecta() {
        assertFalse(Seguridad.verificarClave("otraClave", Seguridad.SAL_DEMO,
                Seguridad.HUELLA_CLAVE_DEMO));
    }

    @Test
    public void rechazaValoresNulosOVacios() {
        assertFalse(Seguridad.verificarClave(null, Seguridad.SAL_DEMO, Seguridad.HUELLA_CLAVE_DEMO));
        assertFalse(Seguridad.verificarClave("", Seguridad.SAL_DEMO, Seguridad.HUELLA_CLAVE_DEMO));
        assertFalse(Seguridad.verificarClave(Seguridad.CLAVE_DEMO, "", Seguridad.HUELLA_CLAVE_DEMO));
    }

    @Test
    public void laHuellaDelUsuarioCoincideConSha256() {
        assertEquals("813c68edb6ac52adcb21919a113688bb6d212e97fc81d89e47caa53190024fe5",
                Seguridad.hash(Seguridad.USUARIO_DEMO));
    }

    @Test
    public void cadaSalGeneraUnaHuellaDistinta() {
        String sal1 = Seguridad.nuevaSal();
        String sal2 = Seguridad.nuevaSal();
        assertNotEquals(sal1, sal2);
        assertNotEquals(Seguridad.derivarClave(Seguridad.CLAVE_DEMO, sal1),
                Seguridad.derivarClave(Seguridad.CLAVE_DEMO, sal2));
    }
}
