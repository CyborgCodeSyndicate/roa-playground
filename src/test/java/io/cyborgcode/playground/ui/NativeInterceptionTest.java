package io.cyborgcode.playground.ui;

import io.cyborgcode.playground.api.authentication.BrowserSessionAuthentication;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.data.test_data.AdminCredentials;
import io.cyborgcode.playground.ui.authentication.OrangeUiLogin;
import io.cyborgcode.playground.ui.elements.Screens;
import io.cyborgcode.playground.ui.interceptor.OrangeRequests;
import io.cyborgcode.roa.api.annotations.API;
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

import static io.cyborgcode.playground.api.ApiAssertions.body;
import static io.cyborgcode.playground.api.ApiAssertions.status;
import static io.cyborgcode.playground.api.AppEndpoints.LIST_SKILLS;
import static io.cyborgcode.playground.api.AppEndpoints.LIMIT;
import static io.cyborgcode.playground.api.ResponsePaths.TOTAL;
import static io.cyborgcode.playground.base.Rings.*;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static org.apache.http.HttpStatus.SC_OK;

@UI
@API
class NativeInterceptionTest extends BaseQuest {
    @Test
    @Tag("native-chrome")
    @Regression
    @Description("Read the skill count from intercepted browser traffic, then replay the cached browser session through the REST ring.")
    @AuthenticateViaUi(credentials = AdminCredentials.class, type = OrangeUiLogin.class, cacheCredentials = true)
    @InterceptRequests(requestUrlSubStrings = OrangeRequests.Data.SKILLS)
    void skillsRequest_interceptsBodyAndReplaysBrowserSession(Quest quest,
            @Craft(model = DataCreator.Data.INTERCEPTED_TOTAL) Late<Integer> count) {
        var credentials = new AdminCredentials();
        quest.use(RING_OF_UI).open(Screens.SKILLS)
                .awaitResponse(OrangeRequests.SKILLS)
                .getInterceptor().validateResponseHaveStatus(OrangeRequests.SKILLS.getEndpointSubString(), SC_OK)
                .drop()
                .use(RING_OF_API).authenticate(credentials.username(), credentials.password(),
                        BrowserSessionAuthentication.class)
                .requestAndValidate(LIST_SKILLS.withQueryParam(LIMIT, 1), status(SC_OK), body(TOTAL, IS, count.create()))
                .drop().complete();
    }
}
