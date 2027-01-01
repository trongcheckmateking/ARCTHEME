#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"/../..
T=$(realpath "${SDK:-../tools}")
A=$(realpath "${APK:-dist/Arc-Studio-5.0.apk}")
SRC="$PWD"
mkdir -p checks/companion
cd checks/companion
mkdir -p demo-classes/com/android/tools tmp frames
cat >demo-classes/com/android/tools/test_config.properties <<EOF
android_merged_manifest=$SRC/app/AndroidManifest.xml
android_resource_apk=$(realpath "$A")
android_custom_package=vn.luuly.arcplus
EOF
cp="demo-classes:$SRC/build/main-classes:$(printf "%s:" "$T"/robo/jars/*.jar "$T"/robo/sdk/*.jar)"
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -cp "$T/android-36/android.jar:$cp" -d demo-classes "$SRC/tests/demo/DemoSpec.java"
exec java --add-opens java.base/java.io=ALL-UNNAMED -XX:ActiveProcessorCount=2 -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -Xmx1150m -Djava.awt.headless=true -Djava.io.tmpdir="$PWD/tmp" -Drobolectric.offline=true -Drobolectric.dependency.dir="$T/robo/sdk" -cp "$T/android-36/android.jar:$cp" org.junit.runner.JUnitCore vn.luuly.arcwidgets.DemoSpec
