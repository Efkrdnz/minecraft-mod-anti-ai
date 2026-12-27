# Loader code for the patterns

Mojang mappings unless noted (Forge, NeoForge, Fabric with `officialMojangMappings()`);
Yarn names are given for Fabric where they differ. Basic sprite drawing,
nine-slice and partial crops are in `../minecraft-gui-hud/references/loader-apis.md`.
**Check exact signatures in your workspace** (go to definition on `GuiGraphics`,
`Gui`, `VertexConsumer`); small things moved between 1.20.1 and 1.21.1.

Textures in these sketches:
- 1.20.1: one sheet `textures/gui/hud.png` (256x256) holding every frame;
  `g.blit(HUD, x, y, u, v, w, h, 256, 256)`.
- 1.21.1: one sprite per frame under `textures/gui/sprites/hud/`;
  `g.blitSprite(id, x, y, w, h)` (Yarn `ctx.drawGuiTexture(id, x, y, w, h)`).

---

## 1. A HUD layer with a stacked icon row

### Forge 1.20.1 (mod bus, client only)
```java
@SubscribeEvent
public static void registerOverlays(RegisterGuiOverlaysEvent e) {
    e.registerAbove(VanillaGuiOverlay.FOOD_LEVEL.id(), "souls", (gui, g, partialTick, sw, sh) -> {
        Minecraft mc = gui.getMinecraft();
        if (mc.options.hideGui || !gui.shouldDrawSurvivalElements() || !SoulsHud.visible()) return;
        int right = sw / 2 + 91;
        int y = sh - gui.rightHeight;
        int units = SoulsHud.units();                    // 0..20, two per icon
        for (int i = 0; i < 10; i++) {
            int x = right - i * 8 - 9;                     // right stack fills right-to-left
            g.blit(HUD, x, y, 0, 18, 9, 9, 256, 256);      // empty socket frame
            if (units >= i * 2 + 2)      g.blit(HUD, x, y, 0, 0, 9, 9, 256, 256);  // full
            else if (units == i * 2 + 1) g.blit(HUD, x, y, 0, 9, 9, 9, 256, 256);  // half
        }
        gui.rightHeight += 10;
    });
}
```

### NeoForge 1.21.1 (mod bus, client only)
```java
@SubscribeEvent
public static void registerLayers(RegisterGuiLayersEvent e) {
    e.registerAbove(VanillaGuiLayers.FOOD_LEVEL,
        ResourceLocation.fromNamespaceAndPath(MODID, "souls"), (g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.options.hideGui || !mc.gameMode.canHurtPlayer() || !SoulsHud.visible()) return;
            Gui gui = mc.gui;
            int right = g.guiWidth() / 2 + 91, y = g.guiHeight() - gui.rightHeight;
            int units = SoulsHud.units();
            for (int i = 0; i < 10; i++) {
                int x = right - i * 8 - 9;
                ResourceLocation s = units >= i * 2 + 2 ? SOUL_FULL : units == i * 2 + 1 ? SOUL_HALF : SOUL_EMPTY;
                g.blitSprite(s, x, y, 9, 9);
            }
            gui.rightHeight += 10;
        });
}
```

### Fabric 1.21.1
```java
HudRenderCallback.EVENT.register((ctx, tickCounter) -> {   // ctx: GuiGraphics / Yarn DrawContext
    Minecraft mc = Minecraft.getInstance();
    if (mc.options.hideGui || mc.player == null || !mc.gameMode.canHurtPlayer() || !SoulsHud.visible()) return;
    int sw = ctx.guiWidth(), sh = ctx.guiHeight();
    int y = rightStackY(mc.player, sh);   // see placement-scale-visibility.md section 2
    // same loop as NeoForge; Yarn: ctx.drawGuiTexture(id, x, y, 9, 9)
});
```
`HudRenderCallback` draws after the vanilla HUD, on top of everything; keep your
element in free space. Yarn names: `MinecraftClient`, `options.hudHidden`,
`interactionManager.hasStatusBars()`, `ctx.getScaledWindowWidth()`.

### State that changes per tick
Keep HUD state on the client and update it in a client tick event (Forge/NeoForge
`ClientTickEvent`, Fabric `ClientTickEvents.END_CLIENT_TICK`): `visibleTicks`,
`flashTicks`, last value. The render code only reads it. Example:
```java
// every client tick
int now = SoulsHud.units();
if (now != last) { flashTicks = now > last ? 3 : 0; visibleTicks = 60; last = now; }
else if (now == max && visibleTicks > 0) visibleTicks--;
if (flashTicks > 0) flashTicks--;
// visible() = visibleTicks > 0 || now < max
```

---

## 2. Ability slot with cooldown and pips (any loader, 1.21.1 shown)
```java
int x = g.guiWidth() / 2 - 91 - 29 - 22;   // left of the offhand slot
int y = g.guiHeight() - 23;               // top aligned with the offhand slot; pips fit under it
g.blitSprite(readyTicks > 0 ? SLOT_READY : SLOT, x, y, 18, 18);
g.blitSprite(ability.icon(), x + 1, y + 1, 16, 16);
float ratio = cd.remaining() / (float) cd.total();          // 1 → 0
int h = Mth.ceil(16 * ratio);
if (h > 0) g.fill(x + 1, y + 1 + 16 - h, x + 17, y + 17, 0x7F000000);
for (int i = 0; i < maxCharges; i++)                          // 3x3 pips, 4px pitch, under the slot
    g.blitSprite(i < charges ? PIP_ON : PIP_OFF, x + 1 + i * 4, y + 19, 3, 3);
```
Hourglass variant instead of the overlay: `int frame = 4 - Mth.ceil(ratio * 4);`
then `g.blitSprite(HOURGLASS[frame], x + 11, y - 2, 7, 8);`.
If the offhand slot is empty vanilla does not draw it; keep your slot where it
would be anyway, so it does not jump when the player picks up a shield.

---

## 3. Radial wheel screen

```java
public class AbilityWheelScreen extends Screen {
    private int selected = -1;
    public AbilityWheelScreen() { super(Component.translatable("screen.mymod.wheel")); }

    @Override public boolean isPauseScreen() { return false; }

    // 1.20.2+ (incl. 1.21.1): Screen.render calls this first; skip the blur/dim.
    @Override public void renderBackground(GuiGraphics g, int mx, int my, float pt) {}
    // 1.20.1: nothing is drawn unless you call renderBackground yourself, so don't.

    @Override public void render(GuiGraphics g, int mx, int my, float pt) {
        int cx = width / 2, cy = height / 2;
        int dx = mx - cx, dy = my - cy;
        if (dx * dx + dy * dy > 12 * 12)                       // dead zone in GUI px
            selected = sectorOf(dx, dy, sectorCount);            // atan2 is fine for picking
        for (int i = 0; i < sectorCount; i++) {
            Sector s = SECTORS[i];                               // each has its own drawn sprite + offset
            g.blitSprite(i == selected ? s.selectedSprite() : s.sprite(), cx + s.ox(), cy + s.oy(), s.w(), s.h());
            g.blitSprite(abilities[i].icon(), cx + s.iconX(), cy + s.iconY(), 16, 16);
        }
        if (selected >= 0)
            g.drawCenteredString(font, abilities[selected].name(), cx, cy - 4, 0xFFFFFF);
    }

    @Override public boolean keyReleased(int key, int scan, int mods) {
        if (ModKeys.WHEEL.matches(key, scan)) {                 // Yarn: matchesKey(key, scan)
            if (selected >= 0) Network.sendSelect(selected);
            onClose();
            return true;
        }
        return super.keyReleased(key, scan, mods);
    }
}
```
Open it from a client tick when the key is first pressed
(`ModKeys.WHEEL.consumeClick()` / Yarn `wasPressed()`), only if
`mc.screen == null`. Opening a screen releases and centers the mouse, so
`mx - width/2` starts at 0. Play the click sound when `selected` changes, not in
`render` every frame (track the last value).

---

## 4. Marker above an entity (billboard, like a name tag)

Copy the transform from `EntityRenderer.renderNameTag` in your version
(translate above the head, `mulPose(cameraOrientation())`, scale by 0.025 with a
flipped Y; the sign of the X scale changed between 1.20.1 and 1.21.x). Then draw
one textured quad.

### Forge 1.20.1 / NeoForge 1.21.1: `RenderLivingEvent.Post`
```java
@SubscribeEvent  // game bus, client only
public static void onRenderLiving(RenderLivingEvent.Post<?, ?> e) {
    LivingEntity mob = e.getEntity();
    Minecraft mc = Minecraft.getInstance();
    if (mc.options.hideGui || !Markers.isMarked(mob) || mob.isInvisibleTo(mc.player)) return;
    PoseStack ps = e.getPoseStack();
    ps.pushPose();
    ps.translate(0, mob.getBbHeight() + 0.75, 0);
    ps.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
    ps.scale(-0.025f, -0.025f, 0.025f);                 // 1.20.1 name-tag scale; check yours
    int frame = (mob.tickCount / 10) % 2;               // 2-frame bob
    VertexConsumer vc = e.getMultiBufferSource().getBuffer(RenderType.entityCutoutNoCull(MARKER_TEX));
    quad(vc, ps, -3.5f, -7f, 3.5f, 0f, 0f, frame * 0.5f, 1f, frame * 0.5f + 0.5f, e.getPackedLight());
    ps.popPose();
}
```
`MARKER_TEX` is a standalone texture (for example `textures/misc/target_marker.png`,
the two 7x7 frames stacked as 7x14), not a GUI atlas sprite.

`quad` for **1.20.1**:
```java
Matrix4f m = ps.last().pose(); Matrix3f n = ps.last().normal();
vc.vertex(m, x0, y0, 0).color(255, 255, 255, 255).uv(u0, v0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, 0, 1, 0).endVertex();
// ...same for (x0,y1,u0,v1), (x1,y1,u1,v1), (x1,y0,u1,v0)
```
`quad` for **1.21.1** (builder methods renamed, no `endVertex`):
```java
PoseStack.Pose p = ps.last();
vc.addVertex(p, x0, y0, 0).setColor(255, 255, 255, 255).setUv(u0, v0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, 0, 1, 0);
// ...same for the other three corners
```

### Fabric 1.21.1: `WorldRenderEvents.AFTER_ENTITIES`
```java
WorldRenderEvents.AFTER_ENTITIES.register(ctx -> {
    Minecraft mc = Minecraft.getInstance();
    if (mc.options.hideGui || ctx.consumers() == null) return;
    Vec3 cam = ctx.camera().getPosition();                       // Yarn: getPos()
    float pt = ctx.tickCounter().getGameTimeDeltaPartialTick(false); // Yarn: getTickDelta(false)
    for (Entity e : Markers.visible(mc.level)) {
        Vec3 pos = e.getPosition(pt);                               // Yarn: getLerpedPos(pt)
        PoseStack ps = ctx.matrixStack();
        ps.pushPose();
        ps.translate(pos.x - cam.x, pos.y - cam.y + e.getBbHeight() + 0.75, pos.z - cam.z);
        ps.mulPose(ctx.camera().rotation());                        // Yarn: getRotation()
        ps.scale(0.025f, -0.025f, 0.025f);                          // check against renderNameTag
        int light = LevelRenderer.getLightColor(mc.level, e.blockPosition()); // Yarn: WorldRenderer.getLightmapCoordinates
        // quad(...) as above with ctx.consumers().getBuffer(RenderType.entityCutoutNoCull(MARKER_TEX))
        ps.popPose();
    }
});
```
Cull by distance and line of sight in `Markers.visible` (`mc.player.hasLineOfSight(e)`).

### Above a block
- Your own block: draw in its `BlockEntityRenderer#render` (pose already at the
  block corner; translate to `0.5, 1.25, 0.5`, then the same billboard steps).
- Any block: Forge 1.20.1 / NeoForge 1.21.1 `RenderLevelStageEvent` at
  `Stage.AFTER_TRANSLUCENT_BLOCKS` (pose stack from the event, subtract the
  camera position, use `mc.renderBuffers().bufferSource()` and call
  `endBatch()` after); Fabric `WorldRenderEvents.AFTER_TRANSLUCENT`.

---

## 5. Crosshair-side indicator

- Forge 1.20.1: `registerAbove(VanillaGuiOverlay.CROSSHAIR.id(), ...)`.
- NeoForge 1.21.1: `registerAbove(VanillaGuiLayers.CROSSHAIR, id, layer)`.
- Fabric 1.21.1: `HudRenderCallback`, center = `guiWidth()/2`, `guiHeight()/2`.
- Draw only when `mc.options.getCameraType().isFirstPerson()` (Yarn
  `getPerspective().isFirstPerson()`), no screen is open, and the state is active.
- 21x9 pills centered: `x = sw / 2 - 10`, `y = sh / 2 - 4`.
- White-only sprite like the crosshair: copy the `RenderSystem.blendFuncSeparate(...)`
  line from `Gui.renderCrosshair` in your version before drawing, and
  `RenderSystem.defaultBlendFunc()` after.

---

## 6. MCreator
- Overlays: use image elements per frame (full/half/empty, cell full/empty) and
  "display condition" procedures per icon index, instead of one stretched image.
- Place them with the anchor at bottom-center and offsets from the hotbar (for
  example `-91 - 29 - 22` for a slot left of the offhand), not at the top-left.
- In-world markers and radial wheels need custom code (a code element or a
  procedure with a Java snippet); use sections 3-4.
