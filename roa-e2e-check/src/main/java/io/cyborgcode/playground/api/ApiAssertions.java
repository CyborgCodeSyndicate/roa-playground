package io.cyborgcode.playground.api;

import io.cyborgcode.roa.validator.core.Assertion;
import io.cyborgcode.roa.validator.core.AssertionTypes;

import static io.cyborgcode.roa.api.validator.RestAssertionTarget.BODY;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.HEADER;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;

public final class ApiAssertions {
    private ApiAssertions() {
    }

    public static Assertion status(int value) {
        return Assertion.builder().target(STATUS).type(IS).expected(value).build();
    }

    public static Assertion body(ResponsePaths field, AssertionTypes type, Object expected) {
        return Assertion.builder().target(BODY).key(field.path()).type(type).expected(expected).soft(true).build();
    }

    public static Assertion header(String field, AssertionTypes type, Object expected) {
        return Assertion.builder().target(HEADER).key(field).type(type).expected(expected).soft(true).build();
    }
}
