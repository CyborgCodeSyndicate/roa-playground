package io.cyborgcode.roa.usage.ui.elements;

import io.cyborgcode.roa.ui.components.table.base.TableComponentType;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.service.tables.TableElement;
import io.cyborgcode.roa.usage.ui.model.tables.LocationRow;
import io.cyborgcode.roa.usage.ui.model.tables.SkillRow;
import io.cyborgcode.roa.usage.ui.types.TableFieldTypes;
import java.util.function.Consumer;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Declares application table locators and readiness checks.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum Tables implements TableElement<Tables> {

   SKILLS(SkillRow.class),
   LOCATIONS(LocationRow.class, TableFieldTypes.OXD_TABLE, driver -> {
      driver.getWait().until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".oxd-loading-spinner")));
      driver.getWait().until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".oxd-table-header")));
   }, driver -> {
   });

   private final Class<?> rowRepresentationClass;
   private final TableComponentType tableType;
   private final Consumer<SmartWebDriver> before;
   private final Consumer<SmartWebDriver> after;

   <T> Tables(final Class<T> rowRepresentationClass) {
      this(rowRepresentationClass, null, driver -> {
      }, driver -> {
      });
   }

   <T> Tables(final Class<T> rowRepresentationClass, TableComponentType tableType,
              Consumer<SmartWebDriver> before, Consumer<SmartWebDriver> after) {
      this.rowRepresentationClass = rowRepresentationClass;
      this.tableType = tableType;
      this.before = before;
      this.after = after;
   }

   @Override
   public <T extends TableComponentType> T tableType() {
      return tableType != null ? (T) tableType : TableElement.super.tableType();
   }

   @Override
   public <T> Class<T> rowsRepresentationClass() {
      return (Class<T>) rowRepresentationClass;
   }

   @Override
   public Tables enumImpl() {
      return this;
   }

   @Override
   public Consumer<SmartWebDriver> before() {
      return driver -> {
         driver.getWait().until(ExpectedConditions.invisibilityOfElementLocated(By.cssSelector(".oxd-form-loader")));
         driver.getWait().until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".oxd-table")));
         if (this == LOCATIONS) {
            before.accept(driver);
            return;
         }
         driver.getWait().until(ignored -> {
            try {
               var rows = driver.findSmartElements(By.cssSelector(SkillRow.Locators.ROWS));
               return !rows.isEmpty() && rows.stream().allMatch(row ->
                     row.findSmartElements(By.cssSelector(SkillRow.Locators.NAME_CELL)).stream()
                           .anyMatch(cell -> cell.isDisplayed())
                           && row.findSmartElements(By.cssSelector(SkillRow.Locators.DESCRIPTION_CELL)).stream()
                           .anyMatch(cell -> cell.isDisplayed()));
            } catch (StaleElementReferenceException exception) {
               return false;
            }
         });
         before.accept(driver);
      };
   }

   @Override
   public Consumer<SmartWebDriver> after() {
      return after;
   }
}
