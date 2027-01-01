package selftest.driver;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** On both sides, so without a single client class. */
@EventBusSubscriber(modid = Out.MOD)
public final class ServerHooks {
    @SubscribeEvent
    public static void started(ServerStartedEvent e) {
        ServerCheck.started(e.getServer());
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post e) {
        ServerCheck.tick();
    }
}
