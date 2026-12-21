package io.cyborgcode.roa.usage.ui.elements;

import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.components.button.ButtonComponentType;
import io.cyborgcode.roa.ui.selenium.ButtonUiElement;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.usage.ui.functions.ContextConsumer;
import io.cyborgcode.roa.usage.ui.functions.SharedUi;
import io.cyborgcode.roa.usage.ui.functions.SharedUiFunctions;
import io.cyborgcode.roa.usage.ui.types.ButtonFieldTypes;
import org.openqa.selenium.By;

import java.util.function.Consumer;

import static io.cyborgcode.roa.usage.common.data.constants.TestConstants.Pages.EMPLOYEE_DETAILS_PATH;
import static io.cyborgcode.roa.usage.common.data.constants.TestConstants.Pages.JOB_TITLE_LIST_PATH;

/**
 * Registry of button UI elements for the OrangeHRM application.
 *
 * <p>Each enum constant defines a specific button with its Selenium {@link By} locator, component
 * type (see {@link ButtonComponentType}), and optional before/after synchronization hooks.
 *
 * <p>OrangeHRM forms share one submit button per page, so the same locator appears under several
 * constants: each constant carries the after-hook for the outcome of that click (open the new
 * employee, return to the job title list).
 *
 * <pre>{@code
 * quest
 *     .use(Rings.RING_OF_UI)
 *     .button().click(ButtonFields.LOGIN_BUTTON);
 * }</pre>
 *
 * <p>The nested {@link Data} class provides string constants for annotation-based references.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum ButtonFields implements ButtonUiElement {
   LOGIN_BUTTON(By.cssSelector("button.orangehrm-login-button"), ButtonFieldTypes.OXD_BUTTON_TYPE,
         SharedUi.WAIT_TO_BE_CLICKABLE),
   USER_MENU(By.cssSelector(".oxd-userdropdown-tab"), ButtonFieldTypes.OXD_BUTTON_TYPE,
         SharedUi.WAIT_TO_BE_CLICKABLE),
   SAVE_EMPLOYEE_BUTTON(By.cssSelector("form.oxd-form button[type='submit']"), ButtonFieldTypes.OXD_BUTTON_TYPE,
         SharedUi.WAIT_TO_BE_CLICKABLE,
         ButtonFields::waitForEmployeeDetails),
   SAVE_JOB_TITLE_BUTTON(By.cssSelector("form.oxd-form button[type='submit']"), ButtonFieldTypes.OXD_BUTTON_TYPE,
         SharedUi.WAIT_TO_BE_CLICKABLE,
         ButtonFields::waitForJobTitleList);

   public static final class Data {

      public static final String LOGIN_BUTTON = "LOGIN_BUTTON";

      private Data() {
      }

   }

   private final By locator;
   private final ButtonComponentType componentType;
   private final Consumer<SmartWebDriver> before;
   private final Consumer<SmartWebDriver> after;

   ButtonFields(By locator,
                ButtonComponentType componentType) {
      this(locator, componentType, smartWebDriver -> {
      }, smartWebDriver -> {
      });
   }

   ButtonFields(By locator,
                ButtonComponentType componentType,
                ContextConsumer before) {
      this(locator, componentType, before.asConsumer(locator), smartWebDriver -> {
      });
   }

   ButtonFields(By locator,
                ButtonComponentType componentType,
                Consumer<SmartWebDriver> before,
                Consumer<SmartWebDriver> after) {
      this.locator = locator;
      this.componentType = componentType;
      this.before = before;
      this.after = after;
   }

   ButtonFields(By locator,
                ButtonComponentType componentType,
                ContextConsumer before,
                ContextConsumer after) {
      this(locator, componentType, before.asConsumer(locator), after.asConsumer(locator));
   }

   ButtonFields(By locator,
                ButtonComponentType componentType,
                ContextConsumer before,
                Consumer<SmartWebDriver> after) {
      this(locator, componentType, before.asConsumer(locator), after);
   }

   @Override
   public By locator() {
      return locator;
   }

   @Override
   public <T extends ComponentType> T componentType() {
      return (T) componentType;
   }

   @Override
   public Enum<?> enumImpl() {
      return this;
   }

   @Override
   public Consumer<SmartWebDriver> before() {
      return before;
   }

   @Override
   public Consumer<SmartWebDriver> after() {
      return after;
   }

   private static void waitForEmployeeDetails(SmartWebDriver driver) {
      SharedUiFunctions.waitForUrlToContain(driver, EMPLOYEE_DETAILS_PATH);
      SharedUiFunctions.waitForEmployeeFormLoaded(driver);
   }

   private static void waitForJobTitleList(SmartWebDriver driver) {
      SharedUiFunctions.waitForUrlToContain(driver, JOB_TITLE_LIST_PATH);
      SharedUiFunctions.waitForTableLoaded(driver);
   }

}
