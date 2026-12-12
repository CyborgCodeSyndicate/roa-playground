package io.cyborgcode.playground.ui.components.button;

import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.base.BaseComponent;
import io.cyborgcode.roa.ui.components.button.Button;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import io.cyborgcode.playground.ui.types.ButtonFieldTypes;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * OrangeHRM "oxd" implementation of the {@link Button} component interface.
 *
 * <p>Handles {@code button.oxd-button} text buttons, {@code button.oxd-icon-button} icon buttons in
 * table rows and other clickable controls such as the user menu in the top bar. Buttons are found
 * by locator, by visible text or inside a container.
 *
 * <p>Enabled state follows the {@code disabled} DOM attribute; visibility follows the rendered state
 * of the element.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@ImplementationOfType(ButtonFieldTypes.Data.OXD_BUTTON)
public class ButtonOxdImpl extends BaseComponent implements Button {

   private static final By BUTTON_LOCATOR = By.tagName("button");
   private static final String DISABLED_ATTRIBUTE = "disabled";

   public ButtonOxdImpl(SmartWebDriver driver) {
      super(driver);
   }

   @Override
   public void click(final SmartWebElement container, final String buttonText) {
      findButton(container.findSmartElements(BUTTON_LOCATOR), buttonText).click();
   }

   @Override
   public void click(final SmartWebElement container) {
      findButton(container.findSmartElements(BUTTON_LOCATOR), null).click();
   }

   @Override
   public void click(final String buttonText) {
      findButton(driver.findSmartElements(BUTTON_LOCATOR), buttonText).click();
   }

   @Override
   public void click(final By buttonLocator) {
      driver.findSmartElement(buttonLocator).click();
   }

   @Override
   public boolean isEnabled(final SmartWebElement container, final String buttonText) {
      return isButtonEnabled(findButton(container.findSmartElements(BUTTON_LOCATOR), buttonText));
   }

   @Override
   public boolean isEnabled(final SmartWebElement container) {
      return isButtonEnabled(findButton(container.findSmartElements(BUTTON_LOCATOR), null));
   }

   @Override
   public boolean isEnabled(final String buttonText) {
      return isButtonEnabled(findButton(driver.findSmartElements(BUTTON_LOCATOR), buttonText));
   }

   @Override
   public boolean isEnabled(final By buttonLocator) {
      return isButtonEnabled(driver.findSmartElement(buttonLocator));
   }

   @Override
   public boolean isVisible(final SmartWebElement container, final String buttonText) {
      return findButton(container.findSmartElements(BUTTON_LOCATOR), buttonText).isDisplayed();
   }

   @Override
   public boolean isVisible(final SmartWebElement container) {
      return findButton(container.findSmartElements(BUTTON_LOCATOR), null).isDisplayed();
   }

   @Override
   public boolean isVisible(final String buttonText) {
      return findButton(driver.findSmartElements(BUTTON_LOCATOR), buttonText).isDisplayed();
   }

   @Override
   public boolean isVisible(final By buttonLocator) {
      return driver.getOriginal().findElements(buttonLocator).stream().anyMatch(WebElement::isDisplayed);
   }

   @Override
   public void clickElementInCell(final SmartWebElement cell) {
      cell.click();
   }

   private SmartWebElement findButton(List<SmartWebElement> buttons, String buttonText) {
      return buttons.stream()
            .filter(button -> buttonText == null || button.getText().trim().contains(buttonText))
            .findFirst()
            .orElseThrow(() -> new NoSuchElementException(String.format("Button with text %s not found", buttonText)));
   }

   private boolean isButtonEnabled(SmartWebElement button) {
      return button.getDomAttribute(DISABLED_ATTRIBUTE) == null;
   }

}
