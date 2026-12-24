package io.cyborgcode.roa.usage.api;

import static io.cyborgcode.roa.api.validator.RestAssertionTarget.BODY;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_API;
import static io.cyborgcode.roa.validator.core.AssertionTypes.GREATER_THAN;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static io.restassured.path.json.config.JsonPathConfig.NumberReturnType.BIG_DECIMAL;

import io.cyborgcode.roa.framework.quest.SuperQuest;
import io.cyborgcode.roa.validator.core.Assertion;
import io.restassured.path.json.config.JsonPathConfig;
import io.restassured.response.Response;
import java.math.BigDecimal;

/** Reads and validates values from OrangeHRM API responses. */
public final class OrangeHrmResponseExtractors {
    private OrangeHrmResponseExtractors() {
    }

    /** Extracts a positive ID without rounding fractions or narrowing out-of-range values. */
    public static int positiveId(SuperQuest quest, Response response, OrangeHrmFields field) {
        String path = field.path();
        try {
            validateField(quest, response, Assertion.builder().target(BODY).key(path).type(GREATER_THAN).expected(0).build());
            Number value = response.jsonPath().using(new JsonPathConfig(BIG_DECIMAL)).get(path);
            return new BigDecimal(value.toString()).intValueExact();
        } catch (IllegalArgumentException | ArithmeticException failure) {
            throw new AssertionError("Expected a positive integer within the Java int range at " + path, failure);
        }
    }

    /** Checks one field independently so grouped checks can report every failing path. */
    public static void validateField(SuperQuest quest, Response response, String path, Object expected) {
        validateField(quest, response, Assertion.builder().target(BODY).key(path).type(IS).expected(expected).build());
    }

    private static void validateField(SuperQuest quest, Response response, Assertion assertion) {
        try {
            quest.use(RING_OF_API).validateResponse(response, assertion);
        } catch (AssertionError failure) {
            // ROA reports the assertion type and values but omits the response path.
            throw new AssertionError(assertion.getKey() + ": " + failure.getMessage(), failure);
        }
    }
}
