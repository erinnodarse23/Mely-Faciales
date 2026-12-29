#!/usr/bin/env bash
# Plantilla preparada sin ejecutar. Copiar a /usr/local/bin/duckdns-update.sh.
# El token se lee desde /etc/mely-duckdns.token (chmod 600, fuera del repositorio).
set -euo pipefail

DOMAIN="melyfaciales"
TOKEN_FILE="/etc/mely-duckdns.token"
LOG_FILE="/var/log/mely-duckdns.log"

if [[ ! -r "$TOKEN_FILE" ]]; then
  printf '%s No se puede leer el archivo privado de token\n' "$(date -Is)" >> "$LOG_FILE"
  exit 1
fi

TOKEN="$(head -n 1 "$TOKEN_FILE" | tr -d '\r\n ')"
if [[ -z "$TOKEN" ]]; then
  printf '%s El archivo privado de token esta vacio\n' "$(date -Is)" >> "$LOG_FILE"
  exit 1
fi

# Sin --show-error ni impresion de la URL: el token nunca aparece en logs.
if curl --silent --fail --max-time 15 -o /dev/null "https://www.duckdns.org/update?domains=${DOMAIN}&token=${TOKEN}&ip="; then
  printf '%s DuckDNS actualizado\n' "$(date -Is)" >> "$LOG_FILE"
else
  printf '%s DuckDNS fallo de actualizacion\n' "$(date -Is)" >> "$LOG_FILE"
  exit 1
fi
