#!/usr/bin/env bash
set -euo pipefail

# Creates an Android Virtual Device for running the Täby Basket app.
# Usage:
#   ./scripts/create-android-emulator.sh
# Optional env:
#   AVD_NAME=TabyBasketPixel
#   ANDROID_API_LEVEL=36
#   ANDROID_DEVICE=pixel_6

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
AVD_NAME="${AVD_NAME:-TabyBasketPixel}"
ANDROID_API_LEVEL="${ANDROID_API_LEVEL:-36}"
ANDROID_DEVICE="${ANDROID_DEVICE:-pixel_6}"

SDK_DIR="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
if [[ -z "$SDK_DIR" && -f "$ROOT_DIR/local.properties" ]]; then
  SDK_DIR="$(grep '^sdk.dir=' "$ROOT_DIR/local.properties" | cut -d= -f2- || true)"
fi
if [[ -z "$SDK_DIR" ]]; then
  echo "ERROR: Android SDK path not found. Run: make setup" >&2
  exit 1
fi

SDKMANAGER="$SDK_DIR/cmdline-tools/latest/bin/sdkmanager"
AVDMANAGER="$SDK_DIR/cmdline-tools/latest/bin/avdmanager"
if [[ ! -x "$SDKMANAGER" || ! -x "$AVDMANAGER" ]]; then
  echo "ERROR: Android command-line tools were not found." >&2
  echo "Run: make setup" >&2
  exit 1
fi

export ANDROID_HOME="$SDK_DIR"
export ANDROID_SDK_ROOT="$SDK_DIR"
export PATH="$SDK_DIR/platform-tools:$SDK_DIR/emulator:$SDK_DIR/cmdline-tools/latest/bin:$PATH"

HOST_ARCH="$(uname -m)"
case "$HOST_ARCH" in
  x86_64|amd64)
    ABI="x86_64"
    ;;
  arm64|aarch64)
    ABI="arm64-v8a"
    ;;
  *)
    echo "ERROR: Unsupported host CPU architecture for automatic emulator setup: $HOST_ARCH" >&2
    exit 1
    ;;
esac

SYSTEM_IMAGE="system-images;android-${ANDROID_API_LEVEL};google_apis;${ABI}"

if [[ "$(uname -s)" == "Linux" && "$ABI" == "x86_64" && ! -e /dev/kvm ]]; then
  echo "WARNING: /dev/kvm was not found. Android Emulator may be very slow or fail to start." >&2
  echo "On Ubuntu/Debian, install/enable KVM virtualization, or use a physical Android device." >&2
fi

echo "Installing emulator dependencies for API $ANDROID_API_LEVEL ($ABI)..."
yes | "$SDKMANAGER" --sdk_root="$SDK_DIR" --licenses >/dev/null || true
"$SDKMANAGER" --sdk_root="$SDK_DIR" --install \
  "platform-tools" \
  "emulator" \
  "platforms;android-${ANDROID_API_LEVEL}" \
  "$SYSTEM_IMAGE"

if "$AVDMANAGER" list avd | grep -q "Name: $AVD_NAME"; then
  echo "AVD already exists: $AVD_NAME"
else
  echo "Creating AVD: $AVD_NAME"
  echo "no" | "$AVDMANAGER" create avd \
    --force \
    --name "$AVD_NAME" \
    --package "$SYSTEM_IMAGE" \
    --device "$ANDROID_DEVICE"
fi

echo
"$AVDMANAGER" list avd | sed -n "/Name: $AVD_NAME/,+5p"
echo
cat <<NEXT
Emulator is ready.
Start it with:
  make emulator-start

Or build + start + install in one command:
  make android-run
NEXT
