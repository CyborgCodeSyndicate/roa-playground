package io.cyborgcode.playground.base;

import io.cyborgcode.playground.data.test_data.Environment;
import org.junit.platform.launcher.LauncherSession;
import org.junit.platform.launcher.LauncherSessionListener;

public final class RunConfiguration implements LauncherSessionListener {
    @Override
    public void launcherSessionOpened(LauncherSession session) {
        System.getProperties().putIfAbsent("ui.base.url", Environment.baseUrl());
        System.getProperties().putIfAbsent("api.base.url", Environment.baseUrl() + "/api/v2");
        copyEnv("ORANGEHRM_DB_USER", "db.default.username");
        copyEnv("ORANGEHRM_DB_PASSWORD", "db.default.password");
        copyEnv("ORANGEHRM_DB_PORT", "db.default.port");
    }

    private static void copyEnv(String variable, String property) {
        String value = System.getenv(variable);
        if (value != null) {
            System.getProperties().putIfAbsent(property, value);
        }
    }
}
