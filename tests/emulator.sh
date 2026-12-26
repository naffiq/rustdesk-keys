#!/usr/bin/env bash
# Run only in an expendable Android 17 AVD with a physical keyboard, no real sessions.
set -eu
: "${ANDROID_SERIAL:?Select a test AVD via ANDROID_SERIAL}"
case "$ANDROID_SERIAL" in emulator-*) ;; *) echo "Use an Android emulator"; exit 1;; esac
cd "$(dirname "$0")/.."
adb install -r DeskKeys-1.0.apk
adb shell am start -W -n dev.deskkeys.rustdeskweb/.MainActivity
echo 'Open the local Тест tab in the emulator and press Enter here.'
read -r
adb shell input keyboard keycombination -t 200 KEYCODE_ALT_LEFT KEYCODE_TAB
sleep 1
adb shell uiautomator dump /data/local/tmp/deskkeys.xml
adb exec-out cat /data/local/tmp/deskkeys.xml | grep -q 'Alt+Tab получен приложением'
echo 'Alt+Tab reached the foreground activity'
