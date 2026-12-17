package io.cyborgcode.playground.service;

import io.cyborgcode.playground.ui.functions.SharedUiFunctions;
import io.cyborgcode.roa.framework.annotation.Ring;
import io.cyborgcode.roa.framework.chain.FluentService;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.storage.StorageKeysUi;
import io.cyborgcode.roa.ui.util.strategy.Strategy;
import org.springframework.core.ParameterizedTypeReference;

import java.util.List;

import static io.cyborgcode.playground.base.Rings.RING_OF_UI;
import static io.cyborgcode.playground.data.constants.AssertionMessages.PERSONAL_DETAILS_TAB_INACTIVE;
import static io.cyborgcode.playground.data.constants.TestConstants.Pages.APP_TITLE;
import static io.cyborgcode.playground.data.constants.TestConstants.Pages.EMPLOYEE_DETAILS_PATH;
import static io.cyborgcode.playground.ui.elements.SelectFields.JOB_CATEGORY_SELECT;
import static io.cyborgcode.playground.ui.elements.SelectFields.JOB_TITLE_SELECT;
import static io.cyborgcode.playground.ui.elements.TabFields.JOB_TAB;
import static io.cyborgcode.playground.ui.elements.TabFields.PERSONAL_DETAILS_TAB;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Domain service for the Job tab of an employee in the PIM module and the browser around it.
 *
 * <p>Registered as the "Job Details" ring via {@code @Ring} and accessed with
 * {@code quest.use(RING_OF_JOB_DETAILS)}. It moves between an employee's tabs with the browser's history,
 * opens and closes a second browser tab, and inspects the Job Title select without saving the form.
 * Assigning and saving a job title stays in the "Employees" ring ({@code RING_OF_EMPLOYEES}).
 *
 * <p>The flows expect the browser to be on an employee's Personal Details, as left by the
 * {@code EMPLOYEE_PRECONDITION} journey.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@Ring("Job Details")
public class JobDetailsService extends FluentService {

   public JobDetailsService openJobTab() {
      quest
            .use(RING_OF_UI)
            .tab().click(JOB_TAB);
      return this;
   }

   public JobDetailsService validateJobTabShown() {
      quest
            .use(RING_OF_UI)
            .tab().validateIsSelected(JOB_TAB, true)
            .tab().validateIsNotSelected(PERSONAL_DETAILS_TAB, true);
      return this;
   }

   public JobDetailsService goBack() {
      quest
            .use(RING_OF_UI)
            .browser().back();
      waitForPersonalDetails();
      return this;
   }

   /**
    * Checks that Personal Details is the selected tab. The Job tab's state is not validated here: its
    * after-hook waits for the Job page, which is not open.
    *
    * @return this service for chaining
    */
   public JobDetailsService validatePersonalDetailsTabShown() {
      quest
            .use(RING_OF_UI)
            .tab().validateIsSelected(PERSONAL_DETAILS_TAB, true);
      return this;
   }

   public JobDetailsService goForward() {
      quest
            .use(RING_OF_UI)
            .browser().forward();
      return this;
   }

   /**
    * Opens an empty second browser tab and leaves the driver on it, so the next ring works in that tab.
    *
    * @return this service for chaining
    */
   public JobDetailsService openSecondTab() {
      quest
            .use(RING_OF_UI)
            .browser().openNewTab();
      return this;
   }

   /**
    * Closes the current browser tab, returns to the employee's tab and reloads it, so data added in the
    * closed tab is loaded into the form. The reload stays on the Job tab; Personal Details, read with
    * {@code isSelected}, is not active.
    *
    * @return this service for chaining
    */
   public JobDetailsService closeSecondTabAndReload() {
      quest
            .use(RING_OF_UI)
            .browser().closeCurrentTab()
            .browser().switchToWindow(APP_TITLE)
            .browser().refresh()
            .tab().validateIsSelected(JOB_TAB, true)
            .tab().isSelected(PERSONAL_DETAILS_TAB)
            .validate(() -> assertFalse(quest.getStorage().sub(StorageKeysUi.UI).get(PERSONAL_DETAILS_TAB, Boolean.class),
                  PERSONAL_DETAILS_TAB_INACTIVE));
      return this;
   }

   public JobDetailsService validateJobTitleOffered(String title) {
      quest
            .use(RING_OF_UI)
            .select().validateAvailableOptions(JOB_TITLE_SELECT, true, title)
            .select().validateIsOptionEnabled(JOB_TITLE_SELECT, title, true);
      return this;
   }

   public JobDetailsService chooseJobTitle(String title) {
      quest
            .use(RING_OF_UI)
            .select().selectOption(JOB_TITLE_SELECT, title)
            .select().validateSelectedOptions(JOB_TITLE_SELECT, true, title);
      return this;
   }

   /**
    * Chooses the first offered job title by strategy and checks the select shows the first option read
    * from the open dropdown.
    *
    * @return this service for chaining
    */
   public JobDetailsService chooseFirstJobTitle() {
      quest
            .use(RING_OF_UI)
            .select().getAvailableOptions(JOB_TITLE_SELECT);
      String firstOption = offeredJobTitles().get(0);
      quest
            .use(RING_OF_UI)
            .select().selectOptions(JOB_TITLE_SELECT, Strategy.FIRST)
            .select().validateSelectedOptions(JOB_TITLE_SELECT, true, firstOption);
      return this;
   }

   /**
    * Checks that the Job Category select offers exactly the given categories: all of them, and no more.
    *
    * @param categories the expected job category names
    * @return this service for chaining
    */
   public JobDetailsService validateJobCategoriesOffered(List<String> categories) {
      quest
            .use(RING_OF_UI)
            .select().validateAvailableOptions(JOB_CATEGORY_SELECT, categories.size())
            .select().validateAvailableOptions(JOB_CATEGORY_SELECT, true, categories.toArray(String[]::new));
      return this;
   }

   private List<String> offeredJobTitles() {
      return quest.getStorage().sub(StorageKeysUi.UI).get(JOB_TITLE_SELECT, new ParameterizedTypeReference<>() {
      });
   }

   private void waitForPersonalDetails() {
      SmartWebDriver driver = quest.artifact(RING_OF_UI, SmartWebDriver.class);
      SharedUiFunctions.waitForUrlToContain(driver, EMPLOYEE_DETAILS_PATH);
      SharedUiFunctions.waitForFormReload(driver);
   }

}
