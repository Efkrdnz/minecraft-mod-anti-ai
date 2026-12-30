package com.example.examplemod.vfx;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

/**
 * The screen passes of a heavy hit: the held picture, the high-contrast pages, and the pass that bends, streaks and splits.
 * Render thread only. The depth of the scene is copied in the frame of the hit, so that the page knows what is a body, what is
 * a slash and what is ground. When to call what: references/screen-heavy-hit.md. The clock is HeavyClock in minecraft-game-feel.
 */
public final class HeavyScreen {
    /** Call {@link #depth} with these: after the last solid blocks, after the entities, after the level but before the hand. */
    public static final int WORLD = 0, BODY = 1, LEVEL = 2, HAND = 3;

    /** What the pass shall do now. All sizes in big pixels, 0 = off. */
    public record Blow(float blur, float split, float radius, float width, float push) {
        boolean nothing() {
            return blur <= 0 && split <= 0 && push <= 0;
        }
    }

    private static final TextureTarget[] DEPTH = new TextureTarget[4];
    private static TextureTarget scene, held;
    private static boolean holding;
    private static int seen;                                             // bits of the depth copies that this frame has
    private static float[] center = {0.5f, 0.5f}, way = {1, 0};

    private HeavyScreen() {
    }

    /** A new hit: whatever was held is old. */
    public static void reset() {
        holding = false;
        seen = 0;
    }

    /** From the level's render stages, only while a page is up and not yet held. */
    public static void depth(int which) {
        if (holding) return;
        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        DEPTH[which] = fit(DEPTH[which], main);
        // Forge and NeoForge only: a depth copy needs equal formats. Delete this line on Fabric.
        if (main.isStencilEnabled() && !DEPTH[which].isStencilEnabled()) DEPTH[which].enableStencil();
        DEPTH[which].copyDepthFrom(main);
        main.bindWrite(true);
        seen |= 1 << which;
    }

    /**
     * After the hand, before the HUD.
     *
     * @param hold  freeze frame: keep the first picture and show it again
     * @param page  0 none, 1 dark, 2 light
     * @param at    the hit, in the world
     * @param dir   the way of the blade
     */
    public static void render(boolean hold, int page, Vec3 at, Vec3 dir, int seed, boolean red, Blow blow) {
        if (!hold) holding = false;
        if (!hold && page == 0 && blow.nothing()) {
            seen = 0;
            return;
        }
        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        if (!holding) aim(at, dir, main);
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableBlend();
        if (hold) {
            held = fit(held, main);
            if (!holding) {
                if (page > 0) hand();
                blit(main, held);
                holding = true;
            } else {
                blit(held, main);
            }
        } else if (page > 0) {
            hand();
        }
        if (page > 0) page(main, page == 2, seed, red);
        if (!blow.nothing()) blow(main, blow, seed);
        if (!hold) seen = 0;
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.defaultBlendFunc();
        main.bindWrite(true);
    }

    /** No hand was drawn in this frame, as in F5: the depth is empty now, and that is just right. */
    private static void hand() {
        if ((seen & 1 << HAND) == 0) depth(HAND);
    }

    private static void page(RenderTarget main, boolean light, int seed, boolean red) {
        ShaderInstance s = VfxShaders.get("screen_contrast");
        if (s == null) return;
        boolean masks = seen == 15 && !ShaderPacks.active();
        String[] names = {"WorldDepth", "BodyDepth", "LevelDepth", "HandDepth"};
        scene = fit(scene, main);
        blit(main, scene);
        for (int i = 0; i < 4; i++) s.setSampler(names[i], masks ? DEPTH[i].getDepthTextureId() : scene.getColorTextureId());
        s.safeGetUniform("Masks").set(masks ? 1F : 0F);
        s.safeGetUniform("Light").set(light ? 1F : 0F);
        s.safeGetUniform("Zoom").set(light ? 1.07F : 1F);
        s.safeGetUniform("Clear").set(light ? 26F : 38F);
        if (red) s.safeGetUniform("Accent").set(0.86F, 0.13F, 0.12F);
        else s.safeGetUniform("Accent").set(0.95F, 0.55F, 0.12F);
        common(s, light ? seed + 5 : seed);
        ScreenQuad.draw(DefaultVertexFormat.POSITION, null, Vec3.ZERO);
    }

    private static void blow(RenderTarget main, Blow b, int seed) {
        ShaderInstance s = VfxShaders.get("screen_blow");
        if (s == null) return;
        scene = fit(scene, main);
        blit(main, scene);
        s.safeGetUniform("Blur").set(b.blur);
        s.safeGetUniform("Split").set(b.split);
        s.safeGetUniform("Radius").set(b.radius);
        s.safeGetUniform("Width").set(b.width);
        s.safeGetUniform("Push").set(b.push);
        common(s, seed);
        ScreenQuad.draw(DefaultVertexFormat.POSITION, null, Vec3.ZERO);
    }

    private static void common(ShaderInstance s, int seed) {
        s.setSampler("SceneSampler", scene.getColorTextureId());
        s.safeGetUniform("PixelSize").set(ScreenFx.bigPixel());
        s.safeGetUniform("Center").set(center[0], center[1]);
        s.safeGetUniform("Way").set(way[0], way[1]);
        s.safeGetUniform("Seed").set((float) (seed & 0xFFFF));
        RenderSystem.setShader(() -> s);
    }

    /** Where the hit is on the screen and which way the blade goes there. */
    private static void aim(Vec3 at, Vec3 dir, RenderTarget main) {
        float[] a = ScreenFx.project(at), b = ScreenFx.project(at.add(dir.scale(0.6)));
        center = a != null ? a : new float[]{0.5f, 0.5f};
        if (a == null || b == null) return;
        float x = (b[0] - a[0]) * main.width, y = (b[1] - a[1]) * main.height, l = (float) Math.sqrt(x * x + y * y);
        way = l > 1 ? new float[]{x / l, y / l} : new float[]{1, 0};
    }

    private static TextureTarget fit(TextureTarget t, RenderTarget main) {
        if (t == null) return new TextureTarget(main.width, main.height, true, Minecraft.ON_OSX);
        if (t.width != main.width || t.height != main.height) t.resize(main.width, main.height, Minecraft.ON_OSX);
        return t;
    }

    private static void blit(RenderTarget from, RenderTarget to) {
        GlStateManager._glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, from.frameBufferId);
        GlStateManager._glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, to.frameBufferId);
        GlStateManager._glBlitFrameBuffer(0, 0, from.width, from.height, 0, 0, to.width, to.height, GL11.GL_COLOR_BUFFER_BIT, GL11.GL_NEAREST);
        Minecraft.getInstance().getMainRenderTarget().bindWrite(true);
    }

    /** With ScreenFx.close(). */
    public static void close() {
        reset();
        for (int i = 0; i < DEPTH.length; i++) {
            if (DEPTH[i] != null) DEPTH[i].destroyBuffers();
            DEPTH[i] = null;
        }
        if (scene != null) scene.destroyBuffers();
        if (held != null) held.destroyBuffers();
        scene = held = null;
    }
}
