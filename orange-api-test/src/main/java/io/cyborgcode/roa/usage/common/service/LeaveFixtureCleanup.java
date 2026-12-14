package io.cyborgcode.roa.usage.common.service;

import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.DELETE_EMPLOYEES;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.DELETE_ENTITLEMENTS;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.DELETE_LEAVE_TYPES;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.DELETE_USERS;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.GET_LEAVE_BALANCE;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.LEAVE_REQUEST_ID;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.LEAVE_TYPE_ID;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.PUT_MY_LEAVE_REQUEST;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.AVAILABLE_BALANCE;
import static io.cyborgcode.roa.usage.common.service.LeavePersistence.CANCELLED;
import static io.cyborgcode.roa.usage.common.service.LeavePersistence.PENDING_APPROVAL;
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
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.Ids;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.LeaveAction;
import io.cyborgcode.roa.usage.common.data.creator.LeaveFixture;
import io.cyborgcode.roa.usage.db.LeaveDbFields;
import io.cyborgcode.roa.usage.db.queries.LeaveQueries;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.extern.log4j.Log4j2;
import org.junit.jupiter.api.Assertions;

@Log4j2
record LeaveFixtureCleanup(SuperQuest quest, LeaveFixture fixture, LeaveApi administrator, LeaveApi employee) {
    void remove(int employeeNumber, int userId, int leaveTypeId, int entitlementId) {
        Map<String, Object> employeeRow = markerRow(EMPLOYEE_BY_MARKER);
        Map<String, Object> accountRow = markerRow(ACCOUNT_BY_MARKER);
        Map<String, Object> typeRow = markerRow(LEAVE_TYPE_BY_MARKER);
        int ownedEmployee = confirmedId(employeeNumber, employeeRow, EMPLOYEE);
        int ownedUser = confirmedId(userId, accountRow, ID);
        int ownedType = confirmedId(leaveTypeId, typeRow, ID);
        LeavePersistence before = LeavePersistence.read(quest, ownedEmployee, ownedType, entitlementId);
        int ownedEntitlement = confirmedId(entitlementId, soleRow(before.entitlements()), ID);
        List<Integer> requestIds = before.requests().stream().map(row -> LeavePersistence.integer(row, ID)).toList();
        if (!requestIds.isEmpty()) {
            cancelAndVerify(ownedEmployee, ownedType, ownedEntitlement, before);
        }
        if (ownedEntitlement > 0 && LeavePersistence.integer(before.entitlements().get(0), DELETED) == 0) {
            administrator.send(DELETE_ENTITLEMENTS, new Ids(ownedEntitlement), LeaveApi.status(SC_OK));
            List<Map<String, Object>> remaining =
                    LeavePersistence.read(quest, ownedEmployee, ownedType, ownedEntitlement).entitlements();
            LeavePersistence.requireRows(quest, remaining, 1);
            LeavePersistence.validateFields(quest, soleRow(remaining), LeavePersistence.value(DELETED, 1));
        }
        if (ownedUser > 0) {
            LeavePersistence.validateFields(quest, accountRow, LeavePersistence.value(EMPLOYEE, ownedEmployee));
            if (LeavePersistence.integer(accountRow, DELETED) == 0) {
                administrator.send(DELETE_USERS, new Ids(ownedUser), LeaveApi.status(SC_OK));
                LeavePersistence.validateFields(quest, markerRow(ACCOUNT_BY_MARKER), LeavePersistence.value(DELETED, 1));
            }
        }
        if (ownedType > 0 && LeavePersistence.integer(typeRow, DELETED) == 0) {
            administrator.send(DELETE_LEAVE_TYPES, new Ids(ownedType), LeaveApi.status(SC_OK));
        }
        if (ownedEmployee > 0) {
            administrator.send(DELETE_EMPLOYEES, new Ids(ownedEmployee), LeaveApi.status(SC_OK));
        }

        LeavePersistence.requireRows(quest, markerRows(EMPLOYEE_BY_MARKER), 0);
        LeavePersistence.requireRows(quest, markerRows(ACCOUNT_BY_MARKER), 0);
        if (ownedType > 0) {
            LeavePersistence.validateFields(quest, markerRow(LEAVE_TYPE_BY_MARKER), LeavePersistence.value(DELETED, 1));
        }
        LeavePersistence after = LeavePersistence.read(quest, ownedEmployee, ownedType, ownedEntitlement);
        after.validateNoRequests();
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
            employee.send(PUT_MY_LEAVE_REQUEST.withPathParam(LEAVE_REQUEST_ID, request),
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
        cancelled.entitlements().forEach(row -> LeavePersistence.assertDays(0, row.get(USED_DAYS.column()), "Cancellation releases stored days"));
        if (entitlement > 0) {
            validateBalance(employee, leaveType, fixture.entitledDays());
        }
        log.info("SCRUM-1 cancellation employee={} requests={} restoredBalance={} allocations=0 usedDays=0",
                employeeNumber, pending, fixture.entitledDays());
    }

    static void validateBalance(LeaveApi employee, int leaveType, int expected) {
        Object balance = employee.get(GET_LEAVE_BALANCE.withPathParam(LEAVE_TYPE_ID, leaveType), SC_OK)
                .jsonPath().get(AVAILABLE_BALANCE.path());
        LeavePersistence.assertDays(expected, balance, "Employee's available leave balance");
    }

    private Map<String, Object> markerRow(LeaveQueries lookup) {
        return soleRow(markerRows(lookup));
    }

    private List<Map<String, Object>> markerRows(LeaveQueries lookup) {
        return LeavePersistence.rows(quest, lookup.withParam("marker", fixture.marker()));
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
