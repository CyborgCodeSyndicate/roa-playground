package io.cyborgcode.playground.ui.elements;

import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.components.checkbox.CheckboxComponentType;
import io.cyborgcode.roa.ui.selenium.CheckboxUiElement;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.playground.ui.functions.ContextConsumer;
import io.cyborgcode.playground.ui.functions.SharedUi;
import io.cyborgcode.playground.ui.types.CheckboxFieldTypes;
import org.openqa.selenium.By;

import java.util.function.Consumer;

/**
 * Registry of checkbox UI elements for the OrangeHRM application.
 *
 * <p>Each enum constant defines one oxd checkbox with the locator of its
 * {@code div.oxd-checkbox-wrapper}, component type (see {@link CheckboxComponentType}), and optional
 * before/after synchronization hooks.
 *
 * <pre>{@code
 * quest
 *     .use(Rings.RING_OF_UI)
 *     .checkbox().select(CheckboxFields.FIRST_ROW_CHECKBOX);
 * }</pre>
 *
 * <p>The nested {@link Data} class provides string constants for annotation-based references.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum CheckboxFields implements CheckboxUiElement {
   FIRST_ROW_CHECKBOX(By.cssSelector(
         "[role=rowgroup] > :first-child [role=row]:has([role=cell]) .oxd-checkbox-wrapper"),
         CheckboxFieldTypes.OXD_CHECKBOX_TYPE,
         SharedUi.WAIT_FOR_TABLE_LOADED);

   public static final class Data {

      public static final String FIRST_ROW_CHECKBOX = "FIRST_ROW_CHECKBOX";

      private Data() {
      }

   }

   private final By locator;
   private final CheckboxComponentType componentType;
   private final Consumer<SmartWebDriver> before;
   private final Consumer<SmartWebDriver> after;

   CheckboxFields(By locator,
                  CheckboxComponentType componentType,
                  ContextConsumer before) {
      this(locator, componentType, before.asConsumer(locator), smartWebDriver -> {
      });
   }

   CheckboxFields(By locator,
                  CheckboxComponentType componentType,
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
