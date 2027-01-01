package com.example.examplemod.editor;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/** Forge 1.20.1, client only. EditorLoader.init calls it. */
final class EditorLoaderClient {
    private static final String GROUP = "key.categories.examplemod";
    private static final KeyMapping EDITOR = EditorSetup.EDITOR ? new KeyMapping("key.examplemod.editor", EditorSetup.EDITOR_KEY, GROUP) : null;
    private static final KeyMapping SLASH = EditorSetup.SLASH ? new KeyMapping("key.examplemod.slash", EditorSetup.SLASH_KEY, GROUP) : null;

    private EditorLoaderClient() {
    }

    static void init(IEventBus modBus) {
        modBus.addListener((RegisterKeyMappingsEvent e) -> {
            if (EDITOR != null) e.register(EDITOR);
            if (SLASH != null) e.register(SLASH);
        });
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> {
            if (e.phase == TickEvent.Phase.END) tick();
        });
        if (EditorSetup.SLASH) {
            MinecraftForge.EVENT_BUS.addListener((RenderLevelStageEvent e) -> {
                if (e.getStage() == RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) SlashView.render(e.getPoseStack(), e.getCamera(), e.getPartialTick());
            });
            MinecraftForge.EVENT_BUS.addListener((InputEvent.InteractionKeyMappingTriggered e) -> {
                if (e.isAttack()) SlashView.clicked();
            });
        }
    }

    private static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (EditorSetup.EDITOR) EditorReplay.tick();
        if (EditorSetup.SLASH) SlashView.tick();
        while (EDITOR != null && EDITOR.consumeClick()) if (mc.player != null) mc.setScreen(new EditorScreen());
        while (SLASH != null && SLASH.consumeClick()) if (mc.player != null) SlashScreen.open();
    }
}
