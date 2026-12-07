package ebbench.server;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import ebbench.Bench;
import io.netty.channel.Channel;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Server half of the benchmark: prepares a scenario on "/ebbench begin ...", then measures, tick by tick, the server's
 * work (tick time plus the tasks, e.g. packets, run before the tick), the tick interval, how many of the expected
 * blocks are in the world, and the traffic of the player's connection. When the build is complete (plus a settle
 * time) it sends the result to the client as a system chat line. Mod-neutral: it only looks at the world.
 */
public final class BenchServer {
    static final int SETUP_TICKS = 20;
    static final int IDLE_TICKS = 10;
    static final int SETTLE_TICKS = 40;
    static final int TIMEOUT_TICKS = 1200;

    static MinecraftServer server;
    static final Map<UUID, NetCounter> COUNTERS = new ConcurrentHashMap<>();

    // tick timing (server thread only)
    static boolean inTick;
    static long tickStart, lastTickStart, taskNanos;

    static Run run;
    static int timeoutTicks = TIMEOUT_TICKS;
    /** Checklist: positions in this box are refused by the loader's place/break event (as a protection mod would). */
    public static volatile net.minecraft.world.level.levelgen.structure.BoundingBox protectedBox;

    public static boolean isProtected(BlockPos pos) {
        var box = protectedBox;
        return box != null && box.isInside(pos);
    }

    private BenchServer() {
    }

    public static void onPlayerJoin(MinecraftServer srv, ServerPlayer player, Channel channel) {
        srv.getPlayerList().op(player.getGameProfile());
        if (channel != null) COUNTERS.put(player.getUUID(), NetCounter.install(channel));
        Bench.LOGGER.info("ebbench: {} joined, op, traffic counter {}", player.getGameProfile().getName(), channel != null);
    }

    public static void onTaskTime(long nanos) {
        if (!inTick) taskNanos += nanos;
    }

    public static void onTickStart(MinecraftServer srv) {
        server = srv;
        inTick = true;
        lastTickStart = tickStart;
        tickStart = System.nanoTime();
    }

    public static void onTickEnd() {
        long end = System.nanoTime();
        inTick = false;
        double busyMs = (end - tickStart + taskNanos) / 1e6;
        double intervalMs = lastTickStart == 0 ? 0 : (tickStart - lastTickStart) / 1e6;
        taskNanos = 0;
        if (run != null) run.tick(busyMs, intervalMs);
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("ebbench").requires(s -> s.hasPermission(2))
                .then(Commands.argument("args", StringArgumentType.greedyString()).executes(ctx -> {
                    String[] a = StringArgumentType.getString(ctx, "args").trim().split("\\s+");
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    switch (a[0]) {
                        case "begin" -> begin(player, a);
                        case "probe" -> probe(player, a);
                        case "stop" -> player.server.halt(false);
                        default -> throw new IllegalArgumentException(a[0]);
                    }
                    return 1;
                })));
    }

    static void command(String command) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
    }

    /** begin id place|break x0 y0 z0 x1 y1 z1 creative|survival feetX feetY feetZ */
    /** probe id x0 y0 z0 x1 y1 z1: how many blocks of the box are not air, and how much stone the player holds. */
    static void probe(ServerPlayer player, String[] a) {
        BlockPos min = new BlockPos(Integer.parseInt(a[2]), Integer.parseInt(a[3]), Integer.parseInt(a[4]));
        BlockPos max = new BlockPos(Integer.parseInt(a[5]), Integer.parseInt(a[6]), Integer.parseInt(a[7]));
        int blocks = 0;
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) if (!player.serverLevel().getBlockState(pos).isAir()) blocks++;
        int stone = player.getInventory().countItem(Items.STONE);
        player.sendSystemMessage(Component.literal(Bench.CHAT_PREFIX + "PROBE " + a[1] + " " + blocks + " " + stone));
    }

    static void begin(ServerPlayer player, String[] a) {
        String id = a[1];
        boolean place = a[2].equals("place");
        BlockPos min = new BlockPos(Integer.parseInt(a[3]), Integer.parseInt(a[4]), Integer.parseInt(a[5]));
        BlockPos max = new BlockPos(Integer.parseInt(a[6]), Integer.parseInt(a[7]), Integer.parseInt(a[8]));
        boolean survival = a[9].equals("survival");
        double fx = Double.parseDouble(a[10]), fy = Double.parseDouble(a[11]), fz = Double.parseDouble(a[12]);
        // optional (checklist, undo): flags (protect, keep), timeout in ticks
        String flags = a.length > 13 ? a[13] : "";
        timeoutTicks = a.length > 14 ? Integer.parseInt(a[14]) : TIMEOUT_TICKS;
        if (flags.contains("keep")) {
            // measure only (the undo of an earlier build): world, player and the mod's state stay as they are
            run = new Run(id, place, min, max, player, survival);
            return;
        }

        for (String rule : List.of("doDaylightCycle false", "doWeatherCycle false", "doMobSpawning false", "randomTickSpeed 0", "doTileDrops false"))
            command("gamerule " + rule);
        command("time set noon");

        ServerLevel level = player.serverLevel();
        // every scenario starts from the same empty area (leftovers of the previous one removed), break scenarios with the box filled
        for (BlockPos pos : BlockPos.betweenClosed(new BlockPos(-4, -60, -4), new BlockPos(50, -10, 50))) level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2 | 16);
        if (!place) for (BlockPos pos : BlockPos.betweenClosed(min, max)) level.setBlock(pos, Blocks.STONE.defaultBlockState(), 2 | 16);

        player.setGameMode(a[9].equals("adventure") ? GameType.ADVENTURE : survival ? GameType.SURVIVAL : GameType.CREATIVE);
        protectedBox = flags.contains("protect") ? net.minecraft.world.level.levelgen.structure.BoundingBox.fromCorners(min, max) : null;
        if (survival && server.getCommands().getDispatcher().getRoot().getChild("powerlevel") != null) {
            // Effortless Building Remastered: survival building needs power level 3 for a 32 x 32 floor (2048 blocks, 32 per axis)
            command("powerlevel set " + player.getGameProfile().getName() + " 3");
        }
        player.getAbilities().mayfly = true;
        player.getAbilities().flying = true;
        player.onUpdateAbilities();
        player.getAttribute(Attributes.BLOCK_INTERACTION_RANGE).setBaseValue(64);
        player.getInventory().clearContent();
        int stacks = survival ? 17 : 1;
        for (int i = 0; i < stacks; i++) player.getInventory().setItem(i, new ItemStack(Items.STONE, 64));
        player.getInventory().selected = 0;
        player.inventoryMenu.broadcastChanges();
        player.connection.teleport(fx, fy, fz, player.getYRot(), player.getXRot());
        player.setDeltaMovement(0, 0, 0);

        run = new Run(id, place, min, max, player, survival);
    }

    static final class Run {
        final String id;
        final boolean place, survival;
        final BlockPos min, max;
        final ServerPlayer player;
        final int total;
        int age, armedAt = -1, firstChange = -1, complete = -1;
        long completeEpochMs;
        double heapBeforeMiB;
        final List<double[]> ticks = new ArrayList<>(); // busyMs, intervalMs, progress (after arming)
        final List<Double> idle = new ArrayList<>();

        Run(String id, boolean place, BlockPos min, BlockPos max, ServerPlayer player, boolean survival) {
            this.id = id;
            this.place = place;
            this.min = min;
            this.max = max;
            this.player = player;
            this.survival = survival;
            this.total = (max.getX() - min.getX() + 1) * (max.getY() - min.getY() + 1) * (max.getZ() - min.getZ() + 1);
        }

        int progress() {
            ServerLevel level = player.serverLevel();
            int n = 0;
            for (BlockPos pos : BlockPos.betweenClosed(min, max)) if (level.getBlockState(pos).isAir() != place) n++;
            return n;
        }

        void tick(double busyMs, double intervalMs) {
            age++;
            if (armedAt < 0) {
                if (age == SETUP_TICKS) heapBeforeMiB = Bench.usedHeapAfterGcMiB();
                if (age > SETUP_TICKS) idle.add(busyMs);
                if (age == SETUP_TICKS + IDLE_TICKS) {
                    armedAt = age;
                    player.sendSystemMessage(Component.literal(Bench.CHAT_PREFIX + "READY " + id));
                    NetCounter counter = COUNTERS.get(player.getUUID());
                    if (counter != null) counter.reset();
                }
                return;
            }
            int p = progress();
            ticks.add(new double[]{busyMs, intervalMs, p});
            int index = ticks.size() - 1;
            if (firstChange < 0 && p > 0) firstChange = index;
            if (complete < 0 && p == total) {
                complete = index;
                completeEpochMs = System.currentTimeMillis();
            }
            boolean settled = complete >= 0 && index >= complete + SETTLE_TICKS;
            if (settled || index >= timeoutTicks) finish(p);
        }

        void finish(int progress) {
            run = null;
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("id", id);
            r.put("total", total);
            r.put("placed", progress);
            r.put("complete", complete >= 0);
            r.put("completeEpochMs", completeEpochMs);
            r.put("firstChangeTick", firstChange);
            r.put("completeTick", complete);
            int from = Math.max(0, firstChange - 1);
            int to = complete >= 0 ? complete : ticks.size() - 1;
            double peak = 0, sum = 0, maxInterval = 0;
            int over50 = 0;
            for (int i = from; i <= to && i >= 0; i++) {
                double busy = ticks.get(i)[0];
                peak = Math.max(peak, busy);
                sum += busy;
                if (busy > 50) over50++;
            }
            for (int i = from; i <= Math.min(to + 1, ticks.size() - 1) && i >= 0; i++) maxInterval = Math.max(maxInterval, ticks.get(i)[1]);
            int n = Math.max(1, to - from + 1);
            r.put("windowTicks", firstChange < 0 ? 0 : n);
            r.put("peakTickMs", peak);
            r.put("meanTickMs", sum / n);
            r.put("workMs", sum);
            r.put("ticksOver50ms", over50);
            r.put("maxTickIntervalMs", maxInterval);
            r.put("idleTickMs", idle.stream().mapToDouble(Double::doubleValue).average().orElse(0));
            r.put("ticks", ticks);
            NetCounter counter = COUNTERS.get(player.getUUID());
            if (counter != null) r.put("net", counter.snapshot());
            r.put("heapBeforeMiB", heapBeforeMiB);
            r.put("heapAfterMiB", Bench.usedHeapAfterGcMiB());
            player.sendSystemMessage(Component.literal(Bench.CHAT_PREFIX + "DONE " + Bench.GSON.toJson(r)));
        }
    }
}
