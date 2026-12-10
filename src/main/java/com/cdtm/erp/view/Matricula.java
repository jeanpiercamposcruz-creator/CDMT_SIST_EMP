package com.cdtm.erp.view;

import com.cdtm.erp.model.Alumno;
import com.cdtm.erp.model.CuotaPension;
import com.cdtm.erp.model.Deporte;
import com.cdtm.erp.model.Horario;
import com.cdtm.erp.model.MovimientoCaja;
import com.cdtm.erp.model.Sede;
import com.cdtm.erp.dao.Correlativos;
import com.cdtm.erp.dao.Cupos;
import com.cdtm.erp.dao.SinCupoException;
import com.cdtm.erp.service.DatosCompartidos;
import com.cdtm.erp.util.Campo;
import com.cdtm.erp.util.CampoFecha;
import com.cdtm.erp.util.Combos;
import com.cdtm.erp.util.Contactos;
import com.cdtm.erp.util.Estilo;
import com.cdtm.erp.util.Formato;
import com.cdtm.erp.util.Marco;
import com.cdtm.erp.util.ModeloSoloLectura;
import com.cdtm.erp.util.Opcion;
import com.cdtm.erp.util.Tema;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.image.BufferedImage;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Matrículas y Alumnos en 4 secciones numeradas:
 * 1) Datos del Alumno, 2) Datos del Apoderado, 3) Inscripción/Sedes/Cupos,
 * 4) Facturación, Cronograma de Pensiones y Carnet oficial imprimible.
 */
public class Matricula extends JFrame {

    // Cabecera común
    private final JLabel lblLogo = new JLabel();
    private final JLabel lblUsuario = new JLabel();
    private final JButton btnMenu = crearBotonContorno("\u2190 Men\u00fa", Estilo.VERDE);
    private final JButton btnSalir = crearBotonContorno("Salir", Estilo.VERDE);

    // Estado de edición
    private String editAlumnoId;
    private String rutaFoto = "";
    private boolean cargando = false;
    private final Set<String> sedesHabilitadas = new LinkedHashSet<>();
    private final List<CuotaPension> cuotasActuales = new ArrayList<>();

    // Sección 1: Datos del Alumno
    private final Tema.PildoraLabel lblCodigoAlumno = new Tema.PildoraLabel("Nuevo registro", Tema.MENTA, Tema.VERDE);
    private final Campo txtDni = new Campo().digitos(8);
    private final JButton btnBuscarDni = crearBotonContorno("Buscar DNI", Estilo.VERDE);
    private final Campo txtNombres = new Campo().longitud(60);
    private final Campo txtApellidos = new Campo().longitud(60);
    private final CampoFecha txtFechaNac = new CampoFecha();
    private final Tema.PildoraLabel lblEdadCat = new Tema.PildoraLabel("\u2014", Tema.MENTA, Tema.VERDE_OSC);
    private final JComboBox<Opcion> cmbSexo = new JComboBox<>();
    private final Campo txtCelular = new Campo().longitud(15);
    private final Campo txtCorreo = new Campo().longitud(70);
    private final Campo txtSeguro = new Campo().longitud(50);
    private final Campo txtEmergNombre = new Campo().longitud(60);
    private final Campo txtEmergTel = new Campo().longitud(15);
    private final JLabel lblFoto = new JLabel("", SwingConstants.CENTER) {
        /** Marco redondeado sobre el fondo de input, igual que los campos de texto. */
        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.calidad(g);
            g.setColor(Tema.FONDO_INPUT);
            g.fill(new java.awt.geom.RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 18, 18));
            g.setColor(Tema.BORDE_INPUT);
            g.draw(new java.awt.geom.RoundRectangle2D.Double(0.5, 0.5, getWidth() - 2, getHeight() - 2, 18, 18));
            g.dispose();
            super.paintComponent(g0);
        }
    };
    private final JButton btnElegirFoto = crearBotonContorno("Elegir foto...", Estilo.VERDE);
    private final JCheckBox chkConsentimiento = new JCheckBox(
            "Consentimiento de protecci\u00f3n de datos personales (Ley N\u00b0 29733)");

    // Sección 2: Datos del Apoderado
    private final Campo txtApodDni = new Campo().digitos(8);
    private final Campo txtApodNombre = new Campo().longitud(80);
    private final JComboBox<String> cmbParentesco = new JComboBox<>(new String[]{
        "Madre", "Padre", "Tutor legal", "Abuelo / Abuela", "Hermano(a) mayor", "Otro"
    });
    private final Campo txtApodCelular = new Campo().longitud(15);

    // Sección 3: Inscripción, Sede y Horario
    private final JComboBox<Opcion> cmbSedePrincipal = new JComboBox<>();
    private final JComboBox<Opcion> cmbDeporte = new JComboBox<>();
    private final JComboBox<Opcion> cmbHorario = new JComboBox<>();
    private final Tema.PildoraLabel lblCupos = new Tema.PildoraLabel("Cupos disponibles: \u2014", Tema.ARENA, Tema.TEXTO_SUAVE);
    private final JComboBox<Opcion> cmbAgregarSede = new JComboBox<>();
    private final JButton btnAddSedeHab = crearBotonContorno("+ A\u00f1adir", Estilo.VERDE);
    private final JPanel pnlChipsSedes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6)) {
        /** Caja redondeada tipo input donde se acomodan las sedes como cápsulas. */
        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            Tema.calidad(g);
            g.setColor(Tema.FONDO_INPUT);
            g.fill(new java.awt.geom.RoundRectangle2D.Double(0, 0, getWidth() - 1, getHeight() - 1, 16, 16));
            g.setColor(Tema.BORDE_INPUT);
            g.draw(new java.awt.geom.RoundRectangle2D.Double(0.5, 0.5, getWidth() - 2, getHeight() - 2, 16, 16));
            g.dispose();
        }
    };
    private final JComboBox<String> cmbCondicion = new JComboBox<>(new String[]{"Ninguna", "Media Beca", "Becado"});
    private final JComboBox<String> cmbModalidad = new JComboBox<>(new String[]{"Formativo", "Competitivo"});
    private final JComboBox<String> cmbEstado = new JComboBox<>(new String[]{Alumno.ESTADO_ACTIVO, Alumno.ESTADO_INACTIVO});

    // Sección 4: Facturación y Cronograma de Pensiones
    private final JComboBox<Opcion> cmbPlanMeses = new JComboBox<>();
    private final Campo txtCostoMat = new Campo("50.00").decimal();
    private final Campo txtCostoMensual = new Campo("90.00").decimal();
    private final JLabel lblEtPagoHoy = new JLabel("Monto a pagar hoy (S/)");
    private final Campo txtPagoHoy = new Campo("0.00").decimal();
    private final JComboBox<String> cmbMetodoPago = new JComboBox<>(new String[]{
        "Efectivo", "Transferencia", "Yape / Plin", "Tarjeta"
    });
    private final Tema.PildoraLabel lblPagadoAcum = new Tema.PildoraLabel("Pagado acumulado: S/ 0.00", Tema.MENTA, Tema.VERDE);
    private final ModeloSoloLectura modCuotas = new ModeloSoloLectura(
            "Cuota #", "Fecha Venc.", "Monto S/", "Estado");
    private final JTable tblCuotas = new JTable(modCuotas);
    private final JButton btnCobrarCuota = crearBotonContorno("Cobrar cuota seleccionada", Estilo.VERDE);
    private final Tema.PildoraLabel lblTotalProyectado = new Tema.PildoraLabel("Monto total proyectado: S/ 0.00", Tema.MENTA, Tema.VERDE);

    // Wizard de 3 pasos (solo organización visual)
    private static final String[] PASOS = {"1 · Alumno y Apoderado", "2 · Sede, Deporte y Horario",
        "3 · Plan y Cronograma"};
    private final java.awt.CardLayout cardsPasos = new java.awt.CardLayout();
    private final JPanel pnlPasos = new JPanel(cardsPasos);
    private final JPanel pnlPills = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    private final Tema.PildoraLabel lblAvisoApoderado = new Tema.PildoraLabel(
            "Alumno menor de edad: el apoderado es obligatorio", Tema.CORAL, Tema.TEXTO_CORAL);
    private final JButton btnAnterior = crearBotonContorno("← Anterior", Estilo.VERDE);
    private final JButton btnSiguiente = crearBotonContorno("Siguiente →", Estilo.VERDE);
    private int pasoActual = 0;

    // Barra inferior de acciones
    private final JButton btnRegistrar = crearBotonRelleno("Registrar Alumno y Matr\u00edcula", Estilo.VERDE);
    private final JButton btnLimpiar = crearBotonContorno("Limpiar formulario", Estilo.VERDE);
    private final JButton btnFichaPdf = crearBotonContorno("Ficha PDF", Estilo.VERDE);
    private final JButton btnCarnetQr = CarnetQrDialog.boton();
    private final JButton btnDirectorio = crearBotonContorno("Ver Directorio", Estilo.VERDE);

    public Matricula() {
        this(null);
    }

    public Matricula(String idAlumnoEditar) {
        super("ERP \u00b7 Consorcio Deportivo Madrid Trujillo \u2014 Matr\u00edculas y Alumnos");
        construirInterfaz();
        Marco.instalar(this, btnMenu, btnSalir, lblLogo, lblUsuario, this::refrescar);
        // Marco.instalar aplica el estilo antiguo a todo el árbol: aquí se impone la paleta cálida.
        Tema.pulir(getContentPane());
        configurarTablasYEventos();
        if (idAlumnoEditar != null && !idAlumnoEditar.trim().isEmpty()) {
            Alumno a = DatosCompartidos.buscarAlumno(idAlumnoEditar.trim());
            if (a != null) {
                cargarAlumno(a);
            } else {
                limpiarFormulario();
            }
        } else {
            limpiarFormulario();
        }
        setSize(1300, 860);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);
    }

    // =========================================================================
    // CONSTRUCCIÓN DE LA INTERFAZ
    // =========================================================================

    private void construirInterfaz() {
        JPanel fondo = Tema.lienzo();
        fondo.add(crearCabecera(), BorderLayout.NORTH);

        JPanel cuerpo = new JPanel(new BorderLayout(0, 12));
        cuerpo.setOpaque(false);
        // el margen inferior transparente de 20 px queda bajo la barra de acciones
        cuerpo.setBorder(BorderFactory.createEmptyBorder(14, 22, Tema.MARGEN_INFERIOR, 22));
        cuerpo.add(crearBarraTitulo(), BorderLayout.NORTH);

        // Wizard: un paso visible a la vez, sin scroll
        pnlPasos.setOpaque(false);
        pnlPasos.setName("pnlHoja");

        JPanel paso1 = new JPanel(new GridBagLayout());
        paso1.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.NORTH;
        c.weightx = 1.0;
        c.gridx = 0;
        c.insets = new Insets(0, 0, 12, 0);
        c.gridy = 0;
        paso1.add(crearSeccion1(), c);
        c.gridy = 1;
        c.weighty = 1.0;
        c.insets = new Insets(0, 0, 0, 0);
        paso1.add(crearSeccion2(), c);

        pnlPasos.add(paso1, "0");
        pnlPasos.add(envolverArriba(crearSeccion3()), "1");
        pnlPasos.add(crearSeccion4(), "2");

        pnlPills.setOpaque(false);
        pnlPills.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        JPanel contenedor = new JPanel(new BorderLayout(0, 0));
        contenedor.setOpaque(false);
        JPanel centro = new JPanel(new BorderLayout());
        centro.setOpaque(false);
        centro.add(pnlPills, BorderLayout.NORTH);
        centro.add(pnlPasos, BorderLayout.CENTER);
        centro.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        contenedor.add(centro, BorderLayout.CENTER);
        contenedor.add(crearBarraAcciones(), BorderLayout.SOUTH);
        irAPaso(0);

        cuerpo.add(contenedor, BorderLayout.CENTER);
        fondo.add(cuerpo, BorderLayout.CENTER);
        setContentPane(fondo);
    }

    private JPanel crearCabecera() {
        lblLogo.setIcon(Estilo.logo(40));
        return Tema.cabecera(lblLogo, lblUsuario, btnMenu, btnSalir);
    }

    private JPanel crearBarraTitulo() {
        JPanel p = new JPanel(new BorderLayout(12, 0));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0));
        p.add(Tema.titulo("Matrículas y Alumnos", "matricula"), BorderLayout.CENTER);
        p.add(lblCodigoAlumno, BorderLayout.EAST);
        return p;
    }

    // -------------------------------------------------------------------------
    // SECCIÓN 1: DATOS DEL ALUMNO
    // -------------------------------------------------------------------------

    private JPanel crearSeccion1() {
        JPanel card = crearTarjetaSeccion("Datos del Alumno", null, "1");

        JPanel cuerpo = new JPanel(new BorderLayout(16, 0));
        cuerpo.setOpaque(false);

        // Campos a la izquierda/centro
        Combos.llenar(cmbSexo, Arrays.asList(
                new Opcion("M", "Masculino"),
                new Opcion("F", "Femenino")), "M");

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;
        g.insets = new Insets(4, 0, 6, 12);
        g.weightx = 1.0;

        // Fila 0: DNI + Buscar DNI, Nombres, Apellidos
        JPanel pDni = new JPanel(new BorderLayout(8, 0));
        pDni.setOpaque(false);
        pDni.add(txtDni, BorderLayout.CENTER);
        btnBuscarDni.addActionListener(e -> buscarAlumnoPorDni());
        btnBuscarDni.setPreferredSize(new Dimension(112, 36));
        txtDni.setPreferredSize(new Dimension(60, 36));
        pDni.add(btnBuscarDni, BorderLayout.EAST);

        g.gridy = 0;
        g.gridx = 0;
        g.gridwidth = 2;
        grid.add(campo("DNI del alumno (8 dígitos)", false, pDni), g);
        g.gridx = 2;
        g.gridwidth = 2;
        grid.add(campo("Nombres", true, txtNombres), g);
        g.gridx = 4;
        g.gridwidth = 2;
        grid.add(campo("Apellidos", true, txtApellidos), g);

        // Fila 1: Fecha Nac, Edad/Cat, Sexo, Celular, Correo
        g.gridy = 1;
        g.gridwidth = 1;
        g.gridx = 0;
        txtFechaNac.setMinimumSize(new Dimension(135, 36));
        grid.add(campo("Fecha de nacimiento", true, txtFechaNac), g);

        JPanel pEdad = new JPanel(new BorderLayout());
        pEdad.setOpaque(false);
        pEdad.setPreferredSize(new Dimension(60, 36));
        lblEdadCat.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));
        pEdad.add(lblEdadCat, BorderLayout.CENTER);
        g.gridx = 1;
        grid.add(campo("Edad / Categoría (auto)", false, pEdad), g);

        g.gridx = 2;
        grid.add(campo("Sexo", true, cmbSexo), g);
        g.gridx = 3;
        grid.add(campo("Celular / WhatsApp", false, txtCelular), g);
        g.gridx = 4;
        g.gridwidth = 2;
        grid.add(campo("Correo electrónico", false, txtCorreo), g);

        // Fila 2: Seguro médico, Contacto emergencia (Nombre y Teléfono)
        g.gridy = 2;
        g.gridwidth = 2;
        g.gridx = 0;
        grid.add(campo("Seguro médico (EsSalud, SIS, EPS, etc.)", false, txtSeguro), g);
        g.gridx = 2;
        grid.add(campo("Contacto de emergencia (Nombre)", false, txtEmergNombre), g);
        g.gridx = 4;
        grid.add(campo("Contacto de emergencia (Teléfono)", false, txtEmergTel), g);

        cuerpo.add(grid, BorderLayout.CENTER);

        // Derecha: Foto del alumno + Consentimiento Ley N° 29733
        JPanel der = new JPanel(new BorderLayout(0, 10));
        der.setOpaque(false);
        der.setPreferredSize(new Dimension(235, 200));

        JPanel pnlFotoBox = new JPanel(new BorderLayout(0, 6));
        pnlFotoBox.setOpaque(false);
        JLabel lFotoTit = Tema.etiqueta("Foto del alumno");
        lblFoto.setPreferredSize(new Dimension(225, 112));
        btnElegirFoto.addActionListener(e -> elegirFoto());
        pnlFotoBox.add(lFotoTit, BorderLayout.NORTH);
        pnlFotoBox.add(lblFoto, BorderLayout.CENTER);
        pnlFotoBox.add(btnElegirFoto, BorderLayout.SOUTH);
        der.add(pnlFotoBox, BorderLayout.CENTER);

        chkConsentimiento.setOpaque(false);
        chkConsentimiento.setForeground(Tema.TEXTO);
        chkConsentimiento.setFont(Estilo.normal(12.5f));
        chkConsentimiento.setText("<html><body style='width:165px'>Consentimiento de protección de datos personales (Ley N° 29733)</body></html>");
        der.add(chkConsentimiento, BorderLayout.SOUTH);

        cuerpo.add(der, BorderLayout.EAST);
        card.add(cuerpo, BorderLayout.CENTER);
        return card;
    }

    // -------------------------------------------------------------------------
    // SECCIÓN 2: DATOS DEL APODERADO
    // -------------------------------------------------------------------------

    private JPanel crearSeccion2() {
        JPanel card = crearTarjetaSeccion("Datos del Apoderado", null, "2");

        cmbParentesco.setEditable(true);
        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;
        g.insets = new Insets(4, 0, 6, 12);

        // Aviso visible solo si el alumno es menor de edad (ver actualizarEdadYCategoria)
        lblAvisoApoderado.setVisible(false);
        g.gridy = 0;
        g.gridx = 0;
        g.gridwidth = 4;
        g.fill = GridBagConstraints.NONE;
        grid.add(lblAvisoApoderado, g);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.gridwidth = 1;

        g.gridy = 1;
        g.gridx = 0;
        g.weightx = 0.20;
        grid.add(campo("DNI del apoderado", false, txtApodDni), g);
        g.gridx = 1;
        g.weightx = 0.40;
        grid.add(campo("Nombres y Apellidos del apoderado", false, txtApodNombre), g);
        g.gridx = 2;
        g.weightx = 0.20;
        grid.add(campo("Parentesco", false, cmbParentesco), g);
        g.gridx = 3;
        g.weightx = 0.20;
        g.insets = new Insets(4, 0, 6, 0);
        grid.add(campo("Celular del apoderado", false, txtApodCelular), g);

        card.add(grid, BorderLayout.CENTER);
        return card;
    }

    // -------------------------------------------------------------------------
    // SECCIÓN 3: INSCRIPCIÓN, SEDE Y HORARIO
    // -------------------------------------------------------------------------

    private JPanel crearSeccion3() {
        JPanel card = crearTarjetaSeccion("Sede, Deporte y Horario", null, "3");

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;
        g.insets = new Insets(4, 0, 6, 12);
        g.weightx = 1.0;

        // Fila 0: Sede principal | Deporte/Disciplina
        g.gridy = 0;
        g.gridx = 0;
        grid.add(campo("Sede principal", true, cmbSedePrincipal), g);
        g.gridx = 1;
        g.insets = new Insets(4, 0, 6, 0);
        grid.add(campo("Deporte / Disciplina", true, cmbDeporte), g);

        // Fila 1: Horario + Badge Cupos disponibles
        JPanel pHor = campo("Horario de entrenamiento", true, cmbHorario);
        java.awt.Component etiquetaHor = ((BorderLayout) pHor.getLayout()).getLayoutComponent(BorderLayout.NORTH);
        pHor.remove(etiquetaHor);
        lblCupos.setBorder(BorderFactory.createEmptyBorder(3, 12, 3, 12));
        JPanel cabHor = new JPanel(new BorderLayout(8, 0));
        cabHor.setOpaque(false);
        cabHor.add(etiquetaHor, BorderLayout.WEST);
        cabHor.add(lblCupos, BorderLayout.EAST);
        pHor.add(cabHor, BorderLayout.NORTH);

        g.gridy = 1;
        g.gridx = 0;
        g.gridwidth = 2;
        grid.add(pHor, g);

        // Fila 2: Sedes habilitadas para asistir (chips multiselección)
        JPanel pMulti = new JPanel(new BorderLayout(0, 8));
        pMulti.setOpaque(false);
        JPanel pAdd = new JPanel(new BorderLayout(8, 0));
        pAdd.setOpaque(false);
        pAdd.add(cmbAgregarSede, BorderLayout.CENTER);
        btnAddSedeHab.addActionListener(e -> agregarSedeHabilitada());
        pAdd.add(btnAddSedeHab, BorderLayout.EAST);
        pMulti.add(pAdd, BorderLayout.NORTH);

        pnlChipsSedes.setPreferredSize(new Dimension(200, 52));
        pMulti.add(pnlChipsSedes, BorderLayout.CENTER);

        g.gridy = 2;
        g.gridx = 0;
        g.gridwidth = 2;
        grid.add(campo("Sedes habilitadas para asistir", false, pMulti), g);

        // Fila 3: Condición | Modalidad | Estado
        JPanel pFila3 = new JPanel(new GridLayout(1, 3, 12, 0));
        pFila3.setOpaque(false);
        pFila3.add(campo("Condición / Beca", false, cmbCondicion));
        pFila3.add(campo("Modalidad", true, cmbModalidad));
        pFila3.add(campo("Estado", true, cmbEstado));
        g.gridy = 3;
        g.gridx = 0;
        g.gridwidth = 2;
        grid.add(pFila3, g);

        card.add(grid, BorderLayout.CENTER);
        return card;
    }

    // -------------------------------------------------------------------------
    // SECCIÓN 4: FACTURACIÓN Y CRONOGRAMA DE PENSIONES
    // -------------------------------------------------------------------------

    private JPanel crearSeccion4() {
        JPanel card = crearTarjetaSeccion("Plan y Cronograma de Pensiones", null, "4");

        Combos.llenar(cmbPlanMeses, Arrays.asList(
                new Opcion("1", "Plan mensual (1 mes)"),
                new Opcion("2", "Plan bimestral (2 meses)"),
                new Opcion("3", "Plan trimestral (3 meses)"),
                new Opcion("6", "Plan semestral (6 meses)"),
                new Opcion("12", "Plan anual (12 meses)")), "2");

        JPanel cuerpo = new JPanel(new BorderLayout(18, 0));
        cuerpo.setOpaque(false);

        // Izquierda: Campos de facturación
        JPanel izq = new JPanel(new GridBagLayout());
        izq.setOpaque(false);
        izq.setPreferredSize(new Dimension(255, 250));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;
        g.weightx = 1.0;
        g.insets = new Insets(2, 0, 6, 0);

        g.gridy = 0;
        izq.add(campo("Plan / Meses contratados", true, cmbPlanMeses), g);

        JPanel pCostos = new JPanel(new GridLayout(1, 2, 10, 0));
        pCostos.setOpaque(false);
        pCostos.add(campo("Matrícula (S/)", true, txtCostoMat));
        pCostos.add(campo("Mensualidad (S/)", true, txtCostoMensual));
        g.gridy = 1;
        izq.add(pCostos, g);

        izq.add(campo(lblEtPagoHoy, txtPagoHoy), cursorFila(g, 2));
        izq.add(campo("Método de pago", true, cmbMetodoPago), cursorFila(g, 3));

        g.gridy = 4;
        g.weighty = 1.0;
        g.insets = new Insets(4, 0, 0, 0);
        izq.add(lblPagadoAcum, g);

        cuerpo.add(izq, BorderLayout.WEST);

        // Derecha: Tabla Cronograma de cuotas generado automáticamente
        JPanel der = new JPanel(new BorderLayout(0, 10));
        der.setOpaque(false);

        JLabel lCrono = Tema.tituloSeccion("Cronograma de cuotas generado automáticamente");
        lCrono.setFont(Estilo.negrita(13.5f));
        lCrono.putClientProperty("tema.fuente", Estilo.negrita(13.5f));
        btnCobrarCuota.addActionListener(e -> cobrarCuotaSeleccionada());
        der.add(lCrono, BorderLayout.NORTH);

        tblCuotas.setName("tblCuotas");
        der.add(Estilo.scroll(tblCuotas, 190), BorderLayout.CENTER);

        JPanel pieCrono = new JPanel(new BorderLayout(0, 8));
        pieCrono.setOpaque(false);
        JPanel filaCobro = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        filaCobro.setOpaque(false);
        filaCobro.add(btnCobrarCuota);
        pieCrono.add(lblTotalProyectado, BorderLayout.NORTH);
        pieCrono.add(filaCobro, BorderLayout.SOUTH);
        der.add(pieCrono, BorderLayout.SOUTH);

        cuerpo.add(der, BorderLayout.CENTER);
        card.add(cuerpo, BorderLayout.CENTER);
        return card;
    }

    /** Muestra el paso indicado y repinta las pastillas (la activa va rellena). */
    private void irAPaso(int paso) {
        pasoActual = Math.max(0, Math.min(PASOS.length - 1, paso));
        cardsPasos.show(pnlPasos, String.valueOf(pasoActual));
        pnlPills.removeAll();
        for (int i = 0; i < PASOS.length; i++) {
            final int destino = i;
            JButton b = i == pasoActual ? crearBotonRelleno(PASOS[i], Estilo.VERDE) : crearBotonContorno(PASOS[i], Estilo.VERDE);
            b.addActionListener(e -> irAPaso(destino));
            pnlPills.add(b);
        }
        btnAnterior.setEnabled(pasoActual > 0);
        btnSiguiente.setEnabled(pasoActual < PASOS.length - 1);
        pnlPills.revalidate();
        pnlPills.repaint();
    }

    private static JPanel envolverArriba(JPanel p) {
        JPanel w = new JPanel(new BorderLayout());
        w.setOpaque(false);
        w.add(p, BorderLayout.NORTH);
        return w;
    }

    /** Fija la fila del GridBag y devuelve las mismas restricciones (para encadenar en {@code add}). */
    private static GridBagConstraints cursorFila(GridBagConstraints g, int fila) {
        g.gridy = fila;
        return g;
    }

    private JPanel crearBarraAcciones() {
        JPanel pie = new Tema.Tarjeta(new BorderLayout(10, 0));
        pie.setName("tarjetaAcciones");
        pie.setBorder(BorderFactory.createEmptyBorder(12, 18, 14, 18));

        JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        izq.setOpaque(false);
        btnDirectorio.addActionListener(e -> Ventanas.irA("dir", this));
        btnAnterior.addActionListener(e -> irAPaso(pasoActual - 1));
        btnSiguiente.addActionListener(e -> irAPaso(pasoActual + 1));
        izq.add(btnDirectorio);
        izq.add(btnAnterior);
        izq.add(btnSiguiente);
        pie.add(izq, BorderLayout.WEST);

        JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        der.setOpaque(false);
        btnRegistrar.addActionListener(e -> guardarMatricula());
        btnLimpiar.addActionListener(e -> limpiarFormulario());
        btnFichaPdf.addActionListener(e -> abrirFichaPdf());
        der.add(btnRegistrar);
        der.add(btnLimpiar);
        btnCarnetQr.addActionListener(e -> abrirCarnetQr());
        der.add(btnFichaPdf);
        der.add(btnCarnetQr);
        pie.add(der, BorderLayout.EAST);

        return pie;
    }

    /** Tarjeta Bento de una sección: título con marca dorada, aviso opcional, número de paso y un separador sutil. */
    private static JPanel crearTarjetaSeccion(String titulo, String subtitulo, String numero) {
        JPanel card = new Tema.Tarjeta(new BorderLayout(0, 12));
        card.setName("tarjetaSec" + numero);
        card.setBorder(BorderFactory.createEmptyBorder(14, 18, 16, 18));

        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setOpaque(false);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.SEPARADOR),
                BorderFactory.createEmptyBorder(0, 0, 10, 0)));

        JPanel izq = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        izq.setOpaque(false);
        izq.add(Tema.tituloSeccion(titulo));
        if (subtitulo != null && !subtitulo.isEmpty()) {
            izq.add(new Tema.PildoraLabel(subtitulo, Tema.CORAL, Tema.TEXTO_CORAL));
        }
        bar.add(izq, BorderLayout.WEST);

        card.add(bar, BorderLayout.NORTH);
        return card;
    }

    // =========================================================================
    // CONFIGURACIÓN DE TABLA Y EVENTOS REACTIVOS
    // =========================================================================

    private void configurarTablasYEventos() {
        Tema.tabla(tblCuotas, 38);
        Estilo.anchos(tblCuotas, 65, 95, 90, 115);
        tblCuotas.getColumnModel().getColumn(3).setCellRenderer(new Tema.InsigniaCelda());

        txtFechaNac.addActionListener(e -> actualizarEdadYCategoria());
        txtFechaNac.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                actualizarEdadYCategoria();
            }
        });

        cmbSedePrincipal.addActionListener(e -> {
            if (!cargando) {
                String sede = Combos.clave(cmbSedePrincipal);
                if (!sede.isEmpty()) {
                    sedesHabilitadas.add(sede);
                    redibujarChipsSedes();
                }
                cargarHorariosFiltrados(null);
            }
        });
        cmbDeporte.addActionListener(e -> {
            if (!cargando) {
                cargarHorariosFiltrados(null);
            }
        });
        cmbHorario.addActionListener(e -> {
            if (!cargando) {
                actualizarBadgeCupos();
            }
        });
        cmbCondicion.addActionListener(e -> {
            if (!cargando) {
                aplicarReglaCondicion();
                recalcularCronograma();
            }
        });
        cmbPlanMeses.addActionListener(e -> {
            if (!cargando) {
                recalcularCronograma();
            }
        });

        DocumentListener dlFact = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                if (!cargando) {
                    recalcularCronograma();
                }
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                if (!cargando) {
                    recalcularCronograma();
                }
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                if (!cargando) {
                    recalcularCronograma();
                }
            }
        };
        txtCostoMat.getDocument().addDocumentListener(dlFact);
        txtCostoMensual.getDocument().addDocumentListener(dlFact);
        txtPagoHoy.getDocument().addDocumentListener(dlFact);
    }

    // =========================================================================
    // CARGA Y REFRESCO
    // =========================================================================

    private void refrescar() {
        cargando = true;
        try {
            String sedeSel = Combos.clave(cmbSedePrincipal);
            String depSel = Combos.clave(cmbDeporte);
            String horSel = Combos.clave(cmbHorario);

            List<Opcion> opsSedes = new ArrayList<>();
            for (Sede s : DatosCompartidos.SEDES) {
                if (s.isActiva() || s.getId().equals(sedeSel)) {
                    opsSedes.add(new Opcion(s.getId(), s.getNombre()));
                }
            }
            Combos.llenar(cmbSedePrincipal, opsSedes, sedeSel);
            Combos.llenar(cmbAgregarSede, opsSedes, null);

            List<Opcion> opsDeps = new ArrayList<>();
            for (Deporte d : DatosCompartidos.DEPORTES) {
                opsDeps.add(new Opcion(d.getId(), d.getNombre()));
            }
            Combos.llenar(cmbDeporte, opsDeps, depSel);

            cargarHorariosFiltrados(horSel);
            if (editAlumnoId != null) {
                Alumno a = DatosCompartidos.buscarAlumno(editAlumnoId);
                if (a != null) {
                    // Otro equipo pudo cobrar una cuota: el cronograma visible no debe quedar atrasado.
                    recalcularCronograma();
                    lblPagadoAcum.setText("Pagado acumulado: " + Formato.dinero(a.getMontoPagado())
                            + "  \u00b7  Deuda: " + Formato.dinero(Math.max(0, a.getDeuda())));
                }
            }
        } finally {
            cargando = false;
        }
    }

    private void cargarHorariosFiltrados(String preferido) {
        String sedeId = Combos.clave(cmbSedePrincipal);
        String depId = Combos.clave(cmbDeporte);
        Map<String, Cupos.Estado> cupos = DatosCompartidos.consultarCupos();
        List<Opcion> ops = new ArrayList<>();
        for (Horario h : DatosCompartidos.HORARIOS) {
            if (!sedeId.isEmpty() && !sedeId.equals(h.getSedeId())) {
                continue;
            }
            if (!depId.isEmpty() && !depId.equals(h.getDeporteId())) {
                continue;
            }
            Cupos.Estado c = cupos.get(h.getId());
            ops.add(new Opcion(h.getId(), "CAT-" + h.getCategoria() + " \u00b7 "
                    + h.getDiasSemana() + " (" + h.getRango() + ")"
                    + (c != null && c.getDisponibles() == 0 ? " \u00b7 LLENO" : "")));
        }
        if (ops.isEmpty()) {
            ops.add(new Opcion("", "Sin horarios para esta sede y deporte"));
        }
        Combos.llenar(cmbHorario, ops, preferido);
        actualizarBadgeCupos(cupos);
    }

    private void actualizarBadgeCupos() {
        actualizarBadgeCupos(DatosCompartidos.consultarCupos());
    }

    private void actualizarBadgeCupos(Map<String, Cupos.Estado> cupos) {
        Cupos.Estado estado = cupos.get(Combos.clave(cmbHorario));
        if (estado == null) {
            lblCupos.setEstilo("Cupos disponibles: \u2014", Tema.ARENA, Tema.TEXTO_SUAVE);
            return;
        }
        int disponibles = estado.getDisponibles();
        String texto = "Cupos disponibles: " + disponibles + "/" + estado.getMaximo();
        if (disponibles == 0 && !Cupos.bloquearSobrecupo()) {
            // aforo referencial: se advierte en ambar pero se permite matricular
            lblCupos.setEstilo("Sobrecupo permitido (" + estado.getOcupados() + "/" + estado.getMaximo() + ")",
                    Tema.CREMA, Tema.TEXTO_CREMA);
        } else if (disponibles == 0) {
            lblCupos.setEstilo(texto, Tema.CORAL, Tema.TEXTO_CORAL);
        } else if (disponibles <= 2) {
            lblCupos.setEstilo(texto, Tema.CREMA, Tema.TEXTO_CREMA);
        } else {
            lblCupos.setEstilo(texto, Tema.MENTA, Tema.VERDE);
        }
    }

    private void actualizarEdadYCategoria() {
        LocalDate nac = txtFechaNac.getFecha();
        if (nac == null || nac.isAfter(LocalDate.now())) {
            lblEdadCat.setText("\u2014");
            return;
        }
        int edad = Period.between(nac, LocalDate.now()).getYears();
        lblAvisoApoderado.setVisible(edad < 18);
        lblEdadCat.setText(edad + " a\u00f1os \u00b7 CAT-" + nac.getYear());
    }

    private void aplicarReglaCondicion() {
        String cond = String.valueOf(cmbCondicion.getSelectedItem());
        if ("Becado".equals(cond)) {
            txtCostoMat.setText("0.00");
            txtCostoMensual.setText("0.00");
        } else if ("Media Beca".equals(cond)) {
            double mens = Formato.numero(txtCostoMensual.getText());
            if (mens == 0 || mens == 90.0) {
                txtCostoMensual.setText("45.00");
            }
        } else if (Formato.numero(txtCostoMensual.getText()) == 0) {
            txtCostoMat.setText("50.00");
            txtCostoMensual.setText("90.00");
        }
    }

    // =========================================================================
    // SEDES HABILITADAS (CHIPS)
    // =========================================================================

    private void agregarSedeHabilitada() {
        String sid = Combos.clave(cmbAgregarSede);
        if (sid.isEmpty()) {
            return;
        }
        sedesHabilitadas.add(sid);
        redibujarChipsSedes();
    }

    private void redibujarChipsSedes() {
        pnlChipsSedes.removeAll();
        String principal = Combos.clave(cmbSedePrincipal);
        if (!principal.isEmpty()) {
            sedesHabilitadas.add(principal);
        }
        for (final String sid : sedesHabilitadas) {
            JPanel chip = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4)) {
                @Override
                protected void paintComponent(Graphics g0) {
                    Graphics2D g = (Graphics2D) g0.create();
                    Tema.calidad(g);
                    g.setColor(new Color(0xCDE5D6));
                    g.fill(new java.awt.geom.RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), getHeight(), getHeight()));
                    g.dispose();
                }
            };
            chip.setOpaque(false);
            chip.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
            JLabel l = new JLabel(DatosCompartidos.nombreSede(sid));
            l.setFont(Estilo.negrita(12));
            l.setForeground(Tema.VERDE_OSC);
            chip.add(l);
            if (!sid.equals(principal)) {
                JLabel x = new JLabel("\u00d7");
                x.setFont(Estilo.negrita(13));
                x.setForeground(Tema.TEXTO_CORAL);
                x.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                x.setToolTipText("Quitar sede habilitada");
                x.addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override
                    public void mouseClicked(java.awt.event.MouseEvent e) {
                        sedesHabilitadas.remove(sid);
                        redibujarChipsSedes();
                    }
                });
                chip.add(x);
            }
            pnlChipsSedes.add(chip);
        }
        pnlChipsSedes.revalidate();
        pnlChipsSedes.repaint();
    }

    // =========================================================================
    // CRONOGRAMA AUTOMÁTICO DE CUOTAS
    // =========================================================================

    private void recalcularCronograma() {
        int meses = Math.max(1, Formato.entero(Combos.clave(cmbPlanMeses)));
        double mat = Math.max(0.0, Formato.numero(txtCostoMat.getText()));
        double mens = Math.max(0.0, Formato.numero(txtCostoMensual.getText()));
        double pagoHoy = Math.max(0.0, Formato.numero(txtPagoHoy.getText()));
        double totalProy = mat + mens * meses;

        double pagadoTotal = pagoHoy;
        LocalDate fechaBase = LocalDate.now();
        if (editAlumnoId != null) {
            Alumno a = DatosCompartidos.buscarAlumno(editAlumnoId);
            if (a != null) {
                pagadoTotal = a.getMontoPagado() + pagoHoy;
                if (a.getFechaRegistro() != null) {
                    fechaBase = a.getFechaRegistro();
                }
            }
        }

        // Si estamos editando y ya existen cuotas guardadas con igual cantidad de meses y monto, respeta sus estados
        List<CuotaPension> existentes = editAlumnoId == null ? new ArrayList<>()
                : DatosCompartidos.listarCuotasAlumno(editAlumnoId);
        boolean usarExistentes = !existentes.isEmpty() && existentes.size() == meses
                && Math.abs(existentes.get(0).getMonto() - mens) < 0.01 && pagoHoy == 0.0;

        cuotasActuales.clear();
        if (usarExistentes) {
            cuotasActuales.addAll(existentes);
        } else {
            double saldoParaCuotas = Math.max(0.0, pagadoTotal - mat);
            String medio = String.valueOf(cmbMetodoPago.getSelectedItem());
            for (int i = 1; i <= meses; i++) {
                LocalDate venc = fechaBase.plusMonths(i - 1);
                String estado = CuotaPension.ESTADO_PENDIENTE;
                LocalDate fPago = null;
                String mPago = "";
                if (mens <= 0.005 || saldoParaCuotas + 0.005 >= mens) {
                    estado = CuotaPension.ESTADO_PAGADA;
                    fPago = LocalDate.now();
                    mPago = medio;
                    saldoParaCuotas = Math.max(0.0, saldoParaCuotas - mens);
                } else if (venc.isBefore(LocalDate.now())) {
                    estado = CuotaPension.ESTADO_VENCIDA;
                }
                cuotasActuales.add(new CuotaPension(0, editAlumnoId == null ? "" : editAlumnoId,
                        i, venc, mens, estado, fPago, mPago));
            }
        }

        List<Object[]> filas = new ArrayList<>();
        for (CuotaPension cp : cuotasActuales) {
            filas.add(new Object[]{
                cp.getNumeroCuota(),
                Formato.fecha(cp.getFechaVencimiento()),
                Formato.dinero(cp.getMonto()),
                cp.getEstado()
            });
        }
        modCuotas.setFilas(filas);
        double deuda = Math.max(0.0, totalProy - pagadoTotal);
        lblTotalProyectado.setEstilo("Total proyectado: " + Formato.dinero(totalProy)
                + "   \u00b7   Saldo pendiente: " + Formato.dinero(deuda),
                deuda > 0.005 ? Tema.CREMA : Tema.MENTA, deuda > 0.005 ? Tema.TEXTO_CREMA : Tema.VERDE);
        lblPagadoAcum.setText("Pagado acumulado: " + Formato.dinero(pagadoTotal));
        btnCobrarCuota.setEnabled(editAlumnoId != null && !cuotasActuales.isEmpty());
    }

    private void cobrarCuotaSeleccionada() {
        if (editAlumnoId == null) {
            aviso("Primero registra al alumno para poder cobrar cuotas individuales.");
            return;
        }
        int fv = tblCuotas.getSelectedRow();
        if (fv < 0) {
            aviso("Selecciona una cuota pendiente de la tabla.");
            return;
        }
        int fm = tblCuotas.convertRowIndexToModel(fv);
        if (fm < 0 || fm >= cuotasActuales.size()) {
            return;
        }
        CuotaPension cp = cuotasActuales.get(fm);
        if (CuotaPension.ESTADO_PAGADA.equals(cp.getEstado())) {
            aviso("La cuota #" + cp.getNumeroCuota() + " ya se encuentra pagada.");
            return;
        }
        Alumno a = DatosCompartidos.buscarAlumno(editAlumnoId);
        if (a == null) {
            return;
        }
        String medio = String.valueOf(cmbMetodoPago.getSelectedItem());
        int r = com.cdtm.erp.ui.ModernDialog.option(this,
                "\u00bfRegistrar el cobro de la Cuota #" + cp.getNumeroCuota() + " por "
                + Formato.dinero(cp.getMonto()) + " (" + medio + ") para " + a.getNombreCompleto() + "?",
                "Cobrar cuota de pensi\u00f3n", JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        if (cp.getId() > 0) {
            DatosCompartidos.marcarCuotaPagada(cp.getId(), LocalDate.now(), medio);
        } else {
            cp.setEstado(CuotaPension.ESTADO_PAGADA);
            cp.setFechaPago(LocalDate.now());
            cp.setMedioPago(medio);
            DatosCompartidos.reemplazarCuotasAlumno(a.getId(), cuotasActuales);
        }
        // Guardar la cuota recargó las listas: el abono va sobre el alumno vigente.
        a = DatosCompartidos.buscarAlumno(editAlumnoId);
        if (a == null) {
            return;
        }
        a.setMontoPagado(a.getMontoPagado() + cp.getMonto());
        DatosCompartidos.CAJA.add(new MovimientoCaja(
                LocalDate.now(),
                a.getSedeId(),
                MovimientoCaja.INGRESO,
                "Pensi\u00f3n mensual (Cuota #" + cp.getNumeroCuota() + ")",
                a.getId() + " \u00b7 " + a.getNombreCompleto(),
                cp.getMonto(),
                "cuota|" + a.getId() + "|" + cp.getNumeroCuota(),
                medio));
        DatosCompartidos.notificarCambio();
        cargarAlumno(DatosCompartidos.buscarAlumno(editAlumnoId));
    }

    // =========================================================================
    // CRUD: CARGAR, BUSCAR POR DNI, LIMPIAR Y GUARDAR
    // =========================================================================

    private void buscarAlumnoPorDni() {
        String dni = txtDni.getText().trim();
        if (dni.isEmpty()) {
            aviso("Escribe un DNI de 8 d\u00edgitos para buscar.");
            return;
        }
        Alumno a = DatosCompartidos.buscarAlumnoPorDni(dni);
        if (a == null) {
            com.cdtm.erp.ui.ModernDialog.message(this, "No hay un alumno registrado con el DNI " + dni
                    + ". Puedes continuar con su matr\u00edcula.", "B\u00fasqueda por DNI",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            cargarAlumno(a);
        }
    }

    private void limpiarFormulario() {
        cargando = true;
        try {
            editAlumnoId = null;
            rutaFoto = "";
            actualizarVistaFoto("");
            lblCodigoAlumno.setText("Nuevo alumno \u00b7 C\u00f3digo: " + Correlativos.PENDIENTE);
            permitirCarnet(false);
            txtDni.setText("");
            txtNombres.setText("");
            txtApellidos.setText("");
            txtFechaNac.setFecha(LocalDate.now().minusYears(12));
            actualizarEdadYCategoria();
            Combos.llenar(cmbSexo, Arrays.asList(
                    new Opcion("M", "Masculino"), new Opcion("F", "Femenino")), "M");
            txtCelular.setText("");
            txtCorreo.setText("");
            txtSeguro.setText("");
            txtEmergNombre.setText("");
            txtEmergTel.setText("");
            chkConsentimiento.setSelected(false);

            txtApodDni.setText("");
            txtApodNombre.setText("");
            cmbParentesco.setSelectedIndex(0);
            txtApodCelular.setText("");

            sedesHabilitadas.clear();
            String sedeDef = Combos.clave(cmbSedePrincipal);
            if (!sedeDef.isEmpty()) {
                sedesHabilitadas.add(sedeDef);
            }
            redibujarChipsSedes();
            cargarHorariosFiltrados(null);

            cmbCondicion.setSelectedItem("Ninguna");
            cmbModalidad.setSelectedItem("Formativo");
            cmbEstado.setSelectedItem(Alumno.ESTADO_ACTIVO);

            Combos.llenar(cmbPlanMeses, Arrays.asList(
                    new Opcion("1", "Plan mensual (1 mes)"),
                    new Opcion("2", "Plan bimestral (2 meses)"),
                    new Opcion("3", "Plan trimestral (3 meses)"),
                    new Opcion("6", "Plan semestral (6 meses)"),
                    new Opcion("12", "Plan anual (12 meses)")), "2");
            txtCostoMat.setText("50.00");
            txtCostoMensual.setText("90.00");
            lblEtPagoHoy.setText("Monto a pagar hoy (S/)");
            txtPagoHoy.setText("0.00");
            cmbMetodoPago.setSelectedItem("Efectivo");
            btnRegistrar.setText("Registrar Alumno y Matr\u00edcula");
        } finally {
            cargando = false;
        }
        recalcularCronograma();
    }

    /**
     * Nueva matrícula precargada con lo que el padre llenó en el pre-registro web. Lo que falta queda
     * en rojo suave para completarlo en recepción.
     */
    public void precargar(com.cdtm.erp.model.PreRegistro p) {
        limpiarFormulario();
        cargando = true;
        try {
            lblCodigoAlumno.setText("Nuevo alumno (pre-registro " + p.codigo + ") · Código: " + Correlativos.PENDIENTE);
            txtDni.setText(p.dni);
            txtNombres.setText(p.nombres);
            txtApellidos.setText(p.apellidos);
            try {
                LocalDate nac = Formato.leerFecha(p.fechaNacimiento);
                if (nac != null) {
                    txtFechaNac.setFecha(nac);
                }
            } catch (RuntimeException fechaInvalida) {
                // se deja la fecha por defecto y queda marcada como faltante
            }
            actualizarEdadYCategoria();
            Combos.llenar(cmbSexo, Arrays.asList(
                    new Opcion("M", "Masculino"), new Opcion("F", "Femenino")), "F".equals(p.sexo) ? "F" : "M");
            txtCelular.setText(p.celularAlumno.isEmpty() ? p.celular : p.celularAlumno);
            txtCorreo.setText(p.correo);
            txtSeguro.setText(p.seguro);
            txtEmergNombre.setText(p.emergenciaNombre);
            txtEmergTel.setText(p.emergenciaTelefono);
            chkConsentimiento.setSelected(p.consentimiento);
            try {
                rutaFoto = com.cdtm.erp.service.PreRegistroService.guardarFoto(p.fotoBase64,
                        java.nio.file.Paths.get(System.getProperty("user.home"), ".cdtm_erp", "fotos"), p.codigo);
            } catch (IOException fotoNoGuardada) {
                rutaFoto = "";   // se puede elegir la foto a mano en recepcion
            }
            actualizarVistaFoto(rutaFoto);
            txtApodDni.setText(p.dniApoderado);
            txtApodNombre.setText(p.apoderado);
            if (!p.parentesco.isEmpty()) {
                cmbParentesco.setSelectedItem(p.parentesco);
            }
            txtApodCelular.setText(p.celular);
            if (!p.sedeId.isEmpty()) {
                Combos.llenar(cmbSedePrincipal, opcionesSedesActuales(p.sedeId), p.sedeId);
                sedesHabilitadas.clear();
                sedesHabilitadas.add(p.sedeId);
                sedesHabilitadas.addAll(com.cdtm.erp.service.PreRegistroService.sedesHabilitadas(p));
                redibujarChipsSedes();
            }
            if (!p.deporteId.isEmpty()) {
                Combos.llenar(cmbDeporte, opcionesDeportesActuales(), p.deporteId);
            }
            cargarHorariosFiltrados(p.horarioId.isEmpty() ? null : p.horarioId);
            if (!p.modalidadFormativa.isEmpty()) {
                cmbModalidad.setSelectedItem(p.modalidadFormativa);
            }
            if (p.planMeses > 0) {   // Opcion compara por clave; 0 = a definir, se deja el plan por defecto
                cmbPlanMeses.setSelectedItem(new Opcion(String.valueOf(p.planMeses), ""));
            }
            // Condicion / Beca, Estado, montos y pago quedan con los valores por defecto para la administradora.
        } finally {
            cargando = false;
        }
        recalcularCronograma();
        Color faltante = new Color(0xFDE4E1);
        for (String c : com.cdtm.erp.service.PreRegistroService.camposFaltantes(p)) {
            javax.swing.JComponent comp = "dni".equals(c) ? txtDni : "sexo".equals(c) ? cmbSexo
                    : "fecha_nacimiento".equals(c) ? txtFechaNac : "deporte".equals(c) ? cmbDeporte
                    : "sede".equals(c) ? cmbSedePrincipal : "horario".equals(c) ? cmbHorario
                    : "apoderado".equals(c) ? txtApodNombre
                    : "celular".equals(c) ? txtCelular : "correo".equals(c) ? txtCorreo : txtSeguro;
            Color original = comp.getBackground();
            comp.setBackground(faltante);
            comp.setToolTipText("Dato no enviado por el padre: completar en recepción");
            Runnable limpiar = () -> {
                comp.setBackground(original);
                comp.setToolTipText(null);
            };
            if (comp instanceof javax.swing.text.JTextComponent) {
                ((javax.swing.text.JTextComponent) comp).getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
                    @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { limpiar.run(); }
                    @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { limpiar.run(); }
                    @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { }
                });
            } else if (comp instanceof javax.swing.JComboBox) {
                ((javax.swing.JComboBox<?>) comp).addActionListener(e -> limpiar.run());
            }
        }
    }

    private void cargarAlumno(Alumno a) {
        if (a == null) {
            return;
        }
        cargando = true;
        try {
            editAlumnoId = a.getId();
            permitirCarnet(true);
            rutaFoto = a.getFoto() == null ? "" : a.getFoto();
            actualizarVistaFoto(rutaFoto);
            lblCodigoAlumno.setText("Editando alumno: " + a.getId() + " \u00b7 " + a.getNombreCompleto());

            txtDni.setText(nz(a.getDni()));
            txtNombres.setText(nz(a.getNombres()));
            txtApellidos.setText(nz(a.getApellidos()));
            txtFechaNac.setFecha(a.getFechaNacimiento());
            actualizarEdadYCategoria();
            Combos.llenar(cmbSexo, Arrays.asList(
                    new Opcion("M", "Masculino"), new Opcion("F", "Femenino")), nz(a.getSexo()).isEmpty() ? "M" : a.getSexo());
            txtCelular.setText(nz(a.getCelular()));
            txtCorreo.setText(nz(a.getCorreo()));
            txtSeguro.setText(nz(a.getSeguro()));
            txtEmergNombre.setText(a.getContactoEmergenciaNombre());
            txtEmergTel.setText(a.getContactoEmergenciaTel());
            chkConsentimiento.setSelected(a.isConsentimientoDatos());

            txtApodDni.setText(a.getApoderadoDni());
            txtApodNombre.setText(nz(a.getApoderado()));
            cmbParentesco.setSelectedItem(a.getApoderadoParentesco().isEmpty() ? "Madre" : a.getApoderadoParentesco());
            txtApodCelular.setText(nz(a.getCelular()));

            Combos.llenar(cmbSedePrincipal, opcionesSedesActuales(a.getSedeId()), a.getSedeId());
            Combos.llenar(cmbDeporte, opcionesDeportesActuales(), a.getDeporteId());
            cargarHorariosFiltrados(a.getHorarioId());

            sedesHabilitadas.clear();
            if (a.getSedesHabilitadas() != null && !a.getSedesHabilitadas().isEmpty()) {
                sedesHabilitadas.addAll(a.getSedesHabilitadas());
            } else if (a.getSedeId() != null && !a.getSedeId().isEmpty()) {
                sedesHabilitadas.add(a.getSedeId());
            }
            redibujarChipsSedes();

            cmbCondicion.setSelectedItem(nz(a.getCondicion()).isEmpty() ? "Ninguna" : a.getCondicion());
            cmbModalidad.setSelectedItem(nz(a.getModalidad()).isEmpty() ? "Formativo" : a.getModalidad());
            cmbEstado.setSelectedItem(nz(a.getEstado()).isEmpty() ? Alumno.ESTADO_ACTIVO : a.getEstado());

            String mStr = String.valueOf(Math.max(1, a.getMeses()));
            List<Opcion> planes = new ArrayList<>(Arrays.asList(
                    new Opcion("1", "Plan mensual (1 mes)"),
                    new Opcion("2", "Plan bimestral (2 meses)"),
                    new Opcion("3", "Plan trimestral (3 meses)"),
                    new Opcion("6", "Plan semestral (6 meses)"),
                    new Opcion("12", "Plan anual (12 meses)")));
            if (!Arrays.asList("1", "2", "3", "6", "12").contains(mStr)) {
                planes.add(new Opcion(mStr, "Plan personalizado (" + mStr + " meses)"));
            }
            Combos.llenar(cmbPlanMeses, planes, mStr);

            txtCostoMat.setText(String.format(Locale.US, "%.2f", a.getCostoMatricula()));
            txtCostoMensual.setText(String.format(Locale.US, "%.2f", a.getCostoMensualidad()));
            lblEtPagoHoy.setText("Abono adicional hoy (S/)");
            txtPagoHoy.setText("0.00");
            cmbMetodoPago.setSelectedItem(a.getMetodoPago());
            btnRegistrar.setText("Guardar cambios de Matr\u00edcula");
        } finally {
            cargando = false;
        }
        recalcularCronograma();
    }

    private void guardarMatricula() {
        String nombres = txtNombres.getText().trim();
        String apellidos = txtApellidos.getText().trim();
        String dni = txtDni.getText().trim();
        LocalDate fechaNac = txtFechaNac.getFecha();
        String sedeId = Combos.clave(cmbSedePrincipal);
        String depId = Combos.clave(cmbDeporte);
        String horarioId = Combos.clave(cmbHorario);

        if (nombres.isEmpty() || apellidos.isEmpty()) {
            aviso("Ingresa los nombres y apellidos del alumno.");
            return;
        }
        if (!com.cdtm.erp.service.PreRegistroService.validarDni(dni).isEmpty()) {
            aviso(com.cdtm.erp.service.PreRegistroService.MSG_DNI + " (o deje el campo vac\u00edo).");
            return;
        }
        if (!dni.isEmpty()) {
            Alumno dup = DatosCompartidos.buscarAlumnoPorDni(dni);
            if (dup != null && !dup.getId().equals(editAlumnoId)) {
                aviso("Ya existe otro alumno registrado con el DNI " + dni + " (" + dup.getNombreCompleto() + ").");
                return;
            }
        }
        if (fechaNac == null || fechaNac.isAfter(LocalDate.now())) {
            aviso("Ingresa una fecha de nacimiento v\u00e1lida (dd/mm/aaaa).");
            return;
        }
        if (!com.cdtm.erp.service.PreRegistroService.anioPermitido(fechaNac.getYear(), LocalDate.now().getYear())) {
            aviso(com.cdtm.erp.service.PreRegistroService.msgEdad(LocalDate.now().getYear()) + ".");
            return;
        }
        int edad = Period.between(fechaNac, LocalDate.now()).getYears();
        String apodNombre = txtApodNombre.getText().trim();
        String apodDni = txtApodDni.getText().trim();
        String apodCel = txtApodCelular.getText().trim();
        if (!apodDni.isEmpty() && !apodDni.matches("\\d{8}")) {
            aviso("El DNI del apoderado debe tener 8 d\u00edgitos.");
            return;
        }
        if (edad < 18 && apodNombre.isEmpty()) {
            aviso("El alumno es menor de edad (" + edad + " a\u00f1os): ingresa el nombre del apoderado en la Secci\u00f3n 2.");
            return;
        }
        if (sedeId.isEmpty() || depId.isEmpty()) {
            aviso("Selecciona la sede principal y el deporte.");
            return;
        }
        // Canal de contacto obligatorio: WhatsApp (9 dígitos) o correo; basta con uno de los dos.
        // Se usa el celular del alumno y, si no es utilizable, el del apoderado.
        String celAlumno = txtCelular.getText().trim();
        String celularFinal = Contactos.celularValido(celAlumno) || apodCel.isEmpty() ? celAlumno : apodCel;
        String problemaContacto = Contactos.problemaDeContacto(celularFinal, txtCorreo.getText());
        if (problemaContacto != null) {
            aviso(problemaContacto);
            (celAlumno.isEmpty() && !apodCel.isEmpty() ? txtApodCelular : txtCelular).requestFocusInWindow();
            return;
        }
        if (Contactos.celularValido(celularFinal)) {
            celularFinal = Contactos.celular(celularFinal);
        }

        double mat = Math.max(0.0, Formato.numero(txtCostoMat.getText()));
        double mens = Math.max(0.0, Formato.numero(txtCostoMensual.getText()));
        int meses = Math.max(1, Formato.entero(Combos.clave(cmbPlanMeses)));
        double pagoHoy = Math.max(0.0, Formato.numero(txtPagoHoy.getText()));
        String medioPago = String.valueOf(cmbMetodoPago.getSelectedItem());
        Object parObj = cmbParentesco.getEditor().getItem();
        String parentesco = parObj == null ? "" : parObj.toString().trim();

        boolean esNuevo = (editAlumnoId == null);
        Alumno a = esNuevo ? new Alumno() : DatosCompartidos.buscarAlumno(editAlumnoId);
        if (a == null) {
            a = new Alumno();
            esNuevo = true;
        }
        if (esNuevo) {
            a.setFechaRegistro(LocalDate.now());
            a.setMontoPagado(pagoHoy);
        } else {
            a.setMontoPagado(a.getMontoPagado() + pagoHoy);
        }

        a.setNombres(nombres);
        a.setApellidos(apellidos);
        a.setDni(dni);
        a.setSexo(Combos.clave(cmbSexo));
        a.setFechaNacimiento(fechaNac);
        a.setDeporteId(depId);
        a.setSedeId(sedeId);
        a.setHorarioId(horarioId);
        a.setFoto(rutaFoto);
        a.setSeguro(txtSeguro.getText().trim());
        a.setApoderado(apodNombre);
        a.setCelular(celularFinal);
        a.setCorreo(txtCorreo.getText().trim());
        a.setCondicion(String.valueOf(cmbCondicion.getSelectedItem()));
        a.setModalidad(String.valueOf(cmbModalidad.getSelectedItem()));
        a.setEstado(String.valueOf(cmbEstado.getSelectedItem()));
        a.setCostoMatricula(mat);
        a.setCostoMensualidad(mens);
        a.setMeses(meses);
        a.setContactoEmergenciaNombre(txtEmergNombre.getText().trim());
        a.setContactoEmergenciaTel(txtEmergTel.getText().trim());
        a.setConsentimientoDatos(chkConsentimiento.isSelected());
        a.setApoderadoDni(apodDni);
        a.setApoderadoParentesco(parentesco);
        a.setMetodoPago(medioPago);

        sedesHabilitadas.add(sedeId);
        a.setSedesHabilitadas(new ArrayList<>(sedesHabilitadas));

        MovimientoCaja pago = pagoHoy <= 0 ? null : new MovimientoCaja(
                LocalDate.now(),
                sedeId,
                MovimientoCaja.INGRESO,
                esNuevo ? "Matr\u00edcula / mensualidad" : "Abono de pensi\u00f3n",
                esNuevo ? "" : a.getId() + " \u00b7 " + a.getNombreCompleto(),
                pagoHoy,
                null,
                medioPago);

        // El cupo se decide en la base al guardar; si falla, el formulario queda intacto.
        try {
            boolean guardado = esNuevo
                    ? DatosCompartidos.registrarAlumno(a, pago)
                    : DatosCompartidos.actualizarAlumno(a, pago);
            if (!guardado) {
                return;
            }
        } catch (SinCupoException ex) {
            avisarSinCupo(ex);
            return;
        }
        recalcularCronograma();
        for (CuotaPension cp : cuotasActuales) {
            cp.setAlumnoId(a.getId());
        }
        DatosCompartidos.reemplazarCuotasAlumno(a.getId(), cuotasActuales);

        editAlumnoId = a.getId();
        cargarAlumno(DatosCompartidos.buscarAlumno(a.getId()));
        com.cdtm.erp.ui.ModernDialog.message(this,
                (esNuevo ? "Alumno matriculado correctamente con c\u00f3digo " : "Matr\u00edcula actualizada para el c\u00f3digo ")
                + a.getId() + ".",
                "Matr\u00edculas y Alumnos", JOptionPane.INFORMATION_MESSAGE);
    }

    private void avisarSinCupo(SinCupoException ex) {
        Horario h = DatosCompartidos.buscarHorario(ex.getHorarioId());
        String horario = h == null ? ex.getHorarioId()
                : "CAT-" + h.getCategoria() + " \u00b7 " + h.getDiasSemana() + " (" + h.getRango() + ")";
        com.cdtm.erp.ui.ModernDialog.message(this,
                "El horario " + horario + " ya no tiene cupos (capacidad m\u00e1xima: "
                + ex.getCupoMaximo() + " alumnos).\n"
                + "No se guard\u00f3 nada. Elige otro horario y vuelve a guardar: tus datos siguen en el formulario.",
                "Sin cupo disponible", JOptionPane.WARNING_MESSAGE);
    }

    // =========================================================================
    // FOTO Y GENERADOR DE CARNET IMPRIMIBLE / PNG
    // =========================================================================

    private void elegirFoto() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Seleccionar foto del alumno");
        fc.setFileFilter(new FileNameExtensionFilter("Im\u00e1genes (JPG, PNG)", "jpg", "jpeg", "png"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            rutaFoto = fc.getSelectedFile().getAbsolutePath();
            actualizarVistaFoto(rutaFoto);
        }
    }

    private void actualizarVistaFoto(String ruta) {
        if (ruta != null && !ruta.trim().isEmpty()) {
            File f = new File(ruta);
            if (f.isFile()) {
                try {
                    BufferedImage img = ImageIO.read(f);
                    if (img != null) {
                        lblFoto.setText("");
                        lblFoto.setIcon(new ImageIcon(Estilo.escalar(img, 104, 104)));
                        return;
                    }
                } catch (IOException ex) {
                    // silueta por defecto
                }
            }
        }
        lblFoto.setText("");
        lblFoto.setIcon(new ImageIcon(crearAvatarSilueta(104, 104)));
    }

    private static BufferedImage crearAvatarSilueta(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(0xEEF3EF));
        g2.fillRect(0, 0, w, h);
        g2.setColor(new Color(0x8E9D93));
        g2.setStroke(new BasicStroke(2.2f));
        g2.drawOval(w / 2 - 16, 18, 32, 32);
        g2.drawArc(w / 2 - 28, 55, 56, 48, 0, 180);
        g2.dispose();
        return img;
    }

    /** El carnet lleva el c\u00f3digo definitivo, que solo existe despu\u00e9s de guardar. */
    private void permitirCarnet(boolean permitir) {
        btnCarnetQr.setEnabled(permitir);
        btnFichaPdf.setEnabled(permitir);
        btnFichaPdf.setToolTipText(permitir ? null : "Guarda la matr\u00edcula para generar la ficha en PDF");
    }

    private void abrirFichaPdf() {
        Alumno a = editAlumnoId == null ? null : DatosCompartidos.buscarAlumno(editAlumnoId);
        if (a == null) {
            aviso("Primero guarda la matr\u00edcula: la ficha usa los datos ya registrados del alumno.");
            return;
        }
        AccionesPdf.ficha(this, a);
    }

    private void abrirCarnetQr() {
        Alumno a = editAlumnoId == null ? null : DatosCompartidos.buscarAlumno(editAlumnoId);
        if (a == null) {
            aviso("Primero guarda la matrícula: el QR del carnet lleva el código que se asigna al guardar.");
            return;
        }
        CarnetQrDialog.abrir(this, a);
    }

    private void abrirCarnet() {
        if (editAlumnoId == null) {
            aviso("Primero guarda la matr\u00edcula: el c\u00f3digo del carnet se asigna al guardar.");
            return;
        }
        String nom = (txtNombres.getText().trim() + " " + txtApellidos.getText().trim()).trim();
        if (nom.isEmpty()) {
            aviso("Ingresa o carga primero los datos de un alumno para generar su carnet.");
            return;
        }
        final String cod = editAlumnoId;
        final String dni = txtDni.getText().trim().isEmpty() ? "\u2014" : txtDni.getText().trim();
        final LocalDate fn = txtFechaNac.getFecha();
        final String cat = fn == null ? "\u2014" : "CAT-" + fn.getYear();
        final String dep = DatosCompartidos.nombreDeporte(Combos.clave(cmbDeporte));
        final String sede = DatosCompartidos.nombreSede(Combos.clave(cmbSedePrincipal));
        final Horario h = DatosCompartidos.buscarHorario(Combos.clave(cmbHorario));
        final String horTxt = h == null ? "Por asignar" : h.getDiasSemana() + " " + h.getRango();
        final String emerg = txtEmergTel.getText().trim().isEmpty() ? txtApodCelular.getText().trim() : txtEmergTel.getText().trim();

        final BufferedImage carnetImg = renderizarCarnet(cod, nom, dni, cat, dep, sede, horTxt, emerg, rutaFoto);

        JDialog dlg = new JDialog(this, "Carnet Oficial del Alumno \u2014 " + cod, true);
        dlg.setLayout(new BorderLayout(10, 10));
        JLabel vista = new JLabel(new ImageIcon(carnetImg), SwingConstants.CENTER);
        vista.setBorder(BorderFactory.createEmptyBorder(14, 14, 6, 14));
        dlg.add(vista, BorderLayout.CENTER);

        JPanel sur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnImprimir = crearBotonRelleno("Imprimir carnet", Estilo.VERDE);
        JButton btnPng = crearBotonContorno("Guardar PNG", Estilo.AZUL);
        JButton btnCerrar = crearBotonContorno("Cerrar", Estilo.TEXTO);

        btnImprimir.addActionListener(e -> imprimirImagen(carnetImg, "Carnet_" + cod));
        btnPng.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setDialogTitle("Guardar carnet como imagen PNG");
            fc.setFileFilter(new FileNameExtensionFilter("Imagen PNG (*.png)", "png"));
            fc.setSelectedFile(new File("carnet_" + cod + ".png"));
            if (fc.showSaveDialog(dlg) == JFileChooser.APPROVE_OPTION) {
                File f = fc.getSelectedFile();
                if (!f.getName().toLowerCase().endsWith(".png")) {
                    f = new File(f.getParentFile(), f.getName() + ".png");
                }
                try {
                    ImageIO.write(carnetImg, "png", f);
                    com.cdtm.erp.ui.ModernDialog.message(dlg, "Carnet guardado:\n" + f.getAbsolutePath(),
                            "Carnet", JOptionPane.INFORMATION_MESSAGE);
                } catch (IOException ex) {
                    aviso("No se pudo guardar el carnet: " + ex.getMessage());
                }
            }
        });
        btnCerrar.addActionListener(e -> dlg.dispose());

        sur.add(btnImprimir);
        sur.add(btnPng);
        sur.add(btnCerrar);
        dlg.add(sur, BorderLayout.SOUTH);
        Estilo.aplicar(dlg.getContentPane());
        dlg.pack();
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private static BufferedImage renderizarCarnet(String cod, String nombre, String dni, String cat,
            String deporte, String sede, String horario, String emergTel, String rutaFoto) {
        int w = 520;
        int h = 310;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Fondo blanco con borde verde redondeado
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, w - 1, h - 1, 20, 20);
        g2.setColor(Estilo.VERDE);
        g2.fillRoundRect(0, 0, w, 72, 20, 20);
        g2.fillRect(0, 52, w, 20);

        // Logo y título institucional
        ImageIcon logo = Estilo.logo(44);
        if (logo != null) {
            logo.paintIcon(null, g2, 16, 14);
        }
        g2.setColor(Color.WHITE);
        g2.setFont(Estilo.negrita(15));
        g2.drawString("CONSORCIO DEPORTIVO MADRID TRUJILLO", 142, 34);
        g2.setFont(Estilo.normal(12));
        g2.setColor(new Color(0xDFF3E6));
        g2.drawString("CARNET OFICIAL DE ALUMNO  \u00b7  TEMPORADA " + LocalDate.now().getYear(), 142, 54);

        // Foto a la izquierda
        BufferedImage foto = null;
        if (rutaFoto != null && !rutaFoto.trim().isEmpty()) {
            File f = new File(rutaFoto);
            if (f.isFile()) {
                try {
                    foto = ImageIO.read(f);
                } catch (IOException ex) {
                    foto = null;
                }
            }
        }
        BufferedImage fotoEsc = foto != null ? Estilo.escalar(foto, 118, 134) : crearAvatarSilueta(118, 134);
        g2.drawImage(fotoEsc, 22, 92, null);
        g2.setColor(Estilo.VERDE);
        g2.setStroke(new BasicStroke(2f));
        g2.drawRect(22, 92, 118, 134);

        // Código debajo de la foto
        g2.setColor(Estilo.VERDE_CLARO);
        g2.fillRoundRect(22, 234, 118, 28, 8, 8);
        g2.setColor(Estilo.VERDE_OSC);
        g2.setFont(Estilo.negrita(14));
        g2.drawString("ID: " + cod, 36, 253);

        // Datos a la derecha
        int x = 160;
        g2.setColor(Estilo.TEXTO);
        g2.setFont(Estilo.negrita(18));
        g2.drawString(nombre.length() > 28 ? nombre.substring(0, 27) + "\u2026" : nombre, x, 114);

        g2.setFont(Estilo.negrita(12));
        g2.setColor(Estilo.VERDE);
        g2.drawString(deporte.toUpperCase() + "  \u00b7  " + cat, x, 136);

        g2.setColor(Estilo.BORDE);
        g2.drawLine(x, 146, w - 22, 146);

        g2.setFont(Estilo.normal(13));
        g2.setColor(Estilo.TEXTO);
        g2.drawString("DNI: " + dni, x, 170);
        g2.drawString("Sede principal: " + sede, x, 192);
        g2.drawString("Horario: " + (horario.length() > 36 ? horario.substring(0, 35) + "\u2026" : horario), x, 214);
        g2.drawString("Emergencia: " + (emergTel.isEmpty() ? "\u2014" : emergTel), x, 236);

        // Franja inferior
        g2.setColor(Estilo.VERDE_OSC);
        g2.fillRoundRect(0, h - 34, w, 34, 20, 20);
        g2.fillRect(0, h - 34, w, 14);
        g2.setColor(Color.WHITE);
        g2.setFont(Estilo.normal(11));
        g2.drawString("Presentar este carnet al ingreso de cada entrenamiento \u00b7 Trujillo, Per\u00fa", 22, h - 13);

        g2.setColor(Estilo.VERDE);
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(1, 1, w - 3, h - 3, 20, 20);
        g2.dispose();
        return img;
    }

    private void imprimirImagen(final BufferedImage img, String nombreTrabajo) {
        PrinterJob pj = PrinterJob.getPrinterJob();
        pj.setJobName(nombreTrabajo);
        pj.setPrintable(new Printable() {
            @Override
            public int print(Graphics g, PageFormat pf, int pageIndex) throws PrinterException {
                if (pageIndex > 0) {
                    return NO_SUCH_PAGE;
                }
                Graphics2D g2 = (Graphics2D) g;
                g2.translate(pf.getImageableX(), pf.getImageableY());
                double escala = Math.min(1.0, pf.getImageableWidth() / img.getWidth());
                g2.scale(escala, escala);
                g2.drawImage(img, 10, 10, null);
                return PAGE_EXISTS;
            }
        });
        if (pj.printDialog()) {
            try {
                pj.print();
            } catch (PrinterException ex) {
                aviso("No se pudo imprimir el carnet: " + ex.getMessage());
            }
        }
    }

    // =========================================================================
    // AYUDANTES
    // =========================================================================

    private List<Opcion> opcionesSedesActuales(String incluirId) {
        List<Opcion> l = new ArrayList<>();
        for (Sede s : DatosCompartidos.SEDES) {
            if (s.isActiva() || s.getId().equals(incluirId)) {
                l.add(new Opcion(s.getId(), s.getNombre()));
            }
        }
        return l;
    }

    private List<Opcion> opcionesDeportesActuales() {
        List<Opcion> l = new ArrayList<>();
        for (Deporte d : DatosCompartidos.DEPORTES) {
            l.add(new Opcion(d.getId(), d.getNombre()));
        }
        return l;
    }

    private static JPanel campo(String etiqueta, boolean obligatorio, JComponent comp) {
        JLabel l = new JLabel(obligatorio
                ? "<html><span style='color:#1F2A22'>" + etiqueta + "</span> <span style='color:#B23A33'>*</span></html>"
                : etiqueta);
        return campo(l, comp);
    }

    /** Etiqueta atenuada encima del control; los campos de texto y listas quedan con una altura uniforme de 36 px. */
    private static JPanel campo(JLabel l, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 4));
        p.setOpaque(false);
        l.setName("lblEtTema");
        l.setFont(Estilo.normal(12f));
        l.setForeground(Tema.TEXTO_SUAVE);
        if (comp instanceof javax.swing.text.JTextComponent || comp instanceof JComboBox) {
            comp.setPreferredSize(new Dimension(comp.getPreferredSize().width, 36));
        }
        p.add(l, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private static JButton crearBotonRelleno(String texto, Color fondo) {
        return Tema.botonRelleno(texto, Tema.acento(fondo));
    }

    private static JButton crearBotonContorno(String texto, Color color) {
        return Tema.botonContorno(texto, Tema.acento(color));
    }

    private static String nz(String s) {
        return s == null ? "" : s;
    }

    private void aviso(String m) {
        com.cdtm.erp.ui.ModernDialog.message(this, m, "Matr\u00edculas y Alumnos", JOptionPane.WARNING_MESSAGE);
    }
}