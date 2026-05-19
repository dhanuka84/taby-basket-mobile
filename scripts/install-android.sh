#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
APK="$ROOT_DIR/composeApp/build/outputs/apk/debug/composeApp-debug.apk"

if [[ ! -f "$APK" ]]; then
  echo "Debug APK not found. Building it first..."
  "$ROOT_DIR/scripts/build-android.sh" debug
fi

SDK_DIR="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
if [[ -z "$SDK_DIR" && -f "$ROOT_DIR/local.properties" ]]; then
  SDK_DIR="$(grep '^sdk.dir=' "$ROOT_DIR/local.properties" | cut -d= -f2- || true)"
fi

ADB_BIN=""
if command -v adb >/dev/null 2>&1; then
  ADB_BIN="adb"
elif [[ -n "$SDK_DIR" && -x "$SDK_DIR/platform-tools/adb" ]]; then
  ADB_BIN="$SDK_DIR/platform-tools/adb"
else
  echo "ERROR: adb was not found. Run ./scripts/setup-dev-tools.sh first." >&2
  exit 1
fi

echo "Connected devices:"
"$ADB_BIN" devices

if ! "$ADB_BIN" devices | awk 'NR>1 && $2=="device" {found=1} END {exit found?0:1}'; then
  cat >&2 <<NO_DEVICE

ERROR: No Android device or emulator is connected.

Option A - start an emulator:
  make setup-emulator
  make emulator-start
  make android-install

Or do all three after setup:
  make android-run

Option B - use a physical Android phone:
  1. Enable Developer options
  2. Enable USB debugging
  3. Connect the phone with USB
  4. Accept the RSA debugging prompt on the phone
  5. Run: adb devices
  6. Run: make android-install

NO_DEVICE
  exit 1
fi

echo "Installing $APK"
"$ADB_BIN" install -r "$APK"
echo "Installed."
