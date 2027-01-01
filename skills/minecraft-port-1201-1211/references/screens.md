# Screens and HUD

## Registering

```java
@SubscribeEvent
public static void screens(RegisterMenuScreensEvent event) { event.register(ModMenus.VAT.get(), VatScreen::new); }
```

Not in `FMLClientSetupEvent` any more. Menu types: `IMenuTypeExtension.create((id, inventory, buffer) -> ...)`.

## HUD

`RegisterGuiOverlaysEvent` and `IGuiOverlay` are `RegisterGuiLayersEvent` and `LayeredDraw.Layer`:

```java
@SubscribeEvent
public static void layers(RegisterGuiLayersEvent event) {
    event.registerAbove(VanillaGuiLayers.FOOD_LEVEL, ResourceLocation.fromNamespaceAndPath(MyMod.ID, "brine"), (graphics, delta) -> {
        float partial = delta.getGameTimeDeltaPartialTick(false);
        int width = graphics.guiWidth(), height = graphics.guiHeight();
    });
}
```

- `gui.leftHeight`, `rightHeight` are at `Minecraft.getInstance().gui`. Add your own height after drawing, like the old overlay did.
- `setupOverlayRenderState`: gone, the state is set. `RenderSystem.enableBlend()` before half transparent pictures, `disableBlend()` after.
- `shouldDrawSurvivalElements()`: `Minecraft.getInstance().gameMode.canHurtPlayer()`. The layers are not drawn with F1.
- `RenderGuiOverlayEvent.Pre` is `RenderGuiLayerEvent.Pre`, compare `event.getName().equals(VanillaGuiLayers.CROSSHAIR)`.
- Layer names: `CAMERA_OVERLAYS CROSSHAIR HOTBAR JUMP_METER EXPERIENCE_BAR PLAYER_HEALTH ARMOR_LEVEL FOOD_LEVEL VEHICLE_HEALTH AIR_LEVEL SELECTED_ITEM_NAME EFFECTS BOSS_OVERLAY DEBUG_OVERLAY SCOREBOARD_SIDEBAR OVERLAY_MESSAGE TITLE CHAT TAB_LIST SUBTITLE_OVERLAY`. The old `HELMET`, `FROSTBITE`, `PORTAL`, `VIGNETTE` are all in `CAMERA_OVERLAYS`.

## Background

`renderBackground(graphics, mouseX, mouseY, partialTick)`. `Screen.render` and `AbstractContainerScreen.render` call it themselves: delete your own call, or the picture is drawn under a second blur or darkened twice. Order in a screen: background, `super.render`, own things, `renderTooltip`.

A plain `Screen` in the world is blurred behind. To keep the old look: override `renderBackground` with `renderTransparentBackground(graphics)`.

## Sprites

`textures/gui/icons.png` and `widgets.png` are cut into single pictures: `graphics.blitSprite(ResourceLocation.withDefaultNamespace("hud/heart/full"), x, y, 9, 9)`. Pictures of the mod stay as they are with `graphics.blit(TEXTURE, ...)`. A sheet that has an own copy of vanilla parts is fine.

## Widgets

`ImageButton(x, y, w, h, WidgetSprites, onPress)`: sprites from `textures/gui/sprites/`. With an old sheet, this draws what `ImageButton(x, y, w, h, u, v, hoverV, TEXTURE, sheetW, sheetH, onPress)` drew:

```java
addRenderableWidget(new Button(x, y, w, h, Component.empty(), onPress, Supplier::get) {
    @Override protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.blit(TEXTURE, getX(), getY(), u, v + (isHoveredOrFocused() ? hoverV : 0), width, height, sheetW, sheetH);
    }
});
```

 `Checkbox.builder(text, font).pos(x, y).selected(true).onValueChange(...)`. `mouseScrolled(x, y, scrollX, scrollY)`: four numbers, the old one is the last.

Sources: docs 1.21.1 `gui/screens`, `gui/menus`; NeoForge news 20.2 to 20.5; primer 1.21; `RegisterGuiLayersEvent.java`, `VanillaGuiLayers.java` in branch 1.21.1; `Screen` in the 1.21.1 jar.
