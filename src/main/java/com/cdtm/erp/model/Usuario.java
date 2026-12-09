package com.cdtm.erp.model;

/**
 * Cuenta de acceso al sistema. Se guarda en la tabla {@code usuario} de SQLite.
 * La contraseña nunca se almacena en texto plano: se conserva su huella PBKDF2 y la sal.
 */
public class Usuario {

    public static final String ROL_ADMIN = "ADMIN";
    public static final String ROL_RECEPCION = "RECEPCION";
    public static final String ROL_ENTRENADOR = "ENTRENADOR";

    private int id;
    private String usuario;
    private String claveHash;
    private String sal;
    private String nombre;
    private String rol = ROL_ADMIN;
    private String personalId;
    private boolean activo = true;
    private String ultimoAcceso;
    private String creadoEn;

    public Usuario() {
    }

    public Usuario(int id, String usuario, String claveHash, String sal, String nombre, String rol,
            String personalId, boolean activo, String ultimoAcceso, String creadoEn) {
        this.id = id;
        this.usuario = usuario;
        this.claveHash = claveHash;
        this.sal = sal;
        this.nombre = nombre;
        this.rol = rol;
        this.personalId = personalId;
        this.activo = activo;
        this.ultimoAcceso = ultimoAcceso;
        this.creadoEn = creadoEn;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsuario() {
        return usuario == null ? "" : usuario;
    }

    public void setUsuario(String usuario) {
        this.usuario = usuario;
    }

    public String getClaveHash() {
        return claveHash == null ? "" : claveHash;
    }

    public void setClaveHash(String claveHash) {
        this.claveHash = claveHash;
    }

    public String getSal() {
        return sal == null ? "" : sal;
    }

    public void setSal(String sal) {
        this.sal = sal;
    }

    public String getNombre() {
        return nombre == null ? "" : nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getRol() {
        return rol == null || rol.isEmpty() ? ROL_ADMIN : rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public String getPersonalId() {
        return personalId == null ? "" : personalId;
    }

    public void setPersonalId(String personalId) {
        this.personalId = personalId;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public String getUltimoAcceso() {
        return ultimoAcceso == null ? "" : ultimoAcceso;
    }

    public void setUltimoAcceso(String ultimoAcceso) {
        this.ultimoAcceso = ultimoAcceso;
    }

    public String getCreadoEn() {
        return creadoEn == null ? "" : creadoEn;
    }

    public void setCreadoEn(String creadoEn) {
        this.creadoEn = creadoEn;
    }

    public String getRolEtiqueta() {
        return etiquetaRol(rol);
    }

    public static String etiquetaRol(String codigo) {
        if (ROL_RECEPCION.equals(codigo)) {
            return "Recepción";
        }
        if (ROL_ENTRENADOR.equals(codigo)) {
            return "Entrenador";
        }
        return "Administrador";
    }

    @Override
    public String toString() {
        return getUsuario() + (getNombre().isEmpty() ? "" : " \u00b7 " + getNombre());
    }
}
