package sophisticated.building.config;

import java.util.List;

/**
 * A text option that only takes one of a fixed list of values ({@link IConfigBuilder#defineChoice}).
 */
public interface ChoiceConfigValue extends ConfigValue<String> {

    List<String> getChoices();
}
