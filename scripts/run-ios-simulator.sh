#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SCHEME="${IOS_SCHEME:-iosApp}"
SIMULATOR_NAME="${IOS_SIMULATOR_NAME:-iPhone 15}"
XCODE_PROJECT="$ROOT_DIR/iosApp/iosApp.xcodeproj"

if [[ "$(uname -s)" != "Darwin" ]]; then
  echo "ERROR: iOS simulator requires macOS with Xcode." >&2
  exit 1
fi

if [[ ! -d "$XCODE_PROJECT" ]]; then
  echo "ERROR: $XCODE_PROJECT not found." >&2
  echo "The current MVP contains Swift iOS sources, but still needs an Xcode project for simulator launch." >&2
  exit 1
fi

xcodebuild \
  -project "$XCODE_PROJECT" \
  -scheme "$SCHEME" \
  -configuration Debug \
  -sdk iphonesimulator \
  -destination "platform=iOS Simulator,name=$SIMULATOR_NAME" \
  build

echo "Built for simulator: $SIMULATOR_NAME"
echo "Open Xcode to run, or install/launch the built .app with simctl if needed."
