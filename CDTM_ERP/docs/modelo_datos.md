# Modelo de datos (SQLite)

Generado a partir de `database/schema.sql`. Motor: SQLite 3 (driver `sqlite-jdbc` 3.46.1.0). Las claves foráneas se activan con `PRAGMA foreign_keys = ON` en cada conexión (`ConexionDB`).

| Tabla | Registros de prueba | Clave primaria | Claves foráneas |
|---|---|---|---|
| `alumno` | 3 | `id` | `horario_id` → `horario.id`<br>`sede_id` → `sede.id`<br>`deporte_id` → `deporte.id` |
| `alumno_sede_habilitada` | 0 | `alumno_id, sede_id` | `sede_id` → `sede.id`<br>`alumno_id` → `alumno.id` |
| `asistencia` | 2 | `fecha, tipo, ref, horario_id` | `horario_id` → `horario.id` |
| `centro_costo` | 5 | `id` | — |
| `certificacion_personal` | 2 | `id` | `personal_id` → `personal.id` |
| `configuracion` | 1 | `clave` | — |
| `contrato_alquiler` | 5 | `id` | `sede_id` → `sede.id` |
| `cuota_pension` | 0 | `id` | `alumno_id` → `alumno.id` |
| `deporte` | 2 | `id` | — |
| `horario` | 3 | `id` | `deporte_id` → `deporte.id`<br>`sede_id` → `sede.id` |
| `horario_profesor` | 3 | `horario_id, personal_id` | `personal_id` → `personal.id`<br>`horario_id` → `horario.id` |
| `kit_venta` | 0 | `id` | `sede_id` → `sede.id`<br>`alumno_id` → `alumno.id` |
| `movimiento_caja` | 7 | `id` | `sede_id` → `sede.id` |
| `personal` | 3 | `id` | — |
| `producto` | 11 | `id` | — |
| `sede` | 5 | `id` | — |
| `venta` | 3 | `id` | `sede_id` → `sede.id` |
| `venta_detalle` | 3 | `id` | `producto_id` → `producto.id`<br>`venta_id` → `venta.id` |

## Columnas por tabla

### `alumno`

| Columna | Tipo | Obligatoria | Valor por defecto |
|---|---|---|---|
| `id` | TEXT | sí | — |
| `nombres` | TEXT | sí | — |
| `apellidos` | TEXT | sí | — |
| `dni` | TEXT | no | — |
| `sexo` | TEXT | sí | — |
| `fecha_nacimiento` | TEXT | sí | — |
| `deporte_id` | TEXT | sí | — |
| `sede_id` | TEXT | sí | — |
| `horario_id` | TEXT | no | — |
| `foto` | TEXT | sí | `''` |
| `seguro` | TEXT | sí | `''` |
| `apoderado` | TEXT | sí | `''` |
| `celular` | TEXT | sí | `''` |
| `correo` | TEXT | sí | `''` |
| `condicion` | TEXT | sí | `'Ninguna'` |
| `modalidad` | TEXT | sí | `'Formativo'` |
| `estado` | TEXT | sí | `'Activo'` |
| `costo_matricula` | REAL | sí | `0` |
| `costo_mensualidad` | REAL | sí | `0` |
| `meses` | INTEGER | sí | `1` |
| `monto_pagado` | REAL | sí | `0` |
| `fecha_registro` | TEXT | sí | — |
| `contacto_emergencia_nombre` | TEXT | sí | `''` |
| `contacto_emergencia_tel` | TEXT | sí | `''` |
| `consentimiento_datos` | INTEGER | sí | `0` |
| `apoderado_dni` | TEXT | sí | `''` |
| `apoderado_parentesco` | TEXT | sí | `''` |
| `metodo_pago` | TEXT | sí | `'Efectivo'` |

### `alumno_sede_habilitada`

| Columna | Tipo | Obligatoria | Valor por defecto |
|---|---|---|---|
| `alumno_id` | TEXT | sí | — |
| `sede_id` | TEXT | sí | — |

### `asistencia`

| Columna | Tipo | Obligatoria | Valor por defecto |
|---|---|---|---|
| `fecha` | TEXT | sí | — |
| `tipo` | TEXT | sí | — |
| `ref` | TEXT | sí | — |
| `horario_id` | TEXT | sí | — |
| `asistio` | INTEGER | no | — |
| `pago_campo` | INTEGER | no | — |
| `estado` | TEXT | sí | `''` |
| `hora_entrada` | TEXT | sí | `''` |
| `hora_salida` | TEXT | sí | `''` |
| `minutos_trabajados` | INTEGER | sí | `0` |
| `observaciones` | TEXT | sí | `''` |

### `centro_costo`

| Columna | Tipo | Obligatoria | Valor por defecto |
|---|---|---|---|
| `id` | TEXT | sí | — |
| `nombre` | TEXT | sí | — |
| `descripcion` | TEXT | sí | `''` |
| `activo` | INTEGER | sí | `1` |

### `certificacion_personal`

| Columna | Tipo | Obligatoria | Valor por defecto |
|---|---|---|---|
| `id` | INTEGER | sí | — |
| `personal_id` | TEXT | sí | — |
| `nombre` | TEXT | sí | — |
| `entidad` | TEXT | sí | `''` |
| `fecha_vencimiento` | TEXT | no | — |
| `estado` | TEXT | sí | `'Vigente'` |

### `configuracion`

| Columna | Tipo | Obligatoria | Valor por defecto |
|---|---|---|---|
| `clave` | TEXT | sí | — |
| `valor` | TEXT | sí | — |

### `contrato_alquiler`

| Columna | Tipo | Obligatoria | Valor por defecto |
|---|---|---|---|
| `id` | INTEGER | sí | — |
| `sede_id` | TEXT | sí | — |
| `fecha_inicio` | TEXT | sí | — |
| `fecha_fin` | TEXT | sí | — |
| `monto_mensual` | REAL | sí | `0` |
| `arrendador` | TEXT | sí | `''` |
| `observaciones` | TEXT | sí | `''` |
| `rescindido` | INTEGER | sí | `0` |

### `cuota_pension`

| Columna | Tipo | Obligatoria | Valor por defecto |
|---|---|---|---|
| `id` | INTEGER | sí | — |
| `alumno_id` | TEXT | sí | — |
| `numero_cuota` | INTEGER | sí | — |
| `fecha_vencimiento` | TEXT | sí | — |
| `monto` | REAL | sí | `0` |
| `estado` | TEXT | sí | `'Pendiente'` |
| `fecha_pago` | TEXT | no | — |
| `medio_pago` | TEXT | sí | `''` |

### `deporte`

| Columna | Tipo | Obligatoria | Valor por defecto |
|---|---|---|---|
| `id` | TEXT | sí | — |
| `nombre` | TEXT | sí | — |

### `horario`

| Columna | Tipo | Obligatoria | Valor por defecto |
|---|---|---|---|
| `id` | TEXT | sí | — |
| `sede_id` | TEXT | sí | — |
| `deporte_id` | TEXT | sí | — |
| `categoria` | INTEGER | sí | — |
| `hora_inicio` | TEXT | sí | — |
| `hora_fin` | TEXT | sí | — |
| `dias_semana` | TEXT | sí | `'Lun - Mié - Vie'` |
| `cupo_maximo` | INTEGER | sí | `15` |

### `horario_profesor`

| Columna | Tipo | Obligatoria | Valor por defecto |
|---|---|---|---|
| `horario_id` | TEXT | sí | — |
| `personal_id` | TEXT | sí | — |

### `kit_venta`

| Columna | Tipo | Obligatoria | Valor por defecto |
|---|---|---|---|
| `id` | INTEGER | sí | — |
| `codigo` | TEXT | sí | — |
| `alumno_id` | TEXT | sí | — |
| `alumno_nombre` | TEXT | sí | — |
| `sede_id` | TEXT | sí | — |
| `prenda` | TEXT | sí | — |
| `talla` | TEXT | sí | — |
| `nombre_camiseta` | TEXT | sí | `''` |
| `numero` | TEXT | sí | `''` |
| `fecha_pedido` | TEXT | sí | — |
| `fecha_entrega` | TEXT | no | — |
| `precio_publico` | REAL | sí | `0` |
| `costo_confeccion` | REAL | sí | `0` |

### `movimiento_caja`

| Columna | Tipo | Obligatoria | Valor por defecto |
|---|---|---|---|
| `id` | INTEGER | sí | — |
| `fecha` | TEXT | sí | — |
| `sede_id` | TEXT | sí | — |
| `tipo` | TEXT | sí | — |
| `concepto` | TEXT | sí | — |
| `detalle` | TEXT | sí | `''` |
| `monto` | REAL | sí | — |
| `origen` | TEXT | no | — |
| `medio_pago` | TEXT | sí | `'Efectivo'` |

### `personal`

| Columna | Tipo | Obligatoria | Valor por defecto |
|---|---|---|---|
| `id` | TEXT | sí | — |
| `nombre` | TEXT | sí | — |
| `dni` | TEXT | no | — |
| `telefono` | TEXT | sí | `''` |
| `especialidad` | TEXT | sí | `''` |
| `rol` | TEXT | sí | — |
| `precio_hora` | REAL | sí | `0` |
| `activo` | INTEGER | sí | `1` |
| `usuario` | TEXT | no | — |
| `clave_hash` | TEXT | sí | `''` |
| `foto` | TEXT | sí | `''` |
| `correo` | TEXT | sí | `''` |
| `tipo_contrato` | TEXT | sí | `'Planilla'` |
| `fecha_inicio` | TEXT | no | — |
| `fecha_fin` | TEXT | no | — |
| `sueldo_fijo` | REAL | sí | `0` |
| `jornada` | TEXT | sí | `'Tiempo completo'` |
| `permite_multisede` | INTEGER | sí | `0` |

### `producto`

| Columna | Tipo | Obligatoria | Valor por defecto |
|---|---|---|---|
| `id` | INTEGER | sí | — |
| `codigo` | TEXT | sí | — |
| `nombre` | TEXT | sí | — |
| `categoria` | TEXT | sí | — |
| `precio_venta` | REAL | sí | `0` |
| `costo_unitario` | REAL | sí | `0` |
| `stock` | INTEGER | sí | `0` |
| `imagen` | TEXT | sí | `''` |
| `activo` | INTEGER | sí | `1` |

### `sede`

| Columna | Tipo | Obligatoria | Valor por defecto |
|---|---|---|---|
| `id` | TEXT | sí | — |
| `nombre` | TEXT | sí | — |
| `direccion` | TEXT | sí | `''` |
| `contacto` | TEXT | sí | `''` |
| `tipo_alquiler` | TEXT | sí | — |
| `costo_mensual` | REAL | sí | `0` |
| `centro_costo_id` | TEXT | sí | `''` |
| `activa` | INTEGER | sí | `1` |

### `venta`

| Columna | Tipo | Obligatoria | Valor por defecto |
|---|---|---|---|
| `id` | INTEGER | sí | — |
| `serie_comprobante` | TEXT | sí | `'B001'` |
| `numero_comprobante` | TEXT | sí | — |
| `fecha_hora` | TEXT | sí | — |
| `sede_id` | TEXT | sí | — |
| `cajero` | TEXT | sí | `''` |
| `cliente_nombre` | TEXT | sí | `'Público General'` |
| `cliente_doc` | TEXT | sí | `''` |
| `medio_pago` | TEXT | sí | `'Efectivo'` |
| `subtotal` | REAL | sí | `0` |
| `descuento` | REAL | sí | `0` |
| `total` | REAL | sí | `0` |
| `monto_recibido` | REAL | sí | `0` |
| `vuelto` | REAL | sí | `0` |
| `estado` | TEXT | sí | `'Registrada'` |

### `venta_detalle`

| Columna | Tipo | Obligatoria | Valor por defecto |
|---|---|---|---|
| `id` | INTEGER | sí | — |
| `venta_id` | INTEGER | sí | — |
| `producto_id` | INTEGER | no | — |
| `producto_nombre` | TEXT | sí | — |
| `cantidad` | INTEGER | sí | — |
| `precio_unitario` | REAL | sí | `0` |
| `costo_unitario` | REAL | sí | `0` |
| `subtotal` | REAL | sí | `0` |

## Restricciones principales

- `CHECK` en campos de estado/tipo (por ejemplo `personal.rol IN ('ADM','REC','ENT')`, `venta.estado IN ('Registrada','Anulada')`).
- `CHECK` de no negatividad en montos, costos y stock.
- `UNIQUE` en `personal.dni`, `alumno.dni`, `producto.codigo` y `(venta.serie_comprobante, venta.numero_comprobante)`.
- Borrado: `CASCADE` en detalles dependientes (cuotas, certificaciones, contratos de alquiler, detalle de venta); `RESTRICT` en catálogos referenciados (sede, deporte).
