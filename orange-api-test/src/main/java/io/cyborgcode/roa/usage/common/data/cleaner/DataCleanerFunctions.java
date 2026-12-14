package io.cyborgcode.roa.usage.common.data.cleaner;

import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.DELETE_EMPLOYEES;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.DELETE_ENTITLEMENTS;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.DELETE_LEAVE_TYPES;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.DELETE_USERS;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_API;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_LEAVE;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_LEAVE_PERSISTENCE;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static org.apache.http.HttpStatus.SC_OK;

import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.usage.api.OrangeHrmEndpoints;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.Ids;
import io.cyborgcode.roa.usage.common.service.LeavePersistenceService;
import io.cyborgcode.roa.usage.common.service.LeavePersistenceService.OwnedFixtures;
import io.cyborgcode.roa.usage.common.service.LeaveService;
import io.cyborgcode.roa.usage.common.service.LeaveService.Scenario;
import io.cyborgcode.roa.validator.core.Assertion;
import java.util.List;
import lombok.extern.log4j.Log4j2;

@Log4j2
final class DataCleanerFunctions {
    private DataCleanerFunctions() {
    }

    static void removeLeaveFixtures(SuperQuest quest) {
        LeaveService leave = quest.use(RING_OF_LEAVE);
        leave.findScenario().ifPresent(scenario -> remove(quest, leave, scenario));
    }

    private static void remove(SuperQuest quest, LeaveService leave, Scenario scenario) {
        LeavePersistenceService persistence = quest.use(RING_OF_LEAVE_PERSISTENCE);
        OwnedFixtures owned = persistence.recoverFixtures(scenario);
        String marker = scenario.getFixture().marker();
        if (!owned.requestIds().isEmpty()) {
            cancelAndVerify(leave, persistence, owned, scenario.getFixture().entitledDays());
        }
        if (owned.entitlementActive()) {
            deleteAsAdmin(quest, DELETE_ENTITLEMENTS, owned.entitlement());
            persistence.verifyEntitlementSoftDeleted(owned);
        }
        if (owned.accountActive()) {
            deleteAsAdmin(quest, DELETE_USERS, owned.account());
            persistence.verifyAccountSoftDeleted(marker, owned.account());
        }
        if (owned.leaveTypeActive()) {
            deleteAsAdmin(quest, DELETE_LEAVE_TYPES, owned.leaveType());
        }
        if (owned.employee() > 0) {
            deleteAsAdmin(quest, DELETE_EMPLOYEES, owned.employee());
        }
        persistence.verifyCleanup(marker, owned);
        log.info("SCRUM-1 cleanup verified employee={} account={} leaveType={} entitlement={} requests={} "
                        + "activeLeaveType=0 remainingEmployeeAccountEntitlementRequestDayAllocationRows=0",
                owned.employee(), owned.account(), owned.leaveType(), owned.entitlement(), owned.requestIds());
    }

    private static void cancelAndVerify(LeaveService leave, LeavePersistenceService persistence, OwnedFixtures owned,
                                        int entitledDays) {
        List<Integer> pending = persistence.pendingRequestsForCancellation(owned);
        pending.forEach(leave::cancelRequest);
        persistence.verifyCancellation(owned);
        if (owned.entitlement() > 0) {
            leave.validateBalance(owned.leaveType(), entitledDays);
        }
        log.info("SCRUM-1 cancellation employee={} requests={} restoredBalance={} allocations=0 usedDays=0",
                owned.employee(), pending, entitledDays);
    }

    private static void deleteAsAdmin(SuperQuest quest, OrangeHrmEndpoints operation, int ownedId) {
        quest.use(RING_OF_API).requestAndValidate(operation, new Ids(ownedId),
                Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build());
    }
}
