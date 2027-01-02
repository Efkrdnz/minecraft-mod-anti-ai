---
name: minecraft-overlay-art
description: "Full-screen overlay for a Minecraft mod: rage, domain, charge, damage, low health, finisher, time stop. Drawn pixel art at the edges, in variants, never a tinted vignette."
---

# Overlay art: where are you looking from?

An overlay looks AI-made when it is **a coloured haze round the edge**. Red for rage, blue for cold, purple for void: that is a filter and says nothing. Here an overlay answers one question: **what stands between the player's eyes and the world while this lasts?** A mouth, a mask, a page, a pair of doors, two strokes of a brush, a hand over the face.

Needs `minecraft-gui-art` beside this folder: its `scripts/` (here `GUI/scripts`) draw, preview, check and export, and `../minecraft-gui-art/references/drawing.md` teaches how to draw. Read that before the first line.

## 1. Six answers, then three sketches
From the ability and the mod (`design/dna.json` if it exists), write the three hazes that everybody would do and forget them. Then six answers to different questions:

- Whose eyes are these now, and what of that body do they see? (teeth, brow, lashes, visor, hair, hands)
- What has closed round the player, or is closing? Who shut it?
- What is the picture itself made of for this moment: ink, cut paper, glass, film, cloth, a comic page?
- Who looks in from outside?
- What grows, drips, cracks, burns or hangs in from where? Why from there?
- What did the blow leave on the lens, and how does it run off?

Strike out what could be had by changing a colour, what needs an explanation, and what nobody would take a screenshot of. Sketch the three best in one script at 480 x 270 (big masses, dark lines, right colours, no texture, at most 30 lines each), put them into one picture with `sheet()`, and let the user pick before you draw on. If they want no questions or are not there, take the one that reads fastest. Only that one gets drawn in full. Spend little: one script that you edit, one picture per round, two rounds.

## 2. Rules of the edge
- **The view stays free.** Nothing in the middle half of the screen, nothing round the crosshair, nothing on hotbar, hearts and food: bottom middle, 200 x 50 texels. Top right, effect icons lie on your art: keep that corner calm. Drawn things stop at the hotbar with a shape of their own (a gap in the teeth, the end of a stroke), never with a straight cut.
- **How much:** something that lasts longer than three seconds covers up to 30%, a moment up to 40%. Under 10% nobody sees it.
- **Weight.** One side or one corner carries more, unless the thing has a reason to be even (a mouth, a pair of doors).
- **Solid, not foggy.** Full colour with a dark line, the same as a screen. At most two steps of transparency, for shadow or wet glass.
- **Big parts.** From the corner of an eye only big shapes exist: a tooth of 30 texels, a stroke of 60. Small pattern round the whole edge flickers.
- **Strength is movement and number,** not opacity: teeth come closer, more eyes open, doors slide further.
- **Kind to eyes.** No flashing faster than three times a second, no full white picture, no shaking longer than half a second. A config switch sets `ArtOverlay.off`; with the game's Distortion Effects at 0% it comes without movement.

## 3. Draw it for every window
An overlay has its own scale: always about 270 texels high, 360, 480 or 640 wide. So write `draw(w, h) -> Canvas` with everything measured **from its own corner or edge**, and by shares of `w` only where things hang along an edge. In the game four quarters hang in the four corners and the middle is cut: on a 240 high window the rows 120 to 150 are missing, on a 320 wide one 40 columns. So a band along the top runs level near the middle, and hands, faces and knots on the sides stay away from half height.

```python
import sys; sys.path.insert(0, 'GUI/scripts')
from scene import *; from lettering import *; from export import *
def draw(w, h, v=1): c = Canvas(w, h); ...; return c          # v 0..1: how far it has come
def on(s, v=1): s.gui.paste(as_shown(draw, s.w, s.h, v), 0, 0); s.hud()
s = Scene('day', 4, (1920, 1080)); on(s); s.save('final.png')  # 480 x 270
windows(on, 'sizes.png')                                      # once at the end: all shapes
overlay(draw, 'beast', 'MOD/src/main/resources/assets/ID/textures/gui')            # slides in
overlay(draw, 'beast', '...', poses=5)                          # or comes in drawn pictures
```
`python GUI/scripts/check.py overlay beast_*.png` counts what is covered in each window shape. Then `look(on, 'look.png', (0, 0, 200, 240), ('day', 'cave'))` shows it in two worlds and one corner up close; ask what `minecraft-gui-art` asks in its step 5. A dark overlay over a dark cave is not there unless its edge has light.

## 4. Coming, staying, going
- **Comes** in 3 to 7 ticks, hard, as the thing would: jaws snap, doors slam, a stroke is painted from one end to the other. Sliding suits what comes from the corners. What hangs on one side slides only sideways (slide y 0), or it tears at half height. A stroke, a crack, a growing thing: `poses`, 4 to 7 drawn pictures, `v` from first to last.
- **Stays:** still, or one part moves now and then: an eye blinks every 40 to 90 ticks, a drop falls. Never a pulse of the whole edge.
- **Goes** in 8 to 14 ticks, slower, and in another way than it came where it can: teeth let go, paint runs down, the page tears.
- Sound belongs to the coming, not to the staying.

## 5. Code
`GUI/java/common/ArtOverlay.java` picks the master, keeps whole texels at every GUI scale, hangs the quarters in the corners, slides them or plays the poses: `start()` and `stop()` when the ability begins and ends, `tick()` once per client tick, `draw()` from a layer under the crosshair. `python GUI/scripts/install.py MOD --only overlay` copies it; registration for both loaders is in `ArtClient`. Start and stop come from the server or from the synced effect, so it also ends on death, on a change of dimension and on leaving: call `stop()` there.

When the world itself should change (grey, bent, pixelated, hit by an impact frame), use a shader from `minecraft-shader-vfx` or `minecraft-impact-frame` **under** the drawing. The drawing still carries the idea.

Say plainly whether it has run in the game.

## See also
- `minecraft-gui-art`: tools, drawing, screens and HUD.
- `minecraft-impact-frame`: one hard frame at the moment of a hit.
