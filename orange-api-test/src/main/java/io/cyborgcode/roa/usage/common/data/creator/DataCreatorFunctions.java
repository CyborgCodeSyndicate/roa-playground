package io.cyborgcode.roa.usage.common.data.creator;

import java.util.UUID;

/** Generates synthetic inputs for the leave fixtures. */
public final class DataCreatorFunctions {
    private static final int FULL_ENTITLEMENT_DAYS = 5;
    private static final int LIMITED_ENTITLEMENT_DAYS = 1;

    private DataCreatorFunctions() {
    }

    static LeaveFixture fiveDayLeaveFixture() {
        return withEntitlement(FULL_ENTITLEMENT_DAYS);
    }

    static LeaveFixture oneDayLeaveFixture() {
        return withEntitlement(LIMITED_ENTITLEMENT_DAYS);
    }

    static SupervisedLeave directSupervisorFixture() {
        return new SupervisedLeave(fiveDayLeaveFixture(), false);
    }

    static SupervisedLeave unrelatedSupervisorFixture() {
        return new SupervisedLeave(fiveDayLeaveFixture(), true);
    }

    /** Fixture input for an employee with a test-owned reporting relationship. */
    public record SupervisedLeave(LeaveFixture employee, boolean includeUnrelatedSupervisor) {
    }

    /** Names the auxiliary employees and assigns a distinct marker within an invocation. */
    public enum TeamActor {
        DIRECT_SUPERVISOR("S"),
        OUTSIDE_SUPERVISOR("T"),
        OUTSIDE_REPORT("U");

        private final String prefix;

        TeamActor(String prefix) {
            this.prefix = prefix;
        }

        public String marker(LeaveFixture fixture) {
            return prefix + fixture.marker().substring(1);
        }
    }

    private static LeaveFixture withEntitlement(int entitledDays) {
        return new LeaveFixture("R" + UUID.randomUUID().toString().replace("-", "").substring(0, 9), entitledDays);
    }

    /** Creates the temporary ESS password separately from reportable fixture inputs. */
    public static String newEmployeePassword() {
        return "aA1!" + UUID.randomUUID().toString().replace("-", "").substring(0, 24);
    }

    /** Input data passed from the creator to the journey. */
    public record LeaveFixture(String marker, int entitledDays) {
        public LeaveFixture {
            if (!marker.matches("R[0-9a-f]{9}")) {
                throw new IllegalArgumentException("Invalid Leave fixture marker");
            }
        }
    }
}
