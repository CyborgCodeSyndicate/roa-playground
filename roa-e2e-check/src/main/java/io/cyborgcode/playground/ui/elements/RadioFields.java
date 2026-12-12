package io.cyborgcode.playground.ui.elements;

import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.components.radio.RadioComponentType;
import io.cyborgcode.roa.ui.selenium.RadioUiElement;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.playground.ui.functions.ContextConsumer;
import io.cyborgcode.playground.ui.functions.SharedUi;
import io.cyborgcode.playground.ui.types.RadioFieldTypes;
import org.openqa.selenium.By;

import java.util.function.Consumer;

/**
 * Registry of radio button UI elements for the OrangeHRM application.
 *
 * <p>Each enum constant defines one oxd radio button with the locator of its
 * {@code div.oxd-radio-wrapper}, component type (see {@link RadioComponentType}), and optional
 * before/after synchronization hooks. Radio buttons are located by their {@code value}, because their
 * labels are translated.
 *
 * <pre>{@code
 * quest
 *     .use(Rings.RING_OF_UI)
 *     .radio().select(RadioFields.GENDER_FEMALE);
 * }</pre>
 *
 * <p>The nested {@link Data} class provides string constants for annotation-based references.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum RadioFields implements RadioUiElement {
   GENDER_MALE(By.cssSelector("form.oxd-form .oxd-radio-wrapper:has(input[type='radio'][value='1'])"),
         RadioFieldTypes.OXD_RADIO_TYPE,
         SharedUi.WAIT_FOR_EMPLOYEE_FORM_LOADED),
   GENDER_FEMALE(By.cssSelector("form.oxd-form .oxd-radio-wrapper:has(input[type='radio'][value='2'])"),
         RadioFieldTypes.OXD_RADIO_TYPE,
         SharedUi.WAIT_FOR_EMPLOYEE_FORM_LOADED);

   public static final class Data {

      public static final String GENDER_MALE = "GENDER_MALE";
      public static final String GENDER_FEMALE = "GENDER_FEMALE";

      private Data() {
      }

   }

   private final By locator;
   private final RadioComponentType componentType;
   private final Consumer<SmartWebDriver> before;
   private final Consumer<SmartWebDriver> after;

   RadioFields(By locator,
               RadioComponentType componentType,
               ContextConsumer before) {
      this(locator, componentType, before.asConsumer(locator), smartWebDriver -> {
      });
   }

   RadioFields(By locator,
               RadioComponentType componentType,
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
