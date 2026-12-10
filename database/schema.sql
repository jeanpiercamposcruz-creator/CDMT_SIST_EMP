-- ============================================================================
-- CDTM_ERP V3 - Esquema relacional para SQLite (modo local / sin conexion)
-- 28 tablas: 26 del negocio + sesiones_activas (presencia) + auditoria_eventos.
-- La aplicacion crea/migra estas tablas sola al iniciar (ConexionDB, PresenciaService,
-- AuditoriaService); este script sirve para crear la base a mano o desde DB Browser.
-- ============================================================================
PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS configuracion (
    clave TEXT PRIMARY KEY,
    valor TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS centro_costo (
    id          TEXT PRIMARY KEY,
    nombre      TEXT NOT NULL,
    descripcion TEXT NOT NULL DEFAULT '',
    activo      INTEGER NOT NULL DEFAULT 1 CHECK (activo IN (0, 1))
);

CREATE TABLE IF NOT EXISTS sede (
    id              TEXT PRIMARY KEY,
    nombre          TEXT NOT NULL,
    direccion       TEXT NOT NULL DEFAULT '',
    contacto        TEXT NOT NULL DEFAULT '',
    tipo_alquiler   TEXT NOT NULL CHECK (tipo_alquiler IN ('Mensual', 'Por hora', 'Anual')),
    costo_mensual   REAL NOT NULL DEFAULT 0 CHECK (costo_mensual >= 0),
    centro_costo_id TEXT NOT NULL DEFAULT '',
    activa          INTEGER NOT NULL DEFAULT 1 CHECK (activa IN (0, 1)),
    version         INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS contrato_alquiler (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    sede_id       TEXT NOT NULL,
    fecha_inicio  TEXT NOT NULL,
    fecha_fin     TEXT NOT NULL,
    monto_mensual REAL NOT NULL DEFAULT 0 CHECK (monto_mensual >= 0),
    arrendador    TEXT NOT NULL DEFAULT '',
    observaciones TEXT NOT NULL DEFAULT '',
    rescindido    INTEGER NOT NULL DEFAULT 0 CHECK (rescindido IN (0, 1)),
    version       INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY (sede_id) REFERENCES sede(id) ON UPDATE CASCADE ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS deporte (
    id     TEXT PRIMARY KEY,
    nombre TEXT NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS personal (
    id                TEXT PRIMARY KEY,
    nombre            TEXT NOT NULL,
    dni               TEXT UNIQUE CHECK (dni IS NULL OR length(dni) = 8),
    telefono          TEXT NOT NULL DEFAULT '',
    especialidad      TEXT NOT NULL DEFAULT '',
    rol               TEXT NOT NULL CHECK (rol IN ('ADM', 'REC', 'ENT')),
    precio_hora       REAL NOT NULL DEFAULT 0 CHECK (precio_hora >= 0),
    activo            INTEGER NOT NULL DEFAULT 1 CHECK (activo IN (0, 1)),
    usuario           TEXT UNIQUE COLLATE NOCASE,
    clave_hash        TEXT NOT NULL DEFAULT '',
    foto              TEXT NOT NULL DEFAULT '',
    correo            TEXT NOT NULL DEFAULT '',
    tipo_contrato     TEXT NOT NULL DEFAULT 'Planilla',
    fecha_inicio      TEXT,
    fecha_fin         TEXT,
    sueldo_fijo       REAL NOT NULL DEFAULT 0 CHECK (sueldo_fijo >= 0),
    jornada           TEXT NOT NULL DEFAULT 'Tiempo completo',
    permite_multisede INTEGER NOT NULL DEFAULT 0 CHECK (permite_multisede IN (0, 1)),
    version           INTEGER NOT NULL DEFAULT 0
);

-- Cuentas de acceso al sistema (usuario + contraseña cifrada con PBKDF2 y sal).
CREATE TABLE IF NOT EXISTS usuario (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    usuario       TEXT NOT NULL UNIQUE COLLATE NOCASE,
    clave_hash    TEXT NOT NULL,
    sal           TEXT NOT NULL,
    nombre        TEXT NOT NULL DEFAULT '',
    rol           TEXT NOT NULL DEFAULT 'ADMIN' CHECK (rol IN ('ADMIN', 'RECEPCION', 'ENTRENADOR')),
    personal_id   TEXT,
    activo        INTEGER NOT NULL DEFAULT 1 CHECK (activo IN (0, 1)),
    ultimo_acceso TEXT,
    clave_cambiada_en TEXT,
    creado_en     TEXT NOT NULL DEFAULT '',
    FOREIGN KEY (personal_id) REFERENCES personal(id) ON UPDATE CASCADE ON DELETE SET NULL
);

CREATE INDEX IF NOT EXISTS idx_usuario_activo ON usuario(activo);

-- Estado global del login: intentos fallidos, nivel de bloqueo y hora UTC de desbloqueo.
CREATE TABLE IF NOT EXISTS login_estado (
    id              INTEGER PRIMARY KEY CHECK (id = 1),
    intentos        INTEGER NOT NULL DEFAULT 0 CHECK (intentos >= 0),
    nivel           INTEGER NOT NULL DEFAULT 0 CHECK (nivel BETWEEN 0 AND 3),
    bloqueado_hasta TEXT,
    actualizado_en  TEXT NOT NULL DEFAULT ''
);

CREATE TABLE IF NOT EXISTS certificacion_personal (
    id                INTEGER PRIMARY KEY AUTOINCREMENT,
    personal_id       TEXT NOT NULL,
    nombre            TEXT NOT NULL,
    entidad           TEXT NOT NULL DEFAULT '',
    fecha_vencimiento TEXT,
    estado            TEXT NOT NULL DEFAULT 'Vigente',
    FOREIGN KEY (personal_id) REFERENCES personal(id) ON UPDATE CASCADE ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS horario (
    id          TEXT PRIMARY KEY,
    sede_id     TEXT NOT NULL,
    deporte_id  TEXT NOT NULL,
    categoria   INTEGER NOT NULL CHECK (categoria BETWEEN 1990 AND 2100),
    hora_inicio TEXT NOT NULL CHECK (length(hora_inicio) = 5),
    hora_fin    TEXT NOT NULL CHECK (length(hora_fin) = 5 AND hora_fin > hora_inicio),
    dias_semana TEXT NOT NULL DEFAULT 'Lun - Mié - Vie',
    cupo_maximo INTEGER NOT NULL DEFAULT 25 CHECK (cupo_maximo > 0),
    version     INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY (sede_id)    REFERENCES sede(id)    ON UPDATE CASCADE ON DELETE RESTRICT,
    FOREIGN KEY (deporte_id) REFERENCES deporte(id) ON UPDATE CASCADE ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS horario_profesor (
    horario_id  TEXT NOT NULL,
    personal_id TEXT NOT NULL,
    PRIMARY KEY (horario_id, personal_id),
    FOREIGN KEY (horario_id)  REFERENCES horario(id)  ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (personal_id) REFERENCES personal(id) ON UPDATE CASCADE ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS alumno (
    id                         TEXT PRIMARY KEY,
    nombres                    TEXT NOT NULL,
    apellidos                  TEXT NOT NULL,
    dni                        TEXT UNIQUE CHECK (dni IS NULL OR length(dni) = 8),
    sexo                       TEXT NOT NULL CHECK (sexo IN ('M', 'F')),
    fecha_nacimiento           TEXT NOT NULL,
    deporte_id                 TEXT NOT NULL,
    sede_id                    TEXT NOT NULL,
    horario_id                 TEXT,
    foto                       TEXT NOT NULL DEFAULT '',
    seguro                     TEXT NOT NULL DEFAULT '',
    apoderado                  TEXT NOT NULL DEFAULT '',
    celular                    TEXT NOT NULL DEFAULT '',
    correo                     TEXT NOT NULL DEFAULT '',
    condicion                  TEXT NOT NULL DEFAULT 'Ninguna' CHECK (condicion IN ('Ninguna', 'Media Beca', 'Becado')),
    modalidad                  TEXT NOT NULL DEFAULT 'Formativo' CHECK (modalidad IN ('Formativo', 'Competitivo')),
    estado                     TEXT NOT NULL DEFAULT 'Activo' CHECK (estado IN ('Activo', 'Inactivo')),
    costo_matricula            REAL NOT NULL DEFAULT 0 CHECK (costo_matricula >= 0),
    costo_mensualidad          REAL NOT NULL DEFAULT 0 CHECK (costo_mensualidad >= 0),
    meses                      INTEGER NOT NULL DEFAULT 1 CHECK (meses >= 0),
    monto_pagado               REAL NOT NULL DEFAULT 0 CHECK (monto_pagado >= 0),
    fecha_registro             TEXT NOT NULL,
    contacto_emergencia_nombre TEXT NOT NULL DEFAULT '',
    contacto_emergencia_tel    TEXT NOT NULL DEFAULT '',
    consentimiento_datos       INTEGER NOT NULL DEFAULT 0 CHECK (consentimiento_datos IN (0, 1)),
    apoderado_dni              TEXT NOT NULL DEFAULT '',
    apoderado_parentesco       TEXT NOT NULL DEFAULT '',
    metodo_pago                TEXT NOT NULL DEFAULT 'Efectivo',
    version                    INTEGER NOT NULL DEFAULT 0,
    FOREIGN KEY (deporte_id) REFERENCES deporte(id) ON UPDATE CASCADE ON DELETE RESTRICT,
    FOREIGN KEY (sede_id)    REFERENCES sede(id)    ON UPDATE CASCADE ON DELETE RESTRICT,
    FOREIGN KEY (horario_id) REFERENCES horario(id) ON UPDATE CASCADE ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS alumno_sede_habilitada (
    alumno_id TEXT NOT NULL,
    sede_id   TEXT NOT NULL,
    PRIMARY KEY (alumno_id, sede_id),
    FOREIGN KEY (alumno_id) REFERENCES alumno(id) ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (sede_id)   REFERENCES sede(id)   ON UPDATE CASCADE ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS cuota_pension (
    id                INTEGER PRIMARY KEY AUTOINCREMENT,
    alumno_id         TEXT NOT NULL,
    numero_cuota      INTEGER NOT NULL CHECK (numero_cuota >= 1),
    fecha_vencimiento TEXT NOT NULL,
    monto             REAL NOT NULL DEFAULT 0 CHECK (monto >= 0),
    estado            TEXT NOT NULL DEFAULT 'Pendiente' CHECK (estado IN ('Pendiente', 'Pagada', 'Vencida')),
    fecha_pago        TEXT,
    medio_pago        TEXT NOT NULL DEFAULT '',
    FOREIGN KEY (alumno_id) REFERENCES alumno(id) ON UPDATE CASCADE ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS asistencia (
    fecha              TEXT NOT NULL,
    tipo               TEXT NOT NULL CHECK (tipo IN ('A', 'P')),
    ref                TEXT NOT NULL,
    horario_id         TEXT NOT NULL,
    asistio            INTEGER CHECK (asistio IS NULL OR asistio IN (0, 1)),
    pago_campo         INTEGER CHECK (pago_campo IS NULL OR pago_campo IN (0, 1)),
    estado             TEXT NOT NULL DEFAULT '',
    hora_entrada       TEXT NOT NULL DEFAULT '',
    hora_salida        TEXT NOT NULL DEFAULT '',
    minutos_trabajados INTEGER NOT NULL DEFAULT 0,
    observaciones      TEXT NOT NULL DEFAULT '',
    PRIMARY KEY (fecha, tipo, ref, horario_id),
    FOREIGN KEY (horario_id) REFERENCES horario(id) ON UPDATE CASCADE ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS kit_venta (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo           TEXT NOT NULL,
    alumno_id        TEXT NOT NULL,
    alumno_nombre    TEXT NOT NULL,
    sede_id          TEXT NOT NULL,
    prenda           TEXT NOT NULL,
    talla            TEXT NOT NULL,
    nombre_camiseta  TEXT NOT NULL DEFAULT '',
    numero           TEXT NOT NULL DEFAULT '',
    fecha_pedido     TEXT NOT NULL,
    fecha_entrega    TEXT,
    precio_publico   REAL NOT NULL DEFAULT 0 CHECK (precio_publico >= 0),
    costo_confeccion REAL NOT NULL DEFAULT 0 CHECK (costo_confeccion >= 0),
    FOREIGN KEY (alumno_id) REFERENCES alumno(id) ON UPDATE CASCADE ON DELETE RESTRICT,
    FOREIGN KEY (sede_id)   REFERENCES sede(id)   ON UPDATE CASCADE ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS movimiento_caja (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    fecha      TEXT NOT NULL,
    sede_id    TEXT NOT NULL,
    tipo       TEXT NOT NULL CHECK (tipo IN ('I', 'E')),
    concepto   TEXT NOT NULL,
    detalle    TEXT NOT NULL DEFAULT '',
    monto      REAL NOT NULL CHECK (monto >= 0),
    origen     TEXT,
    referencia TEXT,
    medio_pago TEXT NOT NULL DEFAULT 'Efectivo',
    FOREIGN KEY (sede_id) REFERENCES sede(id) ON UPDATE CASCADE ON DELETE RESTRICT
);

CREATE UNIQUE INDEX IF NOT EXISTS ux_caja_referencia ON movimiento_caja (referencia) WHERE referencia IS NOT NULL;

CREATE TABLE IF NOT EXISTS producto (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo         TEXT NOT NULL UNIQUE,
    nombre         TEXT NOT NULL,
    categoria      TEXT NOT NULL CHECK (categoria IN ('Uniformes', 'Implementos deportivos', 'Bebidas', 'Servicios')),
    precio_venta   REAL NOT NULL DEFAULT 0 CHECK (precio_venta >= 0),
    costo_unitario REAL NOT NULL DEFAULT 0 CHECK (costo_unitario >= 0),
    stock          INTEGER NOT NULL DEFAULT 0 CHECK (stock >= 0),
    imagen         TEXT NOT NULL DEFAULT '',
    activo         INTEGER NOT NULL DEFAULT 1 CHECK (activo IN (0, 1)),
    version        INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS venta (
    id                 INTEGER PRIMARY KEY AUTOINCREMENT,
    serie_comprobante  TEXT NOT NULL DEFAULT 'B001',
    numero_comprobante TEXT NOT NULL,
    fecha_hora         TEXT NOT NULL,
    sede_id            TEXT NOT NULL,
    cajero             TEXT NOT NULL DEFAULT '',
    cliente_nombre     TEXT NOT NULL DEFAULT 'Público General',
    cliente_doc        TEXT NOT NULL DEFAULT '',
    medio_pago         TEXT NOT NULL DEFAULT 'Efectivo',
    subtotal           REAL NOT NULL DEFAULT 0 CHECK (subtotal >= 0),
    descuento          REAL NOT NULL DEFAULT 0 CHECK (descuento >= 0),
    total              REAL NOT NULL DEFAULT 0 CHECK (total >= 0),
    monto_recibido     REAL NOT NULL DEFAULT 0 CHECK (monto_recibido >= 0),
    vuelto             REAL NOT NULL DEFAULT 0 CHECK (vuelto >= 0),
    estado             TEXT NOT NULL DEFAULT 'Registrada' CHECK (estado IN ('Registrada', 'Anulada')),
    UNIQUE (serie_comprobante, numero_comprobante),
    FOREIGN KEY (sede_id) REFERENCES sede(id) ON UPDATE CASCADE ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS venta_detalle (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    venta_id        INTEGER NOT NULL,
    producto_id     INTEGER,
    producto_nombre TEXT NOT NULL,
    cantidad        INTEGER NOT NULL CHECK (cantidad > 0),
    precio_unitario REAL NOT NULL DEFAULT 0 CHECK (precio_unitario >= 0),
    costo_unitario  REAL NOT NULL DEFAULT 0 CHECK (costo_unitario >= 0),
    subtotal        REAL NOT NULL DEFAULT 0 CHECK (subtotal >= 0),
    FOREIGN KEY (venta_id)    REFERENCES venta(id)    ON UPDATE CASCADE ON DELETE CASCADE,
    FOREIGN KEY (producto_id) REFERENCES producto(id) ON UPDATE CASCADE ON DELETE SET NULL
);

-- Presencia en tiempo real (Monitor de equipos conectados): una fila por PC con el ERP abierto.
-- ultimo_latido = milisegundos epoch; se renueva cada 8 s y se borra al salir (PresenciaService).
CREATE TABLE IF NOT EXISTS sesiones_activas (
    session_id    TEXT PRIMARY KEY,
    usuario       TEXT NOT NULL DEFAULT '',
    equipo        TEXT NOT NULL DEFAULT '',
    ultimo_latido BIGINT NOT NULL
);

-- Bitacora de auditoria multi-PC (AuditoriaService). op_id unico: la cola offline reintenta sin duplicar.
CREATE TABLE IF NOT EXISTS auditoria_eventos (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    op_id         TEXT NOT NULL UNIQUE,
    fecha_hora    TEXT NOT NULL,
    usuario_email TEXT NOT NULL DEFAULT '',
    rol           TEXT NOT NULL DEFAULT '',
    nombre_pc     TEXT NOT NULL DEFAULT '',
    sede          TEXT NOT NULL DEFAULT '-',
    modulo        TEXT NOT NULL,
    accion        TEXT NOT NULL,
    detalle       TEXT NOT NULL DEFAULT ''
);
CREATE INDEX IF NOT EXISTS idx_auditoria_fecha ON auditoria_eventos (fecha_hora);

-- Pre-registro de alumnos por QR / enlace web (tabla temporal; no toca alumno)
CREATE TABLE IF NOT EXISTS preregistro_solicitudes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo_solicitud TEXT NOT NULL UNIQUE,
    modalidad TEXT NOT NULL CHECK (modalidad IN ('Presencial', 'Virtual')),
    nombres TEXT NOT NULL,
    apellidos TEXT NOT NULL,
    dni TEXT NOT NULL DEFAULT '',
    sexo TEXT NOT NULL DEFAULT '',
    fecha_nacimiento TEXT NOT NULL DEFAULT '',
    deporte_id TEXT NOT NULL DEFAULT '',
    sede_id TEXT NOT NULL DEFAULT '',
    apoderado TEXT NOT NULL DEFAULT '',
    celular TEXT NOT NULL DEFAULT '',
    correo TEXT NOT NULL DEFAULT '',
    seguro TEXT NOT NULL DEFAULT '',
    observaciones TEXT NOT NULL DEFAULT '',
    requiere_ayuda INTEGER NOT NULL DEFAULT 0 CHECK (requiere_ayuda IN (0, 1)),
    intentos_fallidos INTEGER NOT NULL DEFAULT 0,
    estado TEXT NOT NULL DEFAULT 'Pendiente' CHECK (estado IN ('Pendiente', 'Atendido', 'Expirado')),
    celular_alumno TEXT NOT NULL DEFAULT '',
    contacto_emergencia_nombre TEXT NOT NULL DEFAULT '',
    contacto_emergencia_telefono TEXT NOT NULL DEFAULT '',
    foto_base64 TEXT NOT NULL DEFAULT '',
    consentimiento_datos INTEGER NOT NULL DEFAULT 0,
    dni_apoderado TEXT NOT NULL DEFAULT '',
    parentesco TEXT NOT NULL DEFAULT '',
    horario_id TEXT NOT NULL DEFAULT '',
    sedes_habilitadas TEXT NOT NULL DEFAULT '',
    modalidad_formativa TEXT NOT NULL DEFAULT '',
    plan_meses INTEGER NOT NULL DEFAULT 0,
    creado_en TEXT NOT NULL
);

-- Sesiones del escaner movil de asistencia (token temporal que muestra la PC como QR)
CREATE TABLE IF NOT EXISTS asistencia_sesiones_escaner (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    token TEXT NOT NULL UNIQUE,
    sede_id TEXT NOT NULL,
    usuario_id INTEGER,
    tipo TEXT NOT NULL CHECK (tipo IN ('ALUMNOS', 'PERSONAL')),
    fecha TEXT NOT NULL,
    expira_en TEXT NOT NULL,
    activa INTEGER NOT NULL DEFAULT 1 CHECK (activa IN (0, 1)),
    FOREIGN KEY (sede_id) REFERENCES sede(id) ON UPDATE CASCADE ON DELETE CASCADE
);

-- Contadores de numeracion (comprobantes y codigos de entidades)
CREATE TABLE IF NOT EXISTS correlativo (
    entidad TEXT PRIMARY KEY,
    prefijo TEXT NOT NULL DEFAULT '',
    ancho   INTEGER NOT NULL DEFAULT 8 CHECK (ancho BETWEEN 1 AND 12),
    ultimo  INTEGER NOT NULL DEFAULT 0 CHECK (ultimo >= 0)
);

-- Cola de correos (recuperacion de clave, alertas): se reintenta hasta enviarse
CREATE TABLE IF NOT EXISTS correo_saliente (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    tipo         TEXT NOT NULL CHECK (tipo IN ('RECUPERACION', 'ALERTA_BLOQUEO', 'CLAVE_CAMBIADA')),
    destinatario TEXT NOT NULL,
    asunto       TEXT NOT NULL,
    cuerpo       TEXT NOT NULL,
    creado_en    TEXT NOT NULL DEFAULT '',
    enviado_en   TEXT,
    intentos     INTEGER NOT NULL DEFAULT 0,
    ultimo_error TEXT
);
CREATE INDEX IF NOT EXISTS idx_correo_pendiente ON correo_saliente (id) WHERE enviado_en IS NULL;

-- Codigos de recuperacion de clave (hash PBKDF2, nunca en claro)
CREATE TABLE IF NOT EXISTS recuperacion_clave (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    usuario_id  INTEGER NOT NULL REFERENCES usuario(id) ON DELETE CASCADE,
    codigo_hash TEXT NOT NULL,
    sal         TEXT NOT NULL,
    creado_en   TEXT NOT NULL DEFAULT '',
    expira_en   TEXT NOT NULL DEFAULT '',
    intentos    INTEGER NOT NULL DEFAULT 0 CHECK (intentos >= 0),
    validado_en TEXT,
    usado_en    TEXT,
    anulado_en  TEXT,
    equipo      TEXT NOT NULL DEFAULT ''
);

-- Sesiones de usuario por PC (cierre por cambio de clave o inactividad)
CREATE TABLE IF NOT EXISTS sesion (
    id            TEXT PRIMARY KEY,
    usuario_id    INTEGER NOT NULL REFERENCES usuario(id) ON DELETE CASCADE,
    equipo        TEXT NOT NULL DEFAULT '',
    iniciada_en   TEXT NOT NULL DEFAULT '',
    ultimo_latido TEXT NOT NULL DEFAULT '',
    revocada_en   TEXT,
    motivo        TEXT
);
CREATE INDEX IF NOT EXISTS idx_sesion_usuario_activa ON sesion (usuario_id) WHERE revocada_en IS NULL;
