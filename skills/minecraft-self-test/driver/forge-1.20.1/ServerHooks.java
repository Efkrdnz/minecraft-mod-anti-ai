package selftest.driver;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** On both sides, so without a single client class. */
@Mod.EventBusSubscriber(modid = Out.MOD)
public final class ServerHooks {
    @SubscribeEvent
    public static void started(ServerStartedEvent e) {
        ServerCheck.started(e.getServer());
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase == TickEvent.Phase.END) ServerCheck.tick();
    }
}
