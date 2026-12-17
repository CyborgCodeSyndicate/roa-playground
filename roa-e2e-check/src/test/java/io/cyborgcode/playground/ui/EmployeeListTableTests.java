package io.cyborgcode.playground.ui;

import io.cyborgcode.playground.data.cleaner.DataCleaner;
import io.cyborgcode.playground.data.creator.DataCreator;
import io.cyborgcode.playground.ui.authentication.AdminCredentials;
import io.cyborgcode.playground.ui.authentication.AppUiLogin;
import io.cyborgcode.playground.ui.elements.Tables;
import io.cyborgcode.playground.ui.model.Employee;
import io.cyborgcode.playground.ui.model.tables.EmployeeEntry;
import io.cyborgcode.roa.api.annotations.API;
import io.cyborgcode.roa.framework.annotation.Craft;
import io.cyborgcode.roa.framework.annotation.Journey;
import io.cyborgcode.roa.framework.annotation.JourneyData;
import io.cyborgcode.roa.framework.annotation.Regression;
import io.cyborgcode.roa.framework.annotation.Ripper;
import io.cyborgcode.roa.framework.annotation.Smoke;
import io.cyborgcode.roa.framework.base.BaseQuest;
import io.cyborgcode.roa.framework.quest.Quest;
import io.cyborgcode.roa.ui.annotations.AuthenticateViaUi;
import io.cyborgcode.roa.ui.annotations.UI;
import io.cyborgcode.roa.validator.core.Assertion;
import io.qameta.allure.Description;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static io.cyborgcode.playground.base.Rings.RING_OF_EMPLOYEES;
import static io.cyborgcode.playground.base.Rings.RING_OF_UI;
import static io.cyborgcode.playground.data.constants.TestConstants.Tags.SHARED;
import static io.cyborgcode.playground.preconditions.Preconditions.Data.EMPLOYEE_LIST_PRECONDITION;
import static io.cyborgcode.playground.preconditions.Preconditions.Data.EMPLOYEE_PRECONDITION;
import static io.cyborgcode.playground.ui.model.tables.EmployeeEntry.Columns.EDIT;
import static io.cyborgcode.playground.ui.model.tables.EmployeeEntry.Columns.EMPLOYEE_ID;
import static io.cyborgcode.playground.ui.model.tables.EmployeeEntry.Columns.FIRST_NAME;
import static io.cyborgcode.playground.ui.model.tables.EmployeeEntry.Columns.LAST_NAME;
import static io.cyborgcode.playground.ui.model.tables.EmployeeEntry.Columns.SELECTED;
import static io.cyborgcode.roa.framework.storage.StorageKeysTest.PRE_ARGUMENTS;
import static io.cyborgcode.roa.ui.components.table.filters.FilterStrategy.SELECT_ONLY;
import static io.cyborgcode.roa.ui.components.table.filters.FilterStrategy.UNSELECT_ALL;
import static io.cyborgcode.roa.ui.components.table.sort.SortingStrategy.ASC;
import static io.cyborgcode.roa.ui.components.table.sort.SortingStrategy.DESC;
import static io.cyborgcode.roa.ui.storage.DataExtractorsUi.tableRowExtractor;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.ALL_CELLS_CLICKABLE;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.ALL_CELLS_ENABLED;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.NO_EMPTY_CELLS;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.ROW_CONTAINS_VALUES;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.ROW_NOT_EMPTY;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.TABLE_DATA_MATCHES_EXPECTED;
import static io.cyborgcode.roa.ui.validator.UiTablesAssertionTarget.ROW_VALUES;
import static io.cyborgcode.roa.ui.validator.UiTablesAssertionTarget.TABLE_ELEMENTS;
import static io.cyborgcode.roa.ui.validator.UiTablesAssertionTarget.TABLE_VALUES;

/**
 * Table operations on the PIM Employee List: filter, sort, click in a cell and insert into cells.
 *
 * <p>The mapping in {@link EmployeeEntry} drives each operation, through its column constants:
 * <ul>
 *   <li>{@code filterTable} on {@code EMPLOYEE_ID} uses the filter form above the table
 *   <li>{@code sortTable} on {@code EMPLOYEE_ID} uses the column's sort menu ({@code TableOxdImpl}); the
 *       check covers only the test's own employees, so other employees in the list do not matter
 *   <li>{@code clickElementInCell} on {@code EDIT} clicks the row's pencil button
 *   <li>{@code insertCellValue} and {@code insertCellValueAsData} on {@code SELECTED} tick row checkboxes
 *   <li>{@code readTable} with a range and {@code readRow} with a row number are compared with the complete
 *       read of the same open page, which {@code EMPLOYEE_LIST_PRECONDITION} makes, so employees added by
 *       other tests do not matter
 * </ul>
 *
 * <p>Tests that create employees declare {@code DELETE_CREATED_EMPLOYEES}, which removes them through
 * the API after the test, also when the test fails.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@UI
@API
@DisplayName("PIM employee list table operations")
class EmployeeListTableTests extends BaseQuest {

   private static final int SECOND_ROW = 2;
   private static final int THIRD_ROW = 3;
   private static final String ROW_SELECTED = "true";

   @Test
   @Tag(SHARED)
   @Smoke
   @Regression
   @Description("Filtering the Employee Id column lists only that employee; resetting the filter lists all again")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @Journey(value = EMPLOYEE_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.EMPLOYEE)})
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void filterTable_employeeId_listsOnlyThatEmployee(Quest quest) {
      Employee employee = retrieve(PRE_ARGUMENTS, DataCreator.EMPLOYEE, Employee.class);
      quest
            .use(RING_OF_EMPLOYEES)
            .openEmployeeList()
            .drop()
            .use(RING_OF_UI)
            .table().filterTable(Tables.EMPLOYEES, EMPLOYEE_ID, SELECT_ONLY, employee.getEmployeeId())
            .table().readTable(Tables.EMPLOYEES, EMPLOYEE_ID, FIRST_NAME, LAST_NAME)
            .table().validate(
                  Tables.EMPLOYEES,
                  Assertion.builder().target(TABLE_VALUES).type(TABLE_DATA_MATCHES_EXPECTED)
                        .expected(List.of(List.of(employee.getEmployeeId(), employee.getFirstName(),
                              employee.getLastName()))).build(),
                  Assertion.builder().target(TABLE_VALUES).type(NO_EMPTY_CELLS).expected(true).soft(true).build(),
                  Assertion.builder().target(TABLE_ELEMENTS).type(ALL_CELLS_ENABLED).expected(true).soft(true).build())
            .table().readRow(Tables.EMPLOYEES, List.of(employee.getEmployeeId()))
            .table().validate(
                  Tables.EMPLOYEES,
                  Assertion.builder().target(ROW_VALUES).type(ROW_NOT_EMPTY).expected(true).soft(true).build())
            .table().filterTable(Tables.EMPLOYEES, EMPLOYEE_ID, UNSELECT_ALL)
            .drop()
            .use(RING_OF_EMPLOYEES)
            .validateFilterCleared()
            .complete();
   }

   @Test
   @Tag(SHARED)
   @Regression
   @Description("Sorting the Employee Id column lists two employees in descending, then ascending order")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @Journey(value = EMPLOYEE_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.EMPLOYEE)}, order = 1)
   @Journey(value = EMPLOYEE_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.SECOND_EMPLOYEE)}, order = 2)
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void sortTable_employeeId_ordersRowsBothWays(Quest quest) {
      Employee first = retrieve(PRE_ARGUMENTS, DataCreator.EMPLOYEE, Employee.class);
      Employee second = retrieve(PRE_ARGUMENTS, DataCreator.SECOND_EMPLOYEE, Employee.class);
      quest
            .use(RING_OF_EMPLOYEES)
            .openEmployeeList()
            .drop()
            .use(RING_OF_UI)
            .table().sortTable(Tables.EMPLOYEES, EMPLOYEE_ID, DESC)
            .drop()
            .use(RING_OF_EMPLOYEES)
            .validateEmployeesListedInOrder(DESC, first, second)
            .drop()
            .use(RING_OF_UI)
            .table().sortTable(Tables.EMPLOYEES, EMPLOYEE_ID, ASC)
            .drop()
            .use(RING_OF_EMPLOYEES)
            .validateEmployeesListedInOrder(ASC, first, second)
            .complete();
   }

   @Test
   @Regression
   @Description("The edit button in an employee's row opens that employee's Personal Details")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @Journey(value = EMPLOYEE_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.EMPLOYEE)})
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void clickElementInCell_editButton_opensEmployeeDetails(Quest quest) {
      Employee employee = retrieve(PRE_ARGUMENTS, DataCreator.EMPLOYEE, Employee.class);
      quest
            .use(RING_OF_EMPLOYEES)
            .openEmployeeList()
            .drop()
            .use(RING_OF_UI)
            .table().filterTable(Tables.EMPLOYEES, EMPLOYEE_ID, SELECT_ONLY, employee.getEmployeeId())
            .table().readTable(Tables.EMPLOYEES, EDIT)
            .table().validate(
                  Tables.EMPLOYEES,
                  Assertion.builder().target(TABLE_ELEMENTS).type(ALL_CELLS_CLICKABLE).expected(true).soft(true).build())
            .table().clickElementInCell(Tables.EMPLOYEES, List.of(employee.getEmployeeId()), EDIT)
            .drop()
            .use(RING_OF_EMPLOYEES)
            .validateEmployeeDetails(employee)
            .complete();
   }

   @Test
   @Tag(SHARED)
   @Regression
   @Description("Two rows ticked with insertCellValue and insertCellValueAsData are removed by Delete Selected")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @Journey(value = EMPLOYEE_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.EMPLOYEE)}, order = 1)
   @Journey(value = EMPLOYEE_PRECONDITION, journeyData = {@JourneyData(DataCreator.Data.SECOND_EMPLOYEE)}, order = 2)
   @Ripper(targets = {DataCleaner.Data.DELETE_CREATED_EMPLOYEES})
   void insertCellValue_selectTwoRows_deleteSelectedRemovesBoth(Quest quest,
         @Craft(model = DataCreator.Data.SELECTED_EMPLOYEE_ROW) EmployeeEntry selectedRow) {
      Employee first = retrieve(PRE_ARGUMENTS, DataCreator.EMPLOYEE, Employee.class);
      Employee second = retrieve(PRE_ARGUMENTS, DataCreator.SECOND_EMPLOYEE, Employee.class);
      quest
            .use(RING_OF_EMPLOYEES)
            .openEmployeeList()
            .drop()
            .use(RING_OF_UI)
            .table().sortTable(Tables.EMPLOYEES, EMPLOYEE_ID, DESC)
            .table().insertCellValue(Tables.EMPLOYEES, List.of(first.getEmployeeId()), SELECTED, ROW_SELECTED)
            .table().insertCellValueAsData(Tables.EMPLOYEES, List.of(second.getEmployeeId()), selectedRow)
            .drop()
            .use(RING_OF_EMPLOYEES)
            .deleteSelectedEmployees()
            .validateEmployeesNotListed(first, second)
            .complete();
   }

   @Test
   @Regression
   @Description("Reading the second to third row, and the second row by its number, returns those rows of the list")
   @AuthenticateViaUi(credentials = AdminCredentials.class, type = AppUiLogin.class)
   @Journey(value = EMPLOYEE_LIST_PRECONDITION)
   void readTable_rangeAndRowNumber_returnThoseRows(Quest quest) {
      List<String> secondRow = listedRow(SECOND_ROW);
      List<String> thirdRow = listedRow(THIRD_ROW);
      quest
            .use(RING_OF_UI)
            .table().readTable(Tables.EMPLOYEES, SECOND_ROW, THIRD_ROW, EMPLOYEE_ID, FIRST_NAME, LAST_NAME)
            .table().validate(
                  Tables.EMPLOYEES,
                  Assertion.builder().target(TABLE_VALUES).type(TABLE_DATA_MATCHES_EXPECTED)
                        .expected(List.of(secondRow, thirdRow)).soft(true).build())
            .table().readRow(Tables.EMPLOYEES, SECOND_ROW)
            .table().validate(
                  Tables.EMPLOYEES,
                  Assertion.builder().target(ROW_VALUES).type(ROW_CONTAINS_VALUES)
                        .expected(secondRow).soft(true).build())
            .complete();
   }

   /**
    * The id and names in a row of the complete read made by {@code EMPLOYEE_LIST_PRECONDITION}. ROA counts rows
    * from 1, its extractor from 0.
    */
   private List<String> listedRow(int rowNumber) {
      EmployeeEntry row = retrieve(tableRowExtractor(Tables.EMPLOYEES, rowNumber - 1), EmployeeEntry.class);
      return List.of(row.getEmployeeId().getText(), row.getFirstName().getText(), row.getLastName().getText());
   }

}
