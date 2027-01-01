# Setup: Gradle, toml, access transformers, mixins, data generators

## Toml

`META-INF/mods.toml` is `META-INF/neoforge.mods.toml`. `mandatory=true` is `type="required"`, false is `"optional"`. The dependency `forge` is `neoforge`. `${...}` is filled from `gradle.properties`; a name without a value there stops the build. `[[mixins]]` names the mixin files, `displayTest` is gone.

## Dependencies

Other mods never carry over: each needs its own build for NeoForge 1.21.1. For each old line: does the mod exist there? Look on its CurseForge or Modrinth page, not in memory. Then `implementation "maven.modrinth:jei:VERSION"` or its own maven, without `fg.deobf`. Mojang names are the only names, no remapping.

A mod that has no 1.21.1 build: take the code that uses it out into one class, leave it out of the port, and write that into PORT-NOTES.md. Do not write a replacement for a library without asking.

## Special

The old script stays as `old-build.gradle.txt`. Carry over what the mod needs, in the form of ModDevGradle:

| Old (ForgeGradle) | New (ModDevGradle) |
|---|---|
| `jarJar.enable()`, `jarJar(...)` | `jarJar(implementation("group:name")) { version { strictly '[1,2)'; prefer '1.0' } }`, no enabling |
| `minecraft { runs { x { ... } } }` | `neoForge { runs { x { client() ... } } }` |
| `property 'a', 'b'` in a run | `systemProperty 'a', 'b'` |
| `accessTransformer = file(...)` | found by itself at `META-INF/accesstransformer.cfg` |
| `mixin { add sourceSets.main, "x.refmap.json"; config 'x.mixins.json' }` | only `[[mixins]]` in the toml; no refmap, no annotation processor |
| `finalizedBy 'reobfJar'` | delete it |

## Wrapper

Without a wrapper in the old mod, take `gradlew`, `gradlew.bat` and `gradle/` from https://github.com/NeoForgeMDKs/MDK-1.21.1-ModDevGradle.

## Access transformers

Old lines name fields and methods `f_12345_` and `m_12345_`. The new names are Mojang's: `public net.minecraft.client.gui.Font fontHeight`. The comment at the end of an old line usually holds the name. Otherwise look for what the mod uses at that class, then check it with `api.py`. A line for something that does not exist any more stops the build (`validateAccessTransformers = true` in `neoForge {}` finds them all at once).

## Mixins

The script keeps the classes. Check every one by hand, a mixin breaks at the start of the game and not in the compiler:

1. Does the target class still exist with this name? (`api.py CLASS`)
2. Does the method have the same parameters? If the method exists twice now (`getJumpPower()` and `getJumpPower(float)`), name the one with its descriptor: `method = "getJumpPower()F"`. Lambdas (`lambda$x$3`) got other numbers.
3. `@At("INVOKE")`: is that call still inside the method? Read the decompiled source (it is in `build/moddev/artifacts/*-sources.jar` or `*-merged.jar`).
4. Is there an event now? Then take the event and delete the mixin.
5. `defaultRequire: 1` in the mixin file, so a miss is an error and not silence.

NeoForge 1.21.1 ships MixinExtras: `@WrapOperation` and `@ModifyExpressionValue` need no extra library.

## Datagen

If `src/generated/resources` is in the mod, the script has already moved those files: the game does not need the generators for the port. Move them only if the user wants to go on generating.

| Old | New |
|---|---|
| `Consumer<FinishedRecipe>` | `RecipeOutput` |
| `new RecipeProvider(output)` | `(output, lookupProvider)`; own recipes: `output.accept(id, recipe, null)` |
| `BlockLootSubProvider(Set.of(), flags)` | `(Set.of(), flags, lookupProvider)` |
| `ForgeAdvancementProvider`, `ForgeBlockTagsProvider` ... | `AdvancementProvider`, `BlockTagsProvider` of `net.neoforged.neoforge.common.data` |
| `GlobalLootModifierProvider(output, modid)` | `(output, lookupProvider, modid)` |

Then run `gradlew runData` and compare the result with the files the script made.

Sources: NeoForge docs 1.21.1 `gettingstarted/modfiles`, `advanced/accesstransformers`, `resources/server`; ModDevGradle README (2.0); NeoForge source branch 1.21.1.
