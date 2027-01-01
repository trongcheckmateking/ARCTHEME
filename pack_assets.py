"""Compile each installable identity with aapt2. Share the dex and all drawable data.
The published family indices are permanent even if the UI changes order."""
import re, sys, subprocess, struct, zlib
from pathlib import Path
from zipfile import ZipFile, ZipInfo, ZIP_DEFLATED

aapt, android = sys.argv[1:]
java = Path("src/main/java/vn/luuly/arcplus")
names = re.findall(r'new Set\("([^"]+)"', (java/"Themes.java").read_text())
names += re.findall(r'\bs\("([^"]+)"', (java/"Atlas.java").read_text())
assert len(names) == len(set(names)) == 164, names
src = Path("template/AndroidManifest.xml").read_text()
dir = Path("build/pack-assets/packs")
dir.mkdir(exist_ok=True, parents=True)
manifest = Path("build/AndroidManifest.xml")
compiled = Path("build/family.apk")
with ZipFile("build/template.apk") as z:
    base = z.read('resources.arsc')
    shared = {i.filename:i.CRC for i in z.infolist() if i.filename.startswith("res/") and not i.filename.endswith(".nomedia")}
for family, label in enumerate(names):
    key = f"theme{family+1:02d}"
    manifest.write_text(src.replace("vn.luuly.arcplus.personal", "vn.luuly.arcplus."+key)
                           .replace("Arc Studio · Cá nhân", "Arc · "+label))
    subprocess.run([aapt,"link","-I",android,"--manifest",str(manifest),
                    "--no-resource-deduping","-o",str(compiled),"build/template-res.zip"],check=True)
    with ZipFile(compiled) as z, ZipFile(dir/(key+".zip"),"w") as out:
        assert {i.filename:i.CRC for i in z.infolist() if i.filename.startswith("res/")} == shared
        # All 100 aapt2 resource tables have identical payloads except the package
        # label. Store that byte range, and check the result against the original.
        table = z.read("resources.arsc")
        assert len(table)==len(base)
        start = next(i for i in range(len(base)) if table[i]!=base[i])
        end = next(i for i in reversed(range(len(base))) if table[i]!=base[i])+1
        assert end-start<=256 and base[:start]+table[start:end]+base[end:]==table
        out.writestr(ZipInfo("resources.slice"), struct.pack(">II",start,zlib.crc32(table))+table[start:end])
        out.writestr(ZipInfo("AndroidManifest.xml"),z.read("AndroidManifest.xml"),compress_type=ZIP_DEFLATED)
        out.writestr(ZipInfo("theme.txt"),label.encode("utf-8"))
print("Compiled",len(names),"pack identities")

