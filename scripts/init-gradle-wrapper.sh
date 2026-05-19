#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
GRADLE_VERSION="${GRADLE_VERSION:-9.4.1}"

if ! command -v gradle >/dev/null 2>&1; then
  echo "ERROR: A system Gradle install is required once to create the wrapper." >&2
  echo "Install Gradle, then run this script again." >&2
  exit 1
fi

cd "$ROOT_DIR"
gradle wrapper --gradle-version "$GRADLE_VERSION" --distribution-type bin

echo "Gradle wrapper created. Use ./gradlew from now on."
