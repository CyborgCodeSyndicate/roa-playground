package io.cyborgcode.playground.ui.functions.table;

import io.cyborgcode.roa.ui.components.table.insertion.CellInsertionFunction;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import org.openqa.selenium.By;

/**
 * Ticks or clears the selection checkbox in the first cell of an OrangeHRM table row.
 *
 * <p>The value is {@code "true"} to select the row or {@code "false"} to clear it; a row already in
 * that state is left alone. Selected rows enable the table's "Delete Selected" action. The native
 * checkbox is hidden, so its state is read from the input and the click goes to the visible box.
 *
 * <p>Every OrangeHRM list table has this checkbox column, so any row model can map it with
 * {@code @CustomCellInsertion(insertionFunction = RowCheckboxInsertion.class)}.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class RowCheckboxInsertion implements CellInsertionFunction {

   private static final By CHECKBOX_INPUT = By.cssSelector("input[type='checkbox']");
   private static final By CHECKBOX_BOX = By.cssSelector("span.oxd-checkbox-input");

   @Override
   public void cellInsertionFunction(SmartWebElement cellElement, String... values) {
      boolean select = Boolean.parseBoolean(values[0]);
      if (cellElement.findSmartElement(CHECKBOX_INPUT).isSelected() != select) {
         cellElement.findSmartElement(CHECKBOX_BOX).click();
      }
   }

}
