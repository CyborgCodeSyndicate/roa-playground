package io.cyborgcode.roa.usage.leave;

import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_LEAVE;
import static io.cyborgcode.roa.usage.common.data.constants.LeaveConstants.REJECTED;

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
@Execution(ExecutionMode.SAME_THREAD)
class SupervisorLeaveDecisionTest extends BaseQuest {
    @TestBean(name = "restClient", enforceOverride = true,
            methodName = "io.cyborgcode.roa.usage.api.authentication.OrangeHrmApiReporting#withoutPayloads")
    private RestClient restClient;

    @Test
    @Description("SCRUM-4 AC-1: A direct supervisor schedules the original request with its existing reservation.")
    @AuthenticateViaApi(credentials = OrangeHrmCredentials.class, type = OrangeHrmAuthentication.class)
    @Journey(value = Preconditions.Data.SUPERVISED_EMPLOYEE_WITH_PENDING_LEAVE,
            journeyData = @JourneyData(DataCreator.Data.DIRECT_SUPERVISOR_FIXTURE))
    @Ripper(targets = DataCleaner.Data.REMOVE_LEAVE_FIXTURES)
    void leaveDecision_directSupervisorApproves_retainsOneReservedDay(Quest quest) {
        quest.use(RING_OF_LEAVE)
                .approveAsDirectSupervisor()
                .verifyScheduledWithOriginalReservation()
                .complete();
    }

    @Test
    @Description("SCRUM-4 AC-2: Rejection restores the balance and a later approval leaves the rejected request unchanged.")
    @AuthenticateViaApi(credentials = OrangeHrmCredentials.class, type = OrangeHrmAuthentication.class)
    @Journey(value = Preconditions.Data.SUPERVISED_EMPLOYEE_WITH_PENDING_LEAVE,
            journeyData = @JourneyData(DataCreator.Data.DIRECT_SUPERVISOR_FIXTURE))
    @Ripper(targets = DataCleaner.Data.REMOVE_LEAVE_FIXTURES)
    void leaveDecision_directSupervisorRejects_preventsLaterApproval(Quest quest) {
        quest.use(RING_OF_LEAVE)
                .rejectAsDirectSupervisor()
                .verifyReleasedReservation(REJECTED)
                .approveRejectedAsDirectSupervisor()
                .verifyRejectedUnchanged()
                .complete();
    }

    @Test
    @Description("SCRUM-4 AC-3: An unrelated supervisor is denied and the original pending reservation stays intact.")
    @AuthenticateViaApi(credentials = OrangeHrmCredentials.class, type = OrangeHrmAuthentication.class)
    @Journey(value = Preconditions.Data.SUPERVISED_EMPLOYEE_WITH_PENDING_LEAVE,
            journeyData = @JourneyData(DataCreator.Data.UNRELATED_SUPERVISOR_FIXTURE))
    @Ripper(targets = DataCleaner.Data.REMOVE_LEAVE_FIXTURES)
    void leaveDecision_unrelatedSupervisorAttemptsApproval_preservesPendingReservation(Quest quest) {
        quest.use(RING_OF_LEAVE)
                .approveAsUnrelatedSupervisor()
                .verifyPendingUnchanged()
                .complete();
    }
}
