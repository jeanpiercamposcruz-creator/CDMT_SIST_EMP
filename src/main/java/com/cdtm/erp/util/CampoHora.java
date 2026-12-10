package com.cdtm.erp.util;

import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.text.ParseException;
import javax.swing.JFormattedTextField;
import javax.swing.SwingUtilities;
import javax.swing.text.MaskFormatter;

/** Campo de hora con mascara hh:mm (24 horas). */
public class CampoHora extends JFormattedTextField {

    /** Constructor sin argumentos: el diseñador lo crea así y la ventana fija la hora al abrirse. */
    public CampoHora() {
        this("00:00");
    }

    public CampoHora(String inicial) {
        super(mascara());
        Estilo.campo(this);
        setColumns(5);
        setFocusLostBehavior(JFormattedTextField.PERSIST);
        setToolTipText("Formato hh:mm (24 horas)");
        setHora(inicial);
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        selectAll();
                    }
                });
            }
        });
    }

    private static MaskFormatter mascara() {
        try {
            MaskFormatter m = new MaskFormatter("##:##");
            m.setPlaceholderCharacter('_');
            m.setOverwriteMode(true);
            return m;
        } catch (ParseException ex) {
            throw new IllegalStateException(ex);
        }
    }

    public void setHora(String hhmm) {
        setValue(hhmm);
    }

    /** Devuelve "HH:mm" o null si la hora escrita no es valida. */
    public String getHora() {
        String t = getText();
        if (t == null || !t.matches("\\d{2}:\\d{2}")) {
            return null;
        }
        int h = Integer.parseInt(t.substring(0, 2));
        int m = Integer.parseInt(t.substring(3, 5));
        if (h > 23 || m > 59) {
            return null;
        }
        return t;
    }
}
