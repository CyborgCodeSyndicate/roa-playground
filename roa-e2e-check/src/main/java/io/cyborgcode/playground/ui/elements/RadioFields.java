package io.cyborgcode.playground.ui.elements;

import io.cyborgcode.playground.ui.types.RadioType;
import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.selenium.RadioUiElement;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import java.util.function.Consumer;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

public enum RadioFields implements RadioUiElement {
   ENTITLEMENT_YES(By.cssSelector(".oxd-radio-wrapper input[type=radio][value=true]")),
   ENTITLEMENT_NO(By.cssSelector(".oxd-radio-wrapper input[type=radio][value=false]"));

   private final By locator;

   RadioFields(By locator) {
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
      return (T) RadioType.OXD_RADIO;
   }

   @Override
   public Consumer<SmartWebDriver> before() {
      return driver -> driver.getWait().until(ExpectedConditions.presenceOfElementLocated(locator));
   }
}
