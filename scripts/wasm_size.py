#!/usr/bin/env python3
"""What the browser code is made of: MB per package and the biggest functions. Usage: wasm_size.py <classes.wasm built with names>"""
import collections, sys

data = open(sys.argv[1], "rb").read()


def leb(p):
    r = s = 0
    while True:
        b = data[p]
        p += 1
        r |= (b & 127) << s
        s += 7
        if b < 128:
            return r, p


p, bodies, names = 8, [], {}
while p < len(data):
    sid = data[p]
    size, p = leb(p + 1)
    end = p + size
    if sid == 10:
        n, q = leb(p)
        for _ in range(n):
            z, q = leb(q)
            bodies.append(z)
            q += z
    elif sid == 0:
        n, q = leb(p)
        if data[q:q + n] == b"name":
            q += n
            while q < end:
                kind = data[q]
                z, q = leb(q + 1)
                stop = q + z
                if kind == 1:
                    c, r = leb(q)
                    for _ in range(c):
                        i, r = leb(r)
                        l, r = leb(r)
                        names[i] = data[r:r + l].decode("utf8", "replace")
                        r += l
                q = stop
    p = end
first = max(names) + 1 - len(bodies)
total, count, big = collections.Counter(), collections.Counter(), []
for i, z in enumerate(bodies):
    name = names.get(first + i, "?")
    parts = name.split("::")[0].split("$")[0].split("@")[0].split(".")[:-1]
    for d in range(1, min(len(parts), 6) + 1):
        total[".".join(parts[:d])] += z
        count[".".join(parts[:d])] += 1
    if not parts:
        total["(none)"] += z
        count["(none)"] += 1
    big.append((z, name))
print("SIZE", sum(bodies) / 1e6, "MB in", len(bodies), "functions")
for k, v in total.most_common(170):
    print(f"SIZE {v / 1e6:7.2f} MB {count[k]:7}  {k}")
for z, n in sorted(big, reverse=True)[:40]:
    print(f"SIZE BIG {z:9}  {n[:150]}")
