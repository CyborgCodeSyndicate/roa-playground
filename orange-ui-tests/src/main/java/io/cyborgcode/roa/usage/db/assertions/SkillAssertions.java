package io.cyborgcode.roa.usage.db.assertions;

import io.cyborgcode.roa.usage.db.extractors.SkillPaths;
import io.cyborgcode.roa.validator.core.Assertion;

import static io.cyborgcode.roa.db.validator.DbAssertionTarget.NUMBER_ROWS;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.QUERY_RESULT;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;

/**
 * Hard persistence invariants shared by setup, scenarios and cleanup.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public final class SkillAssertions {
   private SkillAssertions() {
   }

   /** Creates a row-count assertion. */
   public static Assertion rows(int count) {
      return Assertion.builder().target(NUMBER_ROWS).key("numRows").type(IS).expected(count).build();
   }

   /** Creates an assertion against the selected database result path. */
   public static Assertion value(SkillPaths field, Object value) {
      return Assertion.builder().target(QUERY_RESULT).key(field.path()).type(IS).expected(value).build();
   }
}
