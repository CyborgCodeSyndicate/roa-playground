package io.cyborgcode.roa.usage.ui.functions;

import io.cyborgcode.roa.ui.log.LogUi;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static io.cyborgcode.roa.usage.ui.functions.ExpectedConditionsStore.anyVisible;
import static io.cyborgcode.roa.usage.ui.functions.ExpectedConditionsStore.clickable;
import static io.cyborgcode.roa.usage.ui.functions.ExpectedConditionsStore.hasValue;
import static io.cyborgcode.roa.usage.ui.functions.ExpectedConditionsStore.noneVisible;
import static io.cyborgcode.roa.usage.ui.functions.ExpectedConditionsStore.visible;

/**
 * Reusable Selenium wait helpers for OrangeHRM pages.
 *
 * <p>This utility centralizes synchronization logic used by UI flows. It wraps {@link SmartWebDriver}
 * waits and delegates to custom conditions from {@link ExpectedConditionsStore} and standard Selenium
 * {@link ExpectedConditions}. The functions are exposed as element hooks through {@link SharedUi}.
 *
 * <p>OrangeHRM renders each page shell first and loads its data with API calls afterwards: tables
 * show an {@code .oxd-table-loader} while rows load and forms fill their inputs when the record
 * arrives, so these waits target those signals.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public final class SharedUiFunctions {

   private static final By TABLE_LOADER = By.cssSelector(".oxd-table-loader");
   private static final By FORM_LOADER = By.cssSelector(".oxd-form-loader");
   private static final By EMPLOYEE_FIRST_NAME = By.name("firstName");
   private static final Duration LOADER_APPEARANCE_TIMEOUT = Duration.ofSeconds(2);

   private SharedUiFunctions() {
   }

   /**
    * Waits for the element specified by the locator to be visible.
    *
    * @param smartWebDriver The SmartWebDriver instance.
    * @param locator        The locator of the element to wait for.
    */
   public static void waitForPresence(SmartWebDriver smartWebDriver, By locator) {
      smartWebDriver.getWait().until(visible(locator));
   }

   /**
    * Waits for the element to be visible and enabled.
    *
    * @param smartWebDriver The SmartWebDriver instance.
    * @param locator        The locator of the element to wait for.
    */
   public static void waitToBeClickable(SmartWebDriver smartWebDriver, By locator) {
      smartWebDriver.getWait().until(clickable(locator));
   }

   /**
    * Waits until the input has a value, for fields the page pre-fills from an API call
    * (for example the proposed Employee Id on Add Employee).
    *
    * @param smartWebDriver The SmartWebDriver instance.
    * @param locator        The locator of the input to wait for.
    */
   public static void waitToHaveValue(SmartWebDriver smartWebDriver, By locator) {
      smartWebDriver.getWait().until(hasValue(locator));
   }

   /**
    * Waits until no table loader is shown, so the table holds the rows of the last completed load.
    *
    * @param smartWebDriver The SmartWebDriver instance.
    */
   public static void waitForTableLoaded(SmartWebDriver smartWebDriver) {
      smartWebDriver.getWait().until(noneVisible(TABLE_LOADER));
   }

   /**
    * Waits until an employee's details form has received the employee record (the first name is filled).
    *
    * @param smartWebDriver The SmartWebDriver instance.
    */
   public static void waitForEmployeeFormLoaded(SmartWebDriver smartWebDriver) {
      waitToHaveValue(smartWebDriver, EMPLOYEE_FIRST_NAME);
   }

   /**
    * Waits for a form that loads its record after the page opened (for example an employee's Job tab):
    * the form loader first appears and then disappears. A load that finished before the loader was seen
    * is accepted.
    *
    * @param smartWebDriver The SmartWebDriver instance.
    */
   public static void waitForFormReload(SmartWebDriver smartWebDriver) {
      waitForLoaderCycle(smartWebDriver, FORM_LOADER);
   }

   /**
    * Waits until the browser shows a page whose URL contains the given path.
    *
    * @param smartWebDriver The SmartWebDriver instance.
    * @param path           The path fragment the URL must contain.
    */
   public static void waitForUrlToContain(SmartWebDriver smartWebDriver, String path) {
      smartWebDriver.getWait().until(ExpectedConditions.urlContains(path));
   }

   private static void waitForLoaderCycle(SmartWebDriver smartWebDriver, By loader) {
      try {
         new WebDriverWait(smartWebDriver, LOADER_APPEARANCE_TIMEOUT)
               .until(anyVisible(loader));
      } catch (TimeoutException e) {
         LogUi.debug("Loader {} was not seen within {}; loading already finished.", loader,
               LOADER_APPEARANCE_TIMEOUT);
      }
      smartWebDriver.getWait().until(noneVisible(loader));
   }

}
