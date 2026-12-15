package io.cyborgcode.playground.ui.components;

import io.cyborgcode.roa.ui.components.base.BaseComponent;
import io.cyborgcode.roa.ui.selenium.locating.SmartFinder;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import java.util.Arrays;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;

public abstract class OxdElements extends BaseComponent {
   protected OxdElements(SmartWebDriver driver) {
      super(driver);
   }

   protected SmartWebElement find(SmartWebElement parent, By locator) {
      return parent == null ? driver.findSmartElement(locator) : parent.findSmartElement(locator);
   }

   protected List<SmartWebElement> findAll(SmartWebElement parent, By locator) {
      // Closed dropdowns and absent loaders have a valid empty collection.
      return parent == null
            ? SmartFinder.findElementsNoWrap(driver.getOriginal(), locator)
            : SmartFinder.findElementsNoWrap(parent, locator);
   }

   protected SmartWebElement labeled(SmartWebElement parent, By locator, String label) {
      if (label == null) {
         return find(parent, locator);
      }
      return findAll(parent, locator).stream()
            .filter(element -> label.equals(element.getText().strip()))
            .findFirst()
            .orElseThrow(() -> new NoSuchElementException("No control labeled " + label));
   }

   protected List<SmartWebElement> located(By... locators) {
      return Arrays.stream(locators).map(driver::findSmartElement).toList();
   }
}
