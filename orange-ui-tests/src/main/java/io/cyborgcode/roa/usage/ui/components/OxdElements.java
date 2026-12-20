package io.cyborgcode.roa.usage.ui.components;

import io.cyborgcode.roa.ui.components.base.BaseComponent;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;

/**
 * Provides shared OXD element lookup operations.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public abstract class OxdElements extends BaseComponent {
   /** Creates the shared OXD lookup component with its browser driver. */
   protected OxdElements(SmartWebDriver driver) {
      super(driver);
   }

   /** Finds a matching child element. */
   protected SmartWebElement find(SmartWebElement parent, By locator) {
      return parent == null ? driver.findSmartElement(locator) : parent.findSmartElement(locator);
   }

   /** Finds all matching child elements. */
   protected List<SmartWebElement> findAll(SmartWebElement parent, By locator) {
      return parent == null ? driver.findSmartElements(locator) : parent.findSmartElements(locator);
   }

   /** Finds a child element by its visible label. */
   protected SmartWebElement labeled(SmartWebElement parent, By locator, String label) {
      if (label == null) {
         return find(parent, locator);
      }
      return findAll(parent, locator).stream()
            .filter(element -> label.equals(element.getText().strip()))
            .findFirst()
            .orElseThrow(() -> new NoSuchElementException("No control labeled " + label));
   }
}
