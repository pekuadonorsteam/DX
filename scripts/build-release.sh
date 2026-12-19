#!/usr/bin/env bash
set -euo pipefail

# Real Gradle build script for Pekua Blood Donor (Debug APK, Release APK, Release AAB)
# Requires env vars for release signing:
#   KEYSTORE_PATH   (path to your .jks upload keystore)
#   STORE_PASSWORD  (keystore password)
#   KEY_PASSWORD    (key password)

ROOT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT_DIR"

mkdir -p .build-outputs APK_DOWNLOAD

echo "1) Building debug APK..."
./gradlew :app:assembleDebug

DEBUG_APK="app/build/outputs/apk/debug/app-debug.apk"
cp -f "$DEBUG_APK" .build-outputs/app-debug.apk
cp -f "$DEBUG_APK" APK_DOWNLOAD/app-debug.apk

if [[ -z "${KEYSTORE_PATH:-}" || -z "${STORE_PASSWORD:-}" || -z "${KEY_PASSWORD:-}" ]]; then
  echo ""
  echo "Release signing environment variables are not all set."
  echo "Export KEYSTORE_PATH, STORE_PASSWORD, and KEY_PASSWORD to build signed release outputs."
  echo "Example:"
  echo "  export KEYSTORE_PATH=\"\$HOME/android-keystores/pekua-upload-key.jks\""
  echo "  read -s -p 'Store password: ' STORE_PASSWORD && export STORE_PASSWORD && echo"
  echo "  read -s -p 'Key password: ' KEY_PASSWORD && export KEY_PASSWORD && echo"
  echo "  bash scripts/build-release.sh"
  exit 1
fi

if [[ ! -f "$KEYSTORE_PATH" ]]; then
  echo "ERROR: KEYSTORE_PATH file not found: $KEYSTORE_PATH"
  exit 1
fi

echo "2) Building signed release APK and AAB with R8 minification..."
./gradlew :app:assembleRelease :app:bundleRelease

RELEASE_APK="app/build/outputs/apk/release/app-release.apk"
RELEASE_AAB="app/build/outputs/bundle/release/app-release.aab"
MAPPING_TXT="app/build/outputs/mapping/release/mapping.txt"

cp -f "$RELEASE_APK" .build-outputs/app-release.apk
cp -f "$RELEASE_APK" APK_DOWNLOAD/app-release.apk
cp -f "$RELEASE_AAB" .build-outputs/app-release.aab
cp -f "$RELEASE_AAB" APK_DOWNLOAD/app-release.aab

if [[ -f "$MAPPING_TXT" ]]; then
  cp -f "$MAPPING_TXT" .build-outputs/mapping.txt
fi

echo "3) Outputs saved to .build-outputs/ and APK_DOWNLOAD/"
ls -lh .build-outputs/ APK_DOWNLOAD/
