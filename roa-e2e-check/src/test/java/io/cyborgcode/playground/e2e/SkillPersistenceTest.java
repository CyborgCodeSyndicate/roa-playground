package io.cyborgcode.playground.e2e;

import io.cyborgcode.playground.api.authentication.OrangeApiLogin;
import io.cyborgcode.playground.api.dto.SkillDraft;
import io.cyborgcode.playground.data.cleaner.DataCleaner;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.data.test_data.AdminCredentials;
import io.cyborgcode.playground.db.SkillQueries;
import io.cyborgcode.playground.ui.authentication.OrangeUiLogin;
import io.cyborgcode.playground.ui.elements.AlertFields;
import io.cyborgcode.playground.ui.elements.Screens;
import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.api.annotations.AuthenticateViaApi;
import io.cyborgcode.roa.db.annotations.DB;
import io.cyborgcode.roa.framework.annotation.Craft;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.ui.annotations.AuthenticateViaUi;
import io.cyborgcode.roa.ui.annotations.UI;
import io.qameta.allure.Description;
import org.junit.jupiter.api.Test;

import java.util.List;
import javax.swing.text.html.HTML;

import static io.cyborgcode.playground.api.ApiAssertions.*;
import static io.cyborgcode.playground.api.AppEndpoints.*;
import static io.cyborgcode.playground.api.ResponsePaths.ITEM_IDS;
import static io.cyborgcode.playground.api.ResponsePaths.ITEM_NAMES;
import static io.cyborgcode.playground.base.Rings.*;
import static io.cyborgcode.playground.db.DbAssertions.rows;
import static io.cyborgcode.playground.db.DbAssertions.value;
import static io.cyborgcode.playground.ui.elements.Tables.SKILLS;
import static io.cyborgcode.playground.ui.elements.Tables.SKILL_NAME;
import static io.cyborgcode.roa.api.storage.DataExtractorsApi.responseBodyExtraction;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static org.apache.http.HttpStatus.SC_OK;

@UI
@API
@DB
class SkillPersistenceTest extends BaseQuest {
    @Test
    @Regression
    @Description("A skill submitted through the browser has the same id, name and description in the REST API and MariaDB.")
    @AuthenticateViaUi(credentials = AdminCredentials.class, type = OrangeUiLogin.class, cacheCredentials = true)
    @AuthenticateViaApi(credentials = AdminCredentials.class, type = OrangeApiLogin.class, cacheCredentials = true)
    @Ripper(targets = DataCleaner.Data.OWNED_SKILLS)
    void skillSubmittedInBrowser_matchesApiAndDatabase(Quest quest,
            @Craft(model = DataCreator.Data.SKILL) SkillDraft skill) {
        quest.use(RING_OF_SKILLS).createViaUi(skill).drop()
                .use(RING_OF_UI).getAlertField().validateValue(AlertFields.SAVED, "Success")
                .awaitScreen(Screens.SKILLS)
                .getTable().readTable(SKILLS, SKILL_NAME)
                .getValidation().validateTextInField(HTML.Tag.DIV, skill.name(), true)
                .getValidation().validateTextInField(HTML.Tag.DIV, skill.description())
                .drop()
                .use(RING_OF_API).requestAndValidate(LIST_SKILLS.withQueryParam(NAME_FILTER, skill.name()),
                        status(SC_OK), body(ITEM_NAMES, IS, List.of(skill.name())))
                .drop()
                .use(RING_OF_DB).queryAndValidate(SkillQueries.FIND.named(skill.name()),
                        rows(1),
                        value(SkillQueries.ID_PATH,
                                retrieve(responseBodyExtraction(LIST_SKILLS, ITEM_IDS.path()), List.class).get(0)),
                        value(SkillQueries.NAME_PATH, skill.name()), value(SkillQueries.DESCRIPTION_PATH, skill.description()))
                .drop().complete();
    }
}
