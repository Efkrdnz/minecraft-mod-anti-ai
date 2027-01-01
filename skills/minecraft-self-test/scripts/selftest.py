#!/usr/bin/env python3
"""selftest.py - builds a Minecraft mod, plays it in the real game without a hand on the keyboard, and writes down what is wrong.

    python selftest.py run MOD                    everything: files, build, game, dedicated server. One round
    python selftest.py run MOD --only "item:mymod:fire_staff|scene:dash"      only these, much faster
    python selftest.py files MOD                  only what can be seen in the files. Seconds, no game
    python selftest.py look MOD NAME ok "what the picture shows"             after looking at a picture; bad instead of ok makes it an error
    python selftest.py look MOD marks.txt         many at once, one line each: NAME ok|bad what can be seen
    python selftest.py frames MOD scene:dash 4 5.5 7                         single frames of a film in full size, by tick
    python selftest.py film MOD                   the film of the newest round's scenes
    python selftest.py report MOD                 writes report.md of the newest round again
    python selftest.py ci MOD                     for a machine that cannot run the game: sets up GitHub Actions
    python selftest.py pull MOD                   fetches the round that GitHub Actions played

MOD is the folder with build.gradle. Forge 1.20.1 and NeoForge 1.21.1. Everything it makes lies in MOD/build/selftest.
Plain Python 3.8+, no packages. Exit code: 0 clean, 1 something to fix or to look at, 2 the test itself could not run.
"""
import argparse
import json
import os
import re
import shutil
import signal
import subprocess
import sys
import time
import zipfile
from pathlib import Path

sys.dont_write_bytecode = True
for stream in (sys.stdout, sys.stderr):
    stream.reconfigure(errors="replace")                           # a Windows console may not know every letter
sys.path.insert(0, str(Path(__file__).resolve().parent))
import files                                                       # noqa: E402
import film as films                                               # noqa: E402
import logs                                                        # noqa: E402

HERE = Path(__file__).resolve().parent.parent
WINDOWS = os.name == "nt"
OPTIONS = """onboardAccessibility:false
pauseOnLostFocus:false
tutorialStep:none
joinedFirstServer:true
skipMultiplayerWarning:true
renderDistance:6
simulationDistance:5
guiScale:2
maxFps:60
enableVsync:false
fullscreen:false
overrideWidth:1280
overrideHeight:720
renderClouds:"false"
bobView:false
autoJump:false
lang:en_us
narrator:0
soundCategory_music:0.0
soundCategory_master:{volume}
"""
LOAD_FAILED = re.compile(r"Cowardly refusing to send event|Failed to complete lifecycle event|Mod [Ll]oading has failed|ModLoadingException|Loading errors encountered"
                         r"|Failed to create mod instance|Encountered an error during the \S+ (?:load|event)")


def say(text):
    print("selftest: " + text, flush=True)


def stop(text):
    say(text)
    sys.exit(2)


# ---------------------------------------------------------------- folders

class Round:
    def __init__(self, mod, number):
        self.mod, self.n = mod, number
        self.dir = work(mod) / f"round-{number:02d}"

    def path(self, name):
        p = self.dir / name
        p.parent.mkdir(parents=True, exist_ok=True)
        return p

    def read(self, name, other=None):
        p = self.dir / name
        return json.loads(p.read_text(encoding="utf-8")) if p.is_file() else other

    def write(self, name, value):
        self.path(name).write_text(json.dumps(value, indent=1, ensure_ascii=False), encoding="utf-8")

    def events(self):
        p, out = self.dir / "events.jsonl", []
        if p.is_file():
            for line in p.read_text(encoding="utf-8", errors="replace").splitlines():
                try:
                    out.append(json.loads(line))
                except ValueError:
                    pass                                           # the last line of a game that was killed
        return out


def work(mod):
    return mod.root / "build" / "selftest"


def rounds(mod):
    return [Round(mod, int(p.name[6:])) for p in sorted(work(mod).glob("round-[0-9]*"))]


def newest(mod):
    all_ = rounds(mod)
    if not all_:
        stop("no round yet: python selftest.py run MOD")
    return all_[-1]


# ---------------------------------------------------------------- Gradle and the game

def gradle(mod):
    """The project's own gradlew, looked for upwards."""
    for d in [mod.root, *mod.root.parents][:4]:
        if (d / ("gradlew.bat" if WINDOWS else "gradlew")).is_file():
            return ([str(d / "gradlew.bat")] if WINDOWS else ["sh", str(d / "gradlew")]) + ["-p", str(mod.root)], d
    stop("no gradlew in the project. MCreator puts one into the workspace; for others: gradle wrapper")


def java_home():
    """JAVA_HOME, or a JDK in one of the usual places. Gradle needs one to start; the one for the game it finds itself."""
    own = Path(os.environ["JAVA_HOME"]) / "bin" / ("java.exe" if WINDOWS else "java") if os.environ.get("JAVA_HOME") else shutil.which("java")
    if own and Path(own).is_file():
        said = subprocess.run([str(own), "-version"], capture_output=True, text=True).stderr
        m = re.search(r'version "(\d+)', said)
        if m and int(m.group(1)) >= 17:
            return None                                            # an old Java 8 in the path cannot start Gradle
    spots = []
    for base in filter(None, [os.environ.get("ProgramFiles"), os.environ.get("LOCALAPPDATA"), str(Path.home())]):
        for pattern in ("Eclipse Adoptium/jdk-*", "Java/jdk-*", "Microsoft/jdk-*", "Zulu/zulu-*", "Amazon Corretto/jdk*", "Pylo/MCreator/jdk*", "Programs/Eclipse Adoptium/jdk-*", ".gradle/jdks/*", ".jdks/*"):
            spots += [p for p in Path(base).glob(pattern) if (p / "bin").is_dir()]
    spots.sort(key=lambda p: ("21" in p.name, "17" in p.name, p.name))
    return str(spots[-1]) if spots else None


def environment(extra=()):
    env = dict(os.environ)
    home = java_home()
    if home:
        env["JAVA_HOME"] = home
        say("using the JDK in " + home)
    env.update(extra)
    return env


def family(pid):
    """A process and all that it started, oldest first."""
    table = subprocess.run(["ps", "-eo", "pid=,ppid="], capture_output=True, text=True).stdout.split()
    pairs, out = list(zip(map(int, table[::2]), map(int, table[1::2]))), [pid]
    for p in out:
        out += [c for c, parent in pairs if parent == p and c not in out]
    return out


def end(process, events=()):
    """Ends what this script started, and nothing else."""
    if WINDOWS:
        subprocess.run(["taskkill", "/F", "/T", "/PID", str(process.pid)], capture_output=True)
    else:
        for pid in reversed(family(process.pid)):
            try:
                os.kill(pid, signal.SIGKILL)
            except OSError:
                pass
    process.wait()


def build(mod, rnd):
    """The mod as it will be released, without the driver. Returns (findings, ok)."""
    cmd, cwd = gradle(mod)
    say("building")
    run = subprocess.run(cmd + ["build", "--no-daemon", "--console=plain", "--stacktrace"], cwd=cwd, env=environment(), stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
    text = run.stdout.decode("utf-8", "replace").replace("\r\n", "\n")
    rnd.path("logs/build.txt").write_text(text, encoding="utf-8")
    if run.returncode == 0:
        return jar(mod, rnd), True
    found = logs.compiler(text, mod)
    if not found:
        why = re.search(r"\* What went wrong:\n(.*?)\n\* Try", text, re.S)
        why = why.group(1).strip() if why else text[-1500:]
        if re.search(r"Could not (?:GET|HEAD|resolve|download)|UnknownHost|timed out|Connection (?:refused|reset)", why):
            say("Gradle could not reach a download server:\n" + why[:800])
            stop("nothing was tested. Without the internet, or in a machine that blocks these hosts, use: python selftest.py ci MOD")
        found = [dict(level="error", id="build", what="the build fails: " + why.splitlines()[0][:200], detail=why[:2500], unit="build")]
    return found, False


def jar(mod, rnd):
    out = []
    jars = sorted((p for p in (mod.root / "build/libs").glob("*.jar") if not re.search(r"-(sources|javadoc|dev|slim|api)\.jar$", p.name)), key=lambda p: p.stat().st_mtime)
    if not jars:
        return [dict(level="look", id="jar", what="the build made no jar in build/libs", detail="", unit="build")]
    shutil.copy2(jars[-1], rnd.path("jar/" + jars[-1].name))
    with zipfile.ZipFile(jars[-1]) as z:
        names = z.namelist()
        meta = next((n for n in names if n in ("META-INF/mods.toml", "META-INF/neoforge.mods.toml")), None)
        if any(n.startswith("selftest/") for n in names):
            out.append(dict(level="error", id="jar/driver", what="test code is in the jar", detail="Delete build/classes and build again. The driver must never be in src.", unit="build"))
        if meta is None:
            out.append(dict(level="error", id="jar/toml", what="the jar has no mods.toml, the game will not see a mod in it", detail="", unit="build"))
        elif re.search(r'(?m)^\s*\w+\s*=\s*"\$\{', z.read(meta).decode("utf-8", "replace")):
            out.append(dict(level="error", id="jar/toml", what=f"{meta} still has a ${{...}} in it", detail="processResources does not fill it in", unit="build"))
    return out


def driver(mod):
    """The driver's code with this mod's id, in build/selftest/src."""
    src = work(mod) / "src"
    if src.is_dir():
        shutil.rmtree(src)
    for folder in ("common", mod.loader):
        for p in (HERE / "driver" / folder).glob("*.java"):
            to = src / "selftest" / "driver" / p.name
            to.parent.mkdir(parents=True, exist_ok=True)
            to.write_text(p.read_text(encoding="utf-8").replace("MODID_HERE", mod.id), encoding="utf-8")
    return src


def sweep_classes(mod):
    """No compiled driver may stay behind: Gradle sees that its output changed and compiles the mod alone next time."""
    for p in (mod.root / "build" / "classes").glob("**/selftest"):
        if (p / "driver").is_dir():
            shutil.rmtree(p)


def play(mod, rnd, a, side):
    """Starts the game (client or server) until every step was done. After a crash it goes on behind the step that crashed."""
    src, game = driver(mod), work(mod) / side
    for old in ("saves", "world", "logs", "crash-reports", "mods"):
        if (game / old).is_dir():
            shutil.rmtree(game / old)
    game.mkdir(parents=True, exist_ok=True)
    ci = bool(os.environ.get("CI")) or a.ci
    (game / "options.txt").write_text(OPTIONS.format(volume="1.0" if ci else "0.2"), encoding="utf-8")
    others = [p for p in (mod.root / "run" / "mods").glob("*.jar")] if (mod.root / "run" / "mods").is_dir() else []
    for p in others:
        (game / "mods").mkdir(exist_ok=True)
        shutil.copy2(p, game / "mods")
    if others:
        say("with the other mods from run/mods: " + ", ".join(p.name for p in others))
    if side == "server":
        agreed = any((mod.root / d / "eula.txt").is_file() and "eula=true" in (mod.root / d / "eula.txt").read_text() for d in ("run", "run/server", "runs/server"))
        if mod.loader.startswith("forge") and not agreed and not a.eula:
            say("the server start needs Minecraft's EULA (https://aka.ms/MinecraftEULA). Ask the user; after their yes add --eula")
            return [dict(level="note", id="server/eula", what="the dedicated server was not tried: nobody has agreed to Minecraft's EULA in this project", detail="After the user's yes: --eula", unit="server")]
        if agreed or a.eula:
            (game / "eula.txt").write_text("eula=true\n", encoding="utf-8")
        (game / "server.properties").write_text("online-mode=false\nlevel-type=minecraft\\:flat\nserver-ip=127.0.0.1\nserver-port=25599\nmax-tick-time=-1\nspawn-monsters=false\nspawn-animals=false\n", encoding="utf-8")
    env = environment({"SELFTEST_MOD": str(mod.root), "SELFTEST_SRC": str(src), "SELFTEST_GAME": str(game), "SELFTEST_OUT": str(rnd.dir), "SELFTEST_TOUR": "0" if a.no_tour else "1",
                       "SELFTEST_ONLY": a.only or "", "SELFTEST_SCENES": str(a.scenes) if a.scenes else ""})
    if ci:
        env.update(ALSOFT_DRIVERS="null", LIBGL_ALWAYS_SOFTWARE="1")
    cmd, cwd = gradle(mod)
    cmd = cmd + ["-I", str(HERE / "driver" / "selftest.gradle"), "runClient" if side == "client" else "runServer", "--no-daemon", "--console=plain", "--no-configuration-cache"]
    if side == "client" and sys.platform.startswith("linux") and not os.environ.get("DISPLAY") and not os.environ.get("WAYLAND_DISPLAY"):
        if not shutil.which("xvfb-run"):
            stop("no screen here and no xvfb-run. Install xvfb and libgl1-mesa-dri, or use: python selftest.py ci MOD")
        cmd = ["xvfb-run", "-a", "-s", "-screen 0 1280x720x24"] + cmd
    found, began, start = [], time.time(), 0
    while True:
        start += 1
        shutil.rmtree(game / "saves", ignore_errors=True)          # a fresh world for each start
        done_before = len([e for e in rnd.events() if e["type"] == "begin"])
        say(f"starting the {'game' if side == 'client' else 'dedicated server'}" + (f" again (start {start}), behind the step that crashed" if start > 1 else ""))
        console = rnd.path(f"logs/{side}-{start}-console.txt")
        why = watch(cmd, cwd, env, console, game, rnd, side, a.minutes * 60 - (time.time() - began))
        text = console.read_text(encoding="utf-8", errors="replace")
        latest = game / "logs" / "latest.log"
        log = latest.read_text(encoding="utf-8", errors="replace") if latest.is_file() else ""
        rnd.path(f"logs/{side}-{start}.log").write_text(log, encoding="utf-8")
        found += logs.scan(log, mod, side)
        events = rnd.events()
        mine = [e for e in events if e["type"] == "begin"]
        reports = sorted((game / "crash-reports").glob("*.txt"), key=lambda p: p.stat().st_mtime) if (game / "crash-reports").is_dir() else []
        running = mine[-1]["unit"] if len(mine) > done_before else "start"
        for p in reports:
            found.append(logs.crash(p.read_text(encoding="utf-8", errors="replace"), mod, running))
            shutil.move(str(p), str(rnd.path(f"logs/{side}-{start}-{p.name}")))
        if why == "finished":
            break
        broken = logs.compiler(text, mod)
        if broken and not log:
            if any("/selftest/" in f["where"] or "selftest/driver" in f["where"] for f in broken):
                stop("the test driver does not compile against this project:\n" + "\n".join(f["where"] + "  " + f["what"] for f in broken[:8]))
            return found + broken
        if not log and not reports:
            tail = "\n".join(text.splitlines()[-25:])
            stop(f"the {side} did not start:\n{tail}")
        if why == "loading failed":
            first = next((l for l in log.splitlines() if LOAD_FAILED.search(l)), "")
            whole = log[log.index(first):][:6000] if first else ""
            found.append(dict(level="error", id=f"loading/{side}", what="the mod does not load, the game stops at an error screen", detail=logs.clip(whole.splitlines(), 30), where=logs.frame(whole, mod), unit="start"))
            break
        if why == "time":
            found.append(dict(level="look", id=f"time/{side}", what=f"stopped after {a.minutes} minutes, during {running}", detail="--minutes 60, or --only for a part", unit=running))
            break
        if not reports and not any(e["type"] == "finding" and e["id"].startswith("hang/") for e in events):
            found.append(dict(level="error", id=f"crash/{running}", what=f"the game ended by itself during {running}, without a crash report", detail="\n".join(text.splitlines()[-30:]), where=logs.frame(text[-6000:], mod), unit=running))
        fresh = [e for e in mine[done_before:] if e["unit"] not in ("world", "server")]
        if not fresh or start > a.restarts:
            if start > a.restarts:
                say(f"crashed {start} times, giving up on the rest. Fix these first")
            break
    sweep_classes(mod)
    return found


def watch(cmd, cwd, env, console, game, rnd, side, seconds):
    """Waits for the end of one start: finished, ended, loading failed, time."""
    seen = sum(1 for e in rnd.events() if e["type"] == "finished")
    failed_at, last, began = None, "", time.time()
    with open(console, "wb") as out:
        p = subprocess.Popen(cmd, cwd=cwd, env=env, stdout=out, stderr=subprocess.STDOUT, stdin=subprocess.DEVNULL)
        try:
            while p.poll() is None:
                time.sleep(2)
                events = rnd.events()
                if events and events[-1]["unit"] != last:
                    last = events[-1]["unit"]
                    say("  " + last)
                if sum(1 for e in events if e["type"] == "finished") > seen and failed_at is None:
                    failed_at = time.time() + 40                   # it closes by itself; if not, it is closed
                if failed_at and time.time() > failed_at:
                    break
                if time.time() - began > seconds:
                    end(p)
                    return "time"
                log = game / "logs" / "latest.log"
                if not any(e["type"] == "begin" for e in events) and log.is_file() and log.stat().st_mtime > began and LOAD_FAILED.search(log.read_text(encoding="utf-8", errors="replace")):
                    time.sleep(15)
                    if not any(e["type"] == "begin" for e in rnd.events()):
                        if p.poll() is None:
                            end(p)
                        return "loading failed"
        except BaseException:
            end(p)
            raise
        if p.poll() is None:
            end(p)
    return "finished" if sum(1 for e in rnd.events() if e["type"] == "finished") > seen else "ended"


# ---------------------------------------------------------------- the report

ORDER = {"error": 0, "look": 1, "note": 2}


def merge(rnd):
    """All findings of a round, each once, the worst level first, with the verdicts of the one who looked."""
    looked = rnd.read("looked.json", {})
    found = {}
    from_game = [dict(level=e["level"], id=e["id"], what=e["what"], detail=e.get("detail", ""), unit=e["unit"]) for e in rnd.events() if e["type"] == "finding"]
    for f in rnd.read("found.json", []) + from_game:
        f.setdefault("where", "")
        f["where"] = f["where"] or logs.frame(f["detail"], rnd.mod)
        if "\tat " in f["detail"]:
            f["detail"] = logs.clip(f["detail"].splitlines(), 20)
        same = re.sub(r"^(?:model|block-model|item-model)/", "model/", f["id"])
        old = found.get(same)
        if old is None:
            found[same] = dict(f, times=1)
        else:
            old["times"] += 1
            if ORDER[f["level"]] < ORDER[old["level"]]:
                found[same] = dict(f, times=old["times"])
            if f["unit"] not in old["unit"].split(", ") and len(old["unit"]) < 120:
                found[same]["unit"] = old["unit"] + ", " + f["unit"]
    # one cause, one finding: the file that names something wrong says more than the item that shows it
    said = " ".join(f["what"] + " " + f["detail"][:600] for i, f in found.items() if i.startswith(("texture/", "model/", "blockstate/")) and "#" not in i or f["id"].startswith("model/"))
    files_ = " ".join(f["what"] + f["detail"] for i, f in found.items() if i.startswith("sound-file/"))
    folders = {i.split("/")[-1] for i in found if i.startswith("folder/")}
    for i in list(found):
        m = re.match(r"(?:item-texture|block-texture|textures-of)/[^:]+:(?:item/|block/)?([a-z0-9_/.-]+)", i)
        kind = i.split("/")[0]
        if m and re.search(rf"[/:]{re.escape(m.group(1))}(?:\.json|#)", said) \
                or kind == "entity-texture" and any(j.startswith("texture/") and j[8:] in found[i]["what"] for j in found) \
                or kind == "client-class" and any(j.startswith("exception/server") and i.split("/", 1)[1].replace(".", "/") in found[j]["what"].replace(".", "/") for j in found) \
                or kind == "client-import" and any(j.startswith("exception/server") and f["where"].startswith(found[i]["where"]) for j, f in found.items()) \
                or kind == "sound" and "no file" in found[i]["what"] and i.split(":")[-1] in files_ \
                or kind in ("recipe", "advancement") and {kind, kind + "s"} & folders and "did not load" in found[i]["what"]:
            del found[i]
    if any(e["type"] == "finished" and e["unit"].startswith("server") for e in rnd.events()):
        for i, f in found.items():
            if i.startswith("client-import/"):                     # the server used everything once and did not mind
                f.update(level="note", detail="")
                f["what"] += ". The server check ran without a complaint"
    out = []
    for f in found.values():
        mark = looked.get(f["id"])
        if mark and f["level"] == "look":
            if mark["ok"]:
                continue
            f = dict(f, level="error", detail="Looked at: " + mark["note"] + "\n" + f["detail"])
        out.append(f)
    for name, mark in looked.items():
        if not mark["ok"] and not any(f["id"] == name for f in out):
            unit = next((e["unit"] for e in rnd.events() if e["type"] == "sheet" and Path(e["file"]).stem == name), name)
            out.append(dict(level="error", id="seen/" + name, what=f"seen in {name}: {mark['note']}", detail="", where="", unit=unit, times=1))
    first = ("compile", "build", "loading", "crash", "hang", "exception", "packet", "task", "client-class")
    for f in out:                                                  # what a scene missed is often only the echo of an exception in it
        if f["id"].startswith("expect/"):
            why = [g["what"] for g in out if g is not f and set(g["unit"].split(", ")) & {f["unit"]} and not g["id"].startswith(("expect/", "seen/"))]
            f["detail"] += "".join("\nin the same scene: " + w[:160] for w in why[:3])
    return sorted(out, key=lambda f: (ORDER[f["level"]], f["id"].startswith(("expect/", "seen/")), not f["id"].startswith(first), f["unit"], f["id"]))


def pictures(rnd):
    """name -> (file, what was measured) of everything that wants to be looked at."""
    out, tried = {}, {}
    for e in rnd.events():
        if e["type"] == "tried":
            tried.setdefault(e["unit"], []).append(f"{e['how']}: {e['saw'] or 'nothing measured'}")
        elif e["type"] == "expect":
            tried.setdefault(e["unit"], []).append(("came true: " if e["ok"] else "DID NOT COME TRUE: ") + e["text"])
        elif e["type"] == "sheet" and (rnd.dir / e["file"]).is_file():
            out[Path(e["file"]).stem] = (e["file"], e["unit"])
    for p in sorted((rnd.dir / "pictures").glob("icons_*.png")):
        out[p.stem] = ("pictures/" + p.name, "all items: names, missing textures, icons that look alike or out of style")
    return {n: (f, "; ".join(tried.get(u, [])) or u) for n, (f, u) in out.items()}


def report(rnd):
    found, looked, shots, events = merge(rnd), rnd.read("looked.json", {}), pictures(rnd), rnd.events()
    state = rnd.read("state.json", {})
    before = next((r for r in reversed(rounds(rnd.mod)) if r.n < rnd.n), None)
    old = {f["id"]: f for f in before.read("report.json", {}).get("found", [])} if before else {}
    ids = {f["id"] for f in found}
    begun = {e["unit"] for e in events if e["type"] == "begin"}
    gone = [f for i, f in old.items() if i not in ids and f["level"] != "note"]
    asked = [n for n in shots if n not in looked]
    count = {k: sum(f["level"] == k for f in found) for k in ORDER}
    clean = not count["error"] and not count["look"] and not asked and state.get("whole") and not state.get("stopped")
    t = [f"# Self-test of {rnd.mod.id}, round {rnd.n}", ""]
    t.append(f"**{count['error']} errors, {count['look']} to look at, {len(asked)} of {len(shots)} pictures not looked at yet.** "
             + (("Clean." if any(e["type"] == "server_started" for e in events) else "Clean, but the dedicated server was not tried.") if clean else "Not clean yet." if state.get("whole") else "Only a part was tested in this round."))
    t += [f"{rnd.mod.loader}. " + state.get("ran", ""), ""]
    for level, title in (("error", "Errors: proven, fix them"), ("look", "To look at: may be meant so. Decide, then `look`")):
        some = [f for f in found if f["level"] == level]
        if some:
            t += [f"## {title}", ""]
        for i, f in enumerate(some, 1):
            t.append(f"{i}. {'' if not before else 'STILL ' if f['id'] in old else 'NEW '}**{f['what']}**" + (f" ({f['times']} times)" if f["times"] > 1 else ""))
            t.append(f"   - id `{f['id']}`, during {f['unit']}" + (f", at `{f['where']}`" if f["where"] else ""))
            if f["detail"].strip():
                t += ["   ```"] + ["   " + line for line in f["detail"].strip().splitlines()[:30]] + ["   ```"]
        if some:
            t.append("")
    if gone:
        t += [f"## Gone since round {before.n}", ""]
        t += [f"- {f['what']}" + (". **You marked it: look whether it is right now**" if f["id"].startswith("seen/") else "") + ("" if set(f["unit"].split(", ")) & (begun | {"files", "build", "start"}) else " (not tried again in this round)") for f in gone] + [""]
    if shots:
        t += ["## Pictures: open each one, then `look`", "", "The first tile is the quiet stage before the action. T3 is the third tick after it. A number of percent says how much of the picture changed.", ""]
        for n, (f, what) in shots.items():
            mark = looked.get(n)
            t.append(f"- `{n}`: {f}. {what[:420]} " + (f"[{'ok' if mark['ok'] else 'BAD'}: {mark['note']}]" if mark else "**not looked at**"))
        t.append("")
    counts = [e for e in events if e["type"] == "count" and e["n"]]
    if counts:
        t += ["## What the mod has", ""] + [f"- {e['n']} {e['what']}: {e['names'][:700]}" for e in {e["what"]: e for e in counts}.values()] + [""]
    notes = [f for f in found if f["level"] == "note"]
    if notes:
        t += ["## Notes", ""] + [f"- {f['what']}" for f in notes[:40]] + [""]
    t += ["## Not tested here", "", "- " + "\n- ".join(gaps(rnd, events, state)), ""]
    rnd.write("report.json", dict(round=rnd.n, clean=clean, count=count, not_looked=asked, found=found))
    rnd.path("report.md").write_text("\n".join(t), encoding="utf-8")
    say(f"round {rnd.n}: {count['error']} errors, {count['look']} to look at, {len(asked)} pictures not looked at. {rnd.dir / 'report.md'}")
    for f in found[:12]:
        if f["level"] != "note":
            say(f"  {f['level'].upper()} {f['what'][:170]}" + (f"  [{f['where']}]" if f["where"] else ""))
    return clean


def gaps(rnd, events, state):
    gl = next((e["gl"] for e in events if e["type"] == "end" and "gl" in e), "")
    out = ["a second player, a real connection with delay", "a shader pack, other mods beside it", "night, uneven ground, other GUI scales than 2", "sound by ear: only which sounds were played is known"]
    if "llvmpipe" in gl or "softpipe" in gl.lower():
        out.insert(0, f"a real graphics card: this ran on {gl}")
    if not any(e["type"] == "server_started" for e in events):
        out.insert(0, "a dedicated server")
    if not any(e["unit"].startswith("scene:") for e in events if e["type"] == "begin"):
        out.insert(0, "anything that needs more than one click: there are no scenes")
    commands = next((e["names"] for e in events if e["type"] == "count" and e["what"] == "command"), "")
    if commands:
        out.append(f"the mod's commands, if no scene uses them: {commands}")
    if any(e["type"] == "count" and e["what"] == "menu" and e["n"] for e in events):
        out.append("buttons and slots inside the mod's screens, if no scene clicks them")
    if state.get("stopped"):
        out.insert(0, "everything after the step at which it stopped")
    return out


# ---------------------------------------------------------------- the commands

def do_files(mod, a):
    found, _ = files.check(mod)
    for f in found:
        say(f"{f['level'].upper()} {f['what']}" + (f"  [{f['where']}]" if f["where"] else ""))
    say(f"{len(found)} findings in the files of {mod.id} ({mod.loader})")
    return 1 if found else 0


def do_run(mod, a):
    try:
        return a_round(mod, a)
    except SystemExit:                                             # the test itself could not run: this is no round
        rnd, failed = rounds(mod)[-1:], work(mod) / "failed"
        if rnd and not (rnd[0].dir / "state.json").is_file():
            shutil.rmtree(failed, ignore_errors=True)
            rnd[0].dir.rename(failed)
            say(f"logs: {failed / 'logs'}")
        raise


def a_round(mod, a):
    a.scenes = Path(a.scenes).resolve() if a.scenes else next((p for p in (mod.root / "selftest" / "scenes.txt",) if p.is_file()), None)
    if a.scenes and not a.scenes.is_file():
        stop(f"no such file: {a.scenes}")
    old = rounds(mod)
    rnd = Round(mod, old[-1].n + 1 if old else 1)
    rnd.dir.mkdir(parents=True)
    found, wanted = files.check(mod)
    ran, stopped = ["files"], False
    if not a.no_build:
        more, ok = build(mod, rnd)
        found += more
        ran.append("build")
        if not ok:
            rnd.write("found.json", found)
            rnd.write("state.json", dict(ran="Ran: " + ", ".join(ran) + ". The game was not started, the build fails.", whole=False, stopped=True))
            report(rnd)
            return 1
    if not a.no_game:
        found += play(mod, rnd, a, "client")
        ran.append("game")
        loaded = {e["what"]: set(e["names"].split()) for e in rnd.events() if e["type"] == "loaded"}
        for kind, names in loaded.items():
            for n in sorted(wanted.get(kind, set()) - names):
                found.append(dict(level="error", id=f"{kind}/{mod.id}:{n}", what=f"the {kind} {mod.id}:{n} has a file, but the game did not load it", detail="The log says why, if it is not the folder or a condition.", unit="inventory"))
        stopped = not any(e["type"] == "finished" for e in rnd.events())
    if not a.no_server:
        found += play(mod, rnd, a, "server")
        ran.append("dedicated server" if any(e["type"] == "server_started" for e in rnd.events()) else "no dedicated server")
    rnd.write("found.json", found)
    rnd.write("state.json", dict(ran="Ran: " + ", ".join(ran) + ("; only " + a.only if a.only else "") + ("" if a.scenes else "; no scenes") + ".",
                                 whole=not (a.only or a.no_game or a.no_server or a.no_build or a.no_tour), stopped=stopped))
    if ci_machine(a) and any((rnd.dir / "film").glob("*")):
        films.make(rnd, None)
    return 0 if report(rnd) else 1


def ci_machine(a):
    return a.ci or os.environ.get("GITHUB_ACTIONS") == "true"


def do_look(mod, a):
    rnd = newest(mod)
    looked = rnd.read("looked.json", {})
    known = set(pictures(rnd)) | {f["id"] for f in merge(rnd)} | set(looked)
    marks = [(a.name, a.verdict, a.note)]
    if a.verdict is None:                                          # a file with one mark a line
        if not Path(a.name).is_file():
            stop("give NAME ok|bad \"what can be seen\", or a file with such lines")
        marks = [line.split(None, 2) for line in Path(a.name).read_text(encoding="utf-8-sig").splitlines() if line.strip()]
    for m in marks:
        if len(m) != 3 or m[1] not in ("ok", "bad"):
            stop(f"not understood: {' '.join(map(str, m))}. NAME ok|bad what can be seen")
        name, verdict, note = m[0], m[1], (m[2] or "").strip().strip('"')
        if name not in known:
            stop(f"round {rnd.n} has no picture or finding called {name}. Names stand in report.md in `these marks`")
        if len(note) < 8:
            stop(f"{name}: say in a few words what can be seen")
        looked[name] = dict(ok=verdict == "ok", note=note)
    rnd.write("looked.json", looked)
    return 0 if report(rnd) else 1


def do_frames(mod, a):
    """Single frames of a scene in full size, from the films' own pictures or cut out of the film."""
    rnd = newest(mod)
    paths = films.frames(rnd, a.unit, a.ticks)
    if not paths:
        stop(f"no film of {a.unit} at these ticks. Filmed: " + ", ".join(sorted({e['unit'] for e in rnd.events() if e['type'] == 'film'})))
    for p in paths:
        say(str(p))
    return 0


def do_report(mod, a):
    return 0 if report(newest(mod)) else 1


def do_film(mod, a):
    path = films.make(newest(mod), a.only)
    if path is None:
        stop("the newest round has no film")
    say(f"film: {path}")
    return 0


def do_ci(mod, a):
    top = subprocess.run(["git", "rev-parse", "--show-toplevel"], cwd=mod.root, capture_output=True, text=True)
    if top.returncode:
        stop("this project is no git repository. GitHub Actions needs one")
    top = Path(top.stdout.strip()).resolve()
    where, tool = mod.root.relative_to(top).as_posix(), top / ".github" / "selftest"
    if tool.is_dir():
        shutil.rmtree(tool)
    for part in ("scripts", "driver"):
        shutil.copytree(HERE / part, tool / part, ignore=shutil.ignore_patterns("__pycache__"))
    flow = top / ".github" / "workflows" / "selftest.yml"
    flow.parent.mkdir(parents=True, exist_ok=True)
    flow.write_text((HERE / "ci" / "selftest.yml").read_text(encoding="utf-8").replace("MOD_FOLDER", where or ".").replace("BRANCH_NAME", a.branch), encoding="utf-8")
    say(f"wrote {flow.relative_to(top)} and {tool.relative_to(top)}")
    say("Now, with the user's yes: commit on a branch called " + a.branch + " and push it. Each push plays one round. Then: python selftest.py pull MOD")
    return 0


def do_pull(mod, a):
    run = lambda *c: subprocess.run(["git", *c], cwd=mod.root, capture_output=True)
    top = Path(run("rev-parse", "--show-toplevel").stdout.decode().strip() or ".")
    flow = top / ".github" / "workflows" / "selftest.yml"
    m = re.search(r"branches: \[([\w./-]+)\]", flow.read_text(encoding="utf-8")) if flow.is_file() else None
    branch = (m.group(1) if m else "selftest") + "-results"
    got = run("fetch", "--no-tags", a.remote, branch)                 # one commit without history
    if got.returncode:
        stop("no results on the branch " + branch + " yet:\n" + got.stderr.decode("utf-8", "replace")[-400:])
    head = run("rev-parse", "FETCH_HEAD").stdout.decode().strip()
    old = rounds(mod)
    if any(r.read("pulled.json", {}).get("commit") == head for r in old):
        stop("no new round there: this one was fetched before. Either the run is not over yet, or it failed before it had results. Which of the two, the run on GitHub says")
    rnd = Round(mod, old[-1].n + 1 if old else 1)
    rnd.dir.mkdir(parents=True)
    pack = rnd.dir / "pack.zip"
    run("archive", "--format=zip", "-o", str(pack), "FETCH_HEAD")
    with zipfile.ZipFile(pack) as z:
        z.extractall(rnd.dir)
    pack.unlink()
    rnd.write("pulled.json", dict(commit=head))
    for p in (rnd.dir / "jar").glob("*.jar"):
        say(f"jar: {p}")
    return 0 if report(rnd) else 1


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    sub = ap.add_subparsers(dest="what", required=True)
    for name in ("run", "files", "look", "frames", "film", "report", "ci", "pull"):
        s = sub.add_parser(name)
        s.add_argument("mod", type=Path)
        if name == "run":
            s.add_argument("--only", help="regular expression for names like item:mymod:staff, block:, entity:, key:, effect:, scene:dash, icons:, inventory")
            s.add_argument("--scenes", help="default: MOD/selftest/scenes.txt")
            for flag, text in (("tour", "only the scenes"), ("server", "leave the dedicated server out"), ("game", "leave the game out"), ("build", "leave the release build out")):
                s.add_argument("--no-" + flag, action="store_true", help=text)
            s.add_argument("--eula", action="store_true", help="the user has agreed to Minecraft's EULA. Only Forge's server start asks for it")
            s.add_argument("--minutes", type=int, default=45, help="at most so long for the game")
            s.add_argument("--restarts", type=int, default=8, help="after so many crashes it stops")
            s.add_argument("--ci", action="store_true", help="a machine without sound and graphics card")
        elif name == "look":
            s.add_argument("name", help="a name from the report, or a file with lines: NAME ok|bad what can be seen")
            s.add_argument("verdict", choices=("ok", "bad"), nargs="?"), s.add_argument("note", nargs="?", default="")
        elif name == "frames":
            s.add_argument("unit", help="scene:dash"), s.add_argument("ticks", nargs="+", type=float)
        elif name == "film":
            s.add_argument("--only", help="names of scenes, separated by commas")
        elif name == "pull":
            s.add_argument("--remote", default="origin")
        elif name == "ci":
            s.add_argument("--branch", default="selftest", help="the branch whose pushes are played. The results come on BRANCH-results")
    a = ap.parse_args()
    if a.what == "run" and a.only and not a.no_server and "server" not in a.only:
        a.no_server = True                                         # a quick round
    sys.exit(globals()["do_" + a.what](files.Mod(a.mod), a))


if __name__ == "__main__":
    main()
