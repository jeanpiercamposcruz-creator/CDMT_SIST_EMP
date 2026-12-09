package com.cdtm.erp.view.components;

import com.cdtm.erp.service.NotificacionPadresService;
import com.cdtm.erp.service.PdfDocumentService;
import com.cdtm.erp.util.Contactos;
import com.cdtm.erp.util.Tema;
import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Locale;
import java.util.function.Supplier;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Barra de acciones unificada de todos los visores de documentos del ERP (Carnet QR, Ficha de Matrícula, Recibo,
 * Contrato y Boleta): Abrir PDF, Imprimir, Guardar PDF/PNG, Enviar por correo, Enviar por WhatsApp y Cerrar.
 * "Enviar por correo" se habilita sola si hay un correo válido y "Enviar por WhatsApp" si hay un celular válido;
 * ambos datos se pueden corregir en los campos de contacto de la barra.
 */
public final class BarraAccionesDocumento extends JPanel {

    /** Genera el contenido del documento (PDF) en el momento de usarlo. */
    @FunctionalInterface
    public interface FuentePdf {

        byte[] generar() throws IOException;
    }

    /** Envía el documento por correo; se ejecuta fuera del hilo de Swing. */
    @FunctionalInterface
    public interface EnvioCorreo {

        void enviar(String destino, byte[] pdf, String nombreAdjunto) throws Exception;
    }

    private final java.awt.Window dueno;
    private final String etiqueta;
    private final String nombreBase;
    private final FuentePdf fuentePdf;
    private final JButton btnCorreo = Tema.botonContorno("Enviar por correo", Tema.TEXTO_AZUL);
    private final JButton btnWhatsApp = Tema.botonContorno("Enviar por WhatsApp", Tema.VERDE);
    private final JTextField txtCorreo = new JTextField(18);
    private final JTextField txtCelular = new JTextField(9);
    private Supplier<String> sufijo = () -> "";
    private Supplier<BufferedImage> fuentePng;
    private EnvioCorreo envioCorreo;
    private String textoWhatsApp = "";

    /**
     * @param etiqueta   nombre corto del documento ("carnet", "recibo"...) para los mensajes
     * @param nombreBase nombre de archivo sin extensión
     */
    public BarraAccionesDocumento(java.awt.Window dueno, String etiqueta, String nombreBase, FuentePdf fuentePdf) {
        super(new BorderLayout());
        this.dueno = dueno;
        this.etiqueta = etiqueta;
        this.nombreBase = nombreBase;
        this.fuentePdf = fuentePdf;
        setOpaque(false);
    }

    /** Muestra "Guardar PNG" con la imagen del documento (carnet). */
    public BarraAccionesDocumento conImagen(Supplier<BufferedImage> png) {
        this.fuentePng = png;
        return this;
    }

    /** Sufijo del nombre de archivo según el formato elegido (p. ej. "_ticket"). */
    public BarraAccionesDocumento conSufijo(Supplier<String> sufijo) {
        this.sufijo = sufijo;
        return this;
    }

    /** Contacto del destinatario y mensaje institucional de WhatsApp. Debe llamarse antes de {@link #construir}. */
    public BarraAccionesDocumento conEnvio(String correo, String celular, String textoWhatsApp, EnvioCorreo envio) {
        txtCorreo.setText(correo == null ? "" : correo.trim());
        txtCelular.setText(Contactos.celular(celular));
        this.textoWhatsApp = textoWhatsApp == null ? "" : textoWhatsApp;
        this.envioCorreo = envio;
        return this;
    }

    /** Arma la barra; {@code alCerrar} se ejecuta al pulsar Cerrar. */
    public BarraAccionesDocumento construir(Runnable alCerrar) {
        JButton btnAbrir = Tema.botonRelleno("Abrir PDF", Tema.VERDE);
        JButton btnImprimir = Tema.botonContorno("Imprimir", Tema.VERDE);
        JButton btnGuardar = Tema.botonContorno("Guardar PDF", Tema.DORADO_OSC);
        JButton btnPng = Tema.botonContorno("Guardar PNG", Tema.DORADO_OSC);
        JButton btnCerrar = Tema.botonContorno("Cerrar", Tema.TEXTO);
        btnAbrir.setName("btnAbrirPdf");
        btnCorreo.setName("btnEnviarCorreo");
        btnWhatsApp.setName("btnEnviarWhatsApp");
        btnAbrir.addActionListener(e -> abrir(false));
        btnImprimir.addActionListener(e -> abrir(true));
        btnGuardar.addActionListener(e -> guardar(false));
        btnPng.addActionListener(e -> guardar(true));
        btnCorreo.addActionListener(e -> enviarCorreo());
        btnWhatsApp.addActionListener(e -> enviarWhatsApp());
        btnCerrar.addActionListener(e -> alCerrar.run());

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 10));
        botones.setOpaque(false);
        botones.add(btnAbrir);
        botones.add(btnImprimir);
        botones.add(btnGuardar);
        if (fuentePng != null) {
            botones.add(btnPng);
        }
        botones.add(btnCorreo);
        botones.add(btnWhatsApp);
        botones.add(btnCerrar);
        add(botones, BorderLayout.SOUTH);

        if (envioCorreo != null) {
            JPanel contacto = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
            contacto.setOpaque(false);
            contacto.add(new JLabel("Correo:"));
            contacto.add(txtCorreo);
            contacto.add(new JLabel("WhatsApp:"));
            contacto.add(txtCelular);
            add(contacto, BorderLayout.NORTH);
            DocumentListener dl = new DocumentListener() {
                @Override
                public void insertUpdate(DocumentEvent e) {
                    refrescar();
                }

                @Override
                public void removeUpdate(DocumentEvent e) {
                    refrescar();
                }

                @Override
                public void changedUpdate(DocumentEvent e) {
                    refrescar();
                }
            };
            txtCorreo.getDocument().addDocumentListener(dl);
            txtCelular.getDocument().addDocumentListener(dl);
        }
        refrescar();
        return this;
    }

    /** Habilita o deshabilita los envíos según haya correo y celular válidos. */
    private void refrescar() {
        boolean correo = envioCorreo != null && Contactos.correoValido(txtCorreo.getText());
        btnCorreo.setEnabled(correo);
        btnCorreo.setToolTipText(correo ? "Enviar a " + txtCorreo.getText().trim() + " con el PDF adjunto"
                : "No hay un correo electr\u00f3nico v\u00e1lido registrado");
        boolean wa = envioCorreo != null && Contactos.celularValido(txtCelular.getText());
        btnWhatsApp.setEnabled(wa);
        btnWhatsApp.setToolTipText(wa ? "Guardar el PDF y abrir WhatsApp (wa.me/51"
                + Contactos.celular(txtCelular.getText()) + ")" : "No hay un celular v\u00e1lido registrado");
    }

    public boolean correoHabilitado() {
        return btnCorreo.isEnabled();
    }

    public boolean whatsAppHabilitado() {
        return btnWhatsApp.isEnabled();
    }

    // ------------------------------------------------------------------ acciones

    private String nombreArchivo() {
        return nombreBase.replaceAll("[^A-Za-z0-9_-]", "_") + sufijo.get();
    }

    private void error(String mensaje) {
        com.cdtm.erp.ui.ModernDialog.message(this, mensaje, "Documento", JOptionPane.ERROR_MESSAGE);
    }

    private void abrir(boolean imprimir) {
        try {
            File f = PdfDocumentService.guardarTemporal(fuentePdf.generar(), nombreArchivo());
            if (imprimir) {
                try {
                    com.cdtm.erp.util.Archivos.imprimir(f);
                    return;
                } catch (IOException ex) {
                    // sin programa de impresi\u00f3n asociado: se abre para imprimir desde el visor
                }
            }
            com.cdtm.erp.util.Archivos.abrir(f);
        } catch (IOException ex) {
            com.cdtm.erp.ui.ModernDialog.error(this, "Documento", "No se pudo generar o abrir el " + etiqueta
                    + ":\n" + ex.getMessage() + "\nUsa \"Guardar PDF\".");
        }
    }

    private void guardar(boolean png) {
        String ext = png ? "png" : "pdf";
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle(png ? "Guardar imagen PNG" : "Guardar documento PDF");
        fc.setFileFilter(new FileNameExtensionFilter(png ? "Imagen PNG (*.png)" : "Documento PDF (*.pdf)", ext));
        fc.setSelectedFile(new File(nombreArchivo() + "." + ext));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File destino = fc.getSelectedFile();
        if (!destino.getName().toLowerCase(Locale.ROOT).endsWith("." + ext)) {
            destino = new File(destino.getParentFile(), destino.getName() + "." + ext);
        }
        if (destino.exists() && com.cdtm.erp.ui.ModernDialog.option(this, "El archivo ya existe. \u00bfReemplazarlo?",
                "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (png) {
                ImageIO.write(fuentePng.get(), "png", destino);
            } else {
                PdfDocumentService.guardar(fuentePdf.generar(), destino);
            }
            com.cdtm.erp.ui.ModernDialog.message(this, "Archivo guardado:\n" + destino.getAbsolutePath(), "Documento",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            error("No se pudo guardar el archivo:\n" + ex.getMessage());
        }
    }

    private void enviarCorreo() {
        final String destino = txtCorreo.getText().trim();
        if (com.cdtm.erp.ui.ModernDialog.option(this, "Se enviar\u00e1 el " + etiqueta + " en PDF adjunto a:\n" + destino
                + "\n\n\u00bfEnviar?", "Enviar " + etiqueta + " por correo", JOptionPane.YES_NO_OPTION)
                != JOptionPane.YES_OPTION) {
            return;
        }
        final byte[] adjunto;
        try {
            adjunto = fuentePdf.generar();
        } catch (IOException ex) {
            error("No se pudo generar el PDF:\n" + ex.getMessage());
            return;
        }
        final String nombreAdjunto = nombreArchivo() + ".pdf";
        btnCorreo.setEnabled(false);
        btnCorreo.setText("Enviando\u2026");
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                envioCorreo.enviar(destino, adjunto, nombreAdjunto);
                return null;
            }

            @Override
            protected void done() {
                btnCorreo.setText("Enviar por correo");
                refrescar();
                try {
                    get();
                    com.cdtm.erp.ui.ModernDialog.message(BarraAccionesDocumento.this, "Enviado a " + destino + ".",
                            "Enviar " + etiqueta + " por correo", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() == null ? ex : ex.getCause();
                    error("No se pudo enviar el correo:\n" + causa.getMessage());
                }
            }
        }.execute();
    }

    /**
     * Guarda el PDF en Documentos/CDTM_Documentos (para adjuntarlo f\u00e1cilmente), copia la ruta al portapapeles,
     * ofrece abrir la carpeta y abre {@code wa.me/51<celular>} con el mensaje institucional.
     */
    private void enviarWhatsApp() {
        String celular = Contactos.celular(txtCelular.getText());
        try {
            File carpeta = new File(new File(System.getProperty("user.home"), "Documents"), "CDTM_Documentos");
            if (!new File(System.getProperty("user.home"), "Documents").isDirectory()) {
                carpeta = new File(new File(System.getProperty("user.home"), "Documentos"), "CDTM_Documentos");
            }
            Files.createDirectories(carpeta.toPath());
            File archivo = new File(carpeta, nombreArchivo() + ".pdf");
            PdfDocumentService.guardar(fuentePdf.generar(), archivo);
            Toolkit.getDefaultToolkit().getSystemClipboard()
                    .setContents(new StringSelection(archivo.getAbsolutePath()), null);
            int op = com.cdtm.erp.ui.ModernDialog.options(this, "Enviar por WhatsApp",
                    "El PDF se guard\u00f3 en:\n" + archivo.getAbsolutePath()
                    + "\n\n(La ruta ya est\u00e1 copiada.) Se abrir\u00e1 WhatsApp con el mensaje listo; "
                    + "arrastra o adjunta el archivo.",
                    "Abrir carpeta y WhatsApp", "Solo WhatsApp", "Cancelar");
            if (op != 0 && op != 1) {
                return; // Cancelar o cerrar
            }
            NotificacionPadresService.abrirWhatsApp(celular, textoWhatsApp);
            if (op == 0) {
                new ProcessBuilder("explorer.exe", "/select,", archivo.getAbsolutePath()).start();
            }
        } catch (Exception ex) {
            error("No se pudo preparar el env\u00edo por WhatsApp:\n" + ex.getMessage());
        }
    }
}
