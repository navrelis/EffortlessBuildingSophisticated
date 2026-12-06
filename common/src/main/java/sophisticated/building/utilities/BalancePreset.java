package sophisticated.building.utilities;

import java.util.Locale;

/**
 * The balance presets of the server config ({@code Preset.preset}): one name supplies the power level limits and the
 * survival balance values; the single options only count with {@link #CUSTOM}. Pure data, no Minecraft access.
 */
public enum BalancePreset {
    /** Every level has the limits of level 3, no upgrades needed; vanilla hunger and tool wear. */
    CASUAL(limits(48, 2048, 64, 128), limits(48, 2048, 64, 128), limits(48, 2048, 64, 128), limits(48, 2048, 64, 128), 1.0, 0.005, 0, true, 0.15, 20),
    /** The defaults. */
    BALANCED(limits(8, 256, 16, 32), limits(16, 512, 32, 64), limits(32, 1024, 48, 96), limits(48, 2048, 64, 128), 1.5, 0.01, 6, true, 0.6, 60),
    /** The limits and prices of 6.0: level 0 has vanilla reach, 128 blocks and 8 per axis. */
    HARDCORE(limits(0, 128, 8, 16), limits(8, 256, 16, 32), limits(16, 512, 24, 48), limits(32, 2048, 32, 64), 3.0, 0.03, 10, false, 1.2, 120),
    /** Every option is read from its own key. */
    CUSTOM(null, null, null, null, 0, 0, 0, false, 0, 0);

    public static final String DEFAULT_NAME = "balanced";

    /** Reach, blocks per operation, blocks per axis, mirror radius of one power level. */
    private static final class Limits {
    	private final int reach;
    	private final int blocks;
    	private final int axis;
    	private final int mirror;

    	public Limits(int reach, int blocks, int axis, int mirror) {
    		this.reach = reach;
    		this.blocks = blocks;
    		this.axis = axis;
    		this.mirror = mirror;
    	}

    	public int reach() {
    		return reach;
    	}

    	public int blocks() {
    		return blocks;
    	}

    	public int axis() {
    		return axis;
    	}

    	public int mirror() {
    		return mirror;
    	}

    	@Override
    	public boolean equals(Object other) {
    		if (this == other) return true;
    		if (!(other instanceof Limits)) return false;
    		Limits o = (Limits) other;
    		return reach == o.reach && blocks == o.blocks && axis == o.axis && mirror == o.mirror;
    	}

    	@Override
    	public int hashCode() {
    		return java.util.Objects.hash(reach, blocks, axis, mirror);
    	}

    	@Override
    	public String toString() {
    		return "Limits[reach=" + reach + ", blocks=" + blocks + ", axis=" + axis + ", mirror=" + mirror + "]";
    	}

    }

    public enum Limit {REACH, BLOCKS, AXIS, MIRROR}

    private final Limits[] levels;
    public final double durabilityMultiplier;
    public final double exhaustionPerBlock;
    public final int minFoodLevel;
    public final boolean survivalReplace;
    /** Progressive breaking (BreakPacing): ticks per work unit and the longest an operation takes, in seconds; the rest is the same in every preset. */
    public final double ticksPerUnit;
    public final int maxSeconds;
    public final int maxBlocksPerTickPerJob = 32;
    public final int maxBlocksPerTickServer = 256;
    public final int toolReductionPercentPerDoubling = 10;
    public final int maxToolReductionPercent = 40;

    BalancePreset(Limits level0, Limits level1, Limits level2, Limits level3, double durabilityMultiplier, double exhaustionPerBlock, int minFoodLevel, boolean survivalReplace, double ticksPerUnit, int maxSeconds) {
        this.levels = level0 == null ? null : new Limits[]{level0, level1, level2, level3};
        this.durabilityMultiplier = durabilityMultiplier;
        this.exhaustionPerBlock = exhaustionPerBlock;
        this.minFoodLevel = minFoodLevel;
        this.survivalReplace = survivalReplace;
        this.ticksPerUnit = ticksPerUnit;
        this.maxSeconds = maxSeconds;
    }

    private static Limits limits(int reach, int blocks, int axis, int mirror) {
        return new Limits(reach, blocks, axis, mirror);
    }

    /** The config name of this preset, e.g. {@code balanced}. */
    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** Whether the options are read from their own keys instead of this preset. */
    public boolean isCustom() {
        return this == CUSTOM;
    }

    /** A power level limit (level 0 to 3) of this preset; not for {@link #CUSTOM}. */
    public int limit(Limit limit, int level) {
        Limits l = levels[Math.max(0, Math.min(3, level))];
        switch (limit) {
        	case REACH:
        		return l.reach;
        	case BLOCKS:
        		return l.blocks;
        	case AXIS:
        		return l.axis;
        	case MIRROR:
        		return l.mirror;
        	default:
        		throw new IllegalStateException(String.valueOf(limit));
        }
    }

    /** The preset of a config name; unknown names count as the default. */
    public static BalancePreset byName(String name) {
        if (name != null) {
            for (BalancePreset preset : values()) {
                if (preset.id().equals(name.toLowerCase(Locale.ROOT))) return preset;
            }
        }
        return BALANCED;
    }
}
