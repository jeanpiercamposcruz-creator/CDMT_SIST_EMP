package com.cdtm.erp.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Contrato de alquiler de una sede: vigencia y monto mensual. */
public class ContratoAlquiler {

    public static final String VIGENTE = "Vigente";
    public static final String POR_VENCER = "Por vencer";
    public static final String VENCIDO = "Vencido";
    public static final String POR_INICIAR = "Por iniciar";
    public static final String RESCINDIDO = "Rescindido";

    private String sedeId;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private double montoMensual;
    private String arrendador = "";
    private String observaciones = "";
    private boolean rescindido;

    public ContratoAlquiler() {
    }

    public ContratoAlquiler(String sedeId, LocalDate fechaInicio, LocalDate fechaFin, double montoMensual,
            String arrendador, String observaciones, boolean rescindido) {
        this.sedeId = sedeId;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.montoMensual = montoMensual;
        this.arrendador = arrendador == null ? "" : arrendador;
        this.observaciones = observaciones == null ? "" : observaciones;
        this.rescindido = rescindido;
    }

    public String getSedeId() {
        return sedeId;
    }

    public void setSedeId(String sedeId) {
        this.sedeId = sedeId;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(LocalDate fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public void setFechaFin(LocalDate fechaFin) {
        this.fechaFin = fechaFin;
    }

    public double getMontoMensual() {
        return montoMensual;
    }

    public void setMontoMensual(double montoMensual) {
        this.montoMensual = montoMensual;
    }

    public String getArrendador() {
        return arrendador;
    }

    public void setArrendador(String arrendador) {
        this.arrendador = arrendador == null ? "" : arrendador;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones == null ? "" : observaciones;
    }

    public boolean isRescindido() {
        return rescindido;
    }

    public void setRescindido(boolean rescindido) {
        this.rescindido = rescindido;
    }

    /** Estado calculado segun la fecha dada: Vigente, Por vencer (30 dias o menos), Vencido, Por iniciar o Rescindido. */
    public String estado(LocalDate hoy) {
        if (rescindido) {
            return RESCINDIDO;
        }
        if (hoy.isBefore(fechaInicio)) {
            return POR_INICIAR;
        }
        if (hoy.isAfter(fechaFin)) {
            return VENCIDO;
        }
        return ChronoUnit.DAYS.between(hoy, fechaFin) <= 30 ? POR_VENCER : VIGENTE;
    }

    /** Vigente o por vencer: el contrato esta corriendo hoy. */
    public boolean estaCorriendo(LocalDate hoy) {
        String e = estado(hoy);
        return VIGENTE.equals(e) || POR_VENCER.equals(e);
    }

    /** true si el periodo de este contrato se cruza con el rango dado (ambos extremos incluidos). */
    public boolean seCruzaCon(LocalDate desde, LocalDate hasta) {
        return !fechaInicio.isAfter(hasta) && !fechaFin.isBefore(desde);
    }
}
