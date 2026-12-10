# CDTM_ERP — Sistema de Gestión Empresarial (ERP)

**Consorcio Deportivo Madrid Trujillo** · Trujillo, Perú
Curso: NRC 4991 · Docente evaluador: Ing. Jorge Baylon Carranza

ERP de escritorio en **Java Swing** para una academia deportiva con varias sedes: matrículas, pensiones,
asistencia con QR, punto de venta, caja chica y tablero gerencial. Funciona **multi-PC en tiempo real** sobre
**PostgreSQL (Supabase)** o **local** con **SQLite**, con modo offline híbrido.

## 1. Integrantes

| N.º | Apellidos y nombres |
|---|---|
| 1 | Campos Cruz, Jeanpier |
| 2 | Ruiz Jimenez, Rodrigo |
| 3 | Valencia Castrejon, Anderson |
| 4 | Vigo Rodriguez, Paul |

Grupo: **G3**

## 2. Módulos

| # | Módulo | Descripción | Roles |
|---|---|---|---|
| 1 | Sedes y Alquileres | Sedes, centros de costo y contratos de alquiler sin cruces de fechas, baja lógica, exportación a Excel y contrato en PDF. | ADMIN |
| 2 | Personal y Entrenadores | Datos y contratos, sedes asignadas, certificaciones, asistencia/horas, pago mensual con boleta (PDF) enviado a Caja y **fotocheck con QR** (`CarnetQrDialog`). | ADMIN |
| 3 | Horarios y Categorías | Deportes, categorías por año de nacimiento, días, cupo máximo y profesores asignados. | ADMIN |
| 4 | Matrículas | Alumno y apoderado (consulta DNI/RUC vía RENIEC/SUNAT), sedes habilitadas, cupos en vivo, cronograma de cuotas y **carnet con QR**. | ADMIN, RECEPCION |
| 5 | Directorio de Alumnos | Consulta con filtros (estado, datos incompletos, morosos, **salidas imprevistas**: permanencia de 30 min o menos y salida más de 10 min antes del fin de la clase) y **mensajería a apoderados** por WhatsApp/correo. | ADMIN, RECEPCION |
| 6 | Toma de Asistencias | Alumnos y profesores; marcación por código/DNI/PIN, **escáner QR** (cámara web o lector USB), **escáner móvil QR** (`web-preregistro/escaner.html`) con registro automático de entrada/salida, horas trabajadas y pago de campo enviado a Caja. Asistencia solo el día del turno y dentro de la ventana inicio − 15 min a fin + 15 min (`asistencia.validar.horario.estricto`). | ADMIN, RECEPCION, ENTRENADOR |
| 7 | Punto de Venta (POS) | Catálogo, carrito, stock, efectivo/tarjeta/**Yape-Plin con QR**, vuelto, anulación y comprobante B001 en PDF/PNG. | ADMIN, RECEPCION |
| 8 | Caja Chica y Finanzas | Ingresos y egresos por sede integrados con matrículas, cuotas, campo, POS y planillas. | ADMIN, RECEPCION |
| 9 | Dashboard Gerencial | Utilidad neta mensual por sede, KPIs (morosos, matrículas) y gráficos. | ADMIN |
| 10 | **Auditoría en tiempo real** | Bitácora de acciones de **todas las PCs** (`auditoria_eventos`) con filtros por fecha, sede, módulo y usuario. | ADMIN |
| 11 | **Monitor de equipos conectados** | Cápsula “Equipos conectados (n)” en la barra superior: PCs con el ERP abierto, por latidos cada 8 s en `sesiones_activas`. | todos |
| 12 | **Sincronización híbrida** | Lectura de cambios de otras PCs, caché local y cola offline que se sube sola al volver la conexión. | todos |
| 13 | Usuarios y seguridad | Gestión de cuentas por rol, cambio y recuperación de contraseña por correo, bloqueo escalonado del login. | ADMIN (cambio de clave: todos) |
| 14 | **Pre-registro Web** | Formulario público para padres (`web-preregistro/index.html`) desplegado en Vercel, con código QR. Recepción acepta cada solicitud y la pasa a Matrícula. | Público (web); ADMIN, RECEPCION (ERP) |

Los permisos por rol están en `service/Permisos.java`.

## 3. Tecnologías y versiones

| Componente | Versión (según `pom.xml`) |
|---|---|
| JDK | **11 o superior** (`maven.compiler.release` = 11; probado con JDK 21) |
| IDE | Apache **NetBeans 25** (proyecto Maven) |
| Maven | 3.8+ (NetBeans 25 trae uno en `netbeans\java\maven`) |
| Interfaz | Java Swing |
| Base de datos central | **PostgreSQL en Supabase** — driver `org.postgresql:postgresql` 42.7.10 + pool `HikariCP` 5.1.0 |
| Base de datos local | **SQLite 3** — `org.xerial:sqlite-jdbc` 3.46.1.0 |
| Correo | `org.eclipse.angus:angus-mail` 2.0.5 (Jakarta Mail, SMTP) |
| PDF | `com.github.librepdf:openpdf` 2.0.3 |
| QR | `com.google.zxing:core` / `javase` 3.5.3 |
| Cámara web | `com.github.sarxos:webcam-capture` 0.3.12 |
| Logs | `org.slf4j:slf4j-api` 1.7.36 |
| Pruebas | JUnit 4.13.2 |
| Empaquetado | `maven-shade-plugin` 3.5.3 → `target/CDTM_ERP.jar` ejecutable |

## 4. Estructura del proyecto

```
NRC4991_CDMT_Proyecto/
├── pom.xml                       Dependencias, build y clase principal
├── README.md                     Este archivo
├── config.properties.example     Plantilla de configuración (copiar a config.properties)
├── ejecutar.bat / ejecutar.sh    Compilar y ejecutar sin Maven ni IDE (usa lib/)
├── lib/                          JAR de dependencias para ejecutar.bat / ejecutar.sh
├── database/
│   ├── schema.sql                SQLite: 22 tablas, PK/FK y restricciones
│   ├── seed.sql                  SQLite: datos de prueba
│   ├── cdtm_erp.db               SQLite ya generada con schema.sql + seed.sql
│   ├── schema_postgres.sql       Supabase: esquema cdtm, funciones, triggers, auditoría
│   ├── seed_postgres.sql         Supabase: datos de prueba
│   ├── preregistro_postgres.sql  Supabase: tabla temporal y función del pre-registro web
│   └── escaner_postgres.sql      Supabase: sesiones del escáner QR y sus funciones RPC
├── web-preregistro/
│   ├── index.html                Formulario público de pre-registro (Vercel)
│   └── escaner.html              Escáner móvil de asistencia por QR (Vercel)
├── docs/
│   ├── arquitectura.md           Capas, flujo híbrido, latidos de presencia y auditoría
│   └── modelo_datos.md           Tablas, claves y restricciones
└── src/
    ├── main/java/com/cdtm/erp/
    │   ├── view/                 Pantallas Swing (+ view/components)
    │   ├── ui/                   Diálogos modernos reutilizables
    │   ├── model/                Entidades
    │   ├── dao/                  Acceso a datos JDBC
    │   ├── service/              Fachada, seguridad, tiempo real, sincronización
    │   ├── config/               Conexión (SQLite / Supabase) y transacciones
    │   └── util/                 Estilo, exportadores, gráficos, seguridad
    ├── main/resources/           icons/ (SVG) y recursos/ (PNG)
    └── test/java/                Pruebas JUnit
```

### Descripción de paquetes (`com.cdtm.erp.*`)

- **`view`**: `Login`, `MenuPrincipal` y un formulario por módulo; `Ventanas` abre módulos según el rol; diálogos `AuditoriaDialog`, `GestionUsuariosDialog`, `CarnetQrDialog`, `EscanerCamaraDialog`, `RecuperarClaveDialog`, `CambiarClaveDialog`.
- **`model`**: `Sede`, `Alumno`, `Personal`, `Usuario`, `Horario`, `Venta`, `VentaDetalle`, `MovimientoCaja`, `CuotaPension`, `KitVenta`, `ContratoAlquiler`, …
- **`dao`**: un DAO por entidad con sentencias preparadas; `Correlativos` (numeración sin huecos), `Cupos` y excepciones de negocio (`SinCupoException`, `StockInsuficienteException`, `ContratoSolapadoException`).
- **`service`**: `DatosCompartidos` (fachada en memoria), `Autenticacion`/`ControlAcceso`/`Permisos`, `PresenciaService` (monitor multi-PC), `AuditoriaService`, `OfflineSyncManager` y `Sincronizador` (híbrido), `AutomatizacionService`, `NotificacionPadresService`, `PdfDocumentService`, `CarnetQrService`, `ConsultaDocumentoService`, `ServicioCorreo`.
- **`config`**: `ConexionDB` (elige motor, pool HikariCP, crea/migra el esquema SQLite) y `TransaccionBD`.
- **`util`** / **`ui`**: estilo visual, barra de sincronización, exportación Excel/PDF, gráficos, `Seguridad` (PBKDF2).

Arquitectura detallada: [`docs/arquitectura.md`](docs/arquitectura.md).

## 5. Instalación paso a paso

### 5.1. Requisitos

1. **JDK 11 o superior** (`java -version`, `javac -version`).
2. **NetBeans 25** (opcional) o Maven 3.8+.
3. Para el modo multi-PC: un proyecto de **Supabase** (o cualquier PostgreSQL 14+).

### 5.2. Obtener el proyecto

```bash
git clone https://github.com/jeanpiercamposcruz-creator/CDMT_SIST_EMP.git
```

o descomprima el ZIP en una carpeta local.

### 5.3. Configurar `config.properties`

```powershell
copy config.properties.example config.properties
```

Edite `config.properties` (está en `.gitignore`; nunca suba credenciales):

| Clave | Uso | Obligatoria |
|---|---|---|
| `db.motor` | `sqlite` (local) o `postgres` (Supabase) | no (por defecto `sqlite`) |
| `db.url`, `db.user`, `db.password` | Conexión JDBC al pooler de Supabase | solo con `postgres` |
| `smtp.host`, `smtp.port`, `smtp.user`, `smtp.pass`, `smtp.from` | Recuperación de clave y correos a apoderados (en Gmail, *contraseña de aplicación*) | no |
| `smtp.recovery.to` | Buzón que recibe códigos y alertas (por defecto `smtp.user`) | no |
| `api.reniec.url`, `api.sunat.url`, `api.reniec.token` | Consulta de DNI/RUC (Decolecta) | no |
| `pos.yape.qr`, `pos.yape.titular` | Imagen del QR Yape/Plin y titular mostrados en el POS | no |
| `preregistro.url` | URL del pre-registro web (QR que se muestra a los padres) | no (por defecto `https://cdtm-preregistro.vercel.app`) |
| `asistencia.validar.horario.estricto` | `true`: asistencia solo el día del turno y dentro de inicio − 15 min a fin + 15 min; `false`: sin restricción | no (por defecto `true`) |

Sin `config.properties` el sistema arranca en SQLite con `database/cdtm_erp.db`.

### 5.4. Base de datos — orden exacto de los scripts

**Opción A — SQLite (local, sin servidor):** no hay que hacer nada; `database/cdtm_erp.db` ya está creada.
Para recrearla (DB Browser for SQLite → *Execute SQL*, o `sqlite3`), en este orden:

1. `database/schema.sql` — 22 tablas con PK, FK y restricciones.
2. `database/seed.sql` — datos de prueba.

```bash
sqlite3 database/cdtm_erp.db < database/schema.sql
sqlite3 database/cdtm_erp.db < database/seed.sql
```

Si se borra el archivo, la aplicación vuelve a crear las tablas y la cuenta `admin@cdmt.com` al iniciar.

**Opción B — Supabase / PostgreSQL (multi-PC):** en el *SQL Editor* de Supabase, sobre una base vacía:

1. `database/schema_postgres.sql` — extensiones, esquema `cdtm`, tablas (incluye `sesiones_activas` y `public.auditoria_eventos`), funciones y triggers.
2. `database/seed_postgres.sql` — datos de prueba y correlativos.
3. `database/preregistro_postgres.sql` — tabla temporal del pre-registro web y la función pública `public.preregistro_enviar`.
4. `database/escaner_postgres.sql` — tabla `cdtm.asistencia_sesiones_escaner` y las dos funciones RPC que usa el escáner móvil.

Luego, en `config.properties`: `db.motor=postgres` y la URL del **pooler** de Supabase, por ejemplo
`jdbc:postgresql://<HOST-POOLER>:5432/postgres?sslmode=require&stringtype=unspecified&currentSchema=cdtm,public,extensions`.
En modo `postgres` la aplicación **no** siembra datos: use `seed_postgres.sql`.

## 6. Ejecución

La aplicación debe ejecutarse **desde la raíz del proyecto** (ahí busca `config.properties` y `database/`).
Clase principal: **`com.cdtm.erp.view.Login`**.

**NetBeans 25:** *File → Open Project* → carpeta con `pom.xml` → clic derecho **Clean and Build** → **Run** (F6).

**Maven (consola):**

```powershell
& "C:\Program Files\NetBeans-25\netbeans\java\maven\bin\mvn.cmd" clean package
java -jar target/CDTM_ERP.jar
```

`clean package` compila, corre las pruebas JUnit y genera `target/CDTM_ERP.jar` (JAR único con todas las
dependencias). Alternativa sin empaquetar: `mvn compile exec:java`.

**Sin Maven ni IDE:** `ejecutar.bat` (Windows) o `./ejecutar.sh` (Linux/macOS); compila con `javac` usando `lib/`.

## 7. Usuarios de demostración

Incluidos en `seed.sql` / `seed_postgres.sql` (cuentas ficticias, **no** son credenciales reales):

| Rol | Usuario | Contraseña | Módulos |
|---|---|---|---|
| Administrador | `admin@cdmt.com` | `fuerzagreen` | Todos + Usuarios + Auditoría |
| Recepción | `recepcion@cdmt.com` | `fuerzagreen` | Matrícula, Directorio, Asistencias, POS, Caja |
| Entrenador | `entrenador@cdmt.com` | `fuerzagreen` | Asistencias |

- Las contraseñas se guardan como **PBKDF2-HMAC-SHA256** (sal propia, 120 000 iteraciones); nunca en texto plano.
- La clave de demostración es pública: cámbiela (menú de usuario → *Cambiar contraseña*) antes de cargar datos reales.
- **Bloqueo del login:** 5 fallos → 20 s, 10 → 1 min, 15+ → 5 min; persiste en `login_estado` aunque se cierre la app.
  Para liberarlo en una demostración: `UPDATE login_estado SET intentos = 0, nivel = 0, bloqueado_hasta = NULL WHERE id = 1;`
- **¿Olvidaste tu contraseña?** envía un código de 6 dígitos (15 min, 5 intentos, un uso) si `smtp.user`/`smtp.pass` están configurados.

## 8. Datos de prueba incluidos

Datos de `database/seed_postgres.sql` (Supabase), con operación de julio a diciembre de 2026:

- **5 sedes** (San Juan, Estete, La Canchita, Ubatuba y Pacific), cada una con centro de costo y contrato de alquiler.
- **260 alumnos activos**: 20 por categoría, 10 hombres y 10 mujeres. Por sede: Estete 60, Pacific 60,
  La Canchita 51, Ubatuba 45 y San Juan 44. Dos deportes (fútbol 143 alumnos, vóley 117).
- **10 registros de personal**: 1 administradora, 1 recepcionista y **8 entrenadores**; 3 cuentas de acceso.
- **26 horarios** sin cruces, con sus profesores asignados.
- **868 cuotas** de pensión (pagadas, pendientes y vencidas; los alumnos con deuda aparecen en *Morosos*),
  **904 asistencias**, 24 pedidos de kits y 11 productos.
- **1 295 ventas POS** (2 177 líneas de detalle) y **2 463 movimientos de caja**.
- 5 eventos de auditoría de ejemplo. `sesiones_activas` queda vacía: la llenan los latidos de las PCs conectadas.

La versión SQLite (`database/seed.sql`) es un script aparte para el modo local y no se describe aquí.

## 9. Limitaciones actuales

- En modo SQLite la base es local a una PC: el monitor multi-PC y la auditoría compartida solo tienen sentido con Supabase.
- La cola offline cubre asistencias, cobros de caja, ventas POS y auditoría; las demás altas/ediciones requieren conexión.
- La auditoría usa la hora de cada PC (`fecha_hora` texto); la presencia usa la hora del servidor.
- El escáner con cámara depende de los drivers de la webcam; si no hay cámara se usa lector USB o código escrito.
- Consulta DNI/RUC, correo y QR de Yape requieren datos propios en `config.properties`.
- El ejecutable debe lanzarse desde la raíz del proyecto (rutas relativas a `config.properties` y `database/`).
- Los datos de demostración son ficticios.

## 10. Repositorio

- Repositorio GitHub: [https://github.com/jeanpiercamposcruz-creator/CDMT_SIST_EMP](https://github.com/jeanpiercamposcruz-creator/CDMT_SIST_EMP)
- Pre-registro web y escáner móvil (Vercel): [https://cdtm-preregistro.vercel.app](https://cdtm-preregistro.vercel.app)
