package com.cdtm.erp.model;

/**
 * Sede de entrenamiento (local de terceros) con su costo fijo mensual de alquiler.
 */
public class Sede {

    private String id;
    private String nombre;
    private String direccion;
    private String contacto;
    private String tipoAlquiler;
    private double costoMensual;
    private String centroCostoId = "";
    private boolean activa = true;

    public Sede() {
    }

    public Sede(String id, String nombre, String direccion, String contacto, String tipoAlquiler, double costoMensual) {
        this.id = id;
        this.nombre = nombre;
        this.direccion = direccion;
        this.contacto = contacto;
        this.tipoAlquiler = tipoAlquiler;
        this.costoMensual = costoMensual;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDireccion() {
        return direccion;
    }

    public void setDireccion(String direccion) {
        this.direccion = direccion;
    }

    public String getContacto() {
        return contacto;
    }

    public void setContacto(String contacto) {
        this.contacto = contacto;
    }

    public String getTipoAlquiler() {
        return tipoAlquiler;
    }

    public void setTipoAlquiler(String tipoAlquiler) {
        this.tipoAlquiler = tipoAlquiler;
    }

    public double getCostoMensual() {
        return costoMensual;
    }

    public void setCostoMensual(double costoMensual) {
        this.costoMensual = costoMensual;
    }

    @Override
    public String toString() {
        return nombre;
    }


    public String getCentroCostoId() {
        return centroCostoId;
    }

    public void setCentroCostoId(String centroCostoId) {
        this.centroCostoId = centroCostoId == null ? "" : centroCostoId;
    }

    public boolean isActiva() {
        return activa;
    }

    public void setActiva(boolean activa) {
        this.activa = activa;
    }
}
