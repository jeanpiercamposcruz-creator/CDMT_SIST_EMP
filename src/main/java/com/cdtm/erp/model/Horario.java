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

    /**
     * Indica si el turno se dicta el día de la semana dado. Interpreta el texto de {@link #getDiasSemana()}:
     * listas ("Lun - Mié - Vie", "Mar, Jue"), rangos ("Lun a Vie") y nombres completos, sin importar tildes
     * ni mayúsculas.
     */
    public boolean ocurreEn(java.time.DayOfWeek dia) {
        return diasDeLaSemana(getDiasSemana()).contains(dia);
    }

    static java.util.Set<java.time.DayOfWeek> diasDeLaSemana(String texto) {
        java.util.Set<java.time.DayOfWeek> dias = java.util.EnumSet.noneOf(java.time.DayOfWeek.class);
        String t = java.text.Normalizer.normalize(texto == null ? "" : texto, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(java.util.Locale.ROOT);
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(lun|mar|mie|jue|vie|sab|dom)[a-z]*").matcher(t);
        java.time.DayOfWeek anterior = null;
        int finAnterior = 0;
        while (m.find()) {
            java.time.DayOfWeek d = diaDe(m.group(1));
            // "Lun a Vie": solo la palabra "a" entre dos días indica un rango.
            boolean rango = anterior != null && t.substring(finAnterior, m.start()).trim().equals("a");
            if (rango) {
                for (int v = anterior.getValue(); v != d.getValue(); v = v % 7 + 1) {
                    dias.add(java.time.DayOfWeek.of(v));
                }
            }
            dias.add(d);
            anterior = d;
            finAnterior = m.end();
        }
        return dias;
    }

    private static java.time.DayOfWeek diaDe(String abrev) {
        switch (abrev) {
            case "lun":
                return java.time.DayOfWeek.MONDAY;
            case "mar":
                return java.time.DayOfWeek.TUESDAY;
            case "mie":
                return java.time.DayOfWeek.WEDNESDAY;
            case "jue":
                return java.time.DayOfWeek.THURSDAY;
            case "vie":
                return java.time.DayOfWeek.FRIDAY;
            case "sab":
                return java.time.DayOfWeek.SATURDAY;
            default:
                return java.time.DayOfWeek.SUNDAY;
        }
    }

    public String getRango() {
        return horaInicio + " - " + horaFin;
    }

    @Override
    public String toString() {
        return categoria + " \u00b7 " + horaInicio + "-" + horaFin;
    }
}