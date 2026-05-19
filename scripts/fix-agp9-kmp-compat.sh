#!/usr/bin/env bash
set -euo pipefail

# Täby Basket AGP 9 + Kotlin Multiplatform compatibility fix.
#
# AGP 9 does not allow com.android.application and
# org.jetbrains.kotlin.multiplatform in the same Gradle module under the new
# Android DSL / built-in Kotlin mode.
#
# For this MVP single-module KMP app, we temporarily opt out of the AGP 9 new
# behavior. Longer term, migrate to separate modules:
#   - :composeApp / :shared using com.android.kotlin.multiplatform.library
#   - :androidApp using com.android.application
#
# Run from anywhere inside the repo:
#   ./scripts/fix-agp9-kmp-compat.sh

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
PROPS_FILE="$ROOT_DIR/gradle.properties"

set_prop() {
  local key="$1"
  local value="$2"

  if [[ -f "$PROPS_FILE" ]] && grep -qE "^[[:space:]]*${key}=" "$PROPS_FILE"; then
    sed -i.bak -E "s|^[[:space:]]*${key}=.*|${key}=${value}|" "$PROPS_FILE"
  else
    printf '%s=%s\n' "$key" "$value" >> "$PROPS_FILE"
  fi
}

touch "$PROPS_FILE"

# Standard Android/Kotlin Gradle settings
set_prop "org.gradle.jvmargs" "-Xmx4096m -Dfile.encoding=UTF-8"
set_prop "kotlin.code.style" "official"
set_prop "android.useAndroidX" "true"
set_prop "android.nonTransitiveRClass" "true"

# AGP 9 temporary compatibility mode for single-module KMP + Android app plugin
set_prop "android.builtInKotlin" "false"
set_prop "android.newDsl" "false"

rm -f "$PROPS_FILE.bak"

echo "Updated $PROPS_FILE"
echo
echo "Important AGP 9 compatibility flags are now set:"
echo "  android.builtInKotlin=false"
echo "  android.newDsl=false"
echo
echo "Now run:"
echo "  make android-install"
