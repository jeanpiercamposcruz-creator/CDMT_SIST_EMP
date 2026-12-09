# Guion de exposición — CDTM_ERP

**Sistema:** ERP de escritorio del Consorcio Deportivo Madrid Trujillo
**Tecnología:** Java Swing + SQLite
**Docente evaluador:** Ing. Jorge Baylon Carranza
**Duración objetivo:** 18–22 minutos (ruta completa) · 7–8 minutos (ruta corta)
**Credenciales:** usuario `admin@cdmt.com` · contraseña `fuerzagreen`

---

## 0. Antes de exponer (checklist de 10 minutos)

- [ ] Abrir una consola en la carpeta del proyecto y verificar Java:
  `java -version` (debe ser JDK 11 o superior).
- [ ] **Respaldar la base de datos** antes de tocar nada:
  copiar `database/cdtm_erp.db` como `database/cdtm_erp_respaldo.db`.
  (Con la aplicación cerrada, para que no esté bloqueada.)
- [ ] Ejecutar una vez `ejecutar.bat` para confirmar que abre el Login sin errores.
- [ ] Hacer un **ensayo completo** con los datos de este guion y, al terminar,
  restaurar el respaldo para que la exposición empiece limpia.
- [ ] Cerrar ventanas que no se usen y maximizar la aplicación (mínimo 1100×680).
- [ ] Tener a la vista este documento y la tabla de datos del punto 3.
- [ ] Opcional: abrir `SQLiteDatabaseBrowserPortable` con `database/cdtm_erp.db`
  para mostrar las tablas al final si el jurado pide evidencia de persistencia.
  La cuenta `admin@cdmt.com` se ve en **Browse Data → Table: `usuario`**.

> **Truco:** si algo sale mal durante la demo, cierra la aplicación, restaura
> `cdtm_erp_respaldo.db` sobre `cdtm_erp.db` y vuelve a abrir. Recuperas el estado
> inicial en menos de un minuto.

---

## 1. Mapa de la ruta (orden y por qué)

| # | Módulo (menú) | Tiempo | Depende de | Deja listo para |
|---|---|---|---|---|
| 0 | Login | 1 min | — | Todo el sistema |
| 1 | Sedes y Alquileres | 3 min | — | Personal, Horarios, POS, Caja |
| 2 | Personal y Planillas | 2 min | Sedes | Horarios (exige ≥ 1 profesor) |
| 3 | Horarios y Categorías | 2 min | Sedes + Personal | Matrículas |
| 4 | Matrículas y Alumnos | 3 min | Sedes + Horarios | Asistencia, Caja, Directorio |
| 5 | Directorio de Alumnos | 1 min | Matrículas | — |
| 6 | Toma de Asistencias | 2 min | Alumnos + Horarios + Personal | Caja y Planilla |
| 7 | Ventas de Indumentaria (POS) | 2 min | Sedes + Catálogo | Caja |
| 8 | Caja Chica y Finanzas | 1,5 min | Todo lo anterior | Dashboard |
| 9 | Dashboard Gerencial | 2 min | Todo lo anterior | Cierre |

**Idea que debes repetir:** cada módulo consume lo que creaste en el anterior.
Eso demuestra que el sistema tiene **integridad referencial** y no es un conjunto
de pantallas aisladas.

---

## 2. Discurso de apertura (1 minuto)

> «Buenos días, ingeniero. Presentamos CDTM_ERP, el sistema de gestión empresarial
> del Consorcio Deportivo Madrid Trujillo. Es una aplicación de escritorio
> desarrollada en Java Swing con base de datos SQLite embebida, organizada en
> capas: vista, servicio, DAO, modelo y configuración. Cubre nueve módulos:
> sedes y alquileres, personal y planillas, horarios y categorías, matrículas,
> directorio, asistencias, punto de venta, caja chica y dashboard gerencial.
> Para demostrar que los módulos están integrados, voy a seguir el mismo flujo
> real de operación: primero la infraestructura, luego las personas, después la
> oferta académica, la matrícula, la operación diaria y finalmente los reportes.»

---

## 3. Ficha de datos de la demo (usa exactamente estos)

### Datos ya cargados que puedes mostrar sin crear nada

| Dato | Valor |
|---|---|
| Sedes | San Juan, Estete, La Canchita, Ubatuba, Pacific |
| Entrenador | Profe Carlos Ruiz (S/ 20 por hora) |
| Deportes | Fútbol, Vóley |
| Horarios | HOR-0001 (San Juan/Fútbol 16:00–18:00), HOR-0002 (Estete/Vóley) |
| Alumnos | Luis Vega (260001), Mateo Rojas (260002), Ana Paredes (260003) |
| Productos POS | Camiseta Deportiva S/ 45, Short S/ 30, Kit Completo S/ 90, Agua S/ 3, etc. |

### Datos nuevos que crearás en vivo (para que todo quede conectado)

| Módulo | Campo | Valor a escribir |
|---|---|---|
| Sedes | Centro de costo · Código | `CC-006` |
| Sedes | Centro de costo · Nombre | `Sede Primavera` |
| Sedes | Sede · Código | `PRI` |
| Sedes | Sede · Nombre | `Primavera` |
| Sedes | Sede · Dirección | `Av. Primavera 450, Trujillo` |
| Sedes | Sede · Contacto | `944555666` |
| Sedes | Contrato · Inicio | `01/12/2026` |
| Sedes | Contrato · Fin | `31/12/2027` |
| Sedes | Contrato · Monto mensual | `900` |
| Sedes | Contrato · Arrendador | `Inmobiliaria Trujillo SAC` |
| Personal | Nombres y apellidos | `Diego Salazar` |
| Personal | DNI | `76543210` |
| Personal | Teléfono | `944111222` |
| Personal | Correo | `diego.salazar@cdmt.com` |
| Personal | Rol / Cargo | `Entrenador` |
| Personal | Especialidad | `Fútbol` |
| Personal | Tipo de contrato | `Locación de servicios` |
| Personal | Fecha inicio / fin | `01/12/2026` / `31/12/2027` |
| Personal | Tarifa por hora | `25` |
| Personal | Jornada | `Tiempo parcial` |
| Personal | Estado | `Activo` |
| Personal | Multisede | marcar la casilla |
| Horarios | Sede | `Primavera` |
| Horarios | Deporte | `Fútbol` |
| Horarios | Categoría | `CAT-2014 (U-12)` |
| Horarios | Días | `Lun - Mié - Vie` |
| Horarios | Hora inicio / fin | `16:00` / `18:00` |
| Horarios | Cupo máximo | `12` |
| Horarios | Profesores | `Diego Salazar` (Ctrl + clic si quieres sumar a Carlos Ruiz) |
| Matrícula | Nombres / Apellidos | `Sebastián` / `Torres Díaz` |
| Matrícula | DNI del alumno | `70001111` |
| Matrícula | Fecha de nacimiento | `10/05/2014` |
| Matrícula | Sexo | `M` |
| Matrícula | Celular | `966777888` |
| Matrícula | Correo | `sebastian.torres@correo.com` |
| Matrícula | Seguro médico | `SIS` |
| Matrícula | Apoderado · DNI | `40001111` |
| Matrícula | Apoderado · Nombre | `Lucía Díaz` |
| Matrícula | Apoderado · Parentesco | `Madre` |
| Matrícula | Apoderado · Celular | `966777888` |
| Matrícula | Sede principal | `Primavera` |
| Matrícula | Deporte / Disciplina | `Fútbol` |
| Matrícula | Horario | el horario nuevo de Primavera |
| Matrícula | Plan / Meses | `Plan bimestral (2 meses)` |
| Matrícula | Matrícula (S/) | `50` |
| Matrícula | Mensualidad (S/) | `90` |
| Matrícula | Monto a pagar hoy | `140` |
| Matrícula | Método de pago | `Efectivo` |
| POS | Sede | `Primavera` |
| POS | Productos | `Camiseta Deportiva` ×2 y `Agua Mineral 600ml` ×1 |
| POS | Monto recibido | `100` (total 93 → vuelto 7) |
| Caja | Egreso · Concepto | `Compra de materiales` |
| Caja | Egreso · Detalle | `Conos y chalecos para entrenamiento` |
| Caja | Egreso · Monto | `20` |

> **Nota sobre las cifras:** los datos de prueba cubren solo unos días del mes.
> Por eso la utilidad neta del Dashboard puede salir negativa: el alquiler
> mensual completo ya está cargado, pero los ingresos del mes recién empiezan.
> No lo presentes como pérdida real; di: **«es el margen del periodo con las
> operaciones registradas hasta hoy»**.

---

## 4. Guion paso a paso

### Paso 0 — Login (1 min)

**Qué haces**
1. Abre la aplicación con `ejecutar.bat`.
2. Escribe usuario `admin@cdmt.com` y contraseña `fuerzagreen`.
3. Clic en **Iniciar sesión**.

**Qué dices**
> «El acceso está protegido contra la tabla `usuario` de SQLite: la cuenta
> `admin@cdmt.com` está registrada con su rol y estado. La contraseña no se guarda
> en texto plano, sino como una huella PBKDF2-HMAC-SHA256 con sal propia y 120 000
> iteraciones. Además, tras cinco intentos fallidos el botón se bloquea 20 segundos.»

**Resultado esperado:** se abre el **Menú principal** con tres indicadores
(alumnos activos, datos pendientes y morosos) y los nueve módulos.

**Transición**
> «Empiezo por la base de todo el ERP: las sedes.»

---

### Paso 1 — Sedes y Alquileres (3 min)

**Qué haces**
1. Clic en **Sedes y Alquileres**.
2. Pestaña **Centros de Costo** → botón **+ Nuevo** (o directo al formulario):
   - Código: `CC-006`
   - Nombre: `Sede Primavera`
   - Descripción: `Gastos de la sede Primavera`
   - Estado: `Activo`
   - Clic en **Guardar centro**.
3. Pestaña **Sedes** → botón **+ Nuevo**:
   - Código de sede: `PRI`
   - Nombre de la sede: `Primavera`
   - Dirección: `Av. Primavera 450, Trujillo`
   - Contacto: `944555666`
   - Centro de costo: `CC-006 · Sede Primavera`
   - Estado: `Activa`
   - Clic en **Guardar sede**.
4. Aparece el mensaje *«Sede Primavera guardada. ¿Registrar ahora su contrato
   de alquiler?»* → clic en **Sí**.
5. Completa el contrato:
   - Inicio de vigencia: `01/12/2026`
   - Fin de vigencia: `31/12/2027`
   - Monto mensual: `900`
   - Arrendador: `Inmobiliaria Trujillo SAC`
   - Observaciones: `Contrato de demostración`
   - Clic en **Guardar contrato**.
6. Muestra brevemente la tabla de sedes y el resumen **«Costo de alquiler vigente»**.
7. (Opcional) Clic en **Exportar a Excel** para mostrar el `.xlsx`.

**Qué dices**
> «Una sede no se puede guardar sin centro de costo: el sistema obliga a
> clasificar el gasto. El código debe tener tres caracteres y el contacto nueve
> dígitos. El contrato valida que la fecha de fin sea posterior al inicio y que
> no se cruce con otro contrato de la misma sede. La baja de una sede es lógica,
> no se borra, para no perder el historial.»

**Resultado esperado:** la sede **Primavera** aparece activa con su contrato
vigente y su costo de alquiler de S/ 900.

**Transición**
> «Con la sede creada, ya puedo registrar al personal que trabajará en ella.»

---

### Paso 2 — Personal y Planillas (2 min)

**Qué haces**
1. Vuelve al menú (botón **← Menú**) y entra a **Personal y Planillas**.
2. Pestaña **Datos Generales** → botón **+ Nuevo**:
   - DNI: `76543210`
   - Nombres y apellidos: `Diego Salazar`
   - Teléfono: `944111222`
   - Correo: `diego.salazar@cdmt.com`
   - Rol / Cargo: `Entrenador`
   - Especialidad: `Fútbol`
   - Tipo de contrato: `Locación de servicios`
   - Fecha de inicio: `01/12/2026` · Fecha de fin: `31/12/2027`
   - Sueldo fijo: `0`
   - Tarifa por hora: `25`
   - Jornada / Régimen: `Tiempo parcial`
   - Estado: `Activo`
   - Marca **«Permite dictar en varias sedes»**.
3. Clic en **Guardar personal**.
4. Muestra la tabla: el entrenador queda con su código `PER-ENT-...`.
5. (Opcional) Muestra la pestaña **Pagos y Liquidaciones** y explica que la
   planilla se calcula con las horas reales de asistencia × tarifa por hora.

**Qué dices**
> «El DNI es validado y no puede repetirse. El personal puede ser Administrador,
> Recepcionista o Entrenador. La tarifa por hora es la que luego usa el sistema
> para calcular la planilla automáticamente. La asignación de sedes no se hace
> aquí: se genera cuando el profesor queda asignado a un horario, por eso el
> orden correcto es crear primero al profesor y después el horario.»

**Resultado esperado:** **Diego Salazar** aparece activo como entrenador.

**Transición**
> «Ahora sí puedo crear la oferta académica: el horario.»

---

### Paso 3 — Horarios y Categorías (2 min)

**Qué haces**
1. Vuelve al menú y entra a **Horarios y Categorías**.
2. (Opcional) Muestra la tarjeta de **Deportes**: ya existen Fútbol y Vóley.
   Si quieres demostrar el alta, agrega otro deporte; si no, salta este punto.
3. Clic en **+ Nuevo horario**:
   - Sede: `Primavera`
   - Deporte: `Fútbol`
   - Categoría: `CAT-2014 (U-12)`
   - Días de entrenamiento: `Lun - Mié - Vie`
   - Hora inicio: `16:00` · Hora fin: `18:00`
   - Cupo máximo: `12`
   - Profesores: selecciona `Diego Salazar` (usa **Ctrl + clic** si agregas más).
4. Clic en **Guardar horario**.

**Qué dices**
> «Las categorías se generan automáticamente por año de nacimiento: de U-5 a
> U-17. Aquí se concentra la regla de negocio más importante: un horario no se
> puede guardar sin al menos un profesor, sin sede, sin deporte y sin categoría.
> El sistema también valida que la hora de fin sea mayor que la de inicio y que
> el cupo sea mayor que cero. El horario es el puente entre la sede, el deporte,
> el profesor y el alumno.»

**Resultado esperado:** el nuevo horario aparece en la tabla con su sede,
deporte, categoría, días, cupo y profesor asignado.

**Transición**
> «Con sede, profesor y horario, ya puedo matricular a un alumno y controlar el
> cupo en tiempo real.»

---

### Paso 4 — Matrículas y Alumnos (3 min)

**Qué haces**
1. Vuelve al menú y entra a **Matrículas y Alumnos**.
2. **Sección 1: Datos del Alumno**
   - DNI: `70001111`
   - Nombres: `Sebastián`
   - Apellidos: `Torres Díaz`
   - Fecha de nacimiento: `10/05/2014` (verás que la edad y la categoría se
     calculan solas)
   - Sexo: `M`
   - Celular: `966777888`
   - Correo: `sebastian.torres@correo.com`
   - Seguro médico: `SIS`
3. **Sección 2: Datos del Apoderado** (obligatorio por ser menor de edad)
   - DNI: `40001111`
   - Nombres y apellidos: `Lucía Díaz`
   - Parentesco: `Madre`
   - Celular: `966777888`
4. **Sección 3: Inscripción, Sede y Horario**
   - Sede principal: `Primavera`
   - Deporte: `Fútbol`
   - Horario: el horario nuevo → muestra **«Cupos disponibles: 0/12»**
   - Sedes habilitadas: agrega `Primavera` (y opcionalmente `San Juan`).
   - Condición / Beca: `Ninguna` · Modalidad: `Formativo` · Estado: `Activo`
5. **Sección 4: Facturación y Cronograma**
   - Plan: `Plan bimestral (2 meses)`
   - Matrícula: `50` · Mensualidad: `90`
   - Monto a pagar hoy: `140`
   - Método de pago: `Efectivo`
   - Observa cómo se genera automáticamente el **cronograma de cuotas**.
6. Clic en **Registrar Alumno y Matrícula** → aparece el código del alumno
   (por ejemplo `260004`).
7. Clic en **Generar carnet** y muestra el carnet imprimible con foto, código,
   sede, horario y datos del apoderado.
8. Cierra el carnet para continuar.

**Qué dices**
> «El sistema valida DNI de ocho dígitos y que no esté duplicado. Si el alumno es
> menor de edad, exige el nombre del apoderado. La sede y el deporte son
> obligatorios. El horario muestra el cupo en vivo y, si se llena, el sistema
> advierte antes de permitir la matrícula. Al registrar, genera las cuotas, el
> carnet y el ingreso correspondiente en Caja Chica.»

**Resultado esperado:** alumno matriculado con código, cronograma de cuotas y
carnet disponible.

**Transición**
> «Ya tenemos un alumno. Ahora veamos cómo se consulta y controla el directorio.»

---

### Paso 5 — Directorio de Alumnos (1 min)

**Qué haces**
1. Vuelve al menú y entra a **Directorio de Alumnos**.
2. Busca `Sebastián` en **Buscar por nombre, DNI o código**.
3. Muestra los filtros: **Sede**, **Deporte**, **Categoría**, **Estado**, **Pago**.
4. Filtra por `Primavera` y observa la insignia de estado.
5. (Opcional) Clic en **Abrir ficha** para regresar a su matrícula.
6. (Opcional) Muestra **Exportar CSV**.

**Qué dices**
> «El directorio es la vista gerencial del alumnado: permite filtrar por sede,
> deporte, categoría, estado y situación de pago. El sistema calcula solo los
> datos incompletos y la morosidad, y desde aquí se puede abrir la ficha del
> alumno para corregirla.»

**Resultado esperado:** el alumno nuevo aparece en la lista y responde a los
filtros.

**Transición**
> «Con el alumno matriculado, pasemos a la operación diaria: la asistencia.»

---

### Paso 6 — Toma de Asistencias (2 min)

**Qué haces**
1. Vuelve al menú y entra a **Toma de Asistencias**.
2. En la barra verde selecciona:
   - Sede: `Primavera`
   - Fecha: hoy
   - Horario / Grupo: el horario nuevo
   - Clic en **Consultar**.
3. Pestaña **Alumnos**:
   - Usa la **Marcación Rápida por Código / DNI / PIN**: escribe `70001111` y
     presiona **Enter** → marca la entrada y guarda automáticamente.
   - Repite **Enter** para marcar la salida.
   - O selecciona la fila y usa **Marcar Entrada / Presente (F2)**.
   - Marca la casilla **«Pagó campo»** de la columna correspondiente.
   - Clic en **Guardar Asistencia**.
4. Pestaña **Profesores**:
   - Selecciona a `Diego Salazar`.
   - Edita **Hora Entrada** = `16:00` y **Hora Salida** = `18:00`
     (eso calcula las horas trabajadas).
   - Clic en **Guardar Asistencia**.
5. Muestra los contadores (presentes, tardanzas, faltas, permisos) y el resumen
   **«Recaudado campo hoy»**.
6. (Opcional) **Exportar a Excel**.

**Qué dices**
> «La asistencia se marca por código, DNI o PIN. El sistema controla entrada,
> salida, tardanza, falta y permiso, y calcula las horas reales del profesor.
> Cuando se marca “pagó campo”, el ingreso se sincroniza automáticamente con
> Caja Chica. La planilla del profesor se calcula luego con estas horas reales
> multiplicadas por su tarifa.»

**Resultado esperado:** asistencia del alumno y del profesor guardada; el
contador de campo se actualiza.

**Transición**
> «La operación diaria también genera ventas. Veamos el punto de venta.»

---

### Paso 7 — Ventas de Indumentaria / POS (2 min)

**Qué haces**
1. Vuelve al menú y entra a **Ventas de Indumentaria**.
2. Arriba a la derecha, selecciona la sede `Primavera`.
3. En el catálogo, categoría **Uniformes**, haz clic en:
   - `Camiseta Deportiva` ×2 (45 + 45)
   - Cambia a **Bebidas** y agrega `Agua Mineral 600ml` ×1 (3)
   - Total esperado: **S/ 93**
4. En **Datos del Cliente** deja `Público General` (o usa **Elegir alumno…**
   para asociar a Sebastián).
5. **Medio de Pago**: `Efectivo`.
6. **Monto Recibido**: `100` → el sistema muestra **vuelto S/ 7**.
7. Clic en **Registrar Venta y Emitir Comprobante**.
8. Se abre el comprobante con serie **B001** y número correlativo (por ejemplo
   `B001-000004`). Muestra las opciones de imprimir / PDF / PNG.
9. Cierra el comprobante.
10. (Opcional) Abre **Anular / Historial Ventas** y muestra el historial **sin
    anular** la venta recién hecha, para no perder el ingreso de la demo.

**Qué dices**
> «El POS descuenta stock, valida que no se venda más de lo disponible y calcula
> el vuelto. Al registrar la venta se genera el comprobante con serie B001 y un
> correlativo único, y el ingreso se registra automáticamente en Caja Chica. Si
> se anula, el sistema repone el stock y retira el ingreso de caja.»

**Resultado esperado:** venta registrada, stock reducido, comprobante emitido e
ingreso en caja.

**Transición**
> «Todo lo que generamos —matrícula, campo y venta— debe verse en un solo lugar:
> Caja Chica.»

---

### Paso 8 — Caja Chica y Finanzas (1,5 min)

**Qué haces**
1. Vuelve al menú y entra a **Caja Chica y Finanzas**.
2. Selecciona la sede `Primavera` en el combo **Sede**.
3. Muestra el **Saldo de Primavera** y la tabla de movimientos: deben aparecer
   el ingreso de matrícula (140), el pago de campo (5) y la venta POS (93).
4. Registra un egreso manual:
   - Tipo: `Egreso`
   - Concepto: `Compra de materiales`
   - Detalle: `Conos y chalecos para entrenamiento`
   - Monto: `20`
   - Clic en **Registrar movimiento**.
5. Muestra el **Reporte de saldo por sede** y el **Saldo total**.

**Qué dices**
> «Caja Chica centraliza los ingresos y egresos por sede. Los ingresos llegan
> automáticamente desde matrículas, cuotas, pago de campo, ventas POS y pagos de
> planilla. Los movimientos manuales sirven para gastos operativos. El saldo por
> sede se calcula en tiempo real y alimenta el dashboard.»

**Resultado esperado:** movimientos de la sede y saldo actualizado tras el
egreso.

**Transición**
> «Para cerrar, el Dashboard Gerencial consolida todo lo que acabamos de hacer.»

---

### Paso 9 — Dashboard Gerencial (2 min) — cierre

**Qué haces**
1. Vuelve al menú y entra a **Dashboard Gerencial**.
2. Verifica que el selector de mes esté en el mes actual.
3. Muestra la tabla **Balance de utilidad por sede** con sus columnas:
   Sede, Ingresos, Alquiler, Planilla, Costo kits, Otros egresos,
   Utilidad neta y Rendimiento.
4. Señala la fila de `Primavera`: ingresos por matrícula + campo + POS,
   alquiler 900, planilla por las 2 horas del profesor, otros egresos 20.
5. Muestra los gráficos:
   - **Utilidad neta por mes** (clic en una barra para cambiar de mes).
   - **Matrículas registradas por mes** (la de Sebastián debe sumar en el mes).
6. Cierra con la fórmula:

**Qué dices**
> «La utilidad neta se calcula como ingresos menos alquileres, menos planilla,
> menos costo de los kits y productos vendidos, menos otros egresos. El alquiler
> sale de los contratos vigentes; la planilla, de las horas reales de asistencia
> por la tarifa del profesor; y los ingresos, de la caja. Todo lo que registramos
> en los módulos anteriores se refleja aquí sin volver a digitar nada. Eso
> demuestra la integración del ERP de punta a punta.»

**Cierre final**
> «Con esto completamos el ciclo: infraestructura, personal, oferta académica,
> matrícula, operación, ventas, finanzas y control gerencial. El sistema queda
> con persistencia en SQLite, validaciones en cada módulo y reportes exportables.
> Muchas gracias.»

---

## 5. Ruta corta (7–8 minutos) si el tiempo se acorta

1. **Login** (30 s) — credenciales y seguridad.
2. **Sedes** (1 min) — muestra las 5 sedes y un contrato vigente.
3. **Horarios** (1 min) — muestra el horario y su profesor/cupo.
4. **Matrículas** (2,5 min) — crea a Sebastián con el horario existente y
   muestra cupo, cuotas y carnet.
5. **Asistencia** (1 min) — marcación rápida por DNI y casilla de pago de campo.
6. **POS** (1 min) — venta de camiseta + agua y comprobante B001.
7. **Dashboard** (1 min) — balance por sede y fórmula.

> En la ruta corta **no crees** sede, centro de costo, profesor ni horario:
> úsalos ya cargados. Así evitas demoras por validaciones.

---

## 6. Preguntas probables del jurado y respuestas

| Pregunta | Respuesta sugerida |
|---|---|
| ¿Qué arquitectura tiene? | Capas: `view` (Swing), `service` (`DatosCompartidos` y `Autenticacion`), `dao` (JDBC con sentencias preparadas), `model` (entidades), `config` (`ConexionDB`) y `util` (estilos, exportadores, seguridad, finanzas). |
| ¿Qué base de datos usa? | SQLite embebida, archivo `database/cdtm_erp.db`, sin servidor. 19 tablas con claves primarias, foráneas y `PRAGMA foreign_keys = ON`. |
| ¿Cómo evita duplicados e inconsistencias? | Restricciones `UNIQUE` y `CHECK` en el esquema, claves foráneas, validaciones en la vista y sentencias preparadas en los DAO. |
| ¿Cómo se calcula la utilidad neta? | `utilidad = ingresos − alquiler − planilla − costo de kits/productos − otros egresos` (`Finanzas.resumenMes`). |
| ¿De dónde sale la planilla? | De las asistencias del personal: horas reales × `precio_hora` del profesor, considerando el horario y la sede. |
| ¿Cómo controla el cupo? | Cada horario tiene `cupo_maximo`; al matricular se cuentan los alumnos del horario y, si está lleno, el sistema advierte antes de continuar. |
| ¿Cómo protege las contraseñas? | La cuenta vive en la tabla `usuario`; la contraseña se guarda como PBKDF2-HMAC-SHA256 con sal propia y 120 000 iteraciones. Bloqueo de 20 s tras 5 intentos. |
| ¿Dónde veo la cuenta del administrador? | En DB Browser: **Browse Data → Table: `usuario`**. Ahí aparece `admin@cdmt.com` con su rol, estado y último acceso; la tabla `personal` es el registro laboral, no la cuenta. |
| ¿Qué pasa si se anula una venta? | Se repone el stock y se retira el ingreso de Caja Chica; el comprobante queda como `Anulada` para conservar el historial. |
| ¿Los borrados son físicos? | En sedes y personal se usa baja lógica (`activo`), para no perder historial. En ventas, anulación. |
| ¿Qué reportes genera? | Exportación a Excel `.xlsx` en varios módulos, PDF de contratos, carnet del alumno en PNG/imprimible y comprobante POS en PDF/PNG. |
| ¿Es multiusuario? | La interfaz mantiene una sesión activa a la vez y la base es local; no está pensada para concurrencia en red. La tabla `usuario` ya permite varias cuentas y guarda su rol, aunque por ahora todas las cuentas activas acceden a todos los módulos. |
| ¿Cómo se ejecuta sin Maven? | `ejecutar.bat` en Windows o `ejecutar.sh` en Linux/macOS: compila con `javac` usando los JAR de `lib/`. |

**Si te preguntan «¿por qué ese orden?»**
> «Porque el modelo de datos lo exige: el horario referencia sede y profesor; la
> matrícula referencia sede, deporte y horario; la asistencia referencia horario;
> y la caja y el dashboard agregan todo. Si empiezo por el final, el sistema no
> tendría datos que relacionar.»

---

## 7. Plan de contingencia

| Problema | Solución inmediata |
|---|---|
| La aplicación no abre | Verifica `java -version`. Si falla, usa otra máquina o reinstala el JDK. Si Maven falla, usa `ejecutar.bat` (no requiere internet). |
| Error al guardar una sede | Revisa: código de 3 caracteres, contacto de 9 dígitos y centro de costo seleccionado. |
| No aparece un horario al matricular | Confirma que el horario pertenece a la sede y deporte seleccionados. |
| No deja guardar el horario | Debe tener al menos un profesor seleccionado (Ctrl + clic para varios). |
| Se llenó el cupo | El sistema pedirá confirmación; en la demo elige un horario con cupo o acepta la advertencia explicándola. |
| Datos dañados o demo trabada | Cierra la app, restaura `cdtm_erp_respaldo.db` sobre `cdtm_erp.db` y reabre. |
| Se creó un dato con error | Edita o desactiva el registro (baja lógica); no borres, para mantener el historial. |
| Poco tiempo | Salta a la **ruta corta** del punto 5. |
| El jurado pide ver la base | Abre `SQLiteDatabaseBrowserPortable` con `database/cdtm_erp.db` y muestra las tablas `sede`, `horario`, `alumno`, `venta`. |

---

## 8. Checklist final justo antes de empezar

- [ ] Base de datos respaldada y restaurada al estado inicial.
- [ ] Aplicación abierta en el **Login**.
- [ ] Este guion visible en otra ventana o impreso.
- [ ] Datos de la demo memorizados (sobre todo: `PRI`, `CC-006`, `76543210`, `70001111`).
- [ ] Pantalla maximizada y texto legible para el jurado.
- [ ] Cronómetro mental: si vas por el minuto 10 y aún no terminaste Matrículas,
      salta a la ruta corta.
- [ ] Cierre preparado: fórmula de utilidad + gracias.

> **Consejo final:** no intentes escribir rápido. Explica *por qué* el sistema
> pide cada dato; eso vale más que llenar todos los formularios. Si una validación
> salta, úsala a tu favor: «como ven, el sistema no permite guardar datos
> incompletos».
