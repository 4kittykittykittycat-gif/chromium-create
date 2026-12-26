#!/usr/bin/env python3
"""assets.py <folder with the mods' jars> <output of make_assets.py>: the mods' files, each mod in a folder of its own (chromiummod.ModPack reads them).

Sounds go to the sounds file and get packed smaller. Of the languages only the big ones stay (11 MB otherwise).
"""
import io, shutil, subprocess, sys, zipfile
from pathlib import Path
jars, out = Path(sys.argv[1]), Path(sys.argv[2])
LANG = "en_us es_es es_mx pt_br fr_fr de_de it_it ru_ru pl_pl zh_cn zh_tw ja_jp ko_kr nl_nl tr_tr uk_ua".split()
ffmpeg = shutil.which("ffmpeg")


def smaller(d):
    if not ffmpeg:
        return d
    r = subprocess.run([ffmpeg, "-v", "error", "-f", "ogg", "-i", "-", "-map", "0:a:0", "-map_metadata", "-1", "-c:a", "libvorbis", "-q:a", "0", "-f", "ogg", "-"], input=d, capture_output=True)
    return r.stdout if r.returncode == 0 and 0 < len(r.stdout) < len(d) else d


def put(mod, z):
    n = size = 0
    for i in z.infolist():
        f = i.filename
        if i.is_dir() or not (f.startswith(("assets/", "data/")) or f == "pack.mcmeta") or f.startswith("assets/flywheel/flywheel/"):
            continue
        if "/lang/" in f and Path(f).stem not in LANG or f.endswith((".bbmodel", ".psd", ".md")):
            continue
        d = z.read(i)
        if f.endswith(".ogg"):
            d = smaller(d)
        t = out / ("sounds" if f.endswith(".ogg") else "assets") / f"mod-{mod}" / f
        t.parent.mkdir(parents=True, exist_ok=True)
        t.write_bytes(d)
        n, size = n + 1, size + len(d)
    print(f"{mod}: {n} files, {size / 1e6:.1f} MB")
    if not n:
        sys.exit("no files for " + mod)


create = zipfile.ZipFile(next(jars.glob("create-*.jar")))
put("create", create)
for n in create.namelist():
    for mod in ("flywheel", "ponder"):
        if n.lower().startswith(f"meta-inf/jarjar/{mod}-forge"):
            put(mod, zipfile.ZipFile(io.BytesIO(create.read(n))))
put("forge", zipfile.ZipFile(jars / "forge-universal.jar"))
