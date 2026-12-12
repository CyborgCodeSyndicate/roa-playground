package io.cyborgcode.playground.ui.elements;

import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.components.toggle.ToggleComponentType;
import io.cyborgcode.roa.ui.selenium.ToggleUiElement;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.playground.ui.functions.ContextConsumer;
import io.cyborgcode.playground.ui.functions.SharedUi;
import io.cyborgcode.playground.ui.types.ToggleFieldTypes;
import org.openqa.selenium.By;

import java.util.function.Consumer;

/**
 * Registry of toggle (switch) UI elements for the OrangeHRM application.
 *
 * <p>Each enum constant defines a specific oxd switch with the locator of its
 * {@code div.oxd-switch-wrapper}, component type (see {@link ToggleComponentType}), and optional
 * before/after synchronization hooks.
 *
 * <pre>{@code
 * quest
 *     .use(Rings.RING_OF_UI)
 *     .toggle().activate(ToggleFields.CREATE_LOGIN_DETAILS_TOGGLE);
 * }</pre>
 *
 * <p>The nested {@link Data} class provides string constants for annotation-based references.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum ToggleFields implements ToggleUiElement {
   CREATE_LOGIN_DETAILS_TOGGLE(By.cssSelector(".orangehrm-employee-form .oxd-switch-wrapper"),
         ToggleFieldTypes.OXD_TOGGLE_TYPE,
         SharedUi.WAIT_FOR_PRESENCE);

   public static final class Data {

      public static final String CREATE_LOGIN_DETAILS_TOGGLE = "CREATE_LOGIN_DETAILS_TOGGLE";

      private Data() {
      }

   }

   private final By locator;
   private final ToggleComponentType componentType;
   private final Consumer<SmartWebDriver> before;
   private final Consumer<SmartWebDriver> after;

   ToggleFields(By locator,
                ToggleComponentType componentType,
                ContextConsumer before) {
      this(locator, componentType, before.asConsumer(locator), smartWebDriver -> {
      });
   }

   ToggleFields(By locator,
                ToggleComponentType componentType,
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
