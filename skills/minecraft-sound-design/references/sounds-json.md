# sounds.json, subtitles, categories, playback

Same format on Forge, NeoForge and Fabric (it is vanilla's resource format).

## Where things go

```
src/main/resources/assets/<modid>/
  sounds.json                         one file per namespace
  sounds/ability/ember_dash1.ogg      files, referenced as "<modid>:ability/ember_dash1"
  lang/en_us.json                     subtitle text
```
- Paths and names: lowercase `a-z 0-9 _ . - /` only. No spaces, no capitals.
  A bad name fails silently or crashes resource loading.
- The `.ogg` extension is left out in `sounds.json`.
- Event ids are usually dotted, vanilla style: `ability.ember_dash`,
  `block.forge_bellows.blow`, `entity.ash_wraith.hurt`, `ui.spellbook.page`.

## Format

```json
{
  "ability.ember_dash": {
    "subtitle": "subtitles.mymod.ability.ember_dash",
    "sounds": [
      "mymod:ability/ember_dash1",
      "mymod:ability/ember_dash2",
      { "name": "mymod:ability/ember_dash3", "pitch": 1.1 },
      { "name": "mymod:ability/ember_dash4", "volume": 0.85, "weight": 2 }
    ]
  }
}
```

Event fields:

| Field | Default | Notes |
|---|---|---|
| `sounds` | - | list of variants; one is picked at random (by `weight`) each play |
| `subtitle` | none | lang key; always set it |
| `replace` | `false` | only meaningful when a resource pack or mod overrides an existing event; `true` drops the earlier variants instead of adding to them |

Variant fields (string form = just `name`):

| Field | Default | Notes |
|---|---|---|
| `name` | - | file path, or an event id when `type` is `event` |
| `type` | `file` | `event` = play another sound event (e.g. a vanilla one) as this variant |
| `volume` | 1.0 | 0.0-1.0, multiplies the play volume. Use it to balance variants, not to "boost" |
| `pitch` | 1.0 | fixed multiplier on top of the code's pitch; final pitch is clamped to 0.5-2.0 |
| `weight` | 1 | relative chance |
| `stream` | false | `true` for anything long (music, discs, loops over ~10 s); streamed from disk |
| `preload` | false | `true` loads it at resource load; only for sounds that must play with no delay the first time |
| `attenuation_distance` | 16 | blocks until silent on the client. It does not make the server send the sound farther: a server-played sound only goes to players within 16 blocks x volume (volume above 1.0). For a sound that must carry, raise the volume in code and set the loudness in the file |

### Variants: how many

| Sound | Variants | Why |
|---|---|---|
| steps, hits, footfalls, machine ticks, casts used every few seconds | 4-6 | heard constantly; repetition is the most obvious tell |
| ability cast / impact, block break/place, mob hurt | 3-4 | |
| rare big events (boss phase, ultimate, portal open) | 1-2 + code pitch randomization | the player hears it rarely |
| UI clicks | 1-2 | vanilla has one click, played with a fixed pitch |
| music, loops | 1 | stream |

Cheap honest variants when you only have one recording: cut it at different
points, swap or drop a layer, change the transient, and give each variant a
slightly different fixed `pitch` (0.9 / 1.0 / 1.08). Do not make "variants" that
are the same file at different `pitch` only; the ear catches it.

### Mixing in vanilla events

```json
"ability.frost_lance.cast": {
  "subtitle": "subtitles.mymod.ability.frost_lance.cast",
  "sounds": [
    "mymod:ability/frost_lance1",
    "mymod:ability/frost_lance2",
    { "name": "minecraft:block.glass.break", "type": "event", "volume": 0.6, "pitch": 1.4 }
  ]
}
```
An `event` variant is one of the random choices, not a layer. To layer, play two
events in code at the same time (see below). Referencing vanilla events is fine;
copying vanilla `.ogg` files into your jar is not (see `licensing.md`).

## Subtitles

Shown when the player turns on "Show Subtitles" (Accessibility). Many deaf and
hard-of-hearing players play with them on. A sound without a subtitle is invisible
to them, and it is the easiest AI tell to spot in a review.

```json
"subtitles.mymod.ability.ember_dash": "Ember Dash crackles",
"subtitles.mymod.ability.frost_lance.cast": "Frost Lance forms",
"subtitles.mymod.block.forge_bellows.blow": "Bellows blow",
"subtitles.mymod.entity.ash_wraith.hurt": "Ash Wraith hurts",
"subtitles.mymod.ui.spellbook.page": "Page turns"
```
- Key convention: `subtitles.<modid>.<event id>`.
- Wording: thing + present-tense verb, 2-4 words, sentence case, no period, no
  emoji, no "!" ("Zombie groans", "Chest locked", "Fire crackles").
- Name what the player would recognize: the ability or mob name, not "Sound plays"
  or "Magic". Several events may share one subtitle ("Ember Dash crackles" for cast
  and loop).

## Categories (`SoundSource`)

| Category | Use for |
|---|---|
| `PLAYERS` | the player's own abilities, item use, armor, player attacks |
| `HOSTILE` / `NEUTRAL` | hostile / passive mobs (vanilla picks by mob) |
| `BLOCKS` | block break/place/use, machines, doors, furnaces |
| `AMBIENT` | ambient loops, cave/biome sounds, random block ambience |
| `WEATHER` | rain, thunder and weather-like effects |
| `RECORDS` | jukebox / music disc playback |
| `MUSIC` | background and menu music |
| `VOICE` | narration/voice (rare in mods) |
| `MASTER` | UI clicks (`SimpleSoundInstance.forUI` uses it) |

AI mods put everything in `MASTER` or `PLAYERS`, so the player can't turn the
mod's machines down without muting themselves.

## Playing sounds correctly

### Server-side action (abilities, block use, mob actions)
```java
// everyone nearby hears it, including the caster
level.playSound(null, player.getX(), player.getY(), player.getZ(),
        ModSounds.EMBER_DASH.get(), SoundSource.PLAYERS,
        1.0F, 1.0F + (level.random.nextFloat() - level.random.nextFloat()) * 0.2F);
```
- First argument is "the player who already heard it". `null` = send to everyone.
  Pass the player only if their client already played it (client-side prediction).
- On a client, `level.playSound(null, ...)` plays nothing (the client only plays it
  when the first argument is the local player). Client-only sounds use
  `level.playLocalSound(x, y, z, sound, source, vol, pitch, false)`.
- `Entity#playSound(sound, vol, pitch)` is a shortcut that respects `isSilent()`.

### Layering two events at once
```java
float p = 1.0F + (rand.nextFloat() - rand.nextFloat()) * 0.15F;
level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.7F, p * 1.2F);
level.playSound(null, pos, ModSounds.EMBER_CRACKLE.get(), SoundSource.PLAYERS, 0.5F, p);
```
Use the same random factor for both so the layers move together.

### Held / channeled / looping sounds
One `AbstractTickableSoundInstance` on the client that follows the source and
stops itself. See `ui-ambient-music.md`. Not `playSound` every tick.

### How many at once
The sound engine has a limited pool of channels. A loop that plays one sound per
particle, per block in an area, or per entity hit can cut off other sounds
(including vanilla ones). One sound per action; for area effects, one sound at the
center, maybe a second quieter one later.
