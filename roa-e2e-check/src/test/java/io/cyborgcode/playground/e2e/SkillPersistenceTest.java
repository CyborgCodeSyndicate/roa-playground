package io.cyborgcode.playground.e2e;

import static io.cyborgcode.playground.api.ApiAssertions.body;
import static io.cyborgcode.playground.api.ApiAssertions.status;
import static io.cyborgcode.playground.api.AppEndpoints.LIST_SKILLS;
import static io.cyborgcode.playground.api.AppEndpoints.NAME_FILTER;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.ITEM_IDS;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.ITEM_NAMES;
import static io.cyborgcode.playground.base.Rings.RING_OF_API;
import static io.cyborgcode.playground.base.Rings.RING_OF_DB;
import static io.cyborgcode.playground.base.Rings.RING_OF_SKILLS;
import static io.cyborgcode.playground.base.Rings.RING_OF_UI;
import static io.cyborgcode.playground.db.DbAssertions.rows;
import static io.cyborgcode.playground.db.DbAssertions.value;
import static io.cyborgcode.playground.ui.elements.Tables.SKILLS;
import static io.cyborgcode.playground.ui.elements.Tables.SKILL_NAME;
import static io.cyborgcode.roa.api.storage.DataExtractorsApi.responseBodyExtraction;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static org.apache.http.HttpStatus.SC_OK;

import io.cyborgcode.playground.api.authentication.OrangeApiLogin;
import io.cyborgcode.playground.data.cleaner.DataCleaner;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.data.test_data.Data;
import io.cyborgcode.playground.db.queries.SkillQueries;
import io.cyborgcode.playground.ui.authentication.AdminCredentials;
import io.cyborgcode.playground.ui.authentication.OrangeUiLogin;
import io.cyborgcode.playground.ui.elements.AlertFields;
import io.cyborgcode.playground.ui.elements.Screens;
import io.cyborgcode.playground.ui.model.SkillDraft;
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
import java.util.List;
import javax.swing.text.html.HTML;
import org.junit.jupiter.api.Test;

@UI
@API
@DB
class SkillPersistenceTest extends BaseQuest {
   @Test
   @Regression
   @Description(
         "A skill submitted through the browser has the same id, name and description in the REST API"
               + " and MariaDB.")
   @AuthenticateViaUi(
         credentials = AdminCredentials.class,
         type = OrangeUiLogin.class,
         cacheCredentials = true)
   @AuthenticateViaApi(
         credentials = AdminCredentials.class,
         type = OrangeApiLogin.class,
         cacheCredentials = true)
   @Ripper(targets = DataCleaner.Data.OWNED_SKILLS)
   void skillSubmittedInBrowser_matchesApiAndDatabase(
         Quest quest, @Craft(model = DataCreator.Data.SKILL) SkillDraft skill) {
      quest
            .use(RING_OF_SKILLS)
            .createViaUi(skill)
            .drop()
            .use(RING_OF_UI)
            .alert()
            .validateValue(AlertFields.SAVED, Data.testData().successMessage())
            .awaitScreen(Screens.SKILLS)
            .table()
            .readTable(SKILLS, SKILL_NAME)
            .validate()
            .validateTextInField(HTML.Tag.DIV, skill.getName(), true)
            .validate()
            .validateTextInField(HTML.Tag.DIV, skill.getDescription())
            .drop()
            .use(RING_OF_API)
            .requestAndValidate(
                  LIST_SKILLS.withQueryParam(NAME_FILTER, skill.getName()),
                  status(SC_OK),
                  body(ITEM_NAMES, IS, List.of(skill.getName())))
            .drop()
            .use(RING_OF_DB)
            .queryAndValidate(
                  SkillQueries.FIND.named(skill.getName()),
                  rows(1),
                  value(
                        io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.ID_PATH.getJsonPath(),
                        retrieve(responseBodyExtraction(LIST_SKILLS, ITEM_IDS.getJsonPath()), List.class)
                              .get(0)),
                  value(
                        io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.NAME_PATH.getJsonPath(),
                        skill.getName()),
                  value(
                        io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.DESCRIPTION_PATH
                              .getJsonPath(),
                        skill.getDescription()))
            .drop()
            .complete();
   }
}
