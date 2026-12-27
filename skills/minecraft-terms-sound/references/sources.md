# Sources

Read on 2026-12-27. Everything is paraphrased. Pages were read through a text extractor,
so check a number at its page before you quote it elsewhere.

## Minecraft and loaders

| Fact | Source |
|---|---|
| `sounds.json` fields and defaults, random pick, stereo has no attenuation (MC-146721), `playSound` and `playLocalSound` per side, variable-range events | https://docs.neoforged.net/docs/1.21.1/resources/client/sounds |
| Same methods in Forge 1.20.1 | https://docs.minecraftforge.net/en/1.20.1/gameeffects/sounds/ |
| `weight`, `stream`, `type: event`, captions need `subtitle` | https://minecraft.wiki/w/Sounds.json |
| Volume above 1 widens range only (16 blocks times volume), pitch 0.5 to 2.0, pitch changes length | https://minecraft.wiki/w/Commands/playsound , https://docs.fabricmc.net/develop/sounds/using-sounds |
| Server does not send a sound beyond that range even with a larger `attenuation_distance`; the two multiply | https://bugs-legacy.mojang.com/browse/MC-255438 , https://forums.minecraftforge.net/topic/95047-attenuation-distance-not-applicable-for-sounds-played-by-server |
| Volume above 1 weakens the slider | https://bugs-legacy.mojang.com/browse/MC-255436 ; changed in 1.21.9 per https://minecraft.wiki/w/Sound |
| Linear falloff | https://bugs-legacy.mojang.com/browse/MC-71552 |
| 247 static and 8 streaming sounds, mood on F3 | https://minecraft.wiki/w/Debug_screen , https://mojira.dev/MC-1538 |
| Categories, `ui` added in 1.21.6 | https://minecraft.wiki/w/Sound |
| Mood algorithm, Nether loop volumes, take counts for cave, dead bush, dry grass, firefly bush | https://minecraft.wiki/w/Ambience |
| Take counts and weights of vanilla events (1.21.1) | https://raw.githubusercontent.com/misode/mcmeta/1.21.1-assets/assets/minecraft/sounds.json , https://minecraft.wiki/w/Sounds.json/Java_Edition_values |
| Biome sound values 6000, 8, 2.0, 0.0111, 12000, 24000 in 1.20.1 and 1.21.1 | https://raw.githubusercontent.com/misode/mcmeta/1.21.1-data/data/minecraft/worldgen/biome/crimson_forest.json and the same path under `1.20.1-data` |
| Plains has only a mood sound | same repository, `plains.json` |
| Weighted music list and `music_volume`, pale garden | same repository, `1.21.4-data`, `lush_caves.json` and `pale_garden.json` |
| 1.21.11 environment attributes for sound and music | https://www.minecraft.net/en-us/article/minecraft-java-edition-1-21-11 |
| Music delays per situation | https://minecraft.wiki/w/Music , https://minecraft.fandom.com/wiki/Music |
| Looping instances, `canStartSilent`, start and end transitions | https://docs.fabricmc.net/develop/sounds/dynamic-sounds |
| Mono `.ogg` Vorbis and subtitles on Fabric | https://docs.fabricmc.net/develop/sounds/custom |
| Fabric biome sound and music setters | https://maven.fabricmc.net/docs/fabric-api-0.119.2+1.21.5/net/fabricmc/fabric/api/biome/v1/BiomeModificationContext.EffectsContext.html |
| `Level.playSound` for an entity, `gameEvent`, `SimpleSoundInstance` factories, `SoundType` | https://nekoyue.github.io/ForgeJavaDocs-NG/javadoc/1.21.x-neoforge/ (class pages) |
| 1.20.1 `SoundType` constants and order, `gameEvent` with a plain `GameEvent` | https://mappings.dev/1.20.1/net/minecraft/world/level/block/SoundType.html , https://mappings.dev/1.20.1/net/minecraft/world/level/LevelAccessor.html |
| `PlaySoundEvent` can replace a sound | https://aldak.netlify.app/javadoc/1.21.1-21.1.x/net/neoforged/neoforge/client/event/sound/playsoundevent |
| Stone block volumes and pitches | https://minecraft.gamepedia.com/Template:Sound_table/Block/Stone/JE |
| Zombie voice pitch ranges | https://minecraft.wiki/w/Template:SoundEvents |
| Ghast sounds, warden heartbeat and charge time | https://minecraft.wiki/w/Ghast , https://minecraft.wiki/w/Warden |
| Firework far sounds beyond 16 blocks | https://minecraft.fandom.com/wiki/Firework_Rocket ; event id: https://craftdex.net/tools/sounds/entity-firework_rocket-large_blast_far |
| Note block pitch formula and 48 blocks | https://minecraft.wiki/w/Note_Block |
| Sculk frequencies | https://minecraft.wiki/w/Sculk_Sensor |
| GeckoLib 4 sound keyframes | https://github.com/bernie-g/geckolib/wiki/Keyframe-Triggers-(Geckolib4) |

## How Minecraft and well-regarded mods and games sound

| Fact | Source |
|---|---|
| Spider from a water hose, other object sources | https://www.pcgamer.com/minecraft-sound-effects-c418-twenty-thousand-hertz |
| Rare music, silence, foley by trial and error, avoiding chiptune | https://daily.redbullmusicacademy.com/2015/08/c418-interview |
| Item frame from a hair brush, mobs voiced by Samuel Åberg | https://www.sportskeeda.com/minecraft/minecraft-reveals-popular-mob-sounds-made |
| One-shots recognizable but not intrusive, literal effects and abstract music | https://www.asoundeffect.com/minecraft-dungeons-game-audio/ |
| Restraint in ambient music, discs as free ground | https://www.minecraft.net/en-us/article/the-sound-scary , https://www.pcgamer.com/games/composer-and-designer-lena-raine-explains-how-pigstep-altered-minecrafts-approach-to-music-the-prompt-i-keep-hearing-is-oh-pigstep-was-such-a-banger-that-they-want-more-bangers/ |
| Material-based footsteps | https://github.com/Sollace/Presence-Footsteps |
| Reverb and absorption through blocks as a mod | https://github.com/henkelmax/sound-physics-remastered |
| Sound accents, aggregation, activity matching | https://cf-www.factorio.com/blog/post/fff-396 |
| Machines becoming noise, sounds reverted | https://forums.factorio.com/viewtopic.php?p=502950 |
| Peggle's climbing scale | https://www.audiogang.org/peggle2-sonic-joy/ |

## Audio terms

| Term | Source |
|---|---|
| Transient, body, tail, variations | https://splice.com/blog/design-weapon-sound-video-games/ |
| One-shot, stinger, foley, occlusion, dry and wet, filters | https://dev.epicgames.com/documentation/en-us/unreal-engine/audio-glossary-in-unreal-engine |
| One-shot, loop, stinger, ducking | https://www.asoundeffect.com/gameaudioexplained/ |
| Layering, sweetener | https://www.soundonsound.com/techniques/sound-design-visual-media-radio |
| Low-cut, synced layers | https://gamedeveloper.com/audio/sound-design-for-video-games-a-primer |
| Foley categories | https://en.wikipedia.org/wiki/Foley_(filmmaking) |
| ADSR | https://www.soundonsound.com/glossary/adsr-attack-decay-sustain-release |
| Headroom | https://www.soundonsound.com/glossary/headroom |
| Crest factor | https://www.izotope.com/en/learn/what-is-crest-factor |
| Comb filtering, 6 dB sum | https://www.soundonsound.com/sound-advice/q-what-exactly-comb-filtering |
| Frequency masking | https://splice.com/blog/what-is-frequency-masking/ |
| Side-chaining and ducking | https://mcvuk.com/development-news/audio-guide-side-chaining-in-wwise/ |
| Momentary and integrated loudness by sound type | https://www.audiokinetic.com/en/blog/wwise-hdr-overview-and-best-practices-for-game-mixing |
| Round robin, machine gun effect | https://musicradar.com/tuition/tech/how-to-avoid-the-machine-gun-effect-using-round-robin-sampling-632302 |
| Repetition, odd samples, sounds that should repeat | https://www.asoundeffect.com/game-audio-immersion/ |
| Listener fatigue | https://en.wikipedia.org/wiki/Listener_fatigue |
| 2.5 to 5.5 kHz and noisy sounds (small study, tentative) | https://uxdesign.cc/deconstructing-unpleasantness-in-videogame-sound-effects-part-2-practice-6ea6518d41f6 |
| Loop editing | https://zapsplat.com/the-secret-of-looping-no-one-told-me-for-ages |
| Near and far versions | https://forums.unrealengine.com/t/best-way-to-approach-weapon-sounds-changing-over-distance/107683 |
| Earcon, auditory icon | https://www.dcs.gla.ac.uk/~stephen/generalearcons/generalearcons1.shtml |
| Bitcrusher | https://en.wikipedia.org/wiki/Bitcrusher |
| Leitmotif | https://en.wikipedia.org/wiki/Leitmotif |
| Vertical layering, horizontal resequencing | https://www.gamedeveloper.com/game-platforms/pure-vertical-layering-for-game-music-composers-from-spyder-to-sackboy-gdc-2021- |
| Priority and voice limiting | https://splice.com/blog/dynamic-game-audio-mix/ |

## Not confirmed: verify

- **Fixed-range events above 16 blocks.** The NeoForge docs say values above 16 have no
  effect. This was not tested in game, so the skill recommends volume for range.
- **Streaming limit.** The wiki's debug page says 8, its `sounds.json` page says 4. The
  skill uses 8.
- **Exact sync of several looping instances** over minutes was not tested.
- **1.20.1 and 1.21.1 vanilla take counts** were read by a text extractor, not counted by
  a script.
- **Working defaults.** Millisecond, decibel, hertz and count values in the prompt lines
  come from this skill set's own practice unless a source is named. They are starting points.
- **Turkish wording.** No single standard glossary was found. Many Turkish modders use the
  English word, so entries keep both.
- No audio was produced or listened to while writing this.
