# Before / after: sounds

Code is NeoForge 1.21.1 / Mojang mappings. Registration for other loaders:
`references/loader-registration.md`.

---

## 1. Fireball ability

### Before (AI default)
```java
level.playSound(null, player.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL,
        SoundSource.MASTER, 3.0F, 1.0F);
```
```json
"fireball": { "sounds": ["mymod:epic_fire_whoosh"] }
```
`epic_fire_whoosh.ogg`: 2.8 s stereo trailer whoosh with a sub-bass hit and hall
reverb, peaks at 0 dBFS. No subtitle, one variant, MASTER category, a dragon
growl on every cast, volume 3 "to make it louder" (it only makes it heard 48
blocks away).

### After
```json
"ability.ember_bolt.cast": {
  "subtitle": "subtitles.mymod.ability.ember_bolt.cast",
  "sounds": ["mymod:ability/ember_bolt1", "mymod:ability/ember_bolt2",
             "mymod:ability/ember_bolt3", {"name": "mymod:ability/ember_bolt4", "pitch": 1.08}]
}
```
Files: crumpled cellophane + lighter flick + a quiet knock at the start, 0.5 s,
mono, matched to `entity.blaze.shoot`.
```java
level.playSound(null, player.getX(), player.getEyeY(), player.getZ(),
        ModSounds.EMBER_BOLT_CAST.get(), SoundSource.PLAYERS, 0.9F,
        1.0F + (level.random.nextFloat() - level.random.nextFloat()) * 0.2F);
```

## 2. Channeled beam

### Before
```java
// in the ability tick, every tick while held
level.playSound(null, pos, ModSounds.BEAM.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
```
20 overlapping copies a second, a buzzing wall that cuts off other sounds.

### After
Server plays a start sound once; client runs one looping instance that follows
the player and stops itself; server plays a release sound once.
```java
public class BeamLoopSound extends AbstractTickableSoundInstance {
    private final Player player;
    public BeamLoopSound(Player player) {
        super(ModSounds.BEAM_LOOP.get(), SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
        this.player = player; this.looping = true; this.delay = 0; this.volume = 0.5F;
    }
    @Override public void tick() {
        if (player.isRemoved() || !BeamAbility.isChanneling(player)) { stop(); return; }
        x = player.getX(); y = player.getEyeY(); z = player.getZ();
    }
}
```

## 3. Area slam (hits many mobs)

### Before
```java
for (LivingEntity e : targets) {
    e.hurt(...);
    level.playSound(null, e.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 2.0F, 1.0F);
}
for (int i = 0; i < 360; i += 10) { /* particle + sound per particle */ }
```
### After
One impact at the center (stone/gravel body + low wood thump, 3 variants), and
the targets' own vanilla hurt sounds do the rest.
```java
level.playSound(null, center.x, center.y, center.z, ModSounds.GROUND_SLAM.get(),
        SoundSource.PLAYERS, 1.0F, 0.9F + level.random.nextFloat() * 0.2F);
```

## 4. Custom block that sounds like nothing

### Before
```java
new Block(BlockBehaviour.Properties.of().strength(2f)) // default STONE sound on a wooden machine
```
or a custom `SoundType` whose five sounds are the same single file.

### After
```java
BlockBehaviour.Properties.of().strength(2f).sound(SoundType.WOOD)          // most blocks: vanilla set
// only if the material is new:
.sound(new DeferredSoundType(1.0F, 1.0F, ModSounds.BELLOWS_BREAK, ModSounds.BELLOWS_STEP,
        ModSounds.BELLOWS_PLACE, ModSounds.BELLOWS_HIT, ModSounds.BELLOWS_FALL))
```
Steps get 6 variants, break/place 4, hit 4, fall 2.

## 5. Spell book GUI

### Before
A synthesized "bleep" on hover, a "whoosh" on open, a "ding-ding" jingle on every
click, all stereo, through `level.playSound` at the player.

### After
Page turn on open (`item.book.page_turn`), vanilla `Button` click, and one custom
0.3 s glass-tap chime (2 variants) only when a spell is learned, via
`SimpleSoundInstance.forUI`.

## 6. Mob with a "scary" voice

### Before
`ambient`, `hurt`, `death` all point to one 4 s stereo demon growl from a horror
sound pack. No subtitles. `getAmbientSoundInterval()` left at default while the
growl is longer than the interval.

### After
```json
"entity.ash_wraith.ambient": {"subtitle": "subtitles.mymod.entity.ash_wraith.ambient",
  "sounds": ["mymod:entity/ash_wraith/idle1", "mymod:entity/ash_wraith/idle2",
             "mymod:entity/ash_wraith/idle3", "mymod:entity/ash_wraith/idle4"]},
"entity.ash_wraith.hurt":    {"subtitle": "subtitles.mymod.entity.ash_wraith.hurt",
  "sounds": ["mymod:entity/ash_wraith/hurt1", "mymod:entity/ash_wraith/hurt2", "mymod:entity/ash_wraith/hurt3"]},
"entity.ash_wraith.death":   {"subtitle": "subtitles.mymod.entity.ash_wraith.death",
  "sounds": ["mymod:entity/ash_wraith/death"]}
```
Breath through teeth pitched down + embers crackle, 0.6-1.2 s, mono. The mob's
`getVoicePitch()` (vanilla) varies the pitch per play.
