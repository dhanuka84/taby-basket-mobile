#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
source "$ROOT_DIR/scripts/_gradle.sh"

VARIANT="${1:-debug}"

case "$VARIANT" in
  debug)
    TASK=":composeApp:assembleDebug"
    OUTPUT_HINT="composeApp/build/outputs/apk/debug/composeApp-debug.apk"
    ;;
  release)
    TASK=":composeApp:assembleRelease"
    OUTPUT_HINT="composeApp/build/outputs/apk/release/"
    ;;
  aab|bundle|bundleRelease)
    TASK=":composeApp:bundleRelease"
    OUTPUT_HINT="composeApp/build/outputs/bundle/release/composeApp-release.aab"
    ;;
  *)
    echo "Usage: ./scripts/build-android.sh [debug|release|aab]" >&2
    exit 1
    ;;
esac

echo "Building Android $VARIANT..."
run_gradle "$TASK"

echo
echo "Android build finished."
echo "Output: $ROOT_DIR/$OUTPUT_HINT"
