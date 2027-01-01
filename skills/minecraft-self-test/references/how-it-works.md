# How it works

For changing the driver, for projects with an unusual build, and when a round itself fails.

- **No trace in the mod.** `driver/selftest.gradle` is given to Gradle with `-I` for one start. It adds the driver (`build/selftest/src`, package `selftest.driver`) to the source set `main` and lets the game run in `build/selftest/client`, so worlds, options and settings in `run` stay untouched. Jars in `run/mods` are taken along. The release jar is built before, without it, and opened to check. After the game the compiled driver is deleted.
- **Loader classes.** The driver has no `@Mod` of its own; its event classes carry the mod's id. It sleeps unless `SELFTEST_OUT` is set.
- **One thing at a time.** Each item, block, mob, effect, key and scene is a unit with a clean stage. `events.jsonl` gets a line when it begins and ends. After a crash the script starts the game again and goes on behind the unit that crashed, up to 8 times. A watchdog ends the game when nothing ticks for 90 seconds and writes down both threads' stacks.
- **Hands.** Keys go through the game's own keyboard code, mouse buttons through its key mappings, so events, cooldowns and packets are the real ones.
- **Camera.** The picture is taken from an armor stand that is not in the world; during ticks the camera is the player's again.
- **Pictures.** Three pictures of the quiet stage, then each later one is compared with them. Pixels outside their range by more than 24 of 255 count as changed.
- **Slow motion while filming.** 1.21.1: the server's tick rate. 1.20.1 has none, there the client's timer and a sleeping server do it.
- **Names.** The game's language is wrapped, and every key it asks for in vain is written down.
- **Dedicated server.** `runServer` on 127.0.0.1:25599 with a flat world. A made-up player uses every item, block and mob once, a second apart, then the server stops. NeoForge 1.21.1 asks for no EULA in a development start, Forge 1.20.1 does.

## When the round itself fails

| Message | What to do |
|---|---|
| no gradlew | `gradle wrapper`, or let MCreator build the workspace once |
| the driver does not compile against this project | another version of Minecraft or of its names. The differences are only in `driver/forge-1.20.1` and `driver/neoforge-1.21.1` |
| Gradle needs a JDK | JDK 17 (Forge 1.20.1) or 21 (NeoForge 1.21.1). It looks into the usual folders, MCreator's own included; otherwise set `JAVA_HOME` |
| `Could not find net.minecraftforge:fmlcore` (or another file of Forge) | a Forge 1.20.1 project built with ModDevGradle (`legacyforge`): its mirror did not have Forge's files. In `build.gradle`: `repositories { maven { url = 'https://maven.minecraftforge.net' } }`. Seen on 2027-01-01 |
| runClient or runServer not found | a build script that names its runs otherwise. The task names stand in `selftest.py`, `play` |
| the mod's window is there and nothing happens | a screen of the mod or of another mod at the start. The console file in `logs/` says more |
