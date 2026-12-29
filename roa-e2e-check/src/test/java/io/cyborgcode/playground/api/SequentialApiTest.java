package io.cyborgcode.playground.api;

import static io.cyborgcode.playground.api.ApiAssertions.body;
import static io.cyborgcode.playground.api.ApiAssertions.status;
import static io.cyborgcode.playground.api.AppEndpoints.EMPLOYEE_COUNT;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.COUNT;
import static io.cyborgcode.playground.base.Rings.RING_OF_API;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static org.apache.http.HttpStatus.SC_OK;
import static org.junit.jupiter.api.Assertions.assertEquals;

import io.cyborgcode.playground.api.authentication.OrangeApiLogin;
import io.cyborgcode.playground.ui.authentication.AdminCredentials;
import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.api.annotations.AuthenticateViaApi;
import io.cyborgcode.roa.api.service.RestService;
import io.cyborgcode.roa.api.service.fluent.RestServiceFluent;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.base.BaseQuestSequential;
import io.cyborgcode.roa.framework.base.Services;
import io.cyborgcode.roa.framework.quest.Quest;
import io.qameta.allure.Description;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;

@API
@Execution(ExecutionMode.SAME_THREAD)
class SequentialApiTest extends BaseQuestSequential {
   private int beforeCount;

   @Override
   protected void beforeAll(Services services) {
      AdminCredentials credentials = new AdminCredentials();
      RestService api = services.service(RestServiceFluent.class, RestService.class);
      api.authenticate(credentials.username(), credentials.password(), OrangeApiLogin.class);
      beforeCount = employeeCount(api);
   }

   @Test
   @Regression
   @Description(
         "An independent Quest sees the same employee count as the ROA sequential class service.")
   @AuthenticateViaApi(credentials = AdminCredentials.class, type = OrangeApiLogin.class)
   void employeeCount_matchesClassService(Quest quest) {
      quest
            .use(RING_OF_API)
            .requestAndValidate(EMPLOYEE_COUNT, status(SC_OK), body(COUNT, IS, beforeCount))
            .drop()
            .complete();
   }

   @Override
   protected void afterAll(Services services) {
      assertEquals(
            beforeCount, employeeCount(services.service(RestServiceFluent.class, RestService.class)));
   }

   private static int employeeCount(RestService api) {
      var response = api.request(EMPLOYEE_COUNT);
      assertEquals(SC_OK, response.statusCode());
      return response.jsonPath().getInt(COUNT.getJsonPath());
   }
}
