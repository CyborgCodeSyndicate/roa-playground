package io.cyborgcode.playground.api;

import io.cyborgcode.playground.api.authentication.AdminAuth;
import io.cyborgcode.playground.api.authentication.AppAuth;
import io.cyborgcode.playground.api.dto.request.CreateEmployeeDto;
import io.cyborgcode.playground.api.dto.request.CreateJobTitleDto;
import io.cyborgcode.playground.api.dto.request.CreateSystemUserDto;
import io.cyborgcode.playground.api.dto.request.IdsDto;
import io.cyborgcode.playground.base.RequiresDatabase;
import io.cyborgcode.playground.data.cleaner.DataCleaner;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.db.queries.AppQueries.Params;
import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.api.annotations.AuthenticateViaApi;
import io.cyborgcode.roa.db.annotations.DB;
import io.cyborgcode.roa.db.retry.RetryConditionDb;
import io.cyborgcode.roa.framework.annotation.Journey;
import io.cyborgcode.roa.framework.annotation.JourneyData;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.validator.core.Assertion;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static io.cyborgcode.playground.api.AppEndpoints.CREATE_JOB_TITLE;
import static io.cyborgcode.playground.api.AppEndpoints.DELETE_JOB_TITLES;
import static io.cyborgcode.playground.api.AppEndpoints.SEARCH_SYSTEM_USERS;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.JOB_TITLE_ID;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.TOTAL;
import static io.cyborgcode.playground.base.Rings.RING_OF_API;
import static io.cyborgcode.playground.base.Rings.RING_OF_DB;
import static io.cyborgcode.playground.data.constants.QueryParams.USERNAME;
import static io.cyborgcode.playground.data.constants.TestConstants.Retry.RETRY_INTERVAL;
import static io.cyborgcode.playground.data.constants.TestConstants.Retry.RETRY_TIMEOUT;
import static io.cyborgcode.playground.data.constants.TestConstants.Roles.ESS;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.JOB_TITLE_DELETED;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.JOB_TITLE_DESCRIPTION;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.NUMBER_OF_ROWS;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.USER_DELETED;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.USER_EMPLOYEE_ID;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.USER_ROLE_NAME;
import static io.cyborgcode.playground.db.extractors.DbResponsesJsonPaths.USER_STATUS;
import static io.cyborgcode.playground.db.queries.AppQueries.QUERY_DELETED_JOB_TITLE;
import static io.cyborgcode.playground.db.queries.AppQueries.QUERY_JOB_TITLE_BY_TITLE;
import static io.cyborgcode.playground.db.queries.AppQueries.QUERY_USER_WITH_ROLE;
import static io.cyborgcode.playground.preconditions.Preconditions.Data.EMPLOYEE_API_PRECONDITION;
import static io.cyborgcode.playground.preconditions.Preconditions.Data.JOB_TITLE_API_PRECONDITION;
import static io.cyborgcode.playground.preconditions.Preconditions.Data.SYSTEM_USER_API_PRECONDITION;
import static io.cyborgcode.roa.api.storage.DataExtractorsApi.responseBodyExtraction;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.BODY;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.NUMBER_ROWS;
import static io.cyborgcode.roa.db.validator.DbAssertionTarget.QUERY_RESULT;
import static io.cyborgcode.roa.framework.storage.StorageKeysTest.PRE_ARGUMENTS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static org.apache.http.HttpStatus.SC_OK;

/**
 * Admin REST API tests (system users, job titles) checked in the database.
 *
 * <p>They show preconditions doing the API work with the test checking the result in the database,
 * {@code retryUntil} waiting for a row to change, and a database ripper
 * ({@code DELETE_CREATED_JOB_TITLES_FROM_DB}) that removes the row a soft delete leaves behind.
 *
 * <p>The database is reached through an SSH tunnel; see {@link RequiresDatabase}.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@API
@DB
@RequiresDatabase
@DisplayName("Admin API checked in the database")
class AdminApiDbTests extends BaseQuest {

   private static final int FIRST_ROW = 0;

   @Test
   @Regression
   @Description("A system user added through the API is stored enabled, with the ESS role and its employee")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   @Journey(value = EMPLOYEE_API_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.EMPLOYEE_REQUEST)}, order = 1)
   @Journey(value = SYSTEM_USER_API_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.SYSTEM_USER_REQUEST)}, order = 2)
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_USERS, DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void systemUser_createdViaApi_storedWithEssRole(Quest quest) {
      CreateEmployeeDto employee = retrieve(PRE_ARGUMENTS, DataCreator.EMPLOYEE_REQUEST, CreateEmployeeDto.class);
      CreateSystemUserDto user = retrieve(PRE_ARGUMENTS, DataCreator.SYSTEM_USER_REQUEST, CreateSystemUserDto.class);
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  SEARCH_SYSTEM_USERS.withQueryParam(USERNAME, user.getUsername()),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(BODY).key(TOTAL.getJsonPath()).type(IS).expected(1).soft(true).build())
            .drop()
            .use(RING_OF_DB)
            .queryAndValidate(QUERY_USER_WITH_ROLE.withParam(Params.USERNAME, user.getUsername()),
                  Assertion.builder()
                        .target(NUMBER_ROWS).key(NUMBER_OF_ROWS.getJsonPath())
                        .type(IS).expected(1)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(USER_ROLE_NAME.getJsonPath(FIRST_ROW))
                        .type(IS).expected(ESS).soft(true)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(USER_STATUS.getJsonPath(FIRST_ROW))
                        .type(IS).expected(true).soft(true)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(USER_DELETED.getJsonPath(FIRST_ROW))
                        .type(IS).expected(false).soft(true)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(USER_EMPLOYEE_ID.getJsonPath(FIRST_ROW))
                        .type(IS).expected(employee.getEmployeeId()).soft(true)
                        .build())
            .complete();
   }

   @Test
   @Regression
   @Description("A job title deleted through the API keeps its row in ohrm_job_title, marked as deleted")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   @Journey(value = JOB_TITLE_API_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.JOB_TITLE_REQUEST)})
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_JOB_TITLES_FROM_DB})
   void deleteJobTitle_viaApi_softDeletedInDatabase(Quest quest) {
      CreateJobTitleDto jobTitle = retrieve(PRE_ARGUMENTS, DataCreator.JOB_TITLE_REQUEST, CreateJobTitleDto.class);
      Integer jobTitleId = retrieve(responseBodyExtraction(CREATE_JOB_TITLE, JOB_TITLE_ID.getJsonPath()), Integer.class);
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  DELETE_JOB_TITLES,
                  IdsDto.of(jobTitleId),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build())
            .drop()
            .use(RING_OF_DB)
            .retryUntil(
                  RetryConditionDb.queryReturnsRows(QUERY_DELETED_JOB_TITLE.withParam(Params.TITLE, jobTitle.getTitle())),
                  RETRY_TIMEOUT, RETRY_INTERVAL)
            .queryAndValidate(QUERY_JOB_TITLE_BY_TITLE.withParam(Params.TITLE, jobTitle.getTitle()),
                  Assertion.builder()
                        .target(NUMBER_ROWS).key(NUMBER_OF_ROWS.getJsonPath())
                        .type(IS).expected(1)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(JOB_TITLE_DELETED.getJsonPath(FIRST_ROW))
                        .type(IS).expected(true).soft(true)
                        .build(),
                  Assertion.builder()
                        .target(QUERY_RESULT).key(JOB_TITLE_DESCRIPTION.getJsonPath(FIRST_ROW))
                        .type(IS).expected(jobTitle.getDescription()).soft(true)
                        .build())
            .complete();
   }

}
