package io.cyborgcode.roa.usage.common.data.creator;

import io.cyborgcode.roa.usage.common.data.constants.TeamActor;
import io.cyborgcode.roa.usage.common.data.state.LeaveFixture;
import io.cyborgcode.roa.usage.common.data.state.SupervisedLeaveFixture;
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

    static SupervisedLeaveFixture directSupervisorFixture() {
        return new SupervisedLeaveFixture(fiveDayLeaveFixture(), false);
    }

    static SupervisedLeaveFixture unrelatedSupervisorFixture() {
        return new SupervisedLeaveFixture(fiveDayLeaveFixture(), true);
    }

    /** Derives an auxiliary marker from the same invocation's primary marker. */
    public static String teamMarker(TeamActor actor, LeaveFixture fixture) {
        return actor.prefix() + fixture.marker().substring(1);
    }

    private static LeaveFixture withEntitlement(int entitledDays) {
        return new LeaveFixture("R" + UUID.randomUUID().toString().replace("-", "").substring(0, 9), entitledDays);
    }

    /** Creates the temporary ESS password separately from reportable fixture inputs. */
    public static String newEmployeePassword() {
        return "aA1!" + UUID.randomUUID().toString().replace("-", "").substring(0, 24);
    }
}
