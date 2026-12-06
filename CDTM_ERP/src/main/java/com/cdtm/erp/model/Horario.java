package com.cdtm.erp.model;

import java.util.List;

/** Turno de entrenamiento: sede + deporte + categoría + días + horario + cupo máximo + profesores. */
public class Horario {

    private String id;
    private String sedeId;
    private String deporteId;
    private int categoria;
    private String horaInicio;
    private String horaFin;
    private List<String> profesores;
    private String diasSemana = "Lun - Mi\u00e9 - Vie";
    private int cupoMaximo = 15;

    public Horario() {
    }

    public Horario(String id, String sedeId, String deporteId, int categoria, String horaInicio,
            String horaFin, List<String> profesores) {
        this(id, sedeId, deporteId, categoria, horaInicio, horaFin, profesores, "Lun - Mi\u00e9 - Vie", 15);
    }

    public Horario(String id, String sedeId, String deporteId, int categoria, String horaInicio,
            String horaFin, List<String> profesores, String diasSemana, int cupoMaximo) {
        this.id = id;
        this.sedeId = sedeId;
        this.deporteId = deporteId;
        this.categoria = categoria;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
        this.profesores = profesores;
        this.diasSemana = diasSemana == null || diasSemana.isEmpty() ? "Lun - Mi\u00e9 - Vie" : diasSemana;
        this.cupoMaximo = cupoMaximo <= 0 ? 15 : cupoMaximo;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSedeId() {
        return sedeId;
    }

    public void setSedeId(String sedeId) {
        this.sedeId = sedeId;
    }

    public String getDeporteId() {
        return deporteId;
    }

    public void setDeporteId(String deporteId) {
        this.deporteId = deporteId;
    }

    public int getCategoria() {
        return categoria;
    }

    public void setCategoria(int categoria) {
        this.categoria = categoria;
    }

    public String getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(String horaInicio) {
        this.horaInicio = horaInicio;
    }

    public String getHoraFin() {
        return horaFin;
    }

    public void setHoraFin(String horaFin) {
        this.horaFin = horaFin;
    }

    public List<String> getProfesores() {
        return profesores;
    }

    public void setProfesores(List<String> profesores) {
        this.profesores = profesores;
    }

    public String getDiasSemana() {
        return diasSemana == null || diasSemana.isEmpty() ? "Lun - Mi\u00e9 - Vie" : diasSemana;
    }

    public void setDiasSemana(String diasSemana) {
        this.diasSemana = diasSemana == null || diasSemana.isEmpty() ? "Lun - Mi\u00e9 - Vie" : diasSemana;
    }

    public int getCupoMaximo() {
        return cupoMaximo <= 0 ? 15 : cupoMaximo;
    }

    public void setCupoMaximo(int cupoMaximo) {
        this.cupoMaximo = cupoMaximo <= 0 ? 15 : cupoMaximo;
    }

    private static double aHoras(String hhmm) {
        String[] p = hhmm.split(":");
        return Integer.parseInt(p[0]) + Integer.parseInt(p[1]) / 60.0;
    }

    /** Duración de una sesión en horas. */
    public double getHoras() {
        try {
            return Math.max(0, aHoras(horaFin) - aHoras(horaInicio));
        } catch (RuntimeException ex) {
            return 0;
        }
    }

    /** Horas semanales estimadas según la cantidad de días indicados en diasSemana. */
    public double getHorasSemanales() {
        String d = getDiasSemana();
        if (d.toLowerCase().contains("lun a vie")) {
            return getHoras() * 5;
        }
        int dias = d.split("[-,]").length;
        return getHoras() * Math.max(1, dias);
    }

    public String getRango() {
        return horaInicio + " - " + horaFin;
    }

    @Override
    public String toString() {
        return categoria + " \u00b7 " + horaInicio + "-" + horaFin;
    }
}