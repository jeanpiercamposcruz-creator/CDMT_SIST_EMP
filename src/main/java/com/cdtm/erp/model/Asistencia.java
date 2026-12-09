package com.cdtm.erp.model;

import java.time.LocalDate;

/** Registro diario de asistencia de alumno (A) o personal (P) con estado, entrada/salida y observaciones. */
public class Asistencia {

    public static final String TIPO_ALUMNO = "A";
    public static final String TIPO_PERSONAL = "P";

    public static final String ESTADO_PRESENTE = "Presente";
    public static final String ESTADO_TARDANZA = "Tardanza";
    public static final String ESTADO_FALTA = "Falta";
    public static final String ESTADO_PERMISO = "Permiso";

    private LocalDate fecha;
    private String tipo;
    private String ref;
    private String horarioId;
    private Boolean asistio;
    private Boolean pagoCampo;

    // Campos V2
    private String estado = "";
    private String horaEntrada = "";
    private String horaSalida = "";
    private int minutosTrabajados;
    private String observaciones = "";

    public Asistencia() {
    }

    public Asistencia(LocalDate fecha, String tipo, String ref, String horarioId, Boolean asistio, Boolean pagoCampo) {
        this.fecha = fecha;
        this.tipo = tipo;
        this.ref = ref;
        this.horarioId = horarioId;
        this.asistio = asistio;
        this.pagoCampo = pagoCampo;
        if (Boolean.TRUE.equals(asistio)) {
            this.estado = ESTADO_PRESENTE;
        } else if (Boolean.FALSE.equals(asistio)) {
            this.estado = ESTADO_FALTA;
        }
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getRef() {
        return ref;
    }

    public void setRef(String ref) {
        this.ref = ref;
    }

    public String getHorarioId() {
        return horarioId;
    }

    public void setHorarioId(String horarioId) {
        this.horarioId = horarioId;
    }

    public Boolean getAsistio() {
        return asistio;
    }

    public void setAsistio(Boolean asistio) {
        this.asistio = asistio;
        if (Boolean.TRUE.equals(asistio) && (estado == null || estado.isEmpty() || ESTADO_FALTA.equals(estado))) {
            this.estado = ESTADO_PRESENTE;
        } else if (Boolean.FALSE.equals(asistio) && (estado == null || estado.isEmpty() || ESTADO_PRESENTE.equals(estado))) {
            this.estado = ESTADO_FALTA;
        }
    }

    public Boolean getPagoCampo() {
        return pagoCampo;
    }

    public void setPagoCampo(Boolean pagoCampo) {
        this.pagoCampo = pagoCampo;
    }

    public String getEstado() {
        if (estado != null && !estado.isEmpty()) {
            return estado;
        }
        if (Boolean.TRUE.equals(asistio)) {
            return ESTADO_PRESENTE;
        }
        if (Boolean.FALSE.equals(asistio)) {
            return ESTADO_FALTA;
        }
        return "";
    }

    public void setEstado(String estado) {
        this.estado = estado == null ? "" : estado;
        if (ESTADO_PRESENTE.equals(this.estado) || ESTADO_TARDANZA.equals(this.estado)) {
            this.asistio = Boolean.TRUE;
        } else if (ESTADO_FALTA.equals(this.estado) || ESTADO_PERMISO.equals(this.estado)) {
            this.asistio = Boolean.FALSE;
        }
    }

    public String getHoraEntrada() {
        return horaEntrada == null ? "" : horaEntrada;
    }

    public void setHoraEntrada(String horaEntrada) {
        this.horaEntrada = horaEntrada == null ? "" : horaEntrada;
        recalcularMinutos();
    }

    public String getHoraSalida() {
        return horaSalida == null ? "" : horaSalida;
    }

    public void setHoraSalida(String horaSalida) {
        this.horaSalida = horaSalida == null ? "" : horaSalida;
        recalcularMinutos();
    }

    public int getMinutosTrabajados() {
        return minutosTrabajados;
    }

    public void setMinutosTrabajados(int minutosTrabajados) {
        this.minutosTrabajados = Math.max(0, minutosTrabajados);
    }

    public double getHorasReales() {
        return minutosTrabajados / 60.0;
    }

    public String getObservaciones() {
        return observaciones == null ? "" : observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones == null ? "" : observaciones;
    }

    /** Recalcula los minutos trabajados a partir de horaEntrada y horaSalida (formato HH:mm). */
    public void recalcularMinutos() {
        if (horaEntrada == null || horaSalida == null
                || !horaEntrada.matches("\\d{2}:\\d{2}") || !horaSalida.matches("\\d{2}:\\d{2}")) {
            return;
        }
        int ini = aMinutos(horaEntrada);
        int fin = aMinutos(horaSalida);
        this.minutosTrabajados = Math.max(0, fin - ini);
    }

    private static int aMinutos(String hhmm) {
        String[] p = hhmm.split(":");
        return Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]);
    }

    /** Devuelve las horas trabajadas en formato legible (ej. "2h 15m" o "—"). */
    public String getHorasTrabajadasTexto() {
        if (minutosTrabajados <= 0) {
            return "\u2014";
        }
        int h = minutosTrabajados / 60;
        int m = minutosTrabajados % 60;
        return m == 0 ? (h + "h") : (h + "h " + m + "m");
    }
}