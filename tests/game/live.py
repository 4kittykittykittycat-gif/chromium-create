"""Asked for by hand only: a private realm on the real Realms server, through the real relays, with two friends.
Every player has a machine: tests: livehost file | livefriend file | livefriend file
Nothing public is made and the realm is closed at the end."""
import os, re, subprocess, sys, time

P = sys.modules["__main__"]
RUN = os.environ.get("GITHUB_RUN_ID", "0")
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


def git(*a):
    return subprocess.run(["git", *a], capture_output=True, text=True)


def tell(code):
    """The other machines find the code on the branch "live", with this run's number. It is taken away again at the end."""
    blob = subprocess.run(["git", "hash-object", "-w", "--stdin"], input=f"{RUN} {code}", capture_output=True, text=True).stdout.strip()
    tree = subprocess.run(["git", "mktree"], input=f"100644 blob {blob}\tcode\n", capture_output=True, text=True).stdout.strip()
    c = git("-c", "user.name=test", "-c", "user.email=test@users.noreply.github.com", "commit-tree", tree, "-m", "live test").stdout.strip()
    r = git("push", "-qf", "origin", c + ":refs/heads/live")
    print("told the others:", r.returncode, r.stderr[-200:], flush=True)


def stand(g):
    """Back from whatever screen is open."""
    for _ in range(3):
        if g.state()["screen"]:
            g.key("Escape")


def t_livehost(g):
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
    if not check("live: the real Realms server gives a code", code):
        return
    stand(g)
    tell(code)
    check("live: friend one is in and can be read", said(g, "hi from one", 3000))
    check("live: friend two is in and can be read", said(g, "hi from two", 3000))
    line = next((c for c in g.state()["chat"] if "hi from one" in c), "")
    an = (re.search(r"<(\w+)>", line) or [0, "@r"])[1]
    g.command(f"/tp {an} 107.5 200 95.5 0 45")
    g.command(f"/give {an} create:brass_casing 8")
    g.pg.wait_for_timeout(4000)
    for _ in range(3):
        g.command("hi from host")
        g.pg.wait_for_timeout(3000)
    check("live: friend one places a Create block", said(g, "placed by one", 120))
    g.shot("host")
    spot = next((z for z in (96, 97) if C.ask(g, f"/execute if block 107 200 {z} create:brass_casing run time query day", "[Tt]ime is", 16)), 0)
    check("live: that block is in the host's world", spot)
    check("live: friend two leaves after 5 minutes of playing", said(g, "bye from two", 600))
    g.pg.wait_for_timeout(8000)
    s = g.state()
    check("live: nobody was thrown out", not any("Timed out" in c for c in s["chat"]) and "world" in s, s["chat"][:6])
    check("live: friend two comes back", said(g, "back again two", 300))
    g.pg.wait_for_timeout(5000)
    P.leave(g)
    tell("over")


def t_livefriend(g):
    check = P.check
    me = "one" if os.environ.get("PART") == "2" else "two"
    g.pg.close()
    h = player(g, "friend-" + me)
    code, end = "", time.time() + 4200
    while time.time() < end and not code:
        h.pg.wait_for_timeout(5000)
        h.state()
        git("fetch", "-q", "origin", "+refs/heads/live:refs/live")
        run, _, c = git("show", "refs/live:code").stdout.partition(" ")
        code = c.strip() if run == RUN else ""
    h.click("Multiplayer")
    h.screen("JoinMultiplayerScreen", 90)
    P.add_server(h, "The realm", code.lower() + ".eaglerhost.xyz")
    h.pg.wait_for_timeout(6000)
    h.shot("list")
    h.click("The realm")
    began = time.time()
    h.click("Join Server")
    P.enter(h, 300)
    check(f"live: friend {me} joins", True, f"{time.time() - began:.0f} s")
    print("used", h.pg.evaluate("[...new Set(window.__used)]"))
    h.pg.wait_for_timeout(3000)
    h.command("/register secret123 secret123")
    h.pg.wait_for_timeout(3000)
    h.command("hi from " + me)
    end = time.time() + 1800
    heard = False
    while time.time() < end and not heard:
        heard = said(h, "hi from host", 20)
        if not heard:
            h.command("hi from " + me)
    check(f"live: friend {me} reads the host", heard)
    h.shot("in")
    if me == "one":
        h.pg.mouse.down(button="right")
        h.pg.wait_for_timeout(120)
        h.pg.mouse.up(button="right")
        h.pg.wait_for_timeout(2000)
        h.shot("placed")
        h.command("placed by one")
    else:
        check("live: friend two reads friend one", said(h, "placed by one", 120))
    end, ok = time.time() + 300, True
    while time.time() < end and ok:
        s = h.state()
        ok = "world" in s and s["screen"] in ("", "ChatScreen")
        h.pg.wait_for_timeout(3000)
    check(f"live: friend {me} still plays after 5 minutes", ok, s["title"])
    if me == "two":
        h.command("bye from two")
        h.pg.wait_for_timeout(1500)
        P.leave(h)
        if h.state()["screen"] != "JoinMultiplayerScreen":
            h.click("Multiplayer")
        h.screen("JoinMultiplayerScreen", 60)
        h.pg.wait_for_timeout(12000)
        h.click("The realm")
        h.click("Join Server")
        P.enter(h, 300)
        h.pg.wait_for_timeout(3000)
        h.command("/login secret123")
        h.pg.wait_for_timeout(3000)
        h.command("back again two")
    s = h.until("told", lambda s: s["screen"] == "DisconnectedScreen", 600)
    check("live: closing the realm ends it for the friend", True, s["title"])


TESTS = {"livehost": t_livehost, "livefriend": t_livefriend}
