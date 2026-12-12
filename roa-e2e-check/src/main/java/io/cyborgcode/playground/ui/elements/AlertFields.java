package io.cyborgcode.playground.ui.elements;

import io.cyborgcode.roa.ui.components.alert.AlertComponentType;
import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.selenium.AlertUiElement;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.playground.ui.functions.ContextConsumer;
import io.cyborgcode.playground.ui.functions.SharedUi;
import io.cyborgcode.playground.ui.types.AlertFieldTypes;
import org.openqa.selenium.By;

import java.util.function.Consumer;

/**
 * Registry of alert UI elements for the OrangeHRM application.
 *
 * <p>Each enum constant defines an inline alert or toast with its Selenium locator, component type
 * (see {@link AlertComponentType}), and optional before/after synchronization hooks.
 *
 * <pre>{@code
 * quest
 *     .use(Rings.RING_OF_UI)
 *     .alert().validateValue(AlertFields.LOGIN_ERROR_ALERT, "Invalid credentials");
 * }</pre>
 *
 * <p>Fluent validations run the element's hooks too, and {@code LOGIN_ERROR_ALERT} waits for the alert to
 * appear, so whether the alert is shown at all is checked through the hook-free {@code LOGIN_ERROR_PRESENCE}
 * ({@code validateIsHidden}).
 *
 * <p>The nested {@link Data} class provides string constants for annotation-based references.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum AlertFields implements AlertUiElement {
   LOGIN_ERROR_ALERT(By.cssSelector(".orangehrm-login-error [role=alert]"), AlertFieldTypes.OXD_ALERT_TYPE,
         SharedUi.WAIT_FOR_PRESENCE),
   LOGIN_ERROR_PRESENCE(By.cssSelector(".orangehrm-login-error [role=alert]"), AlertFieldTypes.OXD_ALERT_TYPE);

   public static final class Data {

      public static final String LOGIN_ERROR_ALERT = "LOGIN_ERROR_ALERT";
      public static final String LOGIN_ERROR_PRESENCE = "LOGIN_ERROR_PRESENCE";

      private Data() {
      }

   }

   private final By locator;
   private final AlertComponentType componentType;
   private final Consumer<SmartWebDriver> before;
   private final Consumer<SmartWebDriver> after;

   AlertFields(By locator,
               AlertComponentType componentType) {
      this(locator, componentType, smartWebDriver -> {
      }, smartWebDriver -> {
      });
   }

   AlertFields(By locator,
               AlertComponentType componentType,
               ContextConsumer before) {
      this(locator, componentType, before.asConsumer(locator), smartWebDriver -> {
      });
   }

   AlertFields(By locator,
               AlertComponentType componentType,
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
