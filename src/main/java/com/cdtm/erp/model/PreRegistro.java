package com.cdtm.erp.model;

/** Solicitud temporal enviada por un padre desde el formulario web (tabla preregistro_solicitudes). */
public class PreRegistro {
    public int id;
    public String codigo = "";
    public String modalidad = "Presencial";
    public String nombres = "";
    public String apellidos = "";
    public String dni = "";
    public String sexo = "";
    public String fechaNacimiento = "";
    public String deporteId = "";
    public String sedeId = "";
    public String apoderado = "";
    public String celular = "";
    public String correo = "";
    public String seguro = "";
    public String observaciones = "";
    public boolean requiereAyuda;
    public int intentosFallidos;
    public String estado = "Pendiente";
    public String creadoEn = "";

    public boolean esPresencial() {
        return "Presencial".equals(modalidad);
    }

    public String nombreCompleto() {
        return (nombres + " " + apellidos).trim();
    }
}
