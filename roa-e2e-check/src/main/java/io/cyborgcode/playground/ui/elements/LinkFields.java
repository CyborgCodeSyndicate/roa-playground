package io.cyborgcode.playground.ui.elements;

import io.cyborgcode.playground.ui.types.LinkType;
import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.selenium.LinkUiElement;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import java.util.function.Consumer;
import org.openqa.selenium.By;

public enum LinkFields implements LinkUiElement {
   ADMIN(By.cssSelector("aside a[href$='/admin/viewAdminModule']")),
   PIM(By.cssSelector("aside a[href$='/pim/viewPimModule']")),
   DASHBOARD(By.cssSelector("aside a[href$='/dashboard/index']"));

   private final By locator;

   LinkFields(By locator) {
      this.locator = locator;
   }

   @Override
   public By locator() {
      return locator;
   }

   @Override
   @SuppressWarnings("unchecked")
   public <T extends ComponentType> T componentType() {
      return (T) LinkType.OXD_LINK;
   }

   @Override
   public Enum<?> enumImpl() {
      return this;
   }

   @Override
   public Consumer<SmartWebDriver> after() {
      return driver -> {
         if (this == ADMIN) {
            driver.waitUntilElementIsShown(ButtonFields.ADD.locator(), 15);
         }
      };
   }
}
