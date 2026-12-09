package com.cdtm.erp.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Formatos de dinero, fechas y numeros usados en toda la aplicacion. */
public final class Formato {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private Formato() {
    }

    public static String dinero(double n) {
        return String.format(Locale.US, "S/ %,.2f", n);
    }

    public static String fecha(LocalDate d) {
        return d == null ? "" : d.format(FECHA);
    }

    public static String fechaHora(LocalDateTime d) {
        return d == null ? "" : d.format(FECHA_HORA);
    }

    /**
     * Lee una fecha guardada en la base: 'dd/MM/yyyy' (formato peruano) o 'yyyy-MM-dd' (salida ISO de
     * PostgreSQL y datos antiguos). Ignora la hora si viene. Vacio o null = null.
     */
    public static LocalDate leerFecha(String s) {
        if (s == null || s.trim().isEmpty()) {
            return null;
        }
        String t = s.trim();
        if (t.length() > 10) {
            t = t.substring(0, 10);
        }
        return t.charAt(2) == '/' ? LocalDate.parse(t, FECHA) : LocalDate.parse(t);
    }

    /** Igual que {@link #leerFecha} con hora 'HH:mm:ss' (o 'HH:mm', 'T', fracciones y zona se ignoran). */
    public static LocalDateTime leerFechaHora(String s) {
        LocalDate d = leerFecha(s);
        if (d == null) {
            return null;
        }
        String t = s.trim();
        String h = t.length() > 11 ? t.substring(11) : "00:00:00";
        h = h.length() >= 8 ? h.substring(0, 8) : (h.length() >= 5 ? h.substring(0, 5) + ":00" : "00:00:00");
        return d.atTime(java.time.LocalTime.parse(h));
    }

    /** Convierte texto a numero; vacio o invalido = 0. Acepta coma o punto decimal. */
    public static double numero(String s) {
        if (s == null) {
            return 0;
        }
        String t = s.trim().replace(',', '.');
        if (t.isEmpty()) {
            return 0;
        }
        try {
            return Double.parseDouble(t);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    public static int entero(String s) {
        return (int) Math.round(numero(s));
    }

    public static int edad(LocalDate nac) {
        return nac == null ? 0 : Period.between(nac, LocalDate.now()).getYears();
    }
}
