package com.cdtm.erp.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/** Escáner móvil: tokens de sesión y registro de asistencia por código. */
public class EscanerServiceTest {

    private static final OffsetDateTime HOY = OffsetDateTime.of(2027, 1, 4, 16, 5, 0, 0, ZoneOffset.ofHours(-5));
    private Connection c;

    @Before
    public void preparar() throws Exception {
        c = DriverManager.getConnection("jdbc:sqlite::memory:");
        try (Statement st = c.createStatement()) {
            st.executeUpdate(new String(Files.readAllBytes(Paths.get("database/schema.sql")), StandardCharsets.UTF_8));
            st.executeUpdate("INSERT INTO sede (id, nombre, tipo_alquiler) VALUES ('S1','Norte','Mensual'), ('S2','Sur','Mensual')");
            st.executeUpdate("INSERT INTO deporte (id, nombre) VALUES ('D1','Futbol')");
            st.executeUpdate("INSERT INTO horario (id, sede_id, deporte_id, categoria, hora_inicio, hora_fin) "
                    + "VALUES ('H1','S1','D1',2015,'16:00','18:00')");
            st.executeUpdate("INSERT INTO alumno (id, nombres, apellidos, dni, sexo, fecha_nacimiento, deporte_id, "
                    + "sede_id, horario_id, fecha_registro) VALUES "
                    + "('260001','Ana','Ruiz','71234567','F','01/01/2015','D1','S1','H1','01/12/2026')");
            st.executeUpdate("INSERT INTO personal (id, nombre, dni, rol) VALUES ('PER-ENT-0001','Luis Paz','45678912','ENT')");
            st.executeUpdate("INSERT INTO horario_profesor VALUES ('H1','PER-ENT-0001')");
        }
    }

    @After
    public void cerrar() throws Exception {
        c.close();
    }

    @Test
    public void elTokenEsAleatorioYElCodigoCortoSonSusSeisPrimeros() {
        String t = EscanerService.generarToken();
        assertTrue(t.matches("[A-HJ-NP-Z2-9]{32}"));
        assertNotEquals(t, EscanerService.generarToken());
        assertEquals(t.substring(0, 6), EscanerService.codigoCorto(t));
        assertEquals("https://x.app/escaner.html?token=" + t, EscanerService.enlace("https://x.app/", t));
    }

    @Test
    public void laSesionValeCuatroHorasConTokenOCodigoCorto() throws Exception {
        String t = EscanerService.crearSesion(c, "S1", 1, EscanerService.TIPO_ALUMNOS, HOY);
        assertEquals("S1", EscanerService.validarSesion(c, t, HOY)[0]);
        assertNotNull(EscanerService.validarSesion(c, t.substring(0, 6).toLowerCase(), HOY.plusHours(3)));
        assertNull(EscanerService.validarSesion(c, t, HOY.plusHours(4).plusMinutes(1)));
        assertNull(EscanerService.validarSesion(c, "NOEXISTE", HOY));
        assertNull(EscanerService.validarSesion(c, t.substring(0, 5), HOY));
        try (Statement st = c.createStatement()) {
            st.executeUpdate("UPDATE asistencia_sesiones_escaner SET activa = 0");
        }
        assertNull(EscanerService.validarSesion(c, t, HOY));
    }

    @Test
    public void toleraDiezMinutos() {
        assertEquals("Presente", EscanerService.estadoPorHora("16:00", LocalTime.of(15, 40)));
        assertEquals("Presente", EscanerService.estadoPorHora("16:00", LocalTime.of(16, 10)));
        assertEquals("Tardanza", EscanerService.estadoPorHora("16:00", LocalTime.of(16, 11)));
    }

    @Test
    public void registraAlumnoPorCualquierFormatoYNoDuplica() throws Exception {
        String t = EscanerService.crearSesion(c, "S1", 1, EscanerService.TIPO_ALUMNOS, HOY);
        EscanerService.Lectura r = EscanerService.registrar(c, t, "CDTM:260001", HOY);
        assertTrue(r.ok);
        assertEquals("Ana Ruiz", r.nombre);
        assertEquals("Presente", r.estado);
        for (String codigo : new String[]{"CDTM-ALU-260001", "260001", "71234567"}) {
            EscanerService.Lectura otra = EscanerService.registrar(c, t, codigo, HOY.plusMinutes(30));
            assertEquals("Ya estaba registrado", otra.mensaje);
            assertEquals("16:05", otra.hora);
            assertEquals("Presente", otra.estado);
        }
    }

    @Test
    public void registraPersonalConTardanza() throws Exception {
        String t = EscanerService.crearSesion(c, "S1", 1, EscanerService.TIPO_PERSONAL, HOY);
        EscanerService.Lectura r = EscanerService.registrar(c, t, "CDTM-PER-ENT-0001", HOY.plusMinutes(20));
        assertTrue(r.mensaje, r.ok);
        assertEquals("Tardanza", r.estado);
        assertEquals("16:25", r.hora);
    }

    @Test
    public void rechazaCodigoDesconocidoOtraSedeYTokenFalso() throws Exception {
        String norte = EscanerService.crearSesion(c, "S1", 1, EscanerService.TIPO_ALUMNOS, HOY);
        String sur = EscanerService.crearSesion(c, "S2", 1, EscanerService.TIPO_ALUMNOS, HOY);
        assertFalse(EscanerService.registrar(c, norte, "999999", HOY).ok);
        assertFalse(EscanerService.registrar(c, sur, "260001", HOY).ok);
        assertFalse(EscanerService.registrar(c, "FALSO", "260001", HOY).ok);
    }
}
