#!/usr/bin/env bash
# Arranca el emulador Android (si no hay un dispositivo), instala la app y la abre.
# Uso: ./scripts/run-emulator.sh [nombre_avd]
# Sin argumento usa $AVD_NAME o el primer AVD disponible.
set -euo pipefail
cd "$(dirname "$0")/.."

SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$(sed -n 's/^sdk.dir=//p' local.properties 2>/dev/null)}}"
if [[ -z "$SDK" || ! -d "$SDK" ]]; then
  echo "No se encontró el Android SDK. Define ANDROID_HOME o sdk.dir en local.properties." >&2
  exit 1
fi
EMULATOR="$SDK/emulator/emulator"
ADB="$SDK/platform-tools/adb"
PACKAGE="com.force.fractals"

if ! "$ADB" devices | awk 'NR>1 && $2=="device"' | grep -q .; then
  AVD="${1:-${AVD_NAME:-$("$EMULATOR" -list-avds | head -n1)}}"
  if [[ -z "$AVD" ]]; then
    echo "No hay AVDs creados. Crea uno en Android Studio (Device Manager)." >&2
    exit 1
  fi
  echo "Iniciando emulador: $AVD"
  nohup "$EMULATOR" -avd "$AVD" >/tmp/emulator-"$AVD".log 2>&1 &
  "$ADB" wait-for-device
  until [[ "$("$ADB" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" == "1" ]]; do
    sleep 2
  done
else
  echo "Dispositivo ya conectado, se reutiliza."
fi

./gradlew :androidApp:installDebug
"$ADB" shell monkey -p "$PACKAGE" -c android.intent.category.LAUNCHER 1 >/dev/null
echo "App lanzada en el emulador."
