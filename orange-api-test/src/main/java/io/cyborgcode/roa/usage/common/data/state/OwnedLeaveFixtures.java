package io.cyborgcode.roa.usage.common.data.state;

import java.util.List;

/** Recovered identities and deletion state used by leave teardown. */
public record OwnedLeaveFixtures(int employee, int account, int leaveType, int entitlement,
                                 boolean accountActive, boolean leaveTypeActive, List<Integer> activeEntitlements,
                                 List<Integer> requestIds, LeaveSnapshot beforeCancellation) {
}
