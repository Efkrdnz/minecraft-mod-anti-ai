# How much irregularity: measurements

`scripts/irregularity.py` measures frames after they are reduced to texels. Likeness is a soft Jaccard
index: the shared part of a frame and its turned or mirrored copy, divided by everything either of
them covers, with one texel of tolerance. 1.00 is exact symmetry.

## One ring, one dial

A test ring, 48 texels, median of 6 seeds. 1.0 = the values in `references/uneven.md`.
Picture: `preview/dial_amount.png`.

| Dial | turns | mirror | specks | static | likeness of two casts | Looks like |
|---|---|---|---|---|---|---|
| 0 | 0.84 | 1.00 | 0.00 | 0.00 | 1.00 | a UI ring |
| 0.33 | 0.73 | 0.77 | 0.00 | 0.00 | 0.74 | a ring with small cuts |
| 0.66 | 0.58 | 0.65 | 0.00 | 0.00 | 0.56 | drawn |
| 1 | 0.42 | 0.52 | 0.00 | 0.01 | 0.39 | drawn, with force |
| 1.5 | 0.27 | 0.38 | 0.01 | 0.02 | 0.27 | damaged |
| 2 | 0.21 | 0.34 | 0.01 | 0.04 | 0.18 | fragments |
| 3 | 0.14 | 0.28 | 0.02 | 0.05 | 0.08 | unrelated marks |

So for a **ring or other thin outline** aim for a mirror value of 0.45 to 0.70. For a **filled body**
(orb, burst, puff) overlap is always high: 0.70 to 0.85 is normal there, and trying to get lower ruins
the silhouette. The tool has no lower limit, because thin drawn strokes go to 0.5 and are right.

## Blob size of holes

Half eroded disc, 26 texels wide, picture `preview/dial_cell.png`:
1 texel gives static 0.11 and reads as television noise. 3 to 6 texels read as torn material. At 9
and 14 there are only one or two bites left, which looks like a cut-out.

## Reference values

| | turns | mirror | spokes | static |
|---|---|---|---|---|
| Hand-placed sprites of this set (16 with enough ink) | 0.31 to 0.76 | 0.49 to 0.85 | 0.00 to 0.14 | 0.02 to 0.32 |
| of those, the deliberately symmetric ones (eye, rune) | 0.75 to 1.00 | 0.97 to 1.00 | up to 0.22 | |
| Five examples here | 0.27 to 0.76 | 0.45 to 0.84 | 0.00 to 0.03 | 0.00 to 0.04 |
| `bad_perfect_ring` | 0.83 | 1.00 | 0.00 | 0.00 |
| `bad_seven_spokes` | 0.79 | 0.89 | 0.54 | 0.01 |
| `bad_static_noise` | 0.57 | 0.60 | 0.02 | 0.17 |

The sprites were placed by an AI as pixel grids, not drawn by an artist, and vanilla textures could
not be downloaded here. Recalibrate with vanilla particles when someone has them at hand:
`python scripts/irregularity.py sweep_0.png sweep_1.png ...`.

## The checks and their limits

| Check | Warn | Fail | Finds | Fix |
|---|---|---|---|---|
| turns | 0.80 | 0.90 | same after 1/2 to 1/8 turn | a heavy side, a hero part |
| mirror | 0.86 | 0.90 | mirror image on any of 24 axes | halves of different length |
| spokes | 0.18 | 0.30 | repeats at equal angle steps, 3 to 12 | `asy_sector`, jitter 0.8 |
| lockstep | 0.80 | 0.95 | all directions vanish on one tick | directed erosion, delays |
| casts | 0.80 | 0.92 | two seeds give the same picture | seed into the shape |
| specks | 0.08 | 0.16 | islands of 1 or 2 texels | bigger blobs |
| static | 0.15 | 0.35 | texels unlike all 8 neighbours | bigger blobs, fewer colours |

`static` is a hint, not proof: small sprites with single highlight texels also reach 0.16, and a thin
bolt 0.32. `lockstep` is skipped for loops, for strokes and for effects still visible on their last frame.

## Using it in the shared lint

`scripts/style_lint.py` already measures left-right and top-bottom mirror, half and quarter turn and the
perfect ring. It cannot see 3, 5, 6 or 7 equal spokes: `bad_seven_spokes` passes it as clean (0.36), while
its own 8-spoke sample fails, because a quarter turn fits. It also misses
a mirror axis at an angle, a seed that does nothing, and the opposite mistake (static).
`measure(clips)` takes what that lint already has: a list of frame lists, one per seed, each frame a
(height, width, 4) array with one entry per texel. `judge()` turns the values into ok, warn or fail.
Three or four seeds are enough. An effect that is symmetric on purpose can use the same
`lint_allow` entry with its reason.
