package io.cyborgcode.playground.ui;

import io.cyborgcode.playground.api.authentication.OrangeApiLogin;
import io.cyborgcode.playground.api.authentication.BrowserSessionAuthentication;
import io.cyborgcode.playground.api.dto.SkillDraft;
import io.cyborgcode.playground.data.cleaner.DataCleaner;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.data.test_data.AdminCredentials;
import io.cyborgcode.playground.data.test_data.SkillData;
import io.cyborgcode.playground.ui.authentication.OrangeUiLogin;
import io.cyborgcode.playground.ui.elements.ButtonFields;
import io.cyborgcode.playground.ui.elements.InputFields;
import io.cyborgcode.playground.ui.elements.LinkFields;
import io.cyborgcode.playground.ui.elements.Screens;
import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.api.annotations.AuthenticateViaApi;
import io.cyborgcode.roa.framework.annotation.Craft;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.annotation.Smoke;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.ui.annotations.AuthenticateViaUi;
import io.cyborgcode.roa.ui.annotations.UI;
import io.qameta.allure.Description;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.cyborgcode.playground.api.ApiAssertions.body;
import static io.cyborgcode.playground.api.ApiAssertions.status;
import static io.cyborgcode.playground.api.AppEndpoints.*;
import static io.cyborgcode.playground.api.ResponsePaths.ITEM_DESCRIPTIONS;
import static io.cyborgcode.playground.api.ResponsePaths.ITEM_NAMES;
import static io.cyborgcode.playground.base.Rings.*;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static org.apache.http.HttpStatus.SC_OK;
import static org.junit.jupiter.api.Assertions.assertEquals;

@UI
@API
class SkillsUiTest extends BaseQuest {
    @Test
    @Tag("shared")
    @Smoke
    @Description("A skill saved through OrangeHRM UI can be read from the API using the cached browser session.")
    @AuthenticateViaUi(credentials = AdminCredentials.class, type = OrangeUiLogin.class, cacheCredentials = true)
    @AuthenticateViaApi(credentials = AdminCredentials.class, type = OrangeApiLogin.class, cacheCredentials = true)
    @Ripper(targets = DataCleaner.Data.OWNED_SKILLS)
    void skillForm_savesBothFields(Quest quest, @Craft(model = DataCreator.Data.SKILL) SkillDraft skill) {
        var credentials = new AdminCredentials();
        quest.use(RING_OF_SKILLS).createViaUi(skill).drop()
                .use(RING_OF_UI).awaitScreen(Screens.SKILLS).drop()
                .use(RING_OF_API).authenticate(credentials.username(), credentials.password(), BrowserSessionAuthentication.class)
                .requestAndValidate(LIST_SKILLS.withQueryParam(NAME_FILTER, skill.name()),
                        status(SC_OK), body(ITEM_NAMES, IS, List.of(skill.name())),
                        body(ITEM_DESCRIPTIONS, IS, List.of(skill.description())))
                .drop().complete();
    }

    @Test
    @Tag("shared")
    @Smoke
    @Description("The unsaved skill form stores the entered name and reports a required-field error after clearing it.")
    @AuthenticateViaUi(credentials = AdminCredentials.class, type = OrangeUiLogin.class)
    void skillForm_canCancelBeforeCreating(Quest quest, @Craft(model = DataCreator.Data.SKILL) SkillDraft skill) {
        String requiredMessage = SkillData.config().requiredMessage();
        quest.use(RING_OF_UI)
                .getLinkField().click(LinkFields.ADMIN)
                .open(Screens.SKILLS)
                .getButtonField().click(ButtonFields.ADD)
                .awaitScreen(Screens.ADD_SKILL)
                .getInputField().validateIsEnabled(InputFields.NAME)
                .getInputField().insert(InputFields.NAME, skill.name())
                .getInputField().getValue(InputFields.NAME)
                .validate(() -> assertEquals(skill.name(), DefaultStorage.retrieve(InputFields.NAME, String.class)))
                .getInputField().clear(InputFields.NAME)
                .getInputField().validateValue(InputFields.NAME, "")
                .getButtonField().click(ButtonFields.SAVE)
                .getInputField().validateErrorMessage(InputFields.NAME, requiredMessage)
                .getInputField().getErrorMessage(InputFields.NAME)
                .validate(() -> assertEquals(requiredMessage, DefaultStorage.retrieve(InputFields.NAME, String.class)))
                .getButtonField().click(ButtonFields.CANCEL)
                .awaitSkillList()
                .getButtonField().validateIsVisible(ButtonFields.ADD, true)
                .drop().complete();
    }
}
