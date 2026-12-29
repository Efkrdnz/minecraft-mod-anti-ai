# The technique, layer by layer

Source: a 46-second Unity VFX Graph tutorial, studied frame by frame (30 fps). Left what it does, right what this skill does with it.

| Step | There | Here | Why it changed |
|---|---|---|---|
| Ring | arc mesh of about 270 degrees, UV 0 to 1 along and across | arc mesh of 122 to 262 degrees, UVs are planar texels, the shader unrolls | square pixels at any place on the ring |
| | perfect circle | radius grows by 16 percent along the swing | a compass circle looks computed |
| Sweep | UV offset runs from 1 to 0 in the first half of its life, smooth | `HEAD`: 0.17, 0.43, 0.68, 0.87, 0.96, 1.00 | whole ticks, same rhythm |
| Erosion | noise under the threshold dies, threshold 0.3 to 1 | `ERODE`: 0.17 to 0.93. Tail and inside get a head start | the hot head is the last to go, so the eye follows the swing |
| | a square noise picture. The arc is several times longer than wide, so the noise gets stretched into streaks | the noise is drawn long from the start, because map texels and world texels match 1:1 here | same look on a texel grid |
| Hot edge | second texture, colour above white, bloom | second map, brightest ramp colour, full-bright | see below |
| Air | bigger, see-through, soft edges | bigger, 1-texel streaks with gaps between them | half-transparent pixels look foreign in vanilla and need sorting |
| Sparks | thin stretched particles along the tangent, all there before the stroke | 8 x 4 texel sprites, each one tick ahead of the edge | they announce where the blade goes |
| Impact line | one quad, grows from a dot to a long line, thins out, gone in about 6 frames | 5 drawn frames of 72 x 8 texels, one per tick | it is short enough to draw by hand |
| Crit | only colours change | same | |
| Claw | two red mirrored arcs, near-black air | two arcs of unequal size and tilt, the second 2 ticks late | exact mirror images look computed |

## Clock

12 ticks (0.6 seconds). In the video: 17 frames, 0.57 seconds.

| Tick | Stroke | Edge | Air | Sparks | Line |
|---|---|---|---|---|---|
| 0 | the first sixth of the ring | nearly all hot | starts ahead of the stroke | first ones leave | |
| 1 | almost half | nearly all hot | 10 percent ahead | | |
| 2 | two thirds, passes the front | nearly all hot | | most are out | dot, if something in front was hit |
| 3 to 4 | reaches the end, tail thins | only the edge | whole ring | slowing | longest |
| 5 to 7 | stands still, scratches open | breaks up with it | inner streaks go | last ones | two thin pieces, then gone by tick 7 |
| 8 to 11 | single slivers near the end of the swing | slivers | outer streaks last | | |

`fx.x * 12 / life` picks the stage, so a cut with a life of 8 skips stages and one of 16 holds some. Do not go below 7 or above 18.

## What replaces the bloom

Glow tells the player "this is bright" by spilling light. Without it, contrast has to say it:

1. **Full-bright top shades.** Ramp columns 2 to 4 ignore the world's light, 0 and 1 take it. At night the edge stands out by itself.
2. **A flood, then an edge.** For three ticks most of the outer half is hot, then only the leading edge. The drop is what reads as a flash.
3. **A dark row on the inside** (ramp column 1), so a white cut still shows on snow, quartz and sky.
4. **Hue shift** along the ramp: cream to violet-grey for iron, pale yellow to brown for gold. White to grey alone looks like a user interface.

Do not add an additive copy, a halo quad or a light grey ring to get the glow back.

## What breaks the symmetry

A spiral instead of a circle, thin tail against wide head, two torn spurs in the stroke, streaks of unequal length, a turn of 4 to 20 degrees
away from straight ahead, a start for the noise that depends on the seed, sparks placed by the seed.
