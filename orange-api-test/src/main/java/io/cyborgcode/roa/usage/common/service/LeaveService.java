package io.cyborgcode.roa.usage.common.service;

import static io.cyborgcode.roa.api.storage.StorageKeysApi.API;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.BODY;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.FROM_DATE;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.GET_LEAVE_BALANCE;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.GET_MY_LEAVE_REQUESTS;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.LEAVE_REQUEST_ID;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.LEAVE_TYPE_ID;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.POST_LEAVE_REQUEST;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.PUT_MY_LEAVE_REQUEST;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.TO_DATE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.AVAILABLE_BALANCE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.ERROR_MESSAGE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.FIRST_REQUEST_EMPLOYEE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.FIRST_REQUEST_END;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.FIRST_REQUEST_PENDING_DAYS;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.FIRST_REQUEST_START;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.FIRST_REQUEST_STATUS_IDS;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.FIRST_REQUEST_TYPE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.ID;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.LEAVE_TYPE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.TOTAL;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_API;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_LEAVE_PERSISTENCE;
import static io.cyborgcode.roa.usage.common.constants.LeaveConstants.PENDING_APPROVAL;
import static io.cyborgcode.roa.usage.common.constants.LeaveConstants.WORKING_DAYS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static org.apache.http.HttpStatus.SC_OK;

import io.cyborgcode.roa.api.core.Endpoint;
import io.cyborgcode.roa.framework.annotation.Ring;
import io.cyborgcode.roa.framework.chain.FluentService;
import io.cyborgcode.roa.usage.api.OrangeHrmEndpoints;
import io.cyborgcode.roa.usage.api.OrangeHrmFields;
import io.cyborgcode.roa.usage.api.authentication.OrangeHrmSession;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.LeaveAction;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.LeaveRequest;
import io.cyborgcode.roa.usage.common.data.creator.DataCreatorFunctions.LeaveFixture;
import io.cyborgcode.roa.usage.common.service.LeavePersistenceService.Snapshot;
import io.cyborgcode.roa.validator.core.Assertion;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import java.time.LocalDate;
import java.util.List;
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
        validateBalance(scenario.fixture.entitledDays());
        validateEmptyListing();
        scenario.baseline = quest.use(RING_OF_LEAVE_PERSISTENCE).verifyInitialEntitlement(scenario);
        return this;
    }

    public LeaveService submitFridayThroughMonday() {
        Scenario scenario = scenario();
        Dates dates = scenario.dates;
        quest.use(RING_OF_API).requestAndValidate(asEmployee(POST_LEAVE_REQUEST),
                LeaveRequest.fullDay(scenario.leaveTypeId, dates.friday(), dates.monday()),
                status(SC_OK), field(LEAVE_TYPE, scenario.leaveTypeId));
        int requestId = response(POST_LEAVE_REQUEST).jsonPath().getInt(ID.path());
        Assertions.assertTrue(requestId > 0, "Response contains a positive identity at " + ID.path());
        scenario.requestId = requestId;
        return this;
    }

    /** Verifies the reservation and retains the checked rows for a subsequent rejection assertion. */
    public LeaveService verifyTwoDaysReserved() {
        Scenario scenario = scenario();
        int remainingBalance = scenario.fixture.entitledDays() - WORKING_DAYS;
        validateBalance(remainingBalance);
        validatePendingListing();
        scenario.baseline = quest.use(RING_OF_LEAVE_PERSISTENCE).verifyPendingReservation(scenario);
        log.info("SCRUM-1 pending employee={} request={} allocatedDays={} remainingBalance={}",
                scenario.employeeNumber, scenario.requestId, WORKING_DAYS, remainingBalance);
        return this;
    }

    public LeaveService rejectOverlap() {
        LocalDate friday = scenario().dates.friday();
        rejectRequest(friday, friday, "Overlapping Leave Request Found");
        return this;
    }

    public LeaveService rejectInsufficientBalance() {
        Dates dates = scenario().dates;
        rejectRequest(dates.friday(), dates.monday(), "Leave Balance Exceeded");
        return this;
    }

    public LeaveService verifyRejectionPreservedState() {
        Scenario scenario = scenario();
        int balance = scenario.fixture.entitledDays();
        if (scenario.requestId == 0) {
            validateEmptyListing();
        } else {
            validatePendingListing();
            balance -= WORKING_DAYS;
        }
        validateBalance(balance);
        quest.use(RING_OF_LEAVE_PERSISTENCE).verifyRejectionPreservedState(scenario, scenario.baseline);
        log.info("SCRUM-1 rejection employee={} request={} unchangedBalance={} unchangedDB=true",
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
        return validateBalance(scenario().leaveTypeId, expectedDays);
    }

    /** Uses the leave type recovered by cleanup when verifying restored balance. */
    public LeaveService validateBalance(int leaveTypeId, int expectedDays) {
        quest.use(RING_OF_API).requestAndValidate(
                asEmployee(GET_LEAVE_BALANCE.withPathParam(LEAVE_TYPE_ID, leaveTypeId)), status(SC_OK));
        LeavePersistenceService.assertDays(expectedDays, response(GET_LEAVE_BALANCE).jsonPath().get(AVAILABLE_BALANCE.path()),
                "Employee's available leave balance");
        return this;
    }

    public LeaveService validateEmptyListing() {
        JsonPath myLeave = myLeave();
        Assertions.assertEquals(0, myLeave.getInt(TOTAL.path()), "My Leave Requests has no owned requests");
        Assertions.assertTrue(myLeave.getList(ID.path()).isEmpty(), "My Leave Requests returns no owned IDs");
        return this;
    }

    public LeaveService validatePendingListing() {
        Scenario scenario = scenario();
        JsonPath myLeave = myLeave();
        Dates dates = scenario.dates;
        Assertions.assertAll("My Leave Requests retains one pending full-day request",
                () -> Assertions.assertEquals(1, myLeave.getInt(TOTAL.path()), "Exactly one owned request"),
                () -> Assertions.assertEquals(List.of(scenario.requestId), myLeave.getList(ID.path(), Integer.class),
                        "Only the original ID"),
                () -> Assertions.assertEquals(scenario.leaveTypeId, myLeave.getInt(FIRST_REQUEST_TYPE.path()), "List leave type"),
                () -> Assertions.assertEquals(scenario.employeeNumber, myLeave.getInt(FIRST_REQUEST_EMPLOYEE.path()), "List employee"),
                () -> Assertions.assertEquals(dates.friday().toString(), myLeave.getString(FIRST_REQUEST_START.path()), "List first date"),
                () -> Assertions.assertEquals(dates.monday().toString(), myLeave.getString(FIRST_REQUEST_END.path()), "List last date"),
                () -> Assertions.assertEquals(List.of(PENDING_APPROVAL),
                        myLeave.getList(FIRST_REQUEST_STATUS_IDS.path(), Integer.class), "Only Pending Approval is shown"),
                () -> LeavePersistenceService.assertDays(WORKING_DAYS, myLeave.get(FIRST_REQUEST_PENDING_DAYS.path()), "Pending days"));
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

    /** Dates selected from the effective leave calendar for one scenario. */
    public record Dates(LocalDate periodStart, LocalDate periodEnd, LocalDate friday, LocalDate monday) {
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
        private Snapshot baseline;
        @Getter(AccessLevel.NONE)
        private OrangeHrmSession employeeSession;

        private Scenario(LeaveFixture fixture, Dates dates) {
            this.fixture = fixture;
            this.dates = dates;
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
    }
}
