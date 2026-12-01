#!/usr/bin/env bash
set -euo pipefail

build_dir=$1
selectors=${2:-}
setup_dir=$(cd "$(dirname "$0")" && pwd)
mkdir -p "$build_dir"
umask 077

# The Grid runs in a separate Docker network. The runner and its Chrome
# containers can both reach the host's Docker bridge address.
export PLAYGROUND_HTTP_BIND
PLAYGROUND_HTTP_BIND=$(docker network inspect bridge -f '{{(index .IPAM.Config 0).Gateway}}')
test -n "$PLAYGROUND_HTTP_BIND"
export PLAYGROUND_COMPOSE_PROJECT=roa-playground-ci
export PLAYGROUND_ENV_FILE="$build_dir/ci-fixture.env"
COMPOSE_PROGRESS=plain bash "$setup_dir/start.sh"
source "$PLAYGROUND_ENV_FILE"

{
  printf 'ORANGEHRM_BASE_URL=http://%s:%s/web/index.php\n' "$PLAYGROUND_HTTP_BIND" "$PLAYGROUND_HTTP_PORT"
  for name in ORANGEHRM_ADMIN_USER ORANGEHRM_ADMIN_PASSWORD ORANGEHRM_DB_USER ORANGEHRM_DB_PASSWORD ORANGEHRM_DB_PORT; do
    printf '%s=%s\n' "$name" "${!name}"
  done
} > "$build_dir/ci-fixture.properties"

if [[ -z "$selectors" || "$selectors" == *NativeInterceptionTest* ]]; then
  chrome_dir="${RUNNER_TEMP:-$build_dir}/roa-chrome-148"
  bash "$setup_dir/chrome-linux.sh" "$chrome_dir"
  {
    printf 'ORANGEHRM_CHROME_BINARY=%s/chrome-linux64/chrome\n' "$chrome_dir"
    printf 'ORANGEHRM_CHROMEDRIVER_BINARY=%s/chromedriver-linux64/chromedriver\n' "$chrome_dir"
  } >> "$build_dir/ci-fixture.properties"
fi
