package io.cyborgcode.playground.api.hooks;

import io.cyborgcode.playground.api.authentication.ApiReporting;
import io.cyborgcode.playground.api.authentication.OrangeApiLogin;
import io.cyborgcode.playground.data.test_data.AdminCredentials;
import io.cyborgcode.roa.api.hooks.ApiHookFlow;
import io.cyborgcode.roa.api.service.RestService;
import io.cyborgcode.roa.api.validator.RestResponseValidatorImpl;
import org.apache.logging.log4j.util.TriConsumer;

import java.util.Map;

import static io.cyborgcode.playground.api.AppEndpoints.EMPLOYEE_COUNT;
import static io.cyborgcode.playground.api.ResponsePaths.COUNT;
import static org.apache.http.HttpStatus.SC_OK;

public enum OrangeApiHooks implements ApiHookFlow<OrangeApiHooks> {
    CHECK_EMPLOYEE_SERVICE;

    public static final String BASELINE = "employee-count";

    public static final class Data {
        public static final String CHECK_EMPLOYEE_SERVICE = "CHECK_EMPLOYEE_SERVICE";

        private Data() {
        }
    }

    @Override
    public TriConsumer<RestService, Map<Object, Object>, String[]> flow() {
        return (unused, values, arguments) -> {
            AdminCredentials credentials = new AdminCredentials();
            // The default hook transport attaches sensitive session headers to reports.
            RestService api = ApiReporting.create(new RestResponseValidatorImpl());
            api.authenticate(credentials.username(), credentials.password(), OrangeApiLogin.class);
            var response = api.request(EMPLOYEE_COUNT);
            if (response.statusCode() != SC_OK) {
                throw new IllegalStateException("Employee service returned HTTP " + response.statusCode());
            }
            values.put(arguments[0], response.jsonPath().getInt(COUNT.path()));
        };
    }

    @Override
    public OrangeApiHooks enumImpl() {
        return this;
    }
}
