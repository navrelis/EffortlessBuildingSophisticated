package ebbench.neoforge;

import ebbench.server.BenchServer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * The benchmark harness works through mixins (ebbench.mixins.json). For the feature checklist it also refuses
 * placing and breaking inside BenchServer#protectedBox through NeoForge's block events, as a protection mod would.
 */
@Mod("ebbench")
public final class EbBenchNeoForge {
    public EbBenchNeoForge() {
        NeoForge.EVENT_BUS.addListener((BlockEvent.EntityPlaceEvent e) -> {
            if (BenchServer.isProtected(e.getPos())) e.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((BlockEvent.BreakEvent e) -> {
            if (BenchServer.isProtected(e.getPos())) e.setCanceled(true);
        });
    }
}
