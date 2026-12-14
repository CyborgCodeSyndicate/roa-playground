package io.cyborgcode.roa.usage.common.data.test_data;

import io.cyborgcode.utilities.config.PropertyConfig;
import org.aeonbits.owner.Config;

@Config.LoadPolicy(Config.LoadType.MERGE)
@Config.Sources({
        "system:properties",
        "system:env",
        "classpath:${test.data.file}.properties"
})
public interface DataProperties extends PropertyConfig {

    @Key("site.username")
    String siteUsername();

    @Key("site.password")
    String sitePassword();

    @Key("admin.username")
    String adminUsername();

    @Key("admin.password")
    String adminPassword();

    @Key("supervisor.username")
    String supervisorUsername();

    @Key("supervisor.password")
    String supervisorPassword();

    @Key("employee1.username")
    String employee1Username();

    @Key("employee1.password")
    String employee1Password();

    @Key("employee2.username")
    String employee2Username();

    @Key("employee2.password")
    String employee2Password();

    @Key("db.username")
    String dbUsername();

    @Key("db.password")
    String dbPassword();

}
