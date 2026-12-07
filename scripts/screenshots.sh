#!/usr/bin/env bash
# Five phone screenshots of the demo report in one language, for the store listing and the docs:
#   scripts/screenshots.sh [language-tag] [output-dir]
# Needs an emulator or phone on Android 13+ (adb visible) with the debug build installed. Uses demo mode
# (`--ez demo true`), so nothing real is read or listed. Language defaults to en-US.
set -euo pipefail

cd "$(dirname "$0")/.."
LANG_TAG="${1:-en-US}"
OUT="${2:-build/screenshots/$LANG_TAG}"
PKG=com.jantursky.autoscope
ACTIVITY="$PKG/.phone.MainActivity"
mkdir -p "$OUT"

adb shell cmd locale set-app-locales "$PKG" --locales "$LANG_TAG" >/dev/null 2>&1 || {
  echo "Could not set the app language (needs Android 13 or later)" >&2
  exit 1
}

n=0
for tab in car group:SCREEN group:HARDWARE reports help; do
  n=$((n + 1))
  adb shell am force-stop "$PKG"
  adb shell am start -n "$ACTIVITY" --ez demo true --es tab "$tab" >/dev/null
  sleep 2
  adb exec-out screencap -p > "$OUT/$n.png"
  echo "$OUT/$n.png ($tab)"
done
