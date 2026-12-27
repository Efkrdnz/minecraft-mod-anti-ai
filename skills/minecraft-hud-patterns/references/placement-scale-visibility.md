# Placement, GUI scale, pixel grid, and when to show or hide

Coordinates are in scaled GUI pixels (`g.guiWidth()`, `g.guiHeight()`; Forge
1.20.1 passes `screenWidth`, `screenHeight`). `sw`, `sh` below. Numbers are the
vanilla 1.20.1 / 1.21.1 layout; read `Gui` in your workspace if exact pixels matter.

## 1. The vanilla HUD map

| Element | Where (x, y) | Size |
|---|---|---|
| Hotbar | `sw/2 - 91`, `sh - 22` | 182x22 |
| Offhand slot (main hand right) | `sw/2 - 91 - 29`, `sh - 23` (mirrored to `sw/2 + 91` for left-handed) | 29x24 |
| Attack indicator, hotbar mode | `sw/2 + 91 + 6`, `sh - 20` (other side if left-handed) | 18x18 |
| XP bar / jump bar | `sw/2 - 91`, `sh - 29` | 182x5 |
| XP level number | centered, about `sh - 35` | text |
| Health row (left stack start) | `sw/2 - 91`, `sh - 39` | 10 x 9x9 |
| Food row (right stack start) | right edge `sw/2 + 91`, `sh - 39` | 10 x 9x9 |
| Armor | one row above the health rows | 10 x 9x9 |
| Air bubbles / mount health | rows above food | 10 x 9x9 |
| Selected item name | centered, `sh - 59` (`+14` without survival bars) | text, ~1.5 s |
| Action bar message | centered, `sh - 68` | text |
| Title / subtitle | screen center | big text |
| Boss bars | top center, from `y = 12`, `+19` each | 182x5 + name |
| Effect icons | top right, 25 px pitch, beneficial row then harmful row | 24x24 frames |
| Toasts | top right | 160x32 |
| Chat | bottom left, above the hotbar | |
| Subtitles | bottom right | |
| Scoreboard sidebar | right edge, vertical middle | |
| Crosshair + attack indicator | center, 15x15 + 16x4 under it | |

**Free, good places for mod HUD**
1. The left or right stack, one more row (use the height bookkeeping).
2. Beside the hotbar: left of the offhand slot, right of the attack indicator spot.
3. Just above the XP bar, if nothing else sits there at your width (thin bar, 5px).
4. Under/beside the crosshair, small and only while relevant.
5. Top center under the boss bars, for world events only.

**Bad places**: screen corners (except debug-like info), the center of the
screen for anything persistent, over the item name or action bar row, the top-right
corner (effects + toasts).

## 2. Stacking with vanilla rows

- **Forge 1.20.1**: `ForgeGui gui` has public `leftHeight` and `rightHeight`
  (both start at 39 each frame). Draw at `sh - gui.rightHeight`, then
  `gui.rightHeight += 10`. Register *above* the vanilla element you follow
  (`VanillaGuiOverlay.FOOD_LEVEL`, `AIR_LEVEL`, `PLAYER_HEALTH`, `ARMOR_LEVEL`).
- **NeoForge 1.21.1**: same fields on `Minecraft.getInstance().gui`
  (`gui.leftHeight`, `gui.rightHeight`), layers in `VanillaGuiLayers`.
- **Fabric 1.21.1**: no bookkeeping. Compute it:
  ```java
  // right stack: food at sh-39; air row shows when underwater or air not full
  boolean air = p.isEyeInFluid(FluidTags.WATER) || p.getAirSupply() < p.getMaxAirSupply();
  int rightY = sh - 49 - (air ? 10 : 0);
  // left stack: health rows (with absorption) then armor
  int rows = Mth.ceil((p.getMaxHealth() + p.getAbsorptionAmount()) / 2f / 10f);
  int rowH = Math.max(10 - (rows - 2), 3);
  int leftY = sh - 39 - (rows - 1) * rowH - 10 - (p.getArmorValue() > 0 ? 10 : 0);
  ```
  Riding a living mount replaces food with mount health (more rows); either skip
  the right stack while riding or read the vehicle's max health the same way.
  For exact results with other HUD mods, mixin into `Gui` (Yarn `InGameHud`)
  status-bar rendering instead.
- Your row is part of the stack: draw *after* the element below it and reserve the
  height even when your row is temporarily hidden only if hiding would make other
  rows jump. Jumping rows look broken; pick one behavior and keep it.

## 3. GUI scale and the pixel grid

- Everything is drawn in scaled pixels; at GUI scale 3 one sprite pixel is 3 screen
  pixels. Use `int` positions only. `sw / 2` already floors; anchor to it.
- **Never `pose().scale()` by a non-integer.** If a sprite must be bigger, draw a
  bigger sprite. Integer scale (x2) is allowed for one special element, and then
  pixels are 2x2 — make sure the player can see that it is intentional.
- **No `partialTick` in HUD positions.** Interpolating a slide-in by partial ticks
  puts sprites between pixels and they shimmer. Move in whole pixels per tick.
- Text: `drawString` at integer positions. Do not scale text down to fit; shorten it.
- **Small screens**: vanilla lowers the GUI scale until the scaled screen is at least
  320x240, so an 854x480 window never goes past scale 2 (427x240), and 1080p at scale 4
  is 480x270. Design for 320x240. The hotbar is 182 wide, which leaves 69 px on each
  side at that size; the stacks reach up to ~60px. Move or drop optional side elements
  when they do not fit there.
- **Auto scale** picks the biggest scale that fits; it changes when the window
  resizes. Test by dragging the window smaller.
- **Odd widths**: `guiWidth` can be odd. A symmetric element should be centered with
  the same `sw / 2` the hotbar uses, so it lines up with the hotbar at every width.

## 4. When to show and hide

| Situation | Do |
|---|---|
| F1 (`options.hideGui`) | hide everything |
| Spectator | hide survival resources and ability slots |
| Creative | hide survival resources (Forge 1.20.1 `gui.shouldDrawSurvivalElements()`, NeoForge 1.21.1 `mc.gameMode.canHurtPlayer()`, Fabric Yarn `client.interactionManager.hasStatusBars()`); ability slots may stay if abilities work in creative |
| Third person | hide crosshair-side indicators (no crosshair there) |
| Full and idle for 40-80 ticks | hide the resource (like air); show again the tick it changes |
| Never used yet (player has no ability unlocked) | show nothing; no empty slots |
| A screen is open | HUD stays behind it like vanilla; wheels and crosshair helpers hide |
| Debug screen (F3) | normal elements may stay; do not add your own debug text there unless it is debug info |

- **Appear and disappear in one frame** (or a 2-frame drawn in/out). No fades or
  slides on persistent HUD.
- **Linger after change**: a resource that just changed stays 40-60 ticks, so
  the player sees the result of their action.
- **Config**: offer a "position" option (left stack / right stack / by the hotbar)
  and an "always show" toggle. Players with other HUD mods will need it.

## 5. Colors and readability
- No box behind it. Readability comes from the sprite's own dark edge (a dark
  shade of its ramp) and its light face. Test on snow, sand, the Nether and a
  dark cave.
- Respect `options.screenEffectScale` for anything that covers the screen
  (vignettes, tints): multiply its strength, and turn it off at 0.
