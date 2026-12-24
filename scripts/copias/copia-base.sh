#!/usr/bin/env bash
#
# Copia una base de datos en un fichero y comprueba que se puede leer. Con COPIAS_S3_BUCKET, además la sube.
# Está explicado en docs/deployment.md.
#
#   copia-base.sh [carpeta]
#
# La base, con las variables de PostgreSQL: PGHOST, PGPORT, PGUSER, PGPASSWORD y PGDATABASE.
# El bucket: COPIAS_S3_BUCKET, COPIAS_S3_ENDPOINT (vacío en AWS) y las claves AWS_* habituales.
set -euo pipefail

: "${PGDATABASE:?Falta PGDATABASE, la base que se copia}"
FOLDER="${1:-.}"
FILE="$FOLDER/$PGDATABASE-$(date -u +%Y%m%dT%H%M%SZ).dump"

# Una copia hecha o restaurada con otra versión puede no entrar: PostgreSQL 17 escribe ajustes que el 15 no conoce
server=$(($(psql -X -d "$PGDATABASE" -Atc "SHOW server_version_num") / 10000))
if [[ "$(pg_dump --version | grep -oE '[0-9]+' | head -1)" != "$server" ]]; then
    echo "El servidor es PostgreSQL $server y estas herramientas no. Usa la imagen de scripts/copias/Dockerfile." >&2
    exit 1
fi

trap 'rm -f "$FILE.parcial"' EXIT   # una copia a medias no puede confundirse con una buena
pg_dump --format=custom --no-owner --no-privileges --file="$FILE.parcial"

tables=$(pg_restore --list "$FILE.parcial" | grep -c " TABLE DATA ") || true
if [[ "$tables" -eq 0 ]]; then
    echo "La copia de $PGDATABASE no tiene tablas: no se guarda." >&2
    exit 1
fi
mv "$FILE.parcial" "$FILE"
echo "Copia hecha: $FILE ($tables tablas, $(du -h "$FILE" | cut -f1))"

if [[ -n "${COPIAS_S3_BUCKET:-}" ]]; then
    aws s3 cp --only-show-errors ${COPIAS_S3_ENDPOINT:+--endpoint-url "$COPIAS_S3_ENDPOINT"} "$FILE" "s3://$COPIAS_S3_BUCKET/$(basename "$FILE")"
    echo "Subida a $COPIAS_S3_BUCKET"
fi
