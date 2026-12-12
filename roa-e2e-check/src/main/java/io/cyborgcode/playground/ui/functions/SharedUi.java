package io.cyborgcode.playground.ui.functions;

import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import org.openqa.selenium.By;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Reusable UI synchronization strategies for OrangeHRM pages.
 *
 * <p>Each enum constant wraps a wait function (see {@link SharedUiFunctions}) that can be used:
 *
 * <ul>
 *   <li>as a plain {@link Consumer}{@code <SmartWebDriver>} (no locator), or
 *   <li>bound to a specific {@link By} via {@link #asConsumer(By)}.
 * </ul>
 *
 * <p>Implements {@link ContextConsumer} so it can be passed directly as before/after hooks in UI
 * element enums (e.g. {@code ButtonFields}) to stabilize interactions with asynchronously loaded
 * pages.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum SharedUi implements ContextConsumer {
   WAIT_FOR_PRESENCE(SharedUiFunctions::waitForPresence),
   WAIT_TO_BE_CLICKABLE(SharedUiFunctions::waitToBeClickable),
   WAIT_TO_HAVE_VALUE(SharedUiFunctions::waitToHaveValue),
   WAIT_FOR_TABLE_LOADED((driver, by) -> SharedUiFunctions.waitForTableLoaded(driver)),
   WAIT_FOR_TABLE_RELOAD((driver, by) -> SharedUiFunctions.waitForTableReload(driver)),
   WAIT_FOR_SUCCESS_TOAST((driver, by) -> SharedUiFunctions.waitForSuccessToast(driver)),
   WAIT_FOR_DIALOG_OPENED((driver, by) -> SharedUiFunctions.waitForDialogOpened(driver)),
   WAIT_FOR_DIALOG_CLOSED((driver, by) -> SharedUiFunctions.waitForDialogClosed(driver)),
   WAIT_FOR_EMPLOYEE_FORM_LOADED((driver, by) -> SharedUiFunctions.waitForEmployeeFormLoaded(driver)),
   WAIT_FOR_JOB_TITLE_FORM_LOADED((driver, by) -> SharedUiFunctions.waitForJobTitleFormLoaded(driver)),
   WAIT_FOR_FORM_RELOAD((driver, by) -> SharedUiFunctions.waitForFormReload(driver));

   private final BiConsumer<SmartWebDriver, By> function;

   SharedUi(BiConsumer<SmartWebDriver, By> function) {
      this.function = function;
   }

   /**
    * Returns a Consumer that applies this wait to the given locator.
    *
    * @param locator the locator to be applied to the function
    * @return a Consumer that applies the function to the given locator
    */
   @Override
   public Consumer<SmartWebDriver> asConsumer(By locator) {
      return driver -> function.accept(driver, locator);
   }

   /**
    * Calls the underlying function with the given driver and no locator.
    *
    * @param driver the SmartWebDriver to be passed to the function
    */
   @Override
   public void accept(SmartWebDriver driver) {
      function.accept(driver, null);
   }

}
