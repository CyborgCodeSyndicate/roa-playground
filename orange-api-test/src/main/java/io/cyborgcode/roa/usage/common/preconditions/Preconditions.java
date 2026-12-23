package io.cyborgcode.roa.usage.common.preconditions;

import io.cyborgcode.roa.framework.parameters.PreQuestJourney;
import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.usage.common.data.state.LeaveFixture;
import io.cyborgcode.roa.usage.common.data.state.SupervisedLeaveFixture;
import java.util.function.BiConsumer;

/** Registers the owned leave preconditions used by test methods. */
public enum Preconditions implements PreQuestJourney<Preconditions> {

    ENTITLED_EMPLOYEE((quest, arguments) ->
            PreconditionFunctions.prepareEntitledEmployee(quest, (LeaveFixture) arguments[0])),
    ENTITLED_EMPLOYEE_WITH_WORKING_DAY((quest, arguments) ->
            PreconditionFunctions.prepareEntitledEmployeeForWorkingDay(quest, (LeaveFixture) arguments[0])),
    ENTITLED_EMPLOYEE_WITH_NON_WORKING_RANGE((quest, arguments) ->
            PreconditionFunctions.prepareEntitledEmployeeForNonWorkingRange(quest, (LeaveFixture) arguments[0])),
    EMPLOYEE_WITH_PENDING_LEAVE((quest, arguments) ->
            PreconditionFunctions.prepareEmployeeWithPendingLeave(quest, (LeaveFixture) arguments[0])),
    EMPLOYEE_WITH_CURRENT_ENTITLEMENT((quest, arguments) ->
            PreconditionFunctions.prepareEmployeeWithCurrentEntitlement(quest, (LeaveFixture) arguments[0])),
    EMPLOYEE_WITH_ONE_PENDING_DAY((quest, arguments) ->
            PreconditionFunctions.prepareEmployeeWithOnePendingDay(quest, (LeaveFixture) arguments[0])),
    EMPLOYEE_WITH_APPROVED_DAY((quest, arguments) ->
            PreconditionFunctions.prepareEmployeeWithApprovedDay(quest, (LeaveFixture) arguments[0])),
    EMPLOYEE_WITH_TWO_APPROVED_DAYS((quest, arguments) ->
            PreconditionFunctions.prepareEmployeeWithTwoApprovedDays(quest, (LeaveFixture) arguments[0])),
    UNRELATED_EMPLOYEE((quest, arguments) -> PreconditionFunctions.prepareUnrelatedEmployee(quest)),
    SUPERVISED_EMPLOYEE_WITH_PENDING_LEAVE((quest, arguments) ->
            PreconditionFunctions.prepareSupervisedEmployeeWithPendingLeave(quest, (SupervisedLeaveFixture) arguments[0]));

    /** Provides constant names for journey annotations. */
    public static final class Data {
        public static final String ENTITLED_EMPLOYEE = "ENTITLED_EMPLOYEE";
        public static final String ENTITLED_EMPLOYEE_WITH_WORKING_DAY = "ENTITLED_EMPLOYEE_WITH_WORKING_DAY";
        public static final String ENTITLED_EMPLOYEE_WITH_NON_WORKING_RANGE = "ENTITLED_EMPLOYEE_WITH_NON_WORKING_RANGE";
        public static final String EMPLOYEE_WITH_PENDING_LEAVE = "EMPLOYEE_WITH_PENDING_LEAVE";
        public static final String EMPLOYEE_WITH_CURRENT_ENTITLEMENT = "EMPLOYEE_WITH_CURRENT_ENTITLEMENT";
        public static final String EMPLOYEE_WITH_ONE_PENDING_DAY = "EMPLOYEE_WITH_ONE_PENDING_DAY";
        public static final String EMPLOYEE_WITH_APPROVED_DAY = "EMPLOYEE_WITH_APPROVED_DAY";
        public static final String EMPLOYEE_WITH_TWO_APPROVED_DAYS = "EMPLOYEE_WITH_TWO_APPROVED_DAYS";
        public static final String UNRELATED_EMPLOYEE = "UNRELATED_EMPLOYEE";
        public static final String SUPERVISED_EMPLOYEE_WITH_PENDING_LEAVE = "SUPERVISED_EMPLOYEE_WITH_PENDING_LEAVE";

        private Data() {
        }
    }

    private final BiConsumer<SuperQuest, Object[]> function;

    Preconditions(BiConsumer<SuperQuest, Object[]> function) {
        this.function = function;
    }

    @Override
    public BiConsumer<SuperQuest, Object[]> journey() {
        return function;
    }

    @Override
    public Preconditions enumImpl() {
        return this;
    }
}
