package io.cyborgcode.playground.ui.elements;

import io.cyborgcode.playground.ui.types.LoaderType;
import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.selenium.LoaderUiElement;
import org.openqa.selenium.By;

public enum LoaderFields implements LoaderUiElement {
   FORM(By.cssSelector(".oxd-form-loader .oxd-loading-spinner"));

   private final By locator;

   LoaderFields(By locator) {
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
      return (T) LoaderType.OXD_LOADER;
   }
}
