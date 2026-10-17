#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
sdk="${1:-${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}}}"
if [[ ! -d "$sdk/platforms" ]]; then
  printf 'Android SDK not found at: %s\n' "$sdk" >&2
  printf 'Open Android Studio > Tools > SDK Manager. Copy Android SDK Location.\nThen run: ./configure-sdk.sh "/your/actual/sdk/path"\nInstall Android SDK Platform 36 and Build-Tools 36.0.0.\n' >&2
  exit 1
fi
printf 'sdk.dir=%s\n' "$sdk" > local.properties
printf 'Configured SDK: %s\n' "$sdk"
if [[ ! -d "$sdk/platforms/android-36" ]]; then printf 'Install Android SDK Platform 36 using SDK Manager before building.\n'; fi
printf 'Use JDK 17 for Gradle. Then sync the project in Android Studio.\n'
