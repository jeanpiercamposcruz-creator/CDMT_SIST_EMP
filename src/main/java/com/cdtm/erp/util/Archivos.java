package com.cdtm.erp.util;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;

/** Abre archivos, carpetas y enlaces con Desktop y, si falla, con {@code cmd /c start} (Windows). */
public final class Archivos {

    private Archivos() {
    }

    public static void abrir(File f) throws IOException {
        lanzar(Desktop.Action.OPEN, f.getAbsolutePath(), f, null);
    }

    public static void imprimir(File f) throws IOException {
        lanzar(Desktop.Action.PRINT, null, f, null);
    }

    public static void abrirUrl(java.net.URI uri) throws IOException {
        lanzar(Desktop.Action.BROWSE, uri.toString(), null, uri);
    }

    private static void lanzar(Desktop.Action accion, String destinoCmd, File f, java.net.URI uri) throws IOException {
        IOException fallo = null;
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(accion)) {
                switch (accion) {
                    case PRINT: Desktop.getDesktop().print(f); break;
                    case BROWSE: Desktop.getDesktop().browse(uri); break;
                    default: Desktop.getDesktop().open(f);
                }
                return;
            }
        } catch (IOException ex) {
            fallo = ex;
        }
        // shortcut: el respaldo solo existe en Windows; impresión directa sin él, el llamador abre el visor.
        if (destinoCmd != null && System.getProperty("os.name", "").toLowerCase().contains("win")) {
            // el título "" evita que start tome una ruta entre comillas como título de ventana
            new ProcessBuilder("cmd", "/c", "start", "", destinoCmd.replace("&", "^&")).start();
            return;
        }
        throw fallo != null ? fallo : new IOException("Este equipo no permite abrir archivos desde la aplicación.");
    }
}
