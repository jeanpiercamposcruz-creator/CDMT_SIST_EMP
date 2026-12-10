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
    public String celularAlumno = "";
    public String emergenciaNombre = "";
    public String emergenciaTelefono = "";
    /** "data:image/jpeg;base64,..." reducida a max 400x400 en el navegador, o vacio. */
    public String fotoBase64 = "";
    public boolean consentimiento;
    public String dniApoderado = "";
    public String parentesco = "";
    public String horarioId = "";
    /** Ids de sedes adicionales separados por coma. */
    public String sedesHabilitadas = "";
    public String modalidadFormativa = "";
    /** 0 = a definir en recepcion. */
    public int planMeses;
    public String estado = "Pendiente";
    public String creadoEn = "";

    public boolean esPresencial() {
        return "Presencial".equals(modalidad);
    }

    public String nombreCompleto() {
        return (nombres + " " + apellidos).trim();
    }
}
