package io.cyborgcode.playground.ui.elements;

import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.components.button.ButtonComponentType;
import io.cyborgcode.roa.ui.selenium.ButtonUiElement;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.playground.ui.functions.ContextConsumer;
import io.cyborgcode.playground.ui.functions.SharedUi;
import io.cyborgcode.playground.ui.functions.SharedUiFunctions;
import io.cyborgcode.playground.ui.types.ButtonFieldTypes;
import org.openqa.selenium.By;

import java.util.function.Consumer;

import static io.cyborgcode.playground.data.constants.TestConstants.Pages.EMPLOYEE_DETAILS_PATH;
import static io.cyborgcode.playground.data.constants.TestConstants.Pages.JOB_TITLE_LIST_PATH;

/**
 * Registry of button UI elements for the OrangeHRM application.
 *
 * <p>Each enum constant defines a specific button with its Selenium {@link By} locator, component
 * type (see {@link ButtonComponentType}), and optional before/after synchronization hooks.
 *
 * <p>OrangeHRM forms share one submit button per page, so the same locator appears under several
 * constants: each constant carries the after-hook for the outcome of that click (stay on the form,
 * open the new employee, show a success toast, return to the job title list).
 *
 * <p>Fluent validations run the element's hooks too, so a button that may be absent is checked
 * through a hook-free constant: {@code DELETE_SELECTED_OFFER} is the Delete Selected button for
 * {@code validateIsVisible}/{@code validateIsHidden}, while {@code DELETE_SELECTED_BUTTON} is for clicking.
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
   SEARCH_BUTTON(By.cssSelector(".oxd-table-filter button[type='submit']"), ButtonFieldTypes.OXD_BUTTON_TYPE,
         SharedUi.WAIT_TO_BE_CLICKABLE,
         SharedUi.WAIT_FOR_TABLE_RELOAD),
   RESET_BUTTON(By.cssSelector(".oxd-table-filter button.oxd-button--ghost"), ButtonFieldTypes.OXD_BUTTON_TYPE,
         SharedUi.WAIT_TO_BE_CLICKABLE,
         SharedUi.WAIT_FOR_TABLE_RELOAD),
   SAVE_BUTTON(By.cssSelector("form.oxd-form button[type='submit']"), ButtonFieldTypes.OXD_BUTTON_TYPE,
         SharedUi.WAIT_TO_BE_CLICKABLE),
   SAVE_EMPLOYEE_BUTTON(By.cssSelector("form.oxd-form button[type='submit']"), ButtonFieldTypes.OXD_BUTTON_TYPE,
         SharedUi.WAIT_TO_BE_CLICKABLE,
         ButtonFields::waitForEmployeeDetails),
   SAVE_PERSONAL_DETAILS_BUTTON(By.cssSelector("form.oxd-form button[type='submit']"),
         ButtonFieldTypes.OXD_BUTTON_TYPE,
         SharedUi.WAIT_TO_BE_CLICKABLE,
         SharedUi.WAIT_FOR_SUCCESS_TOAST),
   SAVE_JOB_DETAILS_BUTTON(By.cssSelector("form.oxd-form button[type='submit']"), ButtonFieldTypes.OXD_BUTTON_TYPE,
         SharedUi.WAIT_TO_BE_CLICKABLE,
         SharedUi.WAIT_FOR_SUCCESS_TOAST),
   SAVE_JOB_TITLE_BUTTON(By.cssSelector("form.oxd-form button[type='submit']"), ButtonFieldTypes.OXD_BUTTON_TYPE,
         SharedUi.WAIT_TO_BE_CLICKABLE,
         ButtonFields::waitForJobTitleList),
   DELETE_FIRST_ROW_BUTTON(By.cssSelector(
         "[role=rowgroup] > :first-child [role=row]:has([role=cell]) button:has(i.bi-trash)"),
         ButtonFieldTypes.OXD_BUTTON_TYPE,
         SharedUi.WAIT_TO_BE_CLICKABLE),
   DELETE_SELECTED_BUTTON(By.cssSelector(".orangehrm-horizontal-padding button.oxd-button--label-danger"),
         ButtonFieldTypes.OXD_BUTTON_TYPE,
         SharedUi.WAIT_TO_BE_CLICKABLE,
         SharedUi.WAIT_FOR_DIALOG_OPENED),
   DELETE_SELECTED_OFFER(By.cssSelector(".orangehrm-horizontal-padding button.oxd-button--label-danger"),
         ButtonFieldTypes.OXD_BUTTON_TYPE);

   public static final class Data {

      public static final String LOGIN_BUTTON = "LOGIN_BUTTON";
      public static final String SEARCH_BUTTON = "SEARCH_BUTTON";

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
