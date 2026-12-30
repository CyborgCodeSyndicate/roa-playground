package io.cyborgcode.roa.usage.common.data.state;

/** Synthetic employee marker and initial grant supplied by the fixture creator. */
public record LeaveFixture(String marker, int entitledDays) {
    public LeaveFixture {
        if (!marker.matches("R[0-9a-f]{9}")) {
            throw new IllegalArgumentException("Invalid Leave fixture marker");
        }
    }
}
