package com.cdtm.erp.view;

import com.cdtm.erp.util.*;
import com.cdtm.erp.service.DatosCompartidos;
import com.cdtm.erp.model.Alumno;
import com.cdtm.erp.model.Deporte;
import com.cdtm.erp.model.Sede;

/**
 * Listado de alumnos con búsqueda en tiempo real, filtros y resumen de datos pendientes.
 *
 * Formulario NetBeans (JFrame Form): diseño en la pestaña Design ({@code RegistroAlumnos.form}) y lógica en la pestaña Source.
 */
public class RegistroAlumnos extends javax.swing.JFrame {

    private ModeloSoloLectura modelo;
    private final java.util.List<Alumno> visibles = new java.util.ArrayList<>();

    public RegistroAlumnos() {
        initComponents();
        modelo = new ModeloSoloLectura("Código", "Alumno", "DNI", "Sede", "Deporte", "Cat.", "Edad", "Estado", "Datos", "Pago");
        tblAlumnos.setModel(modelo);
        Marco.instalar(this, btnMenu, btnSalir, lblLogo, lblUsuario, this::refrescar);
        Estilo.anchos(tblAlumnos, 70, 180, 90, 100, 80, 90, 50, 70, 240, 130);
        tblAlumnos.setDefaultRenderer(Object.class, new Pintor());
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

        fondo = new com.cdtm.erp.util.FondoDegradado();
        pnlCabecera = new javax.swing.JPanel();
        lblLogo = new javax.swing.JLabel();
        btnSalir = new javax.swing.JButton();
        btnMenu = new javax.swing.JButton();
        lblUsuario = new javax.swing.JLabel();
        pnlContenido = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        pnlTarjetaFiltros = new javax.swing.JPanel();
        lblEtBuscar = new javax.swing.JLabel();
        txtBuscar = new javax.swing.JTextField();
        lblEtSede = new javax.swing.JLabel();
        cmbSede = new javax.swing.JComboBox<>();
        lblEtDeporte = new javax.swing.JLabel();
        cmbDeporte = new javax.swing.JComboBox<>();
        lblEtCategoria = new javax.swing.JLabel();
        cmbCategoria = new javax.swing.JComboBox<>();
        lblEtEstado = new javax.swing.JLabel();
        cmbEstado = new javax.swing.JComboBox<>();
        lblEtPago = new javax.swing.JLabel();
        cmbPago = new javax.swing.JComboBox<>();
        btnNueva = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        lblNegAlerta = new javax.swing.JLabel();
        pnlTarjetaTabla = new javax.swing.JPanel();
        scrAlumnos = new javax.swing.JScrollPane();
        tblAlumnos = new javax.swing.JTable();
        btnAbrir = new javax.swing.JButton();
        btnCopiar = new javax.swing.JButton();
        btnCsv = new javax.swing.JButton();
        lblNegConteo = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        setTitle("ERP · Consorcio Deportivo Madrid Trujillo — Directorio de Alumnos");
        setMinimumSize(new java.awt.Dimension(1100, 680));

        fondo.setName("fondo"); // NOI18N
        fondo.setBackground(new java.awt.Color(11, 61, 42));
        javax.swing.GroupLayout fondoLayout = new javax.swing.GroupLayout(fondo);
        fondo.setLayout(fondoLayout);
        fondoLayout.setHorizontalGroup(
            fondoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(fondoLayout.createSequentialGroup().addComponent(pnlCabecera, javax.swing.GroupLayout.DEFAULT_SIZE, 1220, Short.MAX_VALUE))
            .addGroup(fondoLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(pnlContenido, javax.swing.GroupLayout.PREFERRED_SIZE, 1140, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(0, 0, Short.MAX_VALUE))
        );
        fondoLayout.setVerticalGroup(
            fondoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(fondoLayout.createSequentialGroup().addComponent(pnlCabecera, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(fondoLayout.createSequentialGroup().addGap(72, 72, 72).addComponent(pnlContenido, javax.swing.GroupLayout.DEFAULT_SIZE, 640, Short.MAX_VALUE))
        );

        pnlCabecera.setName("pnlCabecera"); // NOI18N
        pnlCabecera.setBackground(new java.awt.Color(255, 255, 255));
        javax.swing.GroupLayout pnlCabeceraLayout = new javax.swing.GroupLayout(pnlCabecera);
        pnlCabecera.setLayout(pnlCabeceraLayout);
        pnlCabeceraLayout.setHorizontalGroup(
            pnlCabeceraLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCabeceraLayout.createSequentialGroup().addGap(18, 18, 18).addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlCabeceraLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(btnSalir, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(18, 18, 18))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlCabeceraLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(btnMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 104, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(116, 116, 116))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlCabeceraLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(lblUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(234, 234, 234))
        );
        pnlCabeceraLayout.setVerticalGroup(
            pnlCabeceraLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlCabeceraLayout.createSequentialGroup().addGap(12, 12, 12).addComponent(lblLogo, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlCabeceraLayout.createSequentialGroup().addGap(18, 18, 18).addComponent(btnSalir, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlCabeceraLayout.createSequentialGroup().addGap(18, 18, 18).addComponent(btnMenu, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlCabeceraLayout.createSequentialGroup().addGap(26, 26, 26).addComponent(lblUsuario, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        lblLogo.setName("lblLogo"); // NOI18N
        lblLogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/logo_cabecera.png")));

        btnSalir.setName("btnSalir"); // NOI18N
        btnSalir.setText("Salir");
        btnSalir.setForeground(new java.awt.Color(20, 99, 63));
        btnSalir.setOpaque(false);
        btnSalir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSalirActionPerformed(evt);
            }
        });

        btnMenu.setName("btnMenu"); // NOI18N
        btnMenu.setText("← Menú");
        btnMenu.setForeground(new java.awt.Color(20, 99, 63));
        btnMenu.setOpaque(false);
        btnMenu.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnMenuActionPerformed(evt);
            }
        });

        lblUsuario.setName("lblUsuario"); // NOI18N
        lblUsuario.setText("usuario · ADM");
        lblUsuario.setForeground(new java.awt.Color(98, 112, 95));
        lblUsuario.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        pnlContenido.setName("pnlContenido"); // NOI18N
        pnlContenido.setOpaque(false);
        javax.swing.GroupLayout pnlContenidoLayout = new javax.swing.GroupLayout(pnlContenido);
        pnlContenido.setLayout(pnlContenidoLayout);
        pnlContenidoLayout.setHorizontalGroup(
            pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlContenidoLayout.createSequentialGroup().addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 800, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addComponent(pnlTarjetaFiltros, javax.swing.GroupLayout.DEFAULT_SIZE, 1140, Short.MAX_VALUE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addComponent(pnlTarjetaTabla, javax.swing.GroupLayout.DEFAULT_SIZE, 1140, Short.MAX_VALUE))
        );
        pnlContenidoLayout.setVerticalGroup(
            pnlContenidoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(6, 6, 6).addComponent(lblTitulo, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(52, 52, 52).addComponent(pnlTarjetaFiltros, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlContenidoLayout.createSequentialGroup().addGap(188, 188, 188).addComponent(pnlTarjetaTabla, javax.swing.GroupLayout.DEFAULT_SIZE, 452, Short.MAX_VALUE))
        );

        lblTitulo.setName("lblTitulo"); // NOI18N
        lblTitulo.setText("Directorio de Alumnos");
        lblTitulo.setForeground(new java.awt.Color(255, 255, 255));
        lblTitulo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/mini_dir.png")));
        lblTitulo.setIconTextGap(12);

        pnlTarjetaFiltros.setName("pnlTarjetaFiltros"); // NOI18N
        pnlTarjetaFiltros.setBackground(new java.awt.Color(255, 255, 255));
        javax.swing.GroupLayout pnlTarjetaFiltrosLayout = new javax.swing.GroupLayout(pnlTarjetaFiltros);
        pnlTarjetaFiltros.setLayout(pnlTarjetaFiltrosLayout);
        pnlTarjetaFiltrosLayout.setHorizontalGroup(
            pnlTarjetaFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaFiltrosLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(lblEtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 360, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFiltrosLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 360, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFiltrosLayout.createSequentialGroup().addGap(396, 396, 396).addComponent(lblEtSede, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFiltrosLayout.createSequentialGroup().addGap(396, 396, 396).addComponent(cmbSede, javax.swing.GroupLayout.PREFERRED_SIZE, 170, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFiltrosLayout.createSequentialGroup().addGap(582, 582, 582).addComponent(lblEtDeporte, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFiltrosLayout.createSequentialGroup().addGap(582, 582, 582).addComponent(cmbDeporte, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFiltrosLayout.createSequentialGroup().addGap(748, 748, 748).addComponent(lblEtCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFiltrosLayout.createSequentialGroup().addGap(748, 748, 748).addComponent(cmbCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFiltrosLayout.createSequentialGroup().addGap(894, 894, 894).addComponent(lblEtEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFiltrosLayout.createSequentialGroup().addGap(894, 894, 894).addComponent(cmbEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFiltrosLayout.createSequentialGroup().addGap(1020, 1020, 1020).addComponent(lblEtPago, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFiltrosLayout.createSequentialGroup().addGap(1020, 1020, 1020).addComponent(cmbPago, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFiltrosLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(btnNueva, javax.swing.GroupLayout.PREFERRED_SIZE, 180, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFiltrosLayout.createSequentialGroup().addGap(210, 210, 210).addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFiltrosLayout.createSequentialGroup().addGap(376, 376, 376).addComponent(lblNegAlerta, javax.swing.GroupLayout.PREFERRED_SIZE, 744, javax.swing.GroupLayout.PREFERRED_SIZE))
        );
        pnlTarjetaFiltrosLayout.setVerticalGroup(
            pnlTarjetaFiltrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaFiltrosLayout.createSequentialGroup().addGap(8, 8, 8).addComponent(lblEtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFiltrosLayout.createSequentialGroup().addGap(28, 28, 28).addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFiltrosLayout.createSequentialGroup().addGap(8, 8, 8).addComponent(lblEtSede, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFiltrosLayout.createSequentialGroup().addGap(28, 28, 28).addComponent(cmbSede, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFiltrosLayout.createSequentialGroup().addGap(8, 8, 8).addComponent(lblEtDeporte, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFiltrosLayout.createSequentialGroup().addGap(28, 28, 28).addComponent(cmbDeporte, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFiltrosLayout.createSequentialGroup().addGap(8, 8, 8).addComponent(lblEtCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFiltrosLayout.createSequentialGroup().addGap(28, 28, 28).addComponent(cmbCategoria, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFiltrosLayout.createSequentialGroup().addGap(8, 8, 8).addComponent(lblEtEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFiltrosLayout.createSequentialGroup().addGap(28, 28, 28).addComponent(cmbEstado, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFiltrosLayout.createSequentialGroup().addGap(8, 8, 8).addComponent(lblEtPago, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFiltrosLayout.createSequentialGroup().addGap(28, 28, 28).addComponent(cmbPago, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFiltrosLayout.createSequentialGroup().addGap(74, 74, 74).addComponent(btnNueva, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFiltrosLayout.createSequentialGroup().addGap(74, 74, 74).addComponent(btnLimpiar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaFiltrosLayout.createSequentialGroup().addGap(74, 74, 74).addComponent(lblNegAlerta, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        lblEtBuscar.setName("lblEtBuscar"); // NOI18N
        lblEtBuscar.setText("Buscar por nombre, DNI o código");
        lblEtBuscar.setForeground(new java.awt.Color(98, 112, 95));

        txtBuscar.setName("txtBuscar"); // NOI18N

        lblEtSede.setName("lblEtSede"); // NOI18N
        lblEtSede.setText("Sede");
        lblEtSede.setForeground(new java.awt.Color(98, 112, 95));

        cmbSede.setName("cmbSede"); // NOI18N

        lblEtDeporte.setName("lblEtDeporte"); // NOI18N
        lblEtDeporte.setText("Deporte");
        lblEtDeporte.setForeground(new java.awt.Color(98, 112, 95));

        cmbDeporte.setName("cmbDeporte"); // NOI18N

        lblEtCategoria.setName("lblEtCategoria"); // NOI18N
        lblEtCategoria.setText("Categoría");
        lblEtCategoria.setForeground(new java.awt.Color(98, 112, 95));

        cmbCategoria.setName("cmbCategoria"); // NOI18N

        lblEtEstado.setName("lblEtEstado"); // NOI18N
        lblEtEstado.setText("Estado");
        lblEtEstado.setForeground(new java.awt.Color(98, 112, 95));

        cmbEstado.setName("cmbEstado"); // NOI18N

        lblEtPago.setName("lblEtPago"); // NOI18N
        lblEtPago.setText("Pago");
        lblEtPago.setForeground(new java.awt.Color(98, 112, 95));

        cmbPago.setName("cmbPago"); // NOI18N

        btnNueva.setName("btnNueva"); // NOI18N
        btnNueva.setText("+ Nueva matrícula");
        btnNueva.setBackground(new java.awt.Color(20, 99, 63));
        btnNueva.setForeground(new java.awt.Color(255, 255, 255));
        btnNueva.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnNuevaActionPerformed(evt);
            }
        });

        btnLimpiar.setName("btnLimpiar"); // NOI18N
        btnLimpiar.setText("Limpiar filtros");
        btnLimpiar.setForeground(new java.awt.Color(20, 99, 63));
        btnLimpiar.setOpaque(false);
        btnLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarActionPerformed(evt);
            }
        });

        lblNegAlerta.setName("lblNegAlerta"); // NOI18N
        lblNegAlerta.setText(" ");
        lblNegAlerta.setOpaque(true);
        lblNegAlerta.setBackground(new java.awt.Color(253, 232, 232));
        lblNegAlerta.setForeground(new java.awt.Color(192, 38, 45));
        lblNegAlerta.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        pnlTarjetaTabla.setName("pnlTarjetaTabla"); // NOI18N
        pnlTarjetaTabla.setBackground(new java.awt.Color(255, 255, 255));
        javax.swing.GroupLayout pnlTarjetaTablaLayout = new javax.swing.GroupLayout(pnlTarjetaTabla);
        pnlTarjetaTabla.setLayout(pnlTarjetaTablaLayout);
        pnlTarjetaTablaLayout.setHorizontalGroup(
            pnlTarjetaTablaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaTablaLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(scrAlumnos, javax.swing.GroupLayout.DEFAULT_SIZE, 1100, Short.MAX_VALUE).addGap(20, 20, 20))
            .addGroup(pnlTarjetaTablaLayout.createSequentialGroup().addGap(20, 20, 20).addComponent(btnAbrir, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaTablaLayout.createSequentialGroup().addGap(180, 180, 180).addComponent(btnCopiar, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(pnlTarjetaTablaLayout.createSequentialGroup().addGap(380, 380, 380).addComponent(btnCsv, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaTablaLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(lblNegConteo, javax.swing.GroupLayout.PREFERRED_SIZE, 300, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(20, 20, 20))
        );
        pnlTarjetaTablaLayout.setVerticalGroup(
            pnlTarjetaTablaLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTarjetaTablaLayout.createSequentialGroup().addGap(14, 14, 14).addComponent(scrAlumnos, javax.swing.GroupLayout.DEFAULT_SIZE, 340, Short.MAX_VALUE).addGap(64, 64, 64))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaTablaLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(btnAbrir, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(14, 14, 14))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaTablaLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(btnCopiar, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(14, 14, 14))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaTablaLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(btnCsv, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(14, 14, 14))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlTarjetaTablaLayout.createSequentialGroup().addGap(0, 0, Short.MAX_VALUE).addComponent(lblNegConteo, javax.swing.GroupLayout.PREFERRED_SIZE, 22, javax.swing.GroupLayout.PREFERRED_SIZE).addGap(20, 20, 20))
        );

        tblAlumnos.setName("tblAlumnos"); // NOI18N
        tblAlumnos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
            },
            new String [] {
                "Código", "Alumno", "DNI", "Sede", "Deporte", "Cat.", "Edad", "Estado", "Datos", "Pago"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        scrAlumnos.setViewportView(tblAlumnos);

        btnAbrir.setName("btnAbrir"); // NOI18N
        btnAbrir.setText("Abrir ficha");
        btnAbrir.setBackground(new java.awt.Color(20, 99, 63));
        btnAbrir.setForeground(new java.awt.Color(255, 255, 255));
        btnAbrir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAbrirActionPerformed(evt);
            }
        });

        btnCopiar.setName("btnCopiar"); // NOI18N
        btnCopiar.setText("Copiar para Excel");
        btnCopiar.setForeground(new java.awt.Color(27, 94, 155));
        btnCopiar.setOpaque(false);
        btnCopiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCopiarActionPerformed(evt);
            }
        });

        btnCsv.setName("btnCsv"); // NOI18N
        btnCsv.setText("Exportar CSV");
        btnCsv.setForeground(new java.awt.Color(27, 94, 155));
        btnCsv.setOpaque(false);
        btnCsv.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnCsvActionPerformed(evt);
            }
        });

        lblNegConteo.setName("lblNegConteo"); // NOI18N
        lblNegConteo.setText("0 alumnos");
        lblNegConteo.setForeground(new java.awt.Color(23, 35, 28));
        lblNegConteo.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(fondo, javax.swing.GroupLayout.DEFAULT_SIZE, 1220, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(fondo, javax.swing.GroupLayout.DEFAULT_SIZE, 712, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnSalirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSalirActionPerformed
        Ventanas.cerrarSesion();
    }//GEN-LAST:event_btnSalirActionPerformed

    private void btnMenuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnMenuActionPerformed
        Ventanas.volverAlMenu(this);
    }//GEN-LAST:event_btnMenuActionPerformed

    private void btnNuevaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNuevaActionPerformed
        Ventanas.abrirModulo("mat");
    }//GEN-LAST:event_btnNuevaActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        txtBuscar.setText("");
        for (javax.swing.JComboBox<Opcion> c : java.util.Arrays.asList(cmbSede, cmbDeporte, cmbCategoria, cmbEstado, cmbPago)) {
            c.setSelectedIndex(0);
        }
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnAbrirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAbrirActionPerformed
        abrirSeleccionado();
    }//GEN-LAST:event_btnAbrirActionPerformed

    private void btnCopiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCopiarActionPerformed
        Exportador.copiar(tblAlumnos, this);
    }//GEN-LAST:event_btnCopiarActionPerformed

    private void btnCsvActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCsvActionPerformed
        Exportador.guardarCsv(tblAlumnos, this, "alumnos");
    }//GEN-LAST:event_btnCsvActionPerformed


    /** Colorea las filas con datos pendientes y marca en rojo/verde las columnas Datos y Pago. */
    private class Pintor extends Estilo.CeldaRenderer {

        private Alumno alumno(javax.swing.JTable t, int filaVista) {
            int m = t.convertRowIndexToModel(filaVista);
            return m >= 0 && m < visibles.size() ? visibles.get(m) : null;
        }

        @Override
        protected java.awt.Color fondoFila(javax.swing.JTable t, int filaVista) {
            Alumno a = alumno(t, filaVista);
            return a != null && a.isIncompleto() ? Estilo.ROJO_CLARO : null;
        }

        @Override
        protected java.awt.Color colorTexto(javax.swing.JTable t, int filaVista, int colVista, Object valor) {
            String s = String.valueOf(valor);
            int col = t.convertColumnIndexToModel(colVista);
            if (col == 8) {
                return s.startsWith("Falta") ? Estilo.ROJO : Estilo.VERDE;
            }
            if (col == 9) {
                return s.startsWith("Moroso") ? Estilo.ROJO : Estilo.VERDE;
            }
            return null;
        }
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
            javax.swing.JOptionPane.showMessageDialog(this, "Selecciona un alumno de la tabla.", "Directorio",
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
            lblNegAlerta.setText("Todas las fichas están completas y sin deudas");
            lblNegAlerta.setBackground(Estilo.VERDE_CLARO);
            lblNegAlerta.setForeground(Estilo.VERDE);
        } else {
            lblNegAlerta.setText("Datos pendientes: " + pend + " ficha(s) incompletas  ·  " + mor + " moroso(s)");
            lblNegAlerta.setBackground(Estilo.ROJO_CLARO);
            lblNegAlerta.setForeground(Estilo.ROJO);
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAbrir;
    private javax.swing.JButton btnCopiar;
    private javax.swing.JButton btnCsv;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnMenu;
    private javax.swing.JButton btnNueva;
    private javax.swing.JButton btnSalir;
    private javax.swing.JComboBox<Opcion> cmbCategoria;
    private javax.swing.JComboBox<Opcion> cmbDeporte;
    private javax.swing.JComboBox<Opcion> cmbEstado;
    private javax.swing.JComboBox<Opcion> cmbPago;
    private javax.swing.JComboBox<Opcion> cmbSede;
    private javax.swing.JPanel fondo;
    private javax.swing.JLabel lblEtBuscar;
    private javax.swing.JLabel lblEtCategoria;
    private javax.swing.JLabel lblEtDeporte;
    private javax.swing.JLabel lblEtEstado;
    private javax.swing.JLabel lblEtPago;
    private javax.swing.JLabel lblEtSede;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblNegAlerta;
    private javax.swing.JLabel lblNegConteo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblUsuario;
    private javax.swing.JPanel pnlCabecera;
    private javax.swing.JPanel pnlContenido;
    private javax.swing.JPanel pnlTarjetaFiltros;
    private javax.swing.JPanel pnlTarjetaTabla;
    private javax.swing.JScrollPane scrAlumnos;
    private javax.swing.JTable tblAlumnos;
    private javax.swing.JTextField txtBuscar;
    // End of variables declaration//GEN-END:variables
}
