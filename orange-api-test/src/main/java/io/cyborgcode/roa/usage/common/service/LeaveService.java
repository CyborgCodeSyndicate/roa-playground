package io.cyborgcode.roa.usage.common.service;

import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.FROM_DATE;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.GET_HOLIDAYS;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.GET_LEAVE_PERIOD;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.GET_MY_LEAVE_REQUESTS;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.GET_WORKWEEK;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.LEAVE_TYPE_ID;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.LIMIT;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.POST_EMPLOYEE;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.POST_ENTITLEMENT;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.POST_LEAVE_REQUEST;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.POST_LEAVE_TYPE;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.POST_USER;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.TO_DATE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.EMPLOYEE_NUMBER;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.ERROR_MESSAGE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.FIRST_REQUEST_EMPLOYEE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.FIRST_REQUEST_END;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.FIRST_REQUEST_PENDING_DAYS;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.FIRST_REQUEST_START;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.FIRST_REQUEST_STATUS_IDS;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.FIRST_REQUEST_TYPE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.HOLIDAY_DATES;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.ID;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.LEAVE_TYPE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.PERIOD_END;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.PERIOD_START;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.TOTAL;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.WORKWEEK_FRIDAY;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.WORKWEEK_MONDAY;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.WORKWEEK_SATURDAY;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.WORKWEEK_SUNDAY;
import static io.cyborgcode.roa.usage.common.service.LeavePersistence.PENDING_APPROVAL;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.CALENDAR_DATE;
import static io.cyborgcode.roa.usage.db.queries.LeaveQueries.SERVER_DATE;
import static io.cyborgcode.roa.usage.db.queries.LeaveQueries.EMPLOYEE_BY_MARKER;
import static io.cyborgcode.roa.usage.db.queries.LeaveQueries.ACCOUNT_BY_MARKER;
import static io.cyborgcode.roa.usage.db.queries.LeaveQueries.LEAVE_TYPE_BY_MARKER;
import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static org.apache.http.HttpStatus.SC_OK;

import io.cyborgcode.roa.framework.annotation.Ring;
import io.cyborgcode.roa.framework.chain.FluentService;
import io.cyborgcode.roa.usage.api.OrangeHrmFields;
import io.cyborgcode.roa.usage.api.authentication.OrangeHrmSession;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.Employee;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.Entitlement;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.LeaveRequest;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.LeaveType;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.User;
import io.cyborgcode.roa.usage.common.data.creator.LeaveFixture;
import io.restassured.path.json.JsonPath;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.extern.log4j.Log4j2;
import org.junit.jupiter.api.Assertions;

/** Composes the OrangeHRM API and database rings for full-day leave scenarios. */
@Ring("Full-day leave")
@Log4j2
public class LeaveService extends FluentService {
    private static final int ESS_ROLE = 2;
    private static final int FULL_WORKING_DAY = 0;
    private static final int NON_WORKING_DAY = 8;
    private static final int TWO_WORKING_DAYS = 2;
    private static final int CALENDAR_PAGE_SIZE = 50;

    private LeaveFixture fixture;
    private LeaveApi administrator;
    private LeaveApi employee;
    private LeaveCalendar calendar;
    private boolean provisioningStarted;
    private int employeeNumber;
    private int userId;
    private int leaveTypeId;
    private int entitlementId;
    private int requestId;
    private LeavePersistence baseline;

    /** Creates and authenticates an entitled, invocation-owned employee through the staging API. */
    public LeaveService provision(LeaveFixture leaveFixture) {
        fixture = leaveFixture;
        administrator = new LeaveApi(quest, null);
        calendar = stagingCalendar();
        LeavePersistence.requireRows(quest, LeavePersistence.rows(quest, EMPLOYEE_BY_MARKER.withParam("marker", fixture.marker())), 0);
        LeavePersistence.requireRows(quest, LeavePersistence.rows(quest, ACCOUNT_BY_MARKER.withParam("marker", fixture.marker())), 0);
        LeavePersistence.requireRows(quest, LeavePersistence.rows(quest, LEAVE_TYPE_BY_MARKER.withParam("marker", fixture.marker())), 0);
        provisioningStarted = true;

        employeeNumber = positiveId(administrator.send(POST_EMPLOYEE,
                new Employee("ROA", "Leave Fixture", fixture.marker()), LeaveApi.status(SC_OK)).jsonPath(), EMPLOYEE_NUMBER);
        String employeePassword = fixture.newPassword();
        userId = positiveId(administrator.send(POST_USER,
                new User(fixture.marker(), employeePassword, true, ESS_ROLE, employeeNumber), LeaveApi.status(SC_OK)).jsonPath(), ID);
        leaveTypeId = positiveId(administrator.send(POST_LEAVE_TYPE,
                new LeaveType(fixture.marker(), false), LeaveApi.status(SC_OK)).jsonPath(), ID);
        entitlementId = positiveId(administrator.send(POST_ENTITLEMENT, new Entitlement(employeeNumber,
                leaveTypeId, fixture.entitledDays(), calendar.periodStart().toString(), calendar.periodEnd().toString()),
                LeaveApi.status(SC_OK)).jsonPath(), ID);

        employee = new LeaveApi(quest, OrangeHrmSession.login(quest, fixture.marker(), employeePassword));
        checkBalance(fixture.entitledDays());
        validateMyLeaveIsEmpty();
        baseline = persisted();
        baseline.validateNoRequests();
        baseline.validateEntitlement(entitlementId, employeeNumber, leaveTypeId, fixture.entitledDays(), 0);
        log.info("SCRUM-1 fixture employee={} account={} leaveType={} entitlement={} from={} to={} initialBalance={}",
                employeeNumber, userId, leaveTypeId, entitlementId, calendar.friday(), calendar.monday(), fixture.entitledDays());
        return this;
    }

    public LeaveService submitFridayThroughMonday() {
        requestId = positiveId(employee.send(POST_LEAVE_REQUEST,
                request(calendar.friday(), calendar.monday()), LeaveApi.status(SC_OK), LeaveApi.field(LEAVE_TYPE, leaveTypeId)).jsonPath(), ID);
        return this;
    }

    /** Checks the employee-visible reservation and stores the matching persistence baseline. */
    public LeaveService verifyTwoDaysReserved() {
        checkBalance(fixture.entitledDays() - TWO_WORKING_DAYS);
        validatePendingListing();
        LeavePersistence state = persisted();
        state.validatePendingRequest(requestId, employeeNumber, leaveTypeId, entitlementId, calendar);
        state.validateEntitlement(entitlementId, employeeNumber, leaveTypeId, fixture.entitledDays(), TWO_WORKING_DAYS);
        baseline = state;
        log.info("SCRUM-1 pending employee={} request={} allocatedDays=2 remainingBalance={}",
                employeeNumber, requestId, fixture.entitledDays() - TWO_WORKING_DAYS);
        return this;
    }

    public LeaveService rejectOverlap() {
        employee.send(POST_LEAVE_REQUEST, request(calendar.friday(), calendar.friday()),
                LeaveApi.status(SC_BAD_REQUEST), LeaveApi.field(ERROR_MESSAGE, "Overlapping Leave Request Found"));
        return this;
    }

    public LeaveService rejectInsufficientBalance() {
        employee.send(POST_LEAVE_REQUEST, request(calendar.friday(), calendar.monday()),
                LeaveApi.status(SC_BAD_REQUEST), LeaveApi.field(ERROR_MESSAGE, "Leave Balance Exceeded"));
        return this;
    }

    public LeaveService verifyRejectionPreservedState() {
        int balance = fixture.entitledDays();
        if (requestId == 0) {
            validateMyLeaveIsEmpty();
        } else {
            validatePendingListing();
            balance -= TWO_WORKING_DAYS;
        }
        checkBalance(balance);
        LeavePersistence state = persisted();
        state.validateCountsMatch(baseline);
        Assertions.assertAll("Rejected submission preserves owned persistence",
                () -> Assertions.assertEquals(baseline.requests(), state.requests(), "Request headers"),
                () -> Assertions.assertEquals(baseline.days(), state.days(), "Leave-day rows"),
                () -> Assertions.assertEquals(baseline.allocations(), state.allocations(), "Allocation rows"),
                () -> Assertions.assertEquals(baseline.entitlements(), state.entitlements(), "Entitlement usage"));
        log.info("SCRUM-1 rejection employee={} request={} unchangedBalance={} unchangedDB=true",
                employeeNumber, requestId, balance);
        return this;
    }

    /** Removes the fixtures even when a journey or business assertion stops early. */
    public LeaveService removeOwnedFixtures() {
        if (provisioningStarted) {
            new LeaveFixtureCleanup(quest, fixture, administrator, employee)
                    .remove(employeeNumber, userId, leaveTypeId, entitlementId);
        }
        return this;
    }

    private LeaveCalendar stagingCalendar() {
        LocalDate today = LocalDate.parse(LeavePersistence.rows(quest, SERVER_DATE).get(0).get(CALENDAR_DATE.column()).toString());
        JsonPath period = administrator.get(GET_LEAVE_PERIOD, SC_OK).jsonPath();
        LocalDate start = LocalDate.parse(period.getString(PERIOD_START.path()));
        LocalDate end = LocalDate.parse(period.getString(PERIOD_END.path()));
        JsonPath workweek = administrator.get(GET_WORKWEEK, SC_OK).jsonPath();
        Assertions.assertAll("The environment has the required workweek",
                () -> Assertions.assertEquals(FULL_WORKING_DAY, workweek.getInt(WORKWEEK_FRIDAY.path()), "Friday is a full workday"),
                () -> Assertions.assertEquals(NON_WORKING_DAY, workweek.getInt(WORKWEEK_SATURDAY.path()), "Saturday is non-working"),
                () -> Assertions.assertEquals(NON_WORKING_DAY, workweek.getInt(WORKWEEK_SUNDAY.path()), "Sunday is non-working"),
                () -> Assertions.assertEquals(FULL_WORKING_DAY, workweek.getInt(WORKWEEK_MONDAY.path()), "Monday is a full workday"));
        JsonPath holidayList = administrator.get(GET_HOLIDAYS.withQueryParam(FROM_DATE, start.toString())
                .withQueryParam(TO_DATE, end.toString()).withQueryParam(LIMIT, CALENDAR_PAGE_SIZE), SC_OK).jsonPath();
        List<String> returnedDates = holidayList.getList(HOLIDAY_DATES.path(), String.class);
        Assertions.assertEquals(holidayList.getInt(TOTAL.path()), returnedDates.size(), "Fetched the complete period holiday calendar");
        Set<LocalDate> holidays = returnedDates.stream().map(LocalDate::parse).collect(Collectors.toSet());
        return LeaveCalendar.nextWorkingWeekend(today, start, end, holidays);
    }

    private LeaveRequest request(LocalDate from, LocalDate to) {
        return LeaveRequest.fullDay(leaveTypeId, from, to);
    }

    private LeavePersistence persisted() {
        return LeavePersistence.read(quest, employeeNumber, leaveTypeId, entitlementId);
    }

    private void checkBalance(int expected) {
        LeaveFixtureCleanup.validateBalance(employee, leaveTypeId, expected);
    }

    private JsonPath myLeave() {
        return employee.get(GET_MY_LEAVE_REQUESTS.withQueryParam(LEAVE_TYPE_ID, leaveTypeId)
                .withQueryParam(FROM_DATE, calendar.periodStart().toString())
                .withQueryParam(TO_DATE, calendar.periodEnd().toString()), SC_OK).jsonPath();
    }

    private void validateMyLeaveIsEmpty() {
        JsonPath myLeave = myLeave();
        Assertions.assertEquals(0, myLeave.getInt(TOTAL.path()), "My Leave Requests has no owned requests");
        Assertions.assertTrue(myLeave.getList(ID.path()).isEmpty(), "My Leave Requests returns no owned IDs");
    }

    private void validatePendingListing() {
        JsonPath myLeave = myLeave();
        Assertions.assertAll("My Leave Requests retains one pending full-day request",
                () -> Assertions.assertEquals(1, myLeave.getInt(TOTAL.path()), "Exactly one owned request"),
                () -> Assertions.assertEquals(List.of(requestId), myLeave.getList(ID.path(), Integer.class), "Only the original ID"),
                () -> Assertions.assertEquals(leaveTypeId, myLeave.getInt(FIRST_REQUEST_TYPE.path()), "List leave type"),
                () -> Assertions.assertEquals(employeeNumber, myLeave.getInt(FIRST_REQUEST_EMPLOYEE.path()), "List employee"),
                () -> Assertions.assertEquals(calendar.friday().toString(), myLeave.getString(FIRST_REQUEST_START.path()), "List first date"),
                () -> Assertions.assertEquals(calendar.monday().toString(), myLeave.getString(FIRST_REQUEST_END.path()), "List last date"),
                () -> Assertions.assertEquals(List.of(PENDING_APPROVAL),
                        myLeave.getList(FIRST_REQUEST_STATUS_IDS.path(), Integer.class), "Only Pending Approval is shown"),
                () -> LeavePersistence.assertDays(TWO_WORKING_DAYS, myLeave.get(FIRST_REQUEST_PENDING_DAYS.path()), "Pending days"));
    }

    private static int positiveId(JsonPath body, OrangeHrmFields field) {
        int id = body.getInt(field.path());
        Assertions.assertTrue(id > 0, "Response contains a positive identity at " + field.path());
        return id;
    }
}
