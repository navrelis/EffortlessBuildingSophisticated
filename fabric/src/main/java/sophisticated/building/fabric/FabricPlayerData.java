package sophisticated.building.fabric;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import sophisticated.building.LegacyIds;
import sophisticated.building.SophisticatedBuilding;
import sophisticated.building.attachment.PowerLevel;

import javax.annotation.Nullable;

/**
 * The mod's per-player data on Fabric, kept on the player object (fields added by {@code PlayerDataMixin}) and saved
 * with the player in the world save, like NeoForge's power level attachment and persistent data: it survives a server
 * restart, and a new player object (another singleplayer world) starts without the last one's data. Death and respawn
 * copy it to the new player object ({@code ServerPlayerEvents.COPY_FROM}).
 */
public final class FabricPlayerData {

    /** The player NBT key of the mod's data. */
    public static final String TAG = SophisticatedBuilding.MODID;
    private static final String POWER_LEVEL = "power_level";
    private static final String DATA = "data";

    private FabricPlayerData() {
    }

    /** Implemented by {@link Player} through {@code PlayerDataMixin}. */
    public interface Holder {
        @Nullable
        PowerLevel effortlessbuildingexpanded$getPowerLevel();

        void effortlessbuildingexpanded$setPowerLevel(@Nullable PowerLevel powerLevel);

        CompoundTag effortlessbuildingexpanded$getData();

        void effortlessbuildingexpanded$setData(CompoundTag data);
    }

    public static Holder of(Player player) {
        return (Holder) player;
    }

    public static PowerLevel getOrCreatePowerLevel(Player player) {
        Holder holder = of(player);
        PowerLevel powerLevel = holder.effortlessbuildingexpanded$getPowerLevel();
        if (powerLevel == null) {
            powerLevel = new PowerLevel();
            holder.effortlessbuildingexpanded$setPowerLevel(powerLevel);
        }
        return powerLevel;
    }

    /** Writes the data into the player's save (1.21.6+: a ValueOutput; the mod's data is one compound under {@link #TAG}). */
    public static void save(Player player, ValueOutput output) {
        Holder holder = of(player);
        CompoundTag tag = new CompoundTag();
        PowerLevel powerLevel = holder.effortlessbuildingexpanded$getPowerLevel();
        if (powerLevel != null) {
            tag.put(POWER_LEVEL, powerLevel.serializeNBT(player.registryAccess()));
        }
        CompoundTag data = holder.effortlessbuildingexpanded$getData();
        if (!data.isEmpty()) {
            tag.put(DATA, data.copy());
        }
        if (!tag.isEmpty()) {
            output.store(TAG, CompoundTag.CODEC, tag);
        }
    }

    /** Reads the data back from the player's save. */
    public static void load(Player player, ValueInput input) {
        Holder holder = of(player);
        // Older versions saved the data under an old mod id (newest first)
        CompoundTag tag = input.read(TAG, CompoundTag.CODEC).orElse(null);
        for (int i = LegacyIds.OLD_MODIDS.size() - 1; i >= 0 && tag == null; i--) {
            tag = input.read(LegacyIds.OLD_MODIDS.get(i), CompoundTag.CODEC).orElse(null);
        }
        if (tag == null) {
            tag = new CompoundTag();
        }
        if (tag.contains(POWER_LEVEL)) {
            PowerLevel powerLevel = new PowerLevel();
            powerLevel.deserializeNBT(player.registryAccess(), tag.getCompoundOrEmpty(POWER_LEVEL));
            holder.effortlessbuildingexpanded$setPowerLevel(powerLevel);
        }
        holder.effortlessbuildingexpanded$setData(tag.getCompoundOrEmpty(DATA).copy());
    }

    /** Death, respawn, leaving the End: the new player object takes over the old one's data. */
    public static void copy(Player from, Player to) {
        Holder source = of(from);
        Holder target = of(to);
        PowerLevel powerLevel = source.effortlessbuildingexpanded$getPowerLevel();
        if (powerLevel != null) {
            PowerLevel copy = new PowerLevel();
            copy.setPowerLevel(powerLevel.getPowerLevel());
            target.effortlessbuildingexpanded$setPowerLevel(copy);
        }
        target.effortlessbuildingexpanded$setData(source.effortlessbuildingexpanded$getData().copy());
    }
}
