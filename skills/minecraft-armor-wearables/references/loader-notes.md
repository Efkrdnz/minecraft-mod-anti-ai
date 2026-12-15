# Loader notes for armor and wearables

APIs move between versions and mappings. Treat names here as the place to look,
then check against your mappings (Mojmap on Forge/NeoForge, Yarn or Mojmap on Fabric)
and the library's current docs before writing code.

## Armor materials and textures

### Forge 1.20.1
- `ArmorMaterial` is an interface you implement (often an enum). Its `getName()`
  becomes the texture name. Use `"<modid>:<name>"`: Forge resolves that to
  `assets/<modid>/textures/models/armor/<name>_layer_1.png` / `_layer_2.png`.
- Per-item texture override: `Item#getArmorTexture(ItemStack, Entity, EquipmentSlot, String type)`
  (`type` is `null` or `"overlay"`). Use it for variants (a damaged look, a second
  color scheme) instead of swapping materials.
- Custom 3D model: override `Item#initializeClient(Consumer<IClientItemExtensions>)`
  and return your `HumanoidModel` from `getHumanoidArmorModel(...)`. Copy the
  original model's pose with `copyPropertiesTo`, or the armor won't follow
  sneaking, riding or swimming.

### NeoForge 1.21.1
- `ArmorMaterial` is a record in the `Registries.ARMOR_MATERIAL` registry
  (register with a `DeferredRegister`). Its `layers` list holds
  `ArmorMaterial.Layer(ResourceLocation, suffix, dyeable)`; a layer `modid:bronze`
  with suffix `""` resolves to `textures/models/armor/bronze_layer_1.png`.
  Leather-style dye = two layers: `("", dyeable=true)` and `("_overlay", false)`.
- Texture override still exists on the item extension (`getArmorTexture`), now
  receiving the `ArmorMaterial.Layer` and an "inner model" flag.
- Custom model: `IClientItemExtensions` is registered in
  `RegisterClientExtensionsEvent` (mod bus, client), not `initializeClient`.
- Data tags moved to singular folders in 1.21: `data/<ns>/tags/item/...`.

### Fabric 1.21.1
- Same vanilla `ArmorMaterial` record and registry as NeoForge 1.21.1 (register with
  `Registry.registerReference(Registries.ARMOR_MATERIAL, id, material)`).
- Custom model or custom rendering: `ArmorRenderer.register(renderer, items...)`
  from Fabric API (`fabric-rendering-v1`). The renderer gets the context model; copy
  its pose (`copyStateTo` / `copyPropertiesTo`) and render with `ArmorRenderer.renderPart`.
- (Fabric 1.20.1 note: vanilla builds the path from the material name without a
  namespace, so many 1.20.1 Fabric mods put layer textures under
  `assets/minecraft/textures/models/armor/`. Pick a name that can't collide.)

### 1.21.2 and later (for when you port)
- `ArmorMaterial` is no longer a registry. Worn looks come from **equipment
  assets**: a JSON in `assets/<ns>/equipment/<name>.json` (1.21.2-1.21.3 had it
  under `models/equipment/`) listing layers per layer type (`humanoid`,
  `humanoid_leggings`, `wings`, `horse_body`, ...).
- Textures move to `textures/entity/equipment/humanoid/<name>.png` and
  `.../humanoid_leggings/<name>.png`. The 64x32 layout does not change, so the art
  carries over unchanged.
- Items get an `equippable` component instead of being `ArmorItem`s.

## Trims

- Add the items to `minecraft:trimmable_armor` (`data/minecraft/tags/items/` on
  1.20.1, `tags/item/` on 1.21.1). Trims then render on the vanilla armor model.
- Inventory icons: the item model needs `overrides` with the `trim_type` predicate,
  one per trim material, each pointing to a model with an extra layer
  `minecraft:trims/items/<piece>_trim_<material>`. Copy the shape of a vanilla
  armor item model JSON. (1.21.4+ replaces this with item model definitions that
  select on the trim material.)
- Same-material trims (iron trim on iron armor) use the `_darker` palette through
  `override_armor_materials` in the trim material JSON. If your mod also adds a
  trim material that matches your own armor, add the override, or the trim vanishes
  into the armor.
- Custom trim pattern: texture in the trim layout (see `armor-layer-uv.md`), add it
  to the `armor_trims` atlas (`assets/minecraft/atlases/armor_trims.json`,
  paletted permutations source) and register the pattern in
  `data/<ns>/trim_pattern/` (1.21) or `trim_pattern` in 1.20.1's datapack registry.
- 3D armor (GeckoLib, custom `HumanoidModel` with extra cubes) gets no vanilla trims.

## Dyeable armor

- 1.20.1: the item implements `DyeableLeatherItem` (or extends `DyeableArmorItem`);
  register an item color handler for the icon (`RegisterColorHandlersEvent.Item` on
  Forge, `ColorProviderRegistry.ITEM` on Fabric) tinting layer 0 only.
- 1.21.1: color lives in the `minecraft:dyed_color` data component; add the item to
  `#minecraft:dyeable` so crafting with dye works, and mark the armor layer
  `dyeable=true`. Icon tint via `DyedItemColor.getOrDefault(stack, defaultColor)` in
  the item color handler (NeoForge `RegisterColorHandlersEvent.Item`, Fabric
  `ColorProviderRegistry.ITEM`). Return full alpha (`0xFF......`) on 1.21.
- Art: dyed layer = light gray ramp (for example `#7a7a7a #a8a8a8 #d0d0d0 #eeeeee`),
  overlay layer = everything that keeps its own color.

## GeckoLib armor (Forge 1.20.1, NeoForge 1.21.1, Fabric 1.21.1)

- Use the GeckoLib version made for your loader and Minecraft version (4.x line for
  1.20.1 and 1.21.1). Blockbench + the GeckoLib plugin has an armor project template.
- The renderer maps bones by name; the defaults are `armorHead`, `armorBody`,
  `armorRightArm`, `armorLeftArm`, `armorRightLeg`, `armorLeftLeg`,
  `armorRightBoot`, `armorLeftBoot`. Keep your cubes inside those bones.
- Keep it blocky: Box UV, whole-unit cubes on the 16-unit grid, rotations in 22.5°
  steps only where there is a reason (a crest, a horn), texture 64x64 at 1 px per unit.
- Animations: idle armor doesn't need any. A cape sway or a glowing rune swap can be
  2-4 keyframes stepped, not smooth easing loops.
- Hook-up differs per version (`initializeClient` on Forge 1.20.1, a render
  provider / `createGeoRenderer` on newer GeckoLib, `RegisterClientExtensionsEvent`
  on NeoForge 1.21.1). Follow GeckoLib's wiki for your exact version.

## Accessory slots

### Curios (Forge 1.20.1: Curios 5.x; NeoForge 1.21.1: Curios 9.x)
- Slots are data-driven: `data/<ns>/curios/slots/<slot>.json` and
  `data/<ns>/curios/entities/<file>.json` (`{"entities":["player"],"slots":["back"]}`).
  Prefer existing slot ids (`head`, `necklace`, `back`, `body`, `belt`, `hands`,
  `ring`, `bracelet`, `charm`) so your items share slots with other mods.
- An item goes in a slot by tag: `data/curios/tags/items/<slot>.json` (1.20.1) or
  `tags/item/<slot>.json` (1.21.1).
- Rendering: `CuriosRendererRegistry.register(item, () -> renderer)` in client setup,
  renderer implements `ICurioRenderer`; use its helpers
  (`followBodyRotations`, `translateIfSneaking`, `rotateIfSneaking`).
- Slot icon: 16x16 texture referenced by the slot JSON's `icon` field.

### Trinkets (Fabric 1.20.1 and 1.21.1)
- Slots: `data/trinkets/slots/<group>/<slot>.json`, entities in
  `data/trinkets/entities/`, items by tag `data/trinkets/tags/items/<group>/<slot>.json`
  (`tags/item/` on 1.21). Groups like `head`, `chest`, `legs`, `feet`, `hand`,
  `offhand`; slots like `chest/back`, `chest/necklace`, `hand/ring`, `legs/belt`.
- Rendering: `TrinketRendererRegistry.registerRenderer(item, renderer)`; helpers
  `TrinketRenderer.followBodyRotations`, `translateToFace`, `translateToChest`,
  `translateToRightArm`.

### Accessories (Fabric and NeoForge, Forge builds too; 1.20.1+)
- Multi-loader slot API with compatibility layers for Curios and Trinkets. Use it if
  you ship one codebase for Fabric and NeoForge. Slot and tag layout is close to the
  other two. Renderers: implement `AccessoryRenderer`, register in
  `AccessoriesRendererRegistry` (items without one get `DefaultAccessoryRenderer`);
  position with `transformToModelPart` / `transformToFace`. Curios and Trinkets items
  work under it through the separate Accessories Compatibility Layer mod.

## Capes, backpacks and other worn models

- Player render layers: add a `RenderLayer` to the player renderer
  (Forge/NeoForge `EntityRenderersEvent.AddLayers`, Fabric
  `LivingEntityFeatureRendererRegistrationCallback`) when the item is not in an
  accessory slot.
- Follow the body part's `ModelPart` transform (`body.translateAndRotate(pose)`), and
  check sneaking, swimming, elytra flight, riding and the first-person arm.
- Hide your cape when the player wears an elytra, or render it as the elytra does.
