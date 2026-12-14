package io.cyborgcode.roa.usage.common.assertions;

import static io.cyborgcode.roa.usage.common.data.LeaveCalendar.WORKING_DAYS;

import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.usage.api.LeaveApi;
import io.cyborgcode.roa.usage.common.data.LeaveScenario;
import io.cyborgcode.roa.usage.db.LeavePersistence;
import lombok.extern.log4j.Log4j2;

/** Checks the pending request through the employee's API and the database. */
@Log4j2
public final class LeaveAssertions {
    private LeaveAssertions() {
    }

    /** Returns the verified snapshot that the overlap journey can use as its baseline. */
    public static LeavePersistence verifyTwoDaysReserved(SuperQuest quest, LeaveScenario scenario) {
        int employee = scenario.getEmployeeNumber();
        int leaveType = scenario.getLeaveTypeId();
        int entitlement = scenario.getEntitlementId();
        int grantedDays = scenario.getFixture().entitledDays();
        int remainingBalance = grantedDays - WORKING_DAYS;
        LeaveApi.validateBalance(quest, scenario, leaveType, remainingBalance);
        LeaveApi.validatePendingListing(quest, scenario);
        LeavePersistence persisted = LeavePersistence.read(quest, employee, leaveType, entitlement);
        persisted.validatePendingRequest(quest, scenario.getRequestId(), employee, leaveType, entitlement, scenario.getCalendar());
        persisted.validateEntitlement(quest, entitlement, employee, leaveType, grantedDays, WORKING_DAYS);
        log.info("SCRUM-1 pending employee={} request={} allocatedDays={} remainingBalance={}",
                employee, scenario.getRequestId(), WORKING_DAYS, remainingBalance);
        return persisted;
    }
}
