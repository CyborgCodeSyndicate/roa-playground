package io.cyborgcode.roa.usage.leave;

import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_LEAVE;
import static io.cyborgcode.roa.usage.common.data.constants.LeaveConstants.CANCELLED;
import static io.cyborgcode.roa.usage.common.data.constants.LeaveConstants.LEAVE_BALANCE_EXCEEDED;
import static io.cyborgcode.roa.usage.common.data.constants.LeaveConstants.NO_WORKING_DAYS_SELECTED;

import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.api.annotations.AuthenticateViaApi;
import io.cyborgcode.roa.api.client.RestClient;
import io.cyborgcode.roa.db.annotations.DB;
import io.cyborgcode.roa.framework.annotation.Journey;
import io.cyborgcode.roa.framework.annotation.JourneyData;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.usage.api.authentication.OrangeHrmAuthentication;
import io.cyborgcode.roa.usage.api.authentication.OrangeHrmCredentials;
import io.cyborgcode.roa.usage.common.data.cleaner.DataCleaner;
import io.cyborgcode.roa.usage.common.data.creator.DataCreator;
import io.cyborgcode.roa.usage.common.preconditions.Preconditions;
import io.qameta.allure.Description;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.springframework.test.context.bean.override.convention.TestBean;

@API
@DB
// Keep this staging suite's fixture provisioning serial on the shared environment.
@Execution(ExecutionMode.SAME_THREAD)
class FullDayLeaveTest extends BaseQuest {
    @TestBean(name = "restClient", enforceOverride = true,
            methodName = "io.cyborgcode.roa.usage.api.authentication.OrangeHrmApiReporting#withoutPayloads")
    private RestClient restClient;

    @Test
    @Description("SCRUM-1 AC-1, MAN-02: A Friday-to-Monday full-day request reserves two working days while preserving the grant.")
    @AuthenticateViaApi(credentials = OrangeHrmCredentials.class, type = OrangeHrmAuthentication.class)
    @Journey(value = Preconditions.Data.ENTITLED_EMPLOYEE,
            journeyData = @JourneyData(DataCreator.Data.FIVE_DAY_LEAVE_FIXTURE))
    @Ripper(targets = DataCleaner.Data.REMOVE_LEAVE_FIXTURES)
    void fullDayLeave_submitFridayThroughMonday_reservesTwoWorkingDays(Quest quest) {
        quest.use(RING_OF_LEAVE)
                .submitFridayThroughMonday()
                .verifyPendingReservation()
                .complete();
    }

    @Test
    @Description("SCRUM-1 AC-2: Overlapping leave is rejected and the original pending request remains unchanged.")
    @AuthenticateViaApi(credentials = OrangeHrmCredentials.class, type = OrangeHrmAuthentication.class)
    @Journey(value = Preconditions.Data.EMPLOYEE_WITH_PENDING_LEAVE,
            journeyData = @JourneyData(DataCreator.Data.FIVE_DAY_LEAVE_FIXTURE))
    @Ripper(targets = DataCleaner.Data.REMOVE_LEAVE_FIXTURES)
    void fullDayLeave_submitOverlap_preservesPendingRequest(Quest quest) {
        quest.use(RING_OF_LEAVE)
                .rejectOverlap()
                .verifyRejectionPreservedState()
                .complete();
    }

    @Test
    @Description("SCRUM-1 AC-3: A two-workday request with one day available is rejected without recording leave.")
    @AuthenticateViaApi(credentials = OrangeHrmCredentials.class, type = OrangeHrmAuthentication.class)
    @Journey(value = Preconditions.Data.ENTITLED_EMPLOYEE,
            journeyData = @JourneyData(DataCreator.Data.ONE_DAY_LEAVE_FIXTURE))
    @Ripper(targets = DataCleaner.Data.REMOVE_LEAVE_FIXTURES)
    void fullDayLeave_submitAboveBalance_recordsNoLeave(Quest quest) {
        quest.use(RING_OF_LEAVE)
                .rejectSelectedRange(LEAVE_BALANCE_EXCEEDED)
                .verifyRejectionPreservedState()
                .complete();
    }

    @Test
    @Description("S-01, MAN-01: A full-day range with no working days is rejected without recording leave or changing the balance.")
    @AuthenticateViaApi(credentials = OrangeHrmCredentials.class, type = OrangeHrmAuthentication.class)
    @Journey(value = Preconditions.Data.ENTITLED_EMPLOYEE_WITH_NON_WORKING_RANGE,
            journeyData = @JourneyData(DataCreator.Data.FIVE_DAY_LEAVE_FIXTURE))
    @Ripper(targets = DataCleaner.Data.REMOVE_LEAVE_FIXTURES)
    void fullDayLeave_submitWithNoWorkingDays_recordsNoLeave(Quest quest) {
        quest.use(RING_OF_LEAVE)
                .rejectSelectedRange(NO_WORKING_DAYS_SELECTED)
                .verifyRejectionPreservedState()
                .complete();
    }

    @Test
    @Description("MAN-03: A full-day request for the exact available balance reserves one day and leaves zero days available.")
    @AuthenticateViaApi(credentials = OrangeHrmCredentials.class, type = OrangeHrmAuthentication.class)
    @Journey(value = Preconditions.Data.ENTITLED_EMPLOYEE_WITH_WORKING_DAY,
            journeyData = @JourneyData(DataCreator.Data.ONE_DAY_LEAVE_FIXTURE))
    @Ripper(targets = DataCleaner.Data.REMOVE_LEAVE_FIXTURES)
    void fullDayLeave_submitExactAvailableBalance_reservesLastDay(Quest quest) {
        quest.use(RING_OF_LEAVE)
                .submitFullDayRequest()
                .verifyPendingReservation()
                .complete();
    }

    @Test
    @Description("S-01: Cancelling an owned pending full-day request restores one day and preserves the cancelled request.")
    @AuthenticateViaApi(credentials = OrangeHrmCredentials.class, type = OrangeHrmAuthentication.class)
    @Journey(value = Preconditions.Data.EMPLOYEE_WITH_ONE_PENDING_DAY,
            journeyData = @JourneyData(DataCreator.Data.FIVE_DAY_LEAVE_FIXTURE))
    @Ripper(targets = DataCleaner.Data.REMOVE_LEAVE_FIXTURES)
    void fullDayLeave_employeeCancelsPendingRequest_restoresOneDay(Quest quest) {
        var leave = quest.use(RING_OF_LEAVE);
        leave.cancelRequest(leave.scenario().getRequestId())
                .verifyReleasedReservation(CANCELLED)
                .complete();
    }
}
