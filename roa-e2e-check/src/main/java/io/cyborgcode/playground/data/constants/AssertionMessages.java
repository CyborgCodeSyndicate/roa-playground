package io.cyborgcode.playground.data.constants;

import io.cyborgcode.roa.ui.components.table.sort.SortingStrategy;
import lombok.experimental.UtilityClass;

/**
 * Failure messages of the custom assertions in services and tests.
 *
 * <p>Assertions built with {@code Assertion.builder()} describe themselves; these messages are for
 * the {@code validate(...)} lambdas, so a failure says what was expected in business terms.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@UtilityClass
public class AssertionMessages {

   public static final String EMPLOYEE_ID_MARKED_INVALID = "Employee Id marked as invalid";
   public static final String FIRST_NAME_MARKED_REQUIRED = "First Name marked as required";
   public static final String LAST_NAME_MARKED_REQUIRED = "Last Name marked as required";
   public static final String STILL_ON_ADD_EMPLOYEE = "Still on Add Employee";
   public static final String FIRST_NAME_HOLDS_TYPED_VALUE = "First Name should hold the typed value";
   public static final String FIRST_NAME_CLEARED = "First Name should be empty after clearing it";
   public static final String FIRST_NAME_ERROR_SHOWN = "First Name should show an error when saved empty";
   public static final String LOGIN_LEAVES_LOGIN_PAGE = "A successful login should leave the login page";
   public static final String FILTER_RESET_LISTS_ALL = "After the filter is reset more than one employee should be listed";
   public static final String SHARED_JOB_TITLE_CREATED = "The job title shared by the class should be created";
   public static final String SHARED_JOB_TITLE_DELETED = "The job title shared by the class should be deleted";
   public static final String NEW_EMPLOYEE_NOT_TERMINATED = "A new employee should have no termination id";
   public static final String JOB_TITLE_DELETE_ACCEPTED = "Deleting the job title should answer 200";
   public static final String FILTER_PANEL_COLLAPSED = "The filter panel should be collapsed";
   public static final String FILTER_PANEL_EXPANDED = "The filter panel should be expanded";
   public static final String SEARCH_RESPONSE_LISTS_ONE = "The search response the page received should list one employee";
   public static final String LOGIN_DETAILS_START_OFF = "Create Login Details should be off when the form opens";
   public static final String FIRST_ROW_UNTICKED = "The first row should no longer be ticked";
   public static final String NO_DIALOG_BEFORE_DELETE = "No dialog should be open before Delete Selected is clicked";
   public static final String FILTER_PANEL_TITLED = "The filter panel should show a title";
   public static final String PERSONAL_DETAILS_TAB_INACTIVE = "Personal Details should not be the active tab";
   public static final String GENDER_KEPT_AFTER_RELOAD = "The saved gender should still be chosen after the reload";
   public static final String WORK_SHIFT_HOLDS_ONLY_ASSIGNED = "The work shift should hold exactly the assigned employees";

   public static String seedEmployeeNotListed(String failedCheck) {
      return String.format("The seeded employee must stay listed exactly once after the tests: %s", failedCheck);
   }

   public static String seedUserNotActive(String failedCheck) {
      return String.format("The seeded user must stay active after the tests: %s", failedCheck);
   }

   public static String employeeListedBeforeDelete(String employeeId) {
      return String.format("Employee %s must be listed before it is deleted", employeeId);
   }

   public static String noEmployeeListed(String employeeId) {
      return String.format("No employee should be listed for Employee Id %s", employeeId);
   }

   public static String employeeIdsSorted(SortingStrategy sortingStrategy) {
      return String.format("The employees should be listed by Employee Id in %s order", sortingStrategy);
   }

   public static String loginRequiredFor(String pagePath) {
      return String.format("Opening %s without a session should show the login page", pagePath);
   }

}
