#!/usr/bin/env bash
# Kept for old commands and docs. The checks live in find_tells.py.
# Usage: bash find_tells.sh [project-root]
HERE="$(cd "$(dirname "$0")" && pwd)"
if command -v python3 >/dev/null 2>&1; then exec python3 "$HERE/find_tells.py" "$@"; fi
exec python "$HERE/find_tells.py" "$@"
