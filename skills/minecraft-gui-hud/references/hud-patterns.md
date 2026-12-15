# HUD pattern catalog

Sixteen HUD patterns that look like they belong in Minecraft. Each one has the
same parts: when to use it, where it goes in the vanilla HUD, the sprites to
draw, how its states work, a NeoForge 1.21.1 sketch, and notes for Forge 1.20.1
and Fabric.

The look (palette, frame, ornaments) comes from the chosen style in
`minecraft-art-styles`. These patterns are only about shape, placement and
behaviour. `layout-recipes.md` shows how to apply a style to any of them.

Before adding anything, ask whether vanilla already shows it. An item cooldown
already draws the white sweep (`player.getCooldowns()`). A short message fits in
the action bar. A sound with no HUD element is often enough. The cleanest mod HUD
adds one or two elements, not six.

## Index

| # | Pattern | Typical size | Where |
|---|---|---|---|
| 1 | Icon row (hearts-like, half states, overflow row) | 9x9 per icon, 8px pitch | left or right stack |
| 2 | Segmented gauge (discrete cells) | 7x9 cells, 8px pitch | left or right stack, or beside an ability slot |
| 3 | Tube / vial gauge with drawn glass | 81x9 tube, or 9x22 vial | stack row, or beside the hotbar |
| 4 | Dual bar / XP-slot bar | 182x5, or 182x3 split | XP bar slot |
| 5 | Crosshair-adjacent indicator | 16x4 bar, 16x16 icon | around the crosshair |
| 6 | Ability slots + cooldown + charge pips | 22x22 slot, 3x3 pips | next to the offhand slot |
| 7 | Combo / stack counter in digit sprites | 6x8 digits | right of the crosshair, or above a stack |
| 8 | Radial ability wheel | ring of 22x22 slots, or 4 sectors | screen center, while a key is held |
| 9 | Boss / target bar | 182x5 plus a frame | top center |
| 10 | Status-effect style icons | 24x24 frame, 18x18 icon | top right, with the effect icons |
| 11 | Toasts | 160x32 | top right (vanilla toast stack) |
| 12 | In-world indicators and damage numbers | 9x9 billboard | above entities |
| 13 | Item-tied displays (item bar, decorations, tooltip images) | 13x2 bar, 16x16 overlays | inventory slots, tooltips |
| 14 | Screen-edge vignette overlay | full screen PNG | whole screen, under the HUD |
| 15 | Compass / direction strip | 182x9 window | top center, or the XP slot |
| 16 | Hotbar-attached meter (charge, channel, ammo) | 18x18 | beside the hotbar, like the attack indicator |

## Shared conventions

Mojang names throughout. Sprite paths are GUI sprites (1.20.2+): the file lives
at `assets/<modid>/textures/gui/sprites/<path>.png` and is drawn with
`blitSprite(id("<path>"), ...)`. In Forge 1.20.1 put the same images on one sheet
under `textures/gui/` and use `blit(SHEET, x, y, u, v, w, h, 256, 256)`; the
geometry stays the same.

```java
static ResourceLocation id(String path) {                 // 1.21.x
    return ResourceLocation.fromNamespaceAndPath(MODID, path);
}
// 1.20.x: new ResourceLocation(MODID, path)
```

Registration, once per mod. Each pattern below only shows its render method.

```java
// NeoForge 1.21.1, mod event bus, client only
@SubscribeEvent
static void layers(RegisterGuiLayersEvent e) {
    e.registerAbove(VanillaGuiLayers.FOOD_LEVEL, id("mana"), HudMana::render); // (GuiGraphics, DeltaTracker)
}
```

- **Forge 1.20.1**: `RegisterGuiOverlaysEvent`, `e.registerAbove(VanillaGuiOverlay.FOOD_LEVEL.id(), "mana", (ForgeGui gui, GuiGraphics g, float pt, int sw, int sh) -> ...)`.
  `gui.leftHeight` / `gui.rightHeight` live on `ForgeGui`. Layer order differs: in 1.20.1
  `PLAYER_HEALTH` and the stacks are drawn **before** `EXPERIENCE_BAR`; in NeoForge
  1.21.1 the XP bar comes before the stacks. Anything that must reserve stack space
  has to be registered before the stack it pushes.
- **Fabric 1.20.1-1.21.5**: `HudRenderCallback.EVENT.register((g, tickCounter) -> ...)`
  (1.20.1 passes a `float tickDelta`). It runs after the vanilla HUD and there is no
  `leftHeight`/`rightHeight`, so compute the stack heights yourself (helper below)
  or mixin into `Gui` (`InGameHud` in Yarn). 1.21.6+: `HudElementRegistry.attachElementAfter(VanillaHudElements.FOOD_BAR, id, element)`.

Every render method starts with the same guards:

```java
Minecraft mc = Minecraft.getInstance();
if (mc.options.hideGui || mc.player == null) return;
if (!mc.gameMode.canHurtPlayer()) return;      // survival-type elements: hide in creative/spectator
int tick = mc.player.tickCount;                 // the only clock for HUD animation
```

Animate only with `tick` (integer). No `System.currentTimeMillis()`, no `Mth.sin`
of time, no alpha that breathes. A blink is two sprites swapped every N ticks.

Fabric stack-height helper (mirrors vanilla `Gui#renderPlayerHealth`; verify
against your version's code, the vehicle part especially):

```java
static int leftHeight(Player p) {
    float max = Math.max((float) p.getAttributeValue(Attributes.MAX_HEALTH), Mth.ceil(p.getHealth()));
    int absorb = Mth.ceil(p.getAbsorptionAmount());
    int rows = Mth.ceil((max + absorb) / 2f / 10f);
    int rowH = Math.max(10 - (rows - 2), 3);
    int h = 39 + (rows - 1) * rowH + 10;
    if (p.getArmorValue() > 0) h += 10;
    return h;
}
static int rightHeight(Player p) {
    int h = 39;
    if (p.getVehicle() instanceof LivingEntity v && v.showVehicleHealth()) {
        int hearts = Math.min((int) (v.getMaxHealth() + 0.5f) / 2, 30);
        h += Mth.ceil(hearts / 10f) * 10;           // vehicle hearts replace the food row
    } else h += 10;                                  // food
    if (p.isEyeInFluid(FluidTags.WATER) || p.getAirSupply() < p.getMaxAirSupply()) h += 10;
    return h;
}
```

---

## 1. Icon row (hearts-like) with half states and an overflow row

**Use when** the resource is a pool the player watches all the time (mana, soul,
thirst, sanity) and its max is 10-40 points. Two points per icon, like hearts.

**Where** One row in the right stack (above food, below air) or the left stack
(above armor). Right-aligned on the right side (food fills from the right),
left-aligned on the left side.

**Sprites** (`hud/mana/...`, all 9x9)
| Sprite | What |
|---|---|
| `container` | empty socket drawn behind every icon, like `hud/heart/container` |
| `container_blink` | lighter socket outline, for the loss blink |
| `full`, `half` | filled; `half` is the left half only |
| `full_blink`, `half_blink` | lighter version for the loss and regen blink |
| `bonus_full`, `bonus_half` | overflow points (like absorption hearts), a different hue |
| `locked` | socket that cannot fill (max reduced by a curse), cracked or chained |
| `disabled_full`, `disabled_half` | the resource is suppressed (like frozen hearts) |

**States**
- full / half / empty: per icon `pts = value - i * 2` → `>= 2` full, `== 1` half, else
  only the container.
- loss blink: when value drops, set `blinkUntil = tick + 20`. While
  `blinkUntil > tick && (blinkUntil - tick) / 3 % 2 == 1`, draw `container_blink` and
  draw the *previous* value with the `_blink` sprites under the current value, so the
  lost part flashes. This is exactly what hearts do.
- regen: one icon at a time hops up 2px: `if (regen && i == tick % (icons + 5)) y -= 2;`
- low (<= 20%): each icon shakes 0 or 1 px, re-rolled per tick with a seeded random
  (`random.setSeed(tick * 312871L)`, the hearts seed). Never a sine wobble.
- overflow: points above max go into `bonus_*` icons that continue after icon 10 on
  a second row above. Row height shrinks as rows grow: `rowH = max(10 - (rows - 2), 3)`.
- locked / disabled: swap the sprite set, keep the positions.

**Code (NeoForge 1.21.1)**
```java
static void render(GuiGraphics g, DeltaTracker dt) {
    /* guards */
    ManaView m = ClientMana.view();                    // your synced client copy
    Gui gui = mc.gui;
    int icons = Mth.ceil(m.max() / 2f), bonus = Mth.ceil(m.bonus() / 2f);
    int total = icons + bonus, rows = Mth.ceil(total / 10f);
    int rowH = Math.max(10 - (rows - 2), 3);
    int right = g.guiWidth() / 2 + 91, baseY = g.guiHeight() - gui.rightHeight;
    boolean blink = m.blinkUntil() > tick && (m.blinkUntil() - tick) / 3 % 2 == 1;
    SHAKE.setSeed(tick * 312871L);
    for (int i = total - 1; i >= 0; i--) {
        int x = right - (i % 10) * 8 - 9;
        int y = baseY - (i / 10) * rowH;
        if (m.value() * 5 <= m.max()) y += SHAKE.nextInt(2);
        if (m.regenerating() && i == tick % (icons + 5)) y -= 2;
        if (i >= icons) {                              // overflow icons
            int bp = m.bonus() - (i - icons) * 2;
            g.blitSprite(CONTAINER, x, y, 9, 9);
            g.blitSprite(bp >= 2 ? BONUS_FULL : BONUS_HALF, x, y, 9, 9);
            continue;
        }
        g.blitSprite(blink ? CONTAINER_BLINK : CONTAINER, x, y, 9, 9);
        if (blink) drawPts(g, m.previous() - i * 2, FULL_BLINK, HALF_BLINK, x, y);
        drawPts(g, m.value() - i * 2, FULL, HALF, x, y);
    }
    gui.rightHeight += (rows - 1) * rowH + 10;
}
static void drawPts(GuiGraphics g, int pts, ResourceLocation full, ResourceLocation half, int x, int y) {
    if (pts >= 2) g.blitSprite(full, x, y, 9, 9);
    else if (pts == 1) g.blitSprite(half, x, y, 9, 9);
}
```
`SHAKE` is a `RandomSource.create()` kept in a static field.

**Forge 1.20.1** same math, `gui.rightHeight` from `ForgeGui`, sheet blits.
**Fabric** `baseY = guiHeight - rightHeight(player)` from the helper; your row will
not push the air bubbles up, so place it above air or accept the overlap rule
"only draw when not underwater".

**Tells to avoid** numbers next to the row; a single long bar labelled "MANA";
icons that are recolored hearts.

---

## 2. Segmented gauge (discrete cells)

**Use when** the value is a small whole count: 3-10 charges, rage stacks, heat
levels, combo tiers. No halves.

**Where** A stack row (10 cells x 8px fit the 81px row), or a short 3-5 cell gauge
directly above an ability slot (pattern 6).

**Sprites** (`hud/rage/...`; example grid `examples/grids/segment_cell.grid`)
| Sprite | Size | What |
|---|---|---|
| `cell_full` | 7x9 | filled cell with its own ramp |
| `cell_empty` | 7x9 | sunken socket, same outline |
| `cell_flash` | 7x9 | lighter fill: refill flash and low warning |
| `cell_locked` | 7x9 | capacity not unlocked yet (crossed or chained socket) |
| `cell_disabled` | 7x9 | suppressed |
| `cap_left`, `cap_right` | 3x9 | optional end caps that make it read as one gauge |

**States**
- full/empty per cell; cells past the unlocked capacity draw `cell_locked`.
- slow refill: draw `cell_empty`, then `cell_full` cropped from the bottom
  (`blitSprite(CELL_FULL, 7, 9, 0, 9 - h, x, y + 9 - h, 7, h)`, `h` in whole pixels).
  Both share the outline, so the crop never shows a seam.
- refill: the cell that just filled draws `cell_flash` for 4 ticks.
- low (1 cell left): the last cell swaps `cell_full`/`cell_flash` every 10 ticks:
  `(tick / 10) % 2 == 0`.
- spend: the spent cell draws `cell_flash` for 2 ticks before going empty, so the
  player sees which one went.

**Code (NeoForge 1.21.1)**
```java
int x0 = g.guiWidth() / 2 - 91, y = g.guiHeight() - gui.leftHeight;  // left stack, left-aligned
for (int i = 0; i < maxCells; i++) {
    int x = x0 + i * 8;
    ResourceLocation s;
    if (i >= unlocked) s = CELL_LOCKED;
    else if (i < filled) s = (flashCell == i && flashUntil > tick) || (filled == 1 && (tick / 10) % 2 == 0) ? CELL_FLASH : CELL_FULL;
    else s = CELL_EMPTY;
    g.blitSprite(s, x, y, 7, 9);
    if (i == filled && i < unlocked && partialPx > 0)          // the one refilling
        g.blitSprite(CELL_FULL, 7, 9, 0, 9 - partialPx, x, y + 9 - partialPx, 7, partialPx);
}
gui.leftHeight += 10;
```

**Forge 1.20.1 / Fabric** as pattern 1.

**Tells to avoid** cells as `fill()` rectangles; a continuous bar with tick marks
pretending to be cells; glowing cells.

---

## 3. Tube / vial gauge with drawn glass

**Use when** the resource is a liquid or substance (blood, potion charge, fuel,
corruption). It is the one place where a "bar" is right, because the container is
an object.

**Where**
- Horizontal tube 81x9 as a stack row (best default).
- Vertical vial 9x22 beside the hotbar, outside the offhand slot and outside the
  hotbar attack indicator. Check `mc.player.getMainArm()` (the offhand slot is on the
  opposite side) and `mc.options.attackIndicator().get() == AttackIndicatorStatus.HOTBAR`
  (it sits opposite the offhand) and pick the free side; the bottom of the vial lines
  up with the bottom of the hotbar (`y = guiHeight - 22`).

**Sprites** (`hud/blood_vial/...`, vertical 9x22 shown; horizontal is the same idea)
| Sprite | What |
|---|---|
| `back` | glass outline, dark inside wall, cork or metal cap |
| `liquid` | the liquid with its own 3-4 shades; cropped from the bottom |
| `surface` | 1px lighter line drawn at the liquid top (a 7x1 sprite) |
| `bubble_0..2` | 1-3px bubble frames |
| `front` | mostly transparent: glass highlight streak (1px, 3-5px long, upper left), one reflection pixel, cap shine. Drawn last, over the liquid |
| `liquid_low` | darker liquid set for the low state |
| `back_cracked` | optional, for a disabled/damaged state |

**States**
- level: `h = Mth.floor(interior * ratio)` in whole pixels; liquid cropped from the
  bottom, `surface` drawn at the top row of the liquid when `0 < h < interior`.
- regen: a bubble rises 1px every 3 ticks from the bottom; draw it only while
  below the surface row; frames advance every 4 ticks.
- low: swap to `liquid_low`; bubbles stop.
- full: every 100 ticks, a 3-frame glint (`front_glint_0..2`, 2 ticks each) runs down
  the glass. Optional; skip it if the HUD is busy.
- empty: only `back` and `front`, so the glass still reads as glass.

**Code (NeoForge 1.21.1)**
```java
int inner = 18, innerX = x + 1, innerBottom = y + 20;     // interior of the 9x22 vial
int h = Mth.floor(inner * ratio);
g.blitSprite(BACK, x, y, 9, 22);
if (h > 0) {
    g.blitSprite(low ? LIQUID_LOW : LIQUID, 7, inner, 0, inner - h, innerX, innerBottom - h, 7, h);
    if (h < inner) g.blitSprite(SURFACE, innerX, innerBottom - h, 7, 1);
    if (regen) {
        int by = innerBottom - 2 - (tick / 3) % inner;         // rises 1px per 3 ticks
        if (by > innerBottom - h) g.blitSprite(BUBBLE[(tick / 4) % 3], innerX + 2, by, 3, 3);
    }
}
g.blitSprite(FRONT, x, y, 9, 22);
```

**Notes** The glass is drawn pixels, never `RenderSystem` alpha or a white rectangle
at 30%. Hard alpha only; the "transparency" comes from leaving pixels empty.

---

## 4. Dual bar / XP-slot bar

**Use when** the resource changes fast and only matters in bursts (stamina,
sprint, charge jump, dodge energy), like the horse jump bar.

**Option A: take over the XP slot while active (vanilla's own approach)**
- **Where** exactly over the XP bar: `x = guiWidth/2 - 91`, `y = guiHeight - 29`, 182x5.
- **Sprites** `hud/stamina_bar_background`, `hud/stamina_bar_progress`,
  `hud/stamina_bar_exhausted` (all 182x5, like `hud/jump_bar_*`).
- **States** show while `stamina < max`, and for 40 ticks after it refills, then give
  the slot back to XP. Exhausted (cannot sprint) = `_exhausted` background with no
  progress, like the jump bar cooldown. No fade in/out; it switches.
- **Code**
```java
// game bus: hide XP bar (and the level number) while ours shows
@SubscribeEvent
static void pre(RenderGuiLayerEvent.Pre e) {
    if (StaminaHud.visible() && (e.getName().equals(VanillaGuiLayers.EXPERIENCE_BAR)
            || e.getName().equals(VanillaGuiLayers.EXPERIENCE_LEVEL))) e.setCanceled(true);
}
// layer registered above EXPERIENCE_BAR
static void render(GuiGraphics g, DeltaTracker dt) {
    /* guards */ if (!visible()) return;
    int x = g.guiWidth() / 2 - 91, y = g.guiHeight() - 29;
    if (exhausted) { g.blitSprite(EXHAUSTED, x, y, 182, 5); return; }
    g.blitSprite(BACKGROUND, x, y, 182, 5);
    int w = Mth.floor(182 * ratio);
    if (w > 0) g.blitSprite(PROGRESS, 182, 5, 0, 0, x, y, w, 5);
}
```
  Whether the level number hides with the XP bar differs by version; check
  `Gui#renderExperienceLevel` / `isExperienceBarVisible` in your workspace.

**Option B: a thin split bar above the XP bar, always on**
- **Sprites** `hud/stamina_split_background` and `_progress`, 182x3, made of two 80px
  halves with a 22px transparent gap in the middle (where the XP level number sits).
- **Fill** symmetric from both outer ends toward the center:
  `f = floor(80 * ratio)`; left half `blitSprite(P, 182, 3, 0, 0, x, y, f, 3)`, right half
  `blitSprite(P, 182, 3, 182 - f, 0, x + 182 - f, y, f, 3)`.
- **Where** `y = guiHeight - 33` and reserve the space: `gui.leftHeight += 4; gui.rightHeight += 4;`
  so hearts and food move up 4px. NeoForge: register above `EXPERIENCE_BAR` (runs before
  `PLAYER_HEALTH`). Forge 1.20.1: register **below** `PLAYER_HEALTH`, because the XP bar
  is drawn after the stacks there.
- **Fabric** no height bookkeeping; option B needs a mixin to shift the vanilla rows,
  so prefer option A.

**Tells to avoid** a second full bar stacked on the hotbar; percentages; a bar
that slides in with easing.

---

## 5. Crosshair-adjacent indicator

**Use when** the info matters at the moment of aiming: dash ready, parry window,
lock-on, ammo in the chamber, a mark on the target.

**Where** Vanilla's attack indicator is 16x4 at `(guiWidth/2 - 8, guiHeight/2 + 9)`
and a 16x16 "full" icon at the same x. If
`mc.options.attackIndicator().get() == AttackIndicatorStatus.CROSSHAIR`, do not use that
spot: go above (`guiHeight/2 - 13`) or to the side (`guiWidth/2 + 10`). Keep it
within ~16px of the crosshair, small and quiet.

**Sprites** (`hud/dash/...`)
| Sprite | Size | What |
|---|---|---|
| `indicator_background` | 16x4 | empty bar |
| `indicator_progress` | 16x4 | cropped by width |
| `indicator_ready` | 16x16 or 7x7 | shown instead of the bar when ready |
| `pip_on`, `pip_off` | 3x3 | alternative: a row of charges |

**States** hidden when ready and nothing is happening (vanilla hides the attack
indicator at full strength unless a target is in reach); progress while
recharging; `indicator_ready` for 6 ticks when it becomes ready; locked = not drawn.

**Code (NeoForge 1.21.1)** register above `VanillaGuiLayers.CROSSHAIR`:
```java
if (!mc.options.getCameraType().isFirstPerson() || mc.gui.getDebugOverlay().showDebugScreen()) return;
int cx = g.guiWidth() / 2, cy = g.guiHeight() / 2;
int x = cx - 8, y = cy - 13;                         // above the crosshair
RenderSystem.enableBlend();
RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE_MINUS_DST_COLOR,
        GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR, GlStateManager.SourceFactor.ONE,
        GlStateManager.DestFactor.ZERO);             // same invert blend as the crosshair
if (readyFlashUntil > tick) g.blitSprite(READY, cx - 8, y - 6, 16, 16);
else if (charge < 1f) {
    g.blitSprite(BG, x, y, 16, 4);
    int w = Mth.floor(17 * charge);                  // vanilla uses (int)(f * 17)
    if (w > 0) g.blitSprite(PROGRESS, 16, 4, 0, 0, x, y, Math.min(w, 16), 4);
}
RenderSystem.defaultBlendFunc();
RenderSystem.disableBlend();
```
The invert blend is optional; it keeps the indicator readable on any background
the way the crosshair is. Debug-screen check: `mc.getDebugOverlay().showDebugScreen()`
(1.20.2+; 1.20.1: `mc.options.renderDebug`).

**Tells to avoid** a circle drawn with 64 line segments; a ring that sweeps
smoothly; text like "READY".

---

## 6. Ability slots with cooldown overlay and charge pips

**Use when** the mod has 1-4 active abilities on keys.

**Where** Left of the offhand slot (main arm right), as a mini hotbar on the same
baseline: offhand slot is at `guiWidth/2 - 91 - 29`, so start your strip at
`guiWidth/2 - 91 - 29 - 4 - stripWidth`, `y = guiHeight - 22`. Mirror for a left main
arm. Reserve the offhand position even when the offhand is empty, so the strip
does not jump. At a 320px-wide GUI only 40px remain outside the offhand slot, so
when `x0 < 2` move the strip above the left stack
(`y = guiHeight - gui.leftHeight - 22`, then `leftHeight += 23`) or show fewer slots.

**Sprites** (`hud/ability/...`)
| Sprite | Size | What |
|---|---|---|
| `strip_3` | 62x22 | 3-slot frame like the hotbar (20px pitch + 2), or one `slot` per ability |
| `slot` | 22x22 | single slot frame; 16x16 icon at +3,+3 |
| `slot_ready` | 22x22 | lighter frame, shown 4 ticks when the cooldown ends |
| `slot_selected` | 24x24 | like `hud/hotbar_selection`, for the active stance/ability |
| `slot_disabled` | 22x22 | silenced: frame with chains or a crack, drawn over the icon |
| `<ability>` | 16x16 | icons, one per ability (`minecraft-pixel-art`) |
| `locked` | 16x16 | padlock or blank rune for unlearned |
| `pip_tab` | 22x5 | small tab above the slot that holds the pips |
| `pip_on`, `pip_off` | 3x3 | charges, 4px pitch (example grid `examples/grids/charge_pip.grid`) |

**States**
- cooldown: vanilla's item cooldown is a 50% white overlay (`0x7FFFFFFF`) over the
  bottom part of the 16x16 icon that shrinks downward; copy it so players read it
  instantly:
  `int top = y + Mth.floor(16 * (1 - pct)); g.fill(RenderType.guiOverlay(), x, top, x + 16, top + Mth.ceil(16 * pct), 0x7FFFFFFF);`
  (an overlay on a sprite is the allowed use of `fill`). For a themed version, crop a
  drawn `cooldown_overlay` 16x16 sprite the same way.
- ready: `slot_ready` for 4 ticks plus a quiet sound. No "READY!" text.
- charges: one `pip_on` per stored charge, `pip_off` for the rest, centered on the
  tab; the next charge refilling can blink `pip_on`/`pip_off` every 8 ticks.
- locked: `locked` icon, no pips. Disabled: icon, then `slot_disabled` over it.
  Hand-draw the disabled frame; do not gray the icon with a color multiplier.

**Code (NeoForge 1.21.1)** register above `VanillaGuiLayers.HOTBAR`:
```java
int stripW = 62, x0 = g.guiWidth() / 2 - 91 - 29 - 4 - stripW, y = g.guiHeight() - 22;
g.blitSprite(STRIP_3, x0, y, stripW, 22);
for (int i = 0; i < 3; i++) {
    Ability a = ClientAbilities.slot(i);
    int sx = x0 + 3 + i * 20, sy = y + 3;                  // icon origin, hotbar math
    g.blitSprite(a == null ? LOCKED : a.icon(), sx, sy, 16, 16);
    if (a == null) continue;
    float pct = a.cooldownPct();
    if (pct > 0) { int top = sy + Mth.floor(16 * (1 - pct));
        g.fill(RenderType.guiOverlay(), sx, top, sx + 16, top + Mth.ceil(16 * pct), 0x7FFFFFFF); }
    if (a.disabled()) g.blitSprite(SLOT_DISABLED, sx - 3, sy - 3, 22, 22);
    if (a.maxCharges() > 1) {
        int tabX = sx - 3, tabY = y - 5;
        g.blitSprite(PIP_TAB, tabX, tabY, 22, 5);
        int px = tabX + (22 - (a.maxCharges() * 4 - 1)) / 2;
        for (int c = 0; c < a.maxCharges(); c++)
            g.blitSprite(c < a.charges() ? PIP_ON : PIP_OFF, px + c * 4, tabY + 1, 3, 3);
    }
}
```
`RenderType.guiOverlay()` exists in 1.20.x-1.21.1; if missing, plain `g.fill(...)` works.

**Fabric** same math in `HudRenderCallback`. **Forge 1.20.1** register above
`VanillaGuiOverlay.HOTBAR`.

**Tells to avoid** a vertical column of ability boxes in a screen corner; seconds
as text; a radial sweep drawn with triangles; one accent color for every ability.

---

## 7. Combo / stack counter in drawn digits

**Use when** the number itself is the feature (combo hits, stacks of a buff,
streak). For everything else, no number.

**Where** Combat combos: right of the crosshair, `(guiWidth/2 + 10, guiHeight/2 - 4)`.
Stacks of a resource: at the end of its stack row. Never top-left.

**Sprites** (`hud/combo/...`)
| Sprite | Size | What |
|---|---|---|
| `digit_0` .. `digit_9` | 6x8 | 5x7 glyph + 1px dark outline on the right/bottom; their own 2-3 shades |
| `x` | 5x8 | the multiplier mark |
| `big_0` .. `big_9` | 7x9 | one size up, only for the 2-tick "pop" |
| `tier2_*`, `tier3_*` | 6x8 | recolored by hand for 10+ and 25+ (stepped colors, not a hue lerp) |
| `faded_*` | 6x8 | gray set for the 10 ticks after the combo ends |

**States** increment: draw `big_*` 1px higher for 2 ticks. Tier: switch the set at
thresholds. End: `faded_*` for 10 ticks, then gone. No alpha fade, no scale tween.

**Code**
```java
static void number(GuiGraphics g, int value, int x, int y, ResourceLocation[] set, int w, int h) {
    String s = Integer.toString(value);
    for (int i = 0; i < s.length(); i++) g.blitSprite(set[s.charAt(i) - '0'], x + i * (w + 1), y, w, h);
}
// ...
boolean pop = popUntil > tick;
g.blitSprite(X_MARK, x, y, 5, 8);
number(g, combo, x + 6, pop ? y - 1 : y, pop ? BIG : setFor(combo), pop ? 7 : 6, pop ? 9 : 8);
```
**Simpler alternative** for small numbers: the vanilla font, white with shadow, like
item counts. Use digit sprites when the counter is a signature element.

**Tells to avoid** "COMBO x12!!" in a big scaled font; rainbow color cycling;
numbers that zoom.

---

## 8. Radial ability wheel

**Use when** the player picks one of 4-8 options often (spells, stances, tools)
and a hotbar does not fit.

**Where** Screen center, only while a key is held. It is a `Screen` that does not
pause and draws no blur, so the world stays visible.

**Layouts**
- **Ring of slots (default, most Minecraft-like).** 6-8 slot frames (22x22) on a
  circle, a 16x16 hub in the middle showing the hovered icon or name. Positions come
  from a hand-tuned integer table, not runtime `cos/sin`:
  8 slots at radius 40: `(0,-40) (28,-28) (40,0) (28,28) (0,40) (-28,28) (-40,0) (-28,-28)`.
- **Four sectors.** A 64x64 wheel cut on the diagonals, one sprite per sector, each lit
  from the top-left (example `examples/grids/wheel_sector_top.grid`). Do not rotate one
  sector sprite to make the others: the bevel would light from the wrong side, and
  non-90° rotation breaks the pixel grid. 8 wedges in pixel art look ragged; use the ring.

**Sprites** `wheel/slot`, `wheel/slot_selected`, `wheel/slot_locked`, `wheel/hub`
(16x16 or 24x24), icons 16x16; or `wheel/sector_{top,right,bottom,left}` and
`_selected` variants (64x24 / 24x64).

**States** hovered = `_selected` sprite (white outline like a highlighted vanilla
button); locked = `slot_locked` and not selectable; on cooldown = the pattern 6
overlay on the icon; dead zone (cursor near center) = nothing selected, release
does nothing.

**Code (NeoForge 1.21.1)**
```java
public class AbilityWheelScreen extends Screen {
    static final int[][] POS = {{0,-40},{28,-28},{40,0},{28,28},{0,40},{-28,28},{-40,0},{-28,-28}};
    private final KeyMapping key; private int hovered = -1;
    AbilityWheelScreen(KeyMapping key) { super(Component.translatable("screen.mymod.wheel")); this.key = key; }

    @Override public boolean isPauseScreen() { return false; }
    @Override public void renderBackground(GuiGraphics g, int mx, int my, float pt) { } // no blur, no dim

    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        int cx = width / 2, cy = height / 2;
        hovered = sectorAt(mx - cx, my - cy);
        for (int i = 0; i < POS.length; i++) {
            int x = cx + POS[i][0] - 11, y = cy + POS[i][1] - 11;
            g.blitSprite(i == hovered ? SLOT_SELECTED : SLOT, x, y, 22, 22);
            g.blitSprite(ICONS[i], x + 3, y + 3, 16, 16);
        }
        if (hovered >= 0) g.drawCenteredString(font, NAMES[hovered], cx, cy + 56, 0xFFFFFF);
    }
    static int sectorAt(int dx, int dy) {
        if (dx * dx + dy * dy < 14 * 14) return -1;                  // dead zone
        double a = Math.toDegrees(Math.atan2(dx, -dy));               // 0 = up, clockwise
        return Math.floorMod((int) Math.round(a / 45.0), 8);
    }
    @Override public boolean keyReleased(int keyCode, int scanCode, int mods) {
        if (key.matches(keyCode, scanCode)) { choose(hovered); onClose(); return true; }
        return super.keyReleased(keyCode, scanCode, mods);
    }
}
// open: ClientTickEvent.Post -> while (WHEEL.consumeClick()) if (mc.screen == null) mc.setScreen(new AbilityWheelScreen(WHEEL));
```
- If the key is bound to a mouse button, handle `mouseReleased` too.
- Send the choice to the server with a payload; never trust the client for cooldowns.
- The player cannot move while a screen is open. If that is a problem, use the
  **spectator-menu alternative**: while the key is held, draw a small hotbar-like strip
  above the hotbar and let the scroll wheel move the selection (NeoForge
  `InputEvent.MouseScrollingEvent`, cancel it while the key is down).
- **Forge 1.20.1**: `renderBackground(GuiGraphics)` takes one argument; just do not call it.
  **Fabric**: same Screen; key with `KeyBindingHelper.registerKeyBinding`.

**Tells to avoid** a translucent black disc with neon wedges; a selection
highlight that glows or pulses; the wheel scaling up on open.

---

## 9. Boss / target bar

**Use when** a fight has one big enemy (boss bar) or the player benefits from
seeing the current target's health (target bar).

**Boss bar: use vanilla `BossEvent` first.** It handles networking, stacking with
other boss bars, and the fog/music flags. Pick a color and notch overlay; that alone
looks right.
```java
// in the boss entity (server side), like WitherBoss
private final ServerBossEvent bossEvent = new ServerBossEvent(getDisplayName(),
        BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.NOTCHED_10);
@Override public void startSeenByPlayer(ServerPlayer p) { super.startSeenByPlayer(p); bossEvent.addPlayer(p); }
@Override public void stopSeenByPlayer(ServerPlayer p) { super.stopSeenByPlayer(p); bossEvent.removePlayer(p); }
@Override protected void customServerAiStep() { super.customServerAiStep(); bossEvent.setProgress(getHealth() / getMaxHealth()); }
```

**Custom look** for a signature boss: keep the 182x5 progress so it aligns with other
boss bars, add a frame around it.
- **Sprites** `boss_bar/<boss>_frame` (e.g. 192x11, drawn at x-5, y-3, end caps with the
  boss's motif), `<boss>_background`, `<boss>_progress` (182x5), `<boss>_progress_hit`
  (lighter, 3 ticks after damage), `<boss>_phase` marker (3x7) drawn at phase thresholds.
- **NeoForge 1.21.1** (game bus): `CustomizeGuiOverlayEvent.BossEventProgress` fires per
  bar. Identify yours by the name's translation key, cancel, draw at `getX()/getY()`,
  and raise the spacing with `setIncrement(...)` to make room for the frame.
  When canceled, vanilla skips the name too, so draw it (centered, white, shadow).
```java
@SubscribeEvent
static void boss(CustomizeGuiOverlayEvent.BossEventProgress e) {
    if (!(e.getBossEvent().getName().getContents() instanceof TranslatableContents tc)
            || !tc.getKey().equals("entity.mymod.ash_king")) return;
    e.setCanceled(true);
    GuiGraphics g = e.getGuiGraphics(); int x = e.getX(), y = e.getY();
    g.blitSprite(FRAME, x - 5, y - 3, 192, 11);
    g.blitSprite(BACKGROUND, x, y, 182, 5);
    int w = Mth.floor(182 * e.getBossEvent().getProgress());
    if (w > 0) g.blitSprite(hitFlash() ? PROGRESS_HIT : PROGRESS, 182, 5, 0, 0, x, y, w, 5);
    g.drawCenteredString(Minecraft.getInstance().font, e.getBossEvent().getName(), g.guiWidth() / 2, y - 9, 0xFFFFFF);
    e.setIncrement(e.getIncrement() + 4);
}
```
  Accessors checked for NeoForge 1.21.1 (`getX`, `getY`, `getIncrement`, `setIncrement`,
  `getGuiGraphics`, `getBossEvent`). Forge 1.20.1 has the same event.
- **Fabric** no event: mixin into `BossHealthOverlay` (`BossBarHud` in Yarn) around the
  private bar-drawing method (1.21.1: `drawBar`, Yarn `renderBossBar`).

**Target bar** (any hostile mob, not bosses): small, top center, only while it
matters.
- **Sprites** `hud/target_frame` 101x11 (nine-slice so it can fit a name), `target_bg` and
  `target_progress` 91x3.
- **Where** top center, below any boss bars (`y = 2`, or after the last boss bar if you
  track them from the event above).
- **States** show while `mc.crosshairPickEntity` is a `LivingEntity` within ~16 blocks, and
  for 60 ticks after you hit something; then hide (no fade). Damage = `_hit` progress
  sprite for 3 ticks.

**Tells to avoid** a floating red/green bar over every mob; HP numbers "142/300";
boss bar text in a custom font.

---

## 10. Status-effect style icons

**Use when** a timed state applies to the player (marked, blessed, cursed, stance).

**First choice: make it a real `MobEffect`.** Then vanilla draws it on the HUD and in
the inventory, handles the timer, the blink, beacon/ambient frames, and milk. Only the
icon is yours: `assets/<modid>/textures/mob_effect/<effect_id>.png`, 18x18, drawn in the
effect's own colors.

**Custom state that cannot be a MobEffect** (client-only data, a stance with no timer):
copy the vanilla layout.
- **Where** top right: vanilla draws beneficial effects at `y = 1` and harmful ones at
  `y = 26`, right to left at a 25px pitch from `x = guiWidth - 25`. Put yours in the
  matching row after the vanilla ones (count the player's visible effects).
- **Sprites** frame: reuse vanilla `minecraft:hud/effect_background` (24x24) and
  `hud/effect_background_ambient`, or draw your own 24x24 in the chosen style; icons 18x18
  at +3,+3.
- **States** last 200 ticks: blink by skipping the icon every other 5 ticks
  (`remaining > 200 || (remaining / 5) % 2 == 0`). Vanilla fades the icon alpha here;
  an on/off blink reads the same and stays on-style.
```java
int beneficial = (int) mc.player.getActiveEffects().stream()
        .filter(e -> e.showIcon() && e.getEffect().value().isBeneficial()).count();
int x = g.guiWidth() - 25 * (beneficial + 1), y = 1;
g.blitSprite(EFFECT_BG, x, y, 24, 24);
if (remaining > 200 || (remaining / 5) % 2 == 0) g.blitSprite(STANCE_ICON, x + 3, y + 3, 18, 18);
```
`getEffect().value()` is 1.20.5+ (`Holder<MobEffect>`); 1.20.1 is `getEffect().isBeneficial()`.

- Custom drawing for a real effect: NeoForge 1.21.1 `IClientMobEffectExtensions`
  registered in `RegisterClientExtensionsEvent` (`renderGuiIcon`, `isVisibleInGui`);
  Forge 1.20.1 overrides `MobEffect#initializeClient`.

**Tells to avoid** a list of effect names with timers in a corner box; effect icons
that are vanilla icons tinted.

---

## 11. Toasts

**Use when** something worth celebrating once happens: an ability learned, a
discovery, a quest done. Not for "mana full", "cooldown ready", or each level.

**Where** The vanilla toast stack, top right. Never your own slide-in panel.

**Sprites** `toast/<kind>` 160x32, nine-slice if the width varies (border ~4); 16x16 icon
at (8, 8). Vanilla backgrounds: `minecraft:toast/advancement`, `toast/recipe`,
`toast/system`, `toast/tutorial` (reuse one if it fits your style).

**Code (NeoForge / vanilla 1.21.1)**
```java
public record AbilityToast(ItemStack icon, Component title, Component name) implements Toast {
    static final ResourceLocation BG = id("toast/ability");
    @Override public Visibility render(GuiGraphics g, ToastComponent tc, long timeSinceVisible) {
        g.blitSprite(BG, 0, 0, width(), height());
        g.renderFakeItem(icon, 8, 8);
        Font font = tc.getMinecraft().font;
        g.drawString(font, title, 30, 7, 0xFFFFFF00, false);   // yellow title, like advancements
        g.drawString(font, name, 30, 18, 0xFFFFFFFF, false);
        return timeSinceVisible >= 5000L * tc.getNotificationDisplayTimeMultiplier() ? Visibility.HIDE : Visibility.SHOW;
    }
}
// Minecraft.getInstance().getToasts().addToast(new AbilityToast(...));
```
- Text colors depend on the background: advancement toast (dark) uses yellow title and
  white text; recipe toast (light) uses dark purple `0xFF500050` and black. Match yours.
- The in/out sounds come from `Visibility`. Return a `getToken()` to merge repeats.
- **Forge 1.20.1** same interface, background from `textures/gui/toasts.png` via `blit`.
- **1.21.2+**: `ToastManager`, separate `update(ToastManager, long)` and `render(GuiGraphics, Font, long)`.

**Tells to avoid** custom sliding panels; toast spam; emoji or "✦" in the title.

---

## 12. In-world indicators and damage numbers

**Use when** something about a specific entity matters: quest giver, marked target,
ally status, "can be tamed".

**Where** Above the entity's head, at name-tag height, as a camera-facing quad.

**Sprites** standalone textures (not the GUI atlas) such as
`assets/<modid>/textures/misc/marker_alert.png`, 9x9 or 8x8, 2-4 frames as separate files
or a vertical strip you index yourself.

**Scale** Use the name tag's scale (`0.025` blocks per pixel) so icon pixels match
name-tag font pixels. A 9x9 icon is then 0.225 blocks wide.

**States** a 2-frame bob (icon moves 1px up for 10 ticks, down for 10 ticks) or a
2-frame sprite swap. Hide beyond ~32 blocks and when the entity is invisible. No
through-wall rendering unless it is the point (and then say so).

**Code (NeoForge 1.21.1, game bus)**
```java
@SubscribeEvent
static void after(RenderLivingEvent.Post<?, ?> e) {
    LivingEntity ent = e.getEntity();
    if (!Markers.has(ent)) return;
    PoseStack ps = e.getPoseStack();
    ps.pushPose();
    ps.translate(0, ent.getBbHeight() + 0.6, 0);
    ps.mulPose(Minecraft.getInstance().getEntityRenderDispatcher().cameraOrientation());
    ps.scale(0.025f, -0.025f, 0.025f);
    int bob = (ent.tickCount / 10) % 2;                      // whole-pixel bob
    VertexConsumer vc = e.getMultiBufferSource().getBuffer(RenderType.entityCutoutNoCull(MARKER));
    Matrix4f m = ps.last().pose();
    float x0 = -4.5f, x1 = 4.5f, y0 = -9 - bob, y1 = 0 - bob;
    quad(vc, m, ps.last(), x0, y0, x1, y1, LightTexture.FULL_BRIGHT);
    ps.popPose();
}
static void quad(VertexConsumer vc, Matrix4f m, PoseStack.Pose pose, float x0, float y0, float x1, float y1, int light) {
    vc.addVertex(m, x0, y1, 0).setColor(-1).setUv(0, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0, 0, 1);
    vc.addVertex(m, x1, y1, 0).setColor(-1).setUv(1, 1).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0, 0, 1);
    vc.addVertex(m, x1, y0, 0).setColor(-1).setUv(1, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0, 0, 1);
    vc.addVertex(m, x0, y0, 0).setColor(-1).setUv(0, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0, 0, 1);
}
```
1.21.1 `VertexConsumer` uses `addVertex/setColor/setUv/setOverlay/setLight/setNormal`; 1.20.1
uses `vertex(...).color(...).uv(...).overlayCoords(...).uv2(light).normal(...).endVertex()`.
Check the winding if the quad is invisible (`NoCull` hides the problem). Fabric:
`LivingEntityFeatureRendererRegistrationCallback` or a `WorldRenderEvents.AFTER_ENTITIES`
hook with the same quad.

**Damage numbers, if you must** (most good mods skip them):
- Prefer vanilla feedback: the red hurt tint, the hurt sound, and
  `ParticleTypes.DAMAGE_INDICATOR` (vanilla's dark heart particles on big hits).
- If numbers are a design goal: draw them with the vanilla font in-world like a name tag
  (`font.drawInBatch` with the same pose), integers only, merge hits from the same tick,
  max ~4 alive at once, rise 1px per tick for ~12 ticks, then disappear (no fade, no
  scale). Crits: a separate hand-drawn digit set or `ChatFormatting.YELLOW`, not a size
  tween. Give players an option to turn them off.

**Tells to avoid** floating health bars over every mob; huge bouncy numbers in
rainbow colors; markers that spin in 3D.

---

## 13. Item-tied displays

### a. Item bar (like durability)
**Use when** an item has its own charge, fuel or ammo. Free, vanilla placement,
shows in every slot.
```java
@Override public boolean isBarVisible(ItemStack s) { return charge(s) < MAX; }
@Override public int getBarWidth(ItemStack s) { return Math.round(13f * charge(s) / MAX); }   // 0..13
@Override public int getBarColor(ItemStack s) { return charge(s) * 4 < MAX ? 0xD0402A : 0x3FA9F5; }
```
Vanilla durability lerps hue green→red; for a custom resource pick 1-3 fixed colors
from the item's own ramp and step between them.

### b. Item decorations (overlays on the slot)
**Use when** a small badge belongs on the item: charges, a mode letter, a lock.
- **Sprites** 3x3 pips, 5x5 badges, 16x16 overlays (`item_overlay/...`).
- **NeoForge 1.21.1** (mod bus): `RegisterItemDecorationsEvent`, `e.register(ModItems.WAND.get(), decorator)`
  where the decorator is `(GuiGraphics g, Font font, ItemStack stack, int x, int y) -> { ...; return false; }`.
  Push the pose and `translate(0, 0, 200)` so the badge sits above the item model, like
  the count text. Forge 1.20.1 has the same event. Fabric: mixin into
  `GuiGraphics#renderItemDecorations` (`DrawContext#drawItemInSlot` in Yarn).
  Check the boolean's meaning in `IItemDecorator`'s javadoc.

### c. Custom tooltip components
**Use when** a tooltip needs a picture: mana cost as orbs, contents of a pouch, a
mini recipe. Replaces "Mana Cost: 12" lines.
```java
public record ManaCost(int orbs) implements TooltipComponent {}            // common side
public record ClientManaCost(int orbs) implements ClientTooltipComponent {   // client side
    @Override public int getHeight() { return 10; }
    @Override public int getWidth(Font font) { return orbs * 8 + 1; }
    @Override public void renderImage(Font font, int x, int y, GuiGraphics g) {
        for (int i = 0; i < orbs; i++) g.blitSprite(MANA_FULL, x + i * 8, y, 9, 9);
    }
}
// Item: @Override public Optional<TooltipComponent> getTooltipImage(ItemStack s) { return Optional.of(new ManaCost(cost(s))); }
// NeoForge/Forge (mod bus): RegisterClientTooltipComponentFactoriesEvent -> e.register(ManaCost.class, t -> new ClientManaCost(t.orbs()));
// Fabric: TooltipComponentCallback.EVENT.register(d -> d instanceof ManaCost m ? new ClientManaCost(m.orbs()) : null);
```
For items you do not own, NeoForge `RenderTooltipEvent.GatherComponents` lets you add
`Either.right(component)`. 1.21.2+: `getHeight(Font)` (1.21.1: `getHeight()`).

**Tells to avoid** stat walls in the tooltip; colored text pretending to be a bar
(`§a||||||§7||||`).

---

## 14. Screen-edge vignette overlay

**Use when** a state should be felt, not read: freezing, corruption, low sanity,
rage, underwater-like pressure. Vanilla does this for the pumpkin, powder snow and
the portal.

**Where** Full screen, under the HUD: register above `VanillaGuiLayers.CAMERA_OVERLAYS`.

**Sprites** standalone textures in `textures/misc/` (not GUI sprites), drawn stretched
to the screen like vanilla's `powder_snow_outline.png` and `pumpkinblur.png`: a
256x256 (or 128x128) image with a hand-drawn border (frost crystals, cracks, veins)
and a fully transparent middle. Draw 3-4 versions with growing coverage
(`frost_edge_1..4`) instead of one image faded in.

**States** stepped levels, picked from the gameplay value: 0 = off, 1..4 = image N.
Change level at most once every ~10 ticks so it does not flicker. If you must use
alpha, quantize it to 4 steps; vanilla's own powder snow fade is smooth, but stepped
reads better next to pixel art.

**Code (NeoForge 1.21.1)**
```java
static void render(GuiGraphics g, DeltaTracker dt) {
    int level = FrostClient.level();                       // 0..4, already stepped
    if (level == 0 || mc.options.hideGui) return;
    RenderSystem.enableBlend();
    g.blit(FROST[level - 1], 0, 0, -90, 0f, 0f, g.guiWidth(), g.guiHeight(), g.guiWidth(), g.guiHeight());
    RenderSystem.disableBlend();
}
```
This is the same call vanilla's private `Gui#renderTextureOverlay` uses in 1.21.1
(1.21.2+ adds a render-type argument). Forge 1.20.1:
`RenderSystem.setShaderTexture` is not needed with `GuiGraphics.blit`; same call.
Fabric: draw it first in `HudRenderCallback` (it then sits above the vanilla HUD; to
go under it, mixin before the private `Gui#renderCameraOverlays`, 1.21.1).

**Tells to avoid** post-processing shaders, chromatic aberration, a red
`fillGradient` from the edges, a vignette that pulses with a sine.

---

## 15. Compass / direction strip

**Use when** navigation is part of the mod (waypoints, quest targets, a structure
finder). Vanilla 1.21.6+ has the locator bar in the XP slot; this is the classic
alternative.

**Where** Either top center (`y = 2`, below boss bars if any), 182 wide to match the
hotbar width, or in the XP slot as an option-A dual bar (pattern 4) while a compass
item is held.

**Sprites**
| Sprite | Size | What |
|---|---|---|
| `compass/frame` | 186x13 | nine-slice frame with end caps |
| `compass/strip` | 360x9 (or 720x9) | ticks every 15°, longer ticks at 45°, drawn letters N E S W as pixels; tiles horizontally |
| `compass/marker_<kind>` | 7x7 | waypoint, quest, death point |
| `compass/marker_<kind>_up`, `_down` | 7x7 | target well above/below you |
| `compass/center` | 3x3 | the fixed center notch |

**States** markers clamp to the frame edge when out of view (draw the `_edge` sprite
there); a marker within 3 blocks swaps to a "here" sprite; nothing animates except
the strip scrolling.

**Code (NeoForge 1.21.1)**
```java
int w = 182, x = g.guiWidth() / 2 - w / 2, y = 4;
float yaw = Mth.wrapDegrees(mc.player.getYRot());                // -180..180, 0 = south, +90 = west
// strip art: x=0 north, 90 east, 180 south, 270 west (strip x = yaw + 180)
int pxPerDeg = 1;                                                 // strip is 360 px wide
int u = Math.floorMod(Mth.floor(yaw * pxPerDeg) + 180 - w / 2, 360);
g.blitSprite(FRAME, x - 2, y - 2, w + 4, 13);
int first = Math.min(w, 360 - u);                                 // draw in two pieces to wrap
g.blitSprite(STRIP, 360, 9, u, 0, x, y, first, 9);
if (first < w) g.blitSprite(STRIP, 360, 9, 0, 0, x + first, y, w - first, 9);
for (Waypoint wp : Waypoints.visible()) {
    float rel = Mth.wrapDegrees(wp.yawFrom(mc.player) - yaw);     // degrees from view center
    int mx = Mth.clamp(x + w / 2 + Mth.floor(rel * pxPerDeg) - 3, x, x + w - 7);
    g.blitSprite(wp.sprite(), mx, y + 1, 7, 7);
}
g.blitSprite(CENTER, x + w / 2 - 1, y - 1, 3, 3);
```
The strip moves in whole pixels (floor), which is correct; do not interpolate with
`partialTick` into fractions. Put the strip letters in the art, not `drawString`, so
they scroll with it. If you place it at the top, check for boss bars: NeoForge's
`CustomizeGuiOverlayEvent.BossEventProgress` lets you record the last bar's `y` per frame.

**Tells to avoid** a translucent black band with white text "N 247° NE"; markers that
fade by distance with alpha; a smoothly sliding strip with sub-pixel motion.

---

## 16. Hotbar-attached meter (charge, channel, ammo)

**Use when** an action charges while held (a spell, a heavy swing, a throw) or an
item has a clip/ammo state that only matters while it is in hand.

**Where** Beside the hotbar, in the slot vanilla uses for the hotbar attack
indicator (`guiWidth/2 + 91 + 6` or `guiWidth/2 - 91 - 22`, `y = guiHeight - 20`), on
whichever side is free, or under the crosshair (pattern 5).

**Sprites** `hud/charge/background` 18x18, `hud/charge/progress` 18x18 (cropped from the
bottom, like `hud/hotbar_attack_indicator_progress`), `hud/charge/stage_1..3` 18x18 for
discrete stages, `hud/charge/overcharge` 18x18.

**States** charge in stages (25/50/100%) rather than a smooth fill when the mechanic
has stages; play a short click at each stage. Overcharge: alternate `stage_3` and
`overcharge` every 4 ticks. Released: hide immediately.

**Code (NeoForge 1.21.1)**
```java
int x = g.guiWidth() / 2 + 91 + 6, y = g.guiHeight() - 20;     // right of the hotbar
g.blitSprite(CHARGE_BG, x, y, 18, 18);
int h = Math.min(18, (int) (charge * 19f));                     // vanilla's own math, clamped
if (h > 0) g.blitSprite(CHARGE_PROGRESS, 18, 18, 0, 18 - h, x, y + 18 - h, 18, h);
```

**Tells to avoid** a growing circle around the crosshair; a bar that changes color
by hue lerp; screen shake while charging.
