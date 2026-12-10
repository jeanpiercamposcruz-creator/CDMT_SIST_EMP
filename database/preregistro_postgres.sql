-- ---------------------------------------------------------------------------
-- NUEVO 8: pre-registro de alumnos por QR / enlace web (tabla TEMPORAL).
-- Nunca toca la tabla alumno: recepcion la "acepta" y la pasa a Matricula.
-- El formulario web publico (rol anon) solo puede INSERTAR via la funcion
-- public.preregistro_enviar (valida longitudes y no vacios); el ERP (cdtm_app) lee/actualiza/borra.
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS cdtm.preregistro_solicitudes (
    id                SERIAL PRIMARY KEY,
    codigo_solicitud  TEXT NOT NULL UNIQUE,
    modalidad         TEXT NOT NULL CHECK (modalidad IN ('Presencial', 'Virtual')),
    nombres           TEXT NOT NULL CHECK (length(btrim(nombres)) BETWEEN 1 AND 60),
    apellidos         TEXT NOT NULL CHECK (length(btrim(apellidos)) BETWEEN 1 AND 60),
    dni               TEXT NOT NULL DEFAULT '' CHECK (dni = '' OR dni ~ '^[0-9]{8}$'),
    sexo              TEXT NOT NULL DEFAULT '' CHECK (sexo IN ('', 'M', 'F')),
    fecha_nacimiento  TEXT NOT NULL DEFAULT '',          -- 'dd/MM/yyyy' o vacio
    deporte_id        TEXT NOT NULL DEFAULT '',
    sede_id           TEXT NOT NULL DEFAULT '',
    apoderado         TEXT NOT NULL DEFAULT '' CHECK (length(apoderado) <= 80),
    celular           TEXT NOT NULL DEFAULT '' CHECK (celular = '' OR celular ~ '^9[0-9]{8}$'),
    correo            TEXT NOT NULL DEFAULT '' CHECK (length(correo) <= 70),
    seguro            TEXT NOT NULL DEFAULT '' CHECK (length(seguro) <= 50),
    observaciones     TEXT NOT NULL DEFAULT '' CHECK (length(observaciones) <= 300),
    requiere_ayuda    BOOLEAN NOT NULL DEFAULT FALSE,
    intentos_fallidos INTEGER NOT NULL DEFAULT 0 CHECK (intentos_fallidos BETWEEN 0 AND 99),
    estado            TEXT NOT NULL DEFAULT 'Pendiente' CHECK (estado IN ('Pendiente', 'Atendido', 'Expirado')),
    creado_en         TEXT NOT NULL DEFAULT to_char(now() AT TIME ZONE 'America/Lima', 'DD/MM/YYYY HH24:MI:SS')
);
-- Campos de las 3 pestanas de Matricula (v2 del formulario por pasos).
ALTER TABLE cdtm.preregistro_solicitudes
    ADD COLUMN IF NOT EXISTS celular_alumno              TEXT NOT NULL DEFAULT '' CHECK (celular_alumno = '' OR celular_alumno ~ '^9[0-9]{8}$'),
    ADD COLUMN IF NOT EXISTS contacto_emergencia_nombre  TEXT NOT NULL DEFAULT '' CHECK (length(contacto_emergencia_nombre) <= 60),
    ADD COLUMN IF NOT EXISTS contacto_emergencia_telefono TEXT NOT NULL DEFAULT '' CHECK (contacto_emergencia_telefono = '' OR contacto_emergencia_telefono ~ '^9[0-9]{8}$'),
    ADD COLUMN IF NOT EXISTS foto_base64                 TEXT NOT NULL DEFAULT '' CHECK (length(foto_base64) <= 300000),
    ADD COLUMN IF NOT EXISTS consentimiento_datos        BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS dni_apoderado               TEXT NOT NULL DEFAULT '' CHECK (dni_apoderado = '' OR dni_apoderado ~ '^[0-9]{8}$'),
    ADD COLUMN IF NOT EXISTS parentesco                  TEXT NOT NULL DEFAULT '' CHECK (length(parentesco) <= 30),
    ADD COLUMN IF NOT EXISTS horario_id                  TEXT NOT NULL DEFAULT '' CHECK (length(horario_id) <= 10),
    ADD COLUMN IF NOT EXISTS sedes_habilitadas           TEXT NOT NULL DEFAULT '' CHECK (length(sedes_habilitadas) <= 200),
    ADD COLUMN IF NOT EXISTS modalidad_formativa         TEXT NOT NULL DEFAULT '' CHECK (modalidad_formativa IN ('', 'Formativo', 'Competitivo')),
    ADD COLUMN IF NOT EXISTS plan_meses                  INTEGER NOT NULL DEFAULT 0 CHECK (plan_meses IN (0, 1, 2, 3, 6));
CREATE INDEX IF NOT EXISTS idx_prereg_estado ON cdtm.preregistro_solicitudes (estado, modalidad, id);

ALTER TABLE cdtm.preregistro_solicitudes ENABLE ROW LEVEL SECURITY;
DROP POLICY IF EXISTS prereg_insert_anon ON cdtm.preregistro_solicitudes;
CREATE POLICY prereg_insert_anon ON cdtm.preregistro_solicitudes FOR INSERT TO anon
    WITH CHECK (estado = 'Pendiente' AND length(btrim(nombres)) > 0 AND length(btrim(apellidos)) > 0);
DROP POLICY IF EXISTS prereg_erp_todo ON cdtm.preregistro_solicitudes;
CREATE POLICY prereg_erp_todo ON cdtm.preregistro_solicitudes FOR ALL TO cdtm_app USING (true) WITH CHECK (true);
GRANT SELECT, INSERT, UPDATE, DELETE ON cdtm.preregistro_solicitudes TO cdtm_app;
GRANT USAGE, SELECT ON SEQUENCE cdtm.preregistro_solicitudes_id_seq TO cdtm_app;

-- true si los digitos son todos iguales o una escalera (12345678 / 87654321).
CREATE OR REPLACE FUNCTION cdtm.preregistro_digitos_triviales(d TEXT) RETURNS BOOLEAN
LANGUAGE sql IMMUTABLE AS $$
    SELECT d ~ '^(\d)\1*$' OR position(d IN '0123456789') > 0 OR position(d IN '9876543210') > 0
$$;

-- Celular real: 9 + 8 digitos, sin escaleras ni repeticiones.
CREATE OR REPLACE FUNCTION cdtm.preregistro_celular_valido(v TEXT) RETURNS BOOLEAN
LANGUAGE sql IMMUTABLE AS $$
    SELECT v ~ '^9\d{8}$' AND NOT cdtm.preregistro_digitos_triviales(v)
       AND NOT cdtm.preregistro_digitos_triviales(substr(v, 2))
       AND (SELECT count(DISTINCT c) FROM regexp_split_to_table(v, '') c) >= 3
$$;

-- Nombre real: solo letras, sin letra repetida 3 veces, sin palabras de prueba y con un minimo de palabras.
CREATE OR REPLACE FUNCTION cdtm.preregistro_nombre_valido(v TEXT, min_palabras INTEGER) RETURNS BOOLEAN
LANGUAGE sql IMMUTABLE AS $$
    SELECT v ~ '^[[:alpha:] ''\-]+$' AND v !~* '([[:alpha:]])\1\1'
       AND v !~* '(^|\s)(test|prueba|asdf|qwer|nombre|apellido|alumno|padre)(\s|$)'
       AND array_length(regexp_split_to_array(btrim(v), '\s+'), 1) >= min_palabras
$$;

-- Punto de entrada del formulario web (POST /rest/v1/rpc/preregistro_enviar con la clave publica).
-- Mismas reglas que web-preregistro/index.html y PreRegistroService.java.
DROP FUNCTION IF EXISTS public.preregistro_enviar(TEXT, TEXT, TEXT, TEXT, TEXT, TEXT, TEXT, TEXT, TEXT, TEXT, TEXT,
    TEXT, TEXT, TEXT, BOOLEAN, INTEGER);
CREATE OR REPLACE FUNCTION public.preregistro_enviar(
    p_codigo TEXT, p_modalidad TEXT, p_nombres TEXT, p_apellidos TEXT, p_dni TEXT, p_sexo TEXT,
    p_fecha_nacimiento TEXT, p_deporte_id TEXT, p_sede_id TEXT, p_apoderado TEXT, p_celular TEXT,
    p_correo TEXT, p_seguro TEXT, p_observaciones TEXT, p_requiere_ayuda BOOLEAN, p_intentos INTEGER,
    p_celular_alumno TEXT DEFAULT '', p_emergencia_nombre TEXT DEFAULT '', p_emergencia_telefono TEXT DEFAULT '',
    p_foto_base64 TEXT DEFAULT '', p_consentimiento BOOLEAN DEFAULT FALSE, p_dni_apoderado TEXT DEFAULT '',
    p_parentesco TEXT DEFAULT '', p_horario_id TEXT DEFAULT '', p_sedes_habilitadas TEXT DEFAULT '',
    p_modalidad_formativa TEXT DEFAULT '', p_plan_meses INTEGER DEFAULT 0)
RETURNS TEXT LANGUAGE plpgsql SECURITY DEFINER SET search_path = cdtm, public AS $$
DECLARE
    v_ayuda BOOLEAN := coalesce(p_requiere_ayuda, false);
    v_nom TEXT := regexp_replace(btrim(coalesce(p_nombres, '')), '\s+', ' ', 'g');
    v_ape TEXT := regexp_replace(btrim(coalesce(p_apellidos, '')), '\s+', ' ', 'g');
    v_apo TEXT := regexp_replace(btrim(coalesce(p_apoderado, '')), '\s+', ' ', 'g');
    v_dni TEXT := coalesce(btrim(p_dni), '');
    v_cel TEXT := regexp_replace(coalesce(p_celular, ''), '\D', '', 'g');
    v_cor TEXT := lower(btrim(coalesce(p_correo, '')));
    v_seg TEXT := btrim(coalesce(p_seguro, ''));
    v_fec TEXT := btrim(coalesce(p_fecha_nacimiento, ''));
    v_cea TEXT := regexp_replace(coalesce(p_celular_alumno, ''), '\D', '', 'g');
    v_emn TEXT := regexp_replace(btrim(coalesce(p_emergencia_nombre, '')), '\s+', ' ', 'g');
    v_emt TEXT := regexp_replace(coalesce(p_emergencia_telefono, ''), '\D', '', 'g');
    v_fot TEXT := coalesce(p_foto_base64, '');
    v_dap TEXT := coalesce(btrim(p_dni_apoderado), '');
    v_par TEXT := btrim(coalesce(p_parentesco, ''));
    v_hor TEXT := btrim(coalesce(p_horario_id, ''));
    v_shb TEXT := regexp_replace(coalesce(p_sedes_habilitadas, ''), '\s', '', 'g');
    v_mfo TEXT := btrim(coalesce(p_modalidad_formativa, ''));
    v_dom TEXT;
    v_nac DATE;
    v_anio INTEGER := extract(year FROM current_date)::int;
BEGIN
    IF coalesce(btrim(p_codigo), '') !~ '^PR-[A-Z0-9]{6,12}$' THEN
        RAISE EXCEPTION 'codigo invalido';
    END IF;
    -- Obligatorios salvo en la alerta de ayuda, que puede llegar incompleta (vacio = falta, nunca basura).
    IF NOT v_ayuda AND (v_nom = '' OR v_ape = '' OR v_apo = '' OR v_cel = ''
            OR coalesce(p_deporte_id, '') = '' OR coalesce(p_sede_id, '') = '') THEN
        RAISE EXCEPTION 'faltan datos obligatorios';
    END IF;
    IF v_nom <> '' AND NOT cdtm.preregistro_nombre_valido(v_nom, 1) THEN RAISE EXCEPTION 'nombres no validos'; END IF;
    IF v_ape <> '' AND NOT cdtm.preregistro_nombre_valido(v_ape, 2) THEN RAISE EXCEPTION 'apellidos no validos'; END IF;
    IF v_apo <> '' AND NOT cdtm.preregistro_nombre_valido(v_apo, 2) THEN RAISE EXCEPTION 'apoderado no valido'; END IF;
    IF v_dni <> '' AND (v_dni !~ '^\d{8}$' OR v_dni LIKE '00%' OR cdtm.preregistro_digitos_triviales(v_dni)) THEN
        RAISE EXCEPTION 'DNI no valido. Ingrese los 8 digitos reales del documento';
    END IF;
    IF (v_cel <> '' AND NOT cdtm.preregistro_celular_valido(v_cel))
            OR (v_cea <> '' AND NOT cdtm.preregistro_celular_valido(v_cea))
            OR (v_emt <> '' AND NOT cdtm.preregistro_celular_valido(v_emt)) THEN
        RAISE EXCEPTION 'Ingrese un numero de celular real de 9 digitos';
    END IF;
    IF v_dap <> '' AND (v_dap !~ '^\d{8}$' OR v_dap LIKE '00%' OR cdtm.preregistro_digitos_triviales(v_dap)) THEN
        RAISE EXCEPTION 'DNI del apoderado no valido. Ingrese los 8 digitos reales del documento';
    END IF;
    IF v_emn <> '' AND (length(v_emn) > 60 OR NOT cdtm.preregistro_nombre_valido(v_emn, 1)) THEN
        RAISE EXCEPTION 'contacto de emergencia no valido';
    END IF;
    IF v_fot <> '' AND (v_fot !~ '^data:image/jpeg;base64,[A-Za-z0-9+/=]+$' OR length(v_fot) > 300000) THEN
        RAISE EXCEPTION 'foto no valida';
    END IF;
    IF v_par NOT IN ('', 'Madre', 'Padre', 'Tutor legal', 'Abuelo / Abuela', 'Otro') THEN RAISE EXCEPTION 'parentesco no valido'; END IF;
    IF v_mfo NOT IN ('', 'Formativo', 'Competitivo') THEN RAISE EXCEPTION 'modalidad formativa no valida'; END IF;
    IF coalesce(p_plan_meses, 0) NOT IN (0, 1, 2, 3, 6) THEN RAISE EXCEPTION 'plan no valido'; END IF;
    IF v_hor <> '' AND NOT EXISTS (SELECT 1 FROM cdtm.horario h WHERE h.id = v_hor
            AND (coalesce(p_sede_id, '') = '' OR h.sede_id = p_sede_id)
            AND (coalesce(p_deporte_id, '') = '' OR h.deporte_id = p_deporte_id)) THEN
        RAISE EXCEPTION 'horario no valido';
    END IF;
    IF v_shb <> '' AND (length(v_shb) > 200 OR EXISTS (SELECT 1 FROM unnest(string_to_array(v_shb, ',')) x
            WHERE x NOT IN (SELECT id FROM cdtm.sede))) THEN
        RAISE EXCEPTION 'sedes habilitadas no validas';
    END IF;
    IF v_cor <> '' THEN
        v_dom := substring(v_cor FROM '@([a-z0-9\-]+)\.');
        IF v_cor !~ '^[a-z0-9._%+\-]+@[a-z0-9\-]+(\.[a-z]{2,})+$' OR length(v_dom) < 2 OR v_dom ~ '^(.)\1*$'
                OR v_dom ~ '^\d+$' OR v_dom IN ('cmt', 'test', 'ejemplo', 'example', 'correo', 'mail', 'prueba') THEN
            RAISE EXCEPTION 'Ingrese un correo con un dominio valido (ej. nombre@gmail.com)';
        END IF;
    END IF;
    IF v_fec <> '' THEN
        IF v_fec !~ '^\d{2}/\d{2}/\d{4}$' THEN RAISE EXCEPTION 'fecha de nacimiento no valida'; END IF;
        BEGIN
            v_nac := make_date(substr(v_fec, 7, 4)::int, substr(v_fec, 4, 2)::int, substr(v_fec, 1, 2)::int);
        EXCEPTION WHEN others THEN
            RAISE EXCEPTION 'fecha de nacimiento no valida';
        END;
        IF extract(year FROM v_nac) NOT BETWEEN v_anio - 17 AND v_anio - 5 THEN
            RAISE EXCEPTION 'Edad fuera de rango: solo se aceptan alumnos de 5 a 17 anos (categorias % a %)', v_anio - 17, v_anio - 5;
        END IF;
    END IF;
    IF v_seg <> '' AND v_seg NOT IN ('Sin seguro', 'SIS', 'EsSalud', 'Rimac Seguros', 'Pacifico Seguros', 'Mapfre',
            'La Positiva', 'Sanitas', 'Otro')
            AND NOT (v_seg ~ '^Otro: [[:alpha:] ]{3,40}$' AND v_seg !~* '([[:alpha:]])\1\1') THEN
        RAISE EXCEPTION 'seguro no valido';
    END IF;
    IF v_ayuda AND v_nom = '' THEN v_nom := '(sin nombre)'; END IF;
    IF v_ayuda AND v_ape = '' THEN v_ape := '(pendiente)'; END IF;
    -- shortcut: antispam basico por celular (max 5 pendientes); para trafico real usar rate limit en Edge Function.
    IF (SELECT count(*) FROM cdtm.preregistro_solicitudes
        WHERE celular = v_cel AND estado = 'Pendiente') >= 5 THEN
        RAISE EXCEPTION 'demasiadas solicitudes';
    END IF;
    INSERT INTO cdtm.preregistro_solicitudes (codigo_solicitud, modalidad, nombres, apellidos, dni, sexo,
        fecha_nacimiento, deporte_id, sede_id, apoderado, celular, correo, seguro, observaciones,
        requiere_ayuda, intentos_fallidos, celular_alumno, contacto_emergencia_nombre, contacto_emergencia_telefono,
        foto_base64, consentimiento_datos, dni_apoderado, parentesco, horario_id, sedes_habilitadas,
        modalidad_formativa, plan_meses)
    VALUES (btrim(p_codigo), p_modalidad, v_nom, v_ape, v_dni, coalesce(p_sexo, ''), v_fec,
        left(coalesce(p_deporte_id, ''), 10), left(coalesce(p_sede_id, ''), 10), v_apo,
        v_cel, v_cor, v_seg, left(btrim(coalesce(p_observaciones, '')), 300), v_ayuda,
        least(greatest(coalesce(p_intentos, 0), 0), 99), v_cea, v_emn, v_emt, v_fot, coalesce(p_consentimiento, false),
        v_dap, v_par, v_hor, v_shb, v_mfo, coalesce(p_plan_meses, 0))
    ON CONFLICT (codigo_solicitud) DO UPDATE SET   -- reenvio de la misma solicitud (p.ej. alerta de ayuda)
        modalidad = EXCLUDED.modalidad, nombres = EXCLUDED.nombres, apellidos = EXCLUDED.apellidos,
        dni = EXCLUDED.dni, sexo = EXCLUDED.sexo, fecha_nacimiento = EXCLUDED.fecha_nacimiento,
        deporte_id = EXCLUDED.deporte_id, sede_id = EXCLUDED.sede_id, apoderado = EXCLUDED.apoderado,
        celular = EXCLUDED.celular, correo = EXCLUDED.correo, seguro = EXCLUDED.seguro,
        observaciones = EXCLUDED.observaciones,
        requiere_ayuda = EXCLUDED.requiere_ayuda OR cdtm.preregistro_solicitudes.requiere_ayuda,
        intentos_fallidos = EXCLUDED.intentos_fallidos, celular_alumno = EXCLUDED.celular_alumno,
        contacto_emergencia_nombre = EXCLUDED.contacto_emergencia_nombre,
        contacto_emergencia_telefono = EXCLUDED.contacto_emergencia_telefono, foto_base64 = EXCLUDED.foto_base64,
        consentimiento_datos = EXCLUDED.consentimiento_datos, dni_apoderado = EXCLUDED.dni_apoderado,
        parentesco = EXCLUDED.parentesco, horario_id = EXCLUDED.horario_id,
        sedes_habilitadas = EXCLUDED.sedes_habilitadas, modalidad_formativa = EXCLUDED.modalidad_formativa,
        plan_meses = EXCLUDED.plan_meses
    WHERE cdtm.preregistro_solicitudes.estado = 'Pendiente';
    RETURN btrim(p_codigo);
END $$;
REVOKE ALL ON FUNCTION public.preregistro_enviar FROM PUBLIC;
GRANT EXECUTE ON FUNCTION public.preregistro_enviar TO anon, authenticated;

-- Listas publicas para los combos del formulario: sedes, deportes y horarios con cupos (inscritos = alumnos activos).
CREATE OR REPLACE FUNCTION public.preregistro_catalogos() RETURNS JSON
LANGUAGE sql STABLE SECURITY DEFINER SET search_path = cdtm, public AS $$
    SELECT json_build_object(
        'deportes', (SELECT coalesce(json_agg(json_build_object('id', id, 'nombre', nombre) ORDER BY nombre), '[]') FROM cdtm.deporte),
        'sedes', (SELECT coalesce(json_agg(json_build_object('id', id, 'nombre', nombre) ORDER BY nombre), '[]') FROM cdtm.sede),
        'horarios', (SELECT coalesce(json_agg(json_build_object('id', h.id, 'sede_id', h.sede_id, 'deporte_id', h.deporte_id,
                'categoria', h.categoria, 'dias', h.dias_semana, 'hora_inicio', h.hora_inicio, 'hora_fin', h.hora_fin,
                'cupo_maximo', h.cupo_maximo,
                'inscritos', (SELECT count(*) FROM cdtm.alumno a WHERE a.horario_id = h.id AND a.estado = 'Activo'))
                ORDER BY h.categoria, h.hora_inicio), '[]') FROM cdtm.horario h));
$$;
REVOKE ALL ON FUNCTION public.preregistro_catalogos FROM PUBLIC;
GRANT EXECUTE ON FUNCTION public.preregistro_catalogos TO anon, authenticated;
