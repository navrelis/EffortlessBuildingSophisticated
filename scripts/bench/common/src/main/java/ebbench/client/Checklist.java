package ebbench.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import ebbench.Bench;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.Field;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Feature checklist (ebbench.checklist=true): the same player path as the benchmark, but each check asserts an
 * outcome and writes one line to checklist.jsonl.
 */
final class Checklist {
    private static final Minecraft mc = Minecraft.getInstance();
    private static final Scenario FLOOR = Scenario.ALL.get(0);
    private static final Scenario FLOOR_BREAK = Scenario.ALL.get(1);
    private static final Scenario FLOOR_SURVIVAL = Scenario.ALL.get(6);

    private Checklist() {
    }

    static void run(ModAdapter adapter) throws Exception {
        for (String mode : List.of("LINE", "WALL", "FLOOR", "CUBE", "DIAGONAL_LINE", "DIAGONAL_WALL", "SLOPE_FLOOR", "CIRCLE",
                "CYLINDER", "SPHERE", "PYRAMID", "CONE", "TERRAIN_MOUND")) {
            boolean has = adapter.hasMode(mode);
            write(adapter, "build_mode." + mode, has, has ? "in the build mode enum (radial menu)" : "no such build mode");
        }
        boolean thickness = adapter.hasLineThickness();
        write(adapter, "line_thickness_option", thickness, thickness ? "LINE offers a thickness option" : "LINE has no thickness option");

        JsonObject r = build(adapter, FLOOR, "adventure", "");
        write(adapter, "adventure_mode_refused", r.get("placed").getAsInt() == 0, "adventure player, 1024 block floor: placed " + r.get("placed"));

        if (isNeoForge()) {
            r = build(adapter, FLOOR, "creative", "protect");
            write(adapter, "place_event_cancel_respected", r.get("placed").getAsInt() == 0,
                    "NeoForge BlockEvent.EntityPlaceEvent cancelled in the box: placed " + r.get("placed") + " of 1024");
        }
        r = build(adapter, FLOOR_BREAK, "creative", "protect");
        write(adapter, "break_event_cancel_respected", r.get("placed").getAsInt() == 0,
                (isNeoForge() ? "NeoForge BlockEvent.BreakEvent" : "Fabric API PlayerBlockBreakEvents.BEFORE")
                        + " refused in the box: broken " + r.get("placed") + " of 1024");

        r = build(adapter, FLOOR_SURVIVAL, "survival", "");
        int[] placed = probe("placed");
        undoRedo(adapter, "undo");
        int[] undone = probe("undone");
        undoRedo(adapter, "redo");
        int[] redone = probe("redone");
        boolean ok = placed[0] == 1024 && placed[1] == 64 && undone[0] == 0 && undone[1] == 1088 && redone[0] == 1024 && redone[1] == 64;
        write(adapter, "survival_undo_redo_refund", ok, "survival floor, 1088 stone: after place " + placed[0] + " blocks/" + placed[1]
                + " stone, after undo " + undone[0] + "/" + undone[1] + ", after redo " + redone[0] + "/" + redone[1]);
    }

    private static boolean isNeoForge() {
        try {
            Class.forName("net.neoforged.fml.loading.FMLLoader", false, Checklist.class.getClassLoader());
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    private static JsonObject build(ModAdapter adapter, Scenario s, String gameMode, String flags) throws Exception {
        String id = "check-" + s.name() + "-" + gameMode + "-" + flags;
        BenchClient.serverLine = null;
        BenchClient.run(() -> {
            if (mc.screen != null) mc.setScreen(null);
            mc.player.getInventory().selected = 0;
        });
        String cmd = s.beginCommand(id).replace(s.survival() ? " survival " : " creative ", " " + gameMode + " ")
                + " " + (flags.isEmpty() ? "none" : flags) + " 200";
        BenchClient.command(cmd);
        BenchClient.waitUntil(60_000, () -> ("READY " + id).equals(BenchClient.serverLine));
        BenchClient.serverLine = null;
        BenchClient.run(() -> {
            try {
                adapter.setBuildMode(s.mode());
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        });
        BenchClient.waitTicks(10);
        KeyMapping key = s.place() ? mc.options.keyUse : mc.options.keyAttack;
        List<Vec3> targets = s.targets();
        BenchClient.aim(targets.get(0));
        BenchClient.waitTicks(5);
        for (int i = 0; i < targets.size(); i++) {
            if (i > 0) {
                BenchClient.aim(targets.get(i));
                BenchClient.waitTicks(5);
            }
            BenchClient.click(key);
            BenchClient.waitTicks(5);
        }
        BenchClient.waitUntil(120_000, () -> BenchClient.serverLine != null && BenchClient.serverLine.startsWith("DONE "));
        JsonObject server = JsonParser.parseString(BenchClient.serverLine.substring(5)).getAsJsonObject();
        BenchClient.serverLine = null;
        return server;
    }

    /** blocks in the floor box, stone in the inventory (server side) */
    private static int[] probe(String tag) throws Exception {
        Scenario s = FLOOR_SURVIVAL;
        BenchClient.serverLine = null;
        BenchClient.command("ebbench probe " + tag + " " + s.min().getX() + " " + s.min().getY() + " " + s.min().getZ() + " "
                + s.max().getX() + " " + s.max().getY() + " " + s.max().getZ());
        BenchClient.waitUntil(30_000, () -> BenchClient.serverLine != null && BenchClient.serverLine.startsWith("PROBE " + tag));
        String[] p = BenchClient.serverLine.split(" ");
        BenchClient.serverLine = null;
        return new int[]{Integer.parseInt(p[2]), Integer.parseInt(p[3])};
    }

    /** Presses the mod's own undo or redo key mapping for one tick (click count and held state, as a key press does). */
    private static void undoRedo(ModAdapter adapter, String what) throws Exception {
        KeyMapping mapping = BenchClient.get(() -> {
            for (KeyMapping k : mc.options.keyMappings) {
                String name = k.getName().toLowerCase();
                if ((name.contains("effortlessbuilding") || name.contains("sophisticatedbuilding")) && name.contains(what)) return k;
            }
            throw new IllegalStateException("no " + what + " key mapping of " + adapter.mod);
        });
        BenchClient.run(() -> {
            try {
                Field count = KeyMapping.class.getDeclaredField("clickCount");
                count.setAccessible(true);
                count.setInt(mapping, count.getInt(mapping) + 1);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
            mapping.setDown(true);
        });
        BenchClient.waitTicks(1);
        BenchClient.run(() -> mapping.setDown(false));
        BenchClient.waitTicks(40);
    }

    private static void write(ModAdapter adapter, String check, boolean pass, String detail) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("label", System.getProperty("ebbench.label", ""));
        m.put("mod", adapter.mod);
        m.put("check", check);
        m.put("pass", pass);
        m.put("detail", detail);
        Bench.appendJsonLine("checklist.jsonl", m);
        Bench.LOGGER.info("ebbench check {}: {} ({})", check, pass, detail);
    }
}
