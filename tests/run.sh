#!/usr/bin/env bash
set -eo pipefail
cd "$(dirname "$0")"/..
T=$(realpath "${SDK:-../tools}")
mkdir -p checks/test-classes/com/android/tools checks/tmp
cat >checks/test-classes/com/android/tools/test_config.properties <<EOF
android_merged_manifest=$PWD/app/AndroidManifest.xml
android_resource_apk=$PWD/dist/Arc-Studio-5.1.apk
android_custom_package=vn.luuly.arcplus
EOF
if [[ ! -e checks/test-only.p12 ]];then
 keytool -genkeypair -alias tests -keyalg RSA -keysize 2048 -validity 90 -keystore checks/test-only.p12 -storepass local_test -dname 'CN=Temporary Test Only'
fi
cp="checks/test-classes:build/main-classes:$T/android-16/lib/apksigner.jar:$(printf "%s:" "$T"/robo/jars/*.jar "$T"/robo/sdk/*.jar)"
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -cp "$T/android-36/android.jar:$cp" -d checks/test-classes tests/*Spec.java
if [[ "$#" = "0" ]];then set -- vn.luuly.arcplus.Studio51Spec vn.luuly.arcwidgets.MewSpec vn.luuly.arcwidgets.MewServiceSpec vn.luuly.arcwidgets.Companion50Spec vn.luuly.arcplus.Hub50Spec vn.luuly.arcwidgets.MotionSpec vn.luuly.arcplus.PetFlowSpec vn.luuly.arcwidgets.PetSpec vn.luuly.arcwidgets.WidgetSheetSpec vn.luuly.arcplus.ArcSpec vn.luuly.arcwidgets.UtilitySpec vn.luuly.arcwidgets.WidgetSpec vn.luuly.arcplus.ExportSpec vn.luuly.arcplus.PhoneSpec vn.luuly.arcplus.StudioSpec vn.luuly.arcplus.ApplySpec vn.luuly.arcplus.ColorSpec vn.luuly.arcplus.GroupSpec vn.luuly.arcplus.PrivacySpec vn.luuly.arcplus.FolderProviderSpec vn.luuly.arcplus.GallerySpec vn.luuly.arcplus.ThemeSpec vn.luuly.arcplus.ShowcaseSpec vn.luuly.arcplus.FavoriteSpec vn.luuly.arcplus.WorkspaceSpec vn.luuly.arcwidgets.ArcAuditSpec vn.luuly.arcplus.SeparateSpec vn.luuly.arcplus.CollectionSpec vn.luuly.arcplus.SamplerSpec vn.luuly.arcplus.WebSpec; fi
exec java --add-opens java.base/java.io=ALL-UNNAMED -Xmx1730m -Djava.awt.headless=true -Djava.io.tmpdir="$PWD/checks/tmp" -Drobolectric.offline=true -Drobolectric.dependency.dir="$T/robo/sdk" -cp "$T/android-36/android.jar:$cp" org.junit.runner.JUnitCore "$@"
