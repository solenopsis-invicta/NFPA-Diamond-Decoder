#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"

BT=sdk-cache/android-14          # build-tools r34
PLATFORM=sdk-cache/android-34/android.jar

echo "=== 1. aapt2 compile resources ==="
rm -f build/res.zip
$BT/aapt2 compile --dir res -o build/res.zip

echo "=== 2. aapt2 link ==="
$BT/aapt2 link -o build/unsigned.apk -I "$PLATFORM" \
  --manifest AndroidManifest.xml \
  --min-sdk-version 24 --target-sdk-version 34 \
  --version-code 1 --version-name 1.0 \
  --auto-add-overlay build/res.zip

echo "=== 3. javac ==="
mkdir -p build/classes
find src -name '*.java' > build/sources.txt
javac --release 11 -classpath "$PLATFORM" -d build/classes @build/sources.txt

echo "=== 4. d8 dex ==="
mkdir -p build/dex
jar cf build/classes.jar -C build/classes .
java -cp "sdk-cache/r8.jar" com.android.tools.r8.D8 --release \
  --lib "$PLATFORM" --min-api 24 \
  --output build/dex build/classes.jar

echo "=== 5. pack classes.dex into apk ==="
(cd build/dex && zip -u ../unsigned.apk classes.dex >/dev/null)

echo "=== 6. zipalign ==="
$BT/zipalign -f 4 build/unsigned.apk build/aligned.apk

echo "=== 7. sign (debug key) ==="
if [ ! -f debug.keystore ]; then
  keytool -genkeypair -keystore debug.keystore -alias androiddebugkey \
    -storepass android -keypass android -keyalg RSA -validity 10000 \
    -dname "CN=Android Debug,O=Android,C=US"
fi
$BT/apksigner sign --ks debug.keystore --ks-key-alias androiddebugkey \
  --ks-pass pass:android --key-pass pass:android \
  --out NFPA-DiamondDecoder.apk build/aligned.apk

echo "=== verify ==="
$BT/apksigner verify NFPA-DiamondDecoder.apk
ls -la NFPA-DiamondDecoder.apk
echo "BUILD OK"
