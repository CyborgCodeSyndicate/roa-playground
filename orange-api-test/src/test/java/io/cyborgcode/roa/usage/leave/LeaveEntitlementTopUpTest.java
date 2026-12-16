package io.cyborgcode.roa.usage.leave;

import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_LEAVE;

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
class LeaveEntitlementTopUpTest extends BaseQuest {
    private static final int TOP_UP_DAYS = 2;
    private static final int NEGATIVE_TOP_UP_DAYS = -2;
    private static final int NO_RESERVED_DAYS = 0;
    private static final int ONE_RESERVED_DAY = 1;

    @TestBean(name = "restClient", enforceOverride = true,
            methodName = "io.cyborgcode.roa.usage.api.authentication.OrangeHrmApiReporting#withoutPayloads")
    private RestClient restClient;

    @Test
    @Description("SCRUM-5 AC-1: A two-day top-up raises the five-day entitlement to seven with no leave reserved.")
    @AuthenticateViaApi(credentials = OrangeHrmCredentials.class, type = OrangeHrmAuthentication.class)
    @Journey(value = Preconditions.Data.EMPLOYEE_WITH_CURRENT_ENTITLEMENT,
            journeyData = @JourneyData(DataCreator.Data.FIVE_DAY_LEAVE_FIXTURE))
    @Ripper(targets = DataCleaner.Data.REMOVE_LEAVE_FIXTURES)
    void entitlement_addTwoDays_increasesGrantedAndAvailableDays(Quest quest) {
        quest.use(RING_OF_LEAVE)
                .addEntitlementDays(TOP_UP_DAYS)
                .verifyEntitlementTopUp(TOP_UP_DAYS, NO_RESERVED_DAYS)
                .complete();
    }

    @Test
    @Description("SCRUM-5 AC-2: A two-day top-up preserves the pending request and its one-day reservation.")
    @AuthenticateViaApi(credentials = OrangeHrmCredentials.class, type = OrangeHrmAuthentication.class)
    @Journey(value = Preconditions.Data.EMPLOYEE_WITH_ONE_PENDING_DAY,
            journeyData = @JourneyData(DataCreator.Data.FIVE_DAY_LEAVE_FIXTURE))
    @Ripper(targets = DataCleaner.Data.REMOVE_LEAVE_FIXTURES)
    void entitlement_addTwoDays_preservesPendingReservation(Quest quest) {
        quest.use(RING_OF_LEAVE)
                .addEntitlementDays(TOP_UP_DAYS)
                .verifyEntitlementTopUp(TOP_UP_DAYS, ONE_RESERVED_DAY)
                .complete();
    }

    @Test
    @Description("SCRUM-5 AC-3: A negative top-up identifies entitlement as invalid and preserves the original grant.")
    @AuthenticateViaApi(credentials = OrangeHrmCredentials.class, type = OrangeHrmAuthentication.class)
    @Journey(value = Preconditions.Data.EMPLOYEE_WITH_CURRENT_ENTITLEMENT,
            journeyData = @JourneyData(DataCreator.Data.FIVE_DAY_LEAVE_FIXTURE))
    @Ripper(targets = DataCleaner.Data.REMOVE_LEAVE_FIXTURES)
    void entitlement_submitNegativeDays_preservesOriginalGrant(Quest quest) {
        quest.use(RING_OF_LEAVE)
                .rejectEntitlementAdjustment(NEGATIVE_TOP_UP_DAYS)
                .verifyRejectionPreservedState()
                .complete();
    }
}
