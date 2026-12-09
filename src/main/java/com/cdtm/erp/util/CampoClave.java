package com.cdtm.erp.util;

import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JPasswordField;
import javax.swing.SwingUtilities;
import javax.swing.ToolTipManager;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Campo de contraseña que dibuja el ojo de mostrar/ocultar dentro de sí mismo.
 *
 * Se pinta en {@link #paintComponent(Graphics)}, junto con el texto, para que el parpadeo
 * del cursor y cualquier repintado del campo no lo tapen. El ojo solo aparece cuando hay
 * al menos un carácter escrito y desaparece al borrar todo el contenido.
 */
public class CampoClave extends JPasswordField {

    private static final int TAM_ICONO = 24;
    private static final int MARGEN_ICONO = 6;
    private static final int ESPACIO_DERECHO = 28;

    private final Icon ojoAbierto = new OjoIcon(true);
    private final Icon ojoCerrado = new OjoIcon(false);
    private final char ecoOriginal;
    private boolean claveVisible;

    public CampoClave() {
        ecoOriginal = getEchoChar();
        ToolTipManager.sharedInstance().registerComponent(this);

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e) && hayTexto() && zonaOjo().contains(e.getPoint())) {
                    alternarClave();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setCursor(Cursor.getDefaultCursor());
            }
        });

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                boolean sobreOjo = hayTexto() && zonaOjo().contains(e.getPoint());
                setCursor(Cursor.getPredefinedCursor(
                        sobreOjo ? Cursor.HAND_CURSOR : Cursor.TEXT_CURSOR));
            }
        });

        getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                actualizarEstado();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                actualizarEstado();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                actualizarEstado();
            }
        });
    }

    /**
     * Cualquier borde que se asigne (el del Look and Feel o el de {@code Estilo.aplicar}) se envuelve
     * reservando el espacio de la derecha, para que el texto no quede debajo del ojo.
     */
    @Override
    public void setBorder(Border borde) {
        super.setBorder(borde instanceof BordeConOjo ? borde : new BordeConOjo(borde));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (!hayTexto()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            Icon icono = claveVisible ? ojoAbierto : ojoCerrado;
            int x = getWidth() - TAM_ICONO - MARGEN_ICONO;
            int y = (getHeight() - TAM_ICONO) / 2;
            icono.paintIcon(this, g2, x, y);
        } finally {
            g2.dispose();
        }
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        if (hayTexto() && zonaOjo().contains(e.getPoint())) {
            return claveVisible ? "Ocultar contraseña" : "Mostrar contraseña";
        }
        return null;
    }

    private void alternarClave() {
        claveVisible = !claveVisible;
        setEchoChar(claveVisible ? (char) 0 : ecoOriginal);
        repaint();
    }

    /** Al borrar todo el contenido vuelve a ocultar la contraseña y desaparece el ojo. */
    private void actualizarEstado() {
        if (!hayTexto() && claveVisible) {
            claveVisible = false;
            setEchoChar(ecoOriginal);
        }
        repaint();
    }

    private boolean hayTexto() {
        return getDocument().getLength() > 0;
    }

    private Rectangle zonaOjo() {
        int x = Math.max(0, getWidth() - TAM_ICONO - 2 * MARGEN_ICONO);
        return new Rectangle(x, 0, getWidth() - x, getHeight());
    }

    /** Borde original más el hueco del ojo; su tipo propio evita reservarlo dos veces. */
    private static final class BordeConOjo extends CompoundBorder {

        BordeConOjo(Border original) {
            super(original, BorderFactory.createEmptyBorder(0, 0, 0, ESPACIO_DERECHO));
        }
    }
}
