package io.cyborgcode.roa.usage.common.config;

import io.cyborgcode.roa.usage.common.data.test_data.Data;
import io.cyborgcode.roa.usage.common.data.test_data.DataProperties;
import java.util.function.Function;

/** Resolves OrangeHRM credentials from process overrides or staging test data. */
public enum OrangeHrmEnvironment {
    ADMIN_PASSWORD("OHRM_ADMIN_PASSWORD", "orangehrm.admin.password", DataProperties::adminPassword),
    SITE_USER("OHRM_SITE_USER", "orangehrm.site.username", DataProperties::siteUsername),
    SITE_PASSWORD("OHRM_SITE_PASSWORD", "orangehrm.site.password", DataProperties::sitePassword);

    private final String variableName;
    private final String propertyName;
    private final Function<DataProperties, String> configuredValue;

    OrangeHrmEnvironment(String variableName, String propertyName, Function<DataProperties, String> configuredValue) {
        this.variableName = variableName;
        this.propertyName = propertyName;
        this.configuredValue = configuredValue;
    }

    public String requiredValue() {
        String value = System.getenv(variableName);
        if (value != null && !value.isBlank()) {
            return value;
        }

        value = configuredValue.apply(Data.testData());
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Set " + propertyName + " or " + variableName);
        }
        return value;
    }
}
