package io.cyborgcode.roa.usage.api;

import io.restassured.response.Response;
import org.junit.jupiter.api.Assertions;

/** Reads and validates values from OrangeHRM API responses. */
public final class OrangeHrmResponseExtractors {
    private OrangeHrmResponseExtractors() {
    }

    /** Extracts and validates an ID from the response that created the resource. */
    public static int positiveId(Response response, OrangeHrmFields field) {
        String path = field.path();
        int id = response.jsonPath().getInt(path);
        Assertions.assertTrue(id > 0, "Response contains a positive identity at " + path);
        return id;
    }
}
