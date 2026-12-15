# Cozy  (id: `cozy`)

Soft and sweet: a quilted pink cloth border with a cream running stitch, mint buttons holding
the rounded corners, cream paper inside. For cute, farming-sim, cooking and pet mods.

## Fits
- Farming, cooking, baking, tea and café mods; recipe books and kitchen screens.
- Pets, plushies, animal care, decorating and furniture mods.
- Happiness / mood / friendship meters, gift menus, villager relationships.
- Does NOT fit: anything combat-heavy or grim (the softness undercuts it).
- Does NOT fit: vanilla-faithful packs (use `vanilla`), rustic woodworking (use `rustic`).

## Palette
Pastels with a warm brown outline. Shadows lean pink-violet, lights lean cream-yellow.
Keep saturation medium: pastel is light, not grey.

| Ramp | Colors | Used for |
|---|---|---|
| Cloth | `#b5576f #e88aa0 #f7b8c6` | cloth shadow, cloth, lit cloth |
| Paper | `#e4c9a2 #f3dfc0 #fff4e6` | paper shadow, paper face, stitch thread / highlight |
| Mint | `#4f9478 #7fc4a0` | buttons, button holes, mugs, "ready" stitches |
| Butter | `#e6b955 #ffe08a` | cookies, ready rim, warm highlights |
| Outline | `#6b3f3a` (cocoa) | every outline; never black, never grey |
| Food extras | `#9a6a4e #4a2a22` | baked edges, cocoa, chocolate chips |

Text on cozy panels: label `0x6B3F3A` (cocoa), no shadow, on the cream face. Values in
`0xB5576F`. White text only on the pink cloth, with shadow.

## Frame construction (panels, slots, buttons)
- Outline `#6b3f3a`, solid. Rounded corners made with cut pixels: steps of 3, 2, 1 on the
  outside (transparent), following the curve with the outline.
- The frame is a 5 px cloth roll: `#f7b8c6` lit row, `#e88aa0`, stitch row, `#e88aa0`,
  `#b5576f` shadow row; inner outline; 1 px `#e4c9a2` shadow on the paper (top/left).
- Running stitch in the middle row: 2 px `#fff4e6` dash, 2 px gap, repeating every 4 px, so
  every edge length tiles. On vertical edges the dashes run vertically.
- Corners: a 5x5 round mint button (outline cocoa, `#fff4e6` highlight top-left, two `#4f9478`
  holes) sewn over each corner; the stitch line stops at the button.
- Face: cream paper `#f3dfc0` with sparse 2x2 polka dots in `#f7b8c6` (two per 16x16 tile,
  offset diagonally). Gingham (2 px `#e4c9a2` stripes every 8 px) is the other good option.
- Nine-slice border: 8 on every side. 1.20.2+: `{"gui":{"scaling":{"type":"nine_slice","width":32,"height":32,"border":8}}}`.
- Slots: 18x18 rounded pink cushion (cut 2-1 corners) with a stitched ring inside the well.
  Ready frame: the cushion turns butter-yellow and the stitches mint.
- Buttons: same cloth with a stitched edge, 1 px darker when pressed (sprite swap).

## Gauges and HUD language
- Default: a 48x7 rounded pill, cocoa outline. Full = strawberry-milk pink with a dashed
  cream shine along the top row (2 on, 4 off). Empty = a soft cream groove, lit at the bottom.
- Icon row alternative: 9x9 cookies (or hearts, if the mod has no vanilla hearts nearby);
  half = left half of the cookie, empty = a pale plate.
- Low happiness: swap icons to a sprite with a small frown or crumbs; never shake or flash red.
- Place it as a small row near the hotbar or inside the screen; cozy HUDs are small and quiet.

## Icon language
- Round, chunky, friendly shapes: mugs, cookies, hearts, sprouts, paws, bows. No sharp points.
- Outline cocoa `#6b3f3a` everywhere, 1 px, continuous. Highlight `#fff4e6` 1-2 px top-left.
- 6-9 colors per icon. A small pink heart or a curl of steam is the signature detail.

## Particle and effect language
- Heart pops (8x8, 4 frames: little heart → full heart → splits in two → last sparkles).
- Sparkles, flower petals that flutter (4 frames, alternating tilt), steam curls over food,
  crumbs that bounce once.
- Motion: gentle; hearts rise slowly (0.02 blocks/tick) and pop, petals sway down. Not
  full-bright; cute effects sit in the world's light.
- Sounds: `block.wool.place` (cloth UI clicks), `entity.item.pickup` (pitch 1.2-1.6),
  `entity.chicken.egg`, `block.note_block.flute` and `block.note_block.chime` (pitch 1.0-1.5),
  `entity.cat.purr`, `entity.generic.eat`, `block.cake.add_candle`, `block.composter.fill`,
  `block.sweet_berry_bush.pick_berries`, `entity.allay.item_given` (1.19+).

## Words
- Homely, small, specific: food, crafts, pets. Warmth comes from the thing, not adjectives.
- Good: "Cocoa Mug", "Honey Biscuit", "Sewing Kit".
- Bad: "✿ Super Kawaii Magical Sparkle Cookie ✿", "Ultimate Adorable Friendship Power".

## Do / Don't
- Do: draw materials (cloth, stitches, buttons, paper) instead of plain pastel boxes.
- Do: round corners with cut pixels and keep the cocoa outline continuous.
- Do: keep a value range: pastel faces still need a dark outline and a mid shadow.
- Don't: a flat pastel rectangle with a 1 px pink border and a pink fill (the AI cute panel).
- Don't: rounded corners from `fill()` circles or anti-aliased shapes; no soft drop shadows.
- Don't: rainbow everything; two pastels plus cream and cocoa is the whole palette.

## Assets in `assets/cozy/`
- `panel.grid` 32x32 quilted cloth frame, stitches, button corners, polka paper (border 8).
- `bar.grid` 48x7 pink pill gauge, empty/full. `resource_icon.grid` 9x9 cookie, full/half/empty.
- `slot.grid` 18x18 normal/ready. `ability_icon.grid` 16x16 mug of cocoa.
- `particle.grid` 8x8 heart pop, 4 frames.
(rendered previews in `assets/cozy/png/`, see gallery)
