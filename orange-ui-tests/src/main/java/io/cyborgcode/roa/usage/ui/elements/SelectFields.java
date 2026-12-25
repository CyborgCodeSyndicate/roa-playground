package io.cyborgcode.roa.usage.ui.elements;

import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.selenium.SelectUiElement;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.usage.ui.types.SelectFieldTypes;
import java.util.function.Consumer;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Select controls used in OrangeHRM.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum SelectFields implements SelectUiElement {
   LOCATION_COUNTRY(By.xpath("//label[normalize-space()='Country' or normalize-space()='general.country']"
         + "/../following-sibling::div//div["
         + "contains(@class,'oxd-select-wrapper')]"), SelectFieldTypes.OXD_SELECT);

   /**
    * Provides annotation-compatible select names.
    *
    * @author Cyborg Code Syndicate 💍👨💻
    */
   public static final class Data {
      public static final String LOCATION_COUNTRY = "LOCATION_COUNTRY";

      private Data() {
      }
   }

   private final By locator;
   private final SelectFieldTypes componentType;

   SelectFields(By locator, SelectFieldTypes componentType) {
      this.locator = locator;
      this.componentType = componentType;
   }

   @Override
   public By locator() {
      return locator;
   }

   @Override
   @SuppressWarnings("unchecked")
   public <T extends ComponentType> T componentType() {
      return (T) componentType;
   }

   @Override
   public Enum<?> enumImpl() {
      return this;
   }

   @Override
   public Consumer<SmartWebDriver> before() {
      return driver -> driver.getWait().until(ExpectedConditions.visibilityOfElementLocated(locator));
   }
}
