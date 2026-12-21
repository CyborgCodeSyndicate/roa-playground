package io.cyborgcode.roa.usage.common.data.constants;

import lombok.experimental.UtilityClass;

/**
 * Failure messages of the custom assertions in tests.
 *
 * <p>Assertions built with {@code Assertion.builder()} describe themselves; these messages are for
 * the {@code validate(...)} lambdas, so a failure says what was expected in business terms.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@UtilityClass
public class AssertionMessages {

   public static final String JOB_TITLE_DELETE_ACCEPTED = "Deleting the job title should answer 200";

}
