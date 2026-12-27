"""Opens the finished one-file game in Firefox, says how far it gets and how much memory it takes. Usage: other_browser.py <html> <picture>"""
import subprocess, sys, time
from pathlib import Path
from playwright.sync_api import sync_playwright


def memory():
    out = subprocess.run("ps -eo rss,args", shell=True, capture_output=True, text=True).stdout
    return sum(int(l.split()[0]) for l in out.splitlines()[1:] if "firefox" in l.lower() and "python" not in l) // 1024


with sync_playwright() as p:
    b = p.firefox.launch(headless=False, firefox_user_prefs={"webgl.force-enabled": True, "webgl.disabled": False})
    pg = b.new_context(viewport={"width": 854, "height": 480}).new_page()
    last = []
    pg.on("console", lambda m: last.append(m.text[:300]))
    pg.on("pageerror", lambda e: last.append("PAGEERR " + str(e)[:600]))
    began, most, state = time.time(), 0, ""
    pg.goto(Path(sys.argv[1]).resolve().as_uri(), timeout=300000)
    while time.time() - began < 600:
        most = max(most, memory())
        state = pg.evaluate("document.getElementById('stop_title') && document.getElementById('stop_title').textContent ? 'stopped: ' + document.getElementById('stop_text').value.slice(0, 700) : document.getElementById('boot') ? 'loading ' + document.getElementById('boot_text').textContent : 'ready'")
        if state == "ready" or state.startswith("stopped"):
            break
        pg.wait_for_timeout(1000)
    pg.wait_for_timeout(150000)  # to the title screen, which the picture shows
    most = max(most, memory())
    pg.screenshot(path=sys.argv[2])
    print("FIREFOX", b.version, state, f"after {time.time() - began:.0f} s, at most {most} MB, now {memory()} MB")
    print("\n".join(last[-12:]))
    b.close()
sys.exit(0 if state == "ready" else 1)
