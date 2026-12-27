"""Asked for by hand only: a private realm on the real Realms server, through the real relays, with two friends.
Nothing public is made and the realm is closed at the end."""
import re, sys, time
from bot import Bot

P = sys.modules["__main__"]
OURS = ("eaglerhost.xyz", ".sslip.io")
# the realm's code, read from what the Realms server answers, and which of our addresses were used
WATCH = """(() => { const Real = WebSocket; window.__used = []; window.WebSocket = new Proxy(Real, { construct(t, a) { const u = new URL(a[0], location.href);
    if (u.hostname !== '127.0.0.1' && !u.hostname.endsWith('eaglerhost.xyz') && !u.hostname.endsWith('.sslip.io')) { window.__outside(u.host); a = ['ws://127.0.0.1:9/', ...a.slice(1)]; }
    const s = new t(...a); window.__used.push(u.host);
    if (u.pathname === '/realm') s.addEventListener('message', e => { try { const m = /"code":"(\\w+)"/.exec(new TextDecoder().decode(new Uint8Array(e.data))); if (m && !window.__code) window.__code = m[1]; } catch (x) {} });
    return s; } }); })()"""


def player(g, name):
    ctx = g.ctx.browser.new_context(viewport={"width": P.W, "height": P.H})
    ctx.route(lambda u: not u.startswith(("http://127.0.0.1:", "data:", "blob:", "file:")), lambda r: r.abort())
    ctx.expose_function("__outside", lambda host: print("refused", host, flush=True))
    ctx.add_init_script(WATCH)
    h = P.Game(ctx, name)
    h.menu()
    return h


def said(g, text, wait=60):
    end = time.time() + wait
    while time.time() < end:
        if any(text in c for c in g.state()["chat"]):
            return True
        g.pg.wait_for_timeout(300)
    return False


def t_live(g):
    import create as C
    check = P.check
    g.pg.close()
    g = player(g, "host")
    P.new_world(g, "Live realm")
    g.pg.wait_for_timeout(3000)
    for c in ("/time set 2000", "/tp @s 100.5 200 96.5 0 15", "/fill 90 199 90 110 199 110 smooth_stone", "/tp @s 100.5 200 96.5 0 15", "/setworldspawn 100 200 96"):
        g.command(c)
        g.pg.wait_for_timeout(5000)
    for line in C.BUILD.splitlines()[1:]:
        g.command(C.at(line))
    g.key("Escape")
    g.screen("PauseScreen", 20)
    g.click("Realms")
    g.screen("RealmHostScreen", 20)
    g.click("Private")
    code = None
    for _ in range(60):
        g.pg.wait_for_timeout(500)
        code = g.pg.evaluate("window.__code || ''")
        if code:
            break
    print("host used", g.pg.evaluate("[...new Set(window.__used)]"))
    if not check("live: the real Realms server gives a code", code):
        g.shot("no-code")
        return
    for _ in range(3):
        if g.state()["screen"]:
            g.key("Escape")
    where = code.lower() + ".eaglerhost.xyz"
    try:
        b = Bot(where, 25565, "NoMods")
        end = time.time() + 40
        while time.time() < end and not b.gone:
            g.pg.wait_for_timeout(200)
        check("live: a player without the mod is told to get it", b.gone and "Create" in str(b.gone), b.gone)
    except OSError as e:
        check("live: a player without the mod is told to get it", False, e)
    friends = []
    for n in ("one", "two"):
        h = player(g, "friend-" + n)
        h.click("Multiplayer")
        h.screen("JoinMultiplayerScreen", 90)
        P.add_server(h, "The realm", where)
        h.pg.wait_for_timeout(6000)
        h.shot("list")
        h.click("The realm")
        began = time.time()
        h.click("Join Server")
        P.enter(h, 300)
        check(f"live: friend {n} joins", True, f"{time.time() - began:.0f} s")
        print("friend used", h.pg.evaluate("[...new Set(window.__used)]"))
        h.pg.wait_for_timeout(3000)
        h.command("/register secret123 secret123")
        h.pg.wait_for_timeout(3000)
        friends.append((h, h.state()["name"]))
    (a, an), (b, bn) = friends
    g.command(f"/tp {an} 107.5 200 95.5 0 45")
    g.command(f"/tp {bn} 104.5 200 93.5 -20 10")
    for x in (g, a, b):
        x.command("hi from " + x.name)
        check(f"live: everybody reads {x.name}", all(said(y, "hi from " + x.name) for y in (g, a, b)))
    g.command(f"/give {an} create:brass_casing 8")
    a.pg.wait_for_timeout(4000)
    a.pg.mouse.down(button="right")
    a.pg.wait_for_timeout(120)
    a.pg.mouse.up(button="right")
    a.pg.wait_for_timeout(3000)
    a.shot("placed")
    b.shot("sees")
    g.shot("host")
    spot = next((z for z in (96, 97) if C.ask(g, f"/execute if block 107 200 {z} create:brass_casing run time query day", "[Tt]ime is", 16)), 0)
    check("live: a Create block one friend places is in the world", spot)
    end = time.time() + 180
    ok = True
    while time.time() < end and ok:
        ok = all("world" in x.state() and x.state()["screen"] == "" for x in (g, a, b))
        g.pg.wait_for_timeout(5000)
    check("live: all three still play after 3 more minutes", ok, [x.state()["screen"] for x in (g, a, b)])
    P.leave(b)
    check("live: the others play on when one leaves", "world" in g.state() and "world" in a.state())
    P.leave(g)
    s = a.until("told", lambda s: s["screen"] == "DisconnectedScreen", 90)
    check("live: closing the realm ends it for the friend", True, s["title"])


TESTS = {"live": t_live}
