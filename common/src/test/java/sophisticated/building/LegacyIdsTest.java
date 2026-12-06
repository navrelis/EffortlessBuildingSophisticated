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
        assertEquals(new ResourceLocation(SophisticatedBuilding.MODID, "randomizer_bag"),
                LegacyIds.remap(new ResourceLocation("sophisticatedbuilding", "randomizer_bag")));
    }

    @Test
    void otherNamesStayUnchanged() {
        ResourceLocation stone = new ResourceLocation("stone");
        assertSame(stone, LegacyIds.remap(stone));
        ResourceLocation smoketest = new ResourceLocation("sophisticatedbuilding_smoketest", "x");
        assertSame(smoketest, LegacyIds.remap(smoketest));
    }

    @Test
    void oldDataKeysAreRenamedAndNewDataWins() {
        CompoundTag data = new CompoundTag();
        data.putLongArray("sophisticatedbuilding:balanceCooldown", new long[]{1, 2});
        data.putString("sophisticatedbuilding:buildModifiers", "old");
        data.putString(SophisticatedBuilding.MODID + ":buildModifiers", "new");
        data.putString("othermod:key", "kept");

        LegacyIds.renameKeys(data);

        assertEquals(2, data.getLongArray(SophisticatedBuilding.MODID + ":balanceCooldown").length);
        assertEquals("new", data.getString(SophisticatedBuilding.MODID + ":buildModifiers"));
        assertEquals("kept", data.getString("othermod:key"));
        assertFalse(data.contains("sophisticatedbuilding:balanceCooldown"));
        assertFalse(data.contains("sophisticatedbuilding:buildModifiers"));
    }

    @Test
    void oldConfigFileIsCopiedOnce(@TempDir Path dir) throws IOException {
        write(dir.resolve("sophisticatedbuilding-client.toml"), "old settings");
        write(dir.resolve("sophisticatedbuilding-server.toml"), "old server settings");

        LegacyIds.copyConfigs(dir, ".toml");
        Path client = dir.resolve(SophisticatedBuilding.MODID + "-client.toml");
        assertEquals("old settings", read(client));
        assertEquals("old server settings", read(dir.resolve(SophisticatedBuilding.MODID + "-server.toml")));
        assertFalse(Files.exists(dir.resolve(SophisticatedBuilding.MODID + "-common.toml")));
        assertEquals("old settings", read(dir.resolve("sophisticatedbuilding-client.toml")));

        //Changed since: a second start must not overwrite the new file with the old one
        write(client, "new settings");
        LegacyIds.copyConfigs(dir, ".toml");
        assertEquals("new settings", read(client));
    }

    // Java 8: no Files.readString / writeString
    private static void write(Path file, String text) throws IOException {
        Files.write(file, text.getBytes(StandardCharsets.UTF_8));
    }

    private static String read(Path file) throws IOException {
        return new String(Files.readAllBytes(file), StandardCharsets.UTF_8);
    }
}
