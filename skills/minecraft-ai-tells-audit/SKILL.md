---
name: minecraft-ai-tells-audit
description: "Review pass for a Minecraft mod: before calling a feature done, to polish it or make it look less AI, or when inheriting one. Finds AI-look patterns in code, textures and text, and fixes them."
---

# Audit: does this mod look AI-made?

Run this at the end of every visual or text feature, and on request for a whole mod.

## Steps

1. **Scan code and lang files**
   `python scripts/find_tells.py <project-root>`
   Every hit is a lead. Open it and decide using `checklist.md`.
2. **Scan textures**
   `python ../minecraft-pixel-art/scripts/texture_lint.py <project-root>/src/main/resources/assets/<modid>/textures`
   (The script belongs to the `minecraft-pixel-art` skill, in the folder next to this one.)
3. **Look at it.** If the game can be run (`./gradlew runClient`), take screenshots
   of the feature at GUI scale 2 and 4, in day and night. If not, render previews
   of the textures enlarged with nearest-neighbor. Compare side by side with a
   vanilla element of the same kind (hearts, XP bar, furnace screen, sweep
   particle). Ask: would this look out of place next to vanilla?
4. **Walk the checklist** (`checklist.md`) and mark each item pass / fix / waived
   by the user.
5. **Fix** with the matching skill: `minecraft-gui-art`, `minecraft-ability-vfx`,
   `minecraft-shader-vfx` (smooth or symmetric shaders), `minecraft-client-vfx` (effect code),
   `minecraft-pixel-art`, `minecraft-content-voice`.
6. **Report** to the user in a short list: what you changed, what is still a
   placeholder that a human should draw, what you left on purpose and why.

## Scoring (optional, for whole-mod reviews)
Count fails in `checklist.md`:
- 0-2: reads as hand-made.
- 3-6: some AI tells; fix the visible ones first (HUD, main ability, main item).
- 7+: looks AI-made; plan a pass per area, starting with the HUD and the
  signature ability, since players see those first.

## Don't
- Don't "fix" things the user asked for on purpose (a modern UI theme, a smooth
  shader they want). Mention it once, leave it.
- Don't replace one generic look with another generic look. The fix for a cyan
  neon panel is not a purple neon panel.

## See also

- `minecraft-self-test`: whether it works. It plays the mod in the real game and gives you pictures of every item, mob and effect to look at.
- Each finding points to the skill that fixes it. For HUD, screens, books, effects, feel, sound, textures, mobs, armor and world generation, also check `minecraft-gui-art`, `minecraft-overlay-art`, `minecraft-hud-patterns`, `minecraft-container-screens`, `minecraft-books-tooltips`, `minecraft-vfx-style-kits`, `minecraft-game-feel`, `minecraft-sound-design`, `minecraft-item-block-textures`, `minecraft-entity-design`, `minecraft-armor-wearables` and `minecraft-worldgen-structures`; most of them end with their own "tells" list.
- `minecraft-art-styles`: check that every asset follows the one style the mod chose.
- The fault tables in `minecraft-terms-textures`, `minecraft-terms-vfx` and the other `minecraft-terms-` skills give each finding its proper name.
