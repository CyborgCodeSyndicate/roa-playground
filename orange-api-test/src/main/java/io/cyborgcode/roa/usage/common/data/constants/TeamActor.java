package io.cyborgcode.roa.usage.common.data.constants;

/** Auxiliary roles and their fixed fixture marker prefixes. */
public enum TeamActor {
    DIRECT_SUPERVISOR("S"),
    OUTSIDE_SUPERVISOR("T"),
    OUTSIDE_REPORT("U"),
    UNRELATED_EMPLOYEE("V");

    private final String prefix;

    TeamActor(String prefix) {
        this.prefix = prefix;
    }

    public String prefix() {
        return prefix;
    }
}
