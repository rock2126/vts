#!/bin/sh
# The only MySQL first-boot entry. Never imports legacy DROP/data-clear scripts.
set -eu
HERE=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
export MYSQL_PWD="${MYSQL_PASSWORD-${MYSQL_ROOT_PASSWORD:-}}"
run_mysql() {
  if [ -n "${MYSQL_HOST:-}" ]; then
    mysql --protocol=tcp --host="$MYSQL_HOST" --port="${MYSQL_PORT:-3306}" \
      --user="${MYSQL_USER:-root}" --ssl-mode="${MYSQL_SSL_MODE:-REQUIRED}" \
      --connect-timeout="${MYSQL_CONNECT_TIMEOUT:-10}" \
      --default-character-set=utf8mb4 --batch --skip-column-names "$@"
  else
    mysql --protocol=socket --user="${MYSQL_USER:-root}" \
      --default-character-set=utf8mb4 --batch --skip-column-names "$@"
  fi
}
check_schema() {
  differences=$(run_mysql < "$HERE/check-schema.sql")
  [ "$differences" = 0 ] || {
    echo "Database schema has $differences missing or incompatible definitions; applications must not start." >&2
    exit 1
  }
  echo 'Database schema check passed.'
}
version=$(cat "$HERE/baseline.id")
checksum=$(cat "$HERE/baseline.checksum")
(cd "$HERE" && sha256sum -c SHA256SUMS >/dev/null && sha256sum -c schema-check.sha256 >/dev/null)
action=${VTS_DATABASE_ACTION:-init}
case "$action" in
  check) check_schema; exit 0 ;;
  init|adopt) ;;
  *) echo 'VTS_DATABASE_ACTION must be init, check or adopt.' >&2; exit 1 ;;
esac

ledger=$(run_mysql -e "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='bladex' AND table_name='vts_deploy_migrations'")
applied=""
preparing=""
if [ "$ledger" = 1 ]; then
  applied=$(run_mysql -e "SELECT checksum FROM bladex.vts_deploy_migrations WHERE version='$version'")
  preparing=$(run_mysql -e "SELECT checksum FROM bladex.vts_deploy_migrations WHERE version='$version:preparing'")
fi
predecessor=""
if [ "$ledger" = 1 ]; then
  while IFS="$(printf '\t')" read -r current previous expected; do
    [ "$current" = "$version" ] || continue
    receipt=$(run_mysql -e "SELECT checksum FROM bladex.vts_deploy_migrations WHERE version='$previous'")
    [ -n "$receipt" ] || continue
    [ "$receipt" = "$expected" ] || { echo 'Applied predecessor baseline checksum changed.' >&2; exit 1; }
    predecessor=$previous
  done < "$HERE/compatible-baselines.tsv"
fi
if [ "$action" = adopt ]; then
  [ -z "$preparing" ] || { echo 'Unfinished seed import: resume with init rather than adopt.' >&2; exit 1; }
  check_schema
  if [ -z "$applied" ]; then
    run_mysql -e "CREATE TABLE IF NOT EXISTS bladex.vts_deploy_migrations(version VARCHAR(128) PRIMARY KEY,checksum CHAR(64) NOT NULL,applied_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP); INSERT INTO bladex.vts_deploy_migrations(version,checksum) VALUES('$version','$checksum');"
    applied=$checksum
    echo 'Existing database registered; configuration and business data preserved.'
  fi
fi
if [ -n "$applied" ]; then
  [ "$applied" = "$checksum" ] || { echo 'Applied baseline checksum changed; an explicit migration is required.' >&2; exit 1; }
  echo 'Baseline already applied; existing rows preserved.'
elif [ -n "$predecessor" ] && [ -z "$preparing" ]; then
  echo "Keeping registered seed baseline $predecessor."
else
  existing=$(run_mysql -e "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema IN ('bladex','xxl-job-v2.4.1') AND table_name NOT LIKE 'vts_deploy_%'")
  if [ "$existing" -gt 0 ] && [ "$preparing" != "$checksum" ]; then
    echo 'Refusing baseline import into a nonempty database. Audit and use explicit upgrades; existing data is preserved.' >&2
    exit 1
  fi
  if [ -n "$preparing" ] && [ "$preparing" != "$checksum" ]; then
    echo 'Interrupted baseline checksum changed.' >&2; exit 1
  fi
  [ -n "${VTS_SEED_SECRETS_JSON:-}" ] || {
    echo 'Missing VTS_SEED_SECRETS_JSON. See baseline/private-slots.json; credentials must be supplied per deployment.' >&2
    exit 1
  }
  encoded=$(printf '%s' "$VTS_SEED_SECRETS_JSON" | base64 | tr -d '\n')
  valid=$({
    printf "SET @vts_seed_secrets=CONVERT(FROM_BASE64('%s') USING utf8mb4);\n" "$encoded"
    cat "$HERE/baseline/validate-secrets.sql"
  } | run_mysql)
  [ "$valid" = 1 ] || { echo 'Incomplete private settings: see baseline/private-slots.json.' >&2; exit 1; }
  run_mysql < "$HERE/baseline/00-databases.sql"
  run_mysql -e "CREATE TABLE IF NOT EXISTS bladex.vts_deploy_migrations(version VARCHAR(128) PRIMARY KEY,checksum CHAR(64) NOT NULL,applied_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP); INSERT IGNORE INTO bladex.vts_deploy_migrations(version,checksum) VALUES('$version:preparing','$checksum');"
  {
    printf "SET SESSION sql_mode='STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION,NO_AUTO_VALUE_ON_ZERO';\n"
    cat "$HERE/baseline/10-schema.sql"
    printf "SET SESSION sql_mode='STRICT_TRANS_TABLES,NO_ENGINE_SUBSTITUTION,NO_AUTO_VALUE_ON_ZERO,NO_BACKSLASH_ESCAPES'; SET @vts_seed_secrets=CONVERT(FROM_BASE64('%s') USING utf8mb4);\n" "$encoded"
    cat "$HERE/baseline/20-seed.sql"
    printf "INSERT INTO bladex.vts_deploy_migrations(version,checksum) VALUES('%s','%s'); DELETE FROM bladex.vts_deploy_migrations WHERE version='%s:preparing'; COMMIT;\n" "$version" "$checksum" "$version"
  } | run_mysql
  unset encoded VTS_SEED_SECRETS_JSON
  echo 'OrbStack schema and configuration baseline initialized.'
fi

tab=$(printf '\t')
while IFS="$tab" read -r migration expected file; do
  [ -n "$migration" ] || continue
  migration_file="${VTS_SQL_DIR:-/opt/vts-sql}/$file"
  actual=$(sha256sum "$migration_file" | cut -d ' ' -f1)
  [ "$actual" = "$expected" ] || { echo "Migration checksum mismatch: $migration" >&2; exit 1; }
  applied=$(run_mysql -e "SELECT checksum FROM bladex.vts_deploy_migrations WHERE version='$migration'")
  if [ -n "$applied" ]; then
    [ "$applied" = "$expected" ] || { echo "Applied migration checksum changed: $migration" >&2; exit 1; }
    continue
  fi
  { printf 'USE bladex;\n'; cat "$migration_file"; } | run_mysql
  run_mysql -e "INSERT INTO bladex.vts_deploy_migrations(version,checksum) VALUES('$migration','$expected')"
  echo "Applied migration: $migration"
done < "$HERE/migrations.tsv"
check_schema
