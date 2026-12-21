package io.cyborgcode.roa.usage.common.data.test_data;

import io.cyborgcode.utilities.config.PropertyConfig;
import org.aeonbits.owner.Config;

/**
 * Central configuration interface for test data used by the OrangeHRM test suite.
 *
 * <p>Backed by the Owner library and {@link PropertyConfig}, it loads values from system properties
 * first and then from the {@code test.data.file}.properties file on the classpath, so any value
 * (for example a password) can be overridden on the command line without code changes. The site
 * and application credentials in that file resolve from the {@code ORANGEHRM_*} environment variables.
 *
 * <p>It holds the site and application credentials, the base values for crafted test data and
 * the seed records the environment ships with.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@Config.LoadPolicy(Config.LoadType.MERGE)
@Config.Sources({"system:properties", "system:env", "classpath:${test.data.file}.properties"})
public interface DataProperties extends PropertyConfig {

   @Key("site.username")
   String siteUsername();

   @Key("site.password")
   String sitePassword();

   @Key("username")
   String username();

   @Key("password")
   String password();

   @Key("employee.first.name")
   String employeeFirstName();

   @Key("employee.last.name")
   String employeeLastName();

   @Key("seed.employee.id")
   String seedEmployeeId();

   @Key("seed.employee.first.name")
   String seedEmployeeFirstName();

   @Key("seed.employee.last.name")
   String seedEmployeeLastName();

   @Key("seed.user.username")
   String seedUserUsername();

   @Key("job.title.name")
   String jobTitleName();

   @Key("job.title.description")
   String jobTitleDescription();

}
