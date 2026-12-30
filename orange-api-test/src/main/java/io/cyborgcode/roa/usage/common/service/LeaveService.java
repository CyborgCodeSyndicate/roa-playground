package io.cyborgcode.roa.usage.common.service;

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
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.BALANCE_PERIODS;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.ERROR_MESSAGE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.ERROR_STATUS;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.GRANTED_BALANCE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.ID;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.INVALID_PARAMETER_KEYS;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.LEAVE_TYPE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.LISTED_REQUEST_EMPLOYEE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.LISTED_REQUEST_END;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.LISTED_REQUEST_START;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.LISTED_REQUEST_STATUS_DAYS;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.LISTED_REQUEST_STATUS_IDS;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.LISTED_REQUEST_TYPE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.TOTAL;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_API;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_LEAVE_PERSISTENCE;
import static io.cyborgcode.roa.usage.common.data.constants.LeaveConstants.APPROVE_ACTION;
import static io.cyborgcode.roa.usage.common.data.constants.LeaveConstants.CANCELLED;
import static io.cyborgcode.roa.usage.common.data.constants.LeaveConstants.CANCEL_ACTION;
import static io.cyborgcode.roa.usage.common.data.constants.LeaveConstants.DAYS_PER_FULL_WORKDAY;
import static io.cyborgcode.roa.usage.common.data.constants.LeaveConstants.LEAVE_ACTION_NOT_ALLOWED;
import static io.cyborgcode.roa.usage.common.data.constants.LeaveConstants.OVERLAPPING_LEAVE_REQUEST;
import static io.cyborgcode.roa.usage.common.data.constants.LeaveConstants.PENDING_APPROVAL;
import static io.cyborgcode.roa.usage.common.data.constants.LeaveConstants.REJECTED;
import static io.cyborgcode.roa.usage.common.data.constants.LeaveConstants.REJECT_ACTION;
import static io.cyborgcode.roa.usage.common.data.constants.LeaveConstants.SCHEDULED;
import static io.cyborgcode.roa.usage.common.data.constants.LeaveConstants.UNAUTHORIZED;
import static io.cyborgcode.roa.usage.common.data.constants.OrangeHrmApiParameters.ENTITLEMENT;
import static io.cyborgcode.roa.usage.common.data.constants.OrangeHrmApiParameters.FROM_DATE;
import static io.cyborgcode.roa.usage.common.data.constants.OrangeHrmApiParameters.LEAVE_REQUEST_ID;
import static io.cyborgcode.roa.usage.common.data.constants.OrangeHrmApiParameters.LEAVE_TYPE_ID;
import static io.cyborgcode.roa.usage.common.data.constants.OrangeHrmApiParameters.TO_DATE;
import static io.cyborgcode.roa.usage.common.data.constants.TeamActor.DIRECT_SUPERVISOR;
import static io.cyborgcode.roa.usage.common.data.constants.TeamActor.OUTSIDE_SUPERVISOR;
import static io.cyborgcode.roa.usage.common.data.constants.TeamActor.UNRELATED_EMPLOYEE;
import static io.cyborgcode.roa.validator.core.AssertionTypes.CONTAINS_ALL;
import static io.cyborgcode.roa.validator.core.AssertionTypes.EMPTY;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.LENGTH;
import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static org.apache.http.HttpStatus.SC_FORBIDDEN;
import static org.apache.http.HttpStatus.SC_OK;
import static org.apache.http.HttpStatus.SC_UNPROCESSABLE_ENTITY;

import io.cyborgcode.roa.api.core.Endpoint;
import io.cyborgcode.roa.framework.annotation.Ring;
import io.cyborgcode.roa.framework.chain.FluentService;
import io.cyborgcode.roa.usage.api.OrangeHrmEndpoints;
import io.cyborgcode.roa.usage.api.OrangeHrmFields;
import io.cyborgcode.roa.usage.api.OrangeHrmResponseExtractors;
import io.cyborgcode.roa.usage.api.authentication.OrangeHrmSession;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.Entitlement;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.LeaveAction;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.LeaveRequest;
import io.cyborgcode.roa.usage.common.data.constants.TeamActor;
import io.cyborgcode.roa.usage.common.data.state.LeaveDates;
import io.cyborgcode.roa.usage.common.data.state.LeaveScenario;
import io.cyborgcode.roa.usage.common.data.state.LeaveScenarioStorage;
import io.cyborgcode.roa.usage.common.data.state.TeamMember;
import io.cyborgcode.roa.validator.core.Assertion;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.extern.log4j.Log4j2;
import org.junit.jupiter.api.Assertions;

/** Composes the employee's leave operations and their API and persistence checks. */
@Ring("Full-day leave")
@Log4j2
public class LeaveService extends FluentService {
    private LeaveScenario scenario() {
        return LeaveScenarioStorage.require(quest);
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
        quest.use(RING_OF_API).requestAndValidate(POST_ENTITLEMENT, entitlementAdjustment(days),
                status(SC_UNPROCESSABLE_ENTITY), field(INVALID_PARAMETER_KEYS, List.of(ENTITLEMENT)));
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
        scenario.recordRequest(submitFullDayRequest(dates.from(), dates.to()));
        return this;
    }

    private int submitFullDayRequest(LocalDate from, LocalDate to) {
        int leaveType = scenario().getLeaveTypeId();
        quest.use(RING_OF_API).requestAndValidate(asEmployee(POST_LEAVE_REQUEST),
                LeaveRequest.fullDay(leaveType, from, to), status(SC_OK), field(LEAVE_TYPE, leaveType));
        return OrangeHrmResponseExtractors.positiveId(quest, response(POST_LEAVE_REQUEST), ID);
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
        return approveAsDirectSupervisor(scenario().requireRequestId());
    }

    private LeaveService approveAsDirectSupervisor(int requestId) {
        return decide(DIRECT_SUPERVISOR, requestId, APPROVE_ACTION, status(SC_OK), field(ID, requestId));
    }

    public LeaveService rejectAsDirectSupervisor() {
        int requestId = scenario().requireRequestId();
        return decide(DIRECT_SUPERVISOR, requestId, REJECT_ACTION, status(SC_OK), field(ID, requestId));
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
        int granted = scenario.getFixture().entitledDays();
        validateListing(SCHEDULED);
        validateEntitlementBalance(granted, granted - scenario.expectedReservationDays());
        scenario.recordBaseline(quest.use(RING_OF_LEAVE_PERSISTENCE)
                .verifyScheduledReservation(scenario, scenario.getBaseline()));
        return this;
    }

    /** Establishes two separate approved one-day requests against the same grant. */
    public LeaveService prepareAdditionalApprovedDay(LocalDate date) {
        LeaveScenario scenario = scenario();
        int requestId = submitFullDayRequest(date, date);
        scenario.recordAdditionalRequest(requestId, date);
        approveAsDirectSupervisor(requestId);
        validatePairListing(SCHEDULED);
        int granted = scenario.getFixture().entitledDays();
        validateEntitlementBalance(granted, granted - 2 * DAYS_PER_FULL_WORKDAY);
        scenario.recordBaseline(quest.use(RING_OF_LEAVE_PERSISTENCE).verifyScheduledPair(scenario));
        log.info("Leave additional approved employee={} request={}", scenario.getEmployeeNumber(), requestId);
        return this;
    }

    public LeaveService verifyOnlySelectedReservationReleased() {
        LeaveScenario scenario = scenario();
        int granted = scenario.getFixture().entitledDays();
        validatePairListing(CANCELLED);
        validateEntitlementBalance(granted, granted - DAYS_PER_FULL_WORKDAY);
        quest.use(RING_OF_LEAVE_PERSISTENCE).verifySelectedCancellation(scenario);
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

    public LeaveService verifyScheduledUnchanged() {
        LeaveScenario scenario = scenario();
        return verifyDecisionDenied(SCHEDULED, scenario.getFixture().entitledDays() - scenario.expectedReservationDays());
    }

    public LeaveService verifyCancelledUnchanged() {
        return verifyDecisionDenied(CANCELLED, scenario().getFixture().entitledDays());
    }

    private LeaveService verifyDecisionDenied(int originalStatus, int balance) {
        LeaveScenario scenario = scenario();
        validateListing(originalStatus);
        validateEntitlementBalance(scenario.getFixture().entitledDays(), balance);
        quest.use(RING_OF_LEAVE_PERSISTENCE).verifyRejectionPreservedState(scenario, scenario.getBaseline());
        return this;
    }

    private LeaveService decide(TeamActor supervisor, String action, Assertion... assertions) {
        return decide(supervisor, scenario().requireRequestId(), action, assertions);
    }

    private LeaveService decide(TeamActor supervisor, int requestId, String action, Assertion... assertions) {
        OrangeHrmSession session = scenario().teamMember(supervisor).session();
        quest.use(RING_OF_API).requestAndValidate(
                session.withSession(PUT_TEAM_LEAVE_REQUEST.withPathParam(LEAVE_REQUEST_ID, requestId)),
                new LeaveAction(action), assertions);
        return this;
    }

    public LeaveService signInTeamMember(TeamActor role, String password) {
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

    /** Cancels an explicitly identified request whose ownership cleanup has verified. */
    public LeaveService cancelRequest(int requestId) {
        return cancelRequest(scenario().employeeSession(), requestId, status(SC_OK));
    }

    /** Cancels the primary pending request as its owner. */
    public LeaveService cancelPendingRequest() {
        return cancelRequest(scenario().requireRequestId());
    }

    public LeaveService cancelApprovedRequest() {
        LeaveScenario scenario = scenario();
        int requestId = scenario.requireRequestId();
        return cancelRequest(scenario.employeeSession(), requestId, status(SC_OK), field(ID, requestId));
    }

    public LeaveService attemptCancellationAsUnrelatedEmployee() {
        LeaveScenario scenario = scenario();
        int requestId = scenario.requireRequestId();
        return cancelRequest(scenario.teamMember(UNRELATED_EMPLOYEE).session(), requestId,
                status(SC_FORBIDDEN), field(ERROR_STATUS, SC_FORBIDDEN), field(ERROR_MESSAGE, UNAUTHORIZED));
    }

    public LeaveService repeatCancellation() {
        LeaveScenario scenario = scenario();
        int requestId = scenario.requireRequestId();
        return cancelRequest(scenario.employeeSession(), requestId,
                status(SC_BAD_REQUEST), field(ERROR_STATUS, Integer.toString(SC_BAD_REQUEST)),
                field(ERROR_MESSAGE, LEAVE_ACTION_NOT_ALLOWED));
    }

    private LeaveService cancelRequest(OrangeHrmSession session, int requestId, Assertion... assertions) {
        quest.use(RING_OF_API).requestAndValidate(
                session.withSession(PUT_MY_LEAVE_REQUEST.withPathParam(LEAVE_REQUEST_ID, requestId)),
                new LeaveAction(CANCEL_ACTION), assertions);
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
        LeaveDates dates = scenario().getDates();
        var balance = GET_LEAVE_BALANCE.withPathParam(LEAVE_TYPE_ID, leaveTypeId)
                .withQueryParam(FROM_DATE, dates.from().toString())
                .withQueryParam(TO_DATE, dates.to().toString());
        quest.use(RING_OF_API).requestAndValidate(asEmployee(balance), status(SC_OK),
                Assertion.builder().target(BODY).key(BALANCE_PERIODS.path()).type(LENGTH).expected(1).build());
        return response(GET_LEAVE_BALANCE).jsonPath();
    }

    public LeaveService validateEmptyListing() {
        myLeave(status(SC_OK), field(TOTAL, 0),
                Assertion.builder().target(BODY).key(ID.path()).type(EMPTY).expected(true).build());
        return this;
    }

    private LeaveService validateListing(int expectedStatus) {
        LeaveScenario scenario = scenario();
        Response myLeave = myLeave(status(SC_OK), field(TOTAL, 1), field(ID, List.of(scenario.getRequestId())));
        LeaveDates dates = scenario.getDates();
        validateListedRequest(myLeave, 0, dates.from(), dates.to(), expectedStatus, scenario.expectedReservationDays());
        return this;
    }

    private void validatePairListing(int selectedStatus) {
        LeaveScenario scenario = scenario();
        List<Integer> originalIds = List.of(scenario.getRequestId(), scenario.getAdditionalRequestId());
        Response myLeave = myLeave(status(SC_OK), field(TOTAL, originalIds.size()),
                Assertion.builder().target(BODY).key(ID.path()).type(LENGTH).expected(originalIds.size()).build(),
                Assertion.builder().target(BODY).key(ID.path()).type(CONTAINS_ALL).expected(originalIds).build());
        List<Integer> ids = myLeave.jsonPath().getList(ID.path(), Integer.class);
        int selected = ids.indexOf(scenario.getRequestId());
        int retained = ids.indexOf(scenario.getAdditionalRequestId());
        Assertions.assertTrue(selected != retained, "The two original requests have distinct IDs");
        LocalDate date = scenario.getDates().from();
        LocalDate additionalDate = scenario.getAdditionalRequestDate();
        validateListedRequest(myLeave, selected, date, date, selectedStatus, DAYS_PER_FULL_WORKDAY);
        validateListedRequest(myLeave, retained, additionalDate, additionalDate, SCHEDULED, DAYS_PER_FULL_WORKDAY);
    }

    private void validateListedRequest(Response myLeave, int index, LocalDate from, LocalDate to,
                                       int expectedStatus, int days) {
        LeaveScenario scenario = scenario();
        JsonPath listing = myLeave.jsonPath();
        String endPath = LISTED_REQUEST_END.at(index);
        Assertions.assertAll("My Leave request at index " + index,
                () -> OrangeHrmResponseExtractors.validateField(quest, myLeave, LISTED_REQUEST_TYPE.at(index), scenario.getLeaveTypeId()),
                () -> OrangeHrmResponseExtractors.validateField(quest, myLeave, LISTED_REQUEST_EMPLOYEE.at(index), scenario.getEmployeeNumber()),
                () -> OrangeHrmResponseExtractors.validateField(quest, myLeave, LISTED_REQUEST_START.at(index), from.toString()),
                () -> {
                    // The API validator rejects null values before IS_NULL can evaluate them.
                    if (from.equals(to)) {
                        Assertions.assertNull(listing.get(endPath), "Single-day request has no end date at " + endPath);
                    } else {
                        OrangeHrmResponseExtractors.validateField(quest, myLeave, endPath, to.toString());
                    }
                },
                () -> OrangeHrmResponseExtractors.validateField(quest, myLeave, LISTED_REQUEST_STATUS_IDS.at(index), List.of(expectedStatus)),
                () -> LeavePersistenceService.assertDays(days, listing.get(LISTED_REQUEST_STATUS_DAYS.at(index)), "Listed days"));
    }

    private void rejectRequest(LocalDate from, LocalDate to, String expectedMessage) {
        quest.use(RING_OF_API).requestAndValidate(asEmployee(POST_LEAVE_REQUEST),
                LeaveRequest.fullDay(scenario().getLeaveTypeId(), from, to),
                status(SC_BAD_REQUEST), field(ERROR_MESSAGE, expectedMessage));
    }

    private Response myLeave(Assertion... assertions) {
        LeaveScenario scenario = scenario();
        LeaveDates dates = scenario.getDates();
        var listing = GET_MY_LEAVE_REQUESTS.withQueryParam(LEAVE_TYPE_ID, scenario.getLeaveTypeId())
                .withQueryParam(FROM_DATE, dates.periodStart().toString())
                .withQueryParam(TO_DATE, dates.periodEnd().toString());
        quest.use(RING_OF_API).requestAndValidate(asEmployee(listing), assertions);
        return response(GET_MY_LEAVE_REQUESTS);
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
