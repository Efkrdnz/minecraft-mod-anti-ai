package com.example.examplemod.ability;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

/**
 * Client, render thread. What an ability does to the finished picture: the held picture with a dark and a light page, streaks, split colours, a ring that bends,
 * a darker surrounding and speed lines. The same way as in the skill minecraft-impact-frame, and able to run beside it.
 */
public final class AbilityScreen {
    /** After the last solid blocks, after the entities, after the level but before the hand, right after the hand. */
    public static final int WORLD = 0, BODY = 1, LEVEL = 2, HAND = 3;
    static final String PAGES = "ability_pages", BLOW = "ability_blow";

    /** One frame's wish. Everything is off at 0. Lengths in big pixels, 240 of them on the height of the screen. */
    static final class Shot {
        int page;                                                        // 0 none, 1 dark, 2 light
        boolean freeze;
        double blur, split, radius, push, ringWidth = 36, dim, rush;
        double open = 40, clear = 36, lines = 1, zoom = 1;               // open: no darkness so close to the place. clear: no lines
        int ink = 0x0D0A14, paper = 0xEDE6D1, accent = 0xF28C1F, line = 0xFFFFFF, seed;
        Vec3 at = Vec3.ZERO, way = new Vec3(1, 0, 0);
    }

    private static final TextureTarget[] DEPTH = new TextureTarget[4];
    private static final Matrix4f VIEW_PROJ = new Matrix4f();
    private static Vec3 cameraPos = Vec3.ZERO;
    private static TextureTarget scene, held;
    private static boolean holding;
    private static int seen;                                             // bits of the depth copies that this frame has
    private static float[] center = {0.5f, 0.5f}, way = {1, 0};
    private static long lastPages = Long.MIN_VALUE / 2;

    private AbilityScreen() {
    }

    /** May a pair of pages begin now? At most one pair a second, and none for who turned lightning flashes off. Ask once per release. */
    static boolean pages(int gap) {
        long now = Minecraft.getInstance().level.getGameTime();
        if (Minecraft.getInstance().options.hideLightningFlash().get() || now >= lastPages && now - lastPages < Math.max(20, gap)) return false;
        lastPages = now;
        return true;
    }

    // ---------------------------------------------------------------- called by the loader's files

    /** After the level, every frame: which way the camera looks. view = rotation only. */
    public static void matrices(Matrix4f view, Matrix4f projection, Camera camera) {
        VIEW_PROJ.set(projection).mul(view);
        cameraPos = camera.getPosition();
    }

    /** From the level's render stages. */
    public static void stage(int which) {
        if (pageWanted()) depth(which);
    }

    static boolean pageWanted() {
        Shot s = wanted();
        return s != null && s.page > 0;
    }

    /** The newest cast that wants something. */
    private static Shot wanted() {
        Shot found = null;
        for (AbilityView<?> v : AbilityClock.running()) {
            Shot s = v.shot();
            if (s != null && (found == null || s.page > 0 || found.page == 0)) found = s;
        }
        return found;
    }

    /** After the hand, before the HUD. */
    public static void render() {
        Shot s = wanted();
        if (s == null || !s.freeze) holding = false;
        if (s == null) return;
        float bend = Minecraft.getInstance().options.screenEffectScale().get().floatValue();
        boolean blow = s.dim > 0 || s.rush > 0 || bend > 0 && (s.blur > 0 || s.split > 0 || s.push > 0);
        if (!s.freeze && s.page == 0 && !blow) return;
        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        if (!holding) aim(s.at, s.way, main);
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableBlend();
        if (s.freeze) {
            held = fit(held, main);
            if (!holding) {
                if (s.page > 0) noHand();
                blit(main, held);
                holding = true;
            } else {
                blit(held, main);
            }
        } else if (s.page > 0) {
            noHand();
        }
        if (s.page > 0) page(main, s);
        if (blow) blow(main, s, bend);
        if (!s.freeze) seen = 0;
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.defaultBlendFunc();
        main.bindWrite(true);
    }

    // ----------------------------------------------------------------

    static void depth(int which) {
        if (holding) return;
        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        DEPTH[which] = fit(DEPTH[which], main);
        if (main.isStencilEnabled() && !DEPTH[which].isStencilEnabled()) DEPTH[which].enableStencil();     // the formats must be the same
        DEPTH[which].copyDepthFrom(main);
        main.bindWrite(true);
        seen |= 1 << which;
    }

    /** No hand was drawn in this frame, as in F5: the depth is empty now, and that is just right. */
    private static void noHand() {
        if ((seen & 1 << HAND) == 0) depth(HAND);
    }

    private static void page(RenderTarget main, Shot set) {
        ShaderInstance s = AbilityDraw.shader(PAGES);
        if (s == null) return;
        boolean light = set.page == 2, masks = seen == 15 && !AbilityDraw.packActive();
        String[] names = {"WorldDepth", "BodyDepth", "LevelDepth", "HandDepth"};
        scene = fit(scene, main);
        blit(main, scene);
        for (int i = 0; i < 4; i++) s.setSampler(names[i], masks ? DEPTH[i].getDepthTextureId() : scene.getColorTextureId());
        s.safeGetUniform("Masks").set(masks ? 1F : 0F);
        s.safeGetUniform("Light").set(light ? 1F : 0F);
        s.safeGetUniform("Zoom").set(light ? (float) set.zoom : 1F);
        s.safeGetUniform("Clear").set((float) (light ? set.clear * 0.7 : set.clear));
        s.safeGetUniform("Lines").set((float) set.lines);
        color(s, "Ink", set.ink);
        color(s, "Paper", set.paper);
        color(s, "Accent", set.accent);
        common(s, light ? set.seed + 5 : set.seed);
        AbilityVersion.screenQuad();
    }

    private static void blow(RenderTarget main, Shot set, float bend) {
        ShaderInstance s = AbilityDraw.shader(BLOW);
        if (s == null) return;
        scene = fit(scene, main);
        blit(main, scene);
        s.safeGetUniform("Blur").set((float) set.blur * bend);
        s.safeGetUniform("Split").set((float) set.split * bend);
        s.safeGetUniform("Radius").set((float) set.radius);
        s.safeGetUniform("Width").set((float) set.ringWidth);
        s.safeGetUniform("Push").set((float) set.push * bend);
        s.safeGetUniform("Dim").set((float) set.dim);
        s.safeGetUniform("Open").set((float) set.open);
        s.safeGetUniform("Rush").set((float) set.rush);
        color(s, "Line", set.line);
        common(s, set.seed);
        AbilityVersion.screenQuad();
    }

    private static void common(ShaderInstance s, int seed) {
        s.setSampler("SceneSampler", scene.getColorTextureId());
        s.safeGetUniform("PixelSize").set((float) Math.max(2, Minecraft.getInstance().getMainRenderTarget().height / 240));
        s.safeGetUniform("Center").set(center[0], center[1]);
        s.safeGetUniform("Way").set(way[0], way[1]);
        s.safeGetUniform("Seed").set((float) (seed & 0xFFFF));
        RenderSystem.setShader(() -> s);
    }

    private static void color(ShaderInstance s, String name, int rgb) {
        s.safeGetUniform(name).set((rgb >> 16 & 255) / 255F, (rgb >> 8 & 255) / 255F, (rgb & 255) / 255F);
    }

    /** Where it happens on the screen and which way the force goes there. */
    private static void aim(Vec3 at, Vec3 dir, RenderTarget main) {
        float[] a = project(at), b = project(at.add(dir.scale(0.6)));
        center = a != null ? new float[]{Math.max(-0.2f, Math.min(1.2f, a[0])), Math.max(-0.2f, Math.min(1.2f, a[1]))} : new float[]{0.5f, 0.5f};
        if (a == null || b == null) return;
        float x = (b[0] - a[0]) * main.width, y = (b[1] - a[1]) * main.height, l = (float) Math.sqrt(x * x + y * y);
        way = l > 1 ? new float[]{x / l, y / l} : new float[]{1, 0};
    }

    /** World to 0..1 on the screen. Null behind the camera. */
    private static float[] project(Vec3 world) {
        Vec3 p = world.subtract(cameraPos);
        Vector4f v = VIEW_PROJ.transform(new Vector4f((float) p.x, (float) p.y, (float) p.z, 1));
        return v.w <= 0.05F ? null : new float[]{v.x / v.w * 0.5F + 0.5F, v.y / v.w * 0.5F + 0.5F};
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
}
