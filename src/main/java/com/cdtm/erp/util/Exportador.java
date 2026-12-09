package com.cdtm.erp.util;

import java.awt.Component;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Copia al portapapeles (para pegar en Excel) o exporta a CSV lo que se ve en una tabla. */
public final class Exportador {

    private Exportador() {
    }

    private static String limpiar(Object v) {
        return v == null ? "" : String.valueOf(v).replaceAll("[\\t\\r\\n]+", " ");
    }

    public static void copiar(JTable t, Component padre) {
        StringBuilder sb = new StringBuilder();
        for (int c = 0; c < t.getColumnCount(); c++) {
            sb.append(c > 0 ? "\t" : "").append(limpiar(t.getColumnName(c)));
        }
        for (int r = 0; r < t.getRowCount(); r++) {
            sb.append('\n');
            for (int c = 0; c < t.getColumnCount(); c++) {
                sb.append(c > 0 ? "\t" : "").append(limpiar(t.getValueAt(r, c)));
            }
        }
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(sb.toString()), null);
        com.cdtm.erp.ui.ModernDialog.message(padre, "Copiado. Pega en Excel o Google Sheets con Ctrl+V.",
                "Copiar para Excel", JOptionPane.INFORMATION_MESSAGE);
    }

    private static String csv(Object v) {
        String s = limpiar(v);
        if (s.contains(";") || s.contains("\"")) {
            s = "\"" + s.replace("\"", "\"\"") + "\"";
        }
        return s;
    }

    public static void guardarCsv(JTable t, Component padre, String nombreBase) {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Exportar a CSV");
        fc.setFileFilter(new FileNameExtensionFilter("Archivo CSV (Excel)", "csv"));
        fc.setSelectedFile(new File(nombreBase + "_" + Formato.fecha(LocalDate.now()).replace('/', '-') + ".csv"));
        if (fc.showSaveDialog(padre) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".csv")) {
            f = new File(f.getParentFile(), f.getName() + ".csv");
        }
        if (f.exists() && com.cdtm.erp.ui.ModernDialog.option(padre, "El archivo ya existe. \u00bfDeseas reemplazarlo?",
                "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try (Writer w = new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8)) {
            w.write('\uFEFF');
            for (int c = 0; c < t.getColumnCount(); c++) {
                w.write((c > 0 ? ";" : "") + csv(t.getColumnName(c)));
            }
            w.write("\r\n");
            for (int r = 0; r < t.getRowCount(); r++) {
                for (int c = 0; c < t.getColumnCount(); c++) {
                    w.write((c > 0 ? ";" : "") + csv(t.getValueAt(r, c)));
                }
                w.write("\r\n");
            }
            com.cdtm.erp.ui.ModernDialog.message(padre, "Archivo guardado:\n" + f.getAbsolutePath(),
                    "Exportar a CSV", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            com.cdtm.erp.ui.ModernDialog.message(padre, "No se pudo guardar el archivo: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Exporta la tabla a un libro de Excel (.xlsx) real. */
    public static void guardarExcel(JTable t, Component padre, String nombreBase) {
        ExportadorXlsx.guardar(t, padre, nombreBase);
    }
}
