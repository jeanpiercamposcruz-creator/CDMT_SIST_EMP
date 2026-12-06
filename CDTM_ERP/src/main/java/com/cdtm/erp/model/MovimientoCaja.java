package com.cdtm.erp.model;

import java.time.LocalDate;

/** Movimiento de caja chica (ingreso o egreso) asociado a una sede y medio de pago. */
public class MovimientoCaja {

    public static final String INGRESO = "I";
    public static final String EGRESO = "E";

    private LocalDate fecha;
    private String sedeId;
    private String tipo;
    private String concepto;
    private String detalle;
    private double monto;
    private String origen;
    private String medioPago = "Efectivo";

    public MovimientoCaja() {
    }

    public MovimientoCaja(LocalDate fecha, String sedeId, String tipo, String concepto,
            String detalle, double monto, String origen) {
        this(fecha, sedeId, tipo, concepto, detalle, monto, origen, "Efectivo");
    }

    public MovimientoCaja(LocalDate fecha, String sedeId, String tipo, String concepto,
            String detalle, double monto, String origen, String medioPago) {
        this.fecha = fecha;
        this.sedeId = sedeId;
        this.tipo = tipo;
        this.concepto = concepto;
        this.detalle = detalle;
        this.monto = monto;
        this.origen = origen;
        this.medioPago = medioPago == null || medioPago.isEmpty() ? "Efectivo" : medioPago;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public void setFecha(LocalDate fecha) {
        this.fecha = fecha;
    }

    public String getSedeId() {
        return sedeId;
    }

    public void setSedeId(String sedeId) {
        this.sedeId = sedeId;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getConcepto() {
        return concepto;
    }

    public void setConcepto(String concepto) {
        this.concepto = concepto;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        this.monto = monto;
    }

    public String getOrigen() {
        return origen;
    }

    public void setOrigen(String origen) {
        this.origen = origen;
    }

    public String getMedioPago() {
        return medioPago == null || medioPago.isEmpty() ? "Efectivo" : medioPago;
    }

    public void setMedioPago(String medioPago) {
        this.medioPago = medioPago == null || medioPago.isEmpty() ? "Efectivo" : medioPago;
    }

    public boolean isIngreso() {
        return INGRESO.equals(tipo);
    }
}