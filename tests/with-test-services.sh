#!/usr/bin/env bash
# Run a command against fresh MySQL and Redis containers bound to loopback.
set -euo pipefail
if (( $# == 0 )); then
  echo "Usage: bash tests/with-test-services.sh command [args...]" >&2
  exit 2
fi

repo_dir=$(cd "$(dirname "$0")/.." && pwd)
db_id=''
cache_id=''
route_id=''
cleanup() {
  for id in "$db_id" "$cache_id" "$route_id"; do
    if [[ -n "$id" ]]; then docker rm -f "$id" >/dev/null || true; fi
  done
}
trap cleanup EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

export MYSQL_ROOT_PASSWORD
MYSQL_ROOT_PASSWORD=$(openssl rand -hex 24)
db_id=$(docker run -d --rm -p 127.0.0.1::3306 -e MYSQL_ROOT_PASSWORD -e MYSQL_ROOT_HOST=% \
  --tmpfs /var/lib/mysql mysql:8.0 --innodb-buffer-pool-size=128M --performance-schema=OFF)
cache_id=$(docker run -d --rm -p 127.0.0.1::6379 redis:7.4)
route_id=$(docker run -d --rm -p 127.0.0.1::6379 redis:7.4)

# The image's temporary initialization server only listens on its Unix socket.
export MYSQL_PWD="$MYSQL_ROOT_PASSWORD"
ready=false
for ((i = 0; i < 90; i++)); do
  if docker exec -e MYSQL_PWD "$db_id" mysql --protocol=tcp -h127.0.0.1 -uroot -se 'SELECT 1' >/dev/null 2>&1; then
    ready=true
    break
  fi
  sleep 1
done
if [[ "$ready" != true ]]; then
  echo "Test MySQL did not become ready in 90 seconds" >&2
  exit 1
fi
docker exec -i -e MYSQL_PWD "$db_id" mysql -uroot < "$repo_dir/deploy/database/baseline/10-schema.sql"

local_port() {
  docker port "$1" "$2/tcp" | awk -F: '{print $NF}'
}
db_port=$(local_port "$db_id" 3306)
export VTS_SQL_TEST_URL="jdbc:mysql://127.0.0.1:$db_port/bladex?allowPublicKeyRetrieval=true&useSSL=false"
export VTS_SQL_TEST_PASSWORD="$MYSQL_ROOT_PASSWORD"
unset MYSQL_PWD MYSQL_ROOT_PASSWORD
export VTS_SYMBOL_CACHE_TEST_PORT VTS_MT5_ROUTING_TEST_PORT
VTS_SYMBOL_CACHE_TEST_PORT=$(local_port "$cache_id" 6379)
VTS_MT5_ROUTING_TEST_PORT=$(local_port "$route_id" 6379)
"$@"
