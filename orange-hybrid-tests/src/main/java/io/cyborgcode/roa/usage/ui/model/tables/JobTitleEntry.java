package io.cyborgcode.roa.usage.ui.model.tables;

import io.cyborgcode.roa.ui.components.table.annotations.TableCellLocator;
import io.cyborgcode.roa.ui.components.table.annotations.TableInfo;
import io.cyborgcode.roa.ui.components.table.model.TableCell;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.openqa.selenium.support.FindBy;

/**
 * Row projection model for the Admin "Job Titles" table.
 *
 * <p>OrangeHRM marks its div-based tables with ARIA roles: a {@code table} holds a header
 * {@code row} of {@code columnheader} cells and data {@code row}s of {@code cell}s, in column order
 * (the first column holds the row checkbox). {@link TableCellLocator} binds each {@link TableCell}
 * to its column by position, so the mapping does not depend on translated header texts. Columns
 * that show translated values (roles, statuses) are not mapped.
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
public class JobTitleEntry {

   @TableCellLocator(cellLocator = @FindBy(css = "[role=cell]:nth-child(2)"),
         headerCellLocator = @FindBy(css = "[role=columnheader]:nth-child(2)"))
   private TableCell title;

   @TableCellLocator(cellLocator = @FindBy(css = "[role=cell]:nth-child(3)"),
         headerCellLocator = @FindBy(css = "[role=columnheader]:nth-child(3)"))
   private TableCell description;

}
