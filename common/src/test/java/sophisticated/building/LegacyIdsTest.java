package sophisticated.building;

import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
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
        assertEquals(2, LegacyIds.OLD_MODIDS.size());
        for (String old : LegacyIds.OLD_MODIDS) {
            assertEquals(ResourceLocation.fromNamespaceAndPath(SophisticatedBuilding.MODID, "randomizer_bag"),
                    LegacyIds.remap(ResourceLocation.fromNamespaceAndPath(old, "randomizer_bag")));
        }
        for (ResourceLocation oldId : LegacyIds.oldIds("reach_upgrade1")) {
            ResourceKey<?> key = LegacyIds.remap(ResourceKey.create(Registries.ITEM, oldId));
            assertEquals(ResourceKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(SophisticatedBuilding.MODID, "reach_upgrade1")), key);
        }
    }

    @Test
    void bothPreviousIdsAreKnown() {
        assertEquals(java.util.List.of("sophisticatedbuilding", "effortlessbuildingremastered"), LegacyIds.OLD_MODIDS);
    }

    @Test
    void otherNamesStayUnchanged() {
        ResourceLocation stone = ResourceLocation.withDefaultNamespace("stone");
        assertSame(stone, LegacyIds.remap(stone));
        ResourceLocation smoketest = ResourceLocation.fromNamespaceAndPath("effortlessbuildingremastered_smoketest", "x");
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

            assertEquals(2, data.getLongArray(SophisticatedBuilding.MODID + ":balanceCooldown").orElseThrow().length);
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

        assertEquals(2, data.getLongArray(SophisticatedBuilding.MODID + ":balanceCooldown").orElseThrow().length);
        assertEquals("newer", data.getStringOr(SophisticatedBuilding.MODID + ":buildModifiers", ""));
        assertEquals("kept", data.getStringOr("othermod:key", ""));
        assertFalse(data.contains("sophisticatedbuilding:balanceCooldown"));
        assertFalse(data.contains("sophisticatedbuilding:buildModifiers"));
        assertFalse(data.contains("effortlessbuildingremastered:buildModifiers"));
    }

    @Test
    void oldConfigFileIsCopiedOnce(@TempDir Path dir) throws IOException {
        for (String old : LegacyIds.OLD_MODIDS) {
            Path sub = Files.createDirectory(dir.resolve(old));
            Files.writeString(sub.resolve(old + "-client.toml"), "old settings");
            Files.writeString(sub.resolve(old + "-server.toml"), "old server settings");

            LegacyIds.copyConfigs(sub, ".toml");
            Path client = sub.resolve(SophisticatedBuilding.MODID + "-client.toml");
            assertEquals("old settings", Files.readString(client));
            assertEquals("old server settings", Files.readString(sub.resolve(SophisticatedBuilding.MODID + "-server.toml")));
            assertFalse(Files.exists(sub.resolve(SophisticatedBuilding.MODID + "-common.toml")));
            assertEquals("old settings", Files.readString(sub.resolve(old + "-client.toml")));

            //Changed since: a second start must not overwrite the new file with the old one
            Files.writeString(client, "new settings");
            LegacyIds.copyConfigs(sub, ".toml");
            assertEquals("new settings", Files.readString(client));
        }
    }

    @Test
    void newestOldConfigFileWins(@TempDir Path dir) throws IOException {
        Files.writeString(dir.resolve("sophisticatedbuilding-client.toml"), "oldest");
        Files.writeString(dir.resolve("effortlessbuildingremastered-client.toml"), "newer");

        LegacyIds.copyConfigs(dir, ".toml");

        assertEquals("newer", Files.readString(dir.resolve(SophisticatedBuilding.MODID + "-client.toml")));
    }
}
