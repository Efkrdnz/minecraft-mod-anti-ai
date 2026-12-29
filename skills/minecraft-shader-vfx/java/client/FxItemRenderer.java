package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * One pass for hand, third person, GUI, ground and item frame. The item's JSON has the parent
 * "minecraft:builtin/entity" plus a copy of its display block; {@code flat} is the real sprite model.
 * ItemRenderer has already applied the display transform and moved the origin to the model corner.
 */
public class FxItemRenderer extends BlockEntityWithoutLevelRenderer {
    private final Supplier<BakedModel> flat;
    private final ResourceLocation sprite;      // textures/item/ember_blade.png, for the baked strips
    private final int palette;
    private final int fullChargeTicks;

    public FxItemRenderer(Supplier<BakedModel> flat, ResourceLocation sprite, int palette, int fullChargeTicks) {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
        this.flat = flat;
        this.sprite = sprite;
        this.palette = palette;
        this.fullChargeTicks = fullChargeTicks;
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        BakedModel model = flat.get();
        float charge = charge(stack);
        Fx fx = charge > 0.0F ? Fx.ITEM_CHARGE : Fx.ITEM_GLINT;
        if (context == ItemDisplayContext.GUI ? fx.usableInGui() : fx.usableInWorld()) {
            RenderType type = FxRenderTypes.model(fx, TextureAtlas.LOCATION_BLOCKS);
            int color = FxColor.packItem(palette, BuiltInRegistries.ITEM.getId(stack.getItem()), charge, SpriteQuads.spriteSize(model));
            SpriteQuads.render(model, pose.last(), buffers.getBuffer(type), color, light);
            return;
        }
        // Shader pack on: the same quads with a baked strip on a vanilla type. Frame 0 is the plain item.
        boolean hot = charge > 0.0F;
        int frames = hot ? FxBaked.CHARGE_FRAMES : FxBaked.GLINT_FRAMES;
        int frame = hot ? Math.round(charge * 16.0F) : glintFrame();
        ResourceLocation strip = FxBaked.beside(sprite, hot ? "_charge" : "_glint");
        VertexConsumer out = buffers.getBuffer(RenderType.entityCutoutNoCull(strip));
        SpriteQuads.renderStrip(model, pose.last(), out, hot ? LightTexture.FULL_BRIGHT : light, frame, frames);
    }

    /** One sweep in 45 frames of 2 ticks, like the shader. */
    private static int glintFrame() {
        if (Minecraft.getInstance().level == null) return 0;
        int frame = (int) (Minecraft.getInstance().level.getGameTime() / 2L % 45L);
        return frame < FxBaked.GLINT_FRAMES ? frame : 0;
    }

    /** Sixteen steps. A stack does not know its holder: for other players, read a synced component (1.20.1: NBT). */
    private float charge(ItemStack stack) {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !player.isUsingItem() || player.getUseItem() != stack) return 0.0F;
        return Math.min(16, player.getTicksUsingItem() * 16 / fullChargeTicks) / 16.0F;
    }
}
