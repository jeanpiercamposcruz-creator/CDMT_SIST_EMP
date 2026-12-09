package com.cdtm.erp.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.time.DayOfWeek;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;
import org.junit.Test;

/** Interpretación del texto de días de un horario ("Lun - Mié - Vie", "Lun a Vie"...) para "Clases de hoy". */
public class HorarioDiasTest {

    private static Horario con(String dias) {
        return new Horario("H", "S", "D", 2014, "16:00", "18:00", Arrays.asList("P"), dias, 15);
    }

    @Test
    public void listaConGuiones() {
        Horario h = con("Lun - Mi\u00e9 - Vie");
        assertTrue(h.ocurreEn(DayOfWeek.MONDAY));
        assertTrue(h.ocurreEn(DayOfWeek.WEDNESDAY));
        assertTrue(h.ocurreEn(DayOfWeek.FRIDAY));
        assertFalse(h.ocurreEn(DayOfWeek.TUESDAY));
        assertFalse(h.ocurreEn(DayOfWeek.SUNDAY));
    }

    @Test
    public void rangoLunesAViernes() {
        Set<DayOfWeek> dias = Horario.diasDeLaSemana("Lun a Vie");
        assertEquals(EnumSet.range(DayOfWeek.MONDAY, DayOfWeek.FRIDAY), dias);
    }

    @Test
    public void finDeSemanaYSabado() {
        Horario h = con("S\u00e1b - Dom");
        assertTrue(h.ocurreEn(DayOfWeek.SATURDAY));
        assertTrue(h.ocurreEn(DayOfWeek.SUNDAY));
        assertFalse(h.ocurreEn(DayOfWeek.MONDAY));
        assertTrue(con("Mar - Jue - S\u00e1b").ocurreEn(DayOfWeek.SATURDAY));
    }

    @Test
    public void ignoraTildesMayusculasYNombresCompletos() {
        Horario h = con("MARTES, jueves y SABADO");
        assertTrue(h.ocurreEn(DayOfWeek.TUESDAY));
        assertTrue(h.ocurreEn(DayOfWeek.THURSDAY));
        assertTrue(h.ocurreEn(DayOfWeek.SATURDAY));
        assertFalse(h.ocurreEn(DayOfWeek.WEDNESDAY));
    }

    @Test
    public void rangoQueCruzaLaSemana() {
        assertEquals(EnumSet.of(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY, DayOfWeek.MONDAY),
                Horario.diasDeLaSemana("S\u00e1b a Lun"));
    }

    @Test
    public void sinDiasValidosNoOcurreNunca() {
        assertTrue(Horario.diasDeLaSemana("por definir").isEmpty());
    }
}
