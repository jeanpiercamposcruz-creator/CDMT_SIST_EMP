package com.cdtm.erp.model;

import java.time.Instant;

/**
 * Estado global del inicio de sesión: intentos fallidos, nivel de bloqueo y fecha/hora
 * en que se habilita nuevamente el botón. Se persiste en la tabla {@code login_estado}.
 */
public class LoginEstado {

    private int intentos;
    private int nivel;
    private Instant bloqueadoHasta;
    private Instant actualizadoEn;

    public LoginEstado() {
    }

    public LoginEstado(int intentos, int nivel, Instant bloqueadoHasta, Instant actualizadoEn) {
        this.intentos = intentos;
        this.nivel = nivel;
        this.bloqueadoHasta = bloqueadoHasta;
        this.actualizadoEn = actualizadoEn;
    }

    public int getIntentos() {
        return intentos;
    }

    public void setIntentos(int intentos) {
        this.intentos = Math.max(0, intentos);
    }

    public int getNivel() {
        return nivel;
    }

    public void setNivel(int nivel) {
        this.nivel = Math.max(0, nivel);
    }

    public Instant getBloqueadoHasta() {
        return bloqueadoHasta;
    }

    public void setBloqueadoHasta(Instant bloqueadoHasta) {
        this.bloqueadoHasta = bloqueadoHasta;
    }

    public Instant getActualizadoEn() {
        return actualizadoEn;
    }

    public void setActualizadoEn(Instant actualizadoEn) {
        this.actualizadoEn = actualizadoEn;
    }

    public boolean estaBloqueado(Instant ahora) {
        return bloqueadoHasta != null && bloqueadoHasta.isAfter(ahora);
    }

    public LoginEstado copiar() {
        return new LoginEstado(intentos, nivel, bloqueadoHasta, actualizadoEn);
    }
}
