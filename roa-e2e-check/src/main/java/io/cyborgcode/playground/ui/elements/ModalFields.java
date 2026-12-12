package io.cyborgcode.playground.ui.elements;

import io.cyborgcode.roa.ui.components.base.ComponentType;
import io.cyborgcode.roa.ui.components.modal.ModalComponentType;
import io.cyborgcode.roa.ui.selenium.ModalUiElement;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.playground.ui.functions.ContextConsumer;
import io.cyborgcode.playground.ui.functions.SharedUi;
import io.cyborgcode.playground.ui.types.ModalFieldTypes;
import org.openqa.selenium.By;

import java.util.function.Consumer;

/**
 * Registry of modal (dialog) UI elements for the OrangeHRM application.
 *
 * <p>OrangeHRM asks for confirmation in a dialog ({@code [role=dialog] [role=document]}) before
 * deleting records. {@link #DELETE_CONFIRMATION} is the dialog itself, for checking that it is open or
 * closed; the button constants hold locators inside the dialog, used to click them. Buttons are
 * located by their style, because their texts are translated.
 *
 * <pre>{@code
 * quest
 *     .use(Rings.RING_OF_UI)
 *     .modal().validateIsOpened(ModalFields.DELETE_CONFIRMATION)
 *     .modal().click(ModalFields.CONFIRM_DELETE);
 * }</pre>
 *
 * <p>The nested {@link Data} class provides string constants for annotation-based references.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
public enum ModalFields implements ModalUiElement {
   DELETE_CONFIRMATION(By.cssSelector("[role=dialog] [role=document]"), ModalFieldTypes.OXD_MODAL_TYPE),
   CONFIRM_DELETE(By.cssSelector("button.oxd-button--label-danger"),
         ModalFieldTypes.OXD_MODAL_TYPE,
         SharedUi.WAIT_FOR_DIALOG_OPENED,
         SharedUi.WAIT_FOR_TABLE_RELOAD),
   CANCEL_DELETE(By.cssSelector("button.oxd-button--ghost"),
         ModalFieldTypes.OXD_MODAL_TYPE,
         SharedUi.WAIT_FOR_DIALOG_OPENED,
         SharedUi.WAIT_FOR_DIALOG_CLOSED);

   public static final class Data {

      public static final String DELETE_CONFIRMATION = "DELETE_CONFIRMATION";
      public static final String CONFIRM_DELETE = "CONFIRM_DELETE";
      public static final String CANCEL_DELETE = "CANCEL_DELETE";

      private Data() {
      }

   }

   private final By locator;
   private final ModalComponentType componentType;
   private final Consumer<SmartWebDriver> before;
   private final Consumer<SmartWebDriver> after;

   ModalFields(By locator,
               ModalComponentType componentType) {
      this(locator, componentType, smartWebDriver -> {
      }, smartWebDriver -> {
      });
   }

   ModalFields(By locator,
               ModalComponentType componentType,
               ContextConsumer before,
               ContextConsumer after) {
      this(locator, componentType, before.asConsumer(locator), after.asConsumer(locator));
   }

   ModalFields(By locator,
               ModalComponentType componentType,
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
