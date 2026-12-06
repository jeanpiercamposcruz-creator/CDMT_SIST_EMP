package com.cdtm.erp.util;

import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;

/** Utilidades para listas desplegables de {@link Opcion}. */
public final class Combos {

    private Combos() {
    }

    /** Rellena la lista conservando la selección (por clave) y sin disparar los ActionListener. */
    public static void llenar(JComboBox<Opcion> c, List<Opcion> items, String claveSel) {
        ActionListener[] ls = c.getActionListeners();
        for (ActionListener l : ls) {
            c.removeActionListener(l);
        }
        DefaultComboBoxModel<Opcion> m = new DefaultComboBoxModel<Opcion>();
        Opcion sel = null;
        for (Opcion o : items) {
            m.addElement(o);
            if (claveSel != null && o.clave.equals(claveSel)) {
                sel = o;
            }
        }
        c.setModel(m);
        if (sel != null) {
            c.setSelectedItem(sel);
        } else if (m.getSize() > 0) {
            c.setSelectedIndex(0);
        }
        for (ActionListener l : ls) {
            c.addActionListener(l);
        }
    }

    public static JComboBox<Opcion> nuevo() {
        JComboBox<Opcion> c = new JComboBox<Opcion>();
        Estilo.combo(c);
        return c;
    }

    public static String clave(JComboBox<Opcion> c) {
        Object o = c.getSelectedItem();
        return o instanceof Opcion ? ((Opcion) o).clave : "";
    }

    public static JComboBox<String> textos(String... valores) {
        JComboBox<String> c = new JComboBox<String>(valores);
        Estilo.combo(c);
        return c;
    }
}
