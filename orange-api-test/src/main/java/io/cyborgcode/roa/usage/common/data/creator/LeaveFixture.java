package io.cyborgcode.roa.usage.common.data.creator;

import java.util.UUID;

/** Identifies the synthetic employee and entitlement owned by one scenario. */
public record LeaveFixture(String marker, int entitledDays) {
    public LeaveFixture {
        if (!marker.matches("R[0-9a-f]{9}")) {
            throw new IllegalArgumentException("Invalid Leave fixture marker");
        }
    }

    static LeaveFixture withEntitlement(int entitledDays) {
        String randomId = UUID.randomUUID().toString();
        return new LeaveFixture("R" + randomId.replace("-", "").substring(0, 9), entitledDays);
    }

    /** Creates a password at setup time so the reported fixture never holds it. */
    public String newPassword() {
        return "aA1!" + UUID.randomUUID().toString().replace("-", "").substring(0, 24);
    }
}
