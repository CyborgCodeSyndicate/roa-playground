package io.cyborgcode.playground.api;

import static io.cyborgcode.playground.api.SkillAssertionTypes.MATCHES_CREATED_NAME;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.BODY;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.HEADER;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;

import io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths;
import io.cyborgcode.roa.validator.core.Assertion;
import io.cyborgcode.roa.validator.core.AssertionType;
import io.cyborgcode.roa.validator.core.AssertionTypes;
import io.cyborgcode.roa.validator.registry.AssertionRegistry;

public final class ApiAssertions {
   static {
      AssertionRegistry.registerCustomAssertion(
            MATCHES_CREATED_NAME, (actual, expected) -> actual.equals(expected));
   }

   private ApiAssertions() {}

   public static Assertion status(int value) {
      return Assertion.builder().target(STATUS).type(IS).expected(value).build();
   }

   public static Assertion body(ApiResponsesJsonPaths field, AssertionType<?> type, Object expected) {
      return Assertion.builder()
            .target(BODY)
            .key(field.getJsonPath())
            .type(type)
            .expected(expected)
            .soft(true)
            .build();
   }

   public static Assertion header(String field, AssertionTypes type, Object expected) {
      return Assertion.builder()
            .target(HEADER)
            .key(field)
            .type(type)
            .expected(expected)
            .soft(true)
            .build();
   }
}
