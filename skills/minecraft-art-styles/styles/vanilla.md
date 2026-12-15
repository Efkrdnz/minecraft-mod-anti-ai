# Vanilla-faithful  (id: `vanilla`)

Looks like Mojang shipped it: inventory-gray beveled panels, sunken slots, heart-style icon rows. The safe default for any mod that adds one feature to an otherwise vanilla game.

## Fits
- Utility and QoL mods, small content add-ons, anything a player should not notice as "a mod UI".
- Mods with screens that sit next to the player inventory (machines, storage, crafting).
- A first pass when no theme was asked for; restyle later.
- Does NOT fit: mods whose whole identity is a theme (a magic school, a horror pack); they look unfinished in plain gray.
- Does NOT fit: large HUDs with many resources, where gray-on-gray stops reading.

## Palette
Neutral grays are vanilla's own; only the resource gets a colored, hue-shifted ramp.

| Ramp | Colors | Used for |
|---|---|---|
| Frame | `#000000 #555555 #c6c6c6 #ffffff` | outermost outline (black is allowed here only), shadow, face, highlight |
| Slot | `#373737 #8b8b8b #ffffff` | sunken top-left edge, slot face, bottom-right edge |
| Mana (accent) | `#16195a #1b2a6b #2b4fb8 #3f7fe0 #74b4ff #d2ecff` | orb, bar fill. Darks lean violet-navy, lights lean cyan-white |

Text: container labels `0x404040`, no shadow. HUD numbers white `0xFFFFFF` with shadow. Disabled `0xA0A0A0`.

## Frame construction (panels, slots, buttons)
- Outline: 1 px `#000000`, solid, corners rounded by 2 px (two transparent pixels on row 0, one on row 1).
- Bevel: 2 px `#ffffff` along top and left, 2 px `#555555` along bottom and right. Where they meet (top-right, bottom-left) one `#c6c6c6` pixel makes the diagonal. One extra highlight pixel at the inner top-left corner, one extra shadow pixel at the inner bottom-right.
- Corner ornament: none. Edges: plain, so they tile at any length.
- Face: flat `#c6c6c6`. Vanilla faces are flat; do not add noise to "make it interesting".
- Nine-slice border: 8 on every side. 1.20.2+: `{"gui":{"scaling":{"type":"nine_slice","width":32,"height":32,"border":8}}}`; 1.20.1: `blitNineSliced` with 8.
- Slots: 18x18 sunken (dark top-left, white bottom-right, `#8b8b8b` face), on an 18 px pitch, rows starting at x=8.
- Buttons: use the vanilla button sprites. Never redraw them.
- Tabs and scroll bars: vanilla sprites; a custom tab gets the same 2 px bevel and black outline.

## Gauges and HUD language
- Default: an icon row of 9x9 mana orbs spaced 8 px, 10 per row, in the right stack above hunger (respect `rightHeight`). A 48x7 or 182x5 bar near the XP bar also works.
- Bar: sunken trough with notches every 8 px; fill is a sprite with a light top row, base rows, a navy bottom row and one highlight pixel at the start of each segment. Crop by whole pixels.
- Full / half / empty orbs work like hearts (half = left half lit).
- Low: the last orb swaps to a "shake" offset of 1 px every few ticks, like low hearts. Regen: a white-flash sprite variant for 2 ticks per orb. No sine alpha.
- Cooldown: vanilla white sweep over the item, or the ability slot face darkening in 4 sprite steps.
- Numbers, if shown at all, sit right of the bar in white with shadow, like the XP level.

## Icon language
- 16x16, diagonal for tools and weapons (tip top-right, handle bottom-left), like vanilla items.
- Outline = darkest shade of each material (dark steel `#23262f` for steel, dark brown for the grip).
- Highlight on the upper-left edge of each shape, 1-2 px of near-white. 6-10 colors per icon.
- Readable silhouette at 1x; no glow halo around the icon.
- Status icons (9x9, 18x18 effect icons) follow the hearts: dark outline shade, base, light, one highlight pixel.

## Particle and effect language
- Small sprite particles, 8x8, 3-4 frames: a dot that becomes a plus, then four flecks, then one. Like vanilla crit/enchant sparks.
- Mostly 2-4 particles per event, not rings. Lifetime 6-10 ticks; full-bright only for magic.
- Sounds (vanilla events): `entity.experience_orb.pickup` (pitch 1.2-1.6) for gain, `entity.player.attack.sweep` (0.9-1.1) for swings, `block.amethyst_block.chime` (1.0-1.4) for mana ready, `ui.button.click` for UI, `entity.player.levelup` only for real milestones.
- Pair with vanilla particles where one already fits (crit for hits, enchant glyphs near tables) instead of inventing a near-copy.

## Words
- Plain nouns, sentence case, as vanilla: "Mana", "Lunge", "Iron Lunge Charm".
- Good: "Lunge", "Mana Orb", "Second Wind".
- Bad (AI-ish): "Ethereal Surge of the Ancients", "✦ Mana Overdrive ✦".

## Do / Don't
- Do: copy vanilla's bevel exactly, and reuse vanilla sprites (buttons, scroll bar, slot highlight) instead of redrawing them.
- Do: put new HUD rows in the vanilla stacks, not in a corner box.
- Do: keep the accent color for the resource only.
- Don't: a dark translucent box with a blue border and a flat blue fill (the AI panel).
- Don't: gradients on the gray face, rounded corners bigger than 2 px, drop shadows.
- Don't: text like "Mana: 87/100" on the HUD; the orbs already say it.

## Assets in `assets/vanilla/`
`panel.grid` (gray container, nine-slice 8), `bar.grid` (notched trough / blue fill), `resource_icon.grid` (mana orb full/half/empty), `slot.grid` (sunken / raised "ready"), `ability_icon.grid` (Lunge: short iron sword with lapis pommel), `particle.grid` (mana mote).
(rendered previews in `assets/vanilla/png/`, see gallery)
