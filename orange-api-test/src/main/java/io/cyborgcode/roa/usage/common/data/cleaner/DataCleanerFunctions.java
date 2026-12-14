package io.cyborgcode.roa.usage.common.data.cleaner;

import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.DELETE_EMPLOYEES;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.DELETE_ENTITLEMENTS;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.DELETE_LEAVE_TYPES;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.DELETE_USERS;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.LEAVE_REQUEST_ID;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.PUT_MY_LEAVE_REQUEST;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_API;
import static io.cyborgcode.roa.usage.db.LeavePersistence.CANCELLED;
import static io.cyborgcode.roa.usage.db.LeavePersistence.PENDING_APPROVAL;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.DELETED;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.EMPLOYEE;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.ID;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.LEAVE_TYPE;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.REQUEST;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.STATUS;
import static io.cyborgcode.roa.usage.db.LeaveDbFields.USED_DAYS;
import static io.cyborgcode.roa.usage.db.queries.LeaveQueries.ACCOUNT_BY_MARKER;
import static io.cyborgcode.roa.usage.db.queries.LeaveQueries.EMPLOYEE_BY_MARKER;
import static io.cyborgcode.roa.usage.db.queries.LeaveQueries.LEAVE_TYPE_BY_MARKER;
import static org.apache.http.HttpStatus.SC_OK;

import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.usage.api.LeaveApi;
import io.cyborgcode.roa.usage.api.OrangeHrmEndpoints;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.Ids;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.LeaveAction;
import io.cyborgcode.roa.usage.common.assertions.LeaveDays;
import io.cyborgcode.roa.usage.common.data.LeaveScenario;
import io.cyborgcode.roa.usage.db.LeaveDbFields;
import io.cyborgcode.roa.usage.db.LeavePersistence;
import io.cyborgcode.roa.usage.db.queries.LeaveQueries;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.extern.log4j.Log4j2;
import org.junit.jupiter.api.Assertions;

@Log4j2
final class DataCleanerFunctions {
    private final SuperQuest quest;
    private final LeaveScenario scenario;

    private DataCleanerFunctions(SuperQuest quest, LeaveScenario scenario) {
        this.quest = quest;
        this.scenario = scenario;
    }

    static void removeLeaveFixtures(SuperQuest quest) {
        LeaveScenario.find(quest).ifPresent(scenario -> new DataCleanerFunctions(quest, scenario).remove());
    }

    private void remove() {
        Map<String, Object> employeeRow = markerRow(EMPLOYEE_BY_MARKER);
        Map<String, Object> accountRow = markerRow(ACCOUNT_BY_MARKER);
        Map<String, Object> typeRow = markerRow(LEAVE_TYPE_BY_MARKER);
        int ownedEmployee = confirmedId(scenario.getEmployeeNumber(), employeeRow, EMPLOYEE);
        int ownedUser = confirmedId(scenario.getAccountId(), accountRow, ID);
        int ownedType = confirmedId(scenario.getLeaveTypeId(), typeRow, ID);
        LeavePersistence before = LeavePersistence.read(quest, ownedEmployee, ownedType, scenario.getEntitlementId());
        Map<String, Object> entitlementRow = soleRow(before.entitlements());
        int ownedEntitlement = confirmedId(scenario.getEntitlementId(), entitlementRow, ID);
        if (ownedUser > 0) {
            LeavePersistence.validateFields(quest, accountRow, LeavePersistence.value(EMPLOYEE, ownedEmployee));
        }
        if (ownedEntitlement > 0) {
            LeavePersistence.validateFields(quest, entitlementRow,
                    LeavePersistence.value(EMPLOYEE, ownedEmployee), LeavePersistence.value(LEAVE_TYPE, ownedType));
        }
        List<Integer> requestIds = before.requests().stream().map(row -> LeavePersistence.integer(row, ID)).toList();
        if (!requestIds.isEmpty()) {
            cancelAndVerify(ownedEmployee, ownedType, ownedEntitlement, before);
        }
        if (ownedEntitlement > 0 && LeavePersistence.integer(entitlementRow, DELETED) == 0) {
            deleteAsAdmin(DELETE_ENTITLEMENTS, ownedEntitlement);
            List<Map<String, Object>> remaining =
                    LeavePersistence.read(quest, ownedEmployee, ownedType, ownedEntitlement).entitlements();
            LeavePersistence.requireRows(quest, remaining, 1);
            LeavePersistence.validateFields(quest, soleRow(remaining), LeavePersistence.value(DELETED, 1));
        }
        if (ownedUser > 0 && LeavePersistence.integer(accountRow, DELETED) == 0) {
            deleteAsAdmin(DELETE_USERS, ownedUser);
            LeavePersistence.validateFields(quest, markerRow(ACCOUNT_BY_MARKER), LeavePersistence.value(DELETED, 1));
        }
        if (ownedType > 0 && LeavePersistence.integer(typeRow, DELETED) == 0) {
            deleteAsAdmin(DELETE_LEAVE_TYPES, ownedType);
        }
        if (ownedEmployee > 0) {
            deleteAsAdmin(DELETE_EMPLOYEES, ownedEmployee);
        }

        LeavePersistence.requireRows(quest, markerRows(EMPLOYEE_BY_MARKER), 0);
        LeavePersistence.requireRows(quest, markerRows(ACCOUNT_BY_MARKER), 0);
        if (ownedType > 0) {
            LeavePersistence.validateFields(quest, markerRow(LEAVE_TYPE_BY_MARKER), LeavePersistence.value(DELETED, 1));
        }
        LeavePersistence after = LeavePersistence.read(quest, ownedEmployee, ownedType, ownedEntitlement);
        after.validateNoRequests(quest);
        LeavePersistence.requireRows(quest, after.entitlements(), 0);
        log.info("SCRUM-1 cleanup verified employee={} account={} leaveType={} entitlement={} requests={} "
                        + "activeLeaveType=0 remainingEmployeeAccountEntitlementRequestDayAllocationRows=0",
                ownedEmployee, ownedUser, ownedType, ownedEntitlement, requestIds);
    }

    private void cancelAndVerify(int employeeNumber, int leaveType, int entitlement, LeavePersistence before) {
        List<Integer> pending = before.days().stream().filter(row -> LeavePersistence.integer(row, STATUS) == PENDING_APPROVAL)
                .map(row -> LeavePersistence.integer(row, REQUEST)).distinct().toList();
        for (int request : pending) {
            Map<String, Object> header = before.requests().stream()
                    .filter(row -> LeavePersistence.integer(row, ID) == request).findFirst().orElseThrow();
            LeavePersistence.validateFields(quest, header, LeavePersistence.value(EMPLOYEE, employeeNumber), LeavePersistence.value(LEAVE_TYPE, leaveType));
            quest.use(RING_OF_API).requestAndValidate(
                    scenario.asEmployee(PUT_MY_LEAVE_REQUEST.withPathParam(LEAVE_REQUEST_ID, request)),
                    new LeaveAction("CANCEL"), LeaveApi.status(SC_OK));
        }
        LeavePersistence cancelled = LeavePersistence.read(quest, employeeNumber, leaveType, entitlement);
        Set<Integer> retainedRequests = cancelled.requests().stream().map(row -> LeavePersistence.integer(row, ID)).collect(Collectors.toSet());
        Set<Integer> retainedPendingDays = before.days().stream().filter(row -> LeavePersistence.integer(row, STATUS) == PENDING_APPROVAL)
                .filter(row -> retainedRequests.contains(LeavePersistence.integer(row, REQUEST)))
                .map(row -> LeavePersistence.integer(row, ID)).collect(Collectors.toSet());
        List<Map<String, Object>> history = cancelled.days().stream()
                .filter(row -> retainedPendingDays.contains(LeavePersistence.integer(row, ID))).toList();
        LeavePersistence.requireRows(quest, history, retainedPendingDays.size());
        history.forEach(row -> LeavePersistence.validateFields(quest, row, LeavePersistence.value(STATUS, CANCELLED)));
        LeavePersistence.requireRows(quest, cancelled.allocations(), 0);
        cancelled.entitlements().forEach(row -> LeaveDays.assertDays(0, row.get(USED_DAYS.column()), "Cancellation releases stored days"));
        int entitledDays = scenario.getFixture().entitledDays();
        if (entitlement > 0) {
            LeaveApi.validateBalance(quest, scenario, leaveType, entitledDays);
        }
        log.info("SCRUM-1 cancellation employee={} requests={} restoredBalance={} allocations=0 usedDays=0",
                employeeNumber, pending, entitledDays);
    }

    private void deleteAsAdmin(OrangeHrmEndpoints operation, int ownedId) {
        quest.use(RING_OF_API).requestAndValidate(operation, new Ids(ownedId), LeaveApi.status(SC_OK));
    }

    private Map<String, Object> markerRow(LeaveQueries lookup) {
        return soleRow(markerRows(lookup));
    }

    private List<Map<String, Object>> markerRows(LeaveQueries lookup) {
        return LeavePersistence.rows(quest, lookup.withParam("marker", scenario.getFixture().marker()));
    }

    private static Map<String, Object> soleRow(List<Map<String, Object>> rows) {
        Assertions.assertTrue(rows.size() <= 1, "A fixture key identifies at most one record");
        return rows.isEmpty() ? Map.of() : rows.get(0);
    }

    private static int confirmedId(int recordedId, Map<String, Object> row, LeaveDbFields idColumn) {
        if (row.isEmpty()) {
            return 0;
        }
        int storedId = LeavePersistence.integer(row, idColumn);
        if (recordedId > 0) {
            Assertions.assertEquals(recordedId, storedId, "Recovered fixture key matches the recorded API identity");
        }
        return storedId;
    }
}
