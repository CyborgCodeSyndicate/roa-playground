package io.cyborgcode.playground.ui.components.modal;

import static io.cyborgcode.playground.ui.elements.SkillDialog.BODY;
import static io.cyborgcode.playground.ui.elements.SkillDialog.CANCEL;
import static io.cyborgcode.playground.ui.elements.SkillDialog.DIALOG;
import static io.cyborgcode.playground.ui.elements.SkillDialog.TITLE;

import io.cyborgcode.playground.ui.components.OxdElements;
import io.cyborgcode.playground.ui.types.ModalType;
import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.modal.Modal;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import org.openqa.selenium.By;

@ImplementationOfType(ModalType.Data.OXD_MODAL)
public final class OrangeModal extends OxdElements implements Modal {
   public OrangeModal(SmartWebDriver driver) {
      super(driver);
   }

   @Override
   public boolean isOpened() {
      return findAll(null, DIALOG).stream().anyMatch(SmartWebElement::isDisplayed);
   }

   @Override
   public void clickButton(SmartWebElement container, String text) {
      labeled(container, By.tagName("button"), text).click();
   }

   @Override
   public void clickButton(String text) {
      clickButton(find(null, DIALOG), text);
   }

   @Override
   public void clickButton(By locator) {
      find(null, DIALOG).findSmartElement(locator).click();
   }

   @Override
   public String getTitle() {
      return find(null, DIALOG).findSmartElement(TITLE).getText();
   }

   @Override
   public String getBodyText() {
      return find(null, DIALOG).findSmartElement(BODY).getText();
   }

   @Override
   public String getContentTitle() {
      return getTitle();
   }

   @Override
   public void close() {
      clickButton(CANCEL);
   }
}
