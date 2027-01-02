# Skill trees and ability menus (RPG and anime mods)

A skill tree is a screen that players show to others: design it with `minecraft-gui-art`. This page holds the
plain, advancement-like window and what is true for every tree: states, wording, data, unlocking on the server.

## What the AI version looks like
- A full-screen translucent black overlay with a title bar ("SKILL TREE" in gold
  bold caps), a grid of rounded dark cards, each with a colored left stripe, an
  emoji or Unicode icon, the skill name, three lines of description, a "Cost: 3
  SP" pill and a big "UNLOCK" button.
- Links drawn as thick colored lines with a glow, nodes pulsing with `sin()`.
- Locked nodes show "🔒 LOCKED" in red.
- A level-up message in chat: `§6§l[SKILLS] §r§aYou unlocked Shadow Step!`.

## What hand-made screens do

### Layout
- **A drawn frame**, like the advancements window (vanilla: a 252x140 window
  with a 9px-ish border, inner area tiled with a 16x16 background block). Reuse
  that shape in the mod's style: draw the frame as a nine-slice, the inside as a
  16x16 tile.
- **Pan by dragging** inside the frame, like advancements. No zoom on pixel art
  (if you must, only whole-number steps 1x/2x).
- **Nodes on a grid** with spacing that fits the frame (vanilla advancements use
  roughly 28px between columns). Branches read left to right or bottom to top.
- **Tabs** for trees (classes, elements, techniques) as drawn tab sprites along
  the frame edge, like advancement tabs, each with the mod item that stands for
  that tree.

### Nodes
- A **drawn frame** per node with a 16x16 icon inside; state by sprite swap:
  locked (sunken, dark), available (raised), unlocked (raised, colored). Ready to
  use: `../minecraft-gui-hud/examples/grids/skill_node.grid` (22x22, 3 frames).
- Node shape can follow the advancement frames: square for normal skills, rounded
  for major ones, spiky for ultimates.
- Icons: drawn 16x16 ability icons (see `minecraft-ability-vfx` and
  `minecraft-pixel-art`), not item renders of random vanilla items, not Unicode.
- **Locked nodes still show their icon**, darkened, so the player can plan.
  Nodes two or more steps away may be hidden entirely, like hidden advancements.

### Links
- 1-3 px lines between nodes, like the advancement screen: a white or light
  line with a dark outline (vanilla draws these with plain `fill` calls; that is
  one place where `fill` is the vanilla way). Lit color for unlocked paths, gray
  for locked.
- Right angles or straight lines only. No curves, no glow, no moving dashes.

### Text
- **No text on the tree itself** except maybe the tree name on the frame title
  at (8, 6) in `0x404040`, like a container.
- Node info in a **vanilla tooltip** on hover: name (one accent color), one gray
  line on what it does, one gray line for cost or requirement. Same
  length rules as item tooltips.
- Skill points: a small number next to a drawn point icon in a corner of the
  frame, not "Skill Points: 3/10".
- Unlock with a click on an available node; confirm with a sound
  (`UI_BUTTON_CLICK`, or a drawn-out "learn" sound) and the sprite swap. For
  expensive or permanent picks, a second click or a small drawn confirm button.
  No chat message.

### Ability menus and loadouts
- Equipping abilities to slots: show the slots as drawn 18x18 or 22x22 frames,
  drag icons between them like items. Reuse vanilla slot behavior where possible
  (`AbstractContainerScreen` with fake slots) so it feels like an inventory.
- Radial / wheel menus: see `minecraft-gui-hud` (drawn sectors, no math-drawn arcs).

## Anime and franchise mods

Some sources have a UI look that is part of the identity: a blue translucent
"system window" with stat lines, a technique scroll, a character sheet. When the
user wants that look, keep it, but **draw it as pixel art**:
- The window is a nine-slice sprite: drawn border, a face with 2-3 flat shades,
  the translucency (if any) baked into one alpha value of the face pixels, not
  a `fill(0x88000000)` with a glowing `renderOutline`.
- The "screen flicker" on open is 2-3 sprite frames, not alpha easing.
- Text uses the vanilla font in white with shadow or the source's color, short
  lines. If the source uses a special alphabet, make a bitmap font for it.
- Stat lines use the source's own terms, spelled the way the fandom spells them
  (see `minecraft-content-voice`). Numbers only where the source shows numbers.
- Use the source's own notification wording sparingly and through the action
  bar or a drawn toast, not chat.

## Checklist
- [ ] Frame and background are drawn sprites; inner background is a 16x16 tile.
- [ ] Nodes are drawn frames with 3 states by sprite swap; icons are drawn 16x16.
- [ ] Links are straight 1-3px lines; no glow, no animation.
- [ ] All node text lives in tooltips with tooltip length rules.
- [ ] No chat messages on unlock; sound + sprite swap only.
- [ ] Pan and any zoom keep whole pixels.
