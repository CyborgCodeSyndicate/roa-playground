package io.cyborgcode.roa.usage.ui.authentication;

import io.cyborgcode.roa.ui.authentication.LoginCredentials;
import io.cyborgcode.roa.usage.common.data.test_data.Data;

/** The administrator of the environment under test. */
public class AdminCredentials implements LoginCredentials {

    @Override
    public String username() {
        return Data.testData().username();
    }

    @Override
    public String password() {
        return Data.testData().password();
    }
}
