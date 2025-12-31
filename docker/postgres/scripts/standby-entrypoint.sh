#!/bin/bash
set -euo pipefail

: "${PGDATA:=/var/lib/postgresql/data}"
: "${PRIMARY_HOST:=pg-primary}"
: "${PRIMARY_PORT:=5432}"
: "${REPL_SLOT:=standby_slot}"
: "${REPL_NAME:=standby}"

if [ ! -s "${PGDATA}/PG_VERSION" ]; then
  rm -rf "${PGDATA:?}"/*
  echo "==> Waiting for primary ${PRIMARY_HOST}:${PRIMARY_PORT}"
  until pg_isready -h "${PRIMARY_HOST}" -p "${PRIMARY_PORT}" -U "${REPL_USER}" >/dev/null 2>&1; do
    sleep 2
  done

  echo "==> Running base backup for ${REPL_NAME}"
  PGPASSWORD="${REPL_PASSWORD}" pg_basebackup \
    -h "${PRIMARY_HOST}" \
    -p "${PRIMARY_PORT}" \
    -D "${PGDATA}" \
    -U "${REPL_USER}" \
    -X stream \
    -c fast \
    -C \
    -S "${REPL_SLOT}" \
    -v

  touch "${PGDATA}/standby.signal"

  cat >> "${PGDATA}/postgresql.auto.conf" <<EOF
primary_conninfo = 'host=${PRIMARY_HOST} port=${PRIMARY_PORT} user=${REPL_USER} password=${REPL_PASSWORD} application_name=${REPL_NAME}'
primary_slot_name = '${REPL_SLOT}'
EOF
fi

exec docker-entrypoint.sh postgres -c config_file=/etc/postgresql/postgresql.conf -c hba_file=/etc/postgresql/pg_hba.conf

