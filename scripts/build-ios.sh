#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
source "$ROOT_DIR/scripts/_gradle.sh"

TARGET="${1:-simulator}"
CONFIGURATION="${CONFIGURATION:-Debug}"
SCHEME="${IOS_SCHEME:-iosApp}"
XCODE_PROJECT="$ROOT_DIR/iosApp/iosApp.xcodeproj"

if [[ "$(uname -s)" != "Darwin" ]]; then
  echo "ERROR: iPhone/iOS builds require macOS with Xcode installed." >&2
  echo "You can still build Android on Linux/Windows using ./scripts/build-android.sh." >&2
  exit 1
fi

if ! command -v xcodebuild >/dev/null 2>&1; then
  echo "ERROR: xcodebuild was not found. Install Xcode from the App Store." >&2
  exit 1
fi

build_framework_simulator() {
  local arch
  arch="$(uname -m)"
  if [[ "$arch" == "arm64" ]]; then
    run_gradle ":composeApp:linkDebugFrameworkIosSimulatorArm64"
    echo "Framework: composeApp/build/bin/iosSimulatorArm64/debugFramework/ComposeApp.framework"
  else
    echo "ERROR: iosX64 simulator builds are disabled by default because the current Compose dependencies fail to resolve for iosX64." >&2
    echo "Use an Apple Silicon Mac for simulator builds, build a real iPhone target with './scripts/build-ios.sh device'," >&2
    echo "or try again with: ./gradlew -PenableIosX64=true :composeApp:linkDebugFrameworkIosX64" >&2
    exit 1
  fi
}

build_framework_device() {
  run_gradle ":composeApp:linkReleaseFrameworkIosArm64"
  echo "Framework: composeApp/build/bin/iosArm64/releaseFramework/ComposeApp.framework"
}

build_xcode_if_available() {
  local sdk="$1"
  local destination="$2"

  if [[ -d "$XCODE_PROJECT" ]]; then
    echo "Building iOS app using Xcode project..."
    xcodebuild \
      -project "$XCODE_PROJECT" \
      -scheme "$SCHEME" \
      -configuration "$CONFIGURATION" \
      -sdk "$sdk" \
      -destination "$destination" \
      build
  else
    echo
echo "No iosApp/iosApp.xcodeproj found yet."
echo "Built the Kotlin/Compose iOS framework only."
echo "Open the project in Android Studio/KMP wizard or add an Xcode project to package a runnable iPhone app."
  fi
}

case "$TARGET" in
  simulator|sim)
    echo "Building iOS simulator framework..."
    build_framework_simulator
    build_xcode_if_available "iphonesimulator" "platform=iOS Simulator,name=${IOS_SIMULATOR_NAME:-iPhone 15}"
    ;;
  device|iphone)
    echo "Building iOS device framework..."
    build_framework_device
    build_xcode_if_available "iphoneos" "generic/platform=iOS"
    ;;
  all)
    "$0" simulator
    "$0" device
    ;;
  *)
    echo "Usage: ./scripts/build-ios.sh [simulator|device|all]" >&2
    exit 1
    ;;
esac

echo
echo "iOS build step finished."
