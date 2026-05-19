#!/usr/bin/env bash
set -euo pipefail

# Täby Basket mobile - one-command Android/KMP dev setup.
# Installs project-local Gradle, Android command-line tools, Android SDK packages,
# accepts Android SDK licenses, writes local.properties, and prints shell env setup.
#
# Linux: can build Android APKs.
# macOS: can build Android APKs + iOS when Xcode is installed separately.
# iOS/iPhone builds cannot be installed by this script on Linux; Apple requires macOS + Xcode.

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
TOOLS_DIR="${TOOLS_DIR:-$ROOT_DIR/.tools}"
GRADLE_VERSION="${GRADLE_VERSION:-9.4.1}"
ANDROID_API_LEVEL="${ANDROID_API_LEVEL:-36}"
ANDROID_BUILD_TOOLS="${ANDROID_BUILD_TOOLS:-36.0.0}"
ANDROID_HOME="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}}"
ANDROID_SDK_ROOT="$ANDROID_HOME"
WITH_EMULATOR="false"
INSTALL_SYSTEM_PACKAGES="false"
UPDATE_SHELL_RC="false"

while [[ $# -gt 0 ]]; do
  case "$1" in
    --with-emulator)
      WITH_EMULATOR="true"
      shift
      ;;
    --install-system)
      INSTALL_SYSTEM_PACKAGES="true"
      shift
      ;;
    --update-shell-rc)
      UPDATE_SHELL_RC="true"
      shift
      ;;
    --help|-h)
      cat <<USAGE
Usage: ./scripts/setup-dev-tools.sh [options]

Options:
  --with-emulator      Also install Android emulator + a Google APIs system image.
  --install-system     Try to install missing OS packages using apt + sudo on Debian/Ubuntu.
  --update-shell-rc    Append source .env.android to ~/.bashrc or ~/.zshrc.

Environment overrides:
  GRADLE_VERSION=9.4.1
  ANDROID_API_LEVEL=36
  ANDROID_BUILD_TOOLS=36.0.0
  ANDROID_HOME=$HOME/Android/Sdk
  TOOLS_DIR=$ROOT_DIR/.tools
  ANDROID_CMDLINE_TOOLS_URL=https://...
USAGE
      exit 0
      ;;
    *)
      echo "Unknown option: $1" >&2
      exit 1
      ;;
  esac
done

msg() { printf '\n\033[1;34m%s\033[0m\n' "$1"; }
warn() { printf '\033[1;33mWARNING:\033[0m %s\n' "$1" >&2; }
err() { printf '\033[1;31mERROR:\033[0m %s\n' "$1" >&2; }

require_command() {
  local cmd="$1"
  command -v "$cmd" >/dev/null 2>&1
}

install_system_packages_if_requested() {
  local missing=("$@")
  if [[ ${#missing[@]} -eq 0 ]]; then
    return 0
  fi

  if [[ "$INSTALL_SYSTEM_PACKAGES" == "true" && "$(uname -s)" == "Linux" && -f /etc/debian_version ]]; then
    if ! command -v sudo >/dev/null 2>&1; then
      err "sudo is required for --install-system, but sudo was not found. Missing: ${missing[*]}"
      exit 1
    fi
    msg "Installing missing system packages: ${missing[*]}"
    sudo apt-get update
    sudo apt-get install -y "${missing[@]}"
  else
    err "Missing required commands/packages: ${missing[*]}"
    echo "Install them manually, or rerun with: ./scripts/setup-dev-tools.sh --install-system" >&2
    exit 1
  fi
}

check_prerequisites() {
  msg "Checking prerequisites"

  local missing=()
  for cmd in curl unzip python3; do
    if ! require_command "$cmd"; then
      missing+=("$cmd")
    fi
  done
  install_system_packages_if_requested "${missing[@]}"

  if ! require_command java; then
    if [[ "$INSTALL_SYSTEM_PACKAGES" == "true" && "$(uname -s)" == "Linux" && -f /etc/debian_version ]]; then
      msg "Installing OpenJDK 21"
      sudo apt-get update
      sudo apt-get install -y openjdk-21-jdk
    else
      err "Java was not found. Install JDK 17+ first, or rerun with --install-system on Ubuntu/Debian."
      exit 1
    fi
  fi

  local java_major
  java_major="$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | awk -F. '{ if ($1 == "1") print $2; else print $1 }')"
  if [[ -z "$java_major" || "$java_major" -lt 17 ]]; then
    err "JDK 17+ is required. Detected Java major version: ${java_major:-unknown}"
    exit 1
  fi
  echo "Java OK: major version $java_major"
}

install_gradle() {
  msg "Installing project-local Gradle $GRADLE_VERSION"
  local gradle_root="$TOOLS_DIR/gradle"
  local gradle_home="$gradle_root/gradle-$GRADLE_VERSION"
  local gradle_zip="$TOOLS_DIR/downloads/gradle-$GRADLE_VERSION-bin.zip"

  if [[ -x "$gradle_home/bin/gradle" ]]; then
    echo "Gradle already installed: $gradle_home/bin/gradle"
  else
    mkdir -p "$gradle_root" "$TOOLS_DIR/downloads"
    curl -fL --retry 3 -o "$gradle_zip" "https://services.gradle.org/distributions/gradle-$GRADLE_VERSION-bin.zip"
    rm -rf "$gradle_home"
    unzip -q "$gradle_zip" -d "$gradle_root"
    echo "Gradle installed: $gradle_home/bin/gradle"
  fi

  # Create/update the wrapper so normal scripts use ./gradlew. If this fails,
  # scripts/_gradle.sh still falls back to .tools/gradle.
  msg "Creating/updating Gradle wrapper"
  (cd "$ROOT_DIR" && "$gradle_home/bin/gradle" wrapper --gradle-version "$GRADLE_VERSION" --distribution-type bin) || \
    warn "Could not create Gradle wrapper now. Build scripts will use project-local Gradle instead."
}

host_os_for_android_tools() {
  case "$(uname -s)" in
    Linux) echo "linux" ;;
    Darwin) echo "macosx" ;;
    *)
      err "Unsupported OS for this bash setup script: $(uname -s)"
      exit 1
      ;;
  esac
}

resolve_cmdline_tools_url() {
  local host_os="$1"

  if [[ -n "${ANDROID_CMDLINE_TOOLS_URL:-}" ]]; then
    echo "$ANDROID_CMDLINE_TOOLS_URL"
    return 0
  fi

  python3 - "$host_os" <<'PY'
import sys
import urllib.request
import xml.etree.ElementTree as ET

host_os = sys.argv[1]
manifest_url = "https://dl.google.com/android/repository/repository2-1.xml"
base_url = "https://dl.google.com/android/repository/"

def local_name(tag):
    return tag.split('}', 1)[-1]

with urllib.request.urlopen(manifest_url, timeout=30) as response:
    xml_bytes = response.read()

root = ET.fromstring(xml_bytes)
for pkg in root.iter():
    if local_name(pkg.tag) != "remotePackage" or pkg.attrib.get("path") != "cmdline-tools;latest":
        continue
    for archive in pkg.iter():
        if local_name(archive.tag) != "archive":
            continue
        current_host = None
        url = None
        for child in archive.iter():
            name = local_name(child.tag)
            text = (child.text or "").strip()
            if name == "host-os":
                current_host = text
            elif name == "url":
                url = text
        if current_host == host_os and url:
            print(base_url + url)
            sys.exit(0)

raise SystemExit(f"Could not resolve Android command-line tools URL for host-os={host_os}")
PY
}

install_android_sdk() {
  msg "Installing Android SDK command-line tools and packages"
  local host_os sdkmanager_path cmdline_dir zip_path temp_dir url
  host_os="$(host_os_for_android_tools)"
  cmdline_dir="$ANDROID_HOME/cmdline-tools/latest"
  sdkmanager_path="$cmdline_dir/bin/sdkmanager"

  mkdir -p "$ANDROID_HOME" "$TOOLS_DIR/downloads" "$HOME/.android"
  touch "$HOME/.android/repositories.cfg"

  if [[ ! -x "$sdkmanager_path" ]]; then
    url="$(resolve_cmdline_tools_url "$host_os")"
    echo "Downloading Android command-line tools: $url"
    zip_path="$TOOLS_DIR/downloads/android-commandline-tools.zip"
    temp_dir="$(mktemp -d)"
    curl -fL --retry 3 -o "$zip_path" "$url"
    unzip -q "$zip_path" -d "$temp_dir"

    rm -rf "$cmdline_dir"
    mkdir -p "$cmdline_dir"
    if [[ -d "$temp_dir/cmdline-tools" ]]; then
      cp -R "$temp_dir/cmdline-tools/." "$cmdline_dir/"
    else
      cp -R "$temp_dir/." "$cmdline_dir/"
    fi
    rm -rf "$temp_dir"
  else
    echo "Android command-line tools already installed: $sdkmanager_path"
  fi

  export ANDROID_HOME ANDROID_SDK_ROOT
  export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$cmdline_dir/bin:$PATH"

  # Licenses may return non-zero when no new licenses are present; do not fail the setup for that.
  yes | "$sdkmanager_path" --sdk_root="$ANDROID_HOME" --licenses >/dev/null || true

  local packages=(
    "cmdline-tools;latest"
    "platform-tools"
    "platforms;android-$ANDROID_API_LEVEL"
    "build-tools;$ANDROID_BUILD_TOOLS"
  )

  if [[ "$WITH_EMULATOR" == "true" ]]; then
    packages+=(
      "emulator"
      "system-images;android-$ANDROID_API_LEVEL;google_apis;x86_64"
    )
  fi

  "$sdkmanager_path" --sdk_root="$ANDROID_HOME" --install "${packages[@]}"

  cat > "$ROOT_DIR/local.properties" <<EOF_LOCAL
sdk.dir=$ANDROID_HOME
EOF_LOCAL

  echo "Android SDK installed/configured at: $ANDROID_HOME"
}

write_env_file() {
  msg "Writing project environment file"
  local gradle_home="$TOOLS_DIR/gradle/gradle-$GRADLE_VERSION"
  cat > "$ROOT_DIR/.env.android" <<EOF_ENV
# Source this file before building Täby Basket from a fresh terminal:
# source "$ROOT_DIR/.env.android"
export ANDROID_HOME="$ANDROID_HOME"
export ANDROID_SDK_ROOT="$ANDROID_HOME"
export PATH="$gradle_home/bin:$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$ANDROID_HOME/cmdline-tools/latest/bin:\$PATH"
EOF_ENV

  echo "Created: $ROOT_DIR/.env.android"

  if [[ "$UPDATE_SHELL_RC" == "true" ]]; then
    local shell_rc="$HOME/.bashrc"
    if [[ -n "${ZSH_VERSION:-}" || "${SHELL:-}" == *zsh ]]; then
      shell_rc="$HOME/.zshrc"
    fi
    local marker="source \"$ROOT_DIR/.env.android\""
    if ! grep -Fq "$marker" "$shell_rc" 2>/dev/null; then
      echo "" >> "$shell_rc"
      echo "# Täby Basket Android/KMP build env" >> "$shell_rc"
      echo "$marker" >> "$shell_rc"
      echo "Updated: $shell_rc"
    else
      echo "Shell rc already contains project env source: $shell_rc"
    fi
  fi
}

print_next_steps() {
  msg "Setup complete"
  cat <<EOF_NEXT
Run these commands:

  source "$ROOT_DIR/.env.android"
  make env
  make android-debug
  make android-install

If you do not have a physical Android device connected:

  make setup-emulator
  make emulator-start
  make android-install

Or build + start emulator + install in one command:

  make android-run

Notes:
- Android builds now use Gradle $GRADLE_VERSION, which is required by Android Gradle Plugin 9.2.x.
- iPhone/iOS builds still require macOS + Xcode. On Linux you can only build/test the Android target.
- If adb is not available in a new terminal, source .env.android again or run with --update-shell-rc.
EOF_NEXT
}

check_prerequisites
install_gradle
install_android_sdk
write_env_file
print_next_steps

# Apply AGP 9 compatibility flags for this single-module KMP MVP.
"$ROOT_DIR/scripts/fix-agp9-kmp-compat.sh"
