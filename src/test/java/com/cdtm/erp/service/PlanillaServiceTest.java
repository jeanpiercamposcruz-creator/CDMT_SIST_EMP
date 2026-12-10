package com.cdtm.erp.service;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import com.cdtm.erp.model.Asistencia;
import com.cdtm.erp.model.Horario;
import com.cdtm.erp.model.Personal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import org.junit.Test;

public class PlanillaServiceTest {

    private static final Horario TURNO = new Horario("HOR-1", "SED-CSJ", "DEP-FUT", 2014, "16:00", "18:00",
            Collections.singletonList("P1"), "Lun - Mi\u00e9 - Vie", 25);

    private static Personal personal(String jornada, double sueldo, double tarifa) {
        Personal p = new Personal("P1", "Profe", "12345678", "", "F\u00fatbol", Personal.ROL_ENT, tarifa, true, "", "");
        p.setJornada(jornada);
        p.setSueldoFijo(sueldo);
        return p;
    }

    private static Asistencia marca(String entrada, String salida, String estado, String obs) {
        Asistencia a = new Asistencia(LocalDate.of(2026, 12, 2), Asistencia.TIPO_PERSONAL, "P1", "HOR-1", null, null);
        a.setEstado(estado);
        a.setHoraEntrada(entrada);
        a.setHoraSalida(salida);
        a.setObservaciones(obs);
        return a;
    }

    @Test
    public void sueldoFijoYTarifaPorHoraSeExcluyenSegunLaJornada() {
        assertArrayEquals(new double[]{1800.0, 0.0}, PlanillaService.normalizar("Tiempo completo", 1800, 25), 0.001);
        assertArrayEquals(new double[]{1100.0, 0.0}, PlanillaService.normalizar("Tiempo parcial", 1100, 25), 0.001);
        assertArrayEquals(new double[]{0.0, 25.0}, PlanillaService.normalizar("Por horas", 1800, 25), 0.001);
    }

    @Test
    public void tardanzaSeDescuentaDesdeElMinuto11() {
        assertEquals(0.0, PlanillaService.descuentoTardanza(10, 30.0), 0.001);
        assertEquals(0.5, PlanillaService.descuentoTardanza(11, 30.0), 0.001);
        assertEquals(30, PlanillaService.minutosTardanza("16:00", "16:30"));
        assertEquals(10.0, PlanillaService.descuentoTardanza(30, 30.0), 0.001);
    }

    @Test
    public void liquidaHorasExtrasAprobadasTardanzaYFaltaDelPersonalFijo() {
        Personal p = personal("Tiempo completo", 1300.0, 0.0);
        double vh = PlanillaService.valorHora(1300.0, 6.0); // 6 h/semana -> 1300 / 26 = 50.00
        assertEquals(50.0, vh, 0.001);
        PlanillaService.Liquidacion l = PlanillaService.liquidar(p, Arrays.asList(
                marca("16:00", "20:00", Asistencia.ESTADO_PRESENTE, "2 horas extras de apoyo aprobadas"),
                marca("16:30", "18:00", Asistencia.ESTADO_TARDANZA, "Tardanza de 30 minutos"),
                marca("", "", Asistencia.ESTADO_FALTA, "Inasistencia injustificada"),
                marca("", "", Asistencia.ESTADO_PERMISO, "Permiso por salud")),
                id -> TURNO, 6.0);
        assertEquals(1300.0, l.base, 0.001);
        assertEquals(125.0, l.extras, 0.001);           // 2 h x 50 x 1.25
        assertEquals(16.67 + 100.0, l.descuentos, 0.01); // 20 min tarde + falta de 2 h; el permiso no descuenta
        assertEquals(1300.0 + 125.0 - 116.67, l.getNeto(), 0.01);
    }

    @Test
    public void horasExtrasSinAprobacionNoSePagan() {
        PlanillaService.Liquidacion l = PlanillaService.liquidar(personal("Tiempo completo", 1300.0, 0.0),
                Collections.singletonList(marca("16:00", "20:00", Asistencia.ESTADO_PRESENTE, "Se quedo ordenando")),
                id -> TURNO, 6.0);
        assertEquals(0.0, l.extras, 0.001);
    }

    @Test
    public void elPersonalPorHorasCobraLasHorasEfectivamenteDictadas() {
        PlanillaService.Liquidacion l = PlanillaService.liquidar(personal("Por horas", 0.0, 25.0), Arrays.asList(
                marca("16:00", "18:00", Asistencia.ESTADO_PRESENTE, ""),
                marca("16:30", "18:00", Asistencia.ESTADO_TARDANZA, ""),
                marca("", "", Asistencia.ESTADO_FALTA, "")),
                id -> TURNO, 0.0);
        assertEquals(3.5, l.horas, 0.001);
        assertEquals(87.5, l.base, 0.001);
        assertEquals(0.0, l.descuentos, 0.001);
        assertEquals(87.5, l.getNeto(), 0.001);
    }
}
