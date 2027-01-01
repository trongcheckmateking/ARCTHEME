#!/usr/bin/env bash
# Optional CPU comparison using a private copy of the 3.1 project archive.
set -euo pipefail
archive=$(realpath "${1:?Provide a local 3.1 source archive}")
cd "$(dirname "$0")"/../..
T=$(realpath "${SDK:-../tools}")
mkdir -p checks/perf checks/perftmp checks/bench-classes/com/android/tools
python3 - "$archive" <<'PY'
from zipfile import ZipFile
from pathlib import Path
import re,sys
with ZipFile(sys.argv[1]) as z:
 for c in ['Art','Lens','GlassStyle']:
  src=z.read('src/main/java/vn/luuly/arcplus/'+c+'.java').decode()
  for t in ['Art','Lens','GlassStyle']:
   src=re.sub(r'\b'+t+r'\b','Legacy'+t,src)
  Path('checks/perf/Legacy'+c+'.java').write_text(src)
PY
cat >checks/bench-classes/com/android/tools/test_config.properties <<EOF
android_merged_manifest=$PWD/app/AndroidManifest.xml
android_resource_apk=$PWD/dist/Arc-Studio-4.2.apk
android_custom_package=vn.luuly.arcplus
EOF
cp="checks/bench-classes:build/main-classes:$T/android-16/lib/apksigner.jar:$(printf "%s:" "$T"/robo/jars/*.jar "$T"/robo/sdk/*.jar)"
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -cp "$T/android-36/android.jar:$cp" -d checks/bench-classes checks/perf/Legacy*.java tests/bench/Perf.java
java --add-opens java.base/java.io=ALL-UNNAMED -Xmx1400m -Djava.awt.headless=true -Djava.io.tmpdir="$PWD/checks/perftmp" -Drobolectric.offline=true -Drobolectric.dependency.dir="$T/robo/sdk" -cp "$T/android-36/android.jar:$cp" org.junit.runner.JUnitCore vn.luuly.arcplus.Perf
