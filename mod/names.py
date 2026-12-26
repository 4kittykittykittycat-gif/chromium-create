#!/usr/bin/env python3
"""Forge's classes use numbers for the game's methods and fields (m_123_, f_123_). Give them Mojang's names.
Usage: names.py <joined.tsrg> <client.txt> <folder of classes> <out.jar>. The numbers are unique, so their text is enough."""
import re, struct, sys, zipfile
from pathlib import Path
def table(tsrg, proguard):
    cls, member = {}, {}  # obf class -> name; (obf class, obf member, descriptor or None) -> name
    prim = {"void": "V", "int": "I", "long": "J", "float": "F", "double": "D", "boolean": "Z", "byte": "B", "char": "C", "short": "S"}
    lines = Path(proguard).read_text().splitlines(); byname = {}
    for l in lines:
        if l[:1] not in " #" and l: n, o = l[:-1].split(" -> "); cls[o.replace(".", "/")] = n; byname[n] = o.replace(".", "/")
    def d(t):
        a = t.count("[]"); t = t.replace("[]", "")
        return "[" * a + (prim.get(t) or "L" + byname.get(t, t.replace(".", "/")) + ";")
    cur = None
    for l in lines:
        if not l or l[0] == "#": continue
        if l[0] != " ": cur = l[:-1].split(" -> ")[1].replace(".", "/"); continue
        left, o = l.strip().split(" -> "); t, n = left.split(":")[-1].split(" ", 1) if ":" in left else left.split(" ", 1)
        if "(" in n:
            n, a = n[:-1].split("("); member[cur, o, "(" + "".join(d(x) for x in a.split(",") if x) + ")" + d(t)] = n
        else: member[cur, o, None] = n
    out, clash = {}, 0; cur = None
    for l in Path(tsrg).read_text().splitlines()[1:]:
        if l[0] != "\t": cur = l.split(" ")[0]; continue
        if l.startswith("\t\t"): continue
        p = l.strip().split(" "); key = (cur, p[0], p[1] if p[1][0] == "(" else None); s = p[2] if key[2] else p[1]
        if re.fullmatch(r"[mf]_\d+_", s):
            n = member.get(key)
            if n is None: continue
            if out.get(s, n) != n: clash += 1
            out[s] = n
    return out, clash
def rename(data, names, miss):
    count, = struct.unpack_from(">H", data, 8); out, p, i = [data[:10]], 10, 1
    while i < count:
        tag = data[p]
        if tag == 1:
            n, = struct.unpack_from(">H", data, p + 1); end = p + 3 + n; t = data[p + 3:end]
            if t[:2] in (b"m_", b"f_") and t[-1:] == b"_":
                r = names.get(t.decode("latin1"))
                if r: t = r.encode()
                else: miss.add(t)
            out.append(b"\x01" + struct.pack(">H", len(t)) + t)
        else:
            end = p + {3: 5, 4: 5, 5: 9, 6: 9, 7: 3, 8: 3, 9: 5, 10: 5, 11: 5, 12: 5, 15: 4, 16: 3, 17: 5, 18: 5, 19: 3, 20: 3}[tag]; out.append(data[p:end])
        p = end; i += 2 if tag in (5, 6) else 1
    return b"".join(out) + data[p:]
if __name__ == "__main__":
    names, clash = table(sys.argv[1], sys.argv[2]); miss = set(); src = Path(sys.argv[3]); n = 0
    with zipfile.ZipFile(sys.argv[4], "w", zipfile.ZIP_DEFLATED, compresslevel=1) as z:
        for f in sorted(src.rglob("*.class")): z.writestr(zipfile.ZipInfo(f.relative_to(src).as_posix()), rename(f.read_bytes(), names, miss)); n += 1
    print(len(names), "names,", clash, "clashes,", n, "classes,", len(miss), "unknown", sorted(miss)[:5])
