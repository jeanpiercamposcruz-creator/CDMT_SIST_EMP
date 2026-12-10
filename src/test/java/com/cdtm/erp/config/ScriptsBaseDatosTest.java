package com.cdtm.erp.config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.cdtm.erp.util.Seguridad;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Comprueba que database/schema.sql + database/seed.sql crean la base completa,
 * con integridad referencial valida y datos de prueba en los modulos principales.
 * (Se ejecuta con el directorio del proyecto como carpeta de trabajo, como hace Maven.)
 */
public class ScriptsBaseDatosTest {

    private Connection conn;

    @Before
    public void crearBaseEnMemoria() throws Exception {
        conn = DriverManager.getConnection("jdbc:sqlite::memory:");
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
            st.executeUpdate(leer("database/schema.sql"));
            st.executeUpdate(leer("database/seed.sql"));
        }
    }

    @After
    public void cerrar() throws SQLException {
        conn.close();
    }

    private static String leer(String ruta) throws Exception {
        return new String(Files.readAllBytes(Paths.get(ruta)), StandardCharsets.UTF_8);
    }

    private int contar(String tabla) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + tabla)) {
            rs.next();
            return rs.getInt(1);
        }
    }

    @Test
    public void creaLas28TablasDelModelo() throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT COUNT(*) FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%'")) {
            rs.next();
            assertEquals(28, rs.getInt(1));
        }
    }

    @Test
    public void cargaDatosDePruebaEnLosModulosPrincipales() throws SQLException {
        for (String tabla : new String[]{"sede", "personal", "usuario", "horario", "alumno", "producto", "venta", "movimiento_caja", "cuota_pension", "kit_venta"}) {
            assertTrue("Sin datos de prueba en " + tabla, contar(tabla) > 0);
        }
    }

    @Test
    public void laCuentaAdministradorSeGuardaConClaveCifrada() throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT usuario, clave_hash, sal, rol, activo FROM usuario WHERE LOWER(usuario) = 'admin@cdmt.com'")) {
            assertTrue("Falta la cuenta administradora en la tabla usuario", rs.next());
            assertEquals("ADMIN", rs.getString("rol"));
            assertEquals(1, rs.getInt("activo"));
            assertTrue("La contraseña de demostración no coincide con la huella guardada",
                    Seguridad.verificarClave(Seguridad.CLAVE_DEMO, rs.getString("sal"), rs.getString("clave_hash")));
        }
    }

    @Test
    public void elEstadoDelLoginIniciaSinBloqueo() throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT intentos, nivel, bloqueado_hasta FROM login_estado WHERE id = 1")) {
            assertTrue("Falta la fila inicial de login_estado", rs.next());
            assertEquals(0, rs.getInt("intentos"));
            assertEquals(0, rs.getInt("nivel"));
            assertNull(rs.getString("bloqueado_hasta"));
        }
    }

    @Test
    public void noHayViolacionesDeClavesForaneas() throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("PRAGMA foreign_key_check")) {
            assertTrue("Hay filas que violan una clave foranea", !rs.next());
        }
    }

    @Test
    public void laBaseEntregadaCoincideConLosScripts() throws Exception {
        try (Connection entregada = DriverManager.getConnection("jdbc:sqlite:database/cdtm_erp.db")) {
            for (String tabla : new String[]{"sede", "personal", "usuario", "login_estado", "alumno", "venta", "movimiento_caja", "producto", "cuota_pension", "kit_venta"}) {
                try (Statement st = entregada.createStatement();
                     ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + tabla)) {
                    rs.next();
                    assertEquals(tabla, contar(tabla), rs.getInt(1));
                }
            }
        }
    }

    @Test
    public void lasFechasDelSeedEstanEnFormatoPeruano() throws SQLException {
        String[][] cols = {{"alumno", "fecha_registro"}, {"alumno", "fecha_nacimiento"}, {"venta", "fecha_hora"},
            {"movimiento_caja", "fecha"}, {"cuota_pension", "fecha_vencimiento"}, {"auditoria_eventos", "fecha_hora"},
            {"contrato_alquiler", "fecha_inicio"}, {"asistencia", "fecha"}, {"kit_venta", "fecha_pedido"}};
        for (String[] tc : cols) {
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + tc[0] + " WHERE " + tc[1]
                         + " NOT GLOB '[0-3][0-9]/[01][0-9]/[12][0-9][0-9][0-9]*'"
                         + " AND " + tc[1] + " NOT GLOB '[12][0-9][0-9][0-9]-[01][0-9]-[0-3][0-9]*'")) {
                rs.next();
                assertEquals(tc[0] + "." + tc[1] + " fuera de dd/MM/yyyy ni yyyy-MM-dd", 0, rs.getInt(1));
            }
        }
    }

    /** Filtro de mes que acepta las dos formas de fecha de la base: dd/MM/yyyy y yyyy-MM-dd (Formato lee ambas). */
    private static String filtroMes(String columna, int mes) {
        return String.format("(substr(%1$s, 4, 7) = '%2$02d/2026' OR substr(%1$s, 1, 7) = '2026-%2$02d')", columna, mes);
    }

    private double valor(String sql) throws SQLException {
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getDouble(1);
        }
    }

    @Test
    public void poblaElNegocioCompletoDeJulioADiciembre() throws SQLException {
        assertEquals(5, contar("sede"));
        assertEquals(10, contar("personal"));
        assertEquals(27, contar("horario"));
        assertEquals(261, contar("alumno"));
        assertEquals(130, (int) valor("SELECT COUNT(*) FROM alumno WHERE sexo = 'F'"));
        assertEquals("12 categorias con 10 hombres y 10 mujeres (CAT-2009 tiene 11 hombres)", 12, (int) valor(
                "SELECT COUNT(*) FROM (SELECT h.categoria FROM alumno a JOIN horario h ON h.id = a.horario_id "
                + "GROUP BY h.categoria HAVING SUM(a.sexo = 'M') = 10 AND SUM(a.sexo = 'F') = 10)"));
        int[] nuevos = {35, 48, 42, 30, 55, 51};
        for (int m = 7; m <= 12; m++) {
            assertEquals("Inscritos en el mes " + m, nuevos[m - 7], (int) valor(
                    "SELECT COUNT(*) FROM alumno WHERE " + filtroMes("fecha_registro", m)));
        }
        assertEquals("Exactamente 4 alumnos con deuda", 4, (int) valor(
                "SELECT COUNT(*) FROM alumno WHERE monto_pagado < costo_matricula + costo_mensualidad * meses"));
        assertEquals("Exactamente 4 fichas con datos pendientes", 4, (int) valor(
                "SELECT COUNT(*) FROM alumno WHERE foto = '' OR contacto_emergencia_tel = ''"));
        assertEquals(0, (int) valor("SELECT COUNT(*) FROM horario WHERE cupo_maximo <> 25"));
        assertEquals("false", valorTexto("SELECT valor FROM configuracion WHERE clave = 'horario.bloquear.sobrecupo'"));
    }

    private String valorTexto(String sql) throws SQLException {
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            assertTrue(rs.next());
            return rs.getString(1);
        }
    }

    @Test
    public void ningunEntrenadorDictaEnDosSedesALaMismaHora() throws SQLException {
        assertEquals(0, (int) valor("SELECT COUNT(*) FROM horario_profesor pa "
                + "JOIN horario a ON a.id = pa.horario_id "
                + "JOIN horario_profesor pb ON pb.personal_id = pa.personal_id AND pb.horario_id <> pa.horario_id "
                + "JOIN horario b ON b.id = pb.horario_id "
                + "WHERE a.sede_id <> b.sede_id AND a.dias_semana = b.dias_semana "
                + "AND a.hora_inicio < b.hora_fin AND b.hora_inicio < a.hora_fin"));
    }

    @Test
    public void elSueldoFijoYLaTarifaPorHoraSonExcluyentes() throws SQLException {
        assertEquals(0, (int) valor("SELECT COUNT(*) FROM personal WHERE "
                + "(jornada = 'Por horas' AND (sueldo_fijo <> 0 OR precio_hora <= 0)) OR "
                + "(jornada <> 'Por horas' AND (precio_hora <> 0 OR sueldo_fijo <= 0))"));
    }

    /** Misma formula que Finanzas.resumenMes: todas las sedes con utilidad neta positiva de julio a diciembre. */
    @Test
    public void todasLasSedesTienenUtilidadPositivaCadaMes() throws SQLException {
        for (int m = 7; m <= 12; m++) {
            String mes = String.format("'%02d/2026'", m);
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT id FROM sede")) {
                while (rs.next()) {
                    String sede = "'" + rs.getString(1) + "'";
                    double ingresos = valor("SELECT COALESCE(SUM(monto), 0) FROM movimiento_caja WHERE tipo = 'I' AND sede_id = "
                            + sede + " AND " + filtroMes("fecha", m));
                    double egresos = valor("SELECT COALESCE(SUM(monto), 0) FROM movimiento_caja WHERE tipo = 'E' AND sede_id = "
                            + sede + " AND concepto <> 'Pago de alquiler' AND " + filtroMes("fecha", m));
                    double alquiler = valor("SELECT COALESCE(SUM(monto_mensual), 0) FROM contrato_alquiler WHERE rescindido = 0 AND sede_id = " + sede);
                    double costoVentas = valor("SELECT COALESCE(SUM(d.costo_unitario * d.cantidad), 0) FROM venta v "
                            + "JOIN venta_detalle d ON d.venta_id = v.id WHERE v.sede_id = " + sede
                            + " AND " + filtroMes("v.fecha_hora", m));
                    double kits = valor("SELECT COALESCE(SUM(costo_confeccion), 0) FROM kit_venta WHERE sede_id = " + sede
                            + " AND " + filtroMes("fecha_pedido", m));
                    double utilidad = ingresos - egresos - alquiler - costoVentas - kits;
                    assertTrue(sede + " mes " + m + " utilidad " + utilidad, utilidad > 0);
                    assertTrue("Falta el pago de alquiler de " + sede + " en " + m, valor(
                            "SELECT COUNT(*) FROM movimiento_caja WHERE concepto = 'Pago de alquiler' AND sede_id = "
                            + sede + " AND " + filtroMes("fecha", m)) == 1);
                }
            }
        }
    }

    @Test
    public void ordenaFechasPeruanasCronologicamenteAlCruzarMesYAnio() throws SQLException {
        try (Statement st = conn.createStatement()) {
            st.execute("CREATE TEMP TABLE f (fecha TEXT)");
            st.execute("INSERT INTO f VALUES ('05/01/2027 08:00:00'), ('31/12/2026 23:59:59'), "
                    + "('01/12/2026 10:00:00'), ('15/11/2026 09:00:00')");
            String orden = ConexionDB.fechaOrdenTexto("fecha");
            StringBuilder r = new StringBuilder();
            try (ResultSet rs = st.executeQuery("SELECT fecha FROM f ORDER BY " + orden + " ASC")) {
                while (rs.next()) {
                    r.append(rs.getString(1), 0, 10).append(';');
                }
            }
            assertEquals("15/11/2026;01/12/2026;31/12/2026;05/01/2027;", r.toString());
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM f WHERE " + orden + " >= '2026-12-01 00:00:00' AND "
                    + orden + " <= '2026-12-31 23:59:59'")) {
                rs.next();
                assertEquals(2, rs.getInt(1));
            }
        }
    }
}
