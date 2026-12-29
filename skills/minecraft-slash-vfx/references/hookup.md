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

- `VfxShaders`: only the two lines above in the static block. A listed program with no file is an error in the log at every start.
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

- **Weapon, right click**: in the item's `use`, on the server only, after the cooldown check.
- **Weapon, left click**: see below.
- **Mob**: from the attack goal, on the tick where the animation's arm moves. `SlashAttack.swing(this, SlashLook.CLAW, damage)`.
- **MCreator**: a procedure with a custom code block, server side: `if (entity instanceof LivingEntity e) SlashAttack.swing(e, SlashLook.LEVEL, 7f);`.
  Keep the classes in a package of your own, outside the generated one.

### Left click as the slash

Forge 1.20.1 and NeoForge 1.21.1, in the item class. The server hears of every arm swing, so no packet is needed:

```java
    private static final int GAP = 10;                                      // ticks between two swings
    private static final Map<UUID, Long> LAST = new HashMap<>();            // server thread only

    @Override
    public boolean onEntitySwing(ItemStack stack, LivingEntity entity) {    // NeoForge: a third argument, InteractionHand hand
        if (entity instanceof Player player && !player.level().isClientSide && player.getMainHandItem() == stack) {
            long now = player.level().getGameTime();
            Long last = LAST.get(player.getUUID());
            if (last == null || now < last || now - last >= GAP) {
                LAST.put(player.getUUID(), now);
                SlashAttack.swing(player, SlashLook.LEVEL, 7.0f);
            }
        }
        return false;                                                       // false: the arm still moves
    }

    @Override
    public boolean onLeftClickEntity(ItemStack stack, Player player, Entity target) {
        return true;                                                        // no vanilla hit: the slash has its own
    }
```

- **The gap is needed.** While the button is held on a block the arm swings again and again.
- **`use` must return `consume`, not `success` or `sidedSuccess`.** Success swings the arm, and that starts another slash.
- **Off hand**: the check above compares the main hand stack. Keep it, or a torch placed with the other hand cuts too.
- **Fabric 1.21.1** has neither method. Use `ClientPreAttackCallback.EVENT` on the client: with the weapon in the main hand and `clickCount > 0`,
  swing the arm, send your own packet and return true, which also stops the vanilla hit. The server checks the item and the gap again.
- Mining with the weapon still works on Forge and NeoForge. Return false from `canAttackBlock` if it should not.

### Slow motion and pauses

`ServerVfx` and `SlashAttack` count server ticks. If a mod slows only the client's effects, the hits and the impact line keep normal time and
come too early for the picture: slow the server as well (1.21.1: `/tick rate`), or do not slow this effect.

## Check list for the first run in the game

1. The log has no shader error at start and after F3+T.
2. First person, day and night: the cut runs from right to left below the crosshair.
3. F5 behind and in front: the ring is round the body and follows while running.
4. Three mobs right, front, left: hurt in this order, one line on each. A miss shows no line.
5. Water and glass in front of the slash cover it.
6. A second client sees the same scratches.
7. A shader pack on and off during a swing: same place, same size, no magenta.
8. Ten players or mobs swinging at once: look at the frame time in F3.
