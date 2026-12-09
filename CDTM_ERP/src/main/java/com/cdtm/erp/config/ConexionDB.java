package com.cdtm.erp.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Gestión centralizada de conexiones JDBC hacia SQLite para CDTM_ERP.
 * Activa PRAGMA foreign_keys = ON, inicializa el esquema completo y aplica migraciones no destructivas.
 */
public final class ConexionDB {

    public static final String DRIVER = "org.sqlite.JDBC";
    public static final String DB_FILE = "database/cdtm_erp.db";
    public static final String URL = "jdbc:sqlite:" + DB_FILE;
    public static final String USER = "";
    public static final String PASSWORD = "";

    private static volatile boolean driverVerificado = false;
    private static volatile boolean esquemaInicializado = false;

    private ConexionDB() {
    }

    /** Verifica que el driver JDBC de SQLite esté disponible en el classpath. */
    public static void verificarDriver() throws SQLException {
        if (driverVerificado) {
            return;
        }
        try {
            Class.forName(DRIVER);
            driverVerificado = true;
        } catch (ClassNotFoundException ex) {
            throw new SQLException(
                    "No se encontró el driver JDBC de SQLite (" + DRIVER + "). "
                    + "Agrega sqlite-jdbc-*.jar y slf4j-api-*.jar en Properties -> Libraries -> Compile.", ex);
        }
    }

    /** Abre una nueva conexión JDBC con integridad referencial habilitada. */
    public static Connection getConnection() throws SQLException {
        verificarDriver();
        java.io.File carpeta = new java.io.File(DB_FILE).getAbsoluteFile().getParentFile();
        if (carpeta != null && !carpeta.exists()) {
            carpeta.mkdirs();
        }
        Connection conn = (USER == null || USER.isEmpty())
                ? DriverManager.getConnection(URL)
                : DriverManager.getConnection(URL, USER, PASSWORD);
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON;");
            st.execute("PRAGMA busy_timeout = 5000;");
        } catch (SQLException ex) {
            conn.close();
            throw ex;
        }
        return conn;
    }

    /** Comprueba la conectividad básica contra SQLite. */
    public static boolean probarConexion() throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT 1");
             ResultSet rs = ps.executeQuery()) {
            return rs.next() && rs.getInt(1) == 1;
        }
    }

    /** Crea todas las tablas e índices si aún no existen y ejecuta migraciones no destructivas. */
    public static synchronized void inicializarEsquema() throws SQLException {
        if (esquemaInicializado) {
            return;
        }
        String[] sentencias = {
            "CREATE TABLE IF NOT EXISTS configuracion ("
                + "clave TEXT PRIMARY KEY, "
                + "valor TEXT NOT NULL)",

            "CREATE TABLE IF NOT EXISTS sede ("
                + "id TEXT PRIMARY KEY, "
                + "nombre TEXT NOT NULL, "
                + "direccion TEXT NOT NULL DEFAULT '', "
                + "contacto TEXT NOT NULL DEFAULT '', "
                + "tipo_alquiler TEXT NOT NULL CHECK (tipo_alquiler IN ('Mensual', 'Por hora', 'Anual')), "
                + "costo_mensual REAL NOT NULL DEFAULT 0 CHECK (costo_mensual >= 0))",

            "CREATE TABLE IF NOT EXISTS centro_costo ("
                + "id TEXT PRIMARY KEY, "
                + "nombre TEXT NOT NULL, "
                + "descripcion TEXT NOT NULL DEFAULT '', "
                + "activo INTEGER NOT NULL DEFAULT 1 CHECK (activo IN (0, 1)))",

            "CREATE TABLE IF NOT EXISTS deporte ("
                + "id TEXT PRIMARY KEY, "
                + "nombre TEXT NOT NULL UNIQUE)",

            "CREATE TABLE IF NOT EXISTS personal ("
                + "id TEXT PRIMARY KEY, "
                + "nombre TEXT NOT NULL, "
                + "dni TEXT UNIQUE CHECK (dni IS NULL OR length(dni) = 8), "
                + "telefono TEXT NOT NULL DEFAULT '', "
                + "especialidad TEXT NOT NULL DEFAULT '', "
                + "rol TEXT NOT NULL CHECK (rol IN ('ADM', 'REC', 'ENT')), "
                + "precio_hora REAL NOT NULL DEFAULT 0 CHECK (precio_hora >= 0), "
                + "activo INTEGER NOT NULL DEFAULT 1 CHECK (activo IN (0, 1)), "
                + "usuario TEXT UNIQUE COLLATE NOCASE, "
                + "clave_hash TEXT NOT NULL DEFAULT '')",

            "CREATE TABLE IF NOT EXISTS certificacion_personal ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "personal_id TEXT NOT NULL, "
                + "nombre TEXT NOT NULL, "
                + "entidad TEXT NOT NULL DEFAULT '', "
                + "fecha_vencimiento TEXT, "
                + "estado TEXT NOT NULL DEFAULT 'Vigente', "
                + "FOREIGN KEY (personal_id) REFERENCES personal(id) ON UPDATE CASCADE ON DELETE CASCADE)",

            "CREATE TABLE IF NOT EXISTS horario ("
                + "id TEXT PRIMARY KEY, "
                + "sede_id TEXT NOT NULL, "
                + "deporte_id TEXT NOT NULL, "
                + "categoria INTEGER NOT NULL CHECK (categoria BETWEEN 1990 AND 2100), "
                + "hora_inicio TEXT NOT NULL CHECK (length(hora_inicio) = 5), "
                + "hora_fin TEXT NOT NULL CHECK (length(hora_fin) = 5 AND hora_fin > hora_inicio), "
                + "FOREIGN KEY (sede_id) REFERENCES sede(id) ON UPDATE CASCADE ON DELETE RESTRICT, "
                + "FOREIGN KEY (deporte_id) REFERENCES deporte(id) ON UPDATE CASCADE ON DELETE RESTRICT)",

            "CREATE TABLE IF NOT EXISTS horario_profesor ("
                + "horario_id TEXT NOT NULL, "
                + "personal_id TEXT NOT NULL, "
                + "PRIMARY KEY (horario_id, personal_id), "
                + "FOREIGN KEY (horario_id) REFERENCES horario(id) ON UPDATE CASCADE ON DELETE CASCADE, "
                + "FOREIGN KEY (personal_id) REFERENCES personal(id) ON UPDATE CASCADE ON DELETE RESTRICT)",

            "CREATE TABLE IF NOT EXISTS alumno ("
                + "id TEXT PRIMARY KEY, "
                + "nombres TEXT NOT NULL, "
                + "apellidos TEXT NOT NULL, "
                + "dni TEXT UNIQUE CHECK (dni IS NULL OR length(dni) = 8), "
                + "sexo TEXT NOT NULL CHECK (sexo IN ('M', 'F')), "
                + "fecha_nacimiento TEXT NOT NULL, "
                + "deporte_id TEXT NOT NULL, "
                + "sede_id TEXT NOT NULL, "
                + "horario_id TEXT, "
                + "foto TEXT NOT NULL DEFAULT '', "
                + "seguro TEXT NOT NULL DEFAULT '', "
                + "apoderado TEXT NOT NULL DEFAULT '', "
                + "celular TEXT NOT NULL DEFAULT '', "
                + "correo TEXT NOT NULL DEFAULT '', "
                + "condicion TEXT NOT NULL DEFAULT 'Ninguna' CHECK (condicion IN ('Ninguna', 'Media Beca', 'Becado')), "
                + "modalidad TEXT NOT NULL DEFAULT 'Formativo' CHECK (modalidad IN ('Formativo', 'Competitivo')), "
                + "estado TEXT NOT NULL DEFAULT 'Activo' CHECK (estado IN ('Activo', 'Inactivo')), "
                + "costo_matricula REAL NOT NULL DEFAULT 0 CHECK (costo_matricula >= 0), "
                + "costo_mensualidad REAL NOT NULL DEFAULT 0 CHECK (costo_mensualidad >= 0), "
                + "meses INTEGER NOT NULL DEFAULT 1 CHECK (meses >= 0), "
                + "monto_pagado REAL NOT NULL DEFAULT 0 CHECK (monto_pagado >= 0), "
                + "fecha_registro TEXT NOT NULL, "
                + "FOREIGN KEY (deporte_id) REFERENCES deporte(id) ON UPDATE CASCADE ON DELETE RESTRICT, "
                + "FOREIGN KEY (sede_id) REFERENCES sede(id) ON UPDATE CASCADE ON DELETE RESTRICT, "
                + "FOREIGN KEY (horario_id) REFERENCES horario(id) ON UPDATE CASCADE ON DELETE SET NULL)",

            "CREATE TABLE IF NOT EXISTS alumno_sede_habilitada ("
                + "alumno_id TEXT NOT NULL, "
                + "sede_id TEXT NOT NULL, "
                + "PRIMARY KEY (alumno_id, sede_id), "
                + "FOREIGN KEY (alumno_id) REFERENCES alumno(id) ON UPDATE CASCADE ON DELETE CASCADE, "
                + "FOREIGN KEY (sede_id) REFERENCES sede(id) ON UPDATE CASCADE ON DELETE CASCADE)",

            "CREATE TABLE IF NOT EXISTS cuota_pension ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "alumno_id TEXT NOT NULL, "
                + "numero_cuota INTEGER NOT NULL CHECK (numero_cuota >= 1), "
                + "fecha_vencimiento TEXT NOT NULL, "
                + "monto REAL NOT NULL DEFAULT 0 CHECK (monto >= 0), "
                + "estado TEXT NOT NULL DEFAULT 'Pendiente' CHECK (estado IN ('Pendiente', 'Pagada', 'Vencida')), "
                + "fecha_pago TEXT, "
                + "medio_pago TEXT NOT NULL DEFAULT '', "
                + "FOREIGN KEY (alumno_id) REFERENCES alumno(id) ON UPDATE CASCADE ON DELETE CASCADE)",

            "CREATE TABLE IF NOT EXISTS asistencia ("
                + "fecha TEXT NOT NULL, "
                + "tipo TEXT NOT NULL CHECK (tipo IN ('A', 'P')), "
                + "ref TEXT NOT NULL, "
                + "horario_id TEXT NOT NULL, "
                + "asistio INTEGER CHECK (asistio IS NULL OR asistio IN (0, 1)), "
                + "pago_campo INTEGER CHECK (pago_campo IS NULL OR pago_campo IN (0, 1)), "
                + "PRIMARY KEY (fecha, tipo, ref, horario_id), "
                + "FOREIGN KEY (horario_id) REFERENCES horario(id) ON UPDATE CASCADE ON DELETE CASCADE)",

            "CREATE TABLE IF NOT EXISTS kit_venta ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "codigo TEXT NOT NULL, "
                + "alumno_id TEXT NOT NULL, "
                + "alumno_nombre TEXT NOT NULL, "
                + "sede_id TEXT NOT NULL, "
                + "prenda TEXT NOT NULL, "
                + "talla TEXT NOT NULL, "
                + "nombre_camiseta TEXT NOT NULL DEFAULT '', "
                + "numero TEXT NOT NULL DEFAULT '', "
                + "fecha_pedido TEXT NOT NULL, "
                + "fecha_entrega TEXT, "
                + "precio_publico REAL NOT NULL DEFAULT 0 CHECK (precio_publico >= 0), "
                + "costo_confeccion REAL NOT NULL DEFAULT 0 CHECK (costo_confeccion >= 0), "
                + "FOREIGN KEY (alumno_id) REFERENCES alumno(id) ON UPDATE CASCADE ON DELETE RESTRICT, "
                + "FOREIGN KEY (sede_id) REFERENCES sede(id) ON UPDATE CASCADE ON DELETE RESTRICT)",

            "CREATE TABLE IF NOT EXISTS movimiento_caja ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "fecha TEXT NOT NULL, "
                + "sede_id TEXT NOT NULL, "
                + "tipo TEXT NOT NULL CHECK (tipo IN ('I', 'E')), "
                + "concepto TEXT NOT NULL, "
                + "detalle TEXT NOT NULL DEFAULT '', "
                + "monto REAL NOT NULL CHECK (monto >= 0), "
                + "origen TEXT, "
                + "FOREIGN KEY (sede_id) REFERENCES sede(id) ON UPDATE CASCADE ON DELETE RESTRICT)",

            "CREATE TABLE IF NOT EXISTS contrato_alquiler ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "sede_id TEXT NOT NULL, "
                + "fecha_inicio TEXT NOT NULL, "
                + "fecha_fin TEXT NOT NULL, "
                + "monto_mensual REAL NOT NULL DEFAULT 0 CHECK (monto_mensual >= 0), "
                + "arrendador TEXT NOT NULL DEFAULT '', "
                + "observaciones TEXT NOT NULL DEFAULT '', "
                + "rescindido INTEGER NOT NULL DEFAULT 0 CHECK (rescindido IN (0, 1)), "
                + "FOREIGN KEY (sede_id) REFERENCES sede(id) ON UPDATE CASCADE ON DELETE CASCADE)",

            "CREATE TABLE IF NOT EXISTS producto ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "codigo TEXT NOT NULL UNIQUE, "
                + "nombre TEXT NOT NULL, "
                + "categoria TEXT NOT NULL CHECK (categoria IN ('Uniformes', 'Implementos deportivos', 'Bebidas', 'Servicios')), "
                + "precio_venta REAL NOT NULL DEFAULT 0 CHECK (precio_venta >= 0), "
                + "costo_unitario REAL NOT NULL DEFAULT 0 CHECK (costo_unitario >= 0), "
                + "stock INTEGER NOT NULL DEFAULT 0 CHECK (stock >= 0), "
                + "imagen TEXT NOT NULL DEFAULT '', "
                + "activo INTEGER NOT NULL DEFAULT 1 CHECK (activo IN (0, 1)))",

            "CREATE TABLE IF NOT EXISTS venta ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "serie_comprobante TEXT NOT NULL DEFAULT 'B001', "
                + "numero_comprobante TEXT NOT NULL, "
                + "fecha_hora TEXT NOT NULL, "
                + "sede_id TEXT NOT NULL, "
                + "cajero TEXT NOT NULL DEFAULT '', "
                + "cliente_nombre TEXT NOT NULL DEFAULT 'P\u00fablico General', "
                + "cliente_doc TEXT NOT NULL DEFAULT '', "
                + "medio_pago TEXT NOT NULL DEFAULT 'Efectivo', "
                + "subtotal REAL NOT NULL DEFAULT 0 CHECK (subtotal >= 0), "
                + "descuento REAL NOT NULL DEFAULT 0 CHECK (descuento >= 0), "
                + "total REAL NOT NULL DEFAULT 0 CHECK (total >= 0), "
                + "monto_recibido REAL NOT NULL DEFAULT 0 CHECK (monto_recibido >= 0), "
                + "vuelto REAL NOT NULL DEFAULT 0 CHECK (vuelto >= 0), "
                + "estado TEXT NOT NULL DEFAULT 'Registrada' CHECK (estado IN ('Registrada', 'Anulada')), "
                + "UNIQUE (serie_comprobante, numero_comprobante), "
                + "FOREIGN KEY (sede_id) REFERENCES sede(id) ON UPDATE CASCADE ON DELETE RESTRICT)",

            "CREATE TABLE IF NOT EXISTS venta_detalle ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "venta_id INTEGER NOT NULL, "
                + "producto_id INTEGER, "
                + "producto_nombre TEXT NOT NULL, "
                + "cantidad INTEGER NOT NULL CHECK (cantidad > 0), "
                + "precio_unitario REAL NOT NULL DEFAULT 0 CHECK (precio_unitario >= 0), "
                + "costo_unitario REAL NOT NULL DEFAULT 0 CHECK (costo_unitario >= 0), "
                + "subtotal REAL NOT NULL DEFAULT 0 CHECK (subtotal >= 0), "
                + "FOREIGN KEY (venta_id) REFERENCES venta(id) ON UPDATE CASCADE ON DELETE CASCADE, "
                + "FOREIGN KEY (producto_id) REFERENCES producto(id) ON UPDATE CASCADE ON DELETE SET NULL)",

            "CREATE INDEX IF NOT EXISTS idx_contrato_sede ON contrato_alquiler(sede_id, fecha_inicio)",
            "CREATE INDEX IF NOT EXISTS idx_personal_rol_activo ON personal(rol, activo)",
            "CREATE INDEX IF NOT EXISTS idx_certificacion_personal ON certificacion_personal(personal_id)",
            "CREATE INDEX IF NOT EXISTS idx_horario_sede_dep_cat ON horario(sede_id, deporte_id, categoria)",
            "CREATE INDEX IF NOT EXISTS idx_horario_prof_personal ON horario_profesor(personal_id)",
            "CREATE INDEX IF NOT EXISTS idx_alumno_sede_dep ON alumno(sede_id, deporte_id)",
            "CREATE INDEX IF NOT EXISTS idx_alumno_horario_estado ON alumno(horario_id, estado)",
            "CREATE INDEX IF NOT EXISTS idx_alumno_fecha_registro ON alumno(fecha_registro)",
            "CREATE INDEX IF NOT EXISTS idx_cuota_alumno_estado ON cuota_pension(alumno_id, estado)",
            "CREATE INDEX IF NOT EXISTS idx_asistencia_horario ON asistencia(horario_id, fecha)",
            "CREATE INDEX IF NOT EXISTS idx_asistencia_tipo_ref ON asistencia(tipo, ref, fecha)",
            "CREATE INDEX IF NOT EXISTS idx_kit_sede_fecha ON kit_venta(sede_id, fecha_pedido)",
            "CREATE INDEX IF NOT EXISTS idx_kit_alumno ON kit_venta(alumno_id)",
            "CREATE INDEX IF NOT EXISTS idx_caja_sede_fecha ON movimiento_caja(sede_id, fecha)",
            "CREATE INDEX IF NOT EXISTS idx_caja_origen ON movimiento_caja(origen)",
            "CREATE INDEX IF NOT EXISTS idx_producto_categoria_activo ON producto(categoria, activo)",
            "CREATE INDEX IF NOT EXISTS idx_venta_sede_fecha ON venta(sede_id, fecha_hora)",
            "CREATE INDEX IF NOT EXISTS idx_venta_detalle_venta ON venta_detalle(venta_id)"
        };

        try (Connection conn = getConnection();
             Statement st = conn.createStatement()) {
            for (String sql : sentencias) {
                st.execute(sql);
            }
            migrarSedes(conn);
            migrarModulosV2(conn);
            esquemaInicializado = true;
        }
    }

    private static boolean tieneColumna(Connection conn, String tabla, String columna) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("PRAGMA table_info(" + tabla + ")")) {
            while (rs.next()) {
                if (columna.equalsIgnoreCase(rs.getString("name"))) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void agregarColumnaSiNoExiste(Connection conn, String tabla, String columna, String definicion)
            throws SQLException {
        if (!tieneColumna(conn, tabla, columna)) {
            try (Statement st = conn.createStatement()) {
                st.execute("ALTER TABLE " + tabla + " ADD COLUMN " + columna + " " + definicion);
            }
        }
    }

    /**
     * Migración no destructiva heredada de Sedes_final: agrega a "sede" centro_costo_id y activa,
     * y genera centros de costo y contratos iniciales para sedes sin ellos.
     */
    public static void migrarSedes(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement()) {
            agregarColumnaSiNoExiste(conn, "sede", "centro_costo_id", "TEXT NOT NULL DEFAULT ''");
            agregarColumnaSiNoExiste(conn, "sede", "activa", "INTEGER NOT NULL DEFAULT 1");

            int siguiente = 1;
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM centro_costo")) {
                siguiente = rs.next() ? rs.getInt(1) + 1 : 1;
            }
            java.util.List<String[]> sinCentro = new java.util.ArrayList<>();
            try (ResultSet rs = st.executeQuery("SELECT id, nombre FROM sede WHERE centro_costo_id = '' ORDER BY rowid")) {
                while (rs.next()) {
                    sinCentro.add(new String[]{rs.getString(1), rs.getString(2)});
                }
            }
            for (String[] s : sinCentro) {
                String cc = null;
                while (cc == null) {
                    String cand = String.format("CC-%03d", siguiente++);
                    try (PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM centro_costo WHERE id = ?")) {
                        ps.setString(1, cand);
                        try (ResultSet r = ps.executeQuery()) {
                            if (!r.next()) {
                                cc = cand;
                            }
                        }
                    }
                }
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO centro_costo (id, nombre, descripcion, activo) VALUES (?, ?, ?, 1)")) {
                    ps.setString(1, cc);
                    ps.setString(2, "Sede " + s[1]);
                    ps.setString(3, "Gastos de la sede " + s[1]);
                    ps.executeUpdate();
                }
                try (PreparedStatement ps = conn.prepareStatement("UPDATE sede SET centro_costo_id = ? WHERE id = ?")) {
                    ps.setString(1, cc);
                    ps.setString(2, s[0]);
                    ps.executeUpdate();
                }
            }
            int anio = java.time.LocalDate.now().getYear();
            st.execute("INSERT INTO contrato_alquiler (sede_id, fecha_inicio, fecha_fin, monto_mensual, arrendador, observaciones) "
                    + "SELECT id, '" + anio + "-01-01', '" + anio + "-12-31', costo_mensual, '', 'Contrato inicial generado al migrar' "
                    + "FROM sede WHERE costo_mensual > 0 AND id NOT IN (SELECT sede_id FROM contrato_alquiler)");
        }
    }

    /**
     * Migración no destructiva V2 para Personal, Horarios, Matrícula, Asistencia y Caja/POS.
     */
    public static void migrarModulosV2(Connection conn) throws SQLException {
        // Personal
        agregarColumnaSiNoExiste(conn, "personal", "foto", "TEXT NOT NULL DEFAULT ''");
        agregarColumnaSiNoExiste(conn, "personal", "correo", "TEXT NOT NULL DEFAULT ''");
        agregarColumnaSiNoExiste(conn, "personal", "tipo_contrato", "TEXT NOT NULL DEFAULT 'Planilla'");
        agregarColumnaSiNoExiste(conn, "personal", "fecha_inicio", "TEXT");
        agregarColumnaSiNoExiste(conn, "personal", "fecha_fin", "TEXT");
        agregarColumnaSiNoExiste(conn, "personal", "sueldo_fijo", "REAL NOT NULL DEFAULT 0");
        agregarColumnaSiNoExiste(conn, "personal", "jornada", "TEXT NOT NULL DEFAULT 'Tiempo completo'");
        agregarColumnaSiNoExiste(conn, "personal", "permite_multisede", "INTEGER NOT NULL DEFAULT 0");

        // Horario
        agregarColumnaSiNoExiste(conn, "horario", "dias_semana", "TEXT NOT NULL DEFAULT 'Lun - Mi\u00e9 - Vie'");
        agregarColumnaSiNoExiste(conn, "horario", "cupo_maximo", "INTEGER NOT NULL DEFAULT 15");

        // Alumno
        agregarColumnaSiNoExiste(conn, "alumno", "contacto_emergencia_nombre", "TEXT NOT NULL DEFAULT ''");
        agregarColumnaSiNoExiste(conn, "alumno", "contacto_emergencia_tel", "TEXT NOT NULL DEFAULT ''");
        agregarColumnaSiNoExiste(conn, "alumno", "consentimiento_datos", "INTEGER NOT NULL DEFAULT 0");
        agregarColumnaSiNoExiste(conn, "alumno", "apoderado_dni", "TEXT NOT NULL DEFAULT ''");
        agregarColumnaSiNoExiste(conn, "alumno", "apoderado_parentesco", "TEXT NOT NULL DEFAULT ''");
        agregarColumnaSiNoExiste(conn, "alumno", "metodo_pago", "TEXT NOT NULL DEFAULT 'Efectivo'");

        // Asistencia
        agregarColumnaSiNoExiste(conn, "asistencia", "estado", "TEXT NOT NULL DEFAULT ''");
        agregarColumnaSiNoExiste(conn, "asistencia", "hora_entrada", "TEXT NOT NULL DEFAULT ''");
        agregarColumnaSiNoExiste(conn, "asistencia", "hora_salida", "TEXT NOT NULL DEFAULT ''");
        agregarColumnaSiNoExiste(conn, "asistencia", "minutos_trabajados", "INTEGER NOT NULL DEFAULT 0");
        agregarColumnaSiNoExiste(conn, "asistencia", "observaciones", "TEXT NOT NULL DEFAULT ''");

        // MovimientoCaja
        agregarColumnaSiNoExiste(conn, "movimiento_caja", "medio_pago", "TEXT NOT NULL DEFAULT 'Efectivo'");
    }

    public static String leerConfiguracion(String clave, String valorPorDefecto) throws SQLException {
        String sql = "SELECT valor FROM configuracion WHERE clave = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, clave);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("valor") : valorPorDefecto;
            }
        }
    }

    public static void guardarConfiguracion(String clave, String valor) throws SQLException {
        String sql = "INSERT INTO configuracion (clave, valor) VALUES (?, ?) "
                + "ON CONFLICT(clave) DO UPDATE SET valor = excluded.valor";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, clave);
            ps.setString(2, valor);
            ps.executeUpdate();
        }
    }
}