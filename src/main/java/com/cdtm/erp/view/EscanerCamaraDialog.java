package com.cdtm.erp.view;

import com.cdtm.erp.util.Tema;
import com.github.sarxos.webcam.Webcam;
import com.github.sarxos.webcam.WebcamException;
import com.github.sarxos.webcam.WebcamLockException;
import com.github.sarxos.webcam.WebcamResolution;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.DecodeHintType;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.NotFoundException;
import com.google.zxing.Result;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.function.Function;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingWorker;
import javax.swing.Timer;

/**
 * Visor de cámara web para escanear carnets QR en fila: el video se dibuja con un marco guía y una línea de barrido,
 * cada ~150 ms se intenta decodificar el fotograma con ZXing y cada lectura nueva se entrega al manejador (que
 * registra la asistencia). El mismo código no se vuelve a procesar durante 3 segundos. La cámara se libera al cerrar.
 */
public class EscanerCamaraDialog extends JDialog {

    /** Respuesta del manejador: {@code ok} pinta el aviso en verde; si no, en ámbar/coral. */
    public static final class Resultado {
        final boolean ok;
        final String texto;

        public Resultado(boolean ok, String texto) {
            this.ok = ok;
            this.texto = texto;
        }
    }

    private static final long PAUSA_MISMO_CODIGO_MS = 3000;
    private static final long INTERVALO_ANALISIS_MS = 150;
    private static final long DURACION_AVISO_MS = 2500;

    private final Function<String, Resultado> manejador;
    private final Visor visor = new Visor();
    private final Map<String, Long> ultimaLectura = new HashMap<>();
    private volatile boolean activo = true;

    public EscanerCamaraDialog(Frame owner, Function<String, Resultado> manejador) {
        super(owner, "Escáner de carnets por cámara", true);
        this.manejador = manejador;
        construir();
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                cerrar();
            }
        });
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
        iniciarCamara();
    }

    private void construir() {
        JPanel raiz = new JPanel(new BorderLayout(0, 12));
        raiz.setBackground(Tema.FONDO_LIENZO);
        raiz.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel titulo = new JLabel("Escáner QR por cámara");
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titulo.setForeground(Tema.TEXTO);
        JLabel sub = new JLabel("Acerca el carnet al recuadro. Puedes escanear varios alumnos seguidos.");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(Tema.TEXTO_SUAVE);
        JPanel cab = new JPanel(new BorderLayout(0, 2));
        cab.setOpaque(false);
        cab.add(titulo, BorderLayout.NORTH);
        cab.add(sub, BorderLayout.CENTER);
        raiz.add(cab, BorderLayout.NORTH);

        JPanel tarjeta = new JPanel(new BorderLayout());
        tarjeta.setBackground(Tema.FONDO_TARJETA);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDE_TARJETA),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)));
        tarjeta.add(visor, BorderLayout.CENTER);
        raiz.add(tarjeta, BorderLayout.CENTER);

        JButton cerrar = new JButton("Cerrar cámara");
        cerrar.setBackground(Tema.VERDE);
        cerrar.setForeground(Color.WHITE);
        cerrar.addActionListener(e -> cerrar());
        JPanel pie = new JPanel(new BorderLayout());
        pie.setOpaque(false);
        pie.add(cerrar, BorderLayout.EAST);
        raiz.add(pie, BorderLayout.SOUTH);
        setContentPane(raiz);
    }

    private void cerrar() {
        activo = false; // el hilo de captura sale del bucle y libera la cámara en su finally
        visor.detener();
        dispose();
    }

    // -------------------------------------------------------------------------
    // Captura y análisis en segundo plano
    // -------------------------------------------------------------------------

    private void iniciarCamara() {
        new SwingWorker<Void, String>() {
            @Override
            protected Void doInBackground() throws Exception {
                Webcam cam = Webcam.getDefault();
                if (cam == null) {
                    throw new IllegalStateException("No se detectó ninguna cámara conectada.");
                }
                try {
                    cam.setViewSize(WebcamResolution.VGA.getSize());
                    cam.open();
                    MultiFormatReader lector = new MultiFormatReader();
                    Map<DecodeHintType, Object> pistas = new EnumMap<>(DecodeHintType.class);
                    pistas.put(DecodeHintType.POSSIBLE_FORMATS, List.of(BarcodeFormat.QR_CODE));
                    pistas.put(DecodeHintType.TRY_HARDER, Boolean.TRUE);
                    lector.setHints(pistas);
                    long ultimoAnalisis = 0;
                    while (activo) {
                        BufferedImage img = cam.getImage();
                        if (img == null) {
                            continue;
                        }
                        visor.setImagen(img);
                        long ahora = System.currentTimeMillis();
                        if (ahora - ultimoAnalisis < INTERVALO_ANALISIS_MS) {
                            continue;
                        }
                        ultimoAnalisis = ahora;
                        try {
                            Result r = lector.decodeWithState(
                                    new BinaryBitmap(new HybridBinarizer(new BufferedImageLuminanceSource(img))));
                            publish(r.getText());
                        } catch (NotFoundException ignorado) {
                            // fotograma sin QR: lo normal
                        } finally {
                            lector.reset();
                        }
                    }
                } finally {
                    cam.close();
                }
                return null;
            }

            @Override
            protected void process(List<String> lecturas) {
                for (String l : lecturas) {
                    alLeer(l);
                }
            }

            @Override
            protected void done() {
                try {
                    get();
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    visor.setError(mensajeError(ex.getCause()));
                }
            }
        }.execute();
    }

    private static String mensajeError(Throwable t) {
        if (t instanceof WebcamLockException) {
            return "La cámara está siendo usada por otra aplicación. Ciérrala e inténtalo de nuevo.";
        }
        if (t instanceof IllegalStateException) {
            return t.getMessage();
        }
        if (t instanceof WebcamException) {
            return "No se pudo abrir la cámara: " + (t.getMessage() == null ? "error desconocido" : t.getMessage());
        }
        return "Error de cámara: " + (t == null ? "desconocido" : t.toString());
    }

    /** En el hilo de eventos: ignora repeticiones de 3 s y entrega la lectura al manejador. */
    private void alLeer(String lectura) {
        if (!activo || lectura == null || lectura.trim().isEmpty()) {
            return;
        }
        long ahora = System.currentTimeMillis();
        Long previa = ultimaLectura.get(lectura);
        if (previa != null && ahora - previa < PAUSA_MISMO_CODIGO_MS) {
            return;
        }
        ultimaLectura.put(lectura, ahora);
        Resultado r = manejador.apply(lectura);
        visor.mostrarAviso(r);
    }

    // -------------------------------------------------------------------------
    // Panel de video
    // -------------------------------------------------------------------------

    private static final class Visor extends JPanel {

        private volatile BufferedImage imagen;
        private volatile String error;
        private Resultado aviso;
        private long avisoHasta;
        private float barrido; // 0..1 dentro del marco guía
        private int sentido = 1;
        private final Timer animacion = new Timer(30, e -> {
            barrido += 0.018f * sentido;
            if (barrido >= 1f || barrido <= 0f) {
                sentido = -sentido;
                barrido = Math.max(0f, Math.min(1f, barrido));
            }
            repaint();
        });

        Visor() {
            setPreferredSize(new Dimension(640, 480));
            setBackground(Tema.ARENA);
            animacion.start();
        }

        void detener() {
            animacion.stop();
        }

        void setImagen(BufferedImage img) {
            imagen = img;
        }

        void setError(String msg) {
            error = msg;
            repaint();
        }

        void mostrarAviso(Resultado r) {
            aviso = r;
            avisoHasta = System.currentTimeMillis() + DURACION_AVISO_MS;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            Graphics2D g = (Graphics2D) g0.create();
            Tema.calidad(g);
            int w = getWidth();
            int h = getHeight();
            BufferedImage img = imagen;
            if (img != null) {
                double esc = Math.min((double) w / img.getWidth(), (double) h / img.getHeight());
                int iw = (int) (img.getWidth() * esc);
                int ih = (int) (img.getHeight() * esc);
                g.drawImage(img, (w - iw) / 2, (h - ih) / 2, iw, ih, null);
            }
            if (error != null) {
                texto(g, error, w, h / 2, Tema.TEXTO_CORAL, 14f);
            } else if (img == null) {
                texto(g, "Iniciando cámara…", w, h / 2, Tema.TEXTO_SUAVE, 14f);
            } else {
                guia(g, w, h);
            }
            if (aviso != null && System.currentTimeMillis() < avisoHasta) {
                banner(g, w, h);
            }
            g.dispose();
        }

        private void guia(Graphics2D g, int w, int h) {
            int lado = (int) (Math.min(w, h) * 0.62);
            int x = (w - lado) / 2;
            int y = (h - lado) / 2;
            g.setColor(Tema.VERDE);
            g.setStroke(new BasicStroke(3f));
            g.draw(new RoundRectangle2D.Double(x, y, lado, lado, 18, 18));
            // esquinas doradas
            int c = 30;
            g.setColor(Tema.DORADO);
            g.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawPolyline(new int[] {x, x, x + c}, new int[] {y + c, y, y}, 3);
            g.drawPolyline(new int[] {x + lado - c, x + lado, x + lado}, new int[] {y, y, y + c}, 3);
            g.drawPolyline(new int[] {x, x, x + c}, new int[] {y + lado - c, y + lado, y + lado}, 3);
            g.drawPolyline(new int[] {x + lado - c, x + lado, x + lado}, new int[] {y + lado, y + lado, y + lado - c}, 3);
            // línea de barrido
            int ly = y + 8 + (int) ((lado - 16) * barrido);
            g.setColor(new Color(0x1B, 0x65, 0x35, 210));
            g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.drawLine(x + 12, ly, x + lado - 12, ly);
        }

        private void banner(Graphics2D g, int w, int h) {
            boolean ok = aviso.ok;
            Color fondo = ok ? Tema.VERDE : Tema.CREMA;
            Color letra = ok ? Color.WHITE : Tema.TEXTO_CREMA;
            g.setFont(new Font("Segoe UI", Font.BOLD, 15));
            FontMetrics fm = g.getFontMetrics();
            String t = aviso.texto;
            int bw = Math.min(w - 24, fm.stringWidth(t) + (ok ? 64 : 36));
            int bh = 38;
            int bx = (w - bw) / 2;
            int by = h - bh - 16;
            g.setColor(fondo);
            g.fill(new RoundRectangle2D.Double(bx, by, bw, bh, bh, bh));
            g.setColor(letra);
            int tx = bx + 18;
            if (ok) { // el tipo de letra no trae ✓: se dibuja con trazos
                g.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int cy = by + bh / 2;
                g.drawPolyline(new int[] {bx + 18, bx + 23, bx + 31}, new int[] {cy, cy + 5, cy - 6}, 3);
                tx = bx + 42;
            }
            g.drawString(t, tx, by + (bh - fm.getHeight()) / 2 + fm.getAscent());
        }

        private static void texto(Graphics2D g, String t, int w, int y, Color c, float tam) {
            g.setColor(c);
            g.setFont(new Font("Segoe UI", Font.BOLD, (int) tam));
            FontMetrics fm = g.getFontMetrics();
            // parte en líneas de ~60 caracteres para que no se salga del visor
            String[] palabras = t.split(" ");
            StringBuilder linea = new StringBuilder();
            int yy = y - fm.getHeight();
            for (String p : palabras) {
                if (linea.length() + p.length() > 60) {
                    g.drawString(linea.toString(), (w - fm.stringWidth(linea.toString())) / 2, yy);
                    yy += fm.getHeight();
                    linea.setLength(0);
                }
                linea.append(p).append(' ');
            }
            g.drawString(linea.toString(), (w - fm.stringWidth(linea.toString())) / 2, yy);
        }
    }
}
