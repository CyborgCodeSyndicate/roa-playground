package io.cyborgcode.roa.usage.common.service;

import io.cyborgcode.roa.usage.common.data.state.LeaveDates;
import io.cyborgcode.roa.usage.common.data.state.LeaveScenario;
import io.cyborgcode.roa.usage.common.data.state.TeamMember;
import static io.cyborgcode.roa.api.storage.StorageKeysApi.API;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.BODY;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.GET_LEAVE_BALANCE;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.GET_MY_LEAVE_REQUESTS;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.POST_ENTITLEMENT;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.POST_LEAVE_REQUEST;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.PUT_MY_LEAVE_REQUEST;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.PUT_TEAM_LEAVE_REQUEST;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.AVAILABLE_BALANCE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.ERROR_MESSAGE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.FIRST_REQUEST_EMPLOYEE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.FIRST_REQUEST_END;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.FIRST_REQUEST_START;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.FIRST_REQUEST_STATUS_DAYS;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.FIRST_REQUEST_STATUS_IDS;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.FIRST_REQUEST_TYPE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.GRANTED_BALANCE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.ID;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.INVALID_PARAMETER_KEYS;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.LEAVE_TYPE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.TOTAL;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_API;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_LEAVE_PERSISTENCE;
import static io.cyborgcode.roa.usage.common.data.constants.LeaveConstants.APPROVE_ACTION;
import static io.cyborgcode.roa.usage.common.data.constants.LeaveConstants.CANCEL_ACTION;
import static io.cyborgcode.roa.usage.common.data.constants.LeaveConstants.LEAVE_ACTION_NOT_ALLOWED;
import static io.cyborgcode.roa.usage.common.data.constants.LeaveConstants.OVERLAPPING_LEAVE_REQUEST;
import static io.cyborgcode.roa.usage.common.data.constants.LeaveConstants.PENDING_APPROVAL;
import static io.cyborgcode.roa.usage.common.data.constants.LeaveConstants.REJECTED;
import static io.cyborgcode.roa.usage.common.data.constants.LeaveConstants.REJECT_ACTION;
import static io.cyborgcode.roa.usage.common.data.constants.LeaveConstants.SCHEDULED;
import static io.cyborgcode.roa.usage.common.data.constants.OrangeHrmApiParameters.ENTITLEMENT;
import static io.cyborgcode.roa.usage.common.data.constants.OrangeHrmApiParameters.FROM_DATE;
import static io.cyborgcode.roa.usage.common.data.constants.OrangeHrmApiParameters.LEAVE_REQUEST_ID;
import static io.cyborgcode.roa.usage.common.data.constants.OrangeHrmApiParameters.LEAVE_TYPE_ID;
import static io.cyborgcode.roa.usage.common.data.constants.OrangeHrmApiParameters.TO_DATE;
import static io.cyborgcode.roa.usage.common.data.constants.TeamActor.DIRECT_SUPERVISOR;
import static io.cyborgcode.roa.usage.common.data.constants.TeamActor.OUTSIDE_SUPERVISOR;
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
import io.cyborgcode.roa.usage.common.data.constants.TeamActor;
import io.cyborgcode.roa.usage.common.data.state.LeaveFixture;
import io.cyborgcode.roa.validator.core.Assertion;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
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
    public LeaveService beginScenario(LeaveFixture fixture, LeaveDates dates) {
        quest.getStorage().put(Key.OWNED_LEAVE_SCENARIO, new LeaveScenario(fixture, dates));
        return this;
    }

    public Optional<LeaveScenario> findScenario() {
        return Optional.ofNullable(quest.getStorage().get(Key.OWNED_LEAVE_SCENARIO, LeaveScenario.class));
    }

    public LeaveScenario scenario() {
        return findScenario().orElseThrow(() -> new IllegalStateException("The owned leave scenario has not been prepared"));
    }

    public LeaveService signInEmployee(String password) {
        LeaveScenario scenario = scenario();
        scenario.recordEmployeeSession(OrangeHrmSession.login(quest, scenario.getFixture().marker(), password));
        return this;
    }

    public LeaveService verifyEntitledEmployee() {
        LeaveScenario scenario = scenario();
        validateEntitlementBalance(scenario.getFixture().entitledDays(), scenario.getFixture().entitledDays());
        validateEmptyListing();
        scenario.recordInitialEntitlement(quest.use(RING_OF_LEAVE_PERSISTENCE).verifyInitialEntitlement(scenario));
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
        LeaveScenario scenario = scenario();
        int reservedDays = scenario.expectedReservationDays();
        int granted = scenario.getFixture().entitledDays() + addedDays;
        validateEntitlementBalance(granted, granted - reservedDays);
        if (reservedDays == 0) {
            validateEmptyListing();
        } else {
            validateListing(PENDING_APPROVAL);
        }
        quest.use(RING_OF_LEAVE_PERSISTENCE).verifyEntitlementTopUp(scenario, scenario.getBaseline(), granted);
        return this;
    }

    private Entitlement entitlementAdjustment(int days) {
        LeaveScenario scenario = scenario();
        LeaveDates dates = scenario.getDates();
        return new Entitlement(scenario.getEmployeeNumber(), scenario.getLeaveTypeId(), days,
                dates.periodStart().toString(), dates.periodEnd().toString());
    }

    public LeaveService submitFridayThroughMonday() {
        return submitFullDayRequest();
    }

    public LeaveService submitFullDayRequest() {
        LeaveScenario scenario = scenario();
        LeaveDates dates = scenario.getDates();
        quest.use(RING_OF_API).requestAndValidate(asEmployee(POST_LEAVE_REQUEST),
                LeaveRequest.fullDay(scenario.getLeaveTypeId(), dates.from(), dates.to()),
                status(SC_OK), field(LEAVE_TYPE, scenario.getLeaveTypeId()));
        int requestId = response(POST_LEAVE_REQUEST).jsonPath().getInt(ID.path());
        Assertions.assertTrue(requestId > 0, "Response contains a positive identity at " + ID.path());
        scenario.recordRequest(requestId);
        return this;
    }

    /** Verifies the expected pending reservation and retains its rows for later comparisons. */
    public LeaveService verifyPendingReservation() {
        LeaveScenario scenario = scenario();
        int reservedDays = scenario.expectedReservationDays();
        int grantedDays = scenario.getFixture().entitledDays();
        int remainingBalance = grantedDays - reservedDays;
        validateEntitlementBalance(grantedDays, remainingBalance);
        validateListing(PENDING_APPROVAL);
        scenario.recordBaseline(quest.use(RING_OF_LEAVE_PERSISTENCE).verifyPendingReservation(scenario));
        log.info("Leave pending employee={} request={} allocatedDays={} remainingBalance={}",
                scenario.getEmployeeNumber(), scenario.getRequestId(), reservedDays, remainingBalance);
        return this;
    }

    public LeaveService approveAsDirectSupervisor() {
        return decide(DIRECT_SUPERVISOR, APPROVE_ACTION, status(SC_OK), field(ID, scenario().getRequestId()));
    }

    public LeaveService rejectAsDirectSupervisor() {
        return decide(DIRECT_SUPERVISOR, REJECT_ACTION, status(SC_OK), field(ID, scenario().getRequestId()));
    }

    public LeaveService approveRejectedAsDirectSupervisor() {
        return decide(DIRECT_SUPERVISOR, APPROVE_ACTION, status(SC_BAD_REQUEST),
                field(ERROR_MESSAGE, LEAVE_ACTION_NOT_ALLOWED));
    }

    public LeaveService approveAsUnrelatedSupervisor() {
        return decide(OUTSIDE_SUPERVISOR, APPROVE_ACTION, status(SC_FORBIDDEN));
    }

    public LeaveService verifyScheduledWithOriginalReservation() {
        LeaveScenario scenario = scenario();
        validateListing(SCHEDULED);
        validateBalance(scenario.getFixture().entitledDays() - scenario.expectedReservationDays());
        quest.use(RING_OF_LEAVE_PERSISTENCE).verifyScheduledReservation(scenario, scenario.getBaseline());
        return this;
    }

    /** Verifies a release and retains the resulting state for any later action on the request. */
    public LeaveService verifyReleasedReservation(int expectedStatus) {
        LeaveScenario scenario = scenario();
        int granted = scenario.getFixture().entitledDays();
        validateListing(expectedStatus);
        validateEntitlementBalance(granted, granted);
        scenario.recordBaseline(quest.use(RING_OF_LEAVE_PERSISTENCE).verifyReleasedReservation(scenario, expectedStatus));
        log.info("Leave reservation released employee={} request={} status={} grantedDays={} availableDays={} "
                        + "allocations=0 usedDaysRestored=true",
                scenario.getEmployeeNumber(), scenario.getRequestId(), expectedStatus, granted, granted);
        return this;
    }

    public LeaveService verifyRejectedUnchanged() {
        return verifyDecisionDenied(REJECTED, scenario().getFixture().entitledDays());
    }

    public LeaveService verifyPendingUnchanged() {
        LeaveScenario scenario = scenario();
        return verifyDecisionDenied(PENDING_APPROVAL, scenario.getFixture().entitledDays() - scenario.expectedReservationDays());
    }

    private LeaveService verifyDecisionDenied(int originalStatus, int balance) {
        LeaveScenario scenario = scenario();
        validateListing(originalStatus);
        validateBalance(balance);
        quest.use(RING_OF_LEAVE_PERSISTENCE).verifyRejectionPreservedState(scenario, scenario.getBaseline());
        return this;
    }

    private LeaveService decide(TeamActor supervisor, String action, Assertion... assertions) {
        LeaveScenario scenario = scenario();
        OrangeHrmSession session = scenario.teamMember(supervisor).session();
        quest.use(RING_OF_API).requestAndValidate(
                session.withSession(PUT_TEAM_LEAVE_REQUEST.withPathParam(LEAVE_REQUEST_ID, scenario.getRequestId())),
                new LeaveAction(action), assertions);
        return this;
    }

    public LeaveService signInSupervisor(TeamActor role, String password) {
        TeamMember member = scenario().teamMember(role);
        member.recordSession(OrangeHrmSession.login(quest, member.getMarker(), password));
        return this;
    }

    public LeaveService rejectOverlap() {
        LocalDate friday = scenario().getDates().from();
        rejectRequest(friday, friday, OVERLAPPING_LEAVE_REQUEST);
        return this;
    }

    public LeaveService rejectSelectedRange(String expectedMessage) {
        LeaveDates dates = scenario().getDates();
        rejectRequest(dates.from(), dates.to(), expectedMessage);
        return this;
    }

    public LeaveService verifyRejectionPreservedState() {
        LeaveScenario scenario = scenario();
        int balance = scenario.getFixture().entitledDays();
        if (scenario.getRequestId() == 0) {
            validateEmptyListing();
        } else {
            validateListing(PENDING_APPROVAL);
            balance -= scenario.expectedReservationDays();
        }
        validateEntitlementBalance(scenario.getFixture().entitledDays(), balance);
        quest.use(RING_OF_LEAVE_PERSISTENCE).verifyRejectionPreservedState(scenario, scenario.getBaseline());
        log.info("Leave rejection employee={} request={} unchangedBalance={} unchangedDB=true",
                scenario.getEmployeeNumber(), scenario.getRequestId(), balance);
        return this;
    }

    public LeaveService cancelRequest(int requestId) {
        quest.use(RING_OF_API).requestAndValidate(
                asEmployee(PUT_MY_LEAVE_REQUEST.withPathParam(LEAVE_REQUEST_ID, requestId)),
                new LeaveAction(CANCEL_ACTION), status(SC_OK));
        return this;
    }

    public LeaveService validateBalance(int expectedDays) {
        return validateBalance(scenario().getLeaveTypeId(), BigDecimal.valueOf(expectedDays));
    }

    /** Uses the leave type recovered by cleanup when verifying restored balance. */
    public LeaveService validateBalance(int leaveTypeId, BigDecimal expectedDays) {
        JsonPath balance = employeeBalance(leaveTypeId);
        LeavePersistenceService.assertDays(expectedDays, balance.get(AVAILABLE_BALANCE.path()),
                "Employee's available leave balance");
        return this;
    }

    private void validateEntitlementBalance(int granted, int available) {
        JsonPath balance = employeeBalance(scenario().getLeaveTypeId());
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
        LeaveScenario scenario = scenario();
        JsonPath myLeave = myLeave();
        LeaveDates dates = scenario.getDates();
        String listingEnd = dates.from().equals(dates.to()) ? null : dates.to().toString();
        Assertions.assertAll("My Leave Requests shows the original full-day request",
                () -> Assertions.assertEquals(1, myLeave.getInt(TOTAL.path()), "Exactly one owned request"),
                () -> Assertions.assertEquals(List.of(scenario.getRequestId()), myLeave.getList(ID.path(), Integer.class),
                        "Only the original ID"),
                () -> Assertions.assertEquals(scenario.getLeaveTypeId(), myLeave.getInt(FIRST_REQUEST_TYPE.path()), "List leave type"),
                () -> Assertions.assertEquals(scenario.getEmployeeNumber(), myLeave.getInt(FIRST_REQUEST_EMPLOYEE.path()), "List employee"),
                () -> Assertions.assertEquals(dates.from().toString(), myLeave.getString(FIRST_REQUEST_START.path()), "List first date"),
                () -> Assertions.assertEquals(listingEnd, myLeave.getString(FIRST_REQUEST_END.path()), "List last date"),
                () -> Assertions.assertEquals(List.of(expectedStatus),
                        myLeave.getList(FIRST_REQUEST_STATUS_IDS.path(), Integer.class), "Only the expected status is shown"),
                () -> LeavePersistenceService.assertDays(scenario.expectedReservationDays(),
                        myLeave.get(FIRST_REQUEST_STATUS_DAYS.path()), "Listed days"));
        return this;
    }

    private void rejectRequest(LocalDate from, LocalDate to, String expectedMessage) {
        quest.use(RING_OF_API).requestAndValidate(asEmployee(POST_LEAVE_REQUEST),
                LeaveRequest.fullDay(scenario().getLeaveTypeId(), from, to),
                status(SC_BAD_REQUEST), field(ERROR_MESSAGE, expectedMessage));
    }

    private JsonPath myLeave() {
        LeaveScenario scenario = scenario();
        LeaveDates dates = scenario.getDates();
        var listing = GET_MY_LEAVE_REQUESTS.withQueryParam(LEAVE_TYPE_ID, scenario.getLeaveTypeId())
                .withQueryParam(FROM_DATE, dates.periodStart().toString())
                .withQueryParam(TO_DATE, dates.periodEnd().toString());
        quest.use(RING_OF_API).requestAndValidate(asEmployee(listing), status(SC_OK));
        return response(GET_MY_LEAVE_REQUESTS).jsonPath();
    }

    private Endpoint<OrangeHrmEndpoints> asEmployee(Endpoint<OrangeHrmEndpoints> endpoint) {
        return scenario().employeeSession().withSession(endpoint);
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
}
