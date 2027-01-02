# Drawing with paint.py

```python
import sys; sys.path.insert(0, 'SKILL/scripts')
from scene import *; from lettering import *; import math
c = Canvas(120, 60); yy, xx = np.mgrid[0:c.h, 0:c.w].astype(float)
```
A **mask** says where (bool array: `c.rect poly ellipse ring line curve`, joined with `|`, cut with `& ~`). A **ramp** says from what (7 or 8 colours, dark to light). A **field** says how light each texel is, as a position on the ramp. `c.levels(mask, ramp, field)` paints. `c.form(mask, ramp, kind='slab'|'round'|'sunk'|'sheet', edge, base, tex, amp)` does the edge light for you. Nothing is ever blended, so it stays pixel art.

**One texel here is one GUI pixel.** Never scale art down.

## A sketch first
Six to ten masks, one ramp each, back to front, nothing else:

```python
def part(c, m, R, kind='slab', **k): c.flat(grow(m, 1, True), K); c.form(m, R, kind=kind, **k)
```
plus the eyes or the loud place. That shows outline, place, colour and light, and it is the base of the real drawing: later you only add fields, small things and states.

## The habits that make it look drawn
- **Dark line first, for every part:** `c.flat(grow(m, 1, True), K)` and then the part. Parts that overlap then stand apart by themselves. Paint back to front. `K` is nearly black with a hue, never `#000000`.
- **Ramps turn in hue:** `ramp('#c83a3c', 8, dark='#3a0a30', light='#ffd0a0')`. `dark` is the colour of the shadows in that world, `light` the colour of its lamp; use the same two for all ramps of a picture. `low` and `high` set how deep and how bright. Six to ten ramps are enough.
- **Form from a formula, not from noise.** Write the light as what the thing does: folds are `np.sin(xx*.19 + np.sin(yy*.13)*.8)*1.3`, a rod is `-u*2` with `u` from -1 to 1 across it, a lamp is `glow(c, x, y, r)*2.5`. Noise comes on top with an `amp` below 1, stretched along the grain, 10 to 30 texels long.
- **Big, middle, small.** One big shape, three to seven middle ones, a few hand-set texels. A surface with only small detail is porridge: after texture call `c.clean(m)`.
- **Uneven on purpose:** `rough(m, 1, 8, seed)` for cut and torn edges, lengths from a short list, one thing missing. Not every part.
- **Light edge above, dark edge below,** one texel: `m & ~shift(m, 0, 1)` and `m & ~shift(m, 0, -1)`.
- **Light spills.** What glows tints its neighbours in one or two hard steps: `c.tint(grow(m, 2) & ~m & body, colour, .3)`. No halo in empty air.
- **Cast shadow** before the thing: `c.shadow(grow(m), 3, 4)`.

## Ways to build things
Recipes for surfaces. Change the numbers until they fit your thing; what the thing is comes from your direction.

```python
# a body along a line: snake, arm, root, tentacle, horn. bend() gives points and widths
P, W = bend([(8,50),(40,30),(80,44),(112,12)], [14,12,9,3], 14)
c.flat(grow(c.line(P, W), 1, True), K)
for i in range(len(P)-1):                       # paint piece by piece, tail to head
    (x,y),(X,Y) = P[i],P[i+1]; L = math.hypot(X-x, Y-y) or 1; m = c.line(P[i:i+2], W[i:i+2])
    u = ((xx-x)*-(Y-y) + (yy-y)*(X-x)) / L / (W[i]/2)          # -1..1 across
    up = (.45*(Y-y) - .9*(X-x)) / L * u                         # how much that side looks at the lamp, in every direction
    s = i + ((xx-x)*(X-x) + (yy-y)*(Y-y)) / L / L              # along
    row = np.floor((u+1)*1.5); scale = (s/3.4 + row%2*.5) % 1  # rows of scales, every other one shifted
    c.levels(m, R, 3.3 + up*2.2 + np.where(scale < .34, -1.5, np.where(scale > .8, .9, 0)))
    c.levels(m & (u*side > .6), BELLY, 2)                       # side 1 or -1: the belly stays on one side of the line
# where a later coil crosses an earlier one, give that stretch its dark line first: c.flat(c.line(piece, w+2), K)
# the head comes last, over the neck, as wide as the neck where they meet

# fire: a few tongues that lean, light by depth inside the shape
f = c.none()
for dx, h, w, lean in ((0,1,15,5), (-9,.6,9,-3), (9,.7,10,9)):
    f |= c.curve([(x0+dx*.5,y0), (x0+dx,y0-H*h*.5), (x0+dx+lean,y0-H*h)], [w, w*.7, 1])
c.flat(grow(f), dark); c.levels(f, FIRE, np.minimum(depth(f), 7) - 1.2 + (yy-(y0-H))/H)

# cloth that hangs: folds down the length, darker hem, pattern follows the same fold value
fold = np.sin(xx*.19 + np.sin(yy*.13)*.8)*1.3 + noise(c.shape, 9, 30, 4)*.5
c.levels(cloth, R, 3.3 + fold); c.levels(trim & cloth, GOLD, 3.5 + fold*.9)

# stiff cloth, curtains: flat pleats with a sharp dark crease, no grain
q = (xx + np.sin(yy*.05)*3) % 17; c.levels(m, R, np.where(q < 2, .6, np.where(q < 5, 2.2, np.where(q < 11, 4.2, 3.2))))

# boards: a tone per board, long grain, dark joint, light edge after the joint
b = np.floor(xx/31); c.levels(m, WOOD, 2.8 + ((b*7)%3-1)*.5 + noise(c.shape, 2.5, 30, 7)*1.3 + np.where(xx%31 < 1.3, -3, np.where(xx%31 < 3, 1, 0)))

# stones fitted together: a tone per cell, dark joints
i, d1, d2 = cells(c, 15, 8); r = np.random.default_rng(1).uniform(-1, 1, 4096)
c.levels(m, STONE, 3 + r[i%4096]*.8 + np.where(d2-d1 < .09, -2.2, 0) + noise(c.shape, 5, 4, 6)*.5)

# glass: pale wall, dark inside, filling with a bright surface, two hard glints
# metal blade: dark back, flat, bright edge; the steps follow the blade's own curve
# groove or socket: kind='sunk', dark upper lip, light lower lip one texel outside
# bone and teeth: round, darker and redder at the root, tip one texel wide, each another length
# skin: depth(m) gives the roundness, plus two or three light patches where bone is near
# paper: kind='sheet', tone by noise 13 to 15 texels wide, stained edge where depth(m) < 4 and noise > .1
# a brush stroke: bristles = noise(c.shape, 24, 1.2, seed, angle); paint where bristles < wet, wet falls along the stroke
```

Things with many equal parts (feathers, ribs, teeth, scales, bricks, charms): write one function for one part, call it along a curve, vary length, tilt and tone, and let the amount decide the state of each part.

**Faces, hands, animals.** Features are bigger than you think: eyes and mouth together take two thirds of a face. Eyes: dark socket first, then the light shape, pupil, and one white texel up left, the same side on both. A hand is a palm, four fingers and a thumb that starts lower; draw the joints as the places where the line bends. A hand that grips: the thing first, then four fat fingers across it, one below the other, each with a knuckle light, the thumb over them, then the wrist. Draw heads smaller than about 26 texels in letters:

```python
c.letters([".kkkk.",
           "kGYkGk",
           "kGGGGk",
           ".kkkk."], {'k': K, 'G': R[5], 'Y': '#ffd23a'}, x, y)
```

**Icons** are one colour and 9 to 11 texels, filled shapes with one hole or notch, no thin outlines. Show them small without names; if you cannot name one, redraw it.

**Letters of its own.** `word('Name', Pen(thick, thin, angle, swell, taper, drift, lean, ragged), height)` gives a mask; `put(c, mask, x, y)` places it; then it takes any material. Height 14 to 18, `thin` at least 1.8 when it is lit, otherwise strokes fall apart. What writes in this world: a chisel (`swell=-.5`), a brush (`taper`, `ragged`, `drift`), a plank cutter (`thick == thin`)? Leave room: measure `mask.shape[1]` before you place it. `plain()` is only a stand-in for the game's font.

## What goes wrong
| You see | Do |
|---|---|
| Mud, no outline | three values first, texture `amp` down to half, dark line round every part |
| Porridge | fewer and longer shapes, `clean()`, bigger noise |
| A flat sticker | light and dark edge, a cast shadow, one part that overlaps another |
| A neat row of copies | vary length, tilt, tone; take one away |
| Plastic | less highlight, more hue turn, `high=.85` |
| Dark thing lost on a dark world | rim of light: `c.flat(m & ~shift(m, 1, 2), light)` in the colour of its lamp |
| A nail or a shell floats | `check.py art` names loose pieces; move them onto the body |
| It is good and dull | the idea is small. Make the loud place twice as big and let it leave the frame |

## Every call
**paint.py.** `Canvas(w, h, bg=None)`: `.w .h .shape .px`. Masks: `rect(x, y, w, h)`, `poly(pts)`, `ellipse(cx, cy, rx, ry, angle)`, `ring(cx, cy, r, width, a0, a1)`, `line(pts, width)`, `curve(pts, width, steps)`; width may be a list. Paint: `flat(m, colour, alpha)`, `levels(m, ramp, field)`, `form(m, ramp, base, edge, kind, tex, amp, light, lift, shade)`, `outline(m, colour, sides)`, `shadow(m, dx, dy, colour, alpha)`, `tint(m, colour, k)`, `erase(m)`, `letters(rows, key, x, y, flip)`, `paste(canvas, x, y)`, `clean(m, rounds)`, `crop(x, y, w, h)`, `mask()`, `image(scale)`, `save(path, scale)`.
Free: `ramp(body, n, dark, light, low, high, pull)`, `mix(a, b, t)`, `grow(m, r, diag)`, `shrink(m, r)`, `shift(m, dx, dy)`, `rim(m)`, `depth(m)`, `rough(m, amount, size, seed)`, `smooth(m)`, `mirror(m)`, `blobs(m)`, `bend(pts, width, steps)` gives points and widths. Fields: `noise(c.shape, sx, sy, seed, angle)`, `grain(c, angle, length, width, seed)`, `cells(c, size, seed, stretch)` gives number, nearest, second, `hammered(c, size, seed)`, `weave(c, pitch)`, `fade(c, x0, y0, x1, y1)`, `glow(c, x, y, r)`.
**lettering.py.** `plain(c, x, y, text, colour, shadow='auto', centre=False)`, `width(text)`, `Pen(thick, thin, angle, swell, taper, lean, squat, drift, ragged, cut, gap, seed)`, `word(text, pen, size)` a mask, `put(c, mask, x, y)`, `font_sheet(pen, size, png, json, texture_id)`.
**scene.py** (brings paint.py with it). `s = Scene(world, scale, (w, h))`: `s.gui` is a Canvas of `s.w` x `s.h`; `s.hud(hearts, food, xp)`, `s.dim(container=False)` after it, `s.place(art, 'bottom right', dx, dy)`, `s.items(slots, x, y)`, `s.image()`, `s.save(path)`. `sheet([(image, label)], path, cols, title, crop)`, `look(draw, path, (x, y, w, h), worlds, zoom, screen, strip)`, `windows(draw, path, world)`; `draw(s)` gets a scene.
**export.py.** `single(art, name, out)`, `meter(draw, n, name, out, idle)`, `states(draw, [...], name, out)`, `loop(draw, n, name, out)`, `overlay(draw, name, out, poses)`, `as_shown(draw, w, h, v)`, `gif(images, path, ms)`.
