.PHONY: setup setup-emulator emulator-start emulator-start-headless android-run env agp9-fix ios-localization-fix android-debug android-release android-aab android-install ios-sim ios-device ios-all ios-archive wrapper clean

setup:
	./scripts/setup-dev-tools.sh

setup-emulator:
	./scripts/setup-dev-tools.sh --with-emulator
	./scripts/create-android-emulator.sh

emulator-start:
	./scripts/start-android-emulator.sh

emulator-start-headless:
	./scripts/start-android-emulator.sh --headless

android-run:
	./scripts/create-android-emulator.sh
	./scripts/start-android-emulator.sh
	./scripts/install-android.sh

env:
	./scripts/env-check.sh

agp9-fix:
	./scripts/fix-agp9-kmp-compat.sh

ios-localization-fix:
	./scripts/fix-ios-localization-build.sh

android-debug:
	./scripts/build-android.sh debug

android-release:
	./scripts/build-android.sh release

android-aab:
	./scripts/build-android.sh aab

android-install:
	./scripts/install-android.sh

ios-sim:
	./scripts/build-ios.sh simulator

ios-device:
	./scripts/build-ios.sh device

ios-all:
	./scripts/build-ios.sh all

ios-archive:
	./scripts/archive-ios.sh

wrapper:
	./scripts/init-gradle-wrapper.sh

clean:
	./scripts/_gradle.sh clean
