# Status icons and effect strips

## First choice: make it a real MobEffect
If a buff or debuff lasts a while and applies to the player (or mobs), register a
`MobEffect`. Vanilla then draws everything the player already knows: the 18x18
icon in the top-right HUD frame (beneficial row on top, harmful row below), the
inventory list with name and time, and the expiry flicker. You only draw the icon:

- `assets/<modid>/textures/mob_effect/<effect_name>.png`, 18x18.
- Drawn like vanilla effect icons: a clear silhouette in 4-8 colors, own-ramp
  outline, light from the top-left. Not a recolored vanilla icon.
- `MobEffectCategory` decides the row and frame (BENEFICIAL / HARMFUL / NEUTRAL).
- Hide the icon or particles with the vanilla flags (`showIcon`, `visible`,
  `ambient` on the `MobEffectInstance`) instead of custom rendering.

The fade near expiry is vanilla's own (it is the one place vanilla uses a smooth
alpha flicker). You get it for free; do not imitate it elsewhere.

## When it can't be a MobEffect
Mod states that are not effects: "in combat", "stance: defensive", "soul linked",
"overheating", a mode toggle.

**AI mistakes**
- Text lines in a corner ("Stance: Defensive", "[COMBAT]").
- A row of colored squares with letters in them.
- Every state shown all the time, including the normal one.

**Hand-made**
- A **status strip**: 9x9 or 18x18 icons in a row on an 10px or 25px pitch.
  Place it next to the vanilla effect icons (to their left, same rows) for
  effect-like states, or beside the ability slots for combat states. Never over
  the effects or toasts (both top-right).
- Show only the **non-default** states. "Not in combat" shows nothing.
- Each icon has its own silhouette; color alone is not enough.
- Ending soon: swap the icon to a dim frame every 10 ticks for the last 3 s
  (frame swap, not alpha math).
- Mode toggles: one icon that swaps between drawn states (a shield up / shield
  down sprite), plus a sound on the switch. A tooltip-like name can appear in
  the action bar *once* on change (`displayClientMessage(..., true)`), not every tick.

## Status on another entity
See `in-world-indicators.md` ("state icon"). A frozen mob gets a small ice icon
above it, not a chat line and not an entry in the player's HUD.
