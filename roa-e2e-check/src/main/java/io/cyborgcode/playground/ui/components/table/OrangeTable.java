package io.cyborgcode.playground.ui.components.table;

import io.cyborgcode.playground.ui.types.TableType;
import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.table.service.TableImpl;
import io.cyborgcode.roa.ui.components.table.sort.SortingStrategy;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

@ImplementationOfType(TableType.Data.OXD_TABLE)
public final class OrangeTable extends TableImpl {
   private static final By SORT_MENU = By.cssSelector(".oxd-table-header-sort-icon");

   public OrangeTable(SmartWebDriver driver) {
      super(driver);
   }

   @Override
   protected void sortTable(SmartWebElement headerCell, SortingStrategy sorting) {
      String icon =
            switch (sorting) {
               case ASC -> ".bi-sort-alpha-down";
               case DESC -> ".bi-sort-alpha-up";
               case NO_SORT ->
                     throw new UnsupportedOperationException(
                           "OrangeHRM exposes ascending and descending sort.");
            };
      headerCell.findSmartElement(SORT_MENU).click();
      By option = By.cssSelector(".oxd-table-header-sort-dropdown.--active li:has(" + icon + ")");
      driver
            .getWait()
            .until(ExpectedConditions.visibilityOfNestedElementsLocatedBy(headerCell, option))
            .get(0)
            .click();
   }
}
