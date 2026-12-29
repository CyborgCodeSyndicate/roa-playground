package io.cyborgcode.playground.api.hooks;

import static io.cyborgcode.playground.api.AppEndpoints.EMPLOYEE_COUNT;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.COUNT;
import static org.apache.http.HttpStatus.SC_OK;

import io.cyborgcode.playground.api.authentication.OrangeApiLogin;
import io.cyborgcode.playground.ui.authentication.AdminCredentials;
import io.cyborgcode.roa.api.service.RestService;
import java.util.Map;

/** Class-level API preparation and verification flows. */
public final class ApiHookFunctions {
   private ApiHookFunctions() {}

   public static void checkEmployeeService(
         RestService api, Map<Object, Object> values, String[] arguments) {

      AdminCredentials credentials = new AdminCredentials();
      api.setCacheAuthentication(true);
      api.authenticate(credentials.username(), credentials.password(), OrangeApiLogin.class);
      var response = api.request(EMPLOYEE_COUNT);
      if (response.statusCode() != SC_OK) {
         throw new IllegalStateException("Employee service returned HTTP " + response.statusCode());
      }
      values.put(arguments[0], response.jsonPath().getInt(COUNT.getJsonPath()));
   }
}
