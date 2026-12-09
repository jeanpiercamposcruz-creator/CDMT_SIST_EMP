package com.cdtm.erp.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.time.Instant;
import java.util.Properties;
import org.junit.Test;

public class RecuperacionTest {

    private static final Instant INICIO = Instant.parse("2026-01-01T10:00:00Z");

    @Test
    public void elCodigoVenceALosQuinceMinutos() {
        CodigoTemporal c = new CodigoTemporal("012345", "x", INICIO);
        assertEquals(CodigoTemporal.Resultado.CORRECTO, c.verificar("012345", INICIO.plusSeconds(899)));
        assertEquals(CodigoTemporal.Resultado.VENCIDO, c.verificar("012345", INICIO.plusSeconds(900)));
    }

    @Test
    public void cincoFallosAgotanElCodigo() {
        CodigoTemporal c = new CodigoTemporal("012345", "x", INICIO);
        for (int i = 0; i < 4; i++) {
            assertEquals(CodigoTemporal.Resultado.INCORRECTO, c.verificar("999999", INICIO));
        }
        assertEquals(CodigoTemporal.Resultado.AGOTADO, c.verificar("999999", INICIO));
        assertEquals(CodigoTemporal.Resultado.AGOTADO, c.verificar("012345", INICIO));
    }

    @Test
    public void elCodigoTieneSeisDigitos() {
        for (int i = 0; i < 200; i++) {
            assertTrue(CodigoTemporal.nuevoCodigo().matches("[0-9]{6}"));
        }
    }

    @Test
    public void smtpUsaValoresPorDefecto() {
        Properties p = new Properties();
        assertFalse(new ServicioCorreo(p).estaConfigurado());
        p.setProperty("smtp.user", "a@gmail.com");
        assertFalse(new ServicioCorreo(p).estaConfigurado());
        p.setProperty("smtp.pass", "abcd efgh ijkl mnop");
        ServicioCorreo s = new ServicioCorreo(p);
        assertTrue(s.estaConfigurado());
        assertEquals("smtp.gmail.com", s.host);
        assertEquals("587", s.puerto);
        assertEquals("a@gmail.com", s.remitente);
        assertEquals("abcdefghijklmnop", s.clave);
    }
}
