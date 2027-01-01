package selftest.driver;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@EventBusSubscriber(modid = Out.MOD, value = Dist.CLIENT)
public final class ClientHooks {
    static {
        if (Out.ON) Out.watchdog();
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Pre e) {
        if (Out.ON) Stage.tick();
    }

    @SubscribeEvent
    public static void before(RenderFrameEvent.Pre e) {
        if (Out.ON) Stage.beforeFrame();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void after(RenderFrameEvent.Post e) {
        if (Out.ON) Stage.afterFrame(e.getPartialTick().getGameTimeDeltaPartialTick(false));
    }

    @SubscribeEvent
    public static void server(ServerTickEvent.Post e) {
        if (Out.ON) Stage.serverTick();
    }

    @SubscribeEvent
    public static void joined(EntityJoinLevelEvent e) {
        if (Out.ON) Stage.entityJoined(e.getEntity());
    }

    /** The camera stands beside the player: no hand in the picture. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hand(RenderHandEvent e) {
        if (Out.ON && Stage.outside()) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void sound(PlaySoundEvent e) {
        if (Out.ON && e.getOriginalSound() != null) Watch.sound(e.getOriginalSound().getLocation().toString());
    }

    @SubscribeEvent
    public static void chat(ClientChatReceivedEvent e) {
        if (Out.ON) Watch.TEXTS.add(e.getMessage().getString());
    }

    /** Vanilla's own notices (new recipes, advancements, tutorial) would cover the picture. */
    @SubscribeEvent
    public static void toast(net.neoforged.neoforge.client.event.ToastAddEvent e) {
        if (Out.ON && e.getToast().getClass().getName().startsWith("net.minecraft.")) e.setCanceled(true);
    }
}
