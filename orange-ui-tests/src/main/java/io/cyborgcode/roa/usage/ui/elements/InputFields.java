package io.cyborgcode.roa.usage.ui.elements;

import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.selenium.InputUiElement;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.usage.ui.types.InputFieldTypes;
import java.util.function.Consumer;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Declares application input locators.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum InputFields implements InputUiElement {

   USERNAME(By.cssSelector("input[name=username]"), InputFieldTypes.OXD_INPUT),
   PASSWORD(By.cssSelector("input[name=password]"), InputFieldTypes.OXD_INPUT),
   NAME(By.cssSelector(".oxd-form .oxd-input-group input"), InputFieldTypes.OXD_INPUT),
   DESCRIPTION(By.cssSelector(".oxd-form textarea"), InputFieldTypes.OXD_INPUT);

   /**
    * Provides annotation-compatible names for the enclosing enum.
    *
    * @author Cyborg Code Syndicate 💍👨💻
    */
   public static final class Data {
      public static final String USERNAME = "USERNAME";
      public static final String PASSWORD = "PASSWORD";
      public static final String NAME = "NAME";
      public static final String DESCRIPTION = "DESCRIPTION";

      private Data() {
      }
   }

   private final By locator;
   private final InputFieldTypes componentType;
   private final Consumer<SmartWebDriver> before;
   private final Consumer<SmartWebDriver> after;

   InputFields(By locator, InputFieldTypes componentType) {
      this(locator, componentType, driver -> {
      }, driver -> {
      });
   }

   InputFields(By locator, InputFieldTypes componentType,
               Consumer<SmartWebDriver> before, Consumer<SmartWebDriver> after) {
      this.locator = locator;
      this.componentType = componentType;
      this.before = before;
      this.after = after;
   }

   @Override
   public By locator() {
      return locator;
   }

   @Override
   public <T extends ComponentType> T componentType() {
      return (T) componentType;
   }

   @Override
   public Enum<?> enumImpl() {
      return this;
   }

   @Override
   public Consumer<SmartWebDriver> before() {
      return driver -> {
         driver.getWait().until(ExpectedConditions.visibilityOfElementLocated(locator));
         before.accept(driver);
      };
   }

   @Override
   public Consumer<SmartWebDriver> after() {
      return after;
   }
}
