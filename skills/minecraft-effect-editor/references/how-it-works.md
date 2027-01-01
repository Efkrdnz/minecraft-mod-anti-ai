# How the effect editor works

## The sliders

| File | Does |
|---|---|
| `EditorStore` | finds the public classes of this mod that end in `Settings`, keeps their text, loads and saves |
| `SettingsModel` | one class as tabs and entries, by reflection. Reads and sets the live fields, keeps the tie between a tab's own factor and the base |
| `SettingsSource` | reads the Java text: sections, comments, start values, the blocks of the instances. Puts new values in and touches nothing else. Plain Java, also a command line tool |
| `EditorScreen`, `EditorWidgets` | the window |
| `EditorReplay` | finds and runs the test command, with a husk 2.4 blocks in front of the player that is taken away again. On Peaceful a pig |
| `EditorSetup` | the user's: switches, keys, `HIDE`, `REPLAY` |

A change on a slider goes into the live field at once. Save writes the text; the next start compiles it. Nothing is loaded from `run/`.

**The first tab and the others.** `HEAVY = new ImpactSettings()` has the start values. `LIGHT = new ImpactSettings() {{ power *= 0.45f; }}` has one rule. When `power` moves on
the first tab, the window works `LIGHT.power` out anew. When `power` moves on the tab `LIGHT`, its factor changes (`power *= 0.5f`), or a line `power = ...;` is added if it had none.
If every instance has a block, there is no shared tab, and a tab only changes itself.

**Limits of the parser.** A start value that is worked out (`20 * 3`, `OTHER.width`) is shown and can be moved, but Save says "Not written, do it by hand" for it. The same for a
value set in an `if`, in a method, or in a constructor with arguments. Two fields in one declaration (`float a = 1, b = 2;`) are read. Nested objects in a block (`new Attack() {{ ... }}`) are left alone.

**The text in the jar.** The block in `build.gradle` puts `src/main/java/**/*Settings.java` as `effect_editor/**/*Settings.java.txt` into the jar. So the comments of those classes can be read in a released jar; take the block out for the release if that matters. If it is missing, the window
still works from the fields, without sections and comments, and in the project it reads the file itself.

**Ends of a slider without a tag:** names with `tick` go to 20 at least, `volume` to 1.5, `zoom`, `scale` and names that end in `pitch` from 0.5 to 2 if the value is in there. "Not
below 5" or "at least 5" in the comment sets the lower end. Everything else: 0 to three times the value, a negative value from minus to plus.

**Check without the game:** `SettingsModel`, `SettingsSource`, `SlashDrawing` and `SlashRing` are plain Java. A settings class that is plain Java too can be compiled with the first two and
printed: `new SettingsModel(X.class, text).entries`.

**A project with several modules** (`common/`, `neoforge/`): the file is looked for from the game folder upward, up to five folders, also in `common/` and `shared/`.

## The drawn slash

| File | Does |
|---|---|
| `SlashDrawing` | 128 x 24 tones from 0 to 4, two colours, five numbers. To bytes and back, to text and back. Refuses whatever our screen could not have made |
| `SlashRing` | bends the strip into a ring round the attacker and works out the picture. Plain Java |
| `SlashItems`, `SlashData` | which slash an item has: its own, else the one the mod ships for it |
| `SlashAsk` | client to server: "I swing" or "put this on the item in my hand". Nothing else |
| `DrawnSlash` | server: checks, starts the swing, hurts whom the edge passes on the tick it passes |
| `SlashPacket` | server to clients: a swing began, or the edge has hurt somebody |
| `SlashView` | client: bakes each drawing once into a texture and draws the ring |
| `SlashScreen` | the drawing screen |

**How others see it.** The drawing lies on the item (`CUSTOM_DATA` on 1.21.1, NBT on 1.20.1). Vanilla sends a held item to everybody near, so the packet of a swing carries
only who, where to and a seed. Typical size 150 to 400 bytes, at most 1700. Two items with different slashes do not stack; swords do not anyway.

**What the server checks:** the length before it reads, the version, every number inside its limits, every run of pixels inside the strip and the total exactly 128 x 24. It writes
the drawing anew from what it understood. One save in half a second, one swing in `gapTicks`. Damage comes from the attacker's own attack damage and charge.

**When it starts.** `SlashView.clicked` hears the attack key and sends `SlashAsk.SWING`. For a right click or an ability, take that listener out of `EditorLoaderClient` and call
`DrawnSlash.swing(player, damage)` in your server code. `damage` 0 shows it and hurts nobody.

**Vanilla's white sweep** is switched off for these items: `SweepAttackEvent` on NeoForge. Forge 1.20.1 has no event for it, so `EditorLoader` makes the player look as if they
were running for that one hit; vanilla then does not sweep. Extra damage of vanilla's sweep is gone with it, `othersDamage` stands in for it.

**The impact frame.** `EditorSetup.holdsEffects()` returns `ImpactClock.holdsEffects()` when the installer finds that kit: the slash then waits in the hit-stop.

**Shader packs.** The ring is drawn with `RenderType.entityCutoutNoCull` at full light. No own shader, nothing to register.

## By hand

1. Copy `kit/common/*.java` and the four files of `kit/neoforge-1.21.1` or `kit/forge-1.20.1` into `<package>/editor`. In all of them replace `com.example.examplemod` by the
   package and then `examplemod` by the mod id.
2. Copy `kit/assets/examplemod` into `src/main/resources/assets/<modid>`. Merge `lang/en_us.json` into the mod's own and replace `examplemod` in its keys.
3. In the constructor of the `@Mod` class: `EditorLoader.init(modBus);` with the mod's `IEventBus`. It hooks up the client side as well.
4. At the end of `build.gradle`, in MCreator of `mcreator.gradle`:

```groovy
processResources {
    from('src/main/java') {
        include '**/*Settings.java'
        into 'effect_editor'
        rename { it + '.txt' }
    }
}
```

5. Set `EDITOR` and `SLASH` in `EditorSetup.java`. The line for the heading in Controls in `en_us.json` is `key.categories.<modid>`, its text the name of the mod.
6. With the impact frame kit: in `EditorSetup.holdsEffects()` return `ImpactClock.holdsEffects()`.

## Fabric 1.21.1: not tried, not ready

`kit/common` uses no loader class except the names `EditorLoader`, `EditorBase` and `SlashData`; take the last two from `kit/neoforge-1.21.1`. The rest is yours to write:

| Needed | Where |
|---|---|
| `EditorLoader.classes` | walk `FabricLoader.getInstance().getModContainer(id).get().getRootPaths()` for `*Settings.class` |
| `gameFolder`, `configFolder` | `FabricLoader.getInstance().getGameDir()`, `getConfigDir()` |
| `send`, `ask`, two packets | `PayloadTypeRegistry.playS2C` and `playC2S`, `ServerPlayNetworking`, `ClientPlayNetworking`, `PlayerLookup.tracking` plus the player |
| `EditorStore.start` | the end of `onInitialize` |
| `DrawnSlash.tick`, `clear` | `ServerTickEvents.END_SERVER_TICK`, `ServerLifecycleEvents.SERVER_STOPPED` |
| no vanilla sweep | a mixin in `Player.attack`, asking `DrawnSlash.replacesSweep` |
| keys, `EditorReplay.tick`, `SlashView.tick` | `KeyBindingHelper`, `ClientTickEvents.END_CLIENT_TICK` |
| `SlashView.clicked` | `ClientPreAttackCallback` |
| `SlashView.render` | `WorldRenderEvents.AFTER_ENTITIES` |

If someone asks for it on Fabric, say first that this part is new work and untested.
