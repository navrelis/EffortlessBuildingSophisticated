package ebbench.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.InputConstants;
import ebbench.Bench;
import net.minecraft.SharedConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/**
 * Client half of the benchmark. A driver thread plays every scenario like a player: picks the build mode, aims with
 * the crosshair and clicks through the vanilla key mappings (the path both mods listen on), while the render loop's
 * frame times are recorded and the client world is watched until the whole build is visible. The server half measures
 * the rest and sends it back; one JSON line per run goes to client-results.jsonl.
 */
public final class BenchClient {
    static final Minecraft mc = Minecraft.getInstance();
    static volatile long ticks;
    static long lastFrame;
    static FrameRecorder recorder;
    static volatile Scenario watching;
    static volatile long visibleEpochMs;
    static volatile String serverLine;
    static boolean windowDone;

    private BenchClient() {
    }

    public static void start() {
        Thread t = new Thread(BenchClient::drive, "ebbench-driver");
        t.setDaemon(true);
        t.start();
    }

    // ---- hooks (client thread) ----

    public static void onFrame() {
        long now = System.nanoTime();
        if (lastFrame != 0 && recorder != null) recorder.frame((now - lastFrame) / 1e6);
        lastFrame = now;
    }

    public static void onClientTick() {
        ticks++;
        if (!windowDone && mc.getWindow() != null) {
            windowDone = true;
            Bench.LOGGER.info("ebbench window: {}", ClientWindow.muteAndMoveAside(mc));
        }
        Scenario s = watching;
        if (s != null && mc.level != null && visibleEpochMs == 0 && complete(mc.level, s)) visibleEpochMs = System.currentTimeMillis();
    }

    /** @return true to swallow the chat line (bench lines are never shown, so the chat does not cost frames) */
    public static boolean onSystemMessage(String text) {
        if (!text.startsWith(Bench.CHAT_PREFIX)) return false;
        serverLine = text.substring(Bench.CHAT_PREFIX.length());
        return true;
    }

    static boolean complete(Level level, Scenario s) {
        for (BlockPos pos : BlockPos.betweenClosed(s.min(), s.max())) if (level.getBlockState(pos).isAir() == s.place()) return false;
        return true;
    }

    // ---- driver thread ----

    static void drive() {
        try {
            waitUntil(600_000, () -> mc.player != null && mc.level != null && mc.screen == null && mc.getConnection() != null);
            waitTicks(100);
            run(() -> {
                mc.options.pauseOnLostFocus = false;
                mc.options.framerateLimit().set(260);
                mc.options.enableVsync().set(false);
                mc.getWindow().updateVsync(false);
                mc.options.renderDistance().set(8);
            });
            ModAdapter adapter = get(ModAdapter::detect);
            int runs = Integer.parseInt(System.getProperty("ebbench.runs", "5"));
            String only = System.getProperty("ebbench.scenarios", "all");
            List<Scenario> scenarios = new ArrayList<>();
            for (Scenario s : Scenario.ALL) if (only.equals("all") || only.equals(s.suite()) || List.of(only.split("[,; ]+")).contains(s.name())) scenarios.add(s);
            Bench.LOGGER.info("ebbench: mod {}, {} scenarios, 1 warm-up + {} runs", adapter.mod, scenarios.size(), runs);
            if (Boolean.getBoolean("ebbench.checklist")) Checklist.run(adapter);
            else for (int r = 0; r <= runs; r++) {
                for (Scenario s : scenarios) runScenario(adapter, s, r);
            }
            command("ebbench stop");
            waitTicks(40);
        } catch (Throwable t) {
            Bench.LOGGER.error("ebbench driver failed", t);
            Bench.appendJsonLine("client-results.jsonl", Map.of("error", String.valueOf(t)));
        }
        mc.execute(mc::stop);
    }

    static void runScenario(ModAdapter adapter, Scenario s, int run) throws Exception {
        String id = s.name() + "#" + run;
        Bench.LOGGER.info("ebbench: {}", id);
        serverLine = null;
        run(() -> {
            if (mc.screen != null) mc.setScreen(null);
            mc.player.getInventory().selected = 0;
        });
        // beyond the original's limits it is expected to build nothing: a short timeout instead of the full minute
        boolean refused = s.kind() == Scenario.Kind.OURS_ONLY && adapter.mod.equals("original");
        command(refused ? s.beginCommand(id, s.place(), "none", 100) : s.beginCommand(id));
        waitUntil(60_000, () -> ("READY " + id).equals(serverLine));
        serverLine = null;
        run(() -> {
            try {
                adapter.setBuildMode(s.mode());
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        });
        waitTicks(10);
        List<Vec3> targets = s.targets();
        KeyMapping key = s.place() ? mc.options.keyUse : mc.options.keyAttack;
        boolean undo = s.kind() == Scenario.Kind.UNDO;
        Scenario m = s; // what is measured: the scenario itself, or for UNDO its removal after it was built

        Map<String, Object> frames = new LinkedHashMap<>();
        aim(targets.get(0));
        waitTicks(5);
        if (undo) {
            // build first (not measured), then measure the mod's own undo of it
            for (int i = 0; i < targets.size(); i++) {
                if (i > 0) {
                    aim(targets.get(i));
                    waitTicks(5);
                }
                click(key);
                waitTicks(5);
            }
            waitUntil(120_000, () -> serverLine != null && serverLine.startsWith("DONE "));
            serverLine = null;
            m = new Scenario(s.name(), s.mode(), false, false, s.min(), s.max(), s.feet());
            command(m.beginCommand(id + "-undo", false, "keep", 0));
            waitUntil(60_000, () -> ("READY " + id + "-undo").equals(serverLine));
            serverLine = null;
            frames.put("idle", record(20));
        } else {
            frames.put("idle", record(20));
            for (int i = 0; i < targets.size() - 1; i++) {
                click(key);
                waitTicks(5);
                aim(targets.get(i + 1));
                waitTicks(5);
            }
            frames.put("preview", record(40));
        }
        final Scenario measured = m;

        FrameRecorder placing = new FrameRecorder();
        visibleEpochMs = 0;
        long clickEpochMs = get(() -> {
            watching = measured;
            recorder = placing;
            placing.start();
            long now = System.currentTimeMillis();
            if (undo) {
                try {
                    adapter.undo(mc.player);
                } catch (ReflectiveOperationException e) {
                    throw new RuntimeException(e);
                }
            } else pressKey(key);
            return now;
        });
        long pressedAt = ticks;
        waitUntil(5_000, () -> ticks > pressedAt);
        if (!undo) run(() -> KeyMapping.set(InputConstants.getKey(key.saveString()), false));
        boolean visible = waitUntilQuietly(refused ? 5_000 : 60_000, () -> visibleEpochMs != 0);
        waitTicks(20);
        run(placing::stop);
        watching = null;
        frames.put("placing", placing.stats());

        waitUntil(120_000, () -> serverLine != null && serverLine.startsWith("DONE "));
        JsonObject server = JsonParser.parseString(serverLine.substring(5)).getAsJsonObject();
        serverLine = null;

        Map<String, Object> r = new LinkedHashMap<>();
        r.put("label", System.getProperty("ebbench.label", ""));
        r.put("mod", adapter.mod);
        r.put("minecraft", SharedConstants.getCurrentVersion().getName());
        r.put("scenario", s.name());
        r.put("run", run);
        r.put("warmup", run == 0);
        r.put("blocks", s.total());
        r.put("clientVisible", visible);
        r.put("clientVisibleMs", visible ? visibleEpochMs - clickEpochMs : -1);
        long completeEpoch = server.get("completeEpochMs").getAsLong();
        r.put("serverCompleteMs", server.get("complete").getAsBoolean() ? completeEpoch - clickEpochMs : -1);
        r.put("frames", frames);
        r.put("server", server);
        Bench.appendJsonLine("client-results.jsonl", r);
        waitTicks(20);
    }

    static Map<String, Object> record(int forTicks) throws Exception {
        FrameRecorder f = new FrameRecorder();
        run(() -> {
            recorder = f;
            f.start();
        });
        waitTicks(forTicks);
        run(f::stop);
        return f.stats();
    }

    static void aim(Vec3 target) throws Exception {
        run(() -> {
            LocalPlayer player = mc.player;
            Vec3 eye = player.getEyePosition();
            double dx = target.x - eye.x, dy = target.y - eye.y, dz = target.z - eye.z;
            float yaw = Mth.wrapDegrees((float) (Mth.atan2(dz, dx) * Mth.RAD_TO_DEG) - 90.0F);
            float pitch = Mth.wrapDegrees((float) (-(Mth.atan2(dy, Math.sqrt(dx * dx + dz * dz)) * Mth.RAD_TO_DEG)));
            player.setYRot(yaw);
            player.setXRot(pitch);
            player.yRotO = yaw;
            player.xRotO = pitch;
            player.setYHeadRot(yaw);
            player.yHeadRotO = yaw;
            player.yBodyRot = yaw;
        });
    }

    /** Client thread: the mouse button goes down (KeyMapping#set + #click, as MouseHandler does). */
    static void pressKey(KeyMapping mapping) {
        InputConstants.Key key = InputConstants.getKey(mapping.saveString());
        KeyMapping.set(key, true);
        KeyMapping.click(key);
    }

    /** A click held for one client tick. */
    static void click(KeyMapping mapping) throws Exception {
        run(() -> pressKey(mapping));
        long at = ticks;
        waitUntil(5_000, () -> ticks > at);
        run(() -> KeyMapping.set(InputConstants.getKey(mapping.saveString()), false));
        waitTicks(1);
    }

    static void command(String command) throws Exception {
        run(() -> mc.player.connection.sendCommand(command));
    }

    static void run(Runnable action) throws Exception {
        get(() -> {
            action.run();
            return null;
        });
    }

    interface ThrowingSupplier<T> {
        T get() throws Exception;
    }

    static <T> T get(ThrowingSupplier<T> action) throws Exception {
        CompletableFuture<T> f = new CompletableFuture<>();
        mc.execute(() -> {
            try {
                f.complete(action.get());
            } catch (Throwable t) {
                f.completeExceptionally(t);
            }
        });
        return f.get(60, TimeUnit.SECONDS);
    }

    static void waitTicks(int n) throws InterruptedException {
        long target = ticks + n;
        waitUntil(n * 1000L + 30_000, () -> ticks >= target);
    }

    static void waitUntil(long timeoutMs, BooleanSupplier condition) throws InterruptedException {
        if (!waitUntilQuietly(timeoutMs, condition)) throw new IllegalStateException("timeout after " + timeoutMs + " ms");
    }

    static boolean waitUntilQuietly(long timeoutMs, BooleanSupplier condition) throws InterruptedException {
        long end = System.currentTimeMillis() + timeoutMs;
        while (!condition.getAsBoolean()) {
            if (System.currentTimeMillis() > end) return false;
            Thread.sleep(2);
        }
        return true;
    }
}
