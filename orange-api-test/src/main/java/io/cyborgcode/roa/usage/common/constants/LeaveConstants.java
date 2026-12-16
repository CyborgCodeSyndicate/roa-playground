package io.cyborgcode.roa.usage.common.constants;

/** Values shared by the leave API and persistence checks. */
public final class LeaveConstants {
    public static final String OVERLAPPING_LEAVE_REQUEST = "Overlapping Leave Request Found";
    public static final String LEAVE_BALANCE_EXCEEDED = "Leave Balance Exceeded";
    public static final String NO_WORKING_DAYS_SELECTED = "Failed to Submit: No Working Days Selected";
    public static final String LEAVE_ACTION_NOT_ALLOWED = "Performed action not allowed";

    public static final int DAYS_PER_FULL_WORKDAY = 1;
    public static final int ACTIVE_FLAG = 0;
    public static final int SOFT_DELETED_FLAG = 1;
    public static final int PENDING_APPROVAL = 1;
    public static final int CANCELLED = 0;
    public static final int REJECTED = -1;
    public static final int SCHEDULED = 2;
    public static final int DIRECT_REPORTING = 1;

    private LeaveConstants() {
    }
}
