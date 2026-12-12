package io.cyborgcode.playground.ui.elements;

import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.components.input.InputComponentType;
import io.cyborgcode.roa.ui.selenium.InputUiElement;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.playground.ui.functions.ContextConsumer;
import io.cyborgcode.playground.ui.functions.SharedUi;
import io.cyborgcode.playground.ui.types.InputFieldTypes;
import org.openqa.selenium.By;

import java.util.function.Consumer;

/**
 * Registry of input field UI elements for the OrangeHRM application.
 *
 * <p>Each enum constant defines a specific input field with its Selenium {@link By} locator,
 * component type (see {@link InputComponentType}), and optional before/after synchronization hooks.
 *
 * <p>Locators rely on field names and page structure, never on label text: the environment shows
 * translation keys instead of English labels after the first page (see {@code app-knowledge.yaml}).
 *
 * <pre>{@code
 * quest
 *     .use(Rings.RING_OF_UI)
 *     .input().insert(InputFields.USERNAME_FIELD, "Admin");
 * }</pre>
 *
 * <p>The nested {@link Data} class provides string constants for annotation-based references.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum InputFields implements InputUiElement {
   USERNAME_FIELD(By.name("username"), InputFieldTypes.OXD_INPUT_TYPE,
         SharedUi.WAIT_FOR_PRESENCE),
   PASSWORD_FIELD(By.name("password"), InputFieldTypes.OXD_INPUT_TYPE),
   FIRST_NAME_FIELD(By.name("firstName"), InputFieldTypes.OXD_INPUT_TYPE,
         SharedUi.WAIT_FOR_PRESENCE),
   LAST_NAME_FIELD(By.name("lastName"), InputFieldTypes.OXD_INPUT_TYPE),
   EMPLOYEE_ID_FIELD(By.cssSelector(".orangehrm-employee-form .oxd-grid-2 .oxd-grid-item:nth-child(1) input.oxd-input"),
         InputFieldTypes.OXD_INPUT_TYPE,
         SharedUi.WAIT_TO_HAVE_VALUE),
   DETAILS_EMPLOYEE_ID_FIELD(By.cssSelector(
         "form.oxd-form > .oxd-form-row:nth-child(3) > .oxd-grid-3:nth-child(1) > .oxd-grid-item:nth-child(1) input"),
         InputFieldTypes.OXD_INPUT_TYPE,
         SharedUi.WAIT_FOR_EMPLOYEE_FORM_LOADED),
   OTHER_ID_FIELD(By.cssSelector(
         "form.oxd-form > .oxd-form-row:nth-child(3) > .oxd-grid-3:nth-child(1) > .oxd-grid-item:nth-child(2) input"),
         InputFieldTypes.OXD_INPUT_TYPE,
         SharedUi.WAIT_FOR_EMPLOYEE_FORM_LOADED),
   LICENSE_NUMBER_FIELD(By.cssSelector(
         "form.oxd-form > .oxd-form-row:nth-child(3) > .oxd-grid-3:nth-child(2) > .oxd-grid-item:nth-child(1) input"),
         InputFieldTypes.OXD_INPUT_TYPE,
         SharedUi.WAIT_FOR_EMPLOYEE_FORM_LOADED),
   EMPLOYEE_ID_FILTER(By.cssSelector(".oxd-table-filter .oxd-grid-item:nth-child(2) input.oxd-input"),
         InputFieldTypes.OXD_INPUT_TYPE,
         SharedUi.WAIT_FOR_TABLE_LOADED),
   USERNAME_FILTER(By.cssSelector(".oxd-table-filter .oxd-grid-item:nth-child(1) input.oxd-input"),
         InputFieldTypes.OXD_INPUT_TYPE,
         SharedUi.WAIT_FOR_TABLE_LOADED),
   JOB_TITLE_FIELD(By.cssSelector("form.oxd-form > .oxd-form-row:nth-child(1) input.oxd-input"),
         InputFieldTypes.OXD_INPUT_TYPE,
         SharedUi.WAIT_FOR_PRESENCE),
   JOB_DESCRIPTION_FIELD(By.cssSelector("form.oxd-form > .oxd-form-row:nth-child(2) textarea"),
         InputFieldTypes.OXD_INPUT_TYPE),
   EDIT_JOB_DESCRIPTION_FIELD(By.cssSelector("form.oxd-form > .oxd-form-row:nth-child(2) textarea"),
         InputFieldTypes.OXD_INPUT_TYPE,
         SharedUi.WAIT_FOR_JOB_TITLE_FORM_LOADED),
   LOGIN_USERNAME_FIELD(By.cssSelector(
         ".orangehrm-employee-form > .oxd-form-row:nth-child(4) .oxd-grid-item:nth-child(1) input.oxd-input"),
         InputFieldTypes.OXD_INPUT_TYPE,
         SharedUi.WAIT_FOR_PRESENCE),
   LOGIN_PASSWORD_FIELD(By.cssSelector(
         ".orangehrm-employee-form .user-password-row .oxd-grid-item:nth-child(1) input[type='password']"),
         InputFieldTypes.OXD_INPUT_TYPE),
   LOGIN_CONFIRM_PASSWORD_FIELD(By.cssSelector(
         ".orangehrm-employee-form .user-password-row .oxd-grid-item:nth-child(2) input[type='password']"),
         InputFieldTypes.OXD_INPUT_TYPE);

   public static final class Data {

      public static final String USERNAME_FIELD = "USERNAME_FIELD";
      public static final String PASSWORD_FIELD = "PASSWORD_FIELD";
      public static final String FIRST_NAME_FIELD = "FIRST_NAME_FIELD";
      public static final String LAST_NAME_FIELD = "LAST_NAME_FIELD";
      public static final String EMPLOYEE_ID_FIELD = "EMPLOYEE_ID_FIELD";
      public static final String OTHER_ID_FIELD = "OTHER_ID_FIELD";
      public static final String LICENSE_NUMBER_FIELD = "LICENSE_NUMBER_FIELD";
      public static final String JOB_TITLE_FIELD = "JOB_TITLE_FIELD";
      public static final String JOB_DESCRIPTION_FIELD = "JOB_DESCRIPTION_FIELD";
      public static final String EDIT_JOB_DESCRIPTION_FIELD = "EDIT_JOB_DESCRIPTION_FIELD";
      public static final String LOGIN_USERNAME_FIELD = "LOGIN_USERNAME_FIELD";
      public static final String LOGIN_PASSWORD_FIELD = "LOGIN_PASSWORD_FIELD";
      public static final String LOGIN_CONFIRM_PASSWORD_FIELD = "LOGIN_CONFIRM_PASSWORD_FIELD";

      private Data() {
      }

   }

   private final By locator;
   private final InputComponentType componentType;
   private final Consumer<SmartWebDriver> before;
   private final Consumer<SmartWebDriver> after;

   InputFields(By locator, InputComponentType componentType) {
      this(locator, componentType, smartWebDriver -> {
      }, smartWebDriver -> {
      });
   }

   InputFields(By locator,
               InputComponentType componentType,
               ContextConsumer before) {
      this(locator, componentType, before.asConsumer(locator), smartWebDriver -> {
      });
   }

   InputFields(By locator,
               InputComponentType componentType,
               Consumer<SmartWebDriver> before,
               Consumer<SmartWebDriver> after) {
      this.locator = locator;
      this.componentType = componentType;
      this.before = before;
      this.after = after;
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

}
