package io.cyborgcode.playground.data.creator;

import io.cyborgcode.roa.framework.parameters.DataForge;
import io.cyborgcode.roa.framework.parameters.Late;

/**
 * Central registry of reusable test data factories.
 *
 * <p>Each enum constant represents a named data model that can be referenced from ROA annotations
 * such as {@code @Craft} or {@code @JourneyData}. The associated {@link Late} supplier is implemented
 * in {@link DataCreatorFunctions}.
 *
 * <ul>
 *   <li>{@link #EMPLOYEE} — a new employee with a unique name and Employee Id
 *   <li>{@link #PERSONAL_DETAILS} — unique Other Id and Driver's License Number values
 *   <li>{@link #JOB_TITLE}, {@link #SECOND_JOB_TITLE} — a new job title with a unique name
 *   <li>{@link #ADMIN_WRONG_PASSWORD} — the admin username with a password that is not valid
 *   <li>{@link #EMPLOYEE_LOGIN} — unique login details (username, password and its confirmation)
 *   <li>{@link #JOB_DESCRIPTION} — a new, unique description for an existing job title
 *   <li>{@link #DUPLICATE_EMPLOYEE} — used as {@code Late<Employee>}: a new employee that reuses the
 *       Employee Id of the employee created by the test's {@code @JourneyData}; it can only be built
 *       once that journey has run
 * </ul>
 *
 * <p>API request bodies (DTOs in {@code api.dto.request}):
 *
 * <ul>
 *   <li>{@link #EMPLOYEE_REQUEST} — a new employee with a unique last name and Employee Id
 *   <li>{@link #EMPLOYEE_REQUEST_WITHOUT_FIRST_NAME} — the same with an empty first name, which the API
 *       rejects
 *   <li>{@link #DUPLICATE_EMPLOYEE_REQUEST} — {@code Late}: a new employee reusing the Employee Id of the
 *       {@code EMPLOYEE_REQUEST} journey data
 *   <li>{@link #PERSONAL_DETAILS_REQUEST} — {@code Late}: the {@code EMPLOYEE_REQUEST} journey data's names
 *       and Employee Id with unique Other Id and Driver's License Number values
 *   <li>{@link #JOB_TITLE_REQUEST} — a new job title with a unique name
 *   <li>{@link #SYSTEM_USER_REQUEST} — an enabled ESS user with a unique username; its employee is set by
 *       {@code SYSTEM_USER_API_PRECONDITION}
 *   <li>{@link #WEAK_PASSWORD_USER_REQUEST} — {@code Late}: a user for the employee created earlier in the
 *       test, with a password the API rejects as too weak
 *   <li>{@link #SYSTEM_USER_LOGIN} — {@code Late}: UI login details of the {@code SYSTEM_USER_REQUEST}
 *       journey data
 *   <li>{@link #SKILL_REQUEST}, {@link #SECOND_SKILL_REQUEST} — a new skill with a unique name
 *   <li>{@link #SKILL_UPDATE_REQUEST} — {@code Late}: the name of the latest skill created in the test with
 *       a new, unique description; it can only be built once that skill exists
 * </ul>
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum DataCreator implements DataForge<DataCreator> {

   EMPLOYEE(DataCreatorFunctions::createEmployee),
   SECOND_EMPLOYEE(DataCreatorFunctions::createEmployee),
   SELECTED_EMPLOYEE_ROW(DataCreatorFunctions::createSelectedEmployeeRow),
   PERSONAL_DETAILS(DataCreatorFunctions::createPersonalDetails),
   JOB_TITLE(DataCreatorFunctions::createJobTitle),
   SECOND_JOB_TITLE(DataCreatorFunctions::createJobTitle),
   ADMIN_WRONG_PASSWORD(DataCreatorFunctions::createAdminWithWrongPassword),
   EMPLOYEE_LOGIN(DataCreatorFunctions::createEmployeeLogin),
   JOB_DESCRIPTION(DataCreatorFunctions::createJobDescription),
   DUPLICATE_EMPLOYEE(DataCreatorFunctions::createDuplicateEmployee),
   EMPLOYEE_REQUEST(DataCreatorFunctions::createEmployeeRequest),
   EMPLOYEE_REQUEST_WITHOUT_FIRST_NAME(DataCreatorFunctions::createEmployeeRequestWithoutFirstName),
   DUPLICATE_EMPLOYEE_REQUEST(DataCreatorFunctions::createDuplicateEmployeeRequest),
   PERSONAL_DETAILS_REQUEST(DataCreatorFunctions::createPersonalDetailsRequest),
   JOB_TITLE_REQUEST(DataCreatorFunctions::createJobTitleRequest),
   SYSTEM_USER_REQUEST(DataCreatorFunctions::createSystemUserRequest),
   WEAK_PASSWORD_USER_REQUEST(DataCreatorFunctions::createWeakPasswordUserRequest),
   SYSTEM_USER_LOGIN(DataCreatorFunctions::createSystemUserLogin),
   SKILL_REQUEST(DataCreatorFunctions::createSkillRequest),
   SECOND_SKILL_REQUEST(DataCreatorFunctions::createSkillRequest),
   SKILL_UPDATE_REQUEST(DataCreatorFunctions::createSkillUpdateRequest);

   public static final class Data {

      public static final String EMPLOYEE = "EMPLOYEE";
      public static final String SECOND_EMPLOYEE = "SECOND_EMPLOYEE";
      public static final String SELECTED_EMPLOYEE_ROW = "SELECTED_EMPLOYEE_ROW";
      public static final String PERSONAL_DETAILS = "PERSONAL_DETAILS";
      public static final String JOB_TITLE = "JOB_TITLE";
      public static final String SECOND_JOB_TITLE = "SECOND_JOB_TITLE";
      public static final String ADMIN_WRONG_PASSWORD = "ADMIN_WRONG_PASSWORD";
      public static final String EMPLOYEE_LOGIN = "EMPLOYEE_LOGIN";
      public static final String JOB_DESCRIPTION = "JOB_DESCRIPTION";
      public static final String DUPLICATE_EMPLOYEE = "DUPLICATE_EMPLOYEE";
      public static final String EMPLOYEE_REQUEST = "EMPLOYEE_REQUEST";
      public static final String EMPLOYEE_REQUEST_WITHOUT_FIRST_NAME = "EMPLOYEE_REQUEST_WITHOUT_FIRST_NAME";
      public static final String DUPLICATE_EMPLOYEE_REQUEST = "DUPLICATE_EMPLOYEE_REQUEST";
      public static final String PERSONAL_DETAILS_REQUEST = "PERSONAL_DETAILS_REQUEST";
      public static final String JOB_TITLE_REQUEST = "JOB_TITLE_REQUEST";
      public static final String SYSTEM_USER_REQUEST = "SYSTEM_USER_REQUEST";
      public static final String WEAK_PASSWORD_USER_REQUEST = "WEAK_PASSWORD_USER_REQUEST";
      public static final String SYSTEM_USER_LOGIN = "SYSTEM_USER_LOGIN";
      public static final String SKILL_REQUEST = "SKILL_REQUEST";
      public static final String SECOND_SKILL_REQUEST = "SECOND_SKILL_REQUEST";
      public static final String SKILL_UPDATE_REQUEST = "SKILL_UPDATE_REQUEST";

      private Data() {
      }

   }

   private final Late<Object> createDataFunction;

   DataCreator(final Late<Object> createDataFunction) {
      this.createDataFunction = createDataFunction;
   }

   @Override
   public Late<Object> dataCreator() {
      return createDataFunction;
   }

   @Override
   public DataCreator enumImpl() {
      return this;
   }

}
