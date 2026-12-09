package com.cdtm.erp.service;

import java.io.IOException;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Plantillas HTML de los correos del ERP: tarjeta centrada minimalista (estilo Google) con el escudo del club
 * incrustado por {@code Content-ID} ({@code cid:logo_cdmt}). Solo construye texto; el envío es de
 * {@link ServicioCorreo#enviarHtml}. Todo dato dinámico se escapa antes de entrar al HTML.
 */
public final class EmailTemplateService {

    /** Content-ID del escudo; el HTML lo referencia como {@code cid:logo_cdmt}. */
    public static final String CID_LOGO = "logo_cdmt";
    private static final String RECURSO_LOGO = "/recursos/logo_cabecera.png";
    private static final String VERDE = "#1B6535";
    private static final String AMBAR = "#B06000";
    private static final String ROJO = "#B3261E";
    private static final String PIE = "Mensaje automático del Sistema de Gestión · Consorcio Deportivo Madrid Trujillo";

    /** Color de la píldora destacada. */
    public enum Tono {
        INSTITUCIONAL(VERDE, "#E6F4EA"),
        ADVERTENCIA(AMBAR, "#FEF7E0"),
        ALERTA(ROJO, "#FCE8E6");

        final String texto;
        final String fondo;

        Tono(String texto, String fondo) {
            this.texto = texto;
            this.fondo = fondo;
        }
    }

    private EmailTemplateService() {
    }

    /** Bytes PNG del escudo, o {@code null} si el recurso no está en el classpath. */
    public static byte[] logo() {
        try (InputStream in = EmailTemplateService.class.getResourceAsStream(RECURSO_LOGO)) {
            return in == null ? null : in.readAllBytes();
        } catch (IOException ex) {
            return null;
        }
    }

    /**
     * Arma la tarjeta.
     *
     * @param titulo    título principal (22 px)
     * @param subtitulo píldora/etiqueta bajo el título (destinatario o categoría); puede ser vacío
     * @param mensaje   texto claro y empático sobre la ficha; puede ser vacío
     * @param ficha     filas etiqueta → valor de la ficha estructurada; puede ser vacío o nulo
     * @param destacado texto de la píldora grande (código, monto, estado); puede ser vacío
     * @param tono      color de la píldora destacada
     */
    public static String construir(String titulo, String subtitulo, String mensaje, Map<String, String> ficha,
            String destacado, Tono tono) {
        StringBuilder h = new StringBuilder(4096);
        h.append("<!DOCTYPE html><html lang=\"es\"><head><meta charset=\"UTF-8\">")
                .append("<meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"></head>")
                .append("<body style=\"margin:0;padding:0;background:#f6f8fa;\">")
                .append("<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" border=\"0\" ")
                .append("style=\"background:#f6f8fa;padding:24px 12px;\"><tr><td align=\"center\">")
                .append("<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" border=\"0\" ")
                .append("style=\"max-width:520px;background:#ffffff;border:1px solid #dadce0;border-radius:16px;")
                .append("font-family:'Segoe UI',Roboto,Arial,sans-serif;\"><tr><td align=\"center\" ")
                .append("style=\"padding:36px 32px;font-family:'Segoe UI',Roboto,Arial,sans-serif;\">");

        h.append("<img src=\"cid:").append(CID_LOGO).append("\" alt=\"Consorcio Deportivo Madrid Trujillo\" ")
                .append("width=\"160\" style=\"display:block;margin:0 auto 20px;max-width:160px;height:auto;border:0;\">");
        h.append("<div style=\"font-size:22px;line-height:28px;color:#202124;font-weight:500;text-align:center;")
                .append("margin:0 0 12px;\">").append(esc(titulo)).append("</div>");
        if (!vacio(subtitulo)) {
            h.append("<div style=\"display:inline-block;font-size:13px;color:#3c4043;background:#f1f3f4;")
                    .append("border-radius:999px;padding:5px 14px;margin:0 0 4px;\">").append(esc(subtitulo))
                    .append("</div>");
        }
        h.append("<hr style=\"border:0;border-top:1px solid #e8eaed;margin:22px 0;\">");

        if (!vacio(mensaje)) {
            h.append("<div style=\"font-size:15px;line-height:23px;color:#3c4043;text-align:center;margin:0 0 20px;\">")
                    .append(esc(mensaje).replace("\n", "<br>")).append("</div>");
        }
        if (ficha != null && !ficha.isEmpty()) {
            h.append("<table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" border=\"0\" ")
                    .append("style=\"background:#f8f9fa;border:1px solid #e8eaed;border-radius:12px;margin:0 0 20px;\">");
            for (Map.Entry<String, String> e : ficha.entrySet()) {
                h.append("<tr><td style=\"padding:9px 16px;font-size:13px;color:#5f6368;width:34%;vertical-align:top;")
                        .append("text-align:left;\">").append(esc(e.getKey()))
                        .append("</td><td style=\"padding:9px 16px;font-size:14px;color:#202124;text-align:left;")
                        .append("vertical-align:top;\">").append(esc(e.getValue()).replace("\n", "<br>"))
                        .append("</td></tr>");
            }
            h.append("</table>");
        }
        if (!vacio(destacado)) {
            h.append("<div style=\"display:inline-block;font-size:24px;line-height:30px;font-weight:600;")
                    .append("letter-spacing:3px;color:").append(tono.texto).append(";background:").append(tono.fondo)
                    .append(";border:1px solid ").append(tono.texto).append(";border-radius:999px;")
                    .append("padding:12px 30px;margin:0 0 8px;\">").append(esc(destacado)).append("</div>");
        }
        h.append("<hr style=\"border:0;border-top:1px solid #e8eaed;margin:24px 0 16px;\">")
                .append("<div style=\"font-size:12px;line-height:18px;color:#5f6368;text-align:center;\">")
                .append(PIE).append("</div>")
                .append("</td></tr></table></td></tr></table></body></html>");
        return h.toString();
    }

    /** Aviso a padres: ficha con alumno, código, DNI y el detalle del motivo. */
    public static String avisoPadres(String saludo, String apoderado, String motivo, String alumno, String codigo,
            String dni, String detalle, String destacado, Tono tono) {
        Map<String, String> ficha = new LinkedHashMap<String, String>();
        ficha.put("Alumno", alumno);
        ficha.put("Código", codigo);
        ficha.put("DNI", dni);
        ficha.put("Detalle", detalle);
        String quien = vacio(apoderado) ? "apoderado(a)" : apoderado;
        return construir(motivo, "Para: " + quien,
                saludo + ", estimado(a) " + quien + ". Le escribimos del Consorcio Deportivo Madrid Trujillo.",
                ficha, destacado, tono);
    }

    /** Código de recuperación de contraseña en una cápsula grande. */
    public static String codigoRecuperacion(String nombre, String codigo, long minutosVigencia) {
        return construir("Restablece tu contraseña", "Hola, " + (vacio(nombre) ? "usuario" : nombre),
                "Usa este código para restablecer tu contraseña. Vence en " + minutosVigencia
                + " minutos y sirve una sola vez.\nSi no lo pediste, ignora este mensaje: tu contraseña no cambia.",
                null, codigo, Tono.INSTITUCIONAL);
    }

    /** Alerta por intentos fallidos consecutivos de acceso. */
    public static String alertaSeguridad(String usuarioIntentado, int intentos, String fechaHora, String equipo,
            String usuarioSO) {
        Map<String, String> ficha = new LinkedHashMap<String, String>();
        ficha.put("Usuario intentado", usuarioIntentado);
        ficha.put("Fecha y hora", fechaHora);
        ficha.put("Equipo Windows", equipo);
        ficha.put("Usuario del sistema", usuarioSO);
        return construir("Alerta de seguridad: intentos fallidos de acceso", "Seguridad · CDTM ERP",
                "Se detectaron varios intentos fallidos consecutivos de inicio de sesión. Si no fue un error de "
                + "tipeo, cambia la contraseña cuanto antes y revisa la actividad reciente en Caja Chica.",
                ficha, intentos + " intentos fallidos", Tono.ALERTA);
    }

    private static boolean vacio(String s) {
        return s == null || s.trim().isEmpty();
    }

    /** Escapa los caracteres especiales de HTML. */
    static String esc(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder o = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '&': o.append("&amp;"); break;
                case '<': o.append("&lt;"); break;
                case '>': o.append("&gt;"); break;
                case '"': o.append("&quot;"); break;
                case '\'': o.append("&#39;"); break;
                default: o.append(c);
            }
        }
        return o.toString();
    }
}
