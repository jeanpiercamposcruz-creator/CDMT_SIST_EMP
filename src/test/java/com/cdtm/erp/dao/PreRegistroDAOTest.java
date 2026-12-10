package com.cdtm.erp.dao;

import static org.junit.Assert.assertEquals;

import com.cdtm.erp.model.PreRegistro;
import com.cdtm.erp.service.PreRegistroService;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;

/** Pre-registro web: prioridad presencial, autocorrección, limpieza temporal y mapeo hacia Matrícula. */
public class PreRegistroDAOTest {

    private static PreRegistro pr(int id, String modalidad, boolean ayuda) {
        PreRegistro p = new PreRegistro();
        p.id = id;
        p.modalidad = modalidad;
        p.requiereAyuda = ayuda;
        return p;
    }

    @Test
    public void priorizaAyudaPresencialLuegoPresencialYLuegoVirtual() {
        List<PreRegistro> r = PreRegistroService.ordenar(Arrays.asList(
                pr(1, "Virtual", true), pr(2, "Presencial", false), pr(3, "Virtual", false),
                pr(4, "Presencial", true), pr(5, "Presencial", false)));
        StringBuilder ids = new StringBuilder();
        r.forEach(p -> ids.append(p.id));
        assertEquals("42513", ids.toString());
    }

    @Test
    public void autocorrigeNombresYNumeros() {
        assertEquals("Juan Perez", PreRegistroService.tituloPropio("  JUAN   PEREZ "));
        assertEquals("María José Ñique-Solís", PreRegistroService.tituloPropio("maría josé ñique-solís"));
        assertEquals("987654321", PreRegistroService.soloDigitos("987 654-321"));
    }

    @Test
    public void marcaComoFaltanteSoloLoQueElPadreNoLleno() {
        PreRegistro p = pr(1, "Presencial", false);
        p.nombres = "Ana";
        p.apellidos = "Ruiz";
        p.deporteId = "D01";
        p.sedeId = "CSJ";
        p.apoderado = "Rosa Ruiz";
        p.celular = "987654321";
        p.sexo = "F";
        assertEquals(Arrays.asList("dni", "fecha_nacimiento", "horario", "correo", "seguro"), PreRegistroService.camposFaltantes(p));
    }

    @Test
    public void limpiezaTemporalNoTocaAlumnosNiVirtualesDeHoy() throws Exception {
        try (Connection c = DriverManager.getConnection("jdbc:sqlite::memory:");
             Statement st = c.createStatement()) {
            st.executeUpdate(new String(Files.readAllBytes(Paths.get("database/schema.sql")), StandardCharsets.UTF_8));
            st.executeUpdate(new String(Files.readAllBytes(Paths.get("database/seed.sql")), StandardCharsets.UTF_8));
            st.executeUpdate("DELETE FROM preregistro_solicitudes");  // el seed trae 2 solicitudes que este test no cuenta
            int alumnos = contar(st, "alumno");
            String sql = "INSERT INTO preregistro_solicitudes (codigo_solicitud, modalidad, nombres, apellidos, requiere_ayuda, estado, creado_en) VALUES ";
            st.executeUpdate(sql + "('PR-AAAAAA1','Presencial','A','A',0,'Pendiente','08/12/2026 18:00:00')");  // ayer: se purga
            st.executeUpdate(sql + "('PR-AAAAAA2','Virtual','B','B',0,'Pendiente','08/12/2026 18:00:00')");     // virtual de ayer: se queda
            st.executeUpdate(sql + "('PR-AAAAAA3','Virtual','C','C',0,'Atendido','08/12/2026 18:00:00')");      // atendido de ayer: se purga
            st.executeUpdate(sql + "('PR-AAAAAA4','Presencial','D','D',1,'Pendiente','09/12/2026 09:00:00')");  // hoy: se queda
            st.executeUpdate(sql + "('PR-AAAAAA5','Virtual','E','E',0,'Pendiente','09/12/2026 09:30:00')");

            st.executeUpdate("UPDATE preregistro_solicitudes SET horario_id = 'HOR-0001', plan_meses = 3, "
                    + "consentimiento_datos = 1, sedes_habilitadas = 'SED-A,SED-B' WHERE codigo_solicitud = 'PR-AAAAAA4'");
            assertEquals(2, PreRegistroDAO.purgarDiasAnteriores(c, LocalDate.of(2026, 12, 9)));
            List<PreRegistro> pend = PreRegistroDAO.listarPendientes(c);
            assertEquals("PR-AAAAAA4", pend.get(0).codigo);
            assertEquals("HOR-0001", pend.get(0).horarioId);   // campos v2 leidos desde la tabla
            assertEquals(3, pend.get(0).planMeses);
            assertEquals(true, pend.get(0).consentimiento);
            assertEquals("SED-A,SED-B", pend.get(0).sedesHabilitadas);
            assertEquals(3, pend.size());

            assertEquals(1, st.executeUpdate(PreRegistroDAO.SQL_LIMPIAR_PRESENCIALES));
            assertEquals(2, contar(st, "preregistro_solicitudes"));
            assertEquals(alumnos, contar(st, "alumno"));
        }
    }

    private static int contar(Statement st, String tabla) throws Exception {
        try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + tabla)) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
