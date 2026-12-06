package com.cdtm.erp.util;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/** Modelo de tabla de solo lectura alimentado con filas de objetos. */
public class ModeloSoloLectura extends AbstractTableModel {

    private final String[] columnas;
    private Class<?>[] tipos;
    private List<Object[]> filas = new ArrayList<Object[]>();

    public ModeloSoloLectura(String... columnas) {
        this.columnas = columnas;
    }

    public ModeloSoloLectura tipos(Class<?>... t) {
        this.tipos = t;
        return this;
    }

    public void setFilas(List<Object[]> nuevas) {
        this.filas = nuevas;
        fireTableDataChanged();
    }

    public Object[] fila(int i) {
        return filas.get(i);
    }

    @Override
    public int getRowCount() {
        return filas.size();
    }

    @Override
    public int getColumnCount() {
        return columnas.length;
    }

    @Override
    public String getColumnName(int c) {
        return columnas[c];
    }

    @Override
    public Class<?> getColumnClass(int c) {
        return (tipos != null && c < tipos.length) ? tipos[c] : Object.class;
    }

    @Override
    public Object getValueAt(int r, int c) {
        return filas.get(r)[c];
    }

    @Override
    public boolean isCellEditable(int r, int c) {
        return false;
    }
}
