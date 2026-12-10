package com.cdtm.erp.service;

import com.cdtm.erp.model.Alumno;
import com.cdtm.erp.model.Asistencia;
import com.cdtm.erp.model.Deporte;
import com.cdtm.erp.model.Horario;
import com.cdtm.erp.model.Sede;
import com.cdtm.erp.util.Contactos;
import com.cdtm.erp.util.Formato;
import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Notificaciones a padres y apoderados por canales gratuitos: WhatsApp (enlace {@code wa.me} con el texto
 * prellenado) y correo por el SMTP ya configurado ({@link ServicioCorreo}). No usa ningún servicio de pago.
 *
 * <p>Las consultas leen las listas de {@link DatosCompartidos}, que son la copia en memoria de Supabase y se
 * mantienen al día con el {@link Sincronizador}; así el panel no consulta la base en cada tecla.
 * Los métodos de consulta y redacción son puros (sin interfaz) para poder probarlos.
 */
public final class NotificacionPadresService {

    /** Motivo del aviso: define el filtro del panel y el detalle del mensaje. */
    public enum Motivo {
        DEUDA("Deuda", "aviso de pago pendiente", "Deuda pendiente"),
        INCOMPLETO("Incompleto", "datos pendientes de la ficha", "Datos incompletos del expediente"),
        INASISTENCIA("Inasistencia", "inasistencia a clase", "Notificación de inasistencia"),
        SALIDA("Salidas imprevistas", "salida anticipada de clase", "Aviso de salida anticipada");

        private final String etiqueta;
        private final String asunto;
        private final String titulo;

        Motivo(String etiqueta, String asunto, String titulo) {
            this.etiqueta = etiqueta;
            this.asunto = asunto;
            this.titulo = titulo;
        }

        public String etiqueta() {
            return etiqueta;
        }
    }

    /** Qué canales se usan al pulsar Enviar. */
    public enum Canal {
        WHATSAPP_Y_CORREO("✓ Enviado por WhatsApp y Correo"),
        SOLO_WHATSAPP("✓ Enviado por WhatsApp"),
        SOLO_CORREO("✓ Enviado por Correo"),
        NINGUNO("No hay un canal disponible");

        private final String estado;

        Canal(String estado) {
            this.estado = estado;
        }

        /** Texto de confirmación para la burbuja del chat. */
        public String estado() {
            return estado;
        }

        public boolean usaWhatsApp() {
            return this == WHATSAPP_Y_CORREO || this == SOLO_WHATSAPP;
        }

        public boolean usaCorreo() {
            return this == WHATSAPP_Y_CORREO || this == SOLO_CORREO;
        }
    }

    /** Un alumno que requiere un aviso, con sus canales ya validados. */
    public static final class Contacto {
        private final Alumno alumno;
        private final Motivo motivo;
        private final String resumen;
        private final String detalleMensaje;
        private final String celular;
        private final String correo;
        private String horas = "";

        Contacto(Alumno alumno, Motivo motivo, String resumen, String detalleMensaje) {
            this.alumno = alumno;
            this.motivo = motivo;
            this.resumen = resumen;
            this.detalleMensaje = detalleMensaje;
            this.celular = Contactos.celular(alumno.getCelular());
            this.correo = Contactos.correoValido(alumno.getCorreo()) ? alumno.getCorreo().trim() : "";
        }

        /** "Ingreso 16:00 - Salida 16:20" en las salidas imprevistas; vacío en los demás motivos. */
        public String getHoras() {
            return horas;
        }

        public Alumno getAlumno() {
            return alumno;
        }

        public Motivo getMotivo() {
            return motivo;
        }

        /** Línea corta para la lista: "Deuda S/ 150.00", "Falta: DNI, Foto", "Faltó el 09/12/2026". */
        public String getResumen() {
            return resumen;
        }

        /** Celular de 9 dígitos (sin prefijo de país), o vacío si no hay uno válido. */
        public String getCelular() {
            return celular;
        }

        /** Correo válido, o vacío. */
        public String getCorreo() {
            return correo;
        }

        public boolean tieneCelular() {
            return !celular.isEmpty();
        }

        public boolean tieneCorreo() {
            return !correo.isEmpty();
        }

        public String getApoderado() {
            String a = alumno.getApoderado();
            return a == null ? "" : a.trim();
        }
    }

    private static final Map<Motivo, Comparator<Contacto>> ORDEN = new HashMap<Motivo, Comparator<Contacto>>();

    static {
        ORDEN.put(Motivo.DEUDA, Comparator.<Contacto>comparingDouble(c -> -c.alumno.getDeuda())
                .thenComparing(c -> c.alumno.getNombreCompleto(), String.CASE_INSENSITIVE_ORDER));
        ORDEN.put(Motivo.INCOMPLETO, Comparator.<Contacto>comparingInt(c -> -c.alumno.getFaltantes().size())
                .thenComparing(c -> c.alumno.getNombreCompleto(), String.CASE_INSENSITIVE_ORDER));
        ORDEN.put(Motivo.INASISTENCIA,
                Comparator.<Contacto, String>comparing(c -> c.alumno.getNombreCompleto(), String.CASE_INSENSITIVE_ORDER));
        ORDEN.put(Motivo.SALIDA, ORDEN.get(Motivo.INASISTENCIA));
    }

    private NotificacionPadresService() {
    }

    // ------------------------------------------------------------------ consultas

    /** Alumnos activos que cumplen el motivo y la búsqueda (código, DNI, nombre o apoderado). */
    public static List<Contacto> consultar(Motivo motivo, String busqueda) {
        return consultar(motivo, busqueda, DatosCompartidos.ALUMNOS, DatosCompartidos.ASISTENCIAS);
    }

    static List<Contacto> consultar(Motivo motivo, String busqueda, List<Alumno> alumnos,
            List<Asistencia> asistencias) {
        String q = normalizar(busqueda);
        Map<String, Asistencia> faltas = new HashMap<String, Asistencia>();
        LocalDate fechaFalta = null;
        if (motivo == Motivo.INASISTENCIA) {
            fechaFalta = fechaInasistencias(asistencias);
            if (fechaFalta != null) {
                for (Asistencia a : asistencias) {
                    if (esFaltaDeAlumno(a) && fechaFalta.equals(a.getFecha())) {
                        faltas.putIfAbsent(a.getRef(), a);
                    }
                }
            }
        }
        Map<String, Asistencia> salidas = new HashMap<String, Asistencia>();
        if (motivo == Motivo.SALIDA) {
            LocalDate fecha = fechaSalidas(asistencias);
            for (Asistencia a : asistencias) {
                if (fecha != null && fecha.equals(a.getFecha()) && esSalidaImprevista(a, horarioDe(a.getHorarioId()))) {
                    salidas.putIfAbsent(a.getRef(), a);
                }
            }
        }
        List<Contacto> res = new ArrayList<Contacto>();
        for (Alumno a : alumnos) {
            if (!Alumno.ESTADO_ACTIVO.equals(a.getEstado()) || !coincide(a, q)) {
                continue;
            }
            Contacto c = motivo == Motivo.SALIDA ? armarSalida(a, salidas.get(a.getId()))
                    : armar(a, motivo, faltas.get(a.getId()), fechaFalta);
            if (c != null) {
                res.add(c);
            }
        }
        Collections.sort(res, ORDEN.get(motivo));
        return res;
    }

    private static Contacto armar(Alumno a, Motivo motivo, Asistencia falta, LocalDate fechaFalta) {
        switch (motivo) {
            case DEUDA:
                if (!a.isMoroso()) {
                    return null;
                }
                String deuda = Formato.dinero(a.getDeuda());
                return new Contacto(a, motivo, "Debe " + deuda,
                        "El alumno registra un saldo pendiente de pago de " + deuda + " (total contratado "
                        + Formato.dinero(a.getTotalContratado()) + ", pagado " + Formato.dinero(a.getMontoPagado())
                        + "). Le agradeceremos regularizarlo a la brevedad en nuestra sede.");
            case INCOMPLETO:
                if (!a.isIncompleto()) {
                    return null;
                }
                String faltan = String.join(", ", a.getFaltantes());
                return new Contacto(a, motivo, "Falta: " + faltan,
                        "La ficha de matrícula del alumno tiene datos pendientes: " + faltan
                        + ". Le pedimos acercarlos o enviárnoslos para completar su registro.");
            default:
                if (falta == null) {
                    return null;
                }
                String fecha = Formato.fecha(fechaFalta);
                String clase = descripcionClase(falta.getHorarioId());
                return new Contacto(a, motivo, "Faltó el " + fecha,
                        "Le informamos que el alumno no asistió a su clase del día " + fecha + clase
                        + ". Si fue por un motivo justificado, por favor comuníquenoslo para registrarlo.");
        }
    }

    /** Permanencia máxima en clase que se considera salida imprevista. */
    public static final int MINUTOS_SALIDA_IMPREVISTA = 30;
    /** Retirarse hasta estos minutos antes del fin de la clase es una salida normal. */
    public static final int MINUTOS_SALIDA_NORMAL = 10;

    /** Alumno que estuvo 30 min o menos y se fue más de 10 min antes del fin de una clase más larga. */
    public static boolean esSalidaImprevista(Asistencia a, Horario h) {
        if (h == null || !Asistencia.TIPO_ALUMNO.equals(a.getTipo()) || a.getRef() == null) {
            return false;
        }
        try {
            int salida = minutos(a.getHoraSalida());
            int permanencia = salida - minutos(a.getHoraEntrada());
            int fin = minutos(h.getHoraFin());
            return permanencia >= 0 && permanencia <= MINUTOS_SALIDA_IMPREVISTA
                    && fin - minutos(h.getHoraInicio()) > MINUTOS_SALIDA_IMPREVISTA
                    && fin - salida > MINUTOS_SALIDA_NORMAL;
        } catch (java.time.format.DateTimeParseException ex) {
            return false; // sin hora de entrada o de salida
        }
    }

    private static int minutos(String hhmm) {
        return LocalTime.parse(hhmm).toSecondOfDay() / 60;
    }

    /** Hoy si hubo salidas imprevistas hoy; si no, la última fecha que las tuvo. */
    public static LocalDate fechaSalidas() {
        return fechaSalidas(DatosCompartidos.ASISTENCIAS);
    }

    private static LocalDate fechaSalidas(List<Asistencia> asistencias) {
        LocalDate hoy = LocalDate.now();
        LocalDate ultima = null;
        for (Asistencia a : asistencias) {
            if (a.getFecha() != null && !a.getFecha().isAfter(hoy)
                    && (ultima == null || a.getFecha().isAfter(ultima))
                    && esSalidaImprevista(a, horarioDe(a.getHorarioId()))) {
                ultima = a.getFecha();
            }
        }
        return ultima;
    }

    private static Horario horarioDe(String id) {
        for (Horario h : DatosCompartidos.HORARIOS) {
            if (h.getId().equals(id)) {
                return h;
            }
        }
        return null;
    }

    private static Contacto armarSalida(Alumno a, Asistencia s) {
        if (s == null) {
            return null;
        }
        Horario h = horarioDe(s.getHorarioId());
        int permanencia = minutos(s.getHoraSalida()) - minutos(s.getHoraEntrada());
        String sede = "";
        String deporte = "";
        for (Sede x : DatosCompartidos.SEDES) {
            if (x.getId().equals(h.getSedeId())) {
                sede = x.getNombre();
            }
        }
        for (Deporte d : DatosCompartidos.DEPORTES) {
            if (d.getId().equals(h.getDeporteId())) {
                deporte = d.getNombre();
            }
        }
        Contacto c = new Contacto(a, Motivo.SALIDA, "Salida anticipada (" + permanencia + " min en clase)",
                "Le informamos que el alumno se retiró de forma anticipada de su clase del día "
                + Formato.fecha(s.getFecha()) + " (" + sede + " - " + deporte + " " + h.getCategoria() + " - "
                + h.getHoraInicio() + "-" + h.getHoraFin() + "), ingresando a las " + s.getHoraEntrada()
                + " y saliendo a las " + s.getHoraSalida() + " (permanencia: " + permanencia
                + " min). Por favor confirmarnos si tenía autorización o se encuentra bien.");
        c.horas = "Ingreso " + s.getHoraEntrada() + " - Salida " + s.getHoraSalida();
        return c;
    }

    /**
     * " (Sede · Deporte 2014 · 16:00-18:00)" a partir de las listas en memoria. No usa las búsquedas de
     * {@link DatosCompartidos}, que ante un dato ausente consultan la base y bloquearían el hilo de Swing.
     */
    private static String descripcionClase(String horarioId) {
        if (horarioId == null) {
            return "";
        }
        for (Horario h : DatosCompartidos.HORARIOS) {
            if (!horarioId.equals(h.getId())) {
                continue;
            }
            String sede = "";
            String deporte = "";
            for (Sede s : DatosCompartidos.SEDES) {
                if (s.getId().equals(h.getSedeId())) {
                    sede = s.getNombre();
                }
            }
            for (Deporte d : DatosCompartidos.DEPORTES) {
                if (d.getId().equals(h.getDeporteId())) {
                    deporte = d.getNombre();
                }
            }
            List<String> partes = new ArrayList<String>();
            if (!sede.isEmpty()) {
                partes.add(sede);
            }
            partes.add((deporte + " " + h.getCategoria()).trim());
            partes.add(h.getHoraInicio() + "-" + h.getHoraFin());
            return " (" + String.join(" · ", partes) + ")";
        }
        return "";
    }

    /** Cantidad de alumnos activos pendientes por cada motivo (para los números de las píldoras). */
    public static Map<Motivo, Integer> contarPorMotivo() {
        Map<Motivo, Integer> m = new HashMap<Motivo, Integer>();
        for (Motivo mo : Motivo.values()) {
            m.put(mo, consultar(mo, "").size());
        }
        return m;
    }

    /** Alumnos activos distintos con al menos un aviso pendiente (el número de la insignia del icono). */
    public static int contarPendientes() {
        Set<String> ids = new HashSet<String>();
        for (Motivo mo : Motivo.values()) {
            for (Contacto c : consultar(mo, "")) {
                ids.add(c.alumno.getId());
            }
        }
        return ids.size();
    }

    /** Fecha de las inasistencias que se muestran: hoy si hay faltas hoy; si no, la última sesión con faltas. */
    public static LocalDate fechaInasistencias() {
        return fechaInasistencias(DatosCompartidos.ASISTENCIAS);
    }

    static LocalDate fechaInasistencias(List<Asistencia> asistencias) {
        LocalDate hoy = LocalDate.now();
        LocalDate ultima = null;
        for (Asistencia a : asistencias) {
            if (!esFaltaDeAlumno(a) || a.getFecha().isAfter(hoy)) {
                continue;
            }
            if (a.getFecha().equals(hoy)) {
                return hoy;
            }
            if (ultima == null || a.getFecha().isAfter(ultima)) {
                ultima = a.getFecha();
            }
        }
        return ultima;
    }

    private static boolean esFaltaDeAlumno(Asistencia a) {
        return a.getFecha() != null && a.getRef() != null && Asistencia.TIPO_ALUMNO.equals(a.getTipo())
                && Asistencia.ESTADO_FALTA.equals(a.getEstado());
    }

    private static boolean coincide(Alumno a, String q) {
        if (q.isEmpty()) {
            return true;
        }
        String campos = normalizar(a.getId()) + " " + normalizar(a.getDni()) + " " + normalizar(a.getNombreCompleto())
                + " " + normalizar(a.getApoderado());
        for (String t : q.split(" ")) {
            if (!campos.contains(t)) {
                return false;
            }
        }
        return true;
    }

    /** Minúsculas y sin tildes, con espacios simples. */
    static String normalizar(String s) {
        if (s == null) {
            return "";
        }
        String n = Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        return n.toLowerCase().trim().replaceAll("\\s+", " ");
    }

    // ------------------------------------------------------------------ redacción

    /** "Buenos días" antes de las 12:00, "Buenas tardes" antes de las 18:00 y "Buenas noches" desde las 18:00. */
    public static String saludo(LocalTime hora) {
        int h = hora.getHour();
        return h < 12 ? "Buenos días" : h < 18 ? "Buenas tardes" : "Buenas noches";
    }

    /**
     * Mensaje de WhatsApp con formato de ficha oficial. WhatsApp no admite HTML, así que usa su formato nativo:
     * {@code *negrita*} y {@code _cursiva_}.
     */
    public static String redactarMensaje(Contacto c, LocalTime hora) {
        Alumno a = c.alumno;
        String apoderado = c.getApoderado();
        return "*CONSORCIO DEPORTIVO MADRID TRUJILLO*\n\n"
                + saludo(hora) + ", estimado(a) " + (apoderado.isEmpty() ? "apoderado(a)" : apoderado) + ".\n\n"
                + "• *Alumno:* " + a.getNombreCompleto() + "\n"
                + "• *Código:* " + a.getId() + "\n"
                + "• *DNI:* " + dniDe(a) + "\n"
                + "• *Detalle:* " + c.detalleMensaje + "\n\n"
                + "_Gracias por su atención._\n"
                + "*Consorcio Deportivo Madrid Trujillo*";
    }

    /** Correo HTML (tarjeta estilo Google con el escudo) del mismo aviso. */
    public static String redactarCorreoHtml(Contacto c, LocalTime hora) {
        return redactarCorreoHtml(c, hora, c.detalleMensaje);
    }

    /** Igual, con el texto que la persona editó en el chat como detalle. */
    public static String redactarCorreoHtml(Contacto c, LocalTime hora, String detalle) {
        Alumno a = c.alumno;
        String destacado;
        EmailTemplateService.Tono tono = EmailTemplateService.Tono.ADVERTENCIA;
        switch (c.motivo) {
            case DEUDA:
                destacado = Formato.dinero(a.getDeuda());
                break;
            case INCOMPLETO:
                destacado = "Datos pendientes";
                break;
            default:
                destacado = c.resumen;
                tono = EmailTemplateService.Tono.ALERTA;
        }
        return EmailTemplateService.avisoPadres(saludo(hora), c.getApoderado(), c.motivo.titulo,
                a.getNombreCompleto(), a.getId(), dniDe(a), detalle, destacado, tono);
    }

    private static String dniDe(Alumno a) {
        return a.getDni() == null || a.getDni().trim().isEmpty() ? "no registrado" : a.getDni().trim();
    }

    /** Asunto del correo, p. ej. "Consorcio Deportivo Madrid Trujillo · Aviso de pago pendiente". */
    public static String asunto(Contacto c) {
        String a = c.motivo.asunto;
        return "Consorcio Deportivo Madrid Trujillo · " + Character.toUpperCase(a.charAt(0)) + a.substring(1);
    }

    // ------------------------------------------------------------------ aviso de asistencia / falta

    /** Asunto del aviso de asistencia ({@code presente=true}) o de falta. */
    public static String asuntoAsistencia(Alumno a, boolean presente) {
        return "Consorcio Deportivo Madrid Trujillo · " + (presente ? "Asistencia registrada" : "Aviso de inasistencia")
                + " · " + a.getNombreCompleto();
    }

    /**
     * Correo HTML del aviso al apoderado cuando el alumno se registra (escaneo del carnet QR) o cuando se le marca
     * falta. {@code hora} puede ser vacía en la falta.
     */
    public static String redactarAvisoAsistenciaHtml(Alumno a, boolean presente, LocalDate fecha, String hora,
            String horarioTexto, LocalTime ahora) {
        Map<String, String> ficha = new java.util.LinkedHashMap<String, String>();
        ficha.put("Alumno", a.getNombreCompleto());
        ficha.put("Código", a.getId());
        ficha.put("Fecha", Formato.fecha(fecha));
        if (hora != null && !hora.isEmpty()) {
            ficha.put("Hora de ingreso", hora);
        }
        if (horarioTexto != null && !horarioTexto.isEmpty()) {
            ficha.put("Horario", horarioTexto);
        }
        String apoderado = a.getApoderado() == null || a.getApoderado().trim().isEmpty()
                ? "apoderado(a)" : a.getApoderado().trim();
        String mensaje = presente
                ? a.getNombreCompleto() + " llegó al entrenamiento y su asistencia ya quedó registrada."
                : a.getNombreCompleto() + " no asistió al entrenamiento del " + Formato.fecha(fecha)
                + ". Si fue por un motivo justificado, "
                + "avísenos para registrarlo como permiso.";
        return EmailTemplateService.construir(presente ? "Asistencia registrada" : "Aviso de inasistencia",
                "Para: " + apoderado, saludo(ahora) + ", estimado(a) " + apoderado + ". " + mensaje, ficha,
                presente ? "✓ Presente" : "Falta",
                presente ? EmailTemplateService.Tono.INSTITUCIONAL : EmailTemplateService.Tono.ALERTA);
    }

    /** Hay un correo de apoderado válido al que avisar. */
    public static boolean puedeAvisarPorCorreo(Alumno a) {
        return a != null && Contactos.correoValido(a.getCorreo());
    }

    // ------------------------------------------------------------------ envío gratuito

    /**
     * Decide los canales: con WhatsApp y correo se usan ambos; con WhatsApp solo ese; sin WhatsApp (o sin celular
     * válido) solo el correo. {@code tieneWhatsApp} es el interruptor del chat.
     */
    public static Canal canalPara(String celular, String correo, boolean tieneWhatsApp) {
        boolean wa = tieneWhatsApp && Contactos.celularValido(celular);
        boolean mail = Contactos.correoValido(correo);
        if (wa && mail) {
            return Canal.WHATSAPP_Y_CORREO;
        }
        if (wa) {
            return Canal.SOLO_WHATSAPP;
        }
        return mail ? Canal.SOLO_CORREO : Canal.NINGUNO;
    }

    /** {@code https://wa.me/51<celular>?text=<mensaje codificado>}; los espacios van como %20. */
    public static String urlWhatsApp(String celular, String mensaje) {
        String texto = URLEncoder.encode(mensaje, StandardCharsets.UTF_8).replace("+", "%20");
        return "https://wa.me/51" + Contactos.celular(celular) + "?text=" + texto;
    }

    /** Abre WhatsApp (app o web) con el texto prellenado, en el navegador o aplicación predeterminados. */
    public static void abrirWhatsApp(String celular, String mensaje) throws IOException, URISyntaxException {
        com.cdtm.erp.util.Archivos.abrirUrl(new URI(urlWhatsApp(celular, mensaje)));
    }

    /**
     * Envía el correo HTML con el SMTP del proyecto. Bloquea: llamar fuera del hilo de Swing (p. ej. en un
     * {@code SwingWorker}).
     */
    public static void enviarCorreo(String destinatario, String asunto, String html) throws Exception {
        ServicioCorreo correo = ServicioCorreo.desdeConfiguracion();
        if (!correo.estaConfigurado()) {
            throw new IllegalStateException("el correo (SMTP) no está configurado en config.properties");
        }
        correo.enviarHtml(destinatario, asunto, html);
    }
}
