# Ambience and music

What the player hears when nothing happens, and when music should speak.

Contents: ambient bed, additions, mood sound, spot emitter, silence, diegetic sound,
drone, music delay, leitmotif, stinger, vertical layering, horizontal resequencing,
music fade-out, music disc.

### Ambient bed
Turkish: ortam yatağı, ambiyans zemini · `general`
- **Meaning**: the quiet, even background loop of a place.
- **What it changes**: the place has air. AI ships one long track with everything in it,
  and the player learns it in minutes.
- **Prompt line**: "Bed: 20 s loop of low wind through stone, no single event you could
  point at, quiet."
- **In Minecraft**: `ambient_sound` in the biome `effects`. Vanilla only uses it in
  special biomes: plains has none. Nether loops play at 0.5 to 0.85 volume, streamed.
  From 1.21.11 it is `loop` inside the attribute `minecraft:audio/ambient_sounds`.
- **Overuse**: a bed in every biome removes the calm that makes the special ones work.

### Additions
Turkish: ek ortam sesleri, rastgele ekler · `minecraft`
- **Meaning**: short random one-shots over the bed: a crackle, a far creak.
- **What it changes**: the place feels alive and never loops.
- **Prompt line**: "10 additions, 0.5 to 2 s, `tick_chance` 0.0111 (about one every 4.5
  s), common ones quiet, two rare odd ones at weight 1."
- **In Minecraft**: `additions_sound` with `sound` and `tick_chance`. In 1.21.11 it is a
  list called `additions`, so several groups can have their own chance.
- **Overuse**: additions that sound like mobs make players turn around for nothing.

### Mood sound
Turkish: gerilim ortam sesi, mood sesi · `minecraft`
- **Meaning**: a rare unsettling sound driven by darkness, as in vanilla caves.
- **What it changes**: dread comes from the place and builds up. It is not a jump scare timer.
- **Prompt line**: "Mood: 6 takes, `tick_delay` 6000, `block_search_extent` 8, `offset` 2.0."
- **In Minecraft**: `mood_sound`. Each tick the game samples a random block within 8 of
  the player. Darkness raises mood, light lowers it. In full darkness it plays about
  every 6000 ticks (5 minutes). F3 shows the percentage.
- **Overuse**: a `tick_delay` of 600 turns dread into noise.

### Spot emitter
Turkish: noktasal ortam sesi · `general`
- **Meaning**: ambience from a visible object: a drip, a torch, a nest.
- **What it changes**: ambience you can walk to and find.
- **Prompt line**: "The shrine whispers from the block itself, 1 in 200 per display tick,
  heard to 8 blocks."
- **In Minecraft**: `Block#animateTick` with `playLocalSound`. Newer vanilla blocks do
  this too: dead bush, dry grass and firefly bush (after 1.21.1) have 11 or 12 takes each.
- **Overuse**: hundreds of emitters in one room. Lower the chance when the block is common.

### Silence
Turkish: sessizlik, boşluk · `general`
- **Meaning**: planned time with no sound from you.
- **What it changes**: the most ignored tool. C418 recalls the music starting only after 15
  to 20 minutes, and says the silence between plays helped.
- **Prompt line**: "No music in the arena until the first hit. 3 s of nothing after the boss dies."
- **In Minecraft**: the pale garden does this: empty music list and `music_volume` 0.0 (1.21.4).
- **Overuse**: silence where the player needs feedback reads as a bug.

### Diegetic and non-diegetic sound
Turkish: diegetik ses (oyun dünyasında duyulan), diegetik olmayan ses · `general`
- **Meaning**: diegetic sound exists in the world and characters could hear it.
  Non-diegetic sound is only for the player, like the score or interface.
- **What it changes**: one question decides position, category and subtitle. Models put
  score-like stings on ordinary blocks.
- **Prompt line**: "Diegetic only: the altar hums because its crystal vibrates. No musical
  sting on use."
- **In Minecraft**: a jukebox is diegetic (RECORDS, positional). Biome music is not (MUSIC).
- **Overuse**: do not force a world source on interface feedback. A click is fine.

### Drone
Turkish: dron ses, sürekli alçak ton · `general`
- **Meaning**: one long, low, nearly unchanging tone.
- **What it changes**: tension without melody.
- **Prompt line**: "Drone from a bowed metal plate, slow movement, only within 24 blocks of the gate."
- **In Minecraft**: a ticking loop whose volume follows distance.
- **Overuse**: the default for "dark". Use it in one place in the mod, not in every one.

### Music delay
Turkish: müzik aralığı · `minecraft`
- **Meaning**: the waiting time between tracks.
- **What it changes**: music stays an event. AI starts the next track at once.
- **Prompt line**: "Biome music: `min_delay` 12000, `max_delay` 24000, `replace_current_music` false."
- **In Minecraft**: `music` in the biome `effects`, a single object in 1.20.1 and 1.21.1.
  In 1.21.4 it is a weighted list, each entry `{"data": {...}, "weight": 1}`, plus `music_volume`.
  In 1.21.11 it moves to `minecraft:audio/background_music`. 12000 to 24000 ticks is 10
  to 20 minutes. On Fabric, `BiomeModifications` can add sounds and music to existing
  biomes.
- **Overuse**: 20 minutes is too long for a boss arena or a place visited for 5 minutes.

### Leitmotif
Turkish: leitmotif, ana motif · `general`
- **Meaning**: a short musical phrase tied to a character, place or idea, varied but recognizable.
- **What it changes**: the disc, the boss and the final item feel related.
- **Prompt line**: "Motif: D, F, A, G. The ruin plays it slow on a music box, the boss plays
  it low, the disc plays it whole."
- **In Minecraft**: hide it in short sounds too: three of its notes as the unlock chime.
- **Overuse**: a motif per item means none is remembered. One to three per mod.

### Stinger
Turkish: müzikal vurgu, stinger · `general`
- **Meaning**: a very short musical phrase on one event.
- **What it changes**: marks a rare moment without starting a track.
- **Prompt line**: "Discovery stinger: 2 s, three notes on a hammered dulcimer, first
  visit only."
- **In Minecraft**: a listener-relative sound on that player's client. Advancements
  already have their own toast sounds, so do not double them.
- **Overuse**: once per hour is special, once per chest is a slot machine.

### Vertical layering
Turkish: dikey katmanlı müzik · `general`
- **Meaning**: several tracks of one piece run in sync, and the game turns each up or down.
- **What it changes**: intensity changes inside one piece of music, with no cut.
- **Prompt line**: "Three stems, same length and tempo: pulse, strings, drums. Drums fade
  in over 40 ticks below half health."
- **In Minecraft**: one looping instance per stem, started on the same tick with volume 0
  (`canStartSilent()` true). Exact sync over a long fight is not guaranteed, so test it.
  Each streamed stem uses one of about 8 slots.
- **Overuse**: too much for a mob or a village. Boss fights and dimensions only.

### Horizontal resequencing
Turkish: yatay müzik akışı, bölüm bölüm müzik · `general`
- **Meaning**: the piece is cut into sections and the game picks the next one.
- **What it changes**: phase changes land in the music, not on top of it.
- **Prompt line**: "Sections: intro 8 s, phase 1 loop 32 s, bridge 4 s, phase 2 loop 32 s.
  Move on only when a section ends."
- **In Minecraft**: count ticks from the start and queue the next section. One tick is 50
  ms, so leave a held note at the joins.
- **Overuse**: with short sections the player hears the scissors.

### Music fade-out
Turkish: müziğin sönerek bitmesi · `general`
- **Meaning**: the music leaves over seconds, not in one tick.
- **What it changes**: the end of a fight feels finished. An abrupt stop is a common mod tell.
- **Prompt line**: "On death, fade boss music over 60 ticks. On retreat past 48 blocks, over 100."
- **In Minecraft**: lower `volume` in the instance's `tick()`, then `stop()`. Handle
  dimension change, death and logout too, or it plays forever.
- **Overuse**: a slow fade when phase 2 should hit hard. Cut there, with a transient on top.

### Music disc
Turkish: müzik plağı, plak · `minecraft`
- **Meaning**: a piece played by a jukebox in the world.
- **What it changes**: the place for a strong tune. Background music has to be restrained,
  discs do not.
- **Prompt line**: "Disc: 2 min 10 s, one clear hook, small band, mono, ends properly."
- **In Minecraft**: 1.20.1 uses `RecordItem` with a length in ticks. 1.21 and later use a
  `jukebox_song` JSON with `length_in_seconds`. Code in `minecraft-sound-design`.
- **Overuse**: a disc in every structure devalues them.
