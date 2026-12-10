package io.cyborgcode.roa.usage.ui.elements;

/** OrangeHRM screens addressed by their path below the configured UI base URL. */
public enum Screens {

    LOGIN("/auth/login"),
    SKILLS("/admin/viewSkills");

    private final String path;

    Screens(String path) {
        this.path = path;
    }

    public String path() {
        return path;
    }
}
