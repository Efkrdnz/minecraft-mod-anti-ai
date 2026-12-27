# Loops and locomotion

Words for idles, walking, flying and anything that repeats.
Numbers are starting points to tune in game, not standards.

Contents: [Breathing idle](#breathing-idle-general) · [Idle variation](#idle-variation-idle-break-general) ·
[Seamless loop](#seamless-loop-general) · [Phase offset](#phase-offset-general) ·
[Contact, down, passing, up](#contact-down-passing-up-general) · [Foot sliding](#foot-sliding-general) ·
[Stride length](#stride-length-general) · [Speed-driven walk](#speed-driven-walk-minecraft) ·
[Gait](#gait-general) · [Counter-rotation](#counter-rotation-general) · [Lean and banking](#lean-and-banking-general) ·
[Take-off and landing](#take-off-and-landing-general) · [Look-at with lag](#look-at-with-lag-general) ·
[Follow the leader](#follow-the-leader-chain-general) · [Amplitude and frequency](#amplitude-and-frequency-general)

### Breathing idle `general`
- **Turkish:** nefes alma, bekleme (idle) animasyonu
- **Meaning:** the smallest loop that shows a creature is alive while it does nothing.
- **What it changes:** a calm, living stand. Replaces the statue and the AI default of the whole model bobbing up and down.
- **Prompt line:** "60-tick breathing loop: chest rises 0.5 px and pitches 1°, shoulders follow 4 ticks later, head counter-pitches 0.5°. Feet and root do not move."
- **In Minecraft:** key the chest bone, not the root. Vanilla already sways player and humanoid arms (`AnimationUtils.bobArms`), so do not add a second sway on top. Tension: 30-40 ticks. Large beasts: 80-120.
- **Overuse:** undead, golems, constructs and turrets do not breathe. Give them stillness and one odd twitch.

### Idle variation (idle break) `general`
- **Turkish:** bekleme çeşitlemesi, ara sıra oynayan idle
- **Meaning:** a short extra clip that plays now and then on top of the base idle: ear flick, scratch, look around.
- **What it changes:** breaks the visible loop. Replaces one 2-second loop shared by 10 mobs in sync.
- **Prompt line:** "Base idle plus 2 variations of 25-40 ticks. Pick one at random every 160-400 ticks, never the same one twice in a row, only while standing."
- **In Minecraft:** a random countdown on the entity that starts an `AnimationState` or a GeckoLib triggered animation. Start each entity's countdown at a random value.
- **Overuse:** a big scratch every 3 seconds is more robotic than none.

### Seamless loop `general`
- **Turkish:** kesintisiz döngü, birleşme yeri belli olmayan loop
- **Meaning:** the end runs into the start with no jump in pose or in speed.
- **What it changes:** no hiccup per cycle. Replaces loops where first and last pose match but the motion stops for a moment.
- **Prompt line:** "First and last key are equal on every bone, and the motion passes through them at speed: no ease to zero at the loop point."
- **In Minecraft:** with Molang, frequency × length must be a multiple of 360, because the functions use degrees: a 3 s loop uses `math.sin(query.anim_time * 120)`. Loop mode is set per animation (once, hold, loop).
- **Overuse:** one-shot clips (attack, hurt) should not loop at all.

### Phase offset `general`
- **Turkish:** faz farkı, döngü kaydırma
- **Meaning:** the same wave, started later on another part or another entity.
- **What it changes:** legs, tail bones and flocks stop moving as one. Replaces groups in perfect sync.
- **Prompt line:** "All bones share one 60-tick wave: chest 0°, shoulders 40°, head 80°, tail tip 160° phase. Each entity adds its id × 37° so a herd is never in sync."
- **In Minecraft:** `math.sin(query.anim_time * 120 - 40)`; in Java, add an offset from the entity id to the age.
- **Overuse:** random phases inside one body break the chain. Offsets should grow outward from the hips.

### Contact, down, passing, up `general`
- **Turkish:** temas, çöküş, geçiş, yükseliş (yürüyüşün 4 ana pozu)
- **Meaning:** the four poses of half a walk cycle. Foot lands, body sinks onto it, the other leg passes, body rises.
- **What it changes:** a walk with weight. Replaces two legs swinging on one cosine with a floating body.
- **Prompt line:** "Build the walk from contact, down, passing and up for each side. Body is lowest at down (-1 px) and highest at up (+0.5 px): two dips per cycle."
- **In Minecraft:** 4 poses × 2 sides = 8 keys. The body bob runs at twice the frequency of the legs.
- **Overuse:** vanilla-style small mobs do fine with the plain leg swing. Use the four poses on big or story mobs.

### Foot sliding `general`
- **Turkish:** ayak kayması
- **Meaning:** a planted foot that moves over the ground. A flaw to name and forbid.
- **What it changes:** the creature walks on the world, not above it. Replaces the treadmill look.
- **Prompt line:** "No foot sliding: while a foot is planted it moves backward exactly as fast as the mob moves forward."
- **In Minecraft:** drive the walk by distance, not by time, and match the stride length below. Player attack clips slide too when the player walks: leave the leg bones out of the clip so that vanilla keeps them.
- **Overuse:** do not build foot IK to fix a chicken. Matching the speed is enough.

### Stride length `general`
- **Turkish:** adım uzunluğu
- **Meaning:** the ground covered by one full cycle.
- **What it changes:** turns "the walk looks wrong" into arithmetic. Replaces guessed cycle lengths.
- **Prompt line:** "Legs are 12 px and swing ±30°, so one cycle covers 24 px (1.5 blocks). At 0.1 blocks per tick the cycle must take 15 ticks."
- **In Minecraft:** straight leg of L px swinging ±A: blocks per cycle ≈ 4 × L × sin(A) / 16; ticks per cycle = that ÷ speed in blocks per tick. Our geometry, not a vanilla constant. Measure the real speed in game: the movement speed attribute is not blocks per tick.
- **Overuse:** exact matching makes tiny legs a blur. Above about 3 cycles per second, use a wider swing or let it slide.

### Speed-driven walk `minecraft`
- **Turkish:** hıza bağlı yürüyüş
- **Meaning:** playback position and size come from how the entity moves, so the walk fades in, speeds up and stops with it.
- **What it changes:** no full-speed march at a standstill. Replaces `ageInTicks` or `anim_time` as the clock of a walk.
- **Prompt line:** "Drive the walk with limbSwing and limbSwingAmount, not with age. At speed 0 the pose equals the idle pose."
- **In Minecraft:** code: `limbSwing`, `limbSwingAmount` in `setupAnim` (from `walkAnimation`). Keyframes: `animateWalk(definition, limbSwing, limbSwingAmount, speedScale, amountScale)`, Yarn `animateMovement`. GeckoLib 4: `setAnimationSpeedHandler` with a clamped speed. Bedrock files use `query.modified_distance_moved`, which GeckoLib 4's own query list does not have, so pasted Bedrock walks can fail there.
- **Overuse:** hovering ghosts and vehicles need their own clock.

### Gait `general`
- **Turkish:** yürüyüş biçimi (yürüme, tırıs, dörtnala)
- **Meaning:** the order in which the feet land. Walk, trot and gallop are different patterns, not one pattern played faster.
- **What it changes:** quadrupeds stop looking like tables. Replaces a sped-up walk as the run.
- **Prompt line:** "Walk: four separate footfalls, back left, front left, back right, front right. Run: a gallop with a moment when all feet are off the ground and the spine flexes ±8°."
- **In Minecraft:** vanilla quadrupeds swing diagonal legs together (a trot), which is right for vanilla-style animals. Two clips with a 4-6 tick blend for a real walk and run.
- **Overuse:** a true gallop on a pig-sized box mob is lost effort.

### Counter-rotation `general`
- **Turkish:** ters dönüş, karşı hareket
- **Meaning:** one part turns against another to keep balance: shoulders against hips, head against torso.
- **What it changes:** the eyes stay on the target while the body moves. Replaces heads that swing around with the chest.
- **Prompt line:** "Hips yaw +6°, torso -8°, and the head cancels the sum so it keeps facing forward."
- **In Minecraft:** the head bone is often not a child of the torso (vanilla humanoids), so check the parent before you cancel twice.
- **Overuse:** perfect head stabilisation on a zombie looks like a drone. Leave 20-30% of the motion in.

### Lean and banking `general`
- **Turkish:** hareket yönüne eğilme, dönüşte yatma
- **Meaning:** the body tilts into acceleration and into turns.
- **What it changes:** speed becomes visible without particles. Replaces upright flight and sliding turns.
- **Prompt line:** "Pitch forward up to 12° with speed, roll up to 20° into turns, both smoothed over 5 ticks."
- **In Minecraft:** take horizontal speed and yaw change per tick, clamp, approach the target value each tick, then interpolate with partial ticks.
- **Overuse:** banking on ground animals. A cow does not roll into a corner.

### Take-off and landing `general`
- **Turkish:** kalkış ve iniş, inişte çöküp toparlanma
- **Meaning:** the poses that link ground and air: push off, stretch, reach for the ground, absorb.
- **What it changes:** jumps gain a beginning and an end. Replaces one floating "jump" pose.
- **Prompt line:** "Take-off: 1 tick crouch, legs stretch back. Air: knees up at the top. Landing: body drops 2 px on the first ground tick, back over 5 ticks."
- **In Minecraft:** switch on `onGround()` and vertical speed. Trigger landing only if the fall lasted more than about 4 ticks, or stairs will set it off.
- **Overuse:** a landing clip that locks the player.

### Look-at with lag `general`
- **Turkish:** gecikmeli bakış, kafanın hedefi takip etmesi
- **Meaning:** the eyes or head arrive first, the body follows later.
- **What it changes:** the mob seems to notice you. Replaces a whole model that pivots at once.
- **Prompt line:** "Head turns to the target in 4 ticks, neck and torso take 30% of the angle 6 ticks later, feet turn only past 50°."
- **In Minecraft:** vanilla keeps `yHeadRot` and `yBodyRot` apart. Add head yaw and pitch on top of the clip and leave the head out of idle and walk keys, or the clip will fight the look-at.
- **Overuse:** splitting the turn over five bones on a two-box mob.

### Follow-the-leader chain `general`
- **Turkish:** zincir takip, kuyruk ve yılan hareketi
- **Meaning:** each segment repeats what the one before it did, a little later. The classic for snakes, tails and tentacles.
- **What it changes:** a travelling wave. Replaces every segment bending the same way at once.
- **Prompt line:** "6 segments, one yaw wave travelling from head to tail, 3 ticks later per segment, size growing from 4° to 14°."
- **In Minecraft:** nested bones add up, so 6 × 10° is a 60° curl at the tip. Keep each angle small. For long worms store past positions and place segments on them.
- **Overuse:** three tentacles with the same phase. Offset each chain.

### Amplitude and frequency `general`
- **Turkish:** genlik ve sıklık
- **Meaning:** how far a wave moves, and how often per second.
- **What it changes:** a shared way to correct a loop: "halve the amplitude, keep the frequency". Replaces "make it more subtle", which agents answer by slowing it down.
- **Prompt line:** "Amplitude 1.5°, one cycle every 60 ticks. If it still looks busy, lower only the amplitude."
- **In Minecraft:** in `base + math.sin(query.anim_time * F) * A`, A is the amplitude and a cycle takes 360 / F seconds.
- **Overuse:** sine on every bone. Sine is for breathing, floating and swimming, not for steps or strikes.
