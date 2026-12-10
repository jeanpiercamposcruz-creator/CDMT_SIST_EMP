package com.cdtm.erp.dao;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class CuposTest {

    @Test
    public void sobrecupoSoloSeBloqueaConLaValidacionEstrictaActiva() {
        assertFalse(Cupos.rechaza(25, 25, false)); // aforo referencial: se advierte, no se bloquea
        assertFalse(Cupos.rechaza(30, 25, false));
        assertFalse(Cupos.rechaza(24, 25, true));
        assertTrue(Cupos.rechaza(25, 25, true));
    }
}
