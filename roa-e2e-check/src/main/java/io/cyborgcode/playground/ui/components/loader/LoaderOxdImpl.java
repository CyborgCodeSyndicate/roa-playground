package io.cyborgcode.playground.ui.components.loader;

import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.base.BaseComponent;
import io.cyborgcode.roa.ui.components.loader.Loader;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import io.cyborgcode.playground.ui.types.LoaderFieldTypes;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/**
 * OrangeHRM "oxd" implementation of the {@link Loader} component interface.
 *
 * <p>Tables ({@code .oxd-table-loader}) and forms ({@code .oxd-form-loader}) show a loader while their
 * data is requested; it is removed from the page when the data has arrived. Presence and visibility are
 * read through the plain Selenium driver, because {@code findSmartElements} waits and then fails when
 * nothing matches, which is the normal state of a loader.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@ImplementationOfType(LoaderFieldTypes.Data.OXD_LOADER)
public class LoaderOxdImpl extends BaseComponent implements Loader {

   private static final By ANY_LOADER = By.cssSelector(".oxd-table-loader, .oxd-form-loader");

   public LoaderOxdImpl(SmartWebDriver driver) {
      super(driver);
   }

   @Override
   public boolean isVisible(final SmartWebElement container) {
      return container.isDisplayed();
   }

   @Override
   public boolean isVisible(final By loaderLocator) {
      return driver.getOriginal().findElements(loaderLocator).stream().anyMatch(LoaderOxdImpl::isShown);
   }

   @Override
   public void waitToBeShown(final SmartWebElement container, final int secondsShown) {
      waitFor(secondsShown).until(ExpectedConditions.visibilityOf(container));
   }

   @Override
   public void waitToBeShown(final int secondsShown) {
      waitToBeShown(ANY_LOADER, secondsShown);
   }

   @Override
   public void waitToBeShown(final By loaderLocator, final int secondsShown) {
      waitFor(secondsShown).until(webDriver -> isVisible(loaderLocator));
   }

   @Override
   public void waitToBeRemoved(final SmartWebElement container, final int secondsRemoved) {
      waitFor(secondsRemoved).until(ExpectedConditions.invisibilityOf(container));
   }

   @Override
   public void waitToBeRemoved(final int secondsRemoved) {
      waitToBeRemoved(ANY_LOADER, secondsRemoved);
   }

   @Override
   public void waitToBeRemoved(final By loaderLocator, final int secondsRemoved) {
      waitFor(secondsRemoved).until(webDriver -> !isVisible(loaderLocator));
   }

   /**
    * A loader removed between finding and checking it is no longer shown.
    */
   private static boolean isShown(WebElement loader) {
      try {
         return loader.isDisplayed();
      } catch (StaleElementReferenceException e) {
         return false;
      }
   }

   private WebDriverWait waitFor(int seconds) {
      return new WebDriverWait(driver.getOriginal(), Duration.ofSeconds(seconds));
   }

}
