#!/usr/bin/env python3
"""Put our browser patches into Forge's version of the same files (three-way merge).
Usage: merge.py <version> <vanilla source> <forge source> <out>"""
import re, shutil, subprocess, sys, tempfile
from pathlib import Path
ROOT = Path(__file__).resolve().parent.parent
v, base, forge, out = sys.argv[1], Path(sys.argv[2]), Path(sys.argv[3]), Path(sys.argv[4])
P = ROOT / "versions" / v / "patches"; shutil.rmtree(out, ignore_errors=True); clean, bad = 0, []
for p in sorted(P.rglob("*.patch")):
    r = p.relative_to(P).as_posix()[:-6]; o = out / r; o.parent.mkdir(parents=True, exist_ok=True); shutil.copyfile(base / r, o)
    x = subprocess.run(["patch", "-p1", "--no-backup-if-mismatch", "-F2", "-s", "-d", str(out), "-i", str(p.resolve())], capture_output=True, text=True)
    if x.returncode: sys.exit("patch: " + r + x.stdout)
    # imports and Forge's side markers would only get in the way: imports are put together again after the merge
    texts = [o.read_text(), (base / r).read_text(), (forge / r).read_text()]; imps = [re.findall(r"^import .*;$", t, re.M) for t in texts]
    texts = [re.sub(r"^[ \t]*@OnlyIn\(Dist\.CLIENT\)\n", "", re.sub(r"^import .*;\n", "", t, flags=re.M), flags=re.M) for t in texts]
    texts = [re.sub(r"@org\.jetbrains\.annotations\.\w+ ?", "", t) for t in texts]
    texts = [re.sub(r"\n{2,}", "\n\n", t) for t in texts]
    t = tempfile.mkdtemp(); fs = [Path(t) / n for n in ("ours", "vanilla", "forge")]
    for f, x in zip(fs, texts): f.write_text(x)
    m = subprocess.run(["git", "merge-file", "-q", "--diff3", *map(str, fs)]); body = fs[0].read_text(); shutil.rmtree(t)
    keep = [i for i in {i[:-1].split('.')[-1]: i for i in imps[1] + imps[0] + imps[2]}.values() if re.search(r"\b" + i[:-1].split(".")[-1] + r"\b", body) and ".Dist;" not in i and ".OnlyIn;" not in i]
    if "Dist." in body: keep.append("import net.minecraftforge.api.distmarker.Dist;")
    o.write_text(re.sub(r"^(package .*;\n)", lambda k: k[1] + "\n" + "\n".join(sorted(keep)) + "\n", body, count=1, flags=re.M))
    if m.returncode: bad.append((r, m.returncode))
    else: clean += 1
# files only the mod needs changed: Forge's own source, mod/resolve.py edits it
for r in (ROOT / "mod/changed.txt").read_text().split():
    o = out / (r + ".java"); o.parent.mkdir(parents=True, exist_ok=True); shutil.copyfile(forge / (r + ".java"), o)
print(clean, "clean,", len(bad), "with conflicts,", sum(n for _, n in bad), "places")
for b in bad: print(*b)
