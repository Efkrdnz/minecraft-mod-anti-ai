package com.example.examplemod.impact;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

/**
 * Client, render thread. The held picture, the two pages, and the pass that bends, streaks and splits. In the frame of the hit the
 * depth is copied four times, so that the page knows what is a body, a slash, the hand or the ground.
 */
public final class ImpactScreen {
    /** After the last solid blocks, after the entities, after the level but before the hand, right after the hand. */
    public static final int WORLD = 0, BODY = 1, LEVEL = 2, HAND = 3;
    /** The two programs in assets/.../shaders/core. */
    public static final String PAGES = "impact_pages", BLOW = "impact_blow";

    private static final Map<String, ShaderInstance> SHADERS = new HashMap<>();
    private static final TextureTarget[] DEPTH = new TextureTarget[4];
    private static final Matrix4f VIEW_PROJ = new Matrix4f();
    private static final MethodHandle PACK_IN_USE = findPacks();
    private static Vec3 cameraPos = Vec3.ZERO;
    private static TextureTarget scene, held;
    private static boolean holding;
    private static int seen;                                             // bits of the depth copies that this frame has
    private static float[] center = {0.5f, 0.5f}, way = {1, 0};

    private ImpactScreen() {
    }

    // ---------------------------------------------------------------- called by ImpactLoaderClient

    public static void loaded(String name, ShaderInstance shader) {
        SHADERS.put(name, shader);
    }

    /** One bad file must not close the game: the blow goes on without this pass. */
    public static void failed(String name, Exception ex) {
        SHADERS.remove(name);
        LogUtils.getLogger().error("Impact frame: shader {} did not load", name, ex);
    }

    /** After the level, every frame: which way the camera looks. view = rotation only. */
    public static void matrices(Matrix4f view, Matrix4f projection, Camera camera) {
        VIEW_PROJ.set(projection).mul(view);
        cameraPos = camera.getPosition();
    }

    /** From the level's render stages. */
    public static void stage(int which) {
        if (ImpactClock.page() > 0) depth(which);
    }

    /** After the hand, before the HUD. */
    public static void render() {
        ImpactClock.Blow b = ImpactClock.shown();
        if (b == null || !b.landed()) return;
        ImpactSettings s = b.s;
        int page = ImpactClock.page();
        boolean hold = ImpactClock.frozen();
        double w = ImpactClock.live(b);
        float bend = s.power * Minecraft.getInstance().options.screenEffectScale().get().floatValue();
        float blur = s.blur ? step(s.blurSteps, w) * bend : 0, split = s.colorSplit ? step(s.splitSteps, w) * bend : 0;
        float radius = s.shockwave ? step(s.ringRadius, w) : 0, push = s.shockwave ? step(s.ringPush, w) * bend : 0;
        boolean blow = blur > 0 || split > 0 || push > 0;
        if (!hold) holding = false;
        if (!hold && page == 0 && !blow) return;
        RenderTarget main = Minecraft.getInstance().getMainRenderTarget();
        if (!holding) aim(b.at, b.way, main);
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.disableBlend();
        if (hold) {
            held = fit(held, main);
            if (!holding) {
                if (page > 0) noHand();
                blit(main, held);
                holding = true;
            } else {
                blit(held, main);
            }
        } else if (page > 0) {
            noHand();
        }
        if (page > 0) page(main, page, b.seed, s);
        if (blow) blow(main, blur, split, radius, s.ringWidth, push, b.seed);
        if (!hold) seen = 0;
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
        RenderSystem.defaultBlendFunc();
        main.bindWrite(true);
    }

    // ----------------------------------------------------------------

    /** A new hit: whatever was held is old. */
    static void reset() {
        holding = false;
        seen = 0;
    }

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

    private static void page(RenderTarget main, int page, int seed, ImpactSettings set) {
        ShaderInstance s = SHADERS.get(PAGES);
        if (s == null) return;
        boolean light = page == 2, quiet = page == 3, masks = seen == 15 && !packActive();
        if (quiet && !masks) return;
        String[] names = {"WorldDepth", "BodyDepth", "LevelDepth", "HandDepth"};
        scene = fit(scene, main);
        blit(main, scene);
        for (int i = 0; i < 4; i++) s.setSampler(names[i], masks ? DEPTH[i].getDepthTextureId() : scene.getColorTextureId());
        s.safeGetUniform("Masks").set(masks ? 1F : 0F);
        s.safeGetUniform("Quiet").set(quiet ? 1F : 0F);
        s.safeGetUniform("Light").set(light ? 1F : 0F);
        s.safeGetUniform("Zoom").set(light ? set.zoomLight : 1F);
        s.safeGetUniform("Clear").set(light ? set.clearLight : set.clearDark);
        s.safeGetUniform("Lines").set(set.lines);
        color(s, "Ink", set.ink);
        color(s, "Paper", set.paper);
        color(s, "Accent", set.accent);
        common(s, light ? seed + 5 : seed);
        ImpactVersion.screenQuad();
    }

    private static void blow(RenderTarget main, float blur, float split, float radius, float width, float push, int seed) {
        ShaderInstance s = SHADERS.get(BLOW);
        if (s == null) return;
        scene = fit(scene, main);
        blit(main, scene);
        s.safeGetUniform("Blur").set(blur);
        s.safeGetUniform("Split").set(split);
        s.safeGetUniform("Radius").set(radius);
        s.safeGetUniform("Width").set(width);
        s.safeGetUniform("Push").set(push);
        common(s, seed);
        ImpactVersion.screenQuad();
    }

    private static void common(ShaderInstance s, int seed) {
        s.setSampler("SceneSampler", scene.getColorTextureId());
        // 240 lines on the screen, the grid of the automatic GUI scale
        s.safeGetUniform("PixelSize").set((float) Math.max(2, Minecraft.getInstance().getMainRenderTarget().height / 240));
        s.safeGetUniform("Center").set(center[0], center[1]);
        s.safeGetUniform("Way").set(way[0], way[1]);
        s.safeGetUniform("Seed").set((float) (seed & 0xFFFF));
        RenderSystem.setShader(() -> s);
    }

    private static void color(ShaderInstance s, String name, int rgb) {
        s.safeGetUniform(name).set((rgb >> 16 & 255) / 255F, (rgb >> 8 & 255) / 255F, (rgb & 255) / 255F);
    }

    private static float step(float[] steps, double w) {
        return w < 0 || w >= steps.length ? 0 : steps[(int) w];
    }

    /** Where the hit is on the screen and which way the blade goes there. */
    private static void aim(Vec3 at, Vec3 dir, RenderTarget main) {
        float[] a = project(at), b = project(at.add(dir.scale(0.6)));
        center = a != null ? a : new float[]{0.5f, 0.5f};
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

    // ---------------------------------------------------------------- a shader pack leaves other depths: then brightness has to do for the page

    private static boolean packActive() {
        if (PACK_IN_USE == null) return false;
        try {
            return (boolean) PACK_IN_USE.invoke();
        } catch (Throwable t) {
            return false;
        }
    }

    /** Iris and Oculus, by name, so the mod needs neither. */
    private static MethodHandle findPacks() {
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            Object instance = lookup.findStatic(api, "getInstance", MethodType.methodType(api)).invoke();
            return lookup.findVirtual(api, "isShaderPackInUse", MethodType.methodType(boolean.class)).bindTo(instance);
        } catch (Throwable notInstalled) {
            return null;
        }
    }
}
