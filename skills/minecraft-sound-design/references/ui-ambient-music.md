# UI sounds, ambience, loops, music discs

## UI clicks

Vanilla UI is quiet: one click for buttons (`ui.button.click`), a page turn for
books, a few special ones (loom, stonecutter, cartography). No hover sounds.

```java
// client, inside a Screen
Minecraft.getInstance().getSoundManager()
        .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
```
Vanilla `Button` already plays the click; don't add a second one.

| Do | Don't (AI version) |
|---|---|
| reuse `ui.button.click`, `item.book.page_turn`, `ui.loom.select_pattern`, `ui.stonecutter.take_result` | a sci-fi bleep on hover, select, open and close |
| one custom sound for one special action (learning a skill, socketing a gem), < 0.4 s | a "success" jingle every time a slot changes |
| play through `forUI` (MASTER, non-positional) | `level.playSound` at the player's feet for UI |
| keep custom UI sounds mono, quiet, in the mod's style | stereo, mastered loud, with reverb |

## Block ambience (random one-shots)

Vanilla's campfire, furnace and lava do this in `animateTick` (client):
```java
@Override
public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
    if (random.nextInt(10) == 0) {   // not every tick
        level.playLocalSound(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5,
                ModSounds.BELLOWS_CREAK.get(), SoundSource.BLOCKS,
                0.5F + random.nextFloat() * 0.3F, 0.9F + random.nextFloat() * 0.2F, false);
    }
}
```
Random chance + random pitch/volume + several variants = it never sounds looped.

## Ambient loops (machines, auras, channels)

```java
public class MachineHumSound extends AbstractTickableSoundInstance {
    private final MachineBlockEntity be;

    public MachineHumSound(MachineBlockEntity be) {
        super(ModSounds.MACHINE_HUM.get(), SoundSource.BLOCKS, SoundInstance.createUnseededRandom());
        this.be = be;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.6F;
        this.x = be.getBlockPos().getX() + 0.5;
        this.y = be.getBlockPos().getY() + 0.5;
        this.z = be.getBlockPos().getZ() + 0.5;
    }

    @Override
    public void tick() {
        if (be.isRemoved() || !be.isRunning()) {
            this.stop();
        }
    }
}
// client: start once when the machine starts running, keep a reference so you don't start a second one
Minecraft.getInstance().getSoundManager().play(new MachineHumSound(be));
```
- Start it once, keep the instance, check `soundManager.isActive(instance)` before
  starting another.
- For a sound that follows the player (a channeled beam), update `x/y/z` from
  the player in `tick()`.
- Loop file: `"stream": true`, 5-30 s, low even texture (see `audio-production.md`).
- Add a separate start sound and stop sound; machines that just cut in and out
  sound broken.

## Biome ambience (worldgen biome JSON)

```json
"effects": {
  "ambient_sound": "mymod:ambient.ash_fields.loop",
  "mood_sound": {
    "sound": "mymod:ambient.ash_fields.mood",
    "tick_delay": 6000,
    "block_search_extent": 8,
    "offset": 2.0
  },
  "additions_sound": {
    "sound": "mymod:ambient.ash_fields.additions",
    "tick_chance": 0.0111
  }
}
```
Those numbers are the vanilla ones (nether biomes). The loop is a quiet bed;
`additions` are the 6-12 short variant one-shots (a crackle, a distant creak) that
make it feel alive. AI biomes ship one 2-minute stereo "dark ambience" track as
the loop.

## Music discs

- Jukebox playback is positional: export **mono**, `"stream": true`, category
  `RECORDS` (vanilla handles the category).
- Registration: `loader-registration.md` (1.20.1 `RecordItem`, 1.21+ `jukebox_song`).
- Length must match the file (`length_in_seconds` / ticks), or comparators and
  "Now playing" timing are wrong.
- Style: vanilla discs are short pieces with a clear melody, often lo-fi synth or
  simple instruments, not orchestral trailer music and not full-length pop songs.
- Only music you wrote or licensed for this use. No covers of anime openings, no
  AI-generated tracks unless the tool's license clearly allows distribution, and
  say which tool made it in `CREDITS`.

## Background music

- Stereo is fine here (`MUSIC` is not positional), `"stream": true`.
- Vanilla music is calm, sparse and plays rarely, with long silences. Don't loop
  one track nonstop; use vanilla's music system (biome `music` field, or a
  `Music` with min/max delay) so it behaves like vanilla music and respects the
  Music slider.
