package com.cdtm.erp.view;

import com.cdtm.erp.service.NotificacionPadresService;
import com.cdtm.erp.service.NotificacionPadresService.Canal;
import com.cdtm.erp.service.NotificacionPadresService.Contacto;
import com.cdtm.erp.util.Estilo;
import com.cdtm.erp.util.FotoAlumno;
import com.cdtm.erp.util.Tema;
import com.cdtm.erp.view.ComponentesMensajeria.BotonPildora;
import com.cdtm.erp.view.ComponentesMensajeria.Interruptor;
import com.cdtm.erp.view.ComponentesMensajeria.Redondeado;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

/**
 * Vista de chat dentro del teléfono: ficha del contacto, hilo de mensajes enviados con su estado, cuadro de texto
 * editable con el mensaje redactado, interruptor "Tiene WhatsApp" y botón Enviar. El envío es gratuito: abre
 * WhatsApp con el texto prellenado y/o envía el correo por SMTP en segundo plano.
 */
final class ChatMensajeria extends JPanel {

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final Color OK = new Color(0x14633F);

    private Contacto contacto;
    private String borrador = "";
    private final FichaContacto ficha = new FichaContacto();
    private final Hilo hilo = new Hilo();
    private final JScrollPane scrollHilo = new JScrollPane(hilo, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
    private final JTextArea txtMensaje = new JTextArea();
    private final Interruptor swWhatsApp = new Interruptor("Tiene WhatsApp");
    private final BotonPildora btnEnviar = new BotonPildora("Enviar", "enviar");

    ChatMensajeria() {
        super(new BorderLayout(0, 8));
        setOpaque(false);

        add(ficha, BorderLayout.NORTH);

        Redondeado zonaHilo = new Redondeado(Tema.FONDO_LIENZO, 18);
        zonaHilo.setLayout(new BorderLayout());
        zonaHilo.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 2));
        scrollHilo.setBorder(null);
        scrollHilo.setOpaque(false);
        scrollHilo.getViewport().setOpaque(false);
        Tema.scrollbars(scrollHilo);
        zonaHilo.add(scrollHilo, BorderLayout.CENTER);
        add(zonaHilo, BorderLayout.CENTER);

        txtMensaje.setLineWrap(true);
        txtMensaje.setWrapStyleWord(true);
        txtMensaje.setOpaque(false);
        txtMensaje.setFont(Estilo.normal(13f));
        txtMensaje.setForeground(ComponentesMensajeria.TEXTO);
        txtMensaje.setCaretColor(ComponentesMensajeria.VERDE);
        txtMensaje.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        JScrollPane scrollTxt = new JScrollPane(txtMensaje, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollTxt.setBorder(null);
        scrollTxt.setOpaque(false);
        scrollTxt.getViewport().setOpaque(false);
        Tema.scrollbars(scrollTxt);
        Redondeado cajaTxt = new Redondeado(Color.WHITE, 16);
        cajaTxt.setLayout(new BorderLayout());
        cajaTxt.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 6));
        cajaTxt.add(scrollTxt, BorderLayout.CENTER);
        cajaTxt.setPreferredSize(new Dimension(100, 104));

        JPanel filaEnvio = new JPanel(new BorderLayout());
        filaEnvio.setOpaque(false);
        filaEnvio.add(swWhatsApp, BorderLayout.WEST);
        filaEnvio.add(btnEnviar, BorderLayout.EAST);

        JPanel compositor = new JPanel(new BorderLayout(0, 8));
        compositor.setOpaque(false);
        compositor.add(cajaTxt, BorderLayout.CENTER);
        compositor.add(filaEnvio, BorderLayout.SOUTH);
        add(compositor, BorderLayout.SOUTH);

        swWhatsApp.alCambiar(e -> actualizarEnvio());
        btnEnviar.alPulsar(this::enviar);
        txtMensaje.getInputMap().put(KeyStroke.getKeyStroke("control ENTER"), "enviar");
        txtMensaje.getActionMap().put("enviar", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                enviar();
            }
        });
    }

    /** Abre el chat de un contacto con el mensaje ya redactado según la hora actual. */
    void mostrar(Contacto c) {
        contacto = c;
        hilo.limpiar();
        ficha.setContacto(c);
        LocalTime ahora = LocalTime.now();
        borrador = NotificacionPadresService.redactarMensaje(c, ahora);
        txtMensaje.setText(borrador);
        txtMensaje.setCaretPosition(0);
        swWhatsApp.setEnabled(c.tieneCelular());
        swWhatsApp.setSelected(c.tieneCelular());
        if (c.tieneCelular() || c.tieneCorreo()) {
            hilo.nota("Mensaje redactado automáticamente (" + NotificacionPadresService.saludo(ahora).toLowerCase()
                    + ", " + ahora.format(HORA) + "). Puedes editarlo antes de enviar.");
        } else {
            hilo.nota("Este alumno no tiene WhatsApp ni correo válidos. Actualiza su ficha en Matrículas.");
        }
        actualizarEnvio();
    }

    void enfocarMensaje() {
        txtMensaje.requestFocusInWindow();
    }

    private Canal canalActual() {
        return contacto == null ? Canal.NINGUNO
                : NotificacionPadresService.canalPara(contacto.getCelular(), contacto.getCorreo(), swWhatsApp.isSelected());
    }

    private void actualizarEnvio() {
        Canal canal = canalActual();
        btnEnviar.setEnabled(canal != Canal.NINGUNO);
        String tip;
        switch (canal) {
            case WHATSAPP_Y_CORREO:
                tip = "Abre WhatsApp con el texto y envía también el correo";
                break;
            case SOLO_WHATSAPP:
                tip = "Abre WhatsApp con el texto (el alumno no tiene correo)";
                break;
            case SOLO_CORREO:
                tip = "Envía solo el correo electrónico";
                break;
            default:
                tip = "Sin canal disponible: marca \"Tiene WhatsApp\" o registra un correo en la ficha";
        }
        btnEnviar.setToolTipText(tip);
    }

    // ------------------------------------------------------------------ envío

    private void enviar() {
        final Contacto c = contacto;
        final String texto = txtMensaje.getText().trim();
        final Canal canal = canalActual();
        final boolean editado = !texto.equals(borrador.trim());
        if (c == null || canal == Canal.NINGUNO) {
            return;
        }
        if (texto.isEmpty()) {
            hilo.nota("Escribe un mensaje antes de enviar.");
            return;
        }
        final Hilo.Entrada entrada = hilo.mensaje(texto, canal.usaCorreo() ? "Enviando…" : "", ComponentesMensajeria.SUAVE);
        txtMensaje.setText("");

        // WhatsApp: se abre en el acto con el texto prellenado (la persona solo confirma el envío allá).
        String falloWa = null;
        if (canal.usaWhatsApp()) {
            try {
                NotificacionPadresService.abrirWhatsApp(c.getCelular(), texto);
            } catch (Exception ex) {
                falloWa = mensajeDe(ex);
            }
        }
        final String falloWhatsApp = falloWa;

        if (!canal.usaCorreo()) {
            terminar(entrada, texto, canal, falloWhatsApp, null, true);
            return;
        }
        // Correo: SMTP en segundo plano para no congelar la ventana.
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                NotificacionPadresService.enviarCorreo(c.getCorreo(), NotificacionPadresService.asunto(c),
                        editado ? NotificacionPadresService.redactarCorreoHtml(c, LocalTime.now(), texto)
                                : NotificacionPadresService.redactarCorreoHtml(c, LocalTime.now()));
                return null;
            }

            @Override
            protected void done() {
                String falloCorreo = null;
                try {
                    get();
                } catch (ExecutionException ex) {
                    falloCorreo = mensajeDe(ex.getCause() == null ? ex : ex.getCause());
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    falloCorreo = "envío interrumpido";
                }
                terminar(entrada, texto, canal, falloWhatsApp, falloCorreo, false);
            }
        }.execute();
    }

    /** Escribe el estado final en la burbuja; si ningún canal funcionó devuelve el texto al cuadro para reintentar. */
    private void terminar(Hilo.Entrada entrada, String texto, Canal canal, String falloWa, String falloCorreo,
            boolean sinCorreo) {
        boolean waOk = canal.usaWhatsApp() && falloWa == null;
        boolean correoOk = canal.usaCorreo() && falloCorreo == null && !sinCorreo;
        String estado;
        Color color;
        if ((!canal.usaWhatsApp() || waOk) && (!canal.usaCorreo() || correoOk)) {
            estado = canal.estado();
            color = OK;
        } else if (waOk || correoOk) {
            estado = (waOk ? "✓ WhatsApp abierto" : "✓ Enviado por Correo") + " · ✕ "
                    + (waOk ? "Correo no enviado: " + falloCorreo : "WhatsApp no se pudo abrir: " + falloWa);
            color = Tema.DORADO_OSC;
        } else {
            estado = "✕ No se pudo enviar: " + (falloWa != null ? falloWa : falloCorreo);
            color = Tema.TEXTO_CORAL;
        }
        hilo.estado(entrada, estado, color);
        if (falloWa != null) {
            hilo.nota("WhatsApp: " + falloWa);
        }
        if (falloCorreo != null) {
            hilo.nota("Correo: " + falloCorreo);
        }
        if (!waOk && !correoOk && txtMensaje.getText().trim().isEmpty()) {
            txtMensaje.setText(texto);
        }
    }

    private static String mensajeDe(Throwable ex) {
        String m = ex.getMessage();
        return m == null || m.trim().isEmpty() ? ex.getClass().getSimpleName() : m.trim();
    }

    // ------------------------------------------------------------------ ficha del contacto

    /** Tarjeta superior: foto, código y DNI, resumen del motivo y canales disponibles. */
    private static final class FichaContacto extends Redondeado {

        private Contacto c;

        FichaContacto() {
            super(Color.WHITE, 18);
            setPreferredSize(new Dimension(100, 72));
        }

        void setContacto(Contacto c) {
            this.c = c;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            if (c == null) {
                return;
            }
            Graphics2D g = (Graphics2D) g0.create();
            Tema.calidad(g);
            int h = getHeight();
            FotoAlumno.pintar(g, this, c.getAlumno().getFoto(), 12, (h - 48) / 2, 48);
            int x = 70;
            int max = getWidth() - x - 12;
            g.setFont(Estilo.negrita(13f));
            g.setColor(ComponentesMensajeria.TEXTO);
            FontMetrics fm = g.getFontMetrics();
            String dni = c.getAlumno().getDni() == null || c.getAlumno().getDni().isEmpty() ? "sin DNI"
                    : "DNI " + c.getAlumno().getDni();
            g.drawString(ComponentesMensajeria.elipsis(c.getAlumno().getId() + "  ·  " + dni, fm, max), x, 26);
            g.setFont(Estilo.negrita(12f));
            g.setColor(colorMotivo(c));
            g.drawString(ComponentesMensajeria.elipsis(c.getResumen(), g.getFontMetrics(), max), x, 44);
            ComponentesMensajeria.pintarInsignias(g, x, 62, c);
            g.dispose();
        }
    }

    static Color colorMotivo(Contacto c) {
        switch (c.getMotivo()) {
            case DEUDA:
                return Tema.TEXTO_CORAL;
            case INCOMPLETO:
                return Tema.DORADO_OSC;
            case SALIDA:
                return Tema.TEXTO_CORAL;
            default:
                return Tema.TEXTO_AZUL;
        }
    }

    // ------------------------------------------------------------------ hilo de mensajes

    /** Mensajes enviados y avisos del sistema, dibujados a mano con ajuste de línea propio. */
    private static final class Hilo extends JComponent implements Scrollable {

        static final class Entrada {
            boolean nota;
            String texto;
            String estado;
            Color colorEstado;
            String hora;
        }

        private static final int INTERLINEA = 17;
        private static final int MARGEN = 10;

        private final List<Entrada> entradas = new ArrayList<Entrada>();

        Hilo() {
            setOpaque(false);
        }

        void limpiar() {
            entradas.clear();
            cambio(false);
        }

        void nota(String texto) {
            Entrada e = new Entrada();
            e.nota = true;
            e.texto = texto;
            entradas.add(e);
            cambio(true);
        }

        Entrada mensaje(String texto, String estado, Color color) {
            Entrada e = new Entrada();
            e.texto = texto;
            e.estado = estado;
            e.colorEstado = color;
            e.hora = LocalTime.now().format(HORA);
            entradas.add(e);
            cambio(true);
            return e;
        }

        void estado(Entrada e, String estado, Color color) {
            e.estado = estado;
            e.colorEstado = color;
            cambio(true);
        }

        private void cambio(boolean alFinal) {
            revalidate();
            repaint();
            if (alFinal) {
                SwingUtilities.invokeLater(() -> {
                    Rectangle r = new Rectangle(0, Math.max(0, getHeight() - 1), 1, 1);
                    scrollRectToVisible(r);
                });
            }
        }

        private int anchoDisponible() {
            return getParent() != null && getParent().getWidth() > 0 ? getParent().getWidth() : 300;
        }

        /** Parte el texto en líneas que caben en {@code ancho}, respetando los saltos de línea. */
        private static List<String> envolver(String texto, FontMetrics fm, int ancho) {
            List<String> lineas = new ArrayList<String>();
            for (String parrafo : texto.split("\n", -1)) {
                if (parrafo.isEmpty()) {
                    lineas.add("");
                    continue;
                }
                StringBuilder actual = new StringBuilder();
                for (String palabra : parrafo.split(" ")) {
                    String prueba = actual.length() == 0 ? palabra : actual + " " + palabra;
                    if (fm.stringWidth(prueba) <= ancho || actual.length() == 0) {
                        actual.setLength(0);
                        actual.append(prueba);
                        while (fm.stringWidth(actual.toString()) > ancho && actual.length() > 1) {
                            int corte = actual.length() - 1;
                            while (corte > 1 && fm.stringWidth(actual.substring(0, corte)) > ancho) {
                                corte--;
                            }
                            lineas.add(actual.substring(0, corte));
                            actual.delete(0, corte);
                        }
                    } else {
                        lineas.add(actual.toString());
                        actual.setLength(0);
                        actual.append(palabra);
                    }
                }
                lineas.add(actual.toString());
            }
            return lineas;
        }

        @Override
        public Dimension getPreferredSize() {
            FontMetrics fmT = getFontMetrics(Estilo.normal(13f));
            FontMetrics fmN = getFontMetrics(Estilo.normal(11f));
            int ancho = anchoDisponible();
            int alto = MARGEN;
            for (Entrada e : entradas) {
                alto += altoEntrada(e, ancho, e.nota ? fmN : fmT) + 8;
            }
            return new Dimension(ancho, alto + MARGEN);
        }

        private int altoEntrada(Entrada e, int ancho, FontMetrics fm) {
            if (e.nota) {
                return envolver(e.texto, fm, ancho - 70).size() * 15 + 12;
            }
            return envolver(e.texto, fm, ancho - 64).size() * INTERLINEA + 40;
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.calidad(g);
            int ancho = getWidth();
            int y = MARGEN;
            for (Entrada e : entradas) {
                if (e.nota) {
                    g.setFont(Estilo.normal(11f));
                    FontMetrics fm = g.getFontMetrics();
                    List<String> lineas = envolver(e.texto, fm, ancho - 70);
                    int w = 0;
                    for (String l : lineas) {
                        w = Math.max(w, fm.stringWidth(l));
                    }
                    int h = lineas.size() * 15 + 12;
                    int x = (ancho - w - 20) / 2;
                    g.setColor(new Color(0xE6E1D3));
                    g.fillRoundRect(x, y, w + 20, h, 14, 14);
                    g.setColor(new Color(0x5E6358));
                    int ly = y + 6 + fm.getAscent();
                    for (String l : lineas) {
                        g.drawString(l, (ancho - fm.stringWidth(l)) / 2, ly);
                        ly += 15;
                    }
                    y += h + 8;
                } else {
                    g.setFont(Estilo.normal(13f));
                    FontMetrics fm = g.getFontMetrics();
                    List<String> lineas = envolver(e.texto, fm, ancho - 64);
                    int w = 0;
                    for (String l : lineas) {
                        w = Math.max(w, fm.stringWidth(l));
                    }
                    g.setFont(ComponentesMensajeria.fuenteEstado(11));
                    FontMetrics fe = g.getFontMetrics();
                    int wEstado = fe.stringWidth(e.estado == null ? "" : e.estado) + fe.stringWidth(e.hora) + 18;
                    int anchoBurbuja = Math.min(ancho - 20, Math.max(w, Math.min(wEstado, ancho - 64)) + 24);
                    int h = lineas.size() * INTERLINEA + 40;
                    int x = ancho - anchoBurbuja - MARGEN;
                    g.setColor(new Color(0xD9EFD2));
                    g.fillRoundRect(x, y, anchoBurbuja, h, 16, 16);
                    g.setFont(Estilo.normal(13f));
                    g.setColor(ComponentesMensajeria.TEXTO);
                    int ly = y + 9 + g.getFontMetrics().getAscent();
                    for (String l : lineas) {
                        g.drawString(l, x + 12, ly);
                        ly += INTERLINEA;
                    }
                    g.setFont(ComponentesMensajeria.fuenteEstado(11));
                    g.setColor(e.colorEstado == null ? ComponentesMensajeria.SUAVE : e.colorEstado);
                    int disp = anchoBurbuja - 24 - fe.stringWidth(e.hora) - 8;
                    g.drawString(ComponentesMensajeria.elipsis(e.estado == null ? "" : e.estado, fe, Math.max(30, disp)),
                            x + 12, y + h - 9);
                    g.setColor(ComponentesMensajeria.SUAVE);
                    g.drawString(e.hora, x + anchoBurbuja - 12 - fe.stringWidth(e.hora), y + h - 9);
                    y += h + 8;
                }
            }
            g.dispose();
        }

        // Scrollable: ancho = el de la vista; el alto crece con los mensajes.
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return new Dimension(300, 200);
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(40, visibleRect.height - 30);
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
