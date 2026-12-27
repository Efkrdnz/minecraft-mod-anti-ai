# Vague prompt, rewritten prompt

Each pair shows the words doing the work. Copy the shape of the rewritten prompt, then
change shapes, colors and numbers to your mod.

## 1. Fireball
**Vague:** `Add a cool fireball spell with nice particles.`

**Rewritten:**
```
Fireball as a projectile kit. Shape language: licking tongues that point backward, no circles.
Cast: 4 ticks of anticipation, 3 embers pulled into the palm, then a 2-tick muzzle flash.
Projectile: 16x16 sprite, 3-frame flipbook, clear leading edge, turned along its velocity.
Trail: 1 ember every 2 ticks, inherits 15% of the velocity, 6-tick lifetime.
Hit: 2-tick hit frame, 1 burst sprite (frame holds 1-1-2-3-4), 6 sparks with strong drag, 2 smoke puffs from tick 3.
Block hit adds 6 block particles and a scorch decal for 60 ticks.
Core and sparks full-bright, smoke world-lit. Cutout only. Budget 25 per hit.
```
**Why:** *projectile kit* gives it a start and an end. *Leading edge* shows direction. *Drag* makes the pop. *World-lit smoke* removes the neon look.

## 2. Sword slash
**Vague:** `Make the katana attack look epic, like anime.`

**Rewritten:**
```
Slash arc as the primary element: 32x32, 4 frames in 5 ticks, brightest on frame 2.
Silhouette: thin crescent, thick at one third, tapering to a point. Asymmetric.
Leading edge near-white, body one mid tone, tail breaks up by erosion, no alpha fade.
Roll the quad to match the swing, plus or minus 10 degrees. It never spins.
Hit spark at the contact point only when a mob is hit. 3 flecks along the swing.
Hierarchy: normal swings get no shake and no flash. The third combo hit gets a second, bigger drawing.
First person: arc in the lower third, crosshair stays clear.
```
**Why:** "epic" says nothing. *Silhouette* and *leading edge* describe the drawing, *hierarchy* saves the big version for the third hit.

## 3. Aura
**Vague:** `When the buff is active show an aura around the player.`

**Rewritten:**
```
Aura as a state with a start, a sustain and an end.
Start: burst of 6 at the feet. Sustain: 1 mote every 5-9 ticks, uneven, random point in the lower half of the bounding box.
End: 3 motes fall and one soft sound, so the player notices it is over.
Motes rise slowly, 8x8, 4-frame flipbook, random start frame so there is no motion tiling.
Hidden for the local player in first person. overrideLimiter false. Nothing orbits.
```
**Why:** *rate* instead of a ring. The *end* phase is the part almost everyone forgets.

## 4. Ground slam
**Vague:** `Boss slams the ground, add an explosion effect.`

**Rewritten:**
```
Telegraph: ground mark in the exact damage shape, 20 ticks before the hit, fills inward in 5 steps, sound at the start.
Climax: one flat shockwave ring, 8 frames in 8 ticks, ease-out, stops at the damage radius from the same constant.
Material response: 14 block particles from the ground block, gravity on, thrown up and outward.
Staggered start: ring on tick 0, debris on tick 1, dust on tick 3, crack decal from tick 2 for 80 ticks.
Shake: 5 ticks, falloff to zero at 16 blocks, scaled by the distortion setting.
Telegraph is server-driven and visible with Particles on Minimal.
```
**Why:** *telegraph* and *hitbox-accurate* make it fair. *Material response* makes it belong to that floor.

## 5. Laser or beam
**Vague:** `Shoot a laser beam from the staff.`

**Rewritten:**
```
Beam with start cap, body and end cap.
Body: 2 crossed quads, 16x16 tiled texture, scrolls 1 whole pixel per tick, uneven inner line, dark outer pixels.
Start cap: 8x8 flare on the staff tip attach point. End cap: 16x16 splash, 4 frames, turned to the surface.
Opens in 2 ticks (1 px wide, then full), closes in 2.
Particles only at the end cap: 1 spark every 2 ticks. None along the length. No additive blending.
```
**Why:** *caps* fix the "just stops" look. *UV scroll* gives flow for the price of one quad.

## 6. Dash
**Vague:** `Add a dash with a trail effect.`

**Rewritten:**
```
Dash: the movement is the primary element, effects stay secondary.
Tick 0: 4 dust puffs in a cone opposite to the dash, using the ground block's particles.
During: 3 afterimages, 2 ticks apart, one flat tint, removed oldest first.
End: 2 small puffs at the feet. No line of particles, no screen flash.
First person: only 2 velocity-aligned speed lines at the left and right edge for 4 ticks.
```
**Why:** *primary and secondary* stops the trail from hiding the move. The *cone* shows direction.

## 7. "It looks AI-made, fix it"
**Vague:** `The effect looks bad, make it better.`

**Rewritten:**
```
Noise pass first: turn off each particle type in turn and delete the ones nobody would miss.
Then check the peak frame as a one-color silhouette. If it is a round cloud, redraw the hero sprite.
Then timing: anticipation, climax, dissipation. Give me the tick table before changing code.
Then light: only the core stays full-bright. Then blending: replace additive with cutout.
Then the background test on snow and in a cave.
Show before and after at the same tick.
```
**Why:** It is an ordered checklist, so the agent removes and retimes instead of adding a shader.

## 8. Turkish request to precise prompt
**Vague:** `Buz büyüsü yap, vurunca güzel dağılsın.`

**Rewritten (Turkish works too, keep the terms in English):**
```
Buz mızrağı için bir projectile kit yap. Shape language: uzun, keskin üçgenler, daire yok.
Vuruşta 2 tick hit frame, sonra dissipation: mızrak 5 parçaya kırılsın (alpha fade değil, erosion).
Parçalar 3 farklı sprite, gravity 1.0, bir kez sekip kaybolsun, ömür 14-20 tick.
Yerde 60 tick kalan, bloğun pikselleriyle hizalı bir kırağı decal'i olsun.
Çekirdek full-bright, parçalar dünya ışığıyla aydınlansın. Toplam bütçe 20 partikül.
```
**Why:** "Güzel dağılsın" becomes *dissipation*, *erosion*, *sprite variants* and *bounce*, each with a number.
