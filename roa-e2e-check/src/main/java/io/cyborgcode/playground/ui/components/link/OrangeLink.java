package io.cyborgcode.playground.ui.components.link;

import io.cyborgcode.playground.ui.components.button.OrangeButton;
import io.cyborgcode.playground.ui.types.LinkType;
import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.link.Link;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import org.openqa.selenium.By;
import org.openqa.selenium.interactions.Actions;

@ImplementationOfType(LinkType.Data.OXD_LINK)
public final class OrangeLink extends OrangeButton implements Link {
   public OrangeLink(SmartWebDriver driver) {
      super(driver, By.cssSelector("a"));
   }

   private void doubleClickLink(SmartWebElement link) {
      new Actions(driver.getOriginal()).doubleClick(link).perform();
   }

   @Override
   public void doubleClick(SmartWebElement container, String text) {
      doubleClickLink(control(container, text));
   }

   @Override
   public void doubleClick(SmartWebElement container) {
      doubleClickLink(control(container, null));
   }

   @Override
   public void doubleClick(String text) {
      doubleClickLink(control(null, text));
   }

   @Override
   public void doubleClick(By locator) {
      doubleClickLink(find(null, locator));
   }
}
