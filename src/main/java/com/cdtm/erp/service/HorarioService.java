package com.cdtm.erp.service;

import com.cdtm.erp.config.ConexionDB;
import com.cdtm.erp.model.CertificacionPersonal;
import com.cdtm.erp.model.Horario;
import com.cdtm.erp.model.Personal;
import java.sql.SQLException;
import java.text.Normalizer;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;

/**
 * Reglas al asignar un entrenador a un horario: no dictar en dos sedes distintas el mismo dia y
 * rango horario, y no dictar un deporte ajeno a su especialidad sin certificacion vigente en el.
 * Dos grupos a la misma hora en la MISMA sede se permiten (rotacion de grupos).
 */
public final class HorarioService {

    /** Minutos antes del inicio y despues del fin en que se puede marcar asistencia. */
    public static final int MARGEN_VENTANA_MIN = 15;

    private HorarioService() {
    }

    /**
     * Asistencia solo el dia del turno y dentro de [inicio - 15 min, fin + 15 min]. Se desactiva con
     * {@code asistencia.validar.horario.estricto=false}. La RPC del escaner aplica la misma regla.
     *
     * @return mensaje del bloqueo, o {@code null} si se puede marcar
     */
    public static String validarVentanaAsistencia(Horario horario, LocalDateTime ahora) {
        if (!horarioEstricto() || enVentana(horario, ahora)) {
            return null;
        }
        return "Turno no habilitado a esta hora. Su horario es " + horario.getDiasSemana() + " de "
                + horario.getHoraInicio() + " a " + horario.getHoraFin();
    }

    private static boolean enVentana(Horario h, LocalDateTime ahora) {
        try {
            int min = ahora.getHour() * 60 + ahora.getMinute();
            return h.ocurreEn(ahora.getDayOfWeek())
                    && min >= LocalTime.parse(h.getHoraInicio()).toSecondOfDay() / 60 - MARGEN_VENTANA_MIN
                    && min <= LocalTime.parse(h.getHoraFin()).toSecondOfDay() / 60 + MARGEN_VENTANA_MIN;
        } catch (RuntimeException ex) {
            return false; // horario sin horas validas
        }
    }

    public static boolean horarioEstricto() {
        try {
            return !"false".equalsIgnoreCase(ConexionDB.propiedad("asistencia.validar.horario.estricto"));
        } catch (SQLException ex) {
            return true;
        }
    }

    /**
     * @param horario      horario que se guarda (con su id si ya existe)
     * @param deporte      nombre del deporte del horario (Futbol / Voley)
     * @param todos        horarios registrados
     * @param certs        certificaciones registradas
     * @return mensaje del bloqueo, o {@code null} si la asignacion es valida
     */
    public static String validarAsignacion(Horario horario, String deporte, Personal p,
            List<Horario> todos, List<CertificacionPersonal> certs) {
        String cruce = cruceDeSede(horario, p.getId(), todos);
        if (cruce != null) {
            return p.getNombre() + " ya dicta en otra sede el mismo dia y rango horario (" + cruce
                    + "). Asigne un turno distinto (manana / tarde / noche).";
        }
        if (Personal.ROL_ENT.equals(p.getRol()) && !habilitadoEn(p, deporte, certs)) {
            return p.getNombre() + " tiene especialidad " + p.getEspecialidad() + " y no cuenta con una certificacion "
                    + "vigente de " + deporte + ". Registre la certificacion antes de asignarle este horario.";
        }
        return null;
    }

    /** Descripcion del horario de OTRA sede que se cruza con el dado para ese entrenador, o null. */
    public static String cruceDeSede(Horario horario, String personalId, List<Horario> todos) {
        for (Horario o : todos) {
            if (o.getId() != null && o.getId().equals(horario.getId())
                    || o.getProfesores() == null || !o.getProfesores().contains(personalId)
                    || o.getSedeId().equals(horario.getSedeId())) {
                continue;
            }
            if (compartenDia(horario, o) && seCruzan(horario.getHoraInicio(), horario.getHoraFin(),
                    o.getHoraInicio(), o.getHoraFin())) {
                return DatosCompartidos.nombreSede(o.getSedeId()) + " " + o.getDiasSemana() + " " + o.getRango();
            }
        }
        return null;
    }

    static boolean compartenDia(Horario a, Horario b) {
        for (DayOfWeek d : DayOfWeek.values()) {
            if (a.ocurreEn(d) && b.ocurreEn(d)) {
                return true;
            }
        }
        return false;
    }

    /** Rangos HH:mm que se superponen (tocarse en el borde, 18:00-18:00, no es cruce). */
    static boolean seCruzan(String ini1, String fin1, String ini2, String fin2) {
        return ini1.compareTo(fin2) < 0 && ini2.compareTo(fin1) < 0;
    }

    /** Su especialidad coincide con el deporte, o tiene una certificacion vigente de ese deporte. */
    public static boolean habilitadoEn(Personal p, String deporte, List<CertificacionPersonal> certs) {
        String dep = normal(deporte);
        String esp = normal(p.getEspecialidad());
        if (dep.isEmpty() || esp.contains(dep) || (esp.contains("arquer") && dep.contains("futbol"))) {
            return true;
        }
        String federacion = dep.contains("futbol") ? "fpf" : dep.contains("voley") ? "fpv" : dep;
        for (CertificacionPersonal c : certs) {
            if (!p.getId().equals(c.getPersonalId()) || CertificacionPersonal.ESTADO_VENCIDA.equals(c.getEstado())) {
                continue;
            }
            String t = normal(c.getNombre() + " " + c.getEntidad());
            if (t.contains(dep) || t.contains(federacion)) {
                return true;
            }
        }
        return false;
    }

    private static String normal(String s) {
        return Normalizer.normalize(s == null ? "" : s, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).trim();
    }
}
