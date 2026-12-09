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
    public void creaLas22TablasDelModelo() throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT COUNT(*) FROM sqlite_master WHERE type = 'table' AND name NOT LIKE 'sqlite_%'")) {
            rs.next();
            assertEquals(22, rs.getInt(1));
        }
    }

    @Test
    public void cargaDatosDePruebaEnLosModulosPrincipales() throws SQLException {
        for (String tabla : new String[]{"sede", "personal", "usuario", "horario", "alumno", "producto", "venta", "movimiento_caja", "cuota_pension", "kit_venta", "auditoria_eventos"}) {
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
            for (String tabla : new String[]{"sede", "personal", "usuario", "login_estado", "alumno", "venta", "movimiento_caja", "producto", "cuota_pension", "kit_venta", "auditoria_eventos"}) {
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
                         + " NOT GLOB '[0-3][0-9]/[01][0-9]/[12][0-9][0-9][0-9]*'")) {
                rs.next();
                assertEquals(tc[0] + "." + tc[1] + " fuera de dd/MM/yyyy", 0, rs.getInt(1));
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
