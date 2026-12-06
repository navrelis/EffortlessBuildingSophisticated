package sophisticated.building.neoforge;

import com.electronwill.nightconfig.core.CommentedConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.junit.jupiter.api.Test;
import sophisticated.building.config.ConfigType;
import sophisticated.building.config.IConfigBuilder;
import sophisticated.building.neoforge.platform.NeoForgeConfigHelper;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** An old config file lacks the newer choice keys; correcting it must fall back to the default, not crash. */
class ChoiceConfigUpgradeTest {

    @Test
    void missingAndInvalidChoiceKeysAreCorrectedToDefault() {
        IConfigBuilder builder = new NeoForgeConfigHelper().createBuilder(ConfigType.CLIENT);
        builder.defineChoice("preset", "a", List.of("a", "b"));
        ModConfigSpec spec = (ModConfigSpec) builder.build();

        CommentedConfig missing = CommentedConfig.inMemory();
        spec.correct(missing);
        assertEquals("a", missing.get("preset"));

        CommentedConfig invalid = CommentedConfig.inMemory();
        invalid.set("preset", "zzz");
        spec.correct(invalid);
        assertEquals("a", invalid.get("preset"));
    }
}
