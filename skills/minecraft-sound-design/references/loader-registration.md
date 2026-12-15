# Registering SoundEvents per loader

Same idea everywhere: one registered `SoundEvent` per id in `sounds.json`. A
registered id with no `sounds.json` entry plays silence and logs
"Unable to play unknown soundEvent". An entry with no registration works for
datapack/resource references and `/playsound`, but code can't reach it.

Use `createVariableRangeEvent` unless you have a reason not to: the hearing range
then follows volume (`16` blocks, or `16 * volume` if volume > 1).
`createFixedRangeEvent(id, range)` always uses the given range.

---

## Forge 1.20.1 (Mojang mappings)

```java
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(ForgeRegistries.SOUND_EVENTS, MyMod.MODID);

    public static final RegistryObject<SoundEvent> EMBER_DASH = register("ability.ember_dash");
    public static final RegistryObject<SoundEvent> EMBER_LOOP = register("ability.ember_dash.loop");
    public static final RegistryObject<SoundEvent> BELLOWS_BLOW = register("block.forge_bellows.blow");

    private static RegistryObject<SoundEvent> register(String name) {
        return SOUNDS.register(name, () ->
                SoundEvent.createVariableRangeEvent(new ResourceLocation(MyMod.MODID, name)));
    }
}
// mod constructor:
ModSounds.SOUNDS.register(FMLJavaModLoadingContext.get().getModEventBus());
```

Custom block sound set (sounds are registered later than `SoundType` is built,
so use the Forge supplier version):
```java
public static final SoundType BELLOWS = new ForgeSoundType(1.0F, 1.0F,
        ModSounds.BELLOWS_BREAK, ModSounds.BELLOWS_STEP, ModSounds.BELLOWS_PLACE,
        ModSounds.BELLOWS_HIT, ModSounds.BELLOWS_FALL);
```
Most blocks should just use a vanilla `SoundType` (`WOOD`, `STONE`, `METAL`,
`COPPER`, `AMETHYST`, `CHAIN`, `MUD_BRICKS`...). Only make a custom one when the
material really does not exist in vanilla.

Music disc (1.20.1):
```java
public static final RegistryObject<Item> MUSIC_DISC_EMBER_WALTZ = ITEMS.register("music_disc_ember_waltz",
        () -> new RecordItem(9, ModSounds.MUSIC_DISC_EMBER_WALTZ,
                new Item.Properties().stacksTo(1).rarity(Rarity.RARE), 154 * 20)); // length in ticks
```
Lang: `"item.mymod.music_disc_ember_waltz.desc": "Composer - Ember Waltz"`.

## NeoForge 1.21.1 (Mojang mappings)

```java
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, MyMod.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> EMBER_DASH = register("ability.ember_dash");

    private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
        return SOUNDS.register(name, () ->
                SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(MyMod.MODID, name)));
    }
}
// mod constructor (IEventBus modEventBus):
ModSounds.SOUNDS.register(modEventBus);
```
`DeferredHolder` is a `Holder<SoundEvent>`, so it can go straight into APIs that
take holders (jukebox songs, `SoundEvents`-style holder calls). `.get()` gives
the `SoundEvent`.

Custom block sound set: `net.neoforged.neoforge.common.util.DeferredSoundType`
(same constructor shape as Forge's `ForgeSoundType`).

Music disc (1.21+ is data-driven):
```json
// data/mymod/jukebox_song/ember_waltz.json
{
  "sound_event": "mymod:music_disc.ember_waltz",
  "description": { "translate": "jukebox_song.mymod.ember_waltz" },
  "length_in_seconds": 154.0,
  "comparator_output": 9
}
```
```java
public static final ResourceKey<JukeboxSong> EMBER_WALTZ = ResourceKey.create(Registries.JUKEBOX_SONG,
        ResourceLocation.fromNamespaceAndPath(MyMod.MODID, "ember_waltz"));

ITEMS.register("music_disc_ember_waltz", () -> new Item(new Item.Properties()
        .stacksTo(1).rarity(Rarity.RARE).jukeboxPlayable(EMBER_WALTZ)));
```
Lang: `"jukebox_song.mymod.ember_waltz": "Composer - Ember Waltz"`. Optionally add
the item to the `minecraft:creeper_drop_music_discs` item tag.

## Fabric 1.21.1

Register in `ModInitializer#onInitialize` (common side), before blocks/items that
use the sounds.

Mojang mappings (Loom `mappings loom.officialMojangMappings()`):
```java
public final class ModSounds {
    public static final SoundEvent EMBER_DASH = register("ability.ember_dash");

    private static SoundEvent register(String name) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(MyMod.MODID, name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }
    // for a Holder (jukebox songs etc.):
    // Holder.Reference<SoundEvent> h = Registry.registerForHolder(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));

    public static void init() {} // call from onInitialize to load the class
}
```

Yarn mappings, same thing:
```java
Identifier id = Identifier.of(MyMod.MOD_ID, name);
return Registry.register(Registries.SOUND_EVENT, id, SoundEvent.of(id));
// holder: Registry.registerReference(Registries.SOUND_EVENT, id, SoundEvent.of(id))
```
| Mojang | Yarn |
|---|---|
| `SoundSource.PLAYERS` | `SoundCategory.PLAYERS` |
| `SimpleSoundInstance.forUI` | `PositionedSoundInstance.master` |
| `AbstractTickableSoundInstance` | `MovingSoundInstance` |
| `level.playSound(null, ...)` | `world.playSound(null, ...)` |
| `SoundType` | `BlockSoundGroup` |

Custom block sound set on Fabric: just `new SoundType(...)` /
`new BlockSoundGroup(...)` after the sounds are registered (static init order:
call `ModSounds.init()` before `ModBlocks.init()`).

Music disc on Fabric 1.21.1: same `jukebox_song` JSON as NeoForge, and
`new Item.Properties().jukeboxPlayable(KEY)` (Yarn: `new Item.Settings().jukeboxPlayable(KEY)`).

## MCreator

MCreator's Sound manager writes `sounds.json` and registration for you. It does
**not** force subtitles or variants:
- fill in the subtitle field for every sound;
- import 3-4 files into one sound element instead of one file per element;
- import mono files (convert first, see `audio-production.md`);
- choose the category per sound in the procedure block, not "master" everywhere.

## Common registration bugs AI code makes

- Event id in Java (`"ember_dash"`) differs from `sounds.json` (`"ability.ember_dash"`) → silence + log warning.
- Registering in a client-only class → crash on dedicated server.
- `new SoundEvent(...)` constructor (removed long ago) or `SoundEvent.of` on Mojang mappings.
- Forgetting to register the `DeferredRegister` on the mod bus.
- Building a `SoundType` with `.get()` on a `RegistryObject` in a static field → "Registry Object not present" crash on Forge/NeoForge. Use `ForgeSoundType` / `DeferredSoundType`.
