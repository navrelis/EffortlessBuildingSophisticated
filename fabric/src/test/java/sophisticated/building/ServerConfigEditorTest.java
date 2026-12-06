package sophisticated.building;

import org.junit.jupiter.api.Test;
import sophisticated.building.config.ConfigEditing;
import sophisticated.building.config.ServerConfigEditor;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The editable option list: every common and server option once, with the paths the command uses. */
class ServerConfigEditorTest {

    @Test
    void listsEveryOptionOnceWithItsPath() {
        Set<String> paths = new HashSet<>();
        for (ServerConfigEditor.Entry entry : ServerConfigEditor.entries()) {
            assertTrue(paths.add(entry.path()), "duplicate " + entry.path());
            assertTrue(entry.path().length() <= ConfigEditing.MAX_KEY_LENGTH, entry.path());
            assertEquals(entry.value().getPath(), entry.path());
        }
        assertNotNull(ServerConfigEditor.find("Validation.maxRequestsPerSecond"));
        assertNotNull(ServerConfigEditor.find("Admin.configPermissionLevel"));
        assertNotNull(ServerConfigEditor.find("Reach.reachLevel1"));
        assertNotNull(ServerConfigEditor.find("BalancedBreaking2.exhaustionPerBlock"));
        assertNotNull(ServerConfigEditor.find("SurvivalBreaking.exhaustionPerBlock"));
        assertNull(ServerConfigEditor.find("Visuals.showBlockPreviews"));
        assertEquals(22 + 24, ServerConfigEditor.entries().size());
    }

    @Test
    void creativeBuildLimitsAllowHugeBuilds() {
        assertEquals(100000, CommonConfig.maxBlocksPlacedAtOnce.creative.getDefault());
        assertEquals(100000, CommonConfig.maxBlocksPerAxis.creative.getDefault());
        assertEquals(1000000, ServerConfig.validation.maxBlocksPlacedAtOnce.getDefault());
        assertEquals(4096, ServerConfig.memory.maxBlocksPerTick.getDefault());
    }

    @Test
    void permissionOptionNeedsTheAdminLevel() {
        ServerConfigEditor.Entry permission = ServerConfigEditor.find("Admin.configPermissionLevel");
        assertEquals(ServerConfigEditor.ADMIN_LEVEL, ServerConfigEditor.requiredLevel(permission));
        assertEquals(ServerConfig.admin.configPermissionLevel.get(), ServerConfigEditor.requiredLevel(ServerConfigEditor.find("Validation.allowInSurvival")));
    }
}
