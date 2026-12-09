package com.cdtm.erp.util;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Categorias por ano de nacimiento: de U-5 (nacidos hace 5 anos) a U-17. */
public final class Categorias {

    private Categorias() {
    }

    public static int anio() {
        return LocalDate.now().getYear();
    }

    public static int anioMin() {
        return anio() - 17;
    }

    public static int anioMax() {
        return anio() - 5;
    }

    public static boolean valido(int anioNacimiento) {
        return anioNacimiento >= anioMin() && anioNacimiento <= anioMax();
    }

    /** Anos de nacimiento validos, ascendente. */
    public static List<Integer> lista() {
        List<Integer> l = new ArrayList<Integer>();
        for (int y = anioMin(); y <= anioMax(); y++) {
            l.add(y);
        }
        return l;
    }

    public static String etiqueta(int anioNacimiento) {
        return "CAT-" + anioNacimiento + " (U-" + (anio() - anioNacimiento) + ")";
    }
}
