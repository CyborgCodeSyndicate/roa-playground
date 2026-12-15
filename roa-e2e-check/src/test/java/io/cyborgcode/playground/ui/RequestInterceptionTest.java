package io.cyborgcode.playground.ui;

import static io.cyborgcode.playground.api.ApiAssertions.body;
import static io.cyborgcode.playground.api.ApiAssertions.status;
import static io.cyborgcode.playground.api.AppEndpoints.CREATE_SKILL;
import static io.cyborgcode.playground.api.AppEndpoints.GET_SKILL;
import static io.cyborgcode.playground.api.AppEndpoints.ID;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.NAME;
import static io.cyborgcode.playground.base.Rings.RING_OF_API;
import static io.cyborgcode.playground.base.Rings.RING_OF_UI;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static io.cyborgcode.roa.api.storage.DataExtractorsApi.responseBodyExtraction;
import static io.cyborgcode.roa.framework.storage.StorageKeysTest.PRE_ARGUMENTS;
import static org.apache.http.HttpStatus.SC_OK;

import io.cyborgcode.playground.api.authentication.OrangeApiLogin;
import io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths;
import io.cyborgcode.playground.data.cleaner.DataCleaner;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.preconditions.Preconditions;
import io.cyborgcode.playground.ui.authentication.AdminCredentials;
import io.cyborgcode.playground.ui.authentication.OrangeUiLogin;
import io.cyborgcode.playground.ui.elements.Screens;
import io.cyborgcode.playground.ui.elements.InputFields;
import io.cyborgcode.playground.ui.interceptor.OrangeRequests;
import io.cyborgcode.playground.ui.model.SkillDraft;
import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.api.annotations.AuthenticateViaApi;
import io.cyborgcode.roa.framework.annotation.Craft;
import io.cyborgcode.roa.framework.annotation.Journey;
import io.cyborgcode.roa.framework.annotation.JourneyData;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Ripper;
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
         "The intercepted response for an owned skill matches its editor field and the REST API.")
   @AuthenticateViaApi(
         credentials = AdminCredentials.class,
         type = OrangeApiLogin.class,
         cacheCredentials = true)
   @AuthenticateViaUi(
         credentials = AdminCredentials.class,
         type = OrangeUiLogin.class,
         cacheCredentials = true)
   @InterceptRequests(requestUrlSubStrings = OrangeRequests.Data.SKILLS)
   @Journey(value = Preconditions.Data.CREATE_SKILL, journeyData = @JourneyData(DataCreator.Data.SKILL))
   @Ripper(targets = DataCleaner.Data.OWNED_SKILLS)
   void skillEditor_interceptsOwnedSkillName(
         Quest quest, @Craft(model = DataCreator.Data.INTERCEPTED_SKILL_NAME) Late<String> name) {
      int id = retrieve(responseBodyExtraction(CREATE_SKILL, ApiResponsesJsonPaths.ID.getJsonPath()), Integer.class);
      SkillDraft skill = retrieve(PRE_ARGUMENTS, DataCreator.SKILL, SkillDraft.class);
      quest
            .use(RING_OF_UI)
            .open(Screens.ADD_SKILL, id)
            .awaitSkillName(skill.getName())
            .awaitInterceptedResponse(OrangeRequests.SKILLS, id)
            .interceptor()
            .validateResponseHaveStatus(OrangeRequests.SKILLS.getEndpointSubString(), 2, true)
            .input()
            .validateValue(InputFields.NAME, name.create(), true)
            .input()
            .validateValue(InputFields.NAME, skill.getName(), true)
            .drop()
            .use(RING_OF_API)
            .requestAndValidate(
                  GET_SKILL.withPathParam(ID, id), status(SC_OK), body(NAME, IS, skill.getName()))
            .drop()
            .complete();
   }
}
