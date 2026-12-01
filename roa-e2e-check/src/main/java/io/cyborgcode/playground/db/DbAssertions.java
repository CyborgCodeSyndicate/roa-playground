package io.cyborgcode.playground.db;

import io.cyborgcode.roa.validator.core.Assertion;
import io.cyborgcode.roa.validator.core.AssertionTypes;

import static io.cyborgcode.roa.db.validator.DbAssertionTarget.*;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;

public final class DbAssertions {
    private DbAssertions() {
    }

    public static Assertion rows(int expected) {
        return Assertion.builder().key("numRows").target(NUMBER_ROWS).type(IS).expected(expected).build();
    }

    public static Assertion value(String path, Object expected) {
        return Assertion.builder().key(path).target(QUERY_RESULT).type(IS).expected(expected).soft(true).build();
    }

    public static Assertion updated(int expected) {
        return Assertion.builder().key(SkillQueries.UPDATED_ROWS_PATH).target(QUERY_RESULT)
                .type(IS).expected(expected).build();
    }

    public static Assertion columns(String key, AssertionTypes assertion, Object expected) {
        return Assertion.builder().key(key).target(COLUMNS).type(assertion).expected(expected).soft(true).build();
    }
}
