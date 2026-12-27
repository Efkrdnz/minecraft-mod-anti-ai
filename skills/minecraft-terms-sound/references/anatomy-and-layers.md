# Anatomy and layers of a sound

What one sound is made of. Millisecond values without a source are working defaults of
this skill set, not industry standards.

Contents: transient, body, tail, envelope, one-shot, layering, foley, material,
debris, sweetener, mid-range thump, noise burst, timbre, pitch shift and formant,
sound palette, auditory icon, earcon, high-pass and low-pass, dry and wet,
bitcrush.

### Transient
Turkish: vuruş anı, atak, transient · `general`
- **Meaning**: the sharp first moment of a sound, before you can tell its pitch.
- **What it changes**: the action feels instant. AI files often start with silence or a
  fade-in, which reads as input lag.
- **Prompt line**: "Start with a dry wooden click in the first 10 ms. Trim all leading silence."
- **In Minecraft**: nothing in the engine adds it. It has to be in the `.ogg`.
- **Overuse**: a hard click on soft things (wool, moss, healing) or on every ambient
  one-shot becomes tiring and drowns quieter sounds.

### Body
Turkish: gövde · `general`
- **Meaning**: the middle part that says what the thing is and how big it is.
- **What it changes**: forces a choice of object and size. Without it you get a click
  plus reverb, with nothing in between.
- **Prompt line**: "Body: 150 to 250 ms of a heavy clay pot dragged on stone."
- **In Minecraft**: check it against a vanilla block of the same material.
- **Overuse**: a long body on a fast action overlaps itself. Keep it shorter than the
  time between two uses.

### Tail
Turkish: kuyruk, sönüm · `general`
- **Meaning**: what is left after the body: ringing, dust, air, room.
- **What it changes**: stops the two second trailer decay that turns three casts into mush.
- **Prompt line**: "Tail under 300 ms, fading to true silence, no reverb."
- **In Minecraft**: every overlapping tail is a sound still playing and still counted
  against the limit (see voice limit in `space-and-mix.md`).
- **Overuse**: cutting tails off bells, glass and chains makes them sound broken. Let
  resonant materials ring for 0.5 to 1.5 s and use them rarely.

### Envelope, ADSR
Turkish: zarf, ses zarfı · `general`
- **Meaning**: how loudness moves over time: attack, decay, sustain, release.
- **What it changes**: gives you four numbers in place of "punchy" or "soft".
- **Prompt line**: "Envelope: attack 5 ms, decay 120 ms, no sustain, release 80 ms."
- **In Minecraft**: for a file, shape it in the editor. For a held ability, attack and
  release become volume changes in `tick()` of a looping `AbstractTickableSoundInstance`.
- **Overuse**: one-shot effects rarely need sustain. A sustain on a hit sounds like a synth key.

### One-shot
Turkish: tek seferlik ses · `general`
- **Meaning**: a sound that plays once and ends by itself.
- **What it changes**: separates "plays when it happens" from "plays while it happens",
  the mix-up behind sounds restarted every tick.
- **Prompt line**: "Cast and impact are one-shots. Only the channel uses a loop."
- **In Minecraft**: `level.playSound(...)`. It cannot be changed or stopped by your code
  afterwards, so anything that must follow, fade or stop needs a sound instance.
- **Overuse**: a one-shot every few ticks to fake a loop gives a machine gun.

### Layering
Turkish: katmanlama · `general`
- **Meaning**: several short sounds played as one, each with its own job.
- **What it changes**: gives depth without loudness, and makes the model name what each
  part is for.
- **Prompt line**: "Three layers: latch click (transient), oak creak (body), rope tick
  (detail). If a layer has no job, drop it."
- **In Minecraft**: mix the layers into one file for frequent sounds. Two `playSound`
  calls also work, but cost two voices. Entries in one `sounds.json` event are
  alternatives, not layers.
- **Overuse**: more than three or four layers blur. Bigger should mean a different
  layer, not another one.

### Foley
Turkish: foley, nesneyle ses canlandırma · `general`
- **Meaning**: sounds performed with real objects to match an action. The object need
  not be the one on screen.
- **What it changes**: the strongest single swap for "magic sound". Vanilla works this
  way: the spider is a pitched-up water hose, an item frame is a silicone hair brush.
- **Prompt line**: "Foley only: crumpled parchment and a leather strap snap. No synth, no library whoosh."
- **In Minecraft**: record mono, close, in a quiet room. Each take is a variant.
- **Overuse**: literal foley for abstract things can turn comic. A model also cannot
  record: it can write the foley list, layer vanilla events as a placeholder, or synthesize.

### Material
Turkish: malzeme, malzeme sesi · `general`
- **Meaning**: the substance the ear identifies: oak, wet clay, thin copper.
- **What it changes**: replaces adjectives (dark, holy, ancient) with something that has
  a known sound.
- **Prompt line**: "Material: cracked ice over deep water, not generic 'frost magic'."
- **In Minecraft**: look at the closest vanilla `SoundType` first. There are over 100.
- **Overuse**: three materials in one sound is no material. Pick one, hint at a second.

### Debris
Turkish: kırıntı, döküntü sesi · `general`
- **Meaning**: the small pieces that fall after a break: grit, splinters, shards.
- **What it changes**: shows scale. A big break is a normal hit with more and later
  debris, not a louder hit.
- **Prompt line**: "After the crack, 4 to 6 pebble ticks spread over 400 ms, each quieter."
- **In Minecraft**: line the ticks up with block particles falling.
- **Overuse**: on every hit it becomes hiss. Keep it for breaks and heavy landings.

### Sweetener
Turkish: destek katmanı · `general`
- **Meaning**: a quiet extra layer that adds weight or character you miss only when it is gone.
- **What it changes**: keeps the main sound natural and puts the "special" part at low level.
- **Prompt line**: "Sweetener: one glass partial at about 12 dB under the body."
- **In Minecraft**: the place for the mod's signature colour, the same one across a family.
- **Overuse**: if you can name the sweetener on first listen, it is too loud.

### Mid-range thump
Turkish: orta frekanslı vuruş · `general`
- **Meaning**: weight carried by roughly 100 to 400 Hz (wood, stone, a fist on a crate)
  in place of deep sub-bass.
- **What it changes**: the hit is heavy on laptop speakers too. AI "power" is sub-bass
  that small speakers do not play.
- **Prompt line**: "Weight from a stone block dropped on dirt. Nothing below 60 Hz."
- **In Minecraft**: check on laptop speakers, not only on headphones.
- **Overuse**: thump on every ability makes combat one constant drum.

### Noise burst
Turkish: gürültü patlaması, hışırtı · `general`
- **Meaning**: a short piece of filtered noise: steam, air, sand, fire breath.
- **What it changes**: an honest way to synthesize air and grit, and a softer one than a
  pure tone. In one small study the least unpleasant game sounds, the creeper hiss among
  them, were noise-like.
- **Prompt line**: "Steam: noise burst, 800 Hz to 5 kHz, attack 10 ms, decay 200 ms."
- **In Minecraft**: easy to generate with ffmpeg, see `minecraft-sound-design`.
- **Overuse**: many looping noises stack into one hiss. Factorio players complained that
  machines had become white noise that hid everything else.

### Timbre
Turkish: tını · `general`
- **Meaning**: the character that separates two sounds of the same pitch and loudness.
- **What it changes**: lets you ask for "duller, woodier" without changing pitch or volume.
- **Prompt line**: "Same pitch and level, duller timbre: felt mallet, not metal."
- **In Minecraft**: tell ranks or elements apart by timbre first, pitch second.
- **Overuse**: a new timbre per item breaks the palette.

### Pitch shift and formant
Turkish: perde kaydırma, formant · `general`
- **Meaning**: pitch shift moves the whole sound up or down. Formants are the resonances
  that tell the ear how large a throat or body is.
- **What it changes**: big creatures sound big, not like slowed-down people.
- **Prompt line**: "Lower the growl 5 semitones and shorten it back to 600 ms. Add a
  separate chest rumble, don't just play the file slower."
- **In Minecraft**: the `pitch` argument changes speed too: 0.5 is one octave down and
  twice as long. Do large shifts in the editor.
- **Overuse**: beyond about 5 semitones in game, the same file reads as a chipmunk or tape effect.

### Sound palette, sonic identity
Turkish: ses paleti, işitsel kimlik · `general`
- **Meaning**: the small set of sources every sound in the mod is built from.
- **What it changes**: the mod sounds like one author made it. Models pick a new library
  for each item.
- **Prompt line**: "Palette: oak, hemp rope, cast iron, parchment. Every new sound uses
  two of these and nothing else."
- **In Minecraft**: write it in the project notes next to the colour palette. Style kits
  are in `minecraft-sound-design`.
- **Overuse**: a palette of two sources makes every item the same. Four to six is enough.

### Auditory icon
Turkish: işitsel simge · `general`
- **Meaning**: an interface or status sound taken from everyday life, so nobody has to learn it.
- **What it changes**: a page rustle for the spell book tells more than a beep.
- **Prompt line**: "Use auditory icons: coin clink for trade, latch for locked, cork for potion."
- **In Minecraft**: vanilla events already carry these meanings, for example `item.book.page_turn`.
- **Overuse**: do not reuse an icon with a strong vanilla meaning (totem, level-up, wither).

### Earcon
Turkish: işitsel işaret, kısa melodik uyarı · `general`
- **Meaning**: a short made-up tone pattern with a learned meaning.
- **What it changes**: works when no real object fits, such as mana full or channel lost.
- **Prompt line**: "Earcon for 'mana full': two notes, a rising fifth, 80 ms each. The
  reverse for 'mana empty'."
- **In Minecraft**: play it with `SimpleSoundInstance.forUI`, for that player only.
- **Overuse**: players remember few. Keep three to five per mod.

### High-pass and low-pass
Turkish: yüksek geçiren, alçak geçiren filtre · `general`
- **Meaning**: a high-pass removes what is below a frequency, a low-pass what is above.
- **What it changes**: high-pass clears rumble. Low-pass makes things soft, old, distant or underwater.
- **Prompt line**: "High-pass at 60 Hz on everything. Low-pass the distant version at 2 kHz."
- **In Minecraft**: do it in the file. `sounds.json` has no filter field.
- **Overuse**: a low-pass on everything gives a muffled mod.

### Dry and wet
Turkish: kuru, ıslak (efektsiz, efektli) · `general`
- **Meaning**: dry is the unprocessed sound, wet has reverb or other effects.
- **What it changes**: one word that stops baked-in halls.
- **Prompt line**: "Deliver dry. If a room is needed, name it: small stone cellar, 0.4 s."
- **In Minecraft**: the same file plays in a cave and on a plain, and reverb mods add their own room.
- **Overuse**: bone-dry tones and pads can feel stuck to the screen. Allow a short room there.

### Bitcrush
Turkish: bit düşürme, lo-fi · `general`
- **Meaning**: lowering bit depth or sample rate so the sound turns grainy or metallic.
- **What it changes**: a way to rough up a clean synth so it sits beside pixel art.
- **Prompt line**: "Light bitcrush: 12-bit, 22 kHz, mixed 30 percent. No chiptune melody."
- **In Minecraft**: bake it into the file. Vanilla sounds modest, not 8-bit: C418
  avoided the chiptune sound on purpose.
- **Overuse**: heavy crushing is harsh and turns the mod into a retro joke.
