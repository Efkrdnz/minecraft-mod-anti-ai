# Sizes, places, states

**Windows.** The game picks a GUI scale so that at least 320 x 240 GUI pixels fit. Common: 427 x 240, 480 x 270, 640 x 360. Place from a corner or the middle with `g.guiWidth()`, never from fixed numbers.

## Screens
- Everything you can click, read or need: within 316 x 236, centred. Ornament may stick out further.
- **Slots.** In the menu class `new Slot(c, i, x, y)`, x and y are the top left of the 16 x 16 item, measured from the top left of the art. Slots sit 18 apart. The player's inventory stays 9 by 3 and 9 (fingers know it), 4 more texels above the hotbar row. The machine's own slots may stand anywhere: in a mouth, on a tongue, in a flask. Write them once, in `slots.json` (`{"slots": [[x,y], ...]}`), use it for the drawing and for the Java, and let `check.py slots` compare.
- Under an item the ground is dark or light, not in between, and plain. An empty slot must be seen as a place: `sunk`, with one light lip. The inventory can be one tray with thin lines, it need not be 36 boxes.
- The stack count stands at the lower right of the item in white; keep light texels away from there.
- Screens that are not rectangular: set `imageWidth` and `imageHeight` to the whole art. Recipe viewers draw beside the left and right edge: tell them about parts that stick out (JEI `getGuiExtraAreas`).
- A screen that opens with a dark world behind it can be dark itself only with a light rim. Container screens get a plain dark veil, other screens of 1.21.1 a blur: `Scene.dim(container=True)` shows the first.
- Judge slots with things in them: `Scene.items(slots, x, y)`.
- **Cards are made by the same hands** as the screen (the game's own item tooltips stay as they are): a tag, a shard, a strip, a page. Text at least 10 from the edge, 10 per line, at most 34 letters in a line. The writing is dark on light stuff or light on dark stuff, never coloured on a middle tone.
- Text needs room for other languages: a third more than the English.

## HUD
- Free: beside the hotbar (from `w/2 + 98` on the right; on the left the off hand slot takes 29 more), the two lower corners, the left edge above the middle. The held item fills the lower right of the view behind the HUD (lower left for left-handed players, whose off hand slot also changes sides), so a hand or a weapon as a HUD stands better at the lower left. Top right belongs to effect icons, top middle to boss bars, lower left above 40 to the chat while it is open.
- **Small comes first.** At 320 x 240 only 69 texels are left right of the hotbar, and 40 left of the off hand slot. So something that is always there is at most **66 wide and 62 high**, and has one place that is free in every window: the lower right corner beside the hotbar, or the left edge with its foot 24 above the bottom. Most good ones need 30 x 50. Long things stand up, lean or coil. `check.py hud` must say ok for all windows.
- Something rare (a boss): at the top, up to 200 x 44 with the name. Something for a moment (a finisher, a charge): up to 100 x 90, and it goes again. When vanilla draws its own bar for that boss, cancel it for your boss only (`CustomizeGuiOverlayEvent.BossEventProgress`).
- It must read over snow and over a cave: dark line outside, light part inside. Look at it on `snow` and on `cave`.
- Exact numbers only where the player counts (ammo, charges). Otherwise the shape tells.
- Countable amounts (10 mana, 3 charges) get countable parts; flowing ones get a length.

## States and movement
| Moment | Time | What |
|---|---|---|
| open | 4 to 7 ticks | fast in, one texel too far, back. The thing's own movement |
| hover | 1 tick | lifts 1 or 2, lights, turns, looks at you. Sound: one dry, quiet tick of its material |
| press | 3 ticks | 1 down, darker |
| refused | 4 ticks | shakes its head: 2 left, 2 right. No red |
| loss | 1 to 4 ticks | falls at once, the whole thing drops 1 texel, a piece flies off |
| gain | 1 frame a tick | grows back in the way it was lost, or in a new one |
| nearly empty, under a fifth | stays | another pose: last ember, last thread, the eye shuts |
| empty | stays | the thing is still there, dead. Never nothing |
| idle | 6 to 12 frames, 3 to 5 ticks each | only living things move, and only one part of them |

24 frames are enough for a meter of 70 texels. Do not redraw on a clock that the world does not have: count client ticks, stop while the game is paused.

Players can switch things off: config entries for the place and for movement, which set `ArtMeter.still`, `ArtOverlay.still` and `ArtOverlay.off`. Honour `hideGui`.
