-- Vacía la base de la demo y define las funciones que usan los demás ficheros.
--
-- La comprobación va aquí, y no solo en reiniciar-demo.sh, para que lanzar el SQL a mano tampoco pueda borrar otra base.
DO $$
DECLARE tablas TEXT;
BEGIN
    IF shobj_description((SELECT oid FROM pg_database WHERE datname = current_database()), 'pg_database') IS DISTINCT FROM 'gresk-demo' THEN
        RAISE EXCEPTION 'La base % no está marcada como demo: no se toca nada.', current_database();
    END IF;
    SELECT string_agg(format('%I', relname), ', ') INTO tablas FROM pg_class
     WHERE relkind = 'r' AND relnamespace = 'public'::regnamespace AND relname <> 'flyway_schema_history';
    -- El registro de un contrato no deja borrar ni aquí. Solo en la demo, y solo dentro de esta transacción, se vacía con lo demás.
    ALTER TABLE contract_audit_trail DISABLE TRIGGER trg_contract_audit_trail_no_truncate;
    EXECUTE 'TRUNCATE ' || tablas;
    ALTER TABLE contract_audit_trail ENABLE TRIGGER trg_contract_audit_trail_no_truncate;
END $$;

CREATE EXTENSION IF NOT EXISTS pgcrypto;   -- para el hash BCrypt de las contraseñas

-- El id n.º `n` de un tipo de dato. Son fijos: los enlaces guardados siguen valiendo después de reiniciar.
CREATE FUNCTION pg_temp.id(tipo INT, n BIGINT) RETURNS UUID LANGUAGE sql IMMUTABLE AS
$$ SELECT format('de300000-%s-4000-8000-%s', lpad(tipo::text, 4, '0'), lpad(n::text, 12, '0'))::uuid $$;

-- Entre 0 y 1, siempre el mismo para la misma clave: la demo sale igual cada vez.
CREATE FUNCTION pg_temp.azar(clave TEXT) RETURNS DOUBLE PRECISION LANGUAGE sql IMMUTABLE AS
$$ SELECT ('x' || substr(md5(clave), 1, 8))::bit(32)::bigint / 4294967296.0 $$;

CREATE FUNCTION pg_temp.elegir(opciones TEXT[], clave TEXT) RETURNS TEXT LANGUAGE sql IMMUTABLE AS
$$ SELECT opciones[1 + floor(pg_temp.azar(clave) * array_length(opciones, 1))::int] $$;

-- Dentro de `dias` días (negativo, hace), a esa hora de Barcelona.
CREATE FUNCTION pg_temp.dia(dias INT, hora TIME DEFAULT '10:00') RETURNS TIMESTAMPTZ LANGUAGE sql STABLE AS
$$ SELECT ((now() AT TIME ZONE 'Europe/Madrid')::date + dias + hora) AT TIME ZONE 'Europe/Madrid' $$;

-- Cuántos días faltan para el n.º `semana` lunes (1) … domingo (7) a partir de mañana; con semana negativa, los que han pasado.
CREATE FUNCTION pg_temp.faltan(semana INT, dia_semana INT) RETURNS INT LANGUAGE sql STABLE AS
$$ SELECT CASE WHEN semana > 0
        THEN 1 + (dia_semana - extract(isodow FROM hoy + 1)::int + 7) % 7 + 7 * (semana - 1)
        ELSE -1 - (extract(isodow FROM hoy - 1)::int - dia_semana + 7) % 7 + 7 * (semana + 1) END
     FROM (SELECT (now() AT TIME ZONE 'Europe/Madrid')::date AS hoy) h $$;
