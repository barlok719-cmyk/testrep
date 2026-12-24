#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
if [[ ! -f local.properties ]]; then
  if [[ -n "${ANDROID_HOME:-}" ]]; then
    echo "sdk.dir=$ANDROID_HOME" > local.properties
  elif [[ -n "${ANDROID_SDK_ROOT:-}" ]]; then
    echo "sdk.dir=$ANDROID_SDK_ROOT" > local.properties
  else
    echo "Create local.properties with sdk.dir=/path/to/Android/Sdk"
    exit 1
  fi
fi
chmod +x gradlew
./gradlew :composeApp:assembleDebug "$@"
echo "APK: composeApp/build/outputs/apk/debug/composeApp-debug.apk"
ls -lh composeApp/build/outputs/apk/debug/*.apk 2>/dev/null || true
