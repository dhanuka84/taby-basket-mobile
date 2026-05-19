#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
BUILD_FILE="$ROOT_DIR/composeApp/build.gradle.kts"
LOCALIZATION_FILE="$ROOT_DIR/composeApp/src/commonMain/kotlin/se/tabybasket/app/ui/Localization.kt"
APP_FILE="$ROOT_DIR/composeApp/src/commonMain/kotlin/se/tabybasket/app/ui/TabyBasketApp.kt"
IOS_BUILD_FILE="$ROOT_DIR/scripts/build-ios.sh"

python3 - <<PY
from pathlib import Path
build = Path(r"$BUILD_FILE")
s = build.read_text()
old = '''    listOf(\n        iosX64(),\n        iosArm64(),\n        iosSimulatorArm64()\n    ).forEach { iosTarget ->\n        iosTarget.binaries.framework {\n            baseName = "ComposeApp"\n            isStatic = true\n        }\n    }'''
new = '''    // Compose Multiplatform dependencies in this setup are resolved for\n    // iosArm64 and iosSimulatorArm64. Keep iosX64 opt-in to avoid Linux/Android\n    // builds failing dependency resolution for the old Intel simulator target.\n    val iosTargets = mutableListOf(\n        iosArm64(),\n        iosSimulatorArm64()\n    )\n    if (providers.gradleProperty("enableIosX64").orNull == "true") {\n        iosTargets += iosX64()\n    }\n\n    iosTargets.forEach { iosTarget ->\n        iosTarget.binaries.framework {\n            baseName = "ComposeApp"\n            isStatic = true\n        }\n    }'''
if old in s:
    build.write_text(s.replace(old, new))
else:
    print("composeApp/build.gradle.kts already patched or pattern not found; skipping iOS target patch")

loc = Path(r"$LOCALIZATION_FILE")
s = loc.read_text()
if 'val language get() = if (sv) "Språk" else "Language"' in s:
    loc.write_text(s.replace('val language get() = if (sv) "Språk" else "Language"', 'val languageLabel get() = if (sv) "Språk" else "Language"'))
else:
    print("Localization.kt already patched or pattern not found; skipping language label patch")

app = Path(r"$APP_FILE")
s = app.read_text()
if 'Text(t.language, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = ClubNavy)' in s:
    app.write_text(s.replace('Text(t.language, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = ClubNavy)', 'Text(t.languageLabel, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = ClubNavy)'))
else:
    print("TabyBasketApp.kt already patched or pattern not found; skipping usage patch")

ios = Path(r"$IOS_BUILD_FILE")
s = ios.read_text()
old = '''  if [[ "$arch" == "arm64" ]]; then\n    run_gradle ":composeApp:linkDebugFrameworkIosSimulatorArm64"\n    echo "Framework: composeApp/build/bin/iosSimulatorArm64/debugFramework/ComposeApp.framework"\n  else\n    run_gradle ":composeApp:linkDebugFrameworkIosX64"\n    echo "Framework: composeApp/build/bin/iosX64/debugFramework/ComposeApp.framework"\n  fi'''
new = '''  if [[ "$arch" == "arm64" ]]; then\n    run_gradle ":composeApp:linkDebugFrameworkIosSimulatorArm64"\n    echo "Framework: composeApp/build/bin/iosSimulatorArm64/debugFramework/ComposeApp.framework"\n  else\n    echo "ERROR: iosX64 simulator builds are disabled by default because the current Compose dependencies fail to resolve for iosX64." >&2\n    echo "Use an Apple Silicon Mac for simulator builds, build a real iPhone target with './scripts/build-ios.sh device'," >&2\n    echo "or try again with: ./gradlew -PenableIosX64=true :composeApp:linkDebugFrameworkIosX64" >&2\n    exit 1\n  fi'''
if old in s:
    ios.write_text(s.replace(old, new))
else:
    print("scripts/build-ios.sh already patched or pattern not found; skipping")
PY

echo "Applied iOS target + localization build fixes."
