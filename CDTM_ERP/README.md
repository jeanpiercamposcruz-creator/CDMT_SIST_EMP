# CDTM_ERP — Sistema de Gestión Empresarial (ERP)

**Consorcio Deportivo Madrid Trujillo** · Trujillo, Perú
Docente evaluador: Ing. Jorge Baylon Carranza

## 1. Integrantes

| N.º | Apellidos y nombres |
|---|---|
| 1 | Campos Cruz, Jeanpier |
| 2 | Ruiz Jimenez, Rodrigo |
| 3 | Valencia Castrejon, Anderson |
| 4 | Vigo Rodriguez, Paul |

Grupo: **G3**

## 2. Módulos disponibles

| # | Módulo | Descripción |
|---|---|---|
| 1 | Sedes y Alquileres | Sedes, centros de costo y contratos de alquiler (control de cruces de fechas, baja lógica, exportación a Excel `.xlsx`). |
| 2 | Personal y Entrenadores | Datos generales, contratos, asignación de sedes, certificaciones, asistencia y pagos mensuales con boleta imprimible y envío a Caja. |
| 3 | Horarios y Categorías | Deportes, categorías automáticas (U-5 a U-17), días, cupo máximo y profesores. |
| 4 | Matrículas y Alumnos | Datos del alumno y apoderado, inscripción con sedes habilitadas y cupos en vivo, cronograma de cuotas y carnet imprimible/exportable a PNG. |
| 5 | Directorio de Alumnos | Consulta general con filtros de estado, datos incompletos y morosidad. |
| 6 | Toma de Asistencias | Control diario de alumnos y profesores, marcación por código/DNI/PIN, horas trabajadas y pago de campo sincronizado con Caja Chica. |
| 7 | Punto de Venta (POS) y Comprobante | Catálogo por categorías, carrito, medios de pago, vuelto, stock, historial con anulación y comprobante (serie B001) imprimible/PDF/PNG. |
| 8 | Caja Chica y Finanzas | Ingresos y egresos por sede, integrados con matrículas, cuotas, pago de campo, ventas POS y planillas. |
| 9 | Dashboard Gerencial | Balance mensual de utilidad neta por sede y gráficos de rendimiento y matrículas. |

## 3. Tecnologías y versiones requeridas

| Componente | Versión |
|---|---|
| JDK | **11 o superior** (compila con nivel 11; probado con JDK 21) |
| IDE | Apache NetBeans, versión reciente (opcional) |
| Maven | 3.8 o superior (opcional; ver sección 5) |
| Interfaz gráfica | Java Swing |
| Motor de base de datos | SQLite 3 embebido (no requiere instalar un servidor) |
| Librerías | `sqlite-jdbc` 3.46.1.0 · `slf4j-api` 1.7.36 (incluidas en `lib/` y declaradas en `pom.xml`) |
| Pruebas | JUnit 4.13.2 |

## 4. Estructura del proyecto

```
CDTM_ERP/
├── pom.xml                      Dependencias y configuración de Maven
├── README.md                    Este archivo
├── ejecutar.bat / ejecutar.sh   Compilar y ejecutar sin Maven ni IDE
├── lib/                         sqlite-jdbc y slf4j-api (para ejecutar.bat / ejecutar.sh)
├── database/
│   ├── schema.sql               Creación de tablas, claves primarias/foráneas y restricciones
│   ├── seed.sql                 Datos de prueba (sedes, personal, alumnos, ventas, caja, ...)
│   └── cdtm_erp.db              Base SQLite ya creada con schema.sql + seed.sql
├── docs/
│   ├── arquitectura.md          Capas, paquetes y flujo del sistema
│   └── modelo_datos.md          Tablas, claves y restricciones
└── src/
    ├── main/
    │   ├── java/com/cdtm/erp/
    │   │   ├── view/            Interfaz gráfica (formularios Swing)
    │   │   ├── model/           Entidades
    │   │   ├── dao/             Acceso a datos (JDBC)
    │   │   ├── service/         Fachada de datos (DatosCompartidos)
    │   │   ├── config/          Conexión y esquema de la base de datos
    │   │   └── util/            Utilidades, componentes visuales, exportadores, seguridad
    │   └── resources/recursos/  Imágenes e íconos
    └── test/java/               Pruebas JUnit
```

### Descripción de paquetes

- **`view`**: pantallas (`Login`, `MenuPrincipal` y un formulario por módulo).
- **`model`**: clases de datos (`Sede`, `Alumno`, `Personal`, `Venta`, ...).
- **`dao`**: un DAO por entidad con sentencias preparadas.
- **`service`**: `DatosCompartidos` coordina los DAO y siembra datos de prueba en el primer arranque.
- **`config`**: `ConexionDB` abre la conexión, activa claves foráneas y crea el esquema si falta.
- **`util`**: estilo visual, exportación a Excel, PDF de contratos, cálculos financieros y seguridad.

## 5. Instalación y ejecución paso a paso

### 5.1. Preparación (común a todas las opciones)

1. Instale un **JDK 11 o superior** y verifique con `java -version` y `javac -version`.
2. Descomprima el ZIP en una carpeta local (por ejemplo `C:\Proyectos\CDTM_ERP`).

### 5.2. Base de datos y configuración de conexión

- **No hay que configurar nada**: la conexión es `jdbc:sqlite:database/cdtm_erp.db` (sin usuario ni contraseña), definida en `src/main/java/com/cdtm/erp/config/ConexionDB.java`. La ruta es relativa a la carpeta del proyecto, por lo que el sistema debe ejecutarse desde la raíz del proyecto (como hacen los comandos de abajo).
- El ZIP ya incluye `database/cdtm_erp.db` lista para usar.
- **Opcional — recrearla desde los scripts** (con el cliente `sqlite3` o con DB Browser for SQLite), **en este orden**:
  1. `database/schema.sql` — crea las 18 tablas con sus claves primarias, foráneas y restricciones.
  2. `database/seed.sql` — inserta los datos de prueba.

  ```bash
  rm database/cdtm_erp.db
  sqlite3 database/cdtm_erp.db < database/schema.sql
  sqlite3 database/cdtm_erp.db < database/seed.sql
  ```
- Si se borra `database/cdtm_erp.db`, el sistema la **regenera automáticamente** al iniciar, con datos base de prueba.

### 5.3. Ejecución — Opción A: sin Maven ni IDE (la más simple)

Desde la raíz del proyecto:

- **Windows**: doble clic en `ejecutar.bat` (o ejecutarlo en una consola).
- **Linux / macOS**: `./ejecutar.sh`

Compila el código con `javac` y abre la ventana de **Login**.

### 5.4. Ejecución — Opción B: Apache NetBeans (proyecto Maven)

1. Abra NetBeans → **File → Open Project…**
2. Seleccione la carpeta `CDTM_ERP` (la que contiene `pom.xml`) → **Open Project**.
3. Clic derecho sobre el proyecto → **Clean and Build** (requiere conexión a internet la primera vez para descargar dependencias).
4. Clic derecho → **Run** (o **F6**). La clase principal es `com.cdtm.erp.view.Login`.

### 5.5. Ejecución — Opción C: línea de comandos con Maven

```bash
mvn clean package            # compila, ejecuta las pruebas y genera target/CDTM_ERP.jar
java -jar target/CDTM_ERP.jar
# alternativa sin empaquetar:
mvn compile exec:java
```

Pruebas automáticas: `mvn test`.

## 6. Usuarios y contraseñas de demostración

El sistema tiene un único perfil de acceso, con permisos sobre todos los módulos.

| Rol | Usuario | Contraseña |
|---|---|---|
| Administrador | `admin@cdmt.com` | `fuerzagreen` |

> Son credenciales **de demostración** para la evaluación; no corresponden a cuentas reales. La contraseña no se guarda en texto plano en el código (PBKDF2-HMAC-SHA256 con sal).
> Los registros de personal con rol Administrador / Recepción / Entrenador son datos de gestión del ERP, no cuentas de inicio de sesión.

## 7. Datos de prueba incluidos

`database/seed.sql` carga, entre otros: 5 sedes con sus centros de costo y contratos de alquiler, 3 registros de personal (administrador, recepción, entrenador), 2 deportes, 3 horarios, 3 alumnos, 11 productos del catálogo, 3 ventas con comprobante, asistencias y movimientos de caja. Así se pueden probar los módulos sin registrar información manualmente.

## 8. Limitaciones

- Aplicación de escritorio **monousuario** (un único perfil de acceso) con base de datos local SQLite; no está pensada para uso concurrente en red.
- El sistema debe ejecutarse desde la raíz del proyecto para encontrar `database/cdtm_erp.db`.
- Los datos de demostración son ficticios.
- El `pom.xml` descarga las dependencias desde Maven Central la primera vez; sin internet use la Opción A (`ejecutar.bat` / `ejecutar.sh`), que usa los JAR de `lib/`.

## 9. Repositorio

[https://github.com/jeanpiercamposcruz-creator/CDMT_SIST_EMP](https://github.com/jeanpiercamposcruz-creator/CDMT_SIST_EMP)
