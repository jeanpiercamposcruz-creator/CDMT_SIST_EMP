package com.cdtm.erp.view;

import com.cdtm.erp.model.Alumno;
import com.cdtm.erp.model.Personal;
import com.cdtm.erp.service.CarnetQrService;
import com.cdtm.erp.util.Tema;
import com.cdtm.erp.view.components.BarraAccionesDocumento;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Window;
import java.awt.image.BufferedImage;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Cuadro del Carnet QR de un alumno: vista previa de la tarjeta (CR80) y acciones para abrirla o imprimirla en
 * PDF, guardarla (PDF o PNG) y enviarla por correo al apoderado. Lo abren Matrícula y el Directorio de Alumnos con
 * el botón píldora {@link #boton()}.
 *
 * <p>Formulario de NetBeans (JDialog Form): el diseño vive en {@code CarnetQrDialog.form} y se ve en la pestaña
 * <b>Design</b>; {@code initComponents()} es el código generado a partir de él y no se edita a mano. La vista previa
 * sale en blanco en Design porque el carnet se dibuja al vuelo con los datos del alumno, y la barra de acciones se
 * arma en {@link com.cdtm.erp.view.components.BarraAccionesDocumento}: el diseño sólo le reserva el hueco.
 */
public final class CarnetQrDialog extends JDialog {

    private static final int ANCHO_VISTA = 520;

    private final Alumno alumno;

    private CarnetQrDialog(Window padre, Alumno alumno) {
        super(padre, "Carnet QR \u2014 " + alumno.getId(), ModalityType.APPLICATION_MODAL);
        this.alumno = alumno;
        initComponents();
        // Detalles que el diseñador no puede representar: el carnet se dibuja al vuelo con los datos del alumno.
        setTitle("Carnet QR \u2014 " + alumno.getId());
        getContentPane().setBackground(Tema.FONDO_LIENZO);
        BufferedImage carnet = CarnetQrService.generarCarnetPng(alumno);
        int alto = Math.round(ANCHO_VISTA * (float) carnet.getHeight() / carnet.getWidth());
        vista.setIcon(new ImageIcon(com.cdtm.erp.util.Estilo.escalar(carnet, ANCHO_VISTA, alto)));
        // El 560x360 del diseño es sólo para ver el hueco en Design: manda el tamaño de la imagen.
        vista.setPreferredSize(null);
        pie.setText(alumno.getNombreCompleto() + "  \u00b7  QR: " + CarnetQrService.contenidoQr(alumno));

        String nombre = alumno.getNombreCompleto();
        String texto = "*ACADEMIA \"MADRID TRUJILLO\"*\n\n*Carnet digital de " + nombre + "*\nC\u00f3digo: "
                + alumno.getId() + "\n\nAdjuntamos el carnet con su c\u00f3digo QR para registrar la asistencia "
                + "en cada entrenamiento.";
        JPanel sur = new BarraAccionesDocumento(this, "carnet", "Carnet_" + alumno.getId(),
                () -> CarnetQrService.generarCarnetPdf(alumno))
                .conImagen(() -> CarnetQrService.generarCarnetPng(alumno))
                .conEnvio(alumno.getCorreo(), alumno.getCelular(), texto,
                        (destino, pdf, nombreAdjunto) -> CarnetQrService.enviarPorCorreo(alumno, destino))
                .construir(this::dispose);
        sur.setBorder(BorderFactory.createEmptyBorder(0, 10, 6, 10));
        pnlAcciones.add(sur, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(padre);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pie = new javax.swing.JLabel();
        vista = new javax.swing.JLabel();
        pnlAcciones = new javax.swing.JPanel();

        setTitle("Carnet QR");
        setResizable(false);
        getContentPane().setLayout(new java.awt.BorderLayout(0, 8));

        pie.setForeground(new java.awt.Color(107, 111, 99));
        pie.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        pie.setText("Nombre del alumno  ·  QR: CDMT-ALU-000");
        pie.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 20, 0, 20));
        getContentPane().add(pie, java.awt.BorderLayout.NORTH);

        vista.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        vista.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createEmptyBorder(18, 20, 4, 20), javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 221, 210))));
        vista.setPreferredSize(new java.awt.Dimension(560, 360));
        getContentPane().add(vista, java.awt.BorderLayout.CENTER);

        pnlAcciones.setOpaque(false);
        pnlAcciones.setLayout(new java.awt.BorderLayout());
        getContentPane().add(pnlAcciones, java.awt.BorderLayout.SOUTH);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    /** Abre el cuadro del carnet del alumno; avisa si no hay alumno o le falta el c\u00f3digo. */
    public static void abrir(Window padre, Alumno alumno) {
        if (alumno == null || alumno.getId() == null || alumno.getId().trim().isEmpty()) {
            com.cdtm.erp.ui.ModernDialog.message(padre, "Selecciona un alumno con matr\u00edcula guardada.", "Carnet QR",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        new CarnetQrDialog(padre, alumno).setVisible(true);
    }

    /** Fotocheck del colaborador: vista previa del QR y acciones para abrirlo, imprimirlo o guardarlo. */
    public static void abrirFotocheck(Window padre, Personal p) {
        JDialog d = new JDialog(padre, "Fotocheck QR \u2014 " + p.getId(), ModalityType.APPLICATION_MODAL);
        d.getContentPane().setBackground(Tema.FONDO_LIENZO);
        d.setLayout(new BorderLayout(0, 8));
        BufferedImage tarjeta = CarnetQrService.generarFotocheckPng(p);
        int alto = Math.round(ANCHO_VISTA * (float) tarjeta.getHeight() / tarjeta.getWidth());
        JLabel vista = new JLabel(new ImageIcon(com.cdtm.erp.util.Estilo.escalar(tarjeta, ANCHO_VISTA, alto)),
                SwingConstants.CENTER);
        vista.setBorder(BorderFactory.createEmptyBorder(18, 20, 4, 20));
        d.add(vista, BorderLayout.CENTER);
        JPanel sur = new BarraAccionesDocumento(d, "fotocheck", "Fotocheck_" + p.getId(),
                () -> CarnetQrService.generarFotocheckPdf(p))
                .conImagen(() -> CarnetQrService.generarFotocheckPng(p))
                .construir(d::dispose);
        sur.setBorder(BorderFactory.createEmptyBorder(0, 10, 6, 10));
        d.add(sur, BorderLayout.SOUTH);
        d.pack();
        d.setResizable(false);
        d.setLocationRelativeTo(padre);
        d.setVisible(true);
    }

    /** Bot\u00f3n compacto estilo p\u00edldora "Carnet QR" para las barras de acciones. */
    public static JButton boton() {
        JButton b = Tema.botonContorno("Generar carnet", Tema.VERDE);
        b.putClientProperty("cdtm.pildora", Boolean.TRUE);
        b.setName("btnCarnetQr");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setToolTipText("Carnet digital con c\u00f3digo QR: abrir, imprimir o enviar al apoderado");
        b.setMargin(new java.awt.Insets(2, 14, 2, 14));
        b.setPreferredSize(new Dimension(b.getPreferredSize().width + 6, 30));
        return b;
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel pie;
    private javax.swing.JPanel pnlAcciones;
    private javax.swing.JLabel vista;
    // End of variables declaration//GEN-END:variables
}
