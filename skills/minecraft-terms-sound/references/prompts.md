# From vague request to precise request

Each pair shows a request as people type it, a rewrite that names decisions, and why
each term is there. Values are starting points: change them to fit the mod.
Turkish requests are included because the wording is as vague in any language.

Contents: spell cast, heavy hit, footsteps, boss warning, machine, biome, boss music,
interface, new mob, block set, treasure, "sounds AI" repair, whole mod brief.

## 1. Spell cast
**Vague**: "Make an epic sound for my frost spell." / "Buz büyüme güzel bir ses ekle."

**Precise**:
> Frost cast, one-shot. Foley of ice cubes cracking in a glass, one tapped-glass
> sweetener about 12 dB below. Transient in the first 10 ms, body 200 ms, tail under 300
> ms, dry. 4 separate takes, pitch 0.92 to 1.08. Mono, 16 blocks, `SoundSource.PLAYERS`,
> within 2 dB of `entity.blaze.shoot`. Subtitle "Frost cracks". No choir, no shimmer, no
> sub-bass.

- **Foley** picks a material, so "frost" is not a synth pad.
- **Sweetener with a level** lets it be magical without being only magic.
- **Tail and dry** keep fast casting readable.
- **Takes and pitch** fix repetition.
- **The reference event** stops trailer loudness.

## 2. Heavy hit
**Vague**: "The hammer hit needs more power." / "Çekiç daha güçlü hissettirsin."

**Precise**:
> Do not raise the volume. Sharper transient (iron on stone, 10 ms), mid-range thump at
> 150 to 300 Hz, then 5 pebble debris ticks over 400 ms, each quieter. Stop our swing
> sound 1 tick before the hit. Transient lands on the damage tick.

- **Transient, thump, debris** split "power" into parts you can build.
- **Contrast** makes the same level feel bigger.
- **Layer sync** joins sound and damage into one event.

## 3. Footsteps and mining
**Vague**: "Add sounds to my marble block."

**Precise**:
> Use `SoundType.STONE` unless marble must stand out. If it must: own set, step 6 takes,
> hit 6 takes of 60 ms with no tail, break 4 takes with debris. Soft transients, nothing
> sharp between 2.5 and 5.5 kHz, quiet.

- **SoundType first** avoids needless files.
- **Hit sound** named apart from break, because it plays far more often.
- **Ear fatigue** sets the limit: thousands of plays an hour.

## 4. Boss warning
**Vague**: "The boss attacks feel unfair."

**Precise**:
> Give each of the 3 attacks its own telegraph sound, 20 to 30 ticks before damage: slam =
> rising stone groan, sweep = chain drag on stone, summon = three knocks.
> Mono, volume 3.0 in code so it reaches 48 blocks, `SoundSource.HOSTILE`. Top of the mix
> hierarchy. Fade the boss's own idle loop to 40 percent while a warning plays. Each has
> its own subtitle.

- **Telegraph** puts the information before the damage.
- **Range by volume** reaches ranged players without hurting close ones.
- **Ducking your own loop** is the part the engine allows.
- **Subtitles** make the fight playable without sound.

## 5. Machine
**Vague**: "Add a sound to the grinder." / "Makineye çalışma sesi koy."

**Precise**:
> Start 600 ms, seamless 6 s loop, stop 800 ms. Quiet loop of a stone wheel, plus a sound
> accent when the piston is lowest. Loop pitch 0.9 to 1.2 follows speed, smoothed over 5
> ticks. `attenuation_distance` 10. At most the 4 nearest grinders play.
> `SoundSource.BLOCKS`.

- **Start, loop, stop** gives weight.
- **Accent** ties the sound to the animation.
- **Instance cap** protects big bases and the voice limit.

## 6. Biome
**Vague**: "Make the ash biome feel spooky and immersive."

**Precise**:
> Ambient bed: 20 s of dry wind, no event you can point at, volume about 0.6. Additions: 10
> one-shots of 0.5 to 2 s (ember pop, far collapse, ash slide), `tick_chance` 0.0111, two
> of them rare at weight 1. Mood: 5 takes, `tick_delay` 6000. No music. One spot emitter:
> dead trees creak, heard to 8 blocks.

- **Bed plus additions** cannot be learned like one long track.
- **Mood** ties fear to darkness, as vanilla does.
- **Silence** in place of music is the spooky part.

## 7. Boss music
**Vague**: "Epic boss music that loops."

**Precise**:
> Horizontal sections: intro 8 s, phase 1 loop 32 s, phase 2 loop 32 s, ending 4 s. Same
> 4-note leitmotif as the ruin's music box. Phase change only at the end of a section.
> Fade over 60 ticks on death, 100 on retreat, stop on logout and dimension change.
> `SoundSource.MUSIC`, stereo, streamed.

- **Sections** make phase changes musical.
- **Leitmotif** connects place and boss.
- **Fade-out rules** cover the cases where music gets stuck.

## 8. Interface
**Vague**: "Make the skill menu satisfying."

**Precise**:
> Keep the vanilla click on buttons. No hover, open or close sounds. One auditory icon when
> a skill is learned: wax seal pressed on paper, 200 ms, played with `forUI`. Learning
> several in a row climbs a pentatonic pitch step, capped at 5.

- **Auditory icon** says what happened.
- **Pitch step** gives satisfaction where it was earned.

## 9. New mob
**Vague**: "Add sounds for my bark golem."

**Precise**:
> One voice set from one source: green wood twisted by hand. Idle 3 takes, hurt 4, death 1
> longer with falling pitch, step 4 (hollow trunk on soil), warning 1 unique. Adults 0.8
> to 1.2, babies 1.3 to 1.7. Idle quiet and rare. No roar library, no zombie or dragon events.

- **One source** makes one creature.
- **Iconic sounds banned** keeps vanilla meanings intact.

## 10. Treasure and rewards
**Vague**: "Opening the chest should feel rewarding."

**Precise**:
> Latch click, 6 ticks of nothing, lid creak, then one 2 s stinger on first opening only.
> Later openings: latch and creak.

- **Silence** does the work of a drum roll.
- **Stinger once** keeps it special.

## 11. Repair: "my sounds feel AI-made"
> Check every custom sound against this list and give me a table before you change
> anything: material named? transient in the first 10 ms? tail under 300 ms or resonant on
> purpose? dry? mono? takes for frequent events? pitch randomized? right SoundSource?
> loudness beside the vanilla event with the same job? subtitle? Then fix the ones heard
> most often first.

- Order matters: a footstep fault is heard a thousand times before an ultimate is.

## 12. Brief for a whole mod
> Sound palette: oak, hemp rope, cast iron, parchment. Every sound uses two of them. Dry,
> short, mono, about as loud as vanilla. Hierarchy: danger, own hit, own cast, others,
> machines, ambience. Three earcons in total. One leitmotif of four notes for the final
> boss, its arena and its disc. No reverb, risers, choirs or iconic vanilla sounds.
> Placeholders are vanilla event aliases, listed in SOUNDS_TODO.md.

- Put this in the project's agent notes, so every later request starts from it.
