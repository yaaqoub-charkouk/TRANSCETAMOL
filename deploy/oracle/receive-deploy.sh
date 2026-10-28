#!/usr/bin/env bash
# Installed outside the checkout and bound to a restricted GitHub Actions SSH key.
set -euo pipefail
ROOT=/home/ubuntu/transcetamol
if [[ ! ${SSH_ORIGINAL_COMMAND:-} =~ ^deploy\ ([0-9a-f]{40})$ ]]; then
  echo 'Only deploy <commit SHA> is allowed.' >&2
  exit 1
fi
sha=${BASH_REMATCH[1]}
exec 9>"$ROOT/deploy.lock"
flock -n 9 || { echo 'Another deployment is running.' >&2; exit 1; }
release="$ROOT/releases/$sha"
mkdir -p "$release"
archive=$(mktemp "$ROOT/incoming.XXXXXX")
trap 'rm -f "$archive"' EXIT
cat > "$archive"
python3 - "$archive" "$release" <<'PY'
import sys, tarfile
with tarfile.open(sys.argv[1]) as archive:
    for entry in archive.getmembers():
        if entry.name.startswith('/') or '..' in entry.name.split('/') or entry.issym() or entry.islnk() or entry.isdev():
            raise SystemExit('Unsafe archive entry')
    archive.extractall(sys.argv[2])
PY
bash "$release/deploy/oracle/apply.sh" "$sha"
