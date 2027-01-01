package selftest.driver;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Out.MOD, value = Dist.CLIENT)
public final class ClientHooks {
    static {
        if (Out.ON) Out.watchdog();
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (Out.ON && e.phase == TickEvent.Phase.START) Stage.tick();
    }

    @SubscribeEvent
    public static void before(TickEvent.RenderTickEvent e) {
        if (Out.ON && e.phase == TickEvent.Phase.START) Stage.beforeFrame();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void after(TickEvent.RenderTickEvent e) {
        if (Out.ON && e.phase == TickEvent.Phase.END) Stage.afterFrame(e.renderTickTime);
    }

    @SubscribeEvent
    public static void server(TickEvent.ServerTickEvent e) throws InterruptedException {
        if (!Out.ON || e.phase != TickEvent.Phase.END) return;
        Stage.serverTick();
        if (Ver.sleep > 0) Thread.sleep(Ver.sleep);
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
    public static void toast(net.minecraftforge.client.event.ToastAddEvent e) {
        if (Out.ON && e.getToast().getClass().getName().startsWith("net.minecraft.")) e.setCanceled(true);
    }
}
