# Hook-up

All names are Mojang names, all classes sit in the package of `minecraft-client-vfx` (`com.example.examplemod.vfx`).

## Shared by all loaders

```java
// VfxShaders.java: in the static block
        ALL.put("slash_stroke", DefaultVertexFormat.NEW_ENTITY);
        ALL.put("slash_wind", DefaultVertexFormat.NEW_ENTITY);
```

```java
// VfxKind.java: add at the end of the list and raise the channel version. Life = SlashLook.life(), or a little more
    SLASH_LEVEL   (12, 48, 0.55f, false, false, 1),
    SLASH_BACKHAND(12, 48, 0.55f, false, false, 1),
    SLASH_RISING  (12, 48, 0.55f, false, false, 1),
    SLASH_CRIT    (12, 48, 0.55f, false, false, 1),
    SLASH_CLAW    (13, 48, 0.55f, false, false, 1),
    SLASH_RAKE    (11, 48, 0.55f, false, false, 1),
    SLASH_LINE     (5, 48, 0.00f, false, false, 1),
    SLASH_LINE_CLAW(5, 48, 0.00f, false, false, 1),
```

End the list with `;` as before.

```java
// VfxEffects.java: add to the switch
            case SLASH_LEVEL -> SlashEffect.create(s, SlashLook.LEVEL);
            case SLASH_BACKHAND -> SlashEffect.create(s, SlashLook.BACKHAND);
            case SLASH_RISING -> SlashEffect.create(s, SlashLook.RISING);
            case SLASH_CRIT -> SlashEffect.create(s, SlashLook.CRIT);
            case SLASH_CLAW -> SlashEffect.create(s, SlashLook.CLAW);
            case SLASH_RAKE -> SlashEffect.create(s, SlashLook.RAKE);
            case SLASH_LINE -> List.of(new SlashEffect.Impact(s, SlashLook.Ramp.IRON));
            case SLASH_LINE_CLAW -> List.of(new SlashEffect.Impact(s, SlashLook.Ramp.CLAW));
```

Shaders are registered by one call on the client: `VfxShaderEvents.init(modBus)` on Forge and NeoForge, `VfxShadersFabric.init()` on Fabric.
Without it the shaders never load.

**Only the slash, none of the other shaders?** From the Java of `minecraft-shader-vfx` take just `VfxShaders`, `VfxShaderSetup` and
`VfxShaderEvents` (Fabric: `VfxShadersFabric`), and cut them down:

- `VfxShaders`: only the two lines above in the static block. A listed program with no file stops the game at start.
- `VfxShaderSetup.addBatches()`: empty.
- `init`: delete every listener that names `ScreenFx`, and on Forge the `VIEW` field. Keep `addBatches()` and the shader registration.

`VfxKind` numbers go over the network. The channel version is `PROTOCOL` in `VfxNet` on Forge and the text in `event.registrar("1")` on NeoForge.
Fabric has none: server and client need the same build of the mod.

## Per loader

Next to the two calls of `ServerVfx` that are already there:

| Loader | File | End of the server tick | Server stopped |
|---|---|---|---|
| Forge 1.20.1 | `VfxServerEvents` | `SlashAttack.tick(event.getServer().overworld().getGameTime());` inside the `Phase.END` check | `SlashAttack.clear();` |
| NeoForge 1.21.1 | `VfxServerEvents` | the same, in `ServerTickEvent.Post` | `SlashAttack.clear();` |
| Fabric 1.21.1 | `VfxFabric` | `SlashAttack.tick(server.overworld().getGameTime());` in the `END_SERVER_TICK` listener | `SlashAttack.clear();` in `SERVER_STOPPED` |

| Version | Folder |
|---|---|
| 1.20.1 | `java/mc-1.20.1/SlashVertices.java` |
| 1.21.1 | `java/mc-1.21.1/SlashVertices.java` |

Later versions rewrite the shader and render type code: see the pipeline notes of `minecraft-shader-vfx`.

## Starting it

- **Weapon**: in the item's `use`, or from your own attack key packet, on the server only, after the cooldown check.
- **Replace the vanilla swing**: cancel or accept the normal hit as well, or targets are hit twice.
- **Mob**: from the attack goal, on the tick where the animation's arm moves. `SlashAttack.swing(this, SlashLook.CLAW, damage)`.
- **MCreator**: a procedure with a custom code block, server side: `if (entity instanceof LivingEntity e) SlashAttack.swing(e, SlashLook.LEVEL, 7f);`.
  Keep the classes in a package of your own, outside the generated one.

## Check list for the first run in the game

1. The log has no shader error at start and after F3+T.
2. First person, day and night: the cut runs from right to left below the crosshair.
3. F5 behind and in front: the ring is round the body and follows while running.
4. Three mobs right, front, left: hurt in this order, one line on each. A miss shows no line.
5. Water and glass in front of the slash cover it.
6. A second client sees the same scratches.
7. A shader pack on and off during a swing: same place, same size, no magenta.
8. Ten players or mobs swinging at once: look at the frame time in F3.
