# Code quality, performance and testing terms

Ranked by effect. Version letters as in `code-architecture.md`.

### Tick budget `minecraft`
**TR:** tick bütçesi
- **Meaning:** The server has 50 ms for each tick, shared by the world and every mod.
- **What it changes:** Makes the agent count work per tick instead of scanning 32x32x32 blocks "to be safe".
- **Prompt line:** "Tick budget: with 100 altars loaded this must add under 0.5 ms per tick. Say how much work each tick does. Nothing may loop over all entities or a block area every tick."
- **In Minecraft:** 20 ticks per second. MSPT above 50 means the server falls behind. Measure with `/tick query` (1.20.3+) or the spark mod.
- **Overuse:** Do not optimise code that runs once on a click.

### Dedicated server test `minecraft`
**TR:** ayrı sunucuda test
- **Meaning:** Start the mod on a real server jar and join it.
- **What it changes:** Finds client classes loaded on the server and missing sync, which single player hides.
- **Prompt line:** "Run `runServer` and join with a client before you say done. Paste the last 20 log lines. Check: no `net/minecraft/client` error, ability works, second player sees it."
- **In Minecraft:** `NoClassDefFoundError` is among the most common mod errors in NeoForge's docs.
- **Overuse:** A purely client-side mod needs the opposite test: it must do nothing on a server.

### Game test `minecraft`
**TR:** oyun içi otomatik test (gametest)
- **Meaning:** A test that runs in a small real world and passes or fails.
- **What it changes:** "It should work" becomes a check that can be repeated after every change.
- **Prompt line:** "Write game tests: altar consumes 1 fuel after 100 ticks, does nothing without fuel, keeps items after break. Run them and show the result."
- **In Minecraft:** `@GameTest`, `GameTestHelper`, `succeedWhen`. Template in `data/<ns>/structure/` (N) or `structures/` (F). Run `runGameTestServer`. Fa: `fabric-gametest` entrypoint. Newer versions define tests differently.
- **Overuse:** Looks and feel still need eyes. Do not test vanilla behaviour.

### Definition of done (acceptance criteria) `general`
**TR:** bitti sayılma ölçütü, kabul kriterleri
- **Meaning:** A list of checks agreed before work starts.
- **What it changes:** An agent stops saying "done" after the code compiles.
- **Prompt line:** "Done means: builds, server starts, 2 players tested, item survives relog and death, lang keys in en_us and tr_tr, no errors in the log, no placeholder texture left unmentioned."
- **In Minecraft:** Add relog, death, dimension change, chunk unload, creative mode and `/reload` for anything with state.
- **Overuse:** Keep it to 5 to 8 lines or nobody checks it.

### Duplicate code (DRY) `general`
**TR:** tekrar eden kod, kopyala-yapıştır
- **Meaning:** The same logic written in several places.
- **What it changes:** GitClear's study of 623 million changes found copy and paste rising and refactoring falling since AI tools. In mods it shows as 9 near-equal staff classes.
- **Prompt line:** "Search the project before you write a helper. The 6 staves share one `StaffItem` class and differ by a config record. Show me what you reused."
- **In Minecraft:** Prefer vanilla helpers (`Mth`, `ContainerHelper`, `level.getEntitiesOfClass`) over a new Utils class.
- **Overuse:** Two similar lines are fine. Join code only when it changes for the same reason.

### God class `general`
**TR:** her işi yapan sınıf, tanrı sınıf
- **Meaning:** One class that does far too much.
- **What it changes:** Splits the 1,500-line main class with registration, events, commands and rendering.
- **Prompt line:** "No class over about 300 lines or with 2 jobs. The main class only registers. Split by feature: `altar/AltarBlock`, `AltarBlockEntity`, `AltarMenu`, and `client/altar/AltarScreen`."
- **In Minecraft:** NeoForge docs suggest grouping by function or by feature, with client code in its own subpackage.
- **Overuse:** Twenty classes with one method each are no better.

### YAGNI (speculative generality) `general`
**TR:** ihtiyaç olmadan genelleme yapma
- **Meaning:** Do not build for a future nobody asked for.
- **What it changes:** Removes the `AbstractAbilityManagerFactory` with one ability, which looks professional and is an AI tell.
- **Prompt line:** "YAGNI: write the simplest code for these 3 abilities. No interface with one implementation, no unused parameters, no manager classes, no empty hooks for later."
- **In Minecraft:** The registry is already your manager. The event bus is already your message system.
- **Overuse:** Save formats, ids and network versions do deserve thought ahead.

### Magic number `general`
**TR:** sihirli sayı, açıklamasız sabit
- **Meaning:** A bare number with no name.
- **What it changes:** `if (t > 73)` becomes `DASH_COOLDOWN_TICKS`, and tuning happens in one place.
- **Prompt line:** "Name every gameplay number with its unit: `DASH_COOLDOWN_TICKS = 60`, `REACH_BLOCKS = 4.5`. Values a server owner may change go to the SERVER config."
- **In Minecraft:** Write units in ticks, blocks and health points (2 = 1 heart).
- **Overuse:** 0, 1 and 16 for a block edge need no name.

### Single source of truth `general`
**TR:** tek doğruluk kaynağı
- **Meaning:** Each value is stored in one place, everything else reads it.
- **What it changes:** The tooltip, HUD and damage code cannot disagree.
- **Prompt line:** "Mana lives only in the player attachment on the server. The client copy is read-only for display. The tooltip reads damage from the same record as the attack."
- **In Minecraft:** Do not store in block entity and block state both, except a small visual state derived from the first.
- **Overuse:** A cache is allowed if it is clear who refreshes it.

### Throttling and staggering `general`
**TR:** seyreltme ve sıraya yayma
- **Meaning:** Do heavy work every N ticks, and not on the same tick for everyone.
- **What it changes:** Removes lag spikes when 200 machines scan together.
- **Prompt line:** "Scan every 20 ticks, offset by position: `(level.getGameTime() + pos.hashCode()) % 20 == 0`. Stop ticking when idle."
- **In Minecraft:** NeoForge docs advise working every X ticks or caching. A block entity without a ticker costs nothing per tick. For one delayed action use `level.scheduleTick`.
- **Overuse:** Player input and animation must stay every tick.

### Cache `general`
**TR:** önbellek
- **Meaning:** Keep a result until its input changes.
- **What it changes:** A furnace-like block stops searching all recipes every tick.
- **Prompt line:** "Look the recipe up only when the input slot changes. Use `RecipeManager.createCheck`. For neighbour inventories use `BlockCapabilityCache` on NeoForge."
- **In Minecraft:** `RecipeManager.CachedCheck` remembers the last recipe. Clear your own caches on datapack reload.
- **Overuse:** Every cache needs a rule for when it is out of date. No rule, no cache.

### Dirty flag `general`
**TR:** değişti işareti
- **Meaning:** Marking data as changed so it gets saved or synced.
- **What it changes:** Fixes "my chest was empty after restart".
- **Prompt line:** "Change state only through setters that call `setChanged()` and, if the client shows it, `level.sendBlockUpdated(...)`. Do neither when the value stayed the same."
- **In Minecraft:** `setChanged()` on block entities, `setDirty()` on SavedData, `setData` on NeoForge attachments.
- **Overuse:** Calling it every tick writes chunks to disk for nothing.

### Memory leak through static state `general`
**TR:** statik veride bellek sızıntısı
- **Meaning:** Objects that stay referenced forever, such as players in a static map.
- **What it changes:** Removes `static Map<Player, Integer> cooldowns`, an AI favourite. It leaks, resets on restart, and in single player both sides share it.
- **Prompt line:** "No static collections holding Player, Level or Entity. Keep per-player state in an attachment. If a map is unavoidable, key by UUID and clear it on logout and server stop."
- **In Minecraft:** Item cooldowns already exist: `player.getCooldowns()`.
- **Overuse:** Static constants and registries are fine.

### Thread safety `general`
**TR:** iş parçacığı güvenliği
- **Meaning:** Game objects are changed only on the main thread.
- **What it changes:** Removes random crashes from network handlers, mod loading and "async" ideas.
- **Prompt line:** "Do not touch the level, entities or player from another thread. Use `enqueueWork` in setup events and in Forge packet handlers. No `new Thread` and no `CompletableFuture` on game objects."
- **In Minecraft:** NeoForge mod-bus events may run in parallel. World generation runs on worker threads, so features may only use the level they are given.
- **Overuse:** HTTP or file work should be off the main thread, then return to it.

### Dead code `general`
**TR:** ölü kod, kullanılmayan kod
- **Meaning:** Code, files and assets nothing uses.
- **What it changes:** Removes leftovers from earlier attempts: the old class, unused lang keys, an unregistered item.
- **Prompt line:** "After the change remove what it replaced: classes, lang keys, models, textures, config entries. List what you deleted. No commented-out code."
- **In Minecraft:** Check for textures without models and for lang keys without items.
- **Overuse:** Never remove a released id as dead code. It is in people's worlds.

### Fail fast and useful logging `general`
**TR:** hatayı erken ve açık verme, anlamlı log
- **Meaning:** Stop on bad input with a clear message. Log what a reader can act on.
- **What it changes:** Replaces `catch (Exception e) {}` and a log line every tick.
- **Prompt line:** "No empty catch blocks. Bad JSON logs file name, field and reason, then skips that entry. Use the mod's SLF4J logger with info for one startup line and debug for the rest. No `System.out`, no emoji."
- **In Minecraft:** Codecs return a `DataResult` error you can log.
- **Overuse:** Do not crash a server for a bad cosmetic value.

### Backward compatibility and migration `general`
**TR:** geriye uyumluluk, eski dünyaların korunması
- **Meaning:** Old worlds and configs still work after an update.
- **What it changes:** Renaming an item no longer deletes it from players' chests.
- **Prompt line:** "This mod is released. List every id, NBT key, component and config key you change, and how an old world loads. New fields need defaults. Test with a world from the last version."
- **In Minecraft:** Renamed ids: `MissingMappingsEvent` (F), registry aliases (N, `DeferredRegister#addAlias`). Codecs: `optionalFieldOf`.
- **Overuse:** Skip it before the first public release.

### Semantic versioning and changelog `general`
**TR:** anlamlı sürüm numarası, değişiklik listesi
- **Meaning:** `major.minor.patch`: breaking, new feature, fix.
- **What it changes:** Pack makers know what an update risks. The changelog says what players notice, not which files changed.
- **Prompt line:** "Version 1.3.0, file `modid-1.3.0.jar` with loader and Minecraft version added. Changelog: Added, Changed, Fixed, one plain line each. Say so if worlds or configs are affected."
- **In Minecraft:** Keep it compatible with Maven version ranges so other mods can depend on it.
- **Overuse:** 0.x versions may break things.

### Procedure and locked element (MCreator) `minecraft`
**TR:** prosedür / kilitli mod öğesi
- **Meaning:** MCreator turns block-style procedures into Java. Locking an element stops MCreator from rewriting its file.
- **What it changes:** Hand-written code is not lost on the next build, and tick procedures stay small.
- **Prompt line:** "This is an MCreator workspace. Put my code in a separate package outside the generated one, or between the user code block markers. Do not edit generated files that are not locked. Tell me which elements to lock."
- **In Minecraft:** MCreator's own advice: avoid tick triggers, avoid running commands from procedures, keep block state combinations well under 200, store repeated lookups in a local variable. Since 2025.2 it no longer deletes user files from the mod package.
- **Overuse:** Do not lock everything. A locked file must be updated by hand when Minecraft or MCreator changes.
