package io.cyborgcode.roa.usage.common.preconditions;

import static io.cyborgcode.roa.api.storage.StorageKeysApi.API;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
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
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_LEAVE_PERSISTENCE;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static org.apache.http.HttpStatus.SC_OK;

import io.cyborgcode.roa.api.core.Endpoint;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.usage.api.OrangeHrmEndpoints;
import io.cyborgcode.roa.usage.api.OrangeHrmFields;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.Employee;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.Entitlement;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.LeaveType;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.User;
import io.cyborgcode.roa.usage.common.data.creator.DataCreatorFunctions;
import io.cyborgcode.roa.usage.common.data.creator.DataCreatorFunctions.LeaveFixture;
import io.cyborgcode.roa.usage.common.service.LeaveService;
import io.cyborgcode.roa.usage.common.service.LeaveService.Dates;
import io.cyborgcode.roa.usage.common.service.LeaveService.Scenario;
import io.cyborgcode.roa.validator.core.Assertion;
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
        Dates calendar = stagingCalendar(quest);
        quest.use(RING_OF_LEAVE_PERSISTENCE).verifyMarkerAvailable(fixture.marker());
        LeaveService leave = quest.use(RING_OF_LEAVE).beginScenario(fixture, calendar);
        Scenario scenario = leave.scenario();
        provision(quest, leave, scenario);
        leave.verifyEntitledEmployee();
        log.info("SCRUM-1 fixture employee={} account={} leaveType={} entitlement={} from={} to={} initialBalance={}",
                scenario.getEmployeeNumber(), scenario.getAccountId(), scenario.getLeaveTypeId(), scenario.getEntitlementId(),
                calendar.friday(), calendar.monday(), fixture.entitledDays());
    }

    static void prepareEmployeeWithPendingLeave(SuperQuest quest, LeaveFixture fixture) {
        prepareEntitledEmployee(quest, fixture);
        quest.use(RING_OF_LEAVE).submitFridayThroughMonday().verifyTwoDaysReserved();
    }

    private static void provision(SuperQuest quest, LeaveService leave, Scenario scenario) {
        LeaveFixture fixture = scenario.getFixture();
        Dates calendar = scenario.getDates();
        String marker = fixture.marker();
        scenario.recordEmployee(create(quest, POST_EMPLOYEE, new Employee("ROA", "Leave Fixture", marker), EMPLOYEE_NUMBER));
        String employeePassword = DataCreatorFunctions.newEmployeePassword();
        scenario.recordAccount(create(quest, POST_USER,
                new User(marker, employeePassword, true, ESS_ROLE, scenario.getEmployeeNumber()), ID));
        scenario.recordLeaveType(create(quest, POST_LEAVE_TYPE, new LeaveType(marker, false), ID));
        scenario.recordEntitlement(create(quest, POST_ENTITLEMENT, new Entitlement(scenario.getEmployeeNumber(),
                scenario.getLeaveTypeId(), fixture.entitledDays(), calendar.periodStart().toString(), calendar.periodEnd().toString()), ID));
        leave.signInEmployee(employeePassword);
    }

    private static int create(SuperQuest quest, OrangeHrmEndpoints operation, Object body, OrangeHrmFields identity) {
        quest.use(RING_OF_API).requestAndValidate(operation, body, success());
        Response response = quest.getStorage().sub(API).get(operation, Response.class);
        int id = response.jsonPath().getInt(identity.path());
        Assertions.assertTrue(id > 0, "Response contains a positive identity at " + identity.path());
        return id;
    }

    private static Dates stagingCalendar(SuperQuest quest) {
        LocalDate today = quest.use(RING_OF_LEAVE_PERSISTENCE).serverDate();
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
        quest.use(RING_OF_API).requestAndValidate(endpoint, success());
        return quest.getStorage().sub(API).get(endpoint.enumImpl(), Response.class).jsonPath();
    }

    private static Assertion success() {
        return Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build();
    }

    private static void verifyWorkweek(JsonPath workweek) {
        Assertions.assertAll("The environment has the required workweek",
                () -> Assertions.assertEquals(FULL_WORKING_DAY, workweek.getInt(WORKWEEK_FRIDAY.path()), "Friday is a full workday"),
                () -> Assertions.assertEquals(NON_WORKING_DAY, workweek.getInt(WORKWEEK_SATURDAY.path()), "Saturday is non-working"),
                () -> Assertions.assertEquals(NON_WORKING_DAY, workweek.getInt(WORKWEEK_SUNDAY.path()), "Sunday is non-working"),
                () -> Assertions.assertEquals(FULL_WORKING_DAY, workweek.getInt(WORKWEEK_MONDAY.path()), "Monday is a full workday"));
    }

    private static Dates nextWorkingWeekend(LocalDate today, LocalDate start, LocalDate end, Set<LocalDate> holidays) {
        LocalDate earliest = start.isAfter(today) ? start : today.plusDays(1);
        LocalDate friday = earliest.with(TemporalAdjusters.nextOrSame(DayOfWeek.FRIDAY));
        while (!friday.plusDays(DAYS_TO_MONDAY).isAfter(end)) {
            LocalDate monday = friday.plusDays(DAYS_TO_MONDAY);
            if (!holidays.contains(friday) && !holidays.contains(monday)) {
                return new Dates(start, end, friday, monday);
            }
            friday = friday.plusWeeks(1);
        }
        throw new IllegalStateException("Current leave period has no future working Friday-to-Monday range");
    }
}
