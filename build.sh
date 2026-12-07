#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
export LC_ALL=C.UTF-8

if [ -d /home/opencode/openchamber/tools/android-sdk ]; then
    JAVA="/home/opencode/openchamber/tools/jdk-21/bin"
    export PATH="$JAVA:$PATH"
    SDK="/home/opencode/openchamber/tools/android-sdk"
    BT="$SDK/build-tools/35.0.0"
    ANDROID_JAR="$SDK/platforms/android-35/android.jar"
    FRAMEWORK_RES="$ANDROID_JAR"
    D8_CMD=("$BT/d8")
    AAPT_CMD=("$BT/aapt")
    ZIPALIGN_CMD=("$BT/zipalign")
    APKSIGNER_CMD=("$BT/apksigner")
elif [ -d /mise/extra-tools/android-reverse ]; then
    ROOT=/mise/extra-tools/android-reverse
    JAVA="$ROOT/usr/lib/jvm/java-21-openjdk-amd64/bin"
    export LD_LIBRARY_PATH="$ROOT/usr/lib/x86_64-linux-gnu/android:$ROOT/usr/lib/x86_64-linux-gnu:$ROOT/usr/lib/7zip:$ROOT/usr/lib"
    ANDROID_JAR="$ROOT/android.jar"
    FRAMEWORK_RES="$ROOT/usr/share/android-framework-res/framework-res.apk"
    D8_CMD=("$JAVA/java" -cp "$ROOT/r8.jar" com.android.tools.r8.D8)
    AAPT_CMD=("$ROOT/usr/bin/aapt")
    ZIPALIGN_CMD=("$ROOT/usr/bin/zipalign")
    APKSIGNER_CMD=("$JAVA/java" -jar "$ROOT/usr/share/java/apksigner.jar")
else
    echo "Error: Android build toolchain not found." >&2
    exit 1
fi

OUT="OPPO-Drawer-Groups.apk"
echo "==> Building $OUT"
rm -rf build/stubs build/classes build/dex build/gen build/tests build/unsigned.apk build/aligned.apk
mkdir -p build/stubs build/classes build/dex build/gen build/tests build/out

"${AAPT_CMD[@]}" package -f -m -J build/gen -M AndroidManifest.xml -S res -I "$FRAMEWORK_RES" -A assets -F build/unsigned.apk

"$JAVA/javac" --release 8 -d build/stubs $(find stubs -name '*.java')
"$JAVA/javac" --release 8 -cp build/stubs:"$ANDROID_JAR" -d build/classes $(find src build/gen -name '*.java')
"$JAVA/javac" --release 8 -cp build/classes:build/stubs:"$ANDROID_JAR" -d build/tests $(find tests -name '*.java')

"$JAVA/java" -cp build/classes:build/tests GroupSelectorTest
"$JAVA/java" -cp build/classes:build/tests RowPlanTest
"$JAVA/java" -cp build/classes:build/stubs:build/tests:"$ANDROID_JAR" HookTest

"${D8_CMD[@]}" --min-api 26 --output build/dex $(find build/classes -name '*.class')
(cd build/dex && python3 -c "
import zipfile, sys
with zipfile.ZipFile('../unsigned.apk', 'a', zipfile.ZIP_DEFLATED) as z:
    z.write('classes.dex', 'classes.dex')
")
"${ZIPALIGN_CMD[@]}" -f 4 build/unsigned.apk build/aligned.apk

if [ ! -f build/signing-key.p12 ]; then
    "$JAVA/keytool" -genkeypair -keystore build/signing-key.p12 -storetype PKCS12 -storepass android -keypass android -alias drawer -keyalg RSA -keysize 3072 -validity 10000 -dname 'CN=OPPO Drawer Groups Local Build' >/dev/null 2>&1
fi

"${APKSIGNER_CMD[@]}" sign --ks build/signing-key.p12 --ks-pass pass:android --key-pass pass:android --out "build/out/$OUT" build/aligned.apk
"${APKSIGNER_CMD[@]}" verify --min-sdk-version 26 "build/out/$OUT" >/dev/null

echo "==> OK: build/out/$OUT"
sha256sum "build/out/$OUT"
