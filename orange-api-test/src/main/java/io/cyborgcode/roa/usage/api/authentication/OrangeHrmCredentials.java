package io.cyborgcode.roa.usage.api.authentication;

import static io.cyborgcode.roa.usage.common.config.OrangeHrmEnvironment.ADMIN_PASSWORD;

import io.cyborgcode.roa.api.authentication.Credentials;
import io.cyborgcode.roa.usage.common.data.test_data.Data;

/** Supplies the OrangeHRM administrator's application credentials. */
public final class OrangeHrmCredentials implements Credentials {
    @Override
    public String username() {
        return Data.testData().adminUsername();
    }

    @Override
    public String password() {
        return ADMIN_PASSWORD.requiredValue();
    }
}
