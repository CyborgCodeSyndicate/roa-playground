package io.cyborgcode.roa.usage.ui;

import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.framework.annotation.Craft;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.ui.annotations.AuthenticateViaUi;
import io.cyborgcode.roa.ui.annotations.UI;
import io.cyborgcode.roa.usage.common.data.cleaner.DataCleaner;
import io.cyborgcode.roa.usage.common.data.creator.DataCreator;
import io.cyborgcode.roa.usage.ui.authentication.AdminCredentials;
import io.cyborgcode.roa.usage.ui.authentication.AppUiLogin;
import io.cyborgcode.roa.usage.ui.elements.Tables;
import io.cyborgcode.roa.usage.ui.model.JobTitle;
import io.cyborgcode.roa.validator.core.Assertion;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.cyborgcode.roa.ui.config.UiConfigHolder.getUiConfig;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.ROW_CONTAINS_VALUES;
import static io.cyborgcode.roa.ui.validator.UiTablesAssertionTarget.ROW_VALUES;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_UI;
import static io.cyborgcode.roa.usage.common.data.constants.TestConstants.Pages.ADD_JOB_TITLE_PATH;
import static io.cyborgcode.roa.usage.ui.elements.ButtonFields.SAVE_JOB_TITLE_BUTTON;

@UI
@API
@DisplayName("Adding a job title")
class JobTitleUiTests extends BaseQuest {

   @Test
   @Regression
   @Description("A new job title appears in the list of job titles with its description")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class, cacheCredentials = true)
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_JOB_TITLES})
   void jobTitle_add_listedWithDescription(Quest quest,
         @Craft(model = DataCreator.Data.JOB_TITLE) JobTitle jobTitle) {
      quest
            .use(RING_OF_UI)
            .browser().navigate(getUiConfig().baseUrl() + ADD_JOB_TITLE_PATH)
            .insertion().insertData(jobTitle)
            .button().click(SAVE_JOB_TITLE_BUTTON)
            .table().readRow(Tables.JOB_TITLES, List.of(jobTitle.getTitle()))
            .table().validate(
                  Tables.JOB_TITLES,
                  Assertion.builder()
                        .target(ROW_VALUES).type(ROW_CONTAINS_VALUES)
                        .expected(List.of(jobTitle.getTitle(), jobTitle.getDescription()))
                        .build())
            .complete();
   }

}
