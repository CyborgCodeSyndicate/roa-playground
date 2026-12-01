package io.cyborgcode.playground.db;

import static io.cyborgcode.roa.db.validator.DbAssertionTarget.COLUMNS;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.NUMBER_ROWS;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.QUERY_RESULT;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;

import io.cyborgcode.roa.validator.core.Assertion;
import io.cyborgcode.roa.validator.core.AssertionTypes;

public final class DbAssertions {
   private DbAssertions() {}

   public static Assertion rows(int expected) {
      return Assertion.builder()
            .key("numRows")
            .target(NUMBER_ROWS)
            .type(IS)
            .expected(expected)
            .build();
   }

   public static Assertion value(String path, Object expected) {
      return Assertion.builder()
            .key(path)
            .target(QUERY_RESULT)
            .type(IS)
            .expected(expected)
            .soft(true)
            .build();
   }

   public static Assertion updated(int expected) {
      return Assertion.builder()
            .key(
                  io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.UPDATED_ROWS_PATH
                        .getJsonPath())
            .target(QUERY_RESULT)
            .type(IS)
            .expected(expected)
            .build();
   }

   public static Assertion columns(String key, AssertionTypes assertion, Object expected) {
      return Assertion.builder()
            .key(key)
            .target(COLUMNS)
            .type(assertion)
            .expected(expected)
            .soft(true)
            .build();
   }
}
