package io.cyborgcode.roa.usage.ui.components.button;

import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.button.Button;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import io.cyborgcode.roa.usage.ui.components.OxdElements;
import io.cyborgcode.roa.usage.ui.types.ButtonFieldTypes;
import org.openqa.selenium.By;

/**
 * Implements OXD button interactions.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@ImplementationOfType(ButtonFieldTypes.Data.OXD_BUTTON)
public class ButtonOxdImpl extends OxdElements implements Button {
   private final By controls;

   /** Creates the OXD button component with its browser driver. */
   public ButtonOxdImpl(SmartWebDriver driver) {
      this(driver, By.cssSelector("button"));
   }

   /** Creates the OXD button component with its browser driver. */
   protected ButtonOxdImpl(SmartWebDriver driver, By controls) {
      super(driver);
      this.controls = controls;
   }

   /** Finds the button with the requested text. */
   protected SmartWebElement control(SmartWebElement container, String text) {
      return labeled(container, controls, text);
   }

   @Override
   public void click(SmartWebElement container, String text) {
      control(container, text).click();
   }

   @Override
   public void click(SmartWebElement container) {
      control(container, null).click();
   }

   @Override
   public void click(String text) {
      control(null, text).click();
   }

   @Override
   public void click(By locator) {
      driver
            .getWait()
            .until(ignored ->
                  findAll(null, locator).stream()
                        .filter(element -> element.isDisplayed() && element.isEnabled())
                        .findFirst()
                        .orElse(null))
            .click();
   }

   @Override
   public boolean isEnabled(SmartWebElement container, String text) {
      return control(container, text).isEnabled();
   }

   @Override
   public boolean isEnabled(SmartWebElement container) {
      return control(container, null).isEnabled();
   }

   @Override
   public boolean isEnabled(String text) {
      return control(null, text).isEnabled();
   }

   @Override
   public boolean isEnabled(By locator) {
      return find(null, locator).isEnabled();
   }

   @Override
   public boolean isVisible(SmartWebElement container, String text) {
      return control(container, text).isDisplayed();
   }

   @Override
   public boolean isVisible(SmartWebElement container) {
      return control(container, null).isDisplayed();
   }

   @Override
   public boolean isVisible(String text) {
      return control(null, text).isDisplayed();
   }

   @Override
   public boolean isVisible(By locator) {
      return findAll(null, locator).stream().anyMatch(SmartWebElement::isDisplayed);
   }

   @Override
   public void clickElementInCell(SmartWebElement cell) {
      cell.click();
   }
}
