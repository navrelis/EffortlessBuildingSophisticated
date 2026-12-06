package sophisticated.building;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

/** The old-to-new id migration of {@link LegacyIds}: registry names, saved data keys and config files. */
class LegacyIdsTest {

    // Registry keys (LegacyIds.remap(ResourceKey)) need a bootstrapped game on 1.16-1.18 (ResourceKey.createRegistryKey reads
    // Registry.ROOT_REGISTRY_NAME): covered by the Fabric LegacyIdsGameTest

    @Test
    void oldNamesMapToTheNewIdWithTheSamePath() {
        assertEquals(2, LegacyIds.OLD_MODIDS.size());
        for (String old : LegacyIds.OLD_MODIDS) {
            assertEquals(new ResourceLocation(SophisticatedBuilding.MODID, "randomizer_bag"),
                    LegacyIds.remap(new ResourceLocation(old, "randomizer_bag")));
        }
        for (ResourceLocation oldId : LegacyIds.oldIds("reach_upgrade1")) {
            assertEquals(new ResourceLocation(SophisticatedBuilding.MODID, "reach_upgrade1"), LegacyIds.remap(oldId));
        }
    }

    @Test
    void bothPreviousIdsAreKnown() {
        assertEquals(java.util.Arrays.asList("sophisticatedbuilding", "effortlessbuildingremastered"), LegacyIds.OLD_MODIDS);
    }

    @Test
    void otherNamesStayUnchanged() {
        ResourceLocation stone = new ResourceLocation("stone");
        assertSame(stone, LegacyIds.remap(stone));
        ResourceLocation smoketest = new ResourceLocation("effortlessbuildingremastered_smoketest", "x");
        assertSame(smoketest, LegacyIds.remap(smoketest));
    }

    @Test
    void oldDataKeysAreRenamedAndNewDataWins() {
        for (String old : LegacyIds.OLD_MODIDS) {
            CompoundTag data = new CompoundTag();
            data.putLongArray(old + ":balanceCooldown", new long[]{1, 2});
            data.putString(old + ":buildModifiers", "old");
            data.putString(SophisticatedBuilding.MODID + ":buildModifiers", "new");
            data.putString("othermod:key", "kept");

            LegacyIds.renameKeys(data);

            assertEquals(2, data.getLongArray(SophisticatedBuilding.MODID + ":balanceCooldown").length);
            assertEquals("new", data.getString(SophisticatedBuilding.MODID + ":buildModifiers"));
            assertEquals("kept", data.getString("othermod:key"));
            assertFalse(data.contains(old + ":balanceCooldown"));
            assertFalse(data.contains(old + ":buildModifiers"));
        }
    }

    @Test
    void newestOldKeyWinsWhenSeveralExist() {
        CompoundTag data = new CompoundTag();
        data.putString("sophisticatedbuilding:buildModifiers", "oldest");
        data.putString("effortlessbuildingremastered:buildModifiers", "newer");

        LegacyIds.renameKeys(data);

        assertEquals("newer", data.getString(SophisticatedBuilding.MODID + ":buildModifiers"));
        assertFalse(data.contains("sophisticatedbuilding:buildModifiers"));
        assertFalse(data.contains("effortlessbuildingremastered:buildModifiers"));
    }

    @Test
    void oldConfigFileIsCopiedOnce(@TempDir Path dir) throws IOException {
        for (String old : LegacyIds.OLD_MODIDS) {
            Path sub = Files.createDirectory(dir.resolve(old));
            writeStringJ8(sub.resolve(old + "-client.toml"), "old settings");
            writeStringJ8(sub.resolve(old + "-server.toml"), "old server settings");

            LegacyIds.copyConfigs(sub, ".toml");
            Path client = sub.resolve(SophisticatedBuilding.MODID + "-client.toml");
            assertEquals("old settings", readStringJ8(client));
            assertEquals("old server settings", readStringJ8(sub.resolve(SophisticatedBuilding.MODID + "-server.toml")));
            assertFalse(Files.exists(sub.resolve(SophisticatedBuilding.MODID + "-common.toml")));
            assertEquals("old settings", readStringJ8(sub.resolve(old + "-client.toml")));

            //Changed since: a second start must not overwrite the new file with the old one
            writeStringJ8(client, "new settings");
            LegacyIds.copyConfigs(sub, ".toml");
            assertEquals("new settings", readStringJ8(client));
        }
    }

    @Test
    void newestOldConfigFileWins(@TempDir Path dir) throws IOException {
        writeStringJ8(dir.resolve("sophisticatedbuilding-client.toml"), "oldest");
        writeStringJ8(dir.resolve("effortlessbuildingremastered-client.toml"), "newer");

        LegacyIds.copyConfigs(dir, ".toml");

        assertEquals("newer", readStringJ8(dir.resolve(SophisticatedBuilding.MODID + "-client.toml")));
    }

    private static String readStringJ8(java.nio.file.Path path) throws java.io.IOException {
        return new String(java.nio.file.Files.readAllBytes(path), java.nio.charset.StandardCharsets.UTF_8);
    }

    private static void writeStringJ8(java.nio.file.Path path, String text) throws java.io.IOException {
        java.nio.file.Files.write(path, text.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
}
