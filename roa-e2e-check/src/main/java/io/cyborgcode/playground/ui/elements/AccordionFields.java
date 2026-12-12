package io.cyborgcode.playground.ui.elements;

import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.components.accordion.AccordionComponentType;
import io.cyborgcode.roa.ui.selenium.AccordionUiElement;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.playground.ui.functions.ContextConsumer;
import io.cyborgcode.playground.ui.functions.SharedUi;
import io.cyborgcode.playground.ui.types.AccordionFieldTypes;
import org.openqa.selenium.By;

import java.util.function.Consumer;

/**
 * Registry of accordion (collapsible panel) UI elements for the OrangeHRM application.
 *
 * <p>Each enum constant defines one collapsible panel with the locator of its root, component type
 * (see {@link AccordionComponentType}), and optional before/after synchronization hooks. The filter
 * form above a list table is such a panel: its header button hides and shows the filter fields.
 *
 * <pre>{@code
 * quest
 *     .use(Rings.RING_OF_UI)
 *     .accordion().collapse(AccordionFields.EMPLOYEE_FILTER);
 * }</pre>
 *
 * <p>The nested {@link Data} class provides string constants for annotation-based references.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum AccordionFields implements AccordionUiElement {
   EMPLOYEE_FILTER(By.cssSelector(".oxd-table-filter"),
         AccordionFieldTypes.OXD_ACCORDION_TYPE,
         SharedUi.WAIT_FOR_PRESENCE);

   public static final class Data {

      public static final String EMPLOYEE_FILTER = "EMPLOYEE_FILTER";

      private Data() {
      }

   }

   private final By locator;
   private final AccordionComponentType componentType;
   private final Consumer<SmartWebDriver> before;
   private final Consumer<SmartWebDriver> after;

   AccordionFields(By locator,
                   AccordionComponentType componentType,
                   ContextConsumer before) {
      this(locator, componentType, before.asConsumer(locator), smartWebDriver -> {
      });
   }

   AccordionFields(By locator,
                   AccordionComponentType componentType,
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
