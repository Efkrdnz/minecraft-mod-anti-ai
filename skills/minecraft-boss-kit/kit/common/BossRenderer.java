package com.example.examplemod.boss;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.EyesLayer;
import net.minecraft.resources.ResourceLocation;

/**
 * Client. For a vanilla model. Textures in textures/entity/: NAME.png, and if they are there NAME_2.png, NAME_3.png for the later phases and
 * NAME_glow.png (NAME_glow_2.png ...) with only the pixels that shine in the dark.
 */
public class BossRenderer<T extends BossMob> extends MobRenderer<T, BossModel<T>> {
    private static final Map<String, ResourceLocation> FOUND = new HashMap<>();
    private static final ResourceLocation NOTHING = BossVersion.id("examplemod:nothing");             // no file, only a sign for "draw nothing"
    private ResourceLocation glow = NOTHING;

    public BossRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer, float shadow) {
        this(context, new BossModel<>(context.bakeLayer(layer)), shadow);
    }

    /** With a model class of your own. */
    public BossRenderer(EntityRendererProvider.Context context, BossModel<T> model, float shadow) {
        super(context, model, shadow);
        addLayer(new EyesLayer<T, BossModel<T>>(this) {
            @Override
            public RenderType renderType() {
                return RenderType.eyes(glow);
            }

            @Override
            public void render(PoseStack pose, MultiBufferSource buffers, int light, T boss,
                               float walk, float amount, float partial, float clock, float yaw, float pitch) {
                glow = find(boss.settings().name + "_glow", boss.state() == BossFight.WAIT ? 0 : boss.phase());
                if (glow != NOTHING) super.render(pose, buffers, light, boss, walk, amount, partial, clock, yaw, pitch);
            }
        });
    }

    @Override
    public ResourceLocation getTextureLocation(T boss) {
        return find(boss.settings().name, boss.phase());
    }

    /** The texture of this phase, or of the nearest one before it. phase 0: asleep, nothing glows. */
    static ResourceLocation find(String name, int phase) {
        if (phase == 0) return NOTHING;
        return FOUND.computeIfAbsent(name + "#" + phase, key -> {
            for (int p = phase; p >= 1; p--) {
                ResourceLocation id = BossVersion.id("examplemod:textures/entity/" + name + (p == 1 ? "" : "_" + p) + ".png");
                if (Minecraft.getInstance().getResourceManager().getResource(id).isPresent()) return id;
            }
            return name.contains("_glow") ? NOTHING : BossVersion.id("examplemod:textures/entity/" + name + ".png");
        });
    }

    /** F3+T. */
    static void forget() {
        FOUND.clear();
    }

    @Override
    protected float getFlipDegrees(T boss) {
        return 0;
    }
}
