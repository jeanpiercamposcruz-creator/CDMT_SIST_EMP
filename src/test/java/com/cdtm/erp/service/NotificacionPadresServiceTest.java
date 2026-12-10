package com.cdtm.erp.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.cdtm.erp.model.Alumno;
import com.cdtm.erp.model.Asistencia;
import com.cdtm.erp.service.NotificacionPadresService.Canal;
import com.cdtm.erp.service.NotificacionPadresService.Contacto;
import com.cdtm.erp.service.NotificacionPadresService.Motivo;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

public class NotificacionPadresServiceTest {

    private static Alumno alumno(String id, String nombres, String dni, String celular, String correo,
            double pagado, String foto) {
        Alumno a = new Alumno();
        a.setId(id);
        a.setNombres(nombres);
        a.setApellidos("Quispe Rojas");
        a.setDni(dni);
        a.setApoderado("Rosa Rojas");
        a.setCelular(celular);
        a.setCorreo(correo);
        a.setFoto(foto);
        a.setSeguro("SIS");
        a.setEstado(Alumno.ESTADO_ACTIVO);
        a.setCostoMatricula(50);
        a.setCostoMensualidad(100);
        a.setMeses(2);          // total 250
        a.setMontoPagado(pagado);
        return a;
    }

    private final Alumno conDeuda = alumno("AL-001", "Luis", "12345678", "987654321", "rosa@correo.com", 100, "x.jpg");
    private final Alumno alDia = alumno("AL-002", "Ana", "87654321", "", "ana@correo.com", 250, "y.jpg");
    private final Alumno incompleto = alumno("AL-003", "Mateo", "", "955444333", "", 250, "");
    private final List<Alumno> alumnos = new ArrayList<Alumno>(Arrays.asList(conDeuda, alDia, incompleto));

    @Test
    public void salidaImprevistaSoloSiEstuvoPocoYFaltabaClase() {
        com.cdtm.erp.model.Horario h = new com.cdtm.erp.model.Horario("H1", "S1", "D1", 2015, "16:00", "18:00", null);
        assertTrue(NotificacionPadresService.esSalidaImprevista(marca("16:00", "16:30"), h));
        assertFalse(NotificacionPadresService.esSalidaImprevista(marca("16:00", "16:31"), h));
        // llego tarde y salio 5 minutos antes del fin: salida normal
        assertFalse(NotificacionPadresService.esSalidaImprevista(marca("17:35", "17:55"), h));
        assertFalse(NotificacionPadresService.esSalidaImprevista(marca("16:00", "17:55"), h));
        assertFalse(NotificacionPadresService.esSalidaImprevista(marca("16:00", ""), h));
    }

    private static Asistencia marca(String entrada, String salida) {
        Asistencia a = new Asistencia(LocalDate.now(), Asistencia.TIPO_ALUMNO, "AL-001", "H1", true, null);
        a.setHoraEntrada(entrada);
        a.setHoraSalida(salida);
        return a;
    }

    @Test
    public void saludoSegunLaHora() {
        assertEquals("Buenos días", NotificacionPadresService.saludo(LocalTime.of(0, 0)));
        assertEquals("Buenos días", NotificacionPadresService.saludo(LocalTime.of(11, 59)));
        assertEquals("Buenas tardes", NotificacionPadresService.saludo(LocalTime.of(12, 0)));
        assertEquals("Buenas tardes", NotificacionPadresService.saludo(LocalTime.of(17, 59)));
        assertEquals("Buenas noches", NotificacionPadresService.saludo(LocalTime.of(18, 0)));
        assertEquals("Buenas noches", NotificacionPadresService.saludo(LocalTime.of(23, 59)));
    }

    @Test
    public void filtraDeudaEIncompleto() {
        List<Contacto> deuda = NotificacionPadresService.consultar(Motivo.DEUDA, "", alumnos,
                new ArrayList<Asistencia>());
        assertEquals(1, deuda.size());
        assertEquals("AL-001", deuda.get(0).getAlumno().getId());
        assertEquals("Debe S/ 150.00", deuda.get(0).getResumen());

        List<Contacto> inc = NotificacionPadresService.consultar(Motivo.INCOMPLETO, "", alumnos,
                new ArrayList<Asistencia>());
        // AL-003 (DNI, Foto, Correo) va primero; AL-002 solo no tiene celular.
        assertEquals(2, inc.size());
        assertEquals("AL-003", inc.get(0).getAlumno().getId());
        assertEquals("AL-002", inc.get(1).getAlumno().getId());
        assertTrue(inc.get(0).getResumen().contains("DNI"));
        assertTrue(inc.get(0).getResumen().contains("Foto"));
    }

    @Test
    public void inactivosNoSeContactan() {
        conDeuda.setEstado(Alumno.ESTADO_INACTIVO);
        assertTrue(NotificacionPadresService.consultar(Motivo.DEUDA, "", alumnos, new ArrayList<Asistencia>()).isEmpty());
    }

    @Test
    public void buscaPorCodigoDniYNombreSinTildes() {
        assertEquals(1, NotificacionPadresService.consultar(Motivo.DEUDA, "al-001", alumnos, new ArrayList<Asistencia>()).size());
        assertEquals(1, NotificacionPadresService.consultar(Motivo.DEUDA, "1234", alumnos, new ArrayList<Asistencia>()).size());
        assertEquals(1, NotificacionPadresService.consultar(Motivo.DEUDA, "LUIS quispe", alumnos, new ArrayList<Asistencia>()).size());
        assertEquals(0, NotificacionPadresService.consultar(Motivo.DEUDA, "zzz", alumnos, new ArrayList<Asistencia>()).size());
        assertEquals(1, NotificacionPadresService.consultar(Motivo.DEUDA, "rosa rojas", alumnos, new ArrayList<Asistencia>()).size());
    }

    @Test
    public void inasistenciaUsaHoySiHayFaltasYSinoLaUltimaSesion() {
        LocalDate hoy = LocalDate.now();
        List<Asistencia> asis = new ArrayList<Asistencia>();
        asis.add(new Asistencia(hoy.minusDays(3), Asistencia.TIPO_ALUMNO, "AL-002", "H1", Boolean.FALSE, null));
        asis.add(new Asistencia(hoy.minusDays(1), Asistencia.TIPO_ALUMNO, "AL-001", "H1", Boolean.FALSE, null));
        asis.add(new Asistencia(hoy, Asistencia.TIPO_ALUMNO, "AL-001", "H1", Boolean.TRUE, null));
        // Hoy no hay faltas: se muestra la última sesión con faltas (ayer, AL-001).
        assertEquals(hoy.minusDays(1), NotificacionPadresService.fechaInasistencias(asis));
        List<Contacto> r = NotificacionPadresService.consultar(Motivo.INASISTENCIA, "", alumnos, asis);
        assertEquals(1, r.size());
        assertEquals("AL-001", r.get(0).getAlumno().getId());

        asis.add(new Asistencia(hoy, Asistencia.TIPO_ALUMNO, "AL-002", "H1", Boolean.FALSE, null));
        assertEquals(hoy, NotificacionPadresService.fechaInasistencias(asis));
        r = NotificacionPadresService.consultar(Motivo.INASISTENCIA, "", alumnos, asis);
        assertEquals(1, r.size());
        assertEquals("AL-002", r.get(0).getAlumno().getId());
        // Una falta de personal o un permiso no cuentan.
        asis.add(new Asistencia(hoy, Asistencia.TIPO_PERSONAL, "AL-003", "H1", Boolean.FALSE, null));
        assertEquals(1, NotificacionPadresService.consultar(Motivo.INASISTENCIA, "", alumnos, asis).size());
    }

    @Test
    public void canalesSegunWhatsAppYCorreo() {
        assertEquals(Canal.WHATSAPP_Y_CORREO, NotificacionPadresService.canalPara("987654321", "a@b.com", true));
        assertEquals(Canal.SOLO_WHATSAPP, NotificacionPadresService.canalPara("987654321", "", true));
        assertEquals(Canal.SOLO_CORREO, NotificacionPadresService.canalPara("987654321", "a@b.com", false));
        assertEquals(Canal.SOLO_CORREO, NotificacionPadresService.canalPara("", "a@b.com", true));
        assertEquals(Canal.NINGUNO, NotificacionPadresService.canalPara("987654321", "", false));
        assertEquals(Canal.NINGUNO, NotificacionPadresService.canalPara("", "mal", true));
        assertEquals("✓ Enviado por WhatsApp y Correo", Canal.WHATSAPP_Y_CORREO.estado());
        assertEquals("✓ Enviado por Correo", Canal.SOLO_CORREO.estado());
    }

    @Test
    public void urlDeWhatsAppConPrefijoPeruYTextoCodificado() {
        String url = NotificacionPadresService.urlWhatsApp("987 654 321", "Hola, María\nS/ 50 & más");
        assertTrue(url, url.startsWith("https://wa.me/51987654321?text="));
        assertTrue(url, url.contains("Hola%2C%20Mar%C3%ADa%0AS%2F%2050%20%26%20m%C3%A1s"));
        assertFalse(url, url.contains("+"));
        assertFalse(url, url.contains(" "));
    }

    @Test
    public void mensajeIncluyeApoderadoAlumnoCodigoDniYDetalle() {
        Contacto c = NotificacionPadresService.consultar(Motivo.DEUDA, "", alumnos, new ArrayList<Asistencia>()).get(0);
        String m = NotificacionPadresService.redactarMensaje(c, LocalTime.of(9, 30));
        assertTrue(m, m.startsWith("*CONSORCIO DEPORTIVO MADRID TRUJILLO*"));
        assertTrue(m, m.contains("Buenos días, estimado(a) Rosa Rojas."));
        assertTrue(m, m.contains("Consorcio Deportivo Madrid Trujillo"));
        assertTrue(m, m.contains("• *Alumno:* Luis Quispe Rojas"));
        assertTrue(m, m.contains("• *Código:* AL-001"));
        assertTrue(m, m.contains("• *DNI:* 12345678"));
        assertTrue(m, m.contains("S/ 150.00"));
        assertTrue(NotificacionPadresService.redactarMensaje(c, LocalTime.of(15, 0)).contains("Buenas tardes"));
        assertTrue(NotificacionPadresService.redactarMensaje(c, LocalTime.of(20, 0)).contains("Buenas noches"));
        String html = NotificacionPadresService.redactarCorreoHtml(c, LocalTime.of(9, 30));
        assertTrue(html, html.contains("cid:logo_cdmt") && html.contains("Deuda pendiente") && html.contains("AL-001"));

        Contacto inc = NotificacionPadresService.consultar(Motivo.INCOMPLETO, "", alumnos, new ArrayList<Asistencia>()).get(0);
        String mi = NotificacionPadresService.redactarMensaje(inc, LocalTime.of(10, 0));
        assertTrue(mi, mi.contains("• *DNI:* no registrado"));
        assertTrue(mi, mi.contains("datos pendientes"));
    }

    @Test
    public void contactoSoloConCanalesValidos() {
        Contacto c = NotificacionPadresService.consultar(Motivo.INCOMPLETO, "", alumnos, new ArrayList<Asistencia>()).get(0);
        assertTrue(c.tieneCelular());
        assertFalse(c.tieneCorreo());
        assertEquals("955444333", c.getCelular());
    }
}
