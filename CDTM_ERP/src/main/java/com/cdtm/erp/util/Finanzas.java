package com.cdtm.erp.util;

import com.cdtm.erp.model.Asistencia;
import com.cdtm.erp.model.Horario;
import com.cdtm.erp.model.KitVenta;
import com.cdtm.erp.model.MovimientoCaja;
import com.cdtm.erp.model.Personal;
import com.cdtm.erp.model.Sede;
import com.cdtm.erp.model.Venta;
import com.cdtm.erp.service.DatosCompartidos;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** Cálculos de planilla (horas reales), caja, ventas POS y utilidad neta usados por el ERP. */
public final class Finanzas {

    public static final String CONCEPTO_ALQUILER = "Pago de alquiler";
    public static final String CONCEPTO_PLANILLA = "Planilla de entrenadores";

    private Finanzas() {
    }

    /** Resultado mensual de una sede. */
    public static class ResumenSede {
        public Sede sede;
        public double ingresos;
        public double alquiler;
        public double planilla;
        public double costoKits;
        public double otrosEgresos;
        public double utilidad;
    }

    public static boolean enMes(LocalDate f, YearMonth m) {
        return f != null && YearMonth.from(f).equals(m);
    }

    private static double horasDeAsistencia(Asistencia a) {
        if (a.getMinutosTrabajados() > 0) {
            return a.getHorasReales();
        }
        Horario ho = DatosCompartidos.buscarHorario(a.getHorarioId());
        return ho == null ? 0.0 : ho.getHoras();
    }

    /** Horas asistidas por un profesor desde el lunes de la semana actual (usa horas reales si existen). */
    public static double horasSemana(Personal p) {
        LocalDate lunes = LocalDate.now().with(DayOfWeek.MONDAY);
        double h = 0;
        for (Asistencia a : DatosCompartidos.ASISTENCIAS) {
            if (Asistencia.TIPO_PERSONAL.equals(a.getTipo()) && a.getRef().equals(p.getId())
                    && Boolean.TRUE.equals(a.getAsistio()) && !a.getFecha().isBefore(lunes)) {
                h += horasDeAsistencia(a);
            }
        }
        return h;
    }

    public static double pagoSemana(Personal p) {
        return horasSemana(p) * p.getPrecioHora();
    }

    public static double saldoSede(String sedeId) {
        double s = 0;
        for (MovimientoCaja m : DatosCompartidos.CAJA) {
            if (m.getSedeId().equals(sedeId)) {
                s += m.isIngreso() ? m.getMonto() : -m.getMonto();
            }
        }
        return s;
    }

    /**
     * Utilidad neta del mes por sede = ingresos (incluye POS) - alquiler - planilla (horas reales x tarifa)
     * - costo de kits y productos POS vendidos - otros egresos manuales.
     */
    public static List<ResumenSede> resumenMes(YearMonth mes) {
        List<ResumenSede> lista = new ArrayList<>();
        for (Sede s : DatosCompartidos.SEDES) {
            ResumenSede r = new ResumenSede();
            r.sede = s;
            r.alquiler = alquilerDe(s, mes);
            for (MovimientoCaja m : DatosCompartidos.CAJA) {
                if (!m.getSedeId().equals(s.getId()) || !enMes(m.getFecha(), mes)) {
                    continue;
                }
                if (m.isIngreso()) {
                    r.ingresos += m.getMonto();
                } else if (!CONCEPTO_ALQUILER.equals(m.getConcepto()) && !CONCEPTO_PLANILLA.equals(m.getConcepto())) {
                    r.otrosEgresos += m.getMonto();
                }
            }
            for (KitVenta k : DatosCompartidos.KITS) {
                if (k.getSedeId().equals(s.getId()) && enMes(k.getFechaPedido(), mes)) {
                    r.costoKits += k.getCostoConfeccion();
                }
            }
            for (Venta v : DatosCompartidos.VENTAS) {
                if (!v.isAnulada() && s.getId().equals(v.getSedeId())
                        && v.getFechaHora() != null && enMes(v.getFechaHora().toLocalDate(), mes)) {
                    r.costoKits += v.getCostoTotal();
                }
            }
            for (Asistencia a : DatosCompartidos.ASISTENCIAS) {
                if (Asistencia.TIPO_PERSONAL.equals(a.getTipo()) && Boolean.TRUE.equals(a.getAsistio())
                        && enMes(a.getFecha(), mes)) {
                    Horario h = DatosCompartidos.buscarHorario(a.getHorarioId());
                    Personal p = DatosCompartidos.buscarPersonal(a.getRef());
                    if (h != null && p != null && h.getSedeId().equals(s.getId())) {
                        r.planilla += horasDeAsistencia(a) * p.getPrecioHora();
                    }
                }
            }
            r.utilidad = r.ingresos - r.alquiler - r.planilla - r.costoKits - r.otrosEgresos;
            lista.add(r);
        }
        return lista;
    }

    public static double utilidadMes(YearMonth mes) {
        double t = 0;
        for (ResumenSede r : resumenMes(mes)) {
            t += r.utilidad;
        }
        return t;
    }

    public static double ingresosMes(YearMonth mes) {
        double t = 0;
        for (ResumenSede r : resumenMes(mes)) {
            t += r.ingresos;
        }
        return t;
    }

    /**
     * Alquiler del mes para una sede: suma de contratos no rescindidos que cubren ese mes;
     * una sede inactiva deja de generar alquiler desde el mes actual en adelante.
     */
    static double alquilerDe(Sede s, YearMonth mes) {
        if (!s.isActiva() && !mes.isBefore(YearMonth.now())) {
            return 0;
        }
        LocalDate ini = mes.atDay(1);
        LocalDate fin = mes.atEndOfMonth();
        boolean hay = false;
        double total = 0;
        for (com.cdtm.erp.model.ContratoAlquiler c : DatosCompartidos.CONTRATOS) {
            if (c.getSedeId().equals(s.getId())) {
                hay = true;
                if (!c.isRescindido() && c.seCruzaCon(ini, fin)) {
                    total += c.getMontoMensual();
                }
            }
        }
        return hay ? total : s.getCostoMensual();
    }
}