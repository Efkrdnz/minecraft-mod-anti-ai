# Custom particle types per loader (for the kits)

Basic registration of a simple sprite particle (`SimpleParticleType`,
`registerSpriteSet`, `TextureSheetParticle`, `setSpriteFromAge`) is in
`../minecraft-ability-vfx/references/particle-recipes.md`. This file adds what the kits
need on top of that, for **Forge 1.20.1**, **NeoForge 1.21.1** and **Fabric 1.21.1**:

1. particles with options (tint color, yaw/roll for slashes and sprays, size step)
2. flat ground quads and Y-only billboards (decals, domain edges, shadow rise)
3. long-lived decals and zone edges from client state
4. sending exact spawns from server to client
5. particle settings and limits

Mojang mappings. Fabric names in Yarn are in brackets. APIs move between versions;
check every signature against a vanilla class of the same version (`DustParticleOptions`,
`ColorParticleOption`, `SculkChargeParticleOptions`, `ShriekParticleOption`,
`SingleQuadParticle`).

Sound note: in 1.20.5+ some `SoundEvents` fields are `Holder<SoundEvent>`
(e.g. `GENERIC_EXPLODE`, `AMBIENT_CAVE` and others); use `.value()` or the
`Holder` overload of `playSound`.

---

## 1. Particles with options

Use one particle type with data instead of 12 near-identical types. The kits use:
- `TintOptions(int rgb)` for the vanilla-faithful kit (greyscale sprite, colored in code)
- `SlashOptions(float yaw, float roll, float scale)` for slashes, sprays, dash lines

### Forge 1.20.1 (Codec + Deserializer + writeToNetwork)

```java
public record SlashOptions(float yaw, float roll, float scale) implements ParticleOptions {
    public static final Codec<SlashOptions> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.FLOAT.fieldOf("yaw").forGetter(SlashOptions::yaw),
            Codec.FLOAT.fieldOf("roll").forGetter(SlashOptions::roll),
            Codec.FLOAT.fieldOf("scale").forGetter(SlashOptions::scale)
    ).apply(i, SlashOptions::new));

    @SuppressWarnings("deprecation")
    public static final Deserializer<SlashOptions> DESERIALIZER = new Deserializer<>() {
        @Override public SlashOptions fromCommand(ParticleType<SlashOptions> t, StringReader r) throws CommandSyntaxException {
            r.expect(' '); float yaw = r.readFloat();
            r.expect(' '); float roll = r.readFloat();
            r.expect(' '); float scale = r.readFloat();
            return new SlashOptions(yaw, roll, scale);
        }
        @Override public SlashOptions fromNetwork(ParticleType<SlashOptions> t, FriendlyByteBuf buf) {
            return new SlashOptions(buf.readFloat(), buf.readFloat(), buf.readFloat());
        }
    };

    @Override public ParticleType<?> getType() { return ModParticles.SLASH.get(); }
    @Override public void writeToNetwork(FriendlyByteBuf buf) { buf.writeFloat(yaw); buf.writeFloat(roll); buf.writeFloat(scale); }
    @Override public String writeToString() {
        return ForgeRegistries.PARTICLE_TYPES.getKey(getType()) + " " + yaw + " " + roll + " " + scale;
    }
}

public static final RegistryObject<ParticleType<SlashOptions>> SLASH = PARTICLES.register("slash",
        () -> new ParticleType<SlashOptions>(false, SlashOptions.DESERIALIZER) {
            @Override public Codec<SlashOptions> codec() { return SlashOptions.CODEC; }
        });
```

### NeoForge 1.21.1 (MapCodec + StreamCodec)

```java
public record SlashOptions(float yaw, float roll, float scale) implements ParticleOptions {
    public static final MapCodec<SlashOptions> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.FLOAT.fieldOf("yaw").forGetter(SlashOptions::yaw),
            Codec.FLOAT.fieldOf("roll").forGetter(SlashOptions::roll),
            Codec.FLOAT.fieldOf("scale").forGetter(SlashOptions::scale)
    ).apply(i, SlashOptions::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, SlashOptions> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, SlashOptions::yaw,
            ByteBufCodecs.FLOAT, SlashOptions::roll,
            ByteBufCodecs.FLOAT, SlashOptions::scale,
            SlashOptions::new);

    @Override public ParticleType<?> getType() { return ModParticles.SLASH.get(); }
}

public static final DeferredHolder<ParticleType<?>, ParticleType<SlashOptions>> SLASH = PARTICLES.register("slash",
        () -> new ParticleType<SlashOptions>(false) {
            @Override public MapCodec<SlashOptions> codec() { return SlashOptions.CODEC; }
            @Override public StreamCodec<? super RegistryFriendlyByteBuf, SlashOptions> streamCodec() { return SlashOptions.STREAM_CODEC; }
        });
```
Tint on 1.21.1: vanilla's `ColorParticleOption` already does it (used by
`entity_effect`). Your own type: `codec()` returns `ColorParticleOption.codec(this)`,
`streamCodec()` returns `ColorParticleOption.streamCodec(this)`; spawn with
`ColorParticleOption.create(ModParticles.TINT_GLINT.get(), 0xC9A0E8)`.

### Fabric 1.21.1

Same record as NeoForge (Mojmap) or with Yarn names (`ParticleEffect`,
`PacketCodec`, `RegistryByteBuf`, `PacketCodecs.FLOAT`).
```java
public static final ParticleType<SlashOptions> SLASH =
        FabricParticleTypes.complex(SlashOptions.CODEC, SlashOptions.STREAM_CODEC);
Registry.register(BuiltInRegistries.PARTICLE_TYPE, id("slash"), SLASH);   // Yarn: Registries.PARTICLE_TYPE

// client initializer
ParticleFactoryRegistry.getInstance().register(SLASH, SlashParticle.Provider::new);
```
`FabricSpriteProvider` is a `SpriteSet` [`SpriteProvider`], so the same
`Provider(SpriteSet)` record works.

### Provider and use (all three)

```java
public record Provider(SpriteSet sprites) implements ParticleProvider<SlashOptions> {
    @Override public Particle createParticle(SlashOptions o, ClientLevel level,
            double x, double y, double z, double vx, double vy, double vz) {
        SlashParticle p = new SlashParticle(level, x, y, z, sprites);
        p.roll = p.oRoll = o.roll();          // screen-plane rotation, set once
        p.yawDeg = o.yaw();                   // only used by world-fixed quads (below)
        p.scale(o.scale());
        return p;
    }
}
// Forge/NeoForge client: RegisterParticleProvidersEvent#registerSpriteSet(ModParticles.SLASH.get(), Provider::new)

// server: one slash rolled to the swing
float roll = (float) Math.toRadians(swingAngleDeg + (level.random.nextFloat() - 0.5f) * 20f);
serverLevel.sendParticles(new SlashOptions(player.getYRot(), roll, 1.0f), hit.x, hit.y, hit.z, 1, 0, 0, 0, 0);
```
Tint particle: in the constructor `this.setColor(r / 255f, g / 255f, b / 255f)`.
The sprite must be greyscale (see `examples/particles/vanilla_glint.grid`).

---

## 2. Flat ground quads and Y-only billboards

Normal particles face the camera. Decals (`cast_circle`, `frost_patch`, `stain`,
`crack`, `anime_domain_edge`) lie on the ground. The shadow rise turns only around Y.

`SingleQuadParticle#render(VertexConsumer, Camera, float partialTicks)` builds the
quad from `camera.rotation()`. Override it and use a fixed rotation instead:

```java
@Override public void render(VertexConsumer buf, Camera camera, float pt) {
    Quaternionf rot = new Quaternionf()
            .rotationY((float) Math.toRadians(-yawDeg))     // decal yaw (0 for tiles on the block grid)
            .rotateX((float) Math.toRadians(90));           // lie flat; for a Y-billboard use
                                                            // new Quaternionf().rotationY((float)Math.toRadians(-camera.getYRot()))
    Vec3 cam = camera.getPosition();
    float x = (float) (Mth.lerp(pt, xo, this.x) - cam.x());
    float y = (float) (Mth.lerp(pt, yo, this.y) - cam.y()) + 0.01f;   // above the block top, avoids z-fighting
    float z = (float) (Mth.lerp(pt, zo, this.z) - cam.z());
    float s = getQuadSize(pt);
    Vector3f[] c = { new Vector3f(-1, -1, 0), new Vector3f(-1, 1, 0), new Vector3f(1, 1, 0), new Vector3f(1, -1, 0) };
    for (Vector3f v : c) { v.rotate(rot); v.mul(s); v.add(x, y, z); }
    float u0 = getU0(), u1 = getU1(), v0 = getV0(), v1 = getV1();
    int light = getLightColor(pt);
    // 1.20.1:  buf.vertex(x, y, z).uv(u, v).color(rCol, gCol, bCol, alpha).uv2(light).endVertex();
    // 1.21.1:  buf.addVertex(x, y, z).setUv(u, v).setColor(rCol, gCol, bCol, alpha).setLight(light);
    vert(buf, c[0], u1, v1, light); vert(buf, c[1], u1, v0, light);
    vert(buf, c[2], u0, v0, light); vert(buf, c[3], u0, v1, light);
}
```
- In 1.21.1 `SingleQuadParticle` also has a helper that takes a rotation
  (`renderRotatedQuad` in recent versions); use it if your workspace has it.
- If the quad disappears from one side, emit the four vertices a second time in
  reverse order.
- Keep decals on the block grid (`Math.floor(x) + 0.5`) so tiles line up.
- Ground particles must not have physics or velocity: `hasPhysics = false`, `gravity = 0`.

---

## 3. Long-lived decals and zone edges from client state

Particles are culled by the particle setting and by distance (vanilla drops them
beyond ~32 blocks unless forced). A **gameplay** boundary (domain edge, AoE warning)
must not be a particle. Sync the zone (center, radius or size, start tick, owner)
to clients, then draw tiles every frame from that state:

| Loader | Hook |
|---|---|
| Forge 1.20.1 | `RenderLevelStageEvent`, stage `AFTER_TRANSLUCENT_BLOCKS` (or `AFTER_PARTICLES`) |
| NeoForge 1.21.1 | `RenderLevelStageEvent`, stage `AFTER_TRANSLUCENT_BLOCKS` |
| Fabric 1.21.1 | `WorldRenderEvents.AFTER_TRANSLUCENT` (or `AFTER_ENTITIES`) |

Draw with a `RenderType.entityTranslucent(texture)` (or `entityCutout` for hard
alpha) from the `MultiBufferSource` the event gives you, one quad per boundary
block, frame = `(level.getGameTime() / holdTicks) % frames` picking a V offset in a
vertical strip texture (`textures/misc/domain_edge.png`, not in the particle atlas).
Alternative: a small non-colliding entity per decal with its own renderer; simple,
synced for free, fine for a handful of decals.

---

## 4. Exact spawns from server to client

`ServerLevel.sendParticles(options, x, y, z, count, dx, dy, dz, speed)`:
- `count > 0`: random positions inside the ±d box, random direction × speed. Use for bursts.
- `count == 0`: one particle, velocity = `(dx, dy, dz) * speed`. Use for **directed**
  sparks, sprays and pulled-in wisps (velocity toward the hand).
- `sendParticles(ServerPlayer, options, overrideLimiter, ...)` targets one player.

For an ability with many timed parts (wind-up hold, delayed cuts, staggered
summons), send **one packet** with the ability id, positions and seed, and let the
client spawn every phase on its own ticks. Cheaper than many `sendParticles`, and
the timing is exact.

| Loader | Payload |
|---|---|
| Forge 1.20.1 | `SimpleChannel` (`NetworkRegistry.newSimpleChannel`), `messageBuilder(...).encoder/decoder/consumerMainThread`, send with `PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> entity)` |
| NeoForge 1.21.1 | `record AbilityFx(...) implements CustomPacketPayload` with `TYPE` and a `StreamCodec`; register in `RegisterPayloadHandlersEvent` (`registrar.playToClient(TYPE, CODEC, handler)`); send with `PacketDistributor.sendToPlayersTrackingEntityAndSelf(entity, payload)` |
| Fabric 1.21.1 | same record shape; `PayloadTypeRegistry.playS2C().register(TYPE, CODEC)`; send to `PlayerLookup.tracking(entity)` + self with `ServerPlayNetworking.send`; client `ClientPlayNetworking.registerGlobalReceiver(TYPE, (p, ctx) -> ...)` (handler runs on the client thread in 1.20.5+) |

Client side, spawn with `level.addParticle(options, x, y, z, vx, vy, vz)` (decorative)
from a small per-tick queue (your own client tick event), never from a loop with sleeps.

---

## 5. Settings and limits

- `new SimpleParticleType(false)` / `ParticleType(false)`: `overrideLimiter = false`
  for every decorative kit particle, so "Decreased"/"Minimal" thins them and the
  distance cull applies. `true` only for a particle that carries gameplay information
  and can't be drawn another way.
- The engine caps particles per render type (16384); hitting it means your effect
  is spamming. The budgets in `readability.md` keep you three orders of magnitude below.
- Translucent particles (`PARTICLE_SHEET_TRANSLUCENT`) sort and cost more; the kits
  use `PARTICLE_SHEET_OPAQUE` with hard-alpha sprites.
- Sprite JSON (`assets/<modid>/particles/<name>.json`) lists the frames in order;
  the particle atlas is stitched at resource load, so a new frame needs F3+T.

## MCreator

The Particle element handles animated simple particles (frames, lifetime, gravity,
"always show" = overrideLimiter, keep it off). Options types, flat decals and
payloads need custom code elements: paste the class for your loader from above.
Spawn with the "spawn particles" block using small counts and spread, never inside
a repeat loop over angles.
