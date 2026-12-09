# Arquitectura del sistema — CDTM_ERP

CDTM_ERP es una aplicación de escritorio **Java Swing** (JDK 11+) organizada en capas dentro de
`src/main/java/com/cdtm/erp`. Trabaja con dos motores intercambiables mediante `config.properties`:

- **PostgreSQL en Supabase** (`db.motor=postgres`): base central compartida por varias PCs (modo multi-PC).
- **SQLite local** (`db.motor=sqlite` o sin `config.properties`): archivo `database/cdtm_erp.db`, una sola PC.

Sobre el motor elegido, el sistema añade una **capa híbrida offline** (caché JSON + cola de escrituras en
`%USERPROFILE%\.cdtm_erp\`) para seguir operando si se cae la conexión a Supabase.

## 1. Capas y paquetes

```
view (Swing)  ──►  service (fachada + reglas + tiempo real)  ──►  dao (JDBC)  ──►  config (conexión)
     │                     │                                                       │
     └── util / ui ◄───────┘                                    SQLite  ó  Supabase (HikariCP)
```

| Paquete | Responsabilidad | Clases clave |
|---|---|---|
| `view` | Pantallas Swing. `Ventanas` abre cada módulo respetando `Permisos`; `Marco` agrega cabecera, barra de sincronización y el cierre seguro. | `Login`, `MenuPrincipal`, `Sedes`, `Personal`, `Horarios`, `Matricula`, `RegistroAlumnos`, `Asistencia`, `VentasIndumentaria`, `CajaChica`, `DashboardGerencial`, `AuditoriaDialog`, `GestionUsuariosDialog`, `CarnetQrDialog`, `EscanerCamaraDialog`, `PanelMensajeriaFlotante` |
| `view.components`, `ui` | Componentes reutilizables de interfaz (diálogos modernos, barra de acciones de documentos). | `ModernDialog`, `ModernReportDialog`, `BarraAccionesDocumento` |
| `model` | Entidades del dominio (POJO). | `Sede`, `Alumno`, `Personal`, `Usuario`, `Horario`, `Venta`, `MovimientoCaja`, `CuotaPension`, `KitVenta`, … |
| `dao` | Acceso a datos con `PreparedStatement`; un DAO por entidad, excepciones de negocio propias y correlativos sin huecos. | `AlumnoDAO`, `VentaDAO`, `UsuarioDAO`, `Correlativos`, `Cupos`, `SinCupoException`, `StockInsuficienteException` |
| `service` | Fachada `DatosCompartidos` (copia en memoria + notificación a pantallas), seguridad, tiempo real, sincronización y servicios externos. | ver sección 2 |
| `config` | `ConexionDB` (motor, pool HikariCP, creación/migración del esquema SQLite) y `TransaccionBD`. | |
| `util` | Estilo visual, campos, exportación Excel/PDF, gráficos, cálculos financieros y `Seguridad` (PBKDF2). | `BarraSincronizacion`, `Marco`, `ExportadorXlsx`, `Finanzas`, `Seguridad` |

## 2. Servicios

| Servicio | Función |
|---|---|
| `DatosCompartidos` | Fachada única de datos: coordina los DAO, mantiene las listas en memoria y avisa a las pantallas abiertas. |
| `Autenticacion`, `ControlAcceso`, `Permisos` | Login contra la tabla `usuario` (PBKDF2-HMAC-SHA256, sal, 120 000 iteraciones), bloqueo escalonado persistente (`login_estado`) y módulos visibles por rol. |
| `GestionUsuarios`, `RecuperacionClave`, `CodigoTemporal`, `ServicioCorreo` | Alta/edición de cuentas, código de recuperación de 6 dígitos por correo SMTP (15 min, 5 intentos). |
| `Sincronizador` | Trae en segundo plano (`SwingWorker`) los cambios hechos desde otras PCs: al activar una ventana, al guardar y con el botón de la barra. |
| `OfflineSyncManager` | Modo híbrido: caché JSON de lectura y cola `pending_sync.json` de escrituras críticas. |
| `PresenciaService` | Monitor de equipos conectados: latidos en `sesiones_activas`. |
| `AuditoriaService` | Bitácora multi-PC en `auditoria_eventos`. |
| `AutomatizacionService`, `NotificacionPadresService` | Automatización diaria al iniciar sesión (cuota del mes, cuotas `Pendiente` → `Vencida`, contratos por vencer) y avisos a apoderados por WhatsApp (`wa.me`) y correo. |
| `CarnetQrService`, `PdfDocumentService`, `EmailTemplateService` | Carnet con QR (`CDTM:<ID>`), comprobantes/boletas/contratos en PDF (OpenPDF) y plantillas de correo. |
| `ConsultaDocumentoService` | Consulta de DNI (RENIEC) y RUC (SUNAT) vía API Decolecta con token de `config.properties`. |

## 3. Flujo de inicio y cierre de sesión

1. `Login` → `ControlAcceso` verifica el bloqueo (`login_estado`) → `Autenticacion` valida usuario y clave.
2. Sesión correcta: `PresenciaService.iniciar(usuario)` registra la PC, `AuditoriaService` registra el ingreso,
   `OfflineSyncManager` arranca su hilo y `MenuPrincipal` muestra solo los módulos que `Permisos` permite al rol.
3. **Cierre seguro** — las tres vías ejecutan la misma limpieza (`PresenciaService.detener()` + `DatosCompartidos.cerrarSesion()`):
   - botón **Salir** (`Ventanas.cerrarSesion`, vuelve al Login);
   - **X** de la ventana del menú (`Marco`, confirma y termina la aplicación);
   - **ShutdownHook** de la JVM (cierre forzado/apagado): borra la fila de presencia si la sesión no se cerró antes.
   Un `AtomicBoolean` evita que el hook repita el cierre ya hecho.

## 4. Monitor multi-PC en tiempo real (latidos de presencia)

- Tabla `sesiones_activas(session_id, usuario, equipo, ultimo_latido BIGINT)`; un `session_id` (UUID) por proceso.
- Un hilo daemon hace *upsert* del latido cada **8 s**. Se considera conectada toda fila con latido de los
  últimos **25 s**; las filas sin latido por más de **120 s** (PC apagada a la fuerza) se purgan.
- En PostgreSQL el latido usa la **hora del servidor** (milisegundos epoch), así relojes desfasados entre PCs no
  afectan el conteo.
- `BarraSincronizacion` muestra la cápsula **“Equipos conectados (n)”** con la lista de PCs en el tooltip y se
  refresca al hacer clic.

## 5. Auditoría en tiempo real

- Cada acción relevante (sesión, ventas emitidas/anuladas, caja, matrícula, alumnos, personal, asistencia)
  llama a `AuditoriaService.registrar(sede, módulo, acción, detalle)`.
- La escritura corre en un hilo propio: **nunca bloquea la interfaz**. Cada evento lleva un `op_id` (UUID) y se
  inserta con `ON CONFLICT (op_id) DO NOTHING` (idempotente).
- Si la base no responde, el evento pasa a la cola offline y se sube al reconectar.
- `AuditoriaDialog` (solo ADMIN) lista la bitácora de **todas las PCs** con filtros por fechas, sede, módulo y usuario.
- En Supabase la tabla se lee como `public.auditoria_eventos`; en SQLite la crea la propia app.

## 6. Sincronización híbrida Supabase + caché local

```
            en línea                                   sin conexión
 PC ──► DAO ──► Supabase (cdtm.*)            PC ──► cola pending_sync.json
  ▲                 │                          ▲            │ (asistencias, caja, ventas POS, auditoría)
  └── Sincronizador ┘ (lee cambios de otras PCs)            │
  └── caché JSON  %USERPROFILE%\.cdtm_erp\cache\  ◄── lecturas mientras no hay red
                                                 hilo offline-sync cada 20 s: al volver la red sube la cola
                                                 en orden cronológico; lo rechazado → pending_sync_rechazadas.json
```

- Integridad multi-PC en Supabase: correlativos sin huecos (`cdtm.siguiente_correlativo`, bloqueo de fila),
  cupos protegidos por trigger, contratos de alquiler sin cruces (`EXCLUDE USING gist`), referencia idempotente
  en `movimiento_caja` y columna `version` para bloqueo optimista.
- La barra de sincronización indica **En línea / Offline / Sincronizando** y la cantidad de operaciones pendientes.

## 7. Base de datos

| Archivo | Motor | Uso |
|---|---|---|
| `database/schema.sql` + `seed.sql` | SQLite | 22 tablas y datos de prueba. `cdtm_erp.db` ya viene generado con ambos. |
| `database/schema_postgres.sql` + `seed_postgres.sql` | PostgreSQL / Supabase | Esquema `cdtm` (+ `public.auditoria_eventos`), funciones, triggers y datos de prueba. |
| `database/auditoria_eventos.sql` | PostgreSQL / Supabase | Migración incremental para bases ya creadas: agrega `sesiones_activas` y `auditoria_eventos`. |

Detalle de tablas y restricciones: [`modelo_datos.md`](modelo_datos.md).

## 8. Pruebas

`src/test/java` (JUnit 4.13.2, se ejecutan con `mvn package`): criptografía PBKDF2, permisos por rol, bloqueo
escalonado, recuperación de clave, presencia, JSON local de la cola offline, QR del carnet, PDF, notificaciones a
padres, contactos y validación de que `schema.sql` + `seed.sql` crean las 22 tablas sin violar claves foráneas y
coinciden con `cdtm_erp.db`.
