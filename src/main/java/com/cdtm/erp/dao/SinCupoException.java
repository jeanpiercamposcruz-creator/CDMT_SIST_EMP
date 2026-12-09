package com.cdtm.erp.dao;

import java.sql.SQLException;

/**
 * El horario elegido ya no tiene cupo. Al ser una {@link SQLException} revierte la transacción en
 * curso como cualquier otro fallo, y la pantalla puede tratarla aparte.
 */
public class SinCupoException extends SQLException {

    private final String horarioId;
    private final int cupoMaximo;

    public SinCupoException(String horarioId, int cupoMaximo) {
        super("El horario " + horarioId + " no tiene cupos disponibles (capacidad máxima: "
                + cupoMaximo + ").");
        this.horarioId = horarioId;
        this.cupoMaximo = cupoMaximo;
    }

    public String getHorarioId() {
        return horarioId;
    }

    /** Capacidad que tenía el horario en la base al rechazar la matrícula. */
    public int getCupoMaximo() {
        return cupoMaximo;
    }
}
