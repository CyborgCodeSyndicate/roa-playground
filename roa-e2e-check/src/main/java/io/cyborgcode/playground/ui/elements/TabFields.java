package io.cyborgcode.playground.ui.elements;

import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.components.tab.TabComponentType;
import io.cyborgcode.roa.ui.selenium.TabUiElement;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.playground.ui.functions.ContextConsumer;
import io.cyborgcode.playground.ui.functions.SharedUi;
import io.cyborgcode.playground.ui.functions.SharedUiFunctions;
import io.cyborgcode.playground.ui.types.TabFieldTypes;
import org.openqa.selenium.By;

import java.util.function.Consumer;

import static io.cyborgcode.playground.data.constants.TestConstants.Pages.EMPLOYEE_DETAILS_PATH;
import static io.cyborgcode.playground.data.constants.TestConstants.Pages.JOB_DETAILS_PATH;

/**
 * Registry of tab UI elements for the OrangeHRM application.
 *
 * <p>Each enum constant defines one tab of an employee's details ({@code [role=tablist]}) with the
 * locator of its link, component type (see {@link TabComponentType}), and optional before/after
 * synchronization hooks. Tabs are located by the page they open, because their texts are translated.
 *
 * <pre>{@code
 * quest
 *     .use(Rings.RING_OF_UI)
 *     .tab().click(TabFields.JOB_TAB);
 * }</pre>
 *
 * <p>The nested {@link Data} class provides string constants for annotation-based references.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum TabFields implements TabUiElement {
   PERSONAL_DETAILS_TAB(By.cssSelector("[role=tab] a[href*='" + EMPLOYEE_DETAILS_PATH + "']"),
         TabFieldTypes.OXD_TAB_TYPE,
         SharedUi.WAIT_FOR_PRESENCE),
   JOB_TAB(By.cssSelector("[role=tab] a[href*='" + JOB_DETAILS_PATH + "']"),
         TabFieldTypes.OXD_TAB_TYPE,
         SharedUi.WAIT_FOR_PRESENCE,
         TabFields::waitForJobDetails);

   public static final class Data {

      public static final String PERSONAL_DETAILS_TAB = "PERSONAL_DETAILS_TAB";
      public static final String JOB_TAB = "JOB_TAB";

      private Data() {
      }

   }

   private final By locator;
   private final TabComponentType componentType;
   private final Consumer<SmartWebDriver> before;
   private final Consumer<SmartWebDriver> after;

   TabFields(By locator,
             TabComponentType componentType,
             ContextConsumer before) {
      this(locator, componentType, before.asConsumer(locator), smartWebDriver -> {
      });
   }

   TabFields(By locator,
             TabComponentType componentType,
             ContextConsumer before,
             Consumer<SmartWebDriver> after) {
      this(locator, componentType, before.asConsumer(locator), after);
   }

   TabFields(By locator,
             TabComponentType componentType,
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

   private static void waitForJobDetails(SmartWebDriver driver) {
      SharedUiFunctions.waitForUrlToContain(driver, JOB_DETAILS_PATH);
      SharedUiFunctions.waitForFormReload(driver);
   }

}
