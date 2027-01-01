# Entities and dimensions

## Size

`getDimensions(pose)` is final in living entities: override `getDefaultDimensions(pose)`. `getStandingEyeHeight` is gone: `EntityType.Builder.eyeHeight(1.2f)`, or `.withEyeHeight(...)` on the `EntityDimensions`. `getPassengersRidingOffset`, `getMyRidingOffset`: `.passengerAttachments(height)`, `.ridingOffset(...)` on the builder. Heights are from the feet. Look at the entity in the game with F3+B.

The step height is the attribute `Attributes.STEP_HEIGHT`: `.add(Attributes.STEP_HEIGHT, 1.0)` in the entity's attributes for the old `setMaxUpStep(1)`.

## Mob type

`getMobType()` is gone. Entity type tags: `data/minecraft/tags/entity_type/undead.json`, `arthropod.json`, `aquatic.json`, `illager.json`. In code: `entity.getType().is(EntityTypeTags.UNDEAD)`.

## Spawn

- Egg: `new DeferredSpawnEggItem(ModEntities.CRAB, 0xAA3311, 0x552200, new Item.Properties())`, name as before (`ForgeSpawnEggItem`).
- Rules: `SpawnPlacementRegisterEvent` is `RegisterSpawnPlacementsEvent` with `SpawnPlacementTypes.ON_GROUND`.
- `finalizeSpawn(level, difficulty, reason, groupData)`: four parameters, the last tag is gone.
- `checkSpawnRules`, attributes event as before. Extra spawn data: `IEntityAdditionalSpawnData` is `IEntityWithComplexSpawn` with a `RegistryFriendlyByteBuf`, and `getAddEntityPacket` can go away.

## Small

- `defineSynchedData(SynchedEntityData.Builder builder)`: `builder.define(KEY, value)` in place of `entityData.define`, and `super.defineSynchedData(builder)`.
- `EntityDataSerializers` own ones: `NeoForgeRegistries.ENTITY_DATA_SERIALIZERS`.
- `setSecondsOnFire(4)` is `igniteForSeconds(4)`.
- `setTame(true)` is `setTame(true, true)`: the second says whether the tamed attributes are set.
- `dropCustomDeathLoot(ServerLevel, DamageSource, boolean)`: no looting number, ask the weapon.
- `getDefaultLootTable()` returns a `ResourceKey<LootTable>`.
- `doEnchantDamageEffects`, `getDamageBonus` in `doHurtTarget`: `EnchantmentHelper.modifyDamage(level, weapon, target, source, damage)` and `doPostAttackEffects(level, target, source)`.
- `getGravity()` of a projectile is `protected double getDefaultGravity()`. `getAddEntityPacket()` with `NetworkHooks` can be deleted: every entity is sent without it.
- Arrows: the constructors take the pickup stack and the weapon: `super(TYPE, shooter, level, pickup, weapon)`. `getDefaultPickupItem()` must return a stack that is not empty.
- `MobEffect.applyEffectTick` returns a boolean: false ends the effect. `isDurationEffectTick` is `shouldApplyEffectTickThisTick`.
- `Attributes.STEP_HEIGHT` is an attribute, `ForgeMod.STEP_HEIGHT_ADDITION` was an addition to 0.6.
- `ForgeMod.ENTITY_GRAVITY` is `Attributes.GRAVITY`, `SWIM_SPEED` is `NeoForgeMod.SWIM_SPEED`.
- The scale of a player or mob can change (`Attributes.SCALE`): a renderer that draws own things at an entity multiplies with `entity.getScale()`.

## Dimensions

`ITeleporter` is gone:

```java
entity.changeDimension(new DimensionTransition(targetLevel, position, speed, yRot, xRot, DimensionTransition.DO_NOTHING));
```

`canChangeDimensions(from, to)`. An own portal block implements `Portal` (`getPortalDestination`), and calls `entity.setAsInsidePortal(this, pos)` in `entityInside`.

`SavedData`: `level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(MyData::new, MyData::load), "mymod_data")`, with `load(CompoundTag, HolderLookup.Provider)` and `save(CompoundTag, HolderLookup.Provider)`. The factory without a third part is right for a mod: no old data fixer touches it.

Sources: docs 1.21.1 `networking/entities`, `datastorage/saveddata`; NeoForge news 20.5, 21.0; primers 1.20.5, 1.21; `EntityType.Builder`, `LivingEntity`, `Entity` in the 1.21.1 jar.
