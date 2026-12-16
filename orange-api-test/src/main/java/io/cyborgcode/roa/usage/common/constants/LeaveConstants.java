package io.cyborgcode.roa.usage.common.constants;

/** Values shared by the leave API and persistence checks. */
public final class LeaveConstants {
    public static final int WORKING_DAYS = 2;
    public static final int PENDING_APPROVAL = 1;
    public static final int CANCELLED = 0;
    public static final int REJECTED = -1;
    public static final int SCHEDULED = 2;
    public static final int DIRECT_REPORTING = 1;

    private LeaveConstants() {
    }
}
