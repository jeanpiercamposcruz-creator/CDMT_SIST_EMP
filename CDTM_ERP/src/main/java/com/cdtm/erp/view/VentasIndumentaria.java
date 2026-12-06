package com.cdtm.erp.view;

import com.cdtm.erp.model.Alumno;
import com.cdtm.erp.model.Producto;
import com.cdtm.erp.model.Sede;
import com.cdtm.erp.model.Venta;
import com.cdtm.erp.model.VentaDetalle;
import com.cdtm.erp.service.DatosCompartidos;
import com.cdtm.erp.util.Campo;
import com.cdtm.erp.util.CeldaAcciones;
import com.cdtm.erp.util.Combos;
import com.cdtm.erp.util.Estilo;
import com.cdtm.erp.util.ExportadorXlsx;
import com.cdtm.erp.util.FondoDegradado;
import com.cdtm.erp.util.Formato;
import com.cdtm.erp.util.Insignia;
import com.cdtm.erp.util.Marco;
import com.cdtm.erp.util.ModeloSoloLectura;
import com.cdtm.erp.util.Opcion;
import java.awt.BasicStroke;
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
import java.awt.Rectangle;
import java.awt.RenderingHints;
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
import javax.swing.BorderFactory;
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
    private final JButton btnMenu = crearBotonContorno("\u2190 Men\u00fa", Estilo.VERDE);
    private final JButton btnSalir = crearBotonContorno("Salir", Estilo.TEXTO);
    private final JComboBox<Opcion> cmbSede = new JComboBox<>();

    // Estado POS
    private String categoriaActiva = Producto.CAT_UNIFORMES;
    private String medioPagoActivo = "Efectivo";
    private double descuentoActual = 0.0;
    private boolean actualizandoMonto = false;
    private final List<VentaDetalle> carrito = new ArrayList<>();

    // Panel izquierdo: búsqueda, categorías, grilla de productos y carrito
    private final JTextField txtBuscar = new JTextField();
    private final List<TarjetaCategoria> tarjetasCat = new ArrayList<>();
    private final JPanel pnlProductosGrid = new JPanel(new GridLayout(0, 4, 10, 10));
    private final ModeloSoloLectura modCarrito = new ModeloSoloLectura(
            "Producto", "Cantidad", "Precio Unit.", "Subtotal", "Acciones");
    private final JTable tblCarrito = new JTable(modCarrito);
    private final JLabel lblTotalCarrito = new JLabel("Total de Venta:   S/ 0.00");

    // Panel derecho: cliente, medio de pago, recibido/vuelto, registrar
    private final JTextField txtClienteNombre = new JTextField("P\u00fablico General");
    private final Campo txtClienteDoc = new Campo().longitud(15);
    private final List<TarjetaPago> tarjetasPago = new ArrayList<>();
    private final Campo txtMontoRecibido = new Campo("0.00").decimal();
    private final JLabel lblVuelto = new JLabel("S/ 0.00");
    private final JLabel lblEstadoVenta = new JLabel("Agrega productos para iniciar una venta");
    private final JLabel lblTotalResumen = new JLabel("Total: S/ 0.00");
    private final JLabel lblDescuentoResumen = new JLabel("");
    private final JButton btnRegistrarVenta = crearBotonRelleno("Registrar Venta y Emitir Comprobante", Estilo.VERDE);

    // Barra inferior
    private final JLabel lblVentasDia = new JLabel("Ventas del d\u00eda: S/ 0.00");
    private final JLabel lblReloj = new JLabel();
    private final Timer timerReloj;

    public VentasIndumentaria() {
        super("ERP \u00b7 Consorcio Deportivo Madrid Trujillo \u2014 Punto de Venta (POS)");
        construirInterfaz();
        Marco.instalar(this, btnMenu, btnSalir, lblLogo, lblUsuario, this::refrescar);
        configurarTablaCarrito();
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
        FondoDegradado fondo = new FondoDegradado();
        fondo.add(crearCabeceraPOS(), BorderLayout.NORTH);

        // Área central de 2 columnas
        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);
        centro.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.BOTH;
        g.weighty = 1.0;

        g.gridx = 0;
        g.weightx = 0.63;
        g.insets = new Insets(0, 0, 0, 12);
        centro.add(crearPanelIzquierdo(), g);

        g.gridx = 1;
        g.weightx = 0.37;
        g.insets = new Insets(0, 0, 0, 0);
        centro.add(crearPanelDerecho(), g);

        fondo.add(centro, BorderLayout.CENTER);
        fondo.add(crearBarraInferior(), BorderLayout.SOUTH);
        setContentPane(fondo);
    }

    private JPanel crearCabeceraPOS() {
        JPanel cab = new JPanel(new BorderLayout(12, 0));
        cab.setName("pnlCabecera");
        cab.setBackground(Color.WHITE);
        cab.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));

        JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        izq.setOpaque(false);
        lblLogo.setIcon(Estilo.logo(38));
        izq.add(lblLogo);

        JLabel sep = new JLabel("|");
        sep.setForeground(Estilo.BORDE_CAMPO);
        izq.add(sep);

        JLabel tit = new JLabel("Punto de Venta");
        tit.setName("lblHPuntoVenta");
        tit.setForeground(Estilo.VERDE_OSC);
        izq.add(tit);
        cab.add(izq, BorderLayout.WEST);

        JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        der.setOpaque(false);

        JLabel lSede = new JLabel("Sede:");
        lSede.setForeground(Estilo.MUTED);
        cmbSede.setPreferredSize(new Dimension(150, 30));
        cmbSede.addActionListener(e -> actualizarVentasDelDia());

        JLabel lblCaja = new JLabel("Caja: 01 (Abierta)");
        lblCaja.setName("lblNegCaja");
        lblCaja.setOpaque(true);
        lblCaja.setBackground(Estilo.VERDE_CLARO);
        lblCaja.setForeground(Estilo.VERDE_OSC);
        lblCaja.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.VERDE),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));

        lblUsuario.setForeground(Estilo.MUTED);

        der.add(lSede);
        der.add(cmbSede);
        der.add(lblCaja);
        der.add(lblUsuario);
        der.add(btnMenu);
        der.add(btnSalir);
        cab.add(der, BorderLayout.EAST);
        return cab;
    }

    // -------------------------------------------------------------------------
    // PANEL IZQUIERDO: BUSCADOR, CATEGORÍAS, CATÁLOGO Y CARRITO
    // -------------------------------------------------------------------------

    private JPanel crearPanelIzquierdo() {
        JPanel izq = new JPanel(new BorderLayout(0, 10));
        izq.setOpaque(false);

        // Buscador superior blanco
        JPanel pBusq = new JPanel(new BorderLayout(8, 0));
        pBusq.setName("pnlTarjetaBusq");
        pBusq.setBackground(Color.WHITE);
        pBusq.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 10));
        JLabel lBusq = new JLabel("Buscar:");
        lBusq.setName("lblNegBusq");
        lBusq.setForeground(Estilo.VERDE_OSC);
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
        JButton btnLimpiarBusq = crearBotonContorno("Limpiar", Estilo.MUTED);
        btnLimpiarBusq.addActionListener(e -> {
            txtBuscar.setText("");
            txtBuscar.requestFocusInWindow();
        });
        pBusq.add(lBusq, BorderLayout.WEST);
        pBusq.add(txtBuscar, BorderLayout.CENTER);
        pBusq.add(btnLimpiarBusq, BorderLayout.EAST);
        izq.add(pBusq, BorderLayout.NORTH);

        // Hoja blanca: Categorías + Grilla de Productos + Carrito
        JPanel hoja = new JPanel(new BorderLayout(0, 10));
        hoja.setName("pnlTarjetaCatalogo");
        hoja.setBackground(Color.WHITE);
        hoja.setBorder(BorderFactory.createEmptyBorder(12, 12, 10, 12));

        // 1) 4 Tarjetas de Categorías
        JPanel filaCat = new JPanel(new GridLayout(1, 4, 10, 0));
        filaCat.setOpaque(false);
        filaCat.setPreferredSize(new Dimension(100, 68));
        tarjetasCat.clear();
        for (String cat : CATEGORIAS) {
            TarjetaCategoria tc = new TarjetaCategoria(cat);
            tarjetasCat.add(tc);
            filaCat.add(tc);
        }
        hoja.add(filaCat, BorderLayout.NORTH);

        // 2) Grilla de productos scrollable
        pnlProductosGrid.setBackground(Color.WHITE);
        pnlProductosGrid.setBorder(BorderFactory.createEmptyBorder(4, 2, 4, 2));
        JPanel wrapGrid = new JPanel(new BorderLayout());
        wrapGrid.setBackground(Color.WHITE);
        wrapGrid.add(pnlProductosGrid, BorderLayout.NORTH);
        JScrollPane spProds = new JScrollPane(wrapGrid);
        spProds.setBorder(BorderFactory.createEmptyBorder());
        spProds.getViewport().setBackground(Color.WHITE);
        spProds.getVerticalScrollBar().setUnitIncrement(18);
        hoja.add(spProds, BorderLayout.CENTER);

        // 3) Carrito ("Productos en Venta")
        JPanel pnlCarrito = new JPanel(new BorderLayout(0, 0));
        pnlCarrito.setBackground(Color.WHITE);
        pnlCarrito.setBorder(BorderFactory.createLineBorder(Estilo.BORDE));
        pnlCarrito.setPreferredSize(new Dimension(100, 235));

        JPanel barCarrito = new JPanel(new BorderLayout());
        barCarrito.setBackground(Estilo.VERDE);
        barCarrito.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
        JLabel lCar = new JLabel("Productos en Venta");
        lCar.setName("lblNegCarrito");
        lCar.setForeground(Color.WHITE);
        barCarrito.add(lCar, BorderLayout.WEST);
        pnlCarrito.add(barCarrito, BorderLayout.NORTH);

        tblCarrito.setName("tblCarrito");
        pnlCarrito.add(Estilo.scroll(tblCarrito, 150), BorderLayout.CENTER);

        JPanel pieCarrito = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 6));
        pieCarrito.setBackground(Estilo.FONDO);
        lblTotalCarrito.setName("lblGrandeTotalCar");
        lblTotalCarrito.setForeground(Estilo.TEXTO);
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
        JPanel der = new JPanel(new BorderLayout(0, 12));
        der.setName("pnlTarjetaPago");
        der.setBackground(Color.WHITE);
        der.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        // 1) Bloque superior: Cliente + Medio de Pago
        JPanel norte = new JPanel(new BorderLayout(0, 12));
        norte.setOpaque(false);

        // Cliente para el comprobante
        JPanel pnlCliente = new JPanel(new BorderLayout(0, 6));
        pnlCliente.setBackground(Estilo.FONDO);
        pnlCliente.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));

        JPanel cabCli = new JPanel(new BorderLayout());
        cabCli.setOpaque(false);
        JLabel lCli = new JLabel("Datos del Cliente (Comprobante)");
        lCli.setName("lblNegCli");
        lCli.setForeground(Estilo.TEXTO);
        JButton btnElegirAlumno = crearBotonContorno("Elegir alumno...", Estilo.AZUL);
        btnElegirAlumno.addActionListener(e -> seleccionarAlumnoCliente());
        cabCli.add(lCli, BorderLayout.WEST);
        cabCli.add(btnElegirAlumno, BorderLayout.EAST);
        pnlCliente.add(cabCli, BorderLayout.NORTH);

        JPanel gridCli = new JPanel(new GridLayout(1, 2, 8, 0));
        gridCli.setOpaque(false);
        gridCli.add(campo("Nombre / Raz\u00f3n social", txtClienteNombre));
        gridCli.add(campo("DNI / RUC (opcional)", txtClienteDoc));
        pnlCliente.add(gridCli, BorderLayout.CENTER);
        norte.add(pnlCliente, BorderLayout.NORTH);

        // Medio de Pago (4 tarjetas)
        JPanel pnlMedio = new JPanel(new BorderLayout(0, 8));
        pnlMedio.setOpaque(false);
        JLabel lMedio = new JLabel("Medio de Pago");
        lMedio.setName("lblHMedio");
        lMedio.setForeground(Estilo.TEXTO);
        pnlMedio.add(lMedio, BorderLayout.NORTH);

        JPanel gridMedios = new JPanel(new GridLayout(1, 4, 8, 0));
        gridMedios.setOpaque(false);
        gridMedios.setPreferredSize(new Dimension(100, 88));
        tarjetasPago.clear();
        for (String m : MEDIOS_PAGO) {
            TarjetaPago tp = new TarjetaPago(m);
            tarjetasPago.add(tp);
            gridMedios.add(tp);
        }
        pnlMedio.add(gridMedios, BorderLayout.CENTER);
        norte.add(pnlMedio, BorderLayout.CENTER);
        der.add(norte, BorderLayout.NORTH);

        // 2) Centro: Tarjeta verde suave de Monto Recibido y Vuelto
        JPanel pnlMonto = new JPanel(new GridBagLayout());
        pnlMonto.setBackground(Estilo.VERDE_CLARO);
        pnlMonto.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        GridBagConstraints gm = new GridBagConstraints();
        gm.fill = GridBagConstraints.HORIZONTAL;
        gm.insets = new Insets(6, 4, 6, 4);

        JLabel lRec = new JLabel("Monto Recibido (S/):");
        lRec.setName("lblHRec");
        lRec.setForeground(Estilo.TEXTO);
        txtMontoRecibido.setHorizontalAlignment(SwingConstants.RIGHT);
        txtMontoRecibido.setPreferredSize(new Dimension(150, 40));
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
        lVueTit.setForeground(Estilo.TEXTO);
        lblVuelto.setName("lblGrandeVuelto");
        lblVuelto.setForeground(Estilo.VERDE_OSC);
        lblVuelto.setHorizontalAlignment(SwingConstants.RIGHT);

        gm.gridy = 1;
        gm.gridx = 0;
        pnlMonto.add(lVueTit, gm);
        gm.gridx = 1;
        pnlMonto.add(lblVuelto, gm);

        der.add(pnlMonto, BorderLayout.CENTER);

        // 3) Sur: Estado de venta + Botón Registrar Venta
        JPanel pnlConfirmar = new JPanel(new BorderLayout(0, 12));
        pnlConfirmar.setBackground(Estilo.FONDO);
        pnlConfirmar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.BORDE),
                BorderFactory.createEmptyBorder(14, 16, 16, 16)));

        JPanel infoEstado = new JPanel(new GridLayout(0, 1, 2, 2));
        infoEstado.setOpaque(false);
        lblEstadoVenta.setName("lblNegEstado");
        lblEstadoVenta.setForeground(Estilo.VERDE_OSC);
        lblTotalResumen.setName("lblGrandeTotalRes");
        lblTotalResumen.setForeground(Estilo.TEXTO);
        lblDescuentoResumen.setForeground(Estilo.ROJO);
        infoEstado.add(lblEstadoVenta);
        infoEstado.add(lblTotalResumen);
        infoEstado.add(lblDescuentoResumen);
        pnlConfirmar.add(infoEstado, BorderLayout.CENTER);

        btnRegistrarVenta.setPreferredSize(new Dimension(260, 48));
        btnRegistrarVenta.addActionListener(e -> registrarVenta());
        pnlConfirmar.add(btnRegistrarVenta, BorderLayout.SOUTH);

        der.add(pnlConfirmar, BorderLayout.SOUTH);
        return der;
    }

    // -------------------------------------------------------------------------
    // BARRA INFERIOR
    // -------------------------------------------------------------------------

    private JPanel crearBarraInferior() {
        JPanel bar = new JPanel(new BorderLayout(12, 0));
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(2, 0, 0, 0, Estilo.VERDE),
                BorderFactory.createEmptyBorder(8, 20, 8, 20)));

        JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        izq.setOpaque(false);
        JButton btnCancelar = crearBotonContorno("Cancelar Venta", Estilo.ROJO);
        JButton btnDescuento = crearBotonContorno("Aplicar Descuento", Estilo.VERDE_OSC);
        JButton btnHistorial = crearBotonContorno("Anular / Historial Ventas", Estilo.AZUL);
        JButton btnCatalogo = crearBotonContorno("Gestionar Cat\u00e1logo", Estilo.TEXTO);

        btnCancelar.addActionListener(e -> cancelarVenta());
        btnDescuento.addActionListener(e -> aplicarDescuento());
        btnHistorial.addActionListener(e -> abrirHistorialVentas());
        btnCatalogo.addActionListener(e -> abrirGestorCatalogo());

        izq.add(btnCancelar);
        izq.add(btnDescuento);
        izq.add(btnHistorial);
        izq.add(btnCatalogo);
        bar.add(izq, BorderLayout.WEST);

        JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 4));
        der.setOpaque(false);
        lblVentasDia.setName("lblNegVentasDia");
        lblVentasDia.setForeground(Estilo.VERDE_OSC);
        lblReloj.setForeground(Estilo.MUTED);
        der.add(lblVentasDia);
        der.add(lblReloj);
        bar.add(der, BorderLayout.EAST);

        return bar;
    }

    // =========================================================================
    // TABLA DEL CARRITO CON CONTROLES - / + Y ELIMINAR
    // =========================================================================

    private void configurarTablaCarrito() {
        tblCarrito.setRowHeight(36);
        Estilo.anchos(tblCarrito, 240, 120, 95, 95, 68);

        // Columna 1: Cantidad con botones visuales - y +
        tblCarrito.getColumnModel().getColumn(1).setCellRenderer(new CeldaCantidadRenderer());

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

    private void cambiarCantidadCarrito(int idx, int delta) {
        if (idx < 0 || idx >= carrito.size()) {
            return;
        }
        VentaDetalle d = carrito.get(idx);
        int nuevaCant = d.getCantidad() + delta;
        if (nuevaCant <= 0) {
            carrito.remove(idx);
        } else {
            // Valida stock si el producto es físico
            if (d.getProductoId() != null) {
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
            vacio.setForeground(Estilo.MUTED);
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
        actualizarVueltoYEstado();
        renderizarProductos();
    }

    private void actualizarVueltoYEstado() {
        double total = calcularTotalNeto();
        double recibido = Formato.numero(txtMontoRecibido.getText());
        double vuelto = recibido - total;

        if (carrito.isEmpty()) {
            lblVuelto.setText("S/ 0.00");
            lblVuelto.setForeground(Estilo.MUTED);
            lblEstadoVenta.setText("Agrega productos del cat\u00e1logo");
            lblEstadoVenta.setForeground(Estilo.MUTED);
            btnRegistrarVenta.setEnabled(false);
            return;
        }

        if (vuelto < -0.005) {
            lblVuelto.setText("Falta " + Formato.dinero(-vuelto));
            lblVuelto.setForeground(Estilo.ROJO);
            lblEstadoVenta.setText("Monto recibido insuficiente");
            lblEstadoVenta.setForeground(Estilo.ROJO);
            btnRegistrarVenta.setEnabled(false);
        } else {
            lblVuelto.setText(Formato.dinero(Math.max(0.0, vuelto)));
            lblVuelto.setForeground(Estilo.VERDE_OSC);
            lblEstadoVenta.setText("Venta lista para registrar (" + medioPagoActivo + ")");
            lblEstadoVenta.setForeground(Estilo.VERDE);
            btnRegistrarVenta.setEnabled(true);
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

        if (DatosCompartidos.registrarVentaPOS(v)) {
            limpiarVentaActual();
            actualizarVentasDelDia();
            // Abre automáticamente el Comprobante de Pago listo para imprimir / guardar PDF o PNG
            ComprobantePagoDialog dlg = new ComprobantePagoDialog(this, v);
            dlg.setVisible(true);
        }
    }

    private void limpiarVentaActual() {
        carrito.clear();
        descuentoActual = 0.0;
        txtClienteNombre.setText("P\u00fablico General");
        txtClienteDoc.setText("");
        actualizarCarritoYTotales(true);
    }

    private void cancelarVenta() {
        if (carrito.isEmpty()) {
            limpiarVentaActual();
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "\u00bfCancelar la venta en curso y vaciar el carrito?",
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
        String resp = JOptionPane.showInputDialog(this,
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

    private void seleccionarAlumnoCliente() {
        if (DatosCompartidos.ALUMNOS.isEmpty()) {
            aviso("No hay alumnos matriculados registrados.");
            return;
        }
        List<Opcion> ops = new ArrayList<>();
        for (Alumno a : DatosCompartidos.ALUMNOS) {
            ops.add(new Opcion(a.getId(), a.getNombreCompleto() + " (ID: " + a.getId()
                    + (a.getDni().isEmpty() ? "" : " \u00b7 DNI: " + a.getDni()) + ")"));
        }
        JComboBox<Opcion> cmb = new JComboBox<>();
        Combos.llenar(cmb, ops, null);
        if (JOptionPane.showConfirmDialog(this, cmb, "Seleccionar alumno para el comprobante",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            Alumno a = DatosCompartidos.buscarAlumno(Combos.clave(cmb));
            if (a != null) {
                txtClienteNombre.setText(a.getNombreCompleto());
                txtClienteDoc.setText(a.getDni());
            }
        }
    }

    // =========================================================================
    // DIÁLOGOS SECUNDARIOS: HISTORIAL / ANULACIÓN Y GESTIÓN DE CATÁLOGO
    // =========================================================================

    private void abrirHistorialVentas() {
        JDialog dlg = new JDialog(this, "Historial de Ventas y Comprobantes", true);
        dlg.setLayout(new BorderLayout(0, 10));

        ModeloSoloLectura mod = new ModeloSoloLectura(
                "Comprobante", "Fecha y hora", "Sede", "Cliente", "Medio Pago", "Total", "Estado", "Acciones");
        JTable tbl = new JTable(mod);
        tbl.setName("tblHistorialPos");
        tbl.setRowHeight(34);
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

        JPanel centro = new JPanel(new BorderLayout());
        centro.setBorder(BorderFactory.createEmptyBorder(10, 12, 4, 12));
        centro.add(Estilo.scroll(tbl, 400), BorderLayout.CENTER);
        dlg.add(centro, BorderLayout.CENTER);

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnExcel = crearBotonContorno("Exportar a Excel", Estilo.AZUL);
        JButton btnCerrar = crearBotonContorno("Cerrar", Estilo.TEXTO);
        btnExcel.addActionListener(e -> ExportadorXlsx.guardar(tbl, dlg, "ventas_pos"));
        btnCerrar.addActionListener(e -> dlg.dispose());
        sur.add(btnExcel);
        sur.add(btnCerrar);
        dlg.add(sur, BorderLayout.SOUTH);

        Estilo.aplicar(dlg.getContentPane());
        Estilo.anchos(tbl, 115, 125, 105, 175, 100, 95, 95, 95);
        tbl.getColumnModel().getColumn(6).setCellRenderer(new Insignia());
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
                new ComprobantePagoDialog(dlg, v).setVisible(true);
            } else if (ic == CeldaAcciones.Icono.BLOQUEAR) {
                if (JOptionPane.showConfirmDialog(dlg,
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
        dlg.setSize(960, 560);
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private void abrirGestorCatalogo() {
        JDialog dlg = new JDialog(this, "Cat\u00e1logo de Productos y Stock (POS)", true);
        dlg.setLayout(new BorderLayout(0, 10));

        final int[] editId = {-1};
        Campo txtCod = new Campo().longitud(12);
        Campo txtNom = new Campo().longitud(60);
        JComboBox<String> cmbCat = new JComboBox<>(CATEGORIAS);
        Campo txtPrecio = new Campo("0.00").decimal();
        Campo txtCosto = new Campo("0.00").decimal();
        Campo txtStock = new Campo("20").digitos(5);
        JComboBox<String> cmbEst = new JComboBox<>(new String[]{"Activo", "Inactivo"});
        JButton btnSave = crearBotonRelleno("Guardar producto", Estilo.VERDE);
        JButton btnNew = crearBotonContorno("Nuevo", Estilo.TEXTO);

        JPanel form = new JPanel(new GridLayout(2, 4, 8, 6));
        form.setBorder(BorderFactory.createEmptyBorder(10, 12, 4, 12));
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
        dlg.add(form, BorderLayout.NORTH);

        ModeloSoloLectura mod = new ModeloSoloLectura(
                "C\u00f3digo", "Producto", "Categor\u00eda", "Precio Venta", "Costo Unit.", "Stock", "Estado", "Acciones");
        JTable tbl = new JTable(mod);
        tbl.setName("tblCatalogoPos");
        tbl.setRowHeight(32);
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

        JPanel centro = new JPanel(new BorderLayout());
        centro.setBorder(BorderFactory.createEmptyBorder(4, 12, 8, 12));
        centro.add(Estilo.scroll(tbl, 300), BorderLayout.CENTER);
        dlg.add(centro, BorderLayout.CENTER);

        Estilo.aplicar(dlg.getContentPane());
        Estilo.anchos(tbl, 85, 200, 150, 95, 95, 65, 90, 65);
        tbl.getColumnModel().getColumn(6).setCellRenderer(new Insignia());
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
        dlg.setSize(920, 560);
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
        l.setForeground(Estilo.MUTED);
        p.add(l, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private static JButton crearBotonRelleno(String texto, Color fondo) {
        JButton b = new JButton(texto);
        b.setOpaque(true);
        b.setBackground(fondo);
        b.setForeground(Color.WHITE);
        return b;
    }

    private static JButton crearBotonContorno(String texto, Color color) {
        JButton b = new JButton(texto);
        b.setOpaque(false);
        b.setBackground(Color.WHITE);
        b.setForeground(color);
        return b;
    }

    private void aviso(String m) {
        JOptionPane.showMessageDialog(this, m, "Punto de Venta", JOptionPane.WARNING_MESSAGE);
    }

    // =========================================================================
    // COMPONENTES VISUALES POS (TARJETAS DE CATEGORÍA, PRODUCTO, PAGO Y -/+)
    // =========================================================================

    private class TarjetaCategoria extends JPanel {
        private final String categoria;
        private boolean hover;

        TarjetaCategoria(String categoria) {
            this.categoria = categoria;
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
                    categoriaActiva = categoria;
                    txtBuscar.setText("");
                    for (TarjetaCategoria t : tarjetasCat) {
                        t.repaint();
                    }
                    renderizarProductos();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            boolean act = categoria.equals(categoriaActiva);
            g2.setColor(act ? Estilo.VERDE : (hover ? Estilo.VERDE_CLARO : Estilo.FONDO));
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            g2.setColor(act ? Estilo.VERDE_OSC : Estilo.BORDE);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);

            Color fg = act ? Color.WHITE : Estilo.VERDE_OSC;
            dibujarIconoCategoria(g2, categoria, getWidth() / 2, 23, fg);

            g2.setFont(Estilo.negrita(12));
            g2.setColor(act ? Color.WHITE : Estilo.TEXTO);
            String label = Producto.CAT_IMPLEMENTOS.equals(categoria) ? "Implementos" : categoria;
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(label, (getWidth() - fm.stringWidth(label)) / 2, getHeight() - 12);
            g2.dispose();
        }
    }

    private class TarjetaProducto extends JPanel {
        private final Producto prod;
        private boolean hover;

        TarjetaProducto(Producto prod) {
            this.prod = prod;
            setOpaque(false);
            setPreferredSize(new Dimension(145, 134));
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
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            boolean enCar = estaEnCarrito(prod.getId());
            int w = getWidth();
            int h = getHeight();

            g2.setColor(hover ? Estilo.VERDE_CLARO : Color.WHITE);
            g2.fillRoundRect(1, 1, w - 3, h - 3, 14, 14);
            g2.setColor(enCar ? Estilo.VERDE : Estilo.BORDE);
            g2.setStroke(new BasicStroke(enCar ? 2f : 1f));
            g2.drawRoundRect(1, 1, w - 3, h - 3, 14, 14);

            // Check verde si ya está en carrito
            if (enCar) {
                g2.setColor(Estilo.VERDE);
                g2.fillOval(w - 24, 8, 17, 17);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(w - 20, 17, w - 17, 20);
                g2.drawLine(w - 17, 20, w - 11, 13);
            }

            // Ilustración vectorial según categoría
            g2.setColor(new Color(0xEFF6F1));
            g2.fillRoundRect(w / 2 - 26, 12, 52, 46, 12, 12);
            dibujarIconoCategoria(g2, prod.getCategoria(), w / 2, 35, Estilo.VERDE);

            // Nombre del producto
            g2.setFont(Estilo.negrita(12));
            g2.setColor(Estilo.TEXTO);
            String nom = prod.getNombre().length() > 19 ? prod.getNombre().substring(0, 18) + "\u2026" : prod.getNombre();
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(nom, (w - fm.stringWidth(nom)) / 2, 78);

            // Precio
            g2.setFont(Estilo.negrita(14));
            g2.setColor(Estilo.VERDE_OSC);
            String precio = Formato.dinero(prod.getPrecioVenta());
            FontMetrics fmP = g2.getFontMetrics();
            g2.drawString(precio, (w - fmP.stringWidth(precio)) / 2, 100);

            // Stock / Código
            g2.setFont(Estilo.normal(10.5f));
            g2.setColor(Estilo.MUTED);
            String sub = Producto.CAT_SERVICIOS.equals(prod.getCategoria())
                    ? prod.getCodigo()
                    : prod.getCodigo() + " \u00b7 Stock: " + prod.getStock();
            FontMetrics fmS = g2.getFontMetrics();
            g2.drawString(sub, (w - fmS.stringWidth(sub)) / 2, 118);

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
                    actualizarCarritoYTotales(true);
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            boolean act = medio.equals(medioPagoActivo);
            int w = getWidth();
            int h = getHeight();

            g2.setColor(act ? Estilo.VERDE_CLARO : (hover ? Estilo.FONDO : Color.WHITE));
            g2.fillRoundRect(1, 1, w - 3, h - 3, 12, 12);
            g2.setColor(act ? Estilo.VERDE : Estilo.BORDE);
            g2.setStroke(new BasicStroke(act ? 2f : 1f));
            g2.drawRoundRect(1, 1, w - 3, h - 3, 12, 12);

            if (act) {
                g2.setColor(Estilo.VERDE);
                g2.fillOval(w - 20, 6, 14, 14);
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawLine(w - 17, 13, w - 14, 16);
                g2.drawLine(w - 14, 16, w - 9, 10);
            }

            dibujarIconoPago(g2, medio, w / 2, 34, act ? Estilo.VERDE : Estilo.TEXTO);

            g2.setFont(Estilo.negrita(11.5f));
            g2.setColor(act ? Estilo.VERDE_OSC : Estilo.TEXTO);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(medio, (w - fm.stringWidth(medio)) / 2, h - 14);
            g2.dispose();
        }
    }

    private static class CeldaCantidadRenderer extends JComponent implements TableCellRenderer {
        private int cant = 1;
        private Color fondo = Color.WHITE;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object val, boolean sel, boolean foco, int fila, int col) {
            cant = val instanceof Number ? ((Number) val).intValue() : Formato.entero(String.valueOf(val));
            fondo = sel ? t.getSelectionBackground() : (fila % 2 == 0 ? Color.WHITE : Estilo.CEBRA);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fondo);
            g2.fillRect(0, 0, getWidth(), getHeight());

            int w = getWidth();
            int h = getHeight();
            int bw = 24;
            int bh = 24;
            int y = (h - bh) / 2;
            int xMenos = Math.max(6, w / 2 - 42);
            int xMas = Math.min(w - bw - 6, w / 2 + 18);

            // Botón -
            g2.setColor(Estilo.FONDO);
            g2.fillRoundRect(xMenos, y, bw, bh, 8, 8);
            g2.setColor(Estilo.BORDE_CAMPO);
            g2.drawRoundRect(xMenos, y, bw, bh, 8, 8);
            g2.setColor(Estilo.TEXTO);
            g2.setFont(Estilo.negrita(14));
            g2.drawString("\u2212", xMenos + 7, y + 17);

            // Número centrado
            String s = String.valueOf(cant);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(s, (w - fm.stringWidth(s)) / 2, y + 17);

            // Botón +
            g2.setColor(Estilo.VERDE_CLARO);
            g2.fillRoundRect(xMas, y, bw, bh, 8, 8);
            g2.setColor(Estilo.VERDE);
            g2.drawRoundRect(xMas, y, bw, bh, 8, 8);
            g2.setColor(Estilo.VERDE_OSC);
            g2.drawString("+", xMas + 7, y + 17);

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