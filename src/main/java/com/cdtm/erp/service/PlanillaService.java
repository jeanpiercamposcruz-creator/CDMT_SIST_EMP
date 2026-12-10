package com.cdtm.erp.service;

import com.cdtm.erp.model.Asistencia;
import com.cdtm.erp.model.Horario;
import com.cdtm.erp.model.Personal;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/**
 * Reglas de planilla: jornada (sueldo fijo o tarifa por hora), valor hora de referencia y
 * liquidacion mensual con horas extras aprobadas, tardanzas e inasistencias injustificadas.
 */
public final class PlanillaService {

    public static final String JORNADA_COMPLETA = "Tiempo completo";
    public static final String JORNADA_PARCIAL = "Tiempo parcial";
    public static final String JORNADA_POR_HORAS = "Por horas";
    /** Minutos de tolerancia: la tardanza se descuenta desde el minuto 11. */
    public static final int TOLERANCIA_MIN = 10;
    /** Recargo sobre el valor hora para las horas extras del personal fijo. */
    public static final double RECARGO_EXTRA = 0.25;
    /** Semanas promedio por mes (52 / 12). */
    private static final double SEMANAS_MES = 52.0 / 12.0;

    private PlanillaService() {
    }

    public static boolean esPorHoras(String jornada) {
        return JORNADA_POR_HORAS.equalsIgnoreCase(jornada == null ? "" : jornada.trim());
    }

    /** Sueldo y tarifa validos para la jornada: la que no aplica queda en 0.00. Devuelve {sueldo, tarifa}. */
    public static double[] normalizar(String jornada, double sueldoFijo, double tarifaHora) {
        return esPorHoras(jornada)
                ? new double[]{0.0, Math.max(0.0, tarifaHora)}
                : new double[]{Math.max(0.0, sueldoFijo), 0.0};
    }

    /** Horas semanales pactadas por defecto cuando el trabajador no tiene horarios asignados. */
    public static double horasSemanaPorDefecto(String jornada) {
        return JORNADA_PARCIAL.equalsIgnoreCase(jornada) ? 24.0 : 48.0;
    }

    /** Valor hora de referencia del personal fijo: sueldo / horas del mes (horas semanales x 52/12). */
    public static double valorHora(double sueldoFijo, double horasSemana) {
        return horasSemana <= 0 ? 0.0 : sueldoFijo / (horasSemana * SEMANAS_MES);
    }

    /** Minutos de retraso de la hora de entrada respecto de la hora programada (0 si llego a tiempo). */
    public static int minutosTardanza(String horaProgramada, String horaEntrada) {
        Integer prog = aMinutos(horaProgramada);
        Integer ent = aMinutos(horaEntrada);
        return prog == null || ent == null ? 0 : Math.max(0, ent - prog);
    }

    /** Descuento por tardanza: proporcional al valor hora, solo por los minutos que exceden la tolerancia. */
    public static double descuentoTardanza(int minutosTarde, double valorHora) {
        return Math.max(0, minutosTarde - TOLERANCIA_MIN) * valorHora / 60.0;
    }

    /** Pago de horas extras del personal fijo: valor hora + 25 %. */
    public static double pagoHorasExtras(int minutosExtra, double valorHora) {
        return Math.max(0, minutosExtra) / 60.0 * valorHora * (1 + RECARGO_EXTRA);
    }

    /** Las horas extras solo se pagan si la observacion de la asistencia indica que fueron aprobadas. */
    public static boolean extraAprobada(Asistencia a) {
        String t = Normalizer.normalize(a.getObservaciones(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
        return t.contains("extra") && t.contains("aprobad");
    }

    /** Resultado de la liquidacion mensual de un trabajador. */
    public static final class Liquidacion {
        public double horas;
        public double valorHora;
        public double base;
        public double extras;
        public double descuentos;

        public double getNeto() {
            return Math.max(0.0, base + extras - descuentos);
        }
    }

    /**
     * Liquida el mes de un trabajador.
     *
     * @param asistenciasMes asistencias del personal en el mes (tipo P)
     * @param horarios       busca el horario de cada asistencia
     * @param horasSemana    horas semanales de sus horarios asignados (0 = segun jornada)
     */
    public static Liquidacion liquidar(Personal p, List<Asistencia> asistenciasMes,
            Function<String, Horario> horarios, double horasSemana) {
        Liquidacion l = new Liquidacion();
        boolean porHoras = esPorHoras(p.getJornada());
        double hs = horasSemana > 0 ? horasSemana : horasSemanaPorDefecto(p.getJornada());
        l.valorHora = porHoras ? p.getPrecioHora() : valorHora(p.getSueldoFijo(), hs);
        for (Asistencia a : asistenciasMes) {
            Horario h = horarios.apply(a.getHorarioId());
            int programados = h == null ? 0 : (int) Math.round(h.getHoras() * 60);
            if (Boolean.TRUE.equals(a.getAsistio())) {
                int trabajados = a.getMinutosTrabajados() > 0 ? a.getMinutosTrabajados() : programados;
                l.horas += trabajados / 60.0;
                if (!porHoras && h != null) {
                    l.descuentos += descuentoTardanza(minutosTardanza(h.getHoraInicio(), a.getHoraEntrada()), l.valorHora);
                    if (extraAprobada(a)) {
                        l.extras += pagoHorasExtras(trabajados - programados, l.valorHora);
                    }
                }
            } else if (!porHoras && Asistencia.ESTADO_FALTA.equals(a.getEstado())) {
                l.descuentos += programados / 60.0 * l.valorHora; // falta injustificada; Permiso no descuenta
            }
        }
        l.base = porHoras ? l.horas * p.getPrecioHora() : (p.isActivo() ? p.getSueldoFijo() : 0.0);
        l.extras = redondear(l.extras);
        l.descuentos = redondear(Math.min(l.descuentos, l.base + l.extras));
        l.base = redondear(l.base);
        return l;
    }

    private static double redondear(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    private static Integer aMinutos(String hhmm) {
        if (hhmm == null || !hhmm.trim().matches("\\d{1,2}:\\d{2}")) {
            return null;
        }
        String[] p = hhmm.trim().split(":");
        return Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]);
    }
}
