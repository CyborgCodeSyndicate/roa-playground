package io.cyborgcode.playground.ui.model;

import io.cyborgcode.playground.ui.elements.Tables;
import io.cyborgcode.roa.ui.components.table.annotations.CustomCellFilter;
import io.cyborgcode.roa.ui.components.table.annotations.TableCellLocator;
import io.cyborgcode.roa.ui.components.table.annotations.TableInfo;
import io.cyborgcode.roa.ui.components.table.filters.CellFilterFunction;
import io.cyborgcode.roa.ui.components.table.filters.FilterStrategy;
import io.cyborgcode.roa.ui.components.table.model.TableCell;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.support.FindBy;

@TableInfo(tableContainerLocator = @FindBy(css = ".oxd-table"),
        rowsLocator = @FindBy(css = Tables.CARD_ROWS),
        headerRowLocator = @FindBy(css = ".oxd-table-header .oxd-table-row"))
public class EmployeeRow {
    @CustomCellFilter(cellFilterFunction = FilterById.class)
    @TableCellLocator(cellLocator = @FindBy(css = Tables.ID_CELL),
            headerCellLocator = @FindBy(css = "[role=columnheader]:nth-child(2)"))
    private TableCell employeeId;

    public TableCell getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(TableCell employeeId) {
        this.employeeId = employeeId;
    }

    public static final class FilterById implements CellFilterFunction {
        @Override
        public void cellFilterFunction(SmartWebElement column, FilterStrategy strategy, String... values) {
            if (strategy != FilterStrategy.SELECT_ONLY || values.length != 1) {
                throw new IllegalArgumentException("The PIM employee ID search accepts one exact ID.");
            }
            var screen = column.findSmartElement(By.xpath(
                    "ancestor::*[contains(@class,'orangehrm-background-container')][1]"));
            var input = screen.findSmartElement(By.cssSelector(
                    ".oxd-table-filter .oxd-form-row .oxd-grid-item:nth-child(2) input"));
            input.sendKeys(Keys.chord(Keys.CONTROL, "a"));
            input.sendKeys(values[0]);
            screen.findSmartElement(By.cssSelector(".oxd-table-filter button[type=submit]")).click();
        }
    }
}
