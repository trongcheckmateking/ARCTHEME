#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
SDK=$(realpath "${SDK:-../tools}")
BT="$SDK/android-16"; ANDROID="$SDK/android-36/android.jar"
rm -rf build/{template-classes,template-dex,main-classes,main-dex,generated}
mkdir -p build/{template-classes,template-dex,main-classes,main-dex,generated} dist
python3 graphics.py
java MewTrack.java
javac8(){ java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -source 8 -target 8 -Xlint:-options -bootclasspath "$ANDROID:$BT/core-lambda-stubs.jar" "$@"; }
if [ ! -f build/template.apk ] || [ graphics.py -nt build/template.apk ] || [ -n "$(find template -newer build/template.apk -print -quit)" ]; then
 javac8 -d build/template-classes template/java/vn/luuly/arcpack/PackActivity.java
 "$BT/d8" --min-api 29 --lib "$ANDROID" --output build/template-dex $(find build/template-classes -name '*.class')
 "$BT/aapt2" compile --dir template/res -o build/template-res.zip
 "$BT/aapt2" link -I "$ANDROID" --manifest template/AndroidManifest.xml --no-resource-deduping -o build/template.apk build/template-res.zip
 (cd build/template-dex; TZ=UTC touch -t 200001010000 classes.dex; TZ=UTC zip -q -X ../template.apk classes.dex)
 python3 graphics.py build/template.apk
fi
cp build/template.apk app/assets/template.apk
if [[ ! -f build/pack-assets.ok || build/template.apk -nt build/pack-assets.ok || pack_assets.py -nt build/pack-assets.ok || src/main/java/vn/luuly/arcplus/Atlas.java -nt build/pack-assets.ok || src/main/java/vn/luuly/arcplus/Themes.java -nt build/pack-assets.ok ]]; then
 rm -rf build/pack-assets
 python3 pack_assets.py "$BT/aapt2" "$ANDROID"
 touch build/pack-assets.ok
fi
if [ ! -f build/app-res.zip ] || [ -n "$(find app/res -newer build/app-res.zip -print -quit)" ]; then
 "$BT/aapt2" compile --no-crunch --dir app/res -o build/app-res.zip
fi
"$BT/aapt2" link -I "$ANDROID" --manifest app/AndroidManifest.xml -A app/assets -A build/pack-assets --java build/generated -o build/app.apk build/app-res.zip
javac8 -classpath "$BT/lib/apksigner.jar" -d build/main-classes $(find src/main/java build/generated -name '*.java')
(cd build/main-classes; rm -f ../core.jar; zip -qr ../core.jar .)
"$BT/d8" --release --min-api 29 --lib "$ANDROID" --output build/main-dex build/core.jar "$BT/lib/apksigner.jar"
(cd build/main-dex; TZ=UTC touch -t 200001010000 classes*.dex; TZ=UTC zip -q -X -9 ../app.apk classes*.dex)
python3 graphics.py build/app.apk
"$BT/zipalign" -f -p 4 build/app.apk build/app-aligned.apk
out=dist/Arc-Studio-5.1.apk
KS=${KS:-build/dev.p12}; PASSFILE=${PASSFILE:-build/dev.pass}
if [[ "$KS" = "build/dev.p12" && ! -f "$KS" ]]; then
 umask 077
 openssl rand -hex 28 > "$PASSFILE"
 keytool -genkeypair -alias luuly -keyalg RSA -keysize 3072 -validity 10000 -keystore "$KS" -storepass:file "$PASSFILE" -dname 'CN=Arc Local'
fi
"$BT/apksigner" sign --ks "$KS" --ks-key-alias luuly --ks-pass file:"$PASSFILE" --v1-signing-enabled false --v2-signing-enabled true --v3-signing-enabled true --v4-signing-enabled false --out "$out" build/app-aligned.apk
"$BT/apksigner" verify --verbose --print-certs "$out"
"$BT/zipalign" -c -p 4 "$out"
