package com.cdtm.erp.util;

import java.awt.Color;
import java.util.regex.Pattern;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.Document;
import javax.swing.text.DocumentFilter;

/** Campo de texto con estilo, filtros de entrada (digitos, decimales, longitud) y marca de "pendiente". */
public class Campo extends JTextField {

    private boolean error;

    public Campo() {
        Estilo.campo(this);
    }

    public Campo(String texto) {
        this();
        setText(texto);
    }

    private Campo filtro(String regex, int max, boolean decimal, boolean mayusculas) {
        ((AbstractDocument) getDocument()).setDocumentFilter(new Filtro(Pattern.compile(regex), max, decimal, mayusculas));
        return this;
    }

    /** Solo digitos, con longitud maxima. */
    public Campo digitos(int max) {
        return filtro("\\d*", max, false, false);
    }

    /** Numero positivo con hasta 2 decimales (acepta coma o punto). */
    public Campo decimal() {
        return filtro("\\d{0,7}\\.?\\d{0,2}", 12, true, false);
    }

    public Campo longitud(int max) {
        return filtro("(?s).*", max, false, false);
    }

    public Campo mayusculas(int max) {
        return filtro("[A-Za-z0-9]*", max, false, true);
    }

    /** Resalta el campo en rojo mientras este vacio (dato pendiente). */
    public Campo requerido() {
        getDocument().addDocumentListener(new DocumentListener() {
            private void revisar() {
                setError(getText().trim().isEmpty());
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                revisar();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                revisar();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                revisar();
            }
        });
        setError(getText().trim().isEmpty());
        return this;
    }

    public void setError(boolean e) {
        this.error = e;
        if (Boolean.TRUE.equals(getClientProperty("tema.campo"))) {
            // módulos con la paleta cálida (ver Tema): contorno redondeado, coral si hay error
            setBorder(Tema.bordeTexto(e));
            setBackground(e ? Tema.CORAL : Tema.FONDO_INPUT);
            return;
        }
        setBorder(Estilo.bordeCampo(e));
        setBackground(e ? Estilo.ROJO_CLARO : Color.WHITE);
    }

    public boolean isError() {
        return error;
    }

    private static class Filtro extends DocumentFilter {
        private final Pattern patron;
        private final int max;
        private final boolean decimal;
        private final boolean mayusculas;

        Filtro(Pattern patron, int max, boolean decimal, boolean mayusculas) {
            this.patron = patron;
            this.max = max;
            this.decimal = decimal;
            this.mayusculas = mayusculas;
        }

        @Override
        public void insertString(FilterBypass fb, int off, String s, AttributeSet a) throws BadLocationException {
            replace(fb, off, 0, s, a);
        }

        @Override
        public void replace(FilterBypass fb, int off, int len, String s, AttributeSet a) throws BadLocationException {
            String ins = s == null ? "" : s;
            if (decimal) {
                ins = ins.replace(',', '.');
            }
            if (mayusculas) {
                ins = ins.toUpperCase();
            }
            Document d = fb.getDocument();
            String actual = d.getText(0, d.getLength());
            String nuevo = actual.substring(0, off) + ins + actual.substring(off + len);
            if (nuevo.length() <= max && patron.matcher(nuevo).matches()) {
                super.replace(fb, off, len, ins, a);
            }
        }
    }
}
