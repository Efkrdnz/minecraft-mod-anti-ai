---
name: minecraft-sound-design
description: Use when adding or changing any sound in a Minecraft mod on any loader or version (Forge, NeoForge, Fabric, MCreator; 1.20.1, 1.21.x) - sounds.json, SoundEvent registration, ability and spell sounds, block and item sounds, mob sounds, UI clicks, ambient loops, biome ambience, music discs, subtitles, or picking/recording/synthesizing audio files. Replaces cinematic trailer whooshes, stock "epic" impacts, single-variant sounds, stereo files and missing subtitles with short, varied, mono, vanilla-loud sounds that fit Minecraft.
---

# Sounds that fit Minecraft

## Why AI mod sounds all sound the same

Ask a model for "a sound for the fireball ability" and you get one of three things:

1. **No sound at all**, or `SoundEvents.ENDER_DRAGON_GROWL` / `GENERIC_EXPLODE`
   at full volume for every ability in the mod.
2. **A stock cinematic file**: trailer whoosh, sub-bass "braam", riser, reverb tail
   two seconds long, stereo, mastered at 0 dBFS. It sounds like a movie ad playing
   inside a block game, it is louder than everything vanilla does, and it ignores
   distance because it is stereo.
3. **One file, one variant, no subtitle, played every tick.** The tenth cast sounds
   exactly like the first; a channeled ability turns into a machine gun; deaf and
   muted players get nothing.

Vanilla does the opposite: short dry sounds made of real foley (wood, stone,
cloth, glass, fire, water) or simple synthesis, 3 to 6 variants per frequent
event, a small random pitch on every play, mono files so they sit in the world,
a short subtitle for every sound, and the right sound category so the player's
volume sliders work.

## Rules

### Must
- **Every event in `sounds.json` has a `subtitle`**, and the key exists in
  `en_us.json`. Vanilla wording: `"<Thing> <verb>s"` ("Blaze shoots", "Ember Dash
  crackles"). See `references/sounds-json.md`.
- **Frequent sounds get 3+ variants** (steps, hits, casts, ticks of a machine).
  Rare big sounds may have 1-2 variants plus pitch randomization in code.
- **Randomize pitch on every play**, small: `1.0F + (rand.nextFloat() - rand.nextFloat()) * 0.2F`
  (vanilla's idiom, about 0.8-1.2). Volume variation is optional and small.
- **Positional sounds are mono OGG Vorbis.** Stereo files do not attenuate or pan;
  they play at full volume no matter how far away the source is. Only menu/background
  music may be stereo. Music discs are positional, so mono.
- **Match vanilla loudness.** Compare against a vanilla sound with the same role, in
  game, at the same distance. A spell should not be louder than a ghast shooting.
- **Short attack, short tail.** The transient lands in the first few milliseconds
  (trim leading silence), the tail fades out cleanly, no baked-in big reverb.
- **Right `SoundSource` (category)**: `PLAYERS` for the player's abilities, `HOSTILE`
  / `NEUTRAL` for mobs, `BLOCKS` for blocks and machines, `AMBIENT` for ambience,
  `RECORDS` for jukebox music, `MUSIC` for background music, `MASTER` (via
  `SimpleSoundInstance.forUI`) for UI clicks.
- **Play on the right side, once.** Server: `level.playSound(null, x, y, z, ...)`
  plays for everyone. If the client already predicted it, pass that player instead
  of `null` so they don't hear it twice. Never also play it again on the client.
- **Build ability sounds in the mod's art style.** One sound family per mod, see
  `references/style-sound-kits.md` (styles match `minecraft-art-styles`).
- **Only ship audio you may ship**: self-recorded, self-synthesized, CC0 or properly
  credited. Keep a `CREDITS` list. See `references/licensing.md`.

### Must not
- No trailer whooshes, braams, risers, sub drops, orchestral hits, "epic impact"
  packs, sci-fi UI bleeps from stock libraries, or TTS/voice lines like "Ability
  ready" unless the user asks for them.
- No ripped audio: anime, films, other games, YouTube "free SFX" uploads, and no
  re-saved or resampled vanilla `.ogg` files (Mojang's assets; reference vanilla
  *events* instead, which is fine).
- No sound played every tick for a held or channeled ability. Use one looping
  `AbstractTickableSoundInstance`, or one sound every N ticks with variation.
- No one sound per particle or per hit target in a loop. It eats the sound channels
  and cuts off other sounds.
- No `volume` above 1.0 to make something "louder"; above 1.0 only widens the
  hearing range (`16 * volume` blocks for variable-range events), it never gets
  louder. Fix loudness in the file.
- No reusing one iconic vanilla sound for everything (dragon growl, wither spawn,
  warden roar, totem). Iconic sounds tell the player a specific vanilla thing
  happened.

## How to build an ability sound (the hand-made way)

1. Name the material of the effect: fire, ice, stone, wood, metal, cloth, water,
   glass/crystal, soul, machine. That decides the source sounds, not the word "magic".
2. Make 2 or 3 short layers, each from one place:
   - **body**: real foley of that material (snap a branch, crumple paper, drop
     gravel, flick a lighter, strike a glass), or a vanilla event of that material;
   - **transient**: a click, knock or tick at the start so it reads instantly;
   - **color** (optional): a quiet tone, chime or noise burst in the style's family.
3. Keep it under ~1.5 s for casts and hits, under ~0.4 s for UI and ticks.
4. Export mono OGG, 3-4 variants (re-record, or vary the layers and pitch slightly),
   normalize against a vanilla reference. Recipes: `references/audio-production.md`.
5. Write `sounds.json`, subtitles and registration (`references/loader-registration.md`).
6. Play it once per action, with random pitch, in the right category.
7. Run `scripts/sound_lint.py` on the mod.

While no real audio exists yet, layering vanilla events (`"type": "event"` in
`sounds.json`, or two `playSound` calls with different pitches) is a good,
honest placeholder. Say so to the user.

## Files

| File | Read it for |
|---|---|
| `references/sounds-json.md` | Every `sounds.json` field, paths, subtitles, categories, playing sounds correctly |
| `references/loader-registration.md` | SoundEvent, SoundType and music disc code for Forge 1.20.1, NeoForge 1.21.1, Fabric 1.21.1 |
| `references/audio-production.md` | Format, mono, loudness, envelope, EQ, layering, simple synthesis, ffmpeg recipes |
| `references/style-sound-kits.md` | Ability sound kits for vanilla-faithful, rustic, arcane/runic, tech/industrial, nature/organic, dark/eldritch |
| `references/ui-ambient-music.md` | UI clicks, block ambience, ambient loops, biome ambience, music discs, background music |
| `references/licensing.md` | Where to get sounds you may ship, what to avoid, how to credit |
| `examples/before-after.md` | Six AI-default vs hand-made sound setups with code |
| `examples/sounds.json`, `examples/en_us.json` | A complete good sound setup for a small fire-ability mod |
| `examples/lint-fixture/` | A deliberately bad mod to try the lint script on |
| `scripts/sound_lint.py` | Checks sounds.json, lang, OGG files and Java registrations |
| `preview/` | Before/after preview: listenable demos, waveform image, lint on both (synthesized) |

## Lint

```bash
python scripts/sound_lint.py path/to/mod/src/main/resources
python scripts/sound_lint.py path/to/mod --src path/to/mod/src/main/java --deep
```
Standard library only. `--deep` also uses `ffmpeg` (if installed) to report peaks,
leading silence and loudness. Exit code 1 when there is an error.

## Checklist (before calling a sound done)

- [ ] Every event has a subtitle, every subtitle key is in `en_us.json`, worded "<Thing> <verb>s".
- [ ] Frequent events have 3+ variants; every play randomizes pitch a little.
- [ ] All positional files are mono OGG Vorbis; only music is stereo; long files use `"stream": true`.
- [ ] Loudness checked in game next to a vanilla sound of the same role; peak below about -1 dBFS.
- [ ] Leading silence trimmed; tail short and clean; no baked-in hall reverb.
- [ ] Sources are foley, simple synthesis or vanilla events; no trailer whoosh, braam, riser, ripped clip.
- [ ] Correct `SoundSource`; UI sounds via `SimpleSoundInstance.forUI`.
- [ ] Played once per action on the server (or predicted correctly), never per tick or per particle.
- [ ] Sounds belong to the mod's art style family (`references/style-sound-kits.md`).
- [ ] Every non-vanilla file has a known source and license in `CREDITS`.
- [ ] `scripts/sound_lint.py` passes with no errors.
