package com.cdtm.erp.model;

/** Producto o servicio disponible en el Punto de Venta (POS). */
public class Producto {

    public static final String CAT_UNIFORMES = "Uniformes";
    public static final String CAT_IMPLEMENTOS = "Implementos deportivos";
    public static final String CAT_BEBIDAS = "Bebidas";
    public static final String CAT_SERVICIOS = "Servicios";

    private int id;
    private String codigo;
    private String nombre;
    private String categoria;
    private double precioVenta;
    private double costoUnitario;
    private int stock;
    private String imagen = "";
    private boolean activo = true;

    public Producto() {
    }

    public Producto(int id, String codigo, String nombre, String categoria, double precioVenta,
            double costoUnitario, int stock, String imagen, boolean activo) {
        this.id = id;
        this.codigo = codigo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.precioVenta = precioVenta;
        this.costoUnitario = costoUnitario;
        this.stock = stock;
        this.imagen = imagen == null ? "" : imagen;
        this.activo = activo;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public double getPrecioVenta() {
        return precioVenta;
    }

    public void setPrecioVenta(double precioVenta) {
        this.precioVenta = precioVenta;
    }

    public double getCostoUnitario() {
        return costoUnitario;
    }

    public void setCostoUnitario(double costoUnitario) {
        this.costoUnitario = costoUnitario;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen == null ? "" : imagen;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public double getUtilidadUnitaria() {
        return precioVenta - costoUnitario;
    }

    @Override
    public String toString() {
        return nombre;
    }
}