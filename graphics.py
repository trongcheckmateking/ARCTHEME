"""Prepare build assets, the legacy size index and scanner exclusions for extracted APKs."""
from pathlib import Path
import sys
from zipfile import ZipFile, ZipInfo

prefixes = ("app/res/drawable-nodpi", "template/res/drawable-nodpi",
            "app/assets", "app/assets/marks", "app/assets/plates", "app/assets/icons")
suffixes = (".png", ".webp")

def prepare():
    # A normal unzip of the source leaves one binary bundle, no separate photos.
    if Path("graphics.arc").is_file():
        with ZipFile("graphics.arc") as z:
            for name in z.namelist():
                dest = Path(name)
                if dest.parent.as_posix() not in prefixes or dest.suffix not in suffixes:
                    raise ValueError("Unexpected image path in graphics.arc")
                dest.parent.mkdir(exist_ok=True, parents=True)
                if not (dest.parent/".nomedia").exists():
                    (dest.parent/".nomedia").touch()
                if not dest.exists():
                    dest.write_bytes(z.read(name))
    # Keep markers specific to app resource folders, never at archive root.
    lines = []
    for prefix in prefixes:
        folder = Path(prefix)
        if not folder.is_dir():
            raise ValueError("Missing icon data. Keep graphics.arc next to build.sh.")
        if not (folder/".nomedia").exists():
            (folder/".nomedia").touch()
        for item in sorted(folder.iterdir()):
            if item.suffix in suffixes:
                lines.append(f"{item.name}\t{item.stat().st_size}\n")
    target = Path("app/assets/arc-sizes.tsv")
    payload = "".join(sorted(set(lines)))
    if not target.exists() or payload != target.read_text():
        target.write_text(payload)

def mark(archive):
    with ZipFile(archive, "a") as z:
        names = set(z.namelist())
        folders = {Path(name).parent for name in names if name.endswith(suffixes)}
        for folder in sorted(folders):
            if folder.parts and folder.parts[0] in ("res","assets"):
                name = (folder/".nomedia").as_posix()
                if name not in names:
                    z.writestr(ZipInfo(name), b"")

if __name__ == "__main__":
    if len(sys.argv)==1:
        prepare()
    else:
        mark(sys.argv[1])
