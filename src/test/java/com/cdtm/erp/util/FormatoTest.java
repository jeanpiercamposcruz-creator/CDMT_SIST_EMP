package com.cdtm.erp.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.Test;

public class FormatoTest {

    @Test
    public void escribeYLeeFechasPeruanas() {
        assertEquals("09/12/2026", Formato.fecha(LocalDate.of(2026, 12, 9)));
        assertEquals("09/12/2026 07:05:03", Formato.fechaHora(LocalDateTime.of(2026, 12, 9, 7, 5, 3)));
        assertEquals(LocalDate.of(2026, 12, 9), Formato.leerFecha("09/12/2026"));
        assertEquals(LocalDateTime.of(2026, 12, 9, 7, 5, 3), Formato.leerFechaHora("09/12/2026 07:05:03"));
        assertNull(Formato.leerFecha(""));
    }

    @Test
    public void aceptaLaSalidaIsoDePostgres() {
        assertEquals(LocalDate.of(2026, 12, 9), Formato.leerFecha("2026-12-09"));
        assertEquals(LocalDateTime.of(2026, 12, 1, 16, 22, 39), Formato.leerFechaHora("2026-12-01T16:22:39.739"));
        assertEquals(LocalDateTime.of(2026, 12, 1, 16, 22, 39), Formato.leerFechaHora("2026-12-01 16:22:39-05"));
    }
}
