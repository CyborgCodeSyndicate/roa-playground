package io.cyborgcode.roa.usage.db;

import static io.cyborgcode.roa.db.storage.StorageKeysDb.DB;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.NUMBER_ROWS;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.QUERY_RESULT;
import static io.cyborgcode.roa.usage.common.data.LeaveCalendar.WORKING_DAYS;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_DB;
import static io.cyborgcode.roa.usage.db.queries.LeaveQueries.OWNED_ALLOCATIONS;
import static io.cyborgcode.roa.usage.db.queries.LeaveQueries.OWNED_DAYS;
import static io.cyborgcode.roa.usage.db.queries.LeaveQueries.OWNED_ENTITLEMENTS;
import static io.cyborgcode.roa.usage.db.queries.LeaveQueries.OWNED_REQUESTS;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.DELETED;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.EMPLOYEE;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.ENTITLEMENT;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.GRANTED_DAYS;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.ID;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.LEAVE_DATE;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.LEAVE_DAY;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.LEAVE_TYPE;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.LENGTH_DAYS;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.REQUEST;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.STATUS;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.USED_DAYS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;

import io.cyborgcode.roa.db.query.DbQuery;
import io.cyborgcode.roa.db.query.QueryResponse;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.usage.common.assertions.LeaveDays;
import io.cyborgcode.roa.usage.common.data.LeaveCalendar;
import io.cyborgcode.roa.usage.db.queries.LeaveQueries;
import io.cyborgcode.roa.validator.core.Assertion;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Assertions;

/** Captures and validates the leave rows associated with one owned fixture. */
public record LeavePersistence(List<Map<String, Object>> requests, List<Map<String, Object>> days,
                               List<Map<String, Object>> allocations, List<Map<String, Object>> entitlements) {
    public static final int PENDING_APPROVAL = 1;
    public static final int CANCELLED = 0;
    private static final int GRANTED_SCALE = 15;
    private static final int USED_SCALE = 4;

    public static LeavePersistence read(SuperQuest quest, int employee, int leaveType, int entitlement) {
        return new LeavePersistence(ownedRows(quest, OWNED_REQUESTS, employee, leaveType, entitlement),
                ownedRows(quest, OWNED_DAYS, employee, leaveType, entitlement),
                ownedRows(quest, OWNED_ALLOCATIONS, employee, leaveType, entitlement),
                ownedRows(quest, OWNED_ENTITLEMENTS, employee, leaveType, entitlement));
    }

    public void validateEntitlement(SuperQuest quest, int entitlement, int employee, int leaveType, int granted, int used) {
        requireRows(quest, entitlements, 1);
        validateFields(quest, entitlements.get(0), value(ID, entitlement), value(EMPLOYEE, employee),
                value(LEAVE_TYPE, leaveType), value(DELETED, 0), value(GRANTED_DAYS, fixedDays(granted, GRANTED_SCALE)),
                value(USED_DAYS, fixedDays(used, USED_SCALE)));
    }

    public void validateNoRequests(SuperQuest quest) {
        requireRows(quest, requests, 0);
        requireRows(quest, days, 0);
        requireRows(quest, allocations, 0);
    }

    /** Checks both the counts and values of the rows retained after a rejected submission. */
    public void validateUnchangedFrom(SuperQuest quest, LeavePersistence baseline) {
        requireRows(quest, requests, baseline.requests.size());
        requireRows(quest, days, baseline.days.size());
        requireRows(quest, allocations, baseline.allocations.size());
        requireRows(quest, entitlements, baseline.entitlements.size());
        Assertions.assertAll("Rejected submission preserves owned persistence",
                () -> Assertions.assertEquals(baseline.requests(), requests, "Request headers"),
                () -> Assertions.assertEquals(baseline.days(), days, "Leave-day rows"),
                () -> Assertions.assertEquals(baseline.allocations(), allocations, "Allocation rows"),
                () -> Assertions.assertEquals(baseline.entitlements(), entitlements, "Entitlement usage"));
    }

    public void validatePendingRequest(SuperQuest quest, int request, int employee, int leaveType, int entitlement,
                                       LeaveCalendar calendar) {
        requireRows(quest, requests, 1);
        validateFields(quest, requests.get(0), value(ID, request), value(EMPLOYEE, employee), value(LEAVE_TYPE, leaveType));

        List<String> expectedWorkingDates = List.of(calendar.friday().toString(), calendar.monday().toString());
        List<Map<String, Object>> workingDays = days.stream()
                .filter(day -> expectedWorkingDates.contains(day.get(LEAVE_DATE.column())))
                .toList();
        requireRows(quest, workingDays, expectedWorkingDates.size());
        Assertions.assertEquals(expectedWorkingDates, workingDays.stream().map(day -> day.get(LEAVE_DATE.column())).sorted().toList(),
                "Exactly the Friday and Monday have their expected working-day rows");
        days.forEach(day -> {
            validateFields(quest, day, value(REQUEST, request), value(EMPLOYEE, employee), value(LEAVE_TYPE, leaveType));
            String date = (String) day.get(LEAVE_DATE.column());
            Assertions.assertTrue(date.compareTo(calendar.friday().toString()) >= 0 && date.compareTo(calendar.monday().toString()) <= 0,
                    "Leave day falls within the submitted range");
        });
        workingDays.forEach(day -> {
            validateFields(quest, day, value(STATUS, PENDING_APPROVAL), value(LENGTH_DAYS, fixedDays(1, USED_SCALE)));
            BigDecimal allocation = allocations.stream()
                    .filter(link -> integer(link, LEAVE_DAY) == integer(day, ID))
                    .map(link -> new BigDecimal(link.get(LENGTH_DAYS.column()).toString()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            LeaveDays.assertDays(1, allocation, "One allocated day on " + day.get(LEAVE_DATE.column()));
        });
        allocations.forEach(link -> {
            validateFields(quest, link, value(ENTITLEMENT, entitlement));
            boolean workingDate = workingDays.stream().anyMatch(day -> integer(day, ID) == integer(link, LEAVE_DAY));
            if (!workingDate) {
                validateFields(quest, link, value(LENGTH_DAYS, fixedDays(0, USED_SCALE)));
            }
        });
        BigDecimal total = allocations.stream().map(link -> new BigDecimal(link.get(LENGTH_DAYS.column()).toString()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        LeaveDays.assertDays(WORKING_DAYS, total, "Total allocated days");
    }

    public static List<Map<String, Object>> rows(SuperQuest quest, DbQuery<LeaveQueries> query) {
        quest.use(RING_OF_DB).query(query);
        return quest.getStorage().sub(DB).get(query.enumImpl(), QueryResponse.class).getRows();
    }

    private static List<Map<String, Object>> ownedRows(
            SuperQuest quest, LeaveQueries query, int employee, int leaveType, int entitlement) {
        return rows(quest, query.withParam("employee", employee).withParam("leaveType", leaveType)
                .withParam("entitlement", entitlement));
    }

    public static void requireRows(SuperQuest quest, List<Map<String, Object>> rows, int count) {
        quest.use(RING_OF_DB).validate(new QueryResponse(rows),
                Assertion.builder().target(NUMBER_ROWS).key("numRows").type(IS).expected(count).build());
    }

    public static void validateFields(SuperQuest quest, Map<String, Object> row, Assertion... assertions) {
        quest.use(RING_OF_DB).validate(new QueryResponse(List.of(row)), assertions);
    }

    public static Assertion value(LeaveDbFields column, Object expected) {
        return Assertion.builder().target(QUERY_RESULT).key(column.at(0)).type(IS).expected(expected).build();
    }

    public static int integer(Map<String, Object> row, LeaveDbFields column) {
        return ((Number) row.get(column.column())).intValue();
    }

    private static String fixedDays(int days, int scale) {
        return BigDecimal.valueOf(days).setScale(scale).toPlainString();
    }

}
