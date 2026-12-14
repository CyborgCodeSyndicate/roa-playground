package io.cyborgcode.roa.usage.common.data.test_data;

import io.cyborgcode.utilities.config.PropertyConfig;
import org.aeonbits.owner.Config;

/** Reads typed test account settings for the selected environment. */
@Config.LoadPolicy(Config.LoadType.MERGE)
@Config.Sources({
        "system:properties",
        "classpath:${test.data.file}.properties"
})
public interface DataProperties extends PropertyConfig {

    @Config.Key("orangehrm.admin.username")
    String adminUsername();
}
