#!/usr/bin/env bash
# Build Exhale and install it on a TV over Wi-Fi. Turn on USB debugging on the TV first.
# Usage: ./install.sh <tv ip>
set -euo pipefail
cd "$(dirname "$0")"
TV="${1:?usage: ./install.sh <tv ip>}:5555"
./gradlew assembleRelease -q --console=plain
adb connect "$TV"
adb -s "$TV" install -r app/build/outputs/apk/release/app-release.apk
