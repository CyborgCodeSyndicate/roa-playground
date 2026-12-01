package io.cyborgcode.playground.data.test_data;

import io.cyborgcode.roa.framework.data.StaticDataProvider;
import org.aeonbits.owner.Config;
import org.aeonbits.owner.ConfigCache;

import java.util.Map;

public final class SkillData implements StaticDataProvider {
    public static final String DESCRIPTION = "skill.description";
    public static final String UPDATED_DESCRIPTION = "skill.updated.description";
    public static final String REQUIRED_MESSAGE = "skill.required.message";

    @Config.LoadPolicy(Config.LoadType.MERGE)
    @Config.Sources({"system:properties", "classpath:${test.data.file}.properties"})
    public interface Properties extends Config {
        @Key(DESCRIPTION)
        String description();

        @Key(UPDATED_DESCRIPTION)
        String updatedDescription();

        @Key(REQUIRED_MESSAGE)
        String requiredMessage();
    }

    public static Properties config() {
        return ConfigCache.getOrCreate(Properties.class);
    }

    @Override
    public Map<String, Object> staticTestData() {
        return Map.of(DESCRIPTION, config().description(), UPDATED_DESCRIPTION, config().updatedDescription());
    }
}
