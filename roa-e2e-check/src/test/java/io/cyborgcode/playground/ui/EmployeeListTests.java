package io.cyborgcode.playground.ui;

import io.cyborgcode.playground.data.cleaner.DataCleaner;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.data.test_data.Data;
import io.cyborgcode.playground.ui.authentication.AdminCredentials;
import io.cyborgcode.playground.ui.authentication.AppUiLogin;
import io.cyborgcode.playground.ui.elements.Tables;
import io.cyborgcode.playground.ui.interceptor.RequestsInterceptor;
import io.cyborgcode.playground.ui.model.Employee;
import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.framework.annotation.Journey;
import io.cyborgcode.roa.framework.annotation.JourneyData;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.ui.annotations.AuthenticateViaUi;
import io.cyborgcode.roa.ui.annotations.InterceptRequests;
import io.cyborgcode.roa.ui.annotations.UI;
import io.cyborgcode.roa.validator.core.Assertion;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.cyborgcode.playground.api.extractors.ApiResponsesJsonPaths.TOTAL;
import static io.cyborgcode.playground.base.Rings.RING_OF_EMPLOYEES;
import static io.cyborgcode.playground.base.Rings.RING_OF_EMPLOYEE_LIST;
import static io.cyborgcode.playground.base.Rings.RING_OF_UI;
import static io.cyborgcode.playground.data.constants.AssertionMessages.SEARCH_RESPONSE_LISTS_ONE;
import static io.cyborgcode.playground.preconditions.Preconditions.Data.EMPLOYEE_PRECONDITION;
import static io.cyborgcode.playground.ui.interceptor.RequestsInterceptor.INTERCEPT_EMPLOYEES;
import static io.cyborgcode.roa.framework.storage.StorageKeysTest.PRE_ARGUMENTS;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.EVERY_ROW_CONTAINS_VALUES;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.TABLE_ROW_COUNT;
import static io.cyborgcode.roa.ui.storage.DataExtractorsUi.responseBodyExtraction;
import static io.cyborgcode.roa.ui.validator.UiTablesAssertionTarget.TABLE_VALUES;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * The PIM Employee List page as a whole: the side menu that opens it, its collapsible filter panel and
 * the selection of rows for a bulk delete.
 *
 * <p>Together these tests cover the UI components the other classes do not use: the side menu as an
 * item list ({@code list()}), the table loader ({@code loader()}), the filter panel as an accordion
 * ({@code accordion()}), row checkboxes ({@code checkbox()}) and the delete confirmation dialog
 * ({@code modal()}), closed with Cancel or with its × button.
 *
 * <p>The menu test also records the browser's employee search with {@code @InterceptRequests} and reads the
 * total from the response the page received with ROA's {@code DataExtractorsUi.responseBodyExtraction}.
 *
 * <p>Tests that create employees declare {@code DELETE_CREATED_EMPLOYEES}, which removes them through
 * the API after the test, also when the test fails.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@UI
@API
@DisplayName("PIM employee list page")
class EmployeeListTests extends BaseQuest {

   @Test
   @Regression
   @Description("The side menu opens the Employee List; after its filter panel is collapsed and expanded "
         + "again, searching by Employee Id still lists only that employee, also in the search response")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @InterceptRequests(requestUrlSubStrings = {RequestsInterceptor.Data.INTERCEPT_EMPLOYEES})
   void mainMenu_filterPanelCollapsedAndExpanded_stillFindsEmployee(Quest quest) {
      String seedEmployeeId = Data.testData().seedEmployeeId();
      quest
            .use(RING_OF_EMPLOYEE_LIST)
            .openFromMainMenu()
            .validatePimModuleOpen()
            .collapseFilters()
            .validateFiltersCollapsed()
            .expandFilters()
            .validateFiltersExpanded()
            .searchOpenListByEmployeeId(seedEmployeeId)
            .drop()
            .use(RING_OF_UI)
            .table().validate(
                  Tables.EMPLOYEES,
                  Assertion.builder().target(TABLE_VALUES).type(TABLE_ROW_COUNT).expected(1).soft(true).build(),
                  Assertion.builder().target(TABLE_VALUES).type(EVERY_ROW_CONTAINS_VALUES)
                        .expected(List.of(seedEmployeeId)).soft(true).build())
            .validate(() -> assertEquals(1, interceptedSearchTotal(), SEARCH_RESPONSE_LISTS_ONE))
            .complete();
   }

   @Test
   @Regression
   @Description("A selected employee is kept when the Delete Selected confirmation dialog is cancelled, and "
         + "unticking the row withdraws Delete Selected")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @Journey(value = EMPLOYEE_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.EMPLOYEE)})
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void bulkDelete_cancelConfirmationAndUntick_keepsEmployee(Quest quest) {
      Employee employee = retrieve(PRE_ARGUMENTS, DataCreator.EMPLOYEE, Employee.class);
      quest
            .use(RING_OF_EMPLOYEES)
            .searchByEmployeeId(employee.getEmployeeId())
            .drop()
            .use(RING_OF_EMPLOYEE_LIST)
            .selectFirstListedEmployee()
            .validateFirstListedEmployeeSelected()
            .requestDeleteOfSelected()
            .validateDeleteConfirmationOpen()
            .cancelDelete()
            .validateDeleteConfirmationClosed()
            .deselectFirstListedEmployee()
            .validateNoEmployeeSelected()
            .drop()
            .use(RING_OF_EMPLOYEES)
            .searchByEmployeeId(employee.getEmployeeId())
            .drop()
            .use(RING_OF_UI)
            .table().validate(
                  Tables.EMPLOYEES,
                  Assertion.builder().target(TABLE_VALUES).type(TABLE_ROW_COUNT).expected(1).soft(true).build(),
                  Assertion.builder().target(TABLE_VALUES).type(EVERY_ROW_CONTAINS_VALUES)
                        .expected(List.of(employee.getEmployeeId())).soft(true).build())
            .complete();
   }

   @Test
   @Regression
   @Description("A selected employee is kept when the Delete Selected confirmation dialog is closed with its × button")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @Journey(value = EMPLOYEE_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.EMPLOYEE)})
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void bulkDelete_closeConfirmation_keepsEmployee(Quest quest) {
      Employee employee = retrieve(PRE_ARGUMENTS, DataCreator.EMPLOYEE, Employee.class);
      quest
            .use(RING_OF_EMPLOYEES)
            .searchByEmployeeId(employee.getEmployeeId())
            .drop()
            .use(RING_OF_EMPLOYEE_LIST)
            .selectFirstListedEmployee()
            .requestDeleteOfSelected()
            .validateDeleteConfirmationOpen()
            .closeDeleteConfirmation()
            .validateDeleteConfirmationClosed()
            .drop()
            .use(RING_OF_EMPLOYEES)
            .searchByEmployeeId(employee.getEmployeeId())
            .drop()
            .use(RING_OF_UI)
            .table().validate(
                  Tables.EMPLOYEES,
                  Assertion.builder().target(TABLE_VALUES).type(TABLE_ROW_COUNT).expected(1).build())
            .complete();
   }

   private Integer interceptedSearchTotal() {
      return retrieve(responseBodyExtraction(INTERCEPT_EMPLOYEES.listUrlPrefix(), TOTAL.getJsonPath()), Integer.class);
   }

}
