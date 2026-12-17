package io.cyborgcode.playground.ui.elements;

import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.components.list.ItemListComponentType;
import io.cyborgcode.roa.ui.selenium.ListUiElement;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.playground.ui.functions.ContextConsumer;
import io.cyborgcode.playground.ui.functions.SharedUi;
import io.cyborgcode.playground.ui.functions.SharedUiFunctions;
import io.cyborgcode.playground.ui.types.ListFieldTypes;
import org.openqa.selenium.By;

import java.util.function.Consumer;

import static io.cyborgcode.playground.data.constants.TestConstants.Pages.EMPLOYEE_LIST_PATH;

/**
 * Registry of item list UI elements for the OrangeHRM application.
 *
 * <p>Each enum constant defines one list with the locator of its container, component type (see
 * {@link ItemListComponentType}), and optional before/after synchronization hooks. The side menu is a
 * list whose items are selected by the path they open (for example {@code /pim/viewPimModule}).
 * {@code MAIN_MENU_TO_EMPLOYEE_LIST} is the same menu with an after-hook that waits for the Employee List to
 * load, for the click that opens it; {@code MAIN_MENU} has none, for checking the menu itself.
 *
 * <pre>{@code
 * quest
 *     .use(Rings.RING_OF_UI)
 *     .list().select(ListFields.MAIN_MENU, PIM_MODULE_PATH);
 * }</pre>
 *
 * <p>The nested {@link Data} class provides string constants for annotation-based references.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum ListFields implements ListUiElement {
   MAIN_MENU(By.cssSelector("aside ul.oxd-main-menu"),
         ListFieldTypes.OXD_LIST_TYPE,
         SharedUi.WAIT_FOR_PRESENCE),
   MAIN_MENU_TO_EMPLOYEE_LIST(By.cssSelector("aside ul.oxd-main-menu"),
         ListFieldTypes.OXD_LIST_TYPE,
         SharedUi.WAIT_FOR_PRESENCE,
         ListFields::waitForEmployeeList);

   public static final class Data {

      public static final String MAIN_MENU = "MAIN_MENU";

      private Data() {
      }

   }

   private final By locator;
   private final ItemListComponentType componentType;
   private final Consumer<SmartWebDriver> before;
   private final Consumer<SmartWebDriver> after;

   ListFields(By locator,
              ItemListComponentType componentType,
              ContextConsumer before) {
      this(locator, componentType, before.asConsumer(locator), smartWebDriver -> {
      });
   }

   ListFields(By locator,
              ItemListComponentType componentType,
              ContextConsumer before,
              Consumer<SmartWebDriver> after) {
      this(locator, componentType, before.asConsumer(locator), after);
   }

   ListFields(By locator,
              ItemListComponentType componentType,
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

   /**
    * Waits until the menu click has opened the Employee List and its table has loaded. The URL is checked
    * first, because the page the click starts from has no table loader to wait for.
    */
   private static void waitForEmployeeList(SmartWebDriver driver) {
      SharedUiFunctions.waitForUrlToContain(driver, EMPLOYEE_LIST_PATH);
      SharedUiFunctions.waitForTableReload(driver);
   }

}
