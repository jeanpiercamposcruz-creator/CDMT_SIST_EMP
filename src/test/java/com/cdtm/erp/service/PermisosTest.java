package com.cdtm.erp.service;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class PermisosTest {

    private static final String[] MODULOS = {
        "sedes", "personal", "horarios", "mat", "dir", "asis", "kits", "caja", "ger"};

    private static String permitidos(String rol) {
        StringBuilder sb = new StringBuilder();
        for (String m : MODULOS) {
            if (Permisos.puedeAbrir(rol, m)) {
                sb.append(m).append(' ');
            }
        }
        return sb.toString().trim();
    }

    @Test
    public void cadaRolAbreSoloSusModulos() {
        assertEquals(String.join(" ", MODULOS), permitidos("ADMIN"));
        assertEquals("mat dir asis kits caja", permitidos("RECEPCION"));
        assertEquals("asis", permitidos("ENTRENADOR"));
    }

    @Test
    public void entrenadorNoAdministraAsistencia() {
        assertEquals(true, Permisos.puedeAdministrarAsistencia("ADMIN"));
        assertEquals(true, Permisos.puedeAdministrarAsistencia("RECEPCION"));
        assertEquals(false, Permisos.puedeAdministrarAsistencia("ENTRENADOR"));
        assertEquals(false, Permisos.puedeAdministrarAsistencia(""));
    }

    @Test
    public void sinRolNoSeAbreNada() {
        assertEquals("", permitidos(""));
        assertEquals("", permitidos(null));
    }
}
