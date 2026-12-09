# Bitácora ERP · NRC4991 CDMT

## Ronda 1 · Ícono SVG mostrar/ocultar contraseña en Login (2026-12-08)

**Archivos modificados**
- `util/OjoIcon.java`: ojo dibujado a partir de trazados SVG (comandos M, L, C, Z), sin librerías nuevas.
- `util/CampoClave.java`: reserva el espacio del ícono al sobrescribir `setBorder`; se eliminó `ajustarBorde()`.
- `view/Login.java`: `txtClave` pasa a ser `CampoClave`; se eliminó el código de `btnOjo`; se corrigieron las marcas `GEN-FIRST`/`GEN-LAST` de `btnIngresarActionPerformed`.
- `view/Login.form`: se quitó `btnOjo` y `txtClave` usa `com.cdtm.erp.util.CampoClave`.

**Comportamiento**
Campo vacío: sin ícono. Desde el primer carácter: ojo tachado. Clic: muestra u oculta la contraseña. Al borrar todo: desaparece el ícono y la contraseña vuelve a ocultarse.

**Verificación**
- `mvn compile` (Maven de NetBeans 25, JDK 17): BUILD SUCCESS.
- Prueba sin ventana de `CampoClave` con `Estilo.aplicar`: vacío, primer carácter, clic y borrado correctos.
- Pendiente: revisión visual en Windows.

**Notas**
- `target/CDTM_ERP.jar` no se regeneró: sigue siendo la versión anterior hasta ejecutar `mvn package` con la aplicación cerrada.
- Quedan fuera del alcance las referencias a `btnOjo` en `Estilo.java` y `BotonUI.java`, que ya no se usan.

## Ronda 1 (multiusuario) · Transacciones y compatibilidad PostgreSQL (2026-12-08)

**Archivos**
- Nuevos: `config/TransaccionBD.java`, `database/seed_postgres.sql`.
- Modificados: `config/ConexionDB.java` (`stringtype=unspecified`), `service/DatosCompartidos.java` (sin siembra en postgres).
- DAOs modificados: Alumno, Asistencia, CuotaPension, Deporte, Horario, KitVenta, LoginEstado, MovimientoCaja, Personal, Producto, Sede, Usuario, Venta. CentroCosto y ContratoAlquiler no cambiaron.

**Cambios de comportamiento**
- Listados sin `rowid`: sedes por centro de costo; personal, alumnos, horarios y deportes por código.
- `fecha_hora` de las ventas se guarda sin fracciones de segundo.

**Verificación**
- Recorrido de DAOs en SQLite y en PostgreSQL 17 local (esquema + seed): salidas idénticas.
- `mvn -o test`: 17 pruebas correctas.
- Pendiente: ejecutar `seed_postgres.sql` en Supabase y probar la aplicación contra Supabase y en pantalla.
- `target/CDTM_ERP.jar` no se regeneró.

## Ronda 5 (multiusuario) · Contratos de alquiler sin cruces (2026-12-08)

**Archivos**
- Nuevo: `dao/ContratoSolapadoException.java`.
- Modificados: `dao/ContratoAlquilerDAO.java`, `service/DatosCompartidos.java`, `view/Sedes.java`.

**Cambios de comportamiento**
- El cruce se valida contra la base dentro de la transacción (sede bloqueada), no contra la lista en memoria.
- La pantalla identifica el contrato en edición por su id, no por sede + fecha de inicio.
- Un contrato rescindido no se verifica (igual que la restricción de PostgreSQL).

**Verificación**
- Prueba temporal en SQLite (base aparte): altas, ediciones, 40 altas simultáneas y rechazo en pantalla correctos.
- Pendiente: probar contra PostgreSQL (los errores 23P01/23505 solo se simularon).
- `target/CDTM_ERP.jar` no se regeneró.

## Ronda 7 · Gestión de usuarios multi-PC y cambio de contraseña (2026-12-08)

**Archivos**
- Nuevos: `dao/ReglaUsuarioException.java`, `service/GestionUsuarios.java`, `view/FormularioCuenta.java`, `view/CambiarClaveDialog.java`, `view/GestionUsuariosDialog.java`.
- Modificados: `dao/UsuarioDAO.java`, `service/Autenticacion.java`, `service/DatosCompartidos.java`, `util/BarraSincronizacion.java`, `util/Marco.java`, `view/Login.java`, `view/Ventanas.java`.

**Cambios de comportamiento**
- Barra superior: "Cambiar contraseña" para todos y "Usuarios" solo para administradores.
- La cabecera muestra el rol real (antes siempre "ADM").
- No se puede desactivar ni quitar el rol al último administrador activo (validado en transacción).
- La sede de un usuario sale de los horarios de su personal vinculado. Sin cambios de esquema.

**Verificación**
- `mvn -o test`: 17 pruebas correctas.
- Prueba temporal en SQLite y en PostgreSQL 17 local (rol restringido `cdtm_app`): 20 comprobaciones correctas en cada uno.
- Pendiente: probar a mano contra Supabase.
- `target/CDTM_ERP.jar` no se regeneró.

**Pendiente de decidir**
- Desactivar o restablecer no cierra una sesión ya abierta en otra PC.
- La contraseña temporal no obliga a cambiarla en el primer ingreso.

## Ronda 7 (complemento) · Módulos por rol (2026-12-08)

**Archivos**
- Nuevos: `service/Permisos.java`, `test/.../service/PermisosTest.java`.
- Modificados: `view/Ventanas.java`, `view/MenuPrincipal.java`, `util/PanelLateral.java`.

**Comportamiento**
- Administrador: todos los módulos. Recepción: Matrículas, Directorio, Asistencias, Ventas y Caja. Entrenador: Asistencias.
- Un cambio de rol se aplica en el siguiente inicio de sesión.

**Verificación**
- `mvn -o test`: 19 pruebas correctas. Menú y apertura de módulos revisados con cada rol.

## Ronda 7 (complemento) · Asistencias para Entrenador (2026-12-08)

**Archivos modificados:** `view/Asistencia.java`, `service/Permisos.java`, `PermisosTest.java`.

- El Entrenador no ve la pestaña Profesores (tampoco los marca por código) ni puede cambiar la tarifa de campo.
- Sigue marcando alumnos y su pago de campo.

## Ronda 8 · Recuperación de contraseña por correo (2026-12-08)

**Archivos**
- Nuevos: `service/ServicioCorreo.java`, `service/CodigoTemporal.java`, `service/RecuperacionClave.java`, `view/RecuperarClaveDialog.java`, `test/.../service/RecuperacionTest.java`, `config.properties.example`.
- Modificados: `config/ConexionDB.java`, `view/Login.java`, `view/Login.form`, `README.md`, `config.properties` (local: claves `mail.*` vacías reemplazadas por `smtp.*` comentadas).
- `pom.xml` sin cambios: `angus-mail` (Jakarta Mail) ya estaba.

**Comportamiento**
- Enlace "¿Olvidaste tu contraseña?" en el Login. Sin `smtp.user`/`smtp.pass` avisa que un Administrador restablece desde "Usuarios".
- Código de 6 dígitos: huella PBKDF2 en memoria, 15 minutos, 5 intentos, un solo uso, reenvío cada 60 s.
- TLS obligatorio (STARTTLS, o TLS directo en el puerto 465). Sin cambios de esquema.

**Verificación**
- `mvn -o test`: 24 pruebas correctas.
- Flujo completo en la interfaz con SQLite temporal y servidor SMTP local con STARTTLS.
- Pendiente: probar con una cuenta real de Gmail y contra Supabase. `target/CDTM_ERP.jar` no se regeneró.

## Ronda 9 · Menú principal Bento con iconos SVG (2026-12-09)

**Archivos**
- Nuevos: `util/IconoSvg.java` (cargador SVG sin librerías), `util/Bento.java` (tarjetas, KPIs, píldoras y distribución), `resources/icons/*.svg` (21 iconos, trazo 1.75, puntas redondeadas), `test/.../model/HorarioDiasTest.java`.
- Modificados: `view/MenuPrincipal.java` (reescrito), `util/PanelLateral.java` (iconos SVG; el panel ahora también aparece en el menú), `model/Horario.java` (`ocurreEn(DayOfWeek)`), `view/Asistencia.java` (`seleccionarHorario`), `view/Ventanas.java` (`abrirAsistencia`).
- `pom.xml` y `lib/` sin cambios: el cargador SVG usa solo el JDK (DOM + Graphics2D), así `ejecutar.bat` sigue funcionando sin jars nuevos.
- `MenuPrincipal.form` retirado (la clase ya no es un formulario de NetBeans, como el resto de los módulos). Copia del diseño anterior en `docs/respaldo_menu_principal_original/`.

**Comportamiento**
- Superficie `#F3F6F4` con tarjetas blancas (arco 20-22 px, borde `#E2E8F0`, sombra sutil), verde `#1B6535` y acento dorado `#D4AF37`.
- Saludo con fecha en español y estado del club; 4 KPIs (alumnos activos, datos pendientes, morosos, saldo de Caja Chica) clicables; 5 atajos en píldora con hover animado (Timer de 16 ms: elevación y borde verde/dorado).
- Clases de hoy: horarios cuyo texto de días incluye el día actual (listas, rangos "Lun a Vie", tildes), con estado En curso / Próxima / Finalizada, entrenador y botón que abre Asistencias en esa sede y horario. Sin clases: estado vacío con enlace a Horarios.
- Requiere atención (morosos y fichas incompletas) y Actividad reciente (últimos 5 movimientos de caja y matrículas; una matrícula ya cobrada en caja no se repite).
- Cada tarjeta respeta `Permisos`; el resto de módulos se abre desde el panel lateral. Se recalcula con cada cambio de datos y cada 30 s.
- La ventana se ajusta a la pantalla disponible (máx. 1500x860) y, si la altura no alcanza, desplaza en vertical en lugar de recortar.

**Verificación**
- Compilación completa con `javac` (no hay Maven en el PATH de esta máquina) y `HorarioDiasTest`: 6 pruebas correctas.
- Capturas del menú con datos de prueba a 1366x728, 1100x680 y 1500x860, con rol Administrador, Recepción y Entrenador, con y sin clases, y con hover en KPI y píldora.
- Pendiente: probar contra la base real (Supabase) y con un clic en cada tarjeta dentro de la aplicación completa.

## Ronda 10 · Tema Bento cálido en Sedes, Horarios y Matrículas (2026-12-09)

**Archivos**
- Modificados: `view/Sedes.java`, `view/Horarios.java`, `view/Matricula.java`, `util/Tema.java`, `util/Campo.java`.
- `view/Sedes.form` retirado (la clase ya no es un formulario de NetBeans, como Personal y Directorio). Copia del diseño anterior en `docs/respaldo_sedes_original/` (`Sedes.form`, `Sedes.java.txt`, `Horarios.java.txt`).

**Comportamiento**
- Lienzo `#F3F0E8` con margen inferior de 20 px, título en tinta oscura con icono verde y tarjetas `#FAF9F5` (arc 20, borde `#E2DDD2`) en los tres módulos. La cabecera blanca, el indicador de sincronización y la herencia de tamaño de ventana no cambian (`Marco.instalar` / `Ventanas`).
- Sedes: pestañas Sedes, Contratos de Alquiler y Centros de Costo en `Tema.Pestanas` (contenedor `#E8E4DA`, píldora esmeralda `#1B6535` deslizante con Timer de 16 ms). Tablas con fila de 40 px, hover `#F4F1EA` y cápsulas en Estado (Activa, Inactiva, Vigente, Por vencer, Rescindido...). Resúmenes ("Total de alquileres...", "Contratos vigentes...") en cápsula.
- Horarios: categorías como cápsulas, deportes registrados, formulario con inputs redondeados `#EFECE4` (foco `#1B6535`) y lista de profesores del mismo estilo. En la tabla, Categoría en cápsula dorada y Cupo en cápsula menta / crema (>= 80 %) / coral (lleno).
- Matrículas: una tarjeta por sección con separador sutil y cápsula "Paso n de 4", edad/categoría y cupos en cápsula, sedes habilitadas como cápsulas, cronograma con cápsulas Pagada / Pendiente / Vencida y total proyectado en crema cuando queda saldo. La barra de acciones queda fija abajo.
- Las tres hojas van en `Tema.envolverEnScroll` (JScrollPane vertical, unitIncrement 16) para 1366x768; la hoja se estira si sobra altura.
- `Tema`: nuevas utilidades `envolverEnScroll`, `lista`, `bordeTexto`, `InsigniaCelda(Function)` y "Pagado" como estado verde. `Campo.setError` usa el contorno coral redondeado cuando el campo ya tiene el tema (los demás módulos conservan el estilo anterior).
- Sin cambios en Supabase/DAO, validaciones, exportaciones a Excel ni en los eventos de los formularios.

**Verificación**
- Compilación completa con `javac` (no hay Maven en el PATH) y capturas offscreen de los tres módulos con una copia de la base SQLite, a 1366x768 y 1100x680 (tamaño mínimo), incluidas las tres pestañas de Sedes y el final de la hoja de Matrículas.
- Pendiente: probar a mano guardar/editar en cada módulo contra Supabase, y regenerar `target/CDTM_ERP.jar`.

## Ronda 11 · Tema Bento cálido en Asistencias, Ventas de Indumentaria y Caja Chica (2026-12-09)

**Archivos**
- Modificados: `view/Asistencia.java`, `view/VentasIndumentaria.java`, `view/CajaChica.java`, `util/Tema.java`.
- `view/CajaChica.form` retirado (la clase ya no es un formulario de NetBeans). Copia del diseño anterior en `docs/respaldo_cajachica_original/` (`CajaChica.form`, `CajaChica.java.txt`).

**Comportamiento**
- Los tres módulos usan lienzo `#F3F0E8` con 20 px transparentes al pie, tarjetas `#FAF9F5` (arc 20, borde `#E2DDD2`), cabecera `Tema.cabecera` y la hoja dentro de `Tema.envolverEnScroll` (desplaza solo si no cabe en 1366x768).
- Asistencias: pestañas "Asistencia de Alumnos / de Personal" en `Tema.Pestanas` (píldora esmeralda deslizante), filtros y pago de campo en tarjetas claras (sin verde oscuro), Marcación Rápida en tarjeta, tabla de 40 px con hover y cápsulas de estado (Presente verde, Tardanza crema, Falta coral, Permiso azul/gris, Sin marcar arena), casilla "Pagó campo" con hover. Los botones de estado se acortan ("Presente (F2)"...) y conservan el texto largo como tooltip; los atajos no cambian.
- Ventas de Indumentaria: se mantiene el POS completo (buscador, catálogo, carrito, cliente, medios de pago, recibido/vuelto, barra inferior). Las categorías pasan a píldora deslizante (`Tema.Pestanas.ocultarContenido()`), las tarjetas de producto llevan cápsula de stock (menta / crema <= 5 / coral agotado; azul para servicios), los medios de pago son tarjetas claras y el carrito usa la tabla del tema. Los diálogos de Historial y Catálogo adoptan el tema, con cápsulas en medio de pago, estado y stock. No hay sub-pestañas: Historial y Catálogo siguen siendo diálogos.
- Caja Chica: tarjetas de resumen Ingresos (esmeralda), Egresos (coral) y Saldo disponible (dorado `#C89B3C`) de la sede elegida; formulario en tarjeta con nuevo campo **Medio de pago** (Efectivo, Tarjeta, Yape / Plin, Transferencia; la columna `medio_pago` ya existía); tabla de movimientos con cápsulas de Tipo y Medio de pago y monto coloreado; reporte de saldo por sede con cápsula de total.
- `Tema`: `TarjetaResumen`, `estadoStock`, `AZUL_SUAVE` / `TEXTO_AZUL`, estados Permiso / Justificado / Ingreso / Egreso / medios de pago en `coloresEstado`, renderer de casillas con hover, `Pestanas.addChangeListener` y `ocultarContenido`, y holgura de 10 px en `PildoraLabel`.
- Sin cambios en DAO, validaciones, exportaciones ni en la lógica de marcación, guardado y venta.

**Verificación**
- Compilación completa con `javac` (no hay Maven en el PATH) y capturas offscreen de los tres módulos con una copia de la base SQLite, a 1300x840 y 1366x728, más los diálogos de Historial y Catálogo y la pestaña de Personal.
- Pendiente: probar a mano registrar una venta, marcar asistencia y registrar un movimiento (ahora con medio de pago) contra Supabase, y regenerar `target/CDTM_ERP.jar`.

## Ronda 12 · Centro de Mensajería flotante (WhatsApp + correo) y contacto obligatorio (2026-12-09)

**Archivos**
- Nuevos: `view/PanelMensajeriaFlotante.java`, `view/ChatMensajeria.java`, `view/ComponentesMensajeria.java`, `service/NotificacionPadresService.java`, `util/Contactos.java`, `util/FotoAlumno.java`, iconos `icons/mensajes.svg`, `enviar.svg`, `buscar.svg`, y pruebas `ContactosTest` y `NotificacionPadresServiceTest`.
- Modificados: `view/MenuPrincipal.java`, `util/PanelLateral.java`, `view/Matricula.java`.

**Comportamiento**
- Matrículas (la edición del Directorio abre la misma ficha): al guardar se exige al menos un canal, celular/WhatsApp de 9 dígitos (admite espacios, guiones y +51) o correo válido; pueden ir ambos. Si los dos están vacíos o no son válidos se avisa y el foco va al celular. El celular se guarda normalizado a 9 dígitos. El campo se rotula "Celular / WhatsApp".
- `MenuPrincipal`: botón SVG de chat al pie del panel lateral con insignia roja de alumnos activos con algún pendiente (Deuda, Incompleto o Inasistencia; 99+ como tope). Solo lo ven los roles que pueden abrir el Directorio. Se recalcula con cada sincronización.
- `PanelMensajeriaFlotante` va en el `JLayeredPane` (capa PALETTE), sin cerrar el menú: ~385 px de ancho de teléfono, 62 % del alto de la ventana, pegado abajo a la derecha del panel lateral, arco 28, sombra difusa en caché, cabecera `#1B6535` con regreso y cierre, Esc cierra. Apertura y cierre con deslizamiento y fundido (Timer de 16 ms).
- Lista: búsqueda por código, DNI, nombre o apoderado (sin tildes), píldoras Deuda / Incompleto / Inasistencia con contador, y contactos con foto circular (avatar SVG si no hay foto o la ruta no existe), código, DNI, apoderado y canales (WhatsApp, Correo, Sin contacto). Inasistencia usa la fecha de hoy si hay faltas hoy; si no, la última sesión con faltas.
- Chat: mensaje redactado según la hora (Buenos días < 12:00, Buenas tardes < 18:00, Buenas noches desde las 18:00) con apoderado, alumno, código, DNI y el detalle del motivo; editable. Interruptor "Tiene WhatsApp" (marcado si hay celular válido). Al enviar: WhatsApp + correo abre `https://wa.me/51<celular>?text=...` y manda el correo con `SwingWorker` por el SMTP de `config.properties`; solo WhatsApp abre el enlace; sin WhatsApp envía solo el correo. La burbuja muestra "✓ Enviado por WhatsApp y Correo" / "✓ Enviado por WhatsApp" / "✓ Enviado por Correo", o el error si algo falla (el texto vuelve al cuadro si ningún canal funcionó). Ctrl+Enter envía.
- Los datos salen de `DatosCompartidos` (copia en memoria de Supabase que mantiene el `Sincronizador`); no se consulta la base en cada tecla ni se bloquea el hilo de Swing.

**Verificación**
- Compilación completa con `javac` (no hay Maven en el PATH), 12 pruebas JUnit nuevas en verde y capturas offscreen del menú con datos ficticios (lista de cada filtro, búsqueda, chat y burbujas), sin enviar correos ni abrir WhatsApp.
- Pendiente: probar a mano un envío real (WhatsApp Web/app y correo por Gmail) con un apoderado de prueba, y regenerar `target/CDTM_ERP.jar`.

## Ronda 13 · Automatización diaria al iniciar sesión y avisos de contratos (2026-12-09)

**Archivos**
- Nuevos: `service/AutomatizacionService.java` y `AutomatizacionServiceTest` (16 pruebas con SQLite en memoria).
- Modificados: `view/Login.java`, `view/MenuPrincipal.java`, `service/Sincronizador.java`, `util/Bento.java`.

**Comportamiento**
- `Login.completarYEntrar` lanza `AutomatizacionService.ejecutarEnSegundoPlano()` (un `SwingWorker`): no retrasa la entrada ni muestra diálogos; si falla solo escribe en consola.
- Mensualidades: a cada alumno `Activo` sin cuota con vencimiento en el mes actual se le inserta la cuota (monto = su `costo_mensualidad`, vencimiento el día 10 o el configurado en `configuracion.dia_vencimiento_cuota`, recortado al fin de mes). Revisión y alta van en la misma transacción (en PostgreSQL con candado `pg_advisory_xact_lock`), por lo que repetir el inicio de sesión o abrir dos equipos a la vez no duplica. Becados (monto 0) y alumnos con saldo a favor reciben la cuota ya `Pagada`.
- Cada cuota nueva suma 1 a `alumno.meses`: el saldo es `matrícula + mensualidad × meses − pagado`, así que el KPI "Morosos", el filtro Deuda de la mensajería y el directorio ven la deuda nueva. Sin esto la cuota existiría pero nadie sería moroso por ella.
- Vencidas: toda cuota `Pendiente` con vencimiento anterior a hoy pasa a `Vencida` en la base.
- Si hubo cambios se pide `Sincronizador.sincronizarEnSilencio()` (nuevo: sin pausa mínima ni avisos; si ya hay una lectura en curso se repite al terminar) para que el menú vea los datos nuevos.
- Contratos: `contratosDeSedesPorVencer` / `contratosDePersonalPorVencer` (15 días o ya vencidos). Sede: se mira su contrato no rescindido de fin más lejano (un contrato viejo ya renovado no avisa; sedes inactivas no). Personal: activo con `fecha_fin`.
- `MenuPrincipal`, tarjeta "Requiere atención": dos filas nuevas (contratos de sedes → módulo Sedes; contratos del personal → módulo Personal) con cápsula dorada y la insignia del caso más urgente ("Vencido", "Hoy", "9 d"); solo para quien puede abrir esos módulos (Administrador). Morosos y datos incompletos no cambian. La chip de bienvenida cuenta también los contratos.
- `Bento.PanelLista.altoSugerido()`: la columna derecha da a la tarjeta el alto de todas sus filas (con tope para dejar 120 px a "Actividad reciente"); antes mostraba solo las que cabían en el 42 %.

**Verificación**
- Compilación completa con `javac --release 11` y 58 pruebas JUnit en verde (no hay Maven en el PATH).
- Ejecución real del `SwingWorker` sobre una base SQLite nueva: 3 cuotas creadas, 0 al repetir, menú notificado y alumnos al día pasan a deber su mensualidad. Captura offscreen del menú a 1366x768 con los cuatro avisos visibles.
- Pendiente: probar contra Supabase (PostgreSQL) con dos equipos iniciando sesión a la vez, y regenerar `target/CDTM_ERP.jar`.

## Documentos PDF institucionales con OpenPDF (2026-12-09)

**Archivos**
- Nuevos: `service/PdfDocumentService.java`, `view/AccionesPdf.java`, `resources/recursos/escudo.png`, `test/.../PdfDocumentServiceTest.java`, `lib/openpdf-2.0.3.jar`.
- Modificados: `pom.xml` (`com.github.librepdf:openpdf:2.0.3`), `service/ServicioCorreo.java` (`enviarConAdjunto`), `service/DatosCompartidos.java` (`idCaja`, `movimientoPOS`), `view/CajaChica.java`, `view/ComprobantePagoDialog.java`, `view/RegistroAlumnos.java`, `view/Matricula.java`, `view/Sedes.java`.

**Comportamiento**
- Recibo de Ingreso en media carta A5 horizontal o ticket de 80 mm. El N.° es el id del movimiento de Caja desplazado: id 1 = `005570`. Al venir de la base compartida, es único aunque varias PC cobren a la vez.
- Casillas (concepto, disciplina, medio de pago) y F.P.P. se deducen del movimiento y del alumno; el monto se escribe en letras.
- Botones: `Recibo PDF` (Caja Chica y comprobante POS), `Ficha PDF` (Directorio y Matrícula), `Contrato PDF` (Sedes, pestaña Contratos). Cada uno abre un cuadro con Abrir, Imprimir y Guardar como; el recibo suma `Enviar por correo` si el alumno tiene correo.
- El contrato reutiliza las cláusulas de `GeneradorPdfContrato`; el visor HTML y el PDF nativo anteriores siguen disponibles.

**Verificación**
- `mvn test`: pruebas en verde (5 nuevas). PDFs revisados a imagen: recibo A5, ticket, ficha y contrato con datos reales de una copia de la base.
- Pendiente: probar los botones en pantalla y el envío real por SMTP; `target/CDTM_ERP.jar` no se regeneró.
