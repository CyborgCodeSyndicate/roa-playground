package io.cyborgcode.playground.ui;

import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.framework.annotation.Craft;
import io.cyborgcode.roa.framework.annotation.Journey;
import io.cyborgcode.roa.framework.annotation.JourneyData;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.annotation.StaticTestData;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.ui.annotations.AuthenticateViaUi;
import io.cyborgcode.roa.ui.annotations.UI;
import io.cyborgcode.roa.validator.core.Assertion;
import io.cyborgcode.playground.api.authentication.UiSessionAuth;
import io.cyborgcode.playground.data.cleaner.DataCleaner;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.data.test_data.Data;
import io.cyborgcode.playground.data.test_data.StaticData;
import io.cyborgcode.playground.ui.authentication.AdminCredentials;
import io.cyborgcode.playground.ui.authentication.AppUiLogin;
import io.cyborgcode.playground.ui.elements.Tables;
import io.cyborgcode.playground.ui.model.Employee;
import io.cyborgcode.playground.ui.model.JobDescription;
import io.cyborgcode.playground.ui.model.JobTitle;
import io.qameta.allure.Description;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import javax.swing.text.html.HTML;

import static io.cyborgcode.playground.api.AppEndpoints.GET_JOB_TITLES;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.JOB_TITLE_DESCRIPTION_BY_TITLE;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.JOB_TITLE_TITLES;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.TOTAL;
import static io.cyborgcode.playground.base.Rings.RING_OF_ADMIN;
import static io.cyborgcode.playground.base.Rings.RING_OF_API;
import static io.cyborgcode.playground.base.Rings.RING_OF_UI;
import static io.cyborgcode.playground.data.constants.QueryParams.ALL_RECORDS;
import static io.cyborgcode.playground.data.constants.QueryParams.LIMIT;
import static io.cyborgcode.playground.data.constants.TestConstants.Tags.SHARED;
import static io.cyborgcode.playground.preconditions.Preconditions.Data.EMPLOYEE_PRECONDITION;
import static io.cyborgcode.playground.preconditions.Preconditions.Data.JOB_TITLE_PRECONDITION;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.BODY;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.framework.storage.DataExtractorsTest.staticTestData;
import static io.cyborgcode.roa.framework.storage.StorageKeysTest.PRE_ARGUMENTS;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.ALL_ROWS_ARE_UNIQUE;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.COLUMN_VALUES_ARE_UNIQUE;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.EVERY_ROW_CONTAINS_VALUES;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.ROW_CONTAINS_VALUES;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.TABLE_NOT_EMPTY;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.TABLE_ROW_COUNT;
import static io.cyborgcode.roa.ui.validator.UiTablesAssertionTarget.ROW_VALUES;
import static io.cyborgcode.roa.ui.validator.UiTablesAssertionTarget.TABLE_VALUES;
import static io.cyborgcode.roa.validator.core.AssertionTypes.CONTAINS_ALL;
import static io.cyborgcode.roa.validator.core.AssertionTypes.GREATER_THAN;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;

/**
 * Admin module tests: job titles, system users and work shift employees.
 *
 * <p>Besides the UI flows, the tests show checking a UI change through the REST API ring, signed in
 * with the session of a cached UI login ({@code cacheCredentials = true} and {@code UiSessionAuth}),
 * editing and reading table rows by their content, and reading environment values from
 * {@code @StaticTestData}. Work shift employees are chosen in a multi-value autocomplete, whose options
 * come from a server lookup of the typed name.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@UI
@API
@DisplayName("Admin module tests")
class AdminTests extends BaseQuest {

   private static final int USERNAME_COLUMN = 1;

   @Test
   @Regression
   @Description("A new job title is saved and listed with its description on the Job Titles page")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_JOB_TITLES})
   void jobTitle_addUnique_listedInJobTitles(Quest quest,
         @Craft(model = DataCreator.Data.JOB_TITLE) JobTitle jobTitle) {
      quest
            .use(RING_OF_ADMIN)
            .addJobTitle(jobTitle)
            .validateJobTitleListed(jobTitle)
            .complete();
   }

   @Test
   @Regression
   @Description("Searching system users by username lists only that account with its linked employee")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   void systemUsers_searchByUsername_showsLinkedEmployee(Quest quest) {
      quest
            .use(RING_OF_ADMIN)
            .searchUsersByUsername(Data.testData().seedUserUsername())
            .drop()
            .use(RING_OF_UI)
            .table().validate(
                  Tables.SYSTEM_USERS,
                  Assertion.builder().target(TABLE_VALUES).type(TABLE_ROW_COUNT).expected(1).soft(true).build(),
                  Assertion.builder().target(TABLE_VALUES).type(EVERY_ROW_CONTAINS_VALUES)
                        .expected(List.of(Data.testData().seedUserUsername(), Data.testData().seedUserEmployeeName()))
                        .soft(true).build())
            .validate().validateTextInField(HTML.Tag.DIV, Data.testData().seedUserEmployeeName(), true)
            .complete();
   }

   @Test
   @Tag(SHARED)
   @Regression
   @Description("Resetting a username search lists every system user again, the admin and the seeded user included")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @StaticTestData(StaticData.class)
   void systemUsers_resetSearch_listsEveryUser(Quest quest) {
      String adminUsername = retrieve(staticTestData(StaticData.ADMIN_USERNAME), String.class);
      String seedUsername = retrieve(staticTestData(StaticData.SEED_USERNAME), String.class);
      String seedEmployeeName = retrieve(staticTestData(StaticData.SEED_USER_EMPLOYEE_NAME), String.class);
      quest
            .use(RING_OF_ADMIN)
            .searchUsersByUsername(seedUsername)
            .resetUserSearch()
            .drop()
            .use(RING_OF_UI)
            .table().validate(
                  Tables.SYSTEM_USERS,
                  Assertion.builder().target(TABLE_VALUES).type(TABLE_NOT_EMPTY).expected(true).soft(true).build(),
                  Assertion.builder().target(TABLE_VALUES).type(ALL_ROWS_ARE_UNIQUE).expected(true).soft(true).build(),
                  Assertion.builder().target(TABLE_VALUES).type(COLUMN_VALUES_ARE_UNIQUE)
                        .expected(USERNAME_COLUMN).soft(true).build())
            .table().readRow(Tables.SYSTEM_USERS, List.of(adminUsername))
            .table().validate(
                  Tables.SYSTEM_USERS,
                  Assertion.builder().target(ROW_VALUES).type(ROW_CONTAINS_VALUES)
                        .expected(List.of(adminUsername)).soft(true).build())
            .table().readRow(Tables.SYSTEM_USERS, List.of(seedUsername))
            .table().validate(
                  Tables.SYSTEM_USERS,
                  Assertion.builder().target(ROW_VALUES).type(ROW_CONTAINS_VALUES)
                        .expected(List.of(seedUsername, seedEmployeeName)).soft(true).build())
            .complete();
   }

   @Test
   @Regression
   @Description("A job title saved in the UI is returned by the job titles API, called with the cached UI session")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class, cacheCredentials = true)
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_JOB_TITLES})
   void jobTitle_addViaUi_returnedByApi(Quest quest,
         @Craft(model = DataCreator.Data.JOB_TITLE) JobTitle jobTitle) {
      AdminCredentials admin = new AdminCredentials();
      quest
            .use(RING_OF_ADMIN)
            .addJobTitle(jobTitle)
            .drop()
            .use(RING_OF_API)
            .authenticate(admin.username(), admin.password(), UiSessionAuth.class)
            .requestAndValidate(
                  GET_JOB_TITLES.withQueryParam(LIMIT, ALL_RECORDS),
                  Assertion.builder().target(STATUS).type(IS).expected(HttpStatus.SC_OK).build(),
                  Assertion.builder().target(BODY).key(TOTAL.getJsonPath())
                        .type(GREATER_THAN).expected(0).soft(true).build(),
                  Assertion.builder().target(BODY).key(JOB_TITLE_TITLES.getJsonPath())
                        .type(CONTAINS_ALL).expected(List.of(jobTitle.getTitle())).soft(true).build(),
                  Assertion.builder().target(BODY).key(JOB_TITLE_DESCRIPTION_BY_TITLE.getJsonPath(jobTitle.getTitle()))
                        .type(IS).expected(jobTitle.getDescription()).soft(true).build())
            .complete();
   }

   @Test
   @Regression
   @Description("Editing a job title from its row in the Job Titles list saves the new description")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @Journey(value = JOB_TITLE_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.JOB_TITLE)})
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_JOB_TITLES})
   void jobTitle_editDescriptionFromList_showsNewDescription(Quest quest,
         @Craft(model = DataCreator.Data.JOB_DESCRIPTION) JobDescription description) {
      JobTitle jobTitle = retrieve(PRE_ARGUMENTS, DataCreator.JOB_TITLE, JobTitle.class);
      quest
            .use(RING_OF_ADMIN)
            .editJobTitleDescription(jobTitle, description)
            .validateJobTitleListed(jobTitle, description)
            .complete();
   }

   @Test
   @Tag(SHARED)
   @Regression
   @Description("Two employees chosen one after the other in a new work shift's Assigned Employees are both kept")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @Journey(value = EMPLOYEE_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.EMPLOYEE)}, order = 1)
   @Journey(value = EMPLOYEE_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.SECOND_EMPLOYEE)}, order = 2)
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void workShift_assignTwoEmployees_keepsBoth(Quest quest) {
      Employee first = retrieve(PRE_ARGUMENTS, DataCreator.EMPLOYEE, Employee.class);
      Employee second = retrieve(PRE_ARGUMENTS, DataCreator.SECOND_EMPLOYEE, Employee.class);
      quest
            .use(RING_OF_ADMIN)
            .openNewWorkShift()
            .assignWorkShiftEmployees(first, second)
            .validateWorkShiftEmployees(first, second)
            .complete();
   }

}
