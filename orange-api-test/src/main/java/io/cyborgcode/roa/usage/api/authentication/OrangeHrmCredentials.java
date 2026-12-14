package io.cyborgcode.roa.usage.api.authentication;

import io.cyborgcode.roa.api.authentication.Credentials;
import io.cyborgcode.roa.usage.common.data.test_data.Data;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/** Resolves administrator and staging gateway credentials from approved configuration. */
public final class OrangeHrmCredentials implements Credentials {
    @Override
    public String username() {
        return Data.testData().adminUsername();
    }

    @Override
    public String password() {
        return environmentSecret("OHRM_ADMIN_PASSWORD");
    }

    /** Creates the site authorization value immediately before it is sent. */
    public static String siteAuthorization() {
        String credentials = environmentSecret("OHRM_SITE_USER") + ":" + environmentSecret("OHRM_SITE_PASSWORD");
        return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }

    private static String environmentSecret(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing environment setting " + name);
        }
        return value;
    }
}
