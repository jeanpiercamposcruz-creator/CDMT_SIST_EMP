package com.cdtm.erp.util;

import com.cdtm.erp.view.Ventanas;
import com.cdtm.erp.service.DatosCompartidos;
import java.awt.Cursor;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.WindowConstants;

/** Conecta cada formulario con la cabecera comun (logo, usuario, Menu, Salir), el estilo y los avisos de cambio. */
public final class Marco {

    private Marco() {
    }

    public static void instalar(final JFrame f, JButton btnMenu, JButton btnSalir, JLabel lblLogo,
            JLabel lblUsuario, final Runnable refrescar) {
        f.setIconImage(Estilo.iconoApp());
        Estilo.aplicar(f.getContentPane());
        if (lblUsuario != null) {
            lblUsuario.setText(DatosCompartidos.getEmailSesion() + " \u00b7 ADM");
        }
        if (lblLogo != null) {
            lblLogo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            lblLogo.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    Ventanas.mostrarMenu();
                }
            });
        }
        final boolean esMenu = btnMenu == null;
        if (btnMenu != null) {
            btnMenu.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    Ventanas.volverAlMenu(f);
                }
            });
        }
        if (btnSalir != null) {
            btnSalir.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    Ventanas.cerrarSesion();
                }
            });
        }
        f.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        final Runnable oyente = new Runnable() {
            @Override
            public void run() {
                if (refrescar != null) {
                    refrescar.run();
                }
            }
        };
        DatosCompartidos.agregarOyente(oyente);
        f.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (esMenu) {
                    int r = JOptionPane.showConfirmDialog(f,
                            "\u00bfCerrar el sistema? Todos los cambios est\u00e1n guardados en la base de datos.", "Salir",
                            JOptionPane.YES_NO_OPTION);
                    if (r == JOptionPane.YES_OPTION) {
                        System.exit(0);
                    }
                } else {
                    Ventanas.volverAlMenu(f);
                }
            }

            @Override
            public void windowClosed(WindowEvent e) {
                DatosCompartidos.quitarOyente(oyente);
            }
        });
        if (!esMenu) {
            PanelLateral.instalar(f);
        }
        if (refrescar != null) {
            refrescar.run();
        }
    }
}
