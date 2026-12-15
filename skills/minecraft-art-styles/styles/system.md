# System  (id: `system`)

The leveling-system "status window" from LitRPG and anime: crisp thin lines, bright corner
brackets, a cool blue-white glass panel. The one style where a dark panel is expected, so it
has to be drawn, not filled. For status screens, quests, notifications, skills and stats.

## Fits
- Solo-Leveling-style systems, LitRPG stat screens, skill trees, quest and notification popups.
- "Player is a game character" mods: level up toasts, daily quests, penalty zones.
- Any HUD that should feel like an overlay from outside the world (but still pixel art).
- Does NOT fit: in-world machines and blocks (use `tech` for those; this is a window, not a device).
- Does NOT fit: fantasy magic books or runes (use `arcane`).

## Palette
Everything lives in one navy-to-white ramp with a small hue shift: darks lean indigo, lights
lean cyan-white. Values carry the design, not saturation.

| Ramp | Colors | Used for |
|---|---|---|
| Glass | `#0b1226 #121d3a #17264a #22386a` | outline, face, scanline, grid dot / shadow-side inner line |
| Line | `#2f5596 #4f86d0 #8cc4f5 #e3f4ff` | inner line, main line, bracket inner, bracket |
| Accent | `#ffd25e` (amber) | warnings, rewards, "!" only. Never on the frame |

Text on system panels: values `0xE3F4FF`, labels `0x8CC4F5`, both without shadow (the face is
already dark). Warnings `0xFFD25E`. Left-align stats in two columns on an 8 px grid.

## Frame construction (panels, slots, buttons)
- Outline `#0b1226` all around so the window reads on any background.
- Main line 1 px: `#4f86d0` on the top and left (lit), `#2f5596` on the bottom and right. This
  2-tone line is the difference between "drawn window" and "AI neon border". One 2 px `#8cc4f5`
  glint per 16 px on the top line, nothing else.
- 1 px dark gap, then a dotted inner line (every other pixel) in `#2f5596` (top/left) or
  `#22386a` (bottom/right).
- Corners: chamfered (45-degree cut, 2 px), with a 2 px thick L-bracket 6 px long on each arm:
  outer row/column `#e3f4ff`, inner `#8cc4f5`. All four corners get brackets.
- Face: two tones, never flat. `#121d3a` with a `#17264a` scanline every 4th row and a
  `#22386a` grid dot every 8 px on the scanlines. Both repeat inside 16 px, so it tiles.
- Nine-slice border: 8 on every side. 1.20.2+: `{"gui":{"scaling":{"type":"nine_slice","width":32,"height":32,"border":8}}}`.
  Draw it opaque. If you want see-through glass, set the alpha on the sprite render on purpose
  (one fixed value like 0xE0), never a fill with alpha.
- Slots: 18x18 thin frame with 3 px corner brackets and a scanline well. Ready frame: brackets
  turn white and the line brightens (sprite swap).
- Title bars: draw the title inside the frame, left-aligned after a 3 px bracket, with a short
  line segment to the right (`#2f5596`), not a centered title floating in empty space.

## Gauges and HUD language
- Default: a 48x7 segmented gauge with `[` `]` bracket ends: 10 segments of 3 px with 1 px gaps,
  so it reads as a count. Full segment: `#8cc4f5` top, `#4f86d0` body, `#2f5596` foot.
  Empty segment: `#22386a` top, `#17264a` body.
- Icon row alternative: 9x9 faceted diamonds; empty = dim socket of the same shape.
- Notifications slide in by whole pixels over 3-4 frames (or just appear), stay, then vanish.
  No eased slide, no fade pulse. Play `ui.toast.in` on appear.
- Stat increase: a 2-frame chevron sprite next to the number, then the new value.

## Icon language
- Geometric glyphs: hexagons, diamonds, chevrons, brackets, simple pictograms (sword, shield,
  heart) drawn with 1-2 px lines. Symmetric is fine here.
- Outline `#0b1226`, lines `#4f86d0`/`#2f5596`, the glyph itself `#e3f4ff`/`#8cc4f5`.
- 4-7 colors per icon. Depth comes from a dimmer second copy (trail) of the glyph, not glow.

## Particle and effect language
- Data fragments (8x8, 4 frames: a bit → bracketed cell → brackets fly apart → corner dots).
- Hex shards on cast, square "pixels" that rise when something is absorbed, a 2-frame white
  outline flash on a selected entity (drawn as a sprite overlay, not a shader).
- Motion: snap. Particles jump whole pixels and disappear; nothing drifts or fades smoothly.
  Full-bright.
- Sounds: `block.note_block.chime` and `block.note_block.bell` (pitch 1.5-2.0) for
  notifications, `block.note_block.pling` for quest done, `block.note_block.bit` for menu ticks,
  `ui.button.click`, `ui.toast.in` / `ui.toast.out`, `ui.toast.challenge_complete` for level-ups,
  `entity.player.levelup` sparingly.

## Words
- Terse system voice in brackets and colons, like a log. Short nouns, no adjectives.
- Good: "[Quest] Daily Training", "Skill: Dash", "Level 12 → 13".
- Bad: "✦ LEGENDARY SKILL UNLOCKED: Shadow Monarch's Ultimate Domain ✦", "Congratulations, hero!!".

## Do / Don't
- Do: draw brackets, chamfers and a 2-tone line; that is the whole look.
- Do: give the face a pattern (scanline + grid) so it never reads as a flat fill.
- Do: keep everything on a pixel grid at GUI scale, including text positions.
- Don't: `fill(0x80000000)` + `0xFF00FFFF` 1 px border + cyan fill bar (the textbook AI panel).
- Don't: glow, bloom, blurred drop shadows, sine-pulsing borders, typewriter text at 1 char/tick.
- Don't: spam chat with "[SYSTEM]" messages; use a toast or a HUD window.

## Assets in `assets/system/`
- `panel.grid` 32x32 window: brackets, chamfers, 2-tone line, scanline face (border 8).
- `bar.grid` 48x7 segmented gauge, empty/full. `resource_icon.grid` 9x9 diamond, full/half/empty.
- `slot.grid` 18x18 normal/ready. `ability_icon.grid` 16x16 hexagon with double chevron.
- `particle.grid` 8x8 data fragment, 4 frames.
(rendered previews in `assets/system/png/`, see gallery)
