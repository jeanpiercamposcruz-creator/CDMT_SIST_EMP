package com.cdtm.erp.model;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

/** Alumno matriculado con apoderado completo, emergencia, Ley N° 29733 y sedes habilitadas. */
public class Alumno {

    public static final String ESTADO_ACTIVO = "Activo";
    public static final String ESTADO_INACTIVO = "Inactivo";

    private String id;
    private String nombres;
    private String apellidos;
    private String dni;
    private String sexo;
    private LocalDate fechaNacimiento;
    private String deporteId;
    private String sedeId;
    private String horarioId;
    private String foto;
    private String seguro;
    private String apoderado;
    private String celular;
    private String correo;
    private String condicion;
    private String modalidad;
    private String estado;
    private double costoMatricula;
    private double costoMensualidad;
    private int meses;
    private double montoPagado;
    private LocalDate fechaRegistro;

    // Campos V2
    private String contactoEmergenciaNombre = "";
    private String contactoEmergenciaTel = "";
    private boolean consentimientoDatos;
    private String apoderadoDni = "";
    private String apoderadoParentesco = "";
    private String metodoPago = "Efectivo";
    private List<String> sedesHabilitadas = new ArrayList<>();

    public Alumno() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombres() {
        return nombres;
    }

    public void setNombres(String nombres) {
        this.nombres = nombres;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getDeporteId() {
        return deporteId;
    }

    public void setDeporteId(String deporteId) {
        this.deporteId = deporteId;
    }

    public String getSedeId() {
        return sedeId;
    }

    public void setSedeId(String sedeId) {
        this.sedeId = sedeId;
    }

    public String getHorarioId() {
        return horarioId;
    }

    public void setHorarioId(String horarioId) {
        this.horarioId = horarioId;
    }

    public String getFoto() {
        return foto;
    }

    public void setFoto(String foto) {
        this.foto = foto;
    }

    public String getSeguro() {
        return seguro;
    }

    public void setSeguro(String seguro) {
        this.seguro = seguro;
    }

    public String getApoderado() {
        return apoderado;
    }

    public void setApoderado(String apoderado) {
        this.apoderado = apoderado;
    }

    public String getCelular() {
        return celular;
    }

    public void setCelular(String celular) {
        this.celular = celular;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getCondicion() {
        return condicion;
    }

    public void setCondicion(String condicion) {
        this.condicion = condicion;
    }

    public String getModalidad() {
        return modalidad;
    }

    public void setModalidad(String modalidad) {
        this.modalidad = modalidad;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public double getCostoMatricula() {
        return costoMatricula;
    }

    public void setCostoMatricula(double costoMatricula) {
        this.costoMatricula = costoMatricula;
    }

    public double getCostoMensualidad() {
        return costoMensualidad;
    }

    public void setCostoMensualidad(double costoMensualidad) {
        this.costoMensualidad = costoMensualidad;
    }

    public int getMeses() {
        return meses;
    }

    public void setMeses(int meses) {
        this.meses = meses;
    }

    public double getMontoPagado() {
        return montoPagado;
    }

    public void setMontoPagado(double montoPagado) {
        this.montoPagado = montoPagado;
    }

    public LocalDate getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDate fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public String getContactoEmergenciaNombre() {
        return contactoEmergenciaNombre == null ? "" : contactoEmergenciaNombre;
    }

    public void setContactoEmergenciaNombre(String contactoEmergenciaNombre) {
        this.contactoEmergenciaNombre = contactoEmergenciaNombre == null ? "" : contactoEmergenciaNombre;
    }

    public String getContactoEmergenciaTel() {
        return contactoEmergenciaTel == null ? "" : contactoEmergenciaTel;
    }

    public void setContactoEmergenciaTel(String contactoEmergenciaTel) {
        this.contactoEmergenciaTel = contactoEmergenciaTel == null ? "" : contactoEmergenciaTel;
    }

    public boolean isConsentimientoDatos() {
        return consentimientoDatos;
    }

    public void setConsentimientoDatos(boolean consentimientoDatos) {
        this.consentimientoDatos = consentimientoDatos;
    }

    public String getApoderadoDni() {
        return apoderadoDni == null ? "" : apoderadoDni;
    }

    public void setApoderadoDni(String apoderadoDni) {
        this.apoderadoDni = apoderadoDni == null ? "" : apoderadoDni;
    }

    public String getApoderadoParentesco() {
        return apoderadoParentesco == null ? "" : apoderadoParentesco;
    }

    public void setApoderadoParentesco(String apoderadoParentesco) {
        this.apoderadoParentesco = apoderadoParentesco == null ? "" : apoderadoParentesco;
    }

    public String getMetodoPago() {
        return metodoPago == null || metodoPago.isEmpty() ? "Efectivo" : metodoPago;
    }

    public void setMetodoPago(String metodoPago) {
        this.metodoPago = metodoPago == null || metodoPago.isEmpty() ? "Efectivo" : metodoPago;
    }

    public List<String> getSedesHabilitadas() {
        return sedesHabilitadas;
    }

    public void setSedesHabilitadas(List<String> sedesHabilitadas) {
        this.sedesHabilitadas = sedesHabilitadas == null ? new ArrayList<>() : sedesHabilitadas;
    }

    private static boolean vacio(String s) {
        return s == null || s.trim().isEmpty();
    }

    public String getNombreCompleto() {
        return ((nombres == null ? "" : nombres) + " " + (apellidos == null ? "" : apellidos)).trim();
    }

    public int getAnioCategoria() {
        return fechaNacimiento == null ? 0 : fechaNacimiento.getYear();
    }

    public int getEdad() {
        return fechaNacimiento == null ? 0 : Period.between(fechaNacimiento, LocalDate.now()).getYears();
    }

    public double getTotalContratado() {
        return costoMatricula + costoMensualidad * meses;
    }

    public double getDeuda() {
        return getTotalContratado() - montoPagado;
    }

    public boolean isMoroso() {
        return getDeuda() > 0.005;
    }

    public List<String> getFaltantes() {
        List<String> f = new ArrayList<>();
        if (dni == null || !dni.matches("\\d{8}")) {
            f.add("DNI");
        }
        if (vacio(foto)) {
            f.add("Foto");
        }
        if (vacio(seguro)) {
            f.add("Seguro");
        }
        if (vacio(apoderado)) {
            f.add("Apoderado");
        }
        if (vacio(celular)) {
            f.add("Celular");
        }
        if (vacio(correo)) {
            f.add("Correo");
        }
        return f;
    }

    public boolean isIncompleto() {
        return !getFaltantes().isEmpty();
    }

    @Override
    public String toString() {
        return getNombreCompleto() + " (" + id + ")";
    }
}