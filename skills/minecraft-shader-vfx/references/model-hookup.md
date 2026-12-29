# Hooking it up

## Files that belong together

`Fx` (list of shaders), `FxColor`, `FxRenderTypes`, `FxBaked`, `VfxShaders` and `ShaderPacks` are always needed. Then per effect:
`OvertakeLayer` + `FxParts` (flash, frost, burn, shadow), `DissolveLayer` + `FxParts`, `GeoOvertakeLayer`, `GeoDissolvingRenderer`,
`FxItemRenderer` + `SpriteQuads`, `VeinBlockRenderer`, `AbilityIcon`, `FxBufferSource` + `DissolveOthers`.
Delete the enum rows you do not use, or the log reports their missing files at every start.

## Per loader

| | Forge 1.20.1 | NeoForge 1.21.1 | Fabric 1.21.1 |
|---|---|---|---|
| Shaders | registered by `VfxShaderEvents` | the same | `VfxShadersFabric` |
| Layer on a foreign mob | `EntityRenderersEvent.AddLayers`, `getRenderer(type)` | the same | `LivingEntityFeatureRendererRegistrationCallback` |
| Layer on players | `getSkin("default")`, `getSkin("slim")` | `getSkin(PlayerSkin.Model.WIDE)` and `SLIM` | same callback, `PlayerRenderer` |
| Item renderer | `Item.initializeClient`, `IClientItemExtensions.getCustomRenderer` | `RegisterClientExtensionsEvent.registerItem` | `BuiltinItemRendererRegistry` |
| Extra model | `ModelEvent.RegisterAdditional`, plain id | same event, `ModelResourceLocation.standalone(id)` | `ModelLoadingPlugin`, `addModels(id)` |
| Swap a foreign mob's buffers | `RenderLivingEvent.Pre`, cancel, draw again | the same | mixin at the head of `LivingEntityRenderer.render` |
| `RenderType.create` | open | open | opened by Fabric API |

1.20.1 models take the colour as four floats, 1.21.1 as one ARGB int. Floats are cut to bytes, so `FxColor.r/g/b` add half a step.

## The item's model files

`models/item/ember_blade.json`: the item. `minecraft:builtin/entity` is what makes the game call the renderer.
Copy the `display` block of `minecraft:item/handheld`, or the sword sits wrong in the hand.

```json
{ "parent": "minecraft:builtin/entity", "gui_light": "front", "display": { "...": "copied from item/handheld" } }
```

`models/item/ember_blade_flat.json`: the sprite as usual, registered as an extra model.

```json
{ "parent": "minecraft:item/handheld", "textures": { "layer0": "examplemod:item/ember_blade" } }
```

One renderer covers every place an item can be. In first person, third person, GUI, ground and frame the display transform is already
applied when `renderByItem` runs. In the GUI there is no fog and light is full. With a shader pack on, the GUI still allows
the custom shader and the hand does not: `FxItemRenderer` tests `context == GUI`.

## Access lines for `FxBufferSource`

NeoForge and Forge: `accesstransformer.cfg` in the loader's folder, to put into `META-INF`. Fabric:
`examplemod.accesswidener` (Mojang mappings) and the mixin in the mixins JSON under `client`. Nothing else here needs them.

## GeckoLib 4

- Classes: `java/geckolib-1.20.1/` or `java/geckolib-1.21.1/`. Copy them only into a mod that depends on GeckoLib.
- Texture and texels work as on vanilla models: `getTextureResource(animatable)`.
- 1.20.1 has `core.animatable.GeoAnimatable` and `core.object.Color` and passes four floats, 1.21.1 drops `core` and passes one int.
- `reRender` keeps the pose, so a layer lands exactly on the model.
- Null from `getRenderType` is safe in 1.21.1 (it checks), and not in 1.20.1 (it asks for a buffer anyway). `GeoDissolvingRenderer` avoids
  it by changing the base pass.
- Box UV and per-face UV both work. Two bones that use the same texels need the seed per bone.
- `GeoArmorRenderer` and `GeoItemRenderer` accept the same layers. A Gecko item has its own texture and no atlas, so
  `item_charge` does not fit: draw an order mask and use the `block_veins` idea.

## Armor

Vanilla armor is a layer with its own texture and no hurt overlay. To cover it, draw the armor model again with
`FxRenderTypes.armor(fx, armorTexture)`; the plain type would fight with the armor's forward offset. NeoForge and Forge give you
the model through `getHumanoidArmorModel`, Fabric through `ArmorRenderer`. Often simpler and better: freeze the skin
and leave the armor alone.

## Yarn names

| Mojang | Yarn 1.21.1 |
|---|---|
| `RenderType`, `RenderType.create` | `RenderLayer`, `RenderLayer.of` |
| `RenderType.CompositeState` | `RenderLayer.MultiPhaseParameters` |
| `RenderStateShard` | `RenderPhase` |
| `ShaderStateShard`, `TextureStateShard` | `RenderPhase.ShaderProgram`, `RenderPhase.Texture` |
| `NO_CULL`, `LIGHTMAP`, `OVERLAY` | `DISABLE_CULLING`, `ENABLE_LIGHTMAP`, `ENABLE_OVERLAY_COLOR` |
| `ShaderInstance` | `ShaderProgram` |
| `NEW_ENTITY` | `POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL` |
| `MultiBufferSource`, `PoseStack` | `VertexConsumerProvider`, `MatrixStack` |
| `RenderLayer` (the layer class) | `FeatureRenderer` |
| `dragonExplosionAlpha`, `entityDecal` | `getEntityAlpha`, `getEntityDecal` |
| `OverlayTexture.NO_OVERLAY` | `OverlayTexture.DEFAULT_UV` |
| `ResourceLocation` | `Identifier` |

Careful: `RenderLayer` means two different classes in the two mappings.

## When something is wrong

| You see | Cause |
|---|---|
| Mob fully dissolved or frozen at once | a pass drew with colour -1: progress reads as 1.0. The effect type was used without `FxColor` |
| All mobs change together | progress was put into a uniform |
| Pattern swims while walking | pattern coordinate is not the texture's texel |
| Solid body behind the holes | the normal pass is still drawn, or a glow layer is |
| Effect missing on an item | drawn before the item's fixed buffer: replace the pass |
| Nothing at all, no error | shader pack on and no fallback path |
| Baked stage is purple and black | `bake_entity_sheets.py` not run, or the texture path does not end in `.png` |
| Black channels on a block | light was taken inside the block |
| Stretched or scrambled model in 1.20.1 | `attributes` missing in the JSON |
