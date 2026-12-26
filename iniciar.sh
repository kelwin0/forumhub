#!/bin/sh
set -eu
cd "$(dirname "$0")"
docker compose version >/dev/null
if [ ! -f .env ]; then
    umask 077
    db=$(openssl rand -hex 32)
    root=$(openssl rand -hex 32)
    jwt=$(openssl rand -hex 32)
    printf 'DB_PASSWORD=%s\nMYSQL_ROOT_PASSWORD=%s\nJWT_SECRET=%s\n' "$db" "$root" "$jwt" > .env
fi
echo 'Quando aparecer "Started ForumhubApplication", abra http://localhost:8080/swagger-ui/index.html'
docker compose up --build
