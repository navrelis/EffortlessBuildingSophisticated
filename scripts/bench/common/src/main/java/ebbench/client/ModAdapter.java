package ebbench.client;

import java.lang.reflect.Method;

/**
 * The only mod-specific code of the client: picks a build mode the way the radial menu does, through each mod's own
 * client build mode holder. Everything else (clicks, aiming, measuring) is the same for both mods.
 */
final class ModAdapter {
    final String mod;
    private final Object holder;
    private final Method setBuildMode;
    private final Class<?> modeEnum;

    private ModAdapter(String mod, Object holder, Class<?> modeEnum) throws ReflectiveOperationException {
        this.mod = mod;
        this.holder = holder;
        this.modeEnum = modeEnum;
        this.setBuildMode = holder.getClass().getMethod("setBuildMode", modeEnum);
    }

    static ModAdapter detect() throws ReflectiveOperationException {
        ClassLoader cl = ModAdapter.class.getClassLoader();
        try {
            Class<?> client = Class.forName("sophisticated.building.SophisticatedBuildingClient", true, cl);
            return new ModAdapter("ours", client.getField("BUILD_MODES").get(null),
                    Class.forName("sophisticated.building.buildmode.BuildModeEnum", true, cl));
        } catch (ClassNotFoundException notOurs) {
            // The original's jar holds one relocated copy of its classes per loader
            String prefix = isNeoForge(cl) ? "neoforge." : "fabric.";
            Class<?> modes = Class.forName(prefix + "nl.requios.effortlessbuilding.buildmode.BuildModes", true, cl);
            return new ModAdapter("original", modes.getField("CLIENT").get(null),
                    Class.forName(prefix + "nl.requios.effortlessbuilding.buildmode.BuildModeEnum", true, cl));
        }
    }

    private static boolean isNeoForge(ClassLoader cl) {
        try {
            Class.forName("net.neoforged.fml.loading.FMLLoader", false, cl);
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    boolean hasMode(String name) {
        for (Object c : modeEnum.getEnumConstants()) if (((Enum<?>) c).name().equals(name)) return true;
        return false;
    }

    /** Whether the LINE build mode lists a thickness option (an OptionEnum array field of the enum constant). */
    boolean hasLineThickness() throws ReflectiveOperationException {
        Object line = null;
        for (Object c : modeEnum.getEnumConstants()) if (((Enum<?>) c).name().equals("LINE")) line = c;
        for (java.lang.reflect.Field f : modeEnum.getDeclaredFields()) {
            if (!f.getType().isArray() || !f.getType().getComponentType().isEnum()) continue;
            f.setAccessible(true);
            for (Object o : (Object[]) f.get(line)) if (((Enum<?>) o).name().contains("THICKNESS")) return true;
        }
        return false;
    }

    /** The mod's own undo action (what Ctrl+Z calls; the key itself needs the Ctrl key physically held). */
    @SuppressWarnings({"unchecked", "rawtypes"})
    void undo(net.minecraft.world.entity.player.Player player) throws ReflectiveOperationException {
        ClassLoader cl = modeEnum.getClassLoader();
        String pkg = modeEnum.getPackageName();
        Class<?> options = Class.forName(pkg + ".ModeOptions", true, cl);
        Class<?> action = Class.forName(pkg + ".ModeOptions$ActionEnum", true, cl);
        options.getMethod("performAction", net.minecraft.world.entity.player.Player.class, action).invoke(null, player, Enum.valueOf((Class) action, "UNDO"));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    void setBuildMode(String name) throws ReflectiveOperationException {
        setBuildMode.invoke(holder, Enum.valueOf((Class) modeEnum, name));
    }
}
