package io.cyborgcode.roa.usage.ui.model.tables;

import io.cyborgcode.roa.ui.components.table.annotations.CustomCellInsertion;
import io.cyborgcode.roa.ui.components.table.annotations.TableCellLocator;
import io.cyborgcode.roa.ui.components.table.annotations.TableInfo;
import io.cyborgcode.roa.ui.components.table.base.TableField;
import io.cyborgcode.roa.ui.components.table.insertion.CellInsertionFunction;
import io.cyborgcode.roa.ui.components.table.model.TableCell;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import lombok.Getter;
import lombok.Setter;
import org.openqa.selenium.support.FindBy;

/**
 * OXD Skills cells, including row-scoped action buttons.
 */
@Getter
@Setter
@TableInfo(tableContainerLocator = @FindBy(css = ".oxd-table"),
      rowsLocator = @FindBy(css = SkillRow.Locators.ROWS),
      headerRowLocator = @FindBy(css = ".oxd-table-header .oxd-table-row"))
public class SkillRow {
   @TableCellLocator(cellLocator = @FindBy(css = Locators.NAME_CELL))
   private TableCell name;
   @TableCellLocator(cellLocator = @FindBy(css = Locators.DESCRIPTION_CELL))
   private TableCell description;
   @CustomCellInsertion(insertionFunction = ClickAction.class)
   @TableCellLocator(cellLocator = @FindBy(css = "button:has(.bi-pencil-fill)"))
   private TableCell edit;
   @CustomCellInsertion(insertionFunction = ClickAction.class)
   @TableCellLocator(cellLocator = @FindBy(css = "button:has(.bi-trash)"))
   private TableCell delete;

   /**
    * Field mappings stay nested because ROA reflects the row's declared fields.
    *
    * @author Cyborg Code Syndicate 💍👨💻
    */
   public static final class Fields {
      public static final TableField<SkillRow> NAME = TableField.of(SkillRow::setName);
      public static final TableField<SkillRow> DESCRIPTION = TableField.of(SkillRow::setDescription);
      public static final TableField<SkillRow> EDIT = TableField.of(SkillRow::setEdit);
      public static final TableField<SkillRow> DELETE = TableField.of(SkillRow::setDelete);

      private Fields() {
      }
   }

   /**
    * Kept off the row's declared fields because ROA projects every nonnull field.
    *
    * @author Cyborg Code Syndicate 💍👨💻
    */
   public static final class Locators {
      public static final String ROWS = ".oxd-table-body .oxd-table-card > .oxd-table-row--with-border";
      public static final String NAME_CELL = "[role=cell]:nth-child(2)";
      public static final String DESCRIPTION_CELL = "[role=cell]:nth-child(3)";

      private Locators() {
      }
   }

   /**
    * The cell locator is the row's action button, so no secondary global lookup is needed.
    *
    * @author Cyborg Code Syndicate 💍👨💻
    */
   public static final class ClickAction implements CellInsertionFunction {
      @Override
      public void cellInsertionFunction(SmartWebElement cell, String... values) {
         cell.click();
      }
   }
}
