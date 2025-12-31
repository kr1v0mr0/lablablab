#!/bin/sh
set -eu

# Generate MD5 hash for passwords
DB_USER="${DB_USER:-points_app}"
DB_PASSWORD="${DB_PASSWORD:-points_pass}"
POSTGRES_PASSWORD="${POSTGRES_SUPER_PASSWORD:-postgres_super}"

# Generate MD5 hash: md5(password + username)
# Using openssl for MD5
generate_md5() {
    local password="$1"
    local username="$2"
    echo -n "${password}${username}" | openssl md5 -binary | xxd -p | awk '{print "md5" $0}'
}

# Create userlist.txt with hashed passwords
cat > /etc/pgbouncer/userlist.txt <<EOF
"${DB_USER}" "$(generate_md5 "${DB_PASSWORD}" "${DB_USER}")"
"postgres" "$(generate_md5 "${POSTGRES_PASSWORD}" "postgres")"
EOF

# pgbouncer.ini already has correct host=pg-primary, no need to edit

exec pgbouncer -u pgbouncer /etc/pgbouncer/pgbouncer.ini

