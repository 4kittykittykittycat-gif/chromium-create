#!/usr/bin/env python3
"""Start the real Forge client with the mod once and keep every class as Forge changed it. Usage: dump.py <cache> <out>
Nothing this makes may be committed unlocked: it holds Mojang's code."""
import hashlib, io, json, os, subprocess, sys, urllib.request, zipfile
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
HERE = Path(__file__).resolve().parent
CFG = json.loads((HERE.parent / "mod.json").read_text())
cache, out = Path(sys.argv[1]).resolve(), Path(sys.argv[2]).resolve()
mc = cache / "mc"; mc.mkdir(parents=True, exist_ok=True); out.mkdir(parents=True, exist_ok=True)
def get(url, f=None, sha1=None):
    if f and f.exists() and (not sha1 or hashlib.sha1(f.read_bytes()).hexdigest() == sha1): return f
    for i in range(5):
        try:
            d = urllib.request.urlopen(urllib.request.Request(url, headers={"User-Agent": "chromium-create build"}), timeout=120).read(); break
        except Exception as e:
            print("retry", url, e)
            if i == 4: raise
    if sha1 and hashlib.sha1(d).hexdigest() != sha1: sys.exit("checksum mismatch " + url)
    if not f: return d
    f.parent.mkdir(parents=True, exist_ok=True); f.write_bytes(d); return f
MC, FORGE = CFG["minecraft"], CFG["forge"]; full = f"{MC}-{FORGE}"
base = f"https://maven.minecraftforge.net/net/minecraftforge/forge/{full}/forge-{full}"
inst = get(base + "-installer.jar", cache / "installer.jar")
uni = get(base + "-universal.jar", cache / "forge-universal.jar")
(mc / "launcher_profiles.json").write_text('{"profiles":{}}')
ver = f"{MC}-forge-{FORGE}"
if not (mc / "versions" / ver / f"{ver}.json").exists():
    subprocess.run(["java", "-jar", inst, "--installClient", mc], check=True, cwd=cache)
fj = json.loads((mc / "versions" / ver / f"{ver}.json").read_text()); v = json.loads((HERE.parent.parent / "versions" / MC / "version.json").read_text()); vj = json.loads(get(v["manifest"], cache / "vanilla.json", v["manifestSha1"]).read_text())
libs = []
def allowed(l):
    r = l.get("rules"); ok = not r
    for x in r or []:
        if x.get("os", {}).get("name", "linux") == "linux": ok = x["action"] == "allow"
    return ok
seen = set()
for l in fj["libraries"] + vj["libraries"]:
    if not allowed(l) or "artifact" not in l.get("downloads", {}): continue
    g = l["name"].split(":"); k = (g[0], g[1], g[3] if len(g) > 3 else "")
    if k in seen: continue
    seen.add(k); a = l["downloads"]["artifact"]; f = mc / "libraries" / a["path"]
    if a["url"]: get(a["url"], f, a.get("sha1"))
    libs.append(f)
mods = mc / "mods"; mods.mkdir(exist_ok=True); have = []
for m in CFG["mods"]:
    vs = json.loads(get(f"https://api.modrinth.com/v2/project/{m['project']}/version?loaders=%5B%22forge%22%5D&game_versions=%5B%22{MC}%22%5D"))
    f = next(x for v in vs for x in v["files"] if x["filename"] == m["file"])
    have.append(get(f["url"], mods / f["filename"], m["sha1"]))
# assets: only the list, sounds are not needed here
ai = vj["assetIndex"]; get(ai["url"], mc / "assets/indexes" / (ai["id"] + ".json"), ai["sha1"])
idx = json.loads((mc / "assets/indexes" / (ai["id"] + ".json")).read_text())["objects"]
need = [o["hash"] for n, o in idx.items() if not n.endswith(".ogg") and "/lang/" not in n]
with ThreadPoolExecutor(16) as ex: list(ex.map(lambda h: get(f"https://resources.download.minecraft.net/{h[:2]}/{h}", mc / "assets/objects" / h[:2] / h), need))
# every class name of the game, Forge and the mods (also the jars inside them)
names = set()
def scan(b, deep=0):
    with zipfile.ZipFile(b) as z:
        for n in z.namelist():
            if n.endswith(".class") and "META-INF" not in n and "-info" not in n: names.add(n[:-6].replace("/", "."))
            if n.endswith(".jar") and deep < 3: scan(io.BytesIO(z.read(n)), deep + 1)
srg = next(mc.glob(f"libraries/net/minecraft/client/*/client-*-srg.jar"))
for f in [srg, uni, *have, *mc.glob('libraries/net/minecraftforge/forge/*/*-client.jar')]: scan(f)  # the last one has the classes Forge adds to the game
for f in libs:
    if "fmlcore" in f.name or "javafmllanguage" in f.name or "lowcodelanguage" in f.name or "mclanguage" in f.name: scan(f)
lst = cache / "names.txt"; lst.write_text("\n".join(sorted(names)))
w = cache / "agent"; w.mkdir(exist_ok=True)
subprocess.run(["javac", "-d", w, HERE / "Dump.java"], check=True)
(w / "MF").write_text("Premain-Class: Dump\n")
subprocess.run(["jar", "cfm", cache / "agent.jar", w / "MF", "-C", w, "."], check=True)
sub = {"library_directory": mc / "libraries", "classpath_separator": ":", "version_name": ver, "natives_directory": cache / "natives", "launcher_name": "x", "launcher_version": "1",
       "classpath": ":".join(map(str, libs)), "auth_player_name": "Dev", "game_directory": mc, "assets_root": mc / "assets", "assets_index_name": ai["id"], "auth_uuid": "0" * 32,
       "auth_access_token": "0", "clientid": "0", "auth_xuid": "0", "user_type": "legacy", "version_type": "release"}
def args(j, k):
    r = []
    for a in j["arguments"].get(k, []):
        if isinstance(a, str):
            for x, y in sub.items(): a = a.replace("${" + x + "}", str(y))
            r.append(a)
    return r
cmd = ["java", "-Xmx5g", f"-javaagent:{cache / 'agent.jar'}={out / 'classes'},{lst},150", *args(vj, "jvm"), *args(fj, "jvm"), fj["mainClass"], *args(vj, "game"), *args(fj, "game")]
(out / "classes").mkdir(exist_ok=True)
with open(out / "game.log", "w") as log: r = subprocess.run(["xvfb-run", "-a", "-s", "-screen 0 1280x720x24", *map(str, cmd)], cwd=mc, stdout=log, stderr=subprocess.STDOUT, timeout=2400)
n = sum(1 for _ in (out / "classes").rglob("*.class")); print("exit", r.returncode, "classes", n, "of", len(names))
import shutil
for f in [uni, srg, *have, *mc.glob("libraries/de/oceanlabs/mcp/mcp_config/*/*")]:
    if f.is_file(): (out / "in").mkdir(exist_ok=True); shutil.copy(f, out / "in" / f.name)
for f in libs: (out / "libs").mkdir(exist_ok=True); shutil.copy(f, out / "libs" / f.name)
for g in ("fmlcore", "javafmllanguage", "lowcodelanguage", "mclanguage"): shutil.copy(next(mc.glob(f"libraries/net/minecraftforge/{g}/*/*.jar")), out / "libs")
for x in ("com/google/code/findbugs/jsr305/3.0.2/jsr305-3.0.2", "org/teavm/teavm-jso/0.13.1/teavm-jso-0.13.1", "org/teavm/teavm-jso-apis/0.13.1/teavm-jso-apis-0.13.1", "org/teavm/teavm-interop/0.13.1/teavm-interop-0.13.1",
          "org/jcraft/jorbis/0.0.17/jorbis-0.0.17", "ca/weblite/java-objc-bridge/1.1/java-objc-bridge-1.1", "org/teavm/teavm-classlib/0.13.1/teavm-classlib-0.13.1"):
    get("https://repo1.maven.org/maven2/" + x + ".jar", out / "libs" / (x.split("/")[-1] + ".jar"))
sys.exit(0 if n > 8000 else 1)
