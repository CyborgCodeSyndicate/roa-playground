package io.cyborgcode.playground.ui.components.alert;

import io.cyborgcode.playground.ui.components.OxdElements;
import io.cyborgcode.playground.ui.types.AlertType;
import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.alert.Alert;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import org.openqa.selenium.By;

@ImplementationOfType(AlertType.Data.OXD_ALERT)
public final class OrangeAlert extends OxdElements implements Alert {
   public OrangeAlert(SmartWebDriver driver) {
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
      return findAll(null, locator).stream().anyMatch(SmartWebElement::isDisplayed);
   }
}
