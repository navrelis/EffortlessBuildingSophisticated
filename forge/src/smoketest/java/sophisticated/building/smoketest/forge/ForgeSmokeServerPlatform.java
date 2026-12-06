package sophisticated.building.smoketest.forge;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameType;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.event.world.BlockEvent;
import sophisticated.building.smoketest.server.SmokeServerPlatform;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Forge's fake player: its connection swallows every packet the mod sends. */
public final class ForgeSmokeServerPlatform implements SmokeServerPlatform {
    private static final Set<BlockPos> REFUSED = ConcurrentHashMap.newKeySet();
    private static boolean listening;

    @Override
    public ServerPlayer createPlayer(ServerLevel level, GameType gameType) {
        // Forge 1.18's FakePlayer reports its position as the origin; the mod's reach checks read it
        FakePlayer player = new FakePlayer(level, new GameProfile(UUID.randomUUID(), "sb-smoketest")) {
            @Override
            public net.minecraft.world.phys.Vec3 position() {
                return new net.minecraft.world.phys.Vec3(getX(), getY(), getZ());
            }

            @Override
            public BlockPos blockPosition() {
                return new BlockPos(getX(), getY(), getZ());
            }
        };
        player.setGameMode(gameType);
        player.getInventory().clearContent();
        player.getInventory().selected = 0;
        return player;
    }

    @Override
    public synchronized boolean refusePlacementsAt(Set<BlockPos> positions) {
        if (!listening) {
            listening = true;
            MinecraftForge.EVENT_BUS.addListener((BlockEvent.EntityPlaceEvent event) -> {
                if (REFUSED.contains(event.getPos())) event.setCanceled(true);
            });
        }
        REFUSED.clear();
        REFUSED.addAll(positions);
        return true;
    }
}
