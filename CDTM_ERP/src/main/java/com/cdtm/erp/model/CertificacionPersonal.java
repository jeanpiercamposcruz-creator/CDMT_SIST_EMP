package com.cdtm.erp.model;

import java.time.LocalDate;

/** Licencia, certificación o acreditación de un miembro del personal/entrenador. */
public class CertificacionPersonal {

    public static final String ESTADO_VIGENTE = "Vigente";
    public static final String ESTADO_POR_VENCER = "Por vencer";
    public static final String ESTADO_VENCIDA = "Vencido";

    private int id;
    private String personalId;
    private String nombre;
    private String entidad = "";
    private LocalDate fechaVencimiento;
    private String estado = ESTADO_VIGENTE;

    public CertificacionPersonal() {
    }

    public CertificacionPersonal(int id, String personalId, String nombre, String entidad,
            LocalDate fechaVencimiento, String estado) {
        this.id = id;
        this.personalId = personalId;
        this.nombre = nombre;
        this.entidad = entidad == null ? "" : entidad;
        this.fechaVencimiento = fechaVencimiento;
        this.estado = estado == null ? ESTADO_VIGENTE : estado;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getPersonalId() {
        return personalId;
    }

    public void setPersonalId(String personalId) {
        this.personalId = personalId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEntidad() {
        return entidad;
    }

    public void setEntidad(String entidad) {
        this.entidad = entidad == null ? "" : entidad;
    }

    public LocalDate getFechaVencimiento() {
        return fechaVencimiento;
    }

    public void setFechaVencimiento(LocalDate fechaVencimiento) {
        this.fechaVencimiento = fechaVencimiento;
    }

    public String getEstado() {
        if (fechaVencimiento != null) {
            LocalDate hoy = LocalDate.now();
            if (fechaVencimiento.isBefore(hoy)) {
                return ESTADO_VENCIDA;
            }
            if (!fechaVencimiento.isAfter(hoy.plusDays(30))) {
                return ESTADO_POR_VENCER;
            }
        }
        return estado == null || estado.isEmpty() ? ESTADO_VIGENTE : estado;
    }

    public void setEstado(String estado) {
        this.estado = estado == null ? ESTADO_VIGENTE : estado;
    }
}