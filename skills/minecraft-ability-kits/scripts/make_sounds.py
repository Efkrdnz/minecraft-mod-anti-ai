#!/usr/bin/env python3
"""make_sounds.py OUT_FOLDER - makes the sounds of the abilities from noise and sines. Own synthesis, nothing recorded or sampled.

Only needed to change them. Needs numpy and ffmpeg. The names of the files are the names in kit/assets/examplemod/sounds.json.
"""
import os
import subprocess
import sys
import tempfile
import wave
import numpy as np

R = 44100
OUT = sys.argv[1] if len(sys.argv) > 1 else "."


def n_(sec): return int(sec * R)
def T(n): return np.arange(n) / R
def noise(n, r): return r.uniform(-1, 1, n)


def env(n, attack, decay):
    t = T(n)
    return np.minimum(1, t / max(attack, 1e-4)) * np.exp(-np.maximum(0, t - attack) / decay)


def band(x, lo, hi):
    f, q = np.fft.rfft(x), np.fft.rfftfreq(len(x), 1 / R)
    return np.fft.irfft(f / (1 + (lo / np.maximum(q, 1)) ** 6) / (1 + (q / hi) ** 6), len(x))


def tone(freq): return np.sin(2 * np.pi * np.cumsum(freq) / R)
def drop(n, f0, f1, d): return tone(f1 + (f0 - f1) * np.exp(-T(n) / d))


def moving(n, r, lo, hi, width=1.8, steps=14):
    """Noise whose band glides from lo to hi. lo, hi: Hz."""
    out, at = np.zeros(n), np.linspace(0, 1, n)
    for i in range(steps):
        c = i / (steps - 1)
        f = lo * (hi / lo) ** c
        out += band(noise(n, r), f / width, f * width) * np.exp(-((at - c) * steps * 0.62) ** 2)
    return out


def crackle(n, r, per_second, lo, hi, ring=.006):
    x = np.zeros(n)
    for s in np.sort(r.integers(0, n - n_(.05), int(per_second * n / R))):
        m = n_(.045)
        f = r.uniform(lo, hi)
        x[s:s + m] += r.uniform(.2, 1) ** 2 * np.sin(2 * np.pi * f * T(m) + r.uniform(0, 6)) * env(m, .0004, ring)
    return x


def save(name, x, peak, loop=False):
    x = x / np.abs(x).max() * peak
    if not loop:
        k = n_(.014)
        x[-k:] *= np.linspace(1, 0, k)
    x = np.round(x * 127) / 127 * .3 + x * .7             # a little coarse, like the game's own old samples
    with tempfile.TemporaryDirectory() as d:
        w = os.path.join(d, "a.wav")
        with wave.open(w, "wb") as f:
            f.setnchannels(1), f.setsampwidth(2), f.setframerate(R)
            f.writeframes((np.clip(x, -1, 1) * 32767).astype("<i2").tobytes())
        subprocess.check_call(["ffmpeg", "-y", "-loglevel", "error", "-i", w, "-c:a", "libvorbis", "-q:a", "4", "-map_metadata", "-1",
                               "-fflags", "+bitexact", os.path.join(OUT, name + ".ogg")])


def ringed(x, n_fade):
    """The end runs into the beginning, so that it can go round."""
    k = n_(n_fade)
    f = np.sqrt(np.linspace(0, 1, k))
    y = x[:-k].copy()
    y[:k] = y[:k] * f + x[-k:] * f[::-1]
    return y


os.makedirs(OUT, exist_ok=True)

# ---------------------------------------------------------------- shared by all abilities
for v in (1, 2):                                          # boom: a low blow with a dry edge and a short tail of rubble
    r = np.random.default_rng(100 + v)
    n = n_(1.1)
    x = 1.5 * drop(n, 170 + 12 * v, 34, .07) * env(n, .002, .26) + .8 * band(noise(n, r), 40, 260) * env(n, .003, .22)
    x += .5 * band(noise(n, r), 400, 2600) * env(n, .001, .03) + .16 * band(noise(n, r), 120, 900) * env(n, .05, .4)
    save(f"boom{v}", np.tanh(2.2 * x), .9)
for v in (1, 2, 3):                                       # hit: short, dry, a spark on it
    r = np.random.default_rng(120 + v)
    n = n_(.2)
    x = band(noise(n, r), 300, 3200) * env(n, .0006, .028) + .7 * drop(n, 300 + 40 * v, 90, .02) * env(n, .001, .05) + .3 * crackle(n, r, 60, 1800, 4200)
    save(f"hit{v}", np.tanh(2 * x), .7)

# ---------------------------------------------------------------- beam
for v in (1, 2):                                          # gather: a tone that climbs in uneven steps, air that is drawn in, sparks that get denser
    r = np.random.default_rng(140 + v)
    n = n_(.86)
    c = np.linspace(0, 1, n)
    steps = np.floor(c * 9 + .35 * np.sin(c * 21 + v)) / 9
    f = 92 * 2 ** (2.2 * steps ** 1.3)
    x = .55 * np.sign(tone(f)) * .5 + .5 * tone(f * 1.504)
    x = band(x, 60, 2400) * (c ** 1.6) * (1 + .5 * np.sign(np.sin(2 * np.pi * np.cumsum(9 + 26 * c) / R)))
    x += .9 * moving(n, r, 260, 3400) * c ** 2 + .5 * crackle(n, r, 60, 1200, 5000) * c ** 2
    save(f"beam_gather{v}", np.tanh(1.5 * x), .62)
for v in (1, 2):                                          # release: tears open at once, falls from high to low
    r = np.random.default_rng(160 + v)
    n = n_(.95)
    x = 1.3 * moving(n, r, 5200, 380, 2.2) * env(n, .001, .3) + band(noise(n, r), 700, 9000) * env(n, .0005, .045)
    x += .8 * band(np.sign(drop(n, 900 + 60 * v, 74, .09)), 60, 3000) * env(n, .001, .2) + .35 * crackle(n, r, 120, 1500, 6000) * env(n, .01, .35)
    save(f"beam_release{v}", np.tanh(2.1 * x), .92)
r = np.random.default_rng(180)                            # loop: a rough low hum with air over it, 1.6 seconds, no beat that repeats audibly
n = n_(1.75)
t = T(n)
f = 78 + 3 * np.interp(t, np.linspace(0, 1.75, 23), r.uniform(-1, 1, 23))
x = .8 * band(np.sign(tone(f)) + .7 * np.sign(tone(f * 1.497)), 50, 1500) * (1 + .3 * np.interp(t, np.linspace(0, 1.75, 61), r.uniform(-1, 1, 61)))
x += .55 * band(noise(n, r), 900, 5200) * (1 + .45 * np.interp(t, np.linspace(0, 1.75, 71), r.uniform(-1, 1, 71))) + .5 * crackle(n, r, 70, 1400, 5200)
save("beam_loop", ringed(np.tanh(1.2 * x), .15), .6, loop=True)
r = np.random.default_rng(190)                            # end: the force runs out
n = n_(.7)
x = moving(n, r, 2600, 170) * env(n, .004, .24) + .7 * band(np.sign(drop(n, 210, 38, .16)), 40, 900) * env(n, .004, .2) + .5 * crackle(n, r, 45, 900, 3600) * env(n, .05, .3)
save("beam_end", np.tanh(1.6 * x), .7)

# ---------------------------------------------------------------- dash
r = np.random.default_rng(200)                            # crouch: cloth and a grip that tightens
n = n_(.2)
save("dash_crouch", moving(n, r, 300, 1500) * env(n, .11, .04) + .35 * crackle(n, r, 90, 700, 2200, .003) * np.linspace(.2, 1, n), .5)
for v in (1, 2):                                          # leap: the air is torn, a thump of the feet under it
    r = np.random.default_rng(210 + v)
    n = n_(.55)
    x = 1.2 * moving(n, r, 900, 5200, 1.7) * env(n, .05, .10) + .7 * moving(n, r, 4200, 420, 2) * env(n, .02, .16)
    x += .9 * drop(n, 190 + 14 * v, 52, .03) * env(n, .001, .07) + .4 * band(noise(n, r), 300, 5000) * env(n, .0006, .02)
    save(f"dash_leap{v}", np.tanh(1.9 * x), .85)
for v in (1, 2):                                          # stop: soles over dirt
    r = np.random.default_rng(220 + v)
    n = n_(.32)
    x = band(noise(n, r), 350, 2600) * env(n, .004, .08) * (1 + .6 * np.sign(np.sin(2 * np.pi * (46 + 5 * v) * T(n)))) + .6 * drop(n, 130, 60, .03) * env(n, .001, .05) + .5 * crackle(n, r, 80, 500, 1900, .004) * env(n, .02, .1)
    save(f"dash_stop{v}", np.tanh(1.6 * x), .6)
for v in (1, 2):                                          # cut: a thin edge that rings, then everything opens
    r = np.random.default_rng(230 + v)
    n = n_(.7)
    x = band(noise(n, r), 2600, 11000) * env(n, .0005, .03) + .5 * sum(np.sin(2 * np.pi * f * T(n)) * env(n, .001, k) for f, k in ((2310 + 60 * v, .09), (3470, .06), (5130, .035)))
    x += 1.2 * moving(n, r, 5600, 300, 2.2) * env(n, .012, .16) + .7 * drop(n, 240, 48, .05) * env(n, .006, .16)
    save(f"dash_cut{v}", np.tanh(2 * x), .88)

# ---------------------------------------------------------------- charge
r = np.random.default_rng(300)                            # loop: a held low tone that strains, grit under it
n = n_(1.75)
t = T(n)
wob = np.interp(t, np.linspace(0, 1.75, 29), r.uniform(-1, 1, 29))
x = .7 * band(np.sign(tone(64 + 2.5 * wob)) + .6 * np.sign(tone(96.5 + 3 * wob)), 40, 900) * (1 + .35 * np.interp(t, np.linspace(0, 1.75, 47), r.uniform(-1, 1, 47)))
x += .35 * band(noise(n, r), 1200, 4200) * (1 + .6 * wob) + .55 * crackle(n, r, 45, 700, 3000)
save("charge_loop", ringed(np.tanh(1.2 * x), .15), .55, loop=True)
r = np.random.default_rng(310)                            # stage: something locks into place, with a short rise before it
n = n_(.5)
x = moving(n, r, 500, 3600) * env(n, .09, .05) * .9
k = n_(.09)
m = n - k
x[k:] += 1.1 * drop(m, 420, 196, .012) * env(m, .001, .13) + .6 * band(np.sign(tone(np.full(m, 294.))), 200, 3000) * env(m, .001, .07) + .7 * band(noise(m, r), 1500, 7000) * env(m, .0006, .02)
save("charge_stage", np.tanh(1.8 * x), .7)
for v in (1, 2):                                          # blow: a slam, then the ground tears away from the listener
    r = np.random.default_rng(320 + v)
    n = n_(1.25)
    x = 1.6 * drop(n, 230 + 14 * v, 40, .05) * env(n, .001, .2) + band(noise(n, r), 500, 8000) * env(n, .0006, .05)
    x += 1.1 * moving(n, r, 2400, 140, 2.4) * env(n, .02, .36) + .5 * crackle(n, r, 110, 300, 2200, .009) * env(n, .06, .34)
    save(f"charge_blow{v}", np.tanh(2.2 * x), .92)

# ---------------------------------------------------------------- domain
r = np.random.default_rng(400)                            # pose: a deep breath of air and a low string that is drawn tighter
n = n_(.95)
c = np.linspace(0, 1, n)
save("domain_pose", np.tanh(1.5 * (.8 * moving(n, r, 180, 1500, 2) * c ** 1.5 + .6 * band(np.sign(tone(48 * 2 ** (.6 * c ** 2))), 40, 700) * c)), .6)
r = np.random.default_rng(410)                            # spread: water runs over the ground, a swell under it
n = n_(1.35)
c = np.linspace(0, 1, n)
x = .9 * moving(n, r, 700, 260, 2.4) * np.sin(np.pi * np.minimum(1, c * 1.15)) ** .8 + .35 * crackle(n, r, 130, 500, 1900, .012) * c + .8 * band(noise(n, r), 30, 120) * c ** 1.6
save("domain_spread", np.tanh(1.7 * x), .75)
r = np.random.default_rng(420)                            # shut: a heavy lid, and the room answers late and from several sides
n = n_(1.9)
x = 1.7 * drop(n, 96, 27, .10) * env(n, .003, .34) + .9 * band(noise(n, r), 60, 700) * env(n, .002, .09)
dry = x.copy()
for late, much in ((.093, .42), (.171, .36), (.262, .27), (.391, .21), (.557, .15), (.742, .10)):
    k = n_(late)
    x[k:] += much * band(dry, 40, 900 - 900 * late)[:n - k]
save("domain_shut", np.tanh(1.9 * x), .92)
r = np.random.default_rng(430)                            # loop: a hollow low wind, reeds that tick now and then, no melody. 5 seconds
n = n_(5.3)
t = T(n)
slow = np.interp(t, np.linspace(0, 5.3, 17), r.uniform(0, 1, 17))
x = band(noise(n, r), 90, 340) * (.35 + .65 * slow) + .22 * band(noise(n, r), 900, 2600) * (1 - slow) ** 2 + .18 * tone(np.full(n, 55.)) * (.5 + .5 * slow) + .30 * crackle(n, r, 7, 900, 2600, .004)
save("domain_loop", ringed(np.tanh(1.1 * x), .3), .5, loop=True)
for v in (1, 2):                                          # strike: a gulp under water, then the jet
    r = np.random.default_rng(440 + v)
    n = n_(.62)
    x = 1.1 * drop(n, 120, 330 + 40 * v, .05) * env(n, .012, .07) + 1.1 * moving(n, r, 500, 5200, 2) * env(n, .035, .13) + .6 * band(noise(n, r), 800, 6000) * env(n, .03, .1)
    x += .5 * crackle(n, r, 120, 900, 3600, .008) * env(n, .12, .16) + .6 * drop(n, 200, 50, .03) * env(n, .001, .08)
    save(f"domain_strike{v}", np.tanh(1.9 * x), .8)
r = np.random.default_rng(450)                            # break: plates crack one after the other and fall
n = n_(1.7)
x = 1.2 * drop(n, 190, 36, .05) * env(n, .001, .18)
for i in range(17):
    k, m = n_(.05 + 1.1 * (i / 17) ** 1.4 + .03 * r.uniform()), n_(.32)
    if k + m < n:
        f = r.uniform(700, 2900)
        x[k:k + m] += r.uniform(.25, .8) * (band(noise(m, r), 1400, 8000) * env(m, .0005, .02) + .6 * sum(np.sin(2 * np.pi * f * q * T(m)) * env(m, .0005, .05 / q) for q in (1, 1.61, 2.43)))
x += .5 * band(noise(n, r), 50, 400) * env(n, .1, .5)
save("domain_break", np.tanh(1.8 * x), .9)
