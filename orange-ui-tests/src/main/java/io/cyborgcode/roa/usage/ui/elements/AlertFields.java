package io.cyborgcode.roa.usage.ui.elements;

import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.selenium.AlertUiElement;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.usage.ui.types.AlertFieldTypes;
import java.util.function.Consumer;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Feedback emitted by successful Skills mutations.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum AlertFields implements AlertUiElement {
   SUCCESS;

   @Override
   public By locator() {
      return By.cssSelector(".oxd-toast-content--success .oxd-text--toast-title");
   }

   @Override
   @SuppressWarnings("unchecked")
   public <T extends ComponentType> T componentType() {
      return (T) AlertFieldTypes.OXD_ALERT;
   }

   @Override
   public Enum<?> enumImpl() {
      return this;
   }

   @Override
   public Consumer<SmartWebDriver> before() {
      return driver -> driver.getWait().until(ExpectedConditions.visibilityOfElementLocated(locator()));
   }
}
