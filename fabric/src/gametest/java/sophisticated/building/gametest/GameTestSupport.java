package sophisticated.building.gametest;

import net.minecraft.server.level.ServerPlayerGameMode;
import sophisticated.building.smoketest.servertest.ServerTestAssertException;
import sophisticated.building.smoketest.servertest.ServerTestHelper;
import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import sophisticated.building.ServerConfig;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.config.ConfigValue;
import sophisticated.building.config.PresetValue;
import sophisticated.building.config.SimpleConfigValue;
import sophisticated.building.systems.ServerBuildState;
import sophisticated.building.utilities.BlockEntry;
import sophisticated.building.utilities.BlockSet;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Shared helpers for the Effortless Building Expanded game tests. */
public final class GameTestSupport {

    private static final java.util.Map<UUID, EmbeddedChannel> CHANNELS = new java.util.HashMap<>();

    private GameTestSupport() {
    }

    //region Players

    /**
     * A real {@link ServerPlayer} on a fake connection, in the given game mode, added to the test level. Vanilla's
     * {@code makeMockPlayer} is not a ServerPlayer (skips the adventure check and the packets the mod sends), and
     * Minecraft 1.16.5 has no {@code makeMockServerPlayerInLevel} (1.19+). The player is not put into the player list,
     * as on the newer branches (their game test server has no profile cache for {@code PlayerList#placeNewPlayer}).
     */
    public static ServerPlayer spawnPlayer(ServerTestHelper helper, GameType gameType) {
        ServerLevel level = helper.getLevel();
        MinecraftServer server = level.getServer();
        GameProfile profile = new GameProfile(UUID.randomUUID(), "sb-gametest");
        ServerPlayer player = new ServerPlayer(server, level, profile, new ServerPlayerGameMode(level));
        // As vanilla's makeMockServerPlayerInLevel (1.19+): the embedded channel activates the connection and swallows
        // what the server sends
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        CHANNELS.put(player.getUUID(), new EmbeddedChannel(connection));
        player.connection = new ServerGamePacketListenerImpl(server, connection, player);
        level.addNewPlayer(player);
        server.getPlayerList().getPlayers().add(player);
        // At the test structure, like a player building there (the server checks the reach of build requests)
        BlockPos standAt = helper.absolutePos(new BlockPos(3, 1, 3));
        player.moveTo(standAt.getX() + 0.5, standAt.getY(), standAt.getZ() + 0.5);
        player.setGameMode(gameType);
        player.inventory.clearContent();
        player.inventory.selected = 0;
        ServerBuildState.setIsUsingBuildMode(player, false);
        ServerBuildState.setIsQuickReplacing(player, false);
        return player;
    }

    /** Removes the player again and forgets the mod's per-player state. */
    public static void removePlayer(ServerPlayer player) {
        ServerBuildState.setIsUsingBuildMode(player, false);
        ServerBuildState.setIsQuickReplacing(player, false);
        SophisticatedBuilding.UNDO_REDO.clear(player);
        CHANNELS.remove(player.getUUID());
        player.getServer().getPlayerList().getPlayers().remove(player);
        MinecraftServer server = player.getServer();
        if (server != null && server.getPlayerList().getPlayer(player.getUUID()) != null) {
            server.getPlayerList().remove(player);
        } else {
            player.getLevel().removePlayerImmediately(player);
        }
    }

    /** The payloads the server sent to this player since the last call (the fake connection keeps the packet objects). */
    public static List<sophisticated.building.network.ModPayload> sentPayloads(ServerPlayer player) {
        List<sophisticated.building.network.ModPayload> payloads = new ArrayList<>();
        EmbeddedChannel channel = CHANNELS.get(player.getUUID());
        Object message;
        while (channel != null && (message = channel.readOutbound()) != null) {
            if (message instanceof net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket) {
                net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket packet = (net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket) message;
                java.util.List<sophisticated.building.network.PacketHandler.Payload<?>> known = new ArrayList<>(sophisticated.building.network.PacketHandler.CLIENTBOUND);
                known.add(new sophisticated.building.network.PacketHandler.Payload<>(sophisticated.building.network.message.ServerConfigSyncPacket.ID, sophisticated.building.network.message.ServerConfigSyncPacket::new, null, null));
                net.minecraft.resources.ResourceLocation id = null;
                net.minecraft.network.FriendlyByteBuf data = null;
                //By field type: the getters of the packet have other names in the dev runtime than at compile time (1.16.5)
                for (java.lang.reflect.Field field : packet.getClass().getDeclaredFields()) {
                    try {
                        field.setAccessible(true);
                        Object value = field.get(packet);
                        if (value instanceof net.minecraft.resources.ResourceLocation) id = (net.minecraft.resources.ResourceLocation) value;
                        if (value instanceof net.minecraft.network.FriendlyByteBuf) data = (net.minecraft.network.FriendlyByteBuf) value;
                    } catch (IllegalAccessException e) {
                        throw new IllegalStateException(e);
                    }
                }
                for (sophisticated.building.network.PacketHandler.Payload<?> payload : known) {
                    if (payload.id().equals(id)) {
                        payloads.add(payload.reader().apply(new net.minecraft.network.FriendlyByteBuf(data.copy())));
                    }
                }
            }
        }
        return payloads;
    }

    //endregion

    //region Config

    /**
     * Snapshot of the server config values the building rules read. {@link #baseline()} saves the current values
     * and resets them to their defaults, so every test starts from the same rules; {@link #close()} restores the
     * saved values.
     */
    /** The durability {@code blocks} balanced blocks cost a fresh player: the whole uses of the multiplier (the rest is carried on). */
    public static int wear(int blocks, double multiplier) {
        return (int) Math.floor(blocks * multiplier + 1e-9);
    }

    /** The Fabric config value behind a loader-neutral one, to set it in a test. */
    public static <T> SimpleConfigValue<T> fabricValue(ConfigValue<T> value) {
        //The options a preset governs: the option itself, not the effective value
        return (SimpleConfigValue<T>) (value instanceof PresetValue ? ((PresetValue<T>) value).option() : value);
    }

    public static final class ConfigScope implements AutoCloseable {
        private final List<Runnable> restorers = new ArrayList<>();
        private boolean closed;

        public static ConfigScope baseline() {
            ConfigScope scope = new ConfigScope();
            //The single options only count with the custom preset (their defaults are the balanced preset's values)
            scope.reset(ServerConfig.preset.preset);
            fabricValue(ServerConfig.preset.preset).set("custom");
            scope.reset(ServerConfig.validation.allowInSurvival);
            scope.reset(ServerConfig.validation.useWhitelist);
            scope.reset(ServerConfig.validation.maxBlocksPlacedAtOnce);
            scope.reset(ServerConfig.validation.maxRequestsPerSecond);
            scope.reset(ServerConfig.survivalBreaking.enabled);
            scope.reset(ServerConfig.survivalBreaking.stopBeforeToolBreaks);
            scope.reset(ServerConfig.survivalBreaking.maxDelayTicks);
            scope.reset(ServerConfig.survivalBreaking.exhaustionPerBlock);
            scope.reset(ServerConfig.survivalReplace.enabled);
            scope.reset(ServerConfig.balancedBreaking.enabled);
            scope.reset(ServerConfig.balancedBreaking.durabilityMultiplier);
            scope.reset(ServerConfig.balancedBreaking.exhaustionPerBlock);
            scope.reset(ServerConfig.balancedBreaking.minFoodLevel);
            scope.reset(ServerConfig.breakPacing.ticksPerUnit);
            scope.reset(ServerConfig.breakPacing.maxSeconds);
            scope.reset(ServerConfig.breakPacing.maxBlocksPerTickPerJob);
            scope.reset(ServerConfig.breakPacing.maxBlocksPerTickServer);
            scope.reset(ServerConfig.breakPacing.toolReductionPercentPerDoubling);
            scope.reset(ServerConfig.breakPacing.maxToolReductionPercent);
            scope.reset(ServerConfig.balancedBreaking.upgradeReductionPercentPerTier);
            return scope;
        }

        private <T> void reset(ConfigValue<T> configValue) {
            SimpleConfigValue<T> value = fabricValue(configValue);
            T old = value.get();
            restorers.add(() -> value.set(old));
            value.set(value.getDefault());
        }

        @Override
        public void close() {
            if (closed) return;
            closed = true;
            for (Runnable restorer : restorers) {
                restorer.run();
            }
        }
    }

    //endregion

    //region Block sets

    public static BlockEntry place(BlockPos absolutePos, BlockState state) {
        return new BlockEntry(absolutePos, state, state.getBlock().asItem());
    }

    /** A breaking entry, as the client sends it (no new state, no item). */
    public static BlockEntry breaking(BlockPos absolutePos) {
        return new BlockEntry(absolutePos, null, null);
    }

    /** A set whose first position is the first entry. */
    public static BlockSet set(boolean skipFirst, BlockEntry... entries) {
        List<BlockEntry> list = Arrays.asList(entries);
        return new BlockSet(list, entries[0].blockPos, entries[entries.length - 1].blockPos, skipFirst);
    }

    public static BlockSet set(BlockEntry... entries) {
        return set(false, entries);
    }

    //endregion

    //region Inventory

    /** Items of this type in the whole inventory (main, armor, offhand). */
    public static int count(Player player, Item item) {
        Inventory inventory = player.inventory;
        int total = 0;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if ((stack.getItem() == item)) total += stack.getCount();
        }
        return total;
    }

    //endregion

    //region Assertions

    /** ServerTestHelper#assertTrue of 1.20+: Minecraft 1.19.2's helper has none. */
    public static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new ServerTestAssertException(message);
        }
    }

    public static void assertFalse(boolean condition, String message) {
        assertTrue(!condition, message);
    }

    public static void expectEquals(ServerTestHelper helper, String what, Object expected, Object actual) {
        assertTrue(expected == null ? actual == null : expected.equals(actual),
                what + ": expected " + expected + " but was " + actual);
    }

    public static void expectState(ServerTestHelper helper, BlockPos relativePos, BlockState expected) {
        BlockState actual = helper.getBlockState(relativePos);
        assertTrue(actual == expected, "Block at " + relativePos + ": expected " + expected + " but was " + actual);
    }

    //endregion
}
