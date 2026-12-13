package io.cyborgcode.playground.api;

import io.cyborgcode.playground.api.authentication.AdminAuth;
import io.cyborgcode.playground.api.authentication.AppAuth;
import io.cyborgcode.playground.api.dto.request.CreateEmployeeDto;
import io.cyborgcode.playground.api.dto.request.IdsDto;
import io.cyborgcode.playground.api.hooks.ApiHookFlows;
import io.cyborgcode.playground.data.cleaner.DataCleaner;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.data.test_data.Data;
import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.api.annotations.ApiHook;
import io.cyborgcode.roa.api.annotations.AuthenticateViaApi;
import io.cyborgcode.roa.api.retry.RetryConditionApi;
import io.cyborgcode.roa.framework.annotation.Craft;
import io.cyborgcode.roa.framework.annotation.Journey;
import io.cyborgcode.roa.framework.annotation.JourneyData;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.annotation.Smoke;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.parameters.Late;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.validator.core.Assertion;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.cyborgcode.playground.api.AppEndpoints.CREATE_EMPLOYEE;
import static io.cyborgcode.playground.api.AppEndpoints.DELETE_EMPLOYEES;
import static io.cyborgcode.playground.api.AppEndpoints.GET_PERSONAL_DETAILS;
import static io.cyborgcode.playground.api.AppEndpoints.SEARCH_EMPLOYEES;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.EMPLOYEE_FIRST_NAME;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.EMPLOYEE_ID;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.EMPLOYEE_LAST_NAME;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.EMPLOYEE_NUMBER;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.ERROR_INVALID_PARAMETERS;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.ERROR_MESSAGE;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.ERROR_STATUS;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.LISTED_EMPLOYEE_FIRST_NAME;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.LISTED_EMPLOYEE_ID;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.LISTED_EMPLOYEE_LAST_NAME;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.TOTAL;
import static io.cyborgcode.playground.api.extractors.StoredResponses.createdEmployee;
import static io.cyborgcode.playground.base.Rings.RING_OF_API;
import static io.cyborgcode.playground.data.constants.PathVariables.EMP_NUMBER;
import static io.cyborgcode.playground.data.constants.QueryParams.NAME_OR_ID;
import static io.cyborgcode.playground.data.constants.TestConstants.Api.EMPLOYEE_ID_FIELD;
import static io.cyborgcode.playground.data.constants.TestConstants.Api.EMP_NUMBER_FIELD;
import static io.cyborgcode.playground.data.constants.TestConstants.Api.FIRST_NAME_FIELD;
import static io.cyborgcode.playground.data.constants.TestConstants.Api.INVALID_PARAMETER;
import static io.cyborgcode.playground.data.constants.TestConstants.Retry.RETRY_INTERVAL;
import static io.cyborgcode.playground.data.constants.TestConstants.Retry.RETRY_TIMEOUT;
import static io.cyborgcode.playground.data.constants.TestConstants.Tags.SHARED;
import static io.cyborgcode.playground.preconditions.Preconditions.Data.EMPLOYEE_API_PRECONDITION;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.BODY;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.HEADER;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.framework.hooks.HookExecution.AFTER;
import static io.cyborgcode.roa.framework.hooks.HookExecution.BEFORE;
import static io.cyborgcode.roa.framework.storage.StorageKeysTest.PRE_ARGUMENTS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.CONTAINS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.CONTAINS_ALL;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.NOT_NULL;
import static io.restassured.http.ContentType.JSON;
import static org.apache.http.HttpHeaders.CONTENT_TYPE;
import static org.apache.http.HttpStatus.SC_OK;
import static org.apache.http.HttpStatus.SC_UNAUTHORIZED;
import static org.apache.http.HttpStatus.SC_UNPROCESSABLE_ENTITY;

/**
 * PIM employee REST API tests, without a browser.
 *
 * <p>They show:
 *
 * <ul>
 *   <li>{@code @AuthenticateViaApi} with {@code AppAuth}, which logs in through the login form and
 *       hands ROA the session cookie for every request
 *   <li>request bodies as {@code @Craft} DTOs, and a {@code Late} body built from a precondition's data
 *   <li>a REST precondition ({@code EMPLOYEE_API_PRECONDITION}) and API cleanup ({@code @Ripper})
 *   <li>a class-level {@code @ApiHook} that looks up the seeded employee once, read with {@code hookData},
 *       and an {@code AFTER} hook that fails the class if the tests left it unlisted or duplicated
 *   <li>status, header and body assertions, including OrangeHRM's validation errors
 *   <li>{@code retryUntil} with a {@code RetryConditionApi} condition, polling an endpoint until a
 *       response field has the expected value
 * </ul>
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@API
@ApiHook(when = BEFORE, type = ApiHookFlows.Data.LOAD_SEED_EMPLOYEE)
@ApiHook(when = AFTER, type = ApiHookFlows.Data.VERIFY_SEED_EMPLOYEE_LISTED)
@DisplayName("PIM employee API")
class EmployeeApiTests extends BaseQuest {

   private static final int FIRST = 0;

   @Test
   @Tag(SHARED)
   @Smoke
   @Regression
   @Description("POST /pim/employees adds the employee and returns it with its new empNumber")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void createEmployee_validPayload_returnsCreatedEmployee(Quest quest,
         @Craft(model = DataCreator.Data.EMPLOYEE_REQUEST) CreateEmployeeDto employee) {
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  CREATE_EMPLOYEE,
                  employee,
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(HEADER).key(CONTENT_TYPE)
                        .type(CONTAINS).expected(JSON.toString()).soft(true).build(),
                  Assertion.builder().target(BODY).key(EMPLOYEE_NUMBER.getJsonPath())
                        .type(NOT_NULL).expected(true).soft(true).build(),
                  Assertion.builder().target(BODY).key(EMPLOYEE_FIRST_NAME.getJsonPath())
                        .type(IS).expected(employee.getFirstName()).soft(true).build(),
                  Assertion.builder().target(BODY).key(EMPLOYEE_LAST_NAME.getJsonPath())
                        .type(IS).expected(employee.getLastName()).soft(true).build(),
                  Assertion.builder().target(BODY).key(EMPLOYEE_ID.getJsonPath())
                        .type(IS).expected(employee.getEmployeeId()).soft(true).build())
            .complete();
   }

   @Test
   @Regression
   @Description("An employee without a first name is rejected with 422 naming the firstName parameter")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void createEmployee_withoutFirstName_isRejected(Quest quest,
         @Craft(model = DataCreator.Data.EMPLOYEE_REQUEST_WITHOUT_FIRST_NAME) CreateEmployeeDto employee) {
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  CREATE_EMPLOYEE,
                  employee,
                  Assertion.builder().target(STATUS).type(IS).expected(SC_UNPROCESSABLE_ENTITY).build(),
                  Assertion.builder().target(BODY).key(ERROR_MESSAGE.getJsonPath())
                        .type(IS).expected(INVALID_PARAMETER).soft(true).build(),
                  Assertion.builder().target(BODY).key(ERROR_INVALID_PARAMETERS.getJsonPath())
                        .type(CONTAINS_ALL).expected(List.of(FIRST_NAME_FIELD)).soft(true).build())
            .complete();
   }

   @Test
   @Regression
   @Description("A second employee with an Employee Id already in use is rejected and the first one stays the only match")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   @Journey(value = EMPLOYEE_API_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.EMPLOYEE_REQUEST)})
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void createEmployee_duplicateEmployeeId_isRejected(Quest quest,
         @Craft(model = DataCreator.Data.DUPLICATE_EMPLOYEE_REQUEST) Late<CreateEmployeeDto> duplicate) {
      CreateEmployeeDto existing = retrieve(PRE_ARGUMENTS, DataCreator.EMPLOYEE_REQUEST, CreateEmployeeDto.class);
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  CREATE_EMPLOYEE,
                  duplicate.create(),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_UNPROCESSABLE_ENTITY).build(),
                  Assertion.builder().target(BODY).key(ERROR_INVALID_PARAMETERS.getJsonPath())
                        .type(CONTAINS_ALL).expected(List.of(EMPLOYEE_ID_FIELD)).soft(true).build())
            .requestAndValidate(
                  SEARCH_EMPLOYEES.withQueryParam(NAME_OR_ID, existing.getEmployeeId()),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(BODY).key(TOTAL.getJsonPath()).type(IS).expected(1).soft(true).build(),
                  Assertion.builder().target(BODY).key(LISTED_EMPLOYEE_LAST_NAME.getJsonPath(FIRST))
                        .type(IS).expected(existing.getLastName()).soft(true).build())
            .complete();
   }

   @Test
   @Regression
   @Description("Searching by the seeded employee's Employee Id returns exactly that employee")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   void searchEmployees_bySeedEmployeeId_returnsOnlyMatch(Quest quest) {
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  SEARCH_EMPLOYEES.withQueryParam(NAME_OR_ID, Data.testData().seedEmployeeId()),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(BODY).key(TOTAL.getJsonPath()).type(IS).expected(1).soft(true).build(),
                  Assertion.builder().target(BODY).key(LISTED_EMPLOYEE_ID.getJsonPath(FIRST))
                        .type(IS).expected(Data.testData().seedEmployeeId()).soft(true).build(),
                  Assertion.builder().target(BODY).key(LISTED_EMPLOYEE_FIRST_NAME.getJsonPath(FIRST))
                        .type(IS).expected(Data.testData().seedEmployeeFirstName()).soft(true).build(),
                  Assertion.builder().target(BODY).key(LISTED_EMPLOYEE_LAST_NAME.getJsonPath(FIRST))
                        .type(IS).expected(Data.testData().seedEmployeeLastName()).soft(true).build())
            .complete();
   }

   @Test
   @Regression
   @Description("The personal details of the seeded employee, found once by the class's API hook, hold its names")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   void personalDetails_seedEmployee_returnsNames(Quest quest) {
      Integer empNumber = hookData(ApiHookFlows.Data.SEED_EMPLOYEE_NUMBER_KEY, Integer.class);
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  GET_PERSONAL_DETAILS.withPathParam(EMP_NUMBER, empNumber),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(BODY).key(EMPLOYEE_NUMBER.getJsonPath())
                        .type(IS).expected(empNumber).soft(true).build(),
                  Assertion.builder().target(BODY).key(EMPLOYEE_ID.getJsonPath())
                        .type(IS).expected(Data.testData().seedEmployeeId()).soft(true).build(),
                  Assertion.builder().target(BODY).key(EMPLOYEE_FIRST_NAME.getJsonPath())
                        .type(IS).expected(Data.testData().seedEmployeeFirstName()).soft(true).build(),
                  Assertion.builder().target(BODY).key(EMPLOYEE_LAST_NAME.getJsonPath())
                        .type(IS).expected(Data.testData().seedEmployeeLastName()).soft(true).build())
            .complete();
   }

   @Test
   @Regression
   @Description("After DELETE /pim/employees the search stops finding the employee and its personal details are rejected")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   @Journey(value = EMPLOYEE_API_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.EMPLOYEE_REQUEST)})
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void deleteEmployee_viaApi_noLongerFound(Quest quest) {
      Integer empNumber = createdEmployee().getEmpNumber();
      CreateEmployeeDto employee = retrieve(PRE_ARGUMENTS, DataCreator.EMPLOYEE_REQUEST, CreateEmployeeDto.class);
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  DELETE_EMPLOYEES,
                  IdsDto.of(empNumber),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build())
            .retryUntil(
                  RetryConditionApi.responseFieldEqualsTo(
                        SEARCH_EMPLOYEES.withQueryParam(NAME_OR_ID, employee.getEmployeeId()), TOTAL.getJsonPath(), 0),
                  RETRY_TIMEOUT, RETRY_INTERVAL)
            .requestAndValidate(
                  GET_PERSONAL_DETAILS.withPathParam(EMP_NUMBER, empNumber),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_UNPROCESSABLE_ENTITY).build(),
                  Assertion.builder().target(BODY).key(ERROR_INVALID_PARAMETERS.getJsonPath())
                        .type(CONTAINS_ALL).expected(List.of(EMP_NUMBER_FIELD)).soft(true).build())
            .complete();
   }

   @Test
   @Regression
   @Description("Without a session the employee list answers 401")
   void searchEmployees_withoutSession_isUnauthorized(Quest quest) {
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  SEARCH_EMPLOYEES,
                  Assertion.builder().target(STATUS).type(IS).expected(SC_UNAUTHORIZED).build(),
                  Assertion.builder().target(BODY).key(ERROR_STATUS.getJsonPath())
                        .type(IS).expected(SC_UNAUTHORIZED).soft(true).build())
            .complete();
   }

}
