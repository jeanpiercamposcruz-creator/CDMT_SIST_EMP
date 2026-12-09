package com.cdtm.erp.service;

import com.cdtm.erp.config.ConexionDB;
import com.cdtm.erp.config.TransaccionBD;
import com.cdtm.erp.model.ContratoAlquiler;
import com.cdtm.erp.model.CuotaPension;
import com.cdtm.erp.model.Personal;
import com.cdtm.erp.model.Sede;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.SwingWorker;

/**
 * Automatización diaria que corre en silencio al iniciar sesión, sin diálogos ni cambios en la interfaz.
 *
 * <ol>
 *   <li><b>Mensualidades:</b> a cada alumno {@code Activo} sin cuota con vencimiento en el mes actual se le
 *       inserta la cuota con el monto de su mensualidad (ya refleja categoría y beca) y la fecha límite
 *       configurada (día 10 por defecto, clave {@code dia_vencimiento_cuota} de la tabla {@code configuracion}).
 *       La verificación y el alta ocurren en la misma transacción, así que abrir la sesión varias veces el
 *       mismo día, o desde dos equipos, no duplica cuotas. Como el saldo de un alumno es
 *       {@code matrícula + mensualidad × meses − pagado}, cada cuota nueva suma un mes al contrato
 *       ({@code alumno.meses}): así el KPI "Morosos" y el filtro "Deuda" de la mensajería ven la deuda nueva.</li>
 *   <li><b>Vencidas:</b> toda cuota {@code Pendiente} con vencimiento anterior a hoy pasa a {@code Vencida}
 *       en la base, no solo en pantalla.</li>
 *   <li><b>Contratos:</b> {@link #contratosDeSedesPorVencer} y {@link #contratosDePersonalPorVencer} detectan los
 *       contratos que vencen dentro de {@value #DIAS_AVISO_CONTRATO} días o ya vencieron; los muestra la tarjeta
 *       "Requiere atención" del menú.</li>
 * </ol>
 *
 * Un fallo de la base solo se escribe en la consola: nunca interrumpe el inicio de sesión.
 */
public final class AutomatizacionService {

    /** Anticipación del aviso de contratos por vencer. */
    public static final int DIAS_AVISO_CONTRATO = 15;
    /** Clave de {@code configuracion} con el día del mes en que vence cada mensualidad. */
    public static final String CLAVE_DIA_VENCIMIENTO = "dia_vencimiento_cuota";
    public static final int DIA_VENCIMIENTO_POR_DEFECTO = 10;
    static final String MEDIO_BECA = "Beca";
    static final String MEDIO_SALDO_A_FAVOR = "Saldo a favor";

    /** Candado de PostgreSQL para que dos equipos no generen las mismas cuotas a la vez. */
    private static final long CANDADO_POSTGRES = 4_991_001L;

    private static boolean enCurso;

    private AutomatizacionService() {
    }

    /** Qué hizo una ejecución. */
    public static final class Resultado {
        private final int cuotasGeneradas;
        private final int cuotasVencidas;

        Resultado(int cuotasGeneradas, int cuotasVencidas) {
            this.cuotasGeneradas = cuotasGeneradas;
            this.cuotasVencidas = cuotasVencidas;
        }

        public int getCuotasGeneradas() {
            return cuotasGeneradas;
        }

        public int getCuotasVencidas() {
            return cuotasVencidas;
        }

        public boolean huboCambios() {
            return cuotasGeneradas > 0 || cuotasVencidas > 0;
        }
    }

    // ------------------------------------------------------------------ ejecución al iniciar sesión

    /**
     * Lanza la automatización en un {@link SwingWorker}. Llamar desde el hilo de Swing justo después de iniciar
     * sesión. Si cambió algo, pide una sincronización silenciosa para que el menú vea los datos nuevos.
     */
    public static void ejecutarEnSegundoPlano() {
        if (enCurso) {
            return;
        }
        enCurso = true;
        new SwingWorker<Resultado, Void>() {
            @Override
            protected Resultado doInBackground() throws SQLException {
                int dia = normalizarDia(ConexionDB.leerConfiguracion(CLAVE_DIA_VENCIMIENTO,
                        String.valueOf(DIA_VENCIMIENTO_POR_DEFECTO)));
                LocalDate hoy = LocalDate.now();
                boolean postgres = ConexionDB.esPostgres();
                return TransaccionBD.ejecutar(conn -> ejecutarDiaria(conn, hoy, dia, postgres));
            }

            @Override
            protected void done() {
                enCurso = false;
                try {
                    if (get().huboCambios()) {
                        Sincronizador.sincronizarEnSilencio();
                    }
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    ex.getCause().printStackTrace(); // Silenciosa: el usuario no ve ningún diálogo.
                }
            }
        }.execute();
    }

    /**
     * Cuotas del mes y cuotas vencidas, dentro de la transacción de {@code conn} (el llamador confirma o
     * revierte). Separada del {@code SwingWorker} para poder probarla con una base en memoria.
     */
    static Resultado ejecutarDiaria(Connection conn, LocalDate hoy, int diaVencimiento, boolean postgres)
            throws SQLException {
        if (postgres) {
            try (PreparedStatement ps = conn.prepareStatement("SELECT pg_advisory_xact_lock(?)")) {
                ps.setLong(1, CANDADO_POSTGRES);
                ps.execute();
            }
        }
        int generadas = generarMensualidades(conn, hoy, diaVencimiento);
        int vencidas = marcarVencidas(conn, hoy);
        return new Resultado(generadas, vencidas);
    }

    // ------------------------------------------------------------------ mensualidades

    /** Alumno activo al que le falta la cuota del mes, con lo necesario para valorarla. */
    private static final class Pendiente {
        String alumnoId;
        double mensualidad;
        double credito; // pagado - total contratado: saldo a favor que ya cubre cuotas nuevas
    }

    private static int generarMensualidades(Connection conn, LocalDate hoy, int diaVencimiento)
            throws SQLException {
        YearMonth mes = YearMonth.from(hoy);
        LocalDate inicio = mes.atDay(1);
        LocalDate fin = mes.atEndOfMonth();
        LocalDate limite = fechaLimite(mes, diaVencimiento);

        List<Pendiente> faltan = new ArrayList<>();
        String sql = "SELECT a.id, a.costo_mensualidad, "
                + "a.monto_pagado - (a.costo_matricula + a.costo_mensualidad * a.meses) AS credito "
                + "FROM alumno a WHERE a.estado = 'Activo' AND " + ConexionDB.fechaOrden(conn, "a.fecha_registro") + " <= ? AND NOT EXISTS ("
                + "SELECT 1 FROM cuota_pension c WHERE c.alumno_id = a.id "
                + "AND " + ConexionDB.fechaOrden(conn, "c.fecha_vencimiento") + " >= ? AND " + ConexionDB.fechaOrden(conn, "c.fecha_vencimiento") + " <= ?) ORDER BY a.id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fin.toString());
            ps.setString(2, inicio.toString());
            ps.setString(3, fin.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Pendiente p = new Pendiente();
                    p.alumnoId = rs.getString(1);
                    p.mensualidad = rs.getDouble(2);
                    p.credito = rs.getDouble(3);
                    faltan.add(p);
                }
            }
        }

        String maximo = "SELECT COALESCE(MAX(numero_cuota), 0) FROM cuota_pension WHERE alumno_id = ?";
        String insertar = "INSERT INTO cuota_pension (alumno_id, numero_cuota, fecha_vencimiento, monto, "
                + "estado, fecha_pago, medio_pago) VALUES (?, ?, ?, ?, ?, ?, ?)";
        String sumarMes = "UPDATE alumno SET meses = meses + 1 WHERE id = ?";
        try (PreparedStatement psMax = conn.prepareStatement(maximo);
             PreparedStatement psIns = conn.prepareStatement(insertar);
             PreparedStatement psMes = conn.prepareStatement(sumarMes)) {
            for (Pendiente p : faltan) {
                psMax.setString(1, p.alumnoId);
                int numero;
                try (ResultSet rs = psMax.executeQuery()) {
                    numero = (rs.next() ? rs.getInt(1) : 0) + 1;
                }
                boolean sinCobro = p.mensualidad <= 0.005;
                boolean cubierta = !sinCobro && p.credito + 0.005 >= p.mensualidad;
                boolean pagada = sinCobro || cubierta;

                psIns.setString(1, p.alumnoId);
                psIns.setInt(2, numero);
                psIns.setString(3, com.cdtm.erp.util.Formato.fecha(limite));
                psIns.setDouble(4, Math.max(0.0, p.mensualidad));
                psIns.setString(5, pagada ? CuotaPension.ESTADO_PAGADA : CuotaPension.ESTADO_PENDIENTE);
                psIns.setString(6, pagada ? com.cdtm.erp.util.Formato.fecha(hoy) : null);
                psIns.setString(7, !pagada ? "" : sinCobro ? MEDIO_BECA : MEDIO_SALDO_A_FAVOR);
                psIns.executeUpdate();

                psMes.setString(1, p.alumnoId);
                psMes.executeUpdate();
            }
        }
        return faltan.size();
    }

    /** Fecha límite de la mensualidad: el día configurado, o el último día si el mes es más corto. */
    static LocalDate fechaLimite(YearMonth mes, int dia) {
        return mes.atDay(Math.min(Math.max(1, dia), mes.lengthOfMonth()));
    }

    /** Día configurado entre 1 y 31; un valor vacío o ilegible vuelve al predeterminado. */
    static int normalizarDia(String valor) {
        try {
            int dia = Integer.parseInt(valor == null ? "" : valor.trim());
            return dia >= 1 && dia <= 31 ? dia : DIA_VENCIMIENTO_POR_DEFECTO;
        } catch (NumberFormatException ex) {
            return DIA_VENCIMIENTO_POR_DEFECTO;
        }
    }

    // ------------------------------------------------------------------ cuotas vencidas

    private static int marcarVencidas(Connection conn, LocalDate hoy) throws SQLException {
        String sql = "UPDATE cuota_pension SET estado = ? WHERE estado = ? AND " + ConexionDB.fechaOrden(conn, "fecha_vencimiento") + " < ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, CuotaPension.ESTADO_VENCIDA);
            ps.setString(2, CuotaPension.ESTADO_PENDIENTE);
            ps.setString(3, hoy.toString());
            return ps.executeUpdate();
        }
    }

    // ------------------------------------------------------------------ contratos por vencer

    /** Contrato (de una sede o de una persona) que vence pronto o ya venció. */
    public static final class AvisoContrato {
        private final String nombre;
        private final LocalDate fin;
        private final long dias;

        AvisoContrato(String nombre, LocalDate fin, LocalDate hoy) {
            this.nombre = nombre;
            this.fin = fin;
            this.dias = ChronoUnit.DAYS.between(hoy, fin);
        }

        public String getNombre() {
            return nombre;
        }

        public LocalDate getFin() {
            return fin;
        }

        /** Días que faltan para el fin del contrato; negativo si ya venció. */
        public long getDias() {
            return dias;
        }

        public boolean isVencido() {
            return dias < 0;
        }

        /** "vence hoy", "vence en 12 d" o "venció hace 3 d". */
        public String getPlazo() {
            if (dias < 0) {
                return "venció hace " + (-dias) + " d";
            }
            if (dias == 0) {
                return "vence hoy";
            }
            return dias == 1 ? "vence mañana" : "vence en " + dias + " d";
        }

        /** "Estete · vence en 3 d". */
        public String getEtiqueta() {
            return nombre + " · " + getPlazo();
        }
    }

    /** Contratos de las sedes cargadas en memoria; ver {@link #contratosDeSedesPorVencer(List, List, LocalDate)}. */
    public static List<AvisoContrato> contratosDeSedesPorVencer(LocalDate hoy) {
        return contratosDeSedesPorVencer(DatosCompartidos.SEDES, DatosCompartidos.CONTRATOS, hoy);
    }

    /** Contratos del personal cargado en memoria; ver {@link #contratosDePersonalPorVencer(List, LocalDate)}. */
    public static List<AvisoContrato> contratosDePersonalPorVencer(LocalDate hoy) {
        return contratosDePersonalPorVencer(DatosCompartidos.PERSONAL, hoy);
    }

    /**
     * Por cada sede activa se mira su contrato no rescindido de fecha de fin más lejana: si ese ya vence en
     * {@value #DIAS_AVISO_CONTRATO} días o menos (o venció) hay aviso. Así un contrato viejo ya renovado no
     * genera alertas. Ordenados del más urgente al menos urgente.
     */
    public static List<AvisoContrato> contratosDeSedesPorVencer(List<Sede> sedes, List<ContratoAlquiler> contratos,
            LocalDate hoy) {
        List<AvisoContrato> avisos = new ArrayList<>();
        for (Sede s : sedes) {
            if (!s.isActiva()) {
                continue;
            }
            LocalDate ultimo = null;
            for (ContratoAlquiler c : contratos) {
                if (s.getId().equals(c.getSedeId()) && !c.isRescindido() && c.getFechaFin() != null
                        && (ultimo == null || c.getFechaFin().isAfter(ultimo))) {
                    ultimo = c.getFechaFin();
                }
            }
            if (ultimo != null) {
                agregarSiVence(avisos, s.getNombre(), ultimo, hoy);
            }
        }
        return ordenar(avisos);
    }

    /** Personal activo con fecha de fin de contrato dentro del plazo de aviso (o ya vencida). */
    public static List<AvisoContrato> contratosDePersonalPorVencer(List<Personal> personal, LocalDate hoy) {
        List<AvisoContrato> avisos = new ArrayList<>();
        for (Personal p : personal) {
            if (p.isActivo() && p.getFechaFin() != null) {
                agregarSiVence(avisos, p.getNombre(), p.getFechaFin(), hoy);
            }
        }
        return ordenar(avisos);
    }

    private static void agregarSiVence(List<AvisoContrato> avisos, String nombre, LocalDate fin, LocalDate hoy) {
        AvisoContrato a = new AvisoContrato(nombre, fin, hoy);
        if (a.getDias() <= DIAS_AVISO_CONTRATO) {
            avisos.add(a);
        }
    }

    private static List<AvisoContrato> ordenar(List<AvisoContrato> avisos) {
        avisos.sort(Comparator.comparingLong(AvisoContrato::getDias).thenComparing(AvisoContrato::getNombre));
        return avisos;
    }
}
