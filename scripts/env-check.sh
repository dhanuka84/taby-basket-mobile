#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
source "$ROOT_DIR/scripts/_gradle.sh"

echo "Täby Basket build environment check"
echo "Project: $ROOT_DIR"
echo

echo "Java:"
if command -v java >/dev/null 2>&1; then
  java -version
else
  echo "  MISSING: Java 17+ is required."
fi

echo

echo "Gradle:"
gradle_bin=""
if gradle_bin="$(find_gradle 2>/dev/null)"; then
  "$gradle_bin" --version | sed -n '1,8p'
else
  echo "  MISSING: Run ./scripts/setup-dev-tools.sh"
fi

echo

echo "Android SDK:"
SDK_DIR="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
if [[ -z "$SDK_DIR" && -f "$ROOT_DIR/local.properties" ]]; then
  SDK_DIR="$(grep '^sdk.dir=' "$ROOT_DIR/local.properties" | cut -d= -f2- || true)"
fi

if [[ -n "$SDK_DIR" ]]; then
  echo "  SDK=$SDK_DIR"
  if [[ -x "$SDK_DIR/cmdline-tools/latest/bin/sdkmanager" ]]; then
    echo "  sdkmanager: OK"
  else
    echo "  sdkmanager: MISSING - run ./scripts/setup-dev-tools.sh"
  fi
  if [[ -x "$SDK_DIR/platform-tools/adb" ]] || command -v adb >/dev/null 2>&1; then
    echo "  adb: OK"
  else
    echo "  adb: MISSING - run ./scripts/setup-dev-tools.sh"
  fi
else
  echo "  WARNING: ANDROID_HOME / ANDROID_SDK_ROOT is not set and local.properties was not found."
  echo "  Run ./scripts/setup-dev-tools.sh"
fi

echo

echo "Xcode / iOS:"
if [[ "$(uname -s)" == "Darwin" ]]; then
  if command -v xcodebuild >/dev/null 2>&1; then
    xcodebuild -version
  else
    echo "  MISSING: Xcode command line tools are required for iPhone builds."
  fi
else
  echo "  iOS app builds require macOS + Xcode. Current OS: $(uname -s)"
fi

echo

echo "Done."
