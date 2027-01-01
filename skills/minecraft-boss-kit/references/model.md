# The body: from an idea to boss_models/NAME.json

`examples/frost_giant/frost_giant.json` is a complete one. Read it beside this page. Do not copy its shapes.

## First the idea, then cubes

1. **One hook that has a shape.** "One arm has frozen into a club." "It carries the door of its tomb." "Its head hangs in a cage." One sentence, one big thing, on **one side**.
2. **Black shape first.** The last figure of the preview. At a glance: is it this boss and no other mob? Are there holes in the shape, between arm and body, between the
   legs? A block without holes is the most common mistake. Make the waist narrower than the chest, move the arms out by a texel or two.
3. **Uneven.** One arm longer or thicker, one horn broken off, the cloak hangs to one side (`rot` 5 degrees). Never two of the same thing left and right, except feet.
4. **Big head, low and in front.** 11 to 13 wide on a body of 20 to 26. It hangs before the chest, not on top like a snowman's.
5. **Three or four big masses, then six to twelve small cubes.** Nothing under 2 texels, except teeth, tips and cloth. No crown of thirty spikes.
6. **Few materials.** Two big ones, skin and fur, stone and moss, bone and cloth, two or three on small things, and what grows over it later. One accent colour, on the eyes and one other place.
7. **The heavy thing on its right.** The kit strikes with the right arm (`raise`, `sweep`, `throw`). A hat or a shoulder wider than 20 texels hides an arm that goes up beside it.

Height: 48 texels = 3 blocks is a big boss, 64 = 4 blocks a giant. Over 70 it does not fit into its own arena.

## The fields

Units are texels, 16 = one block. **y goes up from the ground, the front is negative z, its own right hand is at negative x.** `from` is the lowest corner of a cube
(smallest x, y, z), `size` is width, height, depth in whole texels. `pivot` is the joint.

```json
{"name": "right_arm", "parent": "body", "pivot": [-15, 38, 0], "cubes": [
  {"name": "right_upper", "from": [-20, 26, -4], "size": [7, 16, 8], "mat": "skin"},
  {"name": "right_fist", "from": [-23, 12, -7], "size": [13, 15, 13], "mat": "stone", "shade": -1}]}
```

- **Bones the kit moves:** `body` (pivot at the hips, in the middle), `head`, `right_arm` and `left_arm` (children of `body`, pivot at the shoulder, near the top of the arm),
  `right_leg`, `left_leg` (no parent, pivot at the hips). Legs must reach y = 0. An arm swings around its pivot: draw it hanging straight down.
- **Other bones** come along with their parent: horns, cloak, belt, a lantern. Give them `rot` for a tilt, `[x, y, z]` in degrees around their `pivot`: **x above 0 tips the top to the
  front, z above 0 tips it to its own left (+x), y above 0 turns the front to its own right.** `from` and `size` are those before the tilt. A part that seems to float needs a cube in between.
- `phase` 2: this cube is only there from phase 2 on. More crystals, a horn that grows, ribs that show.
- `mat`: a material from `materials`. `tile` is one of fur, skin, ice, stone, cloth, bone, metal, wood, scales (`scripts/art/materials.txt`). Your own tile: a file `materials.txt` beside the JSON,
  written the same way, 16 rows of 16 digits 0 to 4.
  `ramp`: five colours, dark to light. The dark ones cooler, the light ones warmer. Not one colour made darker and lighter.
- `shade` -1 or 1: the whole cube one step darker or lighter. A cube inside or under others -1.
- `fringe` 2 to 6: a torn lower edge, for fur, cloth, moss, icicles.
- `texture`: `[128, 128]` for a plain figure, `[256, 128]` for a big one, `[256, 256]` for more than 35 cubes. The script says when it is too small.

## More than two legs

Instead of `right_leg` and `left_leg`: `right_leg_1` to `right_leg_4` from the front to the back, and `left_leg_1` ..., without parent, pivot at the hip. Two to four on each side. Each leg better in two parts,
the second named `right_leg_1_shin`, child of the first, pivot at the knee: then the knees go up when it crouches and the feet stay where they are. Walking, crouching and curling up in the end come from the kit.
Draw a leg lying straight out to the side (`from` x -30 to -5, y at the hip), turn it with `rot` z (right side 40, left side -40: the knee goes up) and y (-40 for the front one, 45 for the back one),
and draw the shin straight down from the knee with about -27 or 27 so that it stands upright. The front pair can be `right_arm` and `left_arm`, children of `body`: they strike. The abdomen is a
bone with `body` as parent, or without one if it should not swing along. For GeckoLib the kit does not move these legs, only your clips do. A helper takes the same names.

## The face and other things drawn by hand

The script shades the cubes. The face is yours, texel by texel, as is one more thing that tells something: a scar, a buckle, a crack, a rune.

```json
"colors": {"e": "#f2a63a", "k": "#2a3247"},
"paint": {"front": {"at": [2, 4], "rows": ["kkkk..kkkk", ".kee..eek.", "..........", "..kkkkkk.."]}}
```

`at` is column and row on that face, from its upper left corner as one looks at it. `.` leaves the texel, `_` makes a hole. Eyes 2 wide and 1 high under a dark brow, not
in the middle of the face but in its upper half. Count the rows first that a hat and a beard leave free. The two eyes not quite alike. No glowing red eyes unless it is that kind of thing.

## Later phases

```json
"phases": {"2": [{"cube": "chest", "mat": "ice", "cover": 0.4, "from": "right"}, {"cube": "right_fist", "paint": {"front": {"at": [2, 2], "rows": ["..c.", ".cc."]}}}],
           "3": [{"cube": "chest", "mat": "ice", "cover": 0.75, "from": "right"}]},
"glow": {"2": "c"}
```

Another material grows over a cube: `cover` 0 to 1, `from` right, left, top, bottom, front or back. Phase 3 comes on top of phase 2. `glow`: letters of `colors` that shine in the
dark from that phase on. The change must be seen from 15 blocks: cover big cubes, and something on its other side too. What grows must be darker than the letters that glow on it, or they drown.

## Look at the pictures and be strict

`--preview` shows all sides, the black shape and the later phases. `--poses FILE` holds the body in every pose of the kit, asleep, stunned, wound up and hitting. `--close FILE` shows the
head big. All three can stand in one call. The script also names cubes whose faces lie in one plane: they flicker in the game, so move one by a texel. It cannot compare tilted bones with others: look at those in
`--close`, a face that looks like noise is one.

- Would somebody say "a cube man with spikes"? Go back to the hook.
- Is one area flat and empty? Not another pattern: a belt, a strap, a wrap, a scar.
- Does an arm touch the leg, does the fist stand in the ground? Shorten it. In a slam it may go into the ground, at `rest` it may not.
  Asleep it sits: legs and a long arm sink into the ground there, that is meant to be. A big club deeper than half its height is not.

It is a good start and still made by a machine. Say so to the user: `boss_model.py NAME.json --out FOLDER --geckolib` also writes a `.geo.json` that opens in Blockbench, to go on by hand.
