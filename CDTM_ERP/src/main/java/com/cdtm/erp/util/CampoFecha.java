package com.cdtm.erp.util;

import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.ParseException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import javax.swing.JFormattedTextField;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.MaskFormatter;

/** Campo de fecha con mascara dd/mm/aaaa. Vacio = sin fecha. */
public class CampoFecha extends JFormattedTextField {

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    public CampoFecha() {
        super(mascara());
        Estilo.campo(this);
        setColumns(9);
        setFocusLostBehavior(JFormattedTextField.PERSIST);
        setToolTipText("Formato dd/mm/aaaa");
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                alInicio();
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                alInicio();
            }
        });
    }

    private static MaskFormatter mascara() {
        try {
            MaskFormatter m = new MaskFormatter("##/##/####");
            m.setPlaceholderCharacter('_');
            m.setOverwriteMode(true);
            return m;
        } catch (ParseException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private void alInicio() {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                if (estaVacio()) {
                    setCaretPosition(0);
                }
            }
        });
    }

    public boolean estaVacio() {
        String t = getText();
        return t == null || t.replaceAll("[_/ ]", "").isEmpty();
    }

    /** Fecha escrita, o null si esta vacia o es invalida. */
    public LocalDate getFecha() {
        String t = getText();
        if (t == null || t.indexOf('_') >= 0) {
            return null;
        }
        try {
            return LocalDate.parse(t.trim(), FMT);
        } catch (DateTimeParseException ex) {
            return null;
        }
    }

    public void setFecha(LocalDate d) {
        try {
            setValue(d == null ? null : d.format(FMT));
        } catch (RuntimeException ex) {
            setValue(null);
        }
    }

    public void addCambioListener(final Runnable r) {
        getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                r.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                r.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                r.run();
            }
        });
    }
}
