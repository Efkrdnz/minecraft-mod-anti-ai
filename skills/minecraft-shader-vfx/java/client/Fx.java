package com.example.examplemod.vfx;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.ShaderInstance;

/** The shaders that cover a model, an item, a block face or an icon. VfxShaders registers them. */
public enum Fx {
    DISSOLVE("entity_dissolve", DefaultVertexFormat.NEW_ENTITY),
    FLASH("entity_flash", DefaultVertexFormat.NEW_ENTITY),
    FROST("entity_frost", DefaultVertexFormat.NEW_ENTITY),
    BURN("entity_burn", DefaultVertexFormat.NEW_ENTITY),
    SHADOW("entity_shadow", DefaultVertexFormat.NEW_ENTITY),
    ITEM_GLINT("item_glint", DefaultVertexFormat.NEW_ENTITY),
    ITEM_CHARGE("item_charge", DefaultVertexFormat.NEW_ENTITY),
    BLOCK_VEINS("block_veins", DefaultVertexFormat.NEW_ENTITY),
    GUI_COOLDOWN("gui_cooldown", DefaultVertexFormat.POSITION_TEX_COLOR);

    public final String id;
    public final VertexFormat format;

    Fx(String id, VertexFormat format) {
        this.id = id;
        this.format = format;
    }

    /** False while a shader pack draws the world: Iris masks out programs it does not know. */
    public boolean usableInWorld() {
        return VfxShaders.usable(id);
    }

    /** GUI and HUD are drawn after the pack is done, so there the shader works with a pack too. */
    public boolean usableInGui() {
        return shader() != null;
    }

    public ShaderInstance shader() {
        return VfxShaders.get(id);
    }
}
