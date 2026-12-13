package io.cyborgcode.playground.ui;

import io.cyborgcode.roa.api.annotations.API;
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
import io.cyborgcode.roa.ui.annotations.InterceptRequests;
import io.cyborgcode.roa.ui.annotations.UI;
import io.cyborgcode.roa.validator.core.Assertion;
import io.cyborgcode.playground.data.cleaner.DataCleaner;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.data.test_data.Data;
import io.cyborgcode.playground.ui.authentication.AdminCredentials;
import io.cyborgcode.playground.ui.authentication.AppUiLogin;
import io.cyborgcode.playground.ui.elements.Tables;
import io.cyborgcode.playground.ui.interceptor.RequestsInterceptor;
import io.cyborgcode.playground.ui.model.Employee;
import io.cyborgcode.playground.ui.model.EmployeeLogin;
import io.cyborgcode.playground.ui.model.PersonalDetails;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.cyborgcode.playground.api.AppEndpoints.GET_PERSONAL_DETAILS;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.EMPLOYEE_FIRST_NAME;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.EMPLOYEE_ID;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.EMPLOYEE_LAST_NAME;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.EMPLOYEE_NUMBER;
import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.TOTAL;
import static io.cyborgcode.playground.base.Rings.RING_OF_ADMIN;
import static io.cyborgcode.playground.base.Rings.RING_OF_API;
import static io.cyborgcode.playground.base.Rings.RING_OF_EMPLOYEES;
import static io.cyborgcode.playground.base.Rings.RING_OF_PERSONAL_DETAILS;
import static io.cyborgcode.playground.base.Rings.RING_OF_UI;
import static io.cyborgcode.playground.data.constants.AssertionMessages.SEARCH_RESPONSE_LISTS_ONE;
import static io.cyborgcode.playground.data.constants.Headers.COOKIE;
import static io.cyborgcode.playground.data.constants.PathVariables.EMP_NUMBER;
import static io.cyborgcode.playground.data.constants.TestConstants.Tags.INTERCEPTION;
import static io.cyborgcode.playground.data.constants.TestConstants.Tags.SHARED;
import static io.cyborgcode.playground.data.extractor.DataExtractorFunctions.createdRecordField;
import static io.cyborgcode.playground.preconditions.Preconditions.Data.EMPLOYEE_PRECONDITION;
import static io.cyborgcode.playground.ui.authentication.SessionCookie.getSessionCookie;
import static io.cyborgcode.playground.ui.elements.RadioFields.GENDER_FEMALE;
import static io.cyborgcode.playground.ui.elements.RadioFields.GENDER_MALE;
import static io.cyborgcode.playground.ui.interceptor.RequestsInterceptor.INTERCEPT_EMPLOYEES;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.BODY;
import static io.cyborgcode.roa.api.validator.RestAssertionTarget.STATUS;
import static io.cyborgcode.roa.framework.storage.StorageKeysTest.PRE_ARGUMENTS;
import static io.cyborgcode.roa.ui.storage.DataExtractorsUi.responseBodyExtraction;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.EVERY_ROW_CONTAINS_VALUES;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.TABLE_ROW_COUNT;
import static io.cyborgcode.roa.ui.validator.UiTablesAssertionTarget.TABLE_VALUES;
import static io.cyborgcode.roa.validator.core.AssertionTypes.IS;
import static org.apache.http.HttpStatus.SC_OK;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * PIM employee tests: adding, finding, editing and deleting employees.
 *
 * <p>Tests that create an employee declare {@code DELETE_CREATED_EMPLOYEES}, which removes it through
 * the API after the test, also when the test fails. Tests that create more kinds of records list
 * one cleaner per kind.
 *
 * <p>{@code addEmployee_interceptedResponse_returnsEmployeeViaApi} shows {@code @InterceptRequests}: the
 * browser's REST responses are recorded during the test, checked with {@code interceptor()} and read
 * with a data extractor. {@code employeeList_searchByEmployeeId_listsOnlyMatch} reads the recorded search
 * response with ROA's {@code DataExtractorsUi.responseBodyExtraction}.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@UI
@API
@DisplayName("PIM employee tests")
class EmployeeTests extends BaseQuest {

   private static final int SUCCESS_STATUS_PREFIX = 2;

   @Test
   @Regression
   @Description("A new employee is saved and its Personal Details page shows the entered name and Employee Id")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void addEmployee_validNames_opensPersonalDetails(Quest quest,
         @Craft(model = DataCreator.Data.EMPLOYEE) Employee employee) {
      quest
            .use(RING_OF_EMPLOYEES)
            .addEmployee(employee)
            .validateEmployeeDetails(employee)
            .complete();
   }

   @Test
   @Tag(SHARED)
   @Tag(INTERCEPTION)
   @Smoke
   @Regression
   @Description("Saving a new employee in the UI sends POST /pim/employees; the empNumber in its intercepted "
         + "response opens the employee's personal details through the API")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @InterceptRequests(requestUrlSubStrings = {RequestsInterceptor.Data.INTERCEPT_EMPLOYEES})
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void addEmployee_interceptedResponse_returnsEmployeeViaApi(Quest quest,
         @Craft(model = DataCreator.Data.EMPLOYEE) Employee employee) {
      quest
            .use(RING_OF_EMPLOYEES)
            .addEmployee(employee)
            .validateEmployeeDetails(employee)
            .drop()
            .use(RING_OF_UI)
            .interceptor().validateResponseHaveStatus(INTERCEPT_EMPLOYEES.getEndpointSubString(), SUCCESS_STATUS_PREFIX, true)
            .drop()
            .use(RING_OF_API)
            .requestAndValidate(
                  GET_PERSONAL_DETAILS.withPathParam(EMP_NUMBER, interceptedEmpNumber())
                        .withHeader(COOKIE, getSessionCookie()),
                  Assertion.builder().target(STATUS).type(IS).expected(SC_OK).build(),
                  Assertion.builder().target(BODY).key(EMPLOYEE_ID.getJsonPath())
                        .type(IS).expected(employee.getEmployeeId()).soft(true).build(),
                  Assertion.builder().target(BODY).key(EMPLOYEE_FIRST_NAME.getJsonPath())
                        .type(IS).expected(employee.getFirstName()).soft(true).build(),
                  Assertion.builder().target(BODY).key(EMPLOYEE_LAST_NAME.getJsonPath())
                        .type(IS).expected(employee.getLastName()).soft(true).build())
            .complete();
   }

   @Test
   @Regression
   @Description("Saving a new employee without names is refused and both name fields are marked required")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   void addEmployee_emptyNames_flagsRequiredNames(Quest quest) {
      quest
            .use(RING_OF_EMPLOYEES)
            .submitEmployeeWithoutNames()
            .validateNamesRequired()
            .complete();
   }

   @Test
   @Tag(INTERCEPTION)
   @Regression
   @Description("Searching the Employee List by Employee Id lists only that employee with its supervisor, "
         + "and so does the search response the page received")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @InterceptRequests(requestUrlSubStrings = {RequestsInterceptor.Data.INTERCEPT_EMPLOYEES})
   void employeeList_searchByEmployeeId_listsOnlyMatch(Quest quest) {
      quest
            .use(RING_OF_EMPLOYEES)
            .searchByEmployeeId(Data.testData().seedEmployeeId())
            .drop()
            .use(RING_OF_UI)
            .table().validate(
                  Tables.EMPLOYEES,
                  Assertion.builder().target(TABLE_VALUES).type(TABLE_ROW_COUNT).expected(1).soft(true).build(),
                  Assertion.builder().target(TABLE_VALUES).type(EVERY_ROW_CONTAINS_VALUES)
                        .expected(List.of(
                              Data.testData().seedEmployeeId(),
                              Data.testData().seedEmployeeFirstName(),
                              Data.testData().seedEmployeeLastName(),
                              Data.testData().seedEmployeeSupervisor()))
                        .soft(true).build())
            .validate(() -> assertEquals(1, interceptedSearchTotal(), SEARCH_RESPONSE_LISTS_ONE))
            .complete();
   }

   @Test
   @Regression
   @Description("Other Id and Driver's License Number saved on Personal Details are still shown after a reload")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @Journey(value = EMPLOYEE_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.EMPLOYEE)})
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void personalDetails_updateIds_persistAfterReload(Quest quest,
         @Craft(model = DataCreator.Data.PERSONAL_DETAILS) PersonalDetails details) {
      quest
            .use(RING_OF_PERSONAL_DETAILS)
            .updatePersonalDetails(details)
            .validatePersonalDetailsAfterReload(details)
            .complete();
   }

   @Test
   @Tag(SHARED)
   @Regression
   @Description("The gender chosen on Personal Details is still chosen after a reload, and the other one is not")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @Journey(value = EMPLOYEE_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.EMPLOYEE)})
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void personalDetails_chooseGender_persistsAfterReload(Quest quest) {
      quest
            .use(RING_OF_PERSONAL_DETAILS)
            .updateGender(GENDER_FEMALE)
            .validateGenderAfterReload(GENDER_FEMALE, GENDER_MALE)
            .complete();
   }

   @Test
   @Regression
   @Description("Deleting an employee after confirming the dialog removes it from the Employee List")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @Journey(value = EMPLOYEE_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.EMPLOYEE)})
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void deleteEmployee_confirmDialog_removesFromList(Quest quest) {
      Employee employee = retrieve(PRE_ARGUMENTS, DataCreator.EMPLOYEE, Employee.class);
      quest
            .use(RING_OF_EMPLOYEES)
            .deleteEmployee(employee)
            .validateEmployeeNotListed(employee)
            .complete();
   }

   @Test
   @Regression
   @Description("A new employee that reuses an existing Employee Id is refused and the existing employee stays the only match")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @Journey(value = EMPLOYEE_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.EMPLOYEE)})
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void addEmployee_duplicateEmployeeId_isRejected(Quest quest,
         @Craft(model = DataCreator.Data.DUPLICATE_EMPLOYEE) Late<Employee> duplicate) {
      Employee existing = retrieve(PRE_ARGUMENTS, DataCreator.EMPLOYEE, Employee.class);
      quest
            .use(RING_OF_EMPLOYEES)
            .submitEmployee(duplicate.create())
            .validateEmployeeIdRejected()
            .searchByEmployeeId(existing.getEmployeeId())
            .drop()
            .use(RING_OF_UI)
            .table().validate(
                  Tables.EMPLOYEES,
                  Assertion.builder().target(TABLE_VALUES).type(TABLE_ROW_COUNT).expected(1).soft(true).build(),
                  Assertion.builder().target(TABLE_VALUES).type(EVERY_ROW_CONTAINS_VALUES)
                        .expected(List.of(existing.getEmployeeId(), existing.getFirstName(), existing.getLastName()))
                        .soft(true).build())
            .complete();
   }

   @Test
   @Regression
   @Description("Adding an employee with login details also creates a system user linked to that employee")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_USERS, DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void addEmployee_withLoginDetails_createsSystemUser(Quest quest,
         @Craft(model = DataCreator.Data.EMPLOYEE) Employee employee,
         @Craft(model = DataCreator.Data.EMPLOYEE_LOGIN) EmployeeLogin login) {
      quest
            .use(RING_OF_EMPLOYEES)
            .addEmployeeWithLogin(employee, login)
            .validateEmployeeDetails(employee)
            .drop()
            .use(RING_OF_ADMIN)
            .searchUsersByUsername(login.getUsername())
            .drop()
            .use(RING_OF_UI)
            .table().validate(
                  Tables.SYSTEM_USERS,
                  Assertion.builder().target(TABLE_VALUES).type(TABLE_ROW_COUNT).expected(1).soft(true).build(),
                  Assertion.builder().target(TABLE_VALUES).type(EVERY_ROW_CONTAINS_VALUES)
                        .expected(List.of(login.getUsername(), employee.getFullName()))
                        .soft(true).build())
            .complete();
   }

   private Integer interceptedEmpNumber() {
      return retrieve(createdRecordField(INTERCEPT_EMPLOYEES.getEndpointSubString(), EMPLOYEE_NUMBER.getJsonPath()),
            Integer.class);
   }

   private Integer interceptedSearchTotal() {
      return retrieve(responseBodyExtraction(INTERCEPT_EMPLOYEES.listUrlPrefix(), TOTAL.getJsonPath()), Integer.class);
   }

}
