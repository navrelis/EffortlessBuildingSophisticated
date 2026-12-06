package sophisticated.building.smoketest.fabric;

import net.fabricmc.fabric.api.gametest.v1.FabricGameTest;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import sophisticated.building.smoketest.server.ServerScenarios;

/**
 * The server smoke scenarios as Fabric game tests (runSmokeServer). Method names are the check names with the first
 * '_' for '.'; each test has its own batch so they run one after the other.
 */
public final class FabricSmokeServerTests implements FabricGameTest {

    @GameTest(template = EMPTY_STRUCTURE, batch = "smoke_1", timeoutTicks = ServerScenarios.TIMEOUT_TICKS)
    public void server_place_line_survival(GameTestHelper helper) {
        ServerScenarios.server_place_line_survival(helper);
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "smoke_2", timeoutTicks = ServerScenarios.TIMEOUT_TICKS)
    public void server_undo_redo(GameTestHelper helper) {
        ServerScenarios.server_undo_redo(helper);
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "smoke_merge", timeoutTicks = ServerScenarios.TIMEOUT_TICKS)
    public void server_merge_undo_refund(GameTestHelper helper) {
        ServerScenarios.server_merge_undo_refund(helper);
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "smoke_refused", timeoutTicks = ServerScenarios.TIMEOUT_TICKS)
    public void server_refused_place_not_charged(GameTestHelper helper) {
        ServerScenarios.server_refused_place_not_charged(helper);
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "smoke_limits", timeoutTicks = ServerScenarios.TIMEOUT_TICKS)
    public void server_request_limits(GameTestHelper helper) {
        ServerScenarios.server_request_limits(helper);
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "smoke_config", timeoutTicks = ServerScenarios.TIMEOUT_TICKS)
    public void server_config_command(GameTestHelper helper) {
        ServerScenarios.server_config_command(helper);
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "smoke_balanced", timeoutTicks = ServerScenarios.TIMEOUT_TICKS)
    public void server_balanced_breaking(GameTestHelper helper) {
        ServerScenarios.server_balanced_breaking(helper);
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "smoke_legacy_ids", timeoutTicks = ServerScenarios.TIMEOUT_TICKS)
    public void server_legacy_ids(GameTestHelper helper) {
        ServerScenarios.server_legacy_ids(helper);
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "smoke_3", timeoutTicks = ServerScenarios.TIMEOUT_TICKS)
    public void sb_upgrade_supplies_blocks(GameTestHelper helper) {
        ServerScenarios.sb_upgrade_supplies_blocks(helper);
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "smoke_4", timeoutTicks = ServerScenarios.TIMEOUT_TICKS)
    public void sb_disabled_upgrade_ignored(GameTestHelper helper) {
        ServerScenarios.sb_disabled_upgrade_ignored(helper);
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "smoke_5", timeoutTicks = ServerScenarios.TIMEOUT_TICKS)
    public void sb_tier_cap(GameTestHelper helper) {
        ServerScenarios.sb_tier_cap(helper);
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "smoke_6", timeoutTicks = ServerScenarios.TIMEOUT_TICKS)
    public void sb_tool_swapper_tools(GameTestHelper helper) {
        ServerScenarios.sb_tool_swapper_tools(helper);
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "smoke_7", timeoutTicks = ServerScenarios.TIMEOUT_TICKS)
    public void sb_worn_backpack_chest(GameTestHelper helper) {
        ServerScenarios.sb_worn_backpack_chest(helper);
    }

    @GameTest(template = EMPTY_STRUCTURE, batch = "smoke_8", timeoutTicks = ServerScenarios.TIMEOUT_TICKS)
    public void sb_worn_backpack(GameTestHelper helper) {
        ServerScenarios.sb_worn_backpack(helper);
    }
}
