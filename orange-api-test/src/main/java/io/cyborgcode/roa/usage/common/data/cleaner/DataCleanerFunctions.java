package io.cyborgcode.roa.usage.common.data.cleaner;

import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.DELETE_EMPLOYEES;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.DELETE_ENTITLEMENTS;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.DELETE_LEAVE_TYPES;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.DELETE_SUPERVISORS;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.DELETE_USERS;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_API;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_LEAVE;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_LEAVE_PERSISTENCE;
import static io.cyborgcode.roa.usage.common.data.constants.OrangeHrmApiParameters.EMP_NUMBER;
import static io.cyborgcode.roa.usage.common.data.constants.TeamActor.DIRECT_SUPERVISOR;
import static io.cyborgcode.roa.usage.common.data.constants.TeamActor.OUTSIDE_REPORT;
import static io.cyborgcode.roa.usage.common.data.constants.TeamActor.OUTSIDE_SUPERVISOR;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static org.apache.http.HttpStatus.SC_OK;

import io.cyborgcode.roa.api.core.Endpoint;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.usage.api.OrangeHrmEndpoints;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.Ids;
import io.cyborgcode.roa.usage.common.data.constants.TeamActor;
import io.cyborgcode.roa.usage.common.data.state.LeaveScenario;
import io.cyborgcode.roa.usage.common.data.state.LeaveScenarioStorage;
import io.cyborgcode.roa.usage.common.data.state.OwnedLeaveFixtures;
import io.cyborgcode.roa.usage.common.data.state.OwnedPerson;
import io.cyborgcode.roa.usage.common.data.state.TeamMember;
import io.cyborgcode.roa.usage.common.service.LeavePersistenceService;
import io.cyborgcode.roa.usage.common.service.LeaveService;
import io.cyborgcode.roa.validator.core.Assertion;
import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import lombok.extern.log4j.Log4j2;

@Log4j2
final class DataCleanerFunctions {
    private DataCleanerFunctions() {
    }

    static void removeLeaveFixtures(SuperQuest quest) {
        LeaveScenarioStorage.find(quest).ifPresent(scenario -> remove(quest, scenario));
    }

    private static void remove(SuperQuest quest, LeaveScenario scenario) {
        LeavePersistenceService persistence = quest.use(RING_OF_LEAVE_PERSISTENCE);
        OwnedLeaveFixtures owned = persistence.recoverFixtures(scenario);
        Map<TeamActor, TeamMember> team = scenario.teamMembers();
        String marker = scenario.getFixture().marker();
        if (!owned.requestIds().isEmpty()) {
            cancelAndVerify(quest.use(RING_OF_LEAVE), persistence, owned);
        }
        removeTeam(quest, persistence, team, owned.employee());
        if (!owned.activeEntitlements().isEmpty()) {
            deleteAsAdmin(quest, DELETE_ENTITLEMENTS, new Ids(owned.activeEntitlements()));
            persistence.verifyEntitlementsSoftDeleted(owned);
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
        log.info("Leave cleanup verified employee={} account={} leaveType={} activeEntitlementsRemoved={} requests={} "
                        + "activeLeaveType=0 remainingEmployeeAccountEntitlementRequestDayAllocationRows=0",
                owned.employee(), owned.account(), owned.leaveType(), owned.activeEntitlements(), owned.requestIds());
    }

    private static void cancelAndVerify(LeaveService leave, LeavePersistenceService persistence, OwnedLeaveFixtures owned) {
        List<Integer> eligible = persistence.requestsForCancellation(owned);
        eligible.forEach(leave::cancelRequest);
        persistence.verifyCancellation(owned);
        BigDecimal granted = persistence.grantedDaysBeforeCancellation(owned);
        if (!owned.activeEntitlements().isEmpty()) {
            leave.validateBalance(owned.leaveType(), granted);
        }
        log.info("Leave release verified employee={} cancelledRequests={} restoredBalance={} allocations=0 usedDays=0",
                owned.employee(), eligible, granted);
    }

    private static void removeTeam(SuperQuest quest, LeavePersistenceService persistence,
                                   Map<TeamActor, TeamMember> team, int employee) {
        Map<TeamActor, OwnedPerson> owned = new EnumMap<>(TeamActor.class);
        team.forEach((role, member) -> owned.put(role, persistence.recoverPerson(member)));
        removeReportingLink(quest, persistence, employee, owned.get(DIRECT_SUPERVISOR));
        OwnedPerson otherReport = owned.get(OUTSIDE_REPORT);
        if (otherReport != null) {
            removeReportingLink(quest, persistence, otherReport.employee(), owned.get(OUTSIDE_SUPERVISOR));
        }
        owned.forEach((role, person) -> {
            String marker = team.get(role).getMarker();
            if (person.accountActive()) {
                deleteAsAdmin(quest, DELETE_USERS, person.account());
                persistence.verifyAccountSoftDeleted(marker, person.account());
            }
            if (person.employee() > 0) {
                deleteAsAdmin(quest, DELETE_EMPLOYEES, person.employee());
            }
            persistence.verifyPersonRemoved(marker, person.employee());
            log.info("SCRUM-4 team cleanup verified employee={} account={}", person.employee(), person.account());
        });
    }

    private static void removeReportingLink(SuperQuest quest, LeavePersistenceService persistence,
                                            int subordinate, OwnedPerson supervisor) {
        if (subordinate > 0 && supervisor != null && supervisor.employee() > 0
                && persistence.hasReportingLink(subordinate, supervisor.employee())) {
            deleteAsAdmin(quest, DELETE_SUPERVISORS.withPathParam(EMP_NUMBER, subordinate), supervisor.employee());
        }
    }

    private static void deleteAsAdmin(SuperQuest quest, Endpoint<OrangeHrmEndpoints> operation, int ownedId) {
        deleteAsAdmin(quest, operation, new Ids(ownedId));
    }

    private static void deleteAsAdmin(SuperQuest quest, Endpoint<OrangeHrmEndpoints> operation, Ids ownedIds) {
        quest.use(RING_OF_API).requestAndValidate(operation, ownedIds,
                Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build());
    }
}
