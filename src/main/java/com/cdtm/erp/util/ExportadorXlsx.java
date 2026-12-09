package com.cdtm.erp.util;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Escribe un archivo Excel real (.xlsx) sin librerias externas: encabezado verde, columnas autoajustadas, montos numericos. */
public final class ExportadorXlsx {

    private static final Pattern MONTO = Pattern.compile("^-?\\s*S/\\s*-?[0-9][0-9,]*(\\.[0-9]+)?$");

    private ExportadorXlsx() {
    }

    /** Exporta lo que muestra la tabla (sin columnas de acciones). Devuelve true si se guardo. */
    public static boolean guardar(JTable t, java.awt.Component padre, String nombreBase) {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Exportar a Excel");
        fc.setFileFilter(new FileNameExtensionFilter("Libro de Excel (*.xlsx)", "xlsx"));
        fc.setSelectedFile(new File(nombreBase + "_" + Formato.fecha(LocalDate.now()).replace('/', '-') + ".xlsx"));
        if (fc.showSaveDialog(padre) != JFileChooser.APPROVE_OPTION) {
            return false;
        }
        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".xlsx")) {
            f = new File(f.getParentFile(), f.getName() + ".xlsx");
        }
        if (f.exists() && com.cdtm.erp.ui.ModernDialog.option(padre, "El archivo ya existe. \u00bfDeseas reemplazarlo?",
                "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return false;
        }
        List<Integer> cols = new ArrayList<>();
        List<String> encabezados = new ArrayList<>();
        for (int c = 0; c < t.getColumnCount(); c++) {
            String n = t.getColumnName(c);
            if (n != null && !n.trim().isEmpty() && !n.equalsIgnoreCase("Acciones")) {
                cols.add(c);
                encabezados.add(n);
            }
        }
        List<List<String>> filas = new ArrayList<>();
        for (int r = 0; r < t.getRowCount(); r++) {
            List<String> fila = new ArrayList<>();
            for (int c : cols) {
                Object v = t.getValueAt(r, c);
                fila.add(v == null ? "" : String.valueOf(v));
            }
            filas.add(fila);
        }
        try {
            escribir(f, nombreBase, encabezados, filas);
            com.cdtm.erp.ui.ModernDialog.message(padre, "Archivo guardado:\n" + f.getAbsolutePath(), "Exportar a Excel",
                    JOptionPane.INFORMATION_MESSAGE);
            return true;
        } catch (IOException ex) {
            com.cdtm.erp.ui.ModernDialog.message(padre, "No se pudo guardar el archivo: " + ex.getMessage(), "Exportar a Excel",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private static String xml(String s) {
        StringBuilder sb = new StringBuilder();
        for (char ch : s.toCharArray()) {
            switch (ch) {
                case '&':
                    sb.append("&amp;");
                    break;
                case '<':
                    sb.append("&lt;");
                    break;
                case '>':
                    sb.append("&gt;");
                    break;
                case '"':
                    sb.append("&quot;");
                    break;
                default:
                    if (ch >= 32 || ch == '\t' || ch == '\n') {
                        sb.append(ch);
                    }
            }
        }
        return sb.toString();
    }

    private static String ref(int col, int fila) {
        StringBuilder c = new StringBuilder();
        int n = col;
        do {
            c.insert(0, (char) ('A' + n % 26));
            n = n / 26 - 1;
        } while (n >= 0);
        return c.toString() + fila;
    }

    static String hoja(List<String> enc, List<List<String>> filas) {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n");
        sb.append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">");
        sb.append("<sheetViews><sheetView workbookViewId=\"0\"><pane ySplit=\"1\" topLeftCell=\"A2\" activePane=\"bottomLeft\" state=\"frozen\"/></sheetView></sheetViews>");
        sb.append("<cols>");
        for (int c = 0; c < enc.size(); c++) {
            int max = enc.get(c).length();
            for (List<String> f : filas) {
                max = Math.max(max, f.get(c).length());
            }
            sb.append("<col min=\"").append(c + 1).append("\" max=\"").append(c + 1).append("\" width=\"")
                    .append(Math.min(60, Math.max(10, max + 3))).append("\" customWidth=\"1\"/>");
        }
        sb.append("</cols><sheetData>");
        sb.append("<row r=\"1\">");
        for (int c = 0; c < enc.size(); c++) {
            sb.append("<c r=\"").append(ref(c, 1)).append("\" t=\"inlineStr\" s=\"1\"><is><t>").append(xml(enc.get(c)))
                    .append("</t></is></c>");
        }
        sb.append("</row>");
        int r = 2;
        for (List<String> f : filas) {
            sb.append("<row r=\"").append(r).append("\">");
            for (int c = 0; c < f.size(); c++) {
                String v = f.get(c).trim();
                String celda = ref(c, r);
                if (MONTO.matcher(v).matches()) {
                    String num = v.replace("S/", "").replace(",", "").replace(" ", "");
                    sb.append("<c r=\"").append(celda).append("\" s=\"2\"><v>").append(num).append("</v></c>");
                } else if (!v.isEmpty()) {
                    sb.append("<c r=\"").append(celda).append("\" t=\"inlineStr\"><is><t xml:space=\"preserve\">")
                            .append(xml(v)).append("</t></is></c>");
                }
            }
            sb.append("</row>");
            r++;
        }
        sb.append("</sheetData></worksheet>");
        return sb.toString();
    }

    public static void escribir(File destino, String nombreHoja, List<String> enc, List<List<String>> filas)
            throws IOException {
        String hoja = nombreHoja.replaceAll("[\\\\/?*\\[\\]:]", "_");
        if (hoja.length() > 31) {
            hoja = hoja.substring(0, 31);
        }
        String[][] partes = {
            {"[Content_Types].xml", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
                + "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
                + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
                + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
                + "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>"
                + "<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>"
                + "<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>"
                + "</Types>"},
            {"_rels/.rels", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
                + "</Relationships>"},
            {"xl/workbook.xml", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
                + "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" "
                + "xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">"
                + "<sheets><sheet name=\"" + xml(hoja) + "\" sheetId=\"1\" r:id=\"rId1\"/></sheets></workbook>"},
            {"xl/_rels/workbook.xml.rels", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/>"
                + "<Relationship Id=\"rId2\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>"
                + "</Relationships>"},
            {"xl/styles.xml", "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
                + "<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
                + "<numFmts count=\"1\"><numFmt numFmtId=\"164\" formatCode=\"&quot;S/ &quot;#,##0.00\"/></numFmts>"
                + "<fonts count=\"2\"><font><sz val=\"11\"/><name val=\"Calibri\"/></font>"
                + "<font><b/><sz val=\"11\"/><color rgb=\"FFFFFFFF\"/><name val=\"Calibri\"/></font></fonts>"
                + "<fills count=\"3\"><fill><patternFill patternType=\"none\"/></fill><fill><patternFill patternType=\"gray125\"/></fill>"
                + "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FF14633F\"/><bgColor indexed=\"64\"/></patternFill></fill></fills>"
                + "<borders count=\"1\"><border><left/><right/><top/><bottom/><diagonal/></border></borders>"
                + "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>"
                + "<cellXfs count=\"3\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>"
                + "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"2\" borderId=\"0\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\"/>"
                + "<xf numFmtId=\"164\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyNumberFormat=\"1\"/></cellXfs>"
                + "<cellStyles count=\"1\"><cellStyle name=\"Normal\" xfId=\"0\" builtinId=\"0\"/></cellStyles>"
                + "</styleSheet>"},
            {"xl/worksheets/sheet1.xml", hoja(enc, filas)}
        };
        try (ZipOutputStream z = new ZipOutputStream(new FileOutputStream(destino), StandardCharsets.UTF_8)) {
            for (String[] p : partes) {
                z.putNextEntry(new ZipEntry(p[0]));
                z.write(p[1].getBytes(StandardCharsets.UTF_8));
                z.closeEntry();
            }
        }
    }
}
