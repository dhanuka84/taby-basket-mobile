#!/usr/bin/env bash
# Shared helper for build scripts.
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

find_gradle() {
  local local_gradle
  local_gradle="$(find "$ROOT_DIR/.tools/gradle" -maxdepth 2 -type f -path "*/bin/gradle" 2>/dev/null | sort -V | tail -n 1 || true)"

  if [[ -x "$ROOT_DIR/gradlew" ]]; then
    echo "$ROOT_DIR/gradlew"
  elif [[ -n "$local_gradle" && -x "$local_gradle" ]]; then
    echo "$local_gradle"
  elif command -v gradle >/dev/null 2>&1; then
    echo "gradle"
  else
    echo "ERROR: Gradle was not found." >&2
    echo "Run ./scripts/setup-dev-tools.sh to install project-local Gradle and Android SDK tools." >&2
    exit 1
  fi
}

run_gradle() {
  local gradle_bin
  gradle_bin="$(find_gradle)"
  cd "$ROOT_DIR"
  "$gradle_bin" "$@"
}
