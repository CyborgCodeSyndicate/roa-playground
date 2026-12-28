package io.cyborgcode.playground.ui.elements;

import io.cyborgcode.playground.ui.types.CheckboxType;
import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.selenium.CheckboxUiElement;
import org.openqa.selenium.By;

public enum CheckboxFields implements CheckboxUiElement {
   FIRST_SKILL(By.cssSelector(".oxd-table-body .oxd-table-card input[type=checkbox]"));

   private final By locator;

   CheckboxFields(By locator) {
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
      return (T) CheckboxType.OXD_CHECKBOX;
   }
}
