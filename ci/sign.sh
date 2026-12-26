#!/usr/bin/env bash
set -euo pipefail
apk=RustDesk-Keys-arm64.apk
echo 'Android ARM64 · RustDesk 1.5.5 · исходящие подключения · Samsung DeX' > notes.md
if [[ -n "$STORE$STORE_PASS$KEY_NAME$KEY_PASS" ]]; then
  : "${STORE:?}" "${STORE_PASS:?}" "${KEY_NAME:?}" "${KEY_PASS:?}"
  umask 077
  key=$(mktemp)
  trap 'rm -f "$key"' EXIT
  printf %s "$STORE" | base64 -d > "$key"
  tools=$(find "$ANDROID_HOME/build-tools" -mindepth 1 -maxdepth 1 -type d | sort -V | tail -1)
  "$tools/apksigner" sign --ks "$key" --ks-key-alias "$KEY_NAME" \
    --ks-pass env:STORE_PASS --key-pass env:KEY_PASS --out signed.apk "$apk"
  mv signed.apk "$apk"
elif [[ "$GITHUB_REF_TYPE" == tag ]]; then
  echo 'Stable releases require all four Android signing secrets.' >&2
  exit 1
else
  printf '\nТестовый ключ действует только для этой сборки. Для установки следующей версии потребуется удалить приложение с его локальными данными.\n' >> notes.md
fi
unset STORE STORE_PASS KEY_NAME KEY_PASS
bash ci/verify.sh "$apk"
sha256sum "$apk" > SHA256SUMS
