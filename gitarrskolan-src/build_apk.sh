#!/usr/bin/env bash
# Bygger Gitarrskolan som Android-app av mappen ../gitarrskolan utan Gradle.
# Behöver: ANDROID_HOME med platforms;android-34 och build-tools;34.0.0, en JDK,
# nyckeln i KEYSTORE (sökväg) och lösenordet i KEYSTORE_PASS. Nyckeln ligger INTE i repot.
set -euo pipefail
cd "$(dirname "$0")"
SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-/usr/local/lib/android/sdk}}"
BT="$SDK/build-tools/34.0.0"; JAR="$SDK/platforms/android-34/android.jar"
VCODE="${VERSION_CODE:-1}"; VNAME="${VERSION_NAME:-$(date +%Y.%m.%d)}"
B=out/apk; rm -rf "$B"; mkdir -p "$B/gen" "$B/classes" "$B/res" "$B/assets/www"
(cd ../gitarrskolan && cp -r index.html manifest.json icon.svg ljud "$OLDPWD/$B/assets/www/")
sed -e "s/VERSION_CODE/$VCODE/" -e "s/VERSION_NAME/$VNAME/" android/AndroidManifest.xml > "$B/AndroidManifest.xml"
"$BT/aapt2" compile --dir android/res -o "$B/res/res.zip"
"$BT/aapt2" link -o "$B/base.apk" -I "$JAR" --manifest "$B/AndroidManifest.xml" -A "$B/assets" --java "$B/gen" "$B/res/res.zip" \
  --min-sdk-version 24 --target-sdk-version 34 -0 mp3
javac -source 8 -target 8 -nowarn -encoding UTF-8 -bootclasspath "$JAR" -classpath "$JAR" -d "$B/classes" \
  $(find android/src "$B/gen" -name '*.java')
"$BT/d8" --lib "$JAR" --min-api 24 --output "$B" $(find "$B/classes" -name '*.class')
(cd "$B" && zip -q base.apk classes.dex)
"$BT/zipalign" -f -p 4 "$B/base.apk" "$B/aligned.apk"
"$BT/apksigner" sign --ks "$KEYSTORE" --ks-pass "pass:$KEYSTORE_PASS" --key-pass "pass:$KEYSTORE_PASS" --out out/Gitarrskolan.apk "$B/aligned.apk"
"$BT/apksigner" verify out/Gitarrskolan.apk
echo "Klar: out/Gitarrskolan.apk ($VNAME, versionCode $VCODE)"
