package sophisticated.building;

import org.junit.jupiter.api.Test;
import sophisticated.building.config.ConfigMigration;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConfigMigrationTest {

    @Test
    void oldDefaultOfAnOldFileMovesToTheNewDefaultAndOtherValuesStay() {
        assertEquals(100000, ConfigMigration.migrated(10000, 10000, 100000, 0));
        assertEquals(5000, ConfigMigration.migrated(5000, 10000, 100000, 0));
        assertEquals(100000, ConfigMigration.migrated(1000, 1000, 100000, 6));
    }

    @Test
    void aFileOfThisVersionKeepsWhatTheAdminChose() {
        assertEquals(10000, ConfigMigration.migrated(10000, 10000, 100000, ConfigMigration.VERSION));
        assertEquals(1000, ConfigMigration.migrated(1000, 1000, 100000, ConfigMigration.VERSION));
    }
}
