# Recipes

The Java is in `java/mc-1.21.1/` (NeoForge and Fabric with Mojang mappings), the same names in `java/mc-1.20.1/`, and what both
versions share in `java/client/`. All entity and item shaders use `DefaultVertexFormat.NEW_ENTITY`. Vertex colour:
`FxColor.pack(seed, progress, extra)`. Uniforms are only the game's own (matrices, fog, lights, `ColorModulator`, `GameTime`).

Where progress comes from: the client. Read something vanilla already syncs (`deathTime`, `hurtTime`, `getPercentFrozen`,
`isOnFire`), your own synced data, or a client-side effect started by a packet (`minecraft-client-vfx` (its `manager.md`)). Always through
`FxColor.stepped(ageTicks, life, hold)`.

## 1. Dissolve on death or teleport: `entity_dissolve`

20 ticks, step 2. Palettes (extra): 0 ember, 1 soul, 2 ash (no glow, for undead or stone). Preview: `preview/models.png`.

**Your own mob, vanilla model.** The body must not be drawn normally meanwhile, and layers still run when the render type is null:

```java
public class WispRenderer extends MobRenderer<Wisp, WispModel> {
private static float gone(Wisp e) { return FxColor.stepped(e.deathTime, 20, 2); }

public WispRenderer(EntityRendererProvider.Context c) {
    super(c, new WispModel(c.bakeLayer(WispModel.LAYER)), 0.4F);
    addLayer(new DissolveLayer<>(this, WispRenderer::gone, 0));
}
@Override protected RenderType getRenderType(Wisp e, boolean visible, boolean ghost, boolean glowing) {
    return gone(e) > 0.0F ? null : super.getRenderType(e, visible, ghost, glowing);
}
@Override protected float getFlipDegrees(Wisp e) { return 0.0F; }     // fall apart standing, do not tip over
@Override public ResourceLocation getTextureLocation(Wisp e) { return TEXTURE; }
}
```

- Vanilla removes a mob 20 ticks after death and adds poof particles then. Override `tickDeath` in the entity to skip the
  poof or to run longer; the two do not look good together.
- Eye and armor layers must check the same progress and stop. A dissolve with a floating hat is the usual bug.
- Seed per limb comes from `FxParts`. For a start at the feet, change `FxParts` so that each part gets
  its own progress: legs 0 ticks late, body 3, arms 5, head 7.

**GeckoLib.** Extend `GeoDissolvingRenderer` and implement `dissolve(entity)`. It swaps the render type and the colour of the base
pass and gives each bone its own seed. Override `getDeathMaxRotation` to return 0. Leave out `AutoGlowingGeoLayer` while
dissolving: it uses the same render colour, which is data now.

**A mob you do not own, or a player.** `DissolveOthers.init(progress)` with `FxBufferSource`. Everything the entity draws dissolves,
armor and held item too. Dyes and sheep colours are lost during it on the shader path. Needs the access lines from
`references/model-hookup.md`.

**Teleport.** Run it 0 to 1 over 8 ticks at the old place and 1 to 0 over 8 ticks at the new one, same seed. At the old place the real
entity is already gone: keep a client-side copy of the pose, or accept the arriving half only.

**Shader pack path.** The dragon's two passes with `NAME_dissolve.png`. Same clumps, no hot edge. If you do not need the
edge or a seed per mob, use only this path and no custom shader at all.

## 2. Hit flash: `entity_flash`

4 ticks. `new OvertakeLayer<>(this, Fx.FLASH, 0, e -> e.hurtTime <= 6 ? -1.0F : (10 - e.hurtTime) / 4.0F)`. A negative number means off,
because 0 is the first and brightest frame. `hurtTime` starts at 10 (verify if another mod changes it).

- Palettes: 0 bone, 1 hot, 2 cold. Pick by what hit it, not by the mob.
- Turn the red overlay off for these ticks or they fight: in your own renderer pass `OverlayTexture.NO_OVERLAY`. On foreign mobs the red
  shows again after the clumps break off, which is fine.
- Fallback: vanilla white overlay, two steps. Not worth more.
- Do not flash for damage over time. Once per real hit.

## 3. Frost: `entity_frost`

`extra` = amount of snow 0..255 (200 looks like settled snow, 0 like glass ice). Hold progress at 0.45 to 0.7.
`layers` in the loader classes is an example on the vanilla zombie, driven by `getPercentFrozen()`, 12 steps. It is not switched on.
With a shader pack a layer needs its baked pictures; without them `FxBaked.exists` skips the pass.

- `worldUp` needs world axes. The shared vertex shader gets them right in both versions.
- Add nothing blue around the mob. Two snowflake particles a second and slower animation do the rest.
- Fallback: `NAME_frost_1..4.png` on `entityCutoutNoCull`. No snow on top there, because a texture does not know what is up.

## 4. Burn: `entity_burn`

`extra` = 0 fire, 1 soul fire. Grow over 40 ticks, then leave at the reached value. Combine with a dissolve palette 2 for "burnt to ash".
Embers use `GameTime`, so they keep living while the char stands still. Fallback: `NAME_burn_1..4.png` plus
`NAME_burn_glow_1..4.png` on `RenderType.eyes`. Vanilla draws fire sprites around burning mobs; hide them (`displayFireAnimation`
returns false on your own entity) if the char should be read.

## 5. Possessed or shadow: `entity_shadow`

Palettes 0 ink, 1 blood, 2 bog. Progress 1.0 for "is a shadow", 0.3 to 0.8 while it is being taken. Lit by the world with a floor
of 0.35, so it stays visible at night but never glows.

- Eyes: a drawn texture with 2 to 6 hot texels on `RenderType.eyes`. One warm accent against the cold body. Draw the two eyes
  slightly different.
- A shadow of the player: use the player's own skin texture. The tones come from the skin, so it is recognisably them.
- Fallback: `NAME_shadow_1..4.png`, wisps frozen.

## 6. Item shine instead of the purple glint: `item_glint`

`packItem(palette, seed, 0, spriteSize)`. Palettes 0 gilt, 1 frost, 2 moss. One sweep is 45 frames of 2 ticks.

- It must know where in the sprite a texel is, and atlas UVs do not say that. `SpriteQuads` writes the position into `UV1` in 1/16 texels.
- Works with a 32x32 sprite too: the band speed scales, its width does not.
- Tinted items: the tint is lost, because the colour is data. Bake the tint into the sprite or keep the vanilla glint.
- Armor: use the same idea with `FxRenderTypes.armor` and the armor texture; there the position is simply the texel on the armor sheet.
- Fallback: `NAME_glint.png`, a strip of 22 frames.

## 7. Charged weapon: `item_charge`

16 steps from hilt (bottom left) to tip (top right), as vanilla handheld sprites are drawn. Palettes 0 forge, 1 storm, 2 venom.

- `FxItemRenderer` reads the charge from the local player's use time. The stack does not know who holds it, so for other
  players store the charge in a synced component (1.21.1) or NBT (1.20.1), in steps, not every tick.
- The darkest tone keeps world light, the other three are full-bright. That keeps the outline.
- Change the sound pitch at 4, 8, 12 and 16 sixteenths. The eye alone does not count steps.
- Fallback: `NAME_charge.png`, a strip of 17 frames, full-bright.

## 8. Active block surface: `block_veins`

A 16x16 mask per face. Draw it as letters, `a` lights first (`scripts/art/vein_mask.grid`), then
`python scripts/mask_from_letters.py in.grid out.png` and `python scripts/bake_entity_sheets.py block out.png`.

```java
public class AltarRenderer extends VeinBlockRenderer<AltarBlockEntity> {
    public AltarRenderer(BlockEntityRendererProvider.Context c) { super(id("textures/block/altar_veins.png"), 0); }
    @Override protected float fill(AltarBlockEntity b) { return b.charge() / 16.0F; }
    @Override protected Direction[] faces(AltarBlockEntity b) { Direction f = b.getBlockState().getValue(FACING); return new Direction[] {f, Direction.UP}; }
}
```

- The base block texture should already have dark grooves where the mask is, so the machine makes sense when it is off.
- The light value handed to a block entity renderer is measured inside the block, which is black for a full cube. Ask the neighbour.
- A quad per face costs a block entity renderer per block. For ores or walls by the hundred use an animated texture.
- Two faces, not six. A different mask per face if you can.
- Fallback: `NAME_strip.png`, 6 filling frames and 20 pulse frames.

## 9. Icon cooldown and charge: `gui_cooldown`

`AbilityIcon.draw(gui, ICON, x, y, 16, slot * 37, ready, AbilityIcon.UPWARD)`. `ready` 0..1; round it to 1/18 for a 16 texel icon so
rows arrive whole. `CLOCKWISE` for a sweep that starts a little before twelve.

- The icon must be its own png. On a GUI atlas sprite `textureSize` is the size of the atlas.
- Draw it at 1x of the GUI scale. At 1.5x texels become uneven and no shader fixes that.
- Works with shader packs on, because the HUD is drawn after them. The `blit` path is for the case that the shader failed to load.
- When it is ready: two drawn frames of a corner sparkle and a click sound. No pulsing.
- Charge meter: same shader with an icon of the full state.

## First person

The bare arm in first person is drawn alone, without the player's layers, so frost or burn does not show on it. Cancel and redraw it
in `RenderArmEvent` (Forge, NeoForge) or put a drawn edge on the screen (`references/screen.md`). The held item is covered by `FxItemRenderer`.

## Mixing

One cover effect at a time per mob. Priority: dissolve, flash, burn, frost, shadow. Three passes on one mob look like noise and
draw it four times.
