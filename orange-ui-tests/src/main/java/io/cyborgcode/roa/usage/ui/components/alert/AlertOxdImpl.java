package io.cyborgcode.roa.usage.ui.components.alert;

import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.alert.Alert;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import io.cyborgcode.roa.usage.ui.components.OxdElements;
import io.cyborgcode.roa.usage.ui.types.AlertFieldTypes;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Implements OXD alert interactions.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@ImplementationOfType(AlertFieldTypes.Data.OXD_ALERT)
public final class AlertOxdImpl extends OxdElements implements Alert {
   /** Creates the OXD alert component with its browser driver. */
   public AlertOxdImpl(SmartWebDriver driver) {
      super(driver);
   }

   @Override
   public String getValue(SmartWebElement container) {
      return container.getText();
   }

   @Override
   public String getValue(By locator) {
      return find(null, locator).getText();
   }

   @Override
   public boolean isVisible(SmartWebElement container) {
      return container.isDisplayed();
   }

   @Override
   public boolean isVisible(By locator) {
      try {
         return driver.getWait().until(ExpectedConditions.visibilityOfElementLocated(locator)) != null;
      } catch (TimeoutException exception) {
         return false;
      }
   }
}
