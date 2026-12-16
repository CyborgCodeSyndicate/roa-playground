package io.cyborgcode.roa.usage.common.service;

import static io.cyborgcode.roa.db.storage.StorageKeysDb.DB;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.NUMBER_ROWS;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.QUERY_RESULT;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_DB;
import static io.cyborgcode.roa.usage.common.constants.LeaveConstants.ACTIVE_FLAG;
import static io.cyborgcode.roa.usage.common.constants.LeaveConstants.CANCELLED;
import static io.cyborgcode.roa.usage.common.constants.LeaveConstants.DAYS_PER_FULL_WORKDAY;
import static io.cyborgcode.roa.usage.common.constants.LeaveConstants.DIRECT_REPORTING;
import static io.cyborgcode.roa.usage.common.constants.LeaveConstants.PENDING_APPROVAL;
import static io.cyborgcode.roa.usage.common.constants.LeaveConstants.REJECTED;
import static io.cyborgcode.roa.usage.common.constants.LeaveConstants.SCHEDULED;
import static io.cyborgcode.roa.usage.common.constants.LeaveConstants.SOFT_DELETED_FLAG;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.CALENDAR_DATE;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.DELETED;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.EMPLOYEE;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.ENTITLEMENT;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.GRANTED_DAYS;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.ID;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.LEAVE_DATE;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.LEAVE_DAY;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.LEAVE_TYPE;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.LENGTH_DAYS;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.PERIOD_END;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.PERIOD_START;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.REQUEST;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.REPORTING_MODE;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.STATUS;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.SUBORDINATE;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.SUPERVISOR;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.USED_DAYS;
import static io.cyborgcode.roa.usage.db.queries.LeaveQueries.ACCOUNT_BY_MARKER;
import static io.cyborgcode.roa.usage.db.queries.LeaveQueries.EMPLOYEE_BY_MARKER;
import static io.cyborgcode.roa.usage.db.queries.LeaveQueries.LEAVE_TYPE_BY_MARKER;
import static io.cyborgcode.roa.usage.db.queries.LeaveQueries.OWNED_ALLOCATIONS;
import static io.cyborgcode.roa.usage.db.queries.LeaveQueries.OWNED_DAYS;
import static io.cyborgcode.roa.usage.db.queries.LeaveQueries.OWNED_ENTITLEMENTS;
import static io.cyborgcode.roa.usage.db.queries.LeaveQueries.OWNED_REQUESTS;
import static io.cyborgcode.roa.usage.db.queries.LeaveQueries.REPORTING_LINKS;
import static io.cyborgcode.roa.usage.db.queries.LeaveQueries.SERVER_DATE;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;

import io.cyborgcode.roa.db.query.DbQuery;
import io.cyborgcode.roa.db.query.QueryResponse;
import io.cyborgcode.roa.framework.annotation.Ring;
import io.cyborgcode.roa.framework.chain.FluentService;
import io.cyborgcode.roa.usage.common.service.LeaveService.Scenario;
import io.cyborgcode.roa.usage.common.service.LeaveService.TeamMember;
import io.cyborgcode.roa.usage.db.LeaveDbFields;
import io.cyborgcode.roa.usage.db.queries.LeaveQueries;
import io.cyborgcode.roa.validator.core.Assertion;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Assertions;

/** Reads and verifies OrangeHRM persistence for the owned leave fixture. */
@Ring("Leave persistence")
public class LeavePersistenceService extends FluentService {
    private static final int GRANTED_SCALE = 15;
    private static final int USED_SCALE = 4;

    record Snapshot(List<Map<String, Object>> requests, List<Map<String, Object>> days,
                    List<Map<String, Object>> allocations, List<Map<String, Object>> entitlements) {
    }

    /** The confirmed identities and deletion state for a cleanup invocation. */
    public record OwnedFixtures(int employee, int account, int leaveType, int entitlement,
                                boolean accountActive, boolean leaveTypeActive, List<Integer> activeEntitlements,
                                List<Integer> requestIds, Snapshot beforeCancellation) {

        public BigDecimal grantedDays() {
            return beforeCancellation.entitlements().stream().filter(LeavePersistenceService::isActive)
                    .map(row -> new BigDecimal(row.get(GRANTED_DAYS.column()).toString()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
    }

    /** The IDs recovered for one owned auxiliary employee and account. */
    public record OwnedPerson(int employee, int account, boolean accountActive) {
    }

    public LocalDate serverDate() {
        return LocalDate.parse(rows(SERVER_DATE).get(0).get(CALENDAR_DATE.column()).toString());
    }

    public LeavePersistenceService verifyMarkerAvailable(String marker) {
        requireRows(markerRows(EMPLOYEE_BY_MARKER, marker), 0);
        requireRows(markerRows(ACCOUNT_BY_MARKER, marker), 0);
        requireRows(markerRows(LEAVE_TYPE_BY_MARKER, marker), 0);
        return this;
    }

    Snapshot verifyInitialEntitlement(Scenario scenario) {
        Snapshot snapshot = snapshot(scenario.getEmployeeNumber(), scenario.getLeaveTypeId(), scenario.getEntitlementId());
        validateNoRequests(snapshot);
        validateEntitlement(snapshot, scenario, 0);
        return snapshot;
    }

    Snapshot verifyPendingReservation(Scenario scenario) {
        Snapshot snapshot = snapshot(scenario.getEmployeeNumber(), scenario.getLeaveTypeId(), scenario.getEntitlementId());
        int days = scenario.expectedReservationDays();
        validateReservation(snapshot, scenario, PENDING_APPROVAL, days);
        validateEntitlement(snapshot, scenario, days);
        return snapshot;
    }

    void verifyScheduledReservation(Scenario scenario, Snapshot baseline) {
        Snapshot current = snapshot(scenario.getEmployeeNumber(), scenario.getLeaveTypeId(), scenario.getEntitlementId());
        int days = scenario.expectedReservationDays();
        validateReservation(current, scenario, SCHEDULED, days);
        validateEntitlement(current, scenario, days);
        verifyOriginalRequestAndDays(baseline, current);
        Assertions.assertAll("Approval keeps the original reservation",
                () -> Assertions.assertEquals(baseline.allocations(), current.allocations(), "Allocation rows"),
                () -> Assertions.assertEquals(baseline.entitlements(), current.entitlements(), "Entitlement rows"));
    }

    Snapshot verifyReleasedReservation(Scenario scenario, Snapshot baseline) {
        Snapshot current = snapshot(scenario.getEmployeeNumber(), scenario.getLeaveTypeId(), scenario.getEntitlementId());
        validateReservation(current, scenario, REJECTED, 0);
        validateEntitlement(current, scenario, 0);
        verifyOriginalRequestAndDays(baseline, current);
        return current;
    }

    private static void verifyOriginalRequestAndDays(Snapshot baseline, Snapshot current) {
        Assertions.assertEquals(baseline.requests(), current.requests(), "Original request header");
        Assertions.assertEquals(baseline.days().stream().map(row -> integer(row, ID)).toList(),
                current.days().stream().map(row -> integer(row, ID)).toList(), "Original request day IDs");
    }

    void verifyEntitlementTopUp(Scenario scenario, Snapshot baseline, int granted) {
        Snapshot current = snapshot(scenario.getEmployeeNumber(), scenario.getLeaveTypeId(), scenario.getEntitlementId());
        int reservedDays = scenario.expectedReservationDays();
        validateEntitlement(current, scenario, granted, reservedDays);
        requireRows(current.allocations(), reservedDays);
        verifyUnchangedRequests(baseline, current);
    }

    LeavePersistenceService verifyRejectionPreservedState(Scenario scenario, Snapshot baseline) {
        Snapshot current = snapshot(scenario.getEmployeeNumber(), scenario.getLeaveTypeId(), scenario.getEntitlementId());
        requireRows(current.entitlements(), baseline.entitlements().size());
        Assertions.assertEquals(baseline.entitlements(), current.entitlements(), "Entitlement rows and usage");
        verifyUnchangedRequests(baseline, current);
        return this;
    }

    private static void verifyUnchangedRequests(Snapshot baseline, Snapshot current) {
        Assertions.assertAll("Owned request and reservation rows are unchanged",
                () -> Assertions.assertEquals(baseline.requests(), current.requests(), "Request headers"),
                () -> Assertions.assertEquals(baseline.days(), current.days(), "Leave-day rows"),
                () -> Assertions.assertEquals(baseline.allocations(), current.allocations(), "Allocation rows"));
    }

    /** Recovers unrecorded IDs and verifies row ownership before cleanup writes. */
    public OwnedFixtures recoverFixtures(Scenario scenario) {
        String marker = scenario.getFixture().marker();
        Map<String, Object> employeeRow = markerRow(EMPLOYEE_BY_MARKER, marker);
        Map<String, Object> accountRow = markerRow(ACCOUNT_BY_MARKER, marker);
        Map<String, Object> typeRow = markerRow(LEAVE_TYPE_BY_MARKER, marker);
        int employee = confirmedId(scenario.getEmployeeNumber(), employeeRow, EMPLOYEE);
        int account = confirmedId(scenario.getAccountId(), accountRow, ID);
        int leaveType = confirmedId(scenario.getLeaveTypeId(), typeRow, ID);
        Snapshot before = snapshot(employee, leaveType, scenario.getEntitlementId());
        if (account > 0) {
            validateFields(accountRow, value(EMPLOYEE, employee));
        }
        before.entitlements().forEach(row -> validateFields(row, value(EMPLOYEE, employee), value(LEAVE_TYPE, leaveType)));
        List<Integer> activeEntitlements = before.entitlements().stream().filter(LeavePersistenceService::isActive)
                .map(row -> integer(row, ID)).toList();
        List<Integer> requestIds = before.requests().stream().map(row -> integer(row, ID)).toList();
        return new OwnedFixtures(employee, account, leaveType, scenario.getEntitlementId(),
                isActive(accountRow), isActive(typeRow), activeEntitlements, requestIds, before);
    }

    /** Returns eligible request IDs after verifying they belong to the recovered employee and leave type. */
    public List<Integer> requestsForCancellation(OwnedFixtures owned) {
        Snapshot before = owned.beforeCancellation();
        List<Integer> eligible = cancellableDays(before).stream().map(row -> integer(row, REQUEST)).distinct().toList();
        for (int request : eligible) {
            Map<String, Object> header = before.requests().stream()
                    .filter(row -> integer(row, ID) == request).findFirst().orElseThrow();
            validateFields(header, value(EMPLOYEE, owned.employee()), value(LEAVE_TYPE, owned.leaveType()));
        }
        return eligible;
    }

    public LeavePersistenceService verifyCancellation(OwnedFixtures owned) {
        Snapshot cancelled = snapshot(owned.employee(), owned.leaveType(), owned.entitlement());
        Set<Integer> retainedRequests = cancelled.requests().stream().map(row -> integer(row, ID)).collect(Collectors.toSet());
        Set<Integer> retainedPendingDays = cancellableDays(owned.beforeCancellation()).stream()
                .filter(row -> retainedRequests.contains(integer(row, REQUEST)))
                .map(row -> integer(row, ID)).collect(Collectors.toSet());
        List<Map<String, Object>> history = cancelled.days().stream()
                .filter(row -> retainedPendingDays.contains(integer(row, ID))).toList();
        requireRows(history, retainedPendingDays.size());
        history.forEach(row -> validateFields(row, value(STATUS, CANCELLED)));
        requireRows(cancelled.allocations(), 0);
        cancelled.entitlements().forEach(row -> assertDays(0, row.get(USED_DAYS.column()), "Cancellation releases stored days"));
        return this;
    }

    public LeavePersistenceService verifyEntitlementsSoftDeleted(OwnedFixtures owned) {
        List<Map<String, Object>> remaining = ownedRows(OWNED_ENTITLEMENTS, owned.employee(), owned.leaveType(), owned.entitlement());
        Assertions.assertEquals(owned.beforeCancellation().entitlements().stream().map(row -> integer(row, ID)).toList(),
                remaining.stream().map(row -> integer(row, ID)).toList(), "Retained entitlement IDs");
        remaining.forEach(row -> validateFields(row, value(DELETED, SOFT_DELETED_FLAG)));
        return this;
    }

    public LeavePersistenceService verifyAccountSoftDeleted(String marker, int account) {
        validateFields(markerRow(ACCOUNT_BY_MARKER, marker), value(ID, account), value(DELETED, SOFT_DELETED_FLAG));
        return this;
    }

    /** Checks the only reporting relationship recorded against the owned subordinate. */
    public void verifyDirectSupervisor(int subordinate, int supervisor) {
        List<Map<String, Object>> links = reportingLinks(subordinate);
        requireRows(links, 1);
        validateFields(links.get(0), value(SUBORDINATE, subordinate), value(SUPERVISOR, supervisor),
                value(REPORTING_MODE, DIRECT_REPORTING));
    }

    /** Ensures the unrelated supervisor's only reporting link is to the owned decoy employee. */
    public void verifyExclusiveReport(int supervisor, int subordinate) {
        List<Map<String, Object>> links = reportingLinks(supervisor);
        requireRows(links, 1);
        validateFields(links.get(0), value(SUBORDINATE, subordinate), value(SUPERVISOR, supervisor),
                value(REPORTING_MODE, DIRECT_REPORTING));
    }

    /** Handles a link that was never created as well as one created just before a failure. */
    public boolean hasReportingLink(int subordinate, int supervisor) {
        return reportingLinks(subordinate).stream().anyMatch(row -> integer(row, SUBORDINATE) == subordinate
                && integer(row, SUPERVISOR) == supervisor && integer(row, REPORTING_MODE) == DIRECT_REPORTING);
    }

    public OwnedPerson recoverPerson(TeamMember member) {
        Map<String, Object> employeeRow = markerRow(EMPLOYEE_BY_MARKER, member.getMarker());
        Map<String, Object> accountRow = markerRow(ACCOUNT_BY_MARKER, member.getMarker());
        int employee = confirmedId(member.getEmployee(), employeeRow, EMPLOYEE);
        int account = confirmedId(member.getAccount(), accountRow, ID);
        if (account > 0) {
            validateFields(accountRow, value(EMPLOYEE, employee));
        }
        return new OwnedPerson(employee, account, isActive(accountRow));
    }

    public void verifyPersonRemoved(String marker, int employee) {
        requireRows(markerRows(EMPLOYEE_BY_MARKER, marker), 0);
        requireRows(markerRows(ACCOUNT_BY_MARKER, marker), 0);
        if (employee > 0) {
            requireRows(reportingLinks(employee), 0);
        }
    }

    private List<Map<String, Object>> reportingLinks(int employee) {
        return rows(REPORTING_LINKS.withParam("employee", employee));
    }

    public LeavePersistenceService verifyCleanup(String marker, OwnedFixtures owned) {
        verifyPersonRemoved(marker, owned.employee());
        if (owned.leaveType() > 0) {
            validateFields(markerRow(LEAVE_TYPE_BY_MARKER, marker), value(ID, owned.leaveType()), value(DELETED, SOFT_DELETED_FLAG));
        }
        Snapshot after = snapshot(owned.employee(), owned.leaveType(), owned.entitlement());
        validateNoRequests(after);
        requireRows(after.entitlements(), 0);
        return this;
    }

    private void validateEntitlement(Snapshot snapshot, Scenario scenario, int used) {
        validateEntitlement(snapshot, scenario, scenario.getFixture().entitledDays(), used);
    }

    private void validateEntitlement(Snapshot snapshot, Scenario scenario, int granted, int used) {
        requireRows(snapshot.entitlements(), 1);
        validateFields(snapshot.entitlements().get(0), value(ID, scenario.getEntitlementId()),
                value(EMPLOYEE, scenario.getEmployeeNumber()), value(LEAVE_TYPE, scenario.getLeaveTypeId()),
                value(DELETED, ACTIVE_FLAG),
                value(PERIOD_START, scenario.getDates().periodStart().toString()),
                value(PERIOD_END, scenario.getDates().periodEnd().toString()),
                value(GRANTED_DAYS, fixedDays(granted, GRANTED_SCALE)),
                value(USED_DAYS, fixedDays(used, USED_SCALE)));
    }

    private void validateNoRequests(Snapshot snapshot) {
        requireRows(snapshot.requests(), 0);
        requireRows(snapshot.days(), 0);
        requireRows(snapshot.allocations(), 0);
    }

    private void validateReservation(Snapshot snapshot, Scenario scenario, int dayStatus, int reservedDays) {
        int request = scenario.getRequestId();
        int employee = scenario.getEmployeeNumber();
        int leaveType = scenario.getLeaveTypeId();
        requireRows(snapshot.requests(), 1);
        validateFields(snapshot.requests().get(0), value(ID, request), value(EMPLOYEE, employee), value(LEAVE_TYPE, leaveType));

        String from = scenario.getDates().from().toString();
        String to = scenario.getDates().to().toString();
        List<String> expectedWorkingDates = scenario.getDates().workingDates().stream().map(LocalDate::toString).toList();
        List<Map<String, Object>> workingDays = snapshot.days().stream()
                .filter(day -> expectedWorkingDates.contains(day.get(LEAVE_DATE.column()))).toList();
        requireRows(workingDays, expectedWorkingDates.size());
        Assertions.assertEquals(expectedWorkingDates, workingDays.stream().map(day -> day.get(LEAVE_DATE.column())).sorted().toList(),
                "Exactly the selected workdays have their expected rows");
        snapshot.days().forEach(day -> {
            validateFields(day, value(REQUEST, request), value(EMPLOYEE, employee), value(LEAVE_TYPE, leaveType));
            String date = (String) day.get(LEAVE_DATE.column());
            Assertions.assertTrue(date.compareTo(from) >= 0 && date.compareTo(to) <= 0,
                    "Leave day falls within the submitted range");
        });
        workingDays.forEach(day -> validateFields(day, value(STATUS, dayStatus),
                value(LENGTH_DAYS, fixedDays(DAYS_PER_FULL_WORKDAY, USED_SCALE))));
        if (reservedDays == 0) {
            requireRows(snapshot.allocations(), 0);
        } else {
            verifyAllocations(snapshot.allocations(), workingDays, scenario.getEntitlementId(), reservedDays);
        }
    }

    private void verifyAllocations(List<Map<String, Object>> allocations, List<Map<String, Object>> workingDays,
                                   int entitlement, int reservedDays) {
        workingDays.forEach(day -> {
            BigDecimal allocation = allocations.stream()
                    .filter(link -> integer(link, LEAVE_DAY) == integer(day, ID))
                    .map(link -> new BigDecimal(link.get(LENGTH_DAYS.column()).toString()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            assertDays(DAYS_PER_FULL_WORKDAY, allocation, "One allocated day on " + day.get(LEAVE_DATE.column()));
        });
        allocations.forEach(link -> {
            validateFields(link, value(ENTITLEMENT, entitlement));
            boolean workingDate = workingDays.stream().anyMatch(day -> integer(day, ID) == integer(link, LEAVE_DAY));
            if (!workingDate) {
                validateFields(link, value(LENGTH_DAYS, fixedDays(0, USED_SCALE)));
            }
        });
        BigDecimal total = allocations.stream().map(link -> new BigDecimal(link.get(LENGTH_DAYS.column()).toString()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertDays(reservedDays, total, "Total allocated days");
    }

    private Snapshot snapshot(int employee, int leaveType, int entitlement) {
        return new Snapshot(ownedRows(OWNED_REQUESTS, employee, leaveType, entitlement),
                ownedRows(OWNED_DAYS, employee, leaveType, entitlement),
                ownedRows(OWNED_ALLOCATIONS, employee, leaveType, entitlement),
                ownedRows(OWNED_ENTITLEMENTS, employee, leaveType, entitlement));
    }

    private List<Map<String, Object>> ownedRows(LeaveQueries query, int employee, int leaveType, int entitlement) {
        return rows(query.withParam("employee", employee).withParam("leaveType", leaveType).withParam("entitlement", entitlement));
    }

    private Map<String, Object> markerRow(LeaveQueries lookup, String marker) {
        return soleRow(markerRows(lookup, marker));
    }

    private List<Map<String, Object>> markerRows(LeaveQueries lookup, String marker) {
        return rows(lookup.withParam("marker", marker));
    }

    private List<Map<String, Object>> rows(DbQuery<LeaveQueries> query) {
        quest.use(RING_OF_DB).query(query);
        return quest.getStorage().sub(DB).get(query.enumImpl(), QueryResponse.class).getRows();
    }

    private void requireRows(List<Map<String, Object>> rows, int count) {
        quest.use(RING_OF_DB).validate(new QueryResponse(rows),
                Assertion.builder().target(NUMBER_ROWS).key("numRows").type(IS).expected(count).build());
    }

    private void validateFields(Map<String, Object> row, Assertion... assertions) {
        quest.use(RING_OF_DB).validate(new QueryResponse(List.of(row)), assertions);
    }

    private static List<Map<String, Object>> cancellableDays(Snapshot snapshot) {
        return snapshot.days().stream()
                .filter(row -> integer(row, STATUS) == PENDING_APPROVAL || integer(row, STATUS) == SCHEDULED)
                .toList();
    }

    private static boolean isActive(Map<String, Object> row) {
        return !row.isEmpty() && integer(row, DELETED) == ACTIVE_FLAG;
    }

    private static Map<String, Object> soleRow(List<Map<String, Object>> rows) {
        Assertions.assertTrue(rows.size() <= 1, "A fixture key identifies at most one record");
        return rows.isEmpty() ? Map.of() : rows.get(0);
    }

    private static int confirmedId(int recordedId, Map<String, Object> row, LeaveDbFields idColumn) {
        if (row.isEmpty()) {
            return 0;
        }
        int storedId = integer(row, idColumn);
        if (recordedId > 0) {
            Assertions.assertEquals(recordedId, storedId, "Recovered fixture key matches the recorded API identity");
        }
        return storedId;
    }

    private static Assertion value(LeaveDbFields column, Object expected) {
        return Assertion.builder().target(QUERY_RESULT).key(column.at(0)).type(IS).expected(expected).build();
    }

    private static int integer(Map<String, Object> row, LeaveDbFields column) {
        return ((Number) row.get(column.column())).intValue();
    }

    private static String fixedDays(int days, int scale) {
        return BigDecimal.valueOf(days).setScale(scale).toPlainString();
    }

    static void assertDays(int expected, Object actual, String description) {
        assertDays(BigDecimal.valueOf(expected), actual, description);
    }

    static void assertDays(BigDecimal expected, Object actual, String description) {
        Assertions.assertNotNull(actual, () -> description + " is missing");
        Assertions.assertEquals(0, new BigDecimal(actual.toString()).compareTo(expected),
                () -> description + " expected " + expected + " but was " + actual);
    }
}
