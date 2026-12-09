package com.cdtm.erp.model;

import java.time.LocalDate;

/**
 * Pedido de indumentaria (kit, polo, short o calcetines) de un alumno.
 */
public class KitVenta {

    private String codigo;
    private String alumnoId;
    private String alumnoNombre;
    private String sedeId;
    private String prenda;
    private String talla;
    private String nombreCamiseta;
    private String numero;
    private LocalDate fechaPedido;
    private LocalDate fechaEntrega;
    private double precioPublico;
    private double costoConfeccion;

    public KitVenta() {
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getAlumnoId() {
        return alumnoId;
    }

    public void setAlumnoId(String alumnoId) {
        this.alumnoId = alumnoId;
    }

    public String getAlumnoNombre() {
        return alumnoNombre;
    }

    public void setAlumnoNombre(String alumnoNombre) {
        this.alumnoNombre = alumnoNombre;
    }

    public String getSedeId() {
        return sedeId;
    }

    public void setSedeId(String sedeId) {
        this.sedeId = sedeId;
    }

    public String getPrenda() {
        return prenda;
    }

    public void setPrenda(String prenda) {
        this.prenda = prenda;
    }

    public String getTalla() {
        return talla;
    }

    public void setTalla(String talla) {
        this.talla = talla;
    }

    public String getNombreCamiseta() {
        return nombreCamiseta;
    }

    public void setNombreCamiseta(String nombreCamiseta) {
        this.nombreCamiseta = nombreCamiseta;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public LocalDate getFechaPedido() {
        return fechaPedido;
    }

    public void setFechaPedido(LocalDate fechaPedido) {
        this.fechaPedido = fechaPedido;
    }

    public LocalDate getFechaEntrega() {
        return fechaEntrega;
    }

    public void setFechaEntrega(LocalDate fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
    }

    public double getPrecioPublico() {
        return precioPublico;
    }

    public void setPrecioPublico(double precioPublico) {
        this.precioPublico = precioPublico;
    }

    public double getCostoConfeccion() {
        return costoConfeccion;
    }

    public void setCostoConfeccion(double costoConfeccion) {
        this.costoConfeccion = costoConfeccion;
    }

    public double getUtilidad() {
        return precioPublico - costoConfeccion;
    }

}
