package io.cyborgcode.playground.base;

import io.cyborgcode.playground.data.test_data.Environment;
import org.junit.platform.launcher.LauncherSession;
import org.junit.platform.launcher.LauncherSessionListener;

public final class RunConfiguration implements LauncherSessionListener {
    @Override
    public void launcherSessionOpened(LauncherSession session) {
        String baseUrl = Environment.baseUrl();
        setApplicationUrl("ui.base.url", baseUrl);
        setApplicationUrl("api.base.url", baseUrl + "/api/v2");
        copyEnv("ORANGEHRM_DB_PORT", "db.default.port");
    }

    private static void setApplicationUrl(String property, String value) {
        String supplied = System.getProperty(property);
        if (supplied != null && !supplied.equals(value)) {
            throw new IllegalStateException("Set ORANGEHRM_BASE_URL to configure both ROA adapters.");
        }
        System.setProperty(property, value);
    }

    private static void copyEnv(String variable, String property) {
        String value = System.getenv(variable);
        if (value != null) {
            System.getProperties().putIfAbsent(property, value);
        }
    }
}
