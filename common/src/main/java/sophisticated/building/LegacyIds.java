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
 * Migration from the mod's old id {@value #OLD_MODID} (Sophisticated Building, up to 5.2.0) to
 * {@link SophisticatedBuilding#MODID}. Every registry name keeps its path, only the namespace changes, so the
 * old-to-new mapping is this one namespace swap. The loaders apply it where saves are read:
 * <ul>
 *     <li>registry lookups by name (items, menus, ...): NeoForge registry aliases, Forge missing mappings + aliases
 *     + a mixin on Forge's registry wrapper, Fabric a mixin on {@code MappedRegistry};</li>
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
    public static Identifier oldId(String path) {
        return Identifier.fromNamespaceAndPath(OLD_MODID, path);
    }

    /** The new id of an id in the old namespace; any other id (and null) unchanged. */
    public static Identifier remap(Identifier id) {
        return id != null && OLD_MODID.equals(id.getNamespace()) ? Identifier.fromNamespaceAndPath(SophisticatedBuilding.MODID, id.getPath()) : id;
    }

    /** {@link #remap(Identifier)} for a registry key. */
    public static <T> ResourceKey<T> remap(ResourceKey<T> key) {
        return key != null && OLD_MODID.equals(key.identifier().getNamespace()) ? ResourceKey.create(key.registryKey(), remap(key.identifier())) : key;
    }

    /**
     * Renames the tag's keys {@code sophisticatedbuilding:<name>} to {@code <new id>:<name>}. The old key is
     * removed; its value is kept only if the new key is missing (new data wins).
     */
    public static void renameKeys(CompoundTag tag) {
        for (String key : List.copyOf(tag.keySet())) {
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
