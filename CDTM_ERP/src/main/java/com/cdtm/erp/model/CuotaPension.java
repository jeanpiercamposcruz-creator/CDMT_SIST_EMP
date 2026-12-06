package com.cdtm.erp.model;

import java.time.LocalDate;

/** Cuota del cronograma de pensiones generado al matricular a un alumno. */
public class CuotaPension {

    public static final String ESTADO_PENDIENTE = "Pendiente";
    public static final String ESTADO_PAGADA = "Pagada";
    public static final String ESTADO_VENCIDA = "Vencida";

    private int id;
    private String alumnoId;
    private int numeroCuota;
    private LocalDate fechaVencimiento;
    private double monto;
    private String estado = ESTADO_PENDIENTE;
    private LocalDate fechaPago;
    private String medioPago = "";

    public CuotaPension() {
    }

    public CuotaPension(int id, String alumnoId, int numeroCuota, LocalDate fechaVencimiento,
            double monto, String estado, LocalDate fechaPago, String medioPago) {
        this.id = id;
        this.alumnoId = alumnoId;
        this.numeroCuota = numeroCuota;
        this.fechaVencimiento = fechaVencimiento;
        this.monto = monto;
        this.estado = estado == null ? ESTADO_PENDIENTE : estado;
        this.fechaPago = fechaPago;
        this.medioPago = medioPago == null ? "" : medioPago;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getAlumnoId() {
        return alumnoId;
    }

    public void setAlumnoId(String alumnoId) {
        this.alumnoId = alumnoId;
    }

    public int getNumeroCuota() {
        return numeroCuota;
    }

    public void setNumeroCuota(int numeroCuota) {
        this.numeroCuota = numeroCuota;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        this.monto = monto;
    }

    public String getEstado() {
        if (ESTADO_PENDIENTE.equals(estado) && fechaVencimiento != null && fechaVencimiento.isBefore(LocalDate.now())) {
            return ESTADO_VENCIDA;
        }
        return estado == null || estado.isEmpty() ? ESTADO_PENDIENTE : estado;
    }

    public void setEstado(String estado) {
        this.estado = estado == null ? ESTADO_PENDIENTE : estado;
    }

    public LocalDate getFechaPago() {
        return fechaPago;
    }

    public void setFechaPago(LocalDate fechaPago) {
        this.fechaPago = fechaPago;
    }

    public String getMedioPago() {
        return medioPago;
    }

    public void setMedioPago(String medioPago) {
        this.medioPago = medioPago == null ? "" : medioPago;
    }
}