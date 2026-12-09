package com.cdtm.erp.model;

import java.time.LocalDate;

/** Personal del consorcio: administradores, recepcionistas y entrenadores. */
public class Personal {

    public static final String ROL_ADM = "ADM";
    public static final String ROL_REC = "REC";
    public static final String ROL_ENT = "ENT";

    private String id;
    private String nombre;
    private String dni;
    private String telefono;
    private String especialidad;
    private String rol;
    private double precioHora;
    private boolean activo;
    private String usuario;
    private String claveHash;

    // Campos V2
    private String foto = "";
    private String correo = "";
    private String tipoContrato = "Planilla";
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private double sueldoFijo;
    private String jornada = "Tiempo completo";
    private boolean permiteMultisede;

    public Personal() {
    }

    public Personal(String id, String nombre, String dni, String telefono, String especialidad, String rol,
            double precioHora, boolean activo, String usuario, String claveHash) {
        this.id = id;
        this.nombre = nombre;
        this.dni = dni;
        this.telefono = telefono;
        this.especialidad = especialidad;
        this.rol = rol;
        this.precioHora = precioHora;
        this.activo = activo;
        this.usuario = usuario;
        this.claveHash = claveHash;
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

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public double getPrecioHora() {
        return precioHora;
    }

    public void setPrecioHora(double precioHora) {
        this.precioHora = precioHora;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public String getUsuario() {
        return usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getClaveHash() {
        return claveHash;
    }

    public void setClaveHash(String claveHash) {
        this.claveHash = claveHash;
    }

    public String getFoto() {
        return foto == null ? "" : foto;
    }

    public void setFoto(String foto) {
        this.foto = foto == null ? "" : foto;
    }

    public String getCorreo() {
        return correo == null ? "" : correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo == null ? "" : correo;
    }

    public String getTipoContrato() {
        return tipoContrato == null || tipoContrato.isEmpty() ? "Planilla" : tipoContrato;
    }

    public void setTipoContrato(String tipoContrato) {
        this.tipoContrato = tipoContrato == null || tipoContrato.isEmpty() ? "Planilla" : tipoContrato;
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

    public double getSueldoFijo() {
        return sueldoFijo;
    }

    public void setSueldoFijo(double sueldoFijo) {
        this.sueldoFijo = sueldoFijo;
    }

    public String getJornada() {
        return jornada == null || jornada.isEmpty() ? "Tiempo completo" : jornada;
    }

    public void setJornada(String jornada) {
        this.jornada = jornada == null || jornada.isEmpty() ? "Tiempo completo" : jornada;
    }

    public boolean isPermiteMultisede() {
        return permiteMultisede;
    }

    public void setPermiteMultisede(boolean permiteMultisede) {
        this.permiteMultisede = permiteMultisede;
    }

    public String getRolEtiqueta() {
        return etiquetaRol(rol);
    }

    public static String etiquetaRol(String codigo) {
        if (ROL_ADM.equals(codigo)) {
            return "Administrador";
        }
        if (ROL_REC.equals(codigo)) {
            return "Recepcionista";
        }
        if (ROL_ENT.equals(codigo)) {
            return "Entrenador";
        }
        return codigo;
    }

    @Override
    public String toString() {
        return nombre;
    }
}