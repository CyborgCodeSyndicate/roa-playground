package io.cyborgcode.roa.usage.leave;

import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_LEAVE;
import static io.cyborgcode.roa.usage.common.data.constants.LeaveConstants.CANCELLED;

import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.api.annotations.AuthenticateViaApi;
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

@API
@DB
@Execution(ExecutionMode.SAME_THREAD)
class ApprovedLeaveCancellationTest extends BaseQuest {
    @Test
    @Description("S-01: The owner cancels an approved future full day and recovers the reserved day.")
    @AuthenticateViaApi(credentials = OrangeHrmCredentials.class, type = OrangeHrmAuthentication.class)
    @Journey(value = Preconditions.Data.EMPLOYEE_WITH_APPROVED_DAY,
            journeyData = @JourneyData(DataCreator.Data.ONE_DAY_LEAVE_FIXTURE))
    @Ripper(targets = DataCleaner.Data.REMOVE_LEAVE_FIXTURES)
    void approvedLeave_ownerCancels_restoresOneDay(Quest quest) {
        quest.use(RING_OF_LEAVE)
                .cancelApprovedRequest()
                .verifyReleasedReservation(CANCELLED)
                .complete();
    }

    @Test
    @Description("S-02: An unrelated employee is denied and the approved reservation stays intact.")
    @AuthenticateViaApi(credentials = OrangeHrmCredentials.class, type = OrangeHrmAuthentication.class)
    @Journey(value = Preconditions.Data.EMPLOYEE_WITH_APPROVED_DAY,
            journeyData = @JourneyData(DataCreator.Data.ONE_DAY_LEAVE_FIXTURE), order = 1)
    @Journey(value = Preconditions.Data.UNRELATED_EMPLOYEE, order = 2)
    @Ripper(targets = DataCleaner.Data.REMOVE_LEAVE_FIXTURES)
    void approvedLeave_unrelatedEmployeeAttemptsCancellation_preservesReservation(Quest quest) {
        quest.use(RING_OF_LEAVE)
                .attemptCancellationAsUnrelatedEmployee()
                .verifyScheduledUnchanged()
                .complete();
    }

    @Test
    @Description("S-03: Cancelling one of two approved requests releases only the selected allocation.")
    @AuthenticateViaApi(credentials = OrangeHrmCredentials.class, type = OrangeHrmAuthentication.class)
    @Journey(value = Preconditions.Data.EMPLOYEE_WITH_TWO_APPROVED_DAYS,
            journeyData = @JourneyData(DataCreator.Data.FIVE_DAY_LEAVE_FIXTURE))
    @Ripper(targets = DataCleaner.Data.REMOVE_LEAVE_FIXTURES)
    void approvedLeave_ownerCancelsOneOfTwo_preservesOtherReservation(Quest quest) {
        quest.use(RING_OF_LEAVE)
                .cancelApprovedRequest()
                .verifyOnlySelectedReservationReleased()
                .complete();
    }

    @Test
    @Description("S-04: Repeating cancellation preserves the restored balance and stored entitlement usage.")
    @AuthenticateViaApi(credentials = OrangeHrmCredentials.class, type = OrangeHrmAuthentication.class)
    @Journey(value = Preconditions.Data.EMPLOYEE_WITH_APPROVED_DAY,
            journeyData = @JourneyData(DataCreator.Data.ONE_DAY_LEAVE_FIXTURE))
    @Ripper(targets = DataCleaner.Data.REMOVE_LEAVE_FIXTURES)
    void cancelledLeave_ownerRepeatsCancellation_preservesRestoredBalance(Quest quest) {
        quest.use(RING_OF_LEAVE)
                .cancelApprovedRequest()
                .verifyReleasedReservation(CANCELLED)
                .repeatCancellation()
                .verifyCancelledUnchanged()
                .complete();
    }
}
