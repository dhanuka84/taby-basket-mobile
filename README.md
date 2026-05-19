# Täby Basket Mobile MVP

Local-first Kotlin Multiplatform MVP for a basketball club app that supports Android and iOS.

## What is implemented

- Shared Compose Multiplatform UI for Android and iOS
- Bilingual UI support
  - English
  - Swedish
  - Language switch stored locally
- Local-only persistence
  - Android: `SharedPreferences`
  - iOS: `NSUserDefaults`
- Role selector for MVP testing
  - Parent
  - Trainer
  - Admin
- Parent flow
  - View child/team events
  - Open event details
  - Mark attendance: Coming, Can’t come, Maybe
  - Share event via WhatsApp link
- Trainer/Admin flow
  - View assigned/all events
  - See attendance summary and player attendance list
- Multi-team event model
  - One event can have several internal teams
  - One event can also include external opponents
- Team WhatsApp group shortcut
- Map link from event location
- Localized labels for roles, navigation, event types, attendance status, buttons, and settings

## Project structure

```text
taby-basket-mobile/
├── composeApp/
│   └── src/
│       ├── commonMain/     # shared domain, repository, UI
│       ├── androidMain/    # Android storage + URL opening
│       └── iosMain/        # iOS storage + URL opening
├── iosApp/                 # minimal Swift host files
└── docs/
```

## How to run

### Android

1. Open this folder in Android Studio.
2. Let Gradle sync.
3. Run the `composeApp` Android configuration.

### iOS

This archive includes the KMP iOS entry files, but not a generated `.xcodeproj`. The easiest route is:

1. Open/import the project with Android Studio or Fleet KMP tooling.
2. Generate/open the iOS app target from the Kotlin Multiplatform template setup.
3. Use the provided `iosApp/iosApp/ContentView.swift` and `iOSApp.swift` as the Swift host files.

## MVP limitation

This is intentionally local-only. Each device has its own independent data. In phase 2, replace `LocalAppRepository` with a syncing repository backed by a Spring Boot API and PostgreSQL.

## Phase 2 backend path

Keep the app UI and domain models. Replace this:

```text
UI → LocalAppRepository → KeyValueStore
```

with this:

```text
UI → SyncAppRepository → Local database/cache + Spring Boot API
```

Suggested future backend modules:

```text
auth
user
player
team
event
attendance
announcement
whatsapp
```

## Build scripts

Build helper scripts are included under `scripts/`.

Common commands:

```bash
./scripts/env-check.sh
./scripts/build-android.sh debug
./scripts/install-android.sh
./scripts/build-ios.sh simulator
./scripts/build-ios.sh device
```

Makefile shortcuts are also available:

```bash
make android-debug
make android-install
make ios-sim
make ios-device
```

See [`docs/BUILD.md`](docs/BUILD.md) for full Android and iPhone build instructions.
