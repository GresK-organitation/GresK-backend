#!/usr/bin/env bash
#
# Pasa los datos de una base local anterior a la consolidación de migraciones (V1 a V122) a una nueva con el esquema
# actual. Está explicado en docs/database.md.
#
#   scripts/trasladar-base.sh <base antigua> <base nueva>
#
# La antigua solo se lee. La nueva se crea aquí: si ya existe, el script para. Usa las variables de psql (PGHOST, PGPORT,
# PGUSER, PGPASSWORD) y un usuario superusuario, como el de docker-compose.
set -euo pipefail

OLD="${1:?Falta la base antigua}"
NEW="${2:?Falta la base nueva}"
WORK="${NEW}_traslado"
MIGRATIONS="$(cd "$(dirname "$0")/.." && pwd)/src/main/resources/db/migration"
q() { psql -X -q -v ON_ERROR_STOP=1 "$@"; }
# Un pg_dump 17 escribe un ajuste que PostgreSQL 15 no conoce
dump() { pg_dump --no-owner --no-privileges "$@" | sed '/^SET transaction_timeout = /d'; }

last=$(q -d "$OLD" -Atc "SELECT version FROM flyway_schema_history WHERE success ORDER BY installed_rank DESC LIMIT 1")
if [[ "$last" != "122" ]]; then
    echo "La base $OLD está en la versión $last y tiene que estar en la 122: arranca antes el backend del commit 306c212f." >&2
    exit 1
fi

createdb "$NEW"
createdb "$WORK"
done=false
trap 'dropdb "$WORK"; $done || dropdb "$NEW"' EXIT   # si algo falla, no deja una base a medias

echo "Copiando $OLD..."
dump "$OLD" | q -d "$WORK" > /dev/null

# Lo que ya no existe en el esquema nuevo y ningún código usaba
q -d "$WORK" <<'SQL'
SET client_min_messages = warning;
DROP TABLE hospitality_rider_line_items, hospitality_riders, signature_envelopes, contract_templates, flyway_schema_history;
ALTER TABLE contracts                DROP COLUMN active_signature_envelope_id;
ALTER TABLE contract_audit_trail     DROP COLUMN ip_address, DROP COLUMN user_agent, DROP COLUMN document_hash;
ALTER TABLE email_entities           DROP COLUMN entity_value_normalized;
ALTER TABLE artist_discovery_profile DROP COLUMN top_demand_city, DROP COLUMN top_demand_city_votes;
SQL

echo "Creando el esquema nuevo en $NEW..."
for file in $(ls "$MIGRATIONS" | grep -E '^V([1-9]|1[01])__' | sort -V); do
    q -1 -d "$NEW" -f "$MIGRATIONS/$file"
done

echo "Trasladando los datos..."
# El catálogo de V12 viene con los datos. En una sola transacción: si algo no cumple el esquema nuevo, no se queda a medias
{ echo "SET session_replication_role = replica;"; dump --data-only "$WORK"; } | q -1 -d "$NEW" > /dev/null

# Al copiar no se comprueban las claves foráneas; aquí sí, y se compara cuántas filas hay en cada tabla
q -d "$NEW" <<'SQL'
DO $$
DECLARE fk RECORD;
BEGIN
    FOR fk IN SELECT conrelid::regclass AS tbl, conname, pg_get_constraintdef(oid) AS def FROM pg_constraint
               WHERE contype = 'f' AND connamespace = 'public'::regnamespace LOOP
        EXECUTE format('ALTER TABLE %s DROP CONSTRAINT %I, ADD CONSTRAINT %I %s', fk.tbl, fk.conname, fk.conname, fk.def);
    END LOOP;
END $$;
SQL
COUNTS="SELECT relname, (xpath('/row/n/text()', query_to_xml('SELECT count(*) AS n FROM ' || quote_ident(relname), false, true, '')))[1]
          FROM pg_class WHERE relkind = 'r' AND relnamespace = 'public'::regnamespace ORDER BY relname"
diff <(q -d "$WORK" -Atc "$COUNTS") <(q -d "$NEW" -Atc "$COUNTS")

done=true
echo "Hecho: $NEW tiene los datos de $OLD. $OLD no se ha tocado."
echo "Arranca el backend con POSTGRES_DB=$NEW y SPRING_FLYWAY_BASELINE_VERSION=12 la primera vez."
