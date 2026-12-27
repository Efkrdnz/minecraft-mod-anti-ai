# Timing and phases

Timing decides more than the art does. An ugly square with good timing reads as a hit;
a beautiful sprite that fades in evenly reads as a screensaver. 20 ticks = 1 second.

Tag: `general` = game dev, animation or VFX word. `minecraft` = Minecraft word.

## Anticipation (wind-up)
**TR:** hazırlık, ön hareket · `general`
- **Meaning:** The short build-up before the main event that tells the eye where to look.
- **What it changes:** The hit lands instead of just appearing. Replaces the AI habit of spawning the whole effect on the tick the key is pressed.
- **Prompt line:** `Anticipation: 4 ticks. 3 small motes pull in toward the hand, no sound louder than 0.3 volume, then the release on tick 5.`
- **In Minecraft:** Count ticks on the server (`getUseDuration`, a tick counter on the caster) and send the start event to clients, so everyone sees the same wind-up. A VFX rule of thumb is at least 0.25 s (5 ticks) of warning, and about 0.65 s (13 ticks) if another player has to react.
- **Overuse:** On fast basic attacks it feels like input lag. Keep those at 0-2 ticks.

## Climax (impact, pop)
**TR:** doruk, vuruş anı · `general`
- **Meaning:** The one moment where the effect is at its biggest, brightest and most contrasting.
- **What it changes:** Gives the effect a peak. AI effects keep the same density from start to end, so nothing stands out.
- **Prompt line:** `Climax on tick 5: one 16x16 burst sprite at full size, brightest frame held 2 ticks, all other particles smaller and darker than it.`
- **In Minecraft:** One hero particle plus the main sound on the same tick. Vanilla's large explosion on Bedrock is exactly one 16-frame sprite that lives 6-10 ticks.
- **Overuse:** Two peaks in one ability cancel each other. Only a finisher earns a second one.

## Dissipation (fall-off, follow-through)
**TR:** dağılma, sönümlenme · `general`
- **Meaning:** How the effect breaks up and leaves after the peak.
- **What it changes:** Energy looks spent instead of deleted. Replaces "everything fades its alpha to 0 at the same time".
- **Prompt line:** `Dissipation: 12 ticks. The burst breaks into 4 separate chunks over 4 frames, 3 smoke puffs rise and shrink by frames, nothing fades by alpha.`
- **In Minecraft:** Draw the last frames smaller and more broken. Give leftover motes a longer `lifetime` than the hero sprite, with random spread so they do not vanish together.
- **Overuse:** Long leftovers clutter a fight. Low contrast, few pieces, gone within 1 second for normal attacks.

## Hit frame
**TR:** vuruş karesi · `general`
- **Meaning:** A very fast flash that confirms contact, around 0.1 s.
- **What it changes:** The player knows it connected, not only that something exploded nearby. AI code often plays the same burst for hit and miss.
- **Prompt line:** `Hit frame: a 2-tick flash sprite at the contact point, only when a living entity was hit. A block hit gets dust instead.`
- **In Minecraft:** Spawn at the hit result location (`EntityHitResult` / `BlockHitResult#getLocation`), not at the entity's feet. Branch on the hit type.
- **Overuse:** A flash on every tick of a damage-over-time effect becomes a strobe. See "Flash threshold" in `screen-and-readability.md`.

## Frame hold (exposure)
**TR:** kare bekletme · `general`
- **Meaning:** Showing some frames longer than others.
- **What it changes:** Creates speed and weight with the same number of drawings. AI animations give every frame the same time, which looks like a GIF loop.
- **Prompt line:** `Frame holds in ticks: 1, 1, 2, 3, 4 (11 total). Fast open, slow break-up.`
- **In Minecraft:** `setSpriteFromAge` spreads frames evenly, so uneven holds need your own frame lookup in `tick()`. In `.png.mcmeta`, use `frames` entries with their own `time`. Procedure and code: `minecraft-ability-vfx`.
- **Overuse:** Holding a middle frame more than about 4 ticks looks frozen.

## Fast in, slow out (ease-out)
**TR:** hızlı giriş, yavaş çıkış · `general`
- **Meaning:** Most of the change happens at the start, then it slows into its final state.
- **What it changes:** Explosions and rings feel violent, then settle. Replaces linear growth, which feels like a balloon being pumped.
- **Prompt line:** `The ring covers 75% of its radius on the first tick and the last 25% over the next 7 ticks.`
- **In Minecraft:** For sprites, use frame holds. For a scaled quad, override `getQuadSize(partialTick)` with a quadratic ease-out: `1 - (1 - t) * (1 - t)`. Iron's Spells grows its blast ring from 75% to 100% this way in 8 ticks.
- **Overuse:** Not for gathering or charging. Those need the opposite: slow in, fast out.

## Stepped animation (on twos)
**TR:** adımlı animasyon · `general`
- **Meaning:** The picture changes only every second tick or so, with no in-between blending.
- **What it changes:** Matches pixel art and vanilla. Replaces smooth tweens of scale, alpha and rotation that make pixels swim.
- **Prompt line:** `Stepped, one new frame every 2 ticks, no interpolation of scale, alpha or color.`
- **In Minecraft:** Frames change in `tick()`. `partialTick` is only for position. In `.mcmeta`, leave `interpolate` off.
- **Overuse:** Movement through the world must stay smooth. Step the drawing, not the position.

## Staggered start (offset timing)
**TR:** kademeli başlatma · `general`
- **Meaning:** Parts of the effect start a few ticks apart instead of together.
- **What it changes:** The eye reads flash, then sparks, then smoke, as one chain of cause and effect. AI spawns all layers in one tick.
- **Prompt line:** `Tick 0 flash, tick 1 sparks, tick 3 smoke, tick 4 debris lands.`
- **In Minecraft:** Send one packet with the event and let the client run a small per-tick queue. Lodestone has `setLifeDelay` on its particle builder for the same job.
- **Overuse:** More than 4 separate starts in a small hit turns into noise.

## Rhythm (three sizes, three speeds, three rhythms)
**TR:** ritim · `general`
- **Meaning:** Mixing short, medium and long pulses instead of one steady beat.
- **What it changes:** Loops and multi-hits feel alive. Replaces a pulse every 10 ticks exactly.
- **Prompt line:** `Idle sparks at uneven gaps: 7, 12, 5, 20 ticks. Never the same gap twice in a row.`
- **In Minecraft:** Pick the next spawn time with `6 + random.nextInt(14)` after each spawn, not `tickCount % 10 == 0`.
- **Overuse:** Gameplay timers (a beam that ticks damage) should stay regular, so players can learn them.

## Motion tiling
**TR:** tekrarın belli olması · `general`
- **Meaning:** The fault where a short loop repeats so clearly that you notice the loop, not the effect.
- **What it changes:** Naming it makes the agent break up the loop. Typical in AI auras: 20 identical particles on the same frame.
- **Prompt line:** `Avoid motion tiling: each looping sprite starts on a random frame, loop of 6 frames with holds 3-3-4-3-2-5.`
- **In Minecraft:** Offset the frame index by a random start value per particle or by `entity.getId()` per entity.
- **Overuse:** Do not lengthen every loop. Offsetting starts fixes most cases for free.

## Block-in (blockout pass)
**TR:** kaba taslak geçişi · `general`
- **Meaning:** Building the effect with plain shapes first, to settle timing and size before drawing.
- **What it changes:** You fix a bad rhythm in one minute instead of after six sprites are drawn. AI goes straight to finished-looking code and never retimes it.
- **Prompt line:** `First pass is a block-in: flat white squares, correct timing, size and spawn points. Stop and let me see it before drawing sprites.`
- **In Minecraft:** Use one 8x8 white test texture for all particle types. Watch it in slow motion with `/tick rate 5` (1.20.3 and later).
- **Overuse:** Skip it for a single spark or a recolor.

Related words in other skills: hit-stop, input buffer and recovery frames are in
`minecraft-terms-combat-feel`. Smear frame, squash and stretch are in `minecraft-terms-animation`.
