package io.cyborgcode.playground.data.test_data;

import io.cyborgcode.utilities.config.ConfigSource;
import io.cyborgcode.utilities.config.PropertyConfig;
import org.aeonbits.owner.Config;

/** Test data loaded through ROA's standard property configuration. */
@ConfigSource("test-config")
@Config.LoadPolicy(Config.LoadType.MERGE)
@Config.Sources({"system:properties", "system:env", "classpath:${test.data.file}.properties"})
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
   String description();

   @Key("skill.updated.description")
   String updatedDescription();

   @Key("skill.required.message")
   String requiredMessage();

   @Key("skill.success.message")
   String successMessage();
}
