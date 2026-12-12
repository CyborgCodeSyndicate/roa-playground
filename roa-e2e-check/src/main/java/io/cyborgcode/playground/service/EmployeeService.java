package io.cyborgcode.playground.service;

import io.cyborgcode.roa.framework.annotation.Ring;
import io.cyborgcode.roa.framework.chain.FluentService;
import io.cyborgcode.roa.ui.components.table.sort.SortingStrategy;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.storage.StorageKeysUi;
import io.cyborgcode.roa.validator.core.Assertion;
import io.cyborgcode.playground.ui.elements.InputFields;
import io.cyborgcode.playground.ui.elements.Tables;
import io.cyborgcode.playground.ui.model.Employee;
import io.cyborgcode.playground.ui.model.EmployeeLogin;
import io.cyborgcode.playground.ui.model.JobTitle;
import io.cyborgcode.playground.ui.model.tables.EmployeeEntry;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.springframework.core.ParameterizedTypeReference;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import static io.cyborgcode.playground.base.Rings.RING_OF_UI;
import static io.cyborgcode.playground.data.constants.AssertionMessages.EMPLOYEE_ID_MARKED_INVALID;
import static io.cyborgcode.playground.data.constants.AssertionMessages.FILTER_RESET_LISTS_ALL;
import static io.cyborgcode.playground.data.constants.AssertionMessages.FIRST_NAME_MARKED_REQUIRED;
import static io.cyborgcode.playground.data.constants.AssertionMessages.LAST_NAME_MARKED_REQUIRED;
import static io.cyborgcode.playground.data.constants.AssertionMessages.STILL_ON_ADD_EMPLOYEE;
import static io.cyborgcode.playground.data.constants.AssertionMessages.employeeIdsSorted;
import static io.cyborgcode.playground.data.constants.AssertionMessages.employeeListedBeforeDelete;
import static io.cyborgcode.playground.data.constants.AssertionMessages.noEmployeeListed;
import static io.cyborgcode.playground.data.constants.TestConstants.Pages.ADD_EMPLOYEE_PATH;
import static io.cyborgcode.playground.data.constants.TestConstants.Pages.EMPLOYEE_LIST_PATH;
import static io.cyborgcode.playground.ui.elements.ButtonFields.DELETE_FIRST_ROW_BUTTON;
import static io.cyborgcode.playground.ui.elements.ButtonFields.DELETE_SELECTED_BUTTON;
import static io.cyborgcode.playground.ui.elements.ButtonFields.SAVE_BUTTON;
import static io.cyborgcode.playground.ui.elements.ButtonFields.SAVE_EMPLOYEE_BUTTON;
import static io.cyborgcode.playground.ui.elements.ButtonFields.SAVE_JOB_DETAILS_BUTTON;
import static io.cyborgcode.playground.ui.elements.ButtonFields.SEARCH_BUTTON;
import static io.cyborgcode.playground.ui.elements.InputFields.DETAILS_EMPLOYEE_ID_FIELD;
import static io.cyborgcode.playground.ui.elements.InputFields.EMPLOYEE_ID_FIELD;
import static io.cyborgcode.playground.ui.elements.InputFields.EMPLOYEE_ID_FILTER;
import static io.cyborgcode.playground.ui.elements.InputFields.FIRST_NAME_FIELD;
import static io.cyborgcode.playground.ui.elements.InputFields.LAST_NAME_FIELD;
import static io.cyborgcode.playground.ui.elements.ModalFields.CONFIRM_DELETE;
import static io.cyborgcode.playground.ui.elements.SelectFields.JOB_TITLE_SELECT;
import static io.cyborgcode.playground.ui.elements.TabFields.JOB_TAB;
import static io.cyborgcode.playground.ui.elements.ToggleFields.CREATE_LOGIN_DETAILS_TOGGLE;
import static io.cyborgcode.roa.ui.config.UiConfigHolder.getUiConfig;
import static io.cyborgcode.roa.ui.storage.DataExtractorsUi.tableRowExtractor;
import static io.cyborgcode.roa.ui.validator.TableAssertionTypes.TABLE_DOES_NOT_CONTAIN_ROW;
import static io.cyborgcode.roa.ui.validator.UiTablesAssertionTarget.TABLE_VALUES;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Domain service for employee flows in the PIM module.
 *
 * <p>Registered as the "Employees" ring via {@code @Ring} and accessed with
 * {@code quest.use(RING_OF_EMPLOYEES)}. It adds, finds, edits and deletes employees, delegating
 * element interaction to the UI ring ({@code RING_OF_UI}). Actions and validations are separate
 * methods so tests read as "do, then check".
 *
 * <p>Flows that continue on an employee's page (the Job tab) expect the browser to be on that
 * employee's details, as left by {@link #addEmployee(Employee)} or the {@code EMPLOYEE_PRECONDITION}
 * journey. Personal Details changes are in {@code PersonalDetailsService}; list-level flows (side
 * menu, filter panel, bulk selection) are in {@code EmployeeListService}.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@Ring("Employees")
public class EmployeeService extends FluentService {

   /**
    * Employee List rows. Absence is checked with the plain Selenium driver because
    * {@code SmartWebDriver.findSmartElements} reports "no rows" as a NoSuchElementException.
    */
   private static final By EMPLOYEE_ROWS = By.cssSelector("[role=table] [role=row]:has([role=cell])");
   private static final String CLASS_ATTRIBUTE = "class";
   private static final String INVALID_INPUT_CLASS = "oxd-input--error";

   public EmployeeService addEmployee(Employee employee) {
      quest
            .use(RING_OF_UI)
            .browser().navigate(getUiConfig().baseUrl() + ADD_EMPLOYEE_PATH)
            .insertion().insertData(employee)
            .button().click(SAVE_EMPLOYEE_BUTTON);
      return this;
   }

   public EmployeeService addEmployeeWithLogin(Employee employee, EmployeeLogin login) {
      quest
            .use(RING_OF_UI)
            .browser().navigate(getUiConfig().baseUrl() + ADD_EMPLOYEE_PATH)
            .insertion().insertData(employee)
            .toggle().activate(CREATE_LOGIN_DETAILS_TOGGLE)
            .insertion().insertData(login)
            .button().click(SAVE_EMPLOYEE_BUTTON);
      return this;
   }

   public EmployeeService submitEmployee(Employee employee) {
      quest
            .use(RING_OF_UI)
            .browser().navigate(getUiConfig().baseUrl() + ADD_EMPLOYEE_PATH)
            .insertion().insertData(employee)
            .button().click(SAVE_BUTTON);
      return this;
   }

   public EmployeeService validateEmployeeIdRejected() {
      quest
            .use(RING_OF_UI)
            .validate(softly -> {
               softly.assertThat(isMarkedInvalid(EMPLOYEE_ID_FIELD)).as(EMPLOYEE_ID_MARKED_INVALID).isTrue();
               softly.assertThat(driver().getCurrentUrl()).as(STILL_ON_ADD_EMPLOYEE).contains(ADD_EMPLOYEE_PATH);
            });
      return this;
   }

   public EmployeeService assignJobTitle(JobTitle jobTitle) {
      quest
            .use(RING_OF_UI)
            .tab().click(JOB_TAB)
            .select().selectOption(JOB_TITLE_SELECT, jobTitle.getTitle())
            .button().click(SAVE_JOB_DETAILS_BUTTON);
      return this;
   }

   public EmployeeService validateEmployeeDetails(Employee employee) {
      quest
            .use(RING_OF_UI)
            .input().validateValue(DETAILS_EMPLOYEE_ID_FIELD, employee.getEmployeeId(), true)
            .input().validateValue(FIRST_NAME_FIELD, employee.getFirstName(), true)
            .input().validateValue(LAST_NAME_FIELD, employee.getLastName(), true);
      return this;
   }

   public EmployeeService submitEmployeeWithoutNames() {
      quest
            .use(RING_OF_UI)
            .browser().navigate(getUiConfig().baseUrl() + ADD_EMPLOYEE_PATH)
            .button().click(SAVE_BUTTON);
      return this;
   }

   public EmployeeService validateNamesRequired() {
      quest
            .use(RING_OF_UI)
            .validate(softly -> {
               softly.assertThat(isMarkedInvalid(FIRST_NAME_FIELD)).as(FIRST_NAME_MARKED_REQUIRED).isTrue();
               softly.assertThat(isMarkedInvalid(LAST_NAME_FIELD)).as(LAST_NAME_MARKED_REQUIRED).isTrue();
               softly.assertThat(driver().getCurrentUrl()).as(STILL_ON_ADD_EMPLOYEE).contains(ADD_EMPLOYEE_PATH);
            });
      return this;
   }

   public EmployeeService searchByEmployeeId(String employeeId) {
      filterByEmployeeId(employeeId);
      quest
            .use(RING_OF_UI)
            .table().readTable(Tables.EMPLOYEES);
      return this;
   }

   public EmployeeService deleteEmployee(Employee employee) {
      searchByEmployeeId(employee.getEmployeeId());
      quest
            .use(RING_OF_UI)
            .validate(() -> assertNotNull(listedEmployee(employee.getEmployeeId()),
                  employeeListedBeforeDelete(employee.getEmployeeId())))
            .button().click(DELETE_FIRST_ROW_BUTTON)
            .modal().click(CONFIRM_DELETE);
      return this;
   }

   public EmployeeService openEmployeeList() {
      quest
            .use(RING_OF_UI)
            .browser().navigate(getUiConfig().baseUrl() + EMPLOYEE_LIST_PATH);
      return this;
   }

   public EmployeeService deleteSelectedEmployees() {
      quest
            .use(RING_OF_UI)
            .button().click(DELETE_SELECTED_BUTTON)
            .modal().click(CONFIRM_DELETE);
      return this;
   }

   public EmployeeService validateEmployeesListedInOrder(SortingStrategy sortingStrategy, Employee... employees) {
      Comparator<String> order = sortingStrategy == SortingStrategy.DESC
            ? String.CASE_INSENSITIVE_ORDER.reversed()
            : String.CASE_INSENSITIVE_ORDER;
      List<String> employeeIds = Arrays.stream(employees).map(Employee::getEmployeeId).toList();
      List<String> listedEmployeeIds = listedEmployeeIds().stream().filter(employeeIds::contains).toList();
      quest
            .use(RING_OF_UI)
            .validate(() -> assertEquals(employeeIds.stream().sorted(order).toList(), listedEmployeeIds,
                  employeeIdsSorted(sortingStrategy)));
      return this;
   }

   public EmployeeService validateFilterCleared() {
      List<String> listedIds = listedEmployeeIds();
      quest
            .use(RING_OF_UI)
            .validate(() -> assertTrue(listedIds.size() > 1, FILTER_RESET_LISTS_ALL));
      return this;
   }

   public EmployeeService validateEmployeesNotListed(Employee... employees) {
      Assertion[] notListed = Arrays.stream(employees)
            .map(employee -> Assertion.builder().target(TABLE_VALUES).type(TABLE_DOES_NOT_CONTAIN_ROW)
                  .expected(List.of(employee.getEmployeeId())).soft(true).build())
            .toArray(Assertion[]::new);
      quest
            .use(RING_OF_UI)
            .table().readTable(Tables.EMPLOYEES, EmployeeEntry.Columns.EMPLOYEE_ID)
            .table().validate(Tables.EMPLOYEES, notListed);
      return this;
   }

   public EmployeeService validateEmployeeNotListed(Employee employee) {
      filterByEmployeeId(employee.getEmployeeId());
      quest
            .use(RING_OF_UI)
            .validate(() -> assertTrue(driver().getOriginal().findElements(EMPLOYEE_ROWS).isEmpty(),
                  noEmployeeListed(employee.getEmployeeId())));
      return this;
   }

   private void filterByEmployeeId(String employeeId) {
      openEmployeeList();
      quest
            .use(RING_OF_UI)
            .input().insert(EMPLOYEE_ID_FILTER, employeeId)
            .button().click(SEARCH_BUTTON);
   }

   private List<String> listedEmployeeIds() {
      quest
            .use(RING_OF_UI)
            .table().readTable(Tables.EMPLOYEES, EmployeeEntry.Columns.EMPLOYEE_ID);
      return quest.getStorage().sub(StorageKeysUi.UI)
            .get(Tables.EMPLOYEES, new ParameterizedTypeReference<List<EmployeeEntry>>() {
            })
            .stream()
            .map(row -> row.getEmployeeId().getText())
            .toList();
   }

   private EmployeeEntry listedEmployee(String employeeId) {
      return quest.getStorage().get(tableRowExtractor(Tables.EMPLOYEES, employeeId), EmployeeEntry.class);
   }

   private boolean isMarkedInvalid(InputFields field) {
      try {
         driver().getWait().until(ExpectedConditions.attributeContains(field.locator(), CLASS_ATTRIBUTE,
               INVALID_INPUT_CLASS));
         return true;
      } catch (TimeoutException e) {
         return false;
      }
   }

   private SmartWebDriver driver() {
      return quest.artifact(RING_OF_UI, SmartWebDriver.class);
   }

}
