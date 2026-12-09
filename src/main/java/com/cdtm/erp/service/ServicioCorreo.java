package com.cdtm.erp.service;

import com.cdtm.erp.config.ConexionDB;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.activation.DataHandler;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import jakarta.mail.util.ByteArrayDataSource;
import java.net.InetAddress;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Properties;

/**
 * Envío de correo por SMTP. Las credenciales salen de {@code config.properties}
 * ({@code smtp.host}, {@code smtp.port}, {@code smtp.user}, {@code smtp.pass}, {@code smtp.from}).
 */
public final class ServicioCorreo {

    private static final String HOST_GMAIL = "smtp.gmail.com";

    final String host;
    final String puerto;
    final String usuario;
    final String clave;
    final String remitente;
    /** Buzón real donde llegan códigos de recuperación y alertas ({@code smtp.recovery.to}, o {@code smtp.user}). */
    final String destinoInstitucional;

    ServicioCorreo(Properties p) {
        host = valor(p, "smtp.host", HOST_GMAIL);
        puerto = valor(p, "smtp.port", "587");
        usuario = valor(p, "smtp.user", "");
        String pass = valor(p, "smtp.pass", "");
        // Google muestra la contraseña de aplicación en bloques de 4 separados por espacios.
        clave = HOST_GMAIL.equalsIgnoreCase(host) ? pass.replace(" ", "") : pass;
        remitente = valor(p, "smtp.from", usuario);
        destinoInstitucional = valor(p, "smtp.recovery.to", usuario);
    }

    private static String valor(Properties p, String nombre, String porDefecto) {
        String v = p.getProperty(nombre, "").trim();
        return v.isEmpty() ? porDefecto : v;
    }

    public static ServicioCorreo desdeConfiguracion() throws SQLException {
        Properties p = new Properties();
        for (String nombre : new String[]{"smtp.host", "smtp.port", "smtp.user", "smtp.pass", "smtp.from", "smtp.recovery.to"}) {
            p.setProperty(nombre, ConexionDB.propiedad(nombre));
        }
        return new ServicioCorreo(p);
    }

    /** Solo hay envío si están el usuario y la contraseña SMTP. */
    public boolean estaConfigurado() {
        return !usuario.isEmpty() && !clave.isEmpty();
    }

    /** Buzón real institucional (vacío si no hay ninguno configurado). */
    public String getDestinoInstitucional() {
        return destinoInstitucional;
    }

    /** Buzón institucional con la parte local oculta, p. ej. {@code cd***@gmail.com}. */
    public String destinoEnmascarado() {
        return enmascarar(destinoInstitucional);
    }

    /** Oculta la parte local de un correo dejando solo sus dos primeras letras. */
    public static String enmascarar(String correo) {
        if (correo == null) {
            return "";
        }
        int arroba = correo.indexOf('@');
        if (arroba < 0) {
            return correo.isEmpty() ? "" : "***";
        }
        String local = correo.substring(0, arroba);
        String visible = local.substring(0, Math.min(2, local.length()));
        return visible + "***" + correo.substring(arroba);
    }

    /**
     * Envía en silencio una alerta de seguridad al buzón institucional. Bloquea hasta terminar:
     * llamar fuera del hilo de Swing.
     *
     * @return {@code true} si se envió; {@code false} si SMTP no está configurado.
     */
    public boolean enviarAlertaSeguridad(String usuarioIntentado, int intentosFallidos)
            throws MessagingException {
        if (!estaConfigurado() || destinoInstitucional.isEmpty()) {
            return false;
        }
        String equipo;
        try {
            equipo = InetAddress.getLocalHost().getHostName();
        } catch (java.io.IOException | RuntimeException ex) {
            equipo = "desconocido";
        }
        enviarHtml(destinoInstitucional, "Alerta de seguridad · intentos fallidos de acceso · CDTM ERP",
                EmailTemplateService.alertaSeguridad(usuarioIntentado, intentosFallidos,
                        LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")), equipo,
                        System.getProperty("user.name", "desconocido")));
        return true;
    }

    /** Envía un correo de texto. Bloquea hasta terminar: llamar fuera del hilo de Swing. */
    public void enviar(String destinatario, String asunto, String cuerpo) throws MessagingException {
        MimeMessage mensaje = nuevoMensaje(destinatario, asunto);
        mensaje.setText(cuerpo, "UTF-8");
        transmitir(mensaje);
    }

    /**
     * Envía un correo HTML con el escudo del club incrustado ({@code cid:logo_cdmt}). Bloquea hasta terminar:
     * llamar fuera del hilo de Swing.
     */
    public void enviarHtml(String destinatario, String asunto, String html) throws MessagingException {
        MimeMessage mensaje = nuevoMensaje(destinatario, asunto);
        MimeMultipart relacionado = new MimeMultipart("related");
        MimeBodyPart cuerpo = new MimeBodyPart();
        cuerpo.setContent(html, "text/html; charset=UTF-8");
        relacionado.addBodyPart(cuerpo);
        byte[] logo = EmailTemplateService.logo();
        if (logo != null) {
            MimeBodyPart imagen = new MimeBodyPart();
            imagen.setDataHandler(new DataHandler(new ByteArrayDataSource(logo, "image/png")));
            imagen.setContentID("<" + EmailTemplateService.CID_LOGO + ">");
            imagen.setDisposition(MimeBodyPart.INLINE);
            imagen.setFileName("logo_cdmt.png");
            relacionado.addBodyPart(imagen);
        }
        mensaje.setContent(relacionado);
        transmitir(mensaje);
    }

    /**
     * Envía un correo HTML con el escudo incrustado y un archivo adjunto (PDF, etc.). Bloquea hasta terminar:
     * llamar fuera del hilo de Swing.
     */
    public void enviarConAdjunto(String destinatario, String asunto, String html, String nombreAdjunto,
            byte[] adjunto) throws MessagingException {
        MimeMessage mensaje = nuevoMensaje(destinatario, asunto);
        MimeMultipart relacionado = new MimeMultipart("related");
        MimeBodyPart cuerpo = new MimeBodyPart();
        cuerpo.setContent(html, "text/html; charset=UTF-8");
        relacionado.addBodyPart(cuerpo);
        byte[] logo = EmailTemplateService.logo();
        if (logo != null) {
            MimeBodyPart imagen = new MimeBodyPart();
            imagen.setDataHandler(new DataHandler(new ByteArrayDataSource(logo, "image/png")));
            imagen.setContentID("<" + EmailTemplateService.CID_LOGO + ">");
            imagen.setDisposition(MimeBodyPart.INLINE);
            imagen.setFileName("logo_cdmt.png");
            relacionado.addBodyPart(imagen);
        }
        MimeBodyPart contenido = new MimeBodyPart();
        contenido.setContent(relacionado);
        MimeBodyPart archivo = new MimeBodyPart();
        archivo.setDataHandler(new DataHandler(new ByteArrayDataSource(adjunto, "application/pdf")));
        archivo.setFileName(nombreAdjunto);
        archivo.setDisposition(MimeBodyPart.ATTACHMENT);
        MimeMultipart mixto = new MimeMultipart("mixed");
        mixto.addBodyPart(contenido);
        mixto.addBodyPart(archivo);
        mensaje.setContent(mixto);
        transmitir(mensaje);
    }

    private MimeMessage nuevoMensaje(String destinatario, String asunto) throws MessagingException {
        Session sesion = Session.getInstance(ajustesSmtp());
        MimeMessage mensaje = new MimeMessage(sesion);
        mensaje.setFrom(new InternetAddress(remitente));
        mensaje.setRecipient(Message.RecipientType.TO, new InternetAddress(destinatario, true));
        mensaje.setSubject(asunto, "UTF-8");
        return mensaje;
    }

    private Properties ajustesSmtp() throws MessagingException {
        int numeroPuerto = numeroPuerto();
        Properties ajustes = new Properties();
        ajustes.put("mail.smtp.auth", "true");
        // La contraseña nunca viaja sin cifrar: TLS directo en 465, STARTTLS obligatorio en el resto.
        if (numeroPuerto == 465) {
            ajustes.put("mail.smtp.ssl.enable", "true");
        } else {
            ajustes.put("mail.smtp.starttls.enable", "true");
            ajustes.put("mail.smtp.starttls.required", "true");
        }
        ajustes.put("mail.smtp.ssl.checkserveridentity", "true");
        ajustes.put("mail.smtp.connectiontimeout", "10000");
        ajustes.put("mail.smtp.timeout", "15000");
        ajustes.put("mail.smtp.writetimeout", "15000");
        return ajustes;
    }

    private int numeroPuerto() throws MessagingException {
        try {
            return Integer.parseInt(puerto);
        } catch (NumberFormatException ex) {
            throw new MessagingException("smtp.port no es un número: " + puerto);
        }
    }

    private void transmitir(MimeMessage mensaje) throws MessagingException {
        mensaje.saveChanges();
        Session sesion = Session.getInstance(ajustesSmtp());
        try (Transport transporte = sesion.getTransport("smtp")) {
            transporte.connect(host, numeroPuerto(), usuario, clave);
            transporte.sendMessage(mensaje, mensaje.getAllRecipients());
        }
    }
}
