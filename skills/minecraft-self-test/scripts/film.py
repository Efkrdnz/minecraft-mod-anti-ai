"""Puts the filmed scenes of a round together: an AVI made here, and an MP4 when ffmpeg is there. Used by selftest.py."""
import re
import shutil
import struct
import subprocess

FPS = 40


def jpeg_size(data):
    i = 2
    while i < len(data):
        kind, size = data[i + 1], struct.unpack(">H", data[i + 2:i + 4])[0]
        if kind in (0xC0, 0xC1, 0xC2):
            return struct.unpack(">HH", data[i + 5:i + 9])[::-1]
        i += 2 + size
    raise ValueError("no size in JPEG")


def avi(path, frames):
    """Motion JPEG. frames: list of (jpeg file, how often it is shown)."""
    w, h = jpeg_size(frames[0][0].read_bytes())
    total = sum(n for _, n in frames)
    chunk = lambda tag, data: tag + struct.pack("<I", len(data)) + data + b"\0" * (len(data) & 1)
    group = lambda tag, data: chunk(b"LIST", tag + data)
    biggest = max(f.stat().st_size for f, _ in frames)
    head = chunk(b"avih", struct.pack("<14I", 1000000 // FPS, biggest * FPS, 0, 0x10, total, 0, 1, biggest, w, h, 0, 0, 0, 0))
    strh = chunk(b"strh", b"vidsMJPG" + struct.pack("<IHHIIIIIIIIhhhh", 0, 0, 0, 0, 1, FPS, 0, total, biggest, 0xFFFFFFFF, 0, 0, 0, w, h))
    strf = chunk(b"strf", struct.pack("<IiiHHIIiiII", 40, w, h, 1, 24, int.from_bytes(b"MJPG", "little"), w * h * 3, 0, 0, 0, 0))
    index, pos = [], 4
    with open(path, "wb") as out:
        out.write(b"RIFF\0\0\0\0AVI " + group(b"hdrl", head + group(b"strl", strh + strf)))
        movi = out.tell()
        out.write(b"LIST\0\0\0\0movi")
        for f, n in frames:
            data = f.read_bytes()
            for _ in range(n):
                index.append(struct.pack("<4sIII", b"00dc", 0x10, pos, len(data)))
                c = chunk(b"00dc", data)
                out.write(c)
                pos += len(c)
        end = out.tell()
        out.write(chunk(b"idx1", b"".join(index)))
        size = out.tell()
        out.seek(4), out.write(struct.pack("<I", size - 8))
        out.seek(movi + 4), out.write(struct.pack("<I", end - movi - 8))


def clips(rnd):
    """unit -> its film events that have pictures here"""
    out = {}
    for e in rnd.events():
        if e["type"] == "film" and any((rnd.dir / "film" / e["name"]).glob("*.jpg")):
            out.setdefault(e["unit"], [])
            if e["name"] not in [x["name"] for x in out[e["unit"]]]:
                out[e["unit"]].append(e)
    return out


def finished(rnd):
    return next((p for p in (rnd.dir / "film.mp4", rnd.dir / "film.avi") if p.is_file()), None)


def make(rnd, only):
    """Each scene: its card, then its films at the game's own speed. Without scenes: what the tour filmed."""
    films = clips(rnd)
    if not films:
        return finished(rnd)                                       # a fetched round: the film was made where the game ran
    units = [u for u in films if u.startswith("scene:")] or list(films)
    if only:
        units = [u for u in units if u.split(":", 1)[1] in only.split(",")]
    frames, marks, index = [], [], []
    for u in units:
        card = rnd.dir / "pictures" / ("card_" + re.sub(r"[^a-z0-9]+", "_", u.split(":", 1)[1]) + ".jpg")
        marks.append(f"{sum(n for _, n in frames) / FPS:7.2f} s  {u}")
        if card.is_file():
            frames.append((card, FPS * 3 // 2))
        for e in films[u]:
            shots = {int(p.stem): p for p in (rnd.dir / "film" / e["name"]).glob("*.jpg")}
            per, last = max(1, FPS // 20 // e["perTick"]), min(shots)
            for i in range(min(shots), max(shots) + 1):
                last = i if i in shots else last
                if e["perTick"] == 4 and i % 2:
                    continue
                index.append([u, e["name"], last / e["perTick"], sum(n for _, n in frames)])
                frames.append((shots[last], per))
            frames.append((shots[last], FPS // 4))
    if not frames:
        return None
    raw = rnd.path("film.avi")
    avi(raw, frames)
    rnd.path("film.txt").write_text("\n".join(marks) + "\n", encoding="utf-8")
    rnd.write("film.json", dict(fps=FPS, frames=index))
    if not shutil.which("ffmpeg"):
        return raw
    mp4 = rnd.path("film.mp4")
    done = subprocess.run(["ffmpeg", "-nostdin", "-y", "-v", "error", "-i", str(raw), "-c:v", "libx264", "-crf", "18", "-pix_fmt", "yuv420p", "-movflags", "+faststart", str(mp4)], capture_output=True, text=True)
    if done.returncode:
        return raw
    raw.unlink()
    return mp4


def frames(rnd, unit, ticks):
    """Files with the pictures nearest to these ticks, one for each film of the unit."""
    out = []
    for e in clips(rnd).get(unit, []):
        shots = {int(p.stem) / e["perTick"]: p for p in (rnd.dir / "film" / e["name"]).glob("*.jpg")}
        out += [shots[min(shots, key=lambda t: abs(t - tick))] for tick in ticks]
    if out:
        return out
    index, film = rnd.read("film.json"), finished(rnd)
    if not index or not film or not shutil.which("ffmpeg"):
        return out
    for name in dict.fromkeys(n for u, n, _, _ in index["frames"] if u == unit):
        mine = [(t, at) for u, n, t, at in index["frames"] if n == name]
        for tick in ticks:
            t, at = min(mine, key=lambda x: abs(x[0] - tick))
            to = rnd.path(f"frames/{name}_{t:05.1f}.png")
            subprocess.run(["ffmpeg", "-nostdin", "-y", "-v", "error", "-ss", f"{(at + 0.3) / index['fps']:.4f}", "-i", str(film), "-frames:v", "1", str(to)], check=True)
            out.append(to)
    return out
