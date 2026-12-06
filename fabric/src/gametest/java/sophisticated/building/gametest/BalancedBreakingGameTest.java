package sophisticated.building.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import sophisticated.building.CommonEvents;
import sophisticated.building.ServerConfig;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.utilities.ToolWear;
import sophisticated.building.attachment.AttachmentHandler;
import sophisticated.building.attachment.PowerLevel;
import sophisticated.building.network.message.BreakProgressPacket;
import sophisticated.building.systems.ServerBlockPlacer;
import sophisticated.building.utilities.BalanceRules;
import sophisticated.building.utilities.BlockEntry;
import sophisticated.building.utilities.BlockSet;
import sophisticated.building.utilities.BreakPacing;

import java.util.ArrayList;
import java.util.List;

import static sophisticated.building.gametest.GameTestSupport.*;

/**
 * Balanced survival breaking (ServerConfig.balancedBreaking) as progressive break jobs (ProgressiveBreak): a survival
 * mass break of 2+ blocks breaks its first block at once and the rest over the job's duration, costs the tool the
 * durability multiplier per block and the balanced exhaustion, is refused while the player is too hungry, and locks
 * nothing afterwards. Cancel (break key, undo), pause (too far), stop (logout, death, dimension change, hunger, no
 * tool), one undo entry per job, the per-block protection check, the server-wide limit. One-block operations and
 * creative players are exempt; with the option off the 5.0.2 cost applies. Every test spans several ticks and changes
 * the global config, so each runs in its own batch.
 */
public class BalancedBreakingGameTest {

    private static final int PICKAXE_SLOT = 0;
    private static final float EPSILON = 1.0e-4f;

    //Survival (or creative) player with an iron pickaxe in the selected slot, full food, no exhaustion, power level 3
    //(2048 blocks at once)
    private static ServerPlayer miner(GameTestHelper helper, GameType gameType) {
        ServerPlayer player = spawnPlayer(helper, gameType);
        player.getInventory().setItem(PICKAXE_SLOT, new ItemStack(Items.IRON_PICKAXE));
        player.getFoodData().setFoodLevel(20);
        setExhaustion(player, 0f);
        PowerLevel powerLevel = new PowerLevel();
        powerLevel.setPowerLevel(3);
        AttachmentHandler.setPowerLevel(player, powerLevel);
        return player;
    }

    //Stone at (x0..x0+count-1, 1, 1) of the structure, returned as absolute positions
    private static List<BlockPos> stoneRow(GameTestHelper helper, int x0, int count) {
        List<BlockPos> positions = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            BlockPos relative = new BlockPos(x0 + i, 1, 1);
            helper.setBlock(relative, Blocks.STONE);
            positions.add(helper.absolutePos(relative));
        }
        return positions;
    }

    //count blocks in a 16 x 16 area from (5, 1 + y0, 1), layer by layer (beside the player, who stands at x 3.5)
    private static List<BlockPos> area(GameTestHelper helper, int count, Block block, int y0) {
        List<BlockPos> positions = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            BlockPos relative = new BlockPos(5 + i % 16, 1 + y0 + i / 256, 1 + (i / 16) % 16);
            helper.setBlock(relative, block);
            positions.add(helper.absolutePos(relative));
        }
        return positions;
    }

    private static BlockSet breakSet(List<BlockPos> positions) {
        BlockEntry[] entries = new BlockEntry[positions.size()];
        for (int i = 0; i < entries.length; i++) entries[i] = breaking(positions.get(i));
        return set(entries);
    }

    private static void expectAll(GameTestHelper helper, List<BlockPos> positions, Block block) {
        for (BlockPos pos : positions) {
            expectTrue(helper, helper.getLevel().getBlockState(pos).is(block), "Expected " + block + " at " + pos + " of " + positions.size() + " positions");
        }
    }

    private static int airCount(GameTestHelper helper, List<BlockPos> positions) {
        int count = 0;
        for (BlockPos pos : positions) {
            if (helper.getLevel().getBlockState(pos).isAir()) count++;
        }
        return count;
    }

    private static int pickaxeDamage(ServerPlayer player) {
        return player.getInventory().getItem(PICKAXE_SLOT).getDamageValue();
    }

    //FoodData has no exhaustion accessors since 1.21.2: read and write it through its save data
    private static float exhaustion(ServerPlayer player) {
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, player.registryAccess());
        player.getFoodData().addAdditionalSaveData(output);
        return output.buildResult().getFloatOr("foodExhaustionLevel", 0f);
    }

    private static void setExhaustion(ServerPlayer player, float value) {
        TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, player.registryAccess());
        player.getFoodData().addAdditionalSaveData(output);
        CompoundTag tag = output.buildResult();
        tag.putFloat("foodExhaustionLevel", value);
        player.getFoodData().readAdditionalSaveData(TagValueInput.create(ProblemReporter.DISCARDING, player.registryAccess(), tag));
    }

    private static void expectExhaustion(GameTestHelper helper, ServerPlayer player, double expected) {
        float actual = exhaustion(player);
        expectTrue(helper, Math.abs(actual - expected) < EPSILON, "exhaustion: expected " + expected + " but was " + actual);
    }

    private static int scheduled(ServerPlayer player) {
        int count = 0;
        for (ServerBlockPlacer.DelayedEntry entry : SophisticatedBuilding.SERVER_BLOCK_PLACER.getDelayedEntries()) {
            if (entry.player() == player) count++;
        }
        return count;
    }

    private static boolean running(ServerPlayer player) {
        return SophisticatedBuilding.SERVER_BLOCK_PLACER.progressiveBreak().isRunning(player);
    }

    private static boolean hasUndo(ServerPlayer player) {
        var stack = SophisticatedBuilding.UNDO_REDO.undoStacks.get(player.getUUID());
        return stack != null && !stack.isEmpty();
    }

    private static void enable() {
        fabricValue(ServerConfig.balancedBreaking.enabled).set(true);
    }

    //A slow job: ten times the default ticks per work unit (256 dirt take about 26 s)
    private static void slow() {
        fabricValue(ServerConfig.breakPacing.ticksPerUnit).set(6.0);
    }

    //Tool reduction of the iron pickaxe on stone (no Efficiency), from the pure rules
    private static double ironOnStoneReduction() {
        float speed = new ItemStack(Items.IRON_PICKAXE).getDestroySpeed(Blocks.STONE.defaultBlockState());
        return BalanceRules.toolReduction(BalanceRules.toolSpeed(speed, 0),
                ServerConfig.breakPacing.toolReductionPercentPerDoubling.get() / 100.0,
                ServerConfig.breakPacing.maxToolReductionPercent.get() / 100.0);
    }

    @GameTest(environment = "effortlessbuildingexpanded-gametest:balanced_cost", maxTicks = 200)
    public void balancedCostsMultipliedDurabilityAndExhaustion(GameTestHelper helper) {
        ServerPlayer player = miner(helper, GameType.SURVIVAL);
        var config = ConfigScope.baseline();
        enable();
        double multiplier = ServerConfig.balancedBreaking.durabilityMultiplier.get();
        double exhaustion = ServerConfig.balancedBreaking.exhaustionPerBlock.get();
        List<BlockPos> row = stoneRow(helper, 1, 3);

        SophisticatedBuilding.SERVER_BLOCK_PLACER.breakBlocks(player, breakSet(row));

        helper.startSequence()
                .thenWaitUntil(() -> expectAll(helper, row, Blocks.AIR))
                .thenExecute(() -> {
                    try {
                        expectEquals(helper, "pickaxe damage (3 blocks x " + multiplier + ")", wear(3, multiplier), pickaxeDamage(player));
                        //stone weighs 1; the iron pickaxe takes its reduction off
                        expectExhaustion(helper, player, 3 * exhaustion * BalanceRules.hungerFactor(1.0, ironOnStoneReduction()));
                        expectEquals(helper, "cobblestone received", 3, count(player, Items.COBBLESTONE));
                    } finally {
                        config.close();
                        removePlayer(player);
                    }
                })
                .thenSucceed();
    }

    @GameTest(environment = "effortlessbuildingexpanded-gametest:balanced_off", maxTicks = 200)
    public void offKeepsTheNormalCost(GameTestHelper helper) {
        ServerPlayer player = miner(helper, GameType.SURVIVAL);
        var config = ConfigScope.baseline();
        fabricValue(ServerConfig.balancedBreaking.enabled).set(false);
        double exhaustion = ServerConfig.survivalBreaking.exhaustionPerBlock.get();
        List<BlockPos> row = stoneRow(helper, 1, 3);

        SophisticatedBuilding.SERVER_BLOCK_PLACER.breakBlocks(player, breakSet(row));
        expectFalse(helper, running(player), "no break job with balanced breaking off");
        expectEquals(helper, "delayed operations (the 5.0.2 path)", 1, scheduled(player));

        helper.startSequence()
                .thenWaitUntil(() -> expectAll(helper, row, Blocks.AIR))
                .thenExecute(() -> {
                    try {
                        expectEquals(helper, "pickaxe damage (one per block)", 3, pickaxeDamage(player));
                        expectExhaustion(helper, player, 3 * exhaustion);
                    } finally {
                        config.close();
                        removePlayer(player);
                    }
                })
                .thenSucceed();
    }

    @GameTest(environment = "effortlessbuildingexpanded-gametest:balanced_hunger", maxTicks = 200)
    public void tooHungryIsRefused(GameTestHelper helper) {
        ServerPlayer player = miner(helper, GameType.SURVIVAL);
        var config = ConfigScope.baseline();
        enable();
        player.getFoodData().setFoodLevel(ServerConfig.balancedBreaking.minFoodLevel.get() - 1);
        List<BlockPos> row = stoneRow(helper, 1, 3);

        SophisticatedBuilding.SERVER_BLOCK_PLACER.breakBlocks(player, breakSet(row));
        expectFalse(helper, running(player), "no job for a too hungry player");
        expectEquals(helper, "operations scheduled for a too hungry player", 0, scheduled(player));

        helper.startSequence()
                .thenIdle(20)
                .thenExecute(() -> {
                    try {
                        expectAll(helper, row, Blocks.STONE);
                        expectEquals(helper, "pickaxe damage", 0, pickaxeDamage(player));
                    } finally {
                        config.close();
                        removePlayer(player);
                    }
                })
                .thenSucceed();
    }

    //64 stone with an iron pickaxe: the first block at once, the rest over about 1.9 s (37 ticks), then a new job may
    //start at once (no lockout). The client is told the progress.
    @GameTest(environment = "effortlessbuildingexpanded-gametest:balanced_progress", maxTicks = 300)
    public void jobBreaksOverItsDurationAndLocksNothing(GameTestHelper helper) {
        ServerPlayer player = miner(helper, GameType.SURVIVAL);
        var config = ConfigScope.baseline();
        enable();
        List<BlockPos> blocks = area(helper, 64, Blocks.STONE, 0);
        double work = 64 * BalanceRules.blockCost(1.0, ironOnStoneReduction());
        int duration = BreakPacing.durationTicks(work, ServerConfig.breakPacing.ticksPerUnit.get(), 60, 1.0);
        long start = helper.getLevel().getGameTime();
        sentPayloads(player);

        SophisticatedBuilding.SERVER_BLOCK_PLACER.breakBlocks(player, breakSet(blocks));
        expectEquals(helper, "blocks broken in the tick of the request", 1, airCount(helper, blocks));
        expectTrue(helper, running(player), "the job runs");
        expectTrue(helper, sentPayloads(player).stream().anyMatch(p -> p instanceof BreakProgressPacket progress
                && progress.state() == BreakProgressPacket.RUNNING && progress.total() == 64 && progress.done() == 1), "the client is told the start");
        List<BlockPos> second = new ArrayList<>();

        helper.startSequence()
                .thenIdle(5)
                .thenExecute(() -> {
                    int broken = airCount(helper, blocks);
                    expectTrue(helper, broken > 1 && broken < 64, "after 5 ticks part of the blocks is broken: " + broken);
                })
                .thenWaitUntil(() -> expectFalse(helper, running(player), "the job still runs"))
                .thenExecute(() -> {
                    long took = helper.getLevel().getGameTime() - start;
                    expectAll(helper, blocks, Blocks.AIR);
                    expectTrue(helper, took >= duration - 2 && took <= duration + 3, "took " + took + " ticks, duration " + duration);

                    second.addAll(stoneRow(helper, 1, 3));
                    second.replaceAll(pos -> pos.above(5));
                    for (BlockPos pos : second) helper.getLevel().setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
                    SophisticatedBuilding.SERVER_BLOCK_PLACER.breakBlocks(player, breakSet(second));
                    expectEquals(helper, "the next job starts at once (no lockout)", 1, airCount(helper, second));
                })
                .thenWaitUntil(() -> expectAll(helper, second, Blocks.AIR))
                .thenExecute(() -> {
                    config.close();
                    removePlayer(player);
                })
                .thenSucceed();
    }

    //While a job runs a second break is refused; the break key (cancel packet) stops the job, what is gone stays gone
    //as one undo entry, and undo puts it back
    @GameTest(environment = "effortlessbuildingexpanded-gametest:balanced_cancel", maxTicks = 300)
    public void cancelKeepsThePartAsOneUndoEntry(GameTestHelper helper) {
        ServerPlayer player = miner(helper, GameType.SURVIVAL);
        var config = ConfigScope.baseline();
        enable();
        slow();
        List<BlockPos> blocks = area(helper, 256, Blocks.DIRT, 0);
        List<BlockPos> other = stoneRow(helper, 1, 3);
        other.replaceAll(pos -> pos.above(4));
        for (BlockPos pos : other) helper.getLevel().setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
        int[] brokenAtCancel = new int[1];

        SophisticatedBuilding.SERVER_BLOCK_PLACER.breakBlocks(player, breakSet(blocks));

        helper.startSequence()
                .thenIdle(20)
                .thenExecute(() -> {
                    SophisticatedBuilding.SERVER_BLOCK_PLACER.breakBlocks(player, breakSet(other));
                    expectAll(helper, other, Blocks.STONE);
                    SophisticatedBuilding.SERVER_BLOCK_PLACER.progressiveBreak().cancel(player);
                    expectFalse(helper, running(player), "the job stopped");
                    brokenAtCancel[0] = airCount(helper, blocks);
                    expectTrue(helper, brokenAtCancel[0] > 1 && brokenAtCancel[0] < 256, "part broken: " + brokenAtCancel[0]);
                    expectTrue(helper, hasUndo(player), "an undo entry");
                })
                .thenIdle(20)
                .thenExecute(() -> {
                    expectEquals(helper, "nothing breaks after the cancel", brokenAtCancel[0], airCount(helper, blocks));
                    expectTrue(helper, SophisticatedBuilding.UNDO_REDO.undo(player), "undo");
                    expectAll(helper, blocks, Blocks.DIRT);
                    expectFalse(helper, SophisticatedBuilding.UNDO_REDO.undo(player), "the job was one undo entry");
                    config.close();
                    removePlayer(player);
                })
                .thenSucceed();
    }

    //The undo key while a job runs first stops it; the next undo restores the broken part
    @GameTest(environment = "effortlessbuildingexpanded-gametest:balanced_undo_cancel", maxTicks = 300)
    public void undoStopsTheJobFirst(GameTestHelper helper) {
        ServerPlayer player = miner(helper, GameType.SURVIVAL);
        var config = ConfigScope.baseline();
        enable();
        slow();
        List<BlockPos> blocks = area(helper, 256, Blocks.DIRT, 0);

        SophisticatedBuilding.SERVER_BLOCK_PLACER.breakBlocks(player, breakSet(blocks));

        helper.startSequence()
                .thenIdle(20)
                .thenExecute(() -> {
                    expectTrue(helper, SophisticatedBuilding.UNDO_REDO.undo(player), "first undo");
                    expectFalse(helper, running(player), "the first undo stopped the job");
                    expectTrue(helper, airCount(helper, blocks) > 1, "the broken part is still gone after the first undo");
                    expectTrue(helper, SophisticatedBuilding.UNDO_REDO.undo(player), "second undo");
                    expectAll(helper, blocks, Blocks.DIRT);
                    config.close();
                    removePlayer(player);
                })
                .thenSucceed();
    }

    //Farther from the next block than the request's reach + 8: the job pauses; back in range it goes on
    @GameTest(environment = "effortlessbuildingexpanded-gametest:balanced_pause", maxTicks = 300)
    public void tooFarPausesAndGoesOn(GameTestHelper helper) {
        ServerPlayer player = miner(helper, GameType.SURVIVAL);
        var config = ConfigScope.baseline();
        enable();
        slow();
        List<BlockPos> blocks = area(helper, 256, Blocks.DIRT, 0);
        double x = player.getX(), y = player.getY(), z = player.getZ();
        int[] brokenWhenPaused = new int[1];

        SophisticatedBuilding.SERVER_BLOCK_PLACER.breakBlocks(player, breakSet(blocks));

        helper.startSequence()
                .thenIdle(5)
                .thenExecute(() -> player.setPos(x + 500, y, z))
                .thenIdle(2)
                .thenExecute(() -> brokenWhenPaused[0] = airCount(helper, blocks))
                .thenIdle(40)
                .thenExecute(() -> {
                    expectTrue(helper, running(player), "a paused job still runs");
                    expectEquals(helper, "nothing breaks while paused", brokenWhenPaused[0], airCount(helper, blocks));
                    player.setPos(x, y, z);
                })
                .thenIdle(20)
                .thenExecute(() -> {
                    expectTrue(helper, airCount(helper, blocks) > brokenWhenPaused[0], "back in range the job goes on");
                    config.close();
                    removePlayer(player);
                })
                .thenSucceed();
    }

    //Paused for more than 100 ticks: the job stops, the broken part stays undoable
    @GameTest(environment = "effortlessbuildingexpanded-gametest:balanced_pause_stop", maxTicks = 300)
    public void tooFarTooLongStops(GameTestHelper helper) {
        ServerPlayer player = miner(helper, GameType.SURVIVAL);
        var config = ConfigScope.baseline();
        enable();
        slow();
        List<BlockPos> blocks = area(helper, 256, Blocks.DIRT, 0);

        SophisticatedBuilding.SERVER_BLOCK_PLACER.breakBlocks(player, breakSet(blocks));

        helper.startSequence()
                .thenIdle(5)
                .thenExecute(() -> player.setPos(player.getX() + 500, player.getY(), player.getZ()))
                .thenIdle(BreakPacing.MAX_PAUSED_TICKS + 5)
                .thenExecute(() -> {
                    expectFalse(helper, running(player), "the job stopped after 100 paused ticks");
                    expectTrue(helper, hasUndo(player), "an undo entry");
                    config.close();
                    removePlayer(player);
                })
                .thenSucceed();
    }

    //Logout, death and dimension change stop the job at once; nothing breaks afterwards
    @GameTest(environment = "effortlessbuildingexpanded-gametest:balanced_stop_events", maxTicks = 300)
    public void logoutDeathAndDimensionChangeStopTheJob(GameTestHelper helper) {
        var config = ConfigScope.baseline();
        enable();
        slow();
        ServerPlayer leaving = miner(helper, GameType.SURVIVAL);
        List<BlockPos> first = area(helper, 64, Blocks.DIRT, 0);
        SophisticatedBuilding.SERVER_BLOCK_PLACER.breakBlocks(leaving, breakSet(first));
        expectTrue(helper, running(leaving), "first job runs");
        CommonEvents.onPlayerLoggedOut(leaving);
        removePlayer(leaving);
        expectFalse(helper, running(leaving), "logout stops the job");
        int brokenAtLogout = airCount(helper, first);

        ServerPlayer dying = miner(helper, GameType.SURVIVAL);
        List<BlockPos> second = area(helper, 64, Blocks.DIRT, 1);
        ServerPlayer[] traveller = new ServerPlayer[1];
        List<BlockPos> third = area(helper, 64, Blocks.DIRT, 2);
        int[] brokenAtDeath = new int[1];
        int[] brokenAtTravel = new int[1];
        SophisticatedBuilding.SERVER_BLOCK_PLACER.breakBlocks(dying, breakSet(second));

        helper.startSequence()
                .thenIdle(5)
                .thenExecute(() -> {
                    dying.setHealth(0f);
                })
                .thenIdle(2)
                .thenExecute(() -> {
                    expectFalse(helper, running(dying), "death stops the job");
                    expectTrue(helper, hasUndo(dying), "the dead player's undo entry is kept");
                    brokenAtDeath[0] = airCount(helper, second);
                    removePlayer(dying);
                    traveller[0] = miner(helper, GameType.SURVIVAL);
                    SophisticatedBuilding.SERVER_BLOCK_PLACER.breakBlocks(traveller[0], breakSet(third));
                })
                .thenIdle(5)
                .thenExecute(() -> {
                    CommonEvents.onPlayerChangedDimension(traveller[0]);
                    expectFalse(helper, running(traveller[0]), "a dimension change stops the job");
                    brokenAtTravel[0] = airCount(helper, third);
                })
                .thenIdle(20)
                .thenExecute(() -> {
                    try {
                        expectEquals(helper, "nothing breaks after logout", brokenAtLogout, airCount(helper, first));
                        expectEquals(helper, "nothing breaks after death", brokenAtDeath[0], airCount(helper, second));
                        expectEquals(helper, "nothing breaks after a dimension change", brokenAtTravel[0], airCount(helper, third));
                        expectEquals(helper, "running jobs", 0, SophisticatedBuilding.SERVER_BLOCK_PLACER.progressiveBreak().runningCount());
                    } finally {
                        config.close();
                        removePlayer(traveller[0]);
                    }
                })
                .thenSucceed();
    }

    //Protection is checked per block in its turn: a player put into adventure mode mid-job breaks nothing more
    @GameTest(environment = "effortlessbuildingexpanded-gametest:balanced_protection", maxTicks = 300)
    public void protectionIsCheckedPerBlock(GameTestHelper helper) {
        ServerPlayer player = miner(helper, GameType.SURVIVAL);
        var config = ConfigScope.baseline();
        enable();
        slow();
        List<BlockPos> blocks = area(helper, 64, Blocks.DIRT, 0);
        int[] brokenBefore = new int[1];

        SophisticatedBuilding.SERVER_BLOCK_PLACER.breakBlocks(player, breakSet(blocks));

        helper.startSequence()
                .thenIdle(5)
                .thenExecute(() -> {
                    brokenBefore[0] = airCount(helper, blocks);
                    player.setGameMode(GameType.ADVENTURE);
                })
                .thenWaitUntil(() -> expectFalse(helper, running(player), "the job still runs"))
                .thenExecute(() -> {
                    try {
                        //At most the blocks of the tick the game mode changed in
                        expectTrue(helper, airCount(helper, blocks) <= brokenBefore[0] + 1, "blocks broken in adventure mode: "
                                + (airCount(helper, blocks) - brokenBefore[0]));
                    } finally {
                        config.close();
                        removePlayer(player);
                    }
                })
                .thenSucceed();
    }

    //With stopBeforeToolBreaks a tool must have more uses left than a block costs: a pickaxe with uses for 3 blocks
    //mines 3, then the job stops (no usable tool) and the pickaxe is intact
    @GameTest(environment = "effortlessbuildingexpanded-gametest:balanced_stop_before_break", maxTicks = 200)
    public void noToolLeftStopsTheJob(GameTestHelper helper) {
        ServerPlayer player = miner(helper, GameType.SURVIVAL);
        var config = ConfigScope.baseline();
        enable();
        double multiplier = ServerConfig.balancedBreaking.durabilityMultiplier.get();
        ItemStack pickaxe = player.getInventory().getItem(PICKAXE_SLOT);
        pickaxe.setDamageValue(pickaxe.getMaxDamage() - (wear(3, multiplier) + ToolWear.maxUses(multiplier)));
        List<BlockPos> row = stoneRow(helper, 1, 8);

        SophisticatedBuilding.SERVER_BLOCK_PLACER.breakBlocks(player, breakSet(row));

        helper.startSequence()
                .thenWaitUntil(() -> expectFalse(helper, running(player), "the job still runs"))
                .thenIdle(2)
                .thenExecute(() -> {
                    try {
                        expectEquals(helper, "blocks mined", 3, airCount(helper, row));
                        ItemStack left = player.getInventory().getItem(PICKAXE_SLOT);
                        expectTrue(helper, left.is(Items.IRON_PICKAXE), "the pickaxe must not break, found " + left);
                        expectEquals(helper, "pickaxe uses left", ToolWear.maxUses(multiplier), left.getMaxDamage() - left.getDamageValue());
                    } finally {
                        config.close();
                        removePlayer(player);
                    }
                })
                .thenSucceed();
    }

    //Food level 2 mid-job: the job stops
    @GameTest(environment = "effortlessbuildingexpanded-gametest:balanced_food_stop", maxTicks = 200)
    public void lowFoodStopsTheJob(GameTestHelper helper) {
        ServerPlayer player = miner(helper, GameType.SURVIVAL);
        var config = ConfigScope.baseline();
        enable();
        slow();
        List<BlockPos> blocks = area(helper, 64, Blocks.DIRT, 0);
        int[] brokenBefore = new int[1];

        SophisticatedBuilding.SERVER_BLOCK_PLACER.breakBlocks(player, breakSet(blocks));

        helper.startSequence()
                .thenIdle(5)
                .thenExecute(() -> {
                    brokenBefore[0] = airCount(helper, blocks);
                    player.getFoodData().setFoodLevel(BreakPacing.STOP_FOOD_LEVEL);
                })
                .thenIdle(3)
                .thenExecute(() -> {
                    try {
                        expectFalse(helper, running(player), "the job stopped for hunger");
                        expectEquals(helper, "no block after the food fell", brokenBefore[0], airCount(helper, blocks));
                    } finally {
                        config.close();
                        removePlayer(player);
                    }
                })
                .thenSucceed();
    }

    //The server-wide limit is shared by two jobs in turn: with 4 per tick, both jobs go on, together at most 4 per tick
    @GameTest(environment = "effortlessbuildingexpanded-gametest:balanced_server_cap", maxTicks = 200)
    public void serverWideLimitIsShared(GameTestHelper helper) {
        var config = ConfigScope.baseline();
        enable();
        fabricValue(ServerConfig.breakPacing.ticksPerUnit).set(0.0); //one tick each: only the limits pace them
        fabricValue(ServerConfig.breakPacing.maxBlocksPerTickServer).set(4);
        ServerPlayer first = miner(helper, GameType.SURVIVAL);
        ServerPlayer second = miner(helper, GameType.SURVIVAL);
        List<BlockPos> firstBlocks = area(helper, 40, Blocks.DIRT, 0);
        List<BlockPos> secondBlocks = area(helper, 40, Blocks.DIRT, 1);
        long start = helper.getLevel().getGameTime();

        SophisticatedBuilding.SERVER_BLOCK_PLACER.breakBlocks(first, breakSet(firstBlocks));
        SophisticatedBuilding.SERVER_BLOCK_PLACER.breakBlocks(second, breakSet(secondBlocks));

        helper.startSequence()
                .thenIdle(4)
                .thenExecute(() -> {
                    try {
                        long ticks = helper.getLevel().getGameTime() - start;
                        int a = airCount(helper, firstBlocks);
                        int b = airCount(helper, secondBlocks);
                        expectTrue(helper, a + b <= 2 + 4 * (ticks + 1), "broken " + (a + b) + " in " + ticks + " ticks with a limit of 4");
                        expectTrue(helper, a > 1 && b > 1, "both jobs go on: " + a + " and " + b);
                    } finally {
                        config.close();
                        removePlayer(first);
                        removePlayer(second);
                    }
                })
                .thenSucceed();
    }

    //Two one-block breaks right after each other: both are vanilla-like (cost 1, normal exhaustion, no job)
    @GameTest(environment = "effortlessbuildingexpanded-gametest:balanced_one_block", maxTicks = 200)
    public void oneBlockOperationsAreExempt(GameTestHelper helper) {
        ServerPlayer player = miner(helper, GameType.SURVIVAL);
        var config = ConfigScope.baseline();
        enable();
        double exhaustion = ServerConfig.survivalBreaking.exhaustionPerBlock.get();
        List<BlockPos> first = stoneRow(helper, 1, 1);
        List<BlockPos> second = stoneRow(helper, 3, 1);

        //One break at a time per player: the second operation is sent once the first is done
        SophisticatedBuilding.SERVER_BLOCK_PLACER.breakBlocks(player, breakSet(first));
        expectEquals(helper, "one-block operations scheduled", 1, scheduled(player));
        expectFalse(helper, running(player), "no job for one block");

        helper.startSequence()
                .thenWaitUntil(() -> expectAll(helper, first, Blocks.AIR))
                .thenExecute(() -> SophisticatedBuilding.SERVER_BLOCK_PLACER.breakBlocks(player, breakSet(second)))
                .thenWaitUntil(() -> {
                    expectAll(helper, first, Blocks.AIR);
                    expectAll(helper, second, Blocks.AIR);
                })
                .thenExecute(() -> {
                    try {
                        expectEquals(helper, "pickaxe damage (one per block)", 2, pickaxeDamage(player));
                        expectExhaustion(helper, player, 2 * exhaustion);
                    } finally {
                        config.close();
                        removePlayer(player);
                    }
                })
                .thenSucceed();
    }

    //Creative breaking is applied at once, without a job
    @GameTest(environment = "effortlessbuildingexpanded-gametest:balanced_creative")
    public void creativeIsInstant(GameTestHelper helper) {
        ServerPlayer player = miner(helper, GameType.CREATIVE);
        try (var config = ConfigScope.baseline()) {
            enable();
            List<BlockPos> first = area(helper, 256, Blocks.STONE, 0);
            SophisticatedBuilding.SERVER_BLOCK_PLACER.breakBlocks(player, breakSet(first));
            expectAll(helper, first, Blocks.AIR);
            expectFalse(helper, running(player), "no job in creative");

            List<BlockPos> second = stoneRow(helper, 1, 3);
            SophisticatedBuilding.SERVER_BLOCK_PLACER.breakBlocks(player, breakSet(second));
            expectAll(helper, second, Blocks.AIR);
        } finally {
            removePlayer(player);
        }
        helper.succeed();
    }

    //With stopBeforeToolBreaks a tool must have more uses left than a block costs: multiplier + 1 uses left mine one block (multiplier uses)
    //and the other block is skipped instead of breaking the pickaxe. Which of the two is mined first is not fixed: a
    //BlockSet is a HashMap by absolute position, and the test structure's position changes from run to run.
    @GameTest(environment = "effortlessbuildingexpanded-gametest:balanced_stop_before_break", maxTicks = 200)
    public void multiplierNeverBreaksTheTool(GameTestHelper helper) {
        ServerPlayer player = miner(helper, GameType.SURVIVAL);
        var config = ConfigScope.baseline();
        enable();
        double multiplier = ServerConfig.balancedBreaking.durabilityMultiplier.get();
        int maxUses = ToolWear.maxUses(multiplier);
        ItemStack pickaxe = player.getInventory().getItem(PICKAXE_SLOT);
        pickaxe.setDamageValue(pickaxe.getMaxDamage() - (maxUses + 1));
        List<BlockPos> row = stoneRow(helper, 1, 2);

        SophisticatedBuilding.SERVER_BLOCK_PLACER.breakBlocks(player, breakSet(row));

        helper.startSequence()
                .thenWaitUntil(() -> expectTrue(helper, airCount(helper, row) > 0, "waiting for the first mined block"))
                .thenIdle(2)
                .thenExecute(() -> {
                    try {
                        expectEquals(helper, "blocks mined (the other one needs more uses than are left)", 1, airCount(helper, row));
                        ItemStack left = player.getInventory().getItem(PICKAXE_SLOT);
                        expectTrue(helper, left.is(Items.IRON_PICKAXE), "the pickaxe must not break, found " + left);
                        expectEquals(helper, "pickaxe uses left", maxUses + 1 - wear(1, multiplier), left.getMaxDamage() - left.getDamageValue());
                    } finally {
                        config.close();
                        removePlayer(player);
                    }
                })
                .thenSucceed();
    }

    //Survival replace mining 2 blocks is a balanced operation too: it runs as a job, the mined blocks cost the multiplier
    @GameTest(environment = "effortlessbuildingexpanded-gametest:balanced_replace", maxTicks = 200)
    public void survivalReplaceMiningIsBalanced(GameTestHelper helper) {
        ServerPlayer player = miner(helper, GameType.SURVIVAL);
        player.getInventory().setItem(1, new ItemStack(Items.DIRT, 2));
        player.getInventory().setSelectedSlot(1); //placed items must be held
        var config = ConfigScope.baseline();
        enable();
        fabricValue(ServerConfig.survivalReplace.enabled).set(true);
        double multiplier = ServerConfig.balancedBreaking.durabilityMultiplier.get();
        List<BlockPos> row = stoneRow(helper, 1, 2);

        SophisticatedBuilding.SERVER_BLOCK_PLACER.placeBlocksDelayed(player, set(
                place(row.get(0), Blocks.DIRT.defaultBlockState()), place(row.get(1), Blocks.DIRT.defaultBlockState())),
                helper.getLevel().getGameTime());
        expectTrue(helper, running(player) || airCount(helper, row) == 0, "the replace runs as a job");

        helper.startSequence()
                .thenWaitUntil(() -> expectAll(helper, row, Blocks.DIRT))
                .thenExecute(() -> {
                    try {
                        expectEquals(helper, "pickaxe damage (2 mined blocks x " + multiplier + ")", wear(2, multiplier), pickaxeDamage(player));
                        expectEquals(helper, "dirt left", 0, count(player, Items.DIRT));
                        expectTrue(helper, hasUndo(player), "an undo entry");
                    } finally {
                        config.close();
                        removePlayer(player);
                    }
                })
                .thenSucceed();
    }
}
