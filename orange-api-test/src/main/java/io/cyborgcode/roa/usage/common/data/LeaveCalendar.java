package io.cyborgcode.roa.usage.common.data;

import java.time.LocalDate;

/** Dates selected from the effective staging leave calendar for one scenario. */
public record LeaveCalendar(LocalDate periodStart, LocalDate periodEnd, LocalDate friday, LocalDate monday) {
    public static final int WORKING_DAYS = 2;
}
