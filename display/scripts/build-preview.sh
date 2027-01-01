#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
: "${ANDROID_HOME:?Set ANDROID_HOME to an Android SDK}"
: "${JAVA_HOME:?Set JAVA_HOME to JDK 17 or newer}"
bt="${SOLAS_BUILD_TOOLS:-$ANDROID_HOME/build-tools/35.0.0}"
android_jar="$ANDROID_HOME/platforms/android-35/android.jar"
out="$PWD/app/build/manual"
rm -rf "$out"
mkdir -p "$out/classes" "$out/generated" "$out/dex"
"$bt/aapt2" compile --dir app/src/main/res -o "$out/resources.zip"
sed 's/<manifest /<manifest package="ie.solaslive.display" /' app/src/main/AndroidManifest.xml > "$out/AndroidManifest.xml"
"$bt/aapt2" link -o "$out/base.apk" -I "$android_jar" --manifest "$out/AndroidManifest.xml" --java "$out/generated" --min-sdk-version 25 --target-sdk-version 35 --version-code 1 --version-name 0.1.0-preview --auto-add-overlay -A app/src/main/assets "$out/resources.zip"
find app/src/main/java "$out/generated" -name '*.java' -print > "$out/sources.txt"
"$JAVA_HOME/bin/javac" -source 8 -target 8 -encoding UTF-8 -classpath "$android_jar" -d "$out/classes" @"$out/sources.txt"
"$JAVA_HOME/bin/jar" cf "$out/classes.jar" -C "$out/classes" .
"$JAVA_HOME/bin/java" -cp "$bt/lib/d8.jar" com.android.tools.r8.D8 --min-api 25 --lib "$android_jar" --output "$out/dex" "$out/classes.jar"
cp "$out/base.apk" "$out/unsigned.apk"
(cd "$out/dex" && zip -q "$out/unsigned.apk" classes*.dex)
"$bt/zipalign" -f 4 "$out/unsigned.apk" "$out/aligned.apk"
# Test key outside repository. This key is never a production signing identity.
key="${SOLAS_TEST_KEY:-$HOME/.android/solas-preview-debug.keystore}"
mkdir -p "$(dirname "$key")"
if [ ! -f "$key" ]; then "$JAVA_HOME/bin/keytool" -genkeypair -keystore "$key" -storepass android -keypass android -alias androiddebugkey -dname 'CN=Solas Preview Debug,O=Android,C=IE' -keyalg RSA -keysize 2048 -validity 365 >/dev/null 2>&1; fi
"$JAVA_HOME/bin/java" -jar "$bt/lib/apksigner.jar" sign --ks "$key" --ks-pass pass:android --key-pass pass:android --out "$out/solas-live-display-0.1.0-preview-debug.apk" "$out/aligned.apk"
"$JAVA_HOME/bin/java" -jar "$bt/lib/apksigner.jar" verify "$out/solas-live-display-0.1.0-preview-debug.apk"
echo "$out/solas-live-display-0.1.0-preview-debug.apk"
