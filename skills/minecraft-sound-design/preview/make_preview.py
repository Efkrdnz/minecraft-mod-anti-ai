#!/usr/bin/env python3
"""make_preview.py - build the before/after audio preview for minecraft-sound-design.

Everything here is synthesized (numpy noise + tones), not recorded and not
captured in game. "Before" imitates what an AI usually ships for a fire spell
(a stereo trailer whoosh + braam + sub drop + hall reverb, limited to the
ceiling, one variant). "After" follows the skill (mono, 4 short variants:
click transient + crackle + flame puff, headroom, random pitch).

Writes, next to this script:
  before_mod/assets/aimod/...      sounds.json + lang + 1 stereo .ogg (AI version)
  after_mod/assets/emberkit/...    sounds.json + lang + 4 mono .ogg (skill version)
  listen/*.ogg                     demos to listen to (see README.md)
  compare.png                      waveforms side by side

Needs numpy, Pillow and ffmpeg.   python make_preview.py
"""
import json
import os
import subprocess
import tempfile
import wave

import numpy as np
from PIL import Image, ImageDraw, ImageFont

SR = 48000
HERE = os.path.dirname(os.path.abspath(__file__))
rng = np.random.default_rng(7)


def t(sec):
    return np.arange(int(sec * SR)) / SR


def env_exp(n, decay):
    return np.exp(-np.arange(n) / (decay * SR))


def bandpass(x, lo, hi):
    spec = np.fft.rfft(x, axis=0)
    f = np.fft.rfftfreq(x.shape[0], 1 / SR)
    mask = ((f >= lo) & (f <= hi)).astype(float)
    if spec.ndim == 2:
        mask = mask[:, None]
    return np.fft.irfft(spec * mask, n=x.shape[0], axis=0)


def resample(x, factor):
    """Pitch by resampling (factor > 1 = higher and shorter)."""
    n = int(len(x) / factor)
    return np.interp(np.arange(n) * factor, np.arange(len(x)), x)


def write_ogg(path, x, q=4):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    x = np.clip(x, -1, 1)
    ch = 1 if x.ndim == 1 else x.shape[1]
    pcm = (x * 32767).astype("<i2")
    with tempfile.NamedTemporaryFile(suffix=".wav", delete=False) as tmp:
        wav = tmp.name
    with wave.open(wav, "wb") as w:
        w.setnchannels(ch)
        w.setsampwidth(2)
        w.setframerate(SR)
        w.writeframes(pcm.tobytes())
    subprocess.run(["ffmpeg", "-loglevel", "error", "-y", "-i", wav, "-c:a", "libvorbis",
                    "-q:a", str(q), path], check=True)
    os.remove(wav)


# ------------------------------------------------------------ BEFORE: AI default

def ai_fireball():
    dur = 3.2
    n = int(dur * SR)
    out = np.zeros((n, 2))
    start = int(0.15 * SR)                       # leading silence
    # riser: noise swept up over 0.6 s
    rn = int(0.6 * SR)
    noise = rng.standard_normal((rn, 2))
    riser = np.zeros((rn, 2))
    for i, (lo, hi) in enumerate(np.linspace([200, 800], [2000, 9000], 12)):
        a, b = i * rn // 12, (i + 1) * rn // 12
        riser[a:b] = bandpass(noise, lo, hi)[a:b]
    riser *= np.linspace(0.1, 1, rn)[:, None]
    out[start:start + rn] += riser * 0.8
    hit = start + rn
    hn = n - hit
    tt = np.arange(hn) / SR
    # braam: detuned saws 55/110 Hz + sub drop 60->35 Hz
    saw = lambda f: 2 * ((f * tt) % 1) - 1
    braam = (saw(55) + saw(55.7) + saw(110.3) * 0.6) / 2.6 * env_exp(hn, 0.9)
    sub = np.sin(2 * np.pi * np.cumsum(np.linspace(60, 35, hn)) / SR) * env_exp(hn, 1.1)
    impact = bandpass(rng.standard_normal(hn), 60, 6000) * env_exp(hn, 0.12)
    dry = np.stack([braam + sub + impact, braam * 0.97 + sub + impact * 0.95], axis=1)
    out[hit:] += dry
    # hall reverb: convolve with 2 s decaying stereo noise
    ir_n = int(2.0 * SR)
    ir = rng.standard_normal((ir_n, 2)) * env_exp(ir_n, 0.6)[:, None] * 0.02
    wet = np.stack([np.convolve(out[:, c], ir[:, c])[:n] for c in range(2)], axis=1)
    out = out + wet * 0.8
    # "mastering": drive into a hard limiter at the ceiling
    out = np.tanh(out / np.max(np.abs(out)) * 3.0)
    return out / np.max(np.abs(out)) * 0.995


# ------------------------------------------------------------ AFTER: skill version

def ember_variant(seed, pitch):
    r = np.random.default_rng(seed)
    dur = 0.55
    n = int(dur * SR)
    x = np.zeros(n)
    # transient: 3 ms knock (low-mid filtered click)
    kn = int(0.004 * SR)
    x[:kn] += bandpass(r.standard_normal(kn * 8), 300, 2500)[:kn] * np.linspace(1, 0, kn) * 3
    # body: flame puff - bandpassed noise, fast attack, ~0.25 s decay
    puff = bandpass(r.standard_normal(n), 400, 3500)
    att = np.minimum(1, np.arange(n) / (0.006 * SR))
    x += puff * att * env_exp(n, 0.09) * 1.2
    # crackle: 10-16 sparse tiny pops spread over the first 0.4 s
    for _ in range(r.integers(10, 17)):
        p = int(r.uniform(0.01, 0.4) * SR)
        ln = int(r.uniform(0.001, 0.003) * SR)
        pop = bandpass(r.standard_normal(ln * 16), 1500, 7000)[:ln] * np.linspace(1, 0, ln)
        x[p:p + ln] += pop * r.uniform(0.6, 1.6) * (1 - p / n)
    x = bandpass(x, 70, 12000)                   # high-pass: no sub mud
    fade = int(0.03 * SR)
    x[-fade:] *= np.linspace(1, 0, fade)          # clean tail
    x = resample(x, pitch)
    return x / np.max(np.abs(x)) * 0.6            # about -4.4 dBFS peak: headroom


# ------------------------------------------------------------ listen demos

def place(total, clips_at):
    """Mix [(sec, clip)] into a buffer; clips mono or stereo -> stereo out."""
    out = np.zeros((int(total * SR), 2))
    for sec, clip in clips_at:
        c = clip if clip.ndim == 2 else np.stack([clip, clip], axis=1)
        a = int(sec * SR)
        b = min(len(out), a + len(c))
        out[a:b] += c[:b - a]
    return out


def mc_gain(dist, stereo):
    """Minecraft-like: mono fades linearly to 0 at 16 blocks; stereo ignores distance."""
    return 1.0 if stereo else max(0.0, 1.0 - dist / 16.0)


# ------------------------------------------------------------ image

def draw_wave(d, x0, y0, w, h, sig, color, label, font, small):
    d.rectangle([x0, y0, x0 + w, y0 + h], outline=(70, 70, 70), fill=(24, 24, 28))
    mid = y0 + h // 2
    d.line([x0, mid, x0 + w, mid], fill=(55, 55, 60))
    for lvl, txt in ((1.0, "0 dBFS"), (10 ** (-6 / 20), "-6")):
        for s in (-1, 1):
            yy = int(mid - s * lvl * (h / 2 - 2))
            d.line([x0, yy, x0 + w, yy], fill=(48, 48, 54))
        d.text((x0 + w - 44, int(mid - lvl * (h / 2 - 2)) + 1), txt, fill=(110, 110, 120), font=small)
    mono = sig if sig.ndim == 1 else sig.max(axis=1) * 0.5 + sig.min(axis=1) * 0.5
    step = max(1, len(mono) // w)
    for i in range(min(w, len(mono) // step)):
        seg = mono[i * step:(i + 1) * step]
        top = int(mid - seg.max() * (h / 2 - 2))
        bot = int(mid - seg.min() * (h / 2 - 2))
        d.line([x0 + i, top, x0 + i, bot], fill=color)
    d.text((x0 + 6, y0 + 4), label, fill=(230, 230, 230), font=font)


def main():
    before = ai_fireball()
    afters = [ember_variant(s, p) for s, p in ((11, 1.0), (23, 0.94), (37, 1.07), (51, 1.02))]

    # mod files
    write_ogg(os.path.join(HERE, "before_mod/assets/aimod/sounds/fireball.ogg"), before, q=3)
    bdir = os.path.join(HERE, "before_mod/assets/aimod")
    with open(os.path.join(bdir, "sounds.json"), "w") as f:
        json.dump({"fireball": {"sounds": ["aimod:fireball"]}}, f, indent=2)
    os.makedirs(os.path.join(bdir, "lang"), exist_ok=True)
    with open(os.path.join(bdir, "lang/en_us.json"), "w") as f:
        json.dump({"item.aimod.fire_staff": "✦ Staff of Infernal Fury ✦"}, f, indent=2, ensure_ascii=False)

    adir = os.path.join(HERE, "after_mod/assets/emberkit")
    for i, a in enumerate(afters, 1):
        write_ogg(os.path.join(adir, f"sounds/ability/ember_bolt{i}.ogg"), a)
    with open(os.path.join(adir, "sounds.json"), "w") as f:
        json.dump({"ability.ember_bolt.cast": {
            "subtitle": "subtitles.emberkit.ability.ember_bolt.cast",
            "sounds": [f"emberkit:ability/ember_bolt{i}" for i in range(1, 5)]}}, f, indent=2)
    os.makedirs(os.path.join(adir, "lang"), exist_ok=True)
    with open(os.path.join(adir, "lang/en_us.json"), "w") as f:
        json.dump({"subtitles.emberkit.ability.ember_bolt.cast": "Ember Bolt crackles"}, f, indent=2)

    # listen demos
    L = os.path.join(HERE, "listen")
    write_ogg(os.path.join(L, "1_before_one_cast.ogg"), before)
    write_ogg(os.path.join(L, "1_after_one_cast.ogg"), afters[0])
    # 4 casts, 1 s apart (a player spamming the spell)
    write_ogg(os.path.join(L, "2_before_four_casts.ogg"),
              np.tanh(place(6.5, [(k, before) for k in range(4)]) * 1.2) * 0.995)
    order = [0, 2, 1, 3]
    pitches = [1.0, 1.06, 0.95, 1.03]          # random pitch per play, like the code does
    write_ogg(os.path.join(L, "2_after_four_casts.ogg"),
              place(4.8, [(k, resample(afters[order[k]], pitches[k])) for k in range(4)]))
    # distance: cast at 2, 6, 10, 14 blocks away, 1.5 s apart
    dists = [2, 6, 10, 14]
    write_ogg(os.path.join(L, "3_before_distance_2_6_10_14_blocks.ogg"),
              np.clip(place(7.8, [(k * 1.5, before * mc_gain(d, True)) for k, d in enumerate(dists)]), -1, 1))
    write_ogg(os.path.join(L, "3_after_distance_2_6_10_14_blocks.ogg"),
              place(5.2, [(k * 1.5, afters[k] * mc_gain(d, False)) for k, d in enumerate(dists)]))

    # image
    W, H = 1400, 900
    img = Image.new("RGB", (W, H), (16, 16, 19))
    d = ImageDraw.Draw(img)
    fp = "/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf"
    fb = "/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf"
    font = ImageFont.truetype(fp, 15) if os.path.exists(fp) else ImageFont.load_default()
    big = ImageFont.truetype(fb, 22) if os.path.exists(fb) else font
    small = ImageFont.truetype(fp, 11) if os.path.exists(fp) else font
    red, green = (235, 110, 90), (120, 210, 130)
    d.text((24, 16), "minecraft-sound-design: before / after (fire spell sound)", fill=(240, 240, 240), font=big)
    d.text((24, 48), "Synthesized stand-ins, not recordings and not captured in game. Listen to the files in listen/.", fill=(170, 170, 170), font=font)

    def pad(sig, sec=3.2):
        n = int(sec * SR)
        if sig.ndim == 2:
            return np.vstack([sig, np.zeros((max(0, n - len(sig)), 2))])[:n]
        return np.concatenate([sig, np.zeros(max(0, n - len(sig)))])[:n]

    d.text((24, 86), "BEFORE (AI default)", fill=red, font=big)
    draw_wave(d, 24, 120, 660, 230, pad(before), red,
              "fireball.ogg - 1 file, stereo, 3.2 s, peak 0 dBFS", font, small)
    notes_b = ["- 150 ms silence before anything happens",
               "- trailer riser + braam + sub drop + 2 s hall reverb",
               "- limited to the ceiling: loud for its whole length",
               "- stereo: same volume at 2 blocks and at 14 blocks",
               "- one variant, no subtitle, MASTER category",
               "- 4 casts in 4 s pile up into one wall of noise"]
    for i, s in enumerate(notes_b):
        d.text((24, 362 + i * 22), s, fill=(220, 200, 195), font=font)

    d.text((716, 86), "AFTER (with the skill)", fill=green, font=big)
    bw = 320
    for i, a in enumerate(afters):
        x0 = 716 + (i % 2) * (bw + 20)
        y0 = 120 + (i // 2) * 120
        draw_wave(d, x0, y0, bw, 110, pad(a, 1.6), green, f"ember_bolt{i + 1}.ogg", font, small)
    d.text((716, 362 - 8), "(boxes here show 1.6 s, so the short sounds are visible)", fill=(140, 140, 140), font=small)
    notes_a = ["- starts on the first millisecond (click transient)",
               "- crackle + flame puff, 0.55 s, clean short tail",
               "- peak about -4 dBFS, no sub-bass, no baked reverb",
               "- mono: fades with distance like vanilla sounds",
               "- 4 variants + random pitch, subtitle \"Ember Bolt crackles\"",
               "- 4 casts in 4 s stay 4 separate, different sounds"]
    for i, s in enumerate(notes_a):
        d.text((716, 376 + i * 22), s, fill=(200, 225, 200), font=font)

    # distance row
    d.text((24, 520), "Same spell cast 2, 6, 10 and 14 blocks away (Minecraft rule: mono fades out by 16 blocks, stereo does not fade)",
           fill=(240, 240, 240), font=font)
    db = np.clip(place(7.8, [(k * 1.5, before * mc_gain(dd, True)) for k, dd in enumerate(dists)]), -1, 1)
    da = place(7.8, [(k * 1.5, afters[k] * mc_gain(dd, False)) for k, dd in enumerate(dists)])
    draw_wave(d, 24, 548, 1352, 150, db, red, "BEFORE: stereo file, every cast at full volume", font, small)
    draw_wave(d, 24, 714, 1352, 150, da, green, "AFTER: mono file, quieter the further away", font, small)
    for k, dd in enumerate(dists):
        xx = 24 + int(k * 1.5 / 7.8 * 1352)
        d.text((xx + 4, 868), f"{dd} blocks", fill=(170, 170, 170), font=small)
    img.save(os.path.join(HERE, "compare.png"))
    print("done")


if __name__ == "__main__":
    main()
