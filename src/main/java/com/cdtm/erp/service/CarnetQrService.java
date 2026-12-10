package com.cdtm.erp.service;

import com.cdtm.erp.model.Alumno;
import com.cdtm.erp.model.Personal;
import com.cdtm.erp.util.Contactos;
import com.cdtm.erp.util.Estilo;
import com.cdtm.erp.util.IconoSvg;
import com.cdtm.erp.util.Tema;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.WriterException;
import com.google.zxing.client.j2se.MatrixToImageConfig;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Image;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;

/**
 * Carnet digital del alumno con código QR. Es una tarjeta CR80 (85,6 × 54 mm) con la estética Arena &amp; Esmeralda
 * y el encabezado oficial de la Academia "Madrid Trujillo". Se entrega como imagen PNG a 300 ppp o como PDF de una
 * página del tamaño exacto de la tarjeta, listo para imprimir sin escalar.
 *
 * <p>El QR codifica {@code CDTM:<ID>} (por ejemplo {@code CDTM:260001}); {@link #idDesdeLectura(String)} hace el
 * camino inverso para el escaneo de asistencia, y acepta también un código o ID escrito a mano.
 */
public final class CarnetQrService {

    /** Prefijo del contenido del QR. */
    public static final String PREFIJO_QR = "CDTM:";

    /** Resolución de la imagen: 300 puntos por pulgada. */
    private static final double PX_POR_MM = 300 / 25.4;
    public static final double ANCHO_MM = 85.6;
    public static final double ALTO_MM = 54.0;
    public static final int ANCHO_PX = (int) Math.round(ANCHO_MM * PX_POR_MM);
    public static final int ALTO_PX = (int) Math.round(ALTO_MM * PX_POR_MM);

    private static final Color ARENA = Tema.FONDO_LIENZO;
    private static final Color ESMERALDA = Tema.VERDE;
    private static final Color ESMERALDA_OSC = Tema.VERDE_OSC;
    private static final Color DORADO = Tema.DORADO;
    private static final Color DORADO_TEXTO = Tema.DORADO_OSC;
    private static final Color TINTA = Tema.TEXTO;
    /** Casi negro con matiz verde: máximo contraste para lectores láser y cámaras. */
    private static final int QR_OSCURO = 0xFF0F2A1A;
    private static final int QR_CLARO = 0xFFFFFFFF;

    private static final Pattern LECTURA = Pattern.compile("(?i)^CDTM[\\W_]{0,2}([A-Za-z0-9\\-]+)$");

    private CarnetQrService() {
    }

    // ================================================================ contenido del QR

    /** Texto que lleva el QR del alumno: {@code CDTM:<ID>}. */
    public static String contenidoQr(Alumno a) {
        return PREFIJO_QR + a.getId();
    }

    /**
     * Saca el ID de lo que entrega el lector. Un lector USB "teclea" el texto del QR y pulsa Enter, así que llega
     * {@code CDTM:260001}; según la distribución del teclado los dos puntos pueden salir como otro signo, y por eso
     * se tolera un separador cualquiera. Un texto que no lleva el prefijo se devuelve tal cual (código o ID
     * escrito a mano). Devuelve cadena vacía si no hay nada que buscar.
     */
    public static String idDesdeLectura(String lectura) {
        if (lectura == null) {
            return "";
        }
        String t = lectura.replaceAll("[\\p{Cntrl}\\s]", "");
        Matcher m = LECTURA.matcher(t);
        return m.matches() ? m.group(1) : t;
    }

    /**
     * QR cuadrado de {@code lado} px con zona de silencio de 2 módulos y corrección de errores Q (25 %). El lado se
     * reparte en módulos de tamaño entero, así que los bordes salen nítidos.
     */
    public static BufferedImage generarQr(String contenido, int lado) {
        Map<EncodeHintType, Object> pistas = new EnumMap<>(EncodeHintType.class);
        pistas.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.Q);
        pistas.put(EncodeHintType.MARGIN, 2);
        pistas.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        try {
            BitMatrix matriz = new QRCodeWriter().encode(contenido, BarcodeFormat.QR_CODE, lado, lado, pistas);
            return MatrixToImageWriter.toBufferedImage(matriz, new MatrixToImageConfig(QR_OSCURO, QR_CLARO));
        } catch (WriterException ex) {
            throw new IllegalStateException("No se pudo generar el QR: " + ex.getMessage(), ex);
        }
    }

    // ================================================================ imagen del carnet

    /** Carnet del alumno como imagen de 1011 × 638 px (300 ppp). */
    public static BufferedImage generarCarnetPng(Alumno a) {
        BufferedImage img = new BufferedImage(ANCHO_PX, ALTO_PX, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        Tema.calidad(g);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        try {
            dibujar(g, a);
        } finally {
            g.dispose();
        }
        return img;
    }

    public static byte[] generarCarnetPngBytes(Alumno a) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(generarCarnetPng(a), "png", out);
        return out.toByteArray();
    }

    /** Carnet en PDF de una página de 85,6 × 54 mm. */
    public static byte[] generarCarnetPdf(Alumno a) throws IOException {
        return pdfTarjeta(generarCarnetPng(a), "Carnet " + a.getId() + " - " + a.getNombreCompleto());
    }

    // ================================================================ fotocheck del personal

    /** Código del fotocheck, {@code CDTM-PER-...}; el escáner lo lee igual que el carnet de alumno. */
    public static String codigoPersonal(Personal p) {
        return p.getId().startsWith("PER-") ? "CDTM-" + p.getId() : "CDTM-PER-" + p.getId();
    }

    /** Credencial CR80 del colaborador con su QR. */
    public static BufferedImage generarFotocheckPng(Personal p) {
        BufferedImage img = new BufferedImage(ANCHO_PX, ALTO_PX, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        Tema.calidad(g);
        g.setColor(ARENA);
        g.fillRect(0, 0, ANCHO_PX, ALTO_PX);
        g.setColor(ESMERALDA);
        g.fillRect(0, 0, ANCHO_PX, (int) mm(13));
        g.setColor(DORADO);
        g.fillRect(0, (int) mm(13), ANCHO_PX, (int) mm(0.8));
        g.setColor(Color.WHITE);
        centrado(g, "ACADEMIA \"MADRID TRUJILLO\"", true, 9.5, 0, ANCHO_PX, mm(6.4));
        centrado(g, "FOTOCHECK DEL PERSONAL", true, 5.4, 0, ANCHO_PX, mm(10.6));

        int lado = (int) mm(30);
        int qx = (int) (ANCHO_PX - mm(4) - lado);
        double ancho = qx - mm(7);
        g.setColor(TINTA);
        nombre(g, nz(p.getNombre()).toUpperCase(), mm(4), mm(17), ancho);
        Map<String, String> filas = new LinkedHashMap<>();
        filas.put("CARGO", p.getRolEtiqueta()
                + (nz(p.getEspecialidad()).trim().isEmpty() ? "" : "  ·  " + p.getEspecialidad().trim()));
        filas.put("CÓDIGO", codigoPersonal(p));
        filas.put("DNI", vacioPor(p.getDni(), "no registrado"));
        double y = mm(31);
        for (Map.Entry<String, String> e : filas.entrySet()) {
            g.setColor(DORADO_TEXTO);
            texto(g, e.getKey(), true, 4.6, mm(4), y, ancho);
            g.setColor(TINTA);
            texto(g, e.getValue(), true, 8, mm(4), y + mm(3.4), ancho);
            y += mm(7.6);
        }
        g.drawImage(generarQr(codigoPersonal(p), lado), qx, (int) mm(19), null);
        g.dispose();
        return img;
    }

    public static byte[] generarFotocheckPdf(Personal p) throws IOException {
        return pdfTarjeta(generarFotocheckPng(p), "Fotocheck " + p.getId() + " - " + p.getNombre());
    }

    private static byte[] pdfTarjeta(BufferedImage tarjeta, String titulo) throws IOException {
        float ancho = (float) (ANCHO_MM / 25.4 * 72);
        float alto = (float) (ALTO_MM / 25.4 * 72);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(new Rectangle(ancho, alto), 0, 0, 0, 0);
        try {
            PdfWriter.getInstance(doc, out);
            doc.addTitle(titulo);
            doc.addAuthor(PdfDocumentService.RAZON_SOCIAL);
            doc.open();
            ByteArrayOutputStream png = new ByteArrayOutputStream();
            ImageIO.write(tarjeta, "png", png);
            Image imagen = Image.getInstance(png.toByteArray());
            imagen.scaleAbsolute(ancho, alto);
            imagen.setAbsolutePosition(0, 0);
            doc.add(imagen);
            doc.close();
        } catch (DocumentException ex) {
            throw new IOException("No se pudo generar el carnet en PDF: " + ex.getMessage(), ex);
        }
        return out.toByteArray();
    }

    private static double mm(double v) {
        return v * PX_POR_MM;
    }

    private static Font fuente(boolean negrita, double puntos) {
        return (negrita ? Estilo.negrita(1f) : Estilo.normal(1f)).deriveFont((float) (puntos * 300 / 72));
    }

    private static void dibujar(Graphics2D g, Alumno a) {
        g.setColor(ARENA);
        g.fillRect(0, 0, ANCHO_PX, ALTO_PX);

        // ---- encabezado oficial
        g.setColor(ESMERALDA);
        g.fillRect(0, 0, ANCHO_PX, (int) mm(13));
        g.setColor(DORADO);
        g.fillRect(0, (int) mm(13), ANCHO_PX, (int) Math.max(3, mm(0.8)));

        double xTexto = mm(5);
        java.awt.Image logo = logo();
        if (logo != null) {
            int alto = (int) mm(10);
            int ancho = Math.max(1, Math.round(logo.getWidth(null) * (float) alto / logo.getHeight(null)));
            g.setColor(Color.WHITE);
            g.fill(new RoundRectangle2D.Double(mm(2.6), mm(1.0), ancho + mm(2.8), alto + mm(1.0), mm(2.2), mm(2.2)));
            g.drawImage(logo, (int) mm(4), (int) mm(1.5), ancho, alto, null);
            xTexto = mm(4) + ancho + mm(4.5);
        }
        double libre = ANCHO_PX - xTexto - mm(4);
        g.setColor(Color.WHITE);
        double yBase = mm(6.2);
        texto(g, "ACADEMIA \"MADRID TRUJILLO\"", true, 9.5, xTexto, yBase, libre);
        g.setColor(new Color(0xF0DFA8));
        texto(g, PdfDocumentService.RAZON_SOCIAL, false, 5.4, xTexto, mm(9.1), libre);
        g.setColor(new Color(0xD8EBDD));
        texto(g, "CARNET DEL ALUMNO  ·  TEMPORADA " + LocalDate.now().getYear(), true, 4.6, xTexto, mm(11.7), libre);

        // ---- foto circular (o avatar por defecto)
        double d = mm(22);
        double fx = mm(5.5);
        double fy = mm(17.5);
        Shape circulo = new Ellipse2D.Double(fx, fy, d, d);
        g.setColor(Color.WHITE);
        g.fill(circulo);
        BufferedImage foto = leerFoto(a.getFoto());
        if (foto != null) {
            java.awt.Shape clip = g.getClip();
            g.setClip(circulo);
            int lado = Math.min(foto.getWidth(), foto.getHeight());
            BufferedImage cuadrada = foto.getSubimage((foto.getWidth() - lado) / 2, (foto.getHeight() - lado) / 2,
                    lado, lado);
            g.drawImage(Estilo.escalar(cuadrada, (int) d, (int) d), (int) fx, (int) fy, null);
            g.setClip(clip);
        } else {
            g.setColor(Tema.MENTA);
            g.fill(circulo);
            double icono = d * 0.72;
            IconoSvg.de("usuario").pintar(g, fx + (d - icono) / 2, fy + (d - icono) / 2 + mm(0.6), icono, ESMERALDA);
        }
        g.setColor(DORADO);
        g.setStroke(new java.awt.BasicStroke((float) mm(0.7)));
        g.draw(new Ellipse2D.Double(fx - mm(0.35), fy - mm(0.35), d + mm(0.7), d + mm(0.7)));

        // ---- código ID bajo la foto
        double px = mm(4.5);
        double py = mm(41.6);
        double pw = mm(24);
        double ph = mm(6);
        g.setColor(ESMERALDA_OSC);
        g.fill(new RoundRectangle2D.Double(px, py, pw, ph, ph, ph));
        g.setColor(Color.WHITE);
        centrado(g, "ID  " + nz(a.getId()), true, 8.2, px, pw, py + ph * 0.7);

        // ---- nombre completo (una línea, o dos si no entra)
        double xInfo = mm(32);
        double anchoNombre = ANCHO_PX - xInfo - mm(4);
        g.setColor(TINTA);
        nombre(g, a.getNombreCompleto().toUpperCase(), xInfo, mm(16.4), anchoNombre);
        g.setColor(DORADO);
        g.fillRect((int) xInfo, (int) mm(26.2), (int) anchoNombre, (int) Math.max(2, mm(0.3)));

        // ---- datos
        String deporte = DatosCompartidos.nombreDeporte(a.getDeporteId());
        String categoria = a.getFechaNacimiento() == null ? "" : "  ·  CAT-" + a.getAnioCategoria();
        Map<String, String> filas = new LinkedHashMap<>();
        filas.put("DNI", vacioPor(a.getDni(), "—"));
        filas.put("DISCIPLINA", vacioPor(deporte, "—") + categoria);
        filas.put("SEDE", vacioPor(DatosCompartidos.nombreSede(a.getSedeId()), "—"));
        double y = mm(28.9);
        double anchoFila = ANCHO_PX - mm(4) - mm(21) - mm(1.2) - xInfo - mm(1.5);
        for (Map.Entry<String, String> e : filas.entrySet()) {
            g.setColor(DORADO_TEXTO);
            texto(g, e.getKey(), true, 4.3, xInfo, y, anchoFila);
            g.setColor(TINTA);
            texto(g, e.getValue(), true, 7.6, xInfo, y + mm(3.1), anchoFila);
            y += mm(7.0);
        }

        // ---- código QR en una placa blanca de alto contraste
        int lado = (int) mm(21);
        double qx = ANCHO_PX - mm(4) - lado;
        double qy = mm(27.5);
        g.setColor(Color.WHITE);
        g.fill(new RoundRectangle2D.Double(qx - mm(0.6), qy - mm(0.6), lado + mm(1.2), lado + mm(1.2), mm(2), mm(2)));
        g.setColor(Tema.BORDE_TARJETA);
        g.setStroke(new java.awt.BasicStroke(2f));
        g.draw(new RoundRectangle2D.Double(qx - mm(0.6), qy - mm(0.6), lado + mm(1.2), lado + mm(1.2), mm(2), mm(2)));
        g.drawImage(generarQr(contenidoQr(a), lado), (int) qx, (int) qy, null);

        // ---- pie
        g.setColor(ESMERALDA);
        g.fillRect(0, (int) mm(50.6), ANCHO_PX, ALTO_PX - (int) mm(50.6));
        g.setColor(DORADO);
        g.fillRect(0, (int) mm(50.6), ANCHO_PX, (int) Math.max(2, mm(0.4)));
        g.setColor(Color.WHITE);
        centrado(g, "Presenta este carnet en cada entrenamiento  ·  Trujillo, Perú", false, 4.8,
                0, ANCHO_PX, mm(52.9));
    }

    // ================================================================ utilidades de dibujo

    /** Texto en una línea que se achica hasta caber en {@code ancho}; si aún no entra, lo corta con "…". */
    private static void texto(Graphics2D g, String s, boolean negrita, double puntos, double x, double yBase,
            double ancho) {
        Font f = ajustada(g, s, negrita, puntos, ancho);
        g.setFont(f);
        g.drawString(recortar(g.getFontMetrics(f), s, ancho), (float) x, (float) yBase);
    }

    private static void centrado(Graphics2D g, String s, boolean negrita, double puntos, double x, double ancho,
            double yBase) {
        Font f = ajustada(g, s, negrita, puntos, ancho);
        g.setFont(f);
        FontMetrics fm = g.getFontMetrics(f);
        String t = recortar(fm, s, ancho);
        g.drawString(t, (float) (x + (ancho - fm.stringWidth(t)) / 2), (float) yBase);
    }

    private static void nombre(Graphics2D g, String nombre, double x, double yTope, double ancho) {
        Font una = ajustada(g, nombre, true, 10, ancho);
        FontMetrics fm = g.getFontMetrics(una);
        if (fm.stringWidth(nombre) <= ancho) {
            g.setFont(una);
            g.drawString(nombre, (float) x, (float) (yTope + mm(5.6)));
            return;
        }
        // Dos líneas: se corta en el espacio más cercano a la mitad.
        Font f = fuente(true, 8.4);
        g.setFont(f);
        fm = g.getFontMetrics(f);
        int mitad = nombre.length() / 2;
        int corte = -1;
        for (int i = 0; i < nombre.length(); i++) {
            if (nombre.charAt(i) == ' ' && (corte < 0 || Math.abs(i - mitad) < Math.abs(corte - mitad))) {
                corte = i;
            }
        }
        String l1 = corte < 0 ? nombre : nombre.substring(0, corte);
        String l2 = corte < 0 ? "" : nombre.substring(corte + 1);
        g.drawString(recortar(fm, l1, ancho), (float) x, (float) (yTope + mm(3.9)));
        g.drawString(recortar(fm, l2, ancho), (float) x, (float) (yTope + mm(8.2)));
    }

    private static Font ajustada(Graphics2D g, String s, boolean negrita, double puntos, double ancho) {
        double pt = puntos;
        Font f = fuente(negrita, pt);
        while (pt > puntos * 0.62 && g.getFontMetrics(f).stringWidth(s) > ancho) {
            pt -= 0.2;
            f = fuente(negrita, pt);
        }
        return f;
    }

    private static String recortar(FontMetrics fm, String s, double ancho) {
        if (fm.stringWidth(s) <= ancho) {
            return s;
        }
        String t = s;
        while (t.length() > 1 && fm.stringWidth(t + "…") > ancho) {
            t = t.substring(0, t.length() - 1);
        }
        return t.trim() + "…";
    }

    private static BufferedImage leerFoto(String ruta) {
        if (ruta == null || ruta.trim().isEmpty()) {
            return null;
        }
        try {
            File f = new File(ruta.trim());
            return f.isFile() ? ImageIO.read(f) : null;
        } catch (IOException ex) {
            return null;
        }
    }

    private static java.awt.Image logo() {
        byte[] bytes = EmailTemplateService.logo();
        if (bytes == null) {
            return null;
        }
        try {
            return ImageIO.read(new java.io.ByteArrayInputStream(bytes));
        } catch (IOException ex) {
            return null;
        }
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }

    private static String vacioPor(String s, String alterno) {
        return s == null || s.trim().isEmpty() ? alterno : s.trim();
    }

    // ================================================================ correo al apoderado

    /** ¿El alumno tiene un correo de apoderado válido para recibir el carnet? */
    public static boolean tieneCorreo(Alumno a) {
        return a != null && Contactos.correoValido(a.getCorreo());
    }

    /**
     * Envía el carnet en PDF adjunto al correo del apoderado. Bloquea: llamar fuera del hilo de Swing.
     *
     * @throws IllegalStateException si el alumno no tiene correo válido o el SMTP no está configurado
     */
    public static void enviarPorCorreo(Alumno a) throws Exception {
        enviarPorCorreo(a, a == null ? "" : a.getCorreo());
    }

    /** Igual que {@link #enviarPorCorreo(Alumno)} pero a un destino explícito (p. ej. corregido en el cuadro). */
    public static void enviarPorCorreo(Alumno a, String destino) throws Exception {
        if (a == null || !Contactos.correoValido(destino)) {
            throw new IllegalStateException("el alumno no tiene un correo de apoderado válido");
        }
        ServicioCorreo correo = ServicioCorreo.desdeConfiguracion();
        if (!correo.estaConfigurado()) {
            throw new IllegalStateException("el correo (SMTP) no está configurado en config.properties");
        }
        byte[] pdf = generarCarnetPdf(a);
        Map<String, String> ficha = new LinkedHashMap<>();
        ficha.put("Alumno", a.getNombreCompleto());
        ficha.put("Código", a.getId());
        ficha.put("DNI", vacioPor(a.getDni(), "no registrado"));
        ficha.put("Sede", vacioPor(DatosCompartidos.nombreSede(a.getSedeId()), "—"));
        String apoderado = vacioPor(a.getApoderado(), "apoderado(a)");
        String html = EmailTemplateService.construir("Carnet digital del alumno", "Para: " + apoderado,
                "Adjuntamos el carnet de " + a.getNombreCompleto() + " en PDF. Tráigalo (impreso o en el celular) "
                + "a cada entrenamiento: el código QR permite registrar su asistencia al instante.",
                ficha, "ID " + a.getId(), EmailTemplateService.Tono.INSTITUCIONAL);
        correo.enviarConAdjunto(destino.trim(), "Carnet digital · " + a.getNombreCompleto()
                + " · Madrid Trujillo", html, "Carnet_" + a.getId() + ".pdf", pdf);
    }
}
