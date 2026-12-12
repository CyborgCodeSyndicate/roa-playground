package io.cyborgcode.playground.ui.model.tables;

import io.cyborgcode.playground.ui.functions.SharedUiFunctions;
import io.cyborgcode.playground.ui.functions.table.RowCheckboxInsertion;
import io.cyborgcode.playground.ui.types.ButtonFieldTypes;
import io.cyborgcode.roa.ui.components.button.ButtonComponentType;
import io.cyborgcode.roa.ui.components.table.annotations.CellInsertion;
import io.cyborgcode.roa.ui.components.table.annotations.CustomCellFilter;
import io.cyborgcode.roa.ui.components.table.annotations.CustomCellInsertion;
import io.cyborgcode.roa.ui.components.table.annotations.TableCellLocator;
import io.cyborgcode.roa.ui.components.table.annotations.TableInfo;
import io.cyborgcode.roa.ui.components.table.base.TableField;
import io.cyborgcode.roa.ui.components.table.filters.CellFilterFunction;
import io.cyborgcode.roa.ui.components.table.filters.FilterStrategy;
import io.cyborgcode.roa.ui.components.table.model.TableCell;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.support.FindBy;

/**
 * Row projection model for the PIM "Employee List" table.
 *
 * <p>OrangeHRM marks its div-based tables with ARIA roles: a {@code table} holds a header
 * {@code row} of {@code columnheader} cells and data {@code row}s of {@code cell}s, in column order
 * (the first column holds the row checkbox). {@link TableCellLocator} binds each {@link TableCell}
 * to its column by position, so the mapping does not depend on translated header texts. Columns
 * that show translated values (roles, statuses) are not mapped.
 *
 * <p>Table operations on the mapped columns, referenced through the {@link Columns} constants:
 * <ul>
 *   <li>{@link Columns#SELECTED} — the row checkbox; {@link RowCheckboxInsertion} ticks it on
 *       {@code insertCellValue(...)} with {@code "true"}
 *   <li>{@link Columns#EMPLOYEE_ID} — {@link EmployeeIdFilter} filters the list by id on
 *       {@code filterTable(...)}; {@code sortTable(...)} sorts by it
 *   <li>{@link Columns#EDIT} — the row's pencil button, clicked with {@code clickElementInCell(...)}; the trash
 *       button is not mapped because the signed-in user's own row has none
 * </ul>
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@TableInfo(
      tableContainerLocator = @FindBy(css = "[role=table]"),
      rowsLocator = @FindBy(css = "[role=row]:has([role=cell])"),
      headerRowLocator = @FindBy(css = "[role=row]:has([role=columnheader])"))
@Setter
@NoArgsConstructor
@Getter
public class EmployeeEntry {

   @CustomCellInsertion(insertionFunction = RowCheckboxInsertion.class)
   @TableCellLocator(cellLocator = @FindBy(css = "[role=cell]:nth-child(1)"),
         headerCellLocator = @FindBy(css = "[role=columnheader]:nth-child(1)"))
   private TableCell selected;

   @CustomCellFilter(cellFilterFunction = EmployeeIdFilter.class)
   @TableCellLocator(cellLocator = @FindBy(css = "[role=cell]:nth-child(2)"),
         headerCellLocator = @FindBy(css = "[role=columnheader]:nth-child(2)"))
   private TableCell employeeId;

   @TableCellLocator(cellLocator = @FindBy(css = "[role=cell]:nth-child(3)"),
         headerCellLocator = @FindBy(css = "[role=columnheader]:nth-child(3)"))
   private TableCell firstName;

   @TableCellLocator(cellLocator = @FindBy(css = "[role=cell]:nth-child(4)"),
         headerCellLocator = @FindBy(css = "[role=columnheader]:nth-child(4)"))
   private TableCell lastName;

   @TableCellLocator(cellLocator = @FindBy(css = "[role=cell]:nth-child(5)"),
         headerCellLocator = @FindBy(css = "[role=columnheader]:nth-child(5)"))
   private TableCell jobTitle;

   @TableCellLocator(cellLocator = @FindBy(css = "[role=cell]:nth-child(8)"),
         headerCellLocator = @FindBy(css = "[role=columnheader]:nth-child(8)"))
   private TableCell supervisor;

   @CellInsertion(type = ButtonComponentType.class, componentType = ButtonFieldTypes.Data.OXD_BUTTON)
   @TableCellLocator(cellLocator = @FindBy(css = "[role=cell]:nth-child(9) button:has(i.bi-pencil-fill)"),
         headerCellLocator = @FindBy(css = "[role=columnheader]:nth-child(9)"))
   private TableCell edit;

   /**
    * Columns of this table for {@code table()} operations such as {@code sortTable(...)}.
    *
    * <p>They live in a nested class because ROA reads every field declared on the row model as a
    * table cell, so constants there would break reading the table.
    */
   public static final class Columns {

      public static final TableField<EmployeeEntry> SELECTED = TableField.of(EmployeeEntry::setSelected);
      public static final TableField<EmployeeEntry> EMPLOYEE_ID = TableField.of(EmployeeEntry::setEmployeeId);
      public static final TableField<EmployeeEntry> FIRST_NAME = TableField.of(EmployeeEntry::setFirstName);
      public static final TableField<EmployeeEntry> LAST_NAME = TableField.of(EmployeeEntry::setLastName);
      public static final TableField<EmployeeEntry> EDIT = TableField.of(EmployeeEntry::setEdit);

      private Columns() {
      }

   }

   /**
    * Filters the Employee List by the Employee Id column.
    *
    * <p>ROA applies a column filter on the column's header cell. OrangeHRM has no filters in its
    * table headers; it filters with the form above the table instead. This function goes from the
    * header cell to that form on the same page and uses its Employee Id field, which matches ids
    * exactly.
    *
    * <ul>
    *   <li>{@link FilterStrategy#SELECT_ONLY} with one id — lists only the employee with that id
    *   <li>{@link FilterStrategy#UNSELECT_ALL} — resets the form, listing all employees again
    * </ul>
    *
    * <p>Both wait until the table has reloaded.
    */
   public static final class EmployeeIdFilter implements CellFilterFunction {

      private static final By FILTER_FORM = By.xpath(
            "./ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' orangehrm-background-container ')]"
                  + "//div[contains(concat(' ', normalize-space(@class), ' '), ' oxd-table-filter ')]");
      private static final By EMPLOYEE_ID_INPUT = By.cssSelector(".oxd-grid-item:nth-child(2) input.oxd-input");
      private static final By SEARCH_BUTTON = By.cssSelector("button[type='submit']");
      private static final By RESET_BUTTON = By.cssSelector("button.oxd-button--ghost");

      @Override
      public void cellFilterFunction(SmartWebElement cellElement, FilterStrategy filterStrategy, String... values) {
         SmartWebElement filterForm = cellElement.findSmartElement(FILTER_FORM);
         switch (filterStrategy) {
            case SELECT_ONLY -> filterBy(filterForm, singleValue(values));
            case UNSELECT_ALL -> filterForm.findSmartElement(RESET_BUTTON).click();
            default -> throw new UnsupportedOperationException(
                  "The Employee Id filter supports SELECT_ONLY and UNSELECT_ALL, not " + filterStrategy);
         }
         SharedUiFunctions.waitForTableReload(new SmartWebDriver(cellElement.getDriver()));
      }

      private void filterBy(SmartWebElement filterForm, String employeeId) {
         SmartWebElement input = filterForm.findSmartElement(EMPLOYEE_ID_INPUT);
         input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
         input.sendKeys(employeeId);
         filterForm.findSmartElement(SEARCH_BUTTON).click();
      }

      private String singleValue(String... values) {
         if (values.length != 1) {
            throw new IllegalArgumentException("The Employee Id filter takes one id, got " + values.length);
         }
         return values[0];
      }

   }

}
