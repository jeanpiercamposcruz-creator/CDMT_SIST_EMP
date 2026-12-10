package com.cdtm.erp.view;

import com.cdtm.erp.util.*;
import com.cdtm.erp.service.DatosCompartidos;
import com.cdtm.erp.model.Alumno;
import com.cdtm.erp.model.Deporte;
import com.cdtm.erp.model.Sede;

/**
 * Directorio de alumnos con búsqueda en tiempo real, filtros y resumen de datos pendientes.
 *
 * <p>Formulario de NetBeans (JFrame Form): el árbol de componentes y su diseño viven en
 * {@code RegistroAlumnos.form} y se ven en la pestaña <b>Design</b>; el bloque {@code initComponents()}
 * de abajo es el código generado a partir de ese diseño y no se edita a mano. Lo escrito a mano (filtros,
 * consultas y acciones) queda fuera del bloque generado.
 *
 * <p>Diseño Bento cálido (ver {@link Tema}): lienzo marfil {@code #F3F0E8}, tarjetas {@code #FAF9F5} redondeadas
 * (arc 20) con borde {@code #E2DDD2}, filtros con inputs redondeados, tabla aireada con encabezado esmeralda y
 * cápsulas de estado en Estado, Datos y Pago.
 */
public class RegistroAlumnos extends javax.swing.JFrame {

    private ModeloSoloLectura modelo;
    private final java.util.List<Alumno> visibles = new java.util.ArrayList<>();

    public RegistroAlumnos() {
        initComponents();
        // Detalles que el diseñador no puede representar (iconos SVG generados y propiedades de cliente).
        lblTitulo.setIcon(Tema.icono("directorio", 26, Tema.VERDE));
        lblSeccion.setIcon(Tema.marcaSeccion(Tema.DORADO));
        lblSeccion.putClientProperty("tema.fuente", Estilo.negrita(15f));
        btnCarnetQr.putClientProperty("cdtm.pildora", Boolean.TRUE);
        btnCarnetQr.setPreferredSize(new java.awt.Dimension(btnCarnetQr.getPreferredSize().width + 6, 30));
        setLocationRelativeTo(null);

        modelo = new ModeloSoloLectura("Código", "Alumno", "DNI", "Sede", "Deporte", "Cat.", "Edad", "Estado", "Datos", "Pago");
        tblAlumnos.setModel(modelo);
        Marco.instalar(this, btnMenu, btnSalir, lblLogo, lblUsuario, this::refrescar);
        // Marco.instalar aplica el estilo antiguo a todo el árbol: aquí se impone la paleta cálida.
        Tema.pulir(getContentPane());
        Tema.tabla(tblAlumnos, 40);
        Estilo.anchos(tblAlumnos, 80, 190, 90, 110, 80, 80, 50, 110, 250, 165);
        for (int col : new int[] {7, 8, 9}) {
            tblAlumnos.getColumnModel().getColumn(col).setCellRenderer(new Tema.InsigniaCelda());
        }
        java.util.List<Opcion> estados = new java.util.ArrayList<>();
        estados.add(new Opcion("", "Todos"));
        estados.add(new Opcion("Activo", "Activo"));
        estados.add(new Opcion("Inactivo", "Inactivo"));
        estados.add(new Opcion("Incompleto", "Incompleto"));
        Combos.llenar(cmbEstado, estados, "");
        java.util.List<Opcion> pagos = new java.util.ArrayList<>();
        pagos.add(new Opcion("", "Todos"));
        pagos.add(new Opcion("AlDia", "Al día"));
        pagos.add(new Opcion("Moroso", "Moroso"));
        Combos.llenar(cmbPago, pagos, "");
        java.awt.event.ActionListener alFiltrar = e -> filtrar();
        for (javax.swing.JComboBox<Opcion> c : java.util.Arrays.asList(cmbSede, cmbDeporte, cmbCategoria, cmbEstado, cmbPago)) {
            c.addActionListener(alFiltrar);
        }
        txtBuscar.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                filtrar();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                filtrar();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                filtrar();
            }
        });
        tblAlumnos.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    abrirSeleccionado();
                }
            }
        });
        filtrar();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        fondo = new javax.swing.JPanel();
        pnlCabecera = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        pnlCabeceraDer = new javax.swing.JPanel();
        lblUsuario = new javax.swing.JLabel();
        btnMenu = new javax.swing.JButton();
        btnSalir = new javax.swing.JButton();
        pnlContenido = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        pnlTarjetas = new javax.swing.JPanel();
        pnlTarjetaFiltros = new com.cdtm.erp.util.Tema.Tarjeta();
        lblEtBuscar = new javax.swing.JLabel();
        lblEtSede = new javax.swing.JLabel();
        lblEtDeporte = new javax.swing.JLabel();
        lblEtCategoria = new javax.swing.JLabel();
        lblEtEstado = new javax.swing.JLabel();
        lblEtPago = new javax.swing.JLabel();
        txtBuscar = new javax.swing.JTextField();
        cmbSede = new javax.swing.JComboBox<>();
        cmbDeporte = new javax.swing.JComboBox<>();
        cmbCategoria = new javax.swing.JComboBox<>();
        cmbEstado = new javax.swing.JComboBox<>();
        cmbPago = new javax.swing.JComboBox<>();
        pnlBotonesFiltro = new javax.swing.JPanel();
        btnNueva = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        lblNegAlerta = new com.cdtm.erp.util.Tema.PildoraLabel();
        pnlTarjetaTabla = new com.cdtm.erp.util.Tema.Tarjeta();
        pnlBarraSeccion = new javax.swing.JPanel();
        lblSeccion = new javax.swing.JLabel();
        lblNegConteo = new com.cdtm.erp.util.Tema.PildoraLabel();
        scrAlumnos = new javax.swing.JScrollPane();
        tblAlumnos = new javax.swing.JTable();
        pnlPie = new javax.swing.JPanel();
        btnAbrir = new javax.swing.JButton();
        btnFicha = new javax.swing.JButton();
        btnCarnetQr = new javax.swing.JButton();
        btnCopiar = new javax.swing.JButton();
        btnCsv = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        setTitle("ERP · Consorcio Deportivo Madrid Trujillo — Directorio de Alumnos");
        setMinimumSize(new java.awt.Dimension(1100, 680));

        fondo.setBackground(new java.awt.Color(243, 240, 232));
        fondo.setName("fondo"); // NOI18N
        fondo.setPreferredSize(new java.awt.Dimension(1220, 712));
        fondo.setLayout(new java.awt.BorderLayout());

        pnlCabecera.setBackground(new java.awt.Color(250, 249, 245));
        pnlCabecera.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 2, 0, new java.awt.Color(221, 194, 136)), javax.swing.BorderFactory.createEmptyBorder(8, 18, 8, 18)));
        pnlCabecera.setName("pnlCabeceraTema"); // NOI18N
        pnlCabecera.setLayout(new java.awt.BorderLayout(12, 0));

        lblLogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/logo_cabecera.png"))); // NOI18N
        lblLogo.setName("lblLogo"); // NOI18N
        pnlCabecera.add(lblLogo, java.awt.BorderLayout.WEST);

        pnlCabeceraDer.setOpaque(false);
        pnlCabeceraDer.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 4));

        lblUsuario.setForeground(new java.awt.Color(107, 111, 99));
        lblUsuario.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblUsuario.setText("usuario · ADM");
        pnlCabeceraDer.add(lblUsuario);

        btnMenu.setBackground(new java.awt.Color(250, 249, 245));
        btnMenu.setForeground(new java.awt.Color(27, 101, 53));
        btnMenu.setText("← Menú");
        btnMenu.setName("btnMenu"); // NOI18N
        btnMenu.setOpaque(false);
        pnlCabeceraDer.add(btnMenu);

        btnSalir.setBackground(new java.awt.Color(250, 249, 245));
        btnSalir.setForeground(new java.awt.Color(27, 101, 53));
        btnSalir.setText("Salir");
        btnSalir.setName("btnSalir"); // NOI18N
        btnSalir.setOpaque(false);
        pnlCabeceraDer.add(btnSalir);

        pnlCabecera.add(pnlCabeceraDer, java.awt.BorderLayout.EAST);

        fondo.add(pnlCabecera, java.awt.BorderLayout.NORTH);

        pnlContenido.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 22, 20, 22));
        pnlContenido.setName("pnlContenido"); // NOI18N
        pnlContenido.setOpaque(false);
        pnlContenido.setLayout(new java.awt.BorderLayout(0, 14));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(31, 42, 34));
        lblTitulo.setText("Directorio de Alumnos");
        lblTitulo.setIconTextGap(12);
        lblTitulo.setName("lblTituloTema"); // NOI18N
        pnlContenido.add(lblTitulo, java.awt.BorderLayout.NORTH);

        pnlTarjetas.setOpaque(false);
        pnlTarjetas.setLayout(new java.awt.BorderLayout(0, 16));

        pnlTarjetaFiltros.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 16, 18));
        pnlTarjetaFiltros.setLayout(new java.awt.GridBagLayout());

        lblEtBuscar.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtBuscar.setForeground(new java.awt.Color(107, 111, 99));
        lblEtBuscar.setText("Buscar por nombre, DNI o código");
        lblEtBuscar.setName("lblEtTema"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 2.6;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 12);
        pnlTarjetaFiltros.add(lblEtBuscar, gridBagConstraints);

        lblEtSede.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtSede.setForeground(new java.awt.Color(107, 111, 99));
        lblEtSede.setText("Sede");
        lblEtSede.setName("lblEtTema"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.3;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 12);
        pnlTarjetaFiltros.add(lblEtSede, gridBagConstraints);

        lblEtDeporte.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtDeporte.setForeground(new java.awt.Color(107, 111, 99));
        lblEtDeporte.setText("Deporte");
        lblEtDeporte.setName("lblEtTema"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.1;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 12);
        pnlTarjetaFiltros.add(lblEtDeporte, gridBagConstraints);

        lblEtCategoria.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtCategoria.setForeground(new java.awt.Color(107, 111, 99));
        lblEtCategoria.setText("Categoría");
        lblEtCategoria.setName("lblEtTema"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 0.9;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 12);
        pnlTarjetaFiltros.add(lblEtCategoria, gridBagConstraints);

        lblEtEstado.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtEstado.setForeground(new java.awt.Color(107, 111, 99));
        lblEtEstado.setText("Estado");
        lblEtEstado.setName("lblEtTema"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 4;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 0.9;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 12);
        pnlTarjetaFiltros.add(lblEtEstado, gridBagConstraints);

        lblEtPago.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtPago.setForeground(new java.awt.Color(107, 111, 99));
        lblEtPago.setText("Pago");
        lblEtPago.setName("lblEtTema"); // NOI18N
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 5;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 0.9;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 4, 0);
        pnlTarjetaFiltros.add(lblEtPago, gridBagConstraints);

        txtBuscar.setToolTipText("Busca por nombre, DNI o código mientras escribes");
        txtBuscar.setName("txtBuscar"); // NOI18N
        txtBuscar.setPreferredSize(new java.awt.Dimension(60, 36));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 2.6;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 12);
        pnlTarjetaFiltros.add(txtBuscar, gridBagConstraints);

        cmbSede.setName("cmbSede"); // NOI18N
        cmbSede.setPreferredSize(new java.awt.Dimension(60, 36));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.3;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 12);
        pnlTarjetaFiltros.add(cmbSede, gridBagConstraints);

        cmbDeporte.setName("cmbDeporte"); // NOI18N
        cmbDeporte.setPreferredSize(new java.awt.Dimension(60, 36));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.1;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 12);
        pnlTarjetaFiltros.add(cmbDeporte, gridBagConstraints);

        cmbCategoria.setName("cmbCategoria"); // NOI18N
        cmbCategoria.setPreferredSize(new java.awt.Dimension(60, 36));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 0.9;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 12);
        pnlTarjetaFiltros.add(cmbCategoria, gridBagConstraints);

        cmbEstado.setName("cmbEstado"); // NOI18N
        cmbEstado.setPreferredSize(new java.awt.Dimension(60, 36));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 4;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 0.9;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 0, 12);
        pnlTarjetaFiltros.add(cmbEstado, gridBagConstraints);

        cmbPago.setName("cmbPago"); // NOI18N
        cmbPago.setPreferredSize(new java.awt.Dimension(60, 36));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 5;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 0.9;
        pnlTarjetaFiltros.add(cmbPago, gridBagConstraints);

        pnlBotonesFiltro.setOpaque(false);
        pnlBotonesFiltro.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

        btnNueva.setBackground(new java.awt.Color(27, 101, 53));
        btnNueva.setForeground(new java.awt.Color(255, 255, 255));
        btnNueva.setText("+ Nueva matrícula");
        btnNueva.setName("btnNueva"); // NOI18N
        btnNueva.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevaActionPerformed(evt);
            }
        });
        pnlBotonesFiltro.add(btnNueva);

        btnLimpiar.setBackground(new java.awt.Color(250, 249, 245));
        btnLimpiar.setForeground(new java.awt.Color(27, 101, 53));
        btnLimpiar.setText("Limpiar filtros");
        btnLimpiar.setName("btnLimpiar"); // NOI18N
        btnLimpiar.setOpaque(false);
        btnLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarActionPerformed(evt);
            }
        });
        pnlBotonesFiltro.add(btnLimpiar);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.WEST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(14, 0, 0, 0);
        pnlTarjetaFiltros.add(pnlBotonesFiltro, gridBagConstraints);

        lblNegAlerta.setText(" ");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 3;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.EAST;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.insets = new java.awt.Insets(14, 0, 0, 0);
        pnlTarjetaFiltros.add(lblNegAlerta, gridBagConstraints);

        pnlTarjetas.add(pnlTarjetaFiltros, java.awt.BorderLayout.NORTH);

        pnlTarjetaTabla.setLayout(new java.awt.BorderLayout(0, 12));

        pnlBarraSeccion.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 10, 0));
        pnlBarraSeccion.setOpaque(false);
        pnlBarraSeccion.setLayout(new java.awt.BorderLayout(10, 0));

        lblSeccion.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblSeccion.setForeground(new java.awt.Color(31, 42, 34));
        lblSeccion.setText("Alumnos registrados");
        lblSeccion.setIconTextGap(10);
        lblSeccion.setName("lblNegSeccion"); // NOI18N
        pnlBarraSeccion.add(lblSeccion, java.awt.BorderLayout.WEST);

        lblNegConteo.setText("0 alumnos");
        pnlBarraSeccion.add(lblNegConteo, java.awt.BorderLayout.EAST);

        pnlTarjetaTabla.add(pnlBarraSeccion, java.awt.BorderLayout.NORTH);

        tblAlumnos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Código", "Alumno", "DNI", "Sede", "Deporte", "Cat.", "Edad", "Estado", "Datos", "Pago"
            }
        ));
        tblAlumnos.setName("tblAlumnos"); // NOI18N
        scrAlumnos.setViewportView(tblAlumnos);

        pnlTarjetaTabla.add(scrAlumnos, java.awt.BorderLayout.CENTER);

        pnlPie.setOpaque(false);
        pnlPie.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));

        btnAbrir.setBackground(new java.awt.Color(27, 101, 53));
        btnAbrir.setForeground(new java.awt.Color(255, 255, 255));
        btnAbrir.setText("Abrir ficha");
        btnAbrir.setName("btnAbrir"); // NOI18N
        btnAbrir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAbrirActionPerformed(evt);
            }
        });
        pnlPie.add(btnAbrir);

        btnFicha.setBackground(new java.awt.Color(250, 249, 245));
        btnFicha.setForeground(new java.awt.Color(27, 101, 53));
        btnFicha.setText("Ficha PDF");
        btnFicha.setToolTipText("Ficha de Matrícula en PDF del alumno seleccionado");
        btnFicha.setName("btnFicha"); // NOI18N
        btnFicha.setOpaque(false);
        btnFicha.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFichaActionPerformed(evt);
            }
        });
        pnlPie.add(btnFicha);

        btnCarnetQr.setBackground(new java.awt.Color(250, 249, 245));
        btnCarnetQr.setForeground(new java.awt.Color(27, 101, 53));
        btnCarnetQr.setText("Generar carnet");
        btnCarnetQr.setToolTipText("Carnet digital con código QR: abrir, imprimir o enviar al apoderado");
        btnCarnetQr.setMargin(new java.awt.Insets(2, 14, 2, 14));
        btnCarnetQr.setName("btnCarnetQr"); // NOI18N
        btnCarnetQr.setOpaque(false);
        btnCarnetQr.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCarnetQrActionPerformed(evt);
            }
        });
        pnlPie.add(btnCarnetQr);

        btnCopiar.setBackground(new java.awt.Color(250, 249, 245));
        btnCopiar.setForeground(new java.awt.Color(143, 106, 28));
        btnCopiar.setText("Copiar para Excel");
        btnCopiar.setName("btnCopiar"); // NOI18N
        btnCopiar.setOpaque(false);
        btnCopiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCopiarActionPerformed(evt);
            }
        });
        pnlPie.add(btnCopiar);

        btnCsv.setBackground(new java.awt.Color(250, 249, 245));
        btnCsv.setForeground(new java.awt.Color(143, 106, 28));
        btnCsv.setText("Exportar CSV");
        btnCsv.setName("btnCsv"); // NOI18N
        btnCsv.setOpaque(false);
        btnCsv.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCsvActionPerformed(evt);
            }
        });
        pnlPie.add(btnCsv);

        pnlTarjetaTabla.add(pnlPie, java.awt.BorderLayout.SOUTH);

        pnlTarjetas.add(pnlTarjetaTabla, java.awt.BorderLayout.CENTER);

        pnlContenido.add(pnlTarjetas, java.awt.BorderLayout.CENTER);

        fondo.add(pnlContenido, java.awt.BorderLayout.CENTER);

        getContentPane().add(fondo, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnSalirActionPerformed(java.awt.event.ActionEvent evt) {
        Ventanas.cerrarSesion();
    }

    private void btnMenuActionPerformed(java.awt.event.ActionEvent evt) {
        Ventanas.volverAlMenu(this);
    }

    private void btnNuevaActionPerformed(java.awt.event.ActionEvent evt) {
        Ventanas.abrirModulo("mat");
    }

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {
        txtBuscar.setText("");
        for (javax.swing.JComboBox<Opcion> c : java.util.Arrays.asList(cmbSede, cmbDeporte, cmbCategoria, cmbEstado, cmbPago)) {
            c.setSelectedIndex(0);
        }
    }

    private void btnAbrirActionPerformed(java.awt.event.ActionEvent evt) {
        abrirSeleccionado();
    }

    private void btnFichaActionPerformed(java.awt.event.ActionEvent evt) {
        int f = tblAlumnos.getSelectedRow();
        if (f < 0) {
            com.cdtm.erp.ui.ModernDialog.message(this, "Selecciona un alumno de la tabla.", "Directorio",
                    javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        AccionesPdf.ficha(this, visibles.get(tblAlumnos.convertRowIndexToModel(f)));
    }

    private void btnCarnetQrActionPerformed(java.awt.event.ActionEvent evt) {
        int f = tblAlumnos.getSelectedRow();
        if (f < 0) {
            com.cdtm.erp.ui.ModernDialog.message(this, "Selecciona un alumno de la tabla.", "Directorio",
                    javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        CarnetQrDialog.abrir(this, visibles.get(tblAlumnos.convertRowIndexToModel(f)));
    }

    private void btnCopiarActionPerformed(java.awt.event.ActionEvent evt) {
        Exportador.copiar(tblAlumnos, this);
    }

    private void btnCsvActionPerformed(java.awt.event.ActionEvent evt) {
        Exportador.guardarCsv(tblAlumnos, this, "alumnos");
    }


    /** Aplica filtros desde fuera (por ejemplo, al pulsar un indicador del menu). */
    public void aplicarFiltros(String estado, String pago) {
        btnLimpiarActionPerformed(null);
        seleccionar(cmbEstado, estado == null ? "" : estado);
        seleccionar(cmbPago, pago == null ? "" : pago);
        filtrar();
    }

    private static void seleccionar(javax.swing.JComboBox<Opcion> c, String clave) {
        for (int i = 0; i < c.getItemCount(); i++) {
            if (c.getItemAt(i).clave.equals(clave)) {
                c.setSelectedIndex(i);
            }
        }
    }

    private void abrirSeleccionado() {
        int f = tblAlumnos.getSelectedRow();
        if (f < 0) {
            com.cdtm.erp.ui.ModernDialog.message(this, "Selecciona un alumno de la tabla.", "Directorio",
                    javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        Ventanas.abrirMatricula(visibles.get(tblAlumnos.convertRowIndexToModel(f)).getId());
    }

    private void refrescar() {
        if (modelo == null) {
            return;
        }
        java.util.List<Opcion> sedes = new java.util.ArrayList<>();
        sedes.add(new Opcion("", "Todas"));
        for (Sede s : DatosCompartidos.SEDES) {
            sedes.add(new Opcion(s.getId(), s.getNombre()));
        }
        Combos.llenar(cmbSede, sedes, Combos.clave(cmbSede));
        java.util.List<Opcion> deps = new java.util.ArrayList<>();
        deps.add(new Opcion("", "Todos"));
        for (Deporte d : DatosCompartidos.DEPORTES) {
            deps.add(new Opcion(d.getId(), d.getNombre()));
        }
        Combos.llenar(cmbDeporte, deps, Combos.clave(cmbDeporte));
        java.util.List<Opcion> cats = new java.util.ArrayList<>();
        cats.add(new Opcion("", "Todas"));
        for (int y : Categorias.lista()) {
            cats.add(new Opcion(String.valueOf(y), "CAT-" + y));
        }
        Combos.llenar(cmbCategoria, cats, Combos.clave(cmbCategoria));
        filtrar();
    }

    private void filtrar() {
        if (modelo == null) {
            return;
        }
        String q = txtBuscar.getText().trim().toLowerCase();
        String sede = Combos.clave(cmbSede);
        String dep = Combos.clave(cmbDeporte);
        String cat = Combos.clave(cmbCategoria);
        String est = Combos.clave(cmbEstado);
        String pago = Combos.clave(cmbPago);
        visibles.clear();
        java.util.List<Object[]> filas = new java.util.ArrayList<>();
        for (Alumno a : DatosCompartidos.ALUMNOS) {
            String dni = a.getDni() == null ? "" : a.getDni();
            if (!q.isEmpty() && !(a.getNombreCompleto().toLowerCase().contains(q) || dni.contains(q) || a.getId().contains(q))) {
                continue;
            }
            if (!sede.isEmpty() && !sede.equals(a.getSedeId())) {
                continue;
            }
            if (!dep.isEmpty() && !dep.equals(a.getDeporteId())) {
                continue;
            }
            if (!cat.isEmpty() && !cat.equals(String.valueOf(a.getAnioCategoria()))) {
                continue;
            }
            if (est.equals("Incompleto") ? !a.isIncompleto() : (!est.isEmpty() && !est.equals(a.getEstado()))) {
                continue;
            }
            if (pago.equals("Moroso") && !a.isMoroso() || pago.equals("AlDia") && a.isMoroso()) {
                continue;
            }
            visibles.add(a);
            java.util.List<String> faltan = a.getFaltantes();
            filas.add(new Object[]{a.getId(), a.getNombreCompleto(), dni.isEmpty() ? "—" : dni,
                DatosCompartidos.nombreSede(a.getSedeId()), DatosCompartidos.nombreDeporte(a.getDeporteId()),
                "CAT-" + a.getAnioCategoria(), a.getEdad(), a.getEstado(),
                faltan.isEmpty() ? "Completa" : "Falta: " + String.join(", ", faltan),
                a.isMoroso() ? "Moroso " + Formato.dinero(a.getDeuda()) : "Al día"});
        }
        modelo.setFilas(filas);
        lblNegConteo.setText(visibles.size() + (visibles.size() == 1 ? " alumno" : " alumnos"));
        int pend = 0;
        int mor = 0;
        for (Alumno a : DatosCompartidos.ALUMNOS) {
            pend += a.isIncompleto() ? 1 : 0;
            mor += a.isMoroso() ? 1 : 0;
        }
        if (pend == 0 && mor == 0) {
            lblNegAlerta.setEstilo("Todas las fichas están completas y sin deudas", Tema.MENTA, Tema.VERDE);
        } else {
            // coral si hay morosos (lo más urgente); crema si solo hay fichas por completar
            lblNegAlerta.setEstilo("Datos pendientes: " + pend + " ficha(s) incompletas  ·  " + mor + " moroso(s)",
                    mor > 0 ? Tema.CORAL : Tema.CREMA, mor > 0 ? Tema.TEXTO_CORAL : Tema.TEXTO_CREMA);
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAbrir;
    private javax.swing.JButton btnCarnetQr;
    private javax.swing.JButton btnCopiar;
    private javax.swing.JButton btnCsv;
    private javax.swing.JButton btnFicha;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnMenu;
    private javax.swing.JButton btnNueva;
    private javax.swing.JButton btnSalir;
    private javax.swing.JComboBox<com.cdtm.erp.util.Opcion> cmbCategoria;
    private javax.swing.JComboBox<com.cdtm.erp.util.Opcion> cmbDeporte;
    private javax.swing.JComboBox<com.cdtm.erp.util.Opcion> cmbEstado;
    private javax.swing.JComboBox<com.cdtm.erp.util.Opcion> cmbPago;
    private javax.swing.JComboBox<com.cdtm.erp.util.Opcion> cmbSede;
    private javax.swing.JPanel fondo;
    private javax.swing.JLabel lblEtBuscar;
    private javax.swing.JLabel lblEtCategoria;
    private javax.swing.JLabel lblEtDeporte;
    private javax.swing.JLabel lblEtEstado;
    private javax.swing.JLabel lblEtPago;
    private javax.swing.JLabel lblEtSede;
    private javax.swing.JLabel lblLogo;
    private com.cdtm.erp.util.Tema.PildoraLabel lblNegAlerta;
    private com.cdtm.erp.util.Tema.PildoraLabel lblNegConteo;
    private javax.swing.JLabel lblSeccion;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblUsuario;
    private javax.swing.JPanel pnlBarraSeccion;
    private javax.swing.JPanel pnlBotonesFiltro;
    private javax.swing.JPanel pnlCabecera;
    private javax.swing.JPanel pnlCabeceraDer;
    private javax.swing.JPanel pnlContenido;
    private javax.swing.JPanel pnlPie;
    private javax.swing.JPanel pnlTarjetas;
    private com.cdtm.erp.util.Tema.Tarjeta pnlTarjetaFiltros;
    private com.cdtm.erp.util.Tema.Tarjeta pnlTarjetaTabla;
    private javax.swing.JScrollPane scrAlumnos;
    private javax.swing.JTable tblAlumnos;
    private javax.swing.JTextField txtBuscar;
    // End of variables declaration//GEN-END:variables
}
