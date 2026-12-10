package com.cdtm.erp.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import java.time.LocalDate;
import org.junit.Test;

/** Validaciones contra datos falsos o de prueba del pre-registro. */
public class PreRegistroTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 9);

    @Test
    public void dni() {
        assertEquals(PreRegistroService.MSG_DNI, PreRegistroService.validarDni("00000000"));
        assertEquals(PreRegistroService.MSG_DNI, PreRegistroService.validarDni("12345678"));
        assertEquals(PreRegistroService.MSG_DNI, PreRegistroService.validarDni("87654321"));
        assertEquals(PreRegistroService.MSG_DNI, PreRegistroService.validarDni("00123459"));
        assertEquals("", PreRegistroService.validarDni("71234590"));
        assertEquals("", PreRegistroService.validarDni(""));
    }

    @Test
    public void fechaNacimiento() {
        assertEquals(PreRegistroService.msgEdad(2026), PreRegistroService.validarFechaNacimiento("27/11/2006", HOY));
        assertEquals(PreRegistroService.msgEdad(2026), PreRegistroService.validarFechaNacimiento("01/01/2022", HOY));
        assertNotEquals("", PreRegistroService.validarFechaNacimiento("31/02/2015", HOY));
        assertEquals("", PreRegistroService.validarFechaNacimiento("15/06/2015", HOY));
        assertEquals("", PreRegistroService.validarFechaNacimiento("01/01/2009", HOY));
        assertEquals("Edad fuera de rango: solo se aceptan alumnos de 5 a 17 anos (categorias 2009 a 2021)",
                PreRegistroService.msgEdad(2026));
    }

    @Test
    public void celular() {
        for (String c : new String[] {"999999999", "900000000", "911111111", "912345678", "987654321", "919191919", "812345670"}) {
            assertEquals(c, PreRegistroService.MSG_CELULAR, PreRegistroService.validarCelular(c));
        }
        assertEquals("", PreRegistroService.validarCelular("987 412 356"));
    }

    @Test
    public void correo() {
        for (String c : new String[] {"juan@cmt.com", "a@test.com", "a@ejemplo.com", "a@aaa.com", "a@123.com", "a@gmail.c", "sinarroba.com"}) {
            assertEquals(c, PreRegistroService.MSG_CORREO, PreRegistroService.validarCorreo(c));
        }
        assertEquals("", PreRegistroService.validarCorreo("nombre@gmail.com"));
        assertEquals("", PreRegistroService.validarCorreo("ana.perez@unitru.edu.pe"));
    }

    @Test
    public void seguro() {
        assertNotEquals("", PreRegistroService.validarSeguro("asa99a6a6sa1"));
        assertNotEquals("", PreRegistroService.validarSeguro("Otro: Aaa"));
        assertNotEquals("", PreRegistroService.validarSeguro("Otro: X1"));
        assertEquals("", PreRegistroService.validarSeguro("EsSalud"));
        assertEquals("", PreRegistroService.validarSeguro("Otro: Oncosalud"));
        assertEquals("", PreRegistroService.validarSeguro(""));
    }

    @Test
    public void nombres() {
        assertEquals("", PreRegistroService.validarNombre("  juan   CARLOS ", 1));
        assertEquals("", PreRegistroService.validarNombre("quispe mamani", 2));
        assertNotEquals("", PreRegistroService.validarNombre("Quispe", 2));
        assertNotEquals("", PreRegistroService.validarNombre("Test Prueba", 2));
        assertNotEquals("", PreRegistroService.validarNombre("Juaaan Perez", 2));
        assertNotEquals("", PreRegistroService.validarNombre("Juan 2", 1));
    }

    @Test
    public void fotoBase64SeGuardaComoJpegYRechazaOtrosFormatos() throws Exception {
        java.nio.file.Path dir = java.nio.file.Files.createTempDirectory("prereg-foto");
        byte[] jpg = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 1, 2, 3};
        String url = PreRegistroService.PREFIJO_FOTO + java.util.Base64.getEncoder().encodeToString(jpg);
        String ruta = PreRegistroService.guardarFoto(url, dir, "PR-ABC123");
        assertEquals(dir.resolve("PR-ABC123.jpg").toAbsolutePath().toString(), ruta);
        org.junit.Assert.assertArrayEquals(jpg, java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(ruta)));
        assertEquals("", PreRegistroService.guardarFoto("", dir, "PR-ABC123"));
        assertEquals("", PreRegistroService.guardarFoto("data:image/png;base64,AAAA", dir, "PR-ABC123"));
        assertEquals("", PreRegistroService.guardarFoto(url, dir, "../malo"));
    }

    @Test
    public void sedesHabilitadasSeparaPorComa() {
        com.cdtm.erp.model.PreRegistro p = new com.cdtm.erp.model.PreRegistro();
        p.sedesHabilitadas = "SED-A, ,SED-B";
        assertEquals(java.util.Arrays.asList("SED-A", "SED-B"), PreRegistroService.sedesHabilitadas(p));
    }
}
