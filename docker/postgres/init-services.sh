#!/usr/bin/env bash
set -Eeuo pipefail

# Each service owns its application and test databases. Passwords come only from environment.
for service in auth product order customer pricing cart inventory fulfillment payment engagement; do
    variable="${service^^}_DB_PASSWORD"
    password="${!variable:?Missing service database password}"
    role="tostinh_${service}"
    psql --set=ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname postgres         --set=role="$role" --set=password="$password" <<'SQL'
CREATE ROLE :"role" LOGIN PASSWORD :'password';
SQL
    for suffix in '' '_test'; do
        database="${role}${suffix}"
        psql --set=ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname postgres             --set=database="$database" --set=role="$role" <<'SQL'
CREATE DATABASE :"database" OWNER :"role";
REVOKE ALL ON DATABASE :"database" FROM PUBLIC;
GRANT CONNECT, TEMPORARY ON DATABASE :"database" TO :"role";
SQL
    done
done
