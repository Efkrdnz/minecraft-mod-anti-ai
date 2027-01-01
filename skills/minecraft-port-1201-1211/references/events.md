# Events, main class, sides

Two buses, as before. Mod bus: the bus that the constructor gets, for registering things and set-up. Game bus: `NeoForge.EVENT_BUS`.

## Main class

```java
@Mod(MyMod.ID)
public class MyMod {
    public MyMod(IEventBus modBus, ModContainer container) {
        ModItems.ITEMS.register(modBus);
        container.registerConfig(ModConfig.Type.COMMON, MyConfig.SPEC);
    }
}
```

`FMLJavaModLoadingContext` is gone. Code in other classes that asked for the bus gets it as a parameter. A config screen: `container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new)`, in a class with `@Mod(value = MyMod.ID, dist = Dist.CLIENT)`.

New rules that stop the game at the start, and all of them are mistakes that Forge swallowed:

- `register(object)` needs at least one `@SubscribeEvent` method in it. Instance methods for an object, static methods for a class. Not mixed.
- A listener for an abstract event (`PlayerTickEvent`, `RenderLivingEvent`, `LivingDamageEvent`) is an error: take `.Pre` or `.Post`.
- A mod bus event on the game bus is an error, and the other way round.
- No `@SubscribeEvent` in a superclass of the registered class.

## Ticks

`TickEvent` with its phase is one class for each kind, with `.Pre` (was START) and `.Post` (was END): `PlayerTickEvent`, `LevelTickEvent`, `ServerTickEvent`, `EntityTickEvent`, `ClientTickEvent`, `RenderFrameEvent`. `event.player` is `getEntity()`, `event.level` is `getLevel()`, `event.side` is asked at the level.

The script leaves a listener alone that never asked for the phase: it ran twice per tick. Counters in it ran at double speed. To keep what players know, use `.Post` and halve the numbers; or keep the speed the author wanted. Ask when it is a balance value, and write it down.

`LivingTickEvent` is `EntityTickEvent.Pre`, for every entity: `if (!(event.getEntity() instanceof LivingEntity living)) return;`. The old one could be cancelled to freeze a mob, `.Pre` still can.

## Damage

| Forge 1.20.1 | NeoForge 1.21.1 | Moment |
|---|---|---|
| `LivingAttackEvent` | `LivingIncomingDamageEvent` | before everything, cancellable |
| `ShieldBlockEvent` | `LivingShieldBlockEvent` | after it |
| `LivingHurtEvent` | `LivingIncomingDamageEvent` | was after shield and hurt time, before armour |
| `LivingDamageEvent` | `LivingDamageEvent.Pre` | after armour and effects, before absorption |
| none | `LivingDamageEvent.Post` | health is already lower, read only |

The script turned `LivingHurtEvent` into `LivingIncomingDamageEvent`. Decide for each listener what it does:

- **Changes the amount** (`setAmount`): stays there. Armour still comes after it.
- **Does something because of the hit** (heals the attacker, spawns, plays, sets on fire, counts): move it to `LivingDamageEvent.Post`. Otherwise it also fires for blocked hits and for hits inside the half second of hurt time.
  `getNewDamage()` there is what is left after armour, the old `getAmount()` was before it. If the number is used (life steal), add back what the target's protection took:

  ```java
  float amount = event.getNewDamage();
  for (var part : List.of(Reduction.ARMOR, Reduction.ENCHANTMENTS, Reduction.MOB_EFFECTS, Reduction.ABSORPTION)) amount += event.getReduction(part);   // DamageContainer.Reduction
  ```
- **Reduces armour's part**: `event.addReductionModifier(DamageContainer.Reduction.ARMOR, (container, reduction) -> ...)`.

`LivingDamageEvent.Pre` can not be cancelled: `setNewDamage(0)`.

## Posting

`if (bus.post(event))` is `if (bus.post(event).isCanceled())`. An own event: `extends Event implements ICancellableEvent` in place of `@Cancelable`.

## Results

`Event.Result` is gone. Each event has its own:

| Event | Was | Is |
|---|---|---|
| `CriticalHitEvent` | `setResult(ALLOW)`, `getResult()` | `setCriticalHit(true)`, `isCriticalHit()` |
| `EntityItemPickupEvent` | | `ItemEntityPickupEvent.Pre` with `setCanPickup(TriState.TRUE)`; `.Post` for what `PlayerEvent.ItemPickupEvent` was |
| `MobEffectEvent.Applicable` | `DENY` | `Result.DO_NOT_APPLY` |
| `MobSpawnEvent.PositionCheck` | `ALLOW`, `DENY` | `Result.SUCCEED`, `Result.FAIL` |
| `PlayerInteractEvent.RightClickBlock` | `setUseBlock(ALLOW)`, `DENY` | `setUseBlock(TriState.TRUE)`, `FALSE` (`net.neoforged.neoforge.common.util`) |
| `LivingDropsEvent` | `getLootingLevel()` | see `enchantments.md`, Level |
| `BlockEvent.CropGrowEvent.Pre` | `setResult(DENY)` | `CropGrowEvent.Pre.Result.DO_NOT_GROW` |

## Sides

`DistExecutor` is gone: `if (FMLEnvironment.dist.isClient()) ClientThings.open();`. Keep client classes in a class of their own. A field, a parameter or a superclass of a client type in a common class still crashes a dedicated server, so start one once (`gradlew runServer`).

`EventBusSubscriber` is a top class now, `bus = EventBusSubscriber.Bus.GAME` is the default. `value = Dist.CLIENT` as before.

Sources: NeoForge news "Event system changes in NeoForge 20.2" (30 Oct 2023), "NeoForge 21.0 for Minecraft 1.21" (13 June 2024); docs 1.21.1 `concepts/events`, `concepts/sides`; `DamageContainer.java`, `LivingIncomingDamageEvent.java`, `CriticalHitEvent.java` in branch 1.21.1.
