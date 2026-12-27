# Loader notes: Forge 1.20.1, NeoForge 1.21.1, Fabric 1.21.1

Signatures move between versions. Before you paste anything, go to definition on
`GuiGraphics` / `DrawContext` and on the vanilla furnace screen in your workspace
and copy what that version does. These notes say where to look and what changes.

General sprite/nine-slice API notes are in `../minecraft-gui-hud/references/loader-apis.md`;
this file covers only what container screens need.

## What changes between versions (rendering)

| | 1.20.1 | 1.20.2 - 1.21.1 | 1.21.2+ |
|---|---|---|---|
| Background | `blit(TEX, x, y, 0, 0, w, h)` from a 256 sheet | same (backgrounds are still plain textures in `textures/gui/container/`) | `blit(RenderType::guiTextured, ...)` (1.21.6+: `RenderPipelines.GUI_TEXTURED`) |
| Arrow / flame / gauges | regions of the same sheet, `blit(TEX, x, y, u, v, w, h)` | GUI sprites in `textures/gui/sprites/`, `blitSprite(id, texW, texH, u, v, x, y, w, h)` | sprite calls take a render type / pipeline first |
| Buttons | `ImageButton` with sheet uv + y-diff per state | `ImageButton(x, y, w, h, WidgetSprites, onPress)` | same |
| `renderBackground` | you call `renderBackground(g)` at the start of `render` | called for you by `Screen.render`; it calls your `renderBg`. Calling it again blurs twice (1.21 crashes: "Can only blur once per frame") | same |
| Slot hover | `0x80FFFFFF` fill | same | `slot_highlight_back/front` sprites |

`compose_screen.py` writes both: the sheet (`<name>.png`, 1.20.1) and the separate
sprites (`sprites/*.png`, copy to `textures/gui/sprites/container/<name>/`).

## Synced numbers (all loaders)

- Progress, burn time, energy and fluid amount reach the client through the menu's
  data slots (`ContainerData` + `addDataSlots`; Yarn: `PropertyDelegate` +
  `addProperties`). Vanilla sends each value **as a short**. Anything that can go
  over 32767 (energy, mB) must be split into two slots (low and high 16 bits) or
  sent with your own packet.
- Compute the scaled pixel width on the client from those ints, in integer math.
  `partialTick` smoothing is not needed and makes the crop shimmer.

---

## Forge 1.20.1 (Mojang names)

```java
// registration (mod bus)
public static final DeferredRegister<MenuType<?>> MENUS =
        DeferredRegister.create(ForgeRegistries.MENU_TYPES, MODID);
public static final RegistryObject<MenuType<KilnMenu>> KILN =
        MENUS.register("kiln", () -> IForgeMenuType.create(KilnMenu::new)); // (id, inv, FriendlyByteBuf)

// opening, server side
NetworkHooks.openScreen((ServerPlayer) player, blockEntity, pos);       // writes pos to the buf

// client setup
@SubscribeEvent
public static void clientSetup(FMLClientSetupEvent e) {
    e.enqueueWork(() -> MenuScreens.register(ModMenus.KILN.get(), KilnScreen::new));
}
```

```java
public class KilnScreen extends AbstractContainerScreen<KilnMenu> {
    private static final ResourceLocation TEX =
            new ResourceLocation(MODID, "textures/gui/container/kiln.png");

    public KilnScreen(KilnMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        imageWidth = 176; imageHeight = 166;
        inventoryLabelY = imageHeight - 94;
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blit(TEX, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        if (menu.isLit()) {
            int k = menu.litTime() * 13 / Math.max(1, menu.litDuration());
            g.blit(TEX, leftPos + 45, topPos + 36 + 13 - k, 176, 13 - k, 14, k + 1);
        }
        int w = menu.progress() * 24 / Math.max(1, menu.maxProgress());
        g.blit(TEX, leftPos + 79, topPos + 34, 176, 14, w, 16);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);                // 1.20.1 only
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }
}
```
- Labels: leave `renderLabels` alone unless you move them; the default draws the
  title and "Inventory" in `0x404040` without shadow.
- Fluids: `IClientFluidTypeExtensions ext = IClientFluidTypeExtensions.of(stack.getFluid());`
  sprite = `minecraft.getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(ext.getStillTexture(stack))`,
  tint = `ext.getTintColor(stack)`. Draw whole 16x16 tiles with
  `g.blit(x, y, 0, 16, 16, sprite)` after `g.setColor(r, gr, b, 1f)`, clip the top
  tile with `g.enableScissor(...)`/`disableScissor()`, then `g.setColor(1, 1, 1, 1)`.
- Energy: `ForgeCapabilities.ENERGY`; fluids `ForgeCapabilities.FLUID_HANDLER`.

## NeoForge 1.21.1 (Mojang names)

```java
public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, MODID);
public static final DeferredHolder<MenuType<?>, MenuType<KilnMenu>> KILN =
        MENUS.register("kiln", () -> IMenuTypeExtension.create(KilnMenu::new)); // (id, inv, RegistryFriendlyByteBuf)

// opening, server side
serverPlayer.openMenu(blockEntity, buf -> buf.writeBlockPos(pos));

// client, mod bus
@SubscribeEvent
public static void registerScreens(RegisterMenuScreensEvent e) {
    e.register(ModMenus.KILN.get(), KilnScreen::new);
}
```

```java
private static final ResourceLocation TEX =
        ResourceLocation.fromNamespaceAndPath(MODID, "textures/gui/container/kiln.png");
private static final ResourceLocation LIT =      // textures/gui/sprites/container/kiln/lit_progress.png
        ResourceLocation.fromNamespaceAndPath(MODID, "container/kiln/lit_progress");
private static final ResourceLocation ARROW =
        ResourceLocation.fromNamespaceAndPath(MODID, "container/kiln/burn_progress");

@Override
protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
    g.blit(TEX, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    if (menu.isLit()) {
        int k = menu.litTime() * 13 / Math.max(1, menu.litDuration());
        g.blitSprite(LIT, 14, 14, 0, 13 - k, leftPos + 45, topPos + 36 + 13 - k, 14, k + 1);
    }
    int w = menu.progress() * 24 / Math.max(1, menu.maxProgress());
    if (w > 0) g.blitSprite(ARROW, 24, 16, 0, 0, leftPos + 79, topPos + 34, w, 16);
}

@Override
public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
    super.render(g, mouseX, mouseY, partialTick);   // no renderBackground here
    renderTooltip(g, mouseX, mouseY);
}
```
- Capabilities: register in `RegisterCapabilitiesEvent`
  (`e.registerBlockEntity(Capabilities.EnergyStorage.BLOCK, ModBlockEntities.CRUSHER.get(), (be, side) -> be.energy)`,
  same for `Capabilities.FluidHandler.BLOCK`).
- Fluids: `IClientFluidTypeExtensions` as in Forge; draw the same way.
- Buttons: `new ImageButton(x, y, 18, 18, new WidgetSprites(on, off, onFocused, offFocused), b -> sendToServer(...))`.
  Clicks go to the server with a custom payload (`PacketDistributor.sendToServer`)
  or `menu.clickMenuButton` via `minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id)`.

## Fabric 1.21.1 (Yarn names; Mojang names if you use `officialMojangMappings()`)

```java
public static final ScreenHandlerType<KilnScreenHandler> KILN = Registry.register(
        Registries.SCREEN_HANDLER, Identifier.of(MODID, "kiln"),
        new ExtendedScreenHandlerType<>(KilnScreenHandler::new, BlockPos.PACKET_CODEC));

// block entity: implements ExtendedScreenHandlerFactory<BlockPos>
@Override public BlockPos getScreenOpeningData(ServerPlayerEntity player) { return pos; }
// open: player.openHandledScreen(blockEntity);

// client initializer
HandledScreens.register(ModScreenHandlers.KILN, KilnScreen::new);
```

```java
public class KilnScreen extends HandledScreen<KilnScreenHandler> {
    public KilnScreen(KilnScreenHandler h, PlayerInventory inv, Text title) {
        super(h, inv, title);
        backgroundWidth = 176; backgroundHeight = 166;
        playerInventoryTitleY = backgroundHeight - 94;
    }
    @Override
    protected void drawBackground(DrawContext ctx, float delta, int mouseX, int mouseY) {
        ctx.drawTexture(TEX, x, y, 0, 0, backgroundWidth, backgroundHeight);
        int w = handler.progress() * 24 / Math.max(1, handler.maxProgress());
        if (w > 0) ctx.drawGuiTexture(ARROW, 24, 16, 0, 0, x + 79, y + 34, w, 16);
    }
    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        drawMouseoverTooltip(ctx, mouseX, mouseY);
    }
}
```
- `x`/`y` are the screen's left/top (Mojang `leftPos`/`topPos`); `titleX/titleY`,
  `playerInventoryTitleX/Y` for labels; `drawForeground` = `renderLabels`.
- Fluids (Transfer API): `FluidVariantRendering.getSprite(variant)`,
  `FluidVariantRendering.getColor(variant)`; storage via `FluidStorage.SIDED`.
- Energy: Fabric API has none; most mods use Team Reborn Energy (`EnergyStorage.SIDED`).
- Fabric 1.20.1: `ExtendedScreenHandlerType<>(factory)` with a `PacketByteBuf`
  factory and `writeScreenOpeningData(ServerPlayerEntity, PacketByteBuf)`; no
  `drawGuiTexture`, use sheet regions with `drawTexture`.

---

## JEI / EMI / REI friendliness

Players read machine screens with a recipe viewer open on both sides. Rules:
- Every pixel drawn outside the main panel (tabs, side panels, a recipe-book
  style panel) is reported as an extra/exclusion area, in **absolute screen
  coordinates** (`leftPos + ...`). Keep one method on the screen that returns them
  and feed it to all three.
- Put a recipe click area on the progress arrow (same box as the arrow sprite).
- Use normal `Slot`s on the 18px grid; viewers draw their overlays and transfer
  recipes into them. Never render items in fake slots that are not real slots.
- Filter / ghost slots: implement the viewer's ghost-ingredient handler so players
  can drag items from the list.
- Recipe transfer (the "+" button): register it for your menu if your recipes have
  fixed input slots.

```java
// JEI (JEI 15 for 1.20.1, 19 for 1.21.1; Mojang names, Loom remaps on Yarn)
@JeiPlugin
public class ModJeiPlugin implements IModPlugin {
    @Override public ResourceLocation getPluginUid() { return id("jei"); }
    @Override public void registerGuiHandlers(IGuiHandlerRegistration r) {
        r.addRecipeClickArea(KilnScreen.class, 79, 34, 24, 16, KilnCategory.TYPE);
        r.addGuiContainerHandler(CrusherScreen.class, new IGuiContainerHandler<>() {
            @Override public List<Rect2i> getGuiExtraAreas(CrusherScreen s) { return s.extraAreas(); }
        });
    }
}
```
```java
// EMI (@EmiEntrypoint on NeoForge, "emi" entrypoint on Fabric)
public void register(EmiRegistry r) {
    r.addExclusionArea(CrusherScreen.class, (screen, out) ->
        screen.extraAreas().forEach(a -> out.accept(new Bounds(a.getX(), a.getY(), a.getWidth(), a.getHeight()))));
    r.addWorkstation(KILN_CATEGORY, EmiStack.of(ModBlocks.KILN));
}
```
```java
// REI (@REIPluginClient on NeoForge/Forge, "rei_client" entrypoint on Fabric)
@Override public void registerScreens(ScreenRegistry r) {
    r.registerContainerClickArea(new Rectangle(79, 34, 24, 16), KilnScreen.class, KilnCategory.ID);
}
@Override public void registerExclusionZones(ExclusionZones zones) {
    zones.register(CrusherScreen.class, s -> s.extraAreas().stream()
        .map(a -> new Rectangle(a.getX(), a.getY(), a.getWidth(), a.getHeight())).toList());
}
```
(Click-area rectangles are relative to the screen's left/top; exclusion areas are
absolute. Check each viewer's javadoc for your version.)
