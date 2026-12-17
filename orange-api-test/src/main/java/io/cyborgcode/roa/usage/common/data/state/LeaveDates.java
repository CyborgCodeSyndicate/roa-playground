package io.cyborgcode.roa.usage.common.data.state;

import java.time.LocalDate;
import java.util.List;

/** Effective leave period, selected request bounds and their working dates. */
public record LeaveDates(LocalDate periodStart, LocalDate periodEnd, LocalDate from, LocalDate to,
                         List<LocalDate> workingDates) {
    public LeaveDates {
        workingDates = List.copyOf(workingDates);
    }
}
