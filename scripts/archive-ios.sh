#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
XCODE_PROJECT="$ROOT_DIR/iosApp/iosApp.xcodeproj"
SCHEME="${IOS_SCHEME:-iosApp}"
CONFIGURATION="${CONFIGURATION:-Release}"
ARCHIVE_PATH="${ARCHIVE_PATH:-$ROOT_DIR/build/ios/$SCHEME.xcarchive}"
EXPORT_PATH="${EXPORT_PATH:-$ROOT_DIR/build/ios/export}"
EXPORT_OPTIONS="${EXPORT_OPTIONS:-$ROOT_DIR/iosApp/exportOptions.plist}"

if [[ "$(uname -s)" != "Darwin" ]]; then
  echo "ERROR: iPhone archive/IPA builds require macOS with Xcode installed." >&2
  exit 1
fi

if [[ ! -d "$XCODE_PROJECT" ]]; then
  echo "ERROR: $XCODE_PROJECT not found." >&2
  echo "Add/open an Xcode iOS project before creating .xcarchive or .ipa files." >&2
  exit 1
fi

mkdir -p "$(dirname "$ARCHIVE_PATH")" "$EXPORT_PATH"

xcodebuild \
  -project "$XCODE_PROJECT" \
  -scheme "$SCHEME" \
  -configuration "$CONFIGURATION" \
  -sdk iphoneos \
  -destination "generic/platform=iOS" \
  -archivePath "$ARCHIVE_PATH" \
  archive

xcodebuild \
  -exportArchive \
  -archivePath "$ARCHIVE_PATH" \
  -exportPath "$EXPORT_PATH" \
  -exportOptionsPlist "$EXPORT_OPTIONS"

echo "IPA export path: $EXPORT_PATH"
