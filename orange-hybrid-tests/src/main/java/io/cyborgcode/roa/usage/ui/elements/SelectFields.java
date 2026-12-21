package io.cyborgcode.roa.usage.ui.elements;

import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.components.select.SelectComponentType;
import io.cyborgcode.roa.ui.selenium.SelectUiElement;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.usage.ui.functions.ContextConsumer;
import io.cyborgcode.roa.usage.ui.functions.SharedUi;
import io.cyborgcode.roa.usage.ui.types.SelectFieldTypes;
import org.openqa.selenium.By;

import java.util.function.Consumer;

/**
 * Registry of select (dropdown) UI elements for the OrangeHRM application.
 *
 * <p>Each enum constant defines a specific oxd select with the locator of its
 * {@code div.oxd-select-wrapper}, component type (see {@link SelectComponentType}), and optional
 * before/after synchronization hooks. Selects are located by their position in the form, which does
 * not depend on the (untranslated) label text.
 *
 * <pre>{@code
 * quest
 *     .use(Rings.RING_OF_UI)
 *     .select().getAvailableOptions(SelectFields.JOB_CATEGORY_SELECT);
 * }</pre>
 *
 * <p>The nested {@link Data} class provides string constants for annotation-based references.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum SelectFields implements SelectUiElement {
   JOB_CATEGORY_SELECT(By.cssSelector("form.oxd-form > .oxd-form-row:nth-child(1) .oxd-grid-item:nth-child(4) .oxd-select-wrapper"),
         SelectFieldTypes.OXD_SELECT_TYPE,
         SharedUi.WAIT_FOR_PRESENCE);

   public static final class Data {

      public static final String JOB_CATEGORY_SELECT = "JOB_CATEGORY_SELECT";

      private Data() {
      }

   }

   private final By locator;
   private final SelectComponentType componentType;
   private final Consumer<SmartWebDriver> before;
   private final Consumer<SmartWebDriver> after;

   SelectFields(By locator,
                SelectComponentType componentType,
                ContextConsumer before) {
      this(locator, componentType, before.asConsumer(locator), smartWebDriver -> {
      });
   }

   SelectFields(By locator,
                SelectComponentType componentType,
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
