#!/usr/bin/env python3
"""sound_lint.py - check a Minecraft mod's sounds for the usual AI-made mistakes.

Give it a mod folder, a resources folder (src/main/resources), an assets/<ns>
folder, or one sounds.json. It finds every assets/<ns>/sounds.json and checks:

  subtitle     event has no "subtitle" (error), or the key is not in en_us.json (error)
  variants     frequent-looking event with only one variant (warning)
  missing      referenced .ogg file does not exist (error); same-namespace event ref unknown (error)
  name         id or path with capitals/spaces/illegal characters (error)
  volume       variant volume above 1.0 (warning) / pitch outside 0.5-2.0 (warning)
  stereo       stereo .ogg used for a non-music sound - it will not fade with distance (error)
  codec        file is not Ogg Vorbis (Opus, renamed mp3/wav...) (error)
  stream       file longer than ~10 s without "stream": true (warning)
  orphan       .ogg under sounds/ never referenced (info)
  code         SoundEvent id registered in Java/Kotlin but missing from sounds.json (error)
  wording      subtitle text with emoji, "!", hype words or too many words (warning)
  deep         with --deep and ffmpeg installed: peak at/near 0 dBFS, long leading silence,
               sounds over 1 s that stay loud the whole time (trailer mastering) (warnings)

Usage:
    python sound_lint.py path/to/mod
    python sound_lint.py src/main/resources --src src/main/java --deep
    python sound_lint.py assets/mymod/sounds.json --strict      # warnings also fail

Standard library only (ffmpeg optional for --deep). Exit code 1 on errors.
Heuristics: read each message, then decide.
"""
import argparse
import json
import os
import re
import shutil
import struct
import subprocess
import sys

ID_RE = re.compile(r"^[a-z0-9_.-]+$")
PATH_RE = re.compile(r"^[a-z0-9_./-]+$")
# words that suggest a sound plays often (steps, hits, ticks) -> needs several variants
FREQUENT_HINTS = ("step", "hit", "hurt", "attack", "swing", "cast", "shoot", "fire", "tick",
                  "place", "break", "dig", "use", "click", "dash", "impact", "footstep", "ambient")
SEV_ORDER = {"error": 0, "warning": 1, "info": 2}
DEEP_DONE = set()


class Report:
    def __init__(self):
        self.items = []

    def add(self, sev, where, code, msg):
        self.items.append((sev, where, code, msg))

    def count(self, sev):
        return sum(1 for i in self.items if i[0] == sev)

    def print(self, show_info):
        for sev, where, code, msg in sorted(self.items, key=lambda i: (SEV_ORDER[i[0]], i[1])):
            if sev == "info" and not show_info:
                continue
            print(f"{sev.upper():7} [{code}] {where}: {msg}")


# ---------------------------------------------------------------- ogg parsing

def ogg_pages(data):
    """Yield (header_type, granule, payload) for each Ogg page."""
    pos = 0
    n = len(data)
    while pos + 27 <= n:
        if data[pos:pos + 4] != b"OggS":
            nxt = data.find(b"OggS", pos + 1)
            if nxt < 0:
                return
            pos = nxt
            continue
        header_type = data[pos + 5]
        granule = struct.unpack_from("<q", data, pos + 6)[0]
        segs = data[pos + 26]
        lacing = data[pos + 27:pos + 27 + segs]
        size = sum(lacing)
        start = pos + 27 + segs
        yield header_type, granule, data[start:start + size]
        pos = start + size


def ogg_info(path):
    """Return dict(codec, channels, rate, duration) or dict(error=...)."""
    try:
        with open(path, "rb") as f:
            data = f.read()
    except OSError as e:
        return {"error": str(e)}
    if data[:4] != b"OggS":
        kind = "unknown"
        if data[:4] == b"RIFF":
            kind = "WAV"
        elif data[:3] == b"ID3" or data[:2] in (b"\xff\xfb", b"\xff\xf3", b"\xff\xf2"):
            kind = "MP3"
        elif data[:4] == b"fLaC":
            kind = "FLAC"
        return {"error": f"not an Ogg file (looks like {kind})"}
    first = None
    last_granule = 0
    for i, (_, granule, payload) in enumerate(ogg_pages(data)):
        if i == 0:
            first = payload
        if granule > 0:
            last_granule = granule
    if not first:
        return {"error": "empty Ogg stream"}
    if first.startswith(b"OpusHead"):
        ch = first[9]
        return {"codec": "opus", "channels": ch, "rate": 48000, "duration": last_granule / 48000.0}
    if first[:7] == b"\x01vorbis":
        ch = first[11]
        rate = struct.unpack_from("<I", first, 12)[0]
        dur = last_granule / rate if rate else 0.0
        return {"codec": "vorbis", "channels": ch, "rate": rate, "duration": dur}
    return {"error": "Ogg stream is not Vorbis"}


# ---------------------------------------------------------------- ffmpeg deep checks

def deep_check(path, rep, where, is_music, duration):
    ff = shutil.which("ffmpeg")
    if not ff:
        return False
    try:
        out = subprocess.run(
            [ff, "-hide_banner", "-nostats", "-i", path, "-af",
             "astats=metadata=0:reset=0,silencedetect=n=-50dB:d=0.03", "-f", "null", "-"],
            capture_output=True, text=True, timeout=60).stderr
    except (OSError, subprocess.TimeoutExpired):
        return False
    peak = None
    rms = None
    m = re.findall(r"Peak level dB:\s*(-?[\d.]+|-inf)", out)
    if m:
        try:
            peak = float(m[-1])
        except ValueError:
            peak = None
    m = re.findall(r"RMS level dB:\s*(-?[\d.]+|-inf)", out)
    if m:
        try:
            rms = float(m[-1])
        except ValueError:
            rms = None
    if peak is not None and peak > -0.5:
        rep.add("warning", where, "deep", f"peak {peak:.1f} dBFS - mastered to the ceiling; "
                "vanilla-level sounds keep headroom (aim below about -1 dBFS)")
    if rms is not None and not is_music and duration > 1.0 and rms > -16.0:
        rep.add("warning", where, "deep", f"RMS {rms:.1f} dBFS over {duration:.1f} s - loud for its whole "
                "length (trailer-style limiting); game sounds decay after the hit")
    starts = re.findall(r"silence_start:\s*(-?[\d.]+)", out)
    ends = re.findall(r"silence_end:\s*([\d.]+)", out)
    if starts and ends and float(starts[0]) <= 0.001 and float(ends[0]) > 0.03:
        rep.add("warning", where, "deep", f"{float(ends[0]) * 1000:.0f} ms of silence at the start "
                "- trim it, the sound will feel late")
    return True


# ---------------------------------------------------------------- main checks

def find_sounds_jsons(root):
    if os.path.isfile(root):
        return [root] if os.path.basename(root) == "sounds.json" else []
    found = []
    for dirpath, dirnames, filenames in os.walk(root):
        dirnames[:] = [d for d in dirnames if d not in (".git", "build", ".gradle", "run", "node_modules", "out")]
        if "sounds.json" in filenames and os.path.basename(os.path.dirname(dirpath)) == "assets":
            found.append(os.path.join(dirpath, "sounds.json"))
    return sorted(found)


def load_lang(ns_dir):
    keys = {}
    lang_dir = os.path.join(ns_dir, "lang")
    if not os.path.isdir(lang_dir):
        return None
    path = os.path.join(lang_dir, "en_us.json")
    if not os.path.isfile(path):
        return None
    try:
        with open(path, encoding="utf-8") as f:
            keys.update(json.load(f))
    except (OSError, ValueError):
        return None
    return keys


HYPE_WORDS = ("activated", "activate", "ready", "unleash", "epic", "ultimate power", "!")


def check_subtitle_text(text, where, rep):
    """Vanilla subtitles: '<Thing> <verb>s', 2-4 words, no symbols, no '!'."""
    if not isinstance(text, str):
        return
    problems = []
    if re.search(r"[^\w\s'\-,()]", text, re.UNICODE):
        problems.append("symbols/emoji")
    if any(w in text.lower() for w in HYPE_WORDS):
        problems.append("hype wording")
    if text.endswith("."):
        problems.append("trailing period")
    if len(text.split()) > 6:
        problems.append("too long")
    if "§" in text:
        problems.append("formatting codes")
    if problems:
        rep.add("warning", where, "subtitle", f'subtitle "{text}" ({", ".join(problems)}) - '
                'write it like vanilla: "<Thing> <verb>s", e.g. "Fire crackles"')


def is_musicish(event_id, variants):
    files = [v for v in variants if v.get("type", "file") == "file"]
    if files and all(v.get("stream") for v in files):
        return True
    return event_id.startswith(("music", "music_disc", "record"))


def check_sounds_json(path, rep, deep, assets_roots):
    ns_dir = os.path.dirname(path)
    ns = os.path.basename(ns_dir)
    rel = os.path.relpath(path)
    try:
        with open(path, encoding="utf-8") as f:
            data = json.load(f)
    except ValueError as e:
        rep.add("error", rel, "json", f"invalid JSON: {e}")
        return set()
    if not isinstance(data, dict):
        rep.add("error", rel, "json", "top level must be an object of events")
        return set()

    lang = load_lang(ns_dir)
    if lang is None:
        rep.add("warning", rel, "subtitle", f"no assets/{ns}/lang/en_us.json - subtitle keys can't be checked")
    used_files = set()
    file_cache = {}
    deep_ran = False

    for event_id, ev in data.items():
        where = f"{ns}:{event_id}"
        if not ID_RE.match(event_id):
            rep.add("error", where, "name", "event id must be lowercase a-z 0-9 _ . -")
        if not isinstance(ev, dict):
            rep.add("error", where, "json", "event must be an object")
            continue
        raw = ev.get("sounds", [])
        variants = []
        for v in raw:
            if isinstance(v, str):
                variants.append({"name": v})
            elif isinstance(v, dict) and "name" in v:
                variants.append(v)
            else:
                rep.add("error", where, "json", f"bad variant entry: {v!r}")
        music = is_musicish(event_id, variants)

        if not variants:
            if not ev.get("replace"):
                rep.add("warning", where, "variants", "no sounds listed")
        # subtitle
        sub = ev.get("subtitle")
        if not sub:
            if music:
                rep.add("info", where, "subtitle", "music/stream event without subtitle (ok for music)")
            else:
                rep.add("error", where, "subtitle", "no subtitle - players with subtitles on get nothing; "
                        f'add "subtitle": "subtitles.{ns}.{event_id}" and the lang line')
        elif lang is not None and sub not in lang:
            rep.add("error", where, "subtitle", f'subtitle key "{sub}" is not in en_us.json')
        elif lang:
            check_subtitle_text(lang[sub], where, rep)

        # variants
        if len(variants) == 1 and not music:
            v = variants[0]
            frequent = any(h in event_id for h in FREQUENT_HINTS)
            sev = "warning" if frequent else "info"
            rep.add(sev, where, "variants", "only one variant - add 3+ for sounds heard often, "
                    "and randomize pitch in code" if frequent else
                    "only one variant (fine for rare sounds if code randomizes pitch)")
        elif len(variants) > 1 and not music:
            names = {v["name"] for v in variants}
            if len(names) == 1:
                rep.add("warning", where, "variants", "all variants are the same file at different "
                        "settings - record or build real variants")

        for v in variants:
            name = v["name"]
            vtype = v.get("type", "file")
            vol = v.get("volume", 1.0)
            pitch = v.get("pitch", 1.0)
            if isinstance(vol, (int, float)) and vol > 1.0:
                rep.add("warning", where, "volume", f'"{name}" volume {vol} > 1.0 is clamped; '
                        "fix loudness in the file or raise attenuation_distance for range")
            if isinstance(pitch, (int, float)) and not 0.5 <= pitch <= 2.0:
                rep.add("warning", where, "volume", f'"{name}" pitch {pitch} is outside 0.5-2.0 and gets clamped')
            if ":" in name:
                vns, vpath = name.split(":", 1)
            else:
                vns, vpath = "minecraft", name
            if not PATH_RE.match(vpath) or not ID_RE.match(vns):
                rep.add("error", where, "name", f'"{name}" has capitals, spaces or illegal characters')
                continue
            if vtype == "event":
                if vns == ns and vpath not in data:
                    rep.add("error", where, "missing", f'event reference "{name}" is not defined in this sounds.json')
                continue
            # file variant
            ogg = None
            for aroot in assets_roots:
                cand = os.path.join(aroot, vns, "sounds", *vpath.split("/")) + ".ogg"
                if os.path.isfile(cand):
                    ogg = cand
                    break
            if ogg is None:
                if vns == "minecraft":
                    rep.add("info", where, "missing", f'"{name}" points at a vanilla file path; '
                            'prefer {"type": "event"} with a vanilla event id')
                else:
                    rep.add("error", where, "missing", f'file for "{name}" not found '
                            f"(expected assets/{vns}/sounds/{vpath}.ogg)")
                continue
            used_files.add(os.path.normpath(ogg))
            info = file_cache.get(ogg)
            if info is None:
                info = file_cache[ogg] = ogg_info(ogg)
            frel = os.path.relpath(ogg)
            if "error" in info:
                rep.add("error", frel, "codec", info["error"] + " - Minecraft only loads Ogg Vorbis")
                continue
            if info["codec"] != "vorbis":
                rep.add("error", frel, "codec", f"{info['codec']} in .ogg - Minecraft only loads Ogg Vorbis")
            if info["channels"] > 1:
                if music and event_id.startswith("music") and not event_id.startswith("music_disc"):
                    rep.add("info", frel, "stereo", "stereo background music (ok, not positional)")
                else:
                    what = "music disc (jukebox is positional)" if "disc" in event_id or "record" in event_id \
                        else "positional sound"
                    rep.add("error", frel, "stereo", f"{info['channels']} channels for a {what} - stereo files "
                            "don't fade or pan with distance; export mono (ffmpeg -ac 1)")
            if info["duration"] > 10.0 and not v.get("stream"):
                rep.add("warning", frel, "stream", f"{info['duration']:.1f} s long without \"stream\": true")
            if info["rate"] and info["rate"] < 22050:
                rep.add("info", frel, "codec", f"low sample rate {info['rate']} Hz")
            if deep and ogg not in DEEP_DONE:
                DEEP_DONE.add(ogg)
                deep_ran = deep_check(ogg, rep, frel, music, info["duration"]) or deep_ran

    # orphans
    sdir = os.path.join(ns_dir, "sounds")
    if os.path.isdir(sdir):
        for dirpath, _, filenames in os.walk(sdir):
            for fn in filenames:
                p = os.path.normpath(os.path.join(dirpath, fn))
                if fn.endswith(".ogg") and p not in used_files:
                    rep.add("info", os.path.relpath(p), "orphan", "not referenced by sounds.json")
                elif not fn.endswith(".ogg"):
                    rep.add("warning", os.path.relpath(p), "codec", "non-.ogg file in sounds/ is never loaded")
    if deep and not deep_ran and file_cache:
        rep.add("info", rel, "deep", "--deep skipped: ffmpeg not found")
    return {f"{ns}:{e}" for e in data}


CODE_PATTERNS = [
    # SOUNDS.register("name", ...)  (Forge / NeoForge DeferredRegister)
    re.compile(r'\b[A-Z_]*SOUND[A-Z_]*\s*\.\s*register\(\s*"([a-z0-9_./-]+)"'),
    # helper like register("name") / registerSound("name") in a sound class
    re.compile(r'\bregister(?:Sound|SoundEvent)?\(\s*"([a-z0-9_./-]+)"\s*\)'),
    # ids built inline: fromNamespaceAndPath(MODID, "x"), new ResourceLocation(MODID, "x"), Identifier.of(MOD_ID, "x")
    re.compile(r'(?:fromNamespaceAndPath|new\s+ResourceLocation|ResourceLocation\.tryBuild|Identifier\.of|new\s+Identifier)'
               r'\(\s*[A-Za-z_.]+\s*,\s*"([a-z0-9_./-]+)"\s*\)'),
]


def check_code(src, events, rep):
    """Find ids registered as SoundEvents in sources; report those missing from sounds.json."""
    known_paths = {e.split(":", 1)[1] for e in events}
    seen = set()
    for dirpath, dirnames, filenames in os.walk(src):
        dirnames[:] = [d for d in dirnames if d not in (".git", "build", ".gradle")]
        for fn in filenames:
            if not fn.endswith((".java", ".kt")):
                continue
            p = os.path.join(dirpath, fn)
            try:
                with open(p, encoding="utf-8", errors="replace") as f:
                    text = f.read()
            except OSError:
                continue
            if "SoundEvent" not in text:
                continue
            # only lines in files that create SoundEvents
            if not re.search(r"createVariableRangeEvent|createFixedRangeEvent|SoundEvent\.of|SOUND_EVENT", text):
                continue
            for pat in CODE_PATTERNS:
                for m in pat.finditer(text):
                    sid = m.group(1)
                    if sid in seen:
                        continue
                    seen.add(sid)
                    if sid not in known_paths:
                        line = text.count("\n", 0, m.start()) + 1
                        rep.add("error", f"{os.path.relpath(p)}:{line}", "code",
                                f'SoundEvent "{sid}" is registered but has no sounds.json entry - it will play silence')
    return seen


def main():
    ap = argparse.ArgumentParser(description=__doc__.split("\n")[0])
    ap.add_argument("path", help="mod folder, resources folder, assets/<ns> folder or a sounds.json")
    ap.add_argument("--src", help="Java/Kotlin source folder to cross-check SoundEvent registrations "
                    "(default: <mod>/src/main/java if found)")
    ap.add_argument("--deep", action="store_true", help="also analyse audio with ffmpeg (peaks, silence, crest)")
    ap.add_argument("--strict", action="store_true", help="exit 1 on warnings too")
    ap.add_argument("--info", action="store_true", help="show info lines")
    args = ap.parse_args()

    root = os.path.abspath(args.path)
    jsons = find_sounds_jsons(root)
    if not jsons and os.path.isfile(os.path.join(root, "sounds.json")):
        jsons = [os.path.join(root, "sounds.json")]
    if not jsons:
        sys.exit(f"no assets/<namespace>/sounds.json found under {args.path}")

    assets_roots = sorted({os.path.dirname(os.path.dirname(j)) for j in jsons})
    rep = Report()
    events = set()
    for j in jsons:
        events |= check_sounds_json(j, rep, args.deep, assets_roots)

    src = args.src
    if not src:
        for cand in (os.path.join(root, "src", "main", "java"), os.path.join(root, "src", "main", "kotlin")):
            if os.path.isdir(cand):
                src = cand
                break
    if src:
        check_code(src, events, rep)

    rep.print(args.info)
    e, w, i = rep.count("error"), rep.count("warning"), rep.count("info")
    print(f"\n{len(jsons)} sounds.json, {len(events)} events: {e} error(s), {w} warning(s), {i} info"
          + ("" if args.info or not i else " (use --info to show)"))
    if e or (args.strict and w):
        sys.exit(1)


if __name__ == "__main__":
    main()
