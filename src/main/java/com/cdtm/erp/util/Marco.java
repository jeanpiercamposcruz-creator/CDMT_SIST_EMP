package com.cdtm.erp.util;

import com.cdtm.erp.view.Ventanas;
import com.cdtm.erp.service.DatosCompartidos;
import com.cdtm.erp.service.Sincronizador;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.LayoutManager;
import javax.swing.GroupLayout;
import java.awt.Dialog;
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
import javax.swing.JPanel;
import javax.swing.WindowConstants;

/** Conecta cada formulario con la cabecera comun (logo, usuario, Menu, Salir), el estilo y los avisos de cambio. */
public final class Marco {

    private Marco() {
    }

    /** Indicador de sincronización compacto para la cabecera del menú principal (sin franja superior). */
    public static JPanel controlesSincronizacion(JFrame f) {
        return BarraSincronizacion.controlesCabecera(f, false);
    }

    /** Variante para una cabecera oscura: textos e iconos en tonos claros. */
    public static JPanel controlesSincronizacion(JFrame f, boolean oscuro) {
        return BarraSincronizacion.controlesCabecera(f, oscuro);
    }

    /** Coloca el indicador compacto justo a la izquierda del usuario en la cabecera blanca del módulo. */
    private static void integrarIndicador(JFrame f, JLabel lblLogo, JLabel lblUsuario, JButton btnMenu,
            JButton btnSalir) {
        if (lblUsuario == null || lblUsuario.getParent() == null) {
            return;
        }
        Container cab = lblUsuario.getParent();
        JPanel indicador = BarraSincronizacion.controlesCabecera(f);
        LayoutManager lm = cab.getLayout();
        if (lm instanceof GroupLayout) {
            GroupLayout gl = new GroupLayout(cab);
            cab.setLayout(gl);
            GroupLayout.SequentialGroup h = gl.createSequentialGroup().addGap(18);
            if (lblLogo != null) {
                h.addComponent(lblLogo, GroupLayout.PREFERRED_SIZE, 130, GroupLayout.PREFERRED_SIZE);
            }
            h.addGap(0, 0, Short.MAX_VALUE)
                    .addComponent(indicador, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE,
                            GroupLayout.PREFERRED_SIZE)
                    .addGap(18)
                    .addComponent(lblUsuario, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE,
                            GroupLayout.PREFERRED_SIZE)
                    .addGap(14);
            GroupLayout.ParallelGroup v = gl.createParallelGroup(GroupLayout.Alignment.CENTER);
            if (lblLogo != null) {
                v.addComponent(lblLogo, GroupLayout.PREFERRED_SIZE, 48, GroupLayout.PREFERRED_SIZE);
            }
            v.addComponent(indicador, GroupLayout.PREFERRED_SIZE, GroupLayout.DEFAULT_SIZE,
                    GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblUsuario, GroupLayout.PREFERRED_SIZE, 20, GroupLayout.PREFERRED_SIZE);
            if (btnMenu != null) {
                h.addComponent(btnMenu, GroupLayout.PREFERRED_SIZE, 104, GroupLayout.PREFERRED_SIZE).addGap(10);
                v.addComponent(btnMenu, GroupLayout.PREFERRED_SIZE, 36, GroupLayout.PREFERRED_SIZE);
            }
            if (btnSalir != null) {
                h.addComponent(btnSalir, GroupLayout.PREFERRED_SIZE, 88, GroupLayout.PREFERRED_SIZE);
                v.addComponent(btnSalir, GroupLayout.PREFERRED_SIZE, 36, GroupLayout.PREFERRED_SIZE);
            }
            h.addGap(18);
            gl.setHorizontalGroup(h);
            gl.setVerticalGroup(v);
        } else {
            cab.add(indicador, cab.getComponentZOrder(lblUsuario));
        }
        cab.revalidate();
        cab.repaint();
    }

    public static void instalar(final JFrame f, JButton btnMenu, JButton btnSalir, JLabel lblLogo,
            JLabel lblUsuario, final Runnable refrescar) {
        f.setIconImage(Estilo.iconoApp());
        Estilo.aplicar(f.getContentPane());
        if (lblUsuario != null) {
            String rol = DatosCompartidos.getRolSesion();
            lblUsuario.setText(DatosCompartidos.getEmailSesion() + " \u00b7 "
                    + (rol.length() > 3 ? rol.substring(0, 3) : rol));
        }
        final boolean esMenu = btnMenu == null;
        if (lblLogo != null) {
            lblLogo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            lblLogo.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (!esMenu) {
                        Ventanas.volverAlMenu(f);
                    }
                }
            });
        }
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
                    int r = com.cdtm.erp.ui.ModernDialog.option(f,
                            "\u00bfCerrar el sistema? Todos los cambios est\u00e1n guardados en la base de datos.", "Salir",
                            JOptionPane.YES_NO_OPTION);
                    if (r == JOptionPane.YES_OPTION) {
                        // Misma lógica que el botón Salir (Ventanas.cerrarSesion), sin volver al Login.
                        com.cdtm.erp.service.PresenciaService.getInstance().detener();
                        DatosCompartidos.cerrarSesion();
                        System.exit(0);
                    }
                } else {
                    Ventanas.volverAlMenu(f);
                }
            }

            @Override
            public void windowActivated(WindowEvent e) {
                // Al abrir o cambiar de módulo; volver de un diálogo propio no cuenta.
                if (!(e.getOppositeWindow() instanceof Dialog)) {
                    Sincronizador.sincronizar(false);
                }
            }

            @Override
            public void windowClosed(WindowEvent e) {
                DatosCompartidos.quitarOyente(oyente);
            }
        });
        if (!esMenu) {
            // El menú principal ya trae su indicador; los demás módulos lo reciben en su cabecera blanca.
            integrarIndicador(f, lblLogo, lblUsuario, btnMenu, btnSalir);
        }
        if (esMenu) {
            f.pack();
            f.setLocationRelativeTo(null);
        } else {
            PanelLateral.instalar(f);
        }
        if (refrescar != null) {
            refrescar.run();
        }
    }
}
