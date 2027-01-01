# Blocks and block entities

## Use

`use(...)` is two methods. First the one with the stack, then the one with the bare hand:

```java
protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit)
protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit)
```

- The block only opens a menu or toggles: `useWithoutItem`.
- It looks at the item: `useItemOn`. For "nothing for me, go on": `PASS_TO_DEFAULT_BLOCK_INTERACTION`, then `useWithoutItem` runs. `SKIP_DEFAULT_BLOCK_INTERACTION` goes on to the item's own use.
- The old one ran for each hand. `useWithoutItem` runs once, for the main hand.

`NetworkHooks.openScreen(player, provider, pos)` is `player.openMenu(provider, pos)`.

## Codec

Every class that extends `BaseEntityBlock`, `HorizontalDirectionalBlock`, `BushBlock`, `FallingBlock` ... needs:

```java
public static final MapCodec<VatBlock> CODEC = simpleCodec(VatBlock::new);
@Override protected MapCodec<? extends BaseEntityBlock> codec() { return CODEC; }
```

With more in the constructor than `Properties`: a `RecordCodecBuilder.mapCodec(...)`. The game itself does not read it in 1.21.1. `simpleCodec(p -> new VatBlock())` is enough for a block with a no-argument constructor.

## Block entity

`load(tag)` is `loadAdditional(tag, registries)`, `saveAdditional(tag, registries)`, `getUpdateTag(registries)`. `ItemStackHandler.serializeNBT(registries)`. `ContainerHelper.saveAllItems(tag, list, registries)`.

If the item keeps the content when broken: `collectImplicitComponents` and `applyImplicitComponents`, and `minecraft:copy_components` in the loot table. Without that, `copy_nbt` tables must become `copy_custom_data` (see `resources.md`).

`getRenderBoundingBox` moved to the renderer: `BlockEntityRenderer.getRenderBoundingBox(T)`.

## Plants

`FlowerBlock(MobEffects.X, seconds, properties)`: the number is seconds, as before (the script turns the supplier into the holder). `FlowerPotBlock` as before. `IPlantable`, `canSustainPlant` with a plant: now `canSustainPlant(state, level, pos, facing, plantState)` returning `TriState`. A mod soil: the tags `minecraft:dirt` or an override that returns `TriState.TRUE`.

## Trees

`AbstractTreeGrower` is `TreeGrower`, a final object:

```java
public static final TreeGrower ASH = new TreeGrower("mymod:ash", Optional.empty(), Optional.of(ModFeatures.ASH_KEY), Optional.empty());
```

Order: 2x2 tree, normal tree, tree with flowers near it.

## Fluids

`LiquidBlock(FlowingFluid, Properties)` and `BucketItem(Fluid, Properties)` take the thing, not a supplier: `ModFluids.BRINE.get()` works as long as it stands inside the `register(..., () -> ...)`. `IClientFluidTypeExtensions` goes into `RegisterClientExtensionsEvent.registerFluidType(...)`, not into `initializeClient`. `FluidStack` has components, `FluidStack.isFluidEqual` is `isSameFluidSameComponents`.

## Small

- `BlockBehaviour.Properties.copy(X)` is `ofLegacyCopy(X)`, which copies what the old one did. `ofFullCopy(X)` copies all (jump factor, suffocation, spawning and view rules too).
- `isPathfindable(state, type)`: two parameters.
- `playerWillDestroy` returns the state.
- Ores: Forge gave the experience of an ore also for the wrong tool, NeoForge only when the block drops something. Nothing to do, but players can notice it.
- Many methods are `protected` now: call `state.onRemove(...)`, not `block.onRemove(...)`.
- `getCloneItemStack(LevelReader level, BlockPos pos, BlockState state)`.
- `appendHoverText(ItemStack, Item.TooltipContext, List<Component>, TooltipFlag)`.

Sources: docs 1.21.1 `blocks`, `blockentities`, `items/interactionpipeline`; NeoForge news 20.3 (5 Dec 2023), 20.5 (23 Apr 2024); primer 1.20.5; `TreeGrower`, `LiquidBlock`, `FlowerBlock` in the 1.21.1 jar.
