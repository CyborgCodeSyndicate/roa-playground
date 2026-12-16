package io.cyborgcode.roa.usage.common.service;

import static io.cyborgcode.roa.api.storage.StorageKeysApi.API;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.BODY;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.GET_LEAVE_BALANCE;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.GET_MY_LEAVE_REQUESTS;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.POST_LEAVE_REQUEST;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.POST_ENTITLEMENT;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.PUT_MY_LEAVE_REQUEST;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.PUT_TEAM_LEAVE_REQUEST;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.AVAILABLE_BALANCE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.ERROR_MESSAGE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.FIRST_REQUEST_EMPLOYEE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.FIRST_REQUEST_END;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.FIRST_REQUEST_PENDING_DAYS;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.FIRST_REQUEST_START;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.FIRST_REQUEST_STATUS_IDS;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.FIRST_REQUEST_TYPE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.ID;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.GRANTED_BALANCE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.INVALID_PARAMETER_KEYS;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.LEAVE_TYPE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.TOTAL;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_API;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_LEAVE_PERSISTENCE;
import static io.cyborgcode.roa.usage.common.constants.LeaveConstants.LEAVE_ACTION_NOT_ALLOWED;
import static io.cyborgcode.roa.usage.common.constants.LeaveConstants.LEAVE_BALANCE_EXCEEDED;
import static io.cyborgcode.roa.usage.common.constants.LeaveConstants.OVERLAPPING_LEAVE_REQUEST;
import static io.cyborgcode.roa.usage.common.constants.LeaveConstants.PENDING_APPROVAL;
import static io.cyborgcode.roa.usage.common.constants.LeaveConstants.REJECTED;
import static io.cyborgcode.roa.usage.common.constants.LeaveConstants.SCHEDULED;
import static io.cyborgcode.roa.usage.common.constants.OrangeHrmApiParameters.ENTITLEMENT;
import static io.cyborgcode.roa.usage.common.constants.OrangeHrmApiParameters.FROM_DATE;
import static io.cyborgcode.roa.usage.common.constants.OrangeHrmApiParameters.LEAVE_REQUEST_ID;
import static io.cyborgcode.roa.usage.common.constants.OrangeHrmApiParameters.LEAVE_TYPE_ID;
import static io.cyborgcode.roa.usage.common.constants.OrangeHrmApiParameters.TO_DATE;
import static io.cyborgcode.roa.usage.common.data.creator.DataCreatorFunctions.TeamActor.DIRECT_SUPERVISOR;
import static io.cyborgcode.roa.usage.common.data.creator.DataCreatorFunctions.TeamActor.OUTSIDE_SUPERVISOR;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static org.apache.http.HttpStatus.SC_FORBIDDEN;
import static org.apache.http.HttpStatus.SC_OK;
import static org.apache.http.HttpStatus.SC_UNPROCESSABLE_ENTITY;

import io.cyborgcode.roa.api.core.Endpoint;
import io.cyborgcode.roa.framework.annotation.Ring;
import io.cyborgcode.roa.framework.chain.FluentService;
import io.cyborgcode.roa.usage.api.OrangeHrmEndpoints;
import io.cyborgcode.roa.usage.api.OrangeHrmFields;
import io.cyborgcode.roa.usage.api.authentication.OrangeHrmSession;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.Entitlement;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.LeaveAction;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.LeaveRequest;
import io.cyborgcode.roa.usage.common.data.creator.DataCreatorFunctions.LeaveFixture;
import io.cyborgcode.roa.usage.common.data.creator.DataCreatorFunctions.TeamActor;
import io.cyborgcode.roa.usage.common.service.LeavePersistenceService.Snapshot;
import io.cyborgcode.roa.validator.core.Assertion;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.extern.log4j.Log4j2;
import org.junit.jupiter.api.Assertions;

/** Composes the employee's leave operations and their API and persistence checks. */
@Ring("Full-day leave")
@Log4j2
public class LeaveService extends FluentService {
    private enum Key {
        OWNED_LEAVE_SCENARIO
    }

    /** Registers the owned marker before any fixture writes. */
    public LeaveService beginScenario(LeaveFixture fixture, Dates dates) {
        quest.getStorage().put(Key.OWNED_LEAVE_SCENARIO, new Scenario(fixture, dates));
        return this;
    }

    public Optional<Scenario> findScenario() {
        return Optional.ofNullable(quest.getStorage().get(Key.OWNED_LEAVE_SCENARIO, Scenario.class));
    }

    public Scenario scenario() {
        return findScenario().orElseThrow(() -> new IllegalStateException("The owned leave scenario has not been prepared"));
    }

    public LeaveService signInEmployee(String password) {
        Scenario scenario = scenario();
        scenario.employeeSession = OrangeHrmSession.login(quest, scenario.fixture.marker(), password);
        return this;
    }

    public LeaveService verifyEntitledEmployee() {
        Scenario scenario = scenario();
        validateEntitlementBalance(scenario.fixture.entitledDays(), scenario.fixture.entitledDays());
        validateEmptyListing();
        scenario.baseline = quest.use(RING_OF_LEAVE_PERSISTENCE).verifyInitialEntitlement(scenario);
        return this;
    }

    public LeaveService addEntitlementDays(int days) {
        quest.use(RING_OF_API).requestAndValidate(POST_ENTITLEMENT, entitlementAdjustment(days), status(SC_OK));
        return this;
    }

    public LeaveService rejectEntitlementAdjustment(int days) {
        quest.use(RING_OF_API).requestAndValidate(POST_ENTITLEMENT, entitlementAdjustment(days), status(SC_UNPROCESSABLE_ENTITY));
        Assertions.assertEquals(List.of(ENTITLEMENT),
                response(POST_ENTITLEMENT).jsonPath().getList(INVALID_PARAMETER_KEYS.path(), String.class),
                "The adjustment amount is the only invalid parameter");
        return this;
    }

    public LeaveService verifyEntitlementTopUp(int addedDays) {
        Scenario scenario = scenario();
        int reservedDays = scenario.expectedReservationDays();
        int granted = scenario.fixture.entitledDays() + addedDays;
        validateEntitlementBalance(granted, granted - reservedDays);
        if (reservedDays == 0) {
            validateEmptyListing();
        } else {
            validateListing(PENDING_APPROVAL);
        }
        quest.use(RING_OF_LEAVE_PERSISTENCE).verifyEntitlementTopUp(scenario, scenario.baseline, granted);
        return this;
    }

    private Entitlement entitlementAdjustment(int days) {
        Scenario scenario = scenario();
        Dates dates = scenario.dates;
        return new Entitlement(scenario.employeeNumber, scenario.leaveTypeId, days,
                dates.periodStart().toString(), dates.periodEnd().toString());
    }

    public LeaveService submitFridayThroughMonday() {
        return submitFullDayRequest();
    }

    public LeaveService submitFullDayRequest() {
        Scenario scenario = scenario();
        Dates dates = scenario.dates;
        quest.use(RING_OF_API).requestAndValidate(asEmployee(POST_LEAVE_REQUEST),
                LeaveRequest.fullDay(scenario.leaveTypeId, dates.from(), dates.to()),
                status(SC_OK), field(LEAVE_TYPE, scenario.leaveTypeId));
        int requestId = response(POST_LEAVE_REQUEST).jsonPath().getInt(ID.path());
        Assertions.assertTrue(requestId > 0, "Response contains a positive identity at " + ID.path());
        scenario.requestId = requestId;
        return this;
    }

    /** Verifies the expected pending reservation and retains its rows for later comparisons. */
    public LeaveService verifyPendingReservation() {
        Scenario scenario = scenario();
        int reservedDays = scenario.expectedReservationDays();
        int remainingBalance = scenario.fixture.entitledDays() - reservedDays;
        validateBalance(remainingBalance);
        validateListing(PENDING_APPROVAL);
        scenario.baseline = quest.use(RING_OF_LEAVE_PERSISTENCE).verifyPendingReservation(scenario);
        log.info("Leave pending employee={} request={} allocatedDays={} remainingBalance={}",
                scenario.employeeNumber, scenario.requestId, reservedDays, remainingBalance);
        return this;
    }

    public LeaveService approveAsDirectSupervisor() {
        return decide(DIRECT_SUPERVISOR, "APPROVE", status(SC_OK), field(ID, scenario().requestId));
    }

    public LeaveService rejectAsDirectSupervisor() {
        return decide(DIRECT_SUPERVISOR, "REJECT", status(SC_OK), field(ID, scenario().requestId));
    }

    public LeaveService approveRejectedAsDirectSupervisor() {
        return decide(DIRECT_SUPERVISOR, "APPROVE", status(SC_BAD_REQUEST),
                field(ERROR_MESSAGE, LEAVE_ACTION_NOT_ALLOWED));
    }

    public LeaveService approveAsUnrelatedSupervisor() {
        return decide(OUTSIDE_SUPERVISOR, "APPROVE", status(SC_FORBIDDEN));
    }

    public LeaveService verifyScheduledWithOriginalReservation() {
        Scenario scenario = scenario();
        validateListing(SCHEDULED);
        validateBalance(scenario.fixture.entitledDays() - scenario.expectedReservationDays());
        quest.use(RING_OF_LEAVE_PERSISTENCE).verifyScheduledReservation(scenario, scenario.baseline);
        return this;
    }

    public LeaveService verifyRejectedAndRememberState() {
        Scenario scenario = scenario();
        validateListing(REJECTED);
        validateBalance(scenario.fixture.entitledDays());
        scenario.baseline = quest.use(RING_OF_LEAVE_PERSISTENCE).verifyReleasedReservation(scenario, scenario.baseline);
        return this;
    }

    public LeaveService verifyRejectedUnchanged() {
        return verifyDecisionDenied(REJECTED, scenario().fixture.entitledDays());
    }

    public LeaveService verifyPendingUnchanged() {
        Scenario scenario = scenario();
        return verifyDecisionDenied(PENDING_APPROVAL, scenario.fixture.entitledDays() - scenario.expectedReservationDays());
    }

    private LeaveService verifyDecisionDenied(int originalStatus, int balance) {
        Scenario scenario = scenario();
        validateListing(originalStatus);
        validateBalance(balance);
        quest.use(RING_OF_LEAVE_PERSISTENCE).verifyRejectionPreservedState(scenario, scenario.baseline);
        return this;
    }

    private LeaveService decide(TeamActor supervisor, String action, Assertion... assertions) {
        Scenario scenario = scenario();
        TeamMember actor = scenario.team.get(supervisor);
        OrangeHrmSession session = Objects.requireNonNull(actor.session, "Supervisor must be signed in");
        quest.use(RING_OF_API).requestAndValidate(
                session.withSession(PUT_TEAM_LEAVE_REQUEST.withPathParam(LEAVE_REQUEST_ID, scenario.requestId)),
                new LeaveAction(action), assertions);
        return this;
    }

    public LeaveService signInSupervisor(TeamActor role, String password) {
        TeamMember member = scenario().team.get(role);
        member.session = OrangeHrmSession.login(quest, member.marker, password);
        return this;
    }

    public LeaveService rejectOverlap() {
        LocalDate friday = scenario().dates.from();
        rejectRequest(friday, friday, OVERLAPPING_LEAVE_REQUEST);
        return this;
    }

    public LeaveService rejectInsufficientBalance() {
        Dates dates = scenario().dates;
        rejectRequest(dates.from(), dates.to(), LEAVE_BALANCE_EXCEEDED);
        return this;
    }

    public LeaveService verifyRejectionPreservedState() {
        Scenario scenario = scenario();
        int balance = scenario.fixture.entitledDays();
        if (scenario.requestId == 0) {
            validateEmptyListing();
        } else {
            validateListing(PENDING_APPROVAL);
            balance -= scenario.expectedReservationDays();
        }
        validateEntitlementBalance(scenario.fixture.entitledDays(), balance);
        quest.use(RING_OF_LEAVE_PERSISTENCE).verifyRejectionPreservedState(scenario, scenario.baseline);
        log.info("Leave rejection employee={} request={} unchangedBalance={} unchangedDB=true",
                scenario.employeeNumber, scenario.requestId, balance);
        return this;
    }

    public LeaveService cancelRequest(int requestId) {
        quest.use(RING_OF_API).requestAndValidate(
                asEmployee(PUT_MY_LEAVE_REQUEST.withPathParam(LEAVE_REQUEST_ID, requestId)),
                new LeaveAction("CANCEL"), status(SC_OK));
        return this;
    }

    public LeaveService validateBalance(int expectedDays) {
        return validateBalance(scenario().leaveTypeId, BigDecimal.valueOf(expectedDays));
    }

    /** Uses the leave type recovered by cleanup when verifying restored balance. */
    public LeaveService validateBalance(int leaveTypeId, BigDecimal expectedDays) {
        JsonPath balance = employeeBalance(leaveTypeId);
        LeavePersistenceService.assertDays(expectedDays, balance.get(AVAILABLE_BALANCE.path()),
                "Employee's available leave balance");
        return this;
    }

    private void validateEntitlementBalance(int granted, int available) {
        JsonPath balance = employeeBalance(scenario().leaveTypeId);
        Assertions.assertAll("Employee leave entitlement balance",
                () -> LeavePersistenceService.assertDays(granted, balance.get(GRANTED_BALANCE.path()), "Granted days"),
                () -> LeavePersistenceService.assertDays(available, balance.get(AVAILABLE_BALANCE.path()), "Available days"));
    }

    private JsonPath employeeBalance(int leaveTypeId) {
        quest.use(RING_OF_API).requestAndValidate(
                asEmployee(GET_LEAVE_BALANCE.withPathParam(LEAVE_TYPE_ID, leaveTypeId)), status(SC_OK));
        return response(GET_LEAVE_BALANCE).jsonPath();
    }

    public LeaveService validateEmptyListing() {
        JsonPath myLeave = myLeave();
        Assertions.assertEquals(0, myLeave.getInt(TOTAL.path()), "My Leave Requests has no owned requests");
        Assertions.assertTrue(myLeave.getList(ID.path()).isEmpty(), "My Leave Requests returns no owned IDs");
        return this;
    }

    private LeaveService validateListing(int expectedStatus) {
        Scenario scenario = scenario();
        JsonPath myLeave = myLeave();
        Dates dates = scenario.dates;
        String listingEnd = dates.from().equals(dates.to()) ? null : dates.to().toString();
        Assertions.assertAll("My Leave Requests shows the original full-day request",
                () -> Assertions.assertEquals(1, myLeave.getInt(TOTAL.path()), "Exactly one owned request"),
                () -> Assertions.assertEquals(List.of(scenario.requestId), myLeave.getList(ID.path(), Integer.class),
                        "Only the original ID"),
                () -> Assertions.assertEquals(scenario.leaveTypeId, myLeave.getInt(FIRST_REQUEST_TYPE.path()), "List leave type"),
                () -> Assertions.assertEquals(scenario.employeeNumber, myLeave.getInt(FIRST_REQUEST_EMPLOYEE.path()), "List employee"),
                () -> Assertions.assertEquals(dates.from().toString(), myLeave.getString(FIRST_REQUEST_START.path()), "List first date"),
                () -> Assertions.assertEquals(listingEnd, myLeave.getString(FIRST_REQUEST_END.path()), "List last date"),
                () -> Assertions.assertEquals(List.of(expectedStatus),
                        myLeave.getList(FIRST_REQUEST_STATUS_IDS.path(), Integer.class), "Only the expected status is shown"),
                () -> LeavePersistenceService.assertDays(scenario.expectedReservationDays(),
                        myLeave.get(FIRST_REQUEST_PENDING_DAYS.path()), "Listed days"));
        return this;
    }

    private void rejectRequest(LocalDate from, LocalDate to, String expectedMessage) {
        quest.use(RING_OF_API).requestAndValidate(asEmployee(POST_LEAVE_REQUEST),
                LeaveRequest.fullDay(scenario().leaveTypeId, from, to),
                status(SC_BAD_REQUEST), field(ERROR_MESSAGE, expectedMessage));
    }

    private JsonPath myLeave() {
        Scenario scenario = scenario();
        Dates dates = scenario.dates;
        var listing = GET_MY_LEAVE_REQUESTS.withQueryParam(LEAVE_TYPE_ID, scenario.leaveTypeId)
                .withQueryParam(FROM_DATE, dates.periodStart().toString())
                .withQueryParam(TO_DATE, dates.periodEnd().toString());
        quest.use(RING_OF_API).requestAndValidate(asEmployee(listing), status(SC_OK));
        return response(GET_MY_LEAVE_REQUESTS).jsonPath();
    }

    private Endpoint<OrangeHrmEndpoints> asEmployee(Endpoint<OrangeHrmEndpoints> endpoint) {
        return Objects.requireNonNull(scenario().employeeSession, "The owned employee has not signed in").withSession(endpoint);
    }

    private Response response(OrangeHrmEndpoints endpoint) {
        return quest.getStorage().sub(API).get(endpoint, Response.class);
    }

    private static Assertion status(int expected) {
        return Assertion.builder().target(STATUS).type(IS).expected(expected).build();
    }

    private static Assertion field(OrangeHrmFields field, Object expected) {
        return Assertion.builder().target(BODY).key(field.path()).type(IS).expected(expected).build();
    }

    /** Effective period and dates selected for a full-day request, if any. */
    public record Dates(LocalDate periodStart, LocalDate periodEnd, List<LocalDate> workingDates) {
        public Dates {
            workingDates = List.copyOf(workingDates);
        }

        public LocalDate from() {
            return workingDates.isEmpty() ? periodStart : workingDates.get(0);
        }

        public LocalDate to() {
            return workingDates.isEmpty() ? periodEnd : workingDates.get(workingDates.size() - 1);
        }
    }

    /** Invocation data shared by the provisioning, leave and teardown operations. */
    @Getter
    public static final class Scenario {
        private final LeaveFixture fixture;
        private final Dates dates;
        private int employeeNumber;
        private int accountId;
        private int leaveTypeId;
        private int entitlementId;
        private int requestId;
        @Getter(AccessLevel.NONE)
        private final Map<TeamActor, TeamMember> team = new EnumMap<>(TeamActor.class);
        @Getter(AccessLevel.NONE)
        private Snapshot baseline;
        @Getter(AccessLevel.NONE)
        private OrangeHrmSession employeeSession;

        private Scenario(LeaveFixture fixture, Dates dates) {
            this.fixture = fixture;
            this.dates = dates;
        }

        int expectedReservationDays() {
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

        /** Registers an auxiliary fixture before its first write. */
        public TeamMember register(TeamActor actor) {
            TeamMember member = new TeamMember(actor.marker(fixture));
            team.put(actor, member);
            return member;
        }

        public Map<TeamActor, TeamMember> teamMembers() {
            return Map.copyOf(team);
        }
    }

    /** Ownership evidence for one auxiliary employee and optional account. */
    @Getter
    public static final class TeamMember {
        private final String marker;
        private int employee;
        private int account;
        @Getter(AccessLevel.NONE)
        private OrangeHrmSession session;

        private TeamMember(String marker) {
            this.marker = marker;
        }

        public void recordEmployee(int id) {
            employee = id;
        }

        public void recordAccount(int id) {
            account = id;
        }
    }
}
