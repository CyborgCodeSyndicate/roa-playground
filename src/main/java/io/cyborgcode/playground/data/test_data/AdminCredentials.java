package io.cyborgcode.playground.data.test_data;

import io.cyborgcode.roa.api.authentication.Credentials;
import io.cyborgcode.roa.ui.authentication.LoginCredentials;

public final class AdminCredentials implements Credentials, LoginCredentials {
    @Override
    public String username() {
        return Environment.required("ORANGEHRM_ADMIN_USER");
    }

    @Override
    public String password() {
        return Environment.required("ORANGEHRM_ADMIN_PASSWORD");
    }
}
