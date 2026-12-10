package com.cdtm.erp.service;

import com.cdtm.erp.model.Alumno;
import com.cdtm.erp.model.CentroCosto;
import com.cdtm.erp.model.ContratoAlquiler;
import com.cdtm.erp.model.CuotaPension;
import com.cdtm.erp.model.Deporte;
import com.cdtm.erp.model.Horario;
import com.cdtm.erp.model.MovimientoCaja;
import com.cdtm.erp.model.Sede;
import com.cdtm.erp.model.Venta;
import com.cdtm.erp.model.VentaDetalle;
import com.cdtm.erp.util.Contactos;
import com.cdtm.erp.util.Formato;
import com.cdtm.erp.util.GeneradorPdfContrato;
import com.lowagie.text.Chunk;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfGState;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.text.Normalizer;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;

/**
 * Documentos PDF institucionales con OpenPDF: Recibo de Ingreso oficial (media carta A5 horizontal o ticket
 * térmico de 80 mm), Ficha de Matrícula y Contrato de Alquiler de Sede.
 * <p>
 * Los generadores {@code generar...Pdf} reciben los datos ya resueltos y devuelven los bytes del PDF; las
 * fábricas {@code recibo...} arman esos datos desde Caja Chica o el POS. El N.° de recibo sale del id del
 * movimiento de Caja ({@link #numeroRecibo(int)}), por lo que es único, correlativo y estable aunque varias PC
 * usen la misma base.
 */
public final class PdfDocumentService {

    // ---------------------------------------------------------------- datos oficiales de la empresa
    public static final String RAZON_SOCIAL = "Consorcio Deportivo Madrid Trujillo G & D S.A.C.";
    public static final String RUC = "20614683369";
    public static final String DIRECCION_FISCAL = "Cal. Ignacio de Aldama N.° 961, La Esperanza, Trujillo";
    public static final String TELEFONO = "999330162";
    public static final String FACEBOOK = "Madrid de Trujillo E.F.";
    public static final String NOMBRE_ACADEMIA = "ACADEMIA \"MADRID TRUJILLO\"";
    public static final String PROMOTOR = "Prof. Gustavo Ruiz";
    public static final String ADMINISTRADORA = "Diandra Cancino";
    public static final String[] LEMAS = {
        "Promocionando el deporte en los niños", "Haz tus sueños realidad", "Únete a la fuerza verde"};

    /** N.° del primer recibo (movimiento de caja con id 1). */
    public static final int PRIMER_NUMERO_RECIBO = 5570;

    private static final Color VERDE = new Color(0x14, 0x63, 0x3F);
    private static final Color VERDE_OSC = new Color(0x0B, 0x3D, 0x2A);
    private static final Color VERDE_CLARO = new Color(0xE3, 0xF1, 0xE8);
    private static final Color ROJO = new Color(0xC0, 0x1F, 0x2D);
    private static final Color TEXTO = new Color(0x17, 0x23, 0x1C);
    private static final Color GRIS = new Color(0x5B, 0x66, 0x60);
    private static final Color AZUL_TINTA = new Color(0x1A, 0x2F, 0x6B);

    private static final String[] MESES = {"enero", "febrero", "marzo", "abril", "mayo", "junio", "julio",
        "agosto", "septiembre", "octubre", "noviembre", "diciembre"};

    /** Tamaño del papel del recibo. */
    public enum FormatoRecibo {
        MEDIA_CARTA("Media carta (A5 horizontal)"),
        TICKET_80MM("Ticket térmico 80 mm");

        private final String etiqueta;

        FormatoRecibo(String etiqueta) {
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    /** Datos que se imprimen en el recibo; las casillas se marcan según correspondan. */
    public static final class DatosRecibo {

        /** N.° correlativo de 6 dígitos (ej. 005570); vacío si el movimiento aún no se guardó. */
        public String numero = "";
        public LocalDate fecha = LocalDate.now();
        public String recibiDe = "";
        public double importe;
        public boolean inscripcion;
        public boolean pension;
        public boolean uniforme;
        public boolean futbol;
        public boolean voley;
        public String detalle = "";
        public String sede = "";
        public boolean yape;
        public boolean transferencia;
        public boolean efectivo;
        /** Medio fuera de los tres del talonario (ej. Tarjeta): se imprime como casilla adicional. */
        public String otroMedio = "";
        /** Fecha de Próximo Pago (F.P.P.); puede ser nula. */
        public LocalDate proximoPago;
        public boolean anulado;
        /** Disciplina (deporte) del alumno inscrito; se marca sola entre las registradas en el ERP. */
        public String disciplina = "";
        /** Datos de contacto del alumno/apoderado para enviar el recibo por correo o WhatsApp. */
        public String correo = "";
        public String celular = "";
        public String alumno = "";

        /** Marca la casilla del medio de pago según el texto guardado en Caja. */
        public void aplicarMedio(String medio) {
            String m = normalizar(medio);
            if (m.contains("yape") || m.contains("plin")) {
                yape = true;
            } else if (m.contains("transf") || m.contains("banco") || m.contains("deposito")) {
                transferencia = true;
            } else if (m.contains("efectivo") || m.isEmpty()) {
                efectivo = true;
            } else {
                otroMedio = medio.trim();
            }
        }
    }

    private PdfDocumentService() {
    }

    // ================================================================ utilidades de datos

    /** N.° de recibo de 6 dígitos a partir del id del movimiento de Caja (id 1 = 005570). */
    public static String numeroRecibo(int idCaja) {
        return String.format(Locale.ROOT, "%06d", PRIMER_NUMERO_RECIBO - 1 + idCaja);
    }

    /** Convierte un monto a letras en soles: {@code 150.00} = "Ciento cincuenta con 00/100 soles". */
    public static String numeroALetras(double monto) {
        long soles = (long) Math.floor(monto + 1e-9);
        int centimos = (int) Math.round((monto - soles) * 100);
        if (centimos >= 100) {
            soles++;
            centimos = 0;
        }
        String letras = letras(soles);
        return Character.toUpperCase(letras.charAt(0)) + letras.substring(1)
                + String.format(Locale.ROOT, " con %02d/100 soles", centimos);
    }

    private static final String[] UNIDADES = {"", "un", "dos", "tres", "cuatro", "cinco", "seis", "siete", "ocho",
        "nueve", "diez", "once", "doce", "trece", "catorce", "quince", "dieciséis", "diecisiete", "dieciocho",
        "diecinueve", "veinte", "veintiún", "veintidós", "veintitrés", "veinticuatro", "veinticinco",
        "veintiséis", "veintisiete", "veintiocho", "veintinueve"};
    private static final String[] DECENAS = {"", "", "", "treinta", "cuarenta", "cincuenta", "sesenta", "setenta",
        "ochenta", "noventa"};
    private static final String[] CENTENAS = {"", "ciento", "doscientos", "trescientos", "cuatrocientos",
        "quinientos", "seiscientos", "setecientos", "ochocientos", "novecientos"};

    private static String letras(long n) {
        if (n == 0) {
            return "cero";
        }
        if (n >= 1_000_000_000_000L) {
            return String.valueOf(n);
        }
        StringBuilder sb = new StringBuilder();
        long millones = n / 1_000_000L;
        long resto = n % 1_000_000L;
        if (millones > 0) {
            sb.append(millones == 1 ? "un millón" : letrasMenorMillon(millones) + " millones");
        }
        if (resto > 0) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(letrasMenorMillon(resto));
        }
        return sb.toString();
    }

    /** 1 a 999 999; el "uno" final se apocopa ("un", "veintiún") porque va antes de mil, soles o millones. */
    private static String letrasMenorMillon(long n) {
        long miles = n / 1000;
        long resto = n % 1000;
        StringBuilder sb = new StringBuilder();
        if (miles > 0) {
            sb.append(miles == 1 ? "mil" : letrasMenorMil((int) miles) + " mil");
        }
        if (resto > 0) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(letrasMenorMil((int) resto));
        }
        return sb.toString();
    }

    private static String letrasMenorMil(int n) {
        if (n == 100) {
            return "cien";
        }
        StringBuilder sb = new StringBuilder();
        int c = n / 100;
        int r = n % 100;
        if (c > 0) {
            sb.append(CENTENAS[c]);
        }
        if (r > 0) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            if (r < 30) {
                sb.append(UNIDADES[r]);
            } else {
                sb.append(DECENAS[r / 10]);
                if (r % 10 > 0) {
                    sb.append(" y ").append(UNIDADES[r % 10]);
                }
            }
        }
        return sb.toString();
    }

    static String normalizar(String s) {
        if (s == null) {
            return "";
        }
        return Normalizer.normalize(s, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).trim();
    }

    private static String nz(String s) {
        return s == null ? "" : s.trim();
    }

    private static boolean vacio(String s) {
        return s == null || s.trim().isEmpty();
    }

    /** "Trujillo, 09 de diciembre del 2026". */
    public static String fechaLarga(LocalDate f) {
        LocalDate d = f == null ? LocalDate.now() : f;
        return String.format(Locale.ROOT, "Trujillo, %02d de %s del %d", d.getDayOfMonth(), MESES[d.getMonthValue() - 1],
                d.getYear());
    }

    // ================================================================ fábricas de datos del recibo

    /** Alumno al que corresponde un ingreso de Caja (el detalle empieza con su código o lo contiene). */
    public static Alumno alumnoDeMovimiento(MovimientoCaja m) {
        String det = nz(m.getDetalle());
        if (det.isEmpty()) {
            return null;
        }
        for (Alumno a : DatosCompartidos.ALUMNOS) {
            if (!vacio(a.getId()) && det.contains(a.getId())) {
                return a;
            }
        }
        return null;
    }

    /** Alumno asociado a un cliente del POS, si su documento coincide con el DNI del alumno o del apoderado. */
    public static Alumno alumnoDeVenta(Venta v) {
        String doc = nz(v.getClienteDoc());
        if (doc.isEmpty()) {
            return null;
        }
        for (Alumno a : DatosCompartidos.ALUMNOS) {
            if (doc.equals(nz(a.getDni())) || doc.equals(nz(a.getApoderadoDni()))) {
                return a;
            }
        }
        return null;
    }

    /** Correo del apoderado del alumno, o cadena vacía. */
    public static String correoApoderado(Alumno a) {
        return a == null ? "" : nz(a.getCorreo());
    }

    public static DatosRecibo reciboDesdeMovimiento(MovimientoCaja m) {
        String origen = nz(m.getOrigen());
        if (origen.startsWith("pos|")) {
            String comprobante = origen.substring(4);
            for (Venta v : DatosCompartidos.VENTAS) {
                if (comprobante.equals(v.getComprobanteCompleto())) {
                    return reciboDesdeVenta(v);
                }
            }
        }
        DatosRecibo d = new DatosRecibo();
        Integer id = DatosCompartidos.idCaja(m);
        d.numero = id == null ? "" : numeroRecibo(id);
        d.fecha = m.getFecha();
        d.importe = m.getMonto();
        d.sede = DatosCompartidos.nombreSede(m.getSedeId());
        d.aplicarMedio(m.getMedioPago());

        String concepto = nz(m.getConcepto());
        String c = normalizar(concepto);
        d.inscripcion = c.contains("matricula") || c.contains("inscripcion");
        d.pension = c.contains("pension") || c.contains("mensualidad");
        d.uniforme = c.contains("indumentaria") || c.contains("uniforme");

        Alumno a = alumnoDeMovimiento(m);
        StringBuilder det = new StringBuilder(concepto);
        if (a != null) {
            d.recibiDe = quienPaga(a);
            marcarDisciplina(d, a);
            String periodo = periodoDeCuota(a, concepto);
            if (!periodo.isEmpty()) {
                det.append(" · ").append(periodo);
            }
            det.append(" · ").append(a.getNombreCompleto());
            if (d.pension) {
                d.proximoPago = proximoPago(a, m.getFecha());
            }
        } else {
            d.recibiDe = nz(m.getDetalle()).isEmpty() ? "" : nz(m.getDetalle());
            if (!d.recibiDe.isEmpty()) {
                det.append(" · ").append(d.recibiDe);
            }
        }
        d.detalle = det.toString();
        return d;
    }

    public static DatosRecibo reciboDesdeVenta(Venta v) {
        return reciboDesdeVenta(v, null);
    }

    /** Busca un alumno por nombre sin distinguir tildes ni mayúsculas (coincidencia exacta o parcial). */
    public static Alumno buscarAlumnoPorNombre(String nombre) {
        String n = normalizar(nombre).replaceAll("\\s+", " ");
        if (n.isEmpty() || n.equals("publico general")) {
            return null;
        }
        Alumno parcial = null;
        for (Alumno a : DatosCompartidos.ALUMNOS) {
            String an = normalizar(a.getNombreCompleto()).replaceAll("\\s+", " ");
            if (an.equals(n)) {
                return a;
            }
            if (parcial == null && !an.isEmpty() && (an.contains(n) || n.contains(an))) {
                parcial = a;
            }
        }
        return parcial;
    }

    /** Recibo de venta; {@code elegido} es el alumno escogido en el POS (si no, se deduce por DNI o por nombre). */
    public static DatosRecibo reciboDesdeVenta(Venta v, Alumno elegido) {
        DatosRecibo d = new DatosRecibo();
        MovimientoCaja mov = DatosCompartidos.movimientoPOS(v.getComprobanteCompleto());
        Integer id = mov == null ? null : DatosCompartidos.idCaja(mov);
        d.numero = id == null ? "" : numeroRecibo(id);
        d.fecha = v.getFechaHora() == null ? LocalDate.now() : v.getFechaHora().toLocalDate();
        d.importe = v.getTotal();
        d.sede = DatosCompartidos.nombreSede(v.getSedeId());
        d.aplicarMedio(v.getMedioPago());
        d.uniforme = true;
        d.anulado = v.isAnulada();
        Alumno a = elegido != null ? elegido : alumnoDeVenta(v);
        if (a == null) {
            a = buscarAlumnoPorNombre(v.getClienteNombre());
        }
        d.recibiDe = nz(v.getClienteNombre());
        if (a != null) {
            marcarDisciplina(d, a);
            d.recibiDe = quienPaga(a);
        }
        StringBuilder det = new StringBuilder();
        if (v.getDetalles() != null) {
            for (VentaDetalle x : v.getDetalles()) {
                if (det.length() > 0) {
                    det.append(", ");
                }
                det.append(x.getCantidad()).append(" x ").append(nz(x.getProductoNombre()));
            }
        }
        d.detalle = det.length() == 0 ? "Venta " + v.getComprobanteCompleto()
                : det + " (" + v.getComprobanteCompleto() + ")";
        return d;
    }

    private static String quienPaga(Alumno a) {
        String apo = nz(a.getApoderado());
        return apo.isEmpty() ? a.getNombreCompleto() : apo + " (apoderado de " + a.getNombreCompleto() + ")";
    }

    private static void marcarDisciplina(DatosRecibo d, Alumno a) {
        String nombreDep = DatosCompartidos.nombreDeporte(a.getDeporteId());
        if (vacio(a.getDeporteId()) || "-".equals(nombreDep) || vacio(nombreDep)) {
            // Sin deporte en memoria: se consulta el registro completo en la base por id
            Alumno bd = vacio(a.getId()) ? null : DatosCompartidos.buscarAlumno(a.getId());
            if (bd != null) {
                nombreDep = DatosCompartidos.nombreDeporte(bd.getDeporteId());
                if (vacio(a.getCorreo())) {
                    a = bd;
                }
            }
        }
        d.disciplina = "-".equals(nombreDep) ? "" : nz(nombreDep);
        String dep = normalizar(d.disciplina);
        d.futbol = dep.contains("futbol");
        d.voley = dep.contains("voley");
        d.alumno = nz(a.getNombreCompleto());
        d.correo = correoApoderado(a);
        d.celular = Contactos.celular(a.getCelular());
    }

    /** Disciplinas que se imprimen como casillas: todas las del ERP (o Fútbol/Vóley si aún no hay), más la del alumno. */
    static List<String> disciplinasDelRecibo(DatosRecibo d) {
        List<String> l = new ArrayList<>();
        for (Deporte dep : DatosCompartidos.DEPORTES) {
            agregarDisciplina(l, dep.getNombre());
        }
        if (l.isEmpty()) {
            l.add("Fútbol");
            l.add("Vóley");
        }
        agregarDisciplina(l, d.disciplina);
        if (d.futbol) {
            agregarDisciplina(l, "Fútbol");
        }
        if (d.voley) {
            agregarDisciplina(l, "Vóley");
        }
        return l;
    }

    private static void agregarDisciplina(List<String> l, String nombre) {
        if (vacio(nombre)) {
            return;
        }
        String n = normalizar(nombre);
        for (String x : l) {
            if (normalizar(x).equals(n)) {
                return;
            }
        }
        l.add(nombre.trim());
    }

    static boolean disciplinaMarcada(DatosRecibo d, String nombre) {
        String n = normalizar(nombre);
        String alu = normalizar(d.disciplina);
        if (!alu.isEmpty() && !n.isEmpty() && (alu.equals(n) || alu.contains(n) || n.contains(alu))) {
            return true;
        }
        return (d.futbol && n.contains("futbol")) || (d.voley && n.contains("voley"));
    }

    /** Dibuja las casillas de disciplina saltando de línea al llegar a {@code xMax}; devuelve cuántas líneas usó. */
    private static int dibujarDisciplinas(Lienzo c, DatosRecibo d, float xInicio, float xVuelta, float y, float xMax,
            float tam, float gap, float salto) {
        float x = xInicio;
        float yy = y;
        int lineas = 1;
        for (String nombre : disciplinasDelRecibo(d)) {
            float ancho = tam + 2.5f + c.ancho(nombre, tam, true);
            if (x > xVuelta && x + ancho > xMax) {
                x = xVuelta;
                yy -= salto;
                lineas++;
            }
            x += c.casilla(nombre, disciplinaMarcada(d, nombre), x, yy, tam) + gap;
        }
        return lineas;
    }

    private static final Pattern CUOTA = Pattern.compile("Cuota #(\\d+)");

    private static String periodoDeCuota(Alumno a, String concepto) {
        Matcher mt = CUOTA.matcher(concepto);
        if (!mt.find()) {
            return "";
        }
        int numero = Integer.parseInt(mt.group(1));
        for (CuotaPension c : DatosCompartidos.listarCuotasAlumno(a.getId())) {
            if (c.getNumeroCuota() == numero && c.getFechaVencimiento() != null) {
                LocalDate f = c.getFechaVencimiento();
                return "Pensión de " + MESES[f.getMonthValue() - 1] + " " + f.getYear();
            }
        }
        return "";
    }

    /** Vencimiento de la próxima cuota pendiente; si no hay plan de cuotas, un mes después del pago. */
    private static LocalDate proximoPago(Alumno a, LocalDate fechaPago) {
        LocalDate mejor = null;
        LocalDate masAntigua = null;
        for (CuotaPension c : DatosCompartidos.listarCuotasAlumno(a.getId())) {
            if (CuotaPension.ESTADO_PAGADA.equals(c.getEstado()) || c.getFechaVencimiento() == null) {
                continue;
            }
            LocalDate f = c.getFechaVencimiento();
            if (masAntigua == null || f.isBefore(masAntigua)) {
                masAntigua = f;
            }
            if (f.isAfter(fechaPago) && (mejor == null || f.isBefore(mejor))) {
                mejor = f;
            }
        }
        if (mejor != null) {
            return mejor;
        }
        if (masAntigua != null) {
            return masAntigua;
        }
        return fechaPago.plusMonths(1);
    }

    // ================================================================ A) RECIBO DE INGRESO

    /** Genera el Recibo de Ingreso oficial y devuelve los bytes del PDF. */
    public static byte[] generarReciboIngresoPdf(DatosRecibo d, FormatoRecibo formato) throws IOException {
        try {
            Image escudo = cargarEscudo();
            Rectangle pagina;
            if (formato == FormatoRecibo.TICKET_80MM) {
                float ancho = 226.77f;                       // 80 mm
                float medido = dibujarTicket(new Lienzo(null), d, null, ancho, 4000f);
                pagina = new Rectangle(ancho, 4000f - medido + 12f);
            } else {
                pagina = PageSize.A5.rotate();
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document doc = new Document(pagina, 0, 0, 0, 0);
            doc.addTitle("Recibo de Ingreso N° " + d.numero);
            doc.addAuthor(RAZON_SOCIAL);
            PdfWriter w = PdfWriter.getInstance(doc, out);
            doc.open();
            Lienzo c = new Lienzo(w.getDirectContent());
            if (formato == FormatoRecibo.TICKET_80MM) {
                dibujarTicket(c, d, escudo, pagina.getWidth(), pagina.getHeight());
            } else {
                dibujarMediaCarta(c, d, escudo, pagina.getWidth(), pagina.getHeight());
            }
            w.setPageEmpty(false);
            doc.close();
            return out.toByteArray();
        } catch (DocumentException ex) {
            throw new IOException("No se pudo generar el recibo PDF: " + ex.getMessage(), ex);
        }
    }

    private static Image cargarEscudo() {
        try (InputStream in = PdfDocumentService.class.getResourceAsStream("/recursos/escudo.png")) {
            return in == null ? null : Image.getInstance(in.readAllBytes());
        } catch (IOException | RuntimeException ex) {
            return null;
        }
    }

    /** Lienzo con las primitivas de dibujo; sin contenido ({@code cb == null}) solo mide. */
    private static final class Lienzo {

        final PdfContentByte cb;
        final BaseFont reg;
        final BaseFont neg;

        Lienzo(PdfContentByte cb) throws DocumentException, IOException {
            this.cb = cb;
            this.reg = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, BaseFont.NOT_EMBEDDED);
            this.neg = BaseFont.createFont(BaseFont.HELVETICA_BOLD, BaseFont.WINANSI, BaseFont.NOT_EMBEDDED);
        }

        float ancho(String s, float tam, boolean negrita) {
            return (negrita ? neg : reg).getWidthPoint(s, tam);
        }

        void texto(String s, float x, float y, float tam, boolean negrita, Color color) {
            if (cb == null || s == null || s.isEmpty()) {
                return;
            }
            cb.beginText();
            cb.setFontAndSize(negrita ? neg : reg, tam);
            cb.setColorFill(color);
            cb.setTextMatrix(x, y);
            cb.showText(s);
            cb.endText();
        }

        void centrado(String s, float xCentro, float y, float tam, boolean negrita, Color color) {
            texto(s, xCentro - ancho(s, tam, negrita) / 2f, y, tam, negrita, color);
        }

        void derecha(String s, float xDer, float y, float tam, boolean negrita, Color color) {
            texto(s, xDer - ancho(s, tam, negrita), y, tam, negrita, color);
        }

        void linea(float x1, float y1, float x2, float y2, float grosor, Color color, boolean punteada) {
            if (cb == null) {
                return;
            }
            cb.saveState();
            cb.setLineWidth(grosor);
            cb.setColorStroke(color);
            if (punteada) {
                cb.setLineDash(2f, 2f, 0f);
            }
            cb.moveTo(x1, y1);
            cb.lineTo(x2, y2);
            cb.stroke();
            cb.restoreState();
        }

        void rect(float x, float y, float w, float h, float grosor, Color borde, Color relleno, float radio) {
            if (cb == null) {
                return;
            }
            cb.saveState();
            if (radio > 0) {
                cb.roundRectangle(x, y, w, h, radio);
            } else {
                cb.rectangle(x, y, w, h);
            }
            if (relleno != null) {
                cb.setColorFill(relleno);
                if (borde != null) {
                    cb.setColorStroke(borde);
                    cb.setLineWidth(grosor);
                    cb.fillStroke();
                } else {
                    cb.fill();
                }
            } else if (borde != null) {
                cb.setColorStroke(borde);
                cb.setLineWidth(grosor);
                cb.stroke();
            }
            cb.restoreState();
        }

        void imagen(Image img, float x, float y, float alto) {
            if (cb == null || img == null) {
                return;
            }
            float ancho = alto * img.getWidth() / img.getHeight();
            try {
                cb.addImage(img, ancho, 0, 0, alto, x, y);
            } catch (DocumentException ex) {
                // el escudo es decorativo: sin imagen el recibo sigue siendo válido
            }
        }

        /** Casilla cuadrada con etiqueta; devuelve el ancho total ocupado. */
        float casilla(String etiqueta, boolean marcada, float x, float y, float tam) {
            float lado = tam - 0.5f;
            rect(x, y - 1.2f, lado, lado, 0.8f, TEXTO, Color.WHITE, 0);
            if (marcada) {
                linea(x + 1.6f, y + 0.4f, x + lado - 1.6f, y + lado - 2.2f, 1.2f, ROJO, false);
                linea(x + 1.6f, y + lado - 2.2f, x + lado - 1.6f, y + 0.4f, 1.2f, ROJO, false);
            }
            texto(etiqueta, x + lado + 3f, y, tam, marcada, TEXTO);
            return lado + 3f + ancho(etiqueta, tam, marcada);
        }

        /** Texto reducido hasta caber en {@code max} (mínimo 6 pt) y cortado con puntos suspensivos si aún no cabe. */
        String ajustar(String s, float max, float[] tamEnSalida, float tamInicial) {
            float tam = tamInicial;
            while (tam > 6f && ancho(s, tam, false) > max) {
                tam -= 0.5f;
            }
            tamEnSalida[0] = tam;
            String t = s;
            while (t.length() > 1 && ancho(t, tam, false) > max) {
                t = t.substring(0, t.length() - 1);
            }
            return t.length() < s.length() ? t.substring(0, Math.max(0, t.length() - 1)) + "…" : t;
        }

        /** Ajusta el texto a un ancho máximo, partiendo en líneas por palabras. */
        List<String> envolver(String s, float tam, boolean negrita, float max) {
            List<String> lineas = new ArrayList<>();
            StringBuilder actual = new StringBuilder();
            for (String palabra : s.split("\\s+")) {
                if (palabra.isEmpty()) {
                    continue;
                }
                String prueba = actual.length() == 0 ? palabra : actual + " " + palabra;
                if (ancho(prueba, tam, negrita) <= max || actual.length() == 0) {
                    actual = new StringBuilder(prueba);
                    while (ancho(actual.toString(), tam, negrita) > max && actual.length() > 1) {
                        // palabra más larga que la línea: se parte por caracteres
                        int corte = actual.length() - 1;
                        while (corte > 1 && ancho(actual.substring(0, corte), tam, negrita) > max) {
                            corte--;
                        }
                        lineas.add(actual.substring(0, corte));
                        actual = new StringBuilder(actual.substring(corte));
                    }
                } else {
                    lineas.add(actual.toString());
                    actual = new StringBuilder(palabra);
                }
            }
            if (actual.length() > 0 || lineas.isEmpty()) {
                lineas.add(actual.toString());
            }
            return lineas;
        }
    }

    /** Campo con línea: etiqueta a la izquierda y valor escrito sobre la línea. */
    private static void campoLinea(Lienzo c, String etiqueta, String valor, float x, float y, float xFin) {
        c.texto(etiqueta, x, y, 9.5f, true, VERDE_OSC);
        float xv = x + c.ancho(etiqueta, 9.5f, true) + 5f;
        c.linea(xv, y - 2.5f, xFin, y - 2.5f, 0.6f, GRIS, true);
        float[] tam = new float[1];
        String v = c.ajustar(valor, xFin - xv - 4f, tam, 10.5f);
        c.texto(v, xv + 2f, y, tam[0], false, AZUL_TINTA);
    }

    private static void dibujarMediaCarta(Lienzo c, DatosRecibo d, Image escudo, float w, float h) {
        final float margen = 14f;
        c.rect(margen, margen, w - 2 * margen, h - 2 * margen, 1.6f, VERDE, null, 8f);

        // ---- encabezado
        c.imagen(escudo, 28f, h - 100f, 72f);
        float xt = 92f;
        c.texto(NOMBRE_ACADEMIA, xt, h - 50f, 19f, true, VERDE);
        c.texto("Consorcio Deportivo Madrid Trujillo G & D S.A.C. · RUC " + RUC, xt, h - 67f, 8.2f, true, TEXTO);
        c.texto("Telef.: " + TELEFONO + " · FB: " + FACEBOOK, xt, h - 79f, 8.2f, false, GRIS);

        float bx = w - 28f - 150f;
        c.rect(bx, h - 70f, 150f, 46f, 1.2f, VERDE, null, 5f);
        c.rect(bx, h - 40f, 150f, 16f, 0f, null, VERDE, 5f);
        c.rect(bx, h - 40f, 150f, 8f, 0f, null, VERDE, 0f);
        c.centrado("RECIBO DE INGRESO", bx + 75f, h - 36.5f, 9.5f, true, Color.WHITE);
        c.centrado("N° " + (d.numero.isEmpty() ? "------" : d.numero), bx + 75f, h - 62f, 17f, true, ROJO);
        c.rect(bx, h - 98f, 150f, 24f, 1.2f, VERDE, VERDE_CLARO, 5f);
        c.texto("IMPORTE:", bx + 8f, h - 90f, 8.5f, true, VERDE_OSC);
        c.derecha(Formato.dinero(d.importe), bx + 142f, h - 91f, 12.5f, true, TEXTO);
        c.linea(margen + 8f, h - 108f, w - margen - 8f, h - 108f, 1f, VERDE, false);

        // ---- cuerpo
        float xi = 30f;
        float xf = w - 30f;
        float y = h - 132f;
        campoLinea(c, "Recibí de:", d.recibiDe, xi, y, xf);
        y -= 28f;
        campoLinea(c, "La cantidad de:", numeroALetras(d.importe), xi, y, xf);
        y -= 28f;

        c.texto("Por concepto de:", xi, y, 9.5f, true, VERDE_OSC);
        float x = xi + c.ancho("Por concepto de:", 9.5f, true) + 10f;
        x += c.casilla("Inscripción", d.inscripcion, x, y, 9f) + 10f;
        x += c.casilla("Pensión", d.pension, x, y, 9f) + 10f;
        c.casilla("Uniforme", d.uniforme, x, y, 9f);
        float xd = 345f;
        c.texto("Disciplina:", xd, y, 9.5f, true, VERDE_OSC);
        x = xd + c.ancho("Disciplina:", 9.5f, true) + 8f;
        dibujarDisciplinas(c, d, x, xd, y, w - 30f, 9f, 10f, 11f);
        y -= 28f;

        campoLinea(c, "Detalle del pago:", d.detalle, xi, y, 400f);
        campoLinea(c, "Sede:", d.sede, 412f, y, xf);
        y -= 30f;

        c.texto("Medio de pago:", xi, y, 9.5f, true, VERDE_OSC);
        x = xi + c.ancho("Medio de pago:", 9.5f, true) + 10f;
        x += c.casilla("YAPE", d.yape, x, y, 9f) + 10f;
        x += c.casilla("Transf. Banco", d.transferencia, x, y, 9f) + 10f;
        x += c.casilla("Efectivo", d.efectivo, x, y, 9f) + 10f;
        if (!d.otroMedio.isEmpty()) {
            c.casilla(d.otroMedio, true, x, y, 9f);
        }
        float fx = w - 30f - 118f;
        c.rect(fx, y - 9f, 118f, 24f, 1f, VERDE, null, 4f);
        c.texto("F.P.P.", fx + 6f, y + 1f, 8.5f, true, VERDE_OSC);
        c.derecha(d.proximoPago == null ? "" : Formato.fecha(d.proximoPago), fx + 112f, y + 1f, 10.5f, true, AZUL_TINTA);
        c.centrado("Fecha de Próximo Pago", fx + 59f, y - 17.5f, 6.2f, false, GRIS);
        y -= 38f;

        c.derecha(fechaLarga(d.fecha), xf, y, 10f, false, TEXTO);

        // ---- firmas
        float yf = 96f;
        firma(c, PROMOTOR, "PROMOTOR", 70f, 250f, yf);
        firma(c, ADMINISTRADORA, "ADMINISTRADORA", w - 250f, w - 70f, yf);

        // ---- franja inferior con los lemas
        c.rect(margen, margen, w - 2 * margen, 26f, 0f, null, VERDE, 8f);
        c.rect(margen, margen + 12f, w - 2 * margen, 14f, 0f, null, VERDE, 0f);
        String lemas = "\"" + LEMAS[0] + "\"  ·  \"" + LEMAS[1] + "\"  ·  \"" + LEMAS[2] + "\"";
        c.centrado(lemas, w / 2f, margen + 9.5f, 8.3f, true, Color.WHITE);

        if (d.anulado) {
            sello(c, w / 2f, h / 2f, 70f);
        }
    }

    private static void firma(Lienzo c, String nombre, String cargo, float x1, float x2, float y) {
        c.linea(x1, y, x2, y, 0.8f, TEXTO, false);
        float cx = (x1 + x2) / 2f;
        c.centrado(nombre, cx, y - 11f, 9f, true, TEXTO);
        c.centrado(cargo, cx, y - 21f, 8f, false, GRIS);
    }

    private static void sello(Lienzo c, float cx, float cy, float tam) {
        if (c.cb == null) {
            return;
        }
        c.cb.saveState();
        PdfGState transparente = new PdfGState();
        transparente.setFillOpacity(0.22f);
        c.cb.setGState(transparente);
        c.cb.concatCTM(0.9063f, 0.4226f, -0.4226f, 0.9063f, cx, cy);   // rotación de 25°
        c.centrado("ANULADO", 0f, 0f, tam, true, ROJO);
        c.cb.restoreState();
    }

    /**
     * Dibuja el ticket de 80 mm de arriba hacia abajo desde {@code h}; devuelve la ordenada final, que sirve
     * para medir el alto antes de crear la página.
     */
    private static float dibujarTicket(Lienzo c, DatosRecibo d, Image escudo, float w, float h) {
        final float mg = 11f;
        final float ancho = w - 2 * mg;
        float cx = w / 2f;
        float y = h - 10f;

        if (escudo != null) {
            c.imagen(escudo, cx - 14.5f, y - 42f, 42f);
        }
        y -= 52f;
        c.centrado(NOMBRE_ACADEMIA, cx, y - 8f, 11.5f, true, VERDE);
        y -= 20f;
        for (String l : c.envolver("Consorcio Deportivo Madrid Trujillo G & D S.A.C.", 7f, true, ancho)) {
            c.centrado(l, cx, y, 7f, true, TEXTO);
            y -= 9f;
        }
        c.centrado("RUC " + RUC, cx, y, 7f, true, TEXTO);
        y -= 9f;
        c.centrado("Telef.: " + TELEFONO + " · FB: " + FACEBOOK, cx, y, 6.6f, false, GRIS);
        y -= 12f;
        c.linea(mg, y, w - mg, y, 0.7f, GRIS, true);
        y -= 8f;

        // recuadro del recibo
        c.rect(mg, y - 52f, ancho, 52f, 1.2f, VERDE, null, 4f);
        c.rect(mg, y - 16f, ancho, 16f, 0f, null, VERDE, 4f);
        c.rect(mg, y - 16f, ancho, 8f, 0f, null, VERDE, 0f);
        c.centrado("RECIBO DE INGRESO", cx, y - 11.5f, 9f, true, Color.WHITE);
        c.centrado("N° " + (d.numero.isEmpty() ? "------" : d.numero), cx, y - 32f, 15f, true, ROJO);
        c.centrado("IMPORTE: " + Formato.dinero(d.importe), cx, y - 46f, 9.5f, true, TEXTO);
        y -= 66f;

        y = campoTicket(c, "Recibí de:", d.recibiDe, mg, y, ancho);
        y = campoTicket(c, "La cantidad de:", numeroALetras(d.importe), mg, y, ancho);

        c.texto("Por concepto de:", mg, y, 7.4f, true, VERDE_OSC);
        y -= 11f;
        float x = mg;
        x += c.casilla("Inscripción", d.inscripcion, x, y, 7.4f) + 8f;
        x += c.casilla("Pensión", d.pension, x, y, 7.4f) + 8f;
        c.casilla("Uniforme", d.uniforme, x, y, 7.4f);
        y -= 13f;
        c.texto("Disciplina:", mg, y, 7.4f, true, VERDE_OSC);
        x = mg + c.ancho("Disciplina:", 7.4f, true) + 8f;
        int lineasDisc = dibujarDisciplinas(c, d, x, mg, y, w - mg, 7.4f, 8f, 10f);
        y -= 14f + (lineasDisc - 1) * 10f;

        y = campoTicket(c, "Detalle del pago:", d.detalle, mg, y, ancho);
        y = campoTicket(c, "Sede:", d.sede, mg, y, ancho);

        c.texto("Medio de pago:", mg, y, 7.4f, true, VERDE_OSC);
        y -= 11f;
        x = mg;
        x += c.casilla("YAPE", d.yape, x, y, 7.4f) + 8f;
        x += c.casilla("Transf. Banco", d.transferencia, x, y, 7.4f) + 8f;
        c.casilla("Efectivo", d.efectivo, x, y, 7.4f);
        y -= 11f;
        if (!d.otroMedio.isEmpty()) {
            c.casilla(d.otroMedio, true, mg, y, 7.4f);
            y -= 11f;
        }
        y -= 3f;
        c.rect(mg, y - 12f, ancho, 20f, 0.9f, VERDE, null, 3f);
        c.texto("F.P.P. (Fecha de Próximo Pago)", mg + 5f, y - 4f, 6.8f, true, VERDE_OSC);
        c.derecha(d.proximoPago == null ? "" : Formato.fecha(d.proximoPago), w - mg - 5f, y - 4.5f, 9.5f, true, AZUL_TINTA);
        y -= 26f;

        c.centrado(fechaLarga(d.fecha), cx, y, 8f, false, TEXTO);
        y -= 38f;

        float mitad = ancho / 2f;
        firmaTicket(c, PROMOTOR, "PROMOTOR", mg + 2f, mg + mitad - 4f, y);
        firmaTicket(c, ADMINISTRADORA, "ADMINISTRADORA", mg + mitad + 4f, w - mg - 2f, y);
        y -= 34f;

        c.linea(mg, y, w - mg, y, 0.7f, GRIS, true);
        y -= 11f;
        for (String lema : LEMAS) {
            c.centrado("\"" + lema + "\"", cx, y, 7f, true, VERDE);
            y -= 9.5f;
        }
        if (d.anulado) {
            sello(c, cx, (h + y) / 2f, 40f);
        }
        return y;
    }

    private static float campoTicket(Lienzo c, String etiqueta, String valor, float x, float y, float ancho) {
        c.texto(etiqueta, x, y, 7.4f, true, VERDE_OSC);
        y -= 10f;
        for (String l : c.envolver(valor.isEmpty() ? "-" : valor, 8.4f, false, ancho)) {
            c.texto(l, x, y, 8.4f, false, AZUL_TINTA);
            y -= 10f;
        }
        return y - 3f;
    }

    private static void firmaTicket(Lienzo c, String nombre, String cargo, float x1, float x2, float y) {
        c.linea(x1, y, x2, y, 0.7f, TEXTO, false);
        float cx = (x1 + x2) / 2f;
        c.centrado(nombre, cx, y - 9f, 7.2f, true, TEXTO);
        c.centrado(cargo, cx, y - 17f, 6.4f, false, GRIS);
    }

    // ================================================================ utilidades PDF de alto nivel

    private static Font fuente(float tam, boolean negrita, Color color) {
        return new Font(Font.HELVETICA, tam, negrita ? Font.BOLD : Font.NORMAL, color);
    }

    private static PdfPCell celda(String texto, Font f, Color fondo, int alinea, float pad) {
        PdfPCell c = new PdfPCell(new Phrase(texto == null ? "" : texto, f));
        c.setBorder(Rectangle.NO_BORDER);
        c.setPadding(pad);
        c.setHorizontalAlignment(alinea);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        if (fondo != null) {
            c.setBackgroundColor(fondo);
        }
        return c;
    }

    /** Encabezado fiscal: escudo, razón social, RUC y dirección, más el recuadro del documento a la derecha. */
    private static PdfPTable encabezadoFiscal(String tituloDoc, String numeroDoc, String extra) throws DocumentException {
        PdfPTable t = new PdfPTable(new float[]{16f, 54f, 30f});
        t.setWidthPercentage(100);
        PdfPCell escudo = new PdfPCell();
        escudo.setBorder(Rectangle.NO_BORDER);
        Image img = cargarEscudo();
        if (img != null) {
            img.scaleToFit(52f, 74f);
            escudo.addElement(img);
        }
        t.addCell(escudo);

        PdfPCell datos = new PdfPCell();
        datos.setBorder(Rectangle.NO_BORDER);
        datos.setPaddingLeft(4f);
        datos.addElement(new Paragraph(NOMBRE_ACADEMIA, fuente(15f, true, VERDE)));
        datos.addElement(new Paragraph(RAZON_SOCIAL, fuente(9f, true, TEXTO)));
        datos.addElement(new Paragraph("RUC " + RUC, fuente(9f, false, TEXTO)));
        datos.addElement(new Paragraph(DIRECCION_FISCAL, fuente(8.5f, false, GRIS)));
        datos.addElement(new Paragraph("Telef.: " + TELEFONO + " · FB: " + FACEBOOK, fuente(8.5f, false, GRIS)));
        t.addCell(datos);

        PdfPTable caja = new PdfPTable(1);
        caja.addCell(celda(tituloDoc, fuente(9.5f, true, Color.WHITE), VERDE, Element.ALIGN_CENTER, 5f));
        PdfPCell num = celda(numeroDoc, fuente(13f, true, ROJO), Color.WHITE, Element.ALIGN_CENTER, 6f);
        caja.addCell(num);
        if (!vacio(extra)) {
            caja.addCell(celda(extra, fuente(8f, false, GRIS), Color.WHITE, Element.ALIGN_CENTER, 3f));
        }
        PdfPCell envoltorio = new PdfPCell(caja);
        envoltorio.setBorderColor(VERDE);
        envoltorio.setBorderWidth(1.2f);
        envoltorio.setPadding(0);
        t.addCell(envoltorio);
        return t;
    }

    private static void lineaVerde(Document doc) throws DocumentException {
        PdfPTable t = new PdfPTable(1);
        t.setWidthPercentage(100);
        PdfPCell c = new PdfPCell();
        c.setBorder(Rectangle.BOTTOM);
        c.setBorderColor(VERDE);
        c.setBorderWidth(1.6f);
        c.setFixedHeight(5f);
        t.addCell(c);
        t.setSpacingAfter(8f);
        doc.add(t);
    }

    private static PdfPTable barraSeccion(String titulo) {
        PdfPTable t = new PdfPTable(1);
        t.setWidthPercentage(100);
        t.addCell(celda(titulo, fuente(9.5f, true, Color.WHITE), VERDE, Element.ALIGN_LEFT, 4f));
        t.setSpacingBefore(8f);
        return t;
    }

    /** Tabla de pares etiqueta/valor en dos columnas de datos. */
    private static PdfPTable tablaDatos(String[][] filas) {
        PdfPTable t = new PdfPTable(new float[]{20f, 30f, 20f, 30f});
        t.setWidthPercentage(100);
        for (String[] f : filas) {
            for (int i = 0; i < 4; i += 2) {
                String et = i < f.length ? f[i] : "";
                String val = i + 1 < f.length ? f[i + 1] : "";
                PdfPCell ce = celda(et, fuente(8.5f, true, VERDE_OSC), VERDE_CLARO, Element.ALIGN_LEFT, 4f);
                ce.setBorder(Rectangle.BOX);
                ce.setBorderColor(new Color(0xC5, 0xD3, 0xCA));
                ce.setBorderWidth(0.5f);
                PdfPCell cv = celda(val, fuente(9.5f, false, TEXTO), Color.WHITE, Element.ALIGN_LEFT, 4f);
                cv.setBorder(Rectangle.BOX);
                cv.setBorderColor(new Color(0xC5, 0xD3, 0xCA));
                cv.setBorderWidth(0.5f);
                t.addCell(ce);
                t.addCell(cv);
            }
        }
        return t;
    }

    private static PdfPTable bloqueFirmas(String[][] firmas) {
        PdfPTable t = new PdfPTable(firmas.length * 2 - 1);
        t.setWidthPercentage(100);
        float[] anchos = new float[firmas.length * 2 - 1];
        for (int i = 0; i < anchos.length; i++) {
            anchos[i] = i % 2 == 0 ? 40f : 10f;
        }
        try {
            t.setWidths(anchos);
        } catch (DocumentException ex) {
            throw new IllegalStateException(ex);
        }
        t.setSpacingBefore(46f);
        t.setKeepTogether(true);
        for (int i = 0; i < firmas.length; i++) {
            PdfPCell c = new PdfPCell();
            c.setBorder(Rectangle.TOP);
            c.setBorderWidth(0.8f);
            c.setPaddingTop(4f);
            Paragraph p1 = new Paragraph(firmas[i][0], fuente(9.5f, true, TEXTO));
            p1.setAlignment(Element.ALIGN_CENTER);
            c.addElement(p1);
            for (int k = 1; k < firmas[i].length; k++) {
                Paragraph p = new Paragraph(firmas[i][k], fuente(8.5f, false, GRIS));
                p.setAlignment(Element.ALIGN_CENTER);
                c.addElement(p);
            }
            t.addCell(c);
            if (i < firmas.length - 1) {
                PdfPCell sep = new PdfPCell();
                sep.setBorder(Rectangle.NO_BORDER);
                t.addCell(sep);
            }
        }
        return t;
    }

    /** Pie con N.° de documento y paginación. */
    private static final class PiePagina extends PdfPageEventHelper {

        private final String codigo;
        private BaseFont base;

        PiePagina(String codigo) {
            this.codigo = codigo;
        }

        @Override
        public void onEndPage(PdfWriter w, Document doc) {
            try {
                if (base == null) {
                    base = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.WINANSI, BaseFont.NOT_EMBEDDED);
                }
                PdfContentByte cb = w.getDirectContent();
                cb.saveState();
                cb.setColorStroke(new Color(0xC5, 0xD3, 0xCA));
                cb.setLineWidth(0.6f);
                cb.moveTo(doc.left(), doc.bottom() - 8f);
                cb.lineTo(doc.right(), doc.bottom() - 8f);
                cb.stroke();
                cb.beginText();
                cb.setFontAndSize(base, 7.5f);
                cb.setColorFill(GRIS);
                cb.setTextMatrix(doc.left(), doc.bottom() - 19f);
                cb.showText(RAZON_SOCIAL + " · RUC " + RUC + " · " + codigo);
                cb.endText();
                String pag = "Página " + w.getPageNumber();
                cb.beginText();
                cb.setFontAndSize(base, 7.5f);
                cb.setTextMatrix(doc.right() - base.getWidthPoint(pag, 7.5f), doc.bottom() - 19f);
                cb.showText(pag);
                cb.endText();
                cb.restoreState();
            } catch (DocumentException | IOException ex) {
                // el pie es decorativo
            }
        }
    }

    // ================================================================ B) FICHA DE MATRÍCULA

    public static String codigoFicha(Alumno a) {
        return "FM-" + a.getId();
    }

    /** Genera la Ficha de Matrícula del alumno y devuelve los bytes del PDF. */
    public static byte[] generarFichaMatriculaPdf(Alumno a) throws IOException {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document doc = new Document(PageSize.A4, 36, 36, 30, 44);
            doc.addTitle("Ficha de Matrícula " + a.getId());
            doc.addAuthor(RAZON_SOCIAL);
            PdfWriter w = PdfWriter.getInstance(doc, out);
            w.setPageEvent(new PiePagina(codigoFicha(a)));
            doc.open();

            String hoy = Formato.fecha(LocalDate.now());
            doc.add(encabezadoFiscal("FICHA DE MATRÍCULA", a.getId(), "Emitida el " + hoy));
            lineaVerde(doc);

            Sede sede = DatosCompartidos.buscarSede(a.getSedeId());
            Horario hor = DatosCompartidos.buscarHorario(a.getHorarioId());
            String deporte = DatosCompartidos.nombreDeporte(a.getDeporteId());
            String horario = hor == null ? "Sin horario asignado"
                    : hor.getDiasSemana() + " · " + hor.getHoraInicio() + " - " + hor.getHoraFin();
            String categoria = a.getAnioCategoria() == 0 ? "-" : "Categoría " + a.getAnioCategoria();

            // datos personales con la foto a la derecha
            doc.add(barraSeccion("DATOS PERSONALES DEL ALUMNO"));
            PdfPTable fila = new PdfPTable(new float[]{80f, 20f});
            fila.setWidthPercentage(100);
            PdfPTable datos = tablaDatos(new String[][]{
                {"Apellidos", nz(a.getApellidos()), "Nombres", nz(a.getNombres())},
                {"DNI", nz(a.getDni()), "Sexo", "F".equals(a.getSexo()) ? "Femenino" : "M".equals(a.getSexo()) ? "Masculino" : nz(a.getSexo())},
                {"F. nacimiento", Formato.fecha(a.getFechaNacimiento()), "Edad", a.getFechaNacimiento() == null ? "-" : a.getEdad() + " años"},
                {"Seguro", vacio(a.getSeguro()) ? "No registrado" : a.getSeguro(), "Estado", nz(a.getEstado())},
                {"Condición", nz(a.getCondicion()), "Modalidad", nz(a.getModalidad())},
                {"Celular", nz(a.getCelular()), "Correo", nz(a.getCorreo())}
            });
            PdfPCell cd = new PdfPCell(datos);
            cd.setBorder(Rectangle.NO_BORDER);
            cd.setPadding(0);
            fila.addCell(cd);
            fila.addCell(celdaFoto(a.getFoto()));
            doc.add(fila);

            doc.add(barraSeccion("DATOS DEL APODERADO"));
            doc.add(tablaDatos(new String[][]{
                {"Apoderado", nz(a.getApoderado()), "Parentesco", nz(a.getApoderadoParentesco())},
                {"DNI apoderado", nz(a.getApoderadoDni()), "Celular", nz(a.getCelular())},
                {"Emergencia", nz(a.getContactoEmergenciaNombre()), "Tel. emergencia", nz(a.getContactoEmergenciaTel())}
            }));

            doc.add(barraSeccion("SEDE, CATEGORÍA Y HORARIO"));
            doc.add(tablaDatos(new String[][]{
                {"Sede", sede == null ? nz(a.getSedeId()) : sede.getNombre(), "Dirección", sede == null ? "-" : nz(sede.getDireccion())},
                {"Disciplina", deporte, "Categoría", categoria},
                {"Horario", horario, "Fecha de registro", Formato.fecha(a.getFechaRegistro())}
            }));

            doc.add(barraSeccion("CONDICIONES ECONÓMICAS"));
            doc.add(tablaDatos(new String[][]{
                {"Matrícula", Formato.dinero(a.getCostoMatricula()), "Mensualidad", Formato.dinero(a.getCostoMensualidad())},
                {"N.° de meses", String.valueOf(a.getMeses()), "Total contratado", Formato.dinero(a.getTotalContratado())},
                {"Monto pagado", Formato.dinero(a.getMontoPagado()), "Saldo pendiente", Formato.dinero(Math.max(0, a.getDeuda()))}
            }));

            Paragraph conf = new Paragraph(a.isConsentimientoDatos()
                    ? "El apoderado autorizó el tratamiento de los datos personales del alumno para fines de la academia "
                    + "(Ley N.° 29733, Protección de Datos Personales)."
                    : "Pendiente: autorización del apoderado para el tratamiento de datos personales (Ley N.° 29733).",
                    fuente(8.5f, false, GRIS));
            conf.setSpacingBefore(10f);
            doc.add(conf);

            doc.add(bloqueFirmas(new String[][]{
                {"Firma del apoderado", vacio(a.getApoderado()) ? "" : a.getApoderado(),
                    vacio(a.getApoderadoDni()) ? "" : "DNI " + a.getApoderadoDni()},
                {ADMINISTRADORA, "ADMINISTRADORA", RAZON_SOCIAL}
            }));
            doc.close();
            return out.toByteArray();
        } catch (DocumentException ex) {
            throw new IOException("No se pudo generar la ficha PDF: " + ex.getMessage(), ex);
        }
    }

    private static PdfPCell celdaFoto(String ruta) {
        PdfPCell c = new PdfPCell();
        c.setBorderColor(VERDE);
        c.setBorderWidth(1f);
        c.setPadding(3f);
        c.setFixedHeight(112f);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        Image img = cargarFoto(ruta);
        if (img != null) {
            img.scaleToFit(80f, 104f);
            c.addElement(new Chunk(img, 0, 0, true));
        } else {
            Paragraph p = new Paragraph("FOTO", fuente(10f, true, GRIS));
            p.setAlignment(Element.ALIGN_CENTER);
            c.addElement(p);
            Paragraph q = new Paragraph("(sin imagen)", fuente(7.5f, false, GRIS));
            q.setAlignment(Element.ALIGN_CENTER);
            c.addElement(q);
        }
        return c;
    }

    /** Foto reducida a JPEG (máx. 420 px de alto) para que el PDF pese poco y se pueda enviar por correo. */
    private static Image cargarFoto(String ruta) {
        if (vacio(ruta)) {
            return null;
        }
        try {
            File f = new File(ruta.trim());
            if (!f.isFile()) {
                return null;
            }
            BufferedImage src = ImageIO.read(f);
            if (src == null) {
                return null;
            }
            double esc = Math.min(1.0, 420.0 / src.getHeight());
            int nw = Math.max(1, (int) Math.round(src.getWidth() * esc));
            int nh = Math.max(1, (int) Math.round(src.getHeight() * esc));
            BufferedImage rgb = new BufferedImage(nw, nh, BufferedImage.TYPE_INT_RGB);
            java.awt.Graphics2D g = rgb.createGraphics();
            g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
                    java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, nw, nh);
            g.drawImage(src, 0, 0, nw, nh, null);
            g.dispose();
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ImageIO.write(rgb, "jpg", bos);
            return Image.getInstance(bos.toByteArray());
        } catch (IOException | RuntimeException ex) {
            return null;
        }
    }

    // ================================================================ C) CONTRATO DE ALQUILER DE SEDE

    /** Genera el Contrato de Alquiler de Sede con la empresa como arrendatario y devuelve los bytes del PDF. */
    public static byte[] generarContratoSedePdf(ContratoAlquiler c) throws IOException {
        try {
            Sede sede = DatosCompartidos.buscarSede(c.getSedeId());
            CentroCosto cc = (sede == null || vacio(sede.getCentroCostoId()))
                    ? null : DatosCompartidos.buscarCentro(sede.getCentroCostoId());
            String codigo = GeneradorPdfContrato.codigoDocumento(c);
            String nomSede = sede == null ? c.getSedeId() : sede.getNombre();
            String dirSede = sede == null || vacio(sede.getDireccion()) ? "Trujillo, La Libertad" : sede.getDireccion();
            String arrendador = vacio(c.getArrendador()) ? "Por completar" : c.getArrendador().trim();
            String centro = cc != null ? cc.getId() + " - " + cc.getNombre()
                    : sede == null || vacio(sede.getCentroCostoId()) ? "No asignado" : sede.getCentroCostoId();
            long meses = GeneradorPdfContrato.mesesDuracion(c);
            String estado = c.estado(LocalDate.now());

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document doc = new Document(PageSize.A4, 48, 48, 30, 48);
            doc.addTitle("Contrato de Alquiler de Sede " + codigo);
            doc.addAuthor(RAZON_SOCIAL);
            PdfWriter w = PdfWriter.getInstance(doc, out);
            w.setPageEvent(new PiePagina(codigo));
            doc.open();

            doc.add(encabezadoFiscal("CONTRATO DE ALQUILER", codigo, "Estado: " + estado));
            lineaVerde(doc);

            Paragraph titulo = new Paragraph("CONTRATO PRIVADO DE ARRENDAMIENTO DE SEDE DEPORTIVA",
                    fuente(12f, true, VERDE_OSC));
            titulo.setAlignment(Element.ALIGN_CENTER);
            titulo.setSpacingAfter(6f);
            doc.add(titulo);

            if (c.isRescindido()) {
                PdfPTable aviso = new PdfPTable(1);
                aviso.setWidthPercentage(100);
                PdfPCell ca = celda("AVISO: ESTE CONTRATO SE ENCUENTRA RESCINDIDO EN EL SISTEMA.",
                        fuente(9f, true, ROJO), new Color(0xFD, 0xE8, 0xE8), Element.ALIGN_CENTER, 5f);
                aviso.addCell(ca);
                aviso.setSpacingAfter(6f);
                doc.add(aviso);
            }

            doc.add(tablaDatos(new String[][]{
                {"Arrendatario", RAZON_SOCIAL, "RUC", RUC},
                {"Domicilio fiscal", DIRECCION_FISCAL, "Arrendador", arrendador},
                {"Sede", nomSede + (sede == null ? "" : " (" + sede.getId() + ")"), "Dirección de la sede", dirSede},
                {"Centro de costo", centro, "Vigencia", Formato.fecha(c.getFechaInicio()) + " al " + Formato.fecha(c.getFechaFin())},
                {"Renta mensual", Formato.dinero(c.getMontoMensual()), "Total del periodo", Formato.dinero(c.getMontoMensual() * meses) + " (" + meses + (meses == 1 ? " mes)" : " meses)")}
            }));

            Paragraph pre = new Paragraph("Conste por el presente documento privado el CONTRATO DE ARRENDAMIENTO DE "
                    + "INSTALACIONES DEPORTIVAS que celebran, de una parte, " + arrendador + ", en adelante EL ARRENDADOR; "
                    + "y de la otra parte, " + RAZON_SOCIAL.toUpperCase(Locale.ROOT) + ", con RUC " + RUC
                    + " y domicilio fiscal en " + DIRECCION_FISCAL + ", en adelante EL ARRENDATARIO, en los términos "
                    + "y condiciones contenidos en las siguientes cláusulas:", fuente(9.5f, false, TEXTO));
            pre.setAlignment(Element.ALIGN_JUSTIFIED);
            pre.setSpacingBefore(10f);
            pre.setSpacingAfter(6f);
            doc.add(pre);

            for (String[] cl : GeneradorPdfContrato.construirClausulas(c, sede, cc)) {
                Paragraph t = new Paragraph(cl[0], fuente(10f, true, VERDE));
                t.setSpacingBefore(6f);
                t.setKeepTogether(true);
                doc.add(t);
                Paragraph p = new Paragraph(cl[1], fuente(9.5f, false, TEXTO));
                p.setAlignment(Element.ALIGN_JUSTIFIED);
                p.setLeading(13f);
                doc.add(p);
            }

            Paragraph cierre = new Paragraph("En señal de conformidad, las partes firman el presente contrato en dos (2) "
                    + "ejemplares de igual valor, en la ciudad de Trujillo, a los "
                    + fechaLarga(c.getFechaInicio()).replace("Trujillo, ", "") + ".", fuente(9.5f, false, TEXTO));
            cierre.setSpacingBefore(12f);
            doc.add(cierre);

            doc.add(bloqueFirmas(new String[][]{
                {"EL ARRENDADOR", arrendador},
                {PROMOTOR, "PROMOTOR · EL ARRENDATARIO", RAZON_SOCIAL, "RUC " + RUC}
            }));
            doc.close();
            return out.toByteArray();
        } catch (DocumentException ex) {
            throw new IOException("No se pudo generar el contrato PDF: " + ex.getMessage(), ex);
        }
    }

    // ================================================================ D) BOLETA DE LIQUIDACIÓN DE PERSONAL

    /** N.° de la boleta: BLQ-AAAAMM-código del personal. */
    public static String codigoBoleta(com.cdtm.erp.model.Personal p, YearMonth mes) {
        return String.format(Locale.ROOT, "BLQ-%04d%02d-%s", mes.getYear(), mes.getMonthValue(), nz(p.getId()));
    }

    /** Periodo en palabras, ej. "diciembre 2026". */
    public static String periodoLargo(YearMonth mes) {
        return MESES[mes.getMonthValue() - 1] + " " + mes.getYear();
    }

    /** Genera la Boleta de Liquidación mensual de un trabajador o entrenador y devuelve los bytes del PDF. */
    public static byte[] generarBoletaLiquidacionPdf(com.cdtm.erp.model.Personal p, YearMonth mes, double horas,
            double tarifa, double sueldoFijo, double pagoHoras, double extras, double descuentos, double total)
            throws IOException {
        try {
            String codigo = codigoBoleta(p, mes);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document doc = new Document(PageSize.A4, 48, 48, 30, 48);
            doc.addTitle("Boleta de Liquidación " + codigo);
            doc.addAuthor(RAZON_SOCIAL);
            PdfWriter w = PdfWriter.getInstance(doc, out);
            w.setPageEvent(new PiePagina(codigo));
            doc.open();

            doc.add(encabezadoFiscal("BOLETA DE LIQUIDACIÓN", codigo, "Periodo: " + periodoLargo(mes)));
            lineaVerde(doc);

            Paragraph titulo = new Paragraph("BOLETA DE LIQUIDACIÓN MENSUAL DE PERSONAL Y ENTRENADORES",
                    fuente(12f, true, VERDE_OSC));
            titulo.setAlignment(Element.ALIGN_CENTER);
            titulo.setSpacingAfter(6f);
            doc.add(titulo);

            doc.add(barraSeccion("DATOS DEL TRABAJADOR"));
            doc.add(tablaDatos(new String[][]{
                {"Nombres y apellidos", nz(p.getNombre()), "Código", nz(p.getId())},
                {"DNI", vacio(p.getDni()) ? "—" : p.getDni(), "Cargo", nz(p.getRolEtiqueta())},
                {"Tipo de contrato", nz(p.getTipoContrato()), "Periodo", periodoLargo(mes)},
                {"Fecha de emisión", Formato.fecha(LocalDate.now()), "Empleador", RAZON_SOCIAL}
            }));

            doc.add(barraSeccion("DETALLE DE LA LIQUIDACIÓN"));
            PdfPTable det = new PdfPTable(new float[]{44f, 18f, 18f, 20f});
            det.setWidthPercentage(100);
            String[] cab = {"Concepto", "Cantidad", "Tarifa", "Importe"};
            for (int i = 0; i < cab.length; i++) {
                det.addCell(bordeCelda(celda(cab[i], fuente(8.5f, true, VERDE_OSC), VERDE_CLARO,
                        i == 0 ? Element.ALIGN_LEFT : Element.ALIGN_RIGHT, 4f)));
            }
            filaBoleta(det, "Sueldo fijo mensual", "1 mes", "—", Formato.dinero(sueldoFijo));
            filaBoleta(det, "Horas dictadas en el mes", String.format(Locale.ROOT, "%.2f h", horas),
                    Formato.dinero(tarifa), Formato.dinero(pagoHoras));
            filaBoleta(det, "Horas extras aprobadas (+25 %)", "—", "—", Formato.dinero(extras));
            filaBoleta(det, "Descuentos por tardanza / inasistencia", "—", "—", "- " + Formato.dinero(descuentos));
            PdfPCell et = celda("TOTAL NETO A PAGAR", fuente(10f, true, Color.WHITE), VERDE, Element.ALIGN_LEFT, 5f);
            et.setColspan(3);
            det.addCell(et);
            det.addCell(celda(Formato.dinero(total), fuente(11f, true, Color.WHITE), VERDE, Element.ALIGN_RIGHT, 5f));
            doc.add(det);

            Paragraph son = new Paragraph("SON: " + numeroALetras(total), fuente(9.5f, true, AZUL_TINTA));
            son.setSpacingBefore(8f);
            doc.add(son);

            Paragraph nota = new Paragraph("El importe indicado corresponde a la liquidación del periodo "
                    + periodoLargo(mes) + " y se calcula con el sueldo fijo o las horas dictadas por la tarifa pactada, más horas extras aprobadas y menos descuentos por tardanza (tolerancia de 10 minutos) o inasistencia injustificada. "
                    + "El trabajador declara haber recibido el monto en conformidad.", fuente(9f, false, GRIS));
            nota.setAlignment(Element.ALIGN_JUSTIFIED);
            nota.setSpacingBefore(8f);
            doc.add(nota);

            doc.add(bloqueFirmas(new String[][]{
                {PROMOTOR, "PROMOTOR · EMPLEADOR", RAZON_SOCIAL},
                {nz(p.getNombre()), "DNI " + (vacio(p.getDni()) ? "—" : p.getDni()), "RECIBÍ CONFORME"}
            }));
            doc.close();
            return out.toByteArray();
        } catch (DocumentException ex) {
            throw new IOException("No se pudo generar la boleta de liquidación: " + ex.getMessage(), ex);
        }
    }

    private static PdfPCell bordeCelda(PdfPCell c) {
        c.setBorder(Rectangle.BOX);
        c.setBorderColor(new Color(0xC5, 0xD3, 0xCA));
        c.setBorderWidth(0.5f);
        return c;
    }

    private static void filaBoleta(PdfPTable t, String concepto, String cant, String tarifa, String importe) {
        t.addCell(bordeCelda(celda(concepto, fuente(9.5f, false, TEXTO), Color.WHITE, Element.ALIGN_LEFT, 5f)));
        t.addCell(bordeCelda(celda(cant, fuente(9.5f, false, TEXTO), Color.WHITE, Element.ALIGN_RIGHT, 5f)));
        t.addCell(bordeCelda(celda(tarifa, fuente(9.5f, false, TEXTO), Color.WHITE, Element.ALIGN_RIGHT, 5f)));
        t.addCell(bordeCelda(celda(importe, fuente(9.5f, true, TEXTO), Color.WHITE, Element.ALIGN_RIGHT, 5f)));
    }

    // ================================================================ archivo

    /** Escribe los bytes del PDF en el archivo indicado. */
    public static void guardar(byte[] pdf, File destino) throws IOException {
        Files.write(destino.toPath(), pdf);
    }

    /** Escribe el PDF en un archivo temporal que se borra al cerrar la aplicación. */
    public static File guardarTemporal(byte[] pdf, String prefijo) throws IOException {
        File f = Files.createTempFile(prefijo.replaceAll("[^A-Za-z0-9_-]", "_") + "_", ".pdf").toFile();
        f.deleteOnExit();
        Files.write(f.toPath(), pdf);
        return f;
    }
}
