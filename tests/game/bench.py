"""How much work the game itself does, in a world that is always the same. For comparing two builds: the picture is drawn without a
graphics card here, so frames per second say little, but the time in the game's own code does."""
import json, sys, time

P = sys.modules["__main__"]


def totals(p):
    nodes = {n["id"]: n for n in p["nodes"]}
    parent = {c: n["id"] for n in p["nodes"] for c in n.get("children", ())}
    total = {}
    for node, us in zip(p["samples"], p["timeDeltas"]):
        seen = set()
        while node is not None:
            n = nodes[node]["callFrame"]["functionName"]
            if n not in seen:
                seen.add(n)
                total[n] = total.get(n, 0) + us
            node = parent.get(node)
    return total


def ms(t, *names):
    return max(t.get(n, 0) for n in names) / 1000


def t_bench(g):
    g.menu()
    g.click("Singleplayer")
    s = g.until("world list", lambda s: s["screen"] in ("SelectWorldScreen", "CreateWorldScreen"), 180)
    if s["screen"] == "SelectWorldScreen":
        g.click("Create New World")
        g.screen("CreateWorldScreen", 180)
    g.click("Game Mode")
    g.click("Game Mode")
    g.click("World", "TabButton")
    g.pg.wait_for_timeout(800)
    g.aim(425, 173)  # the box for the seed
    g.pg.mouse.down(); g.pg.wait_for_timeout(60); g.pg.mouse.up()
    g.pg.keyboard.type("eaglercraft", delay=30)
    g.shot("seed")
    began = time.time()
    g.click("Create New World", "Button")
    P.enter(g)
    print(f"BENCH world opens {time.time() - began:.0f} s", flush=True)
    for c in ("/gamerule doMobSpawning false", "/gamerule doDaylightCycle false", "/gamerule doWeatherCycle false", "/time set 6000", "/weather clear", "/kill @e[type=!player]"):
        g.command(c)
    for _ in range(10):  # fly
        for _ in range(2):
            g.key(" ", 60)
        g.pg.wait_for_timeout(700)
        y = g.state()["world"]["y"]
        g.pg.wait_for_timeout(1500)
        if abs(g.state()["world"]["y"] - y) < 0.05:
            break
    p = P.Profile(g, "loading land")
    g.key(" ", 400)
    g.command("/tp @s 200 110 200 45 30")
    began = time.time()
    while time.time() - began < 420 and g.state()["world"]["chunks"] < 200:
        g.pg.wait_for_timeout(4000)
    g.pg.wait_for_timeout(30000)
    print(f"BENCH land after {time.time() - began:.0f} s", flush=True)
    t = totals(p.cdp.send("Profiler.stop")["profile"])
    print(f"BENCH building the land's picture {ms(t, 'net.minecraft.client.renderer.chunk.ChunkRenderDispatcher$RenderChunk$RebuildTask::doTask'):.0f} ms, {g.state()['world']['chunks']} chunks", flush=True)
    g.shot("place")
    for turn in range(2):
        p, w = P.Profile(g, "standing"), P.WorldProfile(g, "standing")
        fps, secs = [], 20
        for _ in range(10):
            g.pg.wait_for_timeout(secs * 100)
            fps.append(g.state()["fps"])
        raw = p.cdp.send("Profiler.stop")["profile"]
        P.Profile.write(raw, f"bench {turn + 1}, the page", p.at)
        t = totals(raw)
        frames = sum(fps) / len(fps) * secs
        print(f"BENCH {turn + 1}: {g.state()['world']['chunks']} chunks, {sum(fps) / len(fps):.0f} fps, tick {ms(t, 'net.minecraft.client.Minecraft::tick') / secs / 20:.2f} ms, picture {ms(t, 'net.minecraft.client.renderer.GameRenderer::render') / frames:.2f} ms, all of the page {(sum(t.values()) and ms(t, '(root)') - ms(t, '(idle)')) / secs / 10:.0f} %", flush=True)
        w.name = f"bench {turn + 1}, the world"
        w.stop()


TESTS = {"bench": t_bench}
