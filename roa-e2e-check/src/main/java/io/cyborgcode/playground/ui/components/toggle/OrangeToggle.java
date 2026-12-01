package io.cyborgcode.playground.ui.components.toggle;

import io.cyborgcode.playground.ui.components.OrangeChoices;
import io.cyborgcode.playground.ui.types.ToggleType;
import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.toggle.Toggle;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import org.openqa.selenium.By;

@ImplementationOfType(ToggleType.Data.OXD_TOGGLE)
public final class OrangeToggle extends OrangeChoices implements Toggle {
   public OrangeToggle(SmartWebDriver driver) {
      super(driver, ".oxd-switch-wrapper input[type=checkbox]");
   }

   @Override
   public void activate(SmartWebElement parent, String text) {
      set(labeledInput(parent, text), true);
   }

   @Override
   public void activate(String text) {
      activate(null, text);
   }

   @Override
   public void activate(By locator) {
      set(choice(locator), true);
   }

   @Override
   public void deactivate(SmartWebElement parent, String text) {
      set(labeledInput(parent, text), false);
   }

   @Override
   public void deactivate(String text) {
      deactivate(null, text);
   }

   @Override
   public void deactivate(By locator) {
      set(choice(locator), false);
   }

   @Override
   public boolean isEnabled(SmartWebElement parent, String text) {
      return labeledInput(parent, text).isEnabled();
   }

   @Override
   public boolean isEnabled(String text) {
      return isEnabled(null, text);
   }

   @Override
   public boolean isEnabled(By locator) {
      return choice(locator).isEnabled();
   }

   @Override
   public boolean isActivated(SmartWebElement parent, String text) {
      return labeledInput(parent, text).isSelected();
   }

   @Override
   public boolean isActivated(String text) {
      return isActivated(null, text);
   }

   @Override
   public boolean isActivated(By locator) {
      return choice(locator).isSelected();
   }
}
