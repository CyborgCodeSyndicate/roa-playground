package io.cyborgcode.roa.usage.common.data.test_data;

import io.cyborgcode.utilities.config.PropertyConfig;
import org.aeonbits.owner.Config;

/**
 * Typed OrangeHRM account inputs; never log this configuration or its values.
 */
@Config.LoadPolicy(Config.LoadType.MERGE)
@Config.Sources({
   "system:properties",
   "system:env",
   "classpath:${test.data.file}.properties"
})
public interface DataProperties extends PropertyConfig {

   /** Returns the expected message for a missing skill name. */
   @Key("skills.required.message")
   String skillRequiredMessage();

   /** Returns the expected message for a duplicate skill name. */
   @Key("skills.duplicate.message")
   String skillDuplicateMessage();

   /** Returns the site username. */
   @Key("site.username")
   String siteUsername();

   /** Returns the site password. */
   @Key("site.password")
   String sitePassword();

   /** Returns the configured administrator username. */
   @Key("username")
   String username();

   /** Returns the configured administrator password. */
   @Key("password")
   String password();

   /** Returns the supervisor username. */
   @Key("supervisor.username")
   String supervisorUsername();

   /** Returns the supervisor password. */
   @Key("supervisor.password")
   String supervisorPassword();

   /** Returns the configured first employee username. */
   @Key("employee1.username")
   String employee1Username();

   /** Returns the configured first employee password. */
   @Key("employee1.password")
   String employee1Password();

   /** Returns the configured second employee username. */
   @Key("employee2.username")
   String employee2Username();

   /** Returns the configured second employee password. */
   @Key("employee2.password")
   String employee2Password();
}
