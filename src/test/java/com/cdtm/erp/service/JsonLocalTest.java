package com.cdtm.erp.service;

import static org.junit.Assert.assertEquals;

import com.cdtm.erp.model.Asistencia;
import java.time.LocalDate;
import org.junit.Test;

public class JsonLocalTest {

    @Test
    public void lotePendienteSobreviveIdaYVuelta() {
        Asistencia a = new Asistencia();
        a.setFecha(LocalDate.of(2026, 12, 9));
        a.setTipo("Alumno");
        a.setRef("A\"1\n");
        OfflineSyncManager.LoteAsistencias lote = new OfflineSyncManager.LoteAsistencias();
        lote.items.add(a);
        OfflineSyncManager.LoteAsistencias r = (OfflineSyncManager.LoteAsistencias) JsonLocal
                .leer(JsonLocal.escribir(lote), OfflineSyncManager.LoteAsistencias.class);
        assertEquals(1, r.items.size());
        assertEquals(a.getFecha(), r.items.get(0).getFecha());
        assertEquals("A\"1\n", r.items.get(0).getRef());
    }
}
