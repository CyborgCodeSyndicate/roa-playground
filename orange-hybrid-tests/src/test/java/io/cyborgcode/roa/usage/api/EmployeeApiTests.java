package io.cyborgcode.roa.usage.api;

import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.api.annotations.AuthenticateViaApi;
import io.cyborgcode.roa.framework.annotation.Craft;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.annotation.Smoke;
import io.cyborgcode.roa.framework.annotation.StaticTestData;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.parameters.Late;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.usage.api.authentication.AdminAuth;
import io.cyborgcode.roa.usage.api.authentication.AppAuth;
import io.cyborgcode.roa.usage.api.dto.request.CreateEmployeeDto;
import io.cyborgcode.roa.usage.common.data.cleaner.DataCleaner;
import io.cyborgcode.roa.usage.common.data.creator.DataCreator;
import io.cyborgcode.roa.usage.common.data.test_data.StaticData;
import io.cyborgcode.roa.validator.core.Assertion;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.cyborgcode.roa.api.validator.RestAssertionTarget.BODY;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.HEADER;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.framework.storage.DataExtractorsTest.staticTestData;
import static io.cyborgcode.roa.usage.api.AppEndpoints.CREATE_EMPLOYEE;
import static io.cyborgcode.roa.usage.api.AppEndpoints.SEARCH_EMPLOYEES;
import static io.cyborgcode.roa.usage.api.extractors.ApiResponsesJsonPaths.EMPLOYEE_FIRST_NAME;
import static io.cyborgcode.roa.usage.api.extractors.ApiResponsesJsonPaths.EMPLOYEE_ID;
import static io.cyborgcode.roa.usage.api.extractors.ApiResponsesJsonPaths.EMPLOYEE_LAST_NAME;
import static io.cyborgcode.roa.usage.api.extractors.ApiResponsesJsonPaths.EMPLOYEE_NUMBER;
import static io.cyborgcode.roa.usage.api.extractors.ApiResponsesJsonPaths.ERROR_INVALID_PARAMETERS;
import static io.cyborgcode.roa.usage.api.extractors.ApiResponsesJsonPaths.ERROR_MESSAGE;
import static io.cyborgcode.roa.usage.api.extractors.ApiResponsesJsonPaths.LISTED_EMPLOYEE_FIRST_NAME;
import static io.cyborgcode.roa.usage.api.extractors.ApiResponsesJsonPaths.LISTED_EMPLOYEE_ID;
import static io.cyborgcode.roa.usage.api.extractors.ApiResponsesJsonPaths.LISTED_EMPLOYEE_LAST_NAME;
import static io.cyborgcode.roa.usage.api.extractors.ApiResponsesJsonPaths.TOTAL;
import static io.cyborgcode.roa.usage.common.base.Rings.RING_OF_API;
import static io.cyborgcode.roa.usage.common.data.constants.QueryParams.NAME_OR_ID;
import static io.cyborgcode.roa.usage.common.data.constants.TestConstants.Api.EMPLOYEE_ID_FIELD;
import static io.cyborgcode.roa.usage.common.data.constants.TestConstants.Api.FIRST_NAME_FIELD;
import static io.cyborgcode.roa.usage.common.data.constants.TestConstants.Api.INVALID_PARAMETER;
import static io.cyborgcode.roa.validator.core.AssertionTypes.CONTAINS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.CONTAINS_ALL;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static io.cyborgcode.roa.validator.core.AssertionTypes.NOT_NULL;
import static io.restassured.http.ContentType.JSON;
import static org.apache.http.HttpHeaders.CONTENT_TYPE;
import static org.apache.http.HttpStatus.SC_OK;
import static org.apache.http.HttpStatus.SC_UNPROCESSABLE_ENTITY;

@API
@DisplayName("Employee directory")
class EmployeeApiTests extends BaseQuest {

   private static final int FIRST = 0;

   @Test
   @Smoke
   @Regression
   @Description("Adding an employee with a name and Employee Id returns the new employee with its own employee number")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void employee_add_returnsNewEmployee(Quest quest,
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
   @Description("An employee cannot be added without a first name")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void employee_addWithoutFirstName_isRefused(Quest quest,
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
   @Description("An Employee Id belongs to one employee only: a second employee with the same Id is refused")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void employee_addWithEmployeeIdInUse_isRefused(Quest quest,
         @Craft(model = DataCreator.Data.EMPLOYEE_REQUEST) CreateEmployeeDto employee,
         @Craft(model = DataCreator.Data.DUPLICATE_EMPLOYEE_REQUEST) Late<CreateEmployeeDto> duplicate) {
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  CREATE_EMPLOYEE,
                  employee,
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build())
            .requestAndValidate(
                  CREATE_EMPLOYEE,
                  duplicate.create(),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_UNPROCESSABLE_ENTITY).build(),
                  Assertion.builder().target(BODY).key(ERROR_INVALID_PARAMETERS.getJsonPath())
                        .type(CONTAINS_ALL).expected(List.of(EMPLOYEE_ID_FIELD)).soft(true).build())
            .requestAndValidate(
                  SEARCH_EMPLOYEES.withQueryParam(NAME_OR_ID, employee.getEmployeeId()),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(BODY).key(TOTAL.getJsonPath()).type(IS).expected(1).soft(true).build(),
                  Assertion.builder().target(BODY).key(LISTED_EMPLOYEE_LAST_NAME.getJsonPath(FIRST))
                        .type(IS).expected(employee.getLastName()).soft(true).build())
            .complete();
   }

   @Test
   @Regression
   @Description("Searching by Employee Id finds exactly that employee")
   @AuthenticateViaApi(credentials = AdminAuth.class, type = AppAuth.class)
   @StaticTestData(StaticData.class)
   void employee_searchByEmployeeId_findsOnlyThatEmployee(Quest quest) {
      String employeeId = retrieve(staticTestData(StaticData.SEED_EMPLOYEE_ID), String.class);
      quest
            .use(RING_OF_API)
            .requestAndValidate(
                  SEARCH_EMPLOYEES.withQueryParam(NAME_OR_ID, employeeId),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(BODY).key(TOTAL.getJsonPath()).type(IS).expected(1).soft(true).build(),
                  Assertion.builder().target(BODY).key(LISTED_EMPLOYEE_ID.getJsonPath(FIRST))
                        .type(IS).expected(employeeId).soft(true).build(),
                  Assertion.builder().target(BODY).key(LISTED_EMPLOYEE_FIRST_NAME.getJsonPath(FIRST))
                        .type(IS).expected(retrieve(staticTestData(StaticData.SEED_EMPLOYEE_FIRST_NAME), String.class))
                        .soft(true).build(),
                  Assertion.builder().target(BODY).key(LISTED_EMPLOYEE_LAST_NAME.getJsonPath(FIRST))
                        .type(IS).expected(retrieve(staticTestData(StaticData.SEED_EMPLOYEE_LAST_NAME), String.class))
                        .soft(true).build())
            .complete();
   }

}
