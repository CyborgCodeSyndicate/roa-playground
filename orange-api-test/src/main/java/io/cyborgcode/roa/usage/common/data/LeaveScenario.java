package io.cyborgcode.roa.usage.common.data;

import io.cyborgcode.roa.api.core.Endpoint;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.usage.api.OrangeHrmEndpoints;
import io.cyborgcode.roa.usage.api.authentication.OrangeHrmSession;
import io.cyborgcode.roa.usage.common.data.creator.LeaveFixture;
import io.cyborgcode.roa.usage.db.LeavePersistence;
import java.util.Objects;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.Getter;

/** Tracks the resources and baseline that belong to one Quest invocation. */
@Getter
public final class LeaveScenario {
    private enum Key {
        OWNED_LEAVE_SCENARIO
    }

    private final LeaveFixture fixture;
    private final LeaveCalendar calendar;
    private int employeeNumber;
    private int accountId;
    private int leaveTypeId;
    private int entitlementId;
    private int requestId;
    private LeavePersistence baseline;
    @Getter(AccessLevel.NONE)
    private OrangeHrmSession employeeSession;

    private LeaveScenario(LeaveFixture fixture, LeaveCalendar calendar) {
        this.fixture = fixture;
        this.calendar = calendar;
    }

    /** Registers ownership before the first create so teardown can recover by marker. */
    public static LeaveScenario start(SuperQuest quest, LeaveFixture fixture, LeaveCalendar calendar) {
        LeaveScenario scenario = new LeaveScenario(fixture, calendar);
        quest.getStorage().put(Key.OWNED_LEAVE_SCENARIO, scenario);
        return scenario;
    }

    public static Optional<LeaveScenario> find(SuperQuest quest) {
        return Optional.ofNullable(quest.getStorage().get(Key.OWNED_LEAVE_SCENARIO, LeaveScenario.class));
    }

    public static LeaveScenario require(SuperQuest quest) {
        return find(quest).orElseThrow(() -> new IllegalStateException("The owned leave scenario has not been prepared"));
    }

    public void recordEmployee(int employeeNumber) {
        this.employeeNumber = employeeNumber;
    }

    public void recordAccount(int accountId) {
        this.accountId = accountId;
    }

    public void recordLeaveType(int leaveTypeId) {
        this.leaveTypeId = leaveTypeId;
    }

    public void recordEntitlement(int entitlementId) {
        this.entitlementId = entitlementId;
    }

    public void recordRequest(int requestId) {
        this.requestId = requestId;
    }

    public void recordBaseline(LeavePersistence baseline) {
        this.baseline = baseline;
    }

    public void recordEmployeeSession(OrangeHrmSession employeeSession) {
        this.employeeSession = Objects.requireNonNull(employeeSession);
    }

    /** Applies the invocation's ESS session to an employee operation. */
    public Endpoint<OrangeHrmEndpoints> asEmployee(Endpoint<OrangeHrmEndpoints> endpoint) {
        return Objects.requireNonNull(employeeSession, "The owned employee has not signed in").withSession(endpoint);
    }
}
