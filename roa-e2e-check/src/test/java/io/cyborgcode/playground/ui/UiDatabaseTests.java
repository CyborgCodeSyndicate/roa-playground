package io.cyborgcode.playground.ui;

import io.cyborgcode.roa.db.annotations.DB;
import io.cyborgcode.roa.db.annotations.DbHook;
import io.cyborgcode.roa.db.query.QueryResponse;
import io.cyborgcode.roa.db.retry.RetryConditionDb;
import io.cyborgcode.roa.db.storage.StorageKeysDb;
import io.cyborgcode.roa.framework.annotation.Craft;
import io.cyborgcode.roa.framework.annotation.Journey;
import io.cyborgcode.roa.framework.annotation.JourneyData;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.ui.annotations.AuthenticateViaUi;
import io.cyborgcode.roa.ui.annotations.UI;
import io.cyborgcode.roa.validator.core.Assertion;
import io.cyborgcode.playground.base.RequiresDatabase;
import io.cyborgcode.playground.data.cleaner.DataCleaner;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.data.test_data.Data;
import io.cyborgcode.playground.db.hooks.DbHookFlows;
import io.cyborgcode.playground.db.queries.AppQueries.Params;
import io.cyborgcode.playground.ui.authentication.AdminCredentials;
import io.cyborgcode.playground.ui.authentication.AppUiLogin;
import io.cyborgcode.playground.ui.elements.Tables;
import io.cyborgcode.playground.ui.model.Employee;
import io.cyborgcode.playground.ui.model.JobTitle;
import io.cyborgcode.playground.ui.model.PersonalDetails;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.cyborgcode.playground.base.Rings.RING_OF_ADMIN;
import static io.cyborgcode.playground.base.Rings.RING_OF_DB;
import static io.cyborgcode.playground.base.Rings.RING_OF_EMPLOYEES;
import static io.cyborgcode.playground.base.Rings.RING_OF_JOB_DETAILS;
import static io.cyborgcode.playground.base.Rings.RING_OF_PERSONAL_DETAILS;
import static io.cyborgcode.playground.base.Rings.RING_OF_UI;
import static io.cyborgcode.playground.data.constants.TestConstants.Retry.RETRY_INTERVAL;
import static io.cyborgcode.playground.data.constants.TestConstants.Retry.RETRY_TIMEOUT;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.EMPLOYEE_FIRST_NAME;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.EMPLOYEE_LAST_NAME;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.EMPLOYEE_LICENSE_NUMBER;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.EMPLOYEE_OTHER_ID;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.NUMBER_OF_ROWS;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.USER_NAME;
import static io.cyborgcode.playground.db.queries.AppQueries.QUERY_DELETED_JOB_TITLE;
import static io.cyborgcode.playground.db.queries.AppQueries.QUERY_EMPLOYEE_BY_EMPLOYEE_ID;
import static io.cyborgcode.playground.db.queries.AppQueries.QUERY_JOB_CATEGORIES;
import static io.cyborgcode.playground.preconditions.Preconditions.Data.EMPLOYEE_IN_DB_PRECONDITION;
import static io.cyborgcode.playground.preconditions.Preconditions.Data.EMPLOYEE_PRECONDITION;
import static io.cyborgcode.playground.preconditions.Preconditions.Data.JOB_TITLE_PRECONDITION;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.NUMBER_ROWS;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.QUERY_RESULT;
import static io.cyborgcode.roa.framework.hooks.HookExecution.BEFORE;
import static io.cyborgcode.roa.framework.storage.StorageKeysTest.PRE_ARGUMENTS;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.EVERY_ROW_CONTAINS_VALUES;
import static io.cyborgcode.roa.ui.validator.UiTablesAssertionTarget.TABLE_VALUES;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;

/**
 * UI tests checked in the database: actions done in the browser, verified in the OrangeHRM tables.
 *
 * <p>They show the database features of ROA on this application:
 *
 * <ul>
 *   <li>{@code @DbHook} loading the seeded user once for the class, read with {@code hookData}
 *   <li>querying and validating rows with {@code RING_OF_DB} inside the test flow
 *   <li>a {@code @Journey} precondition that checks the database before the test body runs
 *   <li>{@code retryUntil} waiting for a row to reach the expected state
 *   <li>{@code @Ripper} cleanup that deletes the created rows with SQL
 * </ul>
 *
 * <p>The database is reached through an SSH tunnel; see {@link RequiresDatabase}.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@UI
@DB
@DbHook(when = BEFORE, type = DbHookFlows.Data.LOAD_SEED_USER)
@RequiresDatabase
@DisplayName("UI changes checked in the database")
class UiDatabaseTests extends BaseQuest {

   private static final String NAME_COLUMN = "name";
   private static final int FIRST_ROW = 0;

   @Test
   @Regression
   @Description("A new employee saved in the UI is stored in hs_hr_employee with its names")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES_FROM_DB})
   void addEmployee_validNames_storedInEmployeeTable(Quest quest,
         @Craft(model = DataCreator.Data.EMPLOYEE) Employee employee) {
      quest
            .use(RING_OF_EMPLOYEES)
            .addEmployee(employee)
            .validateEmployeeDetails(employee)
            .drop()
            .use(RING_OF_DB)
            .query(QUERY_EMPLOYEE_BY_EMPLOYEE_ID.withParam(Params.EMPLOYEE_ID, employee.getEmployeeId()))
            .validate(retrieve(StorageKeysDb.DB, QUERY_EMPLOYEE_BY_EMPLOYEE_ID, QueryResponse.class),
                  Assertion.builder()
                        .target(NUMBER_ROWS).key(NUMBER_OF_ROWS.getJsonPath())
                        .type(IS).expected(1)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(EMPLOYEE_FIRST_NAME.getJsonPath(FIRST_ROW))
                        .type(IS).expected(employee.getFirstName()).soft(true)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(EMPLOYEE_LAST_NAME.getJsonPath(FIRST_ROW))
                        .type(IS).expected(employee.getLastName()).soft(true)
                        .build())
            .complete();
   }

   @Test
   @Regression
   @Description("Other Id and Driver's License Number saved on Personal Details are stored on the employee's row")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @Journey(value = EMPLOYEE_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.EMPLOYEE)}, order = 1)
   @Journey(value = EMPLOYEE_IN_DB_PRECONDITION, order = 2)
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES_FROM_DB})
   void personalDetails_updateIds_storedInDatabase(Quest quest,
         @Craft(model = DataCreator.Data.PERSONAL_DETAILS) PersonalDetails details) {
      Employee employee = retrieve(PRE_ARGUMENTS, DataCreator.EMPLOYEE, Employee.class);
      quest
            .use(RING_OF_PERSONAL_DETAILS)
            .updatePersonalDetails(details)
            .drop()
            .use(RING_OF_DB)
            .queryAndValidate(QUERY_EMPLOYEE_BY_EMPLOYEE_ID.withParam(Params.EMPLOYEE_ID, employee.getEmployeeId()),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(EMPLOYEE_OTHER_ID.getJsonPath(FIRST_ROW))
                        .type(IS).expected(details.getOtherId()).soft(true)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(EMPLOYEE_LICENSE_NUMBER.getJsonPath(FIRST_ROW))
                        .type(IS).expected(details.getLicenseNumber()).soft(true)
                        .build())
            .complete();
   }

   @Test
   @Regression
   @Description("Deleting a job title from the Job Titles list only marks its row as deleted in ohrm_job_title")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @Journey(value = JOB_TITLE_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.JOB_TITLE)})
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_JOB_TITLES_FROM_DB})
   void jobTitle_deleteFromList_markedDeletedInDatabase(Quest quest) {
      JobTitle jobTitle = retrieve(PRE_ARGUMENTS, DataCreator.JOB_TITLE, JobTitle.class);
      quest
            .use(RING_OF_ADMIN)
            .deleteJobTitle(jobTitle)
            .drop()
            .use(RING_OF_DB)
            .retryUntil(
                  RetryConditionDb.queryReturnsRows(QUERY_DELETED_JOB_TITLE.withParam(Params.TITLE, jobTitle.getTitle())),
                  RETRY_TIMEOUT, RETRY_INTERVAL)
            .queryAndValidate(QUERY_DELETED_JOB_TITLE.withParam(Params.TITLE, jobTitle.getTitle()),
                  Assertion.builder()
                        .target(NUMBER_ROWS).key(NUMBER_OF_ROWS.getJsonPath())
                        .type(IS).expected(1)
                        .build())
            .complete();
   }

   @Test
   @Regression
   @Description("The seeded user loaded from the database by the class hook is listed in Admin users with its employee")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   void systemUsers_seedUserFromDatabase_listedWithEmployee(Quest quest) {
      QueryResponse seedUser = hookData(DbHookFlows.Data.SEED_USER_KEY, QueryResponse.class);
      quest
            .use(RING_OF_DB)
            .validate(seedUser,
                  Assertion.builder()
                        .target(NUMBER_ROWS).key(NUMBER_OF_ROWS.getJsonPath())
                        .type(IS).expected(1)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(USER_NAME.getJsonPath(FIRST_ROW))
                        .type(IS).expected(Data.testData().seedUserUsername()).soft(true)
                        .build())
            .drop()
            .use(RING_OF_ADMIN)
            .searchUsersByUsername(Data.testData().seedUserUsername())
            .drop()
            .use(RING_OF_UI)
            .table().validate(
                  Tables.SYSTEM_USERS,
                  Assertion.builder().target(TABLE_VALUES).type(EVERY_ROW_CONTAINS_VALUES)
                        .expected(List.of(Data.testData().seedUserUsername(), Data.testData().seedUserEmployeeName()))
                        .build())
            .complete();
   }

   @Test
   @Regression
   @Description("The Job Category select on an employee's Job tab offers exactly the categories in ohrm_job_category")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @Journey(value = EMPLOYEE_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.EMPLOYEE)})
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES_FROM_DB})
   void jobCategorySelect_onJobTab_offersEveryCategoryInDatabase(Quest quest) {
      quest
            .use(RING_OF_DB)
            .query(QUERY_JOB_CATEGORIES);
      List<String> categories = retrieve(StorageKeysDb.DB, QUERY_JOB_CATEGORIES, QueryResponse.class).getRows().stream()
            .map(row -> String.valueOf(row.get(NAME_COLUMN)))
            .toList();
      quest
            .use(RING_OF_JOB_DETAILS)
            .openJobTab()
            .validateJobCategoriesOffered(categories)
            .complete();
   }

}
