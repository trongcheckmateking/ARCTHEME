#!/usr/bin/env bash
# Inspect an already-built release, optionally comparing with a previous signed APK.
set -euo pipefail
old=""
if [[ "$#" -gt 0 ]];then old=$(realpath "$1");fi
cd "$(dirname "$0")"/..
bt=$(realpath "${SDK:-../tools}")/android-16
apk=dist/Arc-Studio-5.0.apk
verify_signer() {
  "$bt/apksigner" verify --print-certs "$1" | grep 'certificate SHA-256 digest:'
}
"$bt/zipalign" -c -p 4 "$apk"
verify_signer "$apk"
badging=$("$bt/aapt" dump badging "$apk")
grep -F "package: name='vn.luuly.arcplus' versionCode='50' versionName='5.0'" <<<"$badging"
"$bt/aapt" dump permissions "$apk"
if [[ -n "$old" ]]; then
  test "$(verify_signer "$old")" = "$(verify_signer "$apk")"
  # Same declared permissions as 4.9.
  perm() { "$bt/aapt" dump permissions "$1" | sed -n "s/.*name='\([^']*\)'.*/\1/p" | LC_ALL=C sort -u; }
  diff -u <(perm "$old") <(perm "$apk")
fi
python3 - "$apk" <<'PY'
import hashlib, sys, zipfile
from pathlib import Path
p=Path(sys.argv[1])
with zipfile.ZipFile(p) as z:
 assert z.testzip() is None
 assert z.read('assets/template.apk')==Path('build/template.apk').read_bytes()
 assert not any(n.endswith(('.p12','.jks','.pass','.pem')) for n in z.namelist())
print(p.name,p.stat().st_size,'bytes',hashlib.sha256(p.read_bytes()).hexdigest())
PY
