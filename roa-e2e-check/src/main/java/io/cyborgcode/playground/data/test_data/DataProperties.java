package io.cyborgcode.playground.data.test_data;

import io.cyborgcode.utilities.config.PropertyConfig;
import org.aeonbits.owner.Config;

/**
 * Central configuration interface for test data used by the OrangeHRM test suite.
 *
 * <p>Backed by the Owner library and {@link PropertyConfig}, it loads values from system properties
 * first and then from the {@code test.data.file}.properties file on the classpath, so any value
 * (for example a password) can be overridden on the command line without code changes. The site gate
 * and application credentials in that file resolve from the {@code ORANGEHRM_*} environment variables.
 *
 * <p>It holds the site gate and application credentials, the base values for crafted test data and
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

   @Key("employee.details.other.id")
   String employeeOtherId();

   @Key("employee.details.license.number")
   String employeeLicenseNumber();

   @Key("seed.employee.id")
   String seedEmployeeId();

   @Key("seed.employee.first.name")
   String seedEmployeeFirstName();

   @Key("seed.employee.last.name")
   String seedEmployeeLastName();

   @Key("seed.employee.supervisor")
   String seedEmployeeSupervisor();

   @Key("seed.user.username")
   String seedUserUsername();

   @Key("seed.user.employee.name")
   String seedUserEmployeeName();

   @Key("job.title.name")
   String jobTitleName();

   @Key("job.title.description")
   String jobTitleDescription();

   @Key("job.title.updated.description")
   String jobTitleUpdatedDescription();

   @Key("employee.login.username")
   String employeeLoginUsername();

   @Key("employee.login.password")
   String employeeLoginPassword();

   @Key("employee.login.weak.password")
   String employeeLoginWeakPassword();

   @Key("skill.name")
   String skillName();

   @Key("skill.description")
   String skillDescription();

   @Key("skill.updated.description")
   String skillUpdatedDescription();

}
