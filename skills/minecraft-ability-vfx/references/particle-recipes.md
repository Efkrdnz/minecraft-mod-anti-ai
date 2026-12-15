# Sprite particles: registration and recipes

Mojang mappings unless noted. Signatures move between versions (for example
`createParticle` parameters and render types changed in late 1.21.x), so check
against your workspace and copy the pattern of a similar vanilla particle
(`SonicBoomParticle`, `HugeExplosionParticle`, `AttackSweepParticle`,
`SpellParticle`) from the same version.

## Files

```
assets/<modid>/particles/ember_burst.json
assets/<modid>/textures/particle/ember_burst_0.png ... ember_burst_5.png
```

`particles/ember_burst.json`:
```json
{ "textures": [
  "<modid>:ember_burst_0", "<modid>:ember_burst_1", "<modid>:ember_burst_2",
  "<modid>:ember_burst_3", "<modid>:ember_burst_4", "<modid>:ember_burst_5"
] }
```
Particle textures live in the particle atlas; keep them 8x8 or 16x16 (bigger only
for one hero sprite like a shockwave ring, 32x32 max).

## Registration

### Forge 1.20.1
```java
public static final DeferredRegister<ParticleType<?>> PARTICLES =
    DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, MODID);
public static final RegistryObject<SimpleParticleType> EMBER_BURST =
    PARTICLES.register("ember_burst", () -> new SimpleParticleType(false));

// client, mod bus
@SubscribeEvent
public static void onProviders(RegisterParticleProvidersEvent e) {
    e.registerSpriteSet(ModParticles.EMBER_BURST.get(), EmberBurstParticle.Provider::new);
}
```

### NeoForge 1.21.1
```java
public static final DeferredRegister<ParticleType<?>> PARTICLES =
    DeferredRegister.create(Registries.PARTICLE_TYPE, MODID);
public static final DeferredHolder<ParticleType<?>, SimpleParticleType> EMBER_BURST =
    PARTICLES.register("ember_burst", () -> new SimpleParticleType(false));
// same RegisterParticleProvidersEvent#registerSpriteSet on the client
```

### Fabric (1.20.x - 1.21.x)
```java
public static final SimpleParticleType EMBER_BURST = FabricParticleTypes.simple();
Registry.register(BuiltInRegistries.PARTICLE_TYPE, id("ember_burst"), EMBER_BURST); // Yarn: Registries.PARTICLE_TYPE

// client initializer
ParticleFactoryRegistry.getInstance().register(EMBER_BURST, EmberBurstParticle.Provider::new);
// Yarn names: SpriteProvider, SpriteBillboardParticle, setSpriteForAge
```

### MCreator
Use a "Particle" element with your sprite-sheet frames and "animated" on, instead
of Dust particles with procedure loops. Spawn small counts with spread.

## The particle class

```java
public class EmberBurstParticle extends TextureSheetParticle {
    private final SpriteSet sprites;

    protected EmberBurstParticle(ClientLevel level, double x, double y, double z,
                                 double vx, double vy, double vz, SpriteSet sprites) {
        super(level, x, y, z);          // 4-arg: no hidden velocity randomizing
        this.xd = vx; this.yd = vy; this.zd = vz;
        this.sprites = sprites;
        this.lifetime = 6 + this.random.nextInt(3);   // frames x ticks, slightly random
        this.quadSize = 0.4f + this.random.nextFloat() * 0.15f;
        this.gravity = 0.0f;
        this.friction = 0.85f;
        this.hasPhysics = false;
        this.setSpriteFromAge(sprites);
    }

    @Override public void tick() { super.tick(); if (!this.removed) this.setSpriteFromAge(sprites); }

    @Override public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;   // hard pixel edges; TRANSLUCENT only if the sprite has partial alpha
    }

    @Override protected int getLightColor(float partialTick) { return LightTexture.FULL_BRIGHT; } // "glows"

    public record Provider(SpriteSet sprites) implements ParticleProvider<SimpleParticleType> {
        @Override public Particle createParticle(SimpleParticleType type, ClientLevel level,
                double x, double y, double z, double vx, double vy, double vz) {
            return new EmberBurstParticle(level, x, y, z, vx, vy, vz, sprites);
        }
    }
}
```
Note: the 7-argument `Particle` constructor adds its own random spread to the
velocity. Use the 4-argument one when you want control.

## Spawning (server side)

```java
// one burst, a few particles, natural spread
serverLevel.sendParticles(ModParticles.EMBER_BURST.get(), x, y + 1.0, z,
        8,          // count
        0.3, 0.3, 0.3, // spread
        0.05);      // speed
```
With count > 0, vanilla randomizes position inside the spread box. That randomness
is what you want. Do not replace it with a `cos/sin` loop.

## Recipes by ability type

Each recipe: sprites to draw, how to spawn, sound. Keep total particles low.

| Ability | Sprites (frames) | Spawn | Sound idea |
|---|---|---|---|
| **Fireball** | projectile: 16x16 item-style fireball, 4 frames flicker; trail: `ember` 8x8, 4 frames shrinking; impact: `fire_burst` 16x16, 6 frames | projectile entity; 1 ember per tick behind it; impact: 1 burst + 6 embers + vanilla `LARGE_SMOKE` x3 | `BLAZE_SHOOT` pitch 0.8 + `GENERIC_EXPLODE` volume 0.4 |
| **Sword slash / wave** | `slash` 32x16 arc, 5 frames, drawn like the sweep particle | 1 particle at the hit point, oriented to the look direction (custom render or several fixed angles as separate types) | `PLAYER_ATTACK_SWEEP` pitch 1.2 |
| **Dash** | `dash_puff` 8x8, 4 frames | 3-5 puffs at the start position, 2 at the end; no trail line | `PHANTOM_FLAP` or `BREEZE_WIND_CHARGE_BURST` (1.21, a Holder: `.value()`) pitch 1.4 |
| **Heal** | `heal_plus` 8x8, 3 frames (small cross), rising | 5-7 at random spots around the body, slow upward velocity, gravity -0.01 | `AMETHYST_BLOCK_CHIME` pitch 1.5 |
| **Shield / barrier** | hex or rune `shield_pulse` 16x16, 4 frames; or an entity layer texture with 2-frame shimmer | on block: 1-2 pulse sprites at the hit side, not a full sphere of dust | `SHIELD_BLOCK` + `AMETHYST_BLOCK_HIT` |
| **Lightning / shock** | `spark` 8x8, 3 frames jagged; `bolt` as a textured quad strip with 2-3 alternating textures | 4-6 sparks at the target, quad bolt lives 4-6 ticks swapping texture every 2 ticks | `TRIDENT_THUNDER` volume 0.3, or custom crackle |
| **Void / shadow** | `void_wisp` 8x8, 5 frames, dark purple ramp, irregular shape | few wisps, slow drift down, random lifetime 10-20 | `ENDERMAN_TELEPORT` pitch 0.6 |
| **Aura (sustained)** | `aura_mote` 4x4 or 8x8, 3 frames | 1-2 per tick around the feet, random | none or a quiet loop |
| **Ground slam** | `crack_ring` 32x32, 6 frames (expanding broken ring), plus vanilla block particles of the block underneath | 1 ring flat on the ground (custom flat render or a decal entity) + `BlockParticleOption` x10 | `GENERIC_EXPLODE` low pitch + `ANVIL_LAND` volume 0.3 |
| **Charge-up** | `glint` 8x8, 3 frames | 1 glint every 4 ticks at the hand; on release switch to the impact recipe | rising pitch on a short sound each step |

## Screen overlays (frost, burning, cursed vision)

- Draw a full-screen PNG (e.g. 256x256 with transparent center, frosty edges).
  Blit it stretched over the screen with alpha from the effect strength, like
  vanilla's `renderTextureOverlay` for the pumpkin and powder snow.
- 1.21.1 NeoForge: register a GUI layer below `VanillaGuiLayers.CAMERA_OVERLAYS`
  or above it; Forge 1.20.1: a GUI overlay above `VanillaGuiOverlay.FROSTBITE`.
- Optional 2-3 frames switched on tick count. No blur shaders.
