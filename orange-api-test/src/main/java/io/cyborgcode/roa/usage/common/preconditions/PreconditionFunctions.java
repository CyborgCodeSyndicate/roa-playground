package io.cyborgcode.roa.usage.common.preconditions;

import static io.cyborgcode.roa.api.storage.StorageKeysApi.API;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.FROM_DATE;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.GET_HOLIDAYS;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.GET_LEAVE_PERIOD;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.GET_WORKWEEK;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.LIMIT;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.POST_EMPLOYEE;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.POST_ENTITLEMENT;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.POST_LEAVE_TYPE;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.POST_USER;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.TO_DATE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.EMPLOYEE_NUMBER;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.HOLIDAY_DATES;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.ID;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.PERIOD_END;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.PERIOD_START;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.TOTAL;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.WORKWEEK_FRIDAY;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.WORKWEEK_MONDAY;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.WORKWEEK_SATURDAY;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.WORKWEEK_SUNDAY;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_API;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_LEAVE;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.CALENDAR_DATE;
import static io.cyborgcode.roa.usage.db.queries.LeaveQueries.ACCOUNT_BY_MARKER;
import static io.cyborgcode.roa.usage.db.queries.LeaveQueries.EMPLOYEE_BY_MARKER;
import static io.cyborgcode.roa.usage.db.queries.LeaveQueries.LEAVE_TYPE_BY_MARKER;
import static io.cyborgcode.roa.usage.db.queries.LeaveQueries.SERVER_DATE;
import static org.apache.http.HttpStatus.SC_OK;

import io.cyborgcode.roa.api.core.Endpoint;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.usage.api.LeaveApi;
import io.cyborgcode.roa.usage.api.OrangeHrmEndpoints;
import io.cyborgcode.roa.usage.api.OrangeHrmFields;
import io.cyborgcode.roa.usage.api.authentication.OrangeHrmSession;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.Employee;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.Entitlement;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.LeaveType;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.User;
import io.cyborgcode.roa.usage.common.assertions.LeaveAssertions;
import io.cyborgcode.roa.usage.common.data.LeaveCalendar;
import io.cyborgcode.roa.usage.common.data.LeaveScenario;
import io.cyborgcode.roa.usage.common.data.creator.LeaveFixture;
import io.cyborgcode.roa.usage.db.LeavePersistence;
import io.cyborgcode.roa.usage.db.queries.LeaveQueries;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.extern.log4j.Log4j2;
import org.junit.jupiter.api.Assertions;

@Log4j2
final class PreconditionFunctions {
    private static final int ESS_ROLE = 2;
    private static final int FULL_WORKING_DAY = 0;
    private static final int NON_WORKING_DAY = 8;
    private static final int CALENDAR_PAGE_SIZE = 50;
    private static final int DAYS_TO_MONDAY = 3;

    private PreconditionFunctions() {
    }

    static void prepareEntitledEmployee(SuperQuest quest, LeaveFixture fixture) {
        LeaveCalendar calendar = stagingCalendar(quest);
        String marker = fixture.marker();
        verifyMarkerAvailable(quest, marker);
        LeaveScenario scenario = LeaveScenario.start(quest, fixture, calendar);
        provision(quest, scenario);
        scenario.recordBaseline(verifyEntitledEmployee(quest, scenario));
        log.info("SCRUM-1 fixture employee={} account={} leaveType={} entitlement={} from={} to={} initialBalance={}",
                scenario.getEmployeeNumber(), scenario.getAccountId(), scenario.getLeaveTypeId(), scenario.getEntitlementId(),
                calendar.friday(), calendar.monday(), fixture.entitledDays());
    }

    static void prepareEmployeeWithPendingLeave(SuperQuest quest, LeaveFixture fixture) {
        prepareEntitledEmployee(quest, fixture);
        quest.use(RING_OF_LEAVE).submitFridayThroughMonday();
        LeaveScenario scenario = LeaveScenario.require(quest);
        scenario.recordBaseline(LeaveAssertions.verifyTwoDaysReserved(quest, scenario));
    }

    private static void verifyMarkerAvailable(SuperQuest quest, String marker) {
        for (LeaveQueries lookup : List.of(EMPLOYEE_BY_MARKER, ACCOUNT_BY_MARKER, LEAVE_TYPE_BY_MARKER)) {
            LeavePersistence.requireRows(quest, LeavePersistence.rows(quest, lookup.withParam("marker", marker)), 0);
        }
    }

    private static void provision(SuperQuest quest, LeaveScenario scenario) {
        LeaveFixture fixture = scenario.getFixture();
        LeaveCalendar calendar = scenario.getCalendar();
        String marker = fixture.marker();
        scenario.recordEmployee(create(quest, POST_EMPLOYEE, new Employee("ROA", "Leave Fixture", marker), EMPLOYEE_NUMBER));
        String employeePassword = fixture.newPassword();
        scenario.recordAccount(create(quest, POST_USER,
                new User(marker, employeePassword, true, ESS_ROLE, scenario.getEmployeeNumber()), ID));
        scenario.recordLeaveType(create(quest, POST_LEAVE_TYPE, new LeaveType(marker, false), ID));
        scenario.recordEntitlement(create(quest, POST_ENTITLEMENT, new Entitlement(scenario.getEmployeeNumber(),
                scenario.getLeaveTypeId(), fixture.entitledDays(), calendar.periodStart().toString(), calendar.periodEnd().toString()), ID));
        scenario.recordEmployeeSession(OrangeHrmSession.login(quest, marker, employeePassword));
    }

    private static LeavePersistence verifyEntitledEmployee(SuperQuest quest, LeaveScenario scenario) {
        int entitledDays = scenario.getFixture().entitledDays();
        int leaveType = scenario.getLeaveTypeId();
        int employee = scenario.getEmployeeNumber();
        int entitlement = scenario.getEntitlementId();
        LeaveApi.validateBalance(quest, scenario, leaveType, entitledDays);
        LeaveApi.validateEmptyListing(quest, scenario);
        LeavePersistence initial = LeavePersistence.read(quest, employee, leaveType, entitlement);
        initial.validateNoRequests(quest);
        initial.validateEntitlement(quest, entitlement, employee, leaveType, entitledDays, 0);
        return initial;
    }

    private static int create(SuperQuest quest, OrangeHrmEndpoints operation, Object body, OrangeHrmFields identity) {
        quest.use(RING_OF_API).requestAndValidate(operation, body, LeaveApi.status(SC_OK));
        Response response = quest.getStorage().sub(API).get(operation, Response.class);
        return LeaveApi.positiveId(response, identity);
    }

    private static LeaveCalendar stagingCalendar(SuperQuest quest) {
        Object serverDate = LeavePersistence.rows(quest, SERVER_DATE).get(0).get(CALENDAR_DATE.column());
        LocalDate today = LocalDate.parse(serverDate.toString());
        JsonPath period = readCalendar(quest, GET_LEAVE_PERIOD);
        LocalDate start = LocalDate.parse(period.getString(PERIOD_START.path()));
        LocalDate end = LocalDate.parse(period.getString(PERIOD_END.path()));
        verifyWorkweek(readCalendar(quest, GET_WORKWEEK));
        JsonPath holidayList = readCalendar(quest, GET_HOLIDAYS.withQueryParam(FROM_DATE, start.toString())
                .withQueryParam(TO_DATE, end.toString()).withQueryParam(LIMIT, CALENDAR_PAGE_SIZE));
        List<String> returnedDates = holidayList.getList(HOLIDAY_DATES.path(), String.class);
        Assertions.assertEquals(holidayList.getInt(TOTAL.path()), returnedDates.size(), "Fetched the complete period holiday calendar");
        Set<LocalDate> holidays = returnedDates.stream().map(LocalDate::parse).collect(Collectors.toSet());
        return nextWorkingWeekend(today, start, end, holidays);
    }

    private static JsonPath readCalendar(SuperQuest quest, Endpoint<OrangeHrmEndpoints> endpoint) {
        quest.use(RING_OF_API).requestAndValidate(endpoint, LeaveApi.status(SC_OK));
        return quest.getStorage().sub(API).get(endpoint.enumImpl(), Response.class).jsonPath();
    }

    private static void verifyWorkweek(JsonPath workweek) {
        Assertions.assertAll("The environment has the required workweek",
                () -> Assertions.assertEquals(FULL_WORKING_DAY, workweek.getInt(WORKWEEK_FRIDAY.path()), "Friday is a full workday"),
                () -> Assertions.assertEquals(NON_WORKING_DAY, workweek.getInt(WORKWEEK_SATURDAY.path()), "Saturday is non-working"),
                () -> Assertions.assertEquals(NON_WORKING_DAY, workweek.getInt(WORKWEEK_SUNDAY.path()), "Sunday is non-working"),
                () -> Assertions.assertEquals(FULL_WORKING_DAY, workweek.getInt(WORKWEEK_MONDAY.path()), "Monday is a full workday"));
    }

    private static LeaveCalendar nextWorkingWeekend(LocalDate today, LocalDate start, LocalDate end, Set<LocalDate> holidays) {
        LocalDate earliest = start.isAfter(today) ? start : today.plusDays(1);
        LocalDate friday = earliest.with(TemporalAdjusters.nextOrSame(DayOfWeek.FRIDAY));
        while (!friday.plusDays(DAYS_TO_MONDAY).isAfter(end)) {
            LocalDate monday = friday.plusDays(DAYS_TO_MONDAY);
            if (!holidays.contains(friday) && !holidays.contains(monday)) {
                return new LeaveCalendar(start, end, friday, monday);
            }
            friday = friday.plusWeeks(1);
        }
        throw new IllegalStateException("Current leave period has no future working Friday-to-Monday range");
    }
}
