# Parts of an ability effect

Names for the pieces. Asking for the piece by name stops the agent from answering
"add an effect" with a particle ring. Full build recipes are in `minecraft-ability-vfx`.

## Projectile kit (cast, projectile, hit)
**TR:** mermi seti: çıkış, mermi, isabet · `general`
- **Meaning:** A ranged ability is three effects: one at the hand, one in the air, one on contact.
- **What it changes:** Every shot has a start and an end. AI usually builds only the middle, a line of particles.
- **Prompt line:** `Build a projectile kit. Cast: 3-tick flash at the palm. Projectile: 16x16 sprite, 3-frame loop, trail. Hit: burst, 6 sparks, sound. Same shapes and palette in all three.`
- **In Minecraft:** The projectile is an entity with its own renderer, so its position is synced. Copy `ThrownItemRenderer` or `DragonFireballRenderer`.
- **Overuse:** Instant hitscan attacks have no middle. Use cast plus hit, with a tracer at most.

## Muzzle flash (cast flash)
**TR:** namlu alevi, çıkış parlaması · `general`
- **Meaning:** A flash of 1-3 ticks where the shot leaves.
- **What it changes:** Links the shot to the shooter. Without it, projectiles pop out of the air.
- **Prompt line:** `Muzzle flash: 1 sprite, 2 frames, 1 tick each, at the attach point, turned along the look direction. 2 random variants.`
- **In Minecraft:** Spawn on the client in the same tick as the shoot sound. In first person, make it smaller and keep it clear of the crosshair.
- **Overuse:** On fast fire (more than 3 shots per second), lower its brightness.

## Trail (ribbon)
**TR:** iz, şerit iz · `general`
- **Meaning:** What a moving thing leaves behind. A ribbon is a continuous strip built from its past positions. A particle trail is separate dabs.
- **What it changes:** You choose one on purpose. AI makes a dotted line of dust.
- **Prompt line:** `Ribbon trail through the last 6 positions, 0.3 blocks wide at the head, tapering to 0, texture in 3 stepped widths, gone 4 ticks after impact.`
- **In Minecraft:** Vanilla has no ribbon particle. Store the last N positions in the entity and draw quads between them, or use Lodestone's trail code. For a particle trail, spawn at the previous position every 1-2 ticks.
- **Overuse:** A long trail on a slow projectile hides it. Trail life of 4-8 ticks is enough.

## Tracer
**TR:** iz mermisi çizgisi · `general`
- **Meaning:** A thin, very short streak that shows the path of something too fast to see.
- **What it changes:** Guns and hitscan spells read without a permanent laser.
- **Prompt line:** `Tracer: one streak 2 blocks long, 1 pixel thick, travels the path in 2 ticks, then gone.`
- **In Minecraft:** A velocity-aligned quad or a short client-drawn line. Iron's Spells has a "trace" particle turned along its path that lives 4-8 ticks.
- **Overuse:** Not for slow projectiles that already have a body.

## Beam (start cap, body, end cap)
**TR:** ışın: başlangıç, gövde, uç · `general`
- **Meaning:** A connected strip between two points, with its own art at each end.
- **What it changes:** End caps make it look plugged in at both sides. AI beams just stop, or are 200 dust particles.
- **Prompt line:** `Beam: body is a tiled 16x16 texture on 2 crossed quads. Start cap: 8x8 flare at the hand. End cap: 16x16 splash, 4 frames, turned to the surface. Opens in 2 ticks, closes in 2.`
- **In Minecraft:** Draw it in world render or from an entity renderer. `GuardianRenderer` and `BeaconRenderer` are the vanilla patterns.
- **Overuse:** Do not add sparks along the whole length. Only at the end cap.

## Hit spark
**TR:** vuruş kıvılcımı · `general`
- **Meaning:** The small sharp burst at the exact contact point of a melee or projectile hit.
- **What it changes:** Confirms where and how hard. AI spawns hearts of dust at the target's center.
- **Prompt line:** `Hit spark at the contact point: one 4-point star sprite, 3 frames in 4 ticks, plus 3 flecks along the swing. Critical hits use a second, bigger drawing.`
- **In Minecraft:** Vanilla uses `CRIT` and `ENCHANTED_HIT` for this. Your own sprite should sit beside them, not repeat them.
- **Overuse:** Several enemies hit in one swing: one spark each, one sound in total.

## Shockwave
**TR:** şok dalgası · `general`
- **Meaning:** A thin ring that races outward from a blast and shows its reach.
- **What it changes:** Communicates radius in a few ticks. AI builds it from 360 particles.
- **Prompt line:** `Shockwave: one flat ring sprite, 8 frames in 8 ticks, 75% size on the first tick, broken and uneven outline, ends exactly at the damage radius.`
- **In Minecraft:** One particle drawn flat, with the radius passed as a particle option. Iron's Spells does its blast ring this way.
- **Overuse:** It says "force pushed outward". Do not use it for heals, buffs or teleports.

## Debris
**TR:** savrulan parçalar, moloz · `general`
- **Meaning:** Solid pieces thrown out by an impact.
- **What it changes:** Adds weight and proves the world was touched.
- **Prompt line:** `Debris: 8 block particles from the ground block, thrown up and away from the blow, gravity on, landing within 20 ticks.`
- **In Minecraft:** Block particles are the vanilla way. For a heavy slam, 3-5 short-lived block models that hop up and fall back.
- **Overuse:** Never real falling blocks that can change the world or duplicate items.

## Decal (scorch, crack, stain)
**TR:** zemin izi · `general`
- **Meaning:** A flat mark left on a surface after the event.
- **What it changes:** The blow has a consequence. AI effects vanish without a trace.
- **Prompt line:** `Decal: 32x32 crack, lined up with the block pixels, stays 60 ticks, leaves in 3 erosion frames, random 90-degree rotation.`
- **In Minecraft:** Java has no decal system. Use a flat particle, an entity or a client-drawn quad. It needs a solid block under it and must not hang over edges.
- **Overuse:** Limit it to the newest 10 or so. Overlapping stains turn into a carpet.

## Telegraph (danger indicator)
**TR:** saldırı uyarısı, tehlike alanı işareti · `general`
- **Meaning:** A signal of where and when an attack will land.
- **What it changes:** Deaths feel fair. AI bosses strike without warning or print a chat message.
- **Prompt line:** `Telegraph: ground mark in the exact damage shape, visible 20 ticks before the hit, fills from the edge inward in 5 steps, sound cue at the start.`
- **In Minecraft:** Drive it from the server (an entity with a synced radius and start tick), so it shows on every particle setting. Boss patterns: `minecraft-terms-mobs-bosses`.
- **Overuse:** A mark for every zombie swing. Body language is enough there.

## Hitbox-accurate effect
**TR:** isabet alanıyla birebir efekt · `general`
- **Meaning:** The visible edge of the effect is the edge of the damage.
- **What it changes:** Players trust what they see. Riot treats a wrong indicator as the first thing to fix in an effect update.
- **Prompt line:** `Visual radius equals damage radius (4.0 blocks), read from the same constant. Glow and mist may not go past it.`
- **In Minecraft:** One field for both. Check with F3+B hitboxes and a dummy placed just inside and just outside.
- **Overuse:** Decorative mist may reach inside, never outside.

## Aura (sustained effect)
**TR:** aura, sürekli efekt · `general`
- **Meaning:** A quiet effect that shows a state for as long as it lasts, with a clear start and end.
- **What it changes:** You notice the change of state, not a permanent storm. AI rotates a ring for 30 seconds.
- **Prompt line:** `Aura: start burst of 6, then 1 mote every 6 ticks at a random point near the feet, end puff of 3. Nothing orbits.`
- **In Minecraft:** Client tick with a random chance, or a render layer with a 3-frame texture for a stronger look. For potion-style effects, 1.21.1 has a protected `MobEffect(category, color, ParticleOptions)` constructor, so subclass it. 1.20.1 has no such constructor.
- **Overuse:** Three buffs at once means three auras. Show the strongest and leave the rest to icons.

## Afterimage
**TR:** ardıl görüntü · `general`
- **Meaning:** Fading copies of the body left along a fast path.
- **What it changes:** Speed without a particle line. Good for dashes and dodges.
- **Prompt line:** `Afterimage: 3 copies of the player's pose, 2 ticks apart, one flat tint color, removed oldest first in 3 opacity steps.`
- **In Minecraft:** Store the pose and draw the model again with a tint, on the client only. Hide your own copies in first person.
- **Overuse:** More than 4 copies looks like lag.

## Lingering effect
**TR:** ortamda kalan efekt · `general`
- **Meaning:** A small part that outlives the event, such as embers or thin smoke.
- **What it changes:** Tells people who arrive late that something happened here.
- **Prompt line:** `Lingering: 3 embers and 1 thin smoke column for 40 ticks, low contrast, no sound.`
- **In Minecraft:** Give it its own particle type with a long lifetime, world-lit.
- **Overuse:** If a lingering area still does damage, it needs a telegraph, not embers.
