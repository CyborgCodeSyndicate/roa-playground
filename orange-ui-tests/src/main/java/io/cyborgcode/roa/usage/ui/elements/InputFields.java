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
   DESCRIPTION(By.cssSelector(".oxd-form textarea"), InputFieldTypes.OXD_INPUT),
   LOCATION_NAME(By.xpath("//label[normalize-space()='Name'"
         + " or normalize-space()='general.name']/../following-sibling::div//input"),
         InputFieldTypes.OXD_INPUT),
   LOCATION_CITY(By.xpath("//label[normalize-space()='City'"
         + " or normalize-space()='general.city']/../following-sibling::div//input"),
         InputFieldTypes.OXD_INPUT),
   LOCATION_STATE(By.xpath("//label[normalize-space()='State/Province'"
         + " or normalize-space()='general.state_province']/../following-sibling::div//input"),
         InputFieldTypes.OXD_INPUT),
   LOCATION_ZIP(By.xpath("//label[normalize-space()='Zip/Postal Code'"
         + " or normalize-space()='general.zip_postal_code']/../following-sibling::div//input"),
         InputFieldTypes.OXD_INPUT),
   LOCATION_PHONE(By.xpath("//label[normalize-space()='Phone'"
         + " or normalize-space()='general.phone']/../following-sibling::div//input"),
         InputFieldTypes.OXD_INPUT),
   LOCATION_FAX(By.xpath("//label[normalize-space()='Fax'"
         + " or normalize-space()='general.fax']/../following-sibling::div//input"),
         InputFieldTypes.OXD_INPUT),
   LOCATION_ADDRESS(By.xpath("//label[normalize-space()='Address'"
         + " or normalize-space()='admin.address']/../following-sibling::div//textarea"),
         InputFieldTypes.OXD_INPUT),
   LOCATION_NOTES(By.xpath("//label[normalize-space()='Notes'"
         + " or normalize-space()='general.notes' or normalize-space()='general.note']"
         + "/../following-sibling::div//textarea"),
         InputFieldTypes.OXD_INPUT);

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

      public static final String LOCATION_NAME = "LOCATION_NAME";
      public static final String LOCATION_CITY = "LOCATION_CITY";
      public static final String LOCATION_STATE = "LOCATION_STATE";
      public static final String LOCATION_ZIP = "LOCATION_ZIP";
      public static final String LOCATION_PHONE = "LOCATION_PHONE";
      public static final String LOCATION_FAX = "LOCATION_FAX";
      public static final String LOCATION_ADDRESS = "LOCATION_ADDRESS";
      public static final String LOCATION_NOTES = "LOCATION_NOTES";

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
