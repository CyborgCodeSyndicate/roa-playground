package io.cyborgcode.roa.usage.common.assertions;

import java.math.BigDecimal;
import org.junit.jupiter.api.Assertions;

/** Compares leave-day counts from the API and database without scale differences. */
public final class LeaveDays {
    private LeaveDays() {
    }

    public static void assertDays(int expected, Object actual, String description) {
        Assertions.assertEquals(0, new BigDecimal(actual.toString()).compareTo(BigDecimal.valueOf(expected)),
                () -> description + " expected " + expected + " but was " + actual);
    }
}
