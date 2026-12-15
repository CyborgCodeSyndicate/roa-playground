package io.cyborgcode.playground.ui.elements;

import io.cyborgcode.playground.ui.types.TabType;
import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.selenium.TabUiElement;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import java.util.function.Consumer;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.ExpectedConditions;

public enum TabFields implements TabUiElement {
   NEWSFEED(By.cssSelector(".oxd-tab-bar .oxd-tab-segment:first-child")),
   ANNIVERSARIES(By.cssSelector(".oxd-tab-bar .oxd-tab-segment:nth-child(2)"));

   private final By locator;

   TabFields(By locator) {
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
      return (T) TabType.OXD_TAB;
   }

   @Override
   public Consumer<SmartWebDriver> before() {
      return driver -> {
         var tab = driver.getWait().until(ExpectedConditions.visibilityOfElementLocated(locator));
         ((JavascriptExecutor) driver.getOriginal())
               .executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'nearest'});", tab);
      };
   }
}
