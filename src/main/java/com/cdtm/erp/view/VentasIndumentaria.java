package com.cdtm.erp.view;

import com.cdtm.erp.model.Alumno;
import com.cdtm.erp.model.Producto;
import com.cdtm.erp.model.Sede;
import com.cdtm.erp.model.Venta;
import com.cdtm.erp.model.VentaDetalle;
import com.cdtm.erp.dao.Correlativos;
import com.cdtm.erp.dao.StockInsuficienteException;
import com.cdtm.erp.service.DatosCompartidos;
import com.cdtm.erp.util.Campo;
import com.cdtm.erp.util.CeldaAcciones;
import com.cdtm.erp.util.Combos;
import com.cdtm.erp.util.Estilo;
import com.cdtm.erp.util.ExportadorXlsx;
import com.cdtm.erp.util.Formato;
import com.cdtm.erp.util.Marco;
import com.cdtm.erp.util.ModeloSoloLectura;
import com.cdtm.erp.util.Opcion;
import com.cdtm.erp.util.Tema;
import com.cdtm.erp.service.AuditoriaService;
import com.cdtm.erp.service.CarnetQrService;
import com.cdtm.erp.service.ConsultaDocumentoService;
import java.awt.BasicStroke;
import java.awt.CardLayout;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Rectangle;
import java.awt.geom.RoundRectangle2D;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JCheckBox;
import javax.swing.JFileChooser;
import javax.swing.JList;
import javax.swing.KeyStroke;
import javax.swing.SwingWorker;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.TableCellRenderer;

/**
 * Punto de Venta (POS) — Catálogo por categorías, carrito con -/+, medios de pago,
 * cálculo de vuelto, gestión de catálogo, historial/anulación y emisión automática
 * de Comprobante de Pago imprimible/PDF/PNG.
 */
public class VentasIndumentaria extends JFrame {

    private static final DateTimeFormatter FMT_RELOJ = DateTimeFormatter.ofPattern("HH:mm  dd/MM/yyyy");
    private static final String[] CATEGORIAS = {
        Producto.CAT_UNIFORMES, Producto.CAT_IMPLEMENTOS, Producto.CAT_BEBIDAS, Producto.CAT_SERVICIOS
    };
    private static final String[] MEDIOS_PAGO = {
        "Efectivo", "Tarjeta", "Yape / Plin", "Transferencia"
    };

    // Cabecera
    private final JLabel lblLogo = new JLabel();
    private final JLabel lblUsuario = new JLabel();
    private final JButton btnMenu = crearBotonContorno("\u2190 Men\u00fa", Tema.VERDE);
    private final JButton btnSalir = crearBotonContorno("Salir", Tema.VERDE);
    private final JComboBox<Opcion> cmbSede = new JComboBox<>();

    // Estado POS
    private String categoriaActiva = Producto.CAT_UNIFORMES;
    private String medioPagoActivo = "Efectivo";
    private double descuentoActual = 0.0;
    private boolean actualizandoMonto = false;
    private final List<VentaDetalle> carrito = new ArrayList<>();

    // Panel izquierdo: búsqueda, categorías, grilla de productos y carrito
    private final JTextField txtBuscar = new JTextField();
    private final Tema.Pestanas tabsCategorias = new Tema.Pestanas();
    private JScrollPane spProds;
    private final JPanel pnlProductosGrid = new JPanel(new GridLayout(0, 4, 10, 10));
    private final ModeloSoloLectura modCarrito = new ModeloSoloLectura(
            "Producto", "Cantidad", "Precio Unit.", "Subtotal", "Acciones");
    private final JTable tblCarrito = new JTable(modCarrito) {
        @Override
        public boolean isCellEditable(int f, int c) {
            return c == 1;
        }
    };
    private final Tema.PildoraLabel lblTotalCarrito = new Tema.PildoraLabel(
            "Total de Venta:   S/ 0.00", Tema.MENTA, Tema.VERDE);

    // Panel derecho: cliente, medio de pago, recibido/vuelto, registrar
    private final JTextField txtClienteNombre = new JTextField("P\u00fablico General");
    /** Registro completo del alumno elegido (correo, celular, disciplina); se limpia al borrar el campo o cancelar. */
    private Alumno alumnoSeleccionado;
    private final Campo txtClienteDoc = new Campo().longitud(15);
    private final List<TarjetaPago> tarjetasPago = new ArrayList<>();
    private final Campo txtMontoRecibido = new Campo("0.00").decimal();
    private final JLabel lblVuelto = new JLabel("S/ 0.00");
    private final JLabel lblEstadoVenta = new JLabel("Agrega productos para iniciar una venta");
    private final JLabel lblTotalResumen = new JLabel("Total: S/ 0.00");
    private final JLabel lblDescuentoResumen = new JLabel("");
    private final CardLayout cardsPago = new CardLayout();
    private final JPanel pnlDetallePago = new JPanel(cardsPago);
    private final List<JLabel> lblsMontoPago = new ArrayList<>();
    private JButton btnConsultar;
    private final JLabel lblQr = new JLabel("", SwingConstants.CENTER);
    private final JLabel lblDiagDoc = new JLabel(" ");
    private final JLabel lblTitularYape = new JLabel();
    private final JPanel slotVerifYape = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
    private final JPanel slotBadgeYape = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 0, 0));
    private final JPanel slotVerifTransf = new JPanel(new BorderLayout());
    private final JPanel pnlVerif = new JPanel(new BorderLayout(0, 8));
    private final JLabel lblBadgeVerif = new JLabel("", SwingConstants.CENTER);
    private final JCheckBox chkVerificado = new JCheckBox("Pago verificado en cuenta/celular");
    private final JButton btnRegistrarVenta = crearBotonRelleno("Registrar Venta y Emitir Comprobante", Tema.VERDE);

    // Barra inferior
    private final Tema.PildoraLabel lblVentasDia = new Tema.PildoraLabel(
            "Ventas del d\u00eda: S/ 0.00", Tema.MENTA, Tema.VERDE);
    private final JLabel lblReloj = new JLabel();
    private final Timer timerReloj;

    public VentasIndumentaria() {
        super("ERP \u00b7 Consorcio Deportivo Madrid Trujillo \u2014 Punto de Venta (POS)");
        construirInterfaz();
        Marco.instalar(this, btnMenu, btnSalir, lblLogo, lblUsuario, this::refrescar);
        aplicarTema();
        configurarTablaCarrito();
        instalarAtajos();
        mostrarMedioPago();
        actualizarReloj();
        timerReloj = new Timer(10000, e -> actualizarReloj());
        timerReloj.start();
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                timerReloj.stop();
            }
        });
        setSize(1320, 840);
        setMinimumSize(new Dimension(1140, 720));
        setLocationRelativeTo(null);
    }

    // =========================================================================
    // CONSTRUCCIÓN DE LA INTERFAZ
    // =========================================================================

    private void construirInterfaz() {
        JPanel fondo = Tema.lienzo();
        fondo.add(crearCabeceraPOS(), BorderLayout.NORTH);

        JPanel cuerpo = new JPanel(new BorderLayout(0, 12));
        cuerpo.setOpaque(false);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(14, 22, Tema.MARGEN_INFERIOR, 22));

        // Área central de 2 columnas
        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.BOTH;
        g.weighty = 1.0;

        g.gridx = 0;
        g.weightx = 0.52;
        g.insets = new Insets(0, 0, 0, 14);
        centro.add(crearPanelIzquierdo(), g);

        g.gridx = 1;
        g.weightx = 0.48;
        g.insets = new Insets(0, 0, 0, 0);
        centro.add(crearPanelDerecho(), g);

        cuerpo.add(centro, BorderLayout.CENTER);
        cuerpo.add(crearBarraInferior(), BorderLayout.SOUTH);
        fondo.add(cuerpo, BorderLayout.CENTER);
        setContentPane(fondo);
    }

    /** Marco.instalar aplica el estilo antiguo a todo el árbol: aquí se impone la paleta cálida. */
    private void aplicarTema() {
        Tema.pulir(getContentPane());
        spProds.setBorder(BorderFactory.createEmptyBorder());
        spProds.getViewport().setOpaque(true);
        spProds.getViewport().setBackground(Tema.FONDO_TARJETA);
        spProds.setBackground(Tema.FONDO_TARJETA);
    }

    private JPanel crearCabeceraPOS() {
        lblLogo.setIcon(Estilo.logo(38));
        JPanel cab = Tema.cabecera(lblLogo, lblUsuario, btnMenu, btnSalir);
        BorderLayout bl = (BorderLayout) cab.getLayout();

        // Logo + título del módulo a la izquierda
        cab.remove(lblLogo);
        JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        izq.setOpaque(false);
        izq.add(lblLogo);
        JLabel sep = new JLabel("|");
        sep.setForeground(Tema.BORDE_INPUT);
        izq.add(sep);
        JLabel tit = new JLabel("Punto de Venta");
        tit.setName("lblHPuntoVenta");
        tit.setForeground(Tema.VERDE_OSC);
        izq.add(tit);
        cab.add(izq, BorderLayout.WEST);

        // Controles propios del POS (sede y caja) a la izquierda del usuario
        JPanel der = (JPanel) bl.getLayoutComponent(BorderLayout.EAST);
        cmbSede.setPreferredSize(new Dimension(160, 34));
        cmbSede.addActionListener(e -> actualizarVentasDelDia());
        Tema.PildoraLabel lblCaja = new Tema.PildoraLabel("Caja: 01 (Abierta)", Tema.MENTA, Tema.VERDE);
        der.add(Tema.etiqueta("Sede:"), 0);
        der.add(cmbSede, 1);
        der.add(lblCaja, 2);
        return cab;
    }

    // -------------------------------------------------------------------------
    // PANEL IZQUIERDO: BUSCADOR, CATEGORÍAS, CATÁLOGO Y CARRITO
    // -------------------------------------------------------------------------

    private JPanel crearPanelIzquierdo() {
        JPanel izq = new JPanel(new BorderLayout(0, 12));
        izq.setOpaque(false);

        // Tarjeta del buscador
        JPanel pBusq = new Tema.Tarjeta(new BorderLayout(10, 0));
        pBusq.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 12));
        JLabel lBusq = new JLabel("Buscar:");
        lBusq.setName("lblNegBusq");
        lBusq.setForeground(Tema.VERDE_OSC);
        txtBuscar.setToolTipText("Buscar producto o servicio por nombre o c\u00f3digo (Enter agrega el primero)");
        txtBuscar.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                renderizarProductos();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                renderizarProductos();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                renderizarProductos();
            }
        });
        txtBuscar.addActionListener(e -> agregarPrimerResultadoBusqueda());
        txtBuscar.setToolTipText("Producto por nombre/c\u00f3digo, o escanea CDTM:<id> para asignar alumno (F2)");
        JButton btnLimpiarBusq = crearBotonContorno("Limpiar", Tema.TEXTO_SUAVE);
        btnLimpiarBusq.addActionListener(e -> {
            txtBuscar.setText("");
            txtBuscar.requestFocusInWindow();
        });
        pBusq.add(lBusq, BorderLayout.WEST);
        pBusq.add(txtBuscar, BorderLayout.CENTER);
        pBusq.add(btnLimpiarBusq, BorderLayout.EAST);
        izq.add(pBusq, BorderLayout.NORTH);

        // Tarjeta principal: categorías + grilla de productos + carrito
        JPanel hoja = new Tema.Tarjeta(new BorderLayout(0, 12));
        hoja.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));

        // 1) Categorías como píldora deslizante (el contenido de abajo lo gestiona este módulo)
        tabsCategorias.ocultarContenido();
        for (String cat : CATEGORIAS) {
            tabsCategorias.addTab(Producto.CAT_IMPLEMENTOS.equals(cat) ? "Implementos" : cat, new JPanel());
        }
        tabsCategorias.addChangeListener(e -> {
            int i = tabsCategorias.getSelectedIndex();
            if (i >= 0 && i < CATEGORIAS.length && !CATEGORIAS[i].equals(categoriaActiva)) {
                categoriaActiva = CATEGORIAS[i];
                txtBuscar.setText("");
                renderizarProductos();
            }
        });
        hoja.add(tabsCategorias, BorderLayout.NORTH);

        // 2) Grilla de productos scrollable
        pnlProductosGrid.setOpaque(false);
        pnlProductosGrid.setBorder(BorderFactory.createEmptyBorder(4, 2, 4, 2));
        JPanel wrapGrid = new JPanel(new BorderLayout());
        wrapGrid.setOpaque(false);
        wrapGrid.add(pnlProductosGrid, BorderLayout.NORTH);
        spProds = new JScrollPane(wrapGrid);
        spProds.setBorder(BorderFactory.createEmptyBorder());
        spProds.getVerticalScrollBar().setUnitIncrement(18);
        hoja.add(spProds, BorderLayout.CENTER);

        // 3) Carrito ("Productos en Venta")
        JPanel pnlCarrito = new JPanel(new BorderLayout(0, 0));
        pnlCarrito.setOpaque(false);
        pnlCarrito.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.SEPARADOR),
                BorderFactory.createEmptyBorder(10, 0, 0, 0)));
        pnlCarrito.setPreferredSize(new Dimension(100, 212));
        pnlCarrito.add(Tema.barraSeccion("Productos en Venta", null), BorderLayout.NORTH);

        tblCarrito.setName("tblCarrito");
        pnlCarrito.add(Estilo.scroll(tblCarrito, 110), BorderLayout.CENTER);

        JPanel pieCarrito = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        pieCarrito.setOpaque(false);
        pieCarrito.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        lblTotalCarrito.setFont(Estilo.negrita(15f));
        lblTotalCarrito.putClientProperty("tema.fuente", Estilo.negrita(15f));
        pieCarrito.add(lblTotalCarrito);
        pnlCarrito.add(pieCarrito, BorderLayout.SOUTH);

        hoja.add(pnlCarrito, BorderLayout.SOUTH);
        izq.add(hoja, BorderLayout.CENTER);
        return izq;
    }

    // -------------------------------------------------------------------------
    // PANEL DERECHO: CLIENTE, MEDIO DE PAGO, RECIBIDO/VUELTO Y REGISTRAR
    // -------------------------------------------------------------------------

    private JPanel crearPanelDerecho() {
        JPanel der = new Tema.Tarjeta(new BorderLayout(0, 14));
        der.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        // 1) Bloque superior: Cliente + Medio de Pago
        JPanel norte = new JPanel(new BorderLayout(0, 14));
        norte.setOpaque(false);

        // Cliente para el comprobante
        JPanel pnlCliente = new JPanel(new BorderLayout(0, 4));
        pnlCliente.setOpaque(false);
        JButton btnElegirAlumno = crearBotonContorno("Elegir alumno...", Tema.DORADO_OSC);
        btnElegirAlumno.addActionListener(e -> seleccionarAlumnoCliente());
        pnlCliente.add(Tema.barraSeccion("Datos del Cliente (Comprobante)", btnElegirAlumno), BorderLayout.NORTH);

        JPanel gridCli = new JPanel(new GridLayout(1, 2, 10, 0));
        gridCli.setOpaque(false);
        txtClienteNombre.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            private void revisar() {
                if (txtClienteNombre.getText().trim().isEmpty()) {
                    alumnoSeleccionado = null;
                }
            }

            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent ev) {
                revisar();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent ev) {
                revisar();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent ev) {
                revisar();
            }
        });
        gridCli.add(campo("Nombre / Raz\u00f3n social", txtClienteNombre));
        btnConsultar = crearBotonContorno("Consultar", Tema.VERDE);
        btnConsultar.setToolTipText("Consultar DNI (8) / RUC (11)");
        btnConsultar.addActionListener(e -> consultarDocumento());
        txtClienteDoc.addActionListener(e -> consultarDocumento());
        JPanel filaDoc = new JPanel(new BorderLayout(6, 0));
        filaDoc.setOpaque(false);
        filaDoc.add(txtClienteDoc, BorderLayout.CENTER);
        filaDoc.add(btnConsultar, BorderLayout.EAST);
        filaDoc.add(lblDiagDoc, BorderLayout.SOUTH);
        gridCli.add(campo("DNI / RUC (opcional)", filaDoc));
        pnlCliente.add(gridCli, BorderLayout.CENTER);
        JLabel lblComprobante = Tema.etiqueta("N\u00b0 de comprobante " + Venta.SERIE_DEFECTO + ": "
                + Correlativos.PENDIENTE);
        lblComprobante.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));
        pnlCliente.add(lblComprobante, BorderLayout.SOUTH);
        norte.add(pnlCliente, BorderLayout.NORTH);

        // Medio de Pago (4 tarjetas)
        JPanel pnlMedio = new JPanel(new BorderLayout(0, 0));
        pnlMedio.setOpaque(false);
        pnlMedio.add(Tema.barraSeccion("Medio de Pago", null), BorderLayout.NORTH);

        JPanel gridMedios = new JPanel(new GridLayout(1, 4, 8, 0));
        gridMedios.setOpaque(false);
        gridMedios.setPreferredSize(new Dimension(100, 52));
        tarjetasPago.clear();
        for (String m : MEDIOS_PAGO) {
            TarjetaPago tp = new TarjetaPago(m);
            tarjetasPago.add(tp);
            gridMedios.add(tp);
        }
        pnlMedio.add(gridMedios, BorderLayout.CENTER);
        norte.add(pnlMedio, BorderLayout.CENTER);
        der.add(norte, BorderLayout.NORTH);

        // 2) Centro: bloque menta de Monto Recibido y Vuelto
        JPanel pnlMonto = new Bloque(new GridBagLayout(), Tema.MENTA);
        pnlMonto.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        GridBagConstraints gm = new GridBagConstraints();
        gm.fill = GridBagConstraints.HORIZONTAL;
        gm.insets = new Insets(6, 4, 6, 4);

        JLabel lRec = new JLabel("Monto Recibido (S/):");
        lRec.setName("lblHRec");
        lRec.setForeground(Tema.VERDE_OSC);
        txtMontoRecibido.setHorizontalAlignment(SwingConstants.RIGHT);
        txtMontoRecibido.setPreferredSize(new Dimension(150, 42));
        txtMontoRecibido.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                if (!actualizandoMonto) {
                    actualizarVueltoYEstado();
                }
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                if (!actualizandoMonto) {
                    actualizarVueltoYEstado();
                }
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                if (!actualizandoMonto) {
                    actualizarVueltoYEstado();
                }
            }
        });

        gm.gridy = 0;
        gm.gridx = 0;
        gm.weightx = 0.55;
        pnlMonto.add(lRec, gm);
        gm.gridx = 1;
        gm.weightx = 0.45;
        pnlMonto.add(txtMontoRecibido, gm);

        JLabel lVueTit = new JLabel("Vuelto:");
        lVueTit.setName("lblHVue");
        lVueTit.setForeground(Tema.VERDE_OSC);
        lblVuelto.setName("lblGrandeVuelto");
        lblVuelto.setForeground(Tema.VERDE_OSC);
        lblVuelto.setHorizontalAlignment(SwingConstants.RIGHT);

        gm.gridy = 1;
        gm.gridx = 0;
        pnlMonto.add(lVueTit, gm);
        gm.gridx = 1;
        pnlMonto.add(lblVuelto, gm);

        // Botones rápidos de denominación (solo Efectivo)
        JPanel filaDen = new JPanel(new GridLayout(1, 4, 6, 0));
        filaDen.setOpaque(false);
        for (String d : new String[]{"Exacto", "S/ 20", "S/ 50", "S/ 100"}) {
            JButton b = crearBotonContorno(d, Tema.VERDE);
            b.addActionListener(e -> {
                double total = calcularTotalNeto();
                txtMontoRecibido.setText(String.format(Locale.US, "%.2f",
                        "Exacto".equals(d) ? total : Formato.numero(d.substring(3))));
            });
            filaDen.add(b);
        }
        gm.gridy = 2;
        gm.gridx = 0;
        gm.gridwidth = 2;
        pnlMonto.add(filaDen, gm);

        pnlDetallePago.setOpaque(false);
        pnlDetallePago.add(pnlMonto, "Efectivo");
        pnlDetallePago.add(crearBloquePago(false), "Yape / Plin");
        pnlDetallePago.add(crearBloquePago(null), "Tarjeta");
        pnlDetallePago.add(crearBloquePago(true), "Transferencia");
        der.add(pnlDetallePago, BorderLayout.CENTER);

        // 3) Sur: Estado de venta + Botón Registrar Venta
        JPanel pnlConfirmar = new JPanel(new BorderLayout(14, 0));
        pnlConfirmar.setOpaque(false);
        pnlConfirmar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.SEPARADOR),
                BorderFactory.createEmptyBorder(8, 0, 0, 0)));

        lblEstadoVenta.setName("lblNegEstado");
        lblEstadoVenta.setForeground(Tema.VERDE_OSC);
        lblTotalResumen.setName("lblGrandeTotalRes");
        lblTotalResumen.setForeground(Tema.TEXTO);
        lblDescuentoResumen.setForeground(Tema.TEXTO_CORAL);
        JPanel filaTotal = new JPanel(new BorderLayout(8, 0));
        filaTotal.setOpaque(false);
        filaTotal.add(lblTotalResumen, BorderLayout.WEST);
        filaTotal.add(lblDescuentoResumen, BorderLayout.CENTER);
        JPanel infoEstado = new JPanel(new GridLayout(0, 1, 0, 0));
        infoEstado.setOpaque(false);
        infoEstado.add(lblEstadoVenta);
        infoEstado.add(filaTotal);
        pnlConfirmar.add(infoEstado, BorderLayout.WEST);

        btnRegistrarVenta.setPreferredSize(new Dimension(260, 48));
        btnRegistrarVenta.addActionListener(e -> registrarVenta());
        pnlConfirmar.add(btnRegistrarVenta, BorderLayout.CENTER);

        der.add(pnlConfirmar, BorderLayout.SOUTH);
        return der;
    }

    /** Bloque de cobro sin recibido/vuelto: {@code yape}=false Yape/Plin (QR), null Tarjeta, true Transferencia. */
    private JPanel crearBloquePago(Boolean transf) {
        JPanel b = new Bloque(new GridBagLayout(), Tema.MENTA);
        b.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        g.insets = new Insets(4, 4, 4, 4);
        JLabel tit = new JLabel(transf == null ? "Monto a cobrar con tarjeta" : "Monto exacto a cobrar", SwingConstants.CENTER);
        tit.setForeground(Tema.VERDE_OSC);
        JLabel monto = new JLabel("S/ 0.00", SwingConstants.CENTER);
        monto.setFont(Estilo.negrita(26f));
        monto.putClientProperty("tema.fuente", Estilo.negrita(26f));
        monto.setForeground(Tema.VERDE_OSC);
        lblsMontoPago.add(monto);
        if (transf != null && !transf) {
            return crearBloqueYape(b, tit, monto);
        }
        g.gridy = 0;
        b.add(tit, g);
        g.gridy = 1;
        b.add(monto, g);
        if (transf != null) {
            g.gridy = 5;
            b.add(slotVerifTransf, g);
            slotVerifTransf.setOpaque(false);
        }
        return b;
    }

    /** Yape/Plin: QR protagonista a la izquierda; a la derecha titular, monto, estado, confirmación y Cambiar QR. */
    private JPanel crearBloqueYape(JPanel b, JLabel tit, JLabel monto) {
        b.removeAll();
        b.setLayout(new BorderLayout(18, 0));
        lblQr.setPreferredSize(new java.awt.Dimension(232, 232));
        lblQr.setMinimumSize(new java.awt.Dimension(232, 232));
        lblQr.setOpaque(true);
        lblQr.setBackground(Color.WHITE);
        lblQr.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel izq = new JPanel(new GridBagLayout());
        izq.setOpaque(false);
        izq.add(lblQr);
        lblTitularYape.setFont(Estilo.normal(12f));
        lblTitularYape.putClientProperty("tema.fuente", Estilo.normal(12f));
        lblTitularYape.setForeground(Tema.TEXTO);
        lblTitularYape.setHorizontalAlignment(SwingConstants.LEFT);
        JButton cambiar = crearBotonContorno("Cambiar QR...", Tema.DORADO_OSC);
        cambiar.addActionListener(e -> cambiarQr());
        tit.setText("Monto a cobrar:");
        tit.setHorizontalAlignment(SwingConstants.LEFT);
        monto.setHorizontalAlignment(SwingConstants.LEFT);
        monto.setFont(Estilo.negrita(24f));
        monto.putClientProperty("tema.fuente", Estilo.negrita(24f));
        slotBadgeYape.setOpaque(false);
        slotVerifYape.setOpaque(false);
        JPanel der = new JPanel(new GridBagLayout());
        der.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        g.insets = new Insets(2, 0, 2, 0);
        g.gridy = 0;
        der.add(lblTitularYape, g);
        g.gridy = 1;
        der.add(tit, g);
        g.gridy = 2;
        der.add(monto, g);
        g.gridy = 3;
        der.add(slotBadgeYape, g);
        g.gridy = 4;
        der.add(slotVerifYape, g);
        g.gridy = 5;
        g.weighty = 1;
        g.anchor = GridBagConstraints.SOUTHEAST;
        g.fill = GridBagConstraints.NONE;
        der.add(cambiar, g);
        b.add(izq, BorderLayout.WEST);
        b.add(der, BorderLayout.CENTER);
        return b;
    }

    private static boolean requiereVerificacion(String medio) {
        return "Yape / Plin".equals(medio) || "Transferencia".equals(medio);
    }

    /** Muestra el bloque del medio activo, reinicia la verificación y carga el QR si corresponde. */
    private void mostrarMedioPago() {
        chkVerificado.setSelected(false);
        if (chkVerificado.getActionListeners().length == 0) {
            lblBadgeVerif.setOpaque(true);
            lblBadgeVerif.setFont(Estilo.negrita(13f));
            lblBadgeVerif.putClientProperty("tema.fuente", Estilo.negrita(13f));
            lblBadgeVerif.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
            chkVerificado.setOpaque(false);
            chkVerificado.setFont(Estilo.negrita(15f));
            chkVerificado.putClientProperty("tema.fuente", Estilo.negrita(15f));
            chkVerificado.addActionListener(e -> actualizarVueltoYEstado());
            pnlVerif.setOpaque(false);
        }
        if ("Yape / Plin".equals(medioPagoActivo)) {
            slotBadgeYape.add(lblBadgeVerif);
            slotVerifYape.add(chkVerificado);
            slotBadgeYape.revalidate();
            slotVerifYape.revalidate();
        } else {
            pnlVerif.add(lblBadgeVerif, BorderLayout.NORTH);
            pnlVerif.add(chkVerificado, BorderLayout.CENTER);
            slotVerifTransf.add(pnlVerif, BorderLayout.CENTER);
            slotVerifTransf.revalidate();
        }
        cardsPago.show(pnlDetallePago, medioPagoActivo);
        if ("Yape / Plin".equals(medioPagoActivo)) {
            cargarQr();
        }
        actualizarBadgeVerif();
    }

    private void actualizarBadgeVerif() {
        boolean ok = chkVerificado.isSelected();
        lblBadgeVerif.setText(ok ? "Pago verificado" : "Esperando verificaci\u00f3n de pago");
        lblBadgeVerif.setBackground(ok ? Tema.MENTA : new Color(0xFFF1CC));
        lblBadgeVerif.setForeground(ok ? Tema.VERDE_OSC : new Color(0x8A5A00));
    }

    private static String config(String clave, String defecto) {
        java.util.Properties p = new java.util.Properties();
        try (java.io.Reader r = java.nio.file.Files.newBufferedReader(
                ConsultaDocumentoService.resolverArchivoExterno("config.properties").toPath(), java.nio.charset.StandardCharsets.UTF_8)) {
            p.load(r);
        } catch (java.io.IOException ex) {
            return defecto;
        }
        String v = p.getProperty(clave, "").trim();
        return v.isEmpty() ? defecto : v;
    }

    private void cargarQr() {
        lblTitularYape.setText(config("pos.yape.titular", ""));
        lblQr.setIcon(null);
        lblQr.setText("");
        try {
            java.awt.image.BufferedImage img = null;
            java.io.File f = ConsultaDocumentoService.resolverArchivoExterno(config("pos.yape.qr", "yape_qr.png"));
            if (f.isFile()) {
                img = javax.imageio.ImageIO.read(f);
            }
            if (img == null) {
                throw new java.io.IOException("formato");
            }
            lblQr.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(0xD9D9D9), 1, true),
                    BorderFactory.createEmptyBorder(6, 6, 6, 6)));
            lblQr.setIcon(new ImageIcon(img.getScaledInstance(220, 220, java.awt.Image.SCALE_SMOOTH)));
        } catch (java.io.IOException | RuntimeException ex) {
            lblQr.setBorder(BorderFactory.createDashedBorder(Tema.VERDE_OSC, 4, 3));
            lblQr.setText("<html><center>QR no cargado<br>Usa Cambiar QR...</center></html>");
        }
    }

    private void cambiarQr() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Im\u00e1genes (png, jpg, jpeg)", "png", "jpg", "jpeg"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        java.io.File f = fc.getSelectedFile();
        String n = f.getName().toLowerCase(Locale.ROOT);
        String ext = n.substring(n.lastIndexOf('.') + 1);
        if (!n.contains(".") || !Arrays.asList("png", "jpg", "jpeg").contains(ext)) {
            aviso("Elige una imagen png, jpg o jpeg.");
            return;
        }
        String destino = "yape_qr." + ext;
        try {
            java.nio.file.Path dst = ConsultaDocumentoService.resolverArchivoExterno(destino).toPath();
            if (!f.toPath().toAbsolutePath().equals(dst.toAbsolutePath())) {
                java.nio.file.Files.copy(f.toPath(), dst, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
            guardarConfig("pos.yape.qr", destino);
            cargarQr();
        } catch (java.io.IOException ex) {
            aviso("No se pudo guardar el QR: " + ex.getMessage());
        }
    }

    /** Cambia una sola clave de config.properties conservando comentarios y el resto de líneas. */
    private static void guardarConfig(String clave, String valor) throws java.io.IOException {
        java.nio.file.Path p = ConsultaDocumentoService.resolverArchivoExterno("config.properties").toPath();
        List<String> lineas = java.nio.file.Files.exists(p)
                ? new ArrayList<>(java.nio.file.Files.readAllLines(p, java.nio.charset.StandardCharsets.UTF_8))
                : new ArrayList<>();
        boolean hecho = false;
        for (int i = 0; i < lineas.size(); i++) {
            if (lineas.get(i).trim().startsWith(clave + "=")) {
                lineas.set(i, clave + "=" + valor);
                hecho = true;
            }
        }
        if (!hecho) {
            lineas.add(clave + "=" + valor);
        }
        java.nio.file.Files.write(p, lineas, java.nio.charset.StandardCharsets.UTF_8);
    }

    // -------------------------------------------------------------------------
    // CONSULTA DNI/RUC, BUSCADOR DE ALUMNOS Y ATAJOS
    // -------------------------------------------------------------------------

    private void consultarDocumento() {
        final String doc = txtClienteDoc.getText().trim();
        if (!doc.matches("\\d{8}|\\d{11}")) {
            return;
        }
        btnConsultar.setEnabled(false);
        btnConsultar.setText("Consultando...");
        new SwingWorker<Object[], Void>() {
            @Override
            protected Object[] doInBackground() {
                Alumno a = doc.length() == 8 ? DatosCompartidos.buscarAlumnoPorDni(doc) : null;
                String nombre = a != null ? a.getNombreCompleto() : ConsultaDocumentoService.consultar(doc);
                return new Object[]{nombre, a};
            }

            @Override
            protected void done() {
                btnConsultar.setEnabled(true);
                btnConsultar.setText("Consultar");
                try {
                    Object[] r = get();
                    String nombre = (String) r[0];
                    String d = ConsultaDocumentoService.diagnostico;
                    lblDiagDoc.setText(d.isEmpty() ? " " : d.length() > 90 ? d.substring(0, 90) + "…" : d);
                    lblDiagDoc.setToolTipText(d.isEmpty() ? null : d);
                    lblDiagDoc.setForeground(new Color(0xB00020));
                    if (nombre != null && !nombre.isEmpty() && doc.equals(txtClienteDoc.getText().trim())) {
                        txtClienteNombre.setText(nombre);
                        alumnoSeleccionado = (Alumno) r[1];
                    }
                } catch (Exception ex) {
                    // sin conexi\u00f3n: el cajero escribe el nombre a mano
                }
            }
        }.execute();
    }

    private void asignarAlumno(Alumno a) {
        txtClienteNombre.setText(a.getNombreCompleto());
        txtClienteDoc.setText(a.getDni());
        alumnoSeleccionado = a; // despu\u00e9s de setText: el listener lo limpia al vaciar el campo
    }

    private void instalarAtajos() {
        javax.swing.InputMap im = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        javax.swing.ActionMap am = getRootPane().getActionMap();
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0), "posBuscar");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F4, 0), "posAlumno");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_F12, 0), "posVender");
        am.put("posBuscar", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                txtBuscar.requestFocusInWindow();
                txtBuscar.selectAll();
            }
        });
        am.put("posAlumno", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                seleccionarAlumnoCliente();
            }
        });
        am.put("posVender", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (btnRegistrarVenta.isEnabled()) {
                    registrarVenta();
                }
            }
        });
    }

    // -------------------------------------------------------------------------
    // BARRA INFERIOR
    // -------------------------------------------------------------------------

    private JPanel crearBarraInferior() {
        JPanel bar = new Tema.Tarjeta(new BorderLayout(12, 0));
        bar.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));

        JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        izq.setOpaque(false);
        JButton btnCancelar = crearBotonContorno("Cancelar Venta", Tema.TEXTO_CORAL);
        JButton btnDescuento = crearBotonContorno("Aplicar Descuento", Tema.VERDE);
        JButton btnHistorial = crearBotonContorno("Anular / Historial Ventas", Tema.DORADO_OSC);
        JButton btnCatalogo = crearBotonContorno("Gestionar Cat\u00e1logo", Tema.TEXTO);

        btnCancelar.addActionListener(e -> cancelarVenta());
        btnDescuento.addActionListener(e -> aplicarDescuento());
        btnHistorial.addActionListener(e -> abrirHistorialVentas());
        btnCatalogo.addActionListener(e -> abrirGestorCatalogo());

        izq.add(btnCancelar);
        izq.add(btnDescuento);
        izq.add(btnHistorial);
        izq.add(btnCatalogo);
        bar.add(izq, BorderLayout.WEST);

        JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        der.setOpaque(false);
        lblReloj.setForeground(Tema.TEXTO_SUAVE);
        der.add(lblVentasDia);
        der.add(lblReloj);
        bar.add(der, BorderLayout.EAST);

        return bar;
    }

    // =========================================================================
    // TABLA DEL CARRITO CON CONTROLES - / + Y ELIMINAR
    // =========================================================================

    private void configurarTablaCarrito() {
        Tema.tabla(tblCarrito, 38);
        Estilo.anchos(tblCarrito, 240, 120, 95, 95, 68);

        // Columna 1: Cantidad con botones visuales - y +
        tblCarrito.getColumnModel().getColumn(1).setCellRenderer(new CeldaCantidadRenderer());

        tblCarrito.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        tblCarrito.getColumnModel().getColumn(1).setCellEditor(new EditorCantidad());

        // Columna 4: Botón visual Eliminar
        CeldaAcciones.Proveedor prov = f -> new CeldaAcciones.Icono[]{CeldaAcciones.Icono.ELIMINAR};
        tblCarrito.getColumnModel().getColumn(4).setCellRenderer(new CeldaAcciones(prov));

        // Listener único con mousePressed para respuesta inmediata en Cantidad (- / +) y Eliminar
        tblCarrito.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (!javax.swing.SwingUtilities.isLeftMouseButton(e)) {
                    return;
                }
                int f = tblCarrito.rowAtPoint(e.getPoint());
                int c = tblCarrito.columnAtPoint(e.getPoint());
                if (f < 0 || c < 0) {
                    return;
                }
                int colModelo = tblCarrito.convertColumnIndexToModel(c);
                int m = tblCarrito.convertRowIndexToModel(f);
                if (colModelo == 1) {
                    Rectangle r = tblCarrito.getCellRect(f, c, false);
                    int relX = e.getX() - r.x;
                    if (relX < r.width / 3) {
                        cambiarCantidadCarrito(m, -1);
                    } else if (relX > (r.width * 2) / 3) {
                        cambiarCantidadCarrito(m, 1);
                    } else {
                        javax.swing.SwingUtilities.invokeLater(() -> {
                            if (tblCarrito.editCellAt(f, c) && tblCarrito.getEditorComponent() != null) {
                                tblCarrito.getEditorComponent().requestFocusInWindow();
                            }
                        });
                    }
                } else if (colModelo == 4) {
                    if (m >= 0 && m < carrito.size()) {
                        carrito.remove(m);
                        tblCarrito.clearSelection();
                        actualizarCarritoYTotales(true);
                    }
                }
            }
        });

        // Cursor de mano al pasar sobre Cantidad o Acciones
        tblCarrito.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int f = tblCarrito.rowAtPoint(e.getPoint());
                int c = tblCarrito.columnAtPoint(e.getPoint());
                boolean mano = false;
                if (f >= 0 && c >= 0) {
                    int colModelo = tblCarrito.convertColumnIndexToModel(c);
                    mano = (colModelo == 1 || colModelo == 4);
                }
                tblCarrito.setCursor(Cursor.getPredefinedCursor(mano ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
        });
    }

    /** Cantidad escrita a mano: Enter o pérdida de foco aplican 1 <= cantidad <= stock. */
    private final class EditorCantidad extends javax.swing.DefaultCellEditor {
        private int fila;

        EditorCantidad() {
            super(new JTextField());
            setClickCountToStart(Integer.MAX_VALUE); // se abre desde el listener (zona central)
            ((JTextField) getComponent()).setHorizontalAlignment(SwingConstants.CENTER);
        }

        @Override
        public Component getTableCellEditorComponent(JTable t, Object v, boolean sel, int f, int c) {
            fila = t.convertRowIndexToModel(f);
            JTextField tf = (JTextField) super.getTableCellEditorComponent(t, v, sel, f, c);
            tf.selectAll();
            return tf;
        }

        @Override
        public boolean stopCellEditing() {
            if (fila < 0 || fila >= carrito.size()) {
                cancelCellEditing();
                return true;
            }
            VentaDetalle d = carrito.get(fila);
            int q;
            try {
                q = Integer.parseInt(((JTextField) getComponent()).getText().trim());
            } catch (NumberFormatException ex) {
                q = 0;
            }
            Producto p = d.getProductoId() == null ? null : buscarProducto(d.getProductoId());
            boolean fisico = p != null && !Producto.CAT_SERVICIOS.equals(p.getCategoria());
            if (q < 1 || (fisico && q > p.getStock())) {
                aviso(q < 1 ? "La cantidad debe ser al menos 1."
                        : "Stock insuficiente para " + p.getNombre() + " (disponible: " + p.getStock() + ").");
                cancelCellEditing();
                return true;
            }
            super.stopCellEditing();
            d.setCantidad(q);
            javax.swing.SwingUtilities.invokeLater(() -> actualizarCarritoYTotales(true));
            return true;
        }
    }

    private void cambiarCantidadCarrito(int idx, int delta) {
        if (idx < 0 || idx >= carrito.size()) {
            return;
        }
        VentaDetalle d = carrito.get(idx);
        int nuevaCant = d.getCantidad() + delta;
        if (nuevaCant <= 0) {
            carrito.remove(idx);
        } else {
            // Valida stock si el producto es físico. Reducir siempre se permite: tras una venta
            // rechazada el carrito puede pedir más de lo que queda.
            if (delta > 0 && d.getProductoId() != null) {
                Producto p = buscarProducto(d.getProductoId());
                if (p != null && !Producto.CAT_SERVICIOS.equals(p.getCategoria()) && nuevaCant > p.getStock()) {
                    aviso("Stock insuficiente para " + p.getNombre() + " (disponible: " + p.getStock() + ").");
                    return;
                }
            }
            d.setCantidad(nuevaCant);
        }
        actualizarCarritoYTotales(true);
    }

    // =========================================================================
    // REFRESCO, CATÁLOGO Y CARRITO
    // =========================================================================

    private void refrescar() {
        String sedeSel = Combos.clave(cmbSede);
        List<Opcion> opsSede = new ArrayList<>();
        for (Sede s : DatosCompartidos.SEDES) {
            if (s.isActiva() || s.getId().equals(sedeSel)) {
                opsSede.add(new Opcion(s.getId(), s.getNombre()));
            }
        }
        Combos.llenar(cmbSede, opsSede, sedeSel);
        renderizarProductos();
        actualizarCarritoYTotales(false);
        actualizarVentasDelDia();
    }

    private void renderizarProductos() {
        String q = txtBuscar.getText().trim().toLowerCase();
        pnlProductosGrid.removeAll();
        int mostrados = 0;

        for (Producto p : DatosCompartidos.PRODUCTOS) {
            if (!p.isActivo()) {
                continue;
            }
            if (q.isEmpty()) {
                if (!categoriaActiva.equals(p.getCategoria())) {
                    continue;
                }
            } else {
                if (!p.getNombre().toLowerCase().contains(q)
                        && !p.getCodigo().toLowerCase().contains(q)
                        && !p.getCategoria().toLowerCase().contains(q)) {
                    continue;
                }
            }
            pnlProductosGrid.add(new TarjetaProducto(p));
            mostrados++;
        }

        if (mostrados == 0) {
            JLabel vacio = new JLabel("No se encontraron productos en esta categor\u00eda.", SwingConstants.CENTER);
            vacio.setForeground(Tema.TEXTO_SUAVE);
            vacio.setBorder(BorderFactory.createEmptyBorder(26, 10, 26, 10));
            pnlProductosGrid.add(vacio);
        }
        pnlProductosGrid.revalidate();
        pnlProductosGrid.repaint();
    }

    private void agregarPrimerResultadoBusqueda() {
        String q = txtBuscar.getText().trim().toLowerCase();
        if (q.isEmpty()) {
            return;
        }
        if (q.startsWith("cdtm")) {
            Alumno a = DatosCompartidos.buscarAlumno(CarnetQrService.idDesdeLectura(txtBuscar.getText()));
            if (a == null) {
                aviso("No se encontr\u00f3 el alumno del c\u00f3digo escaneado.");
            } else {
                asignarAlumno(a);
                txtBuscar.setText("");
            }
            return;
        }
        for (Producto p : DatosCompartidos.PRODUCTOS) {
            if (p.isActivo() && (p.getCodigo().equalsIgnoreCase(q) || p.getNombre().toLowerCase().contains(q))) {
                agregarAlCarrito(p);
                txtBuscar.selectAll();
                return;
            }
        }
    }

    private void agregarAlCarrito(Producto p) {
        if (p == null) {
            return;
        }
        boolean esServicio = Producto.CAT_SERVICIOS.equals(p.getCategoria());
        for (VentaDetalle d : carrito) {
            if (d.getProductoId() != null && d.getProductoId().intValue() == p.getId()) {
                if (!esServicio && d.getCantidad() + 1 > p.getStock()) {
                    aviso("Stock insuficiente para " + p.getNombre() + " (disponible: " + p.getStock() + ").");
                    return;
                }
                d.setCantidad(d.getCantidad() + 1);
                actualizarCarritoYTotales(true);
                return;
            }
        }
        if (!esServicio && p.getStock() <= 0) {
            aviso(p.getNombre() + " no tiene stock disponible.");
            return;
        }
        carrito.add(new VentaDetalle(0, 0, p.getId(), p.getNombre(), 1, p.getPrecioVenta(), p.getCostoUnitario()));
        actualizarCarritoYTotales(true);
    }

    private void actualizarCarritoYTotales(boolean autoCompletarRecibido) {
        List<Object[]> filas = new ArrayList<>();
        double subtotal = 0.0;
        for (VentaDetalle d : carrito) {
            subtotal += d.getSubtotal();
            filas.add(new Object[]{
                d.getProductoNombre(),
                d.getCantidad(),
                Formato.dinero(d.getPrecioUnitario()),
                Formato.dinero(d.getSubtotal()),
                ""
            });
        }
        modCarrito.setFilas(filas);

        if (descuentoActual > subtotal) {
            descuentoActual = subtotal;
        }
        double total = Math.max(0.0, subtotal - descuentoActual);
        lblTotalCarrito.setText("Total de Venta:   " + Formato.dinero(total));
        lblTotalResumen.setText("Total: " + Formato.dinero(total));
        lblDescuentoResumen.setText(descuentoActual > 0.005
                ? "Descuento aplicado: -" + Formato.dinero(descuentoActual) + " (Subtotal: " + Formato.dinero(subtotal) + ")"
                : "");

        if (autoCompletarRecibido || !"Efectivo".equals(medioPagoActivo)) {
            actualizandoMonto = true;
            try {
                txtMontoRecibido.setText(String.format(Locale.US, "%.2f", total));
            } finally {
                actualizandoMonto = false;
            }
        }
        txtMontoRecibido.setEditable("Efectivo".equals(medioPagoActivo));
        for (JLabel l : lblsMontoPago) {
            l.setText(Formato.dinero(total));
        }
        actualizarVueltoYEstado();
        renderizarProductos();
    }

    private void actualizarVueltoYEstado() {
        actualizarBadgeVerif();
        double total = calcularTotalNeto();
        double recibido = Formato.numero(txtMontoRecibido.getText());
        double vuelto = recibido - total;

        if (carrito.isEmpty()) {
            lblVuelto.setText("S/ 0.00");
            lblVuelto.setForeground(Tema.TEXTO_SUAVE);
            lblEstadoVenta.setText("Agrega productos del cat\u00e1logo");
            lblEstadoVenta.setForeground(Tema.TEXTO_SUAVE);
            btnRegistrarVenta.setEnabled(false);
            return;
        }

        if (vuelto < -0.005) {
            lblVuelto.setText("Falta " + Formato.dinero(-vuelto));
            lblVuelto.setForeground(Tema.TEXTO_CORAL);
            lblEstadoVenta.setText("Monto recibido insuficiente");
            lblEstadoVenta.setForeground(Tema.TEXTO_CORAL);
            btnRegistrarVenta.setEnabled(false);
        } else {
            lblVuelto.setText(Formato.dinero(Math.max(0.0, vuelto)));
            lblVuelto.setForeground(Tema.VERDE_OSC);
            boolean falta = requiereVerificacion(medioPagoActivo) && !chkVerificado.isSelected();
            lblEstadoVenta.setText(falta ? "Confirma que el pago fue verificado"
                    : "Venta lista para registrar (" + medioPagoActivo + ")");
            lblEstadoVenta.setForeground(falta ? Tema.TEXTO_SUAVE : Tema.VERDE);
            btnRegistrarVenta.setEnabled(!falta);
        }
    }

    private double calcularSubtotal() {
        double s = 0.0;
        for (VentaDetalle d : carrito) {
            s += d.getSubtotal();
        }
        return s;
    }

    private double calcularTotalNeto() {
        return Math.max(0.0, calcularSubtotal() - descuentoActual);
    }

    // =========================================================================
    // REGISTRAR VENTA + EMITIR COMPROBANTE DE PAGO
    // =========================================================================

    private void registrarVenta() {
        if (carrito.isEmpty()) {
            aviso("Agrega al menos un producto o servicio al carrito.");
            return;
        }
        String sedeId = Combos.clave(cmbSede);
        if (sedeId.isEmpty()) {
            aviso("Selecciona una sede en la barra superior.");
            return;
        }
        double subtotal = calcularSubtotal();
        double total = calcularTotalNeto();
        double recibido = "Efectivo".equals(medioPagoActivo) ? Formato.numero(txtMontoRecibido.getText()) : total;
        if (recibido + 0.005 < total) {
            aviso("El monto recibido no cubre el total de la venta (" + Formato.dinero(total) + ").");
            return;
        }

        Venta v = new Venta();
        v.setSerieComprobante(Venta.SERIE_DEFECTO);
        v.setFechaHora(LocalDateTime.now());
        v.setSedeId(sedeId);
        v.setCajero(DatosCompartidos.getEmailSesion().isEmpty() ? "Admin" : DatosCompartidos.getEmailSesion());
        v.setClienteNombre(txtClienteNombre.getText().trim());
        v.setClienteDoc(txtClienteDoc.getText().trim());
        v.setMedioPago(medioPagoActivo);
        v.setSubtotal(subtotal);
        v.setDescuento(descuentoActual);
        v.setTotal(total);
        v.setMontoRecibido(recibido);
        v.setVuelto(Math.max(0.0, recibido - total));
        v.setEstado(Venta.ESTADO_REGISTRADA);

        List<VentaDetalle> copia = new ArrayList<>();
        for (VentaDetalle d : carrito) {
            copia.add(new VentaDetalle(0, 0, d.getProductoId(), d.getProductoNombre(),
                    d.getCantidad(), d.getPrecioUnitario(), d.getCostoUnitario()));
        }
        v.setDetalles(copia);

        try {
            if (!DatosCompartidos.registrarVentaPOS(v)) {
                return;
            }
        } catch (StockInsuficienteException ex) {
            // El catálogo ya se refrescó; el carrito se conserva para que el cajero lo corrija.
            avisarSinStock(ex);
            return;
        }
        Alumno elegido = alumnoSeleccionado;
        limpiarVentaActual();
        actualizarVentasDelDia();
        // Abre directamente el Recibo de Ingreso (vista previa, formato y envío por correo / WhatsApp)
        AccionesPdf.recibo(this, v, elegido);
    }

    private void avisarSinStock(StockInsuficienteException ex) {
        String situacion = ex.getDisponible() <= 0
                ? "\"" + ex.getProducto() + "\" se quedó sin stock."
                : "De \"" + ex.getProducto() + "\" solo quedan " + ex.getDisponible()
                        + " (pediste " + ex.getSolicitado() + ").";
        String accion = ex.getDisponible() <= 0
                ? "Quita el producto del carrito"
                : "Reduce la cantidad en el carrito";
        aviso("La venta NO se registró.\n\n" + situacion + "\n"
                + accion + " y vuelve a registrar la venta.");
    }

    private void limpiarVentaActual() {
        carrito.clear();
        descuentoActual = 0.0;
        txtClienteNombre.setText("P\u00fablico General");
        txtClienteDoc.setText("");
        alumnoSeleccionado = null;
        chkVerificado.setSelected(false);
        actualizarCarritoYTotales(true);
    }

    private void cancelarVenta() {
        if (carrito.isEmpty()) {
            limpiarVentaActual();
            return;
        }
        if (com.cdtm.erp.ui.ModernDialog.option(this, "\u00bfCancelar la venta en curso y vaciar el carrito?",
                "Cancelar Venta", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            limpiarVentaActual();
        }
    }

    private void aplicarDescuento() {
        double sub = calcularSubtotal();
        if (sub <= 0) {
            aviso("Agrega productos antes de aplicar un descuento.");
            return;
        }
        String resp = com.cdtm.erp.ui.ModernDialog.input(this,
                "Subtotal actual: " + Formato.dinero(sub) + "\nIngresa el monto de descuento (S/) o porcentaje (ej. 10%):",
                descuentoActual > 0 ? String.format(Locale.US, "%.2f", descuentoActual) : "0");
        if (resp == null) {
            return;
        }
        String t = resp.trim();
        double desc;
        if (t.endsWith("%")) {
            double pct = Math.max(0.0, Math.min(100.0, Formato.numero(t.substring(0, t.length() - 1))));
            desc = Math.round(sub * pct) / 100.0;
        } else {
            desc = Math.max(0.0, Formato.numero(t));
        }
        if (desc > sub) {
            aviso("El descuento no puede superar el subtotal (" + Formato.dinero(sub) + ").");
            return;
        }
        descuentoActual = desc;
        actualizarCarritoYTotales(true);
    }

    /** Buscador instantáneo: filtra al teclear por DNI, código o nombre; flechas y Enter eligen. */
    private void seleccionarAlumnoCliente() {
        if (DatosCompartidos.ALUMNOS.isEmpty()) {
            aviso("No hay alumnos matriculados registrados.");
            return;
        }
        JDialog dlg = new JDialog(this, "Buscar alumno (DNI, código o nombre)", true);
        JTextField txt = new JTextField();
        javax.swing.DefaultListModel<Alumno> mod = new javax.swing.DefaultListModel<>();
        JList<Alumno> lst = new JList<>(mod);
        lst.setCellRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean sel, boolean foco) {
                Alumno a = (Alumno) v;
                return super.getListCellRendererComponent(l, a.getNombreCompleto() + "  ·  ID " + a.getId()
                        + (a.getDni().isEmpty() ? "" : "  ·  DNI " + a.getDni()), i, sel, foco);
            }
        });
        Runnable filtrar = () -> {
            String q = txt.getText().trim().toLowerCase(Locale.ROOT);
            mod.clear();
            for (Alumno a : DatosCompartidos.ALUMNOS) {
                if (q.isEmpty() || a.getNombreCompleto().toLowerCase(Locale.ROOT).contains(q)
                        || a.getId().toLowerCase(Locale.ROOT).contains(q) || a.getDni().contains(q)) {
                    mod.addElement(a);
                }
            }
            if (!mod.isEmpty()) {
                lst.setSelectedIndex(0);
            }
        };
        Runnable elegir = () -> {
            Alumno a = lst.getSelectedValue();
            if (a != null) {
                asignarAlumno(a);
                dlg.dispose();
            }
        };
        txt.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filtrar.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filtrar.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filtrar.run();
            }
        });
        txt.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                int n = mod.getSize();
                int i = lst.getSelectedIndex();
                if (e.getKeyCode() == KeyEvent.VK_DOWN && i < n - 1) {
                    lst.setSelectedIndex(i + 1);
                    lst.ensureIndexIsVisible(i + 1);
                } else if (e.getKeyCode() == KeyEvent.VK_UP && i > 0) {
                    lst.setSelectedIndex(i - 1);
                    lst.ensureIndexIsVisible(i - 1);
                } else if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    elegir.run();
                } else if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
                    dlg.dispose();
                }
            }
        });
        lst.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    elegir.run();
                }
            }
        });
        dlg.setLayout(new BorderLayout(0, 8));
        ((JComponent) dlg.getContentPane()).setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        dlg.add(txt, BorderLayout.NORTH);
        dlg.add(new JScrollPane(lst), BorderLayout.CENTER);
        filtrar.run();
        dlg.setSize(560, 380);
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    // =========================================================================
    // DIÁLOGOS SECUNDARIOS: HISTORIAL / ANULACIÓN Y GESTIÓN DE CATÁLOGO
    // =========================================================================

    private void abrirHistorialVentas() {
        JDialog dlg = new JDialog(this, "Historial de Ventas y Comprobantes", true);
        dlg.getContentPane().setBackground(Tema.FONDO_LIENZO);
        dlg.setLayout(new BorderLayout(0, 12));

        ModeloSoloLectura mod = new ModeloSoloLectura(
                "Comprobante", "Fecha y hora", "Sede", "Cliente", "Medio Pago", "Total", "Estado", "Acciones");
        JTable tbl = new JTable(mod);
        tbl.setName("tblHistorialPos");
        List<Venta> lista = new ArrayList<>();

        Runnable cargar = () -> {
            lista.clear();
            lista.addAll(DatosCompartidos.VENTAS);
            List<Object[]> filas = new ArrayList<>();
            DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
            for (Venta v : lista) {
                filas.add(new Object[]{
                    v.getComprobanteCompleto(),
                    v.getFechaHora() == null ? "\u2014" : v.getFechaHora().format(f),
                    DatosCompartidos.nombreSede(v.getSedeId()),
                    v.getClienteNombre(),
                    v.getMedioPago(),
                    Formato.dinero(v.getTotal()),
                    v.getEstado(),
                    ""
                });
            }
            mod.setFilas(filas);
        };

        JPanel tarjetaHist = new Tema.Tarjeta(new BorderLayout(0, 6));
        tarjetaHist.add(Tema.barraSeccion("Ventas registradas", null), BorderLayout.NORTH);
        tarjetaHist.add(Estilo.scroll(tbl, 400), BorderLayout.CENTER);
        JPanel centro = new JPanel(new BorderLayout());
        centro.setOpaque(false);
        centro.setBorder(BorderFactory.createEmptyBorder(16, 16, 0, 16));
        centro.add(tarjetaHist, BorderLayout.CENTER);
        dlg.add(centro, BorderLayout.CENTER);

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        sur.setOpaque(false);
        JButton btnExcel = crearBotonContorno("Exportar a Excel", Estilo.AZUL);
        JButton btnCerrar = crearBotonContorno("Cerrar", Tema.TEXTO);
        btnExcel.addActionListener(e -> ExportadorXlsx.guardar(tbl, dlg, "ventas_pos"));
        btnCerrar.addActionListener(e -> dlg.dispose());
        sur.add(btnExcel);
        sur.add(btnCerrar);
        dlg.add(sur, BorderLayout.SOUTH);

        Estilo.aplicar(dlg.getContentPane());
        Tema.pulir(dlg.getContentPane());
        Tema.tabla(tbl, 38);
        Estilo.anchos(tbl, 105, 140, 95, 150, 135, 90, 125, 90);
        tbl.getColumnModel().getColumn(4).setCellRenderer(new Tema.InsigniaCelda());
        tbl.getColumnModel().getColumn(6).setCellRenderer(new Tema.InsigniaCelda());
        CeldaAcciones.Proveedor prov = fila -> {
            boolean anulada = fila >= 0 && fila < lista.size() && lista.get(fila).isAnulada();
            return anulada
                    ? new CeldaAcciones.Icono[]{CeldaAcciones.Icono.DOCUMENTO}
                    : new CeldaAcciones.Icono[]{CeldaAcciones.Icono.DOCUMENTO, CeldaAcciones.Icono.BLOQUEAR};
        };
        tbl.getColumnModel().getColumn(7).setCellRenderer(new CeldaAcciones(prov));
        CeldaAcciones.instalar(tbl, 7, prov, (fila, ic) -> {
            if (fila < 0 || fila >= lista.size()) {
                return;
            }
            Venta v = lista.get(fila);
            if (ic == CeldaAcciones.Icono.DOCUMENTO) {
                AccionesPdf.recibo(dlg, v);
            } else if (ic == CeldaAcciones.Icono.BLOQUEAR) {
                if (com.cdtm.erp.ui.ModernDialog.option(dlg,
                        "\u00bfAnular la venta " + v.getComprobanteCompleto() + " (" + Formato.dinero(v.getTotal()) + ")?\n"
                        + "Se repondr\u00e1 el stock y se retirar\u00e1 el ingreso de Caja Chica.",
                        "Anular Venta", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    if (DatosCompartidos.anularVentaPOS(v.getId())) {
                        cargar.run();
                        actualizarVentasDelDia();
                    }
                }
            }
        });

        cargar.run();
        dlg.setSize(980, 580);
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private void abrirGestorCatalogo() {
        JDialog dlg = new JDialog(this, "Cat\u00e1logo de Productos y Stock (POS)", true);
        dlg.getContentPane().setBackground(Tema.FONDO_LIENZO);
        dlg.setLayout(new BorderLayout(0, 12));

        final int[] editId = {-1};
        Campo txtCod = new Campo().longitud(12);
        Campo txtNom = new Campo().longitud(60);
        JComboBox<String> cmbCat = new JComboBox<>(CATEGORIAS);
        Campo txtPrecio = new Campo("0.00").decimal();
        Campo txtCosto = new Campo("0.00").decimal();
        Campo txtStock = new Campo("20").digitos(5);
        JComboBox<String> cmbEst = new JComboBox<>(new String[]{"Activo", "Inactivo"});
        JButton btnSave = crearBotonRelleno("Guardar producto", Tema.VERDE);
        JButton btnNew = crearBotonContorno("Nuevo", Tema.TEXTO);

        JPanel form = new JPanel(new GridLayout(2, 4, 10, 6));
        form.setOpaque(false);
        form.add(campo("C\u00f3digo", txtCod));
        form.add(campo("Nombre del producto", txtNom));
        form.add(campo("Categor\u00eda", cmbCat));
        form.add(campo("Precio venta (S/)", txtPrecio));
        form.add(campo("Costo unitario (S/)", txtCosto));
        form.add(campo("Stock", txtStock));
        form.add(campo("Estado", cmbEst));
        JPanel pBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 16));
        pBtns.add(btnSave);
        pBtns.add(btnNew);
        form.add(pBtns);
        pBtns.setOpaque(false);
        JPanel tarjetaForm = new Tema.Tarjeta(new BorderLayout(0, 4));
        tarjetaForm.add(Tema.barraSeccion("Datos del producto", null), BorderLayout.NORTH);
        tarjetaForm.add(form, BorderLayout.CENTER);
        JPanel norteDlg = new JPanel(new BorderLayout());
        norteDlg.setOpaque(false);
        norteDlg.setBorder(BorderFactory.createEmptyBorder(16, 16, 0, 16));
        norteDlg.add(tarjetaForm, BorderLayout.CENTER);
        dlg.add(norteDlg, BorderLayout.NORTH);

        ModeloSoloLectura mod = new ModeloSoloLectura(
                "C\u00f3digo", "Producto", "Categor\u00eda", "Precio Venta", "Costo Unit.", "Stock", "Estado", "Acciones");
        JTable tbl = new JTable(mod);
        tbl.setName("tblCatalogoPos");
        List<Producto> lista = new ArrayList<>();

        Runnable limpiar = () -> {
            editId[0] = -1;
            txtCod.setText("");
            txtNom.setText("");
            txtPrecio.setText("0.00");
            txtCosto.setText("0.00");
            txtStock.setText("20");
            cmbEst.setSelectedItem("Activo");
            btnSave.setText("Guardar producto");
        };

        Runnable cargar = () -> {
            lista.clear();
            lista.addAll(DatosCompartidos.PRODUCTOS);
            List<Object[]> filas = new ArrayList<>();
            for (Producto p : lista) {
                filas.add(new Object[]{
                    p.getCodigo(), p.getNombre(), p.getCategoria(),
                    Formato.dinero(p.getPrecioVenta()), Formato.dinero(p.getCostoUnitario()),
                    Producto.CAT_SERVICIOS.equals(p.getCategoria()) ? "\u221e" : String.valueOf(p.getStock()),
                    p.isActivo() ? "Activo" : "Inactivo", ""
                });
            }
            mod.setFilas(filas);
        };

        btnNew.addActionListener(e -> limpiar.run());
        btnSave.addActionListener(e -> {
            String cod = txtCod.getText().trim().toUpperCase();
            String nom = txtNom.getText().trim();
            if (cod.isEmpty() || nom.isEmpty()) {
                aviso("Ingresa c\u00f3digo y nombre del producto.");
                return;
            }
            Producto p = new Producto(
                    editId[0], cod, nom, String.valueOf(cmbCat.getSelectedItem()),
                    Math.max(0.0, Formato.numero(txtPrecio.getText())),
                    Math.max(0.0, Formato.numero(txtCosto.getText())),
                    Math.max(0, Formato.entero(txtStock.getText())),
                    "", "Activo".equals(cmbEst.getSelectedItem()));
            if (DatosCompartidos.guardarProducto(p)) {
                limpiar.run();
                cargar.run();
                renderizarProductos();
            }
        });

        JPanel tarjetaCat = new Tema.Tarjeta(new BorderLayout(0, 6));
        tarjetaCat.add(Tema.barraSeccion("Productos y stock", null), BorderLayout.NORTH);
        tarjetaCat.add(Estilo.scroll(tbl, 300), BorderLayout.CENTER);
        JButton btnReponer = crearBotonRelleno("+ Reponer Stock", Tema.DORADO_OSC);
        btnReponer.addActionListener(e -> {
            int f = tbl.getSelectedRow();
            if (f < 0 || f >= lista.size()) {
                aviso("Selecciona un producto de la tabla para reponer su stock.");
                return;
            }
            Producto p = lista.get(f);
            if (Producto.CAT_SERVICIOS.equals(p.getCategoria())) {
                aviso("Los servicios no manejan stock.");
                return;
            }
            String resp = com.cdtm.erp.ui.ModernDialog.input(dlg,
                    p.getNombre() + " — stock actual: " + p.getStock() + "\nUnidades a sumar:", "1");
            int cant = resp == null ? 0 : Formato.entero(resp);
            if (cant <= 0) {
                return;
            }
            Producto nuevo = new Producto(p.getId(), p.getCodigo(), p.getNombre(), p.getCategoria(),
                    p.getPrecioVenta(), p.getCostoUnitario(), p.getStock() + cant, "", p.isActivo());
            if (DatosCompartidos.guardarProducto(nuevo)) {
                AuditoriaService.registrar(AuditoriaService.MOD_VENTAS, "Reponer stock",
                        p.getCodigo() + " " + p.getNombre() + ": " + p.getStock() + " -> " + (p.getStock() + cant));
                cargar.run();
                renderizarProductos();
            }
        });
        JPanel surDlg = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        surDlg.setOpaque(false);
        surDlg.add(btnReponer);
        dlg.add(surDlg, BorderLayout.SOUTH);
        JPanel centro = new JPanel(new BorderLayout());
        centro.setOpaque(false);
        centro.setBorder(BorderFactory.createEmptyBorder(0, 16, 16, 16));
        centro.add(tarjetaCat, BorderLayout.CENTER);
        dlg.add(centro, BorderLayout.CENTER);

        Estilo.aplicar(dlg.getContentPane());
        Tema.pulir(dlg.getContentPane());
        Tema.tabla(tbl, 38);
        Estilo.anchos(tbl, 80, 190, 150, 110, 105, 80, 100, 90);
        // El stock se muestra como número dentro de una cápsula del color de su disponibilidad
        tbl.getColumnModel().getColumn(5).setCellRenderer(
                new Tema.InsigniaCelda(txt -> Tema.coloresEstado(Tema.estadoStock(txt))));
        tbl.getColumnModel().getColumn(6).setCellRenderer(new Tema.InsigniaCelda());
        CeldaAcciones.Proveedor prov = f -> new CeldaAcciones.Icono[]{CeldaAcciones.Icono.EDITAR};
        tbl.getColumnModel().getColumn(7).setCellRenderer(new CeldaAcciones(prov));
        CeldaAcciones.instalar(tbl, 7, prov, (f, ic) -> {
            if (f >= 0 && f < lista.size()) {
                Producto p = lista.get(f);
                editId[0] = p.getId();
                txtCod.setText(p.getCodigo());
                txtNom.setText(p.getNombre());
                cmbCat.setSelectedItem(p.getCategoria());
                txtPrecio.setText(String.format(Locale.US, "%.2f", p.getPrecioVenta()));
                txtCosto.setText(String.format(Locale.US, "%.2f", p.getCostoUnitario()));
                txtStock.setText(String.valueOf(p.getStock()));
                cmbEst.setSelectedItem(p.isActivo() ? "Activo" : "Inactivo");
                btnSave.setText("Guardar cambios");
            }
        });

        cargar.run();
        dlg.setSize(980, 600);
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    // =========================================================================
    // AYUDANTES
    // =========================================================================

    private Producto buscarProducto(int id) {
        for (Producto p : DatosCompartidos.PRODUCTOS) {
            if (p.getId() == id) {
                return p;
            }
        }
        return null;
    }

    private boolean estaEnCarrito(int productoId) {
        for (VentaDetalle d : carrito) {
            if (d.getProductoId() != null && d.getProductoId().intValue() == productoId) {
                return true;
            }
        }
        return false;
    }

    private void actualizarVentasDelDia() {
        double hoy = DatosCompartidos.totalVentasHoy(Combos.clave(cmbSede));
        lblVentasDia.setText("Ventas del d\u00eda: " + Formato.dinero(hoy));
    }

    private void actualizarReloj() {
        lblReloj.setText(LocalDateTime.now().format(FMT_RELOJ));
    }

    private static JPanel campo(String etiqueta, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.setOpaque(false);
        JLabel l = new JLabel(etiqueta);
        l.setName("lblEtCampo");
        l.setForeground(Tema.TEXTO_SUAVE);
        p.add(l, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private static JButton crearBotonRelleno(String texto, Color fondo) {
        JButton b = new JButton(texto);
        b.setOpaque(true);
        b.setBackground(Tema.acento(fondo));
        b.setForeground(Color.WHITE);
        return b;
    }

    private static JButton crearBotonContorno(String texto, Color color) {
        JButton b = new JButton(texto);
        b.setOpaque(false);
        b.setBackground(Tema.FONDO_TARJETA);
        b.setForeground(Tema.acento(color));
        return b;
    }

    private void aviso(String m) {
        com.cdtm.erp.ui.ModernDialog.message(this, m, "Punto de Venta", JOptionPane.WARNING_MESSAGE);
    }

    // =========================================================================
    // COMPONENTES VISUALES POS (TARJETAS DE CATEGORÍA, PRODUCTO, PAGO Y -/+)
    // =========================================================================

    private static final Color TILE = new Color(0xFDFCF8);

    /** Bloque plano redondeado (sin sombra) para agrupar contenido dentro de una tarjeta. */
    private static class Bloque extends Tema.Tarjeta {
        Bloque(LayoutManager lm, Color fondo) {
            super(lm, 16);
            setBackground(fondo);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.calidad(g);
            g.setColor(getBackground());
            g.fill(new RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 16, 16));
            g.setColor(Tema.BORDE_TARJETA);
            g.setStroke(new BasicStroke(1f));
            g.draw(new RoundRectangle2D.Double(0.5, 0.5, getWidth() - 2, getHeight() - 2, 16, 16));
            g.dispose();
        }
    }

    /** Cápsula redondeada centrada en {@code cx}: devuelve el ancho dibujado. */
    private static void dibujarCapsula(Graphics2D g2, String texto, int cx, int y, int h, Color[] c) {
        FontMetrics fm = g2.getFontMetrics();
        int w = fm.stringWidth(texto) + 18;
        int x = cx - w / 2;
        g2.setColor(c[0]);
        g2.fill(new RoundRectangle2D.Double(x, y, w, h, h, h));
        g2.setColor(c[1]);
        g2.drawString(texto, x + 9, y + (h + fm.getAscent() - fm.getDescent()) / 2);
    }

    private class TarjetaProducto extends JPanel {
        private final Producto prod;
        private boolean hover;

        TarjetaProducto(Producto prod) {
            this.prod = prod;
            setOpaque(false);
            setPreferredSize(new Dimension(145, 132));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(prod.getCodigo() + " \u00b7 " + prod.getNombre() + " (clic para agregar)");
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    agregarAlCarrito(prod);
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Tema.calidad(g2);
            boolean enCar = estaEnCarrito(prod.getId());
            int w = getWidth();
            int h = getHeight();

            g2.setColor(hover ? Tema.mezclar(TILE, Tema.MENTA, 0.55) : TILE);
            g2.fill(new RoundRectangle2D.Double(1, 1, w - 3, h - 3, 18, 18));
            g2.setColor(enCar ? Tema.VERDE : hover ? Tema.mezclar(Tema.BORDE_TARJETA, Tema.VERDE, 0.5) : Tema.BORDE_TARJETA);
            g2.setStroke(new BasicStroke(enCar ? 2f : 1f));
            g2.draw(new RoundRectangle2D.Double(1, 1, w - 3, h - 3, 18, 18));

            // Check verde si ya está en carrito
            if (enCar) {
                g2.setColor(Tema.VERDE);
                g2.fillOval(w - 25, 9, 17, 17);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(w - 21, 18, w - 18, 21);
                g2.drawLine(w - 18, 21, w - 12, 14);
            }

            // Ilustración vectorial según categoría
            g2.setColor(Tema.MENTA);
            g2.fill(new RoundRectangle2D.Double(w / 2.0 - 26, 12, 52, 46, 14, 14));
            dibujarIconoCategoria(g2, prod.getCategoria(), w / 2, 35, Tema.VERDE);

            // Nombre del producto
            g2.setFont(Estilo.negrita(12));
            g2.setColor(Tema.TEXTO);
            String nom = prod.getNombre().length() > 19 ? prod.getNombre().substring(0, 18) + "\u2026" : prod.getNombre();
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(nom, (w - fm.stringWidth(nom)) / 2, 78);

            // Precio
            g2.setFont(Estilo.negrita(14));
            g2.setColor(Tema.VERDE_OSC);
            String precio = Formato.dinero(prod.getPrecioVenta());
            FontMetrics fmP = g2.getFontMetrics();
            g2.drawString(precio, (w - fmP.stringWidth(precio)) / 2, 98);

            // Badge de disponibilidad: código y stock (servicios: solo código)
            g2.setFont(Estilo.negrita(10.5f));
            boolean servicio = Producto.CAT_SERVICIOS.equals(prod.getCategoria());
            String badge = servicio ? prod.getCodigo()
                    : prod.getCodigo() + " \u00b7 Stock: " + prod.getStock();
            if (g2.getFontMetrics().stringWidth(badge) + 18 > w - 12) {
                badge = servicio ? prod.getCodigo() : "Stock: " + prod.getStock();
            }
            Color[] c = servicio ? new Color[] {Tema.AZUL_SUAVE, Tema.TEXTO_AZUL}
                    : Tema.coloresEstado(Tema.estadoStock(String.valueOf(prod.getStock())));
            dibujarCapsula(g2, badge, w / 2, h - 30, 20, c);

            g2.dispose();
        }
    }

    private class TarjetaPago extends JPanel {
        private final String medio;
        private boolean hover;

        TarjetaPago(String medio) {
            this.medio = medio;
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    medioPagoActivo = medio;
                    for (TarjetaPago t : tarjetasPago) {
                        t.repaint();
                    }
                    mostrarMedioPago();
                    actualizarCarritoYTotales(true);
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Tema.calidad(g2);
            boolean act = medio.equals(medioPagoActivo);
            int w = getWidth();
            int h = getHeight();

            g2.setColor(act ? Tema.MENTA : (hover ? Tema.HOVER_ARENA : TILE));
            g2.fill(new RoundRectangle2D.Double(1, 1, w - 3, h - 3, 16, 16));
            g2.setColor(act ? Tema.VERDE : Tema.BORDE_TARJETA);
            g2.setStroke(new BasicStroke(act ? 2f : 1f));
            g2.draw(new RoundRectangle2D.Double(1, 1, w - 3, h - 3, 16, 16));

            if (act) {
                g2.setColor(Tema.VERDE);
                g2.fillOval(w - 21, 7, 14, 14);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawLine(w - 18, 14, w - 15, 17);
                g2.drawLine(w - 15, 17, w - 10, 11);
            }

            dibujarIconoPago(g2, medio, w / 2, 16, act ? Tema.VERDE : Tema.TEXTO_SUAVE);

            g2.setFont(Estilo.negrita(11.5f));
            g2.setColor(act ? Tema.VERDE_OSC : Tema.TEXTO);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(medio, (w - fm.stringWidth(medio)) / 2, h - 7);
            g2.dispose();
        }
    }

    private static class CeldaCantidadRenderer extends JComponent implements TableCellRenderer {
        private int cant = 1;
        private Color fondo = Tema.FONDO_TARJETA;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foco, int fila, int col) {
            cant = val instanceof Number ? ((Number) val).intValue() : Formato.entero(String.valueOf(val));
            fondo = Tema.fondoFila(t, fila, sel);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Tema.calidad(g2);
            g2.setColor(fondo);
            g2.fillRect(0, 0, getWidth(), getHeight());

            int w = getWidth();
            int h = getHeight();
            int bw = 26;
            int bh = 26;
            int y = (h - bh) / 2;
            int xMenos = Math.max(6, w / 2 - 44);
            int xMas = Math.min(w - bw - 6, w / 2 + 18);

            // Botón -
            g2.setColor(Tema.FONDO_INPUT);
            g2.fill(new RoundRectangle2D.Double(xMenos, y, bw, bh, 10, 10));
            g2.setColor(Tema.BORDE_INPUT);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new RoundRectangle2D.Double(xMenos + 0.5, y + 0.5, bw - 1, bh - 1, 10, 10));
            g2.setColor(Tema.TEXTO);
            g2.setFont(Estilo.negrita(14));
            g2.drawString("\u2212", xMenos + 8, y + 18);

            // Número centrado
            String s = String.valueOf(cant);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(s, (w - fm.stringWidth(s)) / 2, y + 18);

            // Botón +
            g2.setColor(Tema.MENTA);
            g2.fill(new RoundRectangle2D.Double(xMas, y, bw, bh, 10, 10));
            g2.setColor(Tema.VERDE);
            g2.draw(new RoundRectangle2D.Double(xMas + 0.5, y + 0.5, bw - 1, bh - 1, 10, 10));
            g2.setColor(Tema.VERDE_OSC);
            g2.drawString("+", xMas + 8, y + 18);

            g2.dispose();
        }
    }

    private static void dibujarIconoCategoria(Graphics2D g2, String cat, int cx, int cy, Color c) {
        g2.setColor(c);
        g2.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if (Producto.CAT_UNIFORMES.equals(cat)) {
            int[] xs = {cx - 12, cx - 6, cx - 4, cx + 4, cx + 6, cx + 12, cx + 9, cx + 6, cx + 6, cx - 6, cx - 6, cx - 9};
            int[] ys = {cy - 4, cy - 10, cy - 8, cy - 8, cy - 10, cy - 4, cy, cy - 2, cy + 10, cy + 10, cy - 2, cy};
            g2.drawPolygon(xs, ys, xs.length);
        } else if (Producto.CAT_IMPLEMENTOS.equals(cat)) {
            g2.drawLine(cx - 10, cy, cx + 10, cy);
            g2.drawRoundRect(cx - 13, cy - 6, 4, 12, 2, 2);
            g2.drawRoundRect(cx + 9, cy - 6, 4, 12, 2, 2);
            g2.drawRoundRect(cx - 9, cy - 4, 3, 8, 1, 1);
            g2.drawRoundRect(cx + 6, cy - 4, 3, 8, 1, 1);
        } else if (Producto.CAT_BEBIDAS.equals(cat)) {
            g2.drawRect(cx - 6, cy - 6, 12, 16);
            g2.drawLine(cx - 8, cy - 6, cx + 8, cy - 6);
            g2.drawLine(cx + 1, cy - 6, cx + 4, cy - 12);
        } else {
            // Servicios (estrella)
            g2.drawOval(cx - 9, cy - 9, 18, 18);
            g2.drawLine(cx, cy - 5, cx, cy + 5);
            g2.drawLine(cx - 5, cy, cx + 5, cy);
        }
    }

    private static void dibujarIconoPago(Graphics2D g2, String medio, int cx, int cy, Color c) {
        g2.setColor(c);
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        if ("Efectivo".equals(medio)) {
            g2.drawRoundRect(cx - 13, cy - 8, 26, 16, 4, 4);
            g2.drawOval(cx - 4, cy - 4, 8, 8);
        } else if ("Tarjeta".equals(medio)) {
            g2.drawRoundRect(cx - 13, cy - 8, 26, 16, 4, 4);
            g2.drawLine(cx - 12, cy - 2, cx + 12, cy - 2);
            g2.drawLine(cx - 8, cy + 4, cx - 2, cy + 4);
        } else if ("Yape / Plin".equals(medio)) {
            g2.drawRoundRect(cx - 7, cy - 11, 14, 22, 4, 4);
            g2.fillOval(cx - 1, cy + 6, 3, 3);
        } else {
            // Transferencia (banco)
            g2.drawLine(cx - 11, cy - 4, cx, cy - 11);
            g2.drawLine(cx, cy - 11, cx + 11, cy - 4);
            g2.drawLine(cx - 11, cy - 4, cx + 11, cy - 4);
            g2.drawLine(cx - 7, cy - 4, cx - 7, cy + 7);
            g2.drawLine(cx, cy - 4, cx, cy + 7);
            g2.drawLine(cx + 7, cy - 4, cx + 7, cy + 7);
            g2.drawLine(cx - 11, cy + 7, cx + 11, cy + 7);
        }
    }
}