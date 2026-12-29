package io.cyborgcode.roa.usage.ui.model.tables;

import io.cyborgcode.roa.ui.components.button.ButtonComponentType;
import io.cyborgcode.roa.ui.components.table.annotations.CellInsertion;
import io.cyborgcode.roa.ui.components.table.annotations.TableCellLocator;
import io.cyborgcode.roa.ui.components.table.annotations.TableInfo;
import io.cyborgcode.roa.ui.components.table.model.TableCell;
import io.cyborgcode.roa.usage.ui.types.ButtonFieldTypes;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.openqa.selenium.support.FindBy;

/** A row of the list under Admin > Job > Job Categories. */
@TableInfo(
        tableContainerLocator = @FindBy(css = ".orangehrm-container .oxd-table"),
        rowsLocator = @FindBy(css = ".oxd-table-body .oxd-table-row"),
        headerRowLocator = @FindBy(css = ".oxd-table-header .oxd-table-row"))
@NoArgsConstructor
@Getter
@Setter
public class JobCategoryRow {

    // The kit gives cells no name of their own: the first cell is the checkbox, the second the name.
    @TableCellLocator(cellLocator = @FindBy(css = ".oxd-table-cell:nth-child(2)"))
    private TableCell name;

    @CellInsertion(type = ButtonComponentType.class, componentType = ButtonFieldTypes.Data.OXD_BUTTON)
    @TableCellLocator(cellLocator = @FindBy(css = "button:has(.bi-trash)"))
    private TableCell delete;
}
