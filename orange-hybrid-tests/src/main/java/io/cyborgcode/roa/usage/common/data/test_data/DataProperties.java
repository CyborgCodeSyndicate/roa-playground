package io.cyborgcode.roa.usage.common.data.test_data;

import io.cyborgcode.utilities.config.ConfigSource;
import io.cyborgcode.utilities.config.PropertyConfig;
import org.aeonbits.owner.Config;

@ConfigSource("test-config")
@Config.LoadPolicy(Config.LoadType.MERGE)
@Config.Sources({
        "system:properties",
        "system:env",
        "classpath:${test.data.file}.properties"
})
public interface DataProperties extends PropertyConfig {

    @Key("username")
    String username();

    @Key("password")
    String password();

    @Key("site.username")
    String siteUsername();

    @Key("site.password")
    String sitePassword();

    @Key("skill.description")
    String skillDescription();
}
