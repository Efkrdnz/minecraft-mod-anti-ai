package com.example.examplemod.client.art;

import com.example.examplemod.ExampleMod;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/** Forge 1.20.1. Call ArtClient.init(modBus) from client setup code only (DistExecutor or a Dist.CLIENT class). */
public final class ArtClient {
    // example values: take the line that export.py printed
//#meter
    /** 0 to 1. Set it from the packet that syncs the amount. */
    public static float mana = 1;
    public static final ArtMeter MANA = new ArtMeter(new ArtSheet(id("textures/gui/mana.png"), 46, 60, 13, 2, 25), 60);
//#end
//#overlay
    public static final ArtOverlay BEAST = new ArtOverlay(ArtClient::id, "textures/gui/beast", 7, 10, 40, 60, 1);
//#end

    public static ResourceLocation id(String path) {
        return new ResourceLocation(ExampleMod.MODID, path);
    }

    public static void init(IEventBus modBus) {
        modBus.addListener((RegisterGuiOverlaysEvent e) -> {
//#overlay
            e.registerBelow(VanillaGuiOverlay.CROSSHAIR.id(), "beast", (gui, g, partial, w, h) -> {
                if (!Minecraft.getInstance().options.hideGui) BEAST.draw(g, partial);
            });
//#end
//#meter
            e.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "mana", (gui, g, partial, w, h) -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.options.hideGui || mc.player == null || mc.player.isSpectator()) return;
                MANA.draw(g, w / 2 + 98, h - 60, 60);        // the place that check.py hud called ok
            });
//#end
        });
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> {
            Minecraft mc = Minecraft.getInstance();
            if (e.phase != TickEvent.Phase.END || mc.player == null || mc.isPaused()) return;
//#meter
            MANA.tick(mana);
//#end
//#overlay
            BEAST.tick();
//#end
        });
    }

    private ArtClient() {}
}
