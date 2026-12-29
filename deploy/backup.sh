#!/usr/bin/env bash
# Plantilla preparada sin ejecutar. Copiar a /usr/local/bin/backup-mely.sh.
#lee /etc/mely-faciales.env sin imprimir claves; retencion de 14 dias.
set -euo pipefail
umask 077

ENV_FILE="/etc/mely-faciales.env"
DEST="/var/backups/mely-faciales"
RETENTION_DAYS=14

if [[ ! -r "$ENV_FILE" ]]; then
  printf 'No se puede leer %s\n' "$ENV_FILE" >&2
  exit 1
fi

set -a
# shellcheck disable=SC1090
source "$ENV_FILE"
set +a

: "${MELY_DB_URL:?Falta MELY_DB_URL}"
: "${MELY_DB_USER:?Falta MELY_DB_USER}"
: "${MELY_DB_PASSWORD:?Falta MELY_DB_PASSWORD}"
: "${MELY_MEDIA_DIR:?Falta MELY_MEDIA_DIR}"

export PGPASSWORD="$MELY_DB_PASSWORD"
trap 'unset PGPASSWORD' EXIT

URL="${MELY_DB_URL#jdbc:postgresql://}"
HOSTPORT="${URL%%/*}"
DBNAME="${URL##*/}"
HOST="${HOSTPORT%%:*}"
PORT="${HOSTPORT##*:}"
if [[ -z "$PORT" || "$PORT" == "$HOST" ]]; then
  PORT=5432
fi

if [[ ! -d "$MELY_MEDIA_DIR" ]]; then
  printf 'No existe el directorio de medios %s\n' "$MELY_MEDIA_DIR" >&2
  exit 1
fi

TS="$(date +%Y%m%d-%H%M%S)"
mkdir -p "$DEST"

pg_dump -Fc --no-owner --no-privileges -h "$HOST" -p "$PORT" -U "$MELY_DB_USER" -d "$DBNAME" -f "$DEST/bd-$TS.dump"
cp -a "$MELY_MEDIA_DIR" "$DEST/media-$TS"

find "$DEST" -maxdepth 1 -mindepth 1 -mtime "+${RETENTION_DAYS}" -exec rm -rf {} +

printf 'Respaldo completado: %s\n' "$TS"
