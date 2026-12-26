#!/usr/bin/env bash
# Run only on a clean upstream checkout. The patch is intentionally single-use.
set -euo pipefail
root=$(cd "$(dirname "$0")/.." && pwd)
cd "$root/upstream"
test "$(git rev-parse HEAD)" = "$(git -C "$root" rev-parse HEAD:upstream)"
git diff --quiet
git diff --cached --quiet
git apply --check "$root/patches/android.patch"
git apply "$root/patches/android.patch"
main=flutter/android/app/src/main
rm "$main/res/xml/accessibility_service_config.xml"
for host in BootReceiver InputService MainService FloatingWindowService \
    PermissionRequestTransparentActivity AudioRecordHandle VolumeController KeyboardKeyEventMapper; do
  rm "$main/kotlin/com/carriez/flutter_hbb/$host.kt"
done
if grep -REn --include='*.kt' '\b(InputService|MainService|BootReceiver|FloatingWindowService|PermissionRequestTransparentActivity|AudioRecordHandle|VolumeController|KeyboardKeyEventMapper)\b' "$main/kotlin"; then
  echo 'Unexpected host dependency in client code' >&2
  exit 1
fi
git diff --check
