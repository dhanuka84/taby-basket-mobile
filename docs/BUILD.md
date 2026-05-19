# Build scripts

This project includes build scripts for the local-only Täby Basket MVP.

## Requirements

### Android

- JDK 17+
- Android Studio or Android SDK command line tools
- Gradle wrapper (`./gradlew`) or a system `gradle` install

### iPhone / iOS

- macOS
- Xcode
- Apple Developer signing setup for real device / IPA builds
- Gradle wrapper (`./gradlew`) or a system `gradle` install

> iOS builds cannot be produced on Linux or Windows because Apple requires Xcode/macOS for iPhone app compilation and signing.


## One-command Android setup

On Linux or macOS, run:

```bash
./scripts/setup-dev-tools.sh
source .env.android
make setup
source .env.android
make env
make android-debug
```

This installs/configures:

```text
Project-local Gradle 9.4.1
Android SDK command-line tools
Android platform tools / adb
Android SDK platform 36
Android SDK build tools 36.0.0
local.properties with sdk.dir
.env.android for PATH/ANDROID_HOME
```

If basic Linux packages like `curl`, `unzip`, or `python3` are missing, run:

```bash
./scripts/setup-dev-tools.sh --install-system
```

To also install emulator packages:

```bash
./scripts/setup-dev-tools.sh --with-emulator
```

To automatically source the app build environment in new terminals:

```bash
./scripts/setup-dev-tools.sh --update-shell-rc
```

> iPhone/iOS builds still require macOS + Xcode. This setup script cannot install Xcode on Linux.

## First-time setup

Run:

```bash
./scripts/env-check.sh
```

If you only want to create/update the Gradle wrapper manually, run:

```bash
./scripts/init-gradle-wrapper.sh
```

After that, use `./gradlew` automatically through the scripts.

## Android builds

Debug APK:

```bash
./scripts/build-android.sh debug
```

Install debug APK to a connected Android device/emulator:

```bash
./scripts/install-android.sh
```

Release APK:

```bash
./scripts/build-android.sh release
```

Release Android App Bundle:

```bash
./scripts/build-android.sh aab
```

Outputs are under:

```text
composeApp/build/outputs/apk/
composeApp/build/outputs/bundle/
```

## iOS builds

Build for iOS simulator:

```bash
./scripts/build-ios.sh simulator
```

Build for iPhone device:

```bash
./scripts/build-ios.sh device
```

Build both:

```bash
./scripts/build-ios.sh all
```

The script always builds the Kotlin/Compose iOS framework. If an Xcode project exists at `iosApp/iosApp.xcodeproj`, it also calls `xcodebuild` to build the iOS app target.

## IPA / archive

After adding/configuring the Xcode project and signing, create an archive/IPA with:

```bash
./scripts/archive-ios.sh
```

The default export options are in:

```text
iosApp/exportOptions.plist
```

For App Store/TestFlight later, change the export method and signing setup in Xcode/export options.

## Makefile shortcuts

```bash
make setup
source .env.android
make env
make android-debug
make android-install
make android-release
make android-aab
make ios-sim
make ios-device
make ios-archive
```

## AGP 9 + Kotlin Multiplatform compatibility

This MVP currently uses a single `composeApp` module with both:

- `org.jetbrains.kotlin.multiplatform`
- `com.android.application`

Android Gradle Plugin 9 does not support that combination with the new Android DSL / built-in Kotlin mode enabled. For the MVP, run:

```bash
make agp9-fix
make android-install
```

The fix writes these temporary compatibility flags to `gradle.properties`:

```properties
android.builtInKotlin=false
android.newDsl=false
```

Long term, migrate to a two-module AGP 9 structure:

- `:composeApp` or `:shared` as a KMP library using `com.android.kotlin.multiplatform.library`
- `:androidApp` as the Android packaging module using `com.android.application`

## Troubleshooting: Compose iOS target + localization build errors

If Android builds fail with Compose dependency resolution for `iosX64`, run:

```bash
make ios-localization-fix
make android-install
```

This keeps `iosArm64` and `iosSimulatorArm64` enabled, and makes `iosX64` opt-in with:

```bash
./gradlew -PenableIosX64=true :composeApp:linkDebugFrameworkIosX64
```

The default iOS simulator target is Apple Silicon (`iosSimulatorArm64`). Real iPhone builds still use `iosArm64`.


## Running on Android emulator

If `make android-install` prints `adb: no devices/emulators found`, you need either a physical Android phone with USB debugging enabled or an Android emulator.

Create and start the default Täby Basket emulator:

```bash
make setup-emulator
make emulator-start
make android-install
```

Or do the emulator creation/start and APK install in one step:

```bash
make android-run
```

For CI/headless Linux environments:

```bash
make setup-emulator
make emulator-start-headless
make android-install
```

The emulator scripts use `AVD_NAME=TabyBasketPixel` by default. You can override it:

```bash
AVD_NAME=MyPixel make android-run
```

On Linux, Android Emulator performs best with KVM enabled. If `/dev/kvm` is missing, use a physical Android device or enable CPU virtualization/KVM on the host.
