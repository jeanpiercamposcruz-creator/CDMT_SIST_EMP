package com.cdtm.erp.util;

/** Elemento de lista desplegable: clave interna + texto visible. */
public final class Opcion {

    public final String clave;
    public final String texto;

    public Opcion(String clave, String texto) {
        this.clave = clave;
        this.texto = texto;
    }

    @Override
    public String toString() {
        return texto;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Opcion && ((Opcion) o).clave.equals(clave);
    }

    @Override
    public int hashCode() {
        return clave.hashCode();
    }
}
