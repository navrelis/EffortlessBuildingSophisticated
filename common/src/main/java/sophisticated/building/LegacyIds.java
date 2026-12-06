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
import java.util.List;

/**
 * Migration from the mod's old ids {@link #OLD_MODIDS} (Sophisticated Building up to 5.2.0, Effortless Building
 * Remastered 6.x) to {@link SophisticatedBuilding#MODID}. Every registry name keeps its path, only the namespace
 * changes, so the old-to-new mapping is this one namespace swap. A further rename only adds its old id to the list.
 * The loaders apply it where saves are read:
 * <ul>
 *     <li>registry lookups by name (items, menus, ...): Forge missing mappings + a mixin on
 *     {@code ForgeRegistry} name lookups, Fabric a mixin on {@code MappedRegistry};</li>
 *     <li>the player's data: {@link #renameKeys} at login (persistent data keys such as
 *     {@code <old id>:balanceCooldown}), the power level per loader;</li>
 *     <li>config files: {@link #copyConfig} before a config file is loaded.</li>
 * </ul>
 * Keybind ids ({@code key.sophisticatedbuilding.*}) are not migrated: they never changed.
 */
public final class LegacyIds {

    /** Every id the mod had before, oldest first. */
    public static final List<String> OLD_MODIDS = java.util.Collections.unmodifiableList(Arrays.asList("sophisticatedbuilding", "effortlessbuildingremastered"));
    // Own logger: SophisticatedBuilding.logger would initialise SophisticatedBuilding, which registers the content
    private static final Logger LOGGER = LogManager.getLogger(SophisticatedBuilding.MODID);

    private LegacyIds() {
    }

    /** The old ids of the registry name {@code <new id>:<path>}, one per old mod id. */
    public static List<ResourceLocation> oldIds(String path) {
        return OLD_MODIDS.stream().map(old -> new ResourceLocation(old, path)).collect(java.util.stream.Collectors.toList());
    }

    /** The new id of an id in an old namespace; any other id (and null) unchanged. */
    public static ResourceLocation remap(ResourceLocation id) {
        return id != null && OLD_MODIDS.contains(id.getNamespace()) ? new ResourceLocation(SophisticatedBuilding.MODID, id.getPath()) : id;
    }

    /** {@link #remap(ResourceLocation)} for a key of the given registry (1.16-1.18.1 keys do not expose their registry). */
    public static <T> ResourceKey<T> remap(ResourceKey<? extends Registry<T>> registry, ResourceKey<T> key) {
        return key != null && OLD_MODIDS.contains(key.location().getNamespace()) ? ResourceKey.create(registry, remap(key.location())) : key;
    }

    /**
     * Renames the tag's keys {@code <old id>:<name>} to {@code <new id>:<name>}. The old key is removed; its value
     * is kept only if the new key is missing (new data wins; of several old ids the newest wins).
     */
    public static void renameKeys(CompoundTag tag) {
        for (int i = OLD_MODIDS.size() - 1; i >= 0; i--) {
            String prefix = OLD_MODIDS.get(i) + ":";
            for (String key : new ArrayList<>(tag.getAllKeys())) {
                if (key.startsWith(prefix)) {
                    Tag value = tag.get(key);
                    tag.remove(key);
                    String newKey = SophisticatedBuilding.MODID + ":" + key.substring(prefix.length());
                    if (!tag.contains(newKey)) {
                        tag.put(newKey, value);
                    }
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
     * {@code effortlessbuildingremastered-client.toml}, else {@code sophisticatedbuilding-client.toml}) if an old one
     * exists and the new one does not, so it happens once. The newest old id wins.
     */
    public static void copyConfig(Path newFile) {
        String name = newFile.getFileName().toString();
        if (!name.startsWith(SophisticatedBuilding.MODID)) {
            return;
        }
        for (int i = OLD_MODIDS.size() - 1; i >= 0 && !Files.exists(newFile); i--) {
            Path oldFile = newFile.resolveSibling(OLD_MODIDS.get(i) + name.substring(SophisticatedBuilding.MODID.length()));
            if (Files.isRegularFile(oldFile)) {
                try {
                    Files.copy(oldFile, newFile);
                    LOGGER.info("Copied the old config file {} to {}", oldFile, newFile);
                } catch (IOException e) {
                    LOGGER.error("Could not copy the old config file {} to {}", oldFile, newFile, e);
                }
            }
        }
    }
}
