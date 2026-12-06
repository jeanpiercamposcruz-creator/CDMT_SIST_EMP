# Arquitectura del sistema

CDTM_ERP es una aplicación de escritorio **Java Swing** con base de datos **SQLite** embebida, organizada en capas dentro de `src/main/java/com/cdtm/erp`.

| Paquete | Responsabilidad |
|---|---|
| `view` | Interfaz gráfica (formularios Swing / NetBeans con su `.form`): `Login`, `MenuPrincipal`, `Sedes`, `Personal`, `Horarios`, `Matricula`, `RegistroAlumnos`, `Asistencia`, `VentasIndumentaria`, `CajaChica`, `DashboardGerencial`, `ComprobantePagoDialog`. |
| `model` | Entidades del dominio (`Sede`, `Alumno`, `Personal`, `Horario`, `Producto`, `Venta`, `MovimientoCaja`, `ContratoAlquiler`, …). |
| `dao` | Acceso a datos con JDBC y sentencias preparadas: un DAO por entidad (`AlumnoDAO`, `VentaDAO`, …). |
| `service` | `DatosCompartidos`: fachada que coordina los DAO, mantiene los datos en memoria, notifica a las pantallas y siembra los datos de prueba la primera vez. |
| `config` | `ConexionDB`: conexión JDBC, creación del esquema, migraciones no destructivas y `PRAGMA foreign_keys = ON`. |
| `util` | Componentes y utilidades reutilizables: estilo visual, campos, exportación a Excel (`ExportadorXlsx`), PDF de contratos, cálculos financieros (`Finanzas`), seguridad (`Seguridad`). |

## Flujo

`Login` → valida credenciales con `Seguridad` (SHA-256 para el usuario, PBKDF2-HMAC-SHA256 con sal para la contraseña) → `DatosCompartidos.seed()` inicializa SQLite → `MenuPrincipal` abre los módulos. Cada módulo usa `DatosCompartidos`, que delega en los DAO.

## Base de datos

- Archivo: `database/cdtm_erp.db` (ruta relativa a la carpeta del proyecto; si no existe, se crea automáticamente).
- Scripts: `database/schema.sql` (estructura) y `database/seed.sql` (datos de prueba). Ver `docs/modelo_datos.md`.

## Pruebas

`src/test/java` (JUnit 4): credenciales de demostración y validación de que `schema.sql` + `seed.sql` generan la base completa, sin violaciones de claves foráneas.
