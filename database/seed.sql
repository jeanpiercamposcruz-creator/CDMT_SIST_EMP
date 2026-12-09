-- ============================================================================
-- CDTM_ERP - Datos de prueba (demostracion)
-- Ejecutar DESPUES de schema.sql. Permite probar todos los modulos sin registrar
-- informacion manualmente: sedes, personal, horarios, alumnos, asistencia,
-- productos, ventas (POS), caja chica, pensiones/morosos, kits y auditoria.
-- Incluye una cuenta por rol (ADMIN, RECEPCION, ENTRENADOR). Datos ficticios.
-- ============================================================================
PRAGMA foreign_keys = ON;
BEGIN TRANSACTION;

-- configuracion (1 registros)
INSERT OR IGNORE INTO configuracion (clave, valor) VALUES ('pago_campo', '5.0');

-- centro_costo (5 registros)
INSERT OR IGNORE INTO centro_costo (id, nombre, descripcion, activo) VALUES ('CC-001', 'Sede San Juan', 'Gastos de la sede San Juan', 1);
INSERT OR IGNORE INTO centro_costo (id, nombre, descripcion, activo) VALUES ('CC-002', 'Sede Estete', 'Gastos de la sede Estete', 1);
INSERT OR IGNORE INTO centro_costo (id, nombre, descripcion, activo) VALUES ('CC-003', 'Sede La Canchita', 'Gastos de la sede La Canchita', 1);
INSERT OR IGNORE INTO centro_costo (id, nombre, descripcion, activo) VALUES ('CC-004', 'Sede Ubatuba', 'Gastos de la sede Ubatuba', 1);
INSERT OR IGNORE INTO centro_costo (id, nombre, descripcion, activo) VALUES ('CC-005', 'Sede Pacific', 'Gastos de la sede Pacific', 1);

-- sede (5 registros)
INSERT OR IGNORE INTO sede (id, nombre, direccion, contacto, tipo_alquiler, costo_mensual, centro_costo_id, activa) VALUES ('SED-CSJ', 'San Juan', 'Trujillo', '989012048', 'Mensual', 1200.0, 'CC-001', 1);
INSERT OR IGNORE INTO sede (id, nombre, direccion, contacto, tipo_alquiler, costo_mensual, centro_costo_id, activa) VALUES ('SED-EST', 'Estete', 'Trujillo', '987193912', 'Mensual', 1500.0, 'CC-002', 1);
INSERT OR IGNORE INTO sede (id, nombre, direccion, contacto, tipo_alquiler, costo_mensual, centro_costo_id, activa) VALUES ('SED-CAN', 'La Canchita', 'Trujillo', '', 'Mensual', 800.0, 'CC-003', 1);
INSERT OR IGNORE INTO sede (id, nombre, direccion, contacto, tipo_alquiler, costo_mensual, centro_costo_id, activa) VALUES ('SED-UBA', 'Ubatuba', 'Trujillo', '', 'Mensual', 1000.0, 'CC-004', 1);
INSERT OR IGNORE INTO sede (id, nombre, direccion, contacto, tipo_alquiler, costo_mensual, centro_costo_id, activa) VALUES ('SED-PAC', 'Pacific', 'Trujillo', '', 'Mensual', 1300.0, 'CC-005', 1);

-- contrato_alquiler (5 registros)
INSERT OR IGNORE INTO contrato_alquiler (id, sede_id, fecha_inicio, fecha_fin, monto_mensual, arrendador, observaciones, rescindido) VALUES (1, 'SED-CSJ', '2026-01-01', '2026-12-31', 1200.0, '', 'Contrato inicial generado al migrar', 0);
INSERT OR IGNORE INTO contrato_alquiler (id, sede_id, fecha_inicio, fecha_fin, monto_mensual, arrendador, observaciones, rescindido) VALUES (2, 'SED-EST', '2026-01-01', '2026-12-31', 1500.0, '', 'Contrato inicial generado al migrar', 0);
INSERT OR IGNORE INTO contrato_alquiler (id, sede_id, fecha_inicio, fecha_fin, monto_mensual, arrendador, observaciones, rescindido) VALUES (3, 'SED-CAN', '2026-01-01', '2026-12-31', 800.0, '', 'Contrato inicial generado al migrar', 0);
INSERT OR IGNORE INTO contrato_alquiler (id, sede_id, fecha_inicio, fecha_fin, monto_mensual, arrendador, observaciones, rescindido) VALUES (4, 'SED-UBA', '2026-01-01', '2026-12-31', 1000.0, '', 'Contrato inicial generado al migrar', 0);
INSERT OR IGNORE INTO contrato_alquiler (id, sede_id, fecha_inicio, fecha_fin, monto_mensual, arrendador, observaciones, rescindido) VALUES (5, 'SED-PAC', '2026-01-01', '2026-12-31', 1300.0, '', 'Contrato inicial generado al migrar', 0);

-- deporte (2 registros)
INSERT OR IGNORE INTO deporte (id, nombre) VALUES ('DEP-FUT', 'Fútbol');
INSERT OR IGNORE INTO deporte (id, nombre) VALUES ('DEP-VOL', 'Vóley');

-- personal (3 registros)
INSERT OR IGNORE INTO personal (id, nombre, dni, telefono, especialidad, rol, precio_hora, activo, usuario, clave_hash, foto, correo, tipo_contrato, fecha_inicio, fecha_fin, sueldo_fijo, jornada, permite_multisede) VALUES ('PER-ADM-0001', 'Gerente General', '00000001', '', 'Gestión', 'ADM', 0.0, 1, NULL, '', '', '', 'Planilla', NULL, NULL, 0.0, 'Tiempo completo', 0);
INSERT OR IGNORE INTO personal (id, nombre, dni, telefono, especialidad, rol, precio_hora, activo, usuario, clave_hash, foto, correo, tipo_contrato, fecha_inicio, fecha_fin, sueldo_fijo, jornada, permite_multisede) VALUES ('PER-REC-0001', 'Caja Principal', '00000002', '', 'Recepción', 'REC', 0.0, 1, NULL, '', '', '', 'Planilla', NULL, NULL, 0.0, 'Tiempo completo', 0);
INSERT OR IGNORE INTO personal (id, nombre, dni, telefono, especialidad, rol, precio_hora, activo, usuario, clave_hash, foto, correo, tipo_contrato, fecha_inicio, fecha_fin, sueldo_fijo, jornada, permite_multisede) VALUES ('PER-ENT-0001', 'Profe Carlos Ruiz', '00000003', '999111222', 'Fútbol', 'ENT', 20.0, 1, NULL, '', '', '', 'Planilla', NULL, NULL, 0.0, 'Tiempo completo', 0);

-- usuario (3 registros, uno por rol) - cuentas de acceso visibles en DB Browser (Browse Data > usuario)
-- Contraseña de demostración de las 3 cuentas: fuerzagreen. Se guarda como PBKDF2-HMAC-SHA256 (sal + 120 000 iteraciones).
INSERT OR IGNORE INTO usuario (id, usuario, clave_hash, sal, nombre, rol, personal_id, activo, ultimo_acceso, creado_en) VALUES (1, 'admin@cdmt.com', '208008896b25a35e75e04374978d8e8713c42f2b14e4978ef3a937fb8baa862c', '0de3eba0866af097e9da22efb2dc2cef', 'Gerente General', 'ADMIN', 'PER-ADM-0001', 1, NULL, '2026-12-08 00:00:00');
INSERT OR IGNORE INTO usuario (id, usuario, clave_hash, sal, nombre, rol, personal_id, activo, ultimo_acceso, creado_en) VALUES (2, 'recepcion@cdmt.com', '208008896b25a35e75e04374978d8e8713c42f2b14e4978ef3a937fb8baa862c', '0de3eba0866af097e9da22efb2dc2cef', 'Caja Principal', 'RECEPCION', 'PER-REC-0001', 1, NULL, '2026-12-08 00:00:00');
INSERT OR IGNORE INTO usuario (id, usuario, clave_hash, sal, nombre, rol, personal_id, activo, ultimo_acceso, creado_en) VALUES (3, 'entrenador@cdmt.com', '208008896b25a35e75e04374978d8e8713c42f2b14e4978ef3a937fb8baa862c', '0de3eba0866af097e9da22efb2dc2cef', 'Profe Carlos Ruiz', 'ENTRENADOR', 'PER-ENT-0001', 1, NULL, '2026-12-08 00:00:00');

-- login_estado (1 registro) - contador de intentos fallidos y bloqueo escalonado del login.
-- Se reinicia a 0/0 al iniciar sesión correctamente; el bloqueo crece 20 s -> 60 s -> 5 min.
INSERT OR IGNORE INTO login_estado (id, intentos, nivel, bloqueado_hasta, actualizado_en) VALUES (1, 0, 0, NULL, '2026-12-08T00:00:00Z');

-- certificacion_personal (2 registros)
INSERT OR IGNORE INTO certificacion_personal (id, personal_id, nombre, entidad, fecha_vencimiento, estado) VALUES (1, 'PER-ENT-0001', 'Licencia de entrenador (Nivel I)', 'IPD', '2028-03-15', 'Vigente');
INSERT OR IGNORE INTO certificacion_personal (id, personal_id, nombre, entidad, fecha_vencimiento, estado) VALUES (2, 'PER-ENT-0001', 'Primeros auxilios deportivos', 'Cruz Roja', '2027-11-20', 'Vigente');

-- horario (3 registros)
INSERT OR IGNORE INTO horario (id, sede_id, deporte_id, categoria, hora_inicio, hora_fin, dias_semana, cupo_maximo) VALUES ('HOR-0001', 'SED-CSJ', 'DEP-FUT', 2014, '16:00', '18:00', 'Lun - Mié - Vie', 15);
INSERT OR IGNORE INTO horario (id, sede_id, deporte_id, categoria, hora_inicio, hora_fin, dias_semana, cupo_maximo) VALUES ('HOR-0002', 'SED-EST', 'DEP-VOL', 2012, '16:00', '18:00', 'Lun - Mié - Vie', 15);
INSERT OR IGNORE INTO horario (id, sede_id, deporte_id, categoria, hora_inicio, hora_fin, dias_semana, cupo_maximo) VALUES ('HOR-0003', 'SED-PAC', 'DEP-FUT', 2009, '16:00', '18:00', 'Lun - Mié - Vie', 15);

-- horario_profesor (3 registros)
INSERT OR IGNORE INTO horario_profesor (horario_id, personal_id) VALUES ('HOR-0001', 'PER-ENT-0001');
INSERT OR IGNORE INTO horario_profesor (horario_id, personal_id) VALUES ('HOR-0002', 'PER-ENT-0001');
INSERT OR IGNORE INTO horario_profesor (horario_id, personal_id) VALUES ('HOR-0003', 'PER-ENT-0001');

-- alumno (3 registros)
INSERT OR IGNORE INTO alumno (id, nombres, apellidos, dni, sexo, fecha_nacimiento, deporte_id, sede_id, horario_id, foto, seguro, apoderado, celular, correo, condicion, modalidad, estado, costo_matricula, costo_mensualidad, meses, monto_pagado, fecha_registro, contacto_emergencia_nombre, contacto_emergencia_tel, consentimiento_datos, apoderado_dni, apoderado_parentesco, metodo_pago) VALUES ('260001', 'Luis', 'Vega', '71234567', 'M', '2014-03-10', 'DEP-FUT', 'SED-CSJ', 'HOR-0001', '', 'EsSalud', 'Rosa Vega', '987654321', '', 'Ninguna', 'Formativo', 'Activo', 50.0, 90.0, 2, 230.0, '2026-11-28', '', '', 0, '', '', 'Efectivo');
INSERT OR IGNORE INTO alumno (id, nombres, apellidos, dni, sexo, fecha_nacimiento, deporte_id, sede_id, horario_id, foto, seguro, apoderado, celular, correo, condicion, modalidad, estado, costo_matricula, costo_mensualidad, meses, monto_pagado, fecha_registro, contacto_emergencia_nombre, contacto_emergencia_tel, consentimiento_datos, apoderado_dni, apoderado_parentesco, metodo_pago) VALUES ('260002', 'Mateo', 'Rojas', NULL, 'M', '2014-07-21', 'DEP-FUT', 'SED-CSJ', 'HOR-0001', '', '', 'Pedro Rojas', '', '', 'Ninguna', 'Formativo', 'Activo', 50.0, 90.0, 2, 50.0, '2026-11-28', '', '', 0, '', '', 'Efectivo');
INSERT OR IGNORE INTO alumno (id, nombres, apellidos, dni, sexo, fecha_nacimiento, deporte_id, sede_id, horario_id, foto, seguro, apoderado, celular, correo, condicion, modalidad, estado, costo_matricula, costo_mensualidad, meses, monto_pagado, fecha_registro, contacto_emergencia_nombre, contacto_emergencia_tel, consentimiento_datos, apoderado_dni, apoderado_parentesco, metodo_pago) VALUES ('260003', 'Ana', 'Paredes', '72345678', 'F', '2012-01-15', 'DEP-VOL', 'SED-EST', 'HOR-0002', '', 'SIS', 'Marta Paredes', '955444333', '', 'Ninguna', 'Formativo', 'Activo', 50.0, 90.0, 2, 100.0, '2026-11-28', '', '', 0, '', '', 'Efectivo');

-- cuota_pension (6 registros) - cronograma de pensiones: pagadas, pendientes y una vencida (morosos)
INSERT OR IGNORE INTO cuota_pension (id, alumno_id, numero_cuota, fecha_vencimiento, monto, estado, fecha_pago, medio_pago) VALUES (1, '260001', 1, '2026-12-28', 90.0, 'Pagada', '2026-11-28', 'Efectivo');
INSERT OR IGNORE INTO cuota_pension (id, alumno_id, numero_cuota, fecha_vencimiento, monto, estado, fecha_pago, medio_pago) VALUES (2, '260001', 2, '2027-01-28', 90.0, 'Pagada', '2026-11-28', 'Efectivo');
INSERT OR IGNORE INTO cuota_pension (id, alumno_id, numero_cuota, fecha_vencimiento, monto, estado, fecha_pago, medio_pago) VALUES (3, '260002', 1, '2026-12-28', 90.0, 'Pendiente', NULL, '');
INSERT OR IGNORE INTO cuota_pension (id, alumno_id, numero_cuota, fecha_vencimiento, monto, estado, fecha_pago, medio_pago) VALUES (4, '260002', 2, '2027-01-28', 90.0, 'Pendiente', NULL, '');
INSERT OR IGNORE INTO cuota_pension (id, alumno_id, numero_cuota, fecha_vencimiento, monto, estado, fecha_pago, medio_pago) VALUES (5, '260003', 1, '2026-12-05', 90.0, 'Vencida', NULL, '');
INSERT OR IGNORE INTO cuota_pension (id, alumno_id, numero_cuota, fecha_vencimiento, monto, estado, fecha_pago, medio_pago) VALUES (6, '260003', 2, '2027-01-05', 90.0, 'Pendiente', NULL, '');

-- kit_venta (2 registros) - pedidos de indumentaria (uno pendiente de entrega)
INSERT OR IGNORE INTO kit_venta (id, codigo, alumno_id, alumno_nombre, sede_id, prenda, talla, nombre_camiseta, numero, fecha_pedido, fecha_entrega, precio_publico, costo_confeccion) VALUES (1, 'KIT-0001', '260001', 'Luis Vega', 'SED-CSJ', 'Camiseta', '10', 'VEGA', '7', '2026-11-30', NULL, 45.0, 22.0);
INSERT OR IGNORE INTO kit_venta (id, codigo, alumno_id, alumno_nombre, sede_id, prenda, talla, nombre_camiseta, numero, fecha_pedido, fecha_entrega, precio_publico, costo_confeccion) VALUES (2, 'KIT-0002', '260003', 'Ana Paredes', 'SED-EST', 'Short', '12', '', '', '2026-12-02', '2026-12-06', 30.0, 15.0);

-- asistencia (2 registros)
INSERT OR IGNORE INTO asistencia (fecha, tipo, ref, horario_id, asistio, pago_campo, estado, hora_entrada, hora_salida, minutos_trabajados, observaciones) VALUES ('2026-11-28', 'A', '260001', 'HOR-0001', 1, 1, 'Presente', '18:47', '', 0, '');
INSERT OR IGNORE INTO asistencia (fecha, tipo, ref, horario_id, asistio, pago_campo, estado, hora_entrada, hora_salida, minutos_trabajados, observaciones) VALUES ('2026-11-28', 'A', '260002', 'HOR-0001', 1, 0, 'Presente', '18:47', '', 0, '');

-- movimiento_caja (7 registros)
INSERT OR IGNORE INTO movimiento_caja (id, fecha, sede_id, tipo, concepto, detalle, monto, origen, medio_pago) VALUES (1, '2026-11-28', 'SED-CSJ', 'I', 'Matrícula / mensualidad', '260001', 230.0, NULL, 'Efectivo');
INSERT OR IGNORE INTO movimiento_caja (id, fecha, sede_id, tipo, concepto, detalle, monto, origen, medio_pago) VALUES (2, '2026-11-28', 'SED-CSJ', 'I', 'Matrícula / mensualidad', '260002', 50.0, NULL, 'Efectivo');
INSERT OR IGNORE INTO movimiento_caja (id, fecha, sede_id, tipo, concepto, detalle, monto, origen, medio_pago) VALUES (3, '2026-11-28', 'SED-EST', 'I', 'Matrícula / mensualidad', '260003', 100.0, NULL, 'Efectivo');
INSERT OR IGNORE INTO movimiento_caja (id, fecha, sede_id, tipo, concepto, detalle, monto, origen, medio_pago) VALUES (4, '2026-11-28', 'SED-CSJ', 'I', 'Pago de campo', 'Luis Vega (260001)', 5.0, 'campo|2026-11-28|260001|HOR-0001', 'Efectivo');
INSERT OR IGNORE INTO movimiento_caja (id, fecha, sede_id, tipo, concepto, detalle, monto, origen, medio_pago) VALUES (5, '2026-12-01', 'SED-CSJ', 'I', 'Venta POS', 'B001-000001 · Público General', 30.0, 'pos|B001-000001', 'Yape / Plin');
INSERT OR IGNORE INTO movimiento_caja (id, fecha, sede_id, tipo, concepto, detalle, monto, origen, medio_pago) VALUES (6, '2026-12-01', 'SED-CSJ', 'I', 'Venta POS', 'B001-000002 · Público General', 90.0, 'pos|B001-000002', 'Efectivo');
INSERT OR IGNORE INTO movimiento_caja (id, fecha, sede_id, tipo, concepto, detalle, monto, origen, medio_pago) VALUES (7, '2026-12-05', 'SED-CSJ', 'I', 'Venta POS', 'B001-000003 · Público General', 15.0, 'pos|B001-000003', 'Yape / Plin');

-- producto (11 registros)
INSERT OR IGNORE INTO producto (id, codigo, nombre, categoria, precio_venta, costo_unitario, stock, imagen, activo) VALUES (1, 'UNI-001', 'Camiseta Deportiva', 'Uniformes', 45.0, 22.0, 40, '', 1);
INSERT OR IGNORE INTO producto (id, codigo, nombre, categoria, precio_venta, costo_unitario, stock, imagen, activo) VALUES (2, 'UNI-002', 'Short Deportivo', 'Uniformes', 30.0, 15.0, 39, '', 1);
INSERT OR IGNORE INTO producto (id, codigo, nombre, categoria, precio_venta, costo_unitario, stock, imagen, activo) VALUES (3, 'UNI-003', 'Kit Completo CDTM', 'Uniformes', 90.0, 45.0, 29, '', 1);
INSERT OR IGNORE INTO producto (id, codigo, nombre, categoria, precio_venta, costo_unitario, stock, imagen, activo) VALUES (4, 'UNI-004', 'Medias Deportivas', 'Uniformes', 15.0, 7.0, 49, '', 1);
INSERT OR IGNORE INTO producto (id, codigo, nombre, categoria, precio_venta, costo_unitario, stock, imagen, activo) VALUES (5, 'IMP-001', 'Pelota de Fútbol', 'Implementos deportivos', 80.0, 45.0, 20, '', 1);
INSERT OR IGNORE INTO producto (id, codigo, nombre, categoria, precio_venta, costo_unitario, stock, imagen, activo) VALUES (6, 'IMP-002', 'Tomatodo Deportivo', 'Implementos deportivos', 25.0, 12.0, 35, '', 1);
INSERT OR IGNORE INTO producto (id, codigo, nombre, categoria, precio_venta, costo_unitario, stock, imagen, activo) VALUES (7, 'IMP-003', 'Canilleras Juveniles', 'Implementos deportivos', 35.0, 18.0, 25, '', 1);
INSERT OR IGNORE INTO producto (id, codigo, nombre, categoria, precio_venta, costo_unitario, stock, imagen, activo) VALUES (8, 'BEB-001', 'Gaseosa / Rehidratante', 'Bebidas', 5.0, 2.5, 60, '', 1);
INSERT OR IGNORE INTO producto (id, codigo, nombre, categoria, precio_venta, costo_unitario, stock, imagen, activo) VALUES (9, 'BEB-002', 'Agua Mineral 600ml', 'Bebidas', 3.0, 1.2, 80, '', 1);
INSERT OR IGNORE INTO producto (id, codigo, nombre, categoria, precio_venta, costo_unitario, stock, imagen, activo) VALUES (10, 'SRV-001', 'Alquiler de Campo (1h)', 'Servicios', 60.0, 0.0, 999, '', 1);
INSERT OR IGNORE INTO producto (id, codigo, nombre, categoria, precio_venta, costo_unitario, stock, imagen, activo) VALUES (11, 'SRV-002', 'Evaluación Física', 'Servicios', 40.0, 0.0, 999, '', 1);

-- venta (3 registros)
INSERT OR IGNORE INTO venta (id, serie_comprobante, numero_comprobante, fecha_hora, sede_id, cajero, cliente_nombre, cliente_doc, medio_pago, subtotal, descuento, total, monto_recibido, vuelto, estado) VALUES (1, 'B001', '000001', '2026-12-01T16:22:39.739583400', 'SED-CSJ', 'admin@cdmt.com', 'Público General', '', 'Yape / Plin', 30.0, 0.0, 30.0, 30.0, 0.0, 'Registrada');
INSERT OR IGNORE INTO venta (id, serie_comprobante, numero_comprobante, fecha_hora, sede_id, cajero, cliente_nombre, cliente_doc, medio_pago, subtotal, descuento, total, monto_recibido, vuelto, estado) VALUES (2, 'B001', '000002', '2026-12-01T16:23:00.608662800', 'SED-CSJ', 'admin@cdmt.com', 'Público General', '', 'Efectivo', 90.0, 0.0, 90.0, 90.0, 0.0, 'Registrada');
INSERT OR IGNORE INTO venta (id, serie_comprobante, numero_comprobante, fecha_hora, sede_id, cajero, cliente_nombre, cliente_doc, medio_pago, subtotal, descuento, total, monto_recibido, vuelto, estado) VALUES (3, 'B001', '000003', '2026-12-05T19:35:18.698491200', 'SED-CSJ', 'admin@cdmt.com', 'Público General', '', 'Yape / Plin', 15.0, 0.0, 15.0, 15.0, 0.0, 'Registrada');

-- venta_detalle (3 registros)
INSERT OR IGNORE INTO venta_detalle (id, venta_id, producto_id, producto_nombre, cantidad, precio_unitario, costo_unitario, subtotal) VALUES (1, 1, 2, 'Short Deportivo', 1, 30.0, 15.0, 30.0);
INSERT OR IGNORE INTO venta_detalle (id, venta_id, producto_id, producto_nombre, cantidad, precio_unitario, costo_unitario, subtotal) VALUES (2, 2, 3, 'Kit Completo CDTM', 1, 90.0, 45.0, 90.0);
INSERT OR IGNORE INTO venta_detalle (id, venta_id, producto_id, producto_nombre, cantidad, precio_unitario, costo_unitario, subtotal) VALUES (3, 3, 4, 'Medias Deportivas', 1, 15.0, 7.0, 15.0);

-- auditoria_eventos (4 registros) - bitacora de ejemplo para el modulo Auditoria
-- (sesiones_activas queda vacia a proposito: la llenan los latidos de cada PC conectada)
INSERT OR IGNORE INTO auditoria_eventos (op_id, fecha_hora, usuario_email, rol, nombre_pc, sede, modulo, accion, detalle) VALUES ('seed-0001', '2026-12-01 16:20:05', 'admin@cdmt.com', 'ADMIN', 'PC-DEMO-01', '-', 'Sesión', 'Inicio de sesión', 'Ingreso al sistema');
INSERT OR IGNORE INTO auditoria_eventos (op_id, fecha_hora, usuario_email, rol, nombre_pc, sede, modulo, accion, detalle) VALUES ('seed-0002', '2026-12-01 16:22:39', 'admin@cdmt.com', 'ADMIN', 'PC-DEMO-01', 'SED-CSJ', 'Ventas', 'Venta emitida', 'B001-000001 · S/ 30.00 · Yape / Plin');
INSERT OR IGNORE INTO auditoria_eventos (op_id, fecha_hora, usuario_email, rol, nombre_pc, sede, modulo, accion, detalle) VALUES ('seed-0003', '2026-12-05 19:35:18', 'recepcion@cdmt.com', 'RECEPCION', 'PC-DEMO-02', 'SED-CSJ', 'Ventas', 'Venta emitida', 'B001-000003 · S/ 15.00 · Yape / Plin');
INSERT OR IGNORE INTO auditoria_eventos (op_id, fecha_hora, usuario_email, rol, nombre_pc, sede, modulo, accion, detalle) VALUES ('seed-0004', '2026-12-05 19:40:00', 'recepcion@cdmt.com', 'RECEPCION', 'PC-DEMO-02', '-', 'Sesión', 'Cierre de sesión', 'Salida del sistema');

COMMIT;
