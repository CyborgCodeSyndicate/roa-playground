package io.cyborgcode.roa.usage.ui.model.tables;

import io.cyborgcode.roa.ui.components.table.annotations.CustomCellInsertion;
import io.cyborgcode.roa.ui.components.table.annotations.TableCellLocator;
import io.cyborgcode.roa.ui.components.table.annotations.TableInfo;
import io.cyborgcode.roa.ui.components.table.base.TableField;
import io.cyborgcode.roa.ui.components.table.model.TableCell;
import lombok.Getter;
import lombok.Setter;
import org.openqa.selenium.support.FindBy;

/** Visible location row fields and row-specific actions. */
@Getter
@Setter
@TableInfo(tableContainerLocator = @FindBy(css = ".oxd-table"),
      rowsLocator = @FindBy(css = LocationRow.Locators.ROWS),
      headerRowLocator = @FindBy(css = ".oxd-table-header .oxd-table-row"))
public class LocationRow {
   @TableCellLocator(cellLocator = @FindBy(css = "[role=cell]:nth-child(2)"))
   private TableCell name;

   @TableCellLocator(cellLocator = @FindBy(css = "[role=cell]:nth-child(3)"))
   private TableCell city;

   @TableCellLocator(cellLocator = @FindBy(css = "[role=cell]:nth-child(4)"))
   private TableCell country;

   @TableCellLocator(cellLocator = @FindBy(css = "[role=cell]:nth-child(5)"))
   private TableCell phone;

   @CustomCellInsertion(insertionFunction = SkillRow.ClickAction.class)
   @TableCellLocator(cellLocator = @FindBy(css = "button:has(.bi-pencil-fill)"))
   private TableCell edit;

   @CustomCellInsertion(insertionFunction = SkillRow.ClickAction.class)
   @TableCellLocator(cellLocator = @FindBy(css = ".oxd-checkbox-input"))
   private TableCell select;

   /**
    * Declares fields for table operations.
    *
    * @author Cyborg Code Syndicate 💍👨💻
    */
   public static final class Fields {
      public static final TableField<LocationRow> NAME = TableField.of(LocationRow::setName);
      public static final TableField<LocationRow> CITY = TableField.of(LocationRow::setCity);
      public static final TableField<LocationRow> COUNTRY = TableField.of(LocationRow::setCountry);
      public static final TableField<LocationRow> PHONE = TableField.of(LocationRow::setPhone);
      public static final TableField<LocationRow> EDIT = TableField.of(LocationRow::setEdit);
      public static final TableField<LocationRow> SELECT = TableField.of(LocationRow::setSelect);

      private Fields() {
      }
   }

   /**
    * Locators kept separate from reflected cell fields.
    *
    * @author Cyborg Code Syndicate 💍👨💻
    */
   public static final class Locators {
      public static final String ROWS = ".oxd-table-body .oxd-table-card > .oxd-table-row--with-border";

      private Locators() {
      }
   }
}
