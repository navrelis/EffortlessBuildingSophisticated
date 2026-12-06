package sophisticated.building;

import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * Migration from the mod's old id {@value #OLD_MODID} (Sophisticated Building, up to 5.2.0) to
 * {@link SophisticatedBuilding#MODID}. Every registry name keeps its path, only the namespace changes, so the
 * old-to-new mapping is this one namespace swap. The loaders apply it where saves are read:
 * <ul>
 *     <li>registry lookups by name (items, menus, ...): Forge missing mappings + a mixin on
 *     {@code ForgeRegistry} name lookups, Fabric a mixin on {@code MappedRegistry};</li>
 *     <li>the player's data: {@link #renameKeys} at login (persistent data keys such as
 *     {@code sophisticatedbuilding:balanceCooldown}), the power level per loader;</li>
 *     <li>config files: {@link #copyConfig} before a config file is loaded.</li>
 * </ul>
 * Keybind ids ({@code key.sophisticatedbuilding.*}) are not migrated: they never changed.
 */
public final class LegacyIds {

    public static final String OLD_MODID = "sophisticatedbuilding";
    private static final String OLD_PREFIX = OLD_MODID + ":";
    // Own logger: SophisticatedBuilding.logger would initialise SophisticatedBuilding, which registers the content
    private static final Logger LOGGER = LogManager.getLogger(SophisticatedBuilding.MODID);

    private LegacyIds() {
    }

    /** The old id of the registry name {@code <new id>:<path>}. */
    public static ResourceLocation oldId(String path) {
        return new ResourceLocation(OLD_MODID, path);
    }

    /** The new id of an id in the old namespace; any other id (and null) unchanged. */
    public static ResourceLocation remap(ResourceLocation id) {
        return id != null && OLD_MODID.equals(id.getNamespace()) ? new ResourceLocation(SophisticatedBuilding.MODID, id.getPath()) : id;
    }

    /** {@link #remap(ResourceLocation)} for a key of the given registry (1.16-1.18.1 keys do not expose their registry). */
    public static <T> ResourceKey<T> remap(ResourceKey<? extends Registry<T>> registry, ResourceKey<T> key) {
        return key != null && OLD_MODID.equals(key.location().getNamespace()) ? ResourceKey.create(registry, remap(key.location())) : key;
    }

    /**
     * Renames the tag's keys {@code sophisticatedbuilding:<name>} to {@code <new id>:<name>}. The old key is
     * removed; its value is kept only if the new key is missing (new data wins).
     */
    public static void renameKeys(CompoundTag tag) {
        for (String key : new ArrayList<>(tag.getAllKeys())) {
            if (key.startsWith(OLD_PREFIX)) {
                Tag value = tag.get(key);
                tag.remove(key);
                String newKey = SophisticatedBuilding.MODID + ":" + key.substring(OLD_PREFIX.length());
                if (!tag.contains(newKey)) {
                    tag.put(newKey, value);
                }
            }
        }
    }

    /** {@link #copyConfig} for the common, server and client file ({@code <new id>-<type><extension>}) in the directory. */
    public static void copyConfigs(Path directory, String extension) {
        for (String type : Arrays.asList("common", "server", "client")) {
            copyConfig(directory.resolve(SophisticatedBuilding.MODID + "-" + type + extension));
        }
    }

    /**
     * Copies the old config file next to the given new one ({@code <new id>-client.toml} from
     * {@code sophisticatedbuilding-client.toml}) if the old one exists and the new one does not, so it happens once.
     */
    public static void copyConfig(Path newFile) {
        String name = newFile.getFileName().toString();
        if (!name.startsWith(SophisticatedBuilding.MODID)) {
            return;
        }
        Path oldFile = newFile.resolveSibling(OLD_MODID + name.substring(SophisticatedBuilding.MODID.length()));
        if (Files.isRegularFile(oldFile) && !Files.exists(newFile)) {
            try {
                Files.copy(oldFile, newFile);
                LOGGER.info("Copied the old config file {} to {}", oldFile, newFile);
            } catch (IOException e) {
                LOGGER.error("Could not copy the old config file {} to {}", oldFile, newFile, e);
            }
        }
    }
}
