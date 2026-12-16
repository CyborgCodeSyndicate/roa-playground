package io.cyborgcode.playground.api;

import io.cyborgcode.playground.api.authentication.AdminAuth;
import io.cyborgcode.playground.api.authentication.AppAuth;
import io.cyborgcode.playground.api.dto.request.CreateEmployeeDto;
import io.cyborgcode.playground.data.cleaner.DataCleaner;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.data.test_data.Data;
import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.api.annotations.AuthenticateViaApi;
import io.cyborgcode.roa.api.core.Endpoint;
import io.cyborgcode.roa.framework.annotation.Craft;
import io.cyborgcode.roa.framework.annotation.Journey;
import io.cyborgcode.roa.framework.annotation.JourneyData;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.validator.core.Assertion;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;

import static io.cyborgcode.playground.api.AppEndpoints.GET_PERSONAL_DETAILS;
import static io.cyborgcode.playground.api.AppEndpoints.SEARCH_EMPLOYEES;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.LAST_LISTED_EMPLOYEE_NUMBER;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.LISTED_EMPLOYEES;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.LISTED_EMPLOYEE_COUNT;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.LISTED_EMPLOYEE_IDS;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.LISTED_EMPLOYEE_LAST_NAME;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.LISTED_EMPLOYEE_MIDDLE_NAME;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.LISTED_EMPLOYEE_NUMBER;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.LISTED_EMPLOYEE_NUMBERS;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.LISTED_EMPLOYEE_TERMINATION_ID;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.LISTED_TERMINATION_IDS;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.TOTAL;
import static io.cyborgcode.playground.api.extractors.StoredResponses.createdEmployee;
import static io.cyborgcode.playground.base.Rings.RING_OF_API;
import static io.cyborgcode.playground.data.constants.AssertionMessages.NEW_EMPLOYEE_NOT_TERMINATED;
import static io.cyborgcode.playground.data.constants.PathVariables.EMP_NUMBER;
import static io.cyborgcode.playground.data.constants.QueryParams.ASCENDING;
import static io.cyborgcode.playground.data.constants.QueryParams.BY_EMPLOYEE_NUMBER;
import static io.cyborgcode.playground.data.constants.QueryParams.LIMIT;
import static io.cyborgcode.playground.data.constants.QueryParams.NAME_OR_ID;
import static io.cyborgcode.playground.data.constants.QueryParams.OFFSET;
import static io.cyborgcode.playground.data.constants.QueryParams.SORT_FIELD;
import static io.cyborgcode.playground.data.constants.QueryParams.SORT_ORDER;
import static io.cyborgcode.playground.data.constants.TestConstants.Api.PAGE_SIZE;
import static io.cyborgcode.playground.data.constants.TestConstants.Retry.RETRY_INTERVAL;
import static io.cyborgcode.playground.data.constants.TestConstants.Retry.RETRY_TIMEOUT;
import static io.cyborgcode.playground.data.constants.TestConstants.Tags.SHARED;
import static io.cyborgcode.playground.preconditions.Preconditions.Data.EMPLOYEE_API_PRECONDITION;
import static io.cyborgcode.roa.api.retry.RetryConditionApi.responseFieldNonNull;
import static io.cyborgcode.roa.api.retry.RetryConditionApi.statusEquals;
import static io.cyborgcode.roa.api.storage.DataExtractorsApi.responseBodyExtraction;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.BODY;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.framework.storage.StorageKeysTest.PRE_ARGUMENTS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.ALL_NOT_NULL;
import static io.cyborgcode.roa.validator.core.AssertionTypes.ALL_NULL;
import static io.cyborgcode.roa.validator.core.AssertionTypes.BETWEEN;
import static io.cyborgcode.roa.validator.core.AssertionTypes.CONTAINS_ANY;
import static io.cyborgcode.roa.validator.core.AssertionTypes.EMPTY;
import static io.cyborgcode.roa.validator.core.AssertionTypes.ENDS_WITH;
import static io.cyborgcode.roa.validator.core.AssertionTypes.EQUALS_IGNORE_CASE;
import static io.cyborgcode.roa.validator.core.AssertionTypes.GREATER_THAN;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS_NULL;
import static io.cyborgcode.roa.validator.core.AssertionTypes.LENGTH;
import static io.cyborgcode.roa.validator.core.AssertionTypes.LESS_THAN;
import static io.cyborgcode.roa.validator.core.AssertionTypes.NOT;
import static io.cyborgcode.roa.validator.core.AssertionTypes.NOT_EMPTY;
import static io.cyborgcode.roa.validator.core.AssertionTypes.STARTS_WITH;
import static io.cyborgcode.roa.validator.registry.AssertionRegistry.getValidator;
import static org.apache.http.HttpStatus.SC_OK;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Search behaviour of the PIM employee list endpoint ({@code GET /pim/employees}).
 *
 * <p>Besides the search itself, these tests exercise ROA's core assertion types on response bodies:
 * collection checks ({@code EMPTY}, {@code NOT_EMPTY}, {@code ALL_NULL}, {@code ALL_NOT_NULL}, {@code CONTAINS_ANY}),
 * number ranges ({@code BETWEEN}, {@code LESS_THAN}), string checks ({@code STARTS_WITH},
 * {@code ENDS_WITH}, {@code EQUALS_IGNORE_CASE}, {@code LENGTH}) and {@code NOT}. A JSON {@code null} is
 * checked with the registered {@code IS_NULL} validator from {@code AssertionRegistry.getValidator}.
 *
 * <p>Paging reads the list sorted by employee number with {@code limit} and {@code offset}, so employees
 * that other tests add meanwhile land after the pages already read. Pages hold two employees because the
 * seed data alone may fill only a few pages. Waiting for a new employee uses ROA's
 * {@code RetryConditionApi.statusEquals} and {@code responseFieldNonNull}.
 *
 * <p>Employees are created by {@code EMPLOYEE_API_PRECONDITION} and removed by the
 * {@code DELETE_CREATED_EMPLOYEES} ripper.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@API
@DisplayName("PIM employee search API")
class EmployeeSearchApiTests extends BaseQuest {

   private static final int FIRST = 0;
   private static final int AT_MOST_ONE = 2;
   private static final int NO_MIDDLE_NAME = 0;
   private static final int SMALL_PAGE = 2;
   private static final int FAR_PAST_THE_END = 1000;

   @Test
   @Tag(SHARED)
   @Regression
   @Description("A page of the employee list holds at most the requested number of current employees")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   void searchEmployees_firstPage_listsCurrentEmployeesWithinLimit(Quest quest) {
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  SEARCH_EMPLOYEES.withQueryParam(LIMIT, PAGE_SIZE),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(BODY).key(LISTED_EMPLOYEE_COUNT.getJsonPath())
                        .type(BETWEEN).expected(List.of(1, PAGE_SIZE)).soft(true).build(),
                  Assertion.builder().target(BODY).key(LISTED_EMPLOYEE_NUMBERS.getJsonPath())
                        .type(ALL_NOT_NULL).expected(true).soft(true).build(),
                  Assertion.builder().target(BODY).key(LISTED_TERMINATION_IDS.getJsonPath())
                        .type(ALL_NULL).expected(true).soft(true).build())
            .complete();
   }

   @Test
   @Tag(SHARED)
   @Regression
   @Description("Searching for an Employee Id nobody has lists no employees")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   void searchEmployees_unusedEmployeeId_listsNothing(Quest quest,
         @Craft(model = DataCreator.Data.EMPLOYEE_REQUEST) CreateEmployeeDto notCreated) {
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  SEARCH_EMPLOYEES.withQueryParam(NAME_OR_ID, notCreated.getEmployeeId()),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(BODY).key(LISTED_EMPLOYEES.getJsonPath())
                        .type(EMPTY).expected(true).soft(true).build(),
                  Assertion.builder().target(BODY).key(TOTAL.getJsonPath())
                        .type(IS).expected(0).soft(true).build())
            .complete();
   }

   @Test
   @Regression
   @Description("Searching by the unique end of a last name finds the new employee, current and without a "
         + "middle name")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   @Journey(value = EMPLOYEE_API_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.EMPLOYEE_REQUEST)})
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void searchEmployees_partOfLastName_findsNewEmployee(Quest quest) {
      CreateEmployeeDto employee = retrieve(PRE_ARGUMENTS, DataCreator.EMPLOYEE_REQUEST, CreateEmployeeDto.class);
      String uniquePart = employee.getLastName().substring(Data.testData().employeeLastName().length());
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  SEARCH_EMPLOYEES.withQueryParam(NAME_OR_ID, uniquePart),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(BODY).key(TOTAL.getJsonPath())
                        .type(LESS_THAN).expected(AT_MOST_ONE).soft(true).build(),
                  Assertion.builder().target(BODY).key(LISTED_EMPLOYEES.getJsonPath())
                        .type(NOT_EMPTY).expected(true).soft(true).build(),
                  Assertion.builder().target(BODY).key(LISTED_EMPLOYEE_IDS.getJsonPath())
                        .type(CONTAINS_ANY).expected(List.of(employee.getEmployeeId())).soft(true).build(),
                  Assertion.builder().target(BODY).key(LISTED_EMPLOYEE_LAST_NAME.getJsonPath(FIRST))
                        .type(STARTS_WITH).expected(Data.testData().employeeLastName()).soft(true).build(),
                  Assertion.builder().target(BODY).key(LISTED_EMPLOYEE_LAST_NAME.getJsonPath(FIRST))
                        .type(ENDS_WITH).expected(uniquePart).soft(true).build(),
                  Assertion.builder().target(BODY).key(LISTED_EMPLOYEE_MIDDLE_NAME.getJsonPath(FIRST))
                        .type(LENGTH).expected(NO_MIDDLE_NAME).soft(true).build())
            .validate(() -> assertTrue(getValidator(IS_NULL).test(listedTerminationId(), true), NEW_EMPLOYEE_NOT_TERMINATED))
            .complete();
   }

   @Test
   @Regression
   @Description("Searching by a last name in capitals finds the employee, whose name stays stored as entered")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   @Journey(value = EMPLOYEE_API_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.EMPLOYEE_REQUEST)})
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void searchEmployees_lastNameInCapitals_ignoresCase(Quest quest) {
      CreateEmployeeDto employee = retrieve(PRE_ARGUMENTS, DataCreator.EMPLOYEE_REQUEST, CreateEmployeeDto.class);
      String capitals = employee.getLastName().toUpperCase(Locale.ROOT);
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  SEARCH_EMPLOYEES.withQueryParam(NAME_OR_ID, capitals),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(BODY).key(TOTAL.getJsonPath()).type(IS).expected(1).soft(true).build(),
                  Assertion.builder().target(BODY).key(LISTED_EMPLOYEE_LAST_NAME.getJsonPath(FIRST))
                        .type(EQUALS_IGNORE_CASE).expected(capitals).soft(true).build(),
                  Assertion.builder().target(BODY).key(LISTED_EMPLOYEE_LAST_NAME.getJsonPath(FIRST))
                        .type(NOT).expected(capitals).soft(true).build())
            .complete();
   }

   @Test
   @Regression
   @Description("The next page of employees, sorted oldest first, starts after the previous page, and a page "
         + "past the last employee lists nothing")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   void searchEmployees_nextPage_continuesAfterPreviousPage(Quest quest) {
      quest
            .use(RING_OF_API)
            .request(employeePage(FIRST));
      Integer lastOnFirstPage = retrieve(
            responseBodyExtraction(SEARCH_EMPLOYEES, LAST_LISTED_EMPLOYEE_NUMBER.getJsonPath()), Integer.class);
      Integer total = retrieve(responseBodyExtraction(SEARCH_EMPLOYEES, TOTAL.getJsonPath()), Integer.class);
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  employeePage(SMALL_PAGE),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(BODY).key(LISTED_EMPLOYEE_COUNT.getJsonPath())
                        .type(BETWEEN).expected(List.of(1, SMALL_PAGE)).soft(true).build(),
                  Assertion.builder().target(BODY).key(LISTED_EMPLOYEE_NUMBER.getJsonPath(FIRST))
                        .type(GREATER_THAN).expected(lastOnFirstPage).soft(true).build())
            .requestAndValidate(
                  employeePage(total + FAR_PAST_THE_END),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(BODY).key(LISTED_EMPLOYEES.getJsonPath())
                        .type(EMPTY).expected(true).soft(true).build())
            .complete();
   }

   @Test
   @Regression
   @Description("A new employee's personal details answer 200 and its employee number is listed when searched "
         + "by Employee Id, waited for with retry conditions")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   @Journey(value = EMPLOYEE_API_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.EMPLOYEE_REQUEST)})
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void searchEmployees_newEmployee_readableOnceIndexed(Quest quest) {
      CreateEmployeeDto employee = retrieve(PRE_ARGUMENTS, DataCreator.EMPLOYEE_REQUEST, CreateEmployeeDto.class);
      Integer empNumber = createdEmployee().getEmpNumber();
      quest
            .use(RING_OF_API)
            .retryUntil(statusEquals(GET_PERSONAL_DETAILS.withPathParam(EMP_NUMBER, empNumber), SC_OK),
                  RETRY_TIMEOUT, RETRY_INTERVAL)
            .retryUntil(responseFieldNonNull(SEARCH_EMPLOYEES.withQueryParam(NAME_OR_ID, employee.getEmployeeId()),
                        LISTED_EMPLOYEE_NUMBER.getJsonPath(FIRST)),
                  RETRY_TIMEOUT, RETRY_INTERVAL)
            .requestAndValidate(
                  SEARCH_EMPLOYEES.withQueryParam(NAME_OR_ID, employee.getEmployeeId()),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(BODY).key(LISTED_EMPLOYEE_NUMBER.getJsonPath(FIRST))
                        .type(IS).expected(empNumber).soft(true).build())
            .complete();
   }

   /**
    * The first listed employee's termination id, read from the stored search response. ROA's body assertions
    * reject a path whose value is JSON {@code null}, so a null check reads the value and applies the
    * registered {@code IS_NULL} validator itself.
    */
   private Object listedTerminationId() {
      return retrieve(responseBodyExtraction(SEARCH_EMPLOYEES, LISTED_EMPLOYEE_TERMINATION_ID.getJsonPath(FIRST)),
            Object.class);
   }

   private Endpoint<AppEndpoints> employeePage(int offset) {
      return SEARCH_EMPLOYEES
            .withQueryParam(LIMIT, SMALL_PAGE)
            .withQueryParam(OFFSET, offset)
            .withQueryParam(SORT_FIELD, BY_EMPLOYEE_NUMBER)
            .withQueryParam(SORT_ORDER, ASCENDING);
   }

}
