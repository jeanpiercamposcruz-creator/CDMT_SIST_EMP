package com.cdtm.erp.dao;

import java.sql.SQLException;

/**
 * No hay unidades suficientes para completar una venta. Al ser una {@link SQLException} revierte la
 * transacción en curso como cualquier otro fallo, y la pantalla puede tratarla aparte.
 */
public class StockInsuficienteException extends SQLException {

    private final String producto;
    private final int disponible;
    private final int solicitado;

    public StockInsuficienteException(String producto, int disponible, int solicitado) {
        super("Stock insuficiente para " + producto + " (disponible: " + disponible
                + ", solicitado: " + solicitado + ").");
        this.producto = producto;
        this.disponible = disponible;
        this.solicitado = solicitado;
    }

    public String getProducto() {
        return producto;
    }

    /** Stock que había en la base al rechazar la venta. */
    public int getDisponible() {
        return disponible;
    }

    public int getSolicitado() {
        return solicitado;
    }
}
