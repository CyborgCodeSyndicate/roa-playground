#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

umask 077
env_file=${PLAYGROUND_ENV_FILE:-.env.playground}
if [[ ! -f "$env_file" ]]; then
  {
    printf 'PLAYGROUND_DB_ROOT_PASSWORD=%s\n' "$(openssl rand -hex 24)"
    printf 'PLAYGROUND_APP_DB_PASSWORD=%s\n' "$(openssl rand -hex 24)"
    printf 'ORANGEHRM_DB_PASSWORD=%s\n' "$(openssl rand -hex 24)"
    printf 'ORANGEHRM_ADMIN_PASSWORD=Roa-9!%s\n' "$(openssl rand -hex 12)"
    printf 'ORANGEHRM_DB_USER=qa_tests\nORANGEHRM_ADMIN_USER=Admin\n'
    printf 'ORANGEHRM_DB_PORT=%s\n' "${ORANGEHRM_DB_PORT:-3307}"
    printf 'PLAYGROUND_HTTP_PORT=%s\n' "${PLAYGROUND_HTTP_PORT:-8089}"
  } > "$env_file"
fi
set -a
source "$env_file"
set +a
export ORANGEHRM_BASE_URL="http://${PLAYGROUND_HTTP_BIND:-127.0.0.1}:$PLAYGROUND_HTTP_PORT/web/index.php"

compose=(docker compose --env-file "$env_file" --project-name "${PLAYGROUND_COMPOSE_PROJECT:-roa-playground}")
"${compose[@]}" up -d --wait
"${compose[@]}" exec -T --user root app sh -ec '
  test -f /var/www/html/lib/confs/Conf.php && exit 0
  chown www-data:www-data /var/www/html/installer
  if [ -e /var/www/html/installer/cli_install_config.yaml ]; then
    chown www-data:www-data /var/www/html/installer/cli_install_config.yaml
    chmod 600 /var/www/html/installer/cli_install_config.yaml
  fi
'
"${compose[@]}" exec -T --user www-data \
  -e PLAYGROUND_DB_ROOT_PASSWORD -e PLAYGROUND_APP_DB_PASSWORD \
  -e ORANGEHRM_ADMIN_USER -e ORANGEHRM_ADMIN_PASSWORD -e ORANGEHRM_BASE_URL \
  app php /tmp/roa-playground-install.php
"${compose[@]}" exec -T -e MYSQL_PWD="$PLAYGROUND_DB_ROOT_PASSWORD" db mariadb -u root <<SQL
CREATE USER IF NOT EXISTS '$ORANGEHRM_DB_USER'@'%' IDENTIFIED BY '$ORANGEHRM_DB_PASSWORD';
GRANT SELECT, INSERT, UPDATE, DELETE ON orangehrm.* TO '$ORANGEHRM_DB_USER'@'%';
SQL

curl --fail --silent --show-error --retry 10 --retry-connrefused "$ORANGEHRM_BASE_URL/auth/login" >/dev/null
if [[ -n "${GITHUB_ENV:-}" && -z "${PLAYGROUND_ENV_FILE:-}" ]]; then
  for variable in ORANGEHRM_ADMIN_PASSWORD ORANGEHRM_DB_PASSWORD; do
    echo "::add-mask::${!variable}"
  done
  for variable in ORANGEHRM_BASE_URL ORANGEHRM_ADMIN_USER ORANGEHRM_ADMIN_PASSWORD ORANGEHRM_DB_USER ORANGEHRM_DB_PASSWORD ORANGEHRM_DB_PORT; do
    printf '%s=%s\n' "$variable" "${!variable}" >> "$GITHUB_ENV"
  done
fi
printf 'OrangeHRM 5.9.1 is ready at %s\n' "$ORANGEHRM_BASE_URL"
