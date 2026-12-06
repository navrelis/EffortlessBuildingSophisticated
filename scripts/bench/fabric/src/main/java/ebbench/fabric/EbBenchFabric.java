package ebbench.fabric;

import ebbench.server.BenchServer;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;

/**
 * For the feature checklist: refuses breaking inside BenchServer#protectedBox through Fabric API's break event, as a
 * protection mod would (Fabric API has no place event).
 */
public final class EbBenchFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        PlayerBlockBreakEvents.BEFORE.register((level, player, pos, state, blockEntity) -> !BenchServer.isProtected(pos));
    }
}
