package io.cyborgcode.playground.ui;

import io.cyborgcode.playground.data.cleaner.DataCleaner;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.ui.authentication.AdminCredentials;
import io.cyborgcode.playground.ui.authentication.AppUiLogin;
import io.cyborgcode.playground.ui.model.JobTitle;
import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.framework.annotation.Craft;
import io.cyborgcode.roa.framework.annotation.Journey;
import io.cyborgcode.roa.framework.annotation.JourneyData;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.ui.annotations.AuthenticateViaUi;
import io.cyborgcode.roa.ui.annotations.UI;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static io.cyborgcode.playground.base.Rings.RING_OF_ADMIN;
import static io.cyborgcode.playground.base.Rings.RING_OF_JOB_DETAILS;
import static io.cyborgcode.playground.data.constants.TestConstants.Tags.SHARED;
import static io.cyborgcode.playground.preconditions.Preconditions.Data.EMPLOYEE_PRECONDITION;
import static io.cyborgcode.playground.preconditions.Preconditions.Data.JOB_TITLE_PRECONDITION;

/**
 * Job tab tests: moving between an employee's tabs with the browser, and the Job Title select.
 *
 * <p>The employee comes from {@code EMPLOYEE_PRECONDITION}, which leaves the browser on its Personal
 * Details. Each test adds a job title of its own, because the app may have none to offer. The test that
 * chooses the first offered job title adds two, so the select always has more than one option to choose
 * from. Job titles are only chosen, never saved on the employee, so the Job details form is not stored.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@UI
@API
@DisplayName("Job tab tests")
class JobDetailsTests extends BaseQuest {

   @Test
   @Regression
   @Description("Browser back returns from the Job tab to Personal Details and forward reopens the Job tab, "
         + "where the first offered job title can be chosen")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @Journey(value = JOB_TITLE_PRECONDITION,
         journeyData = {@JourneyData(DataCreator.Data.JOB_TITLE), @JourneyData(DataCreator.Data.SECOND_JOB_TITLE)},
         order = 1)
   @Journey(value = EMPLOYEE_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.EMPLOYEE)}, order = 2)
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES, DataCleaner.Data.DELETE_CREATED_JOB_TITLES})
   void jobTab_backAndForward_switchesTabs(Quest quest) {
      quest
            .use(RING_OF_JOB_DETAILS)
            .openJobTab()
            .validateJobTabShown()
            .goBack()
            .validatePersonalDetailsTabShown()
            .goForward()
            .validateJobTabShown()
            .chooseFirstJobTitle()
            .complete();
   }

   @Test
   @Tag(SHARED)
   @Regression
   @Description("A job title added in a second browser tab is offered, enabled and selectable on the employee's "
         + "Job tab once the second tab is closed and the Job tab reloaded")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @Journey(value = EMPLOYEE_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.EMPLOYEE)})
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES, DataCleaner.Data.DELETE_CREATED_JOB_TITLES})
   void jobTab_jobTitleAddedInSecondTab_offeredAfterReload(Quest quest,
         @Craft(model = DataCreator.Data.JOB_TITLE) JobTitle jobTitle) {
      quest
            .use(RING_OF_JOB_DETAILS)
            .openJobTab()
            .openSecondTab()
            .drop()
            .use(RING_OF_ADMIN)
            .addJobTitle(jobTitle)
            .validateJobTitleListed(jobTitle)
            .drop()
            .use(RING_OF_JOB_DETAILS)
            .closeSecondTabAndReload()
            .validateJobTitleOffered(jobTitle.getTitle())
            .chooseJobTitle(jobTitle.getTitle())
            .complete();
   }

}
