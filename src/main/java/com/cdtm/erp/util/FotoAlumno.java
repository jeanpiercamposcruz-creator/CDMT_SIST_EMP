package com.cdtm.erp.util;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.imageio.ImageIO;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;

/**
 * Foto circular del alumno para listas y chats. La ruta guardada en la ficha se lee en un hilo aparte (las fotos
 * del celular pueden pesar varios MB), se recorta a un círculo suave y se guarda en caché; mientras tanto, y si
 * la ruta no existe o no es una imagen, se dibuja el avatar SVG estándar de usuario.
 */
public final class FotoAlumno {

    private static final Object SIN_FOTO = new Object();
    private static final int MAX_CACHE = 300;

    private static final Map<String, Object> CACHE = new LinkedHashMap<String, Object>(64, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Object> e) {
            return size() > MAX_CACHE;
        }
    };

    private static final ExecutorService CARGA = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "fotos-alumnos");
        t.setDaemon(true);
        return t;
    });

    private FotoAlumno() {
    }

    /**
     * Dibuja la foto (o el avatar) en el círculo de diámetro {@code d} con esquina superior izquierda (x, y).
     * Cuando termina de cargar una foto pide repintar {@code destino}.
     */
    public static void pintar(Graphics2D g, final JComponent destino, final String ruta, int x, int y, int d) {
        Object foto = null;
        if (ruta != null && !ruta.trim().isEmpty()) {
            final String clave = ruta.trim() + "@" + d;
            final int diametro = d;
            synchronized (CACHE) {
                foto = CACHE.get(clave);
                if (foto == null) {
                    CACHE.put(clave, SIN_FOTO);   // marca "cargando": evita encolar la misma foto varias veces
                    foto = SIN_FOTO;
                    CARGA.execute(() -> {
                        BufferedImage img = cargar(clave.substring(0, clave.lastIndexOf('@')), diametro);
                        if (img != null) {
                            synchronized (CACHE) {
                                CACHE.put(clave, img);
                            }
                            SwingUtilities.invokeLater(destino::repaint);
                        }
                    });
                }
            }
        }
        if (foto instanceof BufferedImage) {
            g.drawImage((BufferedImage) foto, x, y, null);
        } else {
            avatar(g, x, y, d);
        }
    }

    /** Avatar estándar: círculo menta con la silueta SVG de usuario. */
    public static void avatar(Graphics2D g0, int x, int y, int d) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(0xDCEBE1));
        g.fill(new Ellipse2D.Double(x, y, d, d));
        IconoSvg.de("usuario").pintar(g, x + d * 0.2, y + d * 0.2, d * 0.6, new Color(0x1B6535));
        g.dispose();
    }

    /** Lee la imagen y la recorta (cubriendo el cuadrado) dentro de un círculo con borde suavizado. */
    private static BufferedImage cargar(String ruta, int d) {
        try {
            File f = new File(ruta);
            if (!f.isFile()) {
                return null;
            }
            BufferedImage origen = ImageIO.read(f);
            if (origen == null) {
                return null;
            }
            int lado = Math.min(origen.getWidth(), origen.getHeight());
            BufferedImage cuadro = origen.getSubimage((origen.getWidth() - lado) / 2, (origen.getHeight() - lado) / 2,
                    lado, lado);
            Image chica = cuadro.getScaledInstance(d, d, Image.SCALE_AREA_AVERAGING);
            BufferedImage res = new BufferedImage(d, d, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = res.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(Color.WHITE);
            g.fill(new Ellipse2D.Double(0, 0, d, d));
            g.setComposite(AlphaComposite.SrcIn);
            g.drawImage(chica, 0, 0, null);
            g.dispose();
            return res;
        } catch (Exception | OutOfMemoryError ex) {
            return null;
        }
    }
}
