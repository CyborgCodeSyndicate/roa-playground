package io.cyborgcode.roa.usage.common.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.Set;

record LeaveCalendar(LocalDate periodStart, LocalDate periodEnd, LocalDate friday, LocalDate monday) {
    private static final int DAYS_TO_MONDAY = 3;

    static LeaveCalendar nextWorkingWeekend(LocalDate today, LocalDate start, LocalDate end, Set<LocalDate> holidays) {
        LocalDate earliest = start.isAfter(today) ? start : today.plusDays(1);
        LocalDate friday = earliest.with(TemporalAdjusters.nextOrSame(DayOfWeek.FRIDAY));
        while (!friday.plusDays(DAYS_TO_MONDAY).isAfter(end)) {
            LocalDate monday = friday.plusDays(DAYS_TO_MONDAY);
            if (!holidays.contains(friday) && !holidays.contains(monday)) {
                return new LeaveCalendar(start, end, friday, monday);
            }
            friday = friday.plusWeeks(1);
        }
        throw new IllegalStateException("Current leave period has no future working Friday-to-Monday range");
    }
}
