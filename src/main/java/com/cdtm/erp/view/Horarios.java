package com.cdtm.erp.view;

import com.cdtm.erp.model.Alumno;
import com.cdtm.erp.model.Deporte;
import com.cdtm.erp.model.Horario;
import com.cdtm.erp.model.Sede;
import com.cdtm.erp.dao.Correlativos;
import com.cdtm.erp.service.DatosCompartidos;
import com.cdtm.erp.service.HorarioService;
import com.cdtm.erp.util.Campo;
import com.cdtm.erp.util.CampoHora;
import com.cdtm.erp.util.Categorias;
import com.cdtm.erp.util.CeldaAcciones;
import com.cdtm.erp.util.Combos;
import com.cdtm.erp.util.Estilo;
import com.cdtm.erp.util.Exportador;
import com.cdtm.erp.util.ExportadorXlsx;
import com.cdtm.erp.util.Formato;
import com.cdtm.erp.util.Marco;
import com.cdtm.erp.util.ModeloSoloLectura;
import com.cdtm.erp.util.Opcion;
import com.cdtm.erp.util.Tema;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;

/**
 * Gestión de Horarios, Categorías y Deportes (días de entrenamiento, cupo máximo y edición de turnos).
 */
public class Horarios extends JFrame {

    private final JLabel lblLogo = new JLabel();
    private final JLabel lblUsuario = new JLabel();
    private final JButton btnMenu = crearBotonContorno("← Menú", Estilo.VERDE);
    private final JButton btnSalir = crearBotonContorno("Salir", Estilo.VERDE);

    private String editHorarioId;
    private final Tema.PildoraLabel lblCodigo = new Tema.PildoraLabel("Código: " + Correlativos.PENDIENTE,
            Tema.ARENA, Tema.TEXTO);
    private final JPanel pnlCategorias = new JPanel(new GridLayout(0, 7, 8, 8));
    private final Tema.PildoraLabel lblDeportes = new Tema.PildoraLabel("Registrados: ", Tema.ARENA, Tema.TEXTO);
    private final Tema.PildoraLabel lblTotal = new Tema.PildoraLabel("0 horarios", Tema.ARENA, Tema.TEXTO);
    private final Campo txtDepNombre = new Campo().longitud(35);
    private final Campo txtDepCodigo = new Campo().mayusculas(3);

    private final JComboBox<Opcion> cmbSede = new JComboBox<>();
    private final JComboBox<Opcion> cmbDeporte = new JComboBox<>();
    private final JComboBox<Opcion> cmbCategoria = new JComboBox<>();
    private final JComboBox<String> cmbDias = new JComboBox<>(new String[]{
        "Lun - Mié - Vie", "Mar - Jue", "Lun - Mié", "Mar - Jue - Sáb", "Lun a Vie", "Sáb - Dom"
    });
    private final CampoHora txtInicio = new CampoHora("16:00");
    private final CampoHora txtFin = new CampoHora("18:00");
    private final Campo txtCupo = new Campo("25").digitos(3);
    private final DefaultListModel<Opcion> modeloProfes = new DefaultListModel<>();
    private final JList<Opcion> lstProfesores = new JList<>(modeloProfes);
    private final JScrollPane spProfesores = new JScrollPane(lstProfesores);
    private final JButton btnGuardar = crearBotonRelleno("Guardar horario", Estilo.VERDE);
    private final JButton btnCancelar = crearBotonContorno("Cancelar", Estilo.VERDE);

    private final ModeloSoloLectura modelo = new ModeloSoloLectura(
            "Código", "Sede", "Deporte", "Categoría", "Días", "Horario",
            "Horas/sem", "Cupo", "Profesores", "Acciones");
    private final JTable tblHorarios = new JTable(modelo);
    private final List<Horario> filas = new ArrayList<>();

    public Horarios() {
        super("ERP · Consorcio Deportivo Madrid Trujillo — Horarios y Categorías");
        construirInterfaz();
        Marco.instalar(this, btnMenu, btnSalir, lblLogo, lblUsuario, this::refrescar);
        // Marco.instalar aplica el estilo antiguo a todo el árbol: aquí se impone la paleta cálida.
        Tema.pulir(getContentPane());
        Tema.lista(lstProfesores, spProfesores);
        configurarTabla();
        limpiarHorario();
        setSize(1260, 800);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);
    }

    private void construirInterfaz() {
        JPanel fondo = Tema.lienzo();
        fondo.add(crearCabecera(), BorderLayout.NORTH);

        JPanel cuerpo = new JPanel(new BorderLayout(0, 12));
        cuerpo.setOpaque(false);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(14, 22, 0, 22));
        cuerpo.add(crearBarraTitulo(), BorderLayout.NORTH);

        // La hoja es transparente: cada bloque es su propia tarjeta Bento. Si no cabe (laptop 1366x768) se desplaza.
        JPanel hoja = new JPanel(new BorderLayout(0, 14));
        hoja.setName("pnlHoja");
        hoja.setOpaque(false);

        JPanel norte = new JPanel(new BorderLayout(0, 14));
        norte.setOpaque(false);

        // ---- Tarjeta 1: categorías vigentes y alta/baja de deportes
        JPanel cardInfo = new Tema.Tarjeta(new BorderLayout(0, 8));
        cardInfo.setName("tarjetaInfo");
        cardInfo.setBorder(BorderFactory.createEmptyBorder(14, 18, 16, 18));
        cardInfo.add(Tema.barraSeccion("Categorías " + Categorias.anio() + " (U-5 a U-17) y deportes", null),
                BorderLayout.NORTH);

        JPanel cuerpoInfo = new JPanel(new BorderLayout(0, 12));
        cuerpoInfo.setOpaque(false);
        pnlCategorias.setOpaque(false);
        cuerpoInfo.add(pnlCategorias, BorderLayout.NORTH);

        JPanel pDep = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pDep.setOpaque(false);
        txtDepNombre.setPreferredSize(new Dimension(170, 36));
        txtDepCodigo.setPreferredSize(new Dimension(70, 36));
        JButton btnAddDep = crearBotonRelleno("+ Agregar deporte", Estilo.AZUL);
        btnAddDep.addActionListener(e -> agregarDeporte());
        JButton btnDelDep = crearBotonContorno("Quitar deporte", Estilo.ROJO);
        btnDelDep.addActionListener(e -> quitarDeporte());
        pDep.add(etiquetaCampo("Nuevo deporte:"));
        pDep.add(txtDepNombre);
        pDep.add(etiquetaCampo("Código (3 letras):"));
        pDep.add(txtDepCodigo);
        pDep.add(btnAddDep);
        pDep.add(btnDelDep);
        JPanel filaDeportes = new JPanel(new BorderLayout(0, 8));
        filaDeportes.setOpaque(false);
        filaDeportes.add(pDep, BorderLayout.NORTH);
        JPanel pildoraDep = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pildoraDep.setOpaque(false);
        pildoraDep.add(lblDeportes);
        filaDeportes.add(pildoraDep, BorderLayout.CENTER);
        cuerpoInfo.add(filaDeportes, BorderLayout.CENTER);
        cardInfo.add(cuerpoInfo, BorderLayout.CENTER);
        norte.add(cardInfo, BorderLayout.NORTH);

        // ---- Tarjeta 2: formulario de horario
        JPanel formCard = new Tema.Tarjeta(new BorderLayout(16, 8));
        formCard.setName("tarjetaForm");
        formCard.setBorder(BorderFactory.createEmptyBorder(14, 18, 16, 18));
        JPanel pildoraCodigo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        pildoraCodigo.setOpaque(false);
        pildoraCodigo.add(lblCodigo);
        formCard.add(Tema.barraSeccion("Programar horario", pildoraCodigo), BorderLayout.NORTH);

        cmbDias.setEditable(true);
        cmbSede.setMinimumSize(new Dimension(130, 36));
        cmbDeporte.setMinimumSize(new Dimension(130, 36));
        cmbCategoria.setMinimumSize(new Dimension(178, 36));
        cmbDias.setMinimumSize(new Dimension(150, 36));
        JPanel camposIzq = new JPanel(new GridBagLayout());
        camposIzq.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 0, 6, 12);
        g.weightx = 1.0;

        g.gridy = 0;
        g.gridx = 0;
        camposIzq.add(campo("Sede", true, cmbSede), g);
        g.gridx = 1;
        camposIzq.add(campo("Deporte", true, cmbDeporte), g);
        g.gridx = 2;
        camposIzq.add(campo("Categoría", true, cmbCategoria), g);
        g.gridx = 3;
        camposIzq.add(campo("Días de entrenamiento", true, cmbDias), g);

        g.gridy = 1;
        g.gridx = 0;
        camposIzq.add(campo("Hora inicio (HH:mm)", true, txtInicio), g);
        g.gridx = 1;
        camposIzq.add(campo("Hora fin (HH:mm)", true, txtFin), g);
        g.gridx = 2;
        camposIzq.add(campo("Cupo máximo", true, txtCupo), g);

        JPanel btnsForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnsForm.setOpaque(false);
        btnGuardar.addActionListener(e -> guardarHorario());
        btnCancelar.addActionListener(e -> limpiarHorario());
        btnsForm.add(btnGuardar);
        btnsForm.add(btnCancelar);
        JPanel celdaBotones = new JPanel(new BorderLayout());
        celdaBotones.setOpaque(false);
        celdaBotones.add(btnsForm, BorderLayout.SOUTH);
        g.gridx = 3;
        g.insets = new Insets(4, 0, 6, 0);
        camposIzq.add(celdaBotones, g);

        formCard.add(camposIzq, BorderLayout.CENTER);

        lstProfesores.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        spProfesores.setPreferredSize(new Dimension(220, 112));
        formCard.add(campo("Profesores (Ctrl para varios)", true, spProfesores), BorderLayout.EAST);

        norte.add(formCard, BorderLayout.CENTER);
        hoja.add(norte, BorderLayout.NORTH);

        // ---- Tarjeta 3: tabla de horarios
        JPanel cardTabla = new Tema.Tarjeta(new BorderLayout(0, 10));
        cardTabla.setName("tarjetaTabla");
        cardTabla.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        cardTabla.add(Tema.barraSeccion("Turnos y horarios programados", lblTotal), BorderLayout.NORTH);
        tblHorarios.setName("tblHorarios");
        cardTabla.add(Estilo.scroll(tblHorarios, 260), BorderLayout.CENTER);

        // Pie
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pie.setOpaque(false);
        JButton btnNuevo = crearBotonRelleno("+ Nuevo horario", Estilo.VERDE);
        JButton btnCopiar = crearBotonContorno("Copiar tabla", Estilo.TEXTO);
        JButton btnExcel = crearBotonContorno("Exportar a Excel", Estilo.AZUL);
        btnNuevo.addActionListener(e -> limpiarHorario());
        btnCopiar.addActionListener(e -> Exportador.copiar(tblHorarios, this));
        btnExcel.addActionListener(e -> ExportadorXlsx.guardar(tblHorarios, this, "horarios"));
        pie.add(btnNuevo);
        pie.add(btnCopiar);
        pie.add(btnExcel);
        cardTabla.add(pie, BorderLayout.SOUTH);
        hoja.add(cardTabla, BorderLayout.CENTER);

        cuerpo.add(Tema.envolverEnScroll(hoja), BorderLayout.CENTER);
        fondo.add(cuerpo, BorderLayout.CENTER);
        setContentPane(fondo);
    }

    private JPanel crearCabecera() {
        lblLogo.setIcon(Estilo.logo(40));
        return Tema.cabecera(lblLogo, lblUsuario, btnMenu, btnSalir);
    }

    private JPanel crearBarraTitulo() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0));
        p.add(Tema.titulo("Horarios y Categorías", "calendario"), BorderLayout.CENTER);
        return p;
    }

    private void configurarTabla() {
        Tema.tabla(tblHorarios, 40);
        Estilo.anchos(tblHorarios, 85, 115, 95, 95, 130, 105, 80, 95, 210, 90);
        // Categoría en cápsula dorada y Cupo en cápsula menta / crema / coral según lo lleno que esté
        tblHorarios.getColumnModel().getColumn(3).setCellRenderer(
                new Tema.InsigniaCelda(t -> new Color[]{Tema.CREMA, Tema.TEXTO_CREMA}));
        tblHorarios.getColumnModel().getColumn(7).setCellRenderer(new Tema.InsigniaCelda(Horarios::coloresCupo));
        CeldaAcciones.Proveedor prov = f -> new CeldaAcciones.Icono[]{
            CeldaAcciones.Icono.EDITAR, CeldaAcciones.Icono.ELIMINAR
        };
        tblHorarios.getColumnModel().getColumn(9).setCellRenderer(new CeldaAcciones(prov));
        CeldaAcciones.instalar(tblHorarios, 9, prov, (f, ic) -> {
            if (ic == CeldaAcciones.Icono.EDITAR) {
                editarFila(f);
            } else {
                quitarFila(f);
            }
        });
    }

    /** Colores (fondo, texto) de la cápsula de cupo "ocupados / máximo": lleno = coral, casi lleno = crema. */
    private static Color[] coloresCupo(String texto) {
        try {
            String[] p = texto.split("/");
            int ocupados = Integer.parseInt(p[0].trim());
            int maximo = Integer.parseInt(p[1].trim());
            if (maximo > 0 && ocupados >= maximo) {
                return new Color[]{Tema.CORAL, Tema.TEXTO_CORAL};
            }
            if (maximo > 0 && ocupados * 10 >= maximo * 8) {
                return new Color[]{Tema.CREMA, Tema.TEXTO_CREMA};
            }
        } catch (RuntimeException ex) {
            return new Color[]{Tema.ARENA, Tema.TEXTO};
        }
        return new Color[]{Tema.MENTA, Tema.VERDE};
    }

    private void agregarDeporte() {
        String nombre = txtDepNombre.getText().trim();
        String cod = txtDepCodigo.getText().trim().toUpperCase();
        if (nombre.isEmpty() || !cod.matches("[A-Z0-9]{3}")) {
            aviso("Escribe el nombre del deporte y un c\u00f3digo de 3 letras.");
            return;
        }
        if (DatosCompartidos.buscarDeporte("DEP-" + cod) != null) {
            aviso("Ya existe un deporte con el c\u00f3digo " + cod + ".");
            return;
        }
        for (Deporte d : DatosCompartidos.DEPORTES) {
            if (d.getNombre() != null && d.getNombre().trim().equalsIgnoreCase(nombre)) {
                aviso("Ya existe un deporte registrado con el nombre \"" + d.getNombre() + "\".");
                return;
            }
        }
        DatosCompartidos.DEPORTES.add(new Deporte("DEP-" + cod, nombre));
        txtDepNombre.setText("");
        txtDepCodigo.setText("");
        DatosCompartidos.notificarCambio();
    }

    private void quitarDeporte() {
        if (DatosCompartidos.DEPORTES.isEmpty()) {
            aviso("No hay deportes registrados para eliminar.");
            return;
        }
        JComboBox<Opcion> cmbSel = new JComboBox<>();
        Combos.llenar(cmbSel, opcionesDeportes(), Combos.clave(cmbDeporte));
        int r = com.cdtm.erp.ui.ModernDialog.option(this, cmbSel, "Selecciona el deporte a eliminar",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION) {
            return;
        }
        String depId = Combos.clave(cmbSel);
        Deporte d = DatosCompartidos.buscarDeporte(depId);
        if (d == null) {
            return;
        }
        for (Horario h : DatosCompartidos.HORARIOS) {
            if (depId.equals(h.getDeporteId())) {
                aviso("No se puede eliminar \"" + d.getNombre() + "\": tiene horarios programados.");
                return;
            }
        }
        for (Alumno a : DatosCompartidos.ALUMNOS) {
            if (depId.equals(a.getDeporteId())) {
                aviso("No se puede eliminar \"" + d.getNombre() + "\": hay alumnos matriculados en este deporte.");
                return;
            }
        }
        if (com.cdtm.erp.ui.ModernDialog.option(this, "\u00bfEliminar definitivamente el deporte \"" + d.getNombre() + "\"?",
                "Quitar deporte", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            DatosCompartidos.DEPORTES.remove(d);
            DatosCompartidos.notificarCambio();
        }
    }

    private void limpiarHorario() {
        editHorarioId = null;
        lblCodigo.setText("C\u00f3digo: " + Correlativos.PENDIENTE);
        txtInicio.setHora("16:00");
        txtFin.setHora("18:00");
        txtCupo.setText("25");
        cmbDias.setSelectedIndex(0);
        lstProfesores.clearSelection();
        btnGuardar.setText("Guardar horario");
    }

    private void editarFila(int filaModelo) {
        if (filaModelo < 0 || filaModelo >= filas.size()) {
            return;
        }
        Horario h = filas.get(filaModelo);
        editHorarioId = h.getId();
        lblCodigo.setText("C\u00f3digo: " + h.getId());
        Combos.llenar(cmbSede, opcionesSedes(), h.getSedeId());
        Combos.llenar(cmbDeporte, opcionesDeportes(), h.getDeporteId());
        Combos.llenar(cmbCategoria, opcionesCategorias(), String.valueOf(h.getCategoria()));
        cmbDias.setSelectedItem(h.getDiasSemana());
        txtInicio.setHora(h.getHoraInicio());
        txtFin.setHora(h.getHoraFin());
        txtCupo.setText(String.valueOf(h.getCupoMaximo()));
        seleccionarProfesores(h.getProfesores());
        btnGuardar.setText("Guardar cambios");
    }

    private void quitarFila(int filaModelo) {
        if (filaModelo < 0 || filaModelo >= filas.size()) {
            return;
        }
        Horario hr = filas.get(filaModelo);
        for (Alumno a : DatosCompartidos.ALUMNOS) {
            if (hr.getId().equals(a.getHorarioId())) {
                aviso("No se puede quitar: hay alumnos asignados a este horario.");
                return;
            }
        }
        if (com.cdtm.erp.ui.ModernDialog.option(this, "\u00bfQuitar el horario " + hr.getId() + "?",
                "Horarios", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            DatosCompartidos.HORARIOS.remove(hr);
            limpiarHorario();
            DatosCompartidos.notificarCambio();
        }
    }

    private void guardarHorario() {
        String sede = Combos.clave(cmbSede);
        String dep = Combos.clave(cmbDeporte);
        String cat = Combos.clave(cmbCategoria);
        Object diasObj = cmbDias.getEditor().getItem();
        String dias = diasObj == null ? "" : diasObj.toString().trim();
        String ini = txtInicio.getHora();
        String fin = txtFin.getHora();
        int cupo = Formato.entero(txtCupo.getText());

        if (sede.isEmpty() || dep.isEmpty() || cat.isEmpty()) {
            aviso("Elige la sede, el deporte y la categor\u00eda.");
            return;
        }
        if (dias.isEmpty()) {
            aviso("Indica los d\u00edas de entrenamiento (ej. Lun - Mi\u00e9 - Vie).");
            return;
        }
        if (ini == null || fin == null || ini.compareTo(fin) >= 0) {
            aviso("Escribe una hora de inicio y fin v\u00e1lidas (fin debe ser mayor que inicio).");
            return;
        }
        if (cupo <= 0) {
            aviso("El cupo m\u00e1ximo debe ser mayor que cero.");
            return;
        }
        List<String> profes = new ArrayList<>();
        for (Opcion o : lstProfesores.getSelectedValuesList()) {
            profes.add(o.clave);
        }
        if (profes.isEmpty()) {
            aviso("Selecciona al menos un profesor.");
            return;
        }
        Horario candidato = new Horario(editHorarioId, sede, dep, Integer.parseInt(cat), ini, fin, profes, dias, cupo);
        for (String pid : profes) {
            com.cdtm.erp.model.Personal pers = DatosCompartidos.buscarPersonal(pid);
            String bloqueo = pers == null ? null : HorarioService.validarAsignacion(candidato,
                    DatosCompartidos.nombreDeporte(dep), pers, DatosCompartidos.HORARIOS, DatosCompartidos.CERTIFICACIONES);
            if (bloqueo != null) {
                aviso(bloqueo);
                return;
            }
        }
        if (editHorarioId == null) {
            Horario nuevo = new Horario("", sede, dep, Integer.parseInt(cat), ini, fin, profes, dias, cupo);
            if (DatosCompartidos.registrarHorario(nuevo)) {
                limpiarHorario();
                com.cdtm.erp.ui.ModernDialog.message(this, "Horario registrado con el c\u00f3digo " + nuevo.getId() + ".",
                        "Horarios", JOptionPane.INFORMATION_MESSAGE);
            }
            return;
        } else {
            Horario h = DatosCompartidos.buscarHorario(editHorarioId);
            if (h != null) {
                h.setSedeId(sede);
                h.setDeporteId(dep);
                h.setCategoria(Integer.parseInt(cat));
                h.setDiasSemana(dias);
                h.setHoraInicio(ini);
                h.setHoraFin(fin);
                h.setCupoMaximo(cupo);
                h.setProfesores(profes);
            }
        }
        limpiarHorario();
        DatosCompartidos.notificarCambio();
    }

    private void refrescar() {
        pnlCategorias.removeAll();
        for (int y : Categorias.lista()) {
            pnlCategorias.add(new Tema.PildoraLabel("CAT-" + y, Tema.MENTA, Tema.VERDE));
        }
        pnlCategorias.revalidate();
        pnlCategorias.repaint();

        StringBuilder dp = new StringBuilder("Registrados: ");
        for (int i = 0; i < DatosCompartidos.DEPORTES.size(); i++) {
            Deporte d = DatosCompartidos.DEPORTES.get(i);
            dp.append(i > 0 ? "  \u00b7  " : "").append(d.getNombre());
        }
        lblDeportes.setText(dp.toString());

        Combos.llenar(cmbSede, opcionesSedes(), Combos.clave(cmbSede));
        Combos.llenar(cmbDeporte, opcionesDeportes(), Combos.clave(cmbDeporte));
        Combos.llenar(cmbCategoria, opcionesCategorias(), Combos.clave(cmbCategoria));

        List<String> selActual = new ArrayList<>();
        for (Opcion o : lstProfesores.getSelectedValuesList()) {
            selActual.add(o.clave);
        }
        modeloProfes.clear();
        for (com.cdtm.erp.model.Personal p : DatosCompartidos.PERSONAL) {
            if (com.cdtm.erp.model.Personal.ROL_ENT.equals(p.getRol()) && p.isActivo()) {
                modeloProfes.addElement(new Opcion(p.getId(), p.getNombre()));
            }
        }
        seleccionarProfesores(selActual);

        filas.clear();
        filas.addAll(DatosCompartidos.HORARIOS);
        List<Object[]> r = new ArrayList<>();
        for (Horario hr : filas) {
            StringBuilder pr = new StringBuilder();
            if (hr.getProfesores() != null) {
                for (String id : hr.getProfesores()) {
                    pr.append(pr.length() == 0 ? "" : ", ").append(DatosCompartidos.nombrePersonal(id));
                }
            }
            int ocupados = DatosCompartidos.contarAlumnosEnHorario(hr.getId());
            r.add(new Object[]{
                hr.getId(),
                DatosCompartidos.nombreSede(hr.getSedeId()),
                DatosCompartidos.nombreDeporte(hr.getDeporteId()),
                "CAT-" + hr.getCategoria(),
                hr.getDiasSemana(),
                hr.getRango(),
                String.format(Locale.US, "%.1f h", hr.getHorasSemanales()),
                ocupados + " / " + hr.getCupoMaximo(),
                pr.toString(),
                ""
            });
        }
        modelo.setFilas(r);
        lblTotal.setText(filas.size() + (filas.size() == 1 ? " horario" : " horarios"));
    }

    private void seleccionarProfesores(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            lstProfesores.clearSelection();
            return;
        }
        List<Integer> idx = new ArrayList<>();
        for (int i = 0; i < modeloProfes.size(); i++) {
            if (ids.contains(modeloProfes.getElementAt(i).clave)) {
                idx.add(i);
            }
        }
        int[] arr = new int[idx.size()];
        for (int i = 0; i < arr.length; i++) {
            arr[i] = idx.get(i);
        }
        lstProfesores.setSelectedIndices(arr);
    }

    private List<Opcion> opcionesSedes() {
        List<Opcion> l = new ArrayList<>();
        for (Sede s : DatosCompartidos.SEDES) {
            if (s.isActiva() || (editHorarioId != null && s.getId().equals(Combos.clave(cmbSede)))) {
                l.add(new Opcion(s.getId(), s.getNombre()));
            }
        }
        return l;
    }

    private List<Opcion> opcionesDeportes() {
        List<Opcion> l = new ArrayList<>();
        for (Deporte d : DatosCompartidos.DEPORTES) {
            l.add(new Opcion(d.getId(), d.getNombre()));
        }
        return l;
    }

    private List<Opcion> opcionesCategorias() {
        List<Opcion> l = new ArrayList<>();
        for (int y : Categorias.lista()) {
            l.add(new Opcion(String.valueOf(y), Categorias.etiqueta(y)));
        }
        return l;
    }

    private static JLabel etiquetaCampo(String t) {
        return Tema.etiqueta(t);
    }

    private static JPanel campo(String etiqueta, boolean obligatorio, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        JLabel l = new JLabel(obligatorio
                ? "<html><span style='color:#1F2A22'>" + etiqueta + "</span> <span style='color:#B23A33'>*</span></html>"
                : etiqueta);
        l.setName("lblEtTema");
        l.setForeground(Tema.TEXTO_SUAVE);
        p.add(l, BorderLayout.NORTH);
        if (!(comp instanceof JScrollPane)) {
            comp.setPreferredSize(new Dimension(comp.getPreferredSize().width, 36));
        }
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private static JButton crearBotonRelleno(String texto, Color fondo) {
        return Tema.botonRelleno(texto, Tema.acento(fondo));
    }

    private static JButton crearBotonContorno(String texto, Color color) {
        return Tema.botonContorno(texto, Tema.acento(color));
    }

    private void aviso(String m) {
        com.cdtm.erp.ui.ModernDialog.message(this, m, "Horarios y Categor\u00edas", JOptionPane.WARNING_MESSAGE);
    }
}