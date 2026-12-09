package com.cdtm.erp.service;

import static org.junit.Assert.assertEquals;

import com.cdtm.erp.model.LoginEstado;
import java.time.Instant;
import org.junit.Test;

/** Pruebas de las reglas del bloqueo escalonado del login (sin tocar la base de datos). */
public class ControlAccesoTest {

    @Test
    public void aplicaLaDuracionDeCadaNivel() {
        assertEquals(0, ControlAcceso.duracionSegundos(0));
        assertEquals(20, ControlAcceso.duracionSegundos(1));
        assertEquals(60, ControlAcceso.duracionSegundos(2));
        assertEquals(300, ControlAcceso.duracionSegundos(3));
        assertEquals(300, ControlAcceso.duracionSegundos(4));
    }

    @Test
    public void subeDeNivelCadaCincoIntentos() {
        assertEquals(0, ControlAcceso.nivelParaIntentos(0));
        assertEquals(0, ControlAcceso.nivelParaIntentos(4));
        assertEquals(1, ControlAcceso.nivelParaIntentos(5));
        assertEquals(1, ControlAcceso.nivelParaIntentos(9));
        assertEquals(2, ControlAcceso.nivelParaIntentos(10));
        assertEquals(2, ControlAcceso.nivelParaIntentos(14));
        assertEquals(3, ControlAcceso.nivelParaIntentos(15));
        assertEquals(3, ControlAcceso.nivelParaIntentos(20));
    }

    @Test
    public void formateaLaEsperaComoMinutosYSegundos() {
        assertEquals("0:00", ControlAcceso.formatearTiempo(0));
        assertEquals("0:20", ControlAcceso.formatearTiempo(20));
        assertEquals("0:59", ControlAcceso.formatearTiempo(59));
        assertEquals("1:00", ControlAcceso.formatearTiempo(60));
        assertEquals("5:00", ControlAcceso.formatearTiempo(300));
        assertEquals("0:00", ControlAcceso.formatearTiempo(-5));
    }

    @Test
    public void laCuentaRegresivaSeCalculaDesdeLaHoraDeDesbloqueo() {
        Instant ahora = Instant.parse("2026-12-08T12:00:00Z");
        LoginEstado estado = new LoginEstado(5, 1, ahora.plusSeconds(20), ahora);

        assertEquals(20, ControlAcceso.segundosRestantes(estado, ahora));
        assertEquals(19, ControlAcceso.segundosRestantes(estado, ahora.plusSeconds(1)));
        assertEquals(1, ControlAcceso.segundosRestantes(estado, ahora.plusSeconds(19)));
        assertEquals(0, ControlAcceso.segundosRestantes(estado, ahora.plusSeconds(20)));
        assertEquals(0, ControlAcceso.segundosRestantes(estado, ahora.plusSeconds(30)));
    }

    @Test
    public void sinBloqueoNoHaySegundosRestantes() {
        Instant ahora = Instant.parse("2026-12-08T12:00:00Z");
        LoginEstado estado = new LoginEstado(2, 0, null, ahora);

        assertEquals(0, ControlAcceso.segundosRestantes(estado, ahora));
        assertEquals(0, ControlAcceso.segundosRestantes(null, ahora));
    }
}
