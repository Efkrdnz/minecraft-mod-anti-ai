# The 50 terms that change the most

Five per area, picked from the ten `minecraft-terms-*` skills. Use this page when a request
is vague, or when it touches several areas and loading every skill would be too much. For
real work in one area, read that area's skill: it has the full entries and more terms.

How to use a term: name it, give it a number, say what it replaces. "Make it epic" becomes
"anticipation 4 ticks, one 16x16 hero sprite on tick 5, no ring". Take 3 to 8 terms per
request; more start to fight each other. Numbers are starting points to tune in game.
20 ticks = 1 second.

## Visual effects: `minecraft-terms-vfx`

| Term (Turkish) | Say it like this | Replaces |
|---|---|---|
| Anticipation (hazırlık) | 4 ticks, 3 motes pull into the palm | everything on the key-press tick |
| Climax (doruk) | one 16x16 hero sprite on tick 5, all else smaller and darker | the same density from start to end |
| Dissipation (dağılma) | breaks into 4 chunks over 12 ticks | alpha fading to 0 |
| Drag (hava sürtünmesi) | fast start, friction 0.6, stops after 1.2 blocks | particles that drift forever |
| Emissive and world-lit (kendinden parlak, dünya ışıklı) | only core and sparks glow, smoke is world-lit | full-bright everything |

## Textures: `minecraft-terms-textures`

| Term (Turkish) | Say it like this | Replaces |
|---|---|---|
| Pixel cluster (piksel kümesi) | shade in clusters of 2-6 px, at most 3 single pixels | noise |
| Hue shifting (renk tonu kaydırma) | shadows 10-20 degrees per step toward blue, lights toward yellow | one hue, darker and lighter |
| No pillow shading (yastık gölgeleme yok) | light touches the top-left edge, dark the bottom-right | dark rim, light center |
| Material read (malzeme okunurluğu) | reads as metal or wood in grayscale | everything looks like plastic |
| Selective outline (seçici dış çizgi) | own dark shades, lighter where light hits | black outline |

## Animation: `minecraft-terms-animation`

| Term (Turkish) | Say it like this | Replaces |
|---|---|---|
| Overlapping action (örtüşen hareket) | hips tick 0, torso +1, arm +2, weapon +3 | every bone keyed on the same tick |
| Timing contrast (zamanlama farkı) | wind-up 4, strike 2, recovery 7 ticks | even, sleepy motion |
| Hold (poz bekletme) | hold the wound-up pose 2 ticks, the end pose 3 | a blur nobody can read |
| No twinning (simetriyi kır) | left arm 40% of the right, 2 ticks later | mirrored arms |
| Speed-driven walk (hıza bağlı yürüyüş) | driven by distance, stride matches speed | sliding feet |

## Models and light: `minecraft-terms-models-rendering`

| Term (Turkish) | Say it like this | Replaces |
|---|---|---|
| Silhouette (siluet) | recognizable in solid black from front and side | a box known only by its glow |
| Element count (küp sayısı) | at most 6 elements; vanilla blocks rarely pass 8 | 40 tiny cubes |
| Texel density (texel yoğunluğu) | 1 texture pixel = 1 model pixel on every face | a 128x texture on a small prop |
| Areas of rest (sade yüzey) | two thirds of the surface plain | detail on every side |
| Emissive or light level (parlama, ışık seviyesi) | 4 emissive pixels, light level 7 | a whole block at 15 with bloom |

## GUI and HUD: `minecraft-terms-gui-hud`

| Term (Turkish) | Say it like this | Replaces |
|---|---|---|
| Nine-slice (dokuz dilim) | 32x32 source, 4px border, tiled center | stretched or `fill()` panels |
| Pips (birim ikonları) | 10 pips, 9x9 on an 8px pitch, full/half/empty | a smooth bar with `73/100` |
| Contextual HUD (duruma bağlı HUD) | hide 60 ticks after full | everything visible all the time |
| Sprite swap (sprite değiştirme) | `_blink` sprite 3 ticks on, 3 off, 20 in total | sine pulse, fading alpha |
| Progressive disclosure (kademeli bilgi) | 1 gray line, 2 more behind Shift | a 9-line tooltip |

## Combat feel: `minecraft-terms-combat-feel`

| Term (Turkish) | Say it like this | Replaces |
|---|---|---|
| Startup, active, recovery (hazırlık, etkin, toparlanma) | 4 ticks, 1 active, 6 recovery; damage only while active | damage on the key-press tick |
| Hit-stop (vuruş donması) | 2 ticks on heavy hits, attacker and target only | every hit the same |
| Knockback curve (geri itme eğrisi) | one impulse of 0.6, Y at most 0.3 | floating upward launches |
| Input buffer (girdi tamponu) | remember one press for 5 ticks | swallowed key presses |
| Client prediction (istemci tahmini) | wind-up on the caster's client at once, server decides damage | dead air online |

## Sound: `minecraft-terms-sound`

| Term (Turkish) | Say it like this | Replaces |
|---|---|---|
| Foley (malzeme sesi) | foley of wet clay and gravel | "a magic sound" |
| Variation set (varyasyon) | 5 separate takes, pitch 0.9 to 1.1 | one file on repeat |
| Transient (vuruş anı) | wooden click in the first 10 ms, no silence before it | a whoosh that feels late |
| Dry, short tail (kuru, kısa kuyruk) | tail under 300 ms, no baked-in reverb | a 2-second cathedral tail |
| Audible range (duyulma menzili) | heard to 48 blocks: volume 3.0 in code, loudness set in the file | "louder because it is powerful" |

## World and building: `minecraft-terms-worldgen-building`

| Term (Turkish) | Say it like this | Replaces |
|---|---|---|
| Terrain adaptation (araziye uyum) | `beard_thin`, tested on a 6-block slope | floating or buried buildings |
| Massing (kütle düzeni) | 3 volumes of different height | one hollow box |
| Relief (derinlik) | posts 1 block in front of the wall | flat walls |
| Clusters (öbekli doku) | mossy groups of 3 to 7 at the base, large areas clean | every third block random |
| Spacing and separation (aralık, en az mesafe) | 36 / 12 chunks, own salt; vanilla villages use 34 / 8 | a structure on every hill |

## Mobs and bosses: `minecraft-terms-mobs-bosses`

| Term (Turkish) | Say it like this | Replaces |
|---|---|---|
| Hook (ana fikir) | one sentence; delete what does not support it | a recolored zombie |
| Telegraph (saldırı uyarısı) | 15 to 25 tick wind-up pose plus a sound on its first tick | damage on contact |
| Punish window (vurma fırsatı) | 30 to 50 ticks open after a heavy attack | attacks without a pause |
| Phase (faz) | phase 2 removes one attack, adds one, changes the arena | "below 50%: Strength II" |
| Leash and reset (takip sınırı, sıfırlama) | home radius 24, full reset after 200 ticks without players | a boss dragged away at 3% health |

## Systems and code: `minecraft-terms-systems-code`

| Term (Turkish) | Say it like this | Replaces |
|---|---|---|
| Vanilla baseline (vanilla referansı) | compare each stat with the nearest vanilla item in a table | invented round numbers |
| Sidegrade (yatay geliştirme) | gives something, takes something | six tiers of +2 damage |
| Vertical slice (dikey dilim) | one feature finished: art, sound, recipe, both languages, test | twelve half-done features |
| Server-authoritative (sunucu otoriteli) | client sends the slot number, server checks and acts | the client decides damage |
| Definition of done (bitti tanımı) | dedicated server, 2 players, relog, death | "it compiled" |
