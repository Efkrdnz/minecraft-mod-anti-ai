# Impact and hit feedback terms

## Contents
Hit-stop · Freeze frame · Hit shake · Hit reaction · Hitstun · Hit flash · Knockback curve ·
Launch angle and launcher · Radial falloff · Knockback resistance · Recoil (self-knockback) ·
Transient and tail · Feedback hierarchy · Juice · Weight · Permanence · Kill confirm

### Hit-stop (hit pause, hitlag)
`general`
- **Meaning:** Attacker and target freeze for a moment when a strong hit lands.
- **Changes:** The contact becomes visible and the hit gains weight. A study of action
  game comments ranked it among the three features that shape impact most, with sound
  coherence and camera control.
- **Prompt:** `2 ticks of hit-stop on the heavy hit: hold the attacker's strike pose and the first impact sprite, delay the target's knockback by 2 ticks. The world, other players and projectiles keep moving.`
- **In Minecraft:** There is no local time control. Fake it: hold the animation layer on the
  attacker's client, delay the knockback on the server. Never change the tick rate.
  Method: `../minecraft-game-feel/references/timing-and-impact.md`.
- **Not the same as** a freeze frame (holds the picture) or a speed ramp (bends the time of the swing).
- **Overuse:** Above 3 ticks seen live it looks like lag. On fast or multi-hit attacks it stutters.
  Sakurai's column warns that long hit-stop with several players gives a third one a free hit.

### Freeze frame (impact frame)
`general`
- **Meaning:** The picture on the attacker's screen stands still for a moment, often as a drawing in two tones.
- **Changes:** The eye gets time to read the contact pose. Hit-stop holds the fighters, this holds the picture.
- **Prompt:** `Freeze frame on the finisher only: the attacker's screen holds the picture of the contact for 3 ticks. Shake, blur and FOV start on the first live tick after it, not under it.`
- **In Minecraft:** Copy the frame after the hand, before the HUD, and draw the copy again. The game runs on
  underneath, for this player too. Never stop the tick. Code: `HeavyScreen` in
  `../minecraft-shader-vfx/references/screen-heavy-hit.md`.
- **Overuse:** On more than one hit in many it reads as stutter. With pages it is a flash: once per second, off with
  Hide Lightning Flashes.

### Hit shake (damage vibration)
`general`
- **Meaning:** During hit-stop the target's model vibrates while its hurtbox stays put.
- **Changes:** Puts the shake on the thing that was hit instead of the player's camera.
- **Prompt:** `While the 2-tick hit-stop lasts, offset the target's model 1 pixel left and right, starting large and ending at 0. Render only; position and hitbox do not move.`
- **In Minecraft:** A small `poseStack.translate` before the living entity renders
  (`RenderLivingEvent.Pre` on Forge and NeoForge, a renderer mixin on Fabric).
- **Overuse:** On big mobs 1 pixel is already a lot. Skip it for damage over time.

### Hit reaction (flinch)
`general`
- **Meaning:** The target visibly changes pose because it was hit.
- **Changes:** The strongest proof that a hit mattered. Vanilla gives the same red tint
  to a jab and a hammer, so custom reactions stand out.
- **Prompt:** `Two reactions on the golem: light hits turn the head 10° away from the attacker for 4 ticks, heavy hits step it back with a 10-tick body lean. Choose by damage, direction from the attacker.`
- **In Minecraft:** `hurtTime` runs 10 to 0 on the client and can drive a pose in
  `setupAnim`; bigger reactions need a synced state or a GeckoLib triggered animation.
- **Overuse:** A full-body reaction to every hit lets fast weapons stop a boss from
  doing anything. See poise in `defense.md`.

### Hitstun
`general`
- **Meaning:** The time a target cannot act after being hit.
- **Changes:** Makes follow-ups possible. Without a limit it becomes stunlock.
- **Prompt:** `Heavy hits interrupt the mob's current attack and block new ones for 8 ticks. The same mob cannot be stunned again for 40 ticks.`
- **In Minecraft:** Vanilla has none. Hurt mobs keep walking and attacking. Add a stun
  flag that your goals check, or a short custom `MobEffect`. Never call `setNoAi(true)`
  for it: it also stops gravity and knockback. Epic Fight models it with stun types such
  as `SHORT`, `LONG`, `HOLD` and `KNOCKDOWN`.
- **Overuse:** On players, more than about 10 ticks of lost control feels like a crash.

### Hit flash
`general`
- **Meaning:** The target is tinted for an instant when hit.
- **Changes:** Shows which target was hit in a crowd.
- **Prompt:** `Keep the vanilla red hurt overlay. Only the parry success adds a 2-tick white overlay on the attacker.`
- **In Minecraft:** `OverlayTexture`: red from `hurtTime`, white from
  `getWhiteOverlayProgress` in the renderer, which the creeper uses.
- **Overuse:** A new flash color per element fights the vanilla red and hides textures.

### Knockback curve
`general`
- **Meaning:** How push speed changes over time: a strong start that friction eats, or a
  steady slide.
- **Changes:** Fixes the most common AI tell, targets floating upward. One impulse plus
  vanilla friction reads as solid.
- **Prompt:** `One knockback impulse on the active tick: strength 0.6 through LivingEntity#knockback, final Y at most 0.4. Do not set velocity on later ticks.`
- **In Minecraft:** `target.knockback(strength, dx, dz)` halves the target's current motion,
  adds the push and caps Y at 0.4 for grounded targets. Each Knockback level and a sprint hit
  add 0.5. In 1.21.1 the `minecraft:no_knockback` damage type tag turns it off for a source;
  1.20.1 has no such tag.
- **Overuse:** Strong knockback on a fast weapon pushes targets out of its own reach.

### Launch angle, launcher
`general`
- **Meaning:** The direction of the push. A launcher is a hit whose purpose is to put
  the target in the air.
- **Changes:** Makes lift a decision per move, instead of a default `Y = 1.0`.
- **Prompt:** `Only the uppercut is a launcher: Y 0.55, horizontal 0.1, so the target lands within 1 block. All other hits stay under 25° upward.`
- **In Minecraft:** Vanilla `knockback` never lifts targets that are already airborne.
  Add `target.push(0, y, 0)` and set `hurtMarked = true` so players receive it.
- **Overuse:** Launched mobs are hard to hit with vanilla reach, and fall damage may
  kill them for you.

### Radial falloff
`general`
- **Meaning:** Area effects get weaker toward the edge.
- **Changes:** Position matters. Agents usually give everyone in a cube the same push.
- **Prompt:** `Damage and knockback scale by 1 - distance / 4 inside a 4-block radius, measured in a circle, not the bounding box. Blocks in the way stop it.`
- **In Minecraft:** `getEntitiesOfClass` returns a box, so filter by `distanceToSqr`. Check
  walls with `level.clip`. Explosions use the same `(1 - distance) × exposure` idea.
- **Overuse:** On small areas (2 blocks or less) players cannot feel the difference.

### Knockback resistance
`minecraft`
- **Meaning:** Attribute from 0 to 1 that shrinks incoming knockback.
- **Changes:** Heavy things feel heavy without extra code. A ravager has high
  resistance, an iron golem has full.
- **Prompt:** `Give the ogre knockback_resistance 0.7 and let heavy attacks ignore half of it.`
- **In Minecraft:** `Attributes.KNOCKBACK_RESISTANCE`, applied inside `knockback()`. Direct
  `setDeltaMovement` ignores it. 1.21.1 also has `explosion_knockback_resistance`.
- **Overuse:** 1.0 on every elite removes feedback. Give those a hit reaction instead.

### Recoil, self-knockback
`general`
- **Meaning:** The attacker is pushed or kicked back by their own action.
- **Changes:** Sells the force of guns, big spells and hits on armor.
- **Prompt:** `Full-charge shot pushes the shooter back 0.25 blocks per tick once, only on the ground, plus a 1° upward camera kick that returns in 3 ticks.`
- **In Minecraft:** Apply it on the shooter's own client, since players move
  client-side. Vanilla slows a player to 60% speed after a knockback hit.
- **Overuse:** Recoil near cliffs kills players. Skip it while sneaking.

### Transient and tail
`general` (audio)
- A hit sound has a sharp first instant and a longer body. Full entries: `../minecraft-terms-sound/references/anatomy-and-layers.md`.
  For a hit: `a dry crack on the active tick (volume 0.8) and a low rumble 1 tick later (volume 0.4, pitch 0.7), pitch +/-10%.`
  Tails longer than the attack interval pile up into noise.

### Feedback hierarchy
`general`
- **Meaning:** Stronger events get more channels, weaker ones get fewer.
- **Changes:** Heavy hits feel heavy because light hits are plain.
- **Prompt:** `Three tiers. Light: sound + 1 sprite. Medium: adds hit reaction. Heavy: adds 2-tick hit-stop and a 1° camera kick. At most one heavy event per second.`
- **In Minecraft:** One enum (`LIGHT, MEDIUM, HEAVY`) passed to a single feedback
  function, so no ability invents its own mix.
- **Overuse:** More than three tiers cannot be told apart in play.

### Juice
`general`
- **Meaning:** Extra feedback that makes an action more satisfying without changing its rules.
- **Changes:** Little on its own. The word is too broad, so agents answer with shake and
  particles. Use it only with a list.
- **Prompt:** `Add juice in this order and stop after each for review: hit reaction, layered sound, 2-tick hit-stop. No screen shake, no new particles.`
- **In Minecraft:** Anything client-side. Rules stay on the server.
- **Overuse:** A study of one action RPG with four levels of juice found that medium and high
  beat both none and extreme.

### Weight (heft)
`general`
- **Meaning:** The sense of mass. It comes from slow start, fast middle, and slow stop.
- **Changes:** Tells the agent to use timing, not bigger particles.
- **Prompt:** `Make the mace feel heavy through timing only: 7-tick startup with a 2-tick hold at the top, 1-tick strike, 10-tick recovery, walking speed 60% while raised.`
- **In Minecraft:** Vanilla's mace is a reference: attack speed 0.6, and its smash needs a
  fall of 1.5 blocks or more.
- **Overuse:** If all weapons are heavy the mod is slow. Give each class its own speed.

### Permanence (aftermath)
`general`
- **Meaning:** The world keeps a trace of the hit for a while.
- **Changes:** Impact lasts longer than one flash.
- **Prompt:** `The slam leaves 4-6 cracked-block particles and one ground crack sprite for 60 ticks. No block changes.`
- **In Minecraft:** `BlockParticleOption` with the block under the hit, or a flat sprite entity. Block particles
  ignore the speed you pass; throwing them: `../minecraft-game-feel/references/heavy-hit.md`.
- **Overuse:** Permanent block damage annoys builders and breaks claims. Make it optional.

### Kill confirm
`general`
- **Meaning:** A distinct cue that the target is dead.
- **Changes:** Ends the exchange clearly. The last hit is not just another hit.
- **Prompt:** `On a kill by the ability, play one short low bell for the attacker only and skip hit-stop.`
- **In Minecraft:** `LivingDeathEvent` (Forge, NeoForge), `ServerLivingEntityEvents.AFTER_DEATH` (Fabric).
- **Overuse:** On mob farms it becomes a machine gun. Limit it to once per 10 ticks.
