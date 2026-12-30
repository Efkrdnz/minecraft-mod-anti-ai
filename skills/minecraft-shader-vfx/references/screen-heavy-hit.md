# The screen side of a heavy hit

`screen_impact` is a short accent. For the one hit of a fight that has to land, it is too weak: three muted tones over a picture that
goes on moving. This is what replaced it in the test mod. Pictures from the running game: `preview/heavy_hit.png`.

Clock, camera, poses, sounds and the server's half: `../minecraft-game-feel/references/heavy-hit.md`. Take that first. The screen
alone does not make a hit heavy.

| Ticks after the contact | On the screen | Program |
|---|---|---|
| 0 to 1.5 | the picture stands. Dark page, light bodies | `screen_contrast`, `Light` 0 |
| 1.5 to 3 | the same picture, reversed, 7 percent closer to the hit | `screen_contrast`, `Light` 1, `Zoom` 1.07 |
| 3 to 9 | live again: streaks, red and blue apart, a broken ring that bends the view | `screen_blow` |

`java/client/HeavyScreen.java` runs all of it. Call it instead of `ScreenShaders.impactFrame`, not on top of it.

## Why these pages work

- **Two flat tones and one accent.** Ink `#0D0A14`, paper `#EDE6D1`, and the colour of the slash. The accent goes on the slash and
  nowhere else: `#F28C1F` for gold, `#DB211F` for the claw. A second accent makes a poster of it.
- **The picture under them stands still.** A page over a moving picture reads as a filter.
- **Bodies are cut out with masks, not by brightness.** With a cut by brightness the player melts into the background as soon as the
  camera is outside. The masks come from depth copies, see below.
- **Few lines.** A line at every texel edge turns a pixel texture into a grid. On a flat page a line needs a real step of brightness:
  0.21 worked, 0.13 did not. Or take it from the depth, where one body stands in front of another.
- **The wedges keep off the bodies.** Two big pixels of page colour around every body, no wedge closer to the hit than `Clear`.
  More and longer wedges along the way of the blade, or it is a sunburst.

## Masks from depth

Copy the depth in the frame of the hit, and only while a page is up:

| Copy | When | Forge 1.20.1, NeoForge 1.21.1 | Fabric 1.21.1 (not run) |
|---|---|---|---|
| `WORLD` | blocks are drawn, entities are not | stage `AFTER_CUTOUT_BLOCKS` | `WorldRenderEvents.BEFORE_ENTITIES` |
| `BODY` | after the entities, before your effects | stage `AFTER_ENTITIES` | `WorldRenderEvents.AFTER_ENTITIES` |
| `LEVEL` | the level is finished | stage `AFTER_LEVEL` | `WorldRenderEvents.END` |
| `HAND` | right after the hand | see below | the mixin that calls `ScreenFx.renderScreen()`, first line |

Nearer in `LEVEL` than in `BODY`: an effect. Nearer in `BODY` than in `WORLD`: a body. Anything in `HAND`: the hand. The rest is page.
Block entities, water and particles count as effects, because they come after the entities.

**The hand is the trap.** The game clears the depth before the hand and once more before the HUD. In `RenderGuiEvent.Pre` it is
empty, and the hand is missing from the page. If you draw the held item yourself in `RenderHandEvent`, which a heavy hit
needs for its pose anyway, end the batch there and copy:

```java
if (HeavyClock.page() > 0 && buffers instanceof MultiBufferSource.BufferSource now) {
    now.endBatch();
    HeavyScreen.depth(HeavyScreen.HAND);
}
```

If the game draws the hand, add a mixin at `RETURN` of `ItemInHandRenderer.renderHandsWithItems` that calls
`HeavyScreen.depth(HeavyScreen.HAND)`. By reading only, this way was not run.

With a shader pack the copies mean nothing. `HeavyScreen` then falls back to brightness (`Masks` 0). It is worse, but still a page.

## Hooks

```java
// RenderLevelStageEvent, registered before the listeners that draw your effects
if (HeavyClock.page() > 0) {
    if (e.getStage() == Stage.AFTER_CUTOUT_BLOCKS) HeavyScreen.depth(HeavyScreen.WORLD);
    else if (e.getStage() == Stage.AFTER_ENTITIES) HeavyScreen.depth(HeavyScreen.BODY);
    else if (e.getStage() == Stage.AFTER_LEVEL) HeavyScreen.depth(HeavyScreen.LEVEL);
}

// RenderGuiEvent.Pre, priority LOW: after ScreenFx.renderScreen()
HeavyClock.Blow b = HeavyClock.own();
if (b != null && b.landed()) {
    float[] f = HeavyClock.screen(ScreenFx.distortion());
    HeavyScreen.render(HeavyClock.frozen(), HeavyClock.page(), b.at, b.way, b.seed, red,
            new HeavyScreen.Blow(f[0], f[1], f[2], f[3], f[4]));
}

// client setup: one limit for every flash of the mod
HeavyClock.mayFlash = ScreenFx::mayFlash;
```

`red` is your choice of accent. `HeavyScreen.close()` goes beside `ScreenFx.close()`. `ScreenFx.renderWorld` has to run every frame, as it
does in `VfxShaderEvents`: it keeps the matrices that turn the place of the hit into a place on the screen.

## The pass after the pages: `screen_blow`

One pass, one scene copy. Sizes in big pixels, one value per tick, the first tick is the strongest:

| Uniform | Per tick |
|---|---|
| `Blur`, length of a streak at the edge of the screen | 38, 34, 24, 15, 8, 3 |
| `Split`, red and blue apart along the blade's way | 10, 8, 6, 5, 3, 2, 1 |
| `Radius` of the ring | 16, 52, 84, 112, 134, 150, 162 |
| `Push` of the ring, `Width` 36 | 17, 17, 14, 11, 8, 5, 3 |

Multiply blur, split and push by the Distortion Effects slider.

**This is the one place in this skill with blur and colour split**, and only because they are drawn in big pixels, each of 47 uneven
wedges has its own length, and the whole thing is gone after 7 ticks. On a normal hit, or held for longer, they are the usual
AI look. Never start them under the pages: nobody sees them there, and the first live tick is then a weak one.

## Limits

- One hit in many. In the test mod: crit, claw and the last swing of a combo.
- The pages are one flash of the whole screen. `ScreenFx.mayFlash()` allows one per second and none with Hide Lightning Flashes. Without them
  the plain picture stands for the same 3 ticks, so the timing stays.
- Only on the attacker's own screen.
- At night lower `Paper` below 0.5, as for `screen_impact`. The film was made at noon.

**Seen in the game:** both loaders, first person, from outside and from the side, on a software renderer, one player, flat ground. Not
tried: shader pack, Fabric, a real graphics card, night, a second player.
