# Entity registration, renderers, model layers and GeckoLib by loader

Example mob: `bog_lurker`, modid `mymod`. Mojang mappings for Forge and NeoForge,
Yarn for Fabric (default). APIs move between versions: **check signatures in
your workspace** (go to definition) and copy what vanilla does for a similar mob
in the same version.

## 0. Same on every loader

- Model class: `createBodyLayer()` returning `LayerDefinition.create(mesh, 64, 32)`.
  The two numbers must equal the PNG size. Wrong numbers = stretched texels.
- Box UV: `CubeListBuilder.create().texOffs(u, v).addBox(x, y, z, w, h, d)`,
  whole numbers only. `CubeDeformation` only for overlay layers.
- Texture at `assets/mymod/textures/entity/bog_lurker.png`, eyes layer at
  `.../bog_lurker_eyes.png`.
- Emissive eyes: an `EyesLayer` (Yarn: `EyesFeatureRenderer`) with
  `RenderType.eyes(tex)` (Yarn: `RenderLayer.getEyes(tex)`). This is what spiders
  and endermen use. No shader.
- Spawn egg item model (1.20.1 and 1.21.1):
  `{"parent": "minecraft:item/template_spawn_egg"}`. The egg is tinted from the
  two colors you pass; you do not draw an egg texture on these versions.

## 1. Forge 1.20.1

```java
// registration
public static final DeferredRegister<EntityType<?>> ENTITIES =
        DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MyMod.MODID);
public static final RegistryObject<EntityType<BogLurker>> BOG_LURKER = ENTITIES.register("bog_lurker",
        () -> EntityType.Builder.of(BogLurker::new, MobCategory.MONSTER)
                .sized(0.8F, 1.2F).clientTrackingRange(8).build("bog_lurker"));

public static final RegistryObject<Item> BOG_LURKER_EGG = ITEMS.register("bog_lurker_spawn_egg",
        () -> new ForgeSpawnEggItem(BOG_LURKER, 0x4A5A2C, 0xC9B84A, new Item.Properties()));

// mod bus
@SubscribeEvent public static void attributes(EntityAttributeCreationEvent e) {
    e.put(BOG_LURKER.get(), BogLurker.createAttributes().build());
}
@SubscribeEvent public static void spawns(SpawnPlacementRegisterEvent e) {
    e.register(BOG_LURKER.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            Monster::checkMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
}

// client, mod bus, Dist.CLIENT
public static final ModelLayerLocation LAYER =
        new ModelLayerLocation(new ResourceLocation(MyMod.MODID, "bog_lurker"), "main");

@SubscribeEvent public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e) {
    e.registerLayerDefinition(LAYER, BogLurkerModel::createBodyLayer);
}
@SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
    e.registerEntityRenderer(BOG_LURKER.get(), BogLurkerRenderer::new);
}
```

```java
public class BogLurkerRenderer extends MobRenderer<BogLurker, BogLurkerModel<BogLurker>> {
    static final ResourceLocation TEX = new ResourceLocation(MyMod.MODID, "textures/entity/bog_lurker.png");
    public BogLurkerRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new BogLurkerModel<>(ctx.bakeLayer(LAYER)), 0.5F); // 0.5 = shadow radius, match the hitbox
        addLayer(new BogLurkerEyesLayer<>(this));
    }
    @Override public ResourceLocation getTextureLocation(BogLurker e) { return TEX; }
}

public class BogLurkerEyesLayer<T extends BogLurker, M extends BogLurkerModel<T>> extends EyesLayer<T, M> {
    static final RenderType EYES = RenderType.eyes(new ResourceLocation(MyMod.MODID, "textures/entity/bog_lurker_eyes.png"));
    public BogLurkerEyesLayer(RenderLayerParent<T, M> p) { super(p); }
    @Override public RenderType renderType() { return EYES; }
}
```

- Biome spawns: biome modifier JSON `forge:add_spawns` in
  `data/mymod/forge/biome_modifier/`.
- Spawn egg in a creative tab: `BuildCreativeModeTabContentsEvent`.
- Custom boss bar art: `CustomizeGuiOverlayEvent.BossEventProgress`.

## 2. NeoForge 1.21.1

Same shape as Forge, new names:

```java
public static final DeferredRegister<EntityType<?>> ENTITIES =
        DeferredRegister.create(Registries.ENTITY_TYPE, MyMod.MODID);
public static final DeferredHolder<EntityType<?>, EntityType<BogLurker>> BOG_LURKER = ENTITIES.register("bog_lurker",
        () -> EntityType.Builder.of(BogLurker::new, MobCategory.MONSTER)
                .sized(0.8F, 1.2F).eyeHeight(1.0F).clientTrackingRange(8).build("bog_lurker"));

public static final DeferredItem<Item> BOG_LURKER_EGG = ITEMS.register("bog_lurker_spawn_egg",
        () -> new DeferredSpawnEggItem(BOG_LURKER, 0x4A5A2C, 0xC9B84A, new Item.Properties()));

// mod bus: EntityAttributeCreationEvent (same as Forge)
@SubscribeEvent public static void spawns(RegisterSpawnPlacementsEvent e) {
    e.register(BOG_LURKER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            Monster::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.REPLACE);
}

// client: net.neoforged.neoforge.client.event.EntityRenderersEvent, same two events as Forge
public static final ModelLayerLocation LAYER =
        new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(MyMod.MODID, "bog_lurker"), "main");
```

- `@EventBusSubscriber(modid = MyMod.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)`
  for the client class.
- Renderer, model and `EyesLayer` code are the same as 1.20.1 except
  `ResourceLocation.fromNamespaceAndPath(...)` (the constructor is private in 1.21).
- Biome spawns: `neoforge:add_spawns` biome modifier in
  `data/mymod/neoforge/biome_modifier/`.
- Custom boss bar art: `CustomizeGuiOverlayEvent.BossEventProgress` on the game bus.
- 1.21.2+ changes entity rendering to render states; code here is for 1.21.1.

## 3. Fabric 1.21.1 (Yarn)

```java
// common initializer
public static final EntityType<BogLurker> BOG_LURKER = Registry.register(Registries.ENTITY_TYPE,
        Identifier.of(MyMod.MODID, "bog_lurker"),
        EntityType.Builder.create(BogLurker::new, SpawnGroup.MONSTER)
                .dimensions(0.8F, 1.2F).eyeHeight(1.0F).maxTrackingRange(8).build("bog_lurker"));

public static final Item BOG_LURKER_EGG = Registry.register(Registries.ITEM,
        Identifier.of(MyMod.MODID, "bog_lurker_spawn_egg"),
        new SpawnEggItem(BOG_LURKER, 0x4A5A2C, 0xC9B84A, new Item.Settings()));

FabricDefaultAttributeRegistry.register(BOG_LURKER, BogLurker.createAttributes());
BiomeModifications.addSpawn(BiomeSelectors.includeByKey(BiomeKeys.SWAMP),
        SpawnGroup.MONSTER, BOG_LURKER, 40, 1, 2);
// spawn rules: SpawnRestriction.register(...) - check the 1.21.1 signature (SpawnLocationTypes.ON_GROUND)

// ClientModInitializer
public static final EntityModelLayer LAYER = new EntityModelLayer(Identifier.of(MyMod.MODID, "bog_lurker"), "main");
EntityModelLayerRegistry.registerModelLayer(LAYER, BogLurkerModel::getTexturedModelData);
EntityRendererRegistry.register(BOG_LURKER, BogLurkerRenderer::new);
```

- Yarn names: `MobEntityRenderer`, `EntityRendererFactory.Context`,
  `ctx.getPart(LAYER)`, `TexturedModelData.of(modelData, 64, 32)`,
  `EyesFeatureRenderer`, `RenderLayer.getEyes(id)`.
- With `officialMojangMappings()` in Loom, use the Mojmap names from the Forge
  section instead.
- Custom boss bar art: mixin into `BossBarHud` (no event).

## 4. GeckoLib

| Minecraft / loader | Artifact (check the newest 4.x build on the GeckoLib wiki) |
|---|---|
| Forge 1.20.1 | `software.bernie.geckolib:geckolib-forge-1.20.1:4.x.x` |
| NeoForge 1.21.1 | `software.bernie.geckolib:geckolib-neoforge-1.21.1:4.x.x` |
| Fabric 1.21.1 | `software.bernie.geckolib:geckolib-fabric-1.21.1:4.x.x` |

Maven: `https://dl.cloudsmith.io/public/geckolib3/geckolib/maven/`. GeckoLib 5
targets newer Minecraft versions and changed the renderer API; do not mix 4.x
docs with 5.x code. Add it as a dependency in `mods.toml` /
`neoforge.mods.toml` / `fabric.mod.json` too.

```java
public class BogLurker extends Monster implements GeoEntity {
    // names exactly as in assets/mymod/animations/entity/bog_lurker.animation.json
    private static final RawAnimation IDLE   = RawAnimation.begin().thenLoop("animation.bog_lurker.idle");
    private static final RawAnimation WALK   = RawAnimation.begin().thenLoop("animation.bog_lurker.walk");
    private static final RawAnimation ATTACK = RawAnimation.begin().thenPlay("animation.bog_lurker.attack");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar c) {
        c.add(new AnimationController<>(this, "main", 4, state -> {   // 4-tick blend, not 20
            if (state.isMoving()) {
                double speed = getDeltaMovement().horizontalDistance() * 20; // blocks per second
                state.getController().setAnimationSpeed(Mth.clamp(speed / 2.5, 0.6, 1.6));
                return state.setAndContinue(WALK);
            }
            state.getController().setAnimationSpeed(1.0);
            return state.setAndContinue(IDLE);
        }).triggerableAnim("attack", ATTACK));
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }
}

// renderer: head bone named "head" follows look direction
public class BogLurkerRenderer extends GeoEntityRenderer<BogLurker> {
    public BogLurkerRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new DefaultedEntityGeoModel<>(ResourceLocation.fromNamespaceAndPath(MyMod.MODID, "bog_lurker"), true));
        addRenderLayer(new AutoGlowingGeoLayer<>(this)); // uses bog_lurker_glowmask.png, only the eye pixels
    }
}
```

- Files: `geo/entity/bog_lurker.geo.json`, `animations/entity/bog_lurker.animation.json`,
  `textures/entity/bog_lurker.png` (`DefaultedEntityGeoModel` builds these paths).
- On 1.20.1 use `new ResourceLocation(...)`.
- Trigger the attack from the server: `triggerAnim("main", "attack")`, and
  still delay damage to the hit frame (see `animation-timing.md`).
- Transition ticks: 2-6 between idle and walk. 20+ makes everything mushy.

## 5. MCreator

- Import the Blockbench model through "Import Java model" (or the GeckoLib
  plugin for animated models). Keep the texture size the model was built for.
- Use MCreator's model animation fields for leg swing instead of custom sine
  procedures on the whole body.
- Boss bar: the living entity element has a boss bar option; pick a color and
  notch style that match the boss.
