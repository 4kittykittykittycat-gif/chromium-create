#!/usr/bin/env python3
"""Forge and the mod add entities with their own synced values. Writes mod/src/.../EntityDataLayout.java from the real classes.
Usage: layout.py <modded.jar> (after mod/source.sh, needs javap)"""
import collections, re, subprocess, sys, zipfile
from pathlib import Path
R = Path(__file__).resolve().parent.parent; F = "net/minecraft/network/syncher/EntityDataLayout.java"
z = zipfile.ZipFile(sys.argv[1]); c = [n[:-6] for n in z.namelist() if n.endswith(".class") and b"defineId" in z.read(n) and b"SynchedEntityData" in z.read(n)]
n = collections.Counter()
for k in c:
    t = subprocess.run(["javap", "-c", "-p", "-cp", sys.argv[1], k.replace("/", ".")], capture_output=True, text=True).stdout
    n[k.replace("/", ".")] += len(re.findall(r"SynchedEntityData\.defineId:", t))
o = R / "mod/src" / F; s = next(R / "versions" / v / "overlay" / F for v in ("1.20.1", "1.20.4") if (R / "versions" / v / "overlay" / F).exists()).read_text()
i = s.index("\tstatic {\n") + len("\tstatic {\n"); e = s.index("\t}\n", i); o.parent.mkdir(parents=True, exist_ok=True)
o.write_text(s[:i] + "".join(f'\t\tCOUNTS.put("{k}", {v});\n' for k, v in sorted(n.items()) if v) + s[e:]); print(len(n), "classes")
