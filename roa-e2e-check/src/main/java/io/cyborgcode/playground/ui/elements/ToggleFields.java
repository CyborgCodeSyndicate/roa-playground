package io.cyborgcode.playground.ui.elements;

import io.cyborgcode.playground.ui.types.ToggleType;
import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.selenium.ToggleUiElement;
import org.openqa.selenium.By;

public enum ToggleFields implements ToggleUiElement {
   CREATE_LOGIN(By.cssSelector(".oxd-switch-wrapper input[type=checkbox]"));

   private final By locator;

   ToggleFields(By locator) {
      this.locator = locator;
   }

   @Override
   public By locator() {
      return locator;
   }

   @Override
   public Enum<?> enumImpl() {
      return this;
   }

   @Override
   @SuppressWarnings("unchecked")
   public <T extends ComponentType> T componentType() {
      return (T) ToggleType.OXD_TOGGLE;
   }
}
