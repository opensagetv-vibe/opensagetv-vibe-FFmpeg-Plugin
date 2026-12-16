#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
python3 "$ROOT/workspace.py" >/dev/null
exec "$ROOT/scripts/package-release.sh" "$@"
