package io.cyborgcode.roa.usage.ui.components.table;

import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.table.service.TableImpl;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import io.cyborgcode.roa.usage.ui.types.TableFieldTypes;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.decorators.Decorated;

/**
 * Reads OXD table rows, including a valid empty result.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@ImplementationOfType(TableFieldTypes.Data.OXD_TABLE)
public final class TableOxdImpl extends TableImpl {
   /** Initializes the component for the current browser. */
   public TableOxdImpl(SmartWebDriver driver) {
      super(driver);
   }

   @Override
   protected List<SmartWebElement> getRows(SmartWebElement table, By locator, String description) {
      // The ROA locator recovery treats a valid empty collection as a missing element.
      WebElement original = table.getOriginal();
      if (original instanceof Decorated<?> decorated && decorated.getOriginal() instanceof WebElement element) {
         original = element;
      }
      return original.findElements(locator).stream().filter(WebElement::isDisplayed)
            .map(row -> new SmartWebElement(row, table.getDriver())).toList();
   }
}
