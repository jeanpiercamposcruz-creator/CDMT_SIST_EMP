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
CREATE INDEX IF NOT EXISTS idx_prereg_estado ON cdtm.preregistro_solicitudes (estado, modalidad, id);

ALTER TABLE cdtm.preregistro_solicitudes ENABLE ROW LEVEL SECURITY;
DROP POLICY IF EXISTS prereg_insert_anon ON cdtm.preregistro_solicitudes;
CREATE POLICY prereg_insert_anon ON cdtm.preregistro_solicitudes FOR INSERT TO anon
    WITH CHECK (estado = 'Pendiente' AND length(btrim(nombres)) > 0 AND length(btrim(apellidos)) > 0);
DROP POLICY IF EXISTS prereg_erp_todo ON cdtm.preregistro_solicitudes;
CREATE POLICY prereg_erp_todo ON cdtm.preregistro_solicitudes FOR ALL TO cdtm_app USING (true) WITH CHECK (true);
GRANT SELECT, INSERT, UPDATE, DELETE ON cdtm.preregistro_solicitudes TO cdtm_app;
GRANT USAGE, SELECT ON SEQUENCE cdtm.preregistro_solicitudes_id_seq TO cdtm_app;

-- Punto de entrada del formulario web (POST /rest/v1/rpc/preregistro_enviar con la clave publica).
CREATE OR REPLACE FUNCTION public.preregistro_enviar(
    p_codigo TEXT, p_modalidad TEXT, p_nombres TEXT, p_apellidos TEXT, p_dni TEXT, p_sexo TEXT,
    p_fecha_nacimiento TEXT, p_deporte_id TEXT, p_sede_id TEXT, p_apoderado TEXT, p_celular TEXT,
    p_correo TEXT, p_seguro TEXT, p_observaciones TEXT, p_requiere_ayuda BOOLEAN, p_intentos INTEGER)
RETURNS TEXT LANGUAGE plpgsql SECURITY DEFINER SET search_path = cdtm, public AS $$
BEGIN
    IF coalesce(btrim(p_codigo), '') !~ '^PR-[A-Z0-9]{6,12}$' THEN
        RAISE EXCEPTION 'codigo invalido';
    END IF;
    -- shortcut: antispam basico por celular (max 5 pendientes); para trafico real usar rate limit en Edge Function.
    IF (SELECT count(*) FROM cdtm.preregistro_solicitudes
        WHERE celular = coalesce(btrim(p_celular), '') AND estado = 'Pendiente') >= 5 THEN
        RAISE EXCEPTION 'demasiadas solicitudes';
    END IF;
    INSERT INTO cdtm.preregistro_solicitudes (codigo_solicitud, modalidad, nombres, apellidos, dni, sexo,
        fecha_nacimiento, deporte_id, sede_id, apoderado, celular, correo, seguro, observaciones,
        requiere_ayuda, intentos_fallidos)
    VALUES (btrim(p_codigo), p_modalidad, btrim(coalesce(p_nombres, '')), btrim(coalesce(p_apellidos, '')),
        coalesce(btrim(p_dni), ''), coalesce(p_sexo, ''), left(coalesce(btrim(p_fecha_nacimiento), ''), 10),
        left(coalesce(p_deporte_id, ''), 10), left(coalesce(p_sede_id, ''), 10), btrim(coalesce(p_apoderado, '')),
        coalesce(btrim(p_celular), ''), lower(btrim(coalesce(p_correo, ''))), btrim(coalesce(p_seguro, '')),
        left(btrim(coalesce(p_observaciones, '')), 300), coalesce(p_requiere_ayuda, false),
        least(greatest(coalesce(p_intentos, 0), 0), 99))
    ON CONFLICT (codigo_solicitud) DO UPDATE SET   -- reenvio de la misma solicitud (p.ej. alerta de ayuda)
        modalidad = EXCLUDED.modalidad, nombres = EXCLUDED.nombres, apellidos = EXCLUDED.apellidos,
        dni = EXCLUDED.dni, sexo = EXCLUDED.sexo, fecha_nacimiento = EXCLUDED.fecha_nacimiento,
        deporte_id = EXCLUDED.deporte_id, sede_id = EXCLUDED.sede_id, apoderado = EXCLUDED.apoderado,
        celular = EXCLUDED.celular, correo = EXCLUDED.correo, seguro = EXCLUDED.seguro,
        observaciones = EXCLUDED.observaciones,
        requiere_ayuda = EXCLUDED.requiere_ayuda OR cdtm.preregistro_solicitudes.requiere_ayuda,
        intentos_fallidos = EXCLUDED.intentos_fallidos
    WHERE cdtm.preregistro_solicitudes.estado = 'Pendiente';
    RETURN btrim(p_codigo);
END $$;
REVOKE ALL ON FUNCTION public.preregistro_enviar FROM PUBLIC;
GRANT EXECUTE ON FUNCTION public.preregistro_enviar TO anon, authenticated;

-- Listas publicas para los combos del formulario (solo id y nombre).
CREATE OR REPLACE FUNCTION public.preregistro_catalogos() RETURNS JSON
LANGUAGE sql STABLE SECURITY DEFINER SET search_path = cdtm, public AS $$
    SELECT json_build_object(
        'deportes', (SELECT coalesce(json_agg(json_build_object('id', id, 'nombre', nombre) ORDER BY nombre), '[]') FROM cdtm.deporte),
        'sedes', (SELECT coalesce(json_agg(json_build_object('id', id, 'nombre', nombre) ORDER BY nombre), '[]') FROM cdtm.sede));
$$;
REVOKE ALL ON FUNCTION public.preregistro_catalogos FROM PUBLIC;
GRANT EXECUTE ON FUNCTION public.preregistro_catalogos TO anon, authenticated;
