package io.cyborgcode.roa.usage.common.service;

import static io.cyborgcode.roa.api.storage.StorageKeysApi.API;
import static io.cyborgcode.roa.usage.api.OrangeHrmEndpoints.POST_LEAVE_REQUEST;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.ERROR_MESSAGE;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.ID;
import static io.cyborgcode.roa.usage.api.OrangeHrmFields.LEAVE_TYPE;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_API;
import static io.cyborgcode.roa.usage.common.data.LeaveCalendar.WORKING_DAYS;
import static org.apache.http.HttpStatus.SC_BAD_REQUEST;
import static org.apache.http.HttpStatus.SC_OK;

import io.cyborgcode.roa.framework.annotation.Ring;
import io.cyborgcode.roa.framework.chain.FluentService;
import io.cyborgcode.roa.usage.api.LeaveApi;
import io.cyborgcode.roa.usage.api.dto.LeaveApiRequests.LeaveRequest;
import io.cyborgcode.roa.usage.common.assertions.LeaveAssertions;
import io.cyborgcode.roa.usage.common.data.LeaveCalendar;
import io.cyborgcode.roa.usage.common.data.LeaveScenario;
import io.cyborgcode.roa.usage.db.LeavePersistence;
import io.restassured.response.Response;
import java.time.LocalDate;
import lombok.extern.log4j.Log4j2;

/** Composes API and database checks for full-day leave operations. */
@Ring("Full-day leave")
@Log4j2
public class LeaveService extends FluentService {
    public LeaveService submitFridayThroughMonday() {
        LeaveScenario scenario = LeaveScenario.require(quest);
        LeaveCalendar calendar = scenario.getCalendar();
        quest.use(RING_OF_API).requestAndValidate(scenario.asEmployee(POST_LEAVE_REQUEST),
                LeaveRequest.fullDay(scenario.getLeaveTypeId(), calendar.friday(), calendar.monday()),
                LeaveApi.status(SC_OK), LeaveApi.field(LEAVE_TYPE, scenario.getLeaveTypeId()));
        Response response = quest.getStorage().sub(API).get(POST_LEAVE_REQUEST, Response.class);
        scenario.recordRequest(LeaveApi.positiveId(response, ID));
        return this;
    }

    public LeaveService verifyTwoDaysReserved() {
        LeaveAssertions.verifyTwoDaysReserved(quest, LeaveScenario.require(quest));
        return this;
    }

    public LeaveService rejectOverlap() {
        LeaveScenario scenario = LeaveScenario.require(quest);
        LocalDate friday = scenario.getCalendar().friday();
        rejectRequest(scenario, friday, friday, "Overlapping Leave Request Found");
        return this;
    }

    public LeaveService rejectInsufficientBalance() {
        LeaveScenario scenario = LeaveScenario.require(quest);
        LeaveCalendar calendar = scenario.getCalendar();
        rejectRequest(scenario, calendar.friday(), calendar.monday(), "Leave Balance Exceeded");
        return this;
    }

    public LeaveService verifyRejectionPreservedState() {
        LeaveScenario scenario = LeaveScenario.require(quest);
        int balance = scenario.getFixture().entitledDays();
        if (scenario.getRequestId() == 0) {
            LeaveApi.validateEmptyListing(quest, scenario);
        } else {
            LeaveApi.validatePendingListing(quest, scenario);
            balance -= WORKING_DAYS;
        }
        LeaveApi.validateBalance(quest, scenario, scenario.getLeaveTypeId(), balance);
        LeavePersistence persisted = LeavePersistence.read(quest, scenario.getEmployeeNumber(),
                scenario.getLeaveTypeId(), scenario.getEntitlementId());
        persisted.validateUnchangedFrom(quest, scenario.getBaseline());
        log.info("SCRUM-1 rejection employee={} request={} unchangedBalance={} unchangedDB=true",
                scenario.getEmployeeNumber(), scenario.getRequestId(), balance);
        return this;
    }

    private void rejectRequest(LeaveScenario scenario, LocalDate from, LocalDate to, String expectedMessage) {
        quest.use(RING_OF_API).requestAndValidate(scenario.asEmployee(POST_LEAVE_REQUEST),
                LeaveRequest.fullDay(scenario.getLeaveTypeId(), from, to),
                LeaveApi.status(SC_BAD_REQUEST), LeaveApi.field(ERROR_MESSAGE, expectedMessage));
    }
}
