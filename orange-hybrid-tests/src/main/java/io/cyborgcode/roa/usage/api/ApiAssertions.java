package io.cyborgcode.roa.usage.api;

import static io.cyborgcode.roa.api.validator.RestAssertionTarget.BODY;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;

import io.cyborgcode.roa.usage.api.extractors.ApiResponsesJsonPaths;
import io.cyborgcode.roa.validator.core.Assertion;
import io.cyborgcode.roa.validator.core.AssertionTypes;

public final class ApiAssertions {

    private ApiAssertions() {
    }

    public static Assertion status(int value) {
        return Assertion.builder().target(STATUS).type(IS).expected(value).build();
    }

    public static Assertion body(ApiResponsesJsonPaths field, AssertionTypes type, Object expected) {
        return Assertion.builder()
                .target(BODY)
                .key(field.getJsonPath())
                .type(type)
                .expected(expected)
                .soft(true)
                .build();
    }
}
