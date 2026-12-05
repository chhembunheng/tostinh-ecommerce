#!/usr/bin/env bash
set -Eeuo pipefail
services=(auth product order customer pricing cart inventory fulfillment payment engagement)
for index in "${!services[@]}"; do
    service="${services[$index]}"
    variable="${service^^}_DB_PASSWORD"
    password="${!variable:?Missing database password}"
    for suffix in '' '_test'; do
        PGPASSWORD="$password" psql -h 127.0.0.1 -U "tostinh_$service" -d "tostinh_${service}${suffix}" \
            --set=ON_ERROR_STOP=1 -Atc 'SELECT 1' >/dev/null
    done
    other="${services[$(((index+1)%${#services[@]}))]}"
    if PGPASSWORD="$password" psql -h 127.0.0.1 -U "tostinh_$service" -d "tostinh_$other" \
        --set=ON_ERROR_STOP=1 -Atc 'SELECT 1' >/dev/null 2>&1; then
        printf 'FAIL: %s can connect to another service database\n' "$service" >&2
        exit 1
    fi
done
printf 'PASS: 10 service logins, 20 owned databases, cross-service CONNECT denied\n'
