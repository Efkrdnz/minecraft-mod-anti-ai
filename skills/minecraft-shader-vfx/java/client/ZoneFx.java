package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.Util;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/**
 * Render types and one draw call for the zone shaders. ZoneEffects says when they run.
 */
public final class ZoneFx extends RenderType {
    public static final String[] NAMES = { "ward_plate", "ward_dome", "aura_flame", "void_rift", "void_pool",
            "ground_sigil", "zone_rim", "zone_wall", "domain_shell", "domain_sky", "domain_floor",
            "charge_core", "summon_curtain" };

    private ZoneFx() {
        super("", DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS, 0, false, false, () -> {}, () -> {});
        throw new IllegalStateException();
    }

    // Every texel is either there or discarded, so there is no blending, no sorting, and depth can be written.
    private static final Function<String, RenderType> STANDING = Util.memoize(name -> build(name, false, null));
    // On the ground: pulled towards the camera, no depth write, so two marks can overlap.
    private static final Function<String, RenderType> FLAT = Util.memoize(name -> build(name, true, null));
    private static final Function<ResourceLocation, RenderType> SIGIL = Util.memoize(map -> build("ground_sigil", true, map));

    private static RenderType build(String name, boolean flat, ResourceLocation map) {
        return create(VfxIds.MOD_ID + "_" + name, DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS, 1536, false, false,
                CompositeState.builder()
                        .setShaderState(new ShaderStateShard(() -> VfxShaders.get(name)))
                        .setTextureState(map == null ? NO_TEXTURE : new TextureStateShard(map, false, false))
                        .setTransparencyState(NO_TRANSPARENCY)
                        .setCullState(NO_CULL)
                        .setLayeringState(flat ? POLYGON_OFFSET_LAYERING : NO_LAYERING)
                        .setWriteMaskState(flat ? COLOR_WRITE : COLOR_DEPTH_WRITE)
                        .createCompositeState(false));
    }

    public static RenderType standing(String name) { return STANDING.apply(name); }
    public static RenderType flat(String name) { return FLAT.apply(name); }
    public static RenderType sigil(ResourceLocation map) { return SIGIL.apply(map); }

    /**
     * True while the custom shader can be seen. With an Iris or Oculus pack on it draws nothing and logs nothing,
     * so ask every frame and take the sheet path instead.
     */
    public static boolean usable(String name) {
        return VfxShaders.usable(name);
    }

    /**
     * Shader path: draws one effect and ends its batch.
     *
     * @param origin feet of the wearer, block centre of a zone, middle of a rift
     * @param yaw    turns the mesh; 0 unless the recipe says otherwise
     * @param ramp   four colours 0xRRGGBB, darkest first. Always pass them: a uniform keeps its last value.
     */
    public static void draw(String name, RenderType type, PoseStack stack, MultiBufferSource.BufferSource buffers,
                            Vec3 camera, Vec3 origin, float yaw, int[] ramp, Consumer<ZoneMeshes.Sink> mesh) {
        ShaderInstance shader = VfxShaders.get(name);
        if (shader == null) return;
        for (int i = 0; i < 4; i++) {
            int c = ramp[i];
            shader.safeGetUniform("Ramp" + i).set((c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f);
        }
        place(stack, camera, origin, yaw);
        mesh.accept(new DataSink(stack.last(), buffers.getBuffer(type)));
        stack.popPose();
        buffers.endBatch(type);                                         // the uniforms above are for this batch only
    }

    /** textures/vfx/fallback/NAME.png */
    public static ResourceLocation sheet(String name) {
        return VfxIds.id("textures/vfx/fallback/" + name + ".png");
    }

    /**
     * Fallback path: the same mesh with a baked sheet and a vanilla type, which every shader pack knows.
     *
     * @param texture {@code ZoneFx.sheet("NAME")}
     * @param mesh    gets the plain writer; wrap it with ZoneSheets.cells(...) or ZoneSheets.shell(...)
     */
    public static void drawSheet(ResourceLocation texture, PoseStack stack, MultiBufferSource.BufferSource buffers,
                                 Vec3 camera, Vec3 origin, float yaw, Consumer<ZoneSheets.Out> mesh) {
        RenderType type = RenderType.entityCutoutNoCull(texture);
        place(stack, camera, origin, yaw);
        mesh.accept(new EntitySink(stack.last(), buffers.getBuffer(type)));
        stack.popPose();
        buffers.endBatch(type);
    }

    private static void place(PoseStack stack, Vec3 camera, Vec3 origin, float yaw) {
        stack.pushPose();
        stack.translate(origin.x - camera.x, origin.y - camera.y, origin.z - camera.z);
        if (yaw != 0f) stack.mulPose(Axis.YP.rotationDegrees(-yaw));
    }
}
