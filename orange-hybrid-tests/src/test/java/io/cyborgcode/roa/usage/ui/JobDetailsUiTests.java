package io.cyborgcode.roa.usage.ui;

import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.db.annotations.DB;
import io.cyborgcode.roa.db.annotations.DbHook;
import io.cyborgcode.roa.framework.annotation.Journey;
import io.cyborgcode.roa.framework.annotation.JourneyData;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.ui.annotations.AuthenticateViaUi;
import io.cyborgcode.roa.ui.annotations.UI;
import io.cyborgcode.roa.usage.common.base.RequiresDatabase;
import io.cyborgcode.roa.usage.common.data.cleaner.DataCleaner;
import io.cyborgcode.roa.usage.common.data.creator.DataCreator;
import io.cyborgcode.roa.usage.db.hooks.DbHookFlows;
import io.cyborgcode.roa.usage.ui.authentication.AdminCredentials;
import io.cyborgcode.roa.usage.ui.authentication.AppUiLogin;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.cyborgcode.roa.framework.hooks.HookExecution.BEFORE;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_UI;
import static io.cyborgcode.roa.usage.common.preconditions.Preconditions.Data.EMPLOYEE_PRECONDITION;
import static io.cyborgcode.roa.usage.ui.elements.LinkFields.JOB_DETAILS_LINK;
import static io.cyborgcode.roa.usage.ui.elements.SelectFields.JOB_CATEGORY_SELECT;

@UI
@API
@DB
@DbHook(when = BEFORE, type = DbHookFlows.Data.LOAD_JOB_CATEGORIES)
@RequiresDatabase
@DisplayName("An employee's job details")
class JobDetailsUiTests extends BaseQuest {

   @Test
   @Regression
   @Description("When assigning a job, HR can choose from every job category the company has defined, and only those")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @Journey(value = EMPLOYEE_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.EMPLOYEE)})
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void jobDetails_open_offersEveryDefinedJobCategory(Quest quest) {
      List<String> categories = List.of(hookData(DbHookFlows.Data.JOB_CATEGORIES_KEY, String[].class));
      quest
            .use(RING_OF_UI)
            .link().click(JOB_DETAILS_LINK)
            .select().validateAvailableOptions(JOB_CATEGORY_SELECT, categories.size())
            .select().validateAvailableOptions(JOB_CATEGORY_SELECT, true, categories.toArray(String[]::new))
            .complete();
   }

}
