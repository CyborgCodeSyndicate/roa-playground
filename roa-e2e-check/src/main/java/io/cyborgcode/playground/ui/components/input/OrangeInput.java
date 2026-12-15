package io.cyborgcode.playground.ui.components.input;

import io.cyborgcode.playground.ui.components.OxdElements;
import io.cyborgcode.playground.ui.types.InputType;
import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.input.Input;
import io.cyborgcode.roa.ui.selenium.locating.SmartFinder;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.support.ui.ExpectedConditions;

@ImplementationOfType(InputType.Data.OXD_INPUT)
public final class OrangeInput extends OxdElements implements Input {
   private static final By INPUT = By.cssSelector("input:not([type=hidden]), textarea");
   private static final By ERROR = By.cssSelector(".oxd-input-field-error-message");

   public OrangeInput(SmartWebDriver driver) {
      super(driver);
   }

   private SmartWebElement input(SmartWebElement parent, String label) {
      if (label == null) {
         return find(parent, INPUT);
      }
      SmartWebElement group =
            labeled(parent, By.cssSelector(".oxd-input-group__label"), label)
                  .findSmartElement(By.xpath("../.."));
      return group.findSmartElement(INPUT);
   }

   private void replace(SmartWebElement element, String value) {
      if (!element.getDomProperty("value").isEmpty()) {
         element.sendKeys(Keys.CONTROL, "a", Keys.BACK_SPACE);
      }
      if (!value.isEmpty()) {
         element.sendKeys(value);
      }
   }

   private String error(SmartWebElement element) {
      SmartWebElement group = SmartFinder.findElementNoWrap(
            element,
            By.xpath(
                  "ancestor::*[contains(@class,'oxd-input-group')][contains(@class,'oxd-input-field')][1]"));
      return driver.getWait()
            .until(ExpectedConditions.visibilityOfNestedElementsLocatedBy(group.getOriginal(), ERROR))
            .get(0)
            .getText();
   }

   @Override
   public void insert(SmartWebElement container, String value) {
      replace(input(container, null), value);
   }

   @Override
   public void insert(SmartWebElement container, String label, String value) {
      replace(input(container, label), value);
   }

   @Override
   public void insert(String label, String value) {
      replace(input(null, label), value);
   }

   @Override
   public void insert(By locator, String value) {
      replace(find(null, locator), value);
   }

   @Override
   public void clear(SmartWebElement container) {
      insert(container, "");
   }

   @Override
   public void clear(SmartWebElement container, String label) {
      insert(container, label, "");
   }

   @Override
   public void clear(String label) {
      insert(label, "");
   }

   @Override
   public void clear(By locator) {
      insert(locator, "");
   }

   @Override
   public String getValue(SmartWebElement container) {
      return input(container, null).getDomProperty("value");
   }

   @Override
   public String getValue(SmartWebElement container, String label) {
      return input(container, label).getDomProperty("value");
   }

   @Override
   public String getValue(String label) {
      return input(null, label).getDomProperty("value");
   }

   @Override
   public String getValue(By locator) {
      return find(null, locator).getDomProperty("value");
   }

   @Override
   public boolean isEnabled(SmartWebElement container) {
      return input(container, null).isEnabled();
   }

   @Override
   public boolean isEnabled(SmartWebElement container, String label) {
      return input(container, label).isEnabled();
   }

   @Override
   public boolean isEnabled(String label) {
      return input(null, label).isEnabled();
   }

   @Override
   public boolean isEnabled(By locator) {
      return find(null, locator).isEnabled();
   }

   @Override
   public String getErrorMessage(SmartWebElement container) {
      return error(input(container, null));
   }

   @Override
   public String getErrorMessage(SmartWebElement container, String label) {
      return error(input(container, label));
   }

   @Override
   public String getErrorMessage(String label) {
      return error(input(null, label));
   }

   @Override
   public String getErrorMessage(By locator) {
      return error(find(null, locator));
   }
}
