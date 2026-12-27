# Emitters and motion

Where pieces are born, how many, and how they move. Vanilla motion is simple physics:
a push, drag, gravity, done.

## Burst and spawn rate
**TR:** tek seferlik patlama ve sürekli yayma · `general`
- **Meaning:** A burst releases a set number at once. A rate releases a steady flow for as long as the emitter lives.
- **What it changes:** Impacts become bursts and states become low rates. AI uses a high rate for everything, so a hit looks like a leaking pipe.
- **Prompt line:** `Impact is a burst of 8 on one tick. The burning state is a rate of 1 particle every 5 ticks. Nothing else emits.`
- **In Minecraft:** Burst: `ServerLevel#sendParticles` with a count. Rate: `addParticle` in a client tick with a random chance. Mojang's Bedrock effect files use the same words: `emitter_rate_instant` and `emitter_rate_steady`.
- **Overuse:** A one-tick burst of 60 also fails. Split the count between layers.

## Emitter shape
**TR:** yayma alanının şekli · `general`
- **Meaning:** The area where particles are born: point, box, disc, ring edge or the entity's own box.
- **What it changes:** Particles come from the thing that makes them. Replaces `cos/sin` positions around the player.
- **Prompt line:** `Emitter shape: random points inside the lower half of the entity's bounding box. No circle math.`
- **In Minecraft:** `entity.getRandomX(0.6)`, `getRandomY()`, `getRandomZ(0.6)`. For `sendParticles`, the three deltas are the spread of a normal distribution, so most particles land near the center and a few land outside the delta.
- **Overuse:** A full sphere or a full box around the player hides the player.

## Attach point (socket)
**TR:** bağlanma noktası · `general`
- **Meaning:** The exact place on a model an effect is tied to, such as the blade tip or palm.
- **What it changes:** Magic leaves the hand, not the belly button. AI spawns at `player.getX(), getY() + 1`.
- **Prompt line:** `Attach point: right palm in third person, lower right of the view in first person. Test both, and left-handed.`
- **In Minecraft:** No ready vanilla API for the hand position. First person: eye position plus look and right vectors. GeckoLib models can use a locator or bone position. Mirror it for `HumanoidArm.LEFT`.
- **Overuse:** For a cloud 10 blocks away, a rough origin is fine.

## Random variance
**TR:** rastgele sapma · `general`
- **Meaning:** Small random differences in lifetime, size, speed and start frame.
- **What it changes:** Breaks the marching-in-step look. AI gives 30 particles the same lifetime, so they all pop on one tick.
- **Prompt line:** `Variance: lifetime 8-13 ticks, size ±15%, speed ±30%, random start frame.`
- **In Minecraft:** Set in the particle's constructor from `this.random`. Vanilla's critical-hit effect on Bedrock varies its lifetime between about 4 and 10 ticks.
- **Overuse:** Randomness without limits looks like dirt. Keep hero sprites exact.

## Sprite variants
**TR:** sprite çeşitleri · `general`
- **Meaning:** Several drawings of the same thing, one picked at random per particle.
- **What it changes:** Debris, leaves and shards stop looking cloned.
- **Prompt line:** `3 variants of the shard sprite, picked at random per particle, not animated.`
- **In Minecraft:** List them in `particles/<name>.json` and call `pickSprite(sprites)` once. Use `setSpriteFromAge(sprites)` when the list is an animation. The same list cannot mean both.
- **Overuse:** More than 4 variants of an 8x8 sprite is wasted work.

## Particle lifetime
**TR:** partikül ömrü · `general`
- **Meaning:** How many ticks a particle lives.
- **What it changes:** Shorter lives give cleaner fights and snappier hits. AI defaults to 40-60 ticks "so it is visible".
- **Prompt line:** `Lifetimes: sparks 5-10 ticks, smoke 15-25, decal 60. Remove each piece as soon as it has done its job.`
- **In Minecraft:** `this.lifetime` in the constructor. `setSpriteFromAge` stretches the frames over it, so changing the lifetime also changes the animation speed.
- **Overuse:** Below 3 ticks, players on low frame rates may never see it.

## Drag (air resistance)
**TR:** hava sürtünmesi · `general`
- **Meaning:** Speed lost every tick, so fast things stop quickly.
- **What it changes:** The best single motion word. A hard push with strong drag feels like a pop. AI particles drift outward at one speed forever.
- **Prompt line:** `Fast start with strong drag: 0.5 blocks per tick, friction 0.6, so each spark travels about 1.2 blocks and hangs there.`
- **In Minecraft:** `this.friction` is what remains each tick, so a lower number means more drag. Travel is about `start speed / (1 - friction)`. Vanilla's critical hit on Bedrock starts at 10-20 blocks per second and stops within 1-2 blocks this way. Friction exists as a field in 1.20.1 and 1.21.1.
- **Overuse:** Heavy debris and bullets should keep their speed.

## Gravity and buoyancy
**TR:** yerçekimi ve yükselme · `general`
- **Meaning:** Constant pull down for heavy things, gentle push up for hot or light things.
- **What it changes:** Gives material: stone falls, embers rise, ash hovers. Replaces weightless everything.
- **Prompt line:** `Debris gravity 1.0, blood 0.8, embers -0.02, smoke -0.01.`
- **In Minecraft:** `this.gravity` in the constructor. Negative rises. The exact pull per tick is set in `Particle#tick` (verify in your version).
- **Overuse:** If everything arcs, everything reads as water.

## Directional emission
**TR:** yönlü püskürme · `general`
- **Meaning:** Particles leave inside a cone around a direction instead of in all directions.
- **What it changes:** You see where the hit came from. AI hits always explode as an even sphere.
- **Prompt line:** `Sparks leave in a 40-degree cone along the surface normal, half of them biased along the swing direction.`
- **In Minecraft:** Block hits: `BlockHitResult#getDirection()` gives the normal. With `sendParticles`, count 0 spawns one particle and uses the deltas times speed as its velocity, so loop a few of those, or send one packet and use `addParticle` on the client.
- **Overuse:** Omnidirectional is right for real explosions.

## Inherited velocity
**TR:** hızı devralma · `general`
- **Meaning:** Particles start with part of the speed of the thing that made them.
- **What it changes:** Trails and dash dust stop looking glued to the air.
- **Prompt line:** `Trail particles inherit 15% of the projectile's velocity, plus a random 0.02.`
- **In Minecraft:** Pass `getDeltaMovement().scale(0.15)` as the velocity in `addParticle`.
- **Overuse:** At 100% the trail flies along with the projectile and there is no trail.

## Attractor (converging motion)
**TR:** çekim noktası, içe toplanma · `general`
- **Meaning:** A point that pulls particles in.
- **What it changes:** Charging reads as gathering power. AI charges by spinning a ring.
- **Prompt line:** `Charge: 1 mote every 3 ticks starts 1.2 blocks away at a random angle and is pulled into the palm in 6 ticks. No orbit.`
- **In Minecraft:** Set start velocity to `(target - start) / lifetime` with friction 1, or steer in `tick()` when the hand moves.
- **Overuse:** Everything flying inward for more than 2 seconds hides the caster.

## Sub-emitter (secondary particles)
**TR:** alt yayıcı, ikincil partikül · `general`
- **Meaning:** A particle or projectile that releases smaller particles of its own.
- **What it changes:** Depth with few hand-placed spawns: a burning chunk that drops two embers.
- **Prompt line:** `Each of the 3 burning chunks drops 1 ember every 4 ticks, at most 2 in its life.`
- **In Minecraft:** Call `level.addParticle` inside the parent's `tick()`. Vanilla's `NoRenderParticle` is an invisible emitter, and `TrackingEmitter` follows an entity.
- **Overuse:** Children must never spawn children. Multiply the counts before you approve it: 20 parents with 5 each is 100.

## Bounce and collision
**TR:** sekme ve çarpışma · `general`
- **Meaning:** Particles hit blocks and lose energy on each bounce (coefficient of restitution).
- **What it changes:** Sparks and shards feel physical and connected to the ground.
- **Prompt line:** `Sparks bounce once or twice, keeping 60% of their speed, then disappear when they stop.`
- **In Minecraft:** Keep `hasPhysics = true` and flip `yd` when `onGround`, multiplied by the bounce factor. Iron's Spells does this for its sparks with 0.6-0.8.
- **Overuse:** Collision costs time per particle. Use it for about 10 pieces, never for smoke.

## Local space and world space
**TR:** yerel uzay ve dünya uzayı · `general`
- **Meaning:** Local particles move with their owner. World particles stay where they were born.
- **What it changes:** Auras stick to the player, trails stay behind. AI auras lag behind a running player like a smell.
- **Prompt line:** `The mark above the head is in local space. Dust and trail are in world space.`
- **In Minecraft:** Vanilla particles are world space. For local space, use an entity render layer or a client-drawn quad, or update the particle position from the entity every tick.
- **Overuse:** Do not make sparks local. They look attached with string.

## Material response (block particles)
**TR:** yüzeye göre tepki · `minecraft`
- **Meaning:** The effect uses the block that was hit: dirt gives dirt, planks give splinters.
- **What it changes:** One of the cheapest ways to look native. Replaces gray dust on every surface.
- **Prompt line:** `On block hit, 8 block particles from the hit block's state, plus that block's own hit sound at 0.6 volume.`
- **In Minecraft:** `new BlockParticleOption(ParticleTypes.BLOCK, state)` in all three loaders, and `state.getSoundType()` for the sound. `dust_pillar` exists from 1.20.5, so not on Forge 1.20.1.
- **Overuse:** Skip it when the ability never touches the ground.

## Particle budget
**TR:** partikül bütçesi · `general`
- **Meaning:** A fixed limit per event and per tick, agreed before building.
- **What it changes:** Forces choices, which makes better pictures as well as better frame rates.
- **Prompt line:** `Budget: 25 particles per cast, 3 per tick while active, 40 alive in total for one player. List the count of each layer in a table first.`
- **In Minecraft:** The engine holds 16384 per render type, which is a safety net and not a target. Default budgets are in `minecraft-ability-vfx` and `minecraft-vfx-style-kits`.
- **Overuse:** It is a design limit, not a law. Vanilla's ground smash on Bedrock uses hundreds of tiny block-colored flecks, and it works because they share one role, are world-lit and fall. A budget spent on one role can go higher than one spread over ten.
