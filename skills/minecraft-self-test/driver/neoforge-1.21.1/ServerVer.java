package selftest.driver;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

/** What is different between the versions, without a client class. This one: NeoForge 1.21.1. */
final class ServerVer {
    private ServerVer() {
    }

    static ServerPlayer fake(ServerLevel level) {
        return FakePlayerFactory.getMinecraft(level);
    }

    static void useBlock(BlockState state, ServerLevel level, ServerPlayer player, BlockHitResult hit) {
        state.useWithoutItem(level, player, hit);
    }
}
