# Minecraft's own sound words

Terms from the game and its loaders. Names are Mojang mappings, with Yarn where it differs.

Contents: SoundEvent, event alias, SoundType, hit sound, subtitle, mob voice set,
voice pitch, equip sound, UI sound, iconic sound, vibration.

### SoundEvent
Turkish: ses olayı · `minecraft`
- **Meaning**: a named moment ("the bellows blow"), not a file.
- **What it changes**: "one event per moment" stops one file from serving five jobs, and
  lets resource packs replace them one by one.
- **Prompt line**: "Events: `block.bellows.blow`, `.jam`, `.break`. Name by what happens,
  not by the file."
- **In Minecraft**: register with `SoundEvent.createVariableRangeEvent`. Vanilla uses this for
  everything. Dotted ids: `entity.<mob>.<verb>`, `block.<block>.<verb>`.
- **Overuse**: thirty events for one block nobody can tell apart.

### Event alias
Turkish: olay yönlendirmesi · `minecraft`
- **Meaning**: a `sounds.json` entry that points to another event, not to a file.
- **What it changes**: an honest placeholder: your event, your subtitle, vanilla audio for now.
- **Prompt line**: "Until real audio exists, alias `minecraft:block.barrel.open` at pitch
  0.9 and list it as a placeholder."
- **In Minecraft**: `{"name": "minecraft:block.barrel.open", "type": "event", "pitch": 0.9}`.
- **Overuse**: shipping a mod that only aliases vanilla sounds feels unfinished. Copying
  the vanilla files is not allowed at all.

### SoundType
Turkish: blok ses grubu · `minecraft`
- **Meaning**: the set of five sounds a block has: break, step, place, hit, fall.
- **What it changes**: "give it the right SoundType" fixes blocks that all sound like
  stone. It is the most overlooked line in generated blocks.
- **Prompt line**: "Roof tiles: `SoundType.DECORATED_POT`. Bronze: `COPPER`. Moss brick:
  own set, wet stone, 6 step takes."
- **In Minecraft**: `Properties.sound(...)`. Yarn: `BlockSoundGroup`. For your own events use
  `ForgeSoundType` (Forge 1.20.1) or `DeferredSoundType` (NeoForge 1.21.1).
- **Overuse**: a custom set where vanilla already has the material.

### Hit sound
Turkish: kazma sesi · `minecraft`
- **Meaning**: the quiet tick repeated while a block is mined, separate from the break.
- **What it changes**: it is among the most repeated sounds in a mining mod. Models reuse
  the break sound, which is far too heavy.
- **Prompt line**: "Hit: 60 ms, soft, 6 takes, no tail. Break: 300 ms with debris."
- **In Minecraft**: fourth sound in `SoundType`. The game plays stone hits at volume 0.25
  and pitch 0.5, steps at 0.15, breaks at 1.0 and pitch 0.8. So hit files come out one
  octave lower: test them in game.
- **Overuse**: a characterful hit sound is unbearable after one stack of ore.

### Subtitle
Turkish: altyazı · `minecraft`
- **Meaning**: the short text shown for a sound, with an arrow to its direction.
- **What it changes**: deaf and hard of hearing players get the information, and it makes
  you say what the sound means. Without one the event never appears in the captions.
- **Prompt line**: "Subtitle 'Bellows wheeze'. Thing plus verb, two to four words."
- **In Minecraft**: `"subtitle"` in `sounds.json` plus the lang key. If you cannot write
  one, the sound has no job.
- **Overuse**: subtitles that explain mechanics ("Boss will slam now!") or appear for
  every small layer. Wording rules: `minecraft-content-voice`.

### Mob voice set
Turkish: mob ses seti · `minecraft`
- **Meaning**: idle, hurt, death, step and attack or warning sounds from one creature.
- **What it changes**: they sound like one throat. AI mobs mix a stock roar, a zombie hurt
  and a dragon death.
- **Prompt line**: "One source for the whole set: a dry wooden clack. Idle 3 takes, hurt
  4, death 1 longer version that falls in pitch, warning 1 unique."
- **In Minecraft**: `getAmbientSound()`, `getHurtSound(DamageSource)`, `getDeathSound()`,
  `playStepSound(...)`, `getAmbientSoundInterval()` for how often it speaks.
- **Overuse**: constant idle cries. Raise the interval for mobs that live near the base.

### Voice pitch
Turkish: ses perdesi, yavru sesi · `minecraft`
- **Meaning**: per-mob pitch, higher for babies.
- **What it changes**: a herd sounds like individuals, and young ones like young ones.
- **Prompt line**: "Adults 0.8 to 1.2, babies 1.3 to 1.7. Don't record a separate baby set."
- **In Minecraft**: `getVoicePitch()`. These are the zombie's vanilla ranges.
- **Overuse**: scaling pitch with size for giants turns to mud. Give the giant its own source.

### Equip sound
Turkish: kuşanma sesi · `minecraft`
- **Meaning**: the sound of putting on armor or a trinket.
- **What it changes**: sells the material at the moment the player looks at the item.
- **Prompt line**: "Equip: leather strap and one buckle, 250 ms, no magic layer."
- **In Minecraft**: part of the armor material, a `Holder<SoundEvent>` in 1.21.1. See
  `minecraft-armor-wearables`.
- **Overuse**: a fanfare on equip is a mobile game habit.

### UI sound
Turkish: arayüz sesi · `minecraft`
- **Meaning**: a non-positional sound for menus.
- **What it changes**: "use the vanilla click" is often the right answer. Models add
  hover, open, close and success sounds.
- **Prompt line**: "Buttons keep the vanilla click. One custom sound, only when a rune is
  socketed: stone on stone, 150 ms. No hover sounds."
- **In Minecraft**: `SimpleSoundInstance.forUI(...)`. The vanilla `Button` already clicks.
- **Overuse**: every extra UI sound plays thousands of times.

### Iconic sound
Turkish: simgeleşmiş oyun sesi · `general`
- **Meaning**: a sound players already link to one specific thing.
- **What it changes**: as a ban list it stops the ender dragon growl on a level 1 spell.
- **Prompt line**: "Don't use dragon, wither, warden, totem, raid horn, creeper fuse or
  level-up as ingredients."
- **In Minecraft**: these events carry gameplay meaning: danger, death saved, explosion.
- **Overuse**: reusing one is right when the meaning is the same: a real fuse may hiss like a creeper.

### Vibration, game event
Turkish: titreşim, oyun olayı · `minecraft`
- **Meaning**: what sculk sensors and wardens react to. It is a game event, not the audio.
- **What it changes**: a loud ability that a warden ignores feels wrong. Models assume
  playing a sound is enough.
- **Prompt line**: "The slam also emits a game event, so sculk and wardens react."
- **In Minecraft**: `level.gameEvent(entity, GameEvent.PROJECTILE_SHOOT, pos)`, with the event
  that matches the action. The frequency
  a sensor outputs depends on the event: step 1, projectile shot 3, block activate 10,
  explosion 15. The event is a `Holder` in 1.21.1, a plain object in 1.20.1.
- **Overuse**: events from passive machines flood redstone builds nearby.
