#!/usr/bin/env bash
#
# Restaura una copia de copia-base.sh en una base NUEVA, que crea aquí. Nunca escribe en una que ya exista, así que no
# puede estropear la que está en uso. Está explicado en docs/deployment.md.
#
#   restaurar-base.sh <fichero .dump> <base nueva>
#
# El servidor, con las variables de PostgreSQL: PGHOST, PGPORT, PGUSER y PGPASSWORD.
set -euo pipefail

FILE="${1:?Falta el fichero de la copia}"
NEW="${2:?Falta el nombre de la base nueva}"

# Una copia hecha o restaurada con otra versión puede no entrar: PostgreSQL 17 escribe ajustes que el 15 no conoce
server=$(($(psql -X -d postgres -Atc "SHOW server_version_num") / 10000))
if [[ "$(pg_restore --version | grep -oE '[0-9]+' | head -1)" != "$server" ]]; then
    echo "El servidor es PostgreSQL $server y estas herramientas no. Usa la imagen de scripts/copias/Dockerfile." >&2
    exit 1
fi

expected=$(pg_restore --list "$FILE" | grep -c " TABLE DATA ")

createdb "$NEW"   # si ya existe, falla y no sigue
done=false
trap '$done || dropdb "$NEW"' EXIT   # si algo falla, no deja una base a medias

echo "Restaurando $FILE en $NEW..."
pg_restore --no-owner --no-privileges --exit-on-error --single-transaction --dbname="$NEW" "$FILE"

q() { psql -X -v ON_ERROR_STOP=1 -d "$NEW" -Atc "$1"; }
q "ANALYZE" > /dev/null   # sin esto, las primeras consultas irían a ciegas
tables=$(q "SELECT count(*) FROM pg_class WHERE relkind = 'r' AND relnamespace = 'public'::regnamespace")
if [[ "$tables" -ne "$expected" ]]; then
    echo "La copia trae $expected tablas y en $NEW hay $tables." >&2
    exit 1
fi

done=true
echo "Hecho: $NEW tiene $tables tablas, $(q "SELECT count(*) FROM accounts") cuentas y $(q "SELECT count(*) FROM tickets") entradas."
echo "Esquema en la versión $(q "SELECT version FROM flyway_schema_history WHERE success AND version IS NOT NULL ORDER BY installed_rank DESC LIMIT 1")."
