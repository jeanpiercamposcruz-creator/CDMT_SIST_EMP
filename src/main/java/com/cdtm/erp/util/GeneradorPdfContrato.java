package com.cdtm.erp.util;

import com.cdtm.erp.model.CentroCosto;
import com.cdtm.erp.model.ContratoAlquiler;
import com.cdtm.erp.model.Sede;
import com.cdtm.erp.service.DatosCompartidos;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Generador nativo de documentos PDF (PDF 1.4) para Contratos de Alquiler de Sedes.
 * No requiere librerías externas: produce un archivo PDF multipágina con encabezado institucional,
 * resumen económico, cláusulas contractuales, observaciones y bloque de firmas.
 */
public final class GeneradorPdfContrato {

    private static final float ANCHO_A4 = 595f;
    private static final float ALTO_A4 = 842f;
    private static final float MARGEN_X = 48f;
    private static final float ANCHO_UTIL = ANCHO_A4 - MARGEN_X * 2;
    private static final float LIMITE_INFERIOR = 74f;
    private static final Charset WIN_1252 = Charset.forName("Cp1252");
    private static final DateTimeFormatter FMT_LARGO =
            DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", new Locale("es", "PE"));

    private GeneradorPdfContrato() {
    }

    /** Código formal del documento contractual (ej. CTR-CSJ-2026). */
    public static String codigoDocumento(ContratoAlquiler c) {
        String s = c.getSedeId() == null ? "SED" : c.getSedeId().replace("SED-", "");
        int anio = c.getFechaInicio() == null ? LocalDate.now().getYear() : c.getFechaInicio().getYear();
        return "CTR-" + s.toUpperCase(Locale.ROOT) + "-" + anio;
    }

    /** Calcula la duración estimada en meses (ej. 01/01 al 31/12 = 12 meses). */
    public static long mesesDuracion(ContratoAlquiler c) {
        if (c.getFechaInicio() == null || c.getFechaFin() == null) {
            return 1;
        }
        long meses = ChronoUnit.MONTHS.between(c.getFechaInicio(), c.getFechaFin().plusDays(1));
        return Math.max(1, meses);
    }

    /** Construye las cláusulas dinámicas del contrato listas para PDF o vista previa. */
    public static List<String[]> construirClausulas(ContratoAlquiler c, Sede sede, CentroCosto cc) {
        String nomSede = sede == null ? c.getSedeId() : sede.getNombre();
        String dirSede = (sede == null || vacio(sede.getDireccion()))
                ? "Ciudad de Trujillo, provincia de Trujillo, departamento de La Libertad"
                : sede.getDireccion() + ", Trujillo, La Libertad";
        String contactoSede = (sede == null || vacio(sede.getContacto())) ? "No especificado" : sede.getContacto();
        String tipoAlq = (sede == null || vacio(sede.getTipoAlquiler())) ? "Mensual" : sede.getTipoAlquiler();
        String arrendador = vacio(c.getArrendador())
                ? "EL PROPIETARIO / REPRESENTANTE LEGAL DE LA INSTALACI\u00d3N"
                : c.getArrendador().trim();
        String centroTexto = cc == null
                ? (sede == null || vacio(sede.getCentroCostoId()) ? "No asignado" : sede.getCentroCostoId())
                : cc.getId() + " - " + cc.getNombre();

        long meses = mesesDuracion(c);
        double totalContrato = c.getMontoMensual() * meses;
        String inicio = c.getFechaInicio() == null ? "-" : Formato.fecha(c.getFechaInicio());
        String fin = c.getFechaFin() == null ? "-" : Formato.fecha(c.getFechaFin());
        String obs = vacio(c.getObservaciones())
                ? "Sin estipulaciones adicionales registradas al momento de la emisi\u00f3n."
                : c.getObservaciones().trim();

        List<String[]> lista = new ArrayList<>();
        lista.add(new String[]{
            "PRIMERA: ANTECEDENTES Y OBJETO DEL CONTRATO",
            "EL ARRENDADOR (" + arrendador + ") declara ser leg\u00edtimo propietario o administrador autorizado "
            + "de las instalaciones deportivas denominadas \"" + nomSede + "\", ubicadas en " + dirSede + ". "
            + "Mediante el presente documento, EL ARRENDADOR cede en uso temporal dicho espacio deportivo "
            + "a favor de EL ARRENDATARIO (Consorcio Deportivo Madrid Trujillo) para el desarrollo exclusivo "
            + "de sesiones de entrenamiento formativo y competitivo, escuelas deportivas y actividades afines."
        });
        lista.add(new String[]{
            "SEGUNDA: PLAZO Y VIGENCIA",
            "El plazo del presente contrato es de " + meses + (meses == 1 ? " mes" : " meses") + ", "
            + "iniciando el " + inicio + " y concluyendo de forma autom\u00e1tica el " + fin + ". "
            + "Cualquiera de las partes podr\u00e1 solicitar la renovaci\u00f3n mediante comunicaci\u00f3n escrita "
            + "con una anticipaci\u00f3n m\u00ednima de treinta (30) d\u00edas calendario previos al vencimiento."
        });
        lista.add(new String[]{
            "TERCERA: RENTA, MODALIDAD DE PAGO Y CENTRO DE COSTO",
            "Las partes acuerdan una renta bajo modalidad " + tipoAlq + " ascendente a "
            + Formato.dinero(c.getMontoMensual()) + " mensuales, lo que representa un valor proyectado total de "
            + Formato.dinero(totalContrato) + " por el periodo contratado. El pago se efectuar\u00e1 dentro de los "
            + "primeros cinco (5) d\u00edas h\u00e1biles de cada mes mediante transferencia bancaria o efectivo, "
            + "contra entrega del comprobante correspondiente. Para efectos contables en el ERP institucional, "
            + "el gasto se imputa al Centro de Costo " + centroTexto + "."
        });
        lista.add(new String[]{
            "CUARTA: GARANT\u00cdA, ENTREGA Y CONSERVACI\u00d3N DEL INMUEBLE",
            "EL ARRENDATARIO declara recibir las canchas, iluminaci\u00f3n y servicios higi\u00e9nicos en estado operativo, "
            + "comprometi\u00e9ndose a conservarlos diligentemente y devolverlos en las mismas condiciones, salvo el "
            + "desgaste natural por uso deportivo. No podr\u00e1 realizar modificaciones estructurales ni subarrendar "
            + "el local a terceros sin autorizaci\u00f3n expresa y por escrito de EL ARRENDADOR."
        });
        lista.add(new String[]{
            "QUINTA: OBLIGACIONES DE EL ARRENDADOR",
            "EL ARRENDADOR se obliga a: (a) garantizar el acceso libre y puntual de entrenadores, alumnos y "
            + "personal administrativo en los horarios programados; (b) asegurar el suministro continuo de agua, "
            + "energ\u00eda el\u00e9ctrica e iluminaci\u00f3n; (c) ejecutar el mantenimiento estructural y de infraestructura "
            + "necesario para la seguridad de los deportistas; y (d) mantener habilitado el canal de contacto "
            + "registrado (" + contactoSede + ") para coordinaciones operativas."
        });
        lista.add(new String[]{
            "SEXTA: OBLIGACIONES DE EL ARRENDATARIO",
            "EL ARRENDATARIO se obliga a: (a) cumplir oportunamente con el abono mensual pactado; (b) destinar "
            + "el inmueble exclusivamente a la actividad deportiva acordada; (c) supervisar la disciplina y "
            + "seguridad de sus alumnos menores de edad durante cada jornada; y (d) comunicar de inmediato "
            + "cualquier desperfecto o incidente ocurrido en la instalaci\u00f3n."
        });
        lista.add(new String[]{
            "S\u00c9PTIMA: INCUMPLIMIENTO Y RESOLUCI\u00d3N ANTICIPADA",
            "El incumplimiento injustificado de dos (2) cuotas mensuales consecutivas o el uso distinto al "
            + "pactado facultar\u00e1 a la parte perjudicada a requerir la subsanaci\u00f3n en un plazo de quince (15) d\u00edas "
            + "calendario, vencido el cual podr\u00e1 resolver el contrato. Asimismo, cualquiera de las partes podr\u00e1 "
            + "rescindirlo por mutuo acuerdo o fuerza mayor debidamente acreditada, dejando constancia en el ERP."
        });
        lista.add(new String[]{
            "OCTAVA: OBSERVACIONES Y CONDICIONES PARTICULARES",
            obs
        });
        lista.add(new String[]{
            "NOVENA: JURISDICCI\u00d3N Y SOLUCI\u00d3N DE CONTROVERSIAS",
            "En todo lo no previsto en el presente contrato rigen supletoriamente las disposiciones del C\u00f3digo "
            + "Civil peruano. Cualquier discrepancia derivada de su interpretaci\u00f3n o ejecuci\u00f3n ser\u00e1 resuelta "
            + "en primera instancia mediante trato directo; de persistir, las partes se someten a la competencia "
            + "de los jueces y tribunales del distrito judicial de Trujillo, La Libertad."
        });
        return lista;
    }

    /** Genera y guarda el archivo PDF del contrato en la ruta destino indicada. */
    public static void generar(ContratoAlquiler contrato, File destino) throws IOException {
        Sede sede = DatosCompartidos.buscarSede(contrato.getSedeId());
        CentroCosto cc = (sede == null || vacio(sede.getCentroCostoId()))
                ? null : DatosCompartidos.buscarCentro(sede.getCentroCostoId());

        ConstructorPdf pdf = new ConstructorPdf();
        String codigo = codigoDocumento(contrato);
        String estado = contrato.estado(LocalDate.now());
        String nomSede = sede == null ? contrato.getSedeId() : sede.getNombre();
        String dirSede = (sede == null || vacio(sede.getDireccion())) ? "Trujillo, La Libertad" : sede.getDireccion();
        String arrendador = vacio(contrato.getArrendador()) ? "Por completar" : contrato.getArrendador().trim();
        String centroTxt = cc == null ? "-" : (cc.getId() + " - " + cc.getNombre());
        long meses = mesesDuracion(contrato);

        // 1) Encabezado institucional en primera página
        pdf.nuevaPagina(false, codigo);
        pdf.rectRelleno(0, ALTO_A4 - 84, ANCHO_A4, 84, 0x14633F);
        pdf.rectRelleno(0, ALTO_A4 - 88, ANCHO_A4, 4, 0x0B3D2A);
        pdf.texto("CONSORCIO DEPORTIVO MADRID TRUJILLO", MARGEN_X, ALTO_A4 - 34, 15, true, 0xFFFFFF);
        pdf.texto("CONTRATO PRIVADO DE ARRENDAMIENTO DE SEDE DEPORTIVA", MARGEN_X, ALTO_A4 - 54, 10.5f, false, 0xDCECE3);
        pdf.texto("Trujillo, La Libertad - Per\u00fa  |  Sistema CDTM_ERP", MARGEN_X, ALTO_A4 - 70, 8.5f, false, 0xBFE0CC);

        // Recuadro derecho de código y estado
        pdf.rectRelleno(ANCHO_A4 - 166, ALTO_A4 - 68, 118, 46, 0x0B3D2A);
        pdf.texto("DOCUMENTO N\u00b0", ANCHO_A4 - 156, ALTO_A4 - 36, 7.5f, true, 0xBFE0CC);
        pdf.texto(codigo, ANCHO_A4 - 156, ALTO_A4 - 49, 10.5f, true, 0xFFFFFF);
        pdf.texto("Estado: " + estado.toUpperCase(Locale.ROOT), ANCHO_A4 - 156, ALTO_A4 - 61, 8f, true,
                contrato.isRescindido() ? 0xFCA5A5 : 0xA7F3D0);

        pdf.y = ALTO_A4 - 108;

        // Aviso destacado si el contrato fue rescindido
        if (contrato.isRescindido()) {
            pdf.rectRelleno(MARGEN_X, pdf.y - 22, ANCHO_UTIL, 24, 0xFDE8E8);
            pdf.rectBorde(MARGEN_X, pdf.y - 22, ANCHO_UTIL, 24, 0xC0262D, 1f);
            pdf.texto("AVISO: ESTE CONTRATO SE ENCUENTRA RESCINDIDO EN EL SISTEMA ERP.",
                    MARGEN_X + 12, pdf.y - 14, 9.5f, true, 0xC0262D);
            pdf.y -= 34;
        }

        // 2) Cuadro resumen de datos clave
        float altoBox = 98f;
        float topBox = pdf.y;
        pdf.rectRelleno(MARGEN_X, topBox - altoBox, ANCHO_UTIL, altoBox, 0xF4F7F5);
        pdf.rectBorde(MARGEN_X, topBox - altoBox, ANCHO_UTIL, altoBox, 0xC5D3CA, 0.8f);
        pdf.rectRelleno(MARGEN_X, topBox - 20, ANCHO_UTIL, 20, 0xE3F1E8);
        pdf.texto("DATOS GENERALES DEL CONTRATO", MARGEN_X + 10, topBox - 13.5f, 9f, true, 0x0B3D2A);

        float col1X = MARGEN_X + 10;
        float col2X = MARGEN_X + ANCHO_UTIL / 2f + 6;
        float rY = topBox - 35;

        pdf.parDato("Sede:", nomSede + " (" + (sede == null ? contrato.getSedeId() : sede.getId()) + ")", col1X, rY);
        pdf.parDato("Arrendador:", cortar(arrendador, 30), col2X, rY);
        rY -= 16;
        pdf.parDato("Direcci\u00f3n:", cortar(dirSede, 34), col1X, rY);
        pdf.parDato("Vigencia:", Formato.fecha(contrato.getFechaInicio()) + " al " + Formato.fecha(contrato.getFechaFin()), col2X, rY);
        rY -= 16;
        pdf.parDato("Centro de costo:", cortar(centroTxt, 30), col1X, rY);
        pdf.parDato("Renta mensual:", Formato.dinero(contrato.getMontoMensual()) + " (" + meses + " meses)", col2X, rY);
        rY -= 16;
        pdf.parDato("Estado:", estado, col1X, rY);
        pdf.parDato("Total estimado:", Formato.dinero(contrato.getMontoMensual() * meses), col2X, rY);

        pdf.y = topBox - altoBox - 18;

        // 3) Párrafo introductorio formal
        String preambulo = "Conste por el presente documento privado el CONTRATO DE ARRENDAMIENTO DE "
                + "INSTALACIONES DEPORTIVAS que celebran, de una parte, " + arrendador
                + ", en adelante EL ARRENDADOR; y de la otra parte, CONSORCIO DEPORTIVO MADRID TRUJILLO, "
                + "en adelante EL ARRENDATARIO, en los t\u00e9rminos y condiciones contenidos en las siguientes cl\u00e1usulas:";
        pdf.escribirParrafo(preambulo, 9.5f, false, 0x17231C, 13.5f, codigo);
        pdf.y -= 8;

        // 4) Cláusulas numeradas con paginación automática
        for (String[] cl : construirClausulas(contrato, sede, cc)) {
            pdf.asegurarEspacio(48f, codigo);
            pdf.texto(cl[0], MARGEN_X, pdf.y, 10f, true, 0x14633F);
            pdf.y -= 14f;
            pdf.escribirParrafo(cl[1], 9.5f, false, 0x17231C, 13.5f, codigo);
            pdf.y -= 9f;
        }

        // 5) Cierre de fecha y bloque de firmas
        pdf.asegurarEspacio(125f, codigo);
        pdf.y -= 4f;
        LocalDate fechaFirma = contrato.getFechaInicio() == null ? LocalDate.now() : contrato.getFechaInicio();
        String cierre = "En se\u00f1al de conformidad y aceptaci\u00f3n de todas las cl\u00e1usulas precedentes, "
                + "ambas partes suscriben el presente documento en la ciudad de Trujillo, el "
                + fechaFirma.format(FMT_LARGO) + ".";
        pdf.escribirParrafo(cierre, 9.5f, false, 0x17231C, 13.5f, codigo);

        float yFirma = pdf.y - 54f;
        float anchoLinea = 195f;
        float xIzq = MARGEN_X + 20f;
        float xDer = ANCHO_A4 - MARGEN_X - anchoLinea - 20f;

        pdf.linea(xIzq, yFirma, xIzq + anchoLinea, yFirma, 0x4A5A50, 0.9f);
        pdf.texto("EL ARRENDADOR", xIzq + 52, yFirma - 14, 9.5f, true, 0x17231C);
        pdf.texto(cortar(arrendador, 32), xIzq + 10, yFirma - 27, 8.5f, false, 0x5E6E62);
        pdf.texto("DNI / RUC: _____________________", xIzq + 10, yFirma - 40, 8.5f, false, 0x5E6E62);

        pdf.linea(xDer, yFirma, xDer + anchoLinea, yFirma, 0x4A5A50, 0.9f);
        pdf.texto("EL ARRENDATARIO", xDer + 48, yFirma - 14, 9.5f, true, 0x17231C);
        pdf.texto("Consorcio Deportivo Madrid Trujillo", xDer + 16, yFirma - 27, 8.5f, false, 0x5E6E62);
        pdf.texto("Gerencia General  \u00b7  CDTM", xDer + 38, yFirma - 40, 8.5f, false, 0x5E6E62);

        // 6) Ensamblar y escribir el archivo PDF 1.4
        byte[] bytes = pdf.compilar(codigo);
        try (FileOutputStream fos = new FileOutputStream(destino)) {
            fos.write(bytes);
        }
    }

    private static boolean vacio(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static String cortar(String s, int max) {
        if (s == null) {
            return "";
        }
        return s.length() <= max ? s : s.substring(0, max - 1) + "...";
    }

    // =========================================================================
    // MOTOR INTERNO PDF 1.4 (SIN DEPENDENCIAS EXTERNAS)
    // =========================================================================

    private static final class ConstructorPdf {

        private final List<StringBuilder> paginas = new ArrayList<>();
        private StringBuilder actual;
        float y;

        void nuevaPagina(boolean conEncabezadoContinuacion, String codigo) {
            actual = new StringBuilder();
            paginas.add(actual);
            if (conEncabezadoContinuacion) {
                rectRelleno(0, ALTO_A4 - 34, ANCHO_A4, 34, 0x14633F);
                texto("CONSORCIO DEPORTIVO MADRID TRUJILLO  \u00b7  Contrato " + codigo,
                        MARGEN_X, ALTO_A4 - 22, 9f, true, 0xFFFFFF);
                y = ALTO_A4 - 58f;
            } else {
                y = ALTO_A4 - 40f;
            }
        }

        void asegurarEspacio(float requerido, String codigo) {
            if (y - requerido < LIMITE_INFERIOR) {
                nuevaPagina(true, codigo);
            }
        }

        void rectRelleno(float x, float bottomY, float w, float h, int rgb) {
            actual.append(colorRgb(rgb)).append(" rg\n");
            actual.append(String.format(Locale.US, "%.2f %.2f %.2f %.2f re f\n", x, bottomY, w, h));
        }

        void rectBorde(float x, float bottomY, float w, float h, int rgb, float grosor) {
            actual.append(String.format(Locale.US, "%.2f w ", grosor))
                    .append(colorRgb(rgb)).append(" RG\n");
            actual.append(String.format(Locale.US, "%.2f %.2f %.2f %.2f re S\n", x, bottomY, w, h));
        }

        void linea(float x1, float y1, float x2, float y2, int rgb, float grosor) {
            actual.append(String.format(Locale.US, "%.2f w ", grosor))
                    .append(colorRgb(rgb)).append(" RG\n");
            actual.append(String.format(Locale.US, "%.2f %.2f m %.2f %.2f l S\n", x1, y1, x2, y2));
        }

        void texto(String txt, float x, float baselineY, float tam, boolean negrita, int rgb) {
            actual.append("BT\n");
            actual.append(negrita ? "/F2 " : "/F1 ")
                    .append(String.format(Locale.US, "%.2f Tf\n", tam));
            actual.append(colorRgb(rgb)).append(" rg\n");
            actual.append(String.format(Locale.US, "1 0 0 1 %.2f %.2f Tm\n", x, baselineY));
            actual.append("(").append(escaparPdf(txt)).append(") Tj\n");
            actual.append("ET\n");
        }

        void parDato(String et, String val, float x, float baselineY) {
            texto(et, x, baselineY, 8.8f, true, 0x4A5A50);
            texto(val, x + 78f, baselineY, 8.8f, false, 0x17231C);
        }

        void escribirParrafo(String parrafo, float tam, boolean negrita, int rgb, float interlineado, String codigo) {
            List<String> lineas = ajustarLineas(parrafo, tam, ANCHO_UTIL);
            for (String ln : lineas) {
                asegurarEspacio(interlineado + 6f, codigo);
                texto(ln, MARGEN_X, y, tam, negrita, rgb);
                y -= interlineado;
            }
        }

        private static List<String> ajustarLineas(String texto, float tam, float anchoMax) {
            List<String> res = new ArrayList<>();
            if (texto == null || texto.trim().isEmpty()) {
                return res;
            }
            String[] bloques = texto.split("\\r?\\n");
            for (String bloque : bloques) {
                String[] palabras = bloque.trim().split("\\s+");
                StringBuilder linea = new StringBuilder();
                for (String p : palabras) {
                    if (p.isEmpty()) {
                        continue;
                    }
                    String prueba = linea.length() == 0 ? p : linea + " " + p;
                    if (anchoEstimado(prueba, tam) <= anchoMax) {
                        linea = new StringBuilder(prueba);
                    } else {
                        if (linea.length() > 0) {
                            res.add(linea.toString());
                        }
                        linea = new StringBuilder(p);
                    }
                }
                if (linea.length() > 0) {
                    res.add(linea.toString());
                }
            }
            return res;
        }

        private static float anchoEstimado(String s, float tam) {
            float suma = 0f;
            for (int i = 0; i < s.length(); i++) {
                char ch = s.charAt(i);
                if ("ilI1.,;:!'| ".indexOf(ch) >= 0) {
                    suma += 0.29f;
                } else if ("mwMW".indexOf(ch) >= 0) {
                    suma += 0.78f;
                } else if (Character.isUpperCase(ch)) {
                    suma += 0.65f;
                } else {
                    suma += 0.51f;
                }
            }
            return suma * tam;
        }

        private static String colorRgb(int rgb) {
            float r = ((rgb >> 16) & 0xFF) / 255f;
            float g = ((rgb >> 8) & 0xFF) / 255f;
            float b = (rgb & 0xFF) / 255f;
            return String.format(Locale.US, "%.3f %.3f %.3f", r, g, b);
        }

        private static String escaparPdf(String s) {
            if (s == null) {
                return "";
            }
            byte[] bytes = s.getBytes(WIN_1252);
            StringBuilder sb = new StringBuilder(bytes.length + 16);
            for (byte b : bytes) {
                int v = b & 0xFF;
                if (v == '\\' || v == '(' || v == ')') {
                    sb.append('\\').append((char) v);
                } else if (v >= 32 && v <= 126) {
                    sb.append((char) v);
                } else {
                    sb.append(String.format(Locale.US, "\\%03o", v));
                }
            }
            return sb.toString();
        }

        byte[] compilar(String codigo) throws IOException {
            int n = paginas.size();
            String fechaEmision = Formato.fecha(LocalDate.now());
            for (int i = 0; i < n; i++) {
                actual = paginas.get(i);
                linea(MARGEN_X, 50, ANCHO_A4 - MARGEN_X, 50, 0xCFDAD3, 0.7f);
                texto("Documento generado por CDTM_ERP  \u00b7  Emisi\u00f3n: " + fechaEmision
                        + "  \u00b7  " + codigo, MARGEN_X, 36, 8f, false, 0x62705F);
                String pagTxt = "P\u00e1gina " + (i + 1) + " de " + n;
                texto(pagTxt, ANCHO_A4 - MARGEN_X - 58, 36, 8f, true, 0x4A5A50);
            }

            // Objetos: 1=Catalog, 2=Pages, 3=Font F1, 4=Font F2, luego (Page, Content) por cada página
            List<byte[]> objetos = new ArrayList<>();
            StringBuilder kids = new StringBuilder();
            for (int i = 0; i < n; i++) {
                int pageObj = 5 + i * 2;
                kids.append(pageObj).append(" 0 R ");
            }
            objetos.add("<< /Type /Catalog /Pages 2 0 R >>".getBytes(StandardCharsets.ISO_8859_1));
            objetos.add(("<< /Type /Pages /Kids [ " + kids + "] /Count " + n + " >>")
                    .getBytes(StandardCharsets.ISO_8859_1));
            objetos.add("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>"
                    .getBytes(StandardCharsets.ISO_8859_1));
            objetos.add("<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>"
                    .getBytes(StandardCharsets.ISO_8859_1));

            for (int i = 0; i < n; i++) {
                int contentObj = 6 + i * 2;
                String pageDict = String.format(Locale.US,
                        "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 %.0f %.0f] "
                        + "/Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents %d 0 R >>",
                        ANCHO_A4, ALTO_A4, contentObj);
                objetos.add(pageDict.getBytes(StandardCharsets.ISO_8859_1));

                byte[] streamBytes = paginas.get(i).toString().getBytes(StandardCharsets.ISO_8859_1);
                ByteArrayOutputStream content = new ByteArrayOutputStream();
                content.write(("<< /Length " + streamBytes.length + " >>\nstream\n")
                        .getBytes(StandardCharsets.ISO_8859_1));
                content.write(streamBytes);
                content.write("\nendstream".getBytes(StandardCharsets.ISO_8859_1));
                objetos.add(content.toByteArray());
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            out.write("%PDF-1.4\n%\u00e2\u00e3\u00cf\u00d3\n".getBytes(StandardCharsets.ISO_8859_1));

            List<Integer> offsets = new ArrayList<>();
            for (int i = 0; i < objetos.size(); i++) {
                offsets.add(out.size());
                out.write(((i + 1) + " 0 obj\n").getBytes(StandardCharsets.ISO_8859_1));
                out.write(objetos.get(i));
                out.write("\nendobj\n".getBytes(StandardCharsets.ISO_8859_1));
            }

            int xrefPos = out.size();
            out.write(("xref\n0 " + (objetos.size() + 1) + "\n").getBytes(StandardCharsets.ISO_8859_1));
            out.write("0000000000 65535 f \n".getBytes(StandardCharsets.ISO_8859_1));
            for (int off : offsets) {
                out.write(String.format(Locale.US, "%010d 00000 n \n", off).getBytes(StandardCharsets.ISO_8859_1));
            }
            out.write(("trailer\n<< /Size " + (objetos.size() + 1) + " /Root 1 0 R >>\nstartxref\n"
                    + xrefPos + "\n%%EOF\n").getBytes(StandardCharsets.ISO_8859_1));
            return out.toByteArray();
        }
    }
}