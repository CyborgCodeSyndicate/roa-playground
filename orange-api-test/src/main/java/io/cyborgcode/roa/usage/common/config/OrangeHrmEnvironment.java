package io.cyborgcode.roa.usage.common.config;

/** Reads required OrangeHRM credentials from the process environment. */
public enum OrangeHrmEnvironment {
    ADMIN_PASSWORD("OHRM_ADMIN_PASSWORD"),
    SITE_USER("OHRM_SITE_USER"),
    SITE_PASSWORD("OHRM_SITE_PASSWORD");

    private final String variableName;

    OrangeHrmEnvironment(String variableName) {
        this.variableName = variableName;
    }

    public String requiredValue() {
        String value = System.getenv(variableName);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing environment setting " + variableName);
        }
        return value;
    }
}
