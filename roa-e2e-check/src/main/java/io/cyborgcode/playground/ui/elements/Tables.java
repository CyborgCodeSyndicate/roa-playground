package io.cyborgcode.playground.ui.elements;

import io.cyborgcode.playground.ui.model.tables.EmployeeRow;
import io.cyborgcode.playground.ui.model.tables.SkillRow;
import io.cyborgcode.playground.ui.types.TableType;
import io.cyborgcode.roa.ui.components.table.base.TableComponentType;
import io.cyborgcode.roa.ui.components.table.base.TableField;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.service.tables.TableElement;
import java.util.function.Consumer;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

public enum Tables implements TableElement<Tables> {
   SKILLS(SkillRow.class),
   EMPLOYEES(EmployeeRow.class);

   public static final String CARD_ROWS =
         ".oxd-table-body .oxd-table-card > .oxd-table-row--with-border";
   public static final String ID_CELL = "[role=cell]:nth-child(2)";
   public static final TableField<SkillRow> SKILL_NAME = TableField.of(SkillRow::setName);
   public static final TableField<SkillRow> SKILL_DESCRIPTION =
         TableField.of(SkillRow::setDescription);
   public static final TableField<SkillRow> SKILL_EDIT = TableField.of(SkillRow::setEdit);
   public static final TableField<SkillRow> SKILL_DELETE = TableField.of(SkillRow::setDelete);
   public static final TableField<EmployeeRow> EMPLOYEE_ID =
         TableField.of(EmployeeRow::setEmployeeId);

   private final Class<?> rowType;

   Tables(Class<?> rowType) {
      this.rowType = rowType;
   }

   @Override
   public Consumer<SmartWebDriver> before() {
      return driver ->
            driver
                  .getWait()
                  .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(CARD_ROWS)));
   }

   @Override
   @SuppressWarnings("unchecked")
   public <T> Class<T> rowsRepresentationClass() {
      return (Class<T>) rowType;
   }

   @Override
   @SuppressWarnings("unchecked")
   public <T extends TableComponentType> T tableType() {
      return this == EMPLOYEES ? (T) TableType.OXD_TABLE : TableElement.super.tableType();
   }

   @Override
   public Tables enumImpl() {
      return this;
   }
}
