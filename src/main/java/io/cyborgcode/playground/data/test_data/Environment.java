package io.cyborgcode.playground.data.test_data;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Optional;

public final class Environment {
    public static final String SHARED_URL = "https://78-18-4-18.sslip.io/web/index.php";

    private Environment() {
    }

    public static String baseUrl() {
        return System.getenv().getOrDefault("ORANGEHRM_BASE_URL", SHARED_URL);
    }

    public static String required(String name) {
        String value = System.getenv(name);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Set " + name + " before running this suite.");
        }
        return value;
    }

    public static Optional<SiteCredentials> siteCredentials() {
        if (!URI.create(baseUrl()).getHost().equals(URI.create(SHARED_URL).getHost())) {
            return Optional.empty();
        }
        return Optional.of(new SiteCredentials(required("ORANGEHRM_SITE_USER"),
                required("ORANGEHRM_SITE_PASSWORD")));
    }

    public record SiteCredentials(String user, String password) {
        public String basicHeader() {
            return "Basic " + Base64.getEncoder().encodeToString((user + ":" + password)
                    .getBytes(StandardCharsets.UTF_8));
        }
    }
}
