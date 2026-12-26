"""The Create mod in the browser: its blocks, machines, menus, and that they are still there after a reload."""
import re, sys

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
setblock 0 1 4 create:andesite_casing"""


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
    for line in BUILD.splitlines():
        g.command(at(line))
        g.pg.wait_for_timeout(300)
    g.pg.wait_for_timeout(5000)
    g.shot("machines")
    a = ask(g, at("data get block -3 0 1 Speed"), r"-?16\.0")
    check("Create: the motor turns the cogwheel", a, a)
    a = ask(g, at("data get block 2 1 2"), "wheat_flour", 120)
    check("Create: the millstone makes flour", a, a[:200])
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


TESTS = {"create": t_create}
