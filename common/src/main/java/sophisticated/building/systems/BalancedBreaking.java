package sophisticated.building.systems;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import sophisticated.building.ServerConfig;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.network.message.BalanceStatePacket;
import sophisticated.building.platform.Services;
import sophisticated.building.utilities.BalanceRules;
import sophisticated.building.utilities.ToolWear;

import javax.annotation.Nullable;

/**
 * Server side of balanced survival breaking (rules in {@link BalanceRules}, pace in
 * {@link sophisticated.building.utilities.BreakPacing}, the running jobs in {@link ProgressiveBreak}): whether it is on,
 * the request-time check (hunger) that refuses an operation, and the cost of a mined block. Nothing is saved per player.
 */
public final class BalancedBreaking {

    /** Key of the cooldown that 5.x and 6.x saved in the per-player data; no longer used, dropped at login. */
    public static final String LEGACY_DATA_KEY = SophisticatedBuilding.MODID + ":balanceCooldown";

    //The host's client toggle (ClientConfig.gameplay.balancedBreaking), written by the client every client tick. Only
    //read for an integrated server (same JVM); nothing ever writes it on a dedicated server, so ClientConfig is never
    //loaded there.
    private static volatile boolean hostClientSetting = false;
    //The effective setting the players were last told about (server thread)
    @Nullable
    private static Boolean lastEnabled = null;

    private BalancedBreaking() {
    }

    /** Client: the host's own toggle, for the integrated server it may run. */
    public static void setHostClientSetting(boolean enabled) {
        hostClientSetting = enabled;
    }

    /** Whether balanced breaking is on for the players of this server (see {@link BalanceRules#isEnabled}). */
    public static boolean isEnabled(@Nullable MinecraftServer server) {
        //Only an integrated server has a host (its singleplayer profile, kept when opened to LAN). A game test server
        //has none (though not "dedicated" either), so like a dedicated server it follows the server config.
        boolean dedicated = server == null || !server.isSingleplayer();
        return BalanceRules.isEnabled(ServerConfig.balancedBreaking.enabled.get(), dedicated, hostClientSetting);
    }

    /** Whether an operation of this player that mines {@code minedBlocks} blocks is balanced. */
    public static boolean appliesTo(Player player, int minedBlocks) {
        return BalanceRules.applies(isEnabled(player.getServer()), player.isCreative(), minedBlocks);
    }

    /** Durability uses one mined block costs (1 unless balanced). */
    public static int usesPerBlock(boolean balanced) {
        return BalanceRules.usesPerBlock(balanced, balanced ? ServerConfig.balancedBreaking.durabilityMultiplier.get() : 1);
    }

    /** Durability uses to charge for the block the player just mined (see {@link ToolWear}): 1 unless balanced. */
    public static int usesToCharge(Player player, boolean balanced) {
        return balanced ? ToolWear.next(player.getUUID(), ServerConfig.balancedBreaking.durabilityMultiplier.get()) : 1;
    }

    /** Hunger exhaustion of one mined (stone) block; balanced, it is scaled per block by {@link sophisticated.building.utilities.BreakToolHelper#balanceHungerFactor}. */
    public static float exhaustionPerBlock(boolean balanced) {
        return balanced ? ServerConfig.balancedBreaking.exhaustionPerBlock.get().floatValue()
                : ServerConfig.survivalBreaking.exhaustionPerBlock.get().floatValue();
    }

    /** Factor on a job's duration for the player's Building Upgrade tier. */
    public static double upgradeFactor(Player player) {
        int tier = Services.backpacks().getBuildingUpgradeState(player)[0];
        return BalanceRules.upgradeFactor(tier, ServerConfig.balancedBreaking.upgradeReductionPercentPerTier.get() / 100.0);
    }

    /**
     * A balanced operation arrived: refused (with an action bar message, and the client's pending outline dropped)
     * while the player is too hungry. Checked when the request arrives.
     */
    public static boolean tryStart(Player player, boolean placing) {
        int minFoodLevel = ServerConfig.balancedBreaking.minFoodLevel.get();
        if (BalanceRules.tooHungry(player.getFoodData().getFoodLevel(), minFoodLevel)) {
            SophisticatedBuilding.message(player, true, "effortlessbuildingexpanded.message.balanced_too_hungry", minFoodLevel);
            sendState(player, placing ? BalanceStatePacket.REFUSED_PLACEMENT : BalanceStatePacket.REFUSED_BREAK);
            return false;
        }
        return true;
    }

    /** Login: the cooldown of 5.x/6.x saves is gone. */
    public static void dropLegacyData(Player player) {
        Services.PLATFORM.getPersistentData(player).remove(LEGACY_DATA_KEY);
    }

    public static void sendState(Player player) {
        sendState(player, BalanceStatePacket.REFUSED_NONE);
    }

    static void sendState(Player player, int refused) {
        if (!(player instanceof ServerPlayer)) return;
        ServerPlayer serverPlayer = (ServerPlayer) player;
        Services.NETWORK.sendToPlayer(serverPlayer, new BalanceStatePacket(isEnabled(serverPlayer.getServer()), refused));
    }

    /** Once per server tick: tells every player when the effective setting changed (server config, host toggle). */
    public static void tick(MinecraftServer server) {
        boolean enabled = isEnabled(server);
        if (lastEnabled != null && lastEnabled != enabled) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                sendState(player);
            }
        }
        lastEnabled = enabled;
    }

    public static void onServerStopped() {
        lastEnabled = null;
    }
}
