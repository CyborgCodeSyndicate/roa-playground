package io.cyborgcode.playground.ui;

import static io.cyborgcode.playground.api.ApiAssertions.body;
import static io.cyborgcode.playground.api.ApiAssertions.status;
import static io.cyborgcode.playground.api.AppEndpoints.LIMIT;
import static io.cyborgcode.playground.api.AppEndpoints.LIST_SKILLS;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.TOTAL;
import static io.cyborgcode.playground.base.Rings.RING_OF_API;
import static io.cyborgcode.playground.base.Rings.RING_OF_UI;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static org.apache.http.HttpStatus.SC_OK;

import io.cyborgcode.playground.api.authentication.OrangeApiLogin;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.ui.authentication.AdminCredentials;
import io.cyborgcode.playground.ui.authentication.OrangeUiLogin;
import io.cyborgcode.playground.ui.elements.Screens;
import io.cyborgcode.playground.ui.interceptor.OrangeRequests;
import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.api.annotations.AuthenticateViaApi;
import io.cyborgcode.roa.framework.annotation.Craft;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.parameters.Late;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.ui.annotations.AuthenticateViaUi;
import io.cyborgcode.roa.ui.annotations.InterceptRequests;
import io.cyborgcode.roa.ui.annotations.UI;
import io.qameta.allure.Description;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@UI
@API
class RequestInterceptionTest extends BaseQuest {
   @Test
   @Tag("interception")
   @Regression
   @Description(
         "Intercept an authenticated Chrome request to OrangeHRM and compare its count with the REST"
               + " ring.")
   @AuthenticateViaApi(
         credentials = AdminCredentials.class,
         type = OrangeApiLogin.class,
         cacheCredentials = true)
   @AuthenticateViaUi(
         credentials = AdminCredentials.class,
         type = OrangeUiLogin.class,
         cacheCredentials = true)
   @InterceptRequests(requestUrlSubStrings = OrangeRequests.Data.SKILLS)
   void skillsRequest_interceptsStatusAndBody(
         Quest quest, @Craft(model = DataCreator.Data.INTERCEPTED_TOTAL) Late<Integer> count) {
      quest
            .use(RING_OF_UI)
            .open(Screens.SKILLS)
            .awaitSkillList()
            .interceptor()
            .validateResponseHaveStatus(OrangeRequests.SKILLS.getEndpointSubString(), 2, true)
            .drop()
            .use(RING_OF_API)
            .requestAndValidate(
                  LIST_SKILLS.withQueryParam(LIMIT, 1), status(SC_OK), body(TOTAL, IS, count.create()))
            .drop()
            .complete();
   }
}
