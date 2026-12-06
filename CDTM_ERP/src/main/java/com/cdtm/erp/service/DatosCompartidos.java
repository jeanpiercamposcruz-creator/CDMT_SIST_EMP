package com.cdtm.erp.service;

import com.cdtm.erp.model.Alumno;
import com.cdtm.erp.model.Asistencia;
import com.cdtm.erp.model.CentroCosto;
import com.cdtm.erp.model.CertificacionPersonal;
import com.cdtm.erp.model.ContratoAlquiler;
import com.cdtm.erp.model.CuotaPension;
import com.cdtm.erp.model.Deporte;
import com.cdtm.erp.model.Horario;
import com.cdtm.erp.model.KitVenta;
import com.cdtm.erp.model.MovimientoCaja;
import com.cdtm.erp.model.Personal;
import com.cdtm.erp.model.Producto;
import com.cdtm.erp.model.Sede;
import com.cdtm.erp.model.Venta;
import com.cdtm.erp.config.ConexionDB;
import com.cdtm.erp.dao.AlumnoDAO;
import com.cdtm.erp.dao.AsistenciaDAO;
import com.cdtm.erp.dao.CentroCostoDAO;
import com.cdtm.erp.dao.CertificacionPersonalDAO;
import com.cdtm.erp.dao.ContratoAlquilerDAO;
import com.cdtm.erp.dao.CuotaPensionDAO;
import com.cdtm.erp.dao.DeporteDAO;
import com.cdtm.erp.dao.HorarioDAO;
import com.cdtm.erp.dao.KitVentaDAO;
import com.cdtm.erp.dao.MovimientoCajaDAO;
import com.cdtm.erp.dao.PersonalDAO;
import com.cdtm.erp.dao.ProductoDAO;
import com.cdtm.erp.dao.SedeDAO;
import com.cdtm.erp.dao.VentaDAO;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import javax.swing.JOptionPane;

/**
 * Puente de persistencia entre los formularios Swing / utilidades y la capa DAO V2 en SQLite.
 * Preserva 100% de compatibilidad con Sedes_final y agrega soporte completo para Personal,
 * Matrícula, Asistencia y Punto de Venta + Comprobante de Pago.
 */
public final class DatosCompartidos {

    public static final List<Sede> SEDES = new ArrayList<>();
    public static final List<Deporte> DEPORTES = new ArrayList<>();
    public static final List<Personal> PERSONAL = new ArrayList<>();
    public static final List<Horario> HORARIOS = new ArrayList<>();
    public static final List<Alumno> ALUMNOS = new ArrayList<>();
    public static final List<Asistencia> ASISTENCIAS = new ArrayList<>();
    public static final List<KitVenta> KITS = new ArrayList<>();
    public static final List<MovimientoCaja> CAJA = new ArrayList<>();
    public static final List<CentroCosto> CENTROS = new ArrayList<>();
    public static final List<ContratoAlquiler> CONTRATOS = new ArrayList<>();

    // Colecciones V2 sincronizadas con SQLite
    public static final List<CertificacionPersonal> CERTIFICACIONES = new ArrayList<>();
    public static final List<CuotaPension> CUOTAS_PENSION = new ArrayList<>();
    public static final List<Producto> PRODUCTOS = new ArrayList<>();
    public static final List<Venta> VENTAS = new ArrayList<>();

    /** Pago de campo por alumno (S/), persistido en la tabla configuracion. */
    public static double pagoCampo = 5.0;

    private static final SedeDAO SEDE_DAO = new SedeDAO();
    private static final DeporteDAO DEPORTE_DAO = new DeporteDAO();
    private static final PersonalDAO PERSONAL_DAO = new PersonalDAO();
    private static final HorarioDAO HORARIO_DAO = new HorarioDAO();
    private static final AlumnoDAO ALUMNO_DAO = new AlumnoDAO();
    private static final AsistenciaDAO ASISTENCIA_DAO = new AsistenciaDAO();
    private static final KitVentaDAO KIT_DAO = new KitVentaDAO();
    private static final MovimientoCajaDAO CAJA_DAO = new MovimientoCajaDAO();
    private static final CentroCostoDAO CENTRO_DAO = new CentroCostoDAO();
    private static final ContratoAlquilerDAO CONTRATO_DAO = new ContratoAlquilerDAO();
    private static final CertificacionPersonalDAO CERTIFICACION_DAO = new CertificacionPersonalDAO();
    private static final CuotaPensionDAO CUOTA_DAO = new CuotaPensionDAO();
    private static final ProductoDAO PRODUCTO_DAO = new ProductoDAO();
    private static final VentaDAO VENTA_DAO = new VentaDAO();

    private static final Map<String, String> SNAP_SEDES = new HashMap<>();
    private static final Map<String, String> SNAP_DEPORTES = new HashMap<>();
    private static final Map<String, String> SNAP_PERSONAL = new HashMap<>();
    private static final Map<String, String> SNAP_HORARIOS = new HashMap<>();
    private static final Map<String, String> SNAP_ALUMNOS = new HashMap<>();
    private static final Map<String, String> SNAP_ASISTENCIAS = new HashMap<>();
    private static final Map<Integer, String> SNAP_KITS = new HashMap<>();
    private static final Map<Integer, String> SNAP_CAJA = new HashMap<>();
    private static final Map<String, String> SNAP_CENTROS = new HashMap<>();
    private static final Map<Integer, String> SNAP_CONTRATOS = new HashMap<>();
    private static final IdentityHashMap<ContratoAlquiler, Integer> IDS_CONTRATOS = new IdentityHashMap<>();
    private static final IdentityHashMap<KitVenta, Integer> IDS_KITS = new IdentityHashMap<>();
    private static final IdentityHashMap<MovimientoCaja, Integer> IDS_CAJA = new IdentityHashMap<>();
    private static double snapPagoCampo = 5.0;

    private static final List<Runnable> OYENTES = new CopyOnWriteArrayList<>();
    private static boolean sincronizando = false;

    private DatosCompartidos() {
    }

    // ------------------------------------------------------------------ precarga e inicialización

    /** Inicializa el esquema SQLite, aplica migraciones, puebla catálogos vacíos y carga en memoria. */
    public static void seed() {
        try {
            ConexionDB.inicializarEsquema();
            if (PERSONAL_DAO.contar() == 0 && SEDE_DAO.contar() == 0) {
                insertarDatosIniciales();
                try (java.sql.Connection c = ConexionDB.getConnection()) {
                    ConexionDB.migrarSedes(c);
                }
            }
            inicializarCatalogosV2SiVacios();
            recargarDesdeBD();
            notificarOyentes();
        } catch (SQLException ex) {
            mostrarErrorBD("No se pudo inicializar la base de datos SQLite", ex);
        }
    }

    private static void insertarDatosIniciales() throws SQLException {
        ConexionDB.guardarConfiguracion("pago_campo", "5.0");

        int y = LocalDate.now().getYear();
        LocalDate hoy = LocalDate.now();

        String[][] sedes = {
            {"CSJ", "San Juan", "Av. Am\u00e9rica 1234, Trujillo", "987654321", "1200"},
            {"EST", "Estete", "Av. Estete 456, Trujillo", "986321654", "1500"},
            {"CAN", "La Canchita", "Jr. Los Pinos 789, Trujillo", "987111222", "800"},
            {"UBA", "Ubatuba", "Av. Ubatuba 321, Trujillo", "988222333", "1000"},
            {"PAC", "Pacific", "Av. Pac\u00edfico 555, Trujillo", "999444555", "1300"}};
        for (String[] s : sedes) {
            SEDE_DAO.insertar(new Sede("SED-" + s[0], s[1], s[2], s[3], "Mensual", Double.parseDouble(s[4])));
        }

        DEPORTE_DAO.insertar(new Deporte("DEP-FUT", "F\u00fatbol"));
        DEPORTE_DAO.insertar(new Deporte("DEP-VOL", "V\u00f3ley"));

        Personal p1 = new Personal("PER-ADM-0001", "Gerente General", "00000001", "", "Gesti\u00f3n",
                Personal.ROL_ADM, 0, true, "", "");
        p1.setCorreo("admin@cdmt.com");
        p1.setTipoContrato("Planilla");
        p1.setFechaInicio(LocalDate.of(y, 1, 1));
        PERSONAL_DAO.insertar(p1);

        Personal p2 = new Personal("PER-REC-0001", "Caja Principal", "00000002", "", "Recepci\u00f3n",
                Personal.ROL_REC, 0, true, "", "");
        p2.setCorreo("caja@cdmt.com");
        p2.setTipoContrato("Planilla");
        p2.setFechaInicio(LocalDate.of(y, 1, 1));
        PERSONAL_DAO.insertar(p2);

        Personal p3 = new Personal("PER-ENT-0001", "Profe Carlos Ruiz", "00000003", "999111222", "F\u00fatbol",
                Personal.ROL_ENT, 20, true, "", "");
        p3.setCorreo("cruiz@cdmt.com");
        p3.setTipoContrato("Locaci\u00f3n de servicios");
        p3.setJornada("Tiempo parcial");
        p3.setFechaInicio(LocalDate.of(y, 2, 1));
        p3.setFechaFin(LocalDate.of(y, 12, 31));
        p3.setPermiteMultisede(true);
        PERSONAL_DAO.insertar(p3);

        Horario h1 = new Horario("HOR-0001", "SED-CSJ", "DEP-FUT", y - 12, "16:00", "18:00",
                new ArrayList<>(Arrays.asList("PER-ENT-0001")), "Lun - Mi\u00e9 - Vie", 15);
        Horario h2 = new Horario("HOR-0002", "SED-EST", "DEP-VOL", y - 14, "16:00", "18:00",
                new ArrayList<>(Arrays.asList("PER-ENT-0001")), "Mar - Jue", 15);
        HORARIO_DAO.insertar(h1);
        HORARIO_DAO.insertar(h2);

        List<Alumno> iniciales = Arrays.asList(
                alumno(1, "Luis", "Vega", "71234567", LocalDate.of(y - 12, 3, 10), "M", h1,
                        "EsSalud", "Rosa Vega", "987654321", 230),
                alumno(2, "Mateo", "Rojas", "", LocalDate.of(y - 12, 7, 21), "M", h1,
                        "", "Pedro Rojas", "", 50),
                alumno(3, "Ana", "Paredes", "72345678", LocalDate.of(y - 14, 1, 15), "F", h2,
                        "SIS", "Marta Paredes", "955444333", 100));

        for (Alumno a : iniciales) {
            ALUMNO_DAO.insertar(a);
            if (a.getMontoPagado() > 0) {
                CAJA_DAO.insertar(new MovimientoCaja(hoy, a.getSedeId(), MovimientoCaja.INGRESO,
                        "Matr\u00edcula / mensualidad", a.getId(), a.getMontoPagado(), null, "Efectivo"));
            }
        }
    }

    /** Puebla catálogos V2 (certificaciones de ejemplo y catálogo POS) si están vacíos, sin alterar datos previos. */
    private static void inicializarCatalogosV2SiVacios() throws SQLException {
        int y = LocalDate.now().getYear();

        if (CERTIFICACION_DAO.contar() == 0 && PERSONAL_DAO.buscarPorId("PER-ENT-0001") != null) {
            CERTIFICACION_DAO.insertar(new CertificacionPersonal(0, "PER-ENT-0001",
                    "Licencia de entrenador (Nivel I)", "IPD", LocalDate.of(y + 2, 3, 15),
                    CertificacionPersonal.ESTADO_VIGENTE));
            CERTIFICACION_DAO.insertar(new CertificacionPersonal(0, "PER-ENT-0001",
                    "Primeros auxilios deportivos", "Cruz Roja", LocalDate.of(y + 1, 11, 20),
                    CertificacionPersonal.ESTADO_VIGENTE));
        }

        if (PRODUCTO_DAO.contar() == 0) {
            PRODUCTO_DAO.insertar(new Producto(0, "UNI-001", "Camiseta Deportiva", Producto.CAT_UNIFORMES, 45.0, 22.0, 40, "", true));
            PRODUCTO_DAO.insertar(new Producto(0, "UNI-002", "Short Deportivo", Producto.CAT_UNIFORMES, 30.0, 15.0, 40, "", true));
            PRODUCTO_DAO.insertar(new Producto(0, "UNI-003", "Kit Completo CDTM", Producto.CAT_UNIFORMES, 90.0, 45.0, 30, "", true));
            PRODUCTO_DAO.insertar(new Producto(0, "UNI-004", "Medias Deportivas", Producto.CAT_UNIFORMES, 15.0, 7.0, 50, "", true));
            PRODUCTO_DAO.insertar(new Producto(0, "IMP-001", "Pelota de F\u00fatbol", Producto.CAT_IMPLEMENTOS, 80.0, 45.0, 20, "", true));
            PRODUCTO_DAO.insertar(new Producto(0, "IMP-002", "Tomatodo Deportivo", Producto.CAT_IMPLEMENTOS, 25.0, 12.0, 35, "", true));
            PRODUCTO_DAO.insertar(new Producto(0, "IMP-003", "Canilleras Juveniles", Producto.CAT_IMPLEMENTOS, 35.0, 18.0, 25, "", true));
            PRODUCTO_DAO.insertar(new Producto(0, "BEB-001", "Gaseosa / Rehidratante", Producto.CAT_BEBIDAS, 5.0, 2.5, 60, "", true));
            PRODUCTO_DAO.insertar(new Producto(0, "BEB-002", "Agua Mineral 600ml", Producto.CAT_BEBIDAS, 3.0, 1.2, 80, "", true));
            PRODUCTO_DAO.insertar(new Producto(0, "SRV-001", "Alquiler de Campo (1h)", Producto.CAT_SERVICIOS, 60.0, 0.0, 999, "", true));
            PRODUCTO_DAO.insertar(new Producto(0, "SRV-002", "Evaluaci\u00f3n F\u00edsica", Producto.CAT_SERVICIOS, 40.0, 0.0, 999, "", true));
        }
    }

    private static Alumno alumno(int n, String nom, String ape, String dni, LocalDate nac, String sexo, Horario h,
            String seguro, String apoderado, String celular, double pagado) {
        Alumno a = new Alumno();
        a.setId(String.valueOf(LocalDate.now().getYear()).substring(2) + String.format("%04d", n));
        a.setNombres(nom);
        a.setApellidos(ape);
        a.setDni(dni);
        a.setSexo(sexo);
        a.setFechaNacimiento(nac);
        a.setDeporteId(h.getDeporteId());
        a.setSedeId(h.getSedeId());
        a.setHorarioId(h.getId());
        a.setFoto("");
        a.setSeguro(seguro);
        a.setApoderado(apoderado);
        a.setCelular(celular);
        a.setCorreo("");
        a.setCondicion("Ninguna");
        a.setModalidad("Formativo");
        a.setEstado(Alumno.ESTADO_ACTIVO);
        a.setCostoMatricula(50);
        a.setCostoMensualidad(90);
        a.setMeses(2);
        a.setMontoPagado(pagado);
        a.setFechaRegistro(LocalDate.now());
        a.setMetodoPago("Efectivo");
        a.setSedesHabilitadas(new ArrayList<>(Arrays.asList(h.getSedeId())));
        return a;
    }

    /** Recarga todas las listas desde SQLite y actualiza las instantáneas de control. */
    public static void recargarDesdeBD() throws SQLException {
        String pc = ConexionDB.leerConfiguracion("pago_campo", "5.0");
        try {
            pagoCampo = Double.parseDouble(pc);
        } catch (NumberFormatException ex) {
            pagoCampo = 5.0;
        }
        snapPagoCampo = pagoCampo;

        SEDES.clear();
        SEDES.addAll(SEDE_DAO.listarTodos());
        SNAP_SEDES.clear();
        for (Sede s : SEDES) {
            SNAP_SEDES.put(s.getId(), firmaSede(s));
        }

        CENTROS.clear();
        CENTROS.addAll(CENTRO_DAO.listarTodos());
        SNAP_CENTROS.clear();
        for (CentroCosto c : CENTROS) {
            SNAP_CENTROS.put(c.getId(), firmaCentro(c));
        }

        CONTRATOS.clear();
        IDS_CONTRATOS.clear();
        SNAP_CONTRATOS.clear();
        for (Map.Entry<Integer, ContratoAlquiler> e : CONTRATO_DAO.listarTodosConId().entrySet()) {
            CONTRATOS.add(e.getValue());
            IDS_CONTRATOS.put(e.getValue(), e.getKey());
            SNAP_CONTRATOS.put(e.getKey(), firmaContrato(e.getValue()));
        }

        DEPORTES.clear();
        DEPORTES.addAll(DEPORTE_DAO.listarTodos());
        SNAP_DEPORTES.clear();
        for (Deporte d : DEPORTES) {
            SNAP_DEPORTES.put(d.getId(), firmaDeporte(d));
        }

        PERSONAL.clear();
        PERSONAL.addAll(PERSONAL_DAO.listarTodos());
        SNAP_PERSONAL.clear();
        for (Personal p : PERSONAL) {
            SNAP_PERSONAL.put(p.getId(), firmaPersonal(p));
        }

        CERTIFICACIONES.clear();
        CERTIFICACIONES.addAll(CERTIFICACION_DAO.listarTodos());

        HORARIOS.clear();
        HORARIOS.addAll(HORARIO_DAO.listarTodos());
        SNAP_HORARIOS.clear();
        for (Horario h : HORARIOS) {
            SNAP_HORARIOS.put(h.getId(), firmaHorario(h));
        }

        ALUMNOS.clear();
        ALUMNOS.addAll(ALUMNO_DAO.listarTodos());
        SNAP_ALUMNOS.clear();
        for (Alumno a : ALUMNOS) {
            SNAP_ALUMNOS.put(a.getId(), firmaAlumno(a));
        }

        CUOTAS_PENSION.clear();
        CUOTAS_PENSION.addAll(CUOTA_DAO.listarTodos());

        ASISTENCIAS.clear();
        ASISTENCIAS.addAll(ASISTENCIA_DAO.listarTodos());
        SNAP_ASISTENCIAS.clear();
        for (Asistencia a : ASISTENCIAS) {
            SNAP_ASISTENCIAS.put(claveAsistencia(a), firmaAsistencia(a));
        }

        KITS.clear();
        IDS_KITS.clear();
        SNAP_KITS.clear();
        for (Map.Entry<Integer, KitVenta> e : KIT_DAO.listarTodosConId().entrySet()) {
            KITS.add(e.getValue());
            IDS_KITS.put(e.getValue(), e.getKey());
            SNAP_KITS.put(e.getKey(), firmaKit(e.getValue()));
        }

        CAJA.clear();
        IDS_CAJA.clear();
        SNAP_CAJA.clear();
        for (Map.Entry<Integer, MovimientoCaja> e : CAJA_DAO.listarTodosConId().entrySet()) {
            CAJA.add(e.getValue());
            IDS_CAJA.put(e.getValue(), e.getKey());
            SNAP_CAJA.put(e.getKey(), firmaCaja(e.getValue()));
        }

        PRODUCTOS.clear();
        PRODUCTOS.addAll(PRODUCTO_DAO.listarTodos());

        VENTAS.clear();
        VENTAS.addAll(VENTA_DAO.listarTodos());
    }

    /** Persiste el pago de campo configurado y refresca las ventanas abiertas. */
    public static void guardarPagoCampo(double nuevoValor) {
        pagoCampo = Math.max(0.0, nuevoValor);
        notificarCambio();
    }

    // ------------------------------------------------------------------ operaciones directas V2

    public static boolean guardarCertificacion(CertificacionPersonal c) {
        try {
            if (c.getId() <= 0) {
                CERTIFICACION_DAO.insertar(c);
            } else {
                CERTIFICACION_DAO.actualizar(c);
            }
            recargarDesdeBD();
            notificarOyentes();
            return true;
        } catch (SQLException ex) {
            mostrarErrorBD("No se pudo guardar la certificaci\u00f3n", ex);
            return false;
        }
    }

    public static boolean eliminarCertificacion(int id) {
        try {
            boolean ok = CERTIFICACION_DAO.eliminar(id);
            recargarDesdeBD();
            notificarOyentes();
            return ok;
        } catch (SQLException ex) {
            mostrarErrorBD("No se pudo eliminar la certificaci\u00f3n", ex);
            return false;
        }
    }

    public static boolean reemplazarCuotasAlumno(String alumnoId, List<CuotaPension> cuotas) {
        try {
            CUOTA_DAO.reemplazarCuotasDeAlumno(alumnoId, cuotas);
            recargarDesdeBD();
            notificarOyentes();
            return true;
        } catch (SQLException ex) {
            mostrarErrorBD("No se pudo guardar el cronograma de pensiones", ex);
            return false;
        }
    }

    public static boolean marcarCuotaPagada(int cuotaId, LocalDate fechaPago, String medioPago) {
        try {
            boolean ok = CUOTA_DAO.marcarPagada(cuotaId, fechaPago, medioPago);
            recargarDesdeBD();
            notificarOyentes();
            return ok;
        } catch (SQLException ex) {
            mostrarErrorBD("No se pudo registrar el pago de la cuota", ex);
            return false;
        }
    }

    public static boolean guardarProducto(Producto p) {
        try {
            if (p.getId() <= 0) {
                PRODUCTO_DAO.insertar(p);
            } else {
                PRODUCTO_DAO.actualizar(p);
            }
            recargarDesdeBD();
            notificarOyentes();
            return true;
        } catch (SQLException ex) {
            mostrarErrorBD("No se pudo guardar el producto", ex);
            return false;
        }
    }

    /**
     * Registra la venta POS (genera serie/número de comprobante, guarda detalles y descuenta stock)
     * y registra automáticamente su ingreso en Caja Chica.
     */
    public static boolean registrarVentaPOS(Venta v) {
        try {
            VENTA_DAO.insertar(v);
            if (v.getTotal() > 0) {
                CAJA_DAO.insertar(new MovimientoCaja(
                        v.getFechaHora().toLocalDate(),
                        v.getSedeId(),
                        MovimientoCaja.INGRESO,
                        "Venta POS",
                        v.getComprobanteCompleto() + " \u00b7 " + v.getClienteNombre(),
                        v.getTotal(),
                        "pos|" + v.getComprobanteCompleto(),
                        v.getMedioPago()));
            }
            recargarDesdeBD();
            notificarOyentes();
            return true;
        } catch (SQLException ex) {
            mostrarErrorBD("No se pudo registrar la venta en el Punto de Venta", ex);
            return false;
        }
    }

    /** Anula una venta POS, devuelve stock y retira el movimiento asociado en Caja Chica. */
    public static boolean anularVentaPOS(int ventaId) {
        try {
            Venta v = VENTA_DAO.buscarPorId(ventaId);
            if (v == null || v.isAnulada()) {
                return false;
            }
            boolean ok = VENTA_DAO.anular(ventaId);
            if (ok) {
                CAJA_DAO.eliminarPorOrigen("pos|" + v.getComprobanteCompleto());
            }
            recargarDesdeBD();
            notificarOyentes();
            return ok;
        } catch (SQLException ex) {
            mostrarErrorBD("No se pudo anular la venta", ex);
            return false;
        }
    }

    // ------------------------------------------------------------------ sincronización con DAO

    private static void sincronizarConBD() throws SQLException {
        if (Math.abs(pagoCampo - snapPagoCampo) > 0.0001) {
            ConexionDB.guardarConfiguracion("pago_campo", String.valueOf(pagoCampo));
        }

        Set<String> sedesActuales = new HashSet<>();
        for (Sede s : SEDES) {
            sedesActuales.add(s.getId());
            String prev = SNAP_SEDES.get(s.getId());
            if (prev == null) {
                SEDE_DAO.insertar(s);
            } else if (!prev.equals(firmaSede(s))) {
                SEDE_DAO.actualizar(s);
            }
        }

        Set<String> centrosActuales = new HashSet<>();
        for (CentroCosto c : CENTROS) {
            centrosActuales.add(c.getId());
            String prev = SNAP_CENTROS.get(c.getId());
            if (prev == null) {
                CENTRO_DAO.insertar(c);
            } else if (!prev.equals(firmaCentro(c))) {
                CENTRO_DAO.actualizar(c);
            }
        }

        Set<Integer> contratosActuales = new HashSet<>();
        for (ContratoAlquiler c : CONTRATOS) {
            Integer id = IDS_CONTRATOS.get(c);
            if (id == null) {
                int nuevo = CONTRATO_DAO.insertar(c);
                IDS_CONTRATOS.put(c, nuevo);
                contratosActuales.add(nuevo);
            } else {
                contratosActuales.add(id);
                String prev = SNAP_CONTRATOS.get(id);
                if (prev == null || !prev.equals(firmaContrato(c))) {
                    CONTRATO_DAO.actualizar(id, c);
                }
            }
        }

        Set<String> deportesActuales = new HashSet<>();
        for (Deporte d : DEPORTES) {
            deportesActuales.add(d.getId());
            String prev = SNAP_DEPORTES.get(d.getId());
            if (prev == null) {
                DEPORTE_DAO.insertar(d);
            } else if (!prev.equals(firmaDeporte(d))) {
                DEPORTE_DAO.actualizar(d);
            }
        }

        Set<String> personalActual = new HashSet<>();
        for (Personal p : PERSONAL) {
            personalActual.add(p.getId());
            String prev = SNAP_PERSONAL.get(p.getId());
            if (prev == null) {
                PERSONAL_DAO.insertar(p);
            } else if (!prev.equals(firmaPersonal(p))) {
                PERSONAL_DAO.actualizar(p);
            }
        }

        Set<String> horariosActuales = new HashSet<>();
        for (Horario h : HORARIOS) {
            horariosActuales.add(h.getId());
            String prev = SNAP_HORARIOS.get(h.getId());
            if (prev == null) {
                HORARIO_DAO.insertar(h);
            } else if (!prev.equals(firmaHorario(h))) {
                HORARIO_DAO.actualizar(h);
            }
        }

        Set<String> alumnosActuales = new HashSet<>();
        for (Alumno a : ALUMNOS) {
            alumnosActuales.add(a.getId());
            String prev = SNAP_ALUMNOS.get(a.getId());
            if (prev == null) {
                ALUMNO_DAO.insertar(a);
            } else if (!prev.equals(firmaAlumno(a))) {
                ALUMNO_DAO.actualizar(a);
            }
        }

        Set<String> asistenciasActuales = new HashSet<>();
        for (Asistencia a : ASISTENCIAS) {
            String k = claveAsistencia(a);
            asistenciasActuales.add(k);
            String prev = SNAP_ASISTENCIAS.get(k);
            if (prev == null) {
                ASISTENCIA_DAO.guardarOActualizar(a);
            } else if (!prev.equals(firmaAsistencia(a))) {
                ASISTENCIA_DAO.actualizar(a);
            }
        }

        Set<Integer> kitsActuales = new HashSet<>();
        for (KitVenta k : KITS) {
            Integer id = IDS_KITS.get(k);
            if (id == null) {
                int nuevoId = KIT_DAO.insertar(k);
                IDS_KITS.put(k, nuevoId);
                kitsActuales.add(nuevoId);
            } else {
                kitsActuales.add(id);
                String prev = SNAP_KITS.get(id);
                if (prev == null || !prev.equals(firmaKit(k))) {
                    KIT_DAO.actualizar(id, k);
                }
            }
        }

        Set<Integer> cajaActual = new HashSet<>();
        for (MovimientoCaja m : CAJA) {
            Integer id = IDS_CAJA.get(m);
            if (id == null) {
                int nuevoId = CAJA_DAO.insertar(m);
                IDS_CAJA.put(m, nuevoId);
                cajaActual.add(nuevoId);
            } else {
                cajaActual.add(id);
                String prev = SNAP_CAJA.get(id);
                if (prev == null || !prev.equals(firmaCaja(m))) {
                    CAJA_DAO.actualizar(id, m);
                }
            }
        }

        // Eliminaciones en orden hijo -> padre para respetar claves foráneas
        for (Integer id : SNAP_CAJA.keySet()) {
            if (!cajaActual.contains(id)) {
                CAJA_DAO.eliminar(id);
            }
        }
        for (Integer id : SNAP_KITS.keySet()) {
            if (!kitsActuales.contains(id)) {
                KIT_DAO.eliminar(id);
            }
        }
        for (String k : SNAP_ASISTENCIAS.keySet()) {
            if (!asistenciasActuales.contains(k)) {
                String[] p = k.split("\\|", -1);
                if (p.length == 4) {
                    ASISTENCIA_DAO.eliminar(LocalDate.parse(p[0]), p[1], p[2], p[3]);
                }
            }
        }
        for (String id : SNAP_ALUMNOS.keySet()) {
            if (!alumnosActuales.contains(id)) {
                ALUMNO_DAO.eliminar(id);
            }
        }
        for (String id : SNAP_HORARIOS.keySet()) {
            if (!horariosActuales.contains(id)) {
                HORARIO_DAO.eliminar(id);
            }
        }
        for (String id : SNAP_PERSONAL.keySet()) {
            if (!personalActual.contains(id)) {
                PERSONAL_DAO.eliminar(id);
            }
        }
        for (String id : SNAP_DEPORTES.keySet()) {
            if (!deportesActuales.contains(id)) {
                DEPORTE_DAO.eliminar(id);
            }
        }
        for (Integer id : SNAP_CONTRATOS.keySet()) {
            if (!contratosActuales.contains(id)) {
                CONTRATO_DAO.eliminar(id);
            }
        }
        for (String id : SNAP_SEDES.keySet()) {
            if (!sedesActuales.contains(id)) {
                SEDE_DAO.eliminar(id);
            }
        }
        for (String id : SNAP_CENTROS.keySet()) {
            if (!centrosActuales.contains(id)) {
                CENTRO_DAO.eliminar(id);
            }
        }
    }

    // ------------------------------------------------------------------ sesión

    private static String emailSesion;

    public static void iniciarSesion(String email) {
        emailSesion = email == null ? null : email.trim().toLowerCase();
    }

    public static void cerrarSesion() {
        emailSesion = null;
    }

    public static boolean haySesion() {
        return emailSesion != null;
    }

    public static String getEmailSesion() {
        return emailSesion == null ? "" : emailSesion;
    }

    // ------------------------------------------------------------------ oyentes

    public static void agregarOyente(Runnable r) {
        if (r != null && !OYENTES.contains(r)) {
            OYENTES.add(r);
        }
    }

    public static void quitarOyente(Runnable r) {
        OYENTES.remove(r);
    }

    /** Persiste los cambios en SQLite, recarga el estado y refresca todas las ventanas abiertas. */
    public static void notificarCambio() {
        if (sincronizando) {
            return;
        }
        sincronizando = true;
        try {
            sincronizarConBD();
            recargarDesdeBD();
        } catch (SQLException ex) {
            mostrarErrorBD("Error al guardar los cambios en la base de datos", ex);
            try {
                recargarDesdeBD();
            } catch (SQLException ex2) {
                ex2.printStackTrace();
            }
        } finally {
            sincronizando = false;
        }
        notificarOyentes();
    }

    private static void notificarOyentes() {
        for (Runnable r : OYENTES) {
            try {
                r.run();
            } catch (RuntimeException ex) {
                ex.printStackTrace();
            }
        }
    }

    // ------------------------------------------------------------------ búsquedas

    public static CentroCosto buscarCentro(String id) {
        for (CentroCosto c : CENTROS) {
            if (c.getId().equals(id)) {
                return c;
            }
        }
        return null;
    }

    public static String nombreCentro(String id) {
        CentroCosto c = buscarCentro(id);
        return c == null ? "\u2014" : c.getId();
    }

    /** Siguiente código libre de centro de costo (CC-001, CC-002, ...). */
    public static String nuevoIdCentro() {
        int n = CENTROS.size() + 1;
        while (buscarCentro(String.format("CC-%03d", n)) != null) {
            n++;
        }
        return String.format("CC-%03d", n);
    }

    /** Contrato que está corriendo hoy para la sede (vigente o por vencer), o null. */
    public static ContratoAlquiler contratoVigente(String sedeId) {
        LocalDate hoy = LocalDate.now();
        for (ContratoAlquiler c : CONTRATOS) {
            if (c.getSedeId().equals(sedeId) && c.estaCorriendo(hoy)) {
                return c;
            }
        }
        return null;
    }

    /** Sincroniza el costo de alquiler de cada sede con su contrato vigente. */
    public static void sincronizarCostosConContratos() {
        for (Sede s : SEDES) {
            ContratoAlquiler c = contratoVigente(s.getId());
            if (c != null) {
                s.setCostoMensual(c.getMontoMensual());
            }
        }
    }

    public static List<CertificacionPersonal> listarCertificacionesPersonal(String personalId) {
        List<CertificacionPersonal> res = new ArrayList<>();
        for (CertificacionPersonal c : CERTIFICACIONES) {
            if (personalId != null && personalId.equals(c.getPersonalId())) {
                res.add(c);
            }
        }
        return res;
    }

    public static List<CuotaPension> listarCuotasAlumno(String alumnoId) {
        List<CuotaPension> res = new ArrayList<>();
        for (CuotaPension c : CUOTAS_PENSION) {
            if (alumnoId != null && alumnoId.equals(c.getAlumnoId())) {
                res.add(c);
            }
        }
        return res;
    }

    public static int contarAlumnosEnHorario(String horarioId) {
        int c = 0;
        for (Alumno a : ALUMNOS) {
            if (Alumno.ESTADO_ACTIVO.equals(a.getEstado()) && horarioId != null && horarioId.equals(a.getHorarioId())) {
                c++;
            }
        }
        return c;
    }

    public static double totalVentasHoy(String sedeId) {
        try {
            return VENTA_DAO.totalVentasDelDia(LocalDate.now(), sedeId);
        } catch (SQLException ex) {
            ex.printStackTrace();
            return 0.0;
        }
    }

    public static String siguienteComprobante(String serie) {
        try {
            String s = (serie == null || serie.isEmpty()) ? Venta.SERIE_DEFECTO : serie;
            return s + "-" + VENTA_DAO.siguienteNumeroComprobante(s);
        } catch (SQLException ex) {
            ex.printStackTrace();
            return Venta.SERIE_DEFECTO + "-000001";
        }
    }

    public static Sede buscarSede(String id) {
        if (id == null) {
            return null;
        }
        for (Sede s : SEDES) {
            if (s.getId().equals(id)) {
                return s;
            }
        }
        try {
            return SEDE_DAO.buscarPorId(id);
        } catch (SQLException ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public static Deporte buscarDeporte(String id) {
        if (id == null) {
            return null;
        }
        for (Deporte d : DEPORTES) {
            if (d.getId().equals(id)) {
                return d;
            }
        }
        try {
            return DEPORTE_DAO.buscarPorId(id);
        } catch (SQLException ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public static Personal buscarPersonal(String id) {
        if (id == null) {
            return null;
        }
        for (Personal p : PERSONAL) {
            if (p.getId().equals(id)) {
                return p;
            }
        }
        try {
            return PERSONAL_DAO.buscarPorId(id);
        } catch (SQLException ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public static Personal buscarPersonalPorDni(String dni) {
        if (dni == null || dni.trim().isEmpty()) {
            return null;
        }
        String d = dni.trim();
        for (Personal p : PERSONAL) {
            if (d.equals(p.getDni())) {
                return p;
            }
        }
        try {
            return PERSONAL_DAO.buscarPorDni(d);
        } catch (SQLException ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public static Horario buscarHorario(String id) {
        if (id == null) {
            return null;
        }
        for (Horario h : HORARIOS) {
            if (h.getId().equals(id)) {
                return h;
            }
        }
        try {
            return HORARIO_DAO.buscarPorId(id);
        } catch (SQLException ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public static Alumno buscarAlumno(String id) {
        if (id == null) {
            return null;
        }
        for (Alumno a : ALUMNOS) {
            if (a.getId().equals(id)) {
                return a;
            }
        }
        try {
            return ALUMNO_DAO.buscarPorId(id);
        } catch (SQLException ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public static Alumno buscarAlumnoPorDni(String dni) {
        if (dni == null || dni.trim().isEmpty()) {
            return null;
        }
        String d = dni.trim();
        for (Alumno a : ALUMNOS) {
            if (d.equals(a.getDni())) {
                return a;
            }
        }
        try {
            return ALUMNO_DAO.buscarPorDni(d);
        } catch (SQLException ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public static String nombreSede(String id) {
        Sede s = buscarSede(id);
        return s == null ? "-" : s.getNombre();
    }

    public static String nombreDeporte(String id) {
        Deporte d = buscarDeporte(id);
        return d == null ? "-" : d.getNombre();
    }

    public static String nombrePersonal(String id) {
        Personal p = buscarPersonal(id);
        return p == null ? "-" : p.getNombre();
    }

    public static String describirHorario(Horario h) {
        return nombreSede(h.getSedeId()) + " \u00b7 " + nombreDeporte(h.getDeporteId()) + " " + h.getCategoria()
                + " \u00b7 " + h.getHoraInicio() + "-" + h.getHoraFin();
    }

    // ------------------------------------------------------------------ códigos

    public static String nuevoIdAlumno() {
        String p = String.valueOf(LocalDate.now().getYear()).substring(2);
        int max = 0;
        try {
            max = ALUMNO_DAO.obtenerMaximoCorrelativoAnio(p);
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        for (Alumno a : ALUMNOS) {
            if (a.getId() != null && a.getId().startsWith(p)) {
                try {
                    max = Math.max(max, Integer.parseInt(a.getId().substring(2)));
                } catch (NumberFormatException ex) {
                    // ignora formato distinto
                }
            }
        }
        return p + String.format("%04d", max + 1);
    }

    public static String nuevoIdHorario() {
        int max = 0;
        try {
            max = HORARIO_DAO.obtenerMaximoCorrelativo();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        for (Horario h : HORARIOS) {
            max = Math.max(max, sufijo(h.getId()));
        }
        return "HOR-" + String.format("%04d", max + 1);
    }

    public static String nuevoIdPersonal(String rol) {
        int max = 0;
        try {
            max = PERSONAL_DAO.obtenerMaximoCorrelativo(rol);
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        for (Personal p : PERSONAL) {
            if (p.getId() != null && p.getId().startsWith("PER-" + rol + "-")) {
                max = Math.max(max, sufijo(p.getId()));
            }
        }
        return "PER-" + rol + "-" + String.format("%04d", max + 1);
    }

    private static int sufijo(String id) {
        try {
            return Integer.parseInt(id.substring(id.lastIndexOf('-') + 1));
        } catch (RuntimeException ex) {
            return 0;
        }
    }

    // ------------------------------------------------------------------ asistencia

    public static Asistencia buscarAsistencia(LocalDate fecha, String tipo, String ref, String horarioId) {
        if (fecha == null || tipo == null || ref == null || horarioId == null) {
            return null;
        }
        for (Asistencia a : ASISTENCIAS) {
            if (a.getFecha().equals(fecha) && a.getTipo().equals(tipo) && a.getRef().equals(ref)
                    && a.getHorarioId().equals(horarioId)) {
                return a;
            }
        }
        try {
            Asistencia bd = ASISTENCIA_DAO.buscarPorId(fecha, tipo, ref, horarioId);
            if (bd != null) {
                ASISTENCIAS.add(bd);
                SNAP_ASISTENCIAS.put(claveAsistencia(bd), firmaAsistencia(bd));
            }
            return bd;
        } catch (SQLException ex) {
            ex.printStackTrace();
            return null;
        }
    }

    // ------------------------------------------------------------------ utilidades internas

    private static void mostrarErrorBD(String titulo, SQLException ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(null, titulo + ":\n" + ex.getMessage(),
                "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
    }

    private static String nz(Object o) {
        return o == null ? "" : String.valueOf(o);
    }

    private static String claveAsistencia(Asistencia a) {
        return a.getFecha() + "|" + a.getTipo() + "|" + a.getRef() + "|" + a.getHorarioId();
    }

    private static String firmaCentro(CentroCosto c) {
        return nz(c.getNombre()) + "|" + nz(c.getDescripcion()) + "|" + c.isActivo();
    }

    private static String firmaContrato(ContratoAlquiler c) {
        return nz(c.getSedeId()) + "|" + c.getFechaInicio() + "|" + c.getFechaFin() + "|" + c.getMontoMensual() + "|"
                + nz(c.getArrendador()) + "|" + nz(c.getObservaciones()) + "|" + c.isRescindido();
    }

    private static String firmaSede(Sede s) {
        return nz(s.getId()) + "|" + nz(s.getNombre()) + "|" + nz(s.getDireccion()) + "|"
                + nz(s.getContacto()) + "|" + nz(s.getTipoAlquiler()) + "|" + s.getCostoMensual() + "|"
                + nz(s.getCentroCostoId()) + "|" + s.isActiva();
    }

    private static String firmaDeporte(Deporte d) {
        return nz(d.getId()) + "|" + nz(d.getNombre());
    }

    private static String firmaPersonal(Personal p) {
        return nz(p.getId()) + "|" + nz(p.getNombre()) + "|" + nz(p.getDni()) + "|"
                + nz(p.getTelefono()) + "|" + nz(p.getEspecialidad()) + "|" + nz(p.getRol()) + "|"
                + p.getPrecioHora() + "|" + p.isActivo() + "|" + nz(p.getUsuario()) + "|" + nz(p.getClaveHash()) + "|"
                + nz(p.getFoto()) + "|" + nz(p.getCorreo()) + "|" + nz(p.getTipoContrato()) + "|"
                + nz(p.getFechaInicio()) + "|" + nz(p.getFechaFin()) + "|" + p.getSueldoFijo() + "|"
                + nz(p.getJornada()) + "|" + p.isPermiteMultisede();
    }

    private static String firmaHorario(Horario h) {
        StringBuilder profes = new StringBuilder();
        if (h.getProfesores() != null) {
            for (String p : h.getProfesores()) {
                profes.append(p).append(',');
            }
        }
        return nz(h.getId()) + "|" + nz(h.getSedeId()) + "|" + nz(h.getDeporteId()) + "|"
                + h.getCategoria() + "|" + nz(h.getHoraInicio()) + "|" + nz(h.getHoraFin()) + "|"
                + nz(h.getDiasSemana()) + "|" + h.getCupoMaximo() + "|" + profes;
    }

    private static String firmaAlumno(Alumno a) {
        StringBuilder sedesHab = new StringBuilder();
        if (a.getSedesHabilitadas() != null) {
            for (String sid : a.getSedesHabilitadas()) {
                sedesHab.append(sid).append(',');
            }
        }
        return nz(a.getId()) + "|" + nz(a.getNombres()) + "|" + nz(a.getApellidos()) + "|" + nz(a.getDni()) + "|"
                + nz(a.getSexo()) + "|" + nz(a.getFechaNacimiento()) + "|" + nz(a.getDeporteId()) + "|"
                + nz(a.getSedeId()) + "|" + nz(a.getHorarioId()) + "|" + nz(a.getFoto()) + "|"
                + nz(a.getSeguro()) + "|" + nz(a.getApoderado()) + "|" + nz(a.getCelular()) + "|"
                + nz(a.getCorreo()) + "|" + nz(a.getCondicion()) + "|" + nz(a.getModalidad()) + "|"
                + nz(a.getEstado()) + "|" + a.getCostoMatricula() + "|" + a.getCostoMensualidad() + "|"
                + a.getMeses() + "|" + a.getMontoPagado() + "|" + nz(a.getFechaRegistro()) + "|"
                + nz(a.getContactoEmergenciaNombre()) + "|" + nz(a.getContactoEmergenciaTel()) + "|"
                + a.isConsentimientoDatos() + "|" + nz(a.getApoderadoDni()) + "|"
                + nz(a.getApoderadoParentesco()) + "|" + nz(a.getMetodoPago()) + "|" + sedesHab;
    }

    private static String firmaAsistencia(Asistencia a) {
        return claveAsistencia(a) + "|" + nz(a.getAsistio()) + "|" + nz(a.getPagoCampo()) + "|"
                + nz(a.getEstado()) + "|" + nz(a.getHoraEntrada()) + "|" + nz(a.getHoraSalida()) + "|"
                + a.getMinutosTrabajados() + "|" + nz(a.getObservaciones());
    }

    private static String firmaKit(KitVenta k) {
        return nz(k.getCodigo()) + "|" + nz(k.getAlumnoId()) + "|" + nz(k.getAlumnoNombre()) + "|"
                + nz(k.getSedeId()) + "|" + nz(k.getPrenda()) + "|" + nz(k.getTalla()) + "|"
                + nz(k.getNombreCamiseta()) + "|" + nz(k.getNumero()) + "|" + nz(k.getFechaPedido()) + "|"
                + nz(k.getFechaEntrega()) + "|" + k.getPrecioPublico() + "|" + k.getCostoConfeccion();
    }

    private static String firmaCaja(MovimientoCaja m) {
        return nz(m.getFecha()) + "|" + nz(m.getSedeId()) + "|" + nz(m.getTipo()) + "|"
                + nz(m.getConcepto()) + "|" + nz(m.getDetalle()) + "|" + m.getMonto() + "|"
                + nz(m.getOrigen()) + "|" + nz(m.getMedioPago());
    }
}