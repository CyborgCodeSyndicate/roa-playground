#!/usr/bin/env bash
# Prepares a machine without a Maven token and without the shared test server, such as a
# Claude cloud session: the ROA libraries, OrangeHRM and a browser. Needs Docker, Java 21
# and Maven. Safe to run again; it skips what is there.
set -euo pipefail
cd "$(dirname "$0")"

VERSION=$(sed -n '/<parent>/,/<\/parent>/s/.*<version>\(.*\)<\/version>.*/\1/p' ../pom.xml)

if [ ! -d "$HOME/.m2/repository/io/cyborgcode/roa/roa-parent/$VERSION" ]; then
  echo "Building the ROA libraries $VERSION from their public source (about 2 minutes)"
  source=$(mktemp -d)
  git clone -q https://github.com/CyborgCodeSyndicate/roa-libraries "$source"
  case "$VERSION" in
    *-SNAPSHOT-*)
      # 0.0.0-SNAPSHOT-<commit>-<run>: the source says 0.0.0, the version is set when it is published.
      commit=${VERSION#*-SNAPSHOT-}
      git -C "$source" checkout -q --detach "${commit%%-*}"
      grep -rlF '<version>0.0.0</version>' --include=pom.xml "$source" | xargs sed -i "s#<version>0\.0\.0</version>#<version>$VERSION</version>#"
      ;;
    *) git -C "$source" checkout -q --detach "v$VERSION" ;;
  esac
  mvn -q -B -f "$source/pom.xml" install -Dmaven.test.skip=true -DskipTests -Dspotbugs.skip=true > "$source.log" 2>&1 \
    || { tail -40 "$source.log"; exit 1; }
  rm -rf "$source"
fi

if ! docker info > /dev/null 2>&1; then
  echo "Starting Docker"
  nohup dockerd > /tmp/dockerd.log 2>&1 &
  for _ in $(seq 30); do docker info > /dev/null 2>&1 && break; sleep 1; done
fi

echo "Starting OrangeHRM and a browser"
docker compose up -d --quiet-pull
if ! docker compose exec -T app test -f lib/confs/Conf.php; then
  docker compose cp install.yaml app:/var/www/html/installer/cli_install_config.yaml
  docker compose exec -T app php installer/cli_install.php
fi

for _ in $(seq 60); do
  curl -sf http://127.0.0.1:8089/web/index.php/auth/login > /dev/null && curl -sf http://127.0.0.1:4444/status | grep -q '"ready": true' && ready=1 && break
  sleep 1
done
[ "${ready:-}" ] || { docker compose ps; echo "OrangeHRM or the browser did not start"; exit 1; }

echo "Ready: http://127.0.0.1:8089/web/index.php. Run tests with: mvn -B -f orange-ui-tests/pom.xml test -Pe2e,dev"
