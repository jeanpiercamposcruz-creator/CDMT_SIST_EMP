package com.cdtm.erp.view;

import com.cdtm.erp.dao.ReglaUsuarioException;
import com.cdtm.erp.util.Estilo;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.sql.SQLException;
import javax.swing.JComponent;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/** Formulario pequeño de las pantallas de cuentas: se mantiene abierto mientras haya errores. */
final class FormularioCuenta {

    /** Guarda lo escrito en el formulario; lanza la excepción si no se puede. */
    interface Guardado {
        void guardar() throws SQLException;
    }

    private final JPanel panel = new JPanel(new GridLayout(0, 1, 0, 4));

    FormularioCuenta campo(String etiqueta, JComponent componente) {
        panel.add(Estilo.etiqueta(etiqueta));
        componente.setPreferredSize(new Dimension(320, 32));
        panel.add(componente);
        return this;
    }

    /** @return {@code true} si se guardó; {@code false} si el usuario canceló. */
    boolean mostrar(Component padre, String titulo, Guardado guardado) {
        Estilo.aplicar(panel);
        while (com.cdtm.erp.ui.ModernDialog.option(padre, panel, titulo, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                guardado.guardar();
                return true;
            } catch (SQLException ex) {
                avisarError(padre, ex);
            }
        }
        return false;
    }

    static void avisarError(Component padre, SQLException ex) {
        String mensaje = ex.getMessage();
        if (!(ex instanceof ReglaUsuarioException)) {
            ex.printStackTrace();
            mensaje = "No se pudo completar la operación en la base de datos:\n" + mensaje;
        }
        com.cdtm.erp.ui.ModernDialog.message(padre, mensaje, "Usuarios", JOptionPane.WARNING_MESSAGE);
    }
}
