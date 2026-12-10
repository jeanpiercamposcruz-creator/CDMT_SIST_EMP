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

    // Estado de edición
    private String editAlumnoId;
    private String rutaFoto = "";
    private boolean cargando = false;
    private final Set<String> sedesHabilitadas = new LinkedHashSet<>();
    private final List<CuotaPension> cuotasActuales = new ArrayList<>();

    // Sección 1: Datos del Alumno

    // Sección 2: Datos del Apoderado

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
    private int pasoActual = 0;

    // Barra inferior de acciones
    private final JButton btnCarnetQr = CarnetQrDialog.boton();

    public Matricula() {
        this(null);
    }

    public Matricula(String idAlumnoEditar) {
        initComponents();
        // Detalles que el diseñador no puede representar: iconos SVG generados, fuentes fraccionarias,
        // filtros de escritura y el botón de carnet, que lo fabrica CarnetQrDialog.
        lblLogo.setIcon(Estilo.logo(40));
        lblTitulo.setIcon(Tema.icono("matricula", 26, Tema.VERDE));
        for (JLabel l : new JLabel[]{lblHSec1, lblHSec2}) {
            l.setIcon(Tema.marcaSeccion(Tema.DORADO));
            l.putClientProperty("tema.fuente", Estilo.negrita(15f));
        }
        chkConsentimiento.setFont(Estilo.normal(12.5f));
        txtDni.digitos(8);
        txtNombres.longitud(60);
        txtApellidos.longitud(60);
        txtCelular.longitud(15);
        txtCorreo.longitud(70);
        txtSeguro.longitud(50);
        txtEmergNombre.longitud(60);
        txtEmergTel.longitud(15);
        txtApodDni.digitos(8);
        txtApodNombre.longitud(80);
        txtApodCelular.longitud(15);
        Combos.llenar(cmbSexo, Arrays.asList(
                new Opcion("M", "Masculino"),
                new Opcion("F", "Femenino")), "M");
        // Sólo se muestra cuando el alumno resulta menor de edad (ver actualizarEdadYCategoria).
        lblAvisoApoderado.setVisible(false);
        btnCarnetQr.addActionListener(e -> abrirCarnetQr());
        derAcc.add(btnCarnetQr);

        // Los pasos 2 y 3 se arman aquí: el diseñador sólo puede mostrar una tarjeta del CardLayout a la
        // vez, así que en Design se ve el paso 1, que es el que aparece al abrir la ventana.
        centro.remove(paso1);
        pnlPasos.setOpaque(false);
        pnlPasos.setName("pnlHoja");
        pnlPasos.add(paso1, "0");
        pnlPasos.add(envolverArriba(crearSeccion3()), "1");
        pnlPasos.add(crearSeccion4(), "2");
        centro.add(pnlPasos, BorderLayout.CENTER);
        irAPaso(0);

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

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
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
        cuerpo = new javax.swing.JPanel();
        barraTitulo = new javax.swing.JPanel();
        lblTitulo = new javax.swing.JLabel();
        lblCodigoAlumno = new com.cdtm.erp.util.Tema.PildoraLabel();
        contenedor = new javax.swing.JPanel();
        centro = new javax.swing.JPanel();
        pnlPills = new javax.swing.JPanel();
        paso1 = new javax.swing.JPanel();
        tarjetaSec1 = new com.cdtm.erp.util.Tema.Tarjeta();
        barSec1 = new javax.swing.JPanel();
        izqSec1 = new javax.swing.JPanel();
        lblHSec1 = new javax.swing.JLabel();
        cuerpoSec1 = new javax.swing.JPanel();
        grid = new javax.swing.JPanel();
        colDniAl = new javax.swing.JPanel();
        lblEtDniAl = new javax.swing.JLabel();
        pDni = new javax.swing.JPanel();
        txtDni = new com.cdtm.erp.util.Campo();
        btnBuscarDni = new javax.swing.JButton();
        colNombres = new javax.swing.JPanel();
        lblEtNombres = new javax.swing.JLabel();
        txtNombres = new com.cdtm.erp.util.Campo();
        colApellidos = new javax.swing.JPanel();
        lblEtApellidos = new javax.swing.JLabel();
        txtApellidos = new com.cdtm.erp.util.Campo();
        colFechaNac = new javax.swing.JPanel();
        lblEtFechaNac = new javax.swing.JLabel();
        txtFechaNac = new com.cdtm.erp.util.CampoFecha();
        colEdad = new javax.swing.JPanel();
        lblEtEdad = new javax.swing.JLabel();
        pEdad = new javax.swing.JPanel();
        lblEdadCat = new com.cdtm.erp.util.Tema.PildoraLabel();
        colSexo = new javax.swing.JPanel();
        lblEtSexo = new javax.swing.JLabel();
        cmbSexo = new javax.swing.JComboBox<>();
        colCelular = new javax.swing.JPanel();
        lblEtCelular = new javax.swing.JLabel();
        txtCelular = new com.cdtm.erp.util.Campo();
        colCorreo = new javax.swing.JPanel();
        lblEtCorreo = new javax.swing.JLabel();
        txtCorreo = new com.cdtm.erp.util.Campo();
        colSeguro = new javax.swing.JPanel();
        lblEtSeguro = new javax.swing.JLabel();
        txtSeguro = new com.cdtm.erp.util.Campo();
        colEmergNombre = new javax.swing.JPanel();
        lblEtEmergNombre = new javax.swing.JLabel();
        txtEmergNombre = new com.cdtm.erp.util.Campo();
        colEmergTel = new javax.swing.JPanel();
        lblEtEmergTel = new javax.swing.JLabel();
        txtEmergTel = new com.cdtm.erp.util.Campo();
        der = new javax.swing.JPanel();
        pnlFotoBox = new javax.swing.JPanel();
        lblEtFoto = new javax.swing.JLabel();
        lblFoto = new com.cdtm.erp.util.Tema.FotoRedondeada();
        btnElegirFoto = new javax.swing.JButton();
        chkConsentimiento = new javax.swing.JCheckBox();
        tarjetaSec2 = new com.cdtm.erp.util.Tema.Tarjeta();
        barSec2 = new javax.swing.JPanel();
        izqSec2 = new javax.swing.JPanel();
        lblHSec2 = new javax.swing.JLabel();
        gridSec2 = new javax.swing.JPanel();
        lblAvisoApoderado = new com.cdtm.erp.util.Tema.PildoraLabel();
        colApodDni = new javax.swing.JPanel();
        lblEtApodDni = new javax.swing.JLabel();
        txtApodDni = new com.cdtm.erp.util.Campo();
        colApodNombre = new javax.swing.JPanel();
        lblEtApodNombre = new javax.swing.JLabel();
        txtApodNombre = new com.cdtm.erp.util.Campo();
        colParentesco = new javax.swing.JPanel();
        lblEtParentesco = new javax.swing.JLabel();
        cmbParentesco = new javax.swing.JComboBox<>();
        colApodCelular = new javax.swing.JPanel();
        lblEtApodCelular = new javax.swing.JLabel();
        txtApodCelular = new com.cdtm.erp.util.Campo();
        pieAcciones = new com.cdtm.erp.util.Tema.Tarjeta();
        izqAcc = new javax.swing.JPanel();
        btnDirectorio = new javax.swing.JButton();
        btnAnterior = new javax.swing.JButton();
        btnSiguiente = new javax.swing.JButton();
        derAcc = new javax.swing.JPanel();
        btnRegistrar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        btnFichaPdf = new javax.swing.JButton();

        setTitle("ERP · Consorcio Deportivo Madrid Trujillo — Matrículas y Alumnos");

        fondo.setBackground(new java.awt.Color(243, 240, 232));
        fondo.setLayout(new java.awt.BorderLayout());

        pnlCabecera.setBackground(new java.awt.Color(250, 249, 245));
        pnlCabecera.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 2, 0, new java.awt.Color(221, 194, 136)), javax.swing.BorderFactory.createEmptyBorder(8, 18, 8, 18)));
        pnlCabecera.setName("pnlCabeceraTema");
        pnlCabecera.setLayout(new java.awt.BorderLayout(12, 0));

        lblLogo.setIcon(new javax.swing.ImageIcon(getClass().getResource("/recursos/logo_40.png"))); // NOI18N
        pnlCabecera.add(lblLogo, java.awt.BorderLayout.WEST);

        pnlCabeceraDer.setOpaque(false);
        pnlCabeceraDer.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 10, 4));

        lblUsuario.setForeground(new java.awt.Color(107, 111, 99));
        pnlCabeceraDer.add(lblUsuario);

        btnMenu.setBackground(new java.awt.Color(250, 249, 245));
        btnMenu.setForeground(new java.awt.Color(27, 101, 53));
        btnMenu.setText("← Menú");
        btnMenu.setOpaque(false);
        pnlCabeceraDer.add(btnMenu);

        btnSalir.setBackground(new java.awt.Color(250, 249, 245));
        btnSalir.setForeground(new java.awt.Color(27, 101, 53));
        btnSalir.setText("Salir");
        btnSalir.setOpaque(false);
        pnlCabeceraDer.add(btnSalir);

        pnlCabecera.add(pnlCabeceraDer, java.awt.BorderLayout.EAST);

        fondo.add(pnlCabecera, java.awt.BorderLayout.NORTH);

        cuerpo.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 22, 20, 22));
        cuerpo.setOpaque(false);
        cuerpo.setLayout(new java.awt.BorderLayout(0, 12));

        barraTitulo.setBorder(javax.swing.BorderFactory.createEmptyBorder(2, 0, 0, 0));
        barraTitulo.setOpaque(false);
        barraTitulo.setLayout(new java.awt.BorderLayout(12, 0));

        lblTitulo.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        lblTitulo.setForeground(new java.awt.Color(31, 42, 34));
        lblTitulo.setText("Matrículas y Alumnos");
        lblTitulo.setIconTextGap(12);
        lblTitulo.setName("lblTituloTema");
        barraTitulo.add(lblTitulo, java.awt.BorderLayout.CENTER);

        lblCodigoAlumno.setForeground(new java.awt.Color(27, 101, 53));
        lblCodigoAlumno.setText("Nuevo registro");
        lblCodigoAlumno.setFondo(new java.awt.Color(227, 239, 231));
        barraTitulo.add(lblCodigoAlumno, java.awt.BorderLayout.EAST);

        cuerpo.add(barraTitulo, java.awt.BorderLayout.NORTH);

        contenedor.setOpaque(false);
        contenedor.setLayout(new java.awt.BorderLayout());

        centro.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 12, 0));
        centro.setOpaque(false);
        centro.setLayout(new java.awt.BorderLayout());

        pnlPills.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 10, 0));
        pnlPills.setOpaque(false);
        pnlPills.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));
        centro.add(pnlPills, java.awt.BorderLayout.NORTH);

        paso1.setOpaque(false);
        paso1.setLayout(new java.awt.GridBagLayout());

        tarjetaSec1.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 16, 18));
        tarjetaSec1.setName("tarjetaSec1");
        tarjetaSec1.setLayout(new java.awt.BorderLayout(0, 12));

        barSec1.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(233, 228, 217)), javax.swing.BorderFactory.createEmptyBorder(0, 0, 10, 0)));
        barSec1.setOpaque(false);
        barSec1.setLayout(new java.awt.BorderLayout(10, 0));

        izqSec1.setOpaque(false);
        izqSec1.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 12, 0));

        lblHSec1.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblHSec1.setForeground(new java.awt.Color(31, 42, 34));
        lblHSec1.setText("Datos del Alumno");
        lblHSec1.setIconTextGap(10);
        lblHSec1.setName("lblNegSeccion");
        izqSec1.add(lblHSec1);

        barSec1.add(izqSec1, java.awt.BorderLayout.WEST);

        tarjetaSec1.add(barSec1, java.awt.BorderLayout.NORTH);

        cuerpoSec1.setOpaque(false);
        cuerpoSec1.setLayout(new java.awt.BorderLayout(16, 0));

        grid.setOpaque(false);
        grid.setLayout(new java.awt.GridBagLayout());

        colDniAl.setOpaque(false);
        colDniAl.setLayout(new java.awt.BorderLayout(0, 4));

        lblEtDniAl.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtDniAl.setForeground(new java.awt.Color(107, 111, 99));
        lblEtDniAl.setText("DNI del alumno (8 dígitos)");
        lblEtDniAl.setName("lblEtTema");
        colDniAl.add(lblEtDniAl, java.awt.BorderLayout.NORTH);

        pDni.setOpaque(false);
        pDni.setLayout(new java.awt.BorderLayout(8, 0));

        txtDni.setPreferredSize(new java.awt.Dimension(60, 36));
        pDni.add(txtDni, java.awt.BorderLayout.CENTER);

        btnBuscarDni.setBackground(new java.awt.Color(250, 249, 245));
        btnBuscarDni.setForeground(new java.awt.Color(27, 101, 53));
        btnBuscarDni.setText("Buscar DNI");
        btnBuscarDni.setOpaque(false);
        btnBuscarDni.setPreferredSize(new java.awt.Dimension(112, 36));
        btnBuscarDni.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBuscarDniActionPerformed(evt);
            }
        });
        pDni.add(btnBuscarDni, java.awt.BorderLayout.EAST);

        colDniAl.add(pDni, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 12);
        gridBagConstraints.weightx = 1.0;
        grid.add(colDniAl, gridBagConstraints);

        colNombres.setOpaque(false);
        colNombres.setLayout(new java.awt.BorderLayout(0, 4));

        lblEtNombres.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtNombres.setForeground(new java.awt.Color(107, 111, 99));
        lblEtNombres.setText("<html><span style='color:#1F2A22'>Nombres</span> <span style='color:#B23A33'>*</span></html>");
        lblEtNombres.setName("lblEtTema");
        colNombres.add(lblEtNombres, java.awt.BorderLayout.NORTH);

        txtNombres.setPreferredSize(new java.awt.Dimension(19, 36));
        colNombres.add(txtNombres, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 12);
        gridBagConstraints.weightx = 1.0;
        grid.add(colNombres, gridBagConstraints);

        colApellidos.setOpaque(false);
        colApellidos.setLayout(new java.awt.BorderLayout(0, 4));

        lblEtApellidos.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtApellidos.setForeground(new java.awt.Color(107, 111, 99));
        lblEtApellidos.setText("<html><span style='color:#1F2A22'>Apellidos</span> <span style='color:#B23A33'>*</span></html>");
        lblEtApellidos.setName("lblEtTema");
        colApellidos.add(lblEtApellidos, java.awt.BorderLayout.NORTH);

        txtApellidos.setPreferredSize(new java.awt.Dimension(19, 36));
        colApellidos.add(txtApellidos, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 4;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 12);
        gridBagConstraints.weightx = 1.0;
        grid.add(colApellidos, gridBagConstraints);

        colFechaNac.setOpaque(false);
        colFechaNac.setLayout(new java.awt.BorderLayout(0, 4));

        lblEtFechaNac.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtFechaNac.setForeground(new java.awt.Color(107, 111, 99));
        lblEtFechaNac.setText("<html><span style='color:#1F2A22'>Fecha de nacimiento</span> <span style='color:#B23A33'>*</span></html>");
        lblEtFechaNac.setName("lblEtTema");
        colFechaNac.add(lblEtFechaNac, java.awt.BorderLayout.NORTH);

        txtFechaNac.setMinimumSize(new java.awt.Dimension(135, 36));
        txtFechaNac.setPreferredSize(new java.awt.Dimension(141, 36));
        txtFechaNac.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtFechaNacActionPerformed(evt);
            }
        });
        colFechaNac.add(txtFechaNac, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 12);
        gridBagConstraints.weightx = 1.0;
        grid.add(colFechaNac, gridBagConstraints);

        colEdad.setOpaque(false);
        colEdad.setLayout(new java.awt.BorderLayout(0, 4));

        lblEtEdad.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtEdad.setForeground(new java.awt.Color(107, 111, 99));
        lblEtEdad.setText("Edad / Categoría (auto)");
        lblEtEdad.setName("lblEtTema");
        colEdad.add(lblEtEdad, java.awt.BorderLayout.NORTH);

        pEdad.setOpaque(false);
        pEdad.setPreferredSize(new java.awt.Dimension(60, 36));
        pEdad.setLayout(new java.awt.BorderLayout());

        lblEdadCat.setForeground(new java.awt.Color(18, 71, 37));
        lblEdadCat.setText("—");
        lblEdadCat.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 4, 6, 4));
        lblEdadCat.setFondo(new java.awt.Color(227, 239, 231));
        pEdad.add(lblEdadCat, java.awt.BorderLayout.CENTER);

        colEdad.add(pEdad, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 12);
        gridBagConstraints.weightx = 1.0;
        grid.add(colEdad, gridBagConstraints);

        colSexo.setOpaque(false);
        colSexo.setLayout(new java.awt.BorderLayout(0, 4));

        lblEtSexo.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtSexo.setForeground(new java.awt.Color(107, 111, 99));
        lblEtSexo.setText("<html><span style='color:#1F2A22'>Sexo</span> <span style='color:#B23A33'>*</span></html>");
        lblEtSexo.setName("lblEtTema");
        colSexo.add(lblEtSexo, java.awt.BorderLayout.NORTH);

        cmbSexo.setPreferredSize(new java.awt.Dimension(86, 36));
        colSexo.add(cmbSexo, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 12);
        gridBagConstraints.weightx = 1.0;
        grid.add(colSexo, gridBagConstraints);

        colCelular.setOpaque(false);
        colCelular.setLayout(new java.awt.BorderLayout(0, 4));

        lblEtCelular.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtCelular.setForeground(new java.awt.Color(107, 111, 99));
        lblEtCelular.setText("Celular / WhatsApp");
        lblEtCelular.setName("lblEtTema");
        colCelular.add(lblEtCelular, java.awt.BorderLayout.NORTH);

        txtCelular.setPreferredSize(new java.awt.Dimension(19, 36));
        colCelular.add(txtCelular, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 12);
        gridBagConstraints.weightx = 1.0;
        grid.add(colCelular, gridBagConstraints);

        colCorreo.setOpaque(false);
        colCorreo.setLayout(new java.awt.BorderLayout(0, 4));

        lblEtCorreo.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtCorreo.setForeground(new java.awt.Color(107, 111, 99));
        lblEtCorreo.setText("Correo electrónico");
        lblEtCorreo.setName("lblEtTema");
        colCorreo.add(lblEtCorreo, java.awt.BorderLayout.NORTH);

        txtCorreo.setPreferredSize(new java.awt.Dimension(19, 36));
        colCorreo.add(txtCorreo, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 4;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 12);
        gridBagConstraints.weightx = 1.0;
        grid.add(colCorreo, gridBagConstraints);

        colSeguro.setOpaque(false);
        colSeguro.setLayout(new java.awt.BorderLayout(0, 4));

        lblEtSeguro.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtSeguro.setForeground(new java.awt.Color(107, 111, 99));
        lblEtSeguro.setText("Seguro médico (EsSalud, SIS, EPS, etc.)");
        lblEtSeguro.setName("lblEtTema");
        colSeguro.add(lblEtSeguro, java.awt.BorderLayout.NORTH);

        txtSeguro.setPreferredSize(new java.awt.Dimension(19, 36));
        colSeguro.add(txtSeguro, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 12);
        gridBagConstraints.weightx = 1.0;
        grid.add(colSeguro, gridBagConstraints);

        colEmergNombre.setOpaque(false);
        colEmergNombre.setLayout(new java.awt.BorderLayout(0, 4));

        lblEtEmergNombre.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtEmergNombre.setForeground(new java.awt.Color(107, 111, 99));
        lblEtEmergNombre.setText("Contacto de emergencia (Nombre)");
        lblEtEmergNombre.setName("lblEtTema");
        colEmergNombre.add(lblEtEmergNombre, java.awt.BorderLayout.NORTH);

        txtEmergNombre.setPreferredSize(new java.awt.Dimension(19, 36));
        colEmergNombre.add(txtEmergNombre, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 12);
        gridBagConstraints.weightx = 1.0;
        grid.add(colEmergNombre, gridBagConstraints);

        colEmergTel.setOpaque(false);
        colEmergTel.setLayout(new java.awt.BorderLayout(0, 4));

        lblEtEmergTel.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtEmergTel.setForeground(new java.awt.Color(107, 111, 99));
        lblEtEmergTel.setText("Contacto de emergencia (Teléfono)");
        lblEtEmergTel.setName("lblEtTema");
        colEmergTel.add(lblEtEmergTel, java.awt.BorderLayout.NORTH);

        txtEmergTel.setPreferredSize(new java.awt.Dimension(19, 36));
        colEmergTel.add(txtEmergTel, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 4;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridwidth = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 12);
        gridBagConstraints.weightx = 1.0;
        grid.add(colEmergTel, gridBagConstraints);

        cuerpoSec1.add(grid, java.awt.BorderLayout.CENTER);

        der.setOpaque(false);
        der.setPreferredSize(new java.awt.Dimension(235, 200));
        der.setLayout(new java.awt.BorderLayout(0, 10));

        pnlFotoBox.setOpaque(false);
        pnlFotoBox.setLayout(new java.awt.BorderLayout(0, 6));

        lblEtFoto.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtFoto.setForeground(new java.awt.Color(107, 111, 99));
        lblEtFoto.setText("Foto del alumno");
        lblEtFoto.setName("lblEtTema");
        pnlFotoBox.add(lblEtFoto, java.awt.BorderLayout.NORTH);

        lblFoto.setPreferredSize(new java.awt.Dimension(225, 112));
        pnlFotoBox.add(lblFoto, java.awt.BorderLayout.CENTER);

        btnElegirFoto.setBackground(new java.awt.Color(250, 249, 245));
        btnElegirFoto.setForeground(new java.awt.Color(27, 101, 53));
        btnElegirFoto.setText("Elegir foto...");
        btnElegirFoto.setOpaque(false);
        btnElegirFoto.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnElegirFotoActionPerformed(evt);
            }
        });
        pnlFotoBox.add(btnElegirFoto, java.awt.BorderLayout.SOUTH);

        der.add(pnlFotoBox, java.awt.BorderLayout.CENTER);

        chkConsentimiento.setForeground(new java.awt.Color(31, 42, 34));
        chkConsentimiento.setText("<html><body style='width:165px'>Consentimiento de protección de datos personales (Ley N° 29733)</body></html>");
        chkConsentimiento.setOpaque(false);
        der.add(chkConsentimiento, java.awt.BorderLayout.SOUTH);

        cuerpoSec1.add(der, java.awt.BorderLayout.EAST);

        tarjetaSec1.add(cuerpoSec1, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.insets = new java.awt.Insets(0, 0, 12, 0);
        gridBagConstraints.weightx = 1.0;
        paso1.add(tarjetaSec1, gridBagConstraints);

        tarjetaSec2.setBorder(javax.swing.BorderFactory.createEmptyBorder(14, 18, 16, 18));
        tarjetaSec2.setName("tarjetaSec2");
        tarjetaSec2.setLayout(new java.awt.BorderLayout(0, 12));

        barSec2.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 1, 0, new java.awt.Color(233, 228, 217)), javax.swing.BorderFactory.createEmptyBorder(0, 0, 10, 0)));
        barSec2.setOpaque(false);
        barSec2.setLayout(new java.awt.BorderLayout(10, 0));

        izqSec2.setOpaque(false);
        izqSec2.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 12, 0));

        lblHSec2.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        lblHSec2.setForeground(new java.awt.Color(31, 42, 34));
        lblHSec2.setText("Datos del Apoderado");
        lblHSec2.setIconTextGap(10);
        lblHSec2.setName("lblNegSeccion");
        izqSec2.add(lblHSec2);

        barSec2.add(izqSec2, java.awt.BorderLayout.WEST);

        tarjetaSec2.add(barSec2, java.awt.BorderLayout.NORTH);

        gridSec2.setOpaque(false);
        gridSec2.setLayout(new java.awt.GridBagLayout());

        lblAvisoApoderado.setForeground(new java.awt.Color(178, 58, 51));
        lblAvisoApoderado.setText("Alumno menor de edad: el apoderado es obligatorio");
        lblAvisoApoderado.setFondo(new java.awt.Color(249, 228, 226));
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.gridwidth = 4;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 12);
        gridSec2.add(lblAvisoApoderado, gridBagConstraints);

        colApodDni.setOpaque(false);
        colApodDni.setLayout(new java.awt.BorderLayout(0, 4));

        lblEtApodDni.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtApodDni.setForeground(new java.awt.Color(107, 111, 99));
        lblEtApodDni.setText("DNI del apoderado");
        lblEtApodDni.setName("lblEtTema");
        colApodDni.add(lblEtApodDni, java.awt.BorderLayout.NORTH);

        txtApodDni.setPreferredSize(new java.awt.Dimension(19, 36));
        colApodDni.add(txtApodDni, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 12);
        gridBagConstraints.weightx = 0.2;
        gridSec2.add(colApodDni, gridBagConstraints);

        colApodNombre.setOpaque(false);
        colApodNombre.setLayout(new java.awt.BorderLayout(0, 4));

        lblEtApodNombre.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtApodNombre.setForeground(new java.awt.Color(107, 111, 99));
        lblEtApodNombre.setText("Nombres y Apellidos del apoderado");
        lblEtApodNombre.setName("lblEtTema");
        colApodNombre.add(lblEtApodNombre, java.awt.BorderLayout.NORTH);

        txtApodNombre.setPreferredSize(new java.awt.Dimension(19, 36));
        colApodNombre.add(txtApodNombre, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 1;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 12);
        gridBagConstraints.weightx = 0.4;
        gridSec2.add(colApodNombre, gridBagConstraints);

        colParentesco.setOpaque(false);
        colParentesco.setLayout(new java.awt.BorderLayout(0, 4));

        lblEtParentesco.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtParentesco.setForeground(new java.awt.Color(107, 111, 99));
        lblEtParentesco.setText("Parentesco");
        lblEtParentesco.setName("lblEtTema");
        colParentesco.add(lblEtParentesco, java.awt.BorderLayout.NORTH);

        cmbParentesco.setEditable(true);
        cmbParentesco.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Madre", "Padre", "Tutor legal", "Abuelo / Abuela", "Hermano(a) mayor", "Otro" }));
        cmbParentesco.setPreferredSize(new java.awt.Dimension(136, 36));
        colParentesco.add(cmbParentesco, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 12);
        gridBagConstraints.weightx = 0.2;
        gridSec2.add(colParentesco, gridBagConstraints);

        colApodCelular.setOpaque(false);
        colApodCelular.setLayout(new java.awt.BorderLayout(0, 4));

        lblEtApodCelular.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblEtApodCelular.setForeground(new java.awt.Color(107, 111, 99));
        lblEtApodCelular.setText("Celular del apoderado");
        lblEtApodCelular.setName("lblEtTema");
        colApodCelular.add(lblEtApodCelular, java.awt.BorderLayout.NORTH);

        txtApodCelular.setPreferredSize(new java.awt.Dimension(19, 36));
        colApodCelular.add(txtApodCelular, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        gridBagConstraints.insets = new java.awt.Insets(4, 0, 6, 0);
        gridBagConstraints.weightx = 0.2;
        gridSec2.add(colApodCelular, gridBagConstraints);

        tarjetaSec2.add(gridSec2, java.awt.BorderLayout.CENTER);

        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 1;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTH;
        gridBagConstraints.weightx = 1.0;
        gridBagConstraints.weighty = 1.0;
        paso1.add(tarjetaSec2, gridBagConstraints);

        centro.add(paso1, java.awt.BorderLayout.CENTER);

        contenedor.add(centro, java.awt.BorderLayout.CENTER);

        pieAcciones.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 18, 14, 18));
        pieAcciones.setName("tarjetaAcciones");
        pieAcciones.setLayout(new java.awt.BorderLayout(10, 0));

        izqAcc.setOpaque(false);
        izqAcc.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 8, 0));

        btnDirectorio.setBackground(new java.awt.Color(250, 249, 245));
        btnDirectorio.setForeground(new java.awt.Color(27, 101, 53));
        btnDirectorio.setText("Ver Directorio");
        btnDirectorio.setOpaque(false);
        btnDirectorio.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnDirectorioActionPerformed(evt);
            }
        });
        izqAcc.add(btnDirectorio);

        btnAnterior.setBackground(new java.awt.Color(250, 249, 245));
        btnAnterior.setForeground(new java.awt.Color(27, 101, 53));
        btnAnterior.setText("← Anterior");
        btnAnterior.setOpaque(false);
        btnAnterior.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAnteriorActionPerformed(evt);
            }
        });
        izqAcc.add(btnAnterior);

        btnSiguiente.setBackground(new java.awt.Color(250, 249, 245));
        btnSiguiente.setForeground(new java.awt.Color(27, 101, 53));
        btnSiguiente.setText("Siguiente →");
        btnSiguiente.setOpaque(false);
        btnSiguiente.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSiguienteActionPerformed(evt);
            }
        });
        izqAcc.add(btnSiguiente);

        pieAcciones.add(izqAcc, java.awt.BorderLayout.WEST);

        derAcc.setOpaque(false);
        derAcc.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 0));

        btnRegistrar.setBackground(new java.awt.Color(27, 101, 53));
        btnRegistrar.setForeground(new java.awt.Color(255, 255, 255));
        btnRegistrar.setText("Registrar Alumno y Matrícula");
        btnRegistrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRegistrarActionPerformed(evt);
            }
        });
        derAcc.add(btnRegistrar);

        btnLimpiar.setBackground(new java.awt.Color(250, 249, 245));
        btnLimpiar.setForeground(new java.awt.Color(27, 101, 53));
        btnLimpiar.setText("Limpiar formulario");
        btnLimpiar.setOpaque(false);
        btnLimpiar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLimpiarActionPerformed(evt);
            }
        });
        derAcc.add(btnLimpiar);

        btnFichaPdf.setBackground(new java.awt.Color(250, 249, 245));
        btnFichaPdf.setForeground(new java.awt.Color(27, 101, 53));
        btnFichaPdf.setText("Ficha PDF");
        btnFichaPdf.setOpaque(false);
        btnFichaPdf.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnFichaPdfActionPerformed(evt);
            }
        });
        derAcc.add(btnFichaPdf);

        pieAcciones.add(derAcc, java.awt.BorderLayout.EAST);

        contenedor.add(pieAcciones, java.awt.BorderLayout.SOUTH);

        cuerpo.add(contenedor, java.awt.BorderLayout.CENTER);

        fondo.add(cuerpo, java.awt.BorderLayout.CENTER);

        getContentPane().add(fondo, java.awt.BorderLayout.CENTER);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnBuscarDniActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarDniActionPerformed
        buscarAlumnoPorDni();
    }//GEN-LAST:event_btnBuscarDniActionPerformed

    private void txtFechaNacActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtFechaNacActionPerformed
        actualizarEdadYCategoria();
    }//GEN-LAST:event_txtFechaNacActionPerformed

    private void btnElegirFotoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnElegirFotoActionPerformed
        elegirFoto();
    }//GEN-LAST:event_btnElegirFotoActionPerformed

    private void btnDirectorioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDirectorioActionPerformed
        Ventanas.irA("dir", this);
    }//GEN-LAST:event_btnDirectorioActionPerformed

    private void btnAnteriorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAnteriorActionPerformed
        irAPaso(pasoActual - 1);
    }//GEN-LAST:event_btnAnteriorActionPerformed

    private void btnSiguienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSiguienteActionPerformed
        irAPaso(pasoActual + 1);
    }//GEN-LAST:event_btnSiguienteActionPerformed

    private void btnRegistrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRegistrarActionPerformed
        guardarMatricula();
    }//GEN-LAST:event_btnRegistrarActionPerformed

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpiarFormulario();
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnFichaPdfActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnFichaPdfActionPerformed
        abrirFichaPdf();
    }//GEN-LAST:event_btnFichaPdfActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel barSec1;
    private javax.swing.JPanel barSec2;
    private javax.swing.JPanel barraTitulo;
    private javax.swing.JButton btnAnterior;
    private javax.swing.JButton btnBuscarDni;
    private javax.swing.JButton btnDirectorio;
    private javax.swing.JButton btnElegirFoto;
    private javax.swing.JButton btnFichaPdf;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnMenu;
    private javax.swing.JButton btnRegistrar;
    private javax.swing.JButton btnSalir;
    private javax.swing.JButton btnSiguiente;
    private javax.swing.JPanel centro;
    private javax.swing.JCheckBox chkConsentimiento;
    private javax.swing.JComboBox<String> cmbParentesco;
    private javax.swing.JComboBox<com.cdtm.erp.util.Opcion> cmbSexo;
    private javax.swing.JPanel colApellidos;
    private javax.swing.JPanel colApodCelular;
    private javax.swing.JPanel colApodDni;
    private javax.swing.JPanel colApodNombre;
    private javax.swing.JPanel colCelular;
    private javax.swing.JPanel colCorreo;
    private javax.swing.JPanel colDniAl;
    private javax.swing.JPanel colEdad;
    private javax.swing.JPanel colEmergNombre;
    private javax.swing.JPanel colEmergTel;
    private javax.swing.JPanel colFechaNac;
    private javax.swing.JPanel colNombres;
    private javax.swing.JPanel colParentesco;
    private javax.swing.JPanel colSeguro;
    private javax.swing.JPanel colSexo;
    private javax.swing.JPanel contenedor;
    private javax.swing.JPanel cuerpo;
    private javax.swing.JPanel cuerpoSec1;
    private javax.swing.JPanel der;
    private javax.swing.JPanel derAcc;
    private javax.swing.JPanel fondo;
    private javax.swing.JPanel grid;
    private javax.swing.JPanel gridSec2;
    private javax.swing.JPanel izqAcc;
    private javax.swing.JPanel izqSec1;
    private javax.swing.JPanel izqSec2;
    private com.cdtm.erp.util.Tema.PildoraLabel lblAvisoApoderado;
    private com.cdtm.erp.util.Tema.PildoraLabel lblCodigoAlumno;
    private com.cdtm.erp.util.Tema.PildoraLabel lblEdadCat;
    private javax.swing.JLabel lblEtApellidos;
    private javax.swing.JLabel lblEtApodCelular;
    private javax.swing.JLabel lblEtApodDni;
    private javax.swing.JLabel lblEtApodNombre;
    private javax.swing.JLabel lblEtCelular;
    private javax.swing.JLabel lblEtCorreo;
    private javax.swing.JLabel lblEtDniAl;
    private javax.swing.JLabel lblEtEdad;
    private javax.swing.JLabel lblEtEmergNombre;
    private javax.swing.JLabel lblEtEmergTel;
    private javax.swing.JLabel lblEtFechaNac;
    private javax.swing.JLabel lblEtFoto;
    private javax.swing.JLabel lblEtNombres;
    private javax.swing.JLabel lblEtParentesco;
    private javax.swing.JLabel lblEtSeguro;
    private javax.swing.JLabel lblEtSexo;
    private com.cdtm.erp.util.Tema.FotoRedondeada lblFoto;
    private javax.swing.JLabel lblHSec1;
    private javax.swing.JLabel lblHSec2;
    private javax.swing.JLabel lblLogo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JLabel lblUsuario;
    private javax.swing.JPanel pDni;
    private javax.swing.JPanel pEdad;
    private javax.swing.JPanel paso1;
    private com.cdtm.erp.util.Tema.Tarjeta pieAcciones;
    private javax.swing.JPanel pnlCabecera;
    private javax.swing.JPanel pnlCabeceraDer;
    private javax.swing.JPanel pnlFotoBox;
    private javax.swing.JPanel pnlPills;
    private com.cdtm.erp.util.Tema.Tarjeta tarjetaSec1;
    private com.cdtm.erp.util.Tema.Tarjeta tarjetaSec2;
    private com.cdtm.erp.util.Campo txtApellidos;
    private com.cdtm.erp.util.Campo txtApodCelular;
    private com.cdtm.erp.util.Campo txtApodDni;
    private com.cdtm.erp.util.Campo txtApodNombre;
    private com.cdtm.erp.util.Campo txtCelular;
    private com.cdtm.erp.util.Campo txtCorreo;
    private com.cdtm.erp.util.Campo txtDni;
    private com.cdtm.erp.util.Campo txtEmergNombre;
    private com.cdtm.erp.util.Campo txtEmergTel;
    private com.cdtm.erp.util.CampoFecha txtFechaNac;
    private com.cdtm.erp.util.Campo txtNombres;
    private com.cdtm.erp.util.Campo txtSeguro;
    // End of variables declaration//GEN-END:variables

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