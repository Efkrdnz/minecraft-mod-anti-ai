# Before / after: ability effects

## 1. "Fire nova" spell

### Before (AI default)
```java
for (int i = 0; i < 360; i += 5) {
    double rad = Math.toRadians(i);
    for (double r = 0.5; r < 5; r += 0.25) {
        level.sendParticles(new DustParticleOptions(new Vector3f(1f, 0.5f, 0f), 1.5f),
            x + Math.cos(rad) * r, y + 0.1, z + Math.sin(rad) * r, 1, 0, 0, 0, 0);
    }
}
```
1,296 orange dust particles in perfect rings. Looks like every AI spell, lags
servers, says nothing about fire.

### After (hand-made)
- `fire_burst` 16x16, 6 frames: compact flame blob, grows jagged, splits, curls to smoke.
- `ember` 8x8, 4 frames: 2x2 bright core shrinking to 1px, dark red last frame.
- Ground: vanilla `BlockParticleOption` of the scorched block for 6 particles.

```java
level.sendParticles(ModParticles.FIRE_BURST.get(), x, y + 0.6, z, 1, 0, 0, 0, 0);
level.sendParticles(ModParticles.EMBER.get(), x, y + 0.5, z, 10, 1.8, 0.3, 1.8, 0.08);
level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y + 0.4, z, 3, 1.0, 0.2, 1.0, 0.01);
level.playSound(null, x, y, z, SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.0f, 0.8f);
level.playSound(null, x, y, z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 0.4f, 1.3f);
```
14 particles, one sound pair, reads as fire because of the drawing.
(`GENERIC_EXPLODE` is a `Holder` in 1.21.x; in 1.20.1 drop `.value()`.)

## 2. "Void beam"

### Before
Custom core shader `void_beam.fsh` with scrolling simplex noise, fresnel rim and
additive bloom on a cylinder mesh; or `END_ROD` particles every 0.1 block along
the ray.

### After
- `void_beam.png` 16x64, 4 frames in a `.png.mcmeta` (`frametime: 2`): dark core,
  purple edges, a few bright pixels that move down each frame.
- Render two crossed textured quads from the caster to the hit point, like the
  guardian beam, using `RenderType.entityTranslucentEmissive` / `eyes`.
- At the hit point: 1 `void_impact` sprite (5 frames) and 4 `void_wisp` particles.

## 3. "Shield bubble"

### Before
A sphere of 200 cyan dust particles recalculated every tick around the player.

### After
- When hit: 1 `shield_pulse` hex sprite on the side facing the attacker + 3 small
  shards that fall.
- While active: an armor-like render layer with a 2-frame shimmer texture, or a
  small icon in the HUD near the hearts. Nothing floating around the player all the time.

## 4. "Dash"

### Before
A straight line of white `CLOUD` particles every tick for the whole dash, plus
`camera shake` and a full-screen white flash.

### After
4 `dash_puff` sprites at the start, 2 at the end, a short wind sound, and the
player's own motion. That's it.
