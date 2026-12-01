package io.cyborgcode.playground.ui.components.loader;

import io.cyborgcode.playground.ui.components.OxdElements;
import io.cyborgcode.playground.ui.types.LoaderType;
import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.loader.Loader;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.WebDriverWait;

@ImplementationOfType(LoaderType.Data.OXD_LOADER)
public final class OrangeLoader extends OxdElements implements Loader {
   private static final By SPINNER = By.cssSelector(".oxd-loading-spinner");

   public OrangeLoader(SmartWebDriver driver) {
      super(driver);
   }

   @Override
   public boolean isVisible(SmartWebElement container) {
      return container.isDisplayed();
   }

   @Override
   public boolean isVisible(By locator) {
      return findAll(null, locator).stream().anyMatch(SmartWebElement::isDisplayed);
   }

   @Override
   public void waitToBeShown(SmartWebElement container, int seconds) {
      waitFor(seconds).until(ignored -> isVisible(container));
   }

   @Override
   public void waitToBeShown(int seconds) {
      waitToBeShown(SPINNER, seconds);
   }

   @Override
   public void waitToBeShown(By locator, int seconds) {
      waitFor(seconds).until(ignored -> isVisible(locator));
   }

   @Override
   public void waitToBeRemoved(SmartWebElement container, int seconds) {
      waitFor(seconds)
            .until(org.openqa.selenium.support.ui.ExpectedConditions.invisibilityOf(container));
   }

   @Override
   public void waitToBeRemoved(int seconds) {
      waitToBeRemoved(SPINNER, seconds);
   }

   @Override
   public void waitToBeRemoved(By locator, int seconds) {
      waitFor(seconds).until(ignored -> !isVisible(locator));
   }

   private WebDriverWait waitFor(int seconds) {
      return new WebDriverWait(driver.getOriginal(), Duration.ofSeconds(seconds));
   }
}
