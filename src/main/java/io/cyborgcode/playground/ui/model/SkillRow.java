package io.cyborgcode.playground.ui.model;

import io.cyborgcode.playground.ui.types.OxdTypes;
import io.cyborgcode.roa.ui.components.button.ButtonComponentType;
import io.cyborgcode.roa.ui.components.table.annotations.CellInsertion;
import io.cyborgcode.roa.ui.components.table.annotations.CustomCellInsertion;
import io.cyborgcode.roa.ui.components.table.annotations.TableCellLocator;
import io.cyborgcode.roa.ui.components.table.annotations.TableInfo;
import io.cyborgcode.roa.ui.components.table.insertion.CellInsertionFunction;
import io.cyborgcode.roa.ui.components.table.model.TableCell;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import org.openqa.selenium.By;
import org.openqa.selenium.support.FindBy;

@TableInfo(tableContainerLocator = @FindBy(css = ".oxd-table"),
        rowsLocator = @FindBy(css = SkillRow.ROWS),
        headerRowLocator = @FindBy(css = ".oxd-table-header .oxd-table-row"))
public class SkillRow {
    public static final String ROWS = ".oxd-table-body .oxd-table-card > .oxd-table-row--with-border";

    @TableCellLocator(cellLocator = @FindBy(css = "[role=cell]:nth-child(2)"))
    private TableCell name;

    @TableCellLocator(cellLocator = @FindBy(css = "[role=cell]:nth-child(3)"))
    private TableCell description;

    @CellInsertion(type = ButtonComponentType.class, componentType = OxdTypes.Data.BUTTON)
    @TableCellLocator(cellLocator = @FindBy(css = "[role=cell]:nth-child(4) button:has(.bi-pencil-fill)"))
    private TableCell edit;

    @CustomCellInsertion(insertionFunction = DeleteSkill.class)
    @TableCellLocator(cellLocator = @FindBy(css = "[role=cell]:nth-child(4)"))
    private TableCell delete;

    public TableCell getName() { return name; }
    public void setName(TableCell value) { name = value; }
    public TableCell getDescription() { return description; }
    public void setDescription(TableCell value) { description = value; }
    public void setEdit(TableCell value) { edit = value; }
    public void setDelete(TableCell value) { delete = value; }

    public static SkillRow editAction() {
        SkillRow row = new SkillRow();
        row.setEdit(new TableCell(""));
        return row;
    }

    public static SkillRow deleteAction() {
        SkillRow row = new SkillRow();
        row.setDelete(new TableCell(""));
        return row;
    }

    public static final class DeleteSkill implements CellInsertionFunction {
        @Override
        public void cellInsertionFunction(SmartWebElement cell, String... values) {
            cell.findSmartElement(By.cssSelector("button:has(.bi-trash)")).click();
        }
    }
}
