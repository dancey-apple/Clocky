#!/usr/bin/env bash
# Builds a signed, sideloadable APK without Gradle, using the Android build tools
# packaged by Debian/Ubuntu:
#   sudo apt-get install android-sdk-build-tools android-sdk-platform-23 apksigner zipalign dalvik-exchange
set -euo pipefail
cd "$(dirname "$0")"

VERSION_CODE=${VERSION_CODE:-3}
VERSION_NAME=${VERSION_NAME:-1.2}
SDK=${ANDROID_SDK:-/usr/lib/android-sdk}
ANDROID_JAR=${ANDROID_JAR:-$SDK/platforms/android-23/android.jar}
KEYSTORE=${KEYSTORE:-signing/clocky.keystore}
KS_PASS=${KS_PASS:-clocky-sideload}
DX=$(command -v dalvik-exchange || command -v dx)

OUT=build
rm -rf "$OUT"
mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/dex" dist

echo "==> Compiling resources"
aapt2 compile --dir app/res -o "$OUT/res.zip"
aapt2 link -I "$ANDROID_JAR" \
  --manifest app/AndroidManifest.xml \
  --min-sdk-version 26 --target-sdk-version 35 \
  --version-code "$VERSION_CODE" --version-name "$VERSION_NAME" \
  --java "$OUT/gen" \
  -o "$OUT/unsigned.apk" "$OUT/res.zip"

echo "==> Compiling Java"
find app/src "$OUT/gen" -name '*.java' > "$OUT/sources.txt"
javac -nowarn -encoding UTF-8 -source 8 -target 8 -Xlint:-options \
  -bootclasspath "$ANDROID_JAR" -d "$OUT/classes" @"$OUT/sources.txt"

echo "==> Dexing"
"$DX" --dex --min-sdk-version=26 --output="$OUT/dex/classes.dex" "$OUT/classes"
(cd "$OUT/dex" && zip -q -j ../unsigned.apk classes.dex)

echo "==> Aligning and signing"
zipalign -f -p 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
if [ ! -f "$KEYSTORE" ]; then
  mkdir -p "$(dirname "$KEYSTORE")"
  keytool -genkeypair -keystore "$KEYSTORE" -storetype PKCS12 -alias clocky \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass "$KS_PASS" -keypass "$KS_PASS" -dname "CN=Clocky"
fi
apksigner sign --ks "$KEYSTORE" --ks-pass "pass:$KS_PASS" --ks-key-alias clocky \
  --out dist/Clocky.apk "$OUT/aligned.apk"
apksigner verify --verbose dist/Clocky.apk | head -5
echo "==> dist/Clocky.apk ($(du -h dist/Clocky.apk | cut -f1))"
