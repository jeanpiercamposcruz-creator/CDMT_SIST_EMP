package com.cdtm.erp.view;

import com.cdtm.erp.util.*;
import com.cdtm.erp.service.DatosCompartidos;
import com.cdtm.erp.model.Alumno;
import com.cdtm.erp.model.Deporte;
import com.cdtm.erp.model.Sede;

/**
 * Directorio de alumnos con búsqueda en tiempo real, filtros y resumen de datos pendientes.
 *
 * <p>Diseño Bento cálido (ver {@link Tema}): lienzo marfil {@code #F3F0E8}, tarjetas {@code #FAF9F5} redondeadas
 * (arc 20) con borde {@code #E2DDD2}, filtros con inputs redondeados, tabla aireada con encabezado esmeralda y
 * cápsulas de estado en Estado, Datos y Pago. Código escrito a mano (ya no es un formulario de NetBeans), igual que
 * {@link MenuPrincipal} y {@link Personal}.
 */
public class RegistroAlumnos extends javax.swing.JFrame {

    private ModeloSoloLectura modelo;
    private final java.util.List<Alumno> visibles = new java.util.ArrayList<>();

    public RegistroAlumnos() {
        initComponents();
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

    // ------------------------------------------------------------------ construcción

    private void initComponents() {
        fondo = Tema.lienzo();
        fondo.setName("fondo");
        fondo.setPreferredSize(new java.awt.Dimension(1220, 712));

        lblLogo = new javax.swing.JLabel();
        btnSalir = Tema.botonContorno("Salir", Tema.VERDE);
        btnMenu = Tema.botonContorno("← Menú", Tema.VERDE);
        lblUsuario = new javax.swing.JLabel("usuario · ADM");
        lblUsuario.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        lblLogo.setName("lblLogo");
        lblLogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/logo_cabecera.png")));
        btnSalir.setName("btnSalir");
        btnMenu.setName("btnMenu");
        pnlCabecera = Tema.cabecera(lblLogo, lblUsuario, btnMenu, btnSalir);

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        setTitle("ERP · Consorcio Deportivo Madrid Trujillo — Directorio de Alumnos");
        setMinimumSize(new java.awt.Dimension(1100, 680));

        // ---- tarjeta de filtros
        txtBuscar = new javax.swing.JTextField();
        txtBuscar.setName("txtBuscar");
        txtBuscar.setToolTipText("Busca por nombre, DNI o código mientras escribes");
        cmbSede = new javax.swing.JComboBox<>();
        cmbDeporte = new javax.swing.JComboBox<>();
        cmbCategoria = new javax.swing.JComboBox<>();
        cmbEstado = new javax.swing.JComboBox<>();
        cmbPago = new javax.swing.JComboBox<>();
        cmbSede.setName("cmbSede");
        cmbDeporte.setName("cmbDeporte");
        cmbCategoria.setName("cmbCategoria");
        cmbEstado.setName("cmbEstado");
        cmbPago.setName("cmbPago");

        btnNueva = Tema.botonRelleno("+ Nueva matrícula", Tema.VERDE);
        btnNueva.setName("btnNueva");
        btnNueva.addActionListener(this::btnNuevaActionPerformed);
        btnLimpiar = Tema.botonContorno("Limpiar filtros", Tema.VERDE);
        btnLimpiar.setName("btnLimpiar");
        btnLimpiar.addActionListener(this::btnLimpiarActionPerformed);
        lblNegAlerta = new Tema.PildoraLabel(" ", Tema.CREMA, Tema.TEXTO_CREMA);

        pnlTarjetaFiltros = new Tema.Tarjeta(new java.awt.GridBagLayout());
        pnlTarjetaFiltros.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 16, 18));
        java.awt.GridBagConstraints g = new java.awt.GridBagConstraints();
        g.fill = java.awt.GridBagConstraints.HORIZONTAL;
        g.anchor = java.awt.GridBagConstraints.WEST;
        String[] etiquetas = {"Buscar por nombre, DNI o código", "Sede", "Deporte", "Categoría", "Estado", "Pago"};
        java.awt.Component[] campos = {txtBuscar, cmbSede, cmbDeporte, cmbCategoria, cmbEstado, cmbPago};
        double[] pesos = {2.6, 1.3, 1.1, 0.9, 0.9, 0.9};
        for (int i = 0; i < etiquetas.length; i++) {
            boolean ultimo = i == etiquetas.length - 1;
            g.gridx = i;
            g.weightx = pesos[i];
            g.insets = new java.awt.Insets(0, 0, 4, ultimo ? 0 : 12);
            g.gridy = 0;
            pnlTarjetaFiltros.add(Tema.etiqueta(etiquetas[i]), g);
            g.gridy = 1;
            g.insets = new java.awt.Insets(0, 0, 0, ultimo ? 0 : 12);
            campos[i].setPreferredSize(new java.awt.Dimension(60, 36));
            pnlTarjetaFiltros.add(campos[i], g);
        }
        javax.swing.JPanel botonesFiltro = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));
        botonesFiltro.setOpaque(false);
        botonesFiltro.add(btnNueva);
        botonesFiltro.add(btnLimpiar);
        g.gridy = 2;
        g.gridx = 0;
        g.gridwidth = 3;
        g.weightx = 1;
        g.insets = new java.awt.Insets(14, 0, 0, 0);
        pnlTarjetaFiltros.add(botonesFiltro, g);
        g.gridx = 3;
        g.gridwidth = 3;
        g.fill = java.awt.GridBagConstraints.NONE;
        g.anchor = java.awt.GridBagConstraints.EAST;
        pnlTarjetaFiltros.add(lblNegAlerta, g);

        // ---- tarjeta de la tabla
        tblAlumnos = new javax.swing.JTable();
        tblAlumnos.setName("tblAlumnos");
        scrAlumnos = new javax.swing.JScrollPane(tblAlumnos);
        lblNegConteo = new Tema.PildoraLabel("0 alumnos", Tema.ARENA, Tema.TEXTO);
        btnAbrir = Tema.botonRelleno("Abrir ficha", Tema.VERDE);
        btnAbrir.setName("btnAbrir");
        btnAbrir.addActionListener(this::btnAbrirActionPerformed);
        btnFicha = Tema.botonContorno("Ficha PDF", Tema.VERDE);
        btnFicha.setName("btnFicha");
        btnFicha.setToolTipText("Ficha de Matrícula en PDF del alumno seleccionado");
        btnFicha.addActionListener(e -> {
            int f = tblAlumnos.getSelectedRow();
            if (f < 0) {
                com.cdtm.erp.ui.ModernDialog.message(this, "Selecciona un alumno de la tabla.", "Directorio",
                        javax.swing.JOptionPane.WARNING_MESSAGE);
                return;
            }
            AccionesPdf.ficha(this, visibles.get(tblAlumnos.convertRowIndexToModel(f)));
        });
        btnCarnetQr = CarnetQrDialog.boton();
        btnCarnetQr.addActionListener(e -> {
            int f = tblAlumnos.getSelectedRow();
            if (f < 0) {
                com.cdtm.erp.ui.ModernDialog.message(this, "Selecciona un alumno de la tabla.", "Directorio",
                        javax.swing.JOptionPane.WARNING_MESSAGE);
                return;
            }
            CarnetQrDialog.abrir(this, visibles.get(tblAlumnos.convertRowIndexToModel(f)));
        });
        btnCopiar = Tema.botonContorno("Copiar para Excel", Tema.DORADO_OSC);
        btnCopiar.setName("btnCopiar");
        btnCopiar.addActionListener(this::btnCopiarActionPerformed);
        btnCsv = Tema.botonContorno("Exportar CSV", Tema.DORADO_OSC);
        btnCsv.setName("btnCsv");
        btnCsv.addActionListener(this::btnCsvActionPerformed);

        pnlTarjetaTabla = new Tema.Tarjeta(new java.awt.BorderLayout(0, 12));
        pnlTarjetaTabla.add(Tema.barraSeccion("Alumnos registrados", lblNegConteo), java.awt.BorderLayout.NORTH);
        pnlTarjetaTabla.add(scrAlumnos, java.awt.BorderLayout.CENTER);
        javax.swing.JPanel pie = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 10, 0));
        pie.setOpaque(false);
        pie.add(btnAbrir);
        pie.add(btnFicha);
        pie.add(btnCarnetQr);
        pie.add(btnCopiar);
        pie.add(btnCsv);
        pnlTarjetaTabla.add(pie, java.awt.BorderLayout.SOUTH);

        // ---- composición: título + tarjetas con el margen inferior de 20 px
        lblTitulo = Tema.titulo("Directorio de Alumnos", "directorio");
        pnlContenido = new javax.swing.JPanel(new java.awt.BorderLayout(0, 14));
        pnlContenido.setName("pnlContenido");
        pnlContenido.setOpaque(false);
        pnlContenido.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 22, Tema.MARGEN_INFERIOR, 22));
        pnlContenido.add(lblTitulo, java.awt.BorderLayout.NORTH);
        javax.swing.JPanel tarjetas = new javax.swing.JPanel(new java.awt.BorderLayout(0, 16));
        tarjetas.setOpaque(false);
        tarjetas.add(pnlTarjetaFiltros, java.awt.BorderLayout.NORTH);
        tarjetas.add(pnlTarjetaTabla, java.awt.BorderLayout.CENTER);
        pnlContenido.add(tarjetas, java.awt.BorderLayout.CENTER);

        fondo.add(pnlCabecera, java.awt.BorderLayout.NORTH);
        fondo.add(pnlContenido, java.awt.BorderLayout.CENTER);
        getContentPane().setLayout(new java.awt.BorderLayout());
        getContentPane().add(fondo, java.awt.BorderLayout.CENTER);

        pack();
        setLocationRelativeTo(null);
    }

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

    private javax.swing.JButton btnAbrir;
    private javax.swing.JButton btnFicha;
    private javax.swing.JButton btnCarnetQr;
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
    private javax.swing.JLabel lblLogo;
    private Tema.PildoraLabel lblNegAlerta;
    private Tema.PildoraLabel lblNegConteo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblUsuario;
    private javax.swing.JPanel pnlCabecera;
    private javax.swing.JPanel pnlContenido;
    private javax.swing.JPanel pnlTarjetaFiltros;
    private javax.swing.JPanel pnlTarjetaTabla;
    private javax.swing.JScrollPane scrAlumnos;
    private javax.swing.JTable tblAlumnos;
    private javax.swing.JTextField txtBuscar;
}
