package io.cyborgcode.playground.api.hooks;

import io.cyborgcode.playground.api.authentication.AppAuth;
import io.cyborgcode.playground.data.test_data.Data;
import io.cyborgcode.roa.api.service.RestService;
import io.cyborgcode.roa.validator.core.Assertion;
import io.cyborgcode.roa.validator.core.AssertionResult;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;

import static io.cyborgcode.playground.api.AppEndpoints.SEARCH_EMPLOYEES;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.LISTED_EMPLOYEE_NUMBER;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.TOTAL;
import static io.cyborgcode.playground.data.constants.AssertionMessages.seedEmployeeNotListed;
import static io.cyborgcode.playground.data.constants.QueryParams.NAME_OR_ID;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.BODY;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static org.apache.http.HttpStatus.SC_OK;

/**
 * Implementation functions for the API hooks in {@link ApiHookFlows}.
 *
 * <p>Hooks run once per test class with their own {@link RestService}, before any test and outside
 * {@code @AuthenticateViaApi}, so a hook that needs a session logs in itself.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public final class ApiHookFunctions {

   private static final int FIRST = 0;

   private ApiHookFunctions() {
   }

   /**
    * Looks up the seeded employee by its Employee Id and stores its {@code empNumber}.
    *
    * @param service the REST service of the hook
    * @param storage the hook storage shared with the test class
    */
   public static void loadSeedEmployee(RestService service, Map<Object, Object> storage) {
      service.authenticate(Data.testData().username(), Data.testData().password(), AppAuth.class);
      Response response = service.request(SEARCH_EMPLOYEES.withQueryParam(NAME_OR_ID, Data.testData().seedEmployeeId()));
      service.validate(response, Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build());
      storage.put(ApiHookFlows.Data.SEED_EMPLOYEE_NUMBER_KEY,
            response.jsonPath().getInt(LISTED_EMPLOYEE_NUMBER.getJsonPath(FIRST)));
   }

   /**
    * Checks, after all tests of a class, that the search still finds exactly one seeded employee, so a
    * test that removed or duplicated it fails the class instead of the next run.
    *
    * @param service the REST service of the hook
    * @throws IllegalStateException if the seeded employee is not listed exactly once
    */
   public static void verifySeedEmployeeListed(RestService service) {
      service.authenticate(Data.testData().username(), Data.testData().password(), AppAuth.class);
      Response response = service.request(SEARCH_EMPLOYEES.withQueryParam(NAME_OR_ID, Data.testData().seedEmployeeId()));
      List<AssertionResult<Object>> results = service.validate(response,
            Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
            Assertion.builder().target(BODY).key(TOTAL.getJsonPath()).type(IS).expected(1).build());
      results.stream()
            .filter(result -> !result.isPassed())
            .findFirst()
            .ifPresent(result -> {
               throw new IllegalStateException(seedEmployeeNotListed(result.toString()));
            });
   }

}
