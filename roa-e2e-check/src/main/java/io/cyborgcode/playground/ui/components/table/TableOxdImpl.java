package io.cyborgcode.playground.ui.components.table;

import io.cyborgcode.playground.ui.functions.SharedUiFunctions;
import io.cyborgcode.playground.ui.types.TableTypes;
import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.table.service.TableImpl;
import io.cyborgcode.roa.ui.components.table.sort.SortingStrategy;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * OrangeHRM "oxd" implementation of the ROA table component.
 *
 * <p>Reading, row lookup, cell clicks and insertions come from {@link TableImpl}. This class adds
 * column sorting, which ROA leaves to the application: a sortable OrangeHRM header cell holds a sort
 * icon that opens a menu with an ascending and a descending item. The items are told apart by their
 * icons, not by their translated labels, and the sort reloads the rows from the server.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@ImplementationOfType(TableTypes.Data.OXD_TABLE)
public class TableOxdImpl extends TableImpl {

   private static final By SORT_ICON = By.cssSelector(".oxd-table-header-sort-icon");
   private static final By ASCENDING_ITEM =
         By.cssSelector(".oxd-table-header-sort-dropdown.--active li:has(i.bi-sort-alpha-down)");
   private static final By DESCENDING_ITEM =
         By.cssSelector(".oxd-table-header-sort-dropdown.--active li:has(i.bi-sort-alpha-up)");

   public TableOxdImpl(SmartWebDriver driver) {
      super(driver);
   }

   /**
    * Sorts the column of the given header cell through its sort menu and waits for the reload.
    *
    * @param headerCell      header cell of the column to sort
    * @param sortingStrategy {@link SortingStrategy#ASC} or {@link SortingStrategy#DESC}
    * @throws UnsupportedOperationException for {@link SortingStrategy#NO_SORT}, which OrangeHRM does not offer
    */
   @Override
   protected void sortTable(SmartWebElement headerCell, SortingStrategy sortingStrategy) {
      if (sortingStrategy == SortingStrategy.NO_SORT) {
         throw new UnsupportedOperationException("OrangeHRM tables cannot remove a column sort");
      }
      By sortItem = sortingStrategy == SortingStrategy.ASC ? ASCENDING_ITEM : DESCENDING_ITEM;
      headerCell.findSmartElement(SORT_ICON).click();
      driver.getWait().until(ExpectedConditions.visibilityOfNestedElementsLocatedBy(headerCell, sortItem));
      headerCell.findSmartElement(sortItem).click();
      SharedUiFunctions.waitForTableReload(driver);
   }

}
