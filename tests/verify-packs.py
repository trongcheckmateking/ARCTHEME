"""Inspect the 176 package names and resource tables from the final signed app.
This test reads only metadata and never installs a package or needs a signing key."""
import io
import os
from pathlib import Path
import struct
import subprocess
import tempfile
from zipfile import ZipFile, ZIP_STORED
from zlib import crc32

os.chdir(Path(__file__).resolve().parents[1])
tools=Path(os.environ.get("SDK","../tools")).resolve()/"android-16"
base_name="assets/template.apk"
with ZipFile("dist/Arc-Studio-5.1.apk") as main, tempfile.TemporaryDirectory() as temp:
    with ZipFile(io.BytesIO(main.read(base_name))) as template:
        original=template.read("resources.arsc")
        manifest=template.read("AndroidManifest.xml")
    assert len([e for e in main.namelist() if e.startswith("assets/packs/") and e.endswith(".zip")])==176
    names=set()
    packages=set()
    out=Path(temp)/"metadata.apk"
    for i in range(1,177):
        tag=f"theme{i:02d}"
        pkg="vn.luuly.arcplus."+tag
        with ZipFile(io.BytesIO(main.read(f"assets/packs/{tag}.zip"))) as identity:
            table=bytearray(original)
            patch=identity.read("resources.slice")
            start,expected=struct.unpack(">II",patch[:8])
            table[start:start+len(patch)-8]=patch[8:]
            assert len(table)==len(original) and crc32(table)==expected
            assert (pkg+"\0").encode("utf-16le") in table
            label="Arc · "+identity.read("theme.txt").decode()
            compiled=identity.read("AndroidManifest.xml")
            assert compiled!=manifest
        with ZipFile(out,"w",compression=ZIP_STORED) as z:
            z.writestr("resources.arsc",table)
            z.writestr("AndroidManifest.xml",compiled)
        report=subprocess.check_output([tools/"aapt","dump","badging",out],text=True)
        assert f"package: name='{pkg}'" in report,(tag,report[:176])
        assert f"application-label:'{label}'" in report,label
        assert "launchable-activity: name='vn.luuly.arcpack.PackActivity'" in report
        assert "uses-permission:" not in report
        assert label not in names and pkg not in packages
        names.add(label)
        packages.add(pkg)
print("aapt verified 176 distinct pack identities and names, 176 compiled resource tables and no requested pack permissions")

