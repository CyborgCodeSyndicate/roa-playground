package io.cyborgcode.roa.usage.ui.elements;

/** The pages the tests open directly, with their path below the base URL. */
public enum Pages {
    LOGIN("/auth/login"),
    JOB_CATEGORIES("/admin/jobCategory");

    private final String path;

    Pages(String path) {
        this.path = path;
    }

    public String path() {
        return path;
    }
}
