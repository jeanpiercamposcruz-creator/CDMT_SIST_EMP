package com.cdtm.erp.util;

import java.util.regex.Pattern;

/**
 * Reglas de los canales de contacto de un alumno o apoderado: celular/WhatsApp peruano (9 dígitos) y correo.
 * Se usan al matricular (se exige al menos un canal) y en el centro de mensajería (qué canales se pueden usar).
 */
public final class Contactos {

    /** Aviso que se muestra cuando se intenta guardar un alumno sin ningún canal de contacto. */
    public static final String AVISO_SIN_CONTACTO =
            "Ingresa al menos un medio de contacto: un número de WhatsApp (9 dígitos) o un correo "
            + "electrónico del alumno o apoderado.\nPuedes registrar ambos, pero no dejar los dos vacíos.";

    /** Aviso cuando hay algo escrito pero ninguno de los dos datos es utilizable. */
    public static final String AVISO_CONTACTO_INVALIDO =
            "El medio de contacto no es válido. Ingresa un número de WhatsApp de 9 dígitos "
            + "(por ejemplo 987654321) o un correo electrónico válido (por ejemplo nombre@correo.com).";

    private static final Pattern CORREO = Pattern.compile(
            "^[A-Za-z0-9._%+'-]+@[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]*[A-Za-z0-9])?)*"
            + "\\.[A-Za-z]{2,}$");

    private Contactos() {
    }

    /**
     * Celular peruano de 9 dígitos. Tolera espacios, guiones, paréntesis y el prefijo del país ({@code +51}, {@code 51}).
     *
     * @return los 9 dígitos, o cadena vacía si el texto no es un celular válido.
     */
    public static String celular(String texto) {
        if (texto == null) {
            return "";
        }
        String t = texto.trim();
        String d = t.replaceAll("[\\s\\-().+]", "");
        if (!d.matches("\\d+")) {
            return "";
        }
        if (d.length() == 11 && d.startsWith("51")) {
            d = d.substring(2);
        }
        return d.length() == 9 ? d : "";
    }

    public static boolean celularValido(String texto) {
        return !celular(texto).isEmpty();
    }

    public static boolean correoValido(String texto) {
        if (texto == null) {
            return false;
        }
        String t = texto.trim();
        return t.length() <= 254 && CORREO.matcher(t).matches();
    }

    /** Al menos un canal utilizable: celular de 9 dígitos o correo válido. */
    public static boolean tieneContacto(String celular, String correo) {
        return celularValido(celular) || correoValido(correo);
    }

    /**
     * Mensaje para el usuario cuando no se puede guardar por falta de contacto, o {@code null} si hay al menos
     * un canal válido.
     */
    public static String problemaDeContacto(String celular, String correo) {
        if (tieneContacto(celular, correo)) {
            return null;
        }
        boolean algoEscrito = (celular != null && !celular.trim().isEmpty()) || (correo != null && !correo.trim().isEmpty());
        return algoEscrito ? AVISO_CONTACTO_INVALIDO : AVISO_SIN_CONTACTO;
    }
}
