package io.cyborgcode.playground.api;

import static io.cyborgcode.playground.api.ApiAssertions.body;
import static io.cyborgcode.playground.api.ApiAssertions.status;
import static io.cyborgcode.playground.api.AppEndpoints.LIST_SKILLS;
import static io.cyborgcode.playground.api.AppEndpoints.NAME_FILTER;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.TOTAL;
import static io.cyborgcode.playground.base.Rings.RING_OF_API;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static org.apache.http.HttpStatus.SC_OK;
import static org.junit.jupiter.api.Assertions.assertEquals;

import io.cyborgcode.playground.api.authentication.OrangeApiLogin;
import io.cyborgcode.playground.data.creator.DataCreatorFunctions;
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
   private String searchName;

   @Override
   protected void beforeAll(Services services) {
      AdminCredentials credentials = new AdminCredentials();
      RestService api = services.service(RestServiceFluent.class, RestService.class);
      api.authenticate(credentials.username(), credentials.password(), OrangeApiLogin.class);
      searchName = DataCreatorFunctions.newSkill().getName();
      beforeCount = skillCount(api);
      assertEquals(0, beforeCount);
   }

   @Test
   @Regression
   @Description(
         "An independent Quest and the sequential class service find no skill matching this test's unique name.")
   @AuthenticateViaApi(credentials = AdminCredentials.class, type = OrangeApiLogin.class)
   void skillSearch_matchesClassService(Quest quest) {
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  LIST_SKILLS.withQueryParam(NAME_FILTER, searchName),
                  status(SC_OK),
                  body(TOTAL, IS, beforeCount))
            .drop()
            .complete();
   }

   @Override
   protected void afterAll(Services services) {
      assertEquals(
            beforeCount, skillCount(services.service(RestServiceFluent.class, RestService.class)));
   }

   private int skillCount(RestService api) {
      var response = api.request(LIST_SKILLS.withQueryParam(NAME_FILTER, searchName));
      assertEquals(SC_OK, response.statusCode());
      return response.jsonPath().getInt(TOTAL.getJsonPath());
   }
}
