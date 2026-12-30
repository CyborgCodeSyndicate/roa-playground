package io.cyborgcode.roa.usage.common.data.state;

import io.cyborgcode.roa.usage.api.authentication.OrangeHrmSession;
import io.cyborgcode.roa.usage.common.data.constants.TeamActor;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import lombok.AccessLevel;
import lombok.Getter;

/** Leave data owned by one Quest invocation from provisioning through teardown. */
@Getter
public final class LeaveScenario {
    private final LeaveFixture fixture;
    private final LeaveDates dates;
    private int employeeNumber;
    private int accountId;
    private int leaveTypeId;
    private int entitlementId;
    private int requestId;
    private int additionalRequestId;
    private LocalDate additionalRequestDate;
    @Getter(AccessLevel.NONE)
    private final Map<TeamActor, TeamMember> team = new EnumMap<>(TeamActor.class);
    private LeaveSnapshot initialEntitlement;
    private LeaveSnapshot baseline;
    @Getter(AccessLevel.NONE)
    private OrangeHrmSession employeeSession;

    public LeaveScenario(LeaveFixture fixture, LeaveDates dates) {
        this.fixture = fixture;
        this.dates = dates;
    }

    public int expectedReservationDays() {
        return dates.workingDates().size();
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

    /** Returns the primary request for actions that need an existing request. */
    public int requireRequestId() {
        if (requestId <= 0) {
            throw new IllegalStateException("The owned leave request has not been submitted");
        }
        return requestId;
    }

    public void recordAdditionalRequest(int requestId, LocalDate date) {
        additionalRequestId = requestId;
        additionalRequestDate = date;
    }

    public void recordInitialEntitlement(LeaveSnapshot snapshot) {
        initialEntitlement = snapshot;
        baseline = snapshot;
    }

    public void recordBaseline(LeaveSnapshot baseline) {
        this.baseline = baseline;
    }

    public void recordEmployeeSession(OrangeHrmSession session) {
        employeeSession = session;
    }

    public OrangeHrmSession employeeSession() {
        return Objects.requireNonNull(employeeSession, "The owned employee has not signed in");
    }

    /** Registers a checked auxiliary marker before its first fixture write. */
    public TeamMember registerTeamMember(TeamActor actor, String marker) {
        TeamMember member = new TeamMember(marker);
        team.put(actor, member);
        return member;
    }

    public TeamMember teamMember(TeamActor actor) {
        return team.get(actor);
    }

    public Map<TeamActor, TeamMember> teamMembers() {
        return Map.copyOf(team);
    }
}
