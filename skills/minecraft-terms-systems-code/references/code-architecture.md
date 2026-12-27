# Mod architecture terms

Class names are Mojang mappings. Versions: F = Forge 1.20.1, N = NeoForge 1.21.1, Fa = Fabric 1.21.1.
Ranked by how often the word fixes a real problem.

### Server-authoritative (never trust the client) `general`
**TR:** sunucu otoriteli, istemciye güvenme
- **Meaning:** The server decides what happened. The client only asks and shows.
- **What it changes:** Removes packets like "deal 20 damage to entity 57", which let anyone cheat.
- **Prompt line:** "Server-authoritative: the key press sends only the ability slot number. The server checks cooldown, mana, item in hand, range and line of sight, then acts and sends the result back."
- **In Minecraft:** Handler checks on every client-to-server payload: entity exists, within reach, chunk loaded, value in range. Forge's docs warn that a trusted block position can force chunk loading, so check `level.hasChunkAt(pos)`.
- **Overuse:** Cosmetic things (particles, camera, HUD) can stay client-only.

### Logical side and physical side `minecraft`
**TR:** mantıksal taraf / fiziksel taraf (istemci-sunucu)
- **Meaning:** Physical: which program runs. Logical: who runs game logic. Single player has both logical sides in one program.
- **What it changes:** Fixes the two classic AI bugs: logic that runs twice, and a crash on dedicated servers.
- **Prompt line:** "For each class say which side it runs on. Game logic only when `!level.isClientSide()`. Nothing outside the `client` package may import `net.minecraft.client`."
- **In Minecraft:** `level.isClientSide()` is the logical check. Physical: `FMLEnvironment.dist` and `@Mod(dist = Dist.CLIENT)` (N), `DistExecutor` (F), the `client` entrypoint and split source sets (Fa).
- **Overuse:** Do not wrap everything in side checks. Clear packages make most of them unnecessary.

### Data-driven `general`
**TR:** veri odaklı, JSON ile tanımlanan
- **Meaning:** Content and numbers live in data files, the code only reads them.
- **What it changes:** Pack makers can rebalance the mod, and adding spell 12 needs a JSON file, not a class.
- **Prompt line:** "Make spells data-driven: a codec-backed record with damage, cooldown_ticks, mana and element, loaded from `data/<ns>/<modid>/spell/*.json`. `/reload` or a world reload must pick up changes. No spell numbers in Java."
- **In Minecraft:** Recipes, loot, tags, advancements, damage types; from 1.21 also enchantments. For your own types see datapack registry.
- **Overuse:** Two items with fixed behaviour do not need a format. Behaviour itself is usually better in Java.

### Tag and common tag `minecraft`
**TR:** etiket (tag), ortak etiket
- **Meaning:** A named list of items, blocks, entities and so on, kept in JSON.
- **What it changes:** Replaces `if (item == Items.IRON_INGOT || ...)` and makes other mods' items work without extra code.
- **Prompt line:** "No hard-coded item or block lists. Create the tags `<modid>:frost_immune` and `<modid>:altar_fuel`, check them with `state.is(...)` and `stack.is(...)`, and use common tags such as `#c:ingots/copper` in recipes."
- **In Minecraft:** Common namespace is `c:` on N and Fa, `forge:` on F. Folders are `tags/item`, `tags/block` in 1.21+, `tags/items`, `tags/blocks` in 1.20.1. Names are plural, with the material in a subfolder.
- **Overuse:** A check for your own single item does not need a tag.

### Data components and NBT `minecraft`
**TR:** veri bileşenleri (data component) / NBT
- **Meaning:** Since 1.20.5 item stack data is typed components instead of a free NBT tag.
- **What it changes:** Stops AI from writing 1.20.1 code (`stack.getOrCreateTag()`) in a 1.21.1 mod.
- **Prompt line:** "1.21.1: store charge as a data component. A record with a `Codec` and a `StreamCodec`, registered, changed only by `stack.set` or `stack.update`. No CompoundTag on stacks."
- **In Minecraft:** `DataComponentType`, `.persistent(codec)`, `.networkSynchronized(streamCodec)`. Values must be immutable with correct `equals` and `hashCode`; records are. On F 1.20.1 NBT is correct: put the keys in constants and one accessor class.
- **Overuse:** Do not make one component per tiny flag that is always changed together.

### Data attachment and capability `minecraft`
**TR:** veri eki (attachment) / yetenek (capability)
- **Meaning:** An attachment stores extra data on an entity, chunk or block entity. A capability offers behaviour (an inventory, energy) to other mods.
- **What it changes:** Player mana is stored on the player and survives restarts, instead of sitting in a static map.
- **Prompt line:** "Store mana as a data attachment on the player: codec, copied on death, synced only to the owner and only when it changes."
- **In Minecraft:** N: `AttachmentType.builder(...).serialize(codec).copyOnDeath()`, and you send the sync packet yourself. Fa: `AttachmentRegistry` with `persistent`, `copyOnDeath` and `syncWith` (present in Fabric API 0.110.0+1.21.1). F: capability with `AttachCapabilitiesEvent`, copied in `PlayerEvent.Clone`, no automatic sync. On N, capabilities are now only for behaviour.
- **Overuse:** Item stacks use data components in 1.21. World-wide data uses SavedData.

### SavedData `minecraft`
**TR:** dünya kayıt verisi
- **Meaning:** Data saved with a dimension, in its own file.
- **What it changes:** Town claims or a boss kill count survive restarts, without a custom JSON file next to the world.
- **Prompt line:** "Store guild data as SavedData on the overworld. Call `setDirty()` in every method that changes it. Add a test that saves, loads and compares."
- **In Minecraft:** `level.getDataStorage().computeIfAbsent(...)`. 1.21.1 takes a `SavedData.Factory`; 1.20.1 takes load function, constructor, name; newer versions use `SavedDataType`. Yarn calls it `PersistentState`. The overworld is never fully unloaded.
- **Overuse:** Not for per-player or per-block data.

### Datagen (data generation) `minecraft`
**TR:** veri üretimi (datagen)
- **Meaning:** Java code that writes the JSON files at build time.
- **What it changes:** No missing loot tables, no typo in the 14th blockstate, no forgotten translations.
- **Prompt line:** "Generate models, blockstates, loot, recipes, tags and lang through datagen. Do not hand-write JSON for repeated content. Run it and show the list of generated files."
- **In Minecraft:** F: `runData`. N: `runData` with `GatherDataEvent`. Fa: `runDatagen`, a `DataGeneratorEntrypoint` class, output in `src/main/generated`.
- **Overuse:** For 3 items hand-written JSON is quicker. In MCreator its own generator already does this.

### Event before mixin `minecraft`
**TR:** önce event, sonra mixin
- **Meaning:** Use the loader's event for a hook if there is one. Change vanilla code only if there is not.
- **What it changes:** Fewer conflicts with other mods and fewer breaks on updates.
- **Prompt line:** "Before you write a mixin, search for an event or callback that does it and name what you checked. Use a mixin only if none exists, and say why in a comment."
- **In Minecraft:** N and F have a mod bus (loading, registration) and a game bus (`NeoForge.EVENT_BUS`, `MinecraftForge.EVENT_BUS`). Fabric API has callbacks per topic. Canceling an event stops other mods' handlers too.
- **Overuse:** A tick event that polls for something is worse than one precise injection.

### Mixin discipline (smallest injection) `minecraft`
**TR:** mixin disiplini, en küçük müdahale
- **Meaning:** Change as little vanilla code as possible, in a way other mods can also use.
- **What it changes:** Replaces `@Overwrite`, `@Redirect` and unconditional `cancel()`, the usual AI picks.
- **Prompt line:** "Use `@WrapOperation` or `@ModifyExpressionValue` (MixinExtras). No `@Overwrite`, no `@Redirect`. Prefix added members with `<modid>$` and mark them `@Unique`. Cancel only under a condition. Logic goes in a normal class, the mixin only calls it."
- **In Minecraft:** Only one `@Redirect` can apply to a target, while the MixinExtras injectors can stack. Fabric Loader 0.15.0+ and NeoForge 20.2.84+ include MixinExtras; on Forge bundle it with jarJar. `require = 0` makes a cosmetic hook optional.
- **Overuse:** `@Inject` at HEAD or TAIL is fine when you only add a call.

### Registry object and singleton `minecraft`
**TR:** kayıt nesnesi (registry), tekil nesne
- **Meaning:** Each block, item or effect type is registered once and shared by the whole game.
- **What it changes:** Stops state being kept in an `Item` or `Block` field, where every player shares it. This is a common AI bug ("my cooldown affects everyone").
- **Prompt line:** "Register through `DeferredRegister`, one class per type (ModItems, ModBlocks). `Item` and `Block` classes hold no mutable fields. State goes on the stack, block entity or player."
- **In Minecraft:** `DeferredRegister` and `DeferredHolder` (N) or `RegistryObject` (F); `Registry.register` in the initializer (Fa). Never read a registry while registration is running.
- **Overuse:** One `ModItems` class is fine. No factory layer on top.

### Codec and StreamCodec `minecraft`
**TR:** codec, veri dönüştürücü
- **Meaning:** One definition that reads and writes a value. `Codec` for JSON and disk, `StreamCodec` for the network (1.20.5+).
- **What it changes:** Replaces matching hand-written read and write methods that drift apart, and gives range checks with clear errors.
- **Prompt line:** "Write a record and a `RecordCodecBuilder` codec. Limit numbers with `Codec.intRange(1, 200)`. New fields use `optionalFieldOf` with a default so old files still load."
- **In Minecraft:** Up to 16 fields per record codec. `dispatch` picks the subtype from a `type` field. F 1.20.1 has `Codec`, packets use `FriendlyByteBuf` by hand.
- **Overuse:** A single integer in a block entity can use `putInt`.

### Payload `minecraft`
**TR:** ağ paketi (payload)
- **Meaning:** A small typed message between client and server.
- **What it changes:** Sends intent and changes, not whole objects every tick.
- **Prompt line:** "One record per payload, only the needed fields, sent when the value changes and never every tick. Register each in one direction only."
- **In Minecraft:** N: `RegisterPayloadHandlersEvent`, `registrar.playToServer(...)`, handlers on the main thread by default. Fa: `PayloadTypeRegistry.playC2S()` / `playS2C()`, handler on the server thread. F: `SimpleChannel`, handler on the network thread, so use `enqueueWork` and `setPacketHandled(true)`. On N, to-server payloads must stay under 32 KiB.
- **Overuse:** Do not send what vanilla already syncs (block states, synced entity data, menu slots).

### Datapack registry and data map `minecraft`
**TR:** datapack kayıt defteri / veri haritası
- **Meaning:** Datapack registry: your own content type loaded from JSON with the world. Data map (NeoForge): extra values attached to existing objects.
- **What it changes:** Gives "data-driven" a real mechanism instead of a home-made JSON loader.
- **Prompt line:** "Register `<modid>:spell` as a synced datapack registry. For fuel values on existing items use a data map, not a Java map."
- **In Minecraft:** N: `DataPackRegistryEvent.NewRegistry`, `RegisterDataMapTypesEvent`, files under `data/<ns>/data_maps/item/`. F has the same registry event. Fa: `DynamicRegistries.registerSynced`. F and Fa have no data maps; use a reload listener.
- **Overuse:** Data maps reload with `/reload`; datapack registries load with the world. Choose by that.

### Global loot modifier `minecraft`
**TR:** genel ganimet değiştirici
- **Meaning:** Adds to loot tables without replacing them.
- **What it changes:** Your item in dungeon chests no longer deletes another mod's additions.
- **Prompt line:** "Add the relic to desert temple chests with a loot modifier at 8%. Do not ship a copy of the vanilla loot table."
- **In Minecraft:** N: `data/neoforge/loot_modifiers/global_loot_modifiers.json`. F: `data/forge/loot_modifiers/...`. Fa: `LootTableEvents.MODIFY`.
- **Overuse:** Your own blocks and mobs use normal loot tables.

### Attribute modifier `minecraft`
**TR:** nitelik değiştirici
- **Meaning:** A named change to a vanilla stat such as speed, armor or damage.
- **What it changes:** Works with vanilla tooltips, potions and other mods, instead of `player.setHealth` tricks or movement changed every tick.
- **Prompt line:** "Change speed and damage only with attribute modifiers under fixed ids. Remove them when the item is unequipped. Test equip and unequip 10 times: the value must return to the start."
- **In Minecraft:** Id is a `ResourceLocation` in 1.21, a `UUID` in 1.20.1. A mob effect takes modifiers through `.addAttributeModifier(...)`.
- **Overuse:** Not for one-off pushes or damage.

### Damage type `minecraft`
**TR:** hasar türü
- **Meaning:** A JSON entry that says what kind of damage it is, with a death message and tags.
- **What it changes:** Custom damage respects armor, resistances and other mods, with its own death message instead of "was killed by magic".
- **Prompt line:** "Create damage type `<modid>:frostbite` with exhaustion 0.1 and its own death message in both languages. Put it in the vanilla tags that fit and tell me which."
- **In Minecraft:** `data/<ns>/damage_type/<name>.json`, 1.19.4+. Tags in `tags/damage_type/`, for example `is_fire`, `is_freezing`, `bypasses_armor`. Vanilla tags are extended in `data/minecraft/`.
- **Overuse:** A sword hit is still `player_attack`.

### Config type `minecraft`
**TR:** ayar dosyası türü (client, common, server)
- **Meaning:** Which side owns a setting and whether the server sends it to players.
- **What it changes:** Balance values are controlled by the server and visual ones by the player, instead of one mixed file.
- **Prompt line:** "Two configs. CLIENT: HUD position, particles, screen shake. SERVER: damage, cooldown, spawn rate. At most 12 options. Each has a comment, a range and a default."
- **In Minecraft:** `ModConfigSpec` (N), `ForgeConfigSpec` (F), `defineInRange`. Only SERVER is synced. N also has STARTUP. Fabric API has no config system: use a library or a small file.
- **Overuse:** An option for every number pushes balancing onto the user. Pick good defaults.

### Game rule `minecraft`
**TR:** oyun kuralı (gamerule)
- **Meaning:** A per-world switch changed with `/gamerule`.
- **What it changes:** Map makers and admins can change behaviour while playing.
- **Prompt line:** "Add the game rule `<modid>AltarExplosions`, boolean, default true, for terrain damage from altars. Also respect `mobGriefing` for mobs."
- **In Minecraft:** `GameRules.register(name, category, type)`; Fa: `GameRuleRegistry` with `GameRuleFactory.createBooleanRule(true)`. Ids have to be unique, so prefix them. Newer versions changed this API.
- **Overuse:** One or two per mod. Numbers belong in config or data.

### Soft dependency (optional integration) `general`
**TR:** isteğe bağlı bağımlılık
- **Meaning:** The mod uses another mod if it is there and runs without it.
- **What it changes:** Prevents the `NoClassDefFoundError` when JEI or Curios is missing.
- **Prompt line:** "Curios is a soft dependency. Interface `BackSlot` with two implementations. Only `compat/curios/` may import Curios classes, and it is loaded after an is-loaded check. Start the game with and without Curios."
- **In Minecraft:** N: `type = "optional"`. F: `mandatory = false`. Fa: `suggests` or `recommends`. Checks: `ModList.get().isLoaded(id)`, `FabricLoader.getInstance().isModLoaded(id)`. JSON: `neoforge:conditions` with `mod_loaded`, or `fabric:load_conditions` with `fabric:all_mods_loaded`.
- **Overuse:** Do not add integrations nobody asked for.

### Access transformer and access widener `minecraft`
**TR:** erişim dönüştürücü / erişim genişletici
- **Meaning:** A file that makes a private vanilla member reachable.
- **What it changes:** Replaces reflection with string names, which is slower and breaks silently.
- **Prompt line:** "No reflection on vanilla. Use an access transformer (or a mixin accessor on Fabric) for exactly these 2 members and say why in a comment."
- **In Minecraft:** N and F: `META-INF/accesstransformer.cfg`; F needs SRG names for fields and methods. Fa: access widener, key `accessWidener` in `fabric.mod.json`; newer toolchains call it a class tweaker.
- **Overuse:** Look for a public method first.

### Common module (multiloader) `minecraft`
**TR:** ortak modül, çoklu yükleyici yapısı
- **Meaning:** Shared code in one module that knows only vanilla, with a thin module per loader.
- **What it changes:** A Fabric mod can be ported to NeoForge without two copies that drift apart.
- **Prompt line:** "Keep game logic free of loader classes from the start: put registration, events, networking and config behind small interfaces. We ship Fabric 1.21.1 first and NeoForge later."
- **In Minecraft:** The MultiLoader Template and Architectury use this layout.
- **Overuse:** For a mod with one loader forever it is empty ceremony.
