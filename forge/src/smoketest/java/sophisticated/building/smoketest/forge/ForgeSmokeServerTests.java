package sophisticated.building.smoketest.forge;

import net.minecraftforge.gametest.GameTestHolder;
import sophisticated.building.SophisticatedBuilding;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import sophisticated.building.smoketest.server.ServerScenarios;

/**
 * The server smoke scenarios as Forge game tests (runSmokeServer). No Sophisticated Backpacks on Forge 1.21.1, so no
 * sb_ tests.
 * Method names are the check names with the first '_' for '.'; each test has its own batch so they run one after
 * the other.
 */
@GameTestHolder(SophisticatedBuilding.MODID)
public final class ForgeSmokeServerTests {

    @GameTest(template = "effortlessbuildingremastered:smoketest_empty", batch = "smoke_1", timeoutTicks = ServerScenarios.TIMEOUT_TICKS)
    public static void server_place_line_survival(GameTestHelper helper) {
        ServerScenarios.server_place_line_survival(helper);
    }

    @GameTest(template = "effortlessbuildingremastered:smoketest_empty", batch = "smoke_2", timeoutTicks = ServerScenarios.TIMEOUT_TICKS)
    public static void server_undo_redo(GameTestHelper helper) {
        ServerScenarios.server_undo_redo(helper);
    }

    @GameTest(template = "effortlessbuildingremastered:smoketest_empty", batch = "smoke_merge", timeoutTicks = ServerScenarios.TIMEOUT_TICKS)
    public static void server_merge_undo_refund(GameTestHelper helper) {
        ServerScenarios.server_merge_undo_refund(helper);
    }

    @GameTest(template = "effortlessbuildingremastered:smoketest_empty", batch = "smoke_refused", timeoutTicks = ServerScenarios.TIMEOUT_TICKS)
    public static void server_refused_place_not_charged(GameTestHelper helper) {
        ServerScenarios.server_refused_place_not_charged(helper);
    }

    @GameTest(template = "effortlessbuildingremastered:smoketest_empty", batch = "smoke_limits", timeoutTicks = ServerScenarios.TIMEOUT_TICKS)
    public static void server_request_limits(GameTestHelper helper) {
        ServerScenarios.server_request_limits(helper);
    }

    @GameTest(template = "effortlessbuildingremastered:smoketest_empty", batch = "smoke_config", timeoutTicks = ServerScenarios.TIMEOUT_TICKS)
    public static void server_config_command(GameTestHelper helper) {
        ServerScenarios.server_config_command(helper);
    }

    @GameTest(template = "effortlessbuildingremastered:smoketest_empty", batch = "smoke_balanced", timeoutTicks = ServerScenarios.TIMEOUT_TICKS)
    public static void server_balanced_breaking(GameTestHelper helper) {
        ServerScenarios.server_balanced_breaking(helper);
    }

    @GameTest(template = "effortlessbuildingremastered:smoketest_empty", batch = "smoke_legacy_ids", timeoutTicks = ServerScenarios.TIMEOUT_TICKS)
    public static void server_legacy_ids(GameTestHelper helper) {
        ServerScenarios.server_legacy_ids(helper);
    }
}
