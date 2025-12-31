#!/bin/sh
set -e

: "${PRIMARY_HOST:=pg-primary}"
: "${PRIMARY_PORT:=5432}"
: "${REPL_USER:=repl_user}"
: "${REPL_PASSWORD:=repl_pass}"
: "${REPL_SLOT:=}"
: "${PGDATA:=/var/lib/postgresql/data}"

# helper: log
log() { printf '%s %s\n' "$(date -u +'%Y-%m-%dT%H:%M:%SZ')" "$*"; }

# if PGDATA is not empty -> start postgres (already has data)
if [ -s "$PGDATA/PG_VERSION" ]; then
  log "PGDATA exists, starting postgres"
  exec postgres -c config_file="$PGDATA/postgresql.conf"
fi

# wait for primary
log "Waiting for primary $PRIMARY_HOST:$PRIMARY_PORT ..."
attempts=0
until pg_isready -h "$PRIMARY_HOST" -p "$PRIMARY_PORT" -U "$REPL_USER" >/dev/null 2>&1 || [ $attempts -ge 60 ]; do
  attempts=$((attempts+1))
  sleep 1
done

if [ $attempts -ge 60 ]; then
  log "Primary not reachable after timeout"
  exit 1
fi

# ensure replication credentials exist
export PGPASSWORD="$REPL_PASSWORD"

# create replication slot on primary if REPL_SLOT set and not exists
if [ -n "$REPL_SLOT" ]; then
  log "Checking replication slot '$REPL_SLOT' on primary..."
  exists=$(psql -h "$PRIMARY_HOST" -p "$PRIMARY_PORT" -U "$REPL_USER" -At -c "SELECT 1 FROM pg_replication_slots WHERE slot_name = '$REPL_SLOT'")
  if [ "$exists" = "1" ]; then
    log "Slot '$REPL_SLOT' already exists on primary — leaving it."
  else
    log "Creating slot '$REPL_SLOT' on primary..."
    psql -h "$PRIMARY_HOST" -p "$PRIMARY_PORT" -U "$REPL_USER" -c "SELECT pg_create_physical_replication_slot('$REPL_SLOT')"
  fi
fi

# run base backup
log "Running pg_basebackup..."
pg_basebackup -h "$PRIMARY_HOST" -p "$PRIMARY_PORT" -D "$PGDATA" -U "$REPL_USER" -X stream -P -R ${REPL_SLOT:+--slot=$REPL_SLOT}

log "Base backup completed. Setting ownership and permissions..."
chown -R postgres:postgres "$PGDATA"
chmod 700 "$PGDATA"

# guarantee required params in auto conf (in case primary enforced higher values)
echo "# auto settings applied by standby-entrypoint" >> "$PGDATA/postgresql.auto.conf"
echo "max_wal_size = 1GB" >> "$PGDATA/postgresql.auto.conf"
# ensure max_connections will be at least 200 (override if needed)
echo "max_connections = 200" >> "$PGDATA/postgresql.auto.conf"

log "Starting postgres"
exec postgres -c config_file="$PGDATA/postgresql.conf"