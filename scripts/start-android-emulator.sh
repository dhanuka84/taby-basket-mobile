#!/usr/bin/env bash
set -euo pipefail

# Starts the project Android emulator and waits until Android has booted.
# Usage:
#   ./scripts/start-android-emulator.sh [--headless]
# Optional env:
#   AVD_NAME=TabyBasketPixel
#   EMULATOR_WAIT_SECONDS=180

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
AVD_NAME="${AVD_NAME:-TabyBasketPixel}"
WAIT_SECONDS="${EMULATOR_WAIT_SECONDS:-180}"
HEADLESS="false"

while [[ $# -gt 0 ]]; do
  case "$1" in
    --headless|--no-window)
      HEADLESS="true"
      shift
      ;;
    --help|-h)
      echo "Usage: ./scripts/start-android-emulator.sh [--headless]"
      exit 0
      ;;
    *)
      echo "Unknown option: $1" >&2
      exit 1
      ;;
  esac
done

SDK_DIR="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
if [[ -z "$SDK_DIR" && -f "$ROOT_DIR/local.properties" ]]; then
  SDK_DIR="$(grep '^sdk.dir=' "$ROOT_DIR/local.properties" | cut -d= -f2- || true)"
fi
if [[ -z "$SDK_DIR" ]]; then
  echo "ERROR: Android SDK path not found. Run: make setup" >&2
  exit 1
fi

export ANDROID_HOME="$SDK_DIR"
export ANDROID_SDK_ROOT="$SDK_DIR"
export PATH="$SDK_DIR/platform-tools:$SDK_DIR/emulator:$SDK_DIR/cmdline-tools/latest/bin:$PATH"

ADB_BIN="$SDK_DIR/platform-tools/adb"
EMULATOR_BIN="$SDK_DIR/emulator/emulator"
AVDMANAGER="$SDK_DIR/cmdline-tools/latest/bin/avdmanager"

if [[ ! -x "$ADB_BIN" || ! -x "$EMULATOR_BIN" || ! -x "$AVDMANAGER" ]]; then
  echo "ERROR: adb/emulator/avdmanager not found. Run: make setup-emulator" >&2
  exit 1
fi

if ! "$AVDMANAGER" list avd | grep -q "Name: $AVD_NAME"; then
  echo "AVD '$AVD_NAME' not found. Creating it first..."
  "$ROOT_DIR/scripts/create-android-emulator.sh"
fi

if "$ADB_BIN" devices | awk 'NR>1 && $2=="device" {found=1} END {exit found?0:1}'; then
  echo "An Android device/emulator is already connected."
  "$ADB_BIN" devices
  exit 0
fi

EMU_ARGS=("-avd" "$AVD_NAME" "-no-snapshot-load")
if [[ "$HEADLESS" == "true" || -z "${DISPLAY:-}" ]]; then
  EMU_ARGS+=("-no-window" "-no-audio")
fi

echo "Starting emulator: $AVD_NAME"
echo "Log: /tmp/taby-basket-emulator.log"
nohup "$EMULATOR_BIN" "${EMU_ARGS[@]}" >/tmp/taby-basket-emulator.log 2>&1 &

"$ADB_BIN" wait-for-device

echo "Waiting for Android to finish booting..."
start_time="$(date +%s)"
while true; do
  boot_completed="$($ADB_BIN shell getprop sys.boot_completed 2>/dev/null | tr -d '\r' || true)"
  if [[ "$boot_completed" == "1" ]]; then
    "$ADB_BIN" shell input keyevent 82 >/dev/null 2>&1 || true
    echo "Emulator is ready."
    "$ADB_BIN" devices
    exit 0
  fi

  now="$(date +%s)"
  if (( now - start_time > WAIT_SECONDS )); then
    echo "ERROR: Emulator did not finish booting within ${WAIT_SECONDS}s." >&2
    echo "Check /tmp/taby-basket-emulator.log" >&2
    exit 1
  fi
  sleep 3
done
