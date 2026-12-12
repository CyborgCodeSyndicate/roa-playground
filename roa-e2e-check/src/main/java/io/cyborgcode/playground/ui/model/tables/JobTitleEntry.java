package io.cyborgcode.playground.ui.model.tables;

import io.cyborgcode.roa.ui.components.button.ButtonComponentType;
import io.cyborgcode.roa.ui.components.table.annotations.CellInsertion;
import io.cyborgcode.roa.ui.components.table.annotations.TableCellLocator;
import io.cyborgcode.roa.ui.components.table.annotations.TableInfo;
import io.cyborgcode.roa.ui.components.table.base.TableField;
import io.cyborgcode.roa.ui.components.table.model.TableCell;
import io.cyborgcode.playground.ui.types.ButtonFieldTypes;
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
 * <p>{@link Columns#EDIT} and {@link Columns#DELETE} are the row's action buttons; {@link CellInsertion} lets
 * {@code table().clickElementInCell(...)} click them in the row that matches a job title.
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

   @CellInsertion(type = ButtonComponentType.class, componentType = ButtonFieldTypes.Data.OXD_BUTTON)
   @TableCellLocator(cellLocator = @FindBy(css = "[role=cell]:nth-child(4) button:has(i.bi-pencil-fill)"),
         headerCellLocator = @FindBy(css = "[role=columnheader]:nth-child(4)"))
   private TableCell edit;

   @CellInsertion(type = ButtonComponentType.class, componentType = ButtonFieldTypes.Data.OXD_BUTTON)
   @TableCellLocator(cellLocator = @FindBy(css = "[role=cell]:nth-child(4) button:has(i.bi-trash)"),
         headerCellLocator = @FindBy(css = "[role=columnheader]:nth-child(4)"))
   private TableCell delete;

   /**
    * Columns of this table for {@code table()} operations such as {@code clickElementInCell(...)}.
    *
    * <p>They live in a nested class because ROA reads every field declared on the row model as a
    * table cell, so constants there would break reading the table.
    */
   public static final class Columns {

      public static final TableField<JobTitleEntry> EDIT = TableField.of(JobTitleEntry::setEdit);
      public static final TableField<JobTitleEntry> DELETE = TableField.of(JobTitleEntry::setDelete);

      private Columns() {
      }

   }

}
