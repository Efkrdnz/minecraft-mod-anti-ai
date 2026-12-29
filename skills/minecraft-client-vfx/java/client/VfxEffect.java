package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * One running effect: one layer, one render type. A slam with a crack, dust and a core is
 * three of these under the same key.
 *
 * <p>Two clocks, never mixed: {@link #age} is whole ticks and picks the frame, the shape and
 * the piece count. The partial tick only moves the anchor between two ticks.
 */
public abstract class VfxEffect implements VfxBudget.Cost {
    private static final int WAIT_FOR_OWNER = 10;   // ticks the spawn packet may still be on its way

    protected final VfxStart start;
    protected final VfxLayer layer;
    private final RenderType type;
    private final RenderType fallback;
    private final int outro;

    protected int age;                              // negative while it waits for its start tick
    private int endAge;                             // Integer.MAX_VALUE = until stopped
    private Entity owner;
    private boolean ownerSeen;
    private int waited;
    private Vec3 anchor;                            // last known position, without partial tick
    private double distanceSq;

    /** For a vanilla render type. It works with and without a shader pack, so it needs no second one. */
    protected VfxEffect(VfxStart start, VfxLayer layer, RenderType type, int outro) {
        this(start, layer, type, type, outro);
    }

    /**
     * For a render type with your own core shader.
     *
     * @param fallback vanilla type with a drawn sheet, used while a shader pack is on
     * @param outro    ticks of closing frames, played when the effect is stopped or its life runs out
     */
    protected VfxEffect(VfxStart start, VfxLayer layer, RenderType type, RenderType fallback, int outro) {
        this.start = start;
        this.layer = layer;
        this.type = type;
        this.fallback = fallback;
        this.outro = outro;
        this.endAge = start.kind().life < 0 ? Integer.MAX_VALUE : start.kind().life;
        this.anchor = start.pos();
    }

    /**
     * Write quads, four corners each. Do not touch render state and do not end the batch.
     * With an own shader, look at {@code frame.shaders()}: the fallback sheet needs its own UVs.
     */
    protected abstract void emit(VfxFrame frame, Vec3 at, VertexConsumer out, int lod);

    /** Distance from the anchor to the farthest corner, in blocks. Too small and it vanishes at the screen edge. */
    protected abstract double radius();

    /** Light, sounds, extra particles. Once per tick, so nothing here depends on the frame rate. */
    protected void onTick(ClientLevel level) {
    }

    /** Things on the viewer's own body sit inside the camera. Return true only if it stays out of the eyes. */
    protected boolean shownToOwnEyes() {
        return false;
    }

    /** 0 when the closing frames begin (and before that), then up in one step per tick, just under 1 on the last. */
    protected final float outroProgress() {
        int left = endAge - age;
        return outro == 0 || left > outro ? 0 : 1 - left / (float) outro;
    }

    // ---- called by VfxManager ----

    /** Asked every frame, so an effect that is already running survives a pack being switched on or off. */
    final RenderType type(boolean shaders) {
        return shaders ? type : fallback;
    }

    final void begin(int startAge) {
        age = startAge;
    }

    /** @return false when the effect is over */
    final boolean tick(ClientLevel level, Vec3 camera) {
        if (start.ownerId() >= 0 && !followOwner(level)) return false;
        distanceSq = anchor.distanceToSqr(camera);
        if (++age >= endAge) return false;
        if (age >= 0) onTick(level);
        return true;
    }

    private boolean followOwner(ClientLevel level) {
        if (owner == null || owner.isRemoved()) {
            owner = level.getEntity(start.ownerId());
        }
        if (owner != null) {
            ownerSeen = true;
            anchor = onOwner(owner.position());
            return true;
        }
        if (ownerSeen) {
            fadeOut();                              // died or left: close where it was last
            return true;
        }
        return ++waited <= WAIT_FOR_OWNER;          // never arrived: nothing to follow
    }

    final void fadeOut() {
        if (age < 0) endAge = age;                  // not begun yet: just leave
        else endAge = Math.min(endAge, age + outro + 1);
    }

    final boolean visible(VfxFrame f) {
        if (age < 0) return false;
        if (start.ownerId() < 0) return true;
        if (!ownerSeen) return false;
        if (owner == null) return true;             // closing frames after the owner is gone
        if (owner == f.viewer() && f.firstPerson() && !shownToOwnEyes()) return false;
        return !owner.isInvisible() || owner == f.viewer();   // do not give away an invisible player
    }

    /** The only place where the partial tick is used. */
    final Vec3 position(float partialTick) {
        if (owner == null) return anchor;
        return onOwner(owner.getPosition(partialTick));
    }

    private Vec3 onOwner(Vec3 feet) {
        return feet.add(0, owner.getBbHeight() * start.kind().height, 0);
    }

    final int key() {
        return start.key();
    }

    @Override
    public int priority() {
        boolean own = owner != null && owner == Minecraft.getInstance().player;
        return own ? Math.max(2, start.kind().priority) : start.kind().priority;
    }

    @Override
    public double distanceSq() {
        return distanceSq;
    }
}
