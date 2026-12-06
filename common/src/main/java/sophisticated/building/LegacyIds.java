package sophisticated.building;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Migration from the mod's old ids {@link #OLD_MODIDS} (Sophisticated Building up to 5.2.0, Effortless Building
 * Remastered 6.x) to {@link SophisticatedBuilding#MODID}. Every registry name keeps its path, only the namespace
 * changes, so the old-to-new mapping is this one namespace swap. A further rename only adds its old id to the list.
 * The loaders apply it where saves are read:
 * <ul>
 *     <li>registry lookups by name (items, menus, ...): NeoForge registry aliases, Forge missing mappings + aliases
 *     + a mixin on Forge's registry wrapper, Fabric a mixin on {@code MappedRegistry};</li>
 *     <li>the player's data: {@link #renameKeys} at login (persistent data keys such as
 *     {@code <old id>:balanceCooldown}), the power level per loader;</li>
 *     <li>config files: {@link #copyConfig} before a config file is loaded.</li>
 * </ul>
 * Keybind ids ({@code key.sophisticatedbuilding.*}) are not migrated: they never changed.
 */
public final class LegacyIds {

    /** Every id the mod had before, oldest first. */
    public static final List<String> OLD_MODIDS = List.of("sophisticatedbuilding", "effortlessbuildingremastered");
    // Own logger: SophisticatedBuilding.logger would initialise SophisticatedBuilding, which registers the content
    private static final Logger LOGGER = LogManager.getLogger(SophisticatedBuilding.MODID);

    private LegacyIds() {
    }

    /** The old ids of the registry name {@code <new id>:<path>}, one per old mod id. */
    public static List<Identifier> oldIds(String path) {
        return OLD_MODIDS.stream().map(old -> Identifier.fromNamespaceAndPath(old, path)).toList();
    }

    /** The new id of an id in an old namespace; any other id (and null) unchanged. */
    public static Identifier remap(Identifier id) {
        return id != null && OLD_MODIDS.contains(id.getNamespace()) ? Identifier.fromNamespaceAndPath(SophisticatedBuilding.MODID, id.getPath()) : id;
    }

    /** {@link #remap(Identifier)} for a registry key. */
    public static <T> ResourceKey<T> remap(ResourceKey<T> key) {
        return key != null && OLD_MODIDS.contains(key.identifier().getNamespace()) ? ResourceKey.create(key.registryKey(), remap(key.identifier())) : key;
    }

    /**
     * Renames the tag's keys {@code <old id>:<name>} to {@code <new id>:<name>}. The old key is removed; its value
     * is kept only if the new key is missing (new data wins; of several old ids the newest wins).
     */
    public static void renameKeys(CompoundTag tag) {
        for (int i = OLD_MODIDS.size() - 1; i >= 0; i--) {
            String prefix = OLD_MODIDS.get(i) + ":";
            for (String key : List.copyOf(tag.keySet())) {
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

    /**
     * {@link #copyConfig} for the common, server and client file ({@code <new id>-<type><extension>}) in the directory,
     * and the local and synced file of NeoForge 26.3 (config types LOCAL and SYNCED).
     */
    public static void copyConfigs(Path directory, String extension) {
        for (String type : List.of("common", "server", "client", "local", "synced")) {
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
