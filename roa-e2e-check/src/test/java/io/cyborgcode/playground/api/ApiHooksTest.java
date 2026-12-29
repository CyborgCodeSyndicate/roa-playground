package io.cyborgcode.playground.api;

import static io.cyborgcode.playground.api.ApiAssertions.body;
import static io.cyborgcode.playground.api.ApiAssertions.status;
import static io.cyborgcode.playground.base.Rings.RING_OF_API;
import static io.cyborgcode.roa.framework.hooks.HookExecution.AFTER;
import static io.cyborgcode.roa.framework.hooks.HookExecution.BEFORE;
import static io.cyborgcode.roa.validator.core.AssertionTypes.GREATER_THAN;
import static org.apache.http.HttpStatus.SC_OK;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import io.cyborgcode.playground.api.authentication.OrangeApiLogin;
import io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths;
import io.cyborgcode.playground.api.hooks.OrangeApiHooks;
import io.cyborgcode.playground.ui.authentication.AdminCredentials;
import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.api.annotations.ApiHook;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.qameta.allure.Description;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@API
@ApiHook(
      when = BEFORE,
      type = OrangeApiHooks.Data.CHECK_EMPLOYEE_SERVICE,
      arguments = OrangeApiHooks.BASELINE)
@ApiHook(
      when = AFTER,
      type = OrangeApiHooks.Data.CHECK_EMPLOYEE_SERVICE,
      arguments = OrangeApiHooks.BASELINE)
class ApiHooksTest extends BaseQuest {
   @Test
   @Tag("shared")
   @Regression
   @Description(
         "The API hook yields an employee count and explicit API authentication permits another count"
               + " request.")
   void employeeCount_remainsAvailableAfterHook(Quest quest) {
      AdminCredentials credentials = new AdminCredentials();
      quest
            .use(RING_OF_API)
            .authenticate(credentials.username(), credentials.password(), OrangeApiLogin.class)
            .validate(() -> assertNotNull(hookData(OrangeApiHooks.BASELINE, Integer.class)))
            .requestAndValidate(
                  AppEndpoints.EMPLOYEE_COUNT,
                  status(SC_OK),
                  body(ApiResponsesJsonPaths.COUNT, GREATER_THAN, -1))
            .drop()
            .complete();
   }
}
