package io.cyborgcode.playground.ui.components.toggle;

import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.base.BaseComponent;
import io.cyborgcode.roa.ui.components.toggle.Toggle;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import io.cyborgcode.playground.ui.types.ToggleFieldTypes;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;

import java.util.List;

/**
 * OrangeHRM "oxd" implementation of the {@link Toggle} component interface.
 *
 * <p>An oxd switch is a {@code div.oxd-switch-wrapper} holding a hidden checkbox and the visible
 * {@code span.oxd-switch-input} the user clicks. The checkbox's {@code checked} property tells
 * whether the switch is on. Element locators point at the wrapper; text-based lookups match the
 * text of the form row around the switch, because the switch itself has no label.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@ImplementationOfType(ToggleFieldTypes.Data.OXD_TOGGLE)
public class ToggleOxdImpl extends BaseComponent implements Toggle {

   private static final By SWITCH_WRAPPER = By.cssSelector("div.oxd-switch-wrapper");
   private static final By SWITCH_HANDLE = By.cssSelector("span.oxd-switch-input");
   private static final By SWITCH_CHECKBOX = By.cssSelector("input[type='checkbox']");
   private static final By SURROUNDING_ROW = By.xpath(
         "./ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' oxd-form-row ')][1]");
   private static final String CHECKED_PROPERTY = "checked";
   private static final String DISABLED_ATTRIBUTE = "disabled";

   public ToggleOxdImpl(SmartWebDriver driver) {
      super(driver);
   }

   @Override
   public void activate(final SmartWebElement container, final String toggleText) {
      switchTo(findByText(container.findSmartElements(SWITCH_WRAPPER), toggleText), true);
   }

   @Override
   public void activate(final String toggleText) {
      switchTo(findByText(driver.findSmartElements(SWITCH_WRAPPER), toggleText), true);
   }

   @Override
   public void activate(final By toggleLocator) {
      switchTo(driver.findSmartElement(toggleLocator), true);
   }

   @Override
   public void deactivate(final SmartWebElement container, final String toggleText) {
      switchTo(findByText(container.findSmartElements(SWITCH_WRAPPER), toggleText), false);
   }

   @Override
   public void deactivate(final String toggleText) {
      switchTo(findByText(driver.findSmartElements(SWITCH_WRAPPER), toggleText), false);
   }

   @Override
   public void deactivate(final By toggleLocator) {
      switchTo(driver.findSmartElement(toggleLocator), false);
   }

   @Override
   public boolean isEnabled(final SmartWebElement container, final String toggleText) {
      return isSwitchEnabled(findByText(container.findSmartElements(SWITCH_WRAPPER), toggleText));
   }

   @Override
   public boolean isEnabled(final String toggleText) {
      return isSwitchEnabled(findByText(driver.findSmartElements(SWITCH_WRAPPER), toggleText));
   }

   @Override
   public boolean isEnabled(final By toggleLocator) {
      return isSwitchEnabled(driver.findSmartElement(toggleLocator));
   }

   @Override
   public boolean isActivated(final SmartWebElement container, final String toggleText) {
      return isSwitchOn(findByText(container.findSmartElements(SWITCH_WRAPPER), toggleText));
   }

   @Override
   public boolean isActivated(final String toggleText) {
      return isSwitchOn(findByText(driver.findSmartElements(SWITCH_WRAPPER), toggleText));
   }

   @Override
   public boolean isActivated(final By toggleLocator) {
      return isSwitchOn(driver.findSmartElement(toggleLocator));
   }

   private void switchTo(SmartWebElement wrapper, boolean on) {
      if (isSwitchOn(wrapper) != on) {
         wrapper.findSmartElement(SWITCH_HANDLE).click();
      }
   }

   private boolean isSwitchOn(SmartWebElement wrapper) {
      return Boolean.parseBoolean(wrapper.findSmartElement(SWITCH_CHECKBOX).getDomProperty(CHECKED_PROPERTY));
   }

   private boolean isSwitchEnabled(SmartWebElement wrapper) {
      return wrapper.findSmartElement(SWITCH_CHECKBOX).getDomAttribute(DISABLED_ATTRIBUTE) == null;
   }

   private SmartWebElement findByText(List<SmartWebElement> wrappers, String toggleText) {
      return wrappers.stream()
            .filter(wrapper -> wrapper.findSmartElement(SURROUNDING_ROW).getText().contains(toggleText))
            .findFirst()
            .orElseThrow(() -> new NoSuchElementException(String.format("Switch with text %s not found", toggleText)));
   }

}
