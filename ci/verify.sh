#!/usr/bin/env bash
# Inspect the final merged manifest, including all third-party plugins.
set -euo pipefail
apk=$1
tools=$(find "${ANDROID_HOME:?}/build-tools" -mindepth 1 -maxdepth 1 -type d | sort -V | tail -1)
"$tools/apksigner" verify --print-certs "$apk"
perms=$("$tools/aapt" dump permissions "$apk")
echo "$perms"
grep -q 'android.permission.CAPTURE_KEYBOARD' <<< "$perms"
if grep -Eq 'android.permission.(RECORD_AUDIO|FOREGROUND_SERVICE|BIND_ACCESSIBILITY_SERVICE|SYSTEM_ALERT_WINDOW|RECEIVE_BOOT_COMPLETED|MANAGE_EXTERNAL_STORAGE|REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)' <<< "$perms"; then
  echo 'Forbidden permission' >&2
  exit 1
fi
manifest=$("$tools/aapt" dump xmltree "$apk" AndroidManifest.xml)
grep -Fq 'package="kz.naffiq.rustdeskkeys"' <<< "$manifest"
if grep -Eq 'BIND_ACCESSIBILITY_SERVICE|accessibilityservice.AccessibilityService|\.InputService|\.MainService|\.BootReceiver|\.FloatingWindowService|\.PermissionRequestTransparentActivity|mediaProjection' <<< "$manifest"; then
  echo 'Host component found' >&2
  exit 1
fi
unzip -Z1 "$apk" > "$apk.files"
grep -Fxq 'lib/arm64-v8a/librustdesk.so' "$apk.files"
grep -Fxq 'lib/arm64-v8a/libflutter.so' "$apk.files"
rm "$apk.files"
