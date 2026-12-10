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
import com.cdtm.erp.config.TransaccionBD;
import com.cdtm.erp.dao.AlumnoDAO;
import com.cdtm.erp.dao.AsistenciaDAO;
import com.cdtm.erp.dao.CentroCostoDAO;
import com.cdtm.erp.dao.CertificacionPersonalDAO;
import com.cdtm.erp.dao.ContratoAlquilerDAO;
import com.cdtm.erp.dao.ContratoSolapadoException;
import com.cdtm.erp.dao.Cupos;
import com.cdtm.erp.dao.CuotaPensionDAO;
import com.cdtm.erp.dao.DeporteDAO;
import com.cdtm.erp.dao.HorarioDAO;
import com.cdtm.erp.dao.KitVentaDAO;
import com.cdtm.erp.dao.LecturaCompleta;
import com.cdtm.erp.dao.MovimientoCajaDAO;
import com.cdtm.erp.dao.PersonalDAO;
import com.cdtm.erp.dao.ProductoDAO;
import com.cdtm.erp.dao.SedeDAO;
import com.cdtm.erp.dao.SinCupoException;
import com.cdtm.erp.dao.StockInsuficienteException;
import com.cdtm.erp.dao.VentaDAO;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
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

    /**
     * Prepara la base y carga los datos en memoria. En SQLite crea el esquema, aplica migraciones y
     * siembra datos si está vacía. En PostgreSQL solo carga: la base es compartida y dos equipos
     * abriendo a la vez duplicarían datos (se siembra una vez con database/seed_postgres.sql).
     */
    public static void seed() {
        try {
            ConexionDB.inicializarEsquema();
            if (!ConexionDB.esPostgres()) {
                sembrarSiVacia();
            }
            recargarDesdeBD();
            notificarOyentes();
        } catch (SQLException ex) {
            mostrarErrorBD("No se pudo inicializar la base de datos", ex);
        }
    }

    private static void sembrarSiVacia() throws SQLException {
        if (PERSONAL_DAO.contar() == 0 && SEDE_DAO.contar() == 0) {
            insertarDatosIniciales();
            try (java.sql.Connection c = ConexionDB.getConnection()) {
                ConexionDB.migrarSedes(c);
                ConexionDB.migrarUsuarios(c);
            }
        }
        inicializarCatalogosV2SiVacios();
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

    // ------------------------------------------------------------------ recarga desde la base

    /** Aumenta cada vez que se reemplazan las listas; permite descartar lecturas que quedaron atrás. */
    private static long version = 0;

    /** Copia de la base leída sin tocar las listas compartidas, apta para un hilo en segundo plano. */
    public static final class Instantanea {
        private double pagoCampo;
        private List<Sede> sedes;
        private List<CentroCosto> centros;
        private Map<Integer, ContratoAlquiler> contratos;
        private List<Deporte> deportes;
        private List<Personal> personal;
        private List<CertificacionPersonal> certificaciones;
        private List<Horario> horarios;
        private List<Alumno> alumnos;
        private List<CuotaPension> cuotas;
        private List<Asistencia> asistencias;
        private Map<Integer, KitVenta> kits;
        private Map<Integer, MovimientoCaja> caja;
        private List<Producto> productos;
        private List<Venta> ventas;
        /** Verdadero si se sirvió del caché local porque la base no respondió. */
        private transient boolean desdeCache;

        private Instantanea() {
        }
    }

    /**
     * Vuelve a leer todas las listas y refresca las ventanas abiertas. Bloquea hasta terminar y debe
     * llamarse desde el hilo de Swing; para no congelar la interfaz use {@link Sincronizador}.
     */
    public static void recargarTodo() throws SQLException {
        recargarDesdeBD();
        notificarOyentes();
    }

    /** Recarga todas las listas desde la base y actualiza las instantáneas de control. */
    public static void recargarDesdeBD() throws SQLException {
        instalar(leerDesdeBD());
    }

    /** Lee la base completa; no modifica nada en memoria. */
    static Instantanea leerDesdeBD() throws SQLException {
        LecturaCompleta l;
        try {
            l = LecturaCompleta.leer();
        } catch (SQLException ex) {
            // Sin red: se sirve el último caché local; sin caché no hay nada que mostrar y se propaga el error.
            OfflineSyncManager.avisarFallo(ex);
            Instantanea c = OfflineSyncManager.esFalloDeRed(ex)
                    ? (Instantanea) OfflineSyncManager.leerCache("instantanea", Instantanea.class) : null;
            if (c == null) {
                throw ex;
            }
            c.desdeCache = true;
            return c;
        }
        Instantanea n = new Instantanea();
        try {
            n.pagoCampo = l.pagoCampo == null ? 5.0 : Double.parseDouble(l.pagoCampo);
        } catch (NumberFormatException ex) {
            n.pagoCampo = 5.0;
        }
        n.sedes = l.sedes;
        n.centros = l.centros;
        n.contratos = l.contratos;
        n.deportes = l.deportes;
        n.personal = l.personal;
        n.certificaciones = l.certificaciones;
        n.horarios = l.horarios;
        n.alumnos = l.alumnos;
        n.cuotas = l.cuotas;
        n.asistencias = l.asistencias;
        n.kits = l.kits;
        n.caja = l.caja;
        n.productos = l.productos;
        n.ventas = l.ventas;
        OfflineSyncManager.guardarCache("instantanea", n);
        return n;
    }

    /** Verdadero si la lectura vino del caché local (sin conexión con la base). */
    static boolean esDeCache(Instantanea n) {
        return n.desdeCache;
    }

    static long version() {
        return version;
    }

    /**
     * Instala una lectura hecha en segundo plano, solo si difiere de lo que hay en memoria: así las
     * ventanas no pierden la selección cuando nadie cambió nada. Debe llamarse desde el hilo de Swing.
     *
     * @return {@code true} si había cambios.
     */
    static boolean aplicarSiCambio(Instantanea n) {
        if (n.desdeCache && OfflineSyncManager.pendientes() > 0) {
            return false; // la memoria tiene cambios locales m\u00e1s nuevos que el cach\u00e9
        }
        if (huellaActual().equals(huella(n))) {
            return false;
        }
        instalar(n);
        notificarOyentes();
        return true;
    }

    private static void instalar(Instantanea n) {
        version++;
        pagoCampo = n.pagoCampo;
        snapPagoCampo = pagoCampo;

        SEDES.clear();
        SEDES.addAll(n.sedes);
        SNAP_SEDES.clear();
        for (Sede s : SEDES) {
            SNAP_SEDES.put(s.getId(), firmaSede(s));
        }

        CENTROS.clear();
        CENTROS.addAll(n.centros);
        SNAP_CENTROS.clear();
        for (CentroCosto c : CENTROS) {
            SNAP_CENTROS.put(c.getId(), firmaCentro(c));
        }

        CONTRATOS.clear();
        IDS_CONTRATOS.clear();
        SNAP_CONTRATOS.clear();
        for (Map.Entry<Integer, ContratoAlquiler> e : n.contratos.entrySet()) {
            CONTRATOS.add(e.getValue());
            IDS_CONTRATOS.put(e.getValue(), e.getKey());
            SNAP_CONTRATOS.put(e.getKey(), firmaContrato(e.getValue()));
        }

        DEPORTES.clear();
        DEPORTES.addAll(n.deportes);
        SNAP_DEPORTES.clear();
        for (Deporte d : DEPORTES) {
            SNAP_DEPORTES.put(d.getId(), firmaDeporte(d));
        }

        PERSONAL.clear();
        PERSONAL.addAll(n.personal);
        SNAP_PERSONAL.clear();
        for (Personal p : PERSONAL) {
            SNAP_PERSONAL.put(p.getId(), firmaPersonal(p));
        }

        CERTIFICACIONES.clear();
        CERTIFICACIONES.addAll(n.certificaciones);

        HORARIOS.clear();
        HORARIOS.addAll(n.horarios);
        SNAP_HORARIOS.clear();
        for (Horario h : HORARIOS) {
            SNAP_HORARIOS.put(h.getId(), firmaHorario(h));
        }

        ALUMNOS.clear();
        ALUMNOS.addAll(n.alumnos);
        SNAP_ALUMNOS.clear();
        for (Alumno a : ALUMNOS) {
            SNAP_ALUMNOS.put(a.getId(), firmaAlumno(a));
        }

        CUOTAS_PENSION.clear();
        CUOTAS_PENSION.addAll(n.cuotas);

        ASISTENCIAS.clear();
        ASISTENCIAS.addAll(n.asistencias);
        SNAP_ASISTENCIAS.clear();
        for (Asistencia a : ASISTENCIAS) {
            SNAP_ASISTENCIAS.put(claveAsistencia(a), firmaAsistencia(a));
        }

        KITS.clear();
        IDS_KITS.clear();
        SNAP_KITS.clear();
        for (Map.Entry<Integer, KitVenta> e : n.kits.entrySet()) {
            KITS.add(e.getValue());
            IDS_KITS.put(e.getValue(), e.getKey());
            SNAP_KITS.put(e.getKey(), firmaKit(e.getValue()));
        }

        CAJA.clear();
        IDS_CAJA.clear();
        SNAP_CAJA.clear();
        for (Map.Entry<Integer, MovimientoCaja> e : n.caja.entrySet()) {
            CAJA.add(e.getValue());
            IDS_CAJA.put(e.getValue(), e.getKey());
            SNAP_CAJA.put(e.getKey(), firmaCaja(e.getValue()));
        }

        PRODUCTOS.clear();
        PRODUCTOS.addAll(n.productos);

        VENTAS.clear();
        VENTAS.addAll(n.ventas);
    }

    /** Resumen comparable de una lectura; no depende del orden en que la base devuelve las filas. */
    private static List<String> huella(Instantanea n) {
        List<String> h = new ArrayList<>();
        h.add("pago|" + n.pagoCampo);
        n.sedes.forEach(x -> h.add("sede|" + firmaSede(x)));
        n.centros.forEach(x -> h.add("centro|" + firmaCentro(x)));
        n.contratos.forEach((id, x) -> h.add("contrato|" + id + "|" + firmaContrato(x)));
        n.deportes.forEach(x -> h.add("deporte|" + firmaDeporte(x)));
        n.personal.forEach(x -> h.add("personal|" + firmaPersonal(x)));
        n.certificaciones.forEach(x -> h.add(firmaCertificacion(x)));
        n.horarios.forEach(x -> h.add("horario|" + firmaHorario(x)));
        n.alumnos.forEach(x -> h.add("alumno|" + firmaAlumno(x)));
        n.cuotas.forEach(x -> h.add(firmaCuota(x)));
        n.asistencias.forEach(x -> h.add("asistencia|" + firmaAsistencia(x)));
        n.kits.forEach((id, x) -> h.add("kit|" + id + "|" + firmaKit(x)));
        n.caja.forEach((id, x) -> h.add("caja|" + id + "|" + firmaCaja(x)));
        n.productos.forEach(x -> h.add(firmaProducto(x)));
        n.ventas.forEach(x -> h.add(firmaVenta(x)));
        Collections.sort(h);
        return h;
    }

    private static List<String> huellaActual() {
        Instantanea n = new Instantanea();
        n.pagoCampo = pagoCampo;
        n.sedes = SEDES;
        n.centros = CENTROS;
        n.contratos = new HashMap<>();
        CONTRATOS.forEach(c -> n.contratos.put(IDS_CONTRATOS.get(c), c));
        n.deportes = DEPORTES;
        n.personal = PERSONAL;
        n.certificaciones = CERTIFICACIONES;
        n.horarios = HORARIOS;
        n.alumnos = ALUMNOS;
        n.cuotas = CUOTAS_PENSION;
        n.asistencias = ASISTENCIAS;
        n.kits = new HashMap<>();
        KITS.forEach(k -> n.kits.put(IDS_KITS.get(k), k));
        n.caja = new HashMap<>();
        CAJA.forEach(m -> n.caja.put(IDS_CAJA.get(m), m));
        n.productos = PRODUCTOS;
        n.ventas = VENTAS;
        return huella(n);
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
     * Registra la venta POS (número de comprobante, detalles, stock e ingreso en Caja Chica) en una sola
     * transacción. Si devuelve {@code true}, {@code v} ya tiene el comprobante definitivo.
     *
     * @throws StockInsuficienteException si un producto se agotó; no se guarda nada y las listas ya
     *                                    quedan recargadas con el stock real.
     */
    public static boolean registrarVentaPOS(Venta v) throws StockInsuficienteException {
        String titulo = "No se pudo registrar la venta en el Punto de Venta";
        TransaccionBD.Operacion<Void> venta = conn -> {
            insertarVentaConCaja(conn, v);
            return null;
        };
        try {
            if (OfflineSyncManager.estaOffline()) {
                return encolarVenta(v);
            }
            TransaccionBD.ejecutar(venta);
            AuditoriaService.registrar(v.getSedeId(), AuditoriaService.MOD_VENTAS, "Venta emitida",
                    v.getComprobanteCompleto() + " \u00b7 S/ " + v.getTotal() + " \u00b7 " + v.getMedioPago());
        } catch (StockInsuficienteException ex) {
            try {
                recargarDesdeBD();
            } catch (SQLException fallo) {
                mostrarErrorBD("No se pudo actualizar el catálogo", fallo);
            }
            notificarOyentes();
            throw ex;
        } catch (SQLException ex) {
            if (OfflineSyncManager.esFalloDeRed(ex)) {
                OfflineSyncManager.avisarFallo(ex);
                return encolarVenta(v);
            }
            mostrarErrorBD(titulo, ex);
            return false;
        }
        refrescarTrasGuardar();
        return true;
    }

    /** Venta + su ingreso en Caja Chica; la usan el guardado directo y la cola offline. */
    static void insertarVentaConCaja(Connection conn, Venta v) throws SQLException {
        VENTA_DAO.insertar(conn, v);
        if (v.getTotal() > 0) {
            CAJA_DAO.insertar(conn, new MovimientoCaja(
                    v.getFechaHora().toLocalDate(),
                    v.getSedeId(),
                    MovimientoCaja.INGRESO,
                    "Venta POS",
                    v.getComprobanteCompleto() + " \u00b7 " + v.getClienteNombre(),
                    v.getTotal(),
                    "pos|" + v.getComprobanteCompleto(),
                    v.getMedioPago()));
        }
    }

    /** Sin conexión: la venta queda en disco; el comprobante se numera al subirla. */
    private static boolean encolarVenta(Venta v) {
        if (v.getFechaHora() == null) {
            v.setFechaHora(java.time.LocalDateTime.now());
        }
        OfflineSyncManager.encolar(OfflineSyncManager.VENTA, v);
        AuditoriaService.registrar(v.getSedeId(), AuditoriaService.MOD_VENTAS, "Venta emitida (offline)",
                "Pendiente de numerar \u00b7 S/ " + v.getTotal() + " \u00b7 " + v.getMedioPago());
        return true;
    }

    // ------------------------------------------------------------------ altas con código al guardar

    /**
     * Guarda un alumno nuevo (sin código) y, en la misma transacción, su pago inicial.
     *
     * @param pago ingreso en Caja Chica o {@code null}; su detalle se completa con el código asignado.
     * @throws SinCupoException si el horario se llenó; no se guarda nada y las listas ya quedan
     *                          recargadas desde la base.
     */
    public static boolean registrarAlumno(Alumno a, MovimientoCaja pago) throws SinCupoException {
        return guardarConCupo("No se pudo registrar al alumno", conn -> {
            ALUMNO_DAO.insertar(conn, a);
            if (pago != null) {
                pago.setDetalle(a.getId() + " \u00b7 " + a.getNombreCompleto());
                CAJA_DAO.insertar(conn, pago);
            }
            AuditoriaService.registrar(AuditoriaService.MOD_MATRICULA, "Matr\u00edcula registrada",
                    a.getId() + " \u00b7 " + a.getNombreCompleto());
            return null;
        });
    }

    /**
     * Guarda los cambios de un alumno y, en la misma transacción, su abono. Cambiar de horario libera
     * el anterior y ocupa el nuevo a la vez.
     *
     * @param pago ingreso en Caja Chica o {@code null}.
     * @throws SinCupoException si el horario de destino está lleno; no se guarda nada y las listas ya
     *                          quedan recargadas desde la base.
     */
    public static boolean actualizarAlumno(Alumno a, MovimientoCaja pago) throws SinCupoException {
        return guardarConCupo("No se pudieron guardar los cambios del alumno", conn -> {
            if (!ALUMNO_DAO.actualizar(conn, a)) {
                throw new SQLException("El alumno " + a.getId() + " ya no existe.");
            }
            if (pago != null) {
                CAJA_DAO.insertar(conn, pago);
            }
            return null;
        });
    }

    /** Cupos por horario leídos de la base; vacío si no se pudo consultar. */
    public static Map<String, Cupos.Estado> consultarCupos() {
        try {
            return Cupos.consultar();
        } catch (SQLException ex) {
            ex.printStackTrace();
            return Collections.emptyMap();
        }
    }

    /**
     * Ante cualquier fallo recarga las listas: el objeto editado en memoria no debe quedar distinto de
     * lo que hay en la base ni volver a enviarse en la siguiente sincronización.
     */
    private static boolean guardarConCupo(String titulo, TransaccionBD.Operacion<Void> operacion)
            throws SinCupoException {
        try {
            TransaccionBD.ejecutar(operacion);
        } catch (SinCupoException ex) {
            recargarTrasRechazo();
            throw ex;
        } catch (SQLException ex) {
            mostrarErrorBD(titulo, ex);
            recargarTrasRechazo();
            return false;
        }
        refrescarTrasGuardar();
        return true;
    }

    private static void recargarTrasRechazo() {
        try {
            recargarDesdeBD();
        } catch (SQLException ex) {
            mostrarErrorBD("No se pudieron actualizar las listas", ex);
        }
        notificarOyentes();
    }

    /** Id en la base del contrato cargado en memoria, o {@code null}. */
    public static Integer idContrato(ContratoAlquiler c) {
        return IDS_CONTRATOS.get(c);
    }

    /** Id de base de datos del movimiento de Caja; {@code null} mientras no se haya guardado. */
    public static Integer idCaja(MovimientoCaja m) {
        return IDS_CAJA.get(m);
    }

    /** Ingreso de Caja generado por la venta POS con ese comprobante (ej. B001-000001), o {@code null}. */
    public static MovimientoCaja movimientoPOS(String comprobante) {
        String origen = "pos|" + comprobante;
        for (MovimientoCaja m : CAJA) {
            if (origen.equals(m.getOrigen())) {
                return m;
            }
        }
        return null;
    }

    public static ContratoAlquiler buscarContrato(int id) {
        for (ContratoAlquiler c : CONTRATOS) {
            if (Integer.valueOf(id).equals(IDS_CONTRATOS.get(c))) {
                return c;
            }
        }
        return null;
    }

    /**
     * Guarda un contrato y después actualiza el costo de alquiler de la sede.
     *
     * @param id     contrato que se edita, o {@code null} para uno nuevo.
     * @param datos  copia con los valores del formulario; no debe ser un objeto de {@link #CONTRATOS}.
     * @throws ContratoSolapadoException si se cruza con otro; no se guarda nada y las listas ya quedan
     *                                   recargadas desde la base.
     */
    public static boolean guardarContrato(Integer id, ContratoAlquiler datos) throws ContratoSolapadoException {
        try {
            if (id == null) {
                CONTRATO_DAO.insertar(datos);
            } else if (!CONTRATO_DAO.actualizar(id, datos)) {
                throw new SQLException("El contrato ya no existe.");
            }
        } catch (ContratoSolapadoException ex) {
            recargarTrasRechazo();
            throw ex;
        } catch (SQLException ex) {
            mostrarErrorBD("No se pudo guardar el contrato", ex);
            recargarTrasRechazo();
            return false;
        }
        try {
            recargarDesdeBD();
        } catch (SQLException ex) {
            mostrarErrorBD("El contrato se guardó, pero no se pudieron actualizar las listas", ex);
            notificarOyentes();
            return true;
        }
        sincronizarCostosConContratos();
        notificarCambio();
        return true;
    }

    public static boolean registrarPersonal(Personal p) {
        return registrar("No se pudo registrar al personal", conn -> {
            PERSONAL_DAO.insertar(conn, p);
            return null;
        });
    }

    public static boolean registrarHorario(Horario h) {
        return registrar("No se pudo registrar el horario", conn -> {
            HORARIO_DAO.insertar(conn, h);
            return null;
        });
    }

    public static boolean registrarCentro(CentroCosto c) {
        return registrar("No se pudo registrar el centro de costo", conn -> {
            CENTRO_DAO.insertar(conn, c);
            return null;
        });
    }

    /** Ejecuta el alta en una transacción y refresca las ventanas. */
    private static boolean registrar(String titulo, TransaccionBD.Operacion<Void> operacion) {
        try {
            TransaccionBD.ejecutar(operacion);
        } catch (SQLException ex) {
            mostrarErrorBD(titulo, ex);
            return false;
        }
        refrescarTrasGuardar();
        return true;
    }

    /**
     * Un fallo al refrescar las listas después del COMMIT no cuenta como fallo del guardado: evita que
     * el usuario repita un registro que ya quedó grabado.
     */
    private static void refrescarTrasGuardar() {
        try {
            recargarDesdeBD();
        } catch (SQLException ex) {
            mostrarErrorBD("El registro se guard\u00f3, pero no se pudieron actualizar las listas", ex);
        }
        notificarOyentes();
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
                AuditoriaService.registrar(v.getSedeId(), AuditoriaService.MOD_VENTAS, "Venta anulada",
                        v.getComprobanteCompleto() + " \u00b7 S/ " + v.getTotal());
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
                AuditoriaService.registrar(AuditoriaService.MOD_PERSONAL, "Personal registrado",
                        p.getId() + " \u00b7 " + p.getNombre());
            } else if (!prev.equals(firmaPersonal(p))) {
                PERSONAL_DAO.actualizar(p);
                AuditoriaService.registrar(AuditoriaService.MOD_PERSONAL, "Personal editado",
                        p.getId() + " \u00b7 " + p.getNombre());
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
                AuditoriaService.registrar(AuditoriaService.MOD_ALUMNOS, "Alumno registrado",
                        a.getId() + " \u00b7 " + a.getNombreCompleto());
            } else if (!prev.equals(firmaAlumno(a))) {
                ALUMNO_DAO.actualizar(a);
                AuditoriaService.registrar(AuditoriaService.MOD_ALUMNOS, "Alumno editado",
                        a.getId() + " \u00b7 " + a.getNombreCompleto());
            }
        }

        Set<String> asistenciasActuales = new HashSet<>();
        List<Asistencia> asistenciasPorGuardar = new ArrayList<>();
        for (Asistencia a : ASISTENCIAS) {
            String k = claveAsistencia(a);
            asistenciasActuales.add(k);
            String prev = SNAP_ASISTENCIAS.get(k);
            if (prev == null || !prev.equals(firmaAsistencia(a))) {
                asistenciasPorGuardar.add(a);
            }
        }
        ASISTENCIA_DAO.guardarVarias(asistenciasPorGuardar);
        if (!asistenciasPorGuardar.isEmpty()) {
            AuditoriaService.registrar(AuditoriaService.MOD_ASISTENCIA, "Asistencia registrada",
                    asistenciasPorGuardar.size() + " marcaci\u00f3n(es)");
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
        List<MovimientoCaja> cajaNueva = new ArrayList<>();
        for (MovimientoCaja m : CAJA) {
            Integer id = IDS_CAJA.get(m);
            if (id == null) {
                cajaNueva.add(m);
            } else {
                cajaActual.add(id);
                String prev = SNAP_CAJA.get(id);
                if (prev == null || !prev.equals(firmaCaja(m))) {
                    CAJA_DAO.actualizar(id, m);
                }
            }
        }

        List<Integer> idsNuevos = CAJA_DAO.insertarVarios(cajaNueva);
        for (int i = 0; i < idsNuevos.size(); i++) {
            IDS_CAJA.put(cajaNueva.get(i), idsNuevos.get(i));
            cajaActual.add(idsNuevos.get(i));
            MovimientoCaja m = cajaNueva.get(i);
            AuditoriaService.registrar(m.getSedeId(), AuditoriaService.MOD_CAJA, "Movimiento de caja",
                    m.getConcepto() + " \u00b7 S/ " + m.getMonto());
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
                AuditoriaService.registrar(AuditoriaService.MOD_ALUMNOS, "Alumno eliminado", id);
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
                AuditoriaService.registrar(AuditoriaService.MOD_PERSONAL, "Personal eliminado", id);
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

    private static int idSesion;
    private static String rolSesion;

    public static void iniciarSesion(com.cdtm.erp.model.Usuario cuenta) {
        emailSesion = cuenta.getUsuario().trim().toLowerCase();
        idSesion = cuenta.getId();
        rolSesion = cuenta.getRol();
        OfflineSyncManager.iniciar();
        AuditoriaService.registrar(AuditoriaService.MOD_SESION, "Inicio de sesi\u00f3n", "Ingreso al sistema");
    }

    public static void cerrarSesion() {
        if (emailSesion != null) {
            // S\u00edncrono: tras el cierre puede venir System.exit y el hilo daemon de auditor\u00eda morir\u00eda.
            AuditoriaService.registrarAhora(AuditoriaService.MOD_SESION, "Cierre de sesi\u00f3n", "Salida del sistema");
        }
        emailSesion = null;
        idSesion = 0;
        rolSesion = null;
    }

    public static boolean haySesion() {
        return emailSesion != null;
    }

    public static String getEmailSesion() {
        return emailSesion == null ? "" : emailSesion;
    }

    public static int getIdSesion() {
        return idSesion;
    }

    public static String getRolSesion() {
        return rolSesion == null ? "" : rolSesion;
    }

    public static boolean esAdmin() {
        return com.cdtm.erp.model.Usuario.ROL_ADMIN.equals(rolSesion);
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
            if (OfflineSyncManager.estaOffline()) {
                guardarSinConexion();
            } else {
                sincronizarConBD();
                recargarDesdeBD();
            }
        } catch (SQLException ex) {
            if (OfflineSyncManager.esFalloDeRed(ex)) {
                OfflineSyncManager.avisarFallo(ex);
                guardarSinConexion();
                sincronizando = false;
                notificarOyentes();
                return;
            }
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

    private static int idCajaTemporal = 0;
    private static boolean avisoOfflineMostrado;

    /**
     * Sin conexión: las asistencias y los cobros de caja nuevos o cambiados se guardan en la cola local y
     * se marcan como guardados en memoria (para no encolarlos dos veces). El resto de cambios necesita red.
     */
    private static void guardarSinConexion() {
        OfflineSyncManager.LoteAsistencias lote = new OfflineSyncManager.LoteAsistencias();
        for (Asistencia a : ASISTENCIAS) {
            String k = claveAsistencia(a);
            String firma = firmaAsistencia(a);
            if (!firma.equals(SNAP_ASISTENCIAS.get(k))) {
                lote.items.add(a);
                SNAP_ASISTENCIAS.put(k, firma);
            }
        }
        if (!lote.items.isEmpty()) {
            OfflineSyncManager.encolar(OfflineSyncManager.ASISTENCIA, lote);
            AuditoriaService.registrar(AuditoriaService.MOD_ASISTENCIA, "Asistencia (offline)",
                    lote.items.size() + " marcaci\u00f3n(es) pendientes de subir");
        }
        for (MovimientoCaja m : CAJA) {
            if (IDS_CAJA.get(m) == null) {
                OfflineSyncManager.encolar(OfflineSyncManager.CAJA, m);
                int tmp = --idCajaTemporal;
                IDS_CAJA.put(m, tmp);
                SNAP_CAJA.put(tmp, firmaCaja(m));
                AuditoriaService.registrar(m.getSedeId(), AuditoriaService.MOD_CAJA, "Cobro (offline)",
                        m.getConcepto() + " \u00b7 S/ " + m.getMonto());
            }
        }
        if (!avisoOfflineMostrado) {
            avisoOfflineMostrado = true;
            com.cdtm.erp.ui.ModernDialog.message(null, "Sin conexi\u00f3n con la base de datos.\n"
                    + "Las asistencias, cobros y ventas se guardan en este equipo y se subir\u00e1n solos al volver la red.\n"
                    + "Otros cambios (alumnos, personal, horarios...) requieren conexi\u00f3n.",
                    "Modo sin conexi\u00f3n", JOptionPane.INFORMATION_MESSAGE);
        }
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

    // ------------------------------------------------------------------ asistencia

    /**
     * Busca solo en memoria. Consultar la base por cada fila sin registro congelaba la pantalla; los
     * registros de otros equipos llegan con {@link Sincronizador}.
     */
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
        return null;
    }

    // ------------------------------------------------------------------ utilidades internas

    private static void mostrarErrorBD(String titulo, SQLException ex) {
        ex.printStackTrace();
        if (OfflineSyncManager.esFalloDeRed(ex)) {
            OfflineSyncManager.avisarFallo(ex);
            com.cdtm.erp.ui.ModernDialog.message(null, titulo + ":\nSin conexi\u00f3n con la base de datos. "
                    + "Esta operaci\u00f3n requiere red; int\u00e9ntelo de nuevo al reconectarse.",
                    "Sin conexi\u00f3n", JOptionPane.WARNING_MESSAGE);
            return;
        }
        com.cdtm.erp.ui.ModernDialog.message(null, titulo + ":\n" + ex.getMessage(),
                "Error de Base de Datos", JOptionPane.ERROR_MESSAGE);
    }

    private static String nz(Object o) {
        return o == null ? "" : String.valueOf(o);
    }

    /**
     * Incorpora a memoria lo que el escáner del celular escribió directo en la base, sin pisar marcas locales aún no
     * guardadas. Devuelve los registros nuevos o cambiados. Llamar en el hilo de Swing.
     */
    public static List<Asistencia> incorporarAsistenciasExternas(List<Asistencia> deLaBase) {
        Map<String, Integer> posicion = new HashMap<>();
        for (int i = 0; i < ASISTENCIAS.size(); i++) {
            posicion.put(claveAsistencia(ASISTENCIAS.get(i)), i);
        }
        List<Asistencia> llegadas = new ArrayList<>();
        for (Asistencia a : deLaBase) {
            if (!EscanerService.OBS_ESCANER.equals(a.getObservaciones())) {
                continue;
            }
            String k = claveAsistencia(a);
            String firma = firmaAsistencia(a);
            Integer i = posicion.get(k);
            if (i == null) {
                ASISTENCIAS.add(a);
            } else {
                String local = firmaAsistencia(ASISTENCIAS.get(i));
                if (local.equals(firma) || !local.equals(SNAP_ASISTENCIAS.get(k))) {
                    continue;
                }
                ASISTENCIAS.set(i, a);
            }
            SNAP_ASISTENCIAS.put(k, firma);
            llegadas.add(a);
        }
        return llegadas;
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

    private static String firmaCertificacion(CertificacionPersonal c) {
        return "certificacion|" + c.getId() + "|" + nz(c.getPersonalId()) + "|" + nz(c.getNombre()) + "|"
                + nz(c.getEntidad()) + "|" + nz(c.getFechaVencimiento()) + "|" + nz(c.getEstado());
    }

    private static String firmaCuota(CuotaPension c) {
        return "cuota|" + c.getId() + "|" + nz(c.getAlumnoId()) + "|" + c.getNumeroCuota() + "|"
                + nz(c.getFechaVencimiento()) + "|" + c.getMonto() + "|" + nz(c.getEstado()) + "|"
                + nz(c.getFechaPago()) + "|" + nz(c.getMedioPago());
    }

    private static String firmaProducto(Producto p) {
        return "producto|" + p.getId() + "|" + nz(p.getCodigo()) + "|" + nz(p.getNombre()) + "|"
                + nz(p.getCategoria()) + "|" + p.getPrecioVenta() + "|" + p.getCostoUnitario() + "|"
                + p.getStock() + "|" + nz(p.getImagen()) + "|" + p.isActivo();
    }

    private static String firmaVenta(Venta v) {
        return "venta|" + v.getId() + "|" + v.getComprobanteCompleto() + "|" + nz(v.getEstado()) + "|"
                + nz(v.getFechaHora()) + "|" + nz(v.getSedeId()) + "|" + v.getTotal();
    }
}
