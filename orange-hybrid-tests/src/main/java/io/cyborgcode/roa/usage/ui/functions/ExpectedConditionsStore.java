package io.cyborgcode.roa.usage.ui.functions;

import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.Optional;
import java.util.function.Predicate;

/**
 * Selenium {@link ExpectedCondition}s for the waits on OrangeHRM pages.
 *
 * <p>Compared to standard Selenium {@link ExpectedConditions}, a missing element or a
 * {@link StaleElementReferenceException} (Vue re-rendering the page during the check) means "not yet" instead of
 * an error, so the wait simply polls again.
 *
 * <p>Every condition reads the page through the plain Selenium driver, never through
 * {@link SmartWebDriver#findSmartElement(By)}: that lookup waits and handles errors itself, which does not belong
 * inside a condition the wait polls.
 *
 * <p>These conditions are consumed by {@link SharedUiFunctions} and the wait strategies in {@link SharedUi}.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public final class ExpectedConditionsStore {

   private static final String VALUE_PROPERTY = "value";

   private ExpectedConditionsStore() {
   }

   public static ExpectedCondition<Boolean> visible(final By locator) {
      return condition("element to be visible: " + locator,
            driver -> firstMatch(driver, locator).map(WebElement::isDisplayed).orElse(false));
   }

   public static ExpectedCondition<Boolean> clickable(final By locator) {
      return condition("element to be clickable: " + locator,
            driver -> firstMatch(driver, locator).map(element -> element.isDisplayed() && element.isEnabled())
                  .orElse(false));
   }

   public static ExpectedCondition<Boolean> hasValue(final By locator) {
      return condition("input to have a value: " + locator,
            driver -> firstMatch(driver, locator).map(element -> element.getDomProperty(VALUE_PROPERTY))
                  .filter(value -> !value.isBlank())
                  .isPresent());
   }

   public static ExpectedCondition<Boolean> anyVisible(final By locator) {
      return condition("any element to be visible: " + locator,
            driver -> driver.findElements(locator).stream().anyMatch(WebElement::isDisplayed));
   }

   public static ExpectedCondition<Boolean> noneVisible(final By locator) {
      return condition("element to no longer be visible: " + locator,
            driver -> driver.findElements(locator).stream().noneMatch(WebElement::isDisplayed));
   }

   private static ExpectedCondition<Boolean> condition(String description, Predicate<WebDriver> check) {
      return new ExpectedCondition<>() {
         @Override
         public Boolean apply(WebDriver driver) {
            try {
               return check.test(original(driver));
            } catch (StaleElementReferenceException e) {
               return false;
            }
         }

         @Override
         public String toString() {
            return description;
         }
      };
   }

   private static Optional<WebElement> firstMatch(WebDriver driver, By locator) {
      return driver.findElements(locator).stream().findFirst();
   }

   private static WebDriver original(WebDriver driver) {
      return driver instanceof SmartWebDriver smartWebDriver ? smartWebDriver.getOriginal() : driver;
   }

}
