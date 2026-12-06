package sophisticated.building;

import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

/** The old-to-new id migration of {@link LegacyIds}: registry names, saved data keys and config files. */
class LegacyIdsTest {

    @Test
    void oldNamesMapToTheNewIdWithTheSamePath() {
        assertEquals(Identifier.fromNamespaceAndPath(SophisticatedBuilding.MODID, "randomizer_bag"),
                LegacyIds.remap(Identifier.fromNamespaceAndPath("sophisticatedbuilding", "randomizer_bag")));
        ResourceKey<?> key = LegacyIds.remap(ResourceKey.create(Registries.ITEM, LegacyIds.oldId("reach_upgrade1")));
        assertEquals(ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(SophisticatedBuilding.MODID, "reach_upgrade1")), key);
    }

    @Test
    void otherNamesStayUnchanged() {
        Identifier stone = Identifier.withDefaultNamespace("stone");
        assertSame(stone, LegacyIds.remap(stone));
        Identifier smoketest = Identifier.fromNamespaceAndPath("sophisticatedbuilding_smoketest", "x");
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

        assertEquals(2, data.getLongArray(SophisticatedBuilding.MODID + ":balanceCooldown").orElseThrow().length);
        assertEquals("new", data.getStringOr(SophisticatedBuilding.MODID + ":buildModifiers", ""));
        assertEquals("kept", data.getStringOr("othermod:key", ""));
        assertFalse(data.contains("sophisticatedbuilding:balanceCooldown"));
        assertFalse(data.contains("sophisticatedbuilding:buildModifiers"));
    }

    @Test
    void oldConfigFileIsCopiedOnce(@TempDir Path dir) throws IOException {
        Files.writeString(dir.resolve("sophisticatedbuilding-client.toml"), "old settings");
        Files.writeString(dir.resolve("sophisticatedbuilding-server.toml"), "old server settings");
        Files.writeString(dir.resolve("sophisticatedbuilding-synced.toml"), "old synced settings");

        LegacyIds.copyConfigs(dir, ".toml");
        Path client = dir.resolve(SophisticatedBuilding.MODID + "-client.toml");
        assertEquals("old settings", Files.readString(client));
        assertEquals("old server settings", Files.readString(dir.resolve(SophisticatedBuilding.MODID + "-server.toml")));
        assertEquals("old synced settings", Files.readString(dir.resolve(SophisticatedBuilding.MODID + "-synced.toml")));
        assertFalse(Files.exists(dir.resolve(SophisticatedBuilding.MODID + "-common.toml")));
        assertEquals("old settings", Files.readString(dir.resolve("sophisticatedbuilding-client.toml")));

        //Changed since: a second start must not overwrite the new file with the old one
        Files.writeString(client, "new settings");
        LegacyIds.copyConfigs(dir, ".toml");
        assertEquals("new settings", Files.readString(client));
    }
}
