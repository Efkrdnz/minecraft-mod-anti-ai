# Container screens per art style

The geometry never changes between styles: 18px slot pitch, inventory at (8, 84),
title at (8, 6), empty sprite + cropped full sprite. Only the **materials** change.
Exact palettes for each style live in `minecraft-art-styles` (load it); the hex
codes below are the ones used by this skill's example grids and are a starting
point, not a rule.

Rules for every style:
- Light from the top-left. Panel raised, slots sunken, buttons raised, pressed sunken.
- Outline = darkest shade of the style's own material; `#000000` only for vanilla.
- The panel face must stay calm: items, counts and labels are drawn over it. Texture
  the frame more than the face.
- The accent color goes on 1-3% of the pixels (rivets, runes, gauge fill), not on
  the frame.
- Player inventory slots use the style's slot too. A themed panel with vanilla gray
  slots looks unfinished; a themed panel with neon slots looks AI-made.
- Label color must read on the face without a shadow. Test it.

---

## 1. Vanilla-faithful
Fits: tech-lite and utility mods, addons to vanilla blocks, anything that should
feel built-in.
- Panel `#C6C6C6` face, 2px white light, 2px `#555555` shadow, `#000000` outline
  with 1px cut corners (`vanilla_panel.grid`).
- Slots `#8B8B8B`, `#373737` top/left, white bottom/right (`slots.grid` frame 0).
- Arrow: gray empty, white full. Flame: gray empty, warm ramp lit.
- Gauges: gray frame, colored fill; tanks with dark tick marks.
- Labels `#404040`.
- AI version to avoid: "vanilla but dark mode", vanilla layout with a black panel;
  a gray panel with a flat 1px dark border and no bevel.

## 2. Rustic wood-and-iron
Fits: farming, cooking, brewing, medieval workshops, presses, mills, kilns.
- Panel: planks (4px boards, staggered joints, a few grain strokes), dark-brown
  outline, 1px light/dark wood bevel, forged iron brackets on the corners with one
  rivet each (`rustic_panel.grid`).
- Slots carved into the wood: dark-brown rim, deep shadow top/left, light wood
  bottom/right (`slots.grid` frame 1).
- Progress: a carved groove (arrow shape) that fills with iron, juice or flour
  (`progress_arrow.grid` frames 2/3). Fuel: coal that glows through 3 sprites.
- Tank: window carved into wood with iron tick marks (`fluid_tank.grid` 2/3), or a
  barrel with hoops.
- Buttons: small wooden blocks with an iron plate when pressed; levers as toggles.
- Labels `#3F2A14` on the planks, or a parchment strip sprite behind the title.
- AI version: brown flat panel with an orange border; "wood" made of noise; a
  wood texture scaled up 4x so planks are 16px tall next to 16px items.

## 3. Arcane / runic
Fits: magic, enchanting, alchemy, rune altars, ritual crafting.
- Panel: cut stone bricks 8x4 in cool, desaturated purple-gray; mortar in the
  darkest stone shade; one carved rune per corner, each a different glyph, with a
  1px cut shadow and one bright pixel (`arcane_panel.grid`).
- Slots: cut stone sockets with a dark rim (`slots.grid` frame 3). An "infusion"
  slot can get a 26x26 frame with four rune notches.
- Progress: a chain of 4-6 small rune glyphs that light one at a time (sprite
  swap per glyph, 2 frames each), or an arrow made of a rune line.
- Mana/essence: a crystal vial (tank shape) filling bottom-up with a 3-step violet
  ramp, or pips like `side_config.grid` in the style's colors.
- Labels `#D8CCE8`, no shadow, on the dark face.
- AI version: black panel, glowing purple border, a sine-pulsing purple fill,
  floating `✦` symbols, text in a "magic" TTF font.

## 4. Tech / industrial
Fits: machines, power, automation, factories, ores and processing.
- Panel: steel plate, near-black blue outline, 1px light top-left, 1px shadow
  bottom-right, an engraved seam 4px in, round bolts in the corners; the center
  tile is plain (`tech_panel.grid`).
- Slots: steel sockets (`slots.grid` frame 2); output slot 26x26 steel
  (`big_slot.grid` frame 1). Upgrade slots in a column on the right edge
  (x = 152), or on a side panel.
- Progress: arrow, or a conveyor/piston strip with 2-3 running frames.
- Energy: segmented cell gauge (`energy_gauge.grid`), snapped to cells. Fluids:
  tank with ticks. Heat: a vertical thermometer with a bulb, 3-step red ramp.
- Side config on a slide-out tab (`side_config.grid`). Redstone toggle with a
  redstone torch item icon.
- Labels `#404040` on the mid-gray steel.
- AI version: dark navy panel, cyan neon border, hexagon pattern, "SYSTEM ONLINE"
  text, hazard stripes on every edge, a red→green energy gradient.

## 5. Nature / organic
Fits: druid/plant magic, bees, gardens, living machines, seed/sapling processing.
- Panel: pale living-wood face with sparse vertical grain, a 3px bark rim with
  furrows every 8px, small leaf clusters on the corners (`nature_panel.grid`).
- Slots: bark sockets with a moss-green lit edge (`slots.grid` frame 4), or
  woven-basket frames.
- Progress: a vine growing along a path, revealed by cropping along the path, with
  a leaf frame at the tip; or a seed that sprouts in 4 frames.
- Resource: a sap bulb or a dewdrop vial. Growth stages as pips.
- Labels `#3B2A14`.
- AI version: green gradient panel, bright lime border, leaves made of `fill()`
  ovals, everything the same green.

## 6. Dark / eldritch
Fits: void, corruption, necromancy, blood magic, end/deep dark themed machines.
- Panel: dark cool slate with a few hand-drawn cracks per 16px tile (each crack has
  a lit lip above it), dull bevel, bone knuckles in the corners, one corner hiding a
  single sickly-green pixel (`eldritch_panel.grid`). Not flat black.
- Slots: void sockets with a bone-colored lit edge (`slots.grid` frame 5).
- Progress: a crack that spreads, an eye that opens over 4 frames, a vein that
  fills. Resource: an ichor vial with a dark red or sculk-teal ramp.
- Labels `#B8AE96` (bone), no shadow. Item counts stay readable because the face
  is dark gray, not black; check with a stack of 64 in every slot.
- AI version: pure black panel, blood-red neon border, dripping gradient, a
  shaking/pulsing screen, Zalgo text in labels.

---

## Mixing styles
- One style per mod, or one per tier (wood machines → iron → steel). Tiers keep
  the same layout so upgrading a machine feels like the same machine.
- Vanilla blocks your mod adds menus to (a new chest size, a backpack) stay
  vanilla-faithful even in a styled mod.
- Item tooltips and buttons keep vanilla text colors in every style.
