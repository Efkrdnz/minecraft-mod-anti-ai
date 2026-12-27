# Loader notes: Forge 1.20.1, NeoForge 1.21.1, Fabric 1.21.1

Mojang mappings unless noted. Yarn names (default Fabric) are given after them.
Signatures move between versions: **go to definition in your workspace** before
trusting a line here, and copy how vanilla does it in that version.

## Item tooltip lines

| | Forge 1.20.1 | NeoForge 1.21.1 | Fabric 1.21.1 |
|---|---|---|---|
| On your own item | `appendHoverText(ItemStack, @Nullable Level, List<Component>, TooltipFlag)` | `appendHoverText(ItemStack, Item.TooltipContext, List<Component>, TooltipFlag)` | Mojmap: same as NeoForge. Yarn: `appendTooltip(ItemStack, Item.TooltipContext, List<Text>, TooltipType)` |
| On any item (event) | `ItemTooltipEvent` on `MinecraftForge.EVENT_BUS` (client) | `ItemTooltipEvent` on `NeoForge.EVENT_BUS` (client) | `ItemTooltipCallback.EVENT.register((stack, ctx, type, lines) -> ...)` |
| Shift check | `Screen.hasShiftDown()` | `Screen.hasShiftDown()` | `Screen.hasShiftDown()` (same name in Yarn) |
| Advanced (F3+H) | `flag.isAdvanced()` | `flag.isAdvanced()` | `type.isAdvanced()` |

Notes:
- 1.20.1 (Fabric too) uses the `Level`/`World` parameter; 1.20.5+ replaced it
  with `Item.TooltipContext`. Fabric 1.20.1's callback is `(stack, context, lines)`.
- Forge's `ItemTooltipEvent` can fire while the creative search index is built,
  with a null player. Check `event.getEntity() != null` before using it.
- The tooltip event is the clean place for Shift logic shared by many items
  (`Tooltips.add(...)` in `tooltips.md`), because it only runs on the client.

NeoForge 1.21.1, own item:
```java
@Override
public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> lines, TooltipFlag flag) {
    lines.add(Component.translatable("item.mymod.frost_staff.desc").withStyle(ChatFormatting.GRAY));
}
```

Fabric 1.21.1 (Yarn), lines for many items in one place:
```java
ItemTooltipCallback.EVENT.register((stack, ctx, type, lines) -> {
    Identifier id = Registries.ITEM.getId(stack.getItem());
    if (!id.getNamespace().equals(MODID)) return;
    Tooltips.add("item." + MODID + "." + id.getPath(), lines);  // insert at index 1 to sit under the name
});
```

Forge 1.20.1, event:
```java
@SubscribeEvent
public static void onTooltip(ItemTooltipEvent e) {
    if (e.getEntity() == null) return;
    ResourceLocation id = ForgeRegistries.ITEMS.getKey(e.getItemStack().getItem());
    if (id == null || !id.getNamespace().equals(MODID)) return;
    List<Component> extra = new ArrayList<>();
    Tooltips.add("item." + MODID + "." + id.getPath(), extra);
    e.getToolTip().addAll(1, extra);   // right under the name, above attributes
}
```

## Tooltip border and background colors

- Forge 1.20.1: `RenderTooltipEvent.Color` (client, Forge bus):
  `setBackground(int)`, `setBorderStart(int)`, `setBorderEnd(int)`. Filter by
  `e.getItemStack()`.
- NeoForge 1.21.1: same event in `net.neoforged.neoforge.client.event`.
- Fabric 1.21.1: no Fabric API event. Mixin into the tooltip background renderer
  (`TooltipBackgroundRenderer` in Yarn, `TooltipRenderUtil` in Mojmap) or keep
  vanilla colors.
- 1.21.2 and newer (all loaders): the `tooltip_style` data component names your
  own `tooltip/<name>_background` and `tooltip/<name>_frame` GUI sprites. Draw
  them as nine-slices. Not available on 1.21.1.

## Image tooltips (icons inside a tooltip)

- Your item returns `Optional<TooltipComponent>` from `getTooltipImage(ItemStack)`
  (Yarn: `getTooltipData` returning `Optional<TooltipData>`).
- Register the client renderer:
  - Forge 1.20.1 / NeoForge 1.21.1: `RegisterClientTooltipComponentFactoriesEvent`
    on the mod bus: `e.register(ManaCostTooltip.class, ClientManaCostTooltip::new)`.
  - Fabric 1.21.1: `TooltipComponentCallback.EVENT.register(data -> data instanceof ManaCostData d ? new ManaCostComponent(d) : null)`.
- Add components to items you don't own: `RenderTooltipEvent.GatherComponents`
  (Forge / NeoForge). Fabric: no direct event; mixin or only on own items.
- The client component draws sprites with `blitSprite` (1.20.2+) or `blit`
  (1.20.1) at whole pixels. Report exact `getHeight()` / `getWidth(Font)`.

## Patchouli

- Forge 1.20.1 and Fabric 1.20.1 builds; NeoForge 1.21.1 and Fabric 1.21.1
  builds. Check the Patchouli page for the exact file you need.
- Add as an optional dependency in `mods.toml` / `neoforge.mods.toml` /
  `fabric.mod.json` (`suggests` or `recommends`), compile against its API jar.
- Book data and assets: see `guide-books.md` and `examples/patchouli/`.
- Giving the book in code (for a starting-kit or a craft):
  `PatchouliAPI.get().getBookStack(ResourceLocation.fromNamespaceAndPath(MODID, "guide"))`
  (1.20.1: `new ResourceLocation(MODID, "guide")`). Only call it when Patchouli
  is loaded (`ModList.get().isLoaded("patchouli")` / `FabricLoader.getInstance().isModLoaded("patchouli")`).
- Opening the book for a player from code: `PatchouliAPI.get().openBookGUI(serverPlayer, id)`.

## Own book / codex screen

- Base class: `Screen`. Copy the structure of vanilla `BookViewScreen`
  (Yarn `BookScreen`): fixed background blit, `PageButton` widgets for arrows,
  `Font#split` for wrapping, `drawString(font, line, x, y, color, false)`.
- Page arrows: 1.20.1 uses `textures/gui/book.png` regions; 1.20.2+ uses the
  `widget/page_forward`, `widget/page_forward_highlighted`, `widget/page_backward`,
  `widget/page_backward_highlighted` sprites. Register your own arrow sprites
  the same way (see `../minecraft-gui-hud/references/loader-apis.md`).
- Open from an item: client side, `Minecraft.getInstance().setScreen(new GuideScreen(...))`
  inside `use(...)` guarded by `level.isClientSide`, through a client-only class.
- Unlock state: keep it server-side (attachment / capability / persistent data)
  and sync to the client on change, so a reloaded world shows the same pages.

## Advancements datagen

See `advancements-and-recipe-viewers.md`. Provider class per loader:
`ForgeAdvancementProvider` (Forge 1.20.1), `AdvancementProvider` with
`AdvancementGenerator` (NeoForge 1.21.1), `FabricAdvancementProvider` (Fabric).
Frame enum: `FrameType` (1.20.1) → `AdvancementType` (1.20.2+).

## Fonts

- Custom glyph sets: `assets/<modid>/font/<name>.json` with a `bitmap` provider
  pointing at a drawn PNG (8px glyph height, `ascent` 7 like vanilla). Use it with
  `Style.EMPTY.withFont(ResourceLocation)` (Yarn `Style.withFont(Identifier)`).
- Don't ship TTF providers for body text. They blur at GUI scales and look like
  a different game.
