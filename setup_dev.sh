#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$(readlink -f "$0")")"

# zmienne z shella nie mogą nadpisać .env
unset ORACLE_SYS_PASSWORD DB_USER DB_PASSWORD GITHUB_REPO GITHUB_TOKEN

if [ ! -f .env ]; then
  (
    umask 077
    cat > .env <<ENV
ORACLE_SYS_PASSWORD="P$(openssl rand -hex 32)"
DB_USER="szefbazydanych"
DB_PASSWORD="P$(openssl rand -hex 32)"
GITHUB_REPO="github.com/xorgzz/bdbt_proj"
ENV
  )
  echo "Utworzono .env"
fi

mkdir -p ../data_base/dev
if [ "$(stat -c %u ../data_base/dev)" != "54321" ]; then
  sudo chown -R 54321:54321 ../data_base/dev
fi

docker rm -f bdbt_oracle_db_dev bdbt_app_dev >/dev/null 2>&1 || true
docker compose -f docker-compose.dev.yml up -d

echo "Aplikacja (po zbudowaniu): http://localhost:6967"
echo "Logi: docker logs -f bdbt_app_dev"