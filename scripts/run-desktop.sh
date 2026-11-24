#!/usr/bin/env bash
# Ejecuta la app de escritorio (Compose Desktop).
set -euo pipefail
cd "$(dirname "$0")/.."
exec ./gradlew :desktopApp:run "$@"
