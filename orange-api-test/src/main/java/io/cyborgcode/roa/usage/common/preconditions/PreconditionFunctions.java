package io.cyborgcode.roa.usage.common.preconditions;

import static io.cyborgcode.roa.api.storage.StorageKeysApi.API;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.GET_HOLIDAYS;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.GET_LEAVE_PERIOD;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.GET_LEAVE_PERIODS;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.GET_WORKWEEK;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.POST_EMPLOYEE;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.POST_ENTITLEMENT;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.POST_LEAVE_TYPE;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.POST_SUPERVISOR;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.POST_USER;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.EMPLOYEE_NUMBER;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.HOLIDAY_DATES;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.ID;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.PERIOD_END;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.PERIOD_ENDS;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.PERIOD_START;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.PERIOD_STARTS;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.TOTAL;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.WORKWEEK_FRIDAY;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.WORKWEEK_MONDAY;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.WORKWEEK_SATURDAY;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.WORKWEEK_SUNDAY;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.WORKWEEK_THURSDAY;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.WORKWEEK_TUESDAY;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.WORKWEEK_WEDNESDAY;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_API;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_LEAVE;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_LEAVE_PERSISTENCE;
import static io.cyborgcode.roa.usage.common.data.constants.LeaveConstants.DIRECT_REPORTING;
import static io.cyborgcode.roa.usage.common.data.constants.LeaveConstants.ESS_ROLE;
import static io.cyborgcode.roa.usage.common.data.constants.LeaveConstants.FULL_WORKING_DAY;
import static io.cyborgcode.roa.usage.common.data.constants.LeaveConstants.NON_WORKING_DAY;
import static io.cyborgcode.roa.usage.common.data.constants.OrangeHrmApiParameters.EMP_NUMBER;
import static io.cyborgcode.roa.usage.common.data.constants.OrangeHrmApiParameters.FROM_DATE;
import static io.cyborgcode.roa.usage.common.data.constants.OrangeHrmApiParameters.LIMIT;
import static io.cyborgcode.roa.usage.common.data.constants.OrangeHrmApiParameters.TO_DATE;
import static io.cyborgcode.roa.usage.common.data.constants.TeamActor.DIRECT_SUPERVISOR;
import static io.cyborgcode.roa.usage.common.data.constants.TeamActor.OUTSIDE_REPORT;
import static io.cyborgcode.roa.usage.common.data.constants.TeamActor.OUTSIDE_SUPERVISOR;
import static io.cyborgcode.roa.usage.common.data.constants.TeamActor.UNRELATED_EMPLOYEE;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static org.apache.http.HttpStatus.SC_OK;

import io.cyborgcode.roa.api.core.Endpoint;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.usage.api.OrangeHrmEndpoints;
import io.cyborgcode.roa.usage.api.OrangeHrmFields;
import io.cyborgcode.roa.usage.api.OrangeHrmResponseExtractors;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.Employee;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.Entitlement;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.LeaveType;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.Supervisor;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.User;
import io.cyborgcode.roa.usage.common.data.constants.TeamActor;
import io.cyborgcode.roa.usage.common.data.creator.DataCreatorFunctions;
import io.cyborgcode.roa.usage.common.data.state.LeaveDates;
import io.cyborgcode.roa.usage.common.data.state.LeaveFixture;
import io.cyborgcode.roa.usage.common.data.state.LeaveScenario;
import io.cyborgcode.roa.usage.common.data.state.LeaveScenarioStorage;
import io.cyborgcode.roa.usage.common.data.state.SupervisedLeaveFixture;
import io.cyborgcode.roa.usage.common.data.state.TeamMember;
import io.cyborgcode.roa.validator.core.Assertion;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import lombok.extern.log4j.Log4j2;
import org.junit.jupiter.api.Assertions;

@Log4j2
final class PreconditionFunctions {
    private static final String FIXTURE_FIRST_NAME = "ROA";
    private static final int CALENDAR_PAGE_SIZE = 50;
    private static final int DAYS_TO_MONDAY = 3;
    private static final List<OrangeHrmFields> WORKWEEK = List.of(WORKWEEK_MONDAY, WORKWEEK_TUESDAY,
            WORKWEEK_WEDNESDAY, WORKWEEK_THURSDAY, WORKWEEK_FRIDAY, WORKWEEK_SATURDAY, WORKWEEK_SUNDAY);

    private PreconditionFunctions() {
    }

    static void prepareEntitledEmployee(SuperQuest quest, LeaveFixture fixture) {
        prepareEntitledEmployee(quest, fixture, stagingCalendar(quest, false));
    }

    static LeaveScenario prepareEntitledEmployeeForWorkingDay(SuperQuest quest, LeaveFixture fixture) {
        return prepareEntitledEmployee(quest, fixture, stagingCalendar(quest, true));
    }

    static void prepareEntitledEmployeeForNonWorkingRange(SuperQuest quest, LeaveFixture fixture) {
        LeaveDates period = currentPeriod(quest);
        JsonPath workweek = readCalendar(quest, GET_WORKWEEK).jsonPath();
        LocalDate start = period.periodStart();
        LocalDate end = period.periodEnd();
        Set<LocalDate> holidays = readHolidays(quest, start, end);
        LocalDate from = Stream.iterate(end.minusDays(1), date -> !date.isBefore(start), date -> date.minusDays(1))
                .filter(date -> workweekDay(workweek, date) == NON_WORKING_DAY
                        && workweekDay(workweek, date.plusDays(1)) == NON_WORKING_DAY)
                .filter(date -> !holidays.contains(date) && !holidays.contains(date.plusDays(1)))
                .findFirst().orElseThrow(() -> new IllegalStateException(
                        "Current leave period has no pair of consecutive workweek non-working days outside holidays"));
        prepareEntitledEmployee(quest, fixture, new LeaveDates(start, end, from, from.plusDays(1), List.of()));
    }

    private static LeaveScenario prepareEntitledEmployee(SuperQuest quest, LeaveFixture fixture, LeaveDates calendar) {
        quest.use(RING_OF_LEAVE_PERSISTENCE).verifyMarkerAvailable(fixture.marker());
        LeaveScenario scenario = LeaveScenarioStorage.register(quest, fixture, calendar);
        provision(quest, scenario);
        quest.use(RING_OF_LEAVE).verifyEntitledEmployee();
        log.info("Leave fixture employee={} account={} leaveType={} entitlement={} from={} to={} initialBalance={}",
                scenario.getEmployeeNumber(), scenario.getAccountId(), scenario.getLeaveTypeId(), scenario.getEntitlementId(),
                calendar.from(), calendar.to(), fixture.entitledDays());
        return scenario;
    }

    static void prepareEmployeeWithPendingLeave(SuperQuest quest, LeaveFixture fixture) {
        prepareEntitledEmployee(quest, fixture);
        quest.use(RING_OF_LEAVE).submitFridayThroughMonday().verifyPendingReservation();
    }

    static void prepareEmployeeWithCurrentEntitlement(SuperQuest quest, LeaveFixture fixture) {
        prepareEntitledEmployee(quest, fixture, currentPeriod(quest));
    }

    static void prepareEmployeeWithOnePendingDay(SuperQuest quest, LeaveFixture fixture) {
        prepareEntitledEmployeeForWorkingDay(quest, fixture);
        quest.use(RING_OF_LEAVE).submitFullDayRequest().verifyPendingReservation();
    }

    static void prepareEmployeeWithApprovedDay(SuperQuest quest, LeaveFixture fixture) {
        approveFirstDay(quest, prepareEntitledEmployeeForWorkingDay(quest, fixture));
    }

    static void prepareEmployeeWithTwoApprovedDays(SuperQuest quest, LeaveFixture fixture) {
        LeaveDates period = currentPeriod(quest);
        List<LocalDate> days = futureFullWorkingDays(quest, period, 2);
        LocalDate first = days.get(0);
        LeaveScenario scenario = prepareEntitledEmployee(quest, fixture,
                new LeaveDates(period.periodStart(), period.periodEnd(), first, first, List.of(first)));
        approveFirstDay(quest, scenario);
        quest.use(RING_OF_LEAVE).prepareAdditionalApprovedDay(days.get(1));
    }

    static void prepareUnrelatedEmployee(SuperQuest quest) {
        LeaveScenario scenario = LeaveScenarioStorage.require(quest);
        TeamMember member = createTeamMember(quest, scenario, UNRELATED_EMPLOYEE);
        String password = createTeamAccount(quest, member);
        quest.use(RING_OF_LEAVE_PERSISTENCE).verifyNoReportingLinks(member.getEmployee());
        quest.use(RING_OF_LEAVE).signInTeamMember(UNRELATED_EMPLOYEE, password);
    }

    private static void approveFirstDay(SuperQuest quest, LeaveScenario scenario) {
        prepareSupervisor(quest, scenario, DIRECT_SUPERVISOR, scenario.getEmployeeNumber());
        quest.use(RING_OF_LEAVE).submitFullDayRequest().verifyPendingReservation()
                .approveAsDirectSupervisor().verifyScheduledWithOriginalReservation();
    }

    static void prepareSupervisedEmployeeWithPendingLeave(SuperQuest quest, SupervisedLeaveFixture fixture) {
        LeaveScenario scenario = prepareEntitledEmployeeForWorkingDay(quest, fixture.employee());
        prepareSupervisor(quest, scenario, DIRECT_SUPERVISOR, scenario.getEmployeeNumber());
        if (fixture.includeUnrelatedSupervisor()) {
            TeamMember otherReport = createTeamMember(quest, scenario, OUTSIDE_REPORT);
            prepareSupervisor(quest, scenario, OUTSIDE_SUPERVISOR, otherReport.getEmployee());
        }
        quest.use(RING_OF_LEAVE).submitFullDayRequest().verifyPendingReservation();
    }

    private static TeamMember createTeamMember(SuperQuest quest, LeaveScenario scenario, TeamActor role) {
        String marker = DataCreatorFunctions.teamMarker(role, scenario.getFixture());
        quest.use(RING_OF_LEAVE_PERSISTENCE).verifyMarkerAvailable(marker);
        TeamMember member = scenario.registerTeamMember(role, marker);
        member.recordEmployee(create(quest, POST_EMPLOYEE, new Employee(FIXTURE_FIRST_NAME, "Leave Team", member.getMarker()), EMPLOYEE_NUMBER));
        log.info("Leave team employee provisioned role={} employee={}", role, member.getEmployee());
        return member;
    }

    private static void prepareSupervisor(SuperQuest quest, LeaveScenario scenario, TeamActor role, int subordinate) {
        TeamMember member = createTeamMember(quest, scenario, role);
        String password = createTeamAccount(quest, member);
        quest.use(RING_OF_API).requestAndValidate(POST_SUPERVISOR.withPathParam(EMP_NUMBER, subordinate),
                new Supervisor(member.getEmployee(), DIRECT_REPORTING), success());
        quest.use(RING_OF_LEAVE_PERSISTENCE).verifyDirectSupervisor(subordinate, member.getEmployee());
        quest.use(RING_OF_LEAVE_PERSISTENCE).verifyExclusiveReport(member.getEmployee(), subordinate);
        quest.use(RING_OF_LEAVE).signInTeamMember(role, password);
        log.info("SCRUM-4 reporting fixture employee={} account={} directReport={}",
                member.getEmployee(), member.getAccount(), subordinate);
    }

    private static String createTeamAccount(SuperQuest quest, TeamMember member) {
        String password = DataCreatorFunctions.newEmployeePassword();
        member.recordAccount(create(quest, POST_USER,
                new User(member.getMarker(), password, true, ESS_ROLE, member.getEmployee()), ID));
        log.info("Leave team account provisioned employee={} account={}", member.getEmployee(), member.getAccount());
        return password;
    }

    private static void provision(SuperQuest quest, LeaveScenario scenario) {
        LeaveFixture fixture = scenario.getFixture();
        LeaveDates calendar = scenario.getDates();
        String marker = fixture.marker();
        scenario.recordEmployee(create(quest, POST_EMPLOYEE, new Employee(FIXTURE_FIRST_NAME, "Leave Fixture", marker), EMPLOYEE_NUMBER));
        String employeePassword = DataCreatorFunctions.newEmployeePassword();
        scenario.recordAccount(create(quest, POST_USER,
                new User(marker, employeePassword, true, ESS_ROLE, scenario.getEmployeeNumber()), ID));
        scenario.recordLeaveType(create(quest, POST_LEAVE_TYPE, new LeaveType(marker, false), ID));
        scenario.recordEntitlement(create(quest, POST_ENTITLEMENT, new Entitlement(scenario.getEmployeeNumber(),
                scenario.getLeaveTypeId(), fixture.entitledDays(), calendar.periodStart().toString(), calendar.periodEnd().toString()), ID));
        quest.use(RING_OF_LEAVE).signInEmployee(employeePassword);
    }

    private static int create(SuperQuest quest, OrangeHrmEndpoints operation, Object body, OrangeHrmFields identity) {
        quest.use(RING_OF_API).requestAndValidate(operation, body, success());
        Response response = quest.getStorage().sub(API).get(operation, Response.class);
        return OrangeHrmResponseExtractors.positiveId(quest, response, identity);
    }

    private static LeaveDates stagingCalendar(SuperQuest quest, boolean singleDay) {
        LeaveDates period = currentPeriod(quest);
        LocalDate start = period.periodStart();
        LocalDate end = period.periodEnd();
        if (singleDay) {
            LocalDate day = futureFullWorkingDays(quest, period, 1).get(0);
            return new LeaveDates(start, end, day, day, List.of(day));
        }
        LocalDate today = quest.use(RING_OF_LEAVE_PERSISTENCE).serverDate();
        verifyWorkweek(quest);
        return nextWorkingWeekend(quest, today, start, end).orElseGet(() -> {
            JsonPath periods = readCalendar(quest, GET_LEAVE_PERIODS).jsonPath();
            LocalDate nextStart = end.plusDays(1);
            int index = periods.getList(PERIOD_STARTS.path(), String.class).indexOf(nextStart.toString());
            Assertions.assertTrue(index >= 0, "OrangeHRM lists the leave period starting " + nextStart);
            LocalDate nextEnd = LocalDate.parse(periods.getList(PERIOD_ENDS.path(), String.class).get(index));
            return nextWorkingWeekend(quest, today, nextStart, nextEnd).orElseThrow(() ->
                    new IllegalStateException("No future working Friday-to-Monday range in the current or next leave period"));
        });
    }

    private static List<LocalDate> futureFullWorkingDays(SuperQuest quest, LeaveDates period, int count) {
        LocalDate today = quest.use(RING_OF_LEAVE_PERSISTENCE).serverDate();
        LocalDate start = period.periodStart();
        LocalDate end = period.periodEnd();
        JsonPath workweek = readCalendar(quest, GET_WORKWEEK).jsonPath();
        Set<LocalDate> holidays = readHolidays(quest, start, end);
        List<LocalDate> days = start.datesUntil(end.plusDays(1))
                .filter(date -> date.isAfter(today) && workweekDay(workweek, date) == FULL_WORKING_DAY)
                .filter(date -> !holidays.contains(date)).limit(count).toList();
        Assertions.assertEquals(count, days.size(), "Future full working days in the effective leave period");
        return days;
    }

    private static Set<LocalDate> readHolidays(SuperQuest quest, LocalDate start, LocalDate end) {
        JsonPath holidayList = readCalendar(quest, GET_HOLIDAYS.withQueryParam(FROM_DATE, start.toString())
                .withQueryParam(TO_DATE, end.toString()).withQueryParam(LIMIT, CALENDAR_PAGE_SIZE)).jsonPath();
        List<String> returnedDates = holidayList.getList(HOLIDAY_DATES.path(), String.class);
        Assertions.assertEquals(holidayList.getInt(TOTAL.path()), returnedDates.size(), "Fetched the complete period holiday calendar");
        return returnedDates.stream().map(LocalDate::parse).collect(Collectors.toSet());
    }

    private static LeaveDates currentPeriod(SuperQuest quest) {
        JsonPath period = readCalendar(quest, GET_LEAVE_PERIOD).jsonPath();
        LocalDate start = LocalDate.parse(period.getString(PERIOD_START.path()));
        LocalDate end = LocalDate.parse(period.getString(PERIOD_END.path()));
        return new LeaveDates(start, end, start, end, List.of());
    }

    private static LocalDate earliestRequestDate(LocalDate today, LocalDate periodStart) {
        return periodStart.isAfter(today) ? periodStart : today.plusDays(1);
    }

    private static int workweekDay(JsonPath workweek, LocalDate date) {
        return workweek.getInt(WORKWEEK.get(date.getDayOfWeek().getValue() - 1).path());
    }

    private static Response readCalendar(SuperQuest quest, Endpoint<OrangeHrmEndpoints> endpoint) {
        quest.use(RING_OF_API).requestAndValidate(endpoint, success());
        return quest.getStorage().sub(API).get(endpoint.enumImpl(), Response.class);
    }

    private static Assertion success() {
        return Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build();
    }

    private static void verifyWorkweek(SuperQuest quest) {
        Response workweek = readCalendar(quest, GET_WORKWEEK);
        Assertions.assertAll("The environment has the required workweek",
                () -> OrangeHrmResponseExtractors.validateField(quest, workweek, WORKWEEK_FRIDAY.path(), FULL_WORKING_DAY),
                () -> OrangeHrmResponseExtractors.validateField(quest, workweek, WORKWEEK_SATURDAY.path(), NON_WORKING_DAY),
                () -> OrangeHrmResponseExtractors.validateField(quest, workweek, WORKWEEK_SUNDAY.path(), NON_WORKING_DAY),
                () -> OrangeHrmResponseExtractors.validateField(quest, workweek, WORKWEEK_MONDAY.path(), FULL_WORKING_DAY));
    }

    private static Optional<LeaveDates> nextWorkingWeekend(SuperQuest quest, LocalDate today, LocalDate start, LocalDate end) {
        Set<LocalDate> holidays = readHolidays(quest, start, end);
        LocalDate earliest = earliestRequestDate(today, start);
        LocalDate friday = earliest.with(TemporalAdjusters.nextOrSame(DayOfWeek.FRIDAY));
        while (!friday.plusDays(DAYS_TO_MONDAY).isAfter(end)) {
            LocalDate monday = friday.plusDays(DAYS_TO_MONDAY);
            if (!holidays.contains(friday) && !holidays.contains(monday)) {
                return Optional.of(new LeaveDates(start, end, friday, monday, List.of(friday, monday)));
            }
            friday = friday.plusWeeks(1);
        }
        return Optional.empty();
    }
}
