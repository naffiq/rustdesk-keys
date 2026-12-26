#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
: "${ANDROID_HOME:?Set ANDROID_HOME to Android SDK root}"
BT=${BUILD_TOOLS:-$ANDROID_HOME/build-tools/35.0.0}
JAR=${ANDROID_JAR:-$ANDROID_HOME/platforms/android-37.0/android.jar}
if [[ ! -f "$JAR" ]];then JAR="$ANDROID_HOME/platforms/android-37/android.jar";fi
CP="$JAR:$BT/core-lambda-stubs.jar"
OUT=$(mktemp -d)
trap 'rm -rf "$OUT"' EXIT
mkdir -p "$OUT/classes" "$OUT/dex"
if [[ -n "${ECJ:-}" ]]; then
    java -jar "$ECJ" -8 -proc:none -warn:-deprecation -encoding UTF-8 -bootclasspath "$CP" -d "$OUT/classes" src/*.java
else
    javac -source 8 -target 8 -proc:none -encoding UTF-8 -bootclasspath "$CP" -d "$OUT/classes" src/*.java
fi
"$BT/aapt2" compile --dir res -o "$OUT/res.zip"
"$BT/aapt2" link -I "$JAR" --manifest AndroidManifest.xml -o "$OUT/raw.apk" "$OUT/res.zip" -A assets
"$BT/d8" --release --min-api 28 --lib "$JAR" --output "$OUT/dex" "$OUT"/classes/dev/deskkeys/rustdeskweb/*.class
(cd "$OUT/dex" && zip -q "$OUT/raw.apk" classes.dex)
"$BT/zipalign" -f 4 "$OUT/raw.apk" "$OUT/aligned.apk"
SIGN_DIR=${SIGN_DIR:-$PWD/.local-signing}
umask 077
mkdir -p "$SIGN_DIR"
if [[ ! -f "$SIGN_DIR/deskkeys.p12" ]]; then
    openssl rand -hex 32 >"$SIGN_DIR/password"
    keytool -genkeypair -alias deskkeys -keyalg RSA -keysize 3072 -validity 7305 -keystore "$SIGN_DIR/deskkeys.p12" -storetype PKCS12 -storepass:file "$SIGN_DIR/password" -dname "CN=DeskKeys local test build" -noprompt
fi
"$BT/apksigner" sign --ks "$SIGN_DIR/deskkeys.p12" --ks-pass "file:$SIGN_DIR/password" --ks-key-alias deskkeys --v4-signing-enabled false --out DeskKeys-1.0.apk "$OUT/aligned.apk"
"$BT/apksigner" verify --verbose --print-certs DeskKeys-1.0.apk
"$BT/zipalign" -c 4 DeskKeys-1.0.apk
"$BT/aapt" dump permissions DeskKeys-1.0.apk
sha256sum DeskKeys-1.0.apk
