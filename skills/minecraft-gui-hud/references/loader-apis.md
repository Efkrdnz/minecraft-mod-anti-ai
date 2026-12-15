# GUI sprites, nine-slice and HUD registration by loader and version

Names below are Mojang mappings (Forge, NeoForge, and Fabric with `officialMojangMappings()`).
Yarn names (default Fabric) are given where they differ. GUI rendering changed a lot
between 1.20 and 1.21.x; **check the exact signature in your workspace** (go to
definition on `GuiGraphics`) before relying on these. When in doubt, read how the
vanilla `Gui` / `AbstractContainerScreen` of that version does it and copy that.

## 1. Textures: atlas sheet vs GUI sprites

### 1.20.1 and older: sheets
- Put a sheet at `assets/<modid>/textures/gui/<name>.png` (256x256 is the default
  assumed size; pass the real size when it differs).
- Draw a region: `guiGraphics.blit(TEX, x, y, u, v, width, height)` (assumes 256x256)
  or `blit(TEX, x, y, u, v, width, height, texWidth, texHeight)`.
- Nine-slice (1.20.1 and older; removed in 1.20.2, use sprite `.mcmeta` instead):
  `guiGraphics.blitNineSliced(TEX, x, y, width, height, sliceSize, uWidth, vHeight, uOffset, vOffset)`
  or the overload with separate `sliceLeft, sliceTop, sliceRight, sliceBottom`.
- 1.19.x and older: no `GuiGraphics`; use `RenderSystem.setShaderTexture(0, TEX)`
  plus `GuiComponent.blit(poseStack, ...)`. Nine-slice by hand: 4 corners, 4 edges
  tiled, center tiled.

### 1.20.2 and newer: GUI sprites (preferred)
- Put each sprite at `assets/<modid>/textures/gui/sprites/<path>.png`. It is
  stitched into the GUI atlas automatically.
- Sprite id is `<modid>:<path>` (no `textures/gui/sprites/`, no `.png`).
- Nine-slice and tiling are declared in `<path>.png.mcmeta`:

```json
{
  "gui": {
    "scaling": {
      "type": "nine_slice",
      "width": 64,
      "height": 32,
      "border": 4
    }
  }
}
```

  `border` can also be `{ "left": 4, "top": 5, "right": 4, "bottom": 6 }`.
  Other types: `"stretch"` (default, avoid for pixel art) and
  `{ "type": "tile", "width": 16, "height": 16 }`.
- Draw:
  - 1.20.2 - 1.21.1: `guiGraphics.blitSprite(SPRITE_ID, x, y, width, height)`
    Yarn: `drawContext.drawGuiTexture(SPRITE_ID, x, y, width, height)`.
  - Partial sprite (bars): `blitSprite(SPRITE_ID, texW, texH, u, v, x, y, w, h)`.
  - 1.21.2 - 1.21.5: first argument is a render type:
    `blitSprite(RenderType::guiTextured, SPRITE_ID, x, y, w, h)`.
  - 1.21.6+: first argument is a pipeline:
    `blitSprite(RenderPipelines.GUI_TEXTURED, SPRITE_ID, x, y, w, h)`.
- ResourceLocation: 1.21+ `ResourceLocation.fromNamespaceAndPath(MODID, "panel")`;
  1.20.x `new ResourceLocation(MODID, "panel")`. Yarn: `Identifier.of(...)` (1.21) /
  `new Identifier(...)` (1.20).

### Partial fill for bars (any version)
Draw the empty sprite, then the full sprite cropped to `filled = (int)(width * ratio)`
pixels wide. Always floor to whole pixels. Example for 1.21.1:

```java
int w = 81, h = 5;
int filled = Mth.floor(w * (mana / (float) maxMana));
g.blitSprite(BAR_EMPTY, x, y, w, h);
if (filled > 0) g.blitSprite(BAR_FULL, w, h, 0, 0, x, y, filled, h);
```

## 2. HUD registration

### Forge 1.20.1
```java
@SubscribeEvent
public static void onRegisterOverlays(RegisterGuiOverlaysEvent e) {
    e.registerAbove(VanillaGuiOverlay.FOOD_LEVEL.id(), "mana", (gui, g, partialTick, sw, sh) -> {
        if (gui.getMinecraft().options.hideGui || !gui.shouldDrawSurvivalElements()) return;
        int x = sw / 2 + 91;              // right edge of the hotbar
        int y = sh - gui.rightHeight;     // next free right-side row
        // draw 10 icons right-to-left like food, 8px apart
        gui.rightHeight += 10;            // reserve the row so air bubbles move up
    });
}
```
(mod event bus, client side)

### NeoForge 1.21.1
```java
@SubscribeEvent
public static void onRegisterLayers(RegisterGuiLayersEvent e) {
    e.registerAbove(VanillaGuiLayers.FOOD_LEVEL, ResourceLocation.fromNamespaceAndPath(MODID, "mana"),
        (g, deltaTracker) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.options.hideGui) return;
            Gui gui = mc.gui;
            int x = g.guiWidth() / 2 + 91;
            int y = g.guiHeight() - gui.rightHeight;
            // draw icons
            gui.rightHeight += 10;
        });
}
```

### Fabric
- 1.20.x - 1.21.5: `HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {...})`
  (1.20.x passes `float tickDelta`). There is no left/right height bookkeeping, so
  read the player's armor/air state yourself to offset your row, or mixin into
  `InGameHud`'s status bar rendering.
- 1.21.4-1.21.5: `HudLayerRegistrationCallback` (`attachLayerAfter/Before` with
  `IdentifiedLayer` ids; the bars share one `HOTBAR_AND_BARS` layer). HudRenderCallback
  is deprecated since Fabric API 0.116.
- 1.21.6+: `HudElementRegistry.attachElementAfter(VanillaHudElements.FOOD_BAR, id, element)`
  (HudRenderCallback is deprecated).

## 3. Screens
- Containers: extend `AbstractContainerScreen<YourMenu>`, set `imageWidth/imageHeight`,
  draw the background in `renderBg`, labels in `renderLabels` (`0x404040`, no shadow).
- 1.20.2+ `renderBackground` signature changed (takes mouse and partialTick);
  1.21.x does the blur/dim for you, so do not draw your own full-screen dark fill.
- Buttons: `Button.builder(Component, onPress).bounds(x, y, w, 20).build()` (1.19.3+).

## 4. MCreator
- Use image elements with your PNGs instead of "rectangle" elements for frames and
  bars. For a bar, use two images (empty + full) and a procedure-driven width, or
  several images switched by a condition (frame-step look, which also suits pixel art).
- Overlays: same rules; place them in the vanilla HUD rows instead of a screen corner.
