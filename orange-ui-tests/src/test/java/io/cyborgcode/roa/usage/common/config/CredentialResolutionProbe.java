package io.cyborgcode.roa.usage.common.config;

import io.cyborgcode.roa.db.config.DbConfigHolder;
import io.cyborgcode.roa.usage.common.data.test_data.Data;
import java.util.Objects;
import org.junit.platform.launcher.core.LauncherFactory;

/** Isolated child entry point for dummy-only startup checks, before any ROA configuration is cached. */
public final class CredentialResolutionProbe {

    private CredentialResolutionProbe() {
    }

    public static void main(String[] arguments) {
        var scenario = arguments[0];
        configureOverrides(scenario);
        var missingInput = switch (scenario) {
            case "missing-user", "blank-user", "blank-canonical" -> "ORANGEHRM_DB_USER";
            case "missing-password", "blank-password" -> "ORANGEHRM_DB_PASSWORD";
            case "blank-property" -> "db.default.username";
            default -> null;
        };
        if (missingInput != null) {
            verifyMissingInput(missingInput);
            return;
        }
        try (var session = LauncherFactory.openSession()) {
            verifyAccounts(scenario);
            verifyDatabase(scenario);
        }
        if ("repeat".equals(scenario)) {
            try (var session = LauncherFactory.openSession()) {
                verifyDatabase(scenario);
            }
        }
    }

    private static void configureOverrides(String scenario) {
        switch (scenario) {
            case "canonical-overrides" -> {
                System.setProperty("ORANGEHRM_DB_USER", "credential-probe-system-user");
                System.setProperty("ORANGEHRM_DB_PASSWORD", "credential-probe-system-password");
                System.setProperty("ORANGEHRM_ADMIN_PASSWORD", "credential-probe-system-admin-password");
            }
            case "property-overrides" -> {
                System.setProperty("db.default.username", "credential-probe-direct-user");
                System.setProperty("db.default.password", "credential-probe-direct-password");
                System.setProperty("password", "credential-probe-direct-admin-password");
            }
            case "resource-overrides" -> System.setProperty("db.config.file", "credential-probe");
            case "partial-override" -> System.setProperty("db.default.password", "credential-probe-direct-password");
            case "blank-canonical" -> System.setProperty("ORANGEHRM_DB_USER", " ");
            case "blank-property" -> System.setProperty("db.default.username", " ");
            default -> { /* Environment-only and missing-input cases require no JVM overrides. */ }
        }
    }

    private static void verifyMissingInput(String input) {
        try (var session = LauncherFactory.openSession()) {
            throw new AssertionError("Missing credential input was accepted: " + input);
        } catch (IllegalStateException exception) {
            require(exception.getMessage().contains(input), "Missing-input error must identify " + input);
            require(!exception.getMessage().contains("credential-probe-"), "Missing-input error exposed a value");
            require(System.getProperty("ORANGEHRM_DB_PASSWORD") == null,
                    "Failed initialization must not publish partial bindings");
        }
    }

    private static void verifyAccounts(String scenario) {
        var accounts = Data.testData();
        matches(accounts.siteUsername(), environment("SITE_USER"), "site.username");
        matches(accounts.sitePassword(), environment("SITE_PASSWORD"), "site.password");
        matches(accounts.username(), environment("ADMIN_USER"), "username");
        var adminPassword = switch (scenario) {
            case "canonical-overrides" -> "credential-probe-system-admin-password";
            case "property-overrides" -> "credential-probe-direct-admin-password";
            default -> environment("ADMIN_PASSWORD");
        };
        matches(accounts.password(), adminPassword, "password");
        matches(accounts.supervisorUsername(), environment("SUPERVISOR_USER"), "supervisor.username");
        matches(accounts.supervisorPassword(), environment("SUPERVISOR_PASSWORD"), "supervisor.password");
        matches(accounts.employee1Username(), environment("EMP1_USER"), "employee1.username");
        matches(accounts.employee1Password(), environment("EMP1_PASSWORD"), "employee1.password");
        matches(accounts.employee2Username(), environment("EMP2_USER"), "employee2.username");
        matches(accounts.employee2Password(), environment("EMP2_PASSWORD"), "employee2.password");
    }

    private static void verifyDatabase(String scenario) {
        var database = DbConfigHolder.getDbConfig();
        var username = switch (scenario) {
            case "canonical-overrides" -> "credential-probe-system-user";
            case "property-overrides" -> "credential-probe-direct-user";
            case "resource-overrides" -> "credential-probe-resource-user";
            default -> environment("DB_USER");
        };
        var password = switch (scenario) {
            case "canonical-overrides" -> "credential-probe-system-password";
            case "property-overrides", "partial-override" -> "credential-probe-direct-password";
            case "resource-overrides" -> "credential-probe-resource-password";
            default -> environment("DB_PASSWORD");
        };
        matches(database.username(), username, "db.default.username");
        matches(database.password(), password, "db.default.password");
        if (!"resource-overrides".equals(scenario)) {
            matches(database.name(), "orangehrm", "db.default.name");
            matches(database.fullConnectionString(), "jdbc:mariadb://127.0.0.1:3307/orangehrm",
                    "db.full.connection.string");
        }
    }

    private static String environment(String suffix) {
        return System.getenv("ORANGEHRM_" + suffix);
    }

    private static void matches(String actual, String expected, String property) {
        require(expected != null && Objects.equals(expected, actual), "Credential resolution failed for " + property);
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
