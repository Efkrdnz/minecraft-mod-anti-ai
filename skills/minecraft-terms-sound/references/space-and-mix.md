# Space and mix

Where a sound is, and how it shares the player's ears with everything else.

Contents: mono and stereo, attenuation, audible range, distant layer, distance delay,
listener-relative, reverb, occlusion, SoundSource, mix hierarchy, loudness match, headroom,
dynamic range, frequency masking, ducking, voice limit, ear fatigue, contrast.

### Mono and stereo
Turkish: mono, stereo · `general`
- **Meaning**: one channel or two. Only mono can be placed at a point in the world.
- **What it changes**: the most common technical fault in AI and stock sounds: a stereo
  file is as loud at 15 blocks as beside you, then simply cuts out.
- **Prompt line**: "All world sounds are mono .ogg. Stereo only for background music and
  for ambience that surrounds the player."
- **In Minecraft**: stereo is played at the listener with no distance fade, on every
  loader. This comes from OpenAL (MC-146721).
- **Overuse**: mono music at the listener sounds small. Leave music in stereo.

### Attenuation, falloff
Turkish: mesafeyle azalma, sönümlenme · `general`
- **Meaning**: how loudness drops as you move away.
- **What it changes**: sounds help you find things. Without it a base is one flat noise.
- **Prompt line**: "Fade to silence at 8 blocks for the idle hum, 16 for the working sound."
- **In Minecraft**: `attenuation_distance` in `sounds.json`, default 16. The fade is a
  straight line, so far sounds stay fairly loud and then end (MC-71552). Vanilla uses
  small values for small things: beacon hum 7, conduit 8.
- **Overuse**: a value of 3 or 4 makes sounds pop in and out as you walk.

### Audible range
Turkish: duyulma menzili · `minecraft`
- **Meaning**: how many blocks away a player still gets the sound.
- **What it changes**: importance becomes distance, not loudness. A boss is heard early,
  and it does not hurt up close.
- **Prompt line**: "Boss roar reaches 64 blocks: volume 4.0 in code, `attenuation_distance`
  16, loudness set in the file."
- **In Minecraft**: range is 16 blocks times volume when volume is above 1.0, and the
  loudness stays capped at 1.0. Ghast cry 5.0, ghast shot 10.0, note blocks 48 blocks.
  Raising only `attenuation_distance` does not help a server-played sound beyond 16
  blocks, because the packet is never sent there (MC-255438). The two multiply:
  attenuation 64 with volume 4.0 fades over 256 blocks.
- **Overuse**: before 1.21.9 volume above 1.0 also overrides part of the player's volume
  slider (MC-255436). Keep it for rare, important sounds.

### Distant layer
Turkish: uzak katman · `general`
- **Meaning**: a second version for far away: no transient, dull, longer.
- **What it changes**: scale. A far explosion is a low roll, not the same sound turned down.
- **Prompt line**: "Two files: close (crack and debris) up to 24 blocks, distant (low
  roll, low-pass 800 Hz) from 24 to 96."
- **In Minecraft**: no built-in switch. Send two events to players by distance, or
  choose on the client. Vanilla fireworks do this: beyond 16 blocks the `_far` events
  (`entity.firework_rocket.blast_far`) play in place of the close ones.
- **Overuse**: only for loud events: bosses, meteors, big machines.

### Distance delay
Turkish: mesafe gecikmesi · `minecraft`
- **Meaning**: far sounds arrive later than the flash.
- **What it changes**: big outdoor events gain size at no cost.
- **Prompt line**: "Delay the meteor boom by distance, like thunder."
- **In Minecraft**: last argument of `playLocalSound(..., distanceDelay)`, client only.
- **Overuse**: never on combat feedback. Late hits feel broken.

### Listener-relative sound, 2D sound
Turkish: dinleyiciye bağlı ses, 2B ses · `general`
- **Meaning**: a sound with no place in the world, played "in the head".
- **What it changes**: interface and personal status sounds do not pan when the camera turns.
- **Prompt line**: "Low-mana warning is listener-relative and only that player hears it."
- **In Minecraft**: `SimpleSoundInstance.forUI(sound, pitch)`, or `forLocalAmbience`.
- **Overuse**: a 2D sound for a world event hides where the danger is.

### Reverb
Turkish: yankılanım, reverb · `general`
- **Meaning**: the build-up of reflections that tells you the size of the room.
- **What it changes**: mostly useful as a limit: "no baked-in reverb".
- **Prompt line**: "No reverb in the files. The player may use a reverb mod."
- **In Minecraft**: vanilla has none. Sound Physics Remastered adds reverb and
  absorption through blocks, which doubles anything you baked in.
- **Overuse**: a long tail on frequent sounds is the trailer sound this set avoids.

### Occlusion
Turkish: engellenme, duvar arkası boğukluk · `general`
- **Meaning**: a sound behind a wall is duller and quieter.
- **What it changes**: machines behind a wall stop competing with the room you are in.
- **Prompt line**: "If blocks stand between the player and the generator, halve the loop volume."
- **In Minecraft**: not in vanilla. For your own loop you can raycast every 10 ticks and
  lower the volume. True muffling needs a sound mod.
- **Overuse**: raycasting for every sound each tick costs performance and fights sound mods.

### SoundSource, sound category
Turkish: ses kategorisi · `minecraft`
- **Meaning**: the volume slider a sound belongs to.
- **What it changes**: players can turn down your machines without losing footsteps.
- **Prompt line**: "Machine: BLOCKS. Boss: HOSTILE. Player spell: PLAYERS. Biome loop: AMBIENT."
- **In Minecraft**: `SoundSource.MASTER, MUSIC, RECORDS, WEATHER, BLOCKS, HOSTILE,
  NEUTRAL, PLAYERS, AMBIENT, VOICE`. A `UI` category was added in 1.21.6. Yarn calls it
  `SoundCategory`.
- **Overuse**: `MASTER` for everything means "cannot be turned down". Only for UI before 1.21.6.

### Mix hierarchy
Turkish: miks önceliği, ses hiyerarşisi · `general`
- **Meaning**: a ranked list of what must be heard first.
- **What it changes**: the model stops making each sound the star.
- **Prompt line**: "Rank: danger warning, own hit, own cast, other players, machines,
  ambience. Each step about 3 dB quieter."
- **In Minecraft**: there is no mix bus for mods. You set it with file loudness and the
  volume argument.
- **Overuse**: more than six levels cannot be heard.

### Loudness match, reference level
Turkish: ses düzeyi eşleme, referans ses · `general`
- **Meaning**: setting a sound against a known one with the same role.
- **What it changes**: the mod sits beside vanilla. AI and stock files are usually
  mastered much louder.
- **Prompt line**: "Within 2 dB of `entity.blaze.shoot`, momentary LUFS, checked in game
  at 4 blocks."
- **In Minecraft**: measure short sounds by momentary maximum and loops by integrated
  loudness. Commands are in `minecraft-sound-design`.
- **Overuse**: matching everything to the same number removes the hierarchy. Match by role.

### Headroom
Turkish: tepe payı · `general`
- **Meaning**: space left between the loudest peak and the point of distortion.
- **What it changes**: ten sounds at once do not crackle.
- **Prompt line**: "Peaks at -3 dBFS or lower, no limiter on the master."
- **In Minecraft**: many sounds add up in one output.
- **Overuse**: too much gives quiet files the player cannot turn up past 100 percent.

### Dynamic range, crest factor
Turkish: dinamik aralık, tepe-ortalama farkı · `general`
- **Meaning**: the gap between peaks and average level.
- **What it changes**: "keep the peak, lower the body" gives punch. Limiting gives a loud, flat brick.
- **Prompt line**: "No heavy compression. Peaks at least 12 dB above the average."
- **In Minecraft**: matters most for hits, steps and block breaks. Untouched drums sit
  around 16 to 18 dB.
- **Overuse**: large jumps between files send players to the volume slider.

### Frequency masking
Turkish: frekans maskelemesi · `general`
- **Meaning**: two sounds in the same frequency range hide each other.
- **What it changes**: you fix an unheard sound by moving it, not by turning it up.
- **Prompt line**: "Boss warning sits at 1 to 2 kHz. Keep the battle loop below 500 Hz there."
- **In Minecraft**: check against steps, rain and hurt sounds, which are always present.
- **Overuse**: carving every sound makes all of them thin.

### Ducking, sidechain
Turkish: arka planı kısma, ducking · `general`
- **Meaning**: background gets quieter while something important plays.
- **What it changes**: the key moment is clear without being louder.
- **Prompt line**: "While the boss charges, fade our own aura loops to 40 percent over 5
  ticks and back over 20."
- **In Minecraft**: no engine support. Lower your **own** looping instances in `tick()`.
  Never move the player's sliders. NeoForge's `PlaySoundEvent` can swap a sound before
  it plays, but touching other mods' sounds is rude.
- **Overuse**: ducking on every hit makes the background pump.

### Voice limit
Turkish: eşzamanlı ses sınırı · `general`
- **Meaning**: how many sounds can play at once.
- **What it changes**: explains missing sounds in big fights and farms.
- **Prompt line**: "No more than 6 voices from this ability, even with 30 targets."
- **In Minecraft**: about 247 static and 8 streamed. Beyond that, sounds are dropped or
  cut (MC-1538). F3 shows `Sounds: a/247 + b/8`, in recent versions only when that debug
  entry is on. Every loop with `"stream": true` uses one of the 8.
- **Overuse**: do not stream short effects, and do not stream one loop per machine.

### Ear fatigue
Turkish: kulak yorgunluğu · `general`
- **Meaning**: tiredness from long, loud or harsh sound.
- **What it changes**: sets a test: "would you accept this 500 times an hour?"
- **Prompt line**: "Heard every 2 seconds: soft transient, nothing sharp at 2.5 to 5.5
  kHz, 6 variants, quiet."
- **In Minecraft**: mining, steps, machines and auto-attacks are the danger zone.
  Factorio reverted several machine sounds after such complaints.
- **Overuse**: sanding every edge off makes hits weak. Rare sounds may be sharp.

### Contrast
Turkish: karşıtlık, kontrast · `general`
- **Meaning**: a sound seems big because of what came before.
- **What it changes**: power without loudness. Models only know "louder".
- **Prompt line**: "Cut our charge loop 4 ticks before the blast. Then the blast, then 1 s
  with nothing from us."
- **In Minecraft**: you control only your own sounds, so end your loops cleanly.
- **Overuse**: a gap before every attack becomes a tic.
