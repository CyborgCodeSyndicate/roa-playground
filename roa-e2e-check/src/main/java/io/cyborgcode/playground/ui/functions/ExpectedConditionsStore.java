package io.cyborgcode.playground.ui.functions;

import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.Objects;

/**
 * Custom Selenium {@link ExpectedCondition} utilities for robust UI waits on OrangeHRM pages.
 *
 * <p>Compared to standard Selenium {@link ExpectedConditions}, these conditions locate elements
 * through {@link SmartWebDriver} and treat transient DOM states (for example
 * {@link StaleElementReferenceException} while Vue re-renders a list) as "not yet".
 *
 * <p>These conditions are consumed by {@link SharedUiFunctions} and the wait strategies in
 * {@link SharedUi}.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public class ExpectedConditionsStore {

   private static final String VALUE_PROPERTY = "value";

   private ExpectedConditionsStore() {
   }

   /**
    * Returns an ExpectedCondition that checks if the element found by the given locator is visible.
    *
    * @param locator The locator of the element to check for visibility.
    * @return An ExpectedCondition that is true while the element is displayed.
    */
   public static ExpectedCondition<Boolean> visibilityOfElementLocatedCustom(final By locator) {
      return new ExpectedCondition<>() {
         @Override
         public Boolean apply(WebDriver driver) {
            try {
               return new SmartWebDriver(driver).findSmartElement(locator).isDisplayed();
            } catch (NoSuchElementException | StaleElementReferenceException e) {
               return false;
            }
         }

         @Override
         public String toString() {
            return "element to be visible: " + locator;
         }
      };
   }

   /**
    * Returns an ExpectedCondition that checks if any element found by the given locator is visible.
    * Meant for transient elements such as loaders, which are usually absent: the lookup uses the
    * plain Selenium driver, so an absent element is a normal "not yet" instead of a logged failure.
    *
    * @param locator The locator of the transient element.
    * @return An ExpectedCondition that is true while at least one matching element is displayed.
    */
   public static ExpectedCondition<Boolean> anyElementVisible(final By locator) {
      return new ExpectedCondition<>() {
         @Override
         public Boolean apply(WebDriver driver) {
            return original(driver).findElements(locator).stream().anyMatch(ExpectedConditionsStore::isDisplayed);
         }

         @Override
         public String toString() {
            return "any element to be visible: " + locator;
         }
      };
   }

   /**
    * Returns an ExpectedCondition that checks if the element found by the given locator is invisible
    * or no longer present.
    *
    * @param locator The locator of the element to check for invisibility.
    * @return An ExpectedCondition that is true once the element is gone or hidden.
    */
   public static ExpectedCondition<Boolean> invisibilityOfElementLocatedCustom(final By locator) {
      return new ExpectedCondition<>() {
         @Override
         public Boolean apply(WebDriver driver) {
            return original(driver).findElements(locator).stream().noneMatch(ExpectedConditionsStore::isDisplayed);
         }

         @Override
         public String toString() {
            return "element to no longer be visible: " + locator;
         }
      };
   }

   /**
    * Returns an ExpectedCondition that checks if the element found by the given locator is visible and
    * enabled.
    *
    * @param locator the By locator of the element to wait for
    * @return an ExpectedCondition that is true once the element can be clicked
    */
   public static ExpectedCondition<Boolean> elementToBeClickableCustom(final By locator) {
      return new ExpectedCondition<>() {
         @Override
         public Boolean apply(WebDriver driver) {
            try {
               SmartWebElement element = new SmartWebDriver(driver).findSmartElement(locator);
               return element.isDisplayed() && element.isEnabled();
            } catch (NoSuchElementException | StaleElementReferenceException e) {
               return false;
            }
         }

         @Override
         public String toString() {
            return "element to be clickable: " + locator;
         }
      };
   }

   /**
    * Returns an ExpectedCondition that checks if the input found by the given locator holds a value.
    * OrangeHRM forms render empty inputs first and fill them when the record arrives from the API.
    *
    * @param locator the By locator of the input
    * @return an ExpectedCondition that is true once the input value is not empty
    */
   public static ExpectedCondition<Boolean> inputToHaveValue(final By locator) {
      return new ExpectedCondition<>() {
         @Override
         public Boolean apply(WebDriver driver) {
            try {
               String value = new SmartWebDriver(driver).findSmartElement(locator).getDomProperty(VALUE_PROPERTY);
               return Objects.nonNull(value) && !value.isBlank();
            } catch (NoSuchElementException | StaleElementReferenceException e) {
               return false;
            }
         }

         @Override
         public String toString() {
            return "input to have a value: " + locator;
         }
      };
   }

   private static WebDriver original(WebDriver driver) {
      return driver instanceof SmartWebDriver smartWebDriver ? smartWebDriver.getOriginal() : driver;
   }

   private static boolean isDisplayed(WebElement element) {
      try {
         return element.isDisplayed();
      } catch (StaleElementReferenceException e) {
         return false;
      }
   }

}
