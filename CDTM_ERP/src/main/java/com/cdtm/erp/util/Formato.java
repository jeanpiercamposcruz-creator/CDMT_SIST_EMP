package com.cdtm.erp.util;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Formatos de dinero, fechas y numeros usados en toda la aplicacion. */
public final class Formato {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Formato() {
    }

    public static String dinero(double n) {
        return String.format(Locale.US, "S/ %,.2f", n);
    }

    public static String fecha(LocalDate d) {
        return d == null ? "" : d.format(FECHA);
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
