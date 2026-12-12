package io.cyborgcode.playground.ui.components.modal;

import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.base.BaseComponent;
import io.cyborgcode.roa.ui.components.modal.Modal;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import io.cyborgcode.playground.ui.types.ModalFieldTypes;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebElement;

/**
 * OrangeHRM "oxd" implementation of the {@link Modal} component interface.
 *
 * <p>OrangeHRM shows one dialog at a time: {@code [role=dialog] [role=document]} holds a header
 * ({@code .orangehrm-modal-header}), a body ({@code .orangehrm-text-center-align}), the footer buttons and
 * a close button ({@code .oxd-dialog-close-button}). Button locators passed to this component are
 * searched inside the dialog. Whether a dialog is open is read through the plain Selenium driver,
 * because {@code findSmartElements} waits and then fails when nothing matches.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@ImplementationOfType(ModalFieldTypes.Data.OXD_MODAL)
public class ModalOxdImpl extends BaseComponent implements Modal {

   private static final By DIALOG = By.cssSelector("[role=dialog] [role=document]");
   private static final By TITLE = By.cssSelector(".orangehrm-modal-header");
   private static final By BODY = By.cssSelector(".orangehrm-text-center-align");
   private static final By BUTTON = By.tagName("button");
   private static final By CLOSE_BUTTON = By.cssSelector("button.oxd-dialog-close-button");

   public ModalOxdImpl(SmartWebDriver driver) {
      super(driver);
   }

   @Override
   public boolean isOpened() {
      return driver.getOriginal().findElements(DIALOG).stream().anyMatch(ModalOxdImpl::isShown);
   }

   @Override
   public void clickButton(final SmartWebElement container, final String buttonText) {
      container.findSmartElements(BUTTON).stream()
            .filter(button -> button.getText().trim().equals(buttonText))
            .findFirst()
            .orElseThrow(() -> new NoSuchElementException(
                  String.format("Dialog button with text %s not found", buttonText)))
            .click();
   }

   @Override
   public void clickButton(final String buttonText) {
      clickButton(dialog(), buttonText);
   }

   @Override
   public void clickButton(final By buttonLocator) {
      dialog().findSmartElement(buttonLocator).click();
   }

   @Override
   public String getTitle() {
      return dialog().findSmartElement(TITLE).getText().trim();
   }

   @Override
   public String getBodyText() {
      return dialog().findSmartElement(BODY).getText().trim();
   }

   @Override
   public String getContentTitle() {
      return getTitle();
   }

   @Override
   public void close() {
      dialog().findSmartElement(CLOSE_BUTTON).click();
   }

   private SmartWebElement dialog() {
      return driver.findSmartElement(DIALOG);
   }

   /**
    * A dialog removed between finding and checking it is no longer shown.
    */
   private static boolean isShown(WebElement dialog) {
      try {
         return dialog.isDisplayed();
      } catch (StaleElementReferenceException e) {
         return false;
      }
   }

}
