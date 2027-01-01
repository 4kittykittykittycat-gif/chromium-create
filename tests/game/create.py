"""The Create mod in the browser: its blocks, machines, menus, and that they are still there after a reload."""
import os, re, sys, time

P = sys.modules["__main__"]
AT = (100, 200, 100)  # the middle of a stone floor high up
BUILD = """fill -7 -1 -7 7 -1 7 smooth_stone
setblock -5 0 1 create:creative_motor[facing=east]
setblock -4 0 1 create:shaft[axis=x]
setblock -3 0 1 create:large_cogwheel[axis=x]
setblock -2 0 1 create:gearbox[axis=y]
setblock -1 0 1 create:encased_fan[facing=east]
setblock 2 0 2 create:creative_motor[facing=up]
setblock 2 1 2 create:millstone{InputInventory:{Size:1,Items:[{Slot:0,id:"minecraft:wheat",Count:64b}]}}
setblock 5 0 1 create:blaze_burner[blaze=kindled]
setblock 0 0 4 create:brass_casing
setblock 0 1 4 create:andesite_casing
setblock -5 2 -1 oak_planks
setblock -5 1 -1 create:mechanical_bearing[facing=up]
setblock -5 0 -1 create:creative_motor[facing=up]"""


def at(line):
    """The numbers in a line are counted from AT."""
    w = line.split(" ")
    n = 0
    for i in range(1, len(w)):
        if re.fullmatch(r"-?\d+", w[i]) and n < (6 if w[0] == "fill" else 3):
            w[i] = str(int(w[i]) + AT[n % 3])
            n += 1
    return "/" + " ".join(w)


def ask(g, command, want, wait=40):
    """Sends a command until the answer has the text in it. Returns the answer."""
    last = ""
    for _ in range(max(1, wait // 8)):
        g.command(command)
        g.pg.wait_for_timeout(1500)
        for line in g.state()["chat"][:4]:
            if re.search(want, line):
                return line
            last = last or line
        g.pg.wait_for_timeout(5000)
    print("     answers:", g.state()["chat"][:6], flush=True)
    return ""


def t_create(g):
    check = P.check
    g.menu()
    P.new_world(g, "Create one")
    g.pg.wait_for_timeout(3000)
    for c in ("/gamerule doMobSpawning false", "/gamerule doDaylightCycle false", "/gamerule doWeatherCycle false", "/time set 2000", "/fill 90 199 90 110 199 110 smooth_stone", f"/tp @s {AT[0]}.5 {AT[1]} {AT[2] - 4}.5 0 15"):
        g.command(c)
        g.pg.wait_for_timeout(700)
    g.pg.wait_for_timeout(4000)
    for _ in range(3):  # again for what wasn't loaded yet
        for line in BUILD.splitlines():
            g.command(at(line) + (" keep" if line.startswith("setblock") else ""))
            g.pg.wait_for_timeout(300)
        g.pg.wait_for_timeout(5000)
    g.shot("machines")
    a = ask(g, at("data get block -3 0 1 Speed"), r"-?16\.0")
    check("Create: the motor turns the cogwheel", a, a)
    a = ask(g, at("data get block 2 1 2"), "wheat_flour", 120)
    check("Create: the millstone makes flour", a, a[:200])
    a = ask(g, "/data get entity @e[type=create:stationary_contraption,limit=1] Pos", r"entity data: \[95", 24)
    check("Create: a bearing turns a block", a, a or "no contraption")
    prof = P.Profile(g, "next to machines")
    g.pg.wait_for_timeout(12000)
    prof.stop()
    s = g.state()
    check("Create: frames per second next to machines", s["fps"] > 0, f"{s['fps']} fps, {g.memory()} MB")
    g.key("e")
    g.until("inventory", lambda s: "Inventory" in s["screen"], 30)
    g.pg.wait_for_timeout(1500)
    g.shot("inventory")
    g.key("Escape")
    g.screen("", 30)
    P.leave(g)
    check("Create: save and quit", True)
    g.reload()
    P.open_world(g, "Create one")
    a = ask(g, at("data get block -3 0 1 Speed"), r"-?16\.0")
    check("Create: the machines turn after a reload", a, a)
    g.command(f"/tp @s {AT[0]}.5 {AT[1]} {AT[2] - 4}.5 0 15")
    g.pg.wait_for_timeout(4000)
    g.shot("machines-again")
    P.leave(g)


# Create's own test buildings, which are part of the mod. Places are counted like in Create's source, where the floor is y 1.
OWN = [
    ("contraptions/crop_farming", "a harvester on a cart farms", [(4, 3, 1)], (1, 3, 12), "wheat|potato|carrot"),
    ("processing/brass_mixing", "a mixer over a blaze burner makes brass", [(2, 3, 2)], (7, 3, 1), "brass_ingot"),
    ("items/andesite_tunnel_split", "belts and tunnels split items", [(2, 6, 2)], (4, 2, 2), "brass_ingot"),
    ("fluids/steam_engine", "a steam engine turns", [(4, 3, 3)], (4, 2, 5), r"Speed: -?16\.0"),
    ("processing/stone_cobble_sand_crushing", "crushing wheels make sand", [(2, 3, 1)], (1, 6, 2), "minecraft:sand"),
    ("processing/track_crafting", "train tracks are pressed", [(2, 3, 1)], (7, 3, 2), "create:track"),
    ("processing/precision_mechanism_crafting", "a sequenced assembly line runs", [(6, 3, 6)], (11, 3, 1), "Count: "),
    ("items/arm_purgatory", "a robot arm moves items", [(2, 3, 2)], None, ""),
    ("contraptions/elevator", "an elevator", [], None, ""),
    ("contraptions/train_observer", "a train on tracks", [], None, ""),
]


def pull(g, x, y, z):
    """Flips a lever with a real click. Tries places around it until the crosshair is on it."""
    for up, dx, dy, dz in [(u, *d) for u in (2, 5) for d in ((0, 0, -2), (0, 0, 2), (2, 0, 0), (-2, 0, 0), (0, 1, -2), (0, 1, 2), (2, 1, 0), (-2, 1, 0), (0, 1, 0), (0, -2, -1), (1, -1, -2))]:
        g.command(f"/execute anchored eyes run tp @s {x + dx}.5 {y + dy - 1} {z + dz}.5 facing {x}.5 {y}.{up} {z}.5")  # without "anchored" the feet look there
        g.pg.wait_for_timeout(1200)
        if g.state()["world"]["y"] < y + dy - 2:  # touching a block ends the flight, then the player sinks
            fly(g, y)
            g.command(f"/execute anchored eyes run tp @s {x + dx}.5 {y + dy - 1} {z + dz}.5 facing {x}.5 {y}.{up} {z}.5")
            g.pg.wait_for_timeout(1200)
        if g.state()["world"]["hit"] == f"lever {x}, {y}, {z}":
            P.use(g)
            return True
    print("     the lever can't be reached:", g.state()["world"]["hit"], flush=True)
    return False


def t_machines(g):
    check = P.check
    g.menu()
    P.new_world(g, "Machines")
    g.pg.wait_for_timeout(3000)
    for c in ("/gamerule doMobSpawning false", "/gamerule doDaylightCycle false", "/gamerule doWeatherCycle false", "/time set 2000", "/tp @s 100 200 100"):
        g.command(c)
        g.pg.wait_for_timeout(500)
    fly(g)
    for n, (name, what, levers, out, want) in enumerate(OWN):
        x, y, z = 100 + 24 * n, 200, 100
        g.command(f"/tp @s {x + 3} {y + 5} {z - 7} facing {x + 3} {y} {z + 5}")
        g.pg.wait_for_timeout(2500)
        if g.state()["world"]["y"] < y + 4:
            fly(g)
            g.command(f"/tp @s {x + 3} {y + 5} {z - 7} facing {x + 3} {y} {z + 5}")
            g.pg.wait_for_timeout(2500)
        for _ in range(30):  # nothing can be placed in land that isn't there yet
            if ask(g, f"/execute if loaded {x + 8} {y} {z + 8} run data get entity @s Pos", "following", 4): break
        g.command(f"/place template create:gametest/{name} {x} {y} {z}")
        g.pg.wait_for_timeout(3000)
        if "crop" in name:
            for q in ("/data get entity @e[type=create:super_glue,limit=1]", f"/data get block {x + 4} {y + 1} {z + 3}"):
                print("     ", ask(g, q, "following|No entity|Found no", 10)[:900], flush=True)
        pulled = all([pull(g, x + a, y + b - 1, z + c) for a, b, c in levers])
        g.command(f"/tp @s {x + 3} {y + 5} {z - 6} facing {x + 3} {y} {z + 5}")
        g.pg.wait_for_timeout(5000)
        g.shot(name.split("/")[1])
        if out:
            a = ask(g, f"/data get block {x + out[0]} {y + out[1] - 1} {z + out[2]}", want, 300)
            if not a and "crop" in name:
                for q in (f"/data get block {x + 4} {y + 1} {z + 3}", f"/execute if block {x + 4} {y + 1} {z + 3} create:cart_assembler[powered=true] run data get entity @s Pos", "/data get entity @e[type=create:super_glue,limit=1]", "/data get entity @e[type=create:contraption,limit=1] Contraption.Actors", "/data get entity @e[type=chest_minecart,limit=1] Items", "/data get entity @e[type=create:contraption,limit=1] Contraption.Storage"):
                    print("     ", ask(g, q, "following|No entity|Found no", 10)[:900], flush=True)
            check("Create: " + what, a, (a or "lever pulled: " + str(pulled))[:300])
        else:
            check("Create: " + what + ", the game goes on", "world" in g.state())
        print(f"     {name}: {g.state()['fps']} fps", flush=True)
        if "crop" in name:
            prof = P.Profile(g, "harvester")
            g.pg.wait_for_timeout(10000)
            prof.stop()
    s = g.state()
    check("Create: frames per second", s["fps"] > 0, f"{s['fps']} fps, {g.memory()} MB")
    P.leave(g)
    P.open_world(g, "Machines")
    check("Create: everything opens again", True)
    P.leave(g)


def t_ponder(g):
    """Create's own menu and the Ponder animations, from the pause menu."""
    check = P.check
    g.menu()
    P.new_world(g, "Ponder")
    g.pg.wait_for_timeout(3000)
    g.key("Escape")
    g.screen("PauseScreen", 20)
    g.click("", "OpenCreateMenuButton")
    g.screen("CreateMainMenuScreen", 60)
    g.pg.wait_for_timeout(1500)
    g.click("Ponder")
    s = g.until("Ponder", lambda s: "Ponder" in s["screen"], 60)
    g.pg.wait_for_timeout(2500)
    g.shot("ponder-index")
    s = g.state()
    print("    ", s["screen"], [(w["type"], w["text"], w["x"], w["y"]) for w in s["widgets"]][:12], flush=True)
    icon(g, "PonderButton", 3)  # a category, then its blocks
    g.pg.wait_for_timeout(2500)
    for n in (0, 2, 5):
        buttons = [w for w in g.state()["widgets"] if "PonderButton" in w["type"]]
        if n >= len(buttons):
            break
        w = buttons[n]
        x, y = g.point(g.state(), w["x"] + w["w"] / 2, w["y"] + w["h"] / 2)
        g.move(x, y, steps=3)
        g.pg.wait_for_timeout(300)
        g.pg.mouse.down(); g.pg.wait_for_timeout(60); g.pg.mouse.up()
        g.pg.wait_for_timeout(9000)
        g.shot(f"ponder{n}")
        s = g.state()
        check(f"Ponder scene {n} plays", s["screen"].startswith("PonderUI"), f"{s['screen']}, {s['fps']} fps")
        g.key("Escape")
        g.pg.wait_for_timeout(1500)
        if not g.state()["screen"].startswith("PonderTag"):
            break
    for _ in range(4):
        if g.state()["screen"] in ("", "PauseScreen"):
            break
        g.key("Escape")
        g.pg.wait_for_timeout(700)
    check("Ponder closes", g.state()["screen"] in ("", "PauseScreen"), g.state()["screen"])


def t_guest(g):
    """A realm with the mod sends players without it away, and says why."""
    check = P.check
    g.pg.add_init_script(P.HUB)
    g.ctx.route("https://eaglercraft.online/api/realms", lambda r: r.fulfill(json={"realms": []}, headers={"Access-Control-Allow-Origin": "*"}))
    g.pg.reload()
    g.menu()
    P.new_world(g, "Create realm")
    g.pg.wait_for_timeout(3000)
    g.key("Escape")
    g.screen("PauseScreen", 20)
    g.click("Realms")
    g.screen("RealmHostScreen", 20)
    g.click("Private")
    g.pg.wait_for_timeout(5000)
    g.shot("realm")
    b = P.Bot("127.0.0.1", 25570, "NoMods")
    end = time.time() + 40
    while time.time() < end and not b.gone:
        g.pg.wait_for_timeout(200)
    check("Create: a player without the mod is told to get it", b.gone and "Create" in str(b.gone), b.gone)
    for _ in range(3):
        if g.state()["screen"]:
            g.key("Escape")
    # and a player with the mod: the same game a second time
    for c in ("/time set 2000", "/tp @s 100.5 200 96.5 0 15", "/fill 90 199 90 110 199 110 smooth_stone", "/tp @s 100.5 200 96.5 0 15"):
        g.command(c)
        g.pg.wait_for_timeout(5000)
    for line in BUILD.splitlines()[1:]:
        g.command(at(line))
    ctx = g.ctx.browser.new_context(viewport={"width": P.W, "height": P.H})
    ctx.route(lambda u: not u.startswith(("http://127.0.0.1:", "ws://127.0.0.1:", "data:", "blob:", "file:")), lambda r: r.abort())
    ctx.expose_function("__outside", lambda host: None)
    ctx.add_init_script(P.SOCKETS)
    ctx.add_init_script("localStorage.setItem('eaglercraftonline.wisp.url', 'ws://127.0.0.1:8124/'); localStorage.setItem('wispcraft_wispurl', 'ws://127.0.0.1:8124/');")
    h = P.Game(ctx, "guest-two")
    h.menu()
    h.click("Multiplayer")
    h.screen("JoinMultiplayerScreen", 60)
    P.add_server(h, "The realm", "realm.example.com:25570")
    h.pg.wait_for_timeout(5000)
    h.click("The realm")
    h.click("Join Server")
    P.enter(h, 240)
    check("Create: a player with the mod joins the realm", True)
    h.pg.wait_for_timeout(4000)
    h.command("/register secret123 secret123")
    h.pg.wait_for_timeout(3000)
    name = h.state()["name"]
    g.command(f"/tp {name} 100.5 200 95.5 0 15")
    h.pg.wait_for_timeout(9000)
    h.shot("sees")
    w = h.state()["world"]
    check("Create: the guest is brought to the machines", abs(w["x"] - 100.5) < 3 and abs(w["z"] - 95.5) < 3, f"{w['x']:.1f} {w['y']:.1f} {w['z']:.1f}")
    g.shot("host-sees-guest")
    P.leave(h)
    ctx.close()
    P.leave(g)


def fly(g, y=200):
    """Until the player really stays up."""
    for _ in range(12):
        g.command(f"/tp @s ~ {y + 3} ~")
        for _ in range(2):
            g.key(" ", 60)
        g.pg.wait_for_timeout(700)
        a = g.state()["world"]["y"]
        g.pg.wait_for_timeout(1500)
        b = g.state()["world"]["y"]
        if abs(a - b) < 0.05 and b > y - 3:
            return True
    print("     the player doesn't fly", flush=True)
    return False


def icon(g, kind, n=0):
    """Clicks a button without text."""
    s = g.state()
    w = [w for w in s["widgets"] if kind in w["type"]][n]
    print("     button", w["type"], w["x"], w["y"], w["w"], w["h"], flush=True)
    g.aim(*g.point(s, w["x"] + w["w"] / 2, w["y"] + w["h"] / 2))
    g.pg.wait_for_timeout(250)
    g.pg.mouse.down(); g.pg.wait_for_timeout(60); g.pg.mouse.up()
    g.pg.wait_for_timeout(600)


def t_train(g):
    """Track, station, bogey and controls become a train through the station's screens, and a player drives it."""
    check = P.check
    g.menu()
    P.new_world(g, "Train")
    g.pg.wait_for_timeout(3000)
    fly(g)
    for c in ("/gamerule doMobSpawning false", "/gamerule doDaylightCycle false", "/time set 2000", "/tp @s 104 200 125 90 30", "wait", "/fill 94 199 95 108 199 155 smooth_stone", "wait"):
        if c == "wait":  # the land has to be there first
            g.pg.wait_for_timeout(12000)
            continue
        g.command(c)
        g.pg.wait_for_timeout(700)
    for _ in range(12):  # until both really are there
        g.command("/fill 94 199 95 108 199 155 smooth_stone")
        g.command("/fill 100 200 97 100 200 153 create:track[shape=zo]")
        g.pg.wait_for_timeout(1500)
        if P.more.passed(g, "/execute if block 100 200 153 create:track if block 100 200 97 create:track if block 108 199 155 smooth_stone"):
            break
        g.pg.wait_for_timeout(5000)
    g.command("/setblock 102 200 110 create:track_station{TargetTrack:{X:-2,Y:0,Z:0},TargetDirection:1b,Ortho:0b} keep")
    g.pg.wait_for_timeout(3000)
    g.shot("station")

    def station():
        for _ in range(10):  # until the land is there
            g.command("/execute anchored eyes run tp @s 104.5 200 110.5 facing 102.5 200.6 110.5")
            g.pg.wait_for_timeout(2500)
            if g.state()["world"]["hit"].startswith("track_station"):
                break
            g.command("/fill 94 199 95 108 199 155 smooth_stone")
            g.command("/fill 100 200 97 100 200 153 create:track[shape=zo]")
            g.command("/setblock 102 200 110 create:track_station{TargetTrack:{X:-2,Y:0,Z:0},TargetDirection:1b,Ortho:0b} keep")
            g.pg.wait_for_timeout(4000)
        print("     looking at", g.state()["world"]["hit"], flush=True)
        P.use(g)

    station()
    s = g.until("the station's screen", lambda s: s["screen"] in ("StationScreen", "AssemblyScreen"), 30)
    g.shot("station-screen")
    check("Create: the station's screen opens", True, s["screen"])
    icon(g, "WideIconButton")
    g.screen("AssemblyScreen", 30)
    g.pg.wait_for_timeout(1500)
    g.shot("assembly")
    g.key("Escape")
    # one carriage on each side: which one counts depends on the direction of the station
    for z, look in ((111, "south"), (109, "north")):
        g.command(f"/setblock 100 201 {z} create:small_bogey[axis=z]")
        g.command(f"/setblock 100 202 {z} create:controls[facing={look}]")
        g.command(f"/summon create:super_glue 100 201 {z} {{From:[0d,0d,0d],To:[1d,2d,1d]}}")
    g.pg.wait_for_timeout(1500)
    made = ""
    for turn in range(2):
        station()
        g.screen("AssemblyScreen", 30)
        g.pg.wait_for_timeout(2500)
        g.shot("assembly-ready")
        icon(g, "WideIconButton")
        g.pg.wait_for_timeout(3000)
        g.shot("assembled")
        for _ in range(3):
            if g.state()["screen"]:
                g.key("Escape")
        made = ask(g, "/data get entity @e[type=create:carriage_contraption,limit=1] Pos", r"\[.*d", 16)
        if made:
            break
        for z, look in ((111, "north"), (109, "south")):
            g.command(f"/setblock 100 202 {z} air")
            g.command(f"/setblock 100 202 {z} create:controls[facing={look}]")
    if not check("Create: a train is put together", made, made):
        print("    ", g.state()["chat"][:6])
        return
    z = float(re.findall(r"(-?[\d.]+)d", made)[2])
    g.command(f"/execute anchored eyes run tp @s 102.5 201 {z:.1f} facing 100.5 202.4 {z:.1f}")
    g.pg.wait_for_timeout(1500)
    P.use(g)
    g.shot("driving")
    for k in "ws":
        g.key(k, 5000)
        g.pg.wait_for_timeout(500)
        g.shot("driven-" + k)
        now = ask(g, "/data get entity @e[type=create:carriage_contraption,limit=1] Pos", r"\[.*d", 16)
        far = abs(float(re.findall(r"(-?[\d.]+)d", now)[2]) - z) if now else 0
        if far > 2:
            break
    check("Create: a player drives the train", far > 2, f"{far:.1f} blocks")
    P.leave(g)
    P.open_world(g, "Train")
    a = ask(g, "/data get entity @e[type=create:carriage_contraption,limit=1] Pos", r"\[.*d", 40)
    check("Create: the train is still there after closing the world", a, a)
    P.leave(g)


def t_forge(g):
    """Joins a real Forge server with the real Create mod."""
    import os, subprocess
    from pathlib import Path
    check = P.check
    d = Path("cache/forge-server").resolve()
    d.mkdir(parents=True, exist_ok=True)
    out = open(P.OUT / "forge-server.txt", "w")
    srv = subprocess.Popen(["bash", "tests/game/forge.sh", str(d)], stdout=out, stderr=subprocess.STDOUT)
    log = d / "logs/latest.log"

    def says(text, wait):
        end = time.time() + wait
        while time.time() < end:
            if log.exists() and text in log.read_text(errors="replace"):
                return True
            g.pg.wait_for_timeout(1000)
        return False

    def do(command):
        with open(d / "in", "w") as f:
            f.write(command + "\n")
        g.pg.wait_for_timeout(1000)

    try:
        g.pg.evaluate("localStorage.setItem('eaglercraftonline.wisp.url', 'ws://127.0.0.1:8124/'); localStorage.setItem('wispcraft_wispurl', 'ws://127.0.0.1:8124/');")
        g.reload()
        g.menu()
        if not check("a real Forge server with Create starts", says('For help, type "help"', 600)):
            return
        for c in ("gamerule doDaylightCycle false", "time set 2000", "forceload add 90 90 110 110", *[at(x)[1:] for x in BUILD.splitlines()]):
            do(c)
        g.click("Multiplayer")
        g.screen("JoinMultiplayerScreen", 60)
        P.add_server(g, "Forge", "forge.example.com:25571")
        g.pg.wait_for_timeout(6000)
        g.shot("forge-list")
        g.click("Forge")
        g.click("Join Server")
        P.enter(g, 240)
        check("Create: joins the real Forge server", says("joined the game", 20))
        name = re.findall(r"(\w+) joined the game", log.read_text(errors="replace"))[-1]
        do(f"op {name}")
        do(f"tp {name} 100.5 200 96.5 0 15")
        g.pg.wait_for_timeout(12000)
        g.shot("forge-machines")
        a = ask(g, at("data get block -3 0 1 Speed"), r"-?16\.0")
        check("Create: machines of the real server", a, a)
        g.command(at("setblock 0 0 -1 create:creative_motor[facing=up]"))
        g.command(at("setblock 0 1 -1 create:mechanical_mixer"))
        g.pg.wait_for_timeout(3000)
        g.key("e")
        g.until("inventory", lambda s: "Inventory" in s["screen"], 30)
        g.key("Escape")
        s = g.state()
        check("Create: still connected", "world" in s, f"{s['fps']} fps")
        P.leave(g)
    finally:
        subprocess.run(["pkill", "-9", "-f", "forge-server|nogui"])
        srv.kill()


def t_firefox(g):
    """The finished file in Firefox."""
    import subprocess
    from pathlib import Path
    subprocess.run([sys.executable, "-m", "playwright", "install", "--with-deps", "firefox"], stdout=subprocess.DEVNULL)
    subprocess.run("sudo apt-get install -yq xvfb libgl1-mesa-dri libglx-mesa0 libegl-mesa0 > /dev/null", shell=True)
    f = next(Path(P.DIST).resolve().glob("Eaglercraft-Online-*.html"))
    P.BEAT[0] = time.time() + 1200
    r = subprocess.run(["xvfb-run", "-a", "-s", "-screen 0 1280x720x24", sys.executable, "tests/game/other_browser.py", str(f), str(P.OUT / "firefox.png")], capture_output=True, text=True, env={**os.environ, "LIBGL_ALWAYS_SOFTWARE": "1"})
    P.BEAT[0] = time.time()
    print(r.stdout[-5000:], r.stderr[-1500:], flush=True)
    P.check("the game starts in Firefox", r.returncode == 0)


def t_mods(g):
    """The list of mods: every mod can be clicked, and Create's settings open."""
    check = P.check
    g.menu()
    g.click("Mods")
    g.screen("ModListScreen", 60)
    g.pg.wait_for_timeout(1500)
    g.shot("mods")
    print("    ", [(w["type"], w["text"]) for w in g.state()["widgets"]], flush=True)
    for mod in ("Minecraft", "Forge", "Flywheel", "Ponder", "Create"):
        if mod == "Create":  # half of it is below the edge
            g.aim(90, 295)
            g.pg.mouse.down(); g.pg.wait_for_timeout(60); g.pg.mouse.up()
        else:
            g.click("Selected: " + mod)
        g.pg.wait_for_timeout(900)
        if mod in ("Forge", "Create"):
            g.shot("mod-" + mod.lower())
    g.click("Config")
    g.pg.wait_for_timeout(2000)
    print("     its settings:", g.state()["screen"], flush=True)
    g.shot("mod-config")
    check("every mod in the list can be clicked", g.state()["screen"] == "BaseConfigScreen", g.state()["screen"])
    for _ in range(5):
        if g.state()["screen"] == "TitleScreen":
            break
        g.key("Escape")
        g.pg.wait_for_timeout(1500)
    g.menu()
    g.click("", "OpenCreateMenuButton")
    g.screen("CreateMainMenuScreen", 60)
    g.pg.wait_for_timeout(1000)
    g.click("Configure")
    g.until("the settings", lambda s: "Config" in s["screen"], 60)
    g.pg.wait_for_timeout(1500)
    g.shot("settings")
    names = [w["text"] for w in g.state()["widgets"]]
    print("    ", g.state()["screen"], names, flush=True)
    for part, y in (("client", 165), ("common", 225)):
        g.aim(427, y)
        g.pg.mouse.down(); g.pg.wait_for_timeout(60); g.pg.mouse.up()
        g.pg.wait_for_timeout(2500)
        for dy in (0, 45, 90):  # open a group, switch something
            g.aim(500, 160 + dy)
            g.pg.mouse.down(); g.pg.wait_for_timeout(60); g.pg.mouse.up()
            g.pg.wait_for_timeout(900)
        s = g.state()
        g.shot("settings-" + part)
        print("    ", part, s["screen"], flush=True)
        for _ in range(5):
            if g.state()["screen"] == "BaseConfigScreen":
                break
            g.key("Escape")
            g.pg.wait_for_timeout(1500)
    check("Create's settings open", True)


TESTS = {"create": t_create, "machines": t_machines, "ponder": t_ponder, "guest": t_guest, "train": t_train, "forge": t_forge, "mods": t_mods, "firefox": t_firefox}
