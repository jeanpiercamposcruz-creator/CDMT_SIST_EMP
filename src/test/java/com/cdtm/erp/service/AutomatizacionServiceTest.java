package com.cdtm.erp.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.cdtm.erp.model.ContratoAlquiler;
import com.cdtm.erp.model.Personal;
import com.cdtm.erp.model.Sede;
import com.cdtm.erp.service.AutomatizacionService.AvisoContrato;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * Cuotas del mes, cuotas vencidas y detección de contratos por vencer, sobre una base SQLite en memoria creada
 * con database/schema.sql (se ejecuta con el directorio del proyecto como carpeta de trabajo, como hace Maven).
 */
public class AutomatizacionServiceTest {

    private static final LocalDate HOY = LocalDate.of(2026, 12, 9);

    private Connection conn;

    @Before
    public void crearBase() throws Exception {
        conn = DriverManager.getConnection("jdbc:sqlite::memory:");
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
            st.executeUpdate(new String(Files.readAllBytes(Paths.get("database/schema.sql")),
                    StandardCharsets.UTF_8));
            st.executeUpdate("INSERT INTO sede (id, nombre, tipo_alquiler) VALUES ('SED-CSJ', 'San Juan', 'Mensual')");
            st.executeUpdate("INSERT INTO deporte (id, nombre) VALUES ('DEP-FUT', 'Fútbol')");
        }
    }

    @After
    public void cerrar() throws SQLException {
        conn.close();
    }

    // ------------------------------------------------------------------ ayudas de la base

    private void alumno(String id, String estado, double mensualidad, int meses, double pagado, String registro)
            throws SQLException {
        String sql = "INSERT INTO alumno (id, nombres, apellidos, sexo, fecha_nacimiento, deporte_id, sede_id, "
                + "estado, costo_matricula, costo_mensualidad, meses, monto_pagado, fecha_registro) "
                + "VALUES (?, 'Luis', 'Vega', 'M', '10/03/2014', 'DEP-FUT', 'SED-CSJ', ?, 50, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, estado);
            ps.setDouble(3, mensualidad);
            ps.setInt(4, meses);
            ps.setDouble(5, pagado);
            ps.setString(6, registro);
            ps.executeUpdate();
        }
    }

    private void cuota(String alumnoId, int numero, String vence, String estado) throws SQLException {
        String sql = "INSERT INTO cuota_pension (alumno_id, numero_cuota, fecha_vencimiento, monto, estado) "
                + "VALUES (?, ?, ?, 90, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, alumnoId);
            ps.setInt(2, numero);
            ps.setString(3, vence);
            ps.setString(4, estado);
            ps.executeUpdate();
        }
    }

    private String texto(String sql, String param) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        }
    }

    private int cuotas(String alumnoId) throws SQLException {
        return Integer.parseInt(texto("SELECT COUNT(*) FROM cuota_pension WHERE alumno_id = ?", alumnoId));
    }

    private AutomatizacionService.Resultado correr() throws SQLException {
        return AutomatizacionService.ejecutarDiaria(conn, HOY, 10, false);
    }

    // ------------------------------------------------------------------ mensualidades

    @Test
    public void generaLaCuotaDelMesConElMontoYLaFechaLimite() throws SQLException {
        alumno("260001", "Activo", 90, 2, 140, "05/10/2026");
        cuota("260001", 1, "05/10/2026", "Pagada");
        cuota("260001", 2, "05/11/2026", "Pagada");

        AutomatizacionService.Resultado r = correr();

        assertEquals(1, r.getCuotasGeneradas());
        assertEquals(3, cuotas("260001"));
        assertEquals("10/12/2026", texto("SELECT fecha_vencimiento FROM cuota_pension "
                + "WHERE alumno_id = ? AND numero_cuota = 3", "260001"));
        assertEquals("Pendiente", texto("SELECT estado FROM cuota_pension "
                + "WHERE alumno_id = ? AND numero_cuota = 3", "260001"));
        assertEquals("90.0", texto("SELECT monto FROM cuota_pension "
                + "WHERE alumno_id = ? AND numero_cuota = 3", "260001"));
    }

    @Test
    public void laCuotaNuevaSumaUnMesAlContratoYLaDeudaDelAlumno() throws SQLException {
        // 50 + 90 x 2 = 230 contratados, 230 pagados: sin deuda. Con la cuota de diciembre debe 90.
        alumno("260001", "Activo", 90, 2, 230, "05/10/2026");
        cuota("260001", 1, "05/10/2026", "Pagada");
        cuota("260001", 2, "05/11/2026", "Pagada");
        // Y el que ya debía queda con más deuda: 50 + 90 x 1 = 140 contratados, 0 pagados.
        alumno("260002", "Activo", 90, 1, 0, "20/11/2026");
        cuota("260002", 1, "20/11/2026", "Pendiente");

        correr();

        assertEquals("3", texto("SELECT meses FROM alumno WHERE id = ?", "260001"));
        assertEquals("2", texto("SELECT meses FROM alumno WHERE id = ?", "260002"));
        // saldo = matrícula + mensualidad x meses - pagado
        assertEquals("90.0", texto("SELECT 50 + costo_mensualidad * meses - monto_pagado FROM alumno WHERE id = ?",
                "260001"));
        assertEquals("230.0", texto("SELECT 50 + costo_mensualidad * meses - monto_pagado FROM alumno WHERE id = ?",
                "260002"));
    }

    @Test
    public void noDuplicaSiSeEjecutaOtraVezElMismoDia() throws SQLException {
        alumno("260001", "Activo", 90, 1, 0, "05/10/2026");
        cuota("260001", 1, "05/10/2026", "Pendiente");

        assertEquals(1, correr().getCuotasGeneradas());
        AutomatizacionService.Resultado segunda = correr();

        assertEquals(0, segunda.getCuotasGeneradas());
        assertEquals(0, segunda.getCuotasVencidas());
        assertFalse(segunda.huboCambios());
        assertEquals(2, cuotas("260001"));
        assertEquals("2", texto("SELECT meses FROM alumno WHERE id = ?", "260001"));
    }

    @Test
    public void respetaLaCuotaQueYaVenceEnElMes() throws SQLException {
        alumno("260001", "Activo", 90, 3, 0, "20/10/2026");
        cuota("260001", 1, "20/10/2026", "Pendiente");
        cuota("260001", 2, "20/11/2026", "Pendiente");
        cuota("260001", 3, "20/12/2026", "Pendiente"); // fecha de matrícula, no el día 10

        assertEquals(0, correr().getCuotasGeneradas());
        assertEquals(3, cuotas("260001"));
    }

    @Test
    public void ignoraAlumnosInactivosYMatriculasFuturas() throws SQLException {
        alumno("260001", "Inactivo", 90, 1, 0, "05/10/2026");
        alumno("260002", "Activo", 90, 1, 0, "05/01/2027");

        assertEquals(0, correr().getCuotasGeneradas());
        assertEquals(0, cuotas("260001"));
        assertEquals(0, cuotas("260002"));
    }

    @Test
    public void lasCuotasNumeranSinChocarConLasExistentes() throws SQLException {
        alumno("260001", "Activo", 90, 5, 0, "05/06/2026");
        cuota("260001", 1, "05/06/2026", "Pagada");
        cuota("260001", 4, "05/09/2026", "Pagada");

        correr();

        assertEquals("5", texto("SELECT MAX(numero_cuota) FROM cuota_pension WHERE alumno_id = ?", "260001"));
    }

    @Test
    public void unBecadoRecibeLaCuotaYaPagada() throws SQLException {
        alumno("260001", "Activo", 0, 1, 0, "05/10/2026");

        correr();

        assertEquals("Pagada", texto("SELECT estado FROM cuota_pension WHERE alumno_id = ?", "260001"));
        assertEquals("Beca", texto("SELECT medio_pago FROM cuota_pension WHERE alumno_id = ?", "260001"));
        assertEquals("09/12/2026", texto("SELECT fecha_pago FROM cuota_pension WHERE alumno_id = ?", "260001"));
    }

    @Test
    public void elSaldoAFavorCubreLaCuotaNueva() throws SQLException {
        // 50 + 90 x 1 = 140 contratados y 300 pagados: 160 a favor, alcanza para una mensualidad.
        alumno("260001", "Activo", 90, 1, 300, "05/10/2026");

        correr();

        assertEquals("Pagada", texto("SELECT estado FROM cuota_pension WHERE alumno_id = ?", "260001"));
        assertEquals("Saldo a favor", texto("SELECT medio_pago FROM cuota_pension WHERE alumno_id = ?", "260001"));
    }

    @Test
    public void laFechaLimiteNoSePasaDelFinDeMes() {
        assertEquals(LocalDate.of(2026, 12, 10), AutomatizacionService.fechaLimite(YearMonth.of(2026, 12), 10));
        assertEquals(LocalDate.of(2027, 2, 28), AutomatizacionService.fechaLimite(YearMonth.of(2027, 2), 31));
        assertEquals(LocalDate.of(2027, 2, 1), AutomatizacionService.fechaLimite(YearMonth.of(2027, 2), 0));
    }

    @Test
    public void elDiaConfiguradoIlegibleVuelveAlPredeterminado() {
        assertEquals(10, AutomatizacionService.normalizarDia(null));
        assertEquals(10, AutomatizacionService.normalizarDia(""));
        assertEquals(10, AutomatizacionService.normalizarDia("abc"));
        assertEquals(10, AutomatizacionService.normalizarDia("0"));
        assertEquals(10, AutomatizacionService.normalizarDia("32"));
        assertEquals(5, AutomatizacionService.normalizarDia(" 5 "));
    }

    // ------------------------------------------------------------------ cuotas vencidas

    @Test
    public void marcaVencidasSoloLasPendientesConFechaPasada() throws SQLException {
        alumno("260001", "Activo", 90, 4, 0, "05/09/2026");
        cuota("260001", 1, "05/09/2026", "Pendiente"); // vencida
        cuota("260001", 2, "05/10/2026", "Pagada");    // pagada: no se toca
        cuota("260001", 3, "05/11/2026", "Vencida");   // ya estaba
        cuota("260001", 4, "09/12/2026", "Pendiente"); // vence hoy: todavía no
        cuota("260001", 5, "10/12/2026", "Pendiente"); // futura

        AutomatizacionService.Resultado r = correr();

        assertEquals(1, r.getCuotasVencidas());
        assertEquals(0, r.getCuotasGeneradas());
        assertEquals("Vencida", texto("SELECT estado FROM cuota_pension WHERE alumno_id = ? AND numero_cuota = 1",
                "260001"));
        assertEquals("Pagada", texto("SELECT estado FROM cuota_pension WHERE alumno_id = ? AND numero_cuota = 2",
                "260001"));
        assertEquals("Pendiente", texto("SELECT estado FROM cuota_pension WHERE alumno_id = ? AND numero_cuota = 4",
                "260001"));
        assertEquals("Pendiente", texto("SELECT estado FROM cuota_pension WHERE alumno_id = ? AND numero_cuota = 5",
                "260001"));
    }

    @Test
    public void despuesDelDiaLimiteLaCuotaGeneradaPasaAVencida() throws SQLException {
        alumno("260001", "Activo", 90, 1, 0, "05/11/2026");
        cuota("260001", 1, "05/11/2026", "Pendiente");

        AutomatizacionService.ejecutarDiaria(conn, LocalDate.of(2026, 12, 11), 10, false);

        assertEquals("Vencida", texto("SELECT estado FROM cuota_pension WHERE alumno_id = ? AND numero_cuota = 2",
                "260001"));
    }

    // ------------------------------------------------------------------ contratos por vencer

    private static Sede sede(String id, String nombre, boolean activa) {
        Sede s = new Sede(id, nombre, "", "", "Mensual", 1000);
        s.setActiva(activa);
        return s;
    }

    private static ContratoAlquiler contrato(String sedeId, String fin, boolean rescindido) {
        return new ContratoAlquiler(sedeId, LocalDate.of(2025, 1, 1), com.cdtm.erp.util.Formato.leerFecha(fin), 1000, "", "", rescindido);
    }

    @Test
    public void avisaContratosDeSedeVencidosOQueVencenEn15Dias() {
        List<Sede> sedes = Arrays.asList(sede("A", "Alfa", true), sede("B", "Beta", true), sede("C", "Gamma", true),
                sede("D", "Delta", true), sede("E", "Epsilon", true));
        List<ContratoAlquiler> contratos = Arrays.asList(
                contrato("A", "24/12/2026", false),  // 15 días: avisa
                contrato("B", "25/12/2026", false),  // 16 días: no
                contrato("C", "01/12/2026", false),  // vencido hace 8 días
                contrato("D", "12/12/2026", false));  // 3 días

        List<AvisoContrato> avisos = AutomatizacionService.contratosDeSedesPorVencer(sedes, contratos, HOY);

        assertEquals(3, avisos.size());
        assertEquals("Gamma", avisos.get(0).getNombre());
        assertTrue(avisos.get(0).isVencido());
        assertEquals("venció hace 8 d", avisos.get(0).getPlazo());
        assertEquals("Delta", avisos.get(1).getNombre());
        assertEquals("vence en 3 d", avisos.get(1).getPlazo());
        assertEquals("Alfa", avisos.get(2).getNombre());
        assertEquals(15, avisos.get(2).getDias());
    }

    @Test
    public void unContratoRenovadoORescindidoNoGeneraAviso() {
        List<Sede> sedes = Arrays.asList(sede("A", "Alfa", true), sede("B", "Beta", true),
                sede("C", "Gamma", false));
        List<ContratoAlquiler> contratos = Arrays.asList(
                contrato("A", "01/12/2026", false),  // vencido, pero hay uno posterior
                contrato("A", "31/12/2027", false),
                contrato("B", "12/12/2026", true),   // rescindido: no cuenta
                contrato("C", "12/12/2026", false)); // sede inactiva

        assertTrue(AutomatizacionService.contratosDeSedesPorVencer(sedes, contratos, HOY).isEmpty());
    }

    @Test
    public void avisaContratosDelPersonalActivoConFechaDeFin() {
        Personal vence = personal("PER-1", "Profe Carlos", true, LocalDate.of(2026, 12, 20));
        Personal vencido = personal("PER-2", "Ana Soto", true, LocalDate.of(2026, 11, 30));
        Personal lejano = personal("PER-3", "Luis Paz", true, LocalDate.of(2027, 6, 30));
        Personal sinFin = personal("PER-4", "Rosa Gil", true, null);
        Personal inactivo = personal("PER-5", "Eva Ríos", false, LocalDate.of(2026, 12, 15));

        List<AvisoContrato> avisos = AutomatizacionService.contratosDePersonalPorVencer(
                Arrays.asList(vence, vencido, lejano, sinFin, inactivo), HOY);

        assertEquals(2, avisos.size());
        assertEquals("Ana Soto", avisos.get(0).getNombre());
        assertTrue(avisos.get(0).isVencido());
        assertEquals("Profe Carlos · vence en 11 d", avisos.get(1).getEtiqueta());
        assertTrue(AutomatizacionService.contratosDePersonalPorVencer(Collections.<Personal>emptyList(), HOY)
                .isEmpty());
        assertEquals(new ArrayList<AvisoContrato>(), AutomatizacionService.contratosDeSedesPorVencer(
                Collections.<Sede>emptyList(), Collections.<ContratoAlquiler>emptyList(), HOY));
    }

    @Test
    public void describeElPlazoEnLenguajeNatural() {
        assertEquals("vence hoy", new AvisoContrato("X", HOY, HOY).getPlazo());
        assertEquals("vence mañana", new AvisoContrato("X", HOY.plusDays(1), HOY).getPlazo());
        assertEquals("venció hace 1 d", new AvisoContrato("X", HOY.minusDays(1), HOY).getPlazo());
    }

    private static Personal personal(String id, String nombre, boolean activo, LocalDate fin) {
        Personal p = new Personal(id, nombre, "", "", "", Personal.ROL_ENT, 0, activo, "", "");
        p.setFechaFin(fin);
        return p;
    }
}
