#!/usr/bin/env bash
#
# Pide a Render que publique un commit y espera a que esté en marcha. Lo usa .github/workflows/deploy.yml.
#
#   desplegar-render.sh <id del servicio> <commit>
#
# Necesita RENDER_API_KEY.
set -euo pipefail

SERVICE="${1:?Falta el id del servicio (srv-…)}"
COMMIT="${2:?Falta el commit}"
: "${RENDER_API_KEY:?Falta RENDER_API_KEY}"
API="${RENDER_API_URL:-https://api.render.com/v1}/services/$SERVICE/deploys"
WAIT="${RENDER_POLL_SECONDS:-15}"

render() { curl --fail-with-body -sS --retry 3 --max-time 30 -H "Authorization: Bearer $RENDER_API_KEY" -H "Accept: application/json" "$@"; }

# Sin reintentos al crearlo: dos peticiones serían dos despliegues
id=$(render --retry 0 -X POST -H "Content-Type: application/json" -d "{\"commitId\":\"$COMMIT\"}" "$API" | jq -er .id)
echo "Despliegue $id de $COMMIT"

for _ in $(seq 100); do
    status=$(render "$API/$id" | jq -er .status)
    echo "  $status"
    case "$status" in
        live) exit 0 ;;
        *_failed | canceled | deactivated)
            echo "Render no ha podido publicarlo. Sigue en marcha la versión anterior; el motivo está en su panel." >&2
            exit 1 ;;
    esac
    sleep "$WAIT"
done
echo "Render sigue con ello después de $((100 * WAIT / 60)) minutos: míralo en su panel." >&2
exit 1
