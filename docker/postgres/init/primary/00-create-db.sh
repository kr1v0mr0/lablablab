#!/bin/bash
set -euo pipefail

psql -v ON_ERROR_STOP=1 --username "${POSTGRES_USER}" --dbname "postgres" \
     --set=DB_NAME="${POSTGRES_DB}" --set=DB_OWNER="${POSTGRES_USER}" <<-'EOSQL'
    DO $$
    BEGIN
        IF NOT EXISTS (SELECT 1 FROM pg_database WHERE datname = :'DB_NAME') THEN
            EXECUTE format('CREATE DATABASE %I OWNER %I', :'DB_NAME', :'DB_OWNER');
        END IF;
    END;
    $$;
EOSQL

