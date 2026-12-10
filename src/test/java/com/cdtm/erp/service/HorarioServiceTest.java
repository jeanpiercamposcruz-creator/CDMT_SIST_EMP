package com.cdtm.erp.service;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.cdtm.erp.model.CertificacionPersonal;
import com.cdtm.erp.model.Horario;
import com.cdtm.erp.model.Personal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Test;

public class HorarioServiceTest {

    private final Personal futbol = new Personal("P1", "Profe Futbol", "12345678", "", "F\u00fatbol",
            Personal.ROL_ENT, 0, true, "", "");
    private final List<Horario> existentes = Collections.singletonList(
            horario("HOR-1", "SED-CSJ", "Lun - Mi\u00e9 - Vie", "16:00", "18:00"));

    private static Horario horario(String id, String sede, String dias, String ini, String fin) {
        return new Horario(id, sede, "DEP-FUT", 2014, ini, fin, Arrays.asList("P1"), dias, 25);
    }

    @Test
    public void bloqueaElMismoEntrenadorEnDosSedesALaMismaHora() {
        assertNotNull(HorarioService.validarAsignacion(horario("HOR-2", "SED-EST", "Lun - Mi\u00e9 - Vie", "17:00", "19:00"),
                "F\u00fatbol", futbol, existentes, Collections.<CertificacionPersonal>emptyList()));
    }

    @Test
    public void permiteOtroTurnoOtrosDiasOLaMismaSede() {
        List<CertificacionPersonal> sin = Collections.emptyList();
        assertNull(HorarioService.validarAsignacion(horario("HOR-2", "SED-EST", "Lun - Mi\u00e9 - Vie", "18:00", "20:00"),
                "F\u00fatbol", futbol, existentes, sin));
        assertNull(HorarioService.validarAsignacion(horario("HOR-2", "SED-EST", "Mar - Jue - S\u00e1b", "16:00", "18:00"),
                "F\u00fatbol", futbol, existentes, sin));
        assertNull(HorarioService.validarAsignacion(horario("HOR-2", "SED-CSJ", "Lun - Mi\u00e9 - Vie", "16:00", "18:00"),
                "F\u00fatbol", futbol, existentes, sin));
    }

    @Test
    public void otroDeporteRequiereCertificacionVigente() {
        Horario voley = horario("HOR-3", "SED-UBA", "Mar - Jue - S\u00e1b", "08:00", "10:00");
        assertNotNull(HorarioService.validarAsignacion(voley, "V\u00f3ley", futbol, existentes,
                Collections.<CertificacionPersonal>emptyList()));
        CertificacionPersonal vencida = new CertificacionPersonal(1, "P1", "Entrenador de voley Nivel I", "FPV",
                LocalDate.now().minusDays(1), "Vigente");
        assertFalse(HorarioService.habilitadoEn(futbol, "V\u00f3ley", Collections.singletonList(vencida)));
        CertificacionPersonal vigente = new CertificacionPersonal(2, "P1", "Entrenador de voley Nivel I", "FPV",
                LocalDate.now().plusYears(1), "Vigente");
        assertTrue(HorarioService.habilitadoEn(futbol, "V\u00f3ley", Collections.singletonList(vigente)));
    }

    @Test
    public void ventanaDeAsistenciaSoloElDiaDelTurnoConQuinceMinutosDeMargen() {
        Horario h = existentes.get(0); // Lun - Mie - Vie 16:00-18:00
        java.time.LocalDateTime lunes = java.time.LocalDateTime.of(2027, 1, 4, 15, 45);
        assertNull(HorarioService.validarVentanaAsistencia(h, lunes));
        assertNull(HorarioService.validarVentanaAsistencia(h, lunes.withHour(18).withMinute(15)));
        assertNotNull(HorarioService.validarVentanaAsistencia(h, lunes.withMinute(44)));
        assertNotNull(HorarioService.validarVentanaAsistencia(h, lunes.withHour(18).withMinute(16)));
        assertNotNull(HorarioService.validarVentanaAsistencia(h, lunes.plusDays(1)));
    }
}
