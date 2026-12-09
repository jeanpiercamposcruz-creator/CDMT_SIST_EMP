package com.cdtm.erp.service;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.Collections;
import org.junit.Test;

public class PresenciaServiceTest {

    @Test
    public void soloQuedanLasPcConLatidoVigente() {
        assertEquals(Collections.singletonList("PC-1 · ana@x · desde 08:00"),
                PresenciaService.conLatido(
                        Arrays.asList("PC-1 · ana@x · desde 08:00", "PC-2 · luis@x · desde 09:00"),
                        Collections.singletonList("pc-1")));
    }
}
