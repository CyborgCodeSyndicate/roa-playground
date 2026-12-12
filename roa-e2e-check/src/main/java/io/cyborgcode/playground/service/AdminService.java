package io.cyborgcode.playground.service;

import io.cyborgcode.roa.framework.annotation.Ring;
import io.cyborgcode.roa.framework.chain.FluentService;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.storage.StorageKeysUi;
import io.cyborgcode.roa.validator.core.Assertion;
import io.cyborgcode.playground.ui.elements.Tables;
import io.cyborgcode.playground.ui.functions.SharedUiFunctions;
import io.cyborgcode.playground.ui.model.Employee;
import io.cyborgcode.playground.ui.model.JobDescription;
import io.cyborgcode.playground.ui.model.JobTitle;
import io.cyborgcode.playground.ui.model.tables.JobTitleEntry;

import org.springframework.core.ParameterizedTypeReference;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import javax.swing.text.html.HTML;

import static io.cyborgcode.playground.base.Rings.RING_OF_UI;
import static io.cyborgcode.playground.data.constants.AssertionMessages.WORK_SHIFT_HOLDS_ONLY_ASSIGNED;
import static io.cyborgcode.playground.data.constants.TestConstants.Pages.ADD_JOB_TITLE_PATH;
import static io.cyborgcode.playground.data.constants.TestConstants.Pages.ADD_WORK_SHIFT_PATH;
import static io.cyborgcode.playground.data.constants.TestConstants.Pages.JOB_TITLE_LIST_PATH;
import static io.cyborgcode.playground.data.constants.TestConstants.Pages.SYSTEM_USERS_PATH;
import static io.cyborgcode.playground.ui.elements.ButtonFields.RESET_BUTTON;
import static io.cyborgcode.playground.ui.elements.ButtonFields.SAVE_JOB_TITLE_BUTTON;
import static io.cyborgcode.playground.ui.elements.ButtonFields.SEARCH_BUTTON;
import static io.cyborgcode.playground.ui.elements.InputFields.USERNAME_FILTER;
import static io.cyborgcode.playground.ui.elements.ModalFields.CONFIRM_DELETE;
import static io.cyborgcode.playground.ui.elements.SelectFields.WORK_SHIFT_EMPLOYEES_SELECT;
import static io.cyborgcode.roa.ui.config.UiConfigHolder.getUiConfig;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.ROW_CONTAINS_VALUES;
import static io.cyborgcode.roa.ui.validator.UiTablesAssertionTarget.ROW_VALUES;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Domain service for the Admin module: job titles, system users and the Work Shift form.
 *
 * <p>Registered as the "Admin" ring via {@code @Ring} and accessed with
 * {@code quest.use(RING_OF_ADMIN)}. It delegates element interaction to the UI ring
 * ({@code RING_OF_UI}) and validates results by reading the Admin tables. Row actions (edit, delete)
 * are clicked with {@code table().clickElementInCell(...)} in the row that matches the job title. A listed
 * job title is also checked as page text with {@code validate().validateTextInField(HTML.Tag.DIV, ...)},
 * since the list's cells hold their text in a {@code div}.
 *
 * <p>Employees are assigned to a new work shift through its Assigned Employees autocomplete, which
 * holds several employees; the shift itself is not saved.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@Ring("Admin")
public class AdminService extends FluentService {

   public AdminService addJobTitle(JobTitle jobTitle) {
      quest
            .use(RING_OF_UI)
            .browser().navigate(getUiConfig().baseUrl() + ADD_JOB_TITLE_PATH)
            .insertion().insertData(jobTitle)
            .button().click(SAVE_JOB_TITLE_BUTTON);
      return this;
   }

   public AdminService editJobTitleDescription(JobTitle jobTitle, JobDescription description) {
      openJobTitleList();
      quest
            .use(RING_OF_UI)
            .table().clickElementInCell(Tables.JOB_TITLES, List.of(jobTitle.getTitle()), JobTitleEntry.Columns.EDIT)
            .insertion().insertData(description)
            .button().click(SAVE_JOB_TITLE_BUTTON);
      return this;
   }

   public AdminService deleteJobTitle(JobTitle jobTitle) {
      openJobTitleList();
      quest
            .use(RING_OF_UI)
            .table().clickElementInCell(Tables.JOB_TITLES, List.of(jobTitle.getTitle()), JobTitleEntry.Columns.DELETE)
            .modal().click(CONFIRM_DELETE);
      return this;
   }

   public AdminService validateJobTitleListed(JobTitle jobTitle) {
      validateJobTitleRow(jobTitle.getTitle(), jobTitle.getDescription());
      return this;
   }

   public AdminService validateJobTitleListed(JobTitle jobTitle, JobDescription description) {
      validateJobTitleRow(jobTitle.getTitle(), description.getDescription());
      return this;
   }

   public AdminService openNewWorkShift() {
      quest
            .use(RING_OF_UI)
            .browser().navigate(getUiConfig().baseUrl() + ADD_WORK_SHIFT_PATH);
      return this;
   }

   public AdminService assignWorkShiftEmployees(Employee... employees) {
      quest
            .use(RING_OF_UI)
            .select().selectOptions(WORK_SHIFT_EMPLOYEES_SELECT, fullNames(employees));
      return this;
   }

   /**
    * Checks the work shift holds the employees, and, through {@code getSelectedOptions}, only them:
    * {@code validateSelectedOptions} accepts extra entries.
    *
    * @param employees the assigned employees
    * @return this service for chaining
    */
   public AdminService validateWorkShiftEmployees(Employee... employees) {
      quest
            .use(RING_OF_UI)
            .select().validateSelectedOptions(WORK_SHIFT_EMPLOYEES_SELECT, true, fullNames(employees))
            .select().getSelectedOptions(WORK_SHIFT_EMPLOYEES_SELECT)
            .validate(() -> assertEquals(Set.of(fullNames(employees)), Set.copyOf(storedWorkShiftEmployees()),
                  WORK_SHIFT_HOLDS_ONLY_ASSIGNED));
      return this;
   }

   public AdminService searchUsersByUsername(String username) {
      quest
            .use(RING_OF_UI)
            .browser().navigate(getUiConfig().baseUrl() + SYSTEM_USERS_PATH)
            .input().insert(USERNAME_FILTER, username)
            .button().click(SEARCH_BUTTON)
            .table().readTable(Tables.SYSTEM_USERS);
      return this;
   }

   public AdminService resetUserSearch() {
      quest
            .use(RING_OF_UI)
            .button().click(RESET_BUTTON)
            .table().readTable(Tables.SYSTEM_USERS);
      return this;
   }

   private void openJobTitleList() {
      quest
            .use(RING_OF_UI)
            .browser().navigate(getUiConfig().baseUrl() + JOB_TITLE_LIST_PATH);
      SharedUiFunctions.waitForTableReload(quest.artifact(RING_OF_UI, SmartWebDriver.class));
   }

   private List<String> storedWorkShiftEmployees() {
      return quest.getStorage().sub(StorageKeysUi.UI)
            .get(WORK_SHIFT_EMPLOYEES_SELECT, new ParameterizedTypeReference<>() {
            });
   }

   private static String[] fullNames(Employee... employees) {
      return Arrays.stream(employees).map(Employee::getFullName).toArray(String[]::new);
   }

   private void validateJobTitleRow(String title, String description) {
      quest
            .use(RING_OF_UI)
            .validate().validateTextInField(HTML.Tag.DIV, title)
            .table().readRow(Tables.JOB_TITLES, List.of(title))
            .table().validate(
                  Tables.JOB_TITLES,
                  Assertion.builder()
                        .target(ROW_VALUES).type(ROW_CONTAINS_VALUES)
                        .expected(List.of(title, description))
                        .build());
   }

}
