package com.cdtm.erp.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ContactosTest {

    @Test
    public void celularPeruanoDeNueveDigitos() {
        assertEquals("987654321", Contactos.celular("987654321"));
        assertEquals("987654321", Contactos.celular(" 987 654 321 "));
        assertEquals("987654321", Contactos.celular("+51 987-654-321"));
        assertEquals("987654321", Contactos.celular("51987654321"));
        assertEquals("", Contactos.celular("98765432"));
        assertEquals("", Contactos.celular("9876543210"));
        assertEquals("", Contactos.celular("abc"));
        assertEquals("", Contactos.celular(""));
        assertEquals("", Contactos.celular(null));
    }

    @Test
    public void correoValido() {
        assertTrue(Contactos.correoValido("padre@correo.com"));
        assertTrue(Contactos.correoValido(" maria.lopez+club@mail.example.pe "));
        assertFalse(Contactos.correoValido("sin-arroba.com"));
        assertFalse(Contactos.correoValido("a@b"));
        assertFalse(Contactos.correoValido("a@b..com"));
        assertFalse(Contactos.correoValido("a b@c.com"));
        assertFalse(Contactos.correoValido(""));
        assertFalse(Contactos.correoValido(null));
    }

    @Test
    public void bastaUnSoloCanalPeroNoCero() {
        assertNull(Contactos.problemaDeContacto("987654321", ""));
        assertNull(Contactos.problemaDeContacto("", "a@b.com"));
        assertNull(Contactos.problemaDeContacto("987654321", "a@b.com"));
        assertEquals(Contactos.AVISO_SIN_CONTACTO, Contactos.problemaDeContacto("", ""));
        assertEquals(Contactos.AVISO_SIN_CONTACTO, Contactos.problemaDeContacto(null, "  "));
        assertEquals(Contactos.AVISO_CONTACTO_INVALIDO, Contactos.problemaDeContacto("12345", ""));
        assertNotNull(Contactos.problemaDeContacto("", "no-es-correo"));
    }
}
