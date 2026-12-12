package io.cyborgcode.playground.ui.components.alert;

import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.alert.Alert;
import io.cyborgcode.roa.ui.components.base.BaseComponent;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import io.cyborgcode.playground.ui.types.AlertFieldTypes;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;

/**
 * OrangeHRM "oxd" implementation of the {@link Alert} component interface.
 *
 * <p>Covers the inline alerts ({@code div.oxd-alert}, for example the login error) and the toasts
 * ({@code div.oxd-toast}) the application shows after an action. Both render their message in a
 * {@code p.oxd-alert-content-text} or {@code p.oxd-toast-content-text} element.
 *
 * <p>An element locator may point at the alert container or directly at its message; the message
 * text is read from the inner text element when one exists.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@ImplementationOfType(AlertFieldTypes.Data.OXD_ALERT)
public class AlertOxdImpl extends BaseComponent implements Alert {

   private static final By MESSAGE_LOCATOR = By.cssSelector("p.oxd-alert-content-text, p.oxd-text--toast-message");

   public AlertOxdImpl(SmartWebDriver driver) {
      super(driver);
   }

   @Override
   public String getValue(final By alertLocator) {
      return readMessage(driver.findSmartElement(alertLocator));
   }

   @Override
   public String getValue(final SmartWebElement container) {
      return readMessage(container);
   }

   @Override
   public boolean isVisible(final By alertLocator) {
      return driver.getOriginal().findElements(alertLocator).stream().anyMatch(WebElement::isDisplayed);
   }

   @Override
   public boolean isVisible(final SmartWebElement container) {
      return container.isDisplayed();
   }

   private String readMessage(SmartWebElement alert) {
      return alert.findSmartElements(MESSAGE_LOCATOR).stream()
            .findFirst()
            .orElse(alert)
            .getText()
            .trim();
   }

}
