#!/bin/sh
#
# Deja la base de la demo como al principio: borra TODO lo que tiene y vuelve a poner los datos de datos/, con las fechas contadas
# desde hoy. Tarda unos segundos. Está explicado en docs/deployment.md.
#
#   reiniciar-demo.sh <base>            la reinicia
#   reiniciar-demo.sh <base> --marcar   solo la primera vez: la marca como base de demo y pone los datos
#
# Para no borrar la base que no es, no hay base por defecto y tiene que cumplir las dos cosas:
#   - llevar "demo" en el nombre;
#   - estar marcada como demo. Solo se puede marcar una base sin ninguna cuenta.
#
# Las cuentas de demo y el servidor (PGHOST, PGPORT, PGUSER, PGPASSWORD) salen de .env.demo, que no se sube a git. Con DEMO_ENV se usa
# otro fichero.
set -eu

DB="${1:?Falta el nombre de la base de la demo}"
here=$(cd "$(dirname "$0")" && pwd)
root=$(cd "$here/../.." && pwd)
migrations="$root/src/main/resources/db/migration"
env_file="${DEMO_ENV:-$root/.env.demo}"

fail() { echo "$1" >&2; exit 1; }

case "$DB" in
    *[!a-z0-9_]*) fail "'$DB' no es un nombre de base válido." ;;
    *demo*) ;;
    *) fail "'$DB' no lleva \"demo\" en el nombre: no se toca." ;;
esac
[ -f "$env_file" ] || fail "Falta $env_file. Cópialo de .env.demo.example y rellénalo."
set -a
# shellcheck source=/dev/null
. "$env_file"
set +a
for name in DEMO_PROMOTER_EMAIL DEMO_PROMOTER_PASSWORD DEMO_FAN_EMAIL DEMO_FAN_PASSWORD DEMO_ADMIN_EMAIL DEMO_ADMIN_PASSWORD; do
    eval "value=\${$name:-}"
    [ -n "$value" ] || fail "Falta $name en $env_file."
    case "$name" in *_PASSWORD) [ "${#value}" -ge 10 ] || fail "$name necesita al menos 10 caracteres." ;; esac
done

q() { psql -X -w -v ON_ERROR_STOP=1 -d "$DB" -Atc "$1"; }
q "SELECT 1" > /dev/null || fail "No se puede entrar en $DB: revisa el servidor y la clave en $env_file."

# Los datos son para el esquema de este código: con otro, fallarían a medias
expected=$(find "$migrations" -name 'V*__*.sql' | sed 's/.*\/V\([0-9]*\)__.*/\1/' | sort -n | tail -1)
[ "$(q "SELECT to_regclass('flyway_schema_history') IS NOT NULL")" = "t" ] || fail "$DB está vacía: arranca antes el backend con ella para crear las tablas."
current=$(q "SELECT version FROM flyway_schema_history WHERE success AND version IS NOT NULL ORDER BY installed_rank DESC LIMIT 1")
[ "$current" = "$expected" ] || fail "$DB está en la versión $current del esquema y este código en la $expected: arranca antes el backend con ella."

if [ "${2:-}" = "--marcar" ]; then
    [ "$(q "SELECT count(*) FROM accounts")" = "0" ] || fail "$DB ya tiene cuentas: no se marca como demo."
    q "COMMENT ON DATABASE $DB IS 'gresk-demo'" > /dev/null
fi
[ "$(q "SELECT shobj_description(oid, 'pg_database') FROM pg_database WHERE datname = current_database()")" = "gresk-demo" ] ||
    fail "$DB no está marcada como demo: no se toca. Si es nueva, usa --marcar."

echo "Reiniciando $DB en ${PGHOST:-este equipo}..."
# Una sola transacción: si algo falla, la demo se queda como estaba. psql lee las contraseñas del entorno, para que no salgan en `ps`
{
    echo "\\set ON_ERROR_STOP on"
    echo "SET client_min_messages = warning;"
    echo "BEGIN;"
    for name in PROMOTER FAN ADMIN; do
        lower=$(echo "$name" | tr '[:upper:]' '[:lower:]')
        echo "\\set email \`printenv DEMO_${name}_EMAIL\`"
        echo "\\set password \`printenv DEMO_${name}_PASSWORD\`"
        echo "SELECT set_config('demo.${lower}_email', lower(:'email'), true), set_config('demo.${lower}_password', :'password', true) \\g /dev/null"
    done
    cat "$here/datos/00-vaciar.sql" "$migrations/V12__reference_data.sql"
    cat "$here"/datos/0[1-9]-*.sql
    echo "COMMIT;"
    echo "ANALYZE;"
} | psql -X -w -q -d "$DB"

echo "Hecho: $(q "SELECT count(*) FROM events") conciertos, $(q "SELECT count(*) FROM tickets") entradas y $(q "SELECT count(*) FROM reviews") valoraciones."
echo "Las cuentas para entrar están en $env_file. Quien tuviera la sesión abierta tiene que volver a entrar."
