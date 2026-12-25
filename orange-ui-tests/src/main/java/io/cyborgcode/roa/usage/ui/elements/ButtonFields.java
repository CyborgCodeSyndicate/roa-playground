package io.cyborgcode.roa.usage.ui.elements;

import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.selenium.ButtonUiElement;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.usage.ui.types.ButtonFieldTypes;
import java.util.function.Consumer;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Declares application button locators.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum ButtonFields implements ButtonUiElement {

   LOGIN(By.cssSelector("button[type=submit]"), ButtonFieldTypes.OXD_BUTTON),
   SAVE(By.cssSelector("button[type=submit]"), ButtonFieldTypes.OXD_BUTTON),
   ADD(By.cssSelector(".orangehrm-header-container button"), ButtonFieldTypes.OXD_BUTTON),
   CONFIRM_DELETE(By.cssSelector(".orangehrm-dialog-popup button.oxd-button--label-danger"),
         ButtonFieldTypes.OXD_BUTTON),
   LOCATION_SEARCH(By.cssSelector(".oxd-table-filter button[type=submit]"), ButtonFieldTypes.OXD_BUTTON,
         driver -> driver.getWait().until(ExpectedConditions.visibilityOfElementLocated(
               By.cssSelector(".oxd-table-filter button[type=submit]"))), driver -> {
   }),
   LOCATION_RESET(By.xpath("//button[normalize-space()='Reset'"
         + " or normalize-space()='general.reset']"), ButtonFieldTypes.OXD_BUTTON),
   LOCATION_CANCEL(By.xpath("//button[normalize-space()='Cancel'"
         + " or normalize-space()='general.cancel']"), ButtonFieldTypes.OXD_BUTTON),
   LOCATION_DELETE_SELECTED(By.xpath("//button[normalize-space()='Delete Selected'"
         + " or normalize-space()='general.delete_selected']"), ButtonFieldTypes.OXD_BUTTON),
   LOCATION_CANCEL_DELETE(By.cssSelector(".orangehrm-dialog-popup button.oxd-button--ghost"),
         ButtonFieldTypes.OXD_BUTTON);

   private final By locator;
   private final ButtonFieldTypes componentType;
   private final Consumer<SmartWebDriver> before;
   private final Consumer<SmartWebDriver> after;

   ButtonFields(By locator, ButtonFieldTypes componentType) {
      this(locator, componentType, driver -> {
      }, driver -> {
      });
   }

   ButtonFields(By locator, ButtonFieldTypes componentType,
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
      return before;
   }

   @Override
   public Consumer<SmartWebDriver> after() {
      return after;
   }
}
