# Seed, age and aim: from Java to the shader

Shader registration and packets belong to `references/pipeline.md` and `minecraft-client-vfx` (its `manager.md`). This is only what the
irregular shapes need.

## One seed per cast

- The server picks it and sends it with the cast: `int seed = level.random.nextInt();`. All players
  then see the same gap in the same ring. A seed made on each client is fine for tiny sparks only.
- An `int` is enough. In GLSL: `uint seed = uint(Seed);`. Negative values are fine.
- Do not use a counter 1, 2, 3 for neighbouring effects together with `seed + 1u` inside the shader:
  effect 3 with use 1 is then effect 2 with use 2. Random ints avoid it. If you only have
  room for a small seed (0 to 255 in a vertex byte), write `uint seed = asy_mix(uint(Seed));` first.
- For something tied to an entity without a packet: `entity.getId() * 31 + castNumber`.

## Path A: uniforms, one draw call per cast

Simplest. Right for a handful of big effects.

```java
// 1.20.1 and 1.21.1, Mojang names. `shader` is the ShaderInstance used by `type`.
shader.safeGetUniform("Seed").set(cast.seed);              // int uniform
shader.safeGetUniform("Age").set((float) cast.ageTicks);   // float uniform: the cast matters
shader.safeGetUniform("Aim").set(aimU, aimV);
drawQuad(buffers.getBuffer(type), pose, cast);
buffers.endBatch(type);                                    // BEFORE the next cast sets its values
```

Two traps:

- **Batching.** A uniform has one value per draw call. Without `endBatch` between casts, all of them
  are drawn with the last cast's seed and age: every ring on screen is the same and they all jump
  back to frame 0 when somebody casts. If that happens, this is why.
- **`set(int)` on a float uniform.** `set` has an `int` and a `float` version. `set(ageTicks)` with an
  `int` writes integer data for a uniform declared `float`. Cast it.

## Path B: seed in the vertices, any number of casts in one draw call

The rule for everything that can be on screen more than a few times. Seed and age go into the vertex colour, which is then
data and not a tint. All families here use the same order: `r` = time, `g` = seed 0-255, `b` and `a` free.

```java
// 1.21.1
vc.addVertex(pose, x, y, z).setColor(ageTicks, seed & 255, lifeTicks, row).setUv(u, v) /* ... */;
// 1.20.1
vc.vertex(matrix, x, y, z).color(ageTicks, seed & 255, lifeTicks, row).uv(u, v) /* ... */ .endVertex();
```

```glsl
// vertex shader
flat out ivec4 fx;
fx = ivec4(floor(Color * 255.0 + 0.5));      // the bytes come back exactly
// fragment shader
flat in ivec4 fx;
uint seed = asy_mix(uint(fx.g));             // spread the small seed first
```

- `flat` is required for integers, and all four corners must carry the same values.
- One byte of seed gives 256 drawings. Nobody sees a repeat in a fight.
- A life above 255 ticks does not fit: send progress 0 to 255 instead, or a step number.
- On the vanilla fallback type write real colour, white, because vanilla does read it as a tint.
- `assets/examplemod/shaders/core/attack_quad.vsh` (NEW_ENTITY) and `assets/examplemod/shaders/core/zone.vsh` (POSITION_TEX_COLOR) are the two vertex shaders to reuse.

## The aim, on an upright quad

Do not turn the quad. Its texels would turn too and stop matching the blocks. Pass a direction.

```java
// Ground quad with u = +X and v = +Z
float len = Mth.sqrt((float) (look.x * look.x + look.z * look.z));
float aimU = len < 1e-3f ? 1f : (float) look.x / len, aimV = len < 1e-3f ? 0f : (float) look.z / len;

// Camera-facing quad with v growing downward
Vector3f left = camera.getLeftVector(), up = camera.getUpVector();
float aimU = -(float) (look.x * left.x() + look.y * left.y() + look.z * left.z());
float aimV = -(float) (look.x * up.x() + look.y * up.y() + look.z * up.z());
```

When a shot flies straight at or away from the camera, `aimU` and `aimV` are both near 0. Below a
length of 0.2 use a direction from the seed instead: `cos(a), sin(a)` with `a = (seed & 1023) / 163f`.
Never send (0, 0): the example shaders normalise it.

## Uneven time

- Send whole ticks. The shapes change on ticks, the quad's position may use the partial tick.
- **Size:** a small table is better than a curve. `float grow[6] = float[6](7.0, 12.0, 16.0, 18.0, 19.0, 20.0);`
  Fast first, then almost still. Change one entry by hand until the hit feels right.
- **Parts:** give each part a number and `asy_part_age(age, part, 2.0, seed)`. Core at 0, ring 0 to 1
  late, debris 0 to 2 late.
- **End:** directed erosion does the staggering for you. The side away from the aim goes first.
- **Flicker:** `asy_flicker` with hold 2, 3 and 5 for three parts. They almost never change together.
- Life: 6 to 14 ticks for hits. Vary it by a tick or two per cast with
  `floor(asy_pick(4, 10.0, 13.0, seed))`, in Java too, so the effect is not removed early.
