package com.example.examplemod.client.art;

import com.example.examplemod.ExampleMod;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;

/** NeoForge 1.21.1. Call ArtClient.init(modBus) from the client-only mod class. */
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
        return ResourceLocation.fromNamespaceAndPath(ExampleMod.MODID, path);
    }

    public static void init(IEventBus modBus) {
        modBus.addListener((RegisterGuiLayersEvent e) -> {
//#overlay
            e.registerBelow(VanillaGuiLayers.CROSSHAIR, id("beast"), (g, delta) -> {
                if (!Minecraft.getInstance().options.hideGui) BEAST.draw(g, delta.getGameTimeDeltaPartialTick(false));
            });
//#end
//#meter
            e.registerAbove(VanillaGuiLayers.HOTBAR, id("mana"), (g, delta) -> {
                Minecraft mc = Minecraft.getInstance();
                if (mc.options.hideGui || mc.player == null || mc.player.isSpectator()) return;
                int w = g.guiWidth(), h = g.guiHeight();
                MANA.draw(g, w / 2 + 98, h - 60, 60);        // the place that check.py hud called ok
            });
//#end
        });
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.isPaused()) return;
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
