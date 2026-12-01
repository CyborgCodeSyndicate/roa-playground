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
        boolean development = "dev".equals(System.getProperty("playground.environment"));
        String value = development ? required("ORANGEHRM_BASE_URL") : optional("ORANGEHRM_BASE_URL").orElse(SHARED_URL);
        URI uri = URI.create(value);
        if (uri.getHost() == null || uri.getRawUserInfo() != null || uri.getRawQuery() != null
                || uri.getRawFragment() != null || !("https".equals(uri.getScheme()) || "http".equals(uri.getScheme()))) {
            throw new IllegalStateException("ORANGEHRM_BASE_URL must be an HTTP(S) application URL without credentials.");
        }
        if (development && isSharedOrigin(uri)) {
            throw new IllegalStateException("The dev profile needs a separate OrangeHRM URL.");
        }
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }

    public static String required(String name) {
        return optional(name).orElseThrow(() ->
                new IllegalStateException("Provide " + name + " as a Maven property or environment variable."));
    }

    public static Optional<String> optional(String name) {
        return Optional.ofNullable(System.getProperty(name)).filter(setting -> !setting.isBlank())
                .or(() -> Optional.ofNullable(System.getenv(name)).filter(setting -> !setting.isBlank()));
    }

    public static Optional<SiteCredentials> siteCredentials() {
        if (!isSharedOrigin(URI.create(baseUrl()))) {
            return Optional.empty();
        }
        return Optional.of(new SiteCredentials(required("ORANGEHRM_SITE_USER"),
                required("ORANGEHRM_SITE_PASSWORD")));
    }

    public static boolean isSharedOrigin(URI uri) {
        return "https".equalsIgnoreCase(uri.getScheme())
                && URI.create(SHARED_URL).getHost().equalsIgnoreCase(uri.getHost())
                && (uri.getPort() == -1 || uri.getPort() == 443);
    }

    public record SiteCredentials(String user, String password) {
        public String basicHeader() {
            return "Basic " + Base64.getEncoder().encodeToString((user + ":" + password)
                    .getBytes(StandardCharsets.UTF_8));
        }
    }
}
