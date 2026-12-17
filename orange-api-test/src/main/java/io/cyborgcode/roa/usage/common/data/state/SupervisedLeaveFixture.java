package io.cyborgcode.roa.usage.common.data.state;

/** Fixture inputs for an employee with an owned reporting relationship. */
public record SupervisedLeaveFixture(LeaveFixture employee, boolean includeUnrelatedSupervisor) {
}
