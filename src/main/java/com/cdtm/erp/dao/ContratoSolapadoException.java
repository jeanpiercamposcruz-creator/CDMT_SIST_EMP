package com.cdtm.erp.dao;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * El periodo del contrato se cruza con otro contrato no rescindido de la misma sede. Al ser una
 * {@link SQLException} revierte la transacción en curso, y la pantalla puede tratarla aparte.
 */
public class ContratoSolapadoException extends SQLException {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final String sedeId;
    private final LocalDate inicioExistente;
    private final LocalDate finExistente;
    private final String arrendadorExistente;

    ContratoSolapadoException(String sedeId, LocalDate inicioExistente, LocalDate finExistente,
            String arrendadorExistente) {
        super("El periodo se cruza con un contrato de la sede " + sedeId + " vigente del "
                + FECHA.format(inicioExistente) + " al " + FECHA.format(finExistente) + ".", "23P01");
        this.sedeId = sedeId;
        this.inicioExistente = inicioExistente;
        this.finExistente = finExistente;
        this.arrendadorExistente = arrendadorExistente == null ? "" : arrendadorExistente;
    }

    /** La base rechazó el cruce, pero el contrato en conflicto ya no se pudo consultar. */
    ContratoSolapadoException(String sedeId, SQLException causa) {
        super("La base de datos rechazó el contrato porque se cruza con otro de la sede " + sedeId + ".",
                causa.getSQLState(), causa);
        this.sedeId = sedeId;
        this.inicioExistente = null;
        this.finExistente = null;
        this.arrendadorExistente = "";
    }

    public String getSedeId() {
        return sedeId;
    }

    /** Inicio del contrato con el que choca, o {@code null} si no se pudo determinar. */
    public LocalDate getInicioExistente() {
        return inicioExistente;
    }

    /** Fin del contrato con el que choca, o {@code null} si no se pudo determinar. */
    public LocalDate getFinExistente() {
        return finExistente;
    }

    public String getArrendadorExistente() {
        return arrendadorExistente;
    }
}
