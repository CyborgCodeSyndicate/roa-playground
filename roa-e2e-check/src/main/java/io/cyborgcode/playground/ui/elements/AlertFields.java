package io.cyborgcode.playground.ui.elements;

import io.cyborgcode.playground.ui.types.AlertType;
import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.selenium.AlertUiElement;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import java.util.function.Consumer;
import org.openqa.selenium.By;

public enum AlertFields implements AlertUiElement {
   SAVED(By.cssSelector(".oxd-toast-content--success .oxd-text--toast-title"));

   private final By locator;

   AlertFields(By locator) {
      this.locator = locator;
   }

   @Override
   public By locator() {
      return locator;
   }

   @Override
   public Enum<?> enumImpl() {
      return this;
   }

   @Override
   @SuppressWarnings("unchecked")
   public <T extends ComponentType> T componentType() {
      return (T) AlertType.OXD_ALERT;
   }

   @Override
   public Consumer<SmartWebDriver> before() {
      return driver -> driver.waitUntilElementIsShown(locator, 8);
   }
}
