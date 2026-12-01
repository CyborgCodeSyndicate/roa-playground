package io.cyborgcode.playground.data.test_data;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.Optional;
import java.util.Properties;

public final class Environment {
    public static final String SHARED_URL = "https://78-18-4-18.sslip.io/web/index.php";

    private Environment() {
    }

    public static String baseUrl() {
        String value = optional("ORANGEHRM_BASE_URL").orElse(SHARED_URL);
        URI uri = URI.create(value);
        if (uri.getHost() == null || uri.getRawUserInfo() != null || uri.getRawQuery() != null
                || uri.getRawFragment() != null || !("https".equals(uri.getScheme()) || "http".equals(uri.getScheme()))) {
            throw new IllegalStateException("ORANGEHRM_BASE_URL must be an HTTP(S) application URL without credentials.");
        }
        return value.endsWith("/") ? value.substring(0, value.length() - 1) : value;
    }

    public static String required(String name) {
        return optional(name).orElseThrow(() ->
                new IllegalStateException("Set " + name + " before running this suite."));
    }

    public static Optional<String> optional(String name) {
        String value = System.getenv(name);
        return Optional.ofNullable(value == null ? Fixture.properties.getProperty(name) : value)
                .filter(setting -> !setting.isBlank());
    }

    private static final class Fixture {
        private static final Properties properties = load();

        private static Properties load() {
            Properties result = new Properties();
            String config = System.getProperty("playground.fixture.config");
            if (config != null) {
                try (var reader = Files.newBufferedReader(Path.of(config))) {
                    result.load(reader);
                } catch (IOException exception) {
                    throw new UncheckedIOException("Cannot read the isolated OrangeHRM fixture configuration.", exception);
                }
            }
            return result;
        }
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
