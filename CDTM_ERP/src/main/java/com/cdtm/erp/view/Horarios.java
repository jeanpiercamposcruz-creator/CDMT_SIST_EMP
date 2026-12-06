package com.cdtm.erp.view;

import com.cdtm.erp.model.Alumno;
import com.cdtm.erp.model.Deporte;
import com.cdtm.erp.model.Horario;
import com.cdtm.erp.model.Sede;
import com.cdtm.erp.service.DatosCompartidos;
import com.cdtm.erp.util.Campo;
import com.cdtm.erp.util.CampoHora;
import com.cdtm.erp.util.Categorias;
import com.cdtm.erp.util.CeldaAcciones;
import com.cdtm.erp.util.Combos;
import com.cdtm.erp.util.Estilo;
import com.cdtm.erp.util.Exportador;
import com.cdtm.erp.util.ExportadorXlsx;
import com.cdtm.erp.util.FondoDegradado;
import com.cdtm.erp.util.Formato;
import com.cdtm.erp.util.Marco;
import com.cdtm.erp.util.ModeloSoloLectura;
import com.cdtm.erp.util.Opcion;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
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
    private final JButton btnMenu = crearBotonContorno("\u2190 Men\u00fa", Estilo.VERDE);
    private final JButton btnSalir = crearBotonContorno("Salir", Estilo.TEXTO);

    private String editHorarioId;
    private final JLabel lblCategorias = new JLabel();
    private final JLabel lblDeportes = new JLabel();
    private final Campo txtDepNombre = new Campo().longitud(35);
    private final Campo txtDepCodigo = new Campo().mayusculas(3);

    private final JComboBox<Opcion> cmbSede = new JComboBox<>();
    private final JComboBox<Opcion> cmbDeporte = new JComboBox<>();
    private final JComboBox<Opcion> cmbCategoria = new JComboBox<>();
    private final JComboBox<String> cmbDias = new JComboBox<>(new String[]{
        "Lun - Mi\u00e9 - Vie", "Mar - Jue", "Lun - Mi\u00e9", "Mar - Jue - S\u00e1b", "Lun a Vie", "S\u00e1b - Dom"
    });
    private final CampoHora txtInicio = new CampoHora("16:00");
    private final CampoHora txtFin = new CampoHora("18:00");
    private final Campo txtCupo = new Campo("15").digitos(3);
    private final DefaultListModel<Opcion> modeloProfes = new DefaultListModel<>();
    private final JList<Opcion> lstProfesores = new JList<>(modeloProfes);
    private final JButton btnGuardar = crearBotonRelleno("Guardar horario", Estilo.VERDE);
    private final JButton btnCancelar = crearBotonContorno("Cancelar", Estilo.TEXTO);

    private final ModeloSoloLectura modelo = new ModeloSoloLectura(
            "C\u00f3digo", "Sede", "Deporte", "Categor\u00eda", "D\u00edas", "Horario",
            "Horas/sem", "Cupo", "Profesores", "Acciones");
    private final JTable tblHorarios = new JTable(modelo);
    private final List<Horario> filas = new ArrayList<>();

    public Horarios() {
        super("ERP \u00b7 Consorcio Deportivo Madrid Trujillo \u2014 Horarios y Categor\u00edas");
        construirInterfaz();
        Marco.instalar(this, btnMenu, btnSalir, lblLogo, lblUsuario, this::refrescar);
        configurarTabla();
        limpiarHorario();
        setSize(1260, 800);
        setMinimumSize(new Dimension(1120, 700));
        setLocationRelativeTo(null);
    }

    private void construirInterfaz() {
        FondoDegradado fondo = new FondoDegradado();
        fondo.add(crearCabecera(), BorderLayout.NORTH);

        JPanel cuerpo = new JPanel(new BorderLayout(0, 8));
        cuerpo.setOpaque(false);
        cuerpo.setBorder(BorderFactory.createEmptyBorder(8, 22, 16, 22));
        cuerpo.add(crearBarraTitulo(), BorderLayout.NORTH);

        JPanel hoja = new JPanel(new BorderLayout(0, 12));
        hoja.setName("pnlTarjetaHoja");
        hoja.setBackground(Color.WHITE);
        hoja.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));

        JPanel norte = new JPanel(new BorderLayout(0, 10));
        norte.setOpaque(false);

        // Tarjeta de categorías + nuevo deporte
        JPanel barraInfo = new JPanel(new BorderLayout(10, 6));
        barraInfo.setName("pnlTarjetaInfo");
        barraInfo.setBackground(Estilo.FONDO);
        barraInfo.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        JPanel pCat = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pCat.setOpaque(false);
        JLabel lCat = new JLabel("Categor\u00edas " + Categorias.anio() + " (U-5 a U-17):");
        lCat.setName("lblNegCat");
        lCat.setForeground(Estilo.TEXTO);
        lblCategorias.setForeground(Estilo.VERDE);
        pCat.add(lCat);
        pCat.add(lblCategorias);
        barraInfo.add(pCat, BorderLayout.NORTH);

  JPanel pDep = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pDep.setOpaque(false);
        txtDepNombre.setPreferredSize(new Dimension(155, 32));
        txtDepCodigo.setPreferredSize(new Dimension(65, 32));
        JButton btnAddDep = crearBotonRelleno("+ Agregar deporte", Estilo.AZUL);
        btnAddDep.addActionListener(e -> agregarDeporte());
        JButton btnDelDep = crearBotonContorno("Quitar deporte", Estilo.ROJO);
        btnDelDep.addActionListener(e -> quitarDeporte());
        lblDeportes.setForeground(Estilo.MUTED);

        pDep.add(new JLabel("Nuevo deporte:"));
        pDep.add(txtDepNombre);
        pDep.add(new JLabel("C\u00f3digo (3 letras):"));
        pDep.add(txtDepCodigo);
        pDep.add(btnAddDep);
        pDep.add(btnDelDep);
        pDep.add(lblDeportes);
        barraInfo.add(pDep, BorderLayout.CENTER);
        norte.add(barraInfo, BorderLayout.NORTH);

        // Tarjeta formulario de horario
        JPanel formCard = new JPanel(new BorderLayout(12, 8));
        formCard.setName("pnlTarjetaForm");
        formCard.setBackground(Estilo.FONDO);
        formCard.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));

        cmbDias.setEditable(true);
        JPanel camposIzq = new JPanel(new GridBagLayout());
        camposIzq.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 6, 4, 6);
        g.weightx = 1.0;

        g.gridy = 0;
        g.gridx = 0;
        camposIzq.add(campo("Sede", true, cmbSede), g);
        g.gridx = 1;
        camposIzq.add(campo("Deporte", true, cmbDeporte), g);
        g.gridx = 2;
        camposIzq.add(campo("Categor\u00eda", true, cmbCategoria), g);
        g.gridx = 3;
        camposIzq.add(campo("D\u00edas de entrenamiento", true, cmbDias), g);

        g.gridy = 1;
        g.gridx = 0;
        camposIzq.add(campo("Hora inicio (HH:mm)", true, txtInicio), g);
        g.gridx = 1;
        camposIzq.add(campo("Hora fin (HH:mm)", true, txtFin), g);
        g.gridx = 2;
        camposIzq.add(campo("Cupo m\u00e1ximo", true, txtCupo), g);

        JPanel btnsForm = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 14));
        btnsForm.setOpaque(false);
        btnGuardar.addActionListener(e -> guardarHorario());
        btnCancelar.addActionListener(e -> limpiarHorario());
        btnsForm.add(btnGuardar);
        btnsForm.add(btnCancelar);
        g.gridx = 3;
        camposIzq.add(btnsForm, g);

        formCard.add(camposIzq, BorderLayout.CENTER);

        lstProfesores.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        JScrollPane spProfe = new JScrollPane(lstProfesores);
        spProfe.setPreferredSize(new Dimension(240, 110));
        formCard.add(campo("Profesores (Ctrl para varios)", true, spProfe), BorderLayout.EAST);

        norte.add(formCard, BorderLayout.CENTER);
        hoja.add(norte, BorderLayout.NORTH);

        // Tabla de horarios
        JPanel secTabla = new JPanel(new BorderLayout(0, 0));
        secTabla.setOpaque(false);
        JPanel barraVerde = new JPanel(new BorderLayout());
        barraVerde.setBackground(Estilo.VERDE);
        barraVerde.setBorder(BorderFactory.createEmptyBorder(7, 12, 7, 12));
        JLabel lTit = new JLabel("Turnos y horarios programados");
        lTit.setName("lblNegTabla");
        lTit.setForeground(Color.WHITE);
        barraVerde.add(lTit, BorderLayout.WEST);
        secTabla.add(barraVerde, BorderLayout.NORTH);

        tblHorarios.setName("tblHorarios");
        secTabla.add(Estilo.scroll(tblHorarios, 260), BorderLayout.CENTER);
        hoja.add(secTabla, BorderLayout.CENTER);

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
        hoja.add(pie, BorderLayout.SOUTH);

        cuerpo.add(hoja, BorderLayout.CENTER);
        fondo.add(cuerpo, BorderLayout.CENTER);
        setContentPane(fondo);
    }

    private JPanel crearCabecera() {
        JPanel cab = new JPanel(new BorderLayout(12, 0));
        cab.setName("pnlCabecera");
        cab.setBackground(Color.WHITE);
        cab.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        lblLogo.setIcon(Estilo.logo(40));
        cab.add(lblLogo, BorderLayout.WEST);
        JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        der.setOpaque(false);
        lblUsuario.setForeground(Estilo.MUTED);
        der.add(lblUsuario);
        der.add(btnMenu);
        der.add(btnSalir);
        cab.add(der, BorderLayout.EAST);
        return cab;
    }

    private JPanel crearBarraTitulo() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 2));
        p.setOpaque(false);
        BufferedImage ic = Estilo.cargar("/recursos/mini_horarios.png");
        if (ic != null) {
            p.add(new JLabel(new ImageIcon(Estilo.escalar(ic, 28, 28))));
        }
        JLabel tit = new JLabel("Horarios y Categor\u00edas");
        tit.setName("lblTituloHorarios");
        tit.setForeground(Color.WHITE);
        p.add(tit);
        return p;
    }

    private void configurarTabla() {
        tblHorarios.setRowHeight(34);
        Estilo.anchos(tblHorarios, 85, 115, 95, 85, 130, 105, 75, 75, 210, 90);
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
        int r = JOptionPane.showConfirmDialog(this, cmbSel, "Selecciona el deporte a eliminar",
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
        if (JOptionPane.showConfirmDialog(this, "\u00bfEliminar definitivamente el deporte \"" + d.getNombre() + "\"?",
                "Quitar deporte", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            DatosCompartidos.DEPORTES.remove(d);
            DatosCompartidos.notificarCambio();
        }
    }

    private void limpiarHorario() {
        editHorarioId = null;
        txtInicio.setHora("16:00");
        txtFin.setHora("18:00");
        txtCupo.setText("15");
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
        if (JOptionPane.showConfirmDialog(this, "\u00bfQuitar el horario " + hr.getId() + "?",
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
        if (editHorarioId == null) {
            DatosCompartidos.HORARIOS.add(new Horario(
                    DatosCompartidos.nuevoIdHorario(), sede, dep, Integer.parseInt(cat), ini, fin, profes, dias, cupo));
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
        StringBuilder sb = new StringBuilder();
        for (int y : Categorias.lista()) {
            sb.append(sb.length() == 0 ? "" : " \u00b7 ").append("CAT-").append(y);
        }
        lblCategorias.setText(sb.toString());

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

    private static JPanel campo(String etiqueta, boolean obligatorio, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.setOpaque(false);
        JLabel l = new JLabel(obligatorio
                ? "<html><span style='color:#17231C'>" + etiqueta + "</span> <span style='color:#C0262D'>*</span></html>"
                : etiqueta);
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
        JOptionPane.showMessageDialog(this, m, "Horarios y Categor\u00edas", JOptionPane.WARNING_MESSAGE);
    }
}