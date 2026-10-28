#!/usr/bin/env bash
set -euo pipefail
ROOT=/home/ubuntu/transcetamol
export DEPLOY_SHA="$1"
RELEASE="$ROOT/releases/$DEPLOY_SHA"
cd "$RELEASE"
compose() { docker compose --env-file "$ROOT/.env" -f docker-compose.yml -f deploy/oracle/compose.production.yml "$@"; }
# The environment file is generated once and stored outside releases.
set -a
source "$ROOT/.env"
set +a
python3 deploy/oracle/prepare-realm.py backend/services/keycloak/realm-export.json "$ROOT/state/realm-import.json"
chmod 644 "$ROOT/state/realm-import.json"
compose config --quiet
# Read-only validation before replacing any application container.
for archive in images/*.tar.gz; do gunzip -c "$archive" | docker load; done
previous=$(readlink "$ROOT/current" || true)
if ! compose up -d --no-build --wait --wait-timeout 600; then
  compose ps
  if [[ -n "$previous" ]]; then
    echo "Startup failed; restoring previous application images (database volumes are retained)."
    export DEPLOY_SHA="$(basename "$previous")"
    cd "$previous"
    compose up -d --no-build --wait --wait-timeout 600
  fi
  exit 1
fi
for url in "$APP_URL/healthz" "$AUTH_URL/realms/ft_transcetamol/.well-known/openid-configuration"; do
  curl --fail --silent --show-error --retry 12 --retry-all-errors --retry-delay 10 "$url" > /dev/null
done
ln -sfn "$RELEASE" "$ROOT/current"
printf '%s\n' "$DEPLOY_SHA" > "$ROOT/deployed-sha"
rm -f images/*.tar.gz
# Retain the current and immediately previous releases and their images only.
python3 - "$ROOT" "$RELEASE" "$previous" <<'PY'
import re, shutil, subprocess, sys
from pathlib import Path
root, current, previous = sys.argv[1:]
for release in (Path(root) / 'releases').iterdir():
    if str(release) in (current, previous) or not re.fullmatch(r'[0-9a-f]{40}', release.name):
        continue
    result = subprocess.run(['docker', 'image', 'ls', '--format', '{{.Repository}}:{{.Tag}}'], capture_output=True, text=True, check=True)
    images = [i for i in result.stdout.splitlines() if i.startswith('transcetamol/') and i.endswith(':' + release.name)]
    if images:
        subprocess.run(['docker', 'image', 'rm', *images], check=False)
    shutil.rmtree(release)
PY
compose ps
