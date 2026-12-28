package io.cyborgcode.playground.ui.elements;

import io.cyborgcode.playground.ui.types.ItemListType;
import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.selenium.ListUiElement;
import org.openqa.selenium.By;

public enum NavigationList implements ListUiElement {
   MAIN;

   @Override
   public By locator() {
      return By.cssSelector("aside ul.oxd-main-menu");
   }

   @Override
   public Enum<?> enumImpl() {
      return this;
   }

   @Override
   @SuppressWarnings("unchecked")
   public <T extends ComponentType> T componentType() {
      return (T) ItemListType.OXD_LIST;
   }
}
