package com.cdtm.erp.service;

import com.cdtm.erp.config.ConexionDB;
import com.cdtm.erp.model.PreRegistro;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Reglas del pre-registro: prioridad de atención, autocorrección de textos y campos que faltan para Matrícula. */
public final class PreRegistroService {

    public static final String URL_POR_DEFECTO = "https://cdtm-preregistro.vercel.app";

    private PreRegistroService() {
    }

    /** Enlace público del formulario ({@code preregistro.url} en config.properties). */
    public static String enlaceFormulario() {
        try {
            String u = ConexionDB.propiedad("preregistro.url");
            return u.isEmpty() ? URL_POR_DEFECTO : u;
        } catch (Exception e) {
            return URL_POR_DEFECTO;
        }
    }

    /** 1) Presencial con ayuda, 2) Presencial por llegada, 3) Virtual por llegada (id ascendente). */
    public static final Comparator<PreRegistro> PRIORIDAD = Comparator
            .comparingInt(PreRegistroService::grupo)
            .thenComparingInt(p -> p.id);

    private static int grupo(PreRegistro p) {
        if (p.esPresencial()) {
            return p.requiereAyuda ? 0 : 1;
        }
        return 2;
    }

    public static List<PreRegistro> ordenar(List<PreRegistro> lista) {
        List<PreRegistro> r = new ArrayList<>(lista);
        r.sort(PRIORIDAD);
        return r;
    }

    /** "  JUAN   pérez-SOLIS " → "Juan Pérez-Solis". */
    public static String tituloPropio(String s) {
        if (s == null) {
            return "";
        }
        String t = s.trim().replaceAll("\\s+", " ").toLowerCase(new Locale("es", "PE"));
        StringBuilder b = new StringBuilder(t.length());
        boolean inicio = true;
        for (char c : t.toCharArray()) {
            b.append(inicio ? Character.toUpperCase(c) : c);
            inicio = c == ' ' || c == '-' || c == '\'';
        }
        return b.toString();
    }

    /** Solo dígitos: "987 654-321" → "987654321". */
    public static String soloDigitos(String s) {
        return s == null ? "" : s.replaceAll("\\D", "");
    }

    /** Campos de la ficha de Matrícula que el padre dejó en blanco (para pintarlos en rojo suave). */
    public static List<String> camposFaltantes(PreRegistro p) {
        List<String> f = new ArrayList<>();
        if (vacio(p.dni)) f.add("dni");
        if (!"M".equals(p.sexo) && !"F".equals(p.sexo)) f.add("sexo");
        if (vacio(p.fechaNacimiento)) f.add("fecha_nacimiento");
        if (vacio(p.deporteId)) f.add("deporte");
        if (vacio(p.sedeId)) f.add("sede");
        if (vacio(p.apoderado)) f.add("apoderado");
        if (vacio(p.celular)) f.add("celular");
        if (vacio(p.correo)) f.add("correo");
        if (vacio(p.seguro)) f.add("seguro");
        return f;
    }

    private static boolean vacio(String s) {
        return s == null || s.trim().isEmpty();
    }
}
