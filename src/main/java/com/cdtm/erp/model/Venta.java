package com.cdtm.erp.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Cabecera de venta del Punto de Venta con serie y correlativo para el comprobante de pago. */
public class Venta {

    public static final String SERIE_DEFECTO = "B001";
    public static final String ESTADO_REGISTRADA = "Registrada";
    public static final String ESTADO_ANULADA = "Anulada";

    private int id;
    private String serieComprobante = SERIE_DEFECTO;
    private String numeroComprobante = "";
    private LocalDateTime fechaHora = LocalDateTime.now();
    private String sedeId;
    private String cajero = "";
    private String clienteNombre = "P\u00fablico General";
    private String clienteDoc = "";
    private String medioPago = "Efectivo";
    private double subtotal;
    private double descuento;
    private double total;
    private double montoRecibido;
    private double vuelto;
    private String estado = ESTADO_REGISTRADA;
    private List<VentaDetalle> detalles = new ArrayList<>();

    public Venta() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getSerieComprobante() {
        return serieComprobante == null || serieComprobante.isEmpty() ? SERIE_DEFECTO : serieComprobante;
    }

    public void setSerieComprobante(String serieComprobante) {
        this.serieComprobante = serieComprobante == null || serieComprobante.isEmpty() ? SERIE_DEFECTO : serieComprobante;
    }

    public String getNumeroComprobante() {
        return numeroComprobante == null ? "" : numeroComprobante;
    }

    public void setNumeroComprobante(String numeroComprobante) {
        this.numeroComprobante = numeroComprobante == null ? "" : numeroComprobante;
    }

    /** Código completo del comprobante (ej. "B001-000001"). */
    public String getComprobanteCompleto() {
        return getSerieComprobante() + "-" + getNumeroComprobante();
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getSedeId() {
        return sedeId;
    }

    public void setSedeId(String sedeId) {
        this.sedeId = sedeId;
    }

    public String getCajero() {
        return cajero;
    }

    public void setCajero(String cajero) {
        this.cajero = cajero == null ? "" : cajero;
    }

    public String getClienteNombre() {
        return clienteNombre == null || clienteNombre.isEmpty() ? "P\u00fablico General" : clienteNombre;
    }

    public void setClienteNombre(String clienteNombre) {
        this.clienteNombre = clienteNombre == null || clienteNombre.trim().isEmpty()
                ? "P\u00fablico General" : clienteNombre.trim();
    }

    public String getClienteDoc() {
        return clienteDoc == null ? "" : clienteDoc;
    }

    public void setClienteDoc(String clienteDoc) {
        this.clienteDoc = clienteDoc == null ? "" : clienteDoc.trim();
    }

    public String getMedioPago() {
        return medioPago == null || medioPago.isEmpty() ? "Efectivo" : medioPago;
    }

    public void setMedioPago(String medioPago) {
        this.medioPago = medioPago == null || medioPago.isEmpty() ? "Efectivo" : medioPago;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public double getDescuento() {
        return descuento;
    }

    public void setDescuento(double descuento) {
        this.descuento = descuento;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public double getMontoRecibido() {
        return montoRecibido;
    }

    public void setMontoRecibido(double montoRecibido) {
        this.montoRecibido = montoRecibido;
    }

    public double getVuelto() {
        return vuelto;
    }

    public void setVuelto(double vuelto) {
        this.vuelto = vuelto;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado == null ? ESTADO_REGISTRADA : estado;
    }

    public boolean isAnulada() {
        return ESTADO_ANULADA.equals(estado);
    }

    public List<VentaDetalle> getDetalles() {
        return detalles;
    }

    public void setDetalles(List<VentaDetalle> detalles) {
        this.detalles = detalles == null ? new ArrayList<>() : detalles;
    }

    public double getCostoTotal() {
        double c = 0;
        for (VentaDetalle d : detalles) {
            c += d.getCostoTotal();
        }
        return c;
    }
}