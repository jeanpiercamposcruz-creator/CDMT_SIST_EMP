package com.cdtm.erp.view;

import com.cdtm.erp.service.NotificacionPadresService;
import com.cdtm.erp.service.NotificacionPadresService.Contacto;
import com.cdtm.erp.service.NotificacionPadresService.Motivo;
import com.cdtm.erp.util.Estilo;
import com.cdtm.erp.util.Formato;
import com.cdtm.erp.util.FotoAlumno;
import com.cdtm.erp.util.Tema;
import com.cdtm.erp.view.ComponentesMensajeria.BotonCabecera;
import com.cdtm.erp.view.ComponentesMensajeria.CampoBusqueda;
import com.cdtm.erp.view.ComponentesMensajeria.Pildora;
import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.geom.Area;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Centro de mensajería flotante con forma de smartphone. Se añade al {@code JLayeredPane} de la ventana, así que
 * se despliega sobre el contenido (a la izquierda) sin cerrar ni ocultar el menú principal.
 *
 * <p>Vista de lista: búsqueda por código, DNI o nombre, tres filtros (Deuda, Incompleto, Inasistencia) y los
 * contactos con foto. Al elegir uno pasa a la vista de chat ({@link ChatMensajeria}). Marco redondeado (arco de
 * 28 px), sombra difusa dibujada con Graphics2D, cabecera esmeralda {@code #1B6535} y animación de apertura y
 * cierre con {@link Timer} a ~60 FPS.
 */
public final class PanelMensajeriaFlotante extends JPanel {

    static final int ANCHO_TELEFONO = 385;
    static final int ARCO = 28;
    private static final int SOMBRA = 24;
    private static final int ALTO_CABECERA = 66;
    private static final double PROPORCION_ALTO = 0.62;
    private static final int MARGEN_VENTANA = 14;
    private static final int DURACION_MS = 240;
    private static final String LISTA = "lista";
    private static final String CHAT = "chat";

    // ---- animación
    private final Timer animador = new Timer(16, e -> avanzarAnimacion());
    private double t;               // 0 = oculto, 1 = visible (lineal)
    private boolean abriendo;
    private long ultimoTick;
    private int xVisible;
    private int yVisible;
    private int xOculto;
    private Runnable alCambiarEstado;

    // ---- caché de la sombra
    private BufferedImage sombra;
    private int sombraAncho;
    private int sombraAlto;

    // ---- cabecera
    private final JLabel lblTitulo = new JLabel("Mensajes");
    private final JLabel lblSubtitulo = new JLabel("WhatsApp y correo · sin costo");
    private JPanel izq;
    private final BotonCabecera btnAtras = new BotonCabecera(BotonCabecera.Tipo.ATRAS, "Volver a la lista");
    private final BotonCabecera btnCerrar = new BotonCabecera(BotonCabecera.Tipo.CERRAR, "Cerrar");

    // ---- cuerpo
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel cuerpo = new JPanel(tarjetas);
    private final ChatMensajeria chat = new ChatMensajeria();

    // ---- lista
    private final CampoBusqueda txtBusqueda = new CampoBusqueda("Buscar por código, DNI o nombre");
    private final Pildora[] pildoras = new Pildora[Motivo.values().length];
    private final JLabel lblInfo = new JLabel(" ");
    private final DefaultListModel<Contacto> modelo = new DefaultListModel<Contacto>();
    private final ListaContactos lista = new ListaContactos(modelo);
    private Motivo filtro = Motivo.DEUDA;
    private boolean enChat;

    public PanelMensajeriaFlotante() {
        super(new BorderLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(SOMBRA, SOMBRA, SOMBRA, SOMBRA));
        setVisible(false);

        add(construirCabecera(), BorderLayout.NORTH);
        cuerpo.setOpaque(false);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(10, 12, 14, 12));
        cuerpo.add(construirLista(), LISTA);
        cuerpo.add(chat, CHAT);
        add(cuerpo, BorderLayout.CENTER);

        btnCerrar.alPulsar(this::cerrar);
        btnAtras.alPulsar(this::mostrarLista);
        izq.setVisible(false);
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke("ESCAPE"), "cerrarMensajeria");
        getActionMap().put("cerrarMensajeria", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                cerrar();
            }
        });
    }

    // ------------------------------------------------------------------ construcción

    private JPanel construirCabecera() {
        JPanel cab = new JPanel(new BorderLayout(8, 0));
        cab.setOpaque(false);
        cab.setPreferredSize(new Dimension(10, ALTO_CABECERA));
        cab.setBorder(BorderFactory.createEmptyBorder(14, 12, 4, 12));

        lblTitulo.setFont(Estilo.negrita(16f));
        lblTitulo.setForeground(Color.WHITE);
        lblSubtitulo.setFont(Estilo.normal(12f));
        lblSubtitulo.setForeground(new Color(0xCFE6D6));
        JPanel textos = new JPanel(new GridLayout(2, 1));
        textos.setOpaque(false);
        textos.add(lblTitulo);
        textos.add(lblSubtitulo);

        izq = new JPanel(new BorderLayout());
        izq.setOpaque(false);
        izq.setPreferredSize(new Dimension(36, 36));
        izq.add(btnAtras, BorderLayout.CENTER);

        cab.add(izq, BorderLayout.WEST);
        cab.add(textos, BorderLayout.CENTER);
        cab.add(btnCerrar, BorderLayout.EAST);
        return cab;
    }

    private JPanel construirLista() {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setOpaque(false);

        JPanel arriba = new JPanel(new BorderLayout(0, 8));
        arriba.setOpaque(false);
        arriba.add(txtBusqueda, BorderLayout.NORTH);

        JPanel fila = new JPanel(new GridLayout(2, 2, 6, 6));
        fila.setOpaque(false);
        Motivo[] motivos = Motivo.values();
        for (int i = 0; i < motivos.length; i++) {
            final Motivo m = motivos[i];
            pildoras[i] = new Pildora(m.etiqueta());
            pildoras[i].alPulsar(() -> elegirFiltro(m));
            fila.add(pildoras[i]);
        }
        arriba.add(fila, BorderLayout.CENTER);
        lblInfo.setFont(Estilo.normal(12f));
        lblInfo.setForeground(ComponentesMensajeria.SUAVE);
        lblInfo.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 0));
        arriba.add(lblInfo, BorderLayout.SOUTH);
        p.add(arriba, BorderLayout.NORTH);

        JScrollPane sp = new JScrollPane(lista, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        Tema.scrollbars(sp);
        p.add(sp, BorderLayout.CENTER);

        txtBusqueda.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                recargar();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                recargar();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                recargar();
            }
        });
        lista.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int i = lista.locationToIndex(e.getPoint());
                if (i >= 0 && lista.getCellBounds(i, i).contains(e.getPoint())) {
                    abrirChat(modelo.get(i));
                }
            }
        });
        lista.getInputMap().put(KeyStroke.getKeyStroke("ENTER"), "abrirChat");
        lista.getActionMap().put("abrirChat", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                Contacto c = lista.getSelectedValue();
                if (c != null) {
                    abrirChat(c);
                }
            }
        });
        txtBusqueda.getInputMap().put(KeyStroke.getKeyStroke("DOWN"), "bajar");
        txtBusqueda.getActionMap().put("bajar", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (modelo.getSize() > 0) {
                    lista.setSelectedIndex(Math.max(0, lista.getSelectedIndex()));
                    lista.requestFocusInWindow();
                }
            }
        });
        pildoras[0].setActiva(true);
        return p;
    }

    // ------------------------------------------------------------------ datos

    private void elegirFiltro(Motivo m) {
        filtro = m;
        recargar();
    }

    /** Vuelve a consultar los alumnos (filtro + búsqueda). Se llama al abrir, al escribir y al cambiar los datos. */
    public void recargar() {
        Motivo[] motivos = Motivo.values();
        for (int i = 0; i < motivos.length; i++) {
            pildoras[i].setActiva(motivos[i] == filtro);
        }
        java.util.Map<Motivo, Integer> cuentas = NotificacionPadresService.contarPorMotivo();
        for (int i = 0; i < motivos.length; i++) {
            pildoras[i].setCuenta(cuentas.get(motivos[i]));
        }
        String busqueda = txtBusqueda.getText();
        List<Contacto> res = NotificacionPadresService.consultar(filtro, busqueda);
        Contacto previo = lista.getSelectedValue();
        modelo.clear();
        for (Contacto c : res) {
            modelo.addElement(c);
        }
        if (previo != null) {
            for (int i = 0; i < modelo.size(); i++) {
                if (modelo.get(i).getAlumno().getId().equals(previo.getAlumno().getId())) {
                    lista.setSelectedIndex(i);
                }
            }
        }
        lista.setMensajeVacio(busqueda.trim().isEmpty() ? sinPendientes(filtro)
                : "Sin resultados para \"" + busqueda.trim() + "\" en " + filtro.etiqueta());
        lblInfo.setText(resumen(filtro, res));
    }

    private static String sinPendientes(Motivo m) {
        switch (m) {
            case DEUDA:
                return "No hay alumnos con deuda pendiente";
            case INCOMPLETO:
                return "No hay fichas con datos incompletos";
            case SALIDA:
                return "No hay salidas imprevistas";
            default:
                return "No hay inasistencias registradas";
        }
    }

    private static String resumen(Motivo m, List<Contacto> res) {
        int n = res.size();
        String alumnos = n + (n == 1 ? " alumno" : " alumnos");
        switch (m) {
            case DEUDA:
                double total = 0;
                for (Contacto c : res) {
                    total += c.getAlumno().getDeuda();
                }
                return alumnos + " · " + Formato.dinero(total) + " por cobrar";
            case INCOMPLETO:
                return alumnos + " con datos faltantes en su ficha";
            case SALIDA:
                java.time.LocalDate s = NotificacionPadresService.fechaSalidas();
                return s == null ? alumnos : alumnos + " · " + Formato.fecha(s);
            default:
                java.time.LocalDate f = NotificacionPadresService.fechaInasistencias();
                if (f == null) {
                    return alumnos;
                }
                return alumnos + " · " + (f.equals(java.time.LocalDate.now()) ? "hoy " : "última sesión ")
                        + Formato.fecha(f);
        }
    }

    // ------------------------------------------------------------------ navegación interna

    private void abrirChat(Contacto c) {
        enChat = true;
        lblTitulo.setText(c.getAlumno().getNombreCompleto());
        lblSubtitulo.setText(c.getApoderado().isEmpty() ? "Apoderado no registrado" : "Apoderado: " + c.getApoderado());
        izq.setVisible(true);
        chat.mostrar(c);
        tarjetas.show(cuerpo, CHAT);
        chat.enfocarMensaje();
        repaint();
    }

    private void mostrarLista() {
        enChat = false;
        lblTitulo.setText("Mensajes");
        lblSubtitulo.setText("WhatsApp y correo · sin costo");
        izq.setVisible(false);
        tarjetas.show(cuerpo, LISTA);
        recargar();
        repaint();
    }

    // ------------------------------------------------------------------ apertura, cierre y animación

    public boolean estaAbierto() {
        return isVisible() && abriendo;
    }

    /** Se invoca cada vez que el panel empieza a abrirse o termina de cerrarse (para el estado del icono). */
    public void alCambiarEstado(Runnable r) {
        this.alCambiarEstado = r;
    }

    public void alternar() {
        if (estaAbierto()) {
            cerrar();
        } else {
            abrir();
        }
    }

    public void abrir() {
        if (abriendo && isVisible()) {
            return;
        }
        if (!isVisible() || t <= 0) {
            mostrarLista();
            colocar();
            setVisible(true);
        }
        abriendo = true;
        iniciarAnimacion();
        avisar();
        javax.swing.SwingUtilities.invokeLater(txtBusqueda::requestFocusInWindow);
    }

    public void cerrar() {
        if (!isVisible() || !abriendo) {
            return;
        }
        abriendo = false;
        iniciarAnimacion();
        avisar();
    }

    private void avisar() {
        if (alCambiarEstado != null) {
            alCambiarEstado.run();
        }
    }

    private void iniciarAnimacion() {
        ultimoTick = System.nanoTime();
        if (!animador.isRunning()) {
            animador.start();
        }
    }

    private void avanzarAnimacion() {
        long ahora = System.nanoTime();
        double dt = (ahora - ultimoTick) / 1_000_000.0;
        ultimoTick = ahora;
        t += (abriendo ? 1 : -1) * dt / DURACION_MS;
        if (t >= 1) {
            t = 1;
            animador.stop();
        } else if (t <= 0) {
            t = 0;
            animador.stop();
            setVisible(false);
        }
        colocar();
    }

    /** Suavizado: sale rápido y frena al llegar (cubic-out); al cerrar acelera (cubic-in) por simetría de t. */
    private double suave() {
        double u = 1 - t;
        return 1 - u * u * u;
    }

    private void colocar() {
        double e = suave();
        int x = (int) Math.round(xOculto + (xVisible - xOculto) * e);
        setLocation(x, yVisible);
        repaint();
    }

    /**
     * Calcula tamaño y posición: unos 385 px de ancho de teléfono por el 62 % del alto de la ventana, pegado abajo
     * y a la izquierda, justo a la derecha del panel lateral.
     *
     * @param xInicio  x (en la capa) donde empieza el área de contenido, a la derecha del panel lateral
     * @param anchoCapa ancho de la capa que contiene al panel
     * @param altoCapa  alto de la capa
     */
    public void reubicar(int xInicio, int anchoCapa, int altoCapa) {
        int altoTel = (int) Math.round(altoCapa * PROPORCION_ALTO);
        altoTel = Math.max(Math.min(440, altoCapa - 2 * MARGEN_VENTANA), altoTel);
        int anchoTel = Math.min(ANCHO_TELEFONO, Math.max(300, anchoCapa - xInicio - 2 * MARGEN_VENTANA));
        setSize(anchoTel + 2 * SOMBRA, altoTel + 2 * SOMBRA);
        xVisible = xInicio + MARGEN_VENTANA - SOMBRA;
        yVisible = altoCapa - altoTel - MARGEN_VENTANA - SOMBRA;
        xOculto = xVisible - (anchoTel + xInicio + 2 * SOMBRA);
        colocar();
        revalidate();
    }

    // ------------------------------------------------------------------ dibujo del teléfono

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        Tema.calidad(g);
        int w = getWidth();
        int h = getHeight();
        g.drawImage(sombra(w, h), 0, 0, null);

        RoundRectangle2D.Float marco = new RoundRectangle2D.Float(SOMBRA, SOMBRA, w - 2 * SOMBRA, h - 2 * SOMBRA, ARCO, ARCO);
        g.setColor(ComponentesMensajeria.CUERPO);
        g.fill(marco);

        // Cabecera: la misma forma del marco recortada a las primeras filas (solo esquinas superiores redondeadas).
        Area cab = new Area(marco);
        cab.intersect(new Area(new Rectangle2D.Float(SOMBRA, SOMBRA, w - 2 * SOMBRA, ALTO_CABECERA)));
        g.setColor(ComponentesMensajeria.VERDE);
        g.fill(cab);

        // Muesca del teléfono.
        g.setColor(new Color(255, 255, 255, 70));
        g.fillRoundRect(w / 2 - 22, SOMBRA + 6, 44, 5, 5, 5);

        g.setColor(ComponentesMensajeria.BORDE);
        g.draw(new RoundRectangle2D.Float(SOMBRA + 0.5f, SOMBRA + 0.5f, w - 2 * SOMBRA - 1, h - 2 * SOMBRA - 1, ARCO, ARCO));
        g.dispose();
    }

    /** Sombra difusa: capas de rectángulos redondeados cada vez más grandes y más transparentes; se guarda en caché. */
    private BufferedImage sombra(int w, int h) {
        if (sombra != null && sombraAncho == w && sombraAlto == h) {
            return sombra;
        }
        BufferedImage img = new BufferedImage(Math.max(1, w), Math.max(1, h), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        Tema.calidad(g);
        for (int i = SOMBRA; i >= 1; i--) {
            double f = 1.0 - (double) i / SOMBRA;
            int alfa = (int) Math.round(7 * f * f + 1);
            g.setColor(new Color(10, 30, 18, alfa));
            g.fill(new RoundRectangle2D.Float(SOMBRA - i, SOMBRA - i + 6, w - 2 * (SOMBRA - i), h - 2 * (SOMBRA - i),
                    ARCO + 2 * i, ARCO + 2 * i));
        }
        g.dispose();
        sombra = img;
        sombraAncho = w;
        sombraAlto = h;
        return img;
    }

    /** Fundido con la animación: todo el panel (hijos incluidos) se pinta con la transparencia de la etapa. */
    @Override
    public void paint(Graphics g0) {
        double e = suave();
        if (e >= 0.999) {
            super.paint(g0);
            return;
        }
        Graphics2D g = (Graphics2D) g0.create();
        g.setComposite(AlphaComposite.SrcOver.derive((float) Math.max(0.0, Math.min(1.0, e))));
        super.paint(g);
        g.dispose();
    }

    // ------------------------------------------------------------------ lista de contactos

    /** JList con un mensaje centrado cuando no hay resultados. */
    private static final class ListaContactos extends JList<Contacto> {

        private String mensajeVacio = "";

        ListaContactos(DefaultListModel<Contacto> m) {
            super(m);
            setOpaque(false);
            setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            setFixedCellHeight(FilaContacto.ALTO + 6);
            setCellRenderer(new FilaContacto(this));
            setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
            MouseAdapter movimiento = new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int i = locationToIndex(e.getPoint());
                    int nuevo = i >= 0 && getCellBounds(i, i).contains(e.getPoint()) ? i : -1;
                    if (nuevo != indiceHover) {
                        indiceHover = nuevo;
                        repaint();
                    }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    indiceHover = -1;
                    repaint();
                }
            };
            addMouseMotionListener(movimiento);
            addMouseListener(movimiento);
        }

        int indiceHover = -1;

        void setMensajeVacio(String s) {
            mensajeVacio = s;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            super.paintComponent(g0);
            if (getModel().getSize() == 0) {
                Graphics2D g = (Graphics2D) g0.create();
                Tema.calidad(g);
                g.setFont(Estilo.normal(13f));
                g.setColor(ComponentesMensajeria.SUAVE);
                FontMetrics fm = g.getFontMetrics();
                String t = ComponentesMensajeria.elipsis(mensajeVacio, fm, getWidth() - 24);
                g.drawString(t, (getWidth() - fm.stringWidth(t)) / 2, 56);
                g.dispose();
            }
        }
    }

    /** Fila de contacto: foto circular, alumno, código y DNI, apoderado y canales disponibles. */
    private static final class FilaContacto extends JComponent implements ListCellRenderer<Contacto> {

        static final int ALTO = 90;

        private final ListaContactos lista;
        private Contacto c;
        private boolean resaltada;

        FilaContacto(ListaContactos lista) {
            this.lista = lista;
            setOpaque(false);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Contacto> l, Contacto valor, int indice,
                boolean seleccionada, boolean foco) {
            c = valor;
            resaltada = seleccionada || indice == lista.indiceHover;
            return this;
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(100, ALTO + 6);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            if (c == null) {
                return;
            }
            Graphics2D g = (Graphics2D) g0.create();
            Tema.calidad(g);
            int w = getWidth();
            int top = 3;
            RoundRectangle2D.Float tarjeta = new RoundRectangle2D.Float(0.5f, top + 0.5f, w - 1, ALTO - 1, 18, 18);
            g.setColor(resaltada ? ComponentesMensajeria.HOVER : Color.WHITE);
            g.fill(tarjeta);
            g.setColor(resaltada ? new Color(0xA9C9B5) : new Color(0xE5E0D4));
            g.draw(tarjeta);

            FotoAlumno.pintar(g, lista, c.getAlumno().getFoto(), 12, top + (ALTO - 52) / 2, 52);

            int x = 74;
            int max = w - x - 12;
            g.setFont(Estilo.negrita(13f));
            g.setColor(ComponentesMensajeria.TEXTO);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(ComponentesMensajeria.elipsis(c.getAlumno().getNombreCompleto(), fm, max), x, top + 22);

            g.setFont(Estilo.normal(12f));
            g.setColor(ComponentesMensajeria.SUAVE);
            fm = g.getFontMetrics();
            String dni = c.getAlumno().getDni() == null || c.getAlumno().getDni().isEmpty() ? "sin DNI"
                    : "DNI " + c.getAlumno().getDni();
            g.drawString(ComponentesMensajeria.elipsis(c.getAlumno().getId() + "  ·  " + dni, fm, max), x, top + 39);
            String apod = !c.getHoras().isEmpty() ? c.getHoras()
                    : c.getApoderado().isEmpty() ? "Apoderado no registrado" : "Apoderado: " + c.getApoderado();
            g.drawString(ComponentesMensajeria.elipsis(apod, fm, max), x, top + 55);

            int finBadges = ComponentesMensajeria.pintarInsignias(g, x, top + 77, c);
            g.setFont(Estilo.negrita(11f));
            g.setColor(ChatMensajeria.colorMotivo(c));
            fm = g.getFontMetrics();
            int libre = w - 12 - finBadges - 8;
            if (libre > 40) {
                String r = ComponentesMensajeria.elipsis(c.getResumen(), fm, libre);
                g.drawString(r, w - 12 - fm.stringWidth(r), top + 77);
            }
            g.dispose();
        }
    }
}
