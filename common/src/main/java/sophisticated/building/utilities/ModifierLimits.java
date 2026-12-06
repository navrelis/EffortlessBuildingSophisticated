package sophisticated.building.utilities;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.util.Map;
import java.util.Set;

/**
 * The server's view of a player's build modifiers (the NBT the client sends with its modifier settings): the settings
 * are capped to the player's limits before the server stores them, and they tell how far the modifiers can move blocks
 * away from the build mode's shape. Works on the NBT only (the modifier classes are client classes).
 */
public final class ModifierLimits {

    public static final String LIST_KEY = "modifierSettingsList";

    private ModifierLimits() {
    }

    /** Most modifiers a player may store (the modifier screen has no limit of its own, a handful is already a lot). */
    public static final int MAX_MODIFIERS = 8;
    /** The summed reach of all modifiers is cut to this many times (blocks per axis + two mirror radii). */
    public static final int REACH_FACTOR = 4;

    private static final Set<String> BASE_KEYS = Set.of("type", "enabled");
    private static final Map<String, Set<String>> KEYS = Map.of(
            "Array", Set.of("offset", "count"),
            "Mirror", Set.of("positionX", "positionY", "positionZ", "mirrorX", "mirrorY", "mirrorZ", "radius", "drawLines", "drawPlanes"),
            "RadialMirror", Set.of("positionX", "positionY", "positionZ", "slices", "alternate", "radius", "drawLines", "drawPlanes"));

    /**
     * A copy of the modifier settings that only holds what the modifier screen can produce: at most
     * {@link #MAX_MODIFIERS} modifiers of a known type, with their known keys only (an offset of exactly three
     * numbers), arrays and mirrors capped to the player's limits. For everything a client sends or the player data holds.
     */
    public static CompoundTag sanitize(CompoundTag modifiers, int maxPerAxis, int maxMirrorRadius) {
        ListTag in = modifiers.getList(LIST_KEY, Tag.TAG_COMPOUND);
        ListTag out = new ListTag();
        for (int i = 0; i < in.size() && out.size() < MAX_MODIFIERS; i++) {
            CompoundTag modifier = in.getCompound(i);
            Set<String> allowed = KEYS.get(modifier.getString("type"));
            if (allowed == null) continue;
            CompoundTag clean = new CompoundTag();
            for (String key : modifier.getAllKeys()) {
                if (!BASE_KEYS.contains(key) && !allowed.contains(key)) continue;
                Tag value = modifier.get(key);
                if (key.equals("offset") && !(value instanceof IntArrayTag array && array.size() == 3)) continue;
                clean.put(key, value.copy());
            }
            if (clean.getString("type").equals("Array")) {
                clean.putInt("count", Math.max(0, Math.min(clean.getInt("count"), maxPerAxis)));
            }
            out.add(clean);
        }
        CompoundTag result = new CompoundTag();
        result.put(LIST_KEY, out);
        return cap(result, maxPerAxis, maxMirrorRadius);
    }

    /** Caps every array to the blocks-per-axis limit and every mirror to the mirror radius limit (in place). */
    public static CompoundTag cap(CompoundTag modifiers, int maxPerAxis, int maxMirrorRadius) {
        ListTag list = modifiers.getList(LIST_KEY, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag modifier = list.getCompound(i);
            switch (modifier.getString("type")) {
                case "Array" -> modifier.putInt("count", BuildLimits.arrayCount(modifier.getInt("count"), largestOffset(modifier), maxPerAxis));
                case "Mirror", "RadialMirror" -> modifier.putInt("radius", Math.max(0, Math.min(modifier.getInt("radius"), maxMirrorRadius)));
                default -> {
                }
            }
        }
        return modifiers;
    }

    /** How far (per axis) the enabled modifiers can move a block: an array its extent, a mirror twice its radius. */
    public static int reach(CompoundTag modifiers, int maxPerAxis, int maxMirrorRadius) {
        ListTag list = modifiers.getList(LIST_KEY, Tag.TAG_COMPOUND);
        int reach = 0;
        for (int i = 0; i < list.size(); i++) {
            CompoundTag modifier = list.getCompound(i);
            if (!modifier.getBoolean("enabled")) continue;
            switch (modifier.getString("type")) {
                case "Array" -> {
                    int offset = largestOffset(modifier);
                    reach += offset * BuildLimits.arrayCount(modifier.getInt("count"), offset, maxPerAxis);
                }
                case "Mirror", "RadialMirror" -> reach += 2 * Math.max(0, Math.min(modifier.getInt("radius"), maxMirrorRadius));
                default -> {
                }
            }
        }
        return Math.min(reach, REACH_FACTOR * (maxPerAxis + 2 * maxMirrorRadius));
    }

    private static int largestOffset(CompoundTag array) {
        int[] offset = array.getIntArray("offset");
        int largest = 0;
        for (int value : offset) largest = Math.max(largest, Math.abs(value));
        return largest;
    }
}
