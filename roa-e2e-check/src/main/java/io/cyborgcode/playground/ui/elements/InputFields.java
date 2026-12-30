package io.cyborgcode.playground.ui.elements;

import io.cyborgcode.playground.ui.types.InputType;
import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.selenium.InputUiElement;
import org.openqa.selenium.By;

public enum InputFields implements InputUiElement {
   USERNAME(By.cssSelector("input[name=username]")),
   PASSWORD(By.cssSelector("input[name=password]")),
   NAME(By.cssSelector(".oxd-form .oxd-input-group input")),
   DESCRIPTION(By.cssSelector(".oxd-form textarea")),
   EMPLOYEE_FIRST(By.cssSelector("input[name=firstName]")),
   EMPLOYEE_LAST(By.cssSelector("input[name=lastName]")),
   LOCATION_NAME(By.cssSelector(".oxd-form .oxd-input-group input"));

   public static final class Data {
      public static final String NAME = "NAME";
      public static final String DESCRIPTION = "DESCRIPTION";

      private Data() {}
   }

   private final By locator;

   InputFields(By locator) {
      this.locator = locator;
   }

   @Override
   public By locator() {
      return locator;
   }

   @Override
   @SuppressWarnings("unchecked")
   public <T extends ComponentType> T componentType() {
      return (T) InputType.OXD_INPUT;
   }

   @Override
   public Enum<?> enumImpl() {
      return this;
   }

   @Override
   public java.util.function.Consumer<io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver> before() {
      return driver ->
            driver
                  .getWait()
                  .until(
                        org.openqa.selenium.support.ui.ExpectedConditions.visibilityOfElementLocated(
                              locator));
   }
}
