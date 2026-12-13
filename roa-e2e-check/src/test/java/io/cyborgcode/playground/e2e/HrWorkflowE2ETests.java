package io.cyborgcode.playground.e2e;

import io.cyborgcode.playground.api.authentication.AdminAuth;
import io.cyborgcode.playground.api.authentication.AppAuth;
import io.cyborgcode.playground.api.dto.request.CreateEmployeeDto;
import io.cyborgcode.playground.api.dto.request.CreateSystemUserDto;
import io.cyborgcode.playground.base.RequiresDatabase;
import io.cyborgcode.playground.data.cleaner.DataCleaner;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.db.queries.AppQueries.Params;
import io.cyborgcode.playground.ui.authentication.AdminCredentials;
import io.cyborgcode.playground.ui.authentication.AppUiLogin;
import io.cyborgcode.playground.ui.elements.Tables;
import io.cyborgcode.playground.ui.model.Employee;
import io.cyborgcode.playground.ui.model.JobTitle;
import io.cyborgcode.playground.ui.model.LoginUser;
import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.api.annotations.AuthenticateViaApi;
import io.cyborgcode.roa.db.annotations.DB;
import io.cyborgcode.roa.framework.annotation.Craft;
import io.cyborgcode.roa.framework.annotation.Journey;
import io.cyborgcode.roa.framework.annotation.JourneyData;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.annotation.Smoke;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.parameters.Late;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.ui.annotations.AuthenticateViaUi;
import io.cyborgcode.roa.ui.annotations.UI;
import io.cyborgcode.roa.validator.core.Assertion;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.cyborgcode.playground.api.AppEndpoints.SEARCH_EMPLOYEES;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.LISTED_EMPLOYEE_FIRST_NAME;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.LISTED_EMPLOYEE_LAST_NAME;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.TOTAL;
import static io.cyborgcode.playground.base.Rings.RING_OF_API;
import static io.cyborgcode.playground.base.Rings.RING_OF_DB;
import static io.cyborgcode.playground.base.Rings.RING_OF_EMPLOYEES;
import static io.cyborgcode.playground.base.Rings.RING_OF_LOGIN;
import static io.cyborgcode.playground.base.Rings.RING_OF_UI;
import static io.cyborgcode.playground.data.constants.Headers.COOKIE;
import static io.cyborgcode.playground.data.constants.QueryParams.NAME_OR_ID;
import static io.cyborgcode.playground.data.constants.TestConstants.Roles.ESS;
import static io.cyborgcode.playground.data.constants.TestConstants.Tags.SHARED;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.EMPLOYEE_FIRST_NAME;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.EMPLOYEE_LAST_NAME;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.JOB_TITLE_NAME;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.NUMBER_OF_ROWS;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.USER_EMPLOYEE_ID;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.USER_ROLE_NAME;
import static io.cyborgcode.playground.db.queries.AppQueries.QUERY_EMPLOYEE_BY_EMPLOYEE_ID;
import static io.cyborgcode.playground.db.queries.AppQueries.QUERY_EMPLOYEE_JOB_TITLE;
import static io.cyborgcode.playground.db.queries.AppQueries.QUERY_USER_WITH_ROLE;
import static io.cyborgcode.playground.preconditions.Preconditions.Data.EMPLOYEE_API_PRECONDITION;
import static io.cyborgcode.playground.preconditions.Preconditions.Data.EMPLOYEE_PRECONDITION;
import static io.cyborgcode.playground.preconditions.Preconditions.Data.JOB_TITLE_PRECONDITION;
import static io.cyborgcode.playground.preconditions.Preconditions.Data.SYSTEM_USER_API_PRECONDITION;
import static io.cyborgcode.playground.ui.authentication.SessionCookie.getSessionCookie;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.BODY;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.NUMBER_ROWS;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.QUERY_RESULT;
import static io.cyborgcode.roa.framework.storage.StorageKeysTest.PRE_ARGUMENTS;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.EVERY_ROW_CONTAINS_VALUES;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.TABLE_ROW_COUNT;
import static io.cyborgcode.roa.ui.validator.UiTablesAssertionTarget.TABLE_VALUES;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static org.apache.http.HttpStatus.SC_OK;

/**
 * End-to-end HR workflows across the browser, the REST API and the database.
 *
 * <p>Each test crosses all three layers: data set up in one layer is acted on in another and checked
 * in the third, for example a user created through the API who signs in through the browser and is
 * stored with the expected role.
 *
 * <p>The database is reached through an SSH tunnel; see {@link RequiresDatabase}.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@UI
@API
@DB
@RequiresDatabase
@DisplayName("HR workflows end to end")
class HrWorkflowE2ETests extends BaseQuest {

   private static final int FIRST = 0;

   @Test
   @Tag(SHARED)
   @Smoke
   @Regression
   @Description("An employee added in the UI is returned by the API and stored in hs_hr_employee")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void addEmployee_viaUi_returnedByApiAndStored(Quest quest,
         @Craft(model = DataCreator.Data.EMPLOYEE) Employee employee) {
      quest
            .use(RING_OF_EMPLOYEES)
            .addEmployee(employee)
            .drop()
            .use(RING_OF_API)
            .requestAndValidate(
                  SEARCH_EMPLOYEES.withQueryParam(NAME_OR_ID, employee.getEmployeeId())
                        .withHeader(COOKIE, getSessionCookie()),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(BODY).key(TOTAL.getJsonPath()).type(IS).expected(1).soft(true).build(),
                  Assertion.builder().target(BODY).key(LISTED_EMPLOYEE_FIRST_NAME.getJsonPath(FIRST))
                        .type(IS).expected(employee.getFirstName()).soft(true).build(),
                  Assertion.builder().target(BODY).key(LISTED_EMPLOYEE_LAST_NAME.getJsonPath(FIRST))
                        .type(IS).expected(employee.getLastName()).soft(true).build())
            .drop()
            .use(RING_OF_DB)
            .queryAndValidate(QUERY_EMPLOYEE_BY_EMPLOYEE_ID.withParam(Params.EMPLOYEE_ID, employee.getEmployeeId()),
                  Assertion.builder()
                        .target(NUMBER_ROWS).key(NUMBER_OF_ROWS.getJsonPath())
                        .type(IS).expected(1)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(EMPLOYEE_FIRST_NAME.getJsonPath(FIRST))
                        .type(IS).expected(employee.getFirstName()).soft(true)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(EMPLOYEE_LAST_NAME.getJsonPath(FIRST))
                        .type(IS).expected(employee.getLastName()).soft(true)
                        .build())
            .complete();
   }

   @Test
   @Regression
   @Description("A job title assigned on the Job tab is shown in the Employee List and stored on the employee's row")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @Journey(value = JOB_TITLE_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.JOB_TITLE)}, order = 1)
   @Journey(value = EMPLOYEE_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.EMPLOYEE)}, order = 2)
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES, DataCleaner.Data.DELETE_CREATED_JOB_TITLES_FROM_DB})
   void jobDetails_assignJobTitle_shownInListAndStored(Quest quest) {
      Employee employee = retrieve(PRE_ARGUMENTS, DataCreator.EMPLOYEE, Employee.class);
      JobTitle jobTitle = retrieve(PRE_ARGUMENTS, DataCreator.JOB_TITLE, JobTitle.class);
      quest
            .use(RING_OF_EMPLOYEES)
            .assignJobTitle(jobTitle)
            .searchByEmployeeId(employee.getEmployeeId())
            .drop()
            .use(RING_OF_UI)
            .table().validate(
                  Tables.EMPLOYEES,
                  Assertion.builder().target(TABLE_VALUES).type(TABLE_ROW_COUNT).expected(1).soft(true).build(),
                  Assertion.builder().target(TABLE_VALUES).type(EVERY_ROW_CONTAINS_VALUES)
                        .expected(List.of(employee.getEmployeeId(), jobTitle.getTitle()))
                        .soft(true).build())
            .drop()
            .use(RING_OF_DB)
            .queryAndValidate(QUERY_EMPLOYEE_JOB_TITLE.withParam(Params.EMPLOYEE_ID, employee.getEmployeeId()),
                  Assertion.builder()
                        .target(NUMBER_ROWS).key(NUMBER_OF_ROWS.getJsonPath())
                        .type(IS).expected(1)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(JOB_TITLE_NAME.getJsonPath(FIRST))
                        .type(IS).expected(jobTitle.getTitle()).soft(true)
                        .build())
            .complete();
   }

   @Test
   @Regression
   @Description("A user created through the API signs in through the browser and is stored with the ESS role")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   @Journey(value = EMPLOYEE_API_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.EMPLOYEE_REQUEST)}, order = 1)
   @Journey(value = SYSTEM_USER_API_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.SYSTEM_USER_REQUEST)}, order = 2)
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_USERS, DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void systemUser_createdViaApi_signsInViaUi(Quest quest,
         @Craft(model = DataCreator.Data.SYSTEM_USER_LOGIN) Late<LoginUser> login) {
      CreateEmployeeDto employee = retrieve(PRE_ARGUMENTS, DataCreator.EMPLOYEE_REQUEST, CreateEmployeeDto.class);
      CreateSystemUserDto user = retrieve(PRE_ARGUMENTS, DataCreator.SYSTEM_USER_REQUEST, CreateSystemUserDto.class);
      quest
            .use(RING_OF_LOGIN)
            .login(login.create())
            .validateSignedIn()
            .drop()
            .use(RING_OF_DB)
            .queryAndValidate(QUERY_USER_WITH_ROLE.withParam(Params.USERNAME, user.getUsername()),
                  Assertion.builder()
                        .target(NUMBER_ROWS).key(NUMBER_OF_ROWS.getJsonPath())
                        .type(IS).expected(1)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(USER_ROLE_NAME.getJsonPath(FIRST))
                        .type(IS).expected(ESS).soft(true)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(USER_EMPLOYEE_ID.getJsonPath(FIRST))
                        .type(IS).expected(employee.getEmployeeId()).soft(true)
                        .build())
            .complete();
   }

}
