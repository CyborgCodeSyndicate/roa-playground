package io.cyborgcode.playground.ui.components.input;

import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.base.BaseComponent;
import io.cyborgcode.roa.ui.components.input.Input;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import io.cyborgcode.playground.ui.types.InputFieldTypes;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.NotFoundException;

import java.util.List;
import java.util.Objects;

/**
 * OrangeHRM "oxd" implementation of the {@link Input} component interface.
 *
 * <p>OrangeHRM wraps every text field ({@code input.oxd-input} or {@code textarea.oxd-textarea}) in a
 * {@code div.oxd-input-group} that also holds the field label and, after validation, a
 * {@code span.oxd-input-field-error-message}. Element locators point at the input itself; label
 * and container based methods look the field up through its input group.
 *
 * <p>Values are typed after selecting and deleting the current text, because the Vue model of the
 * page only follows keyboard input (a plain WebDriver clear is not seen by the form).
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@ImplementationOfType(InputFieldTypes.Data.OXD_INPUT)
public class InputOxdImpl extends BaseComponent implements Input {

   private static final By INPUT_GROUP_LOCATOR = By.cssSelector("div.oxd-input-group");
   private static final By INPUT_LOCATOR = By.cssSelector("input.oxd-input, textarea.oxd-textarea");
   private static final By LABEL_LOCATOR = By.cssSelector("label.oxd-label");
   private static final By ERROR_MESSAGE_LOCATOR = By.cssSelector("span.oxd-input-field-error-message");
   private static final By PARENT_INPUT_GROUP_LOCATOR =
         By.xpath("./ancestor::div[contains(concat(' ', normalize-space(@class), ' '), ' oxd-input-group ')][1]");
   private static final String VALUE_PROPERTY = "value";
   private static final String DISABLED_ATTRIBUTE = "disabled";

   public InputOxdImpl(SmartWebDriver driver) {
      super(driver);
   }

   @Override
   public void insert(final SmartWebElement container, final String value) {
      typeInto(findInput(container, null), value);
   }

   @Override
   public void insert(final SmartWebElement container, final String inputFieldLabel, final String value) {
      typeInto(findInput(container, inputFieldLabel), value);
   }

   @Override
   public void insert(final String inputFieldLabel, final String value) {
      typeInto(findInput(null, inputFieldLabel), value);
   }

   @Override
   public void insert(final By inputFieldLocator, final String value) {
      typeInto(driver.findSmartElement(inputFieldLocator), value);
   }

   @Override
   public void clear(final SmartWebElement container) {
      clearInput(findInput(container, null));
   }

   @Override
   public void clear(final SmartWebElement container, final String inputFieldLabel) {
      clearInput(findInput(container, inputFieldLabel));
   }

   @Override
   public void clear(final String inputFieldLabel) {
      clearInput(findInput(null, inputFieldLabel));
   }

   @Override
   public void clear(final By inputFieldLocator) {
      clearInput(driver.findSmartElement(inputFieldLocator));
   }

   @Override
   public String getValue(final SmartWebElement container) {
      return findInput(container, null).getDomProperty(VALUE_PROPERTY);
   }

   @Override
   public String getValue(final SmartWebElement container, final String inputFieldLabel) {
      return findInput(container, inputFieldLabel).getDomProperty(VALUE_PROPERTY);
   }

   @Override
   public String getValue(final String inputFieldLabel) {
      return findInput(null, inputFieldLabel).getDomProperty(VALUE_PROPERTY);
   }

   @Override
   public String getValue(final By inputFieldLocator) {
      return driver.findSmartElement(inputFieldLocator).getDomProperty(VALUE_PROPERTY);
   }

   @Override
   public boolean isEnabled(final SmartWebElement container) {
      return isInputEnabled(findInput(container, null));
   }

   @Override
   public boolean isEnabled(final SmartWebElement container, final String inputFieldLabel) {
      return isInputEnabled(findInput(container, inputFieldLabel));
   }

   @Override
   public boolean isEnabled(final String inputFieldLabel) {
      return isInputEnabled(findInput(null, inputFieldLabel));
   }

   @Override
   public boolean isEnabled(final By inputFieldLocator) {
      return isInputEnabled(driver.findSmartElement(inputFieldLocator));
   }

   @Override
   public String getErrorMessage(final SmartWebElement container) {
      return readErrorMessage(findInput(container, null));
   }

   @Override
   public String getErrorMessage(final SmartWebElement container, final String inputFieldLabel) {
      return readErrorMessage(findInput(container, inputFieldLabel));
   }

   @Override
   public String getErrorMessage(final String inputFieldLabel) {
      return readErrorMessage(findInput(null, inputFieldLabel));
   }

   @Override
   public String getErrorMessage(final By inputFieldLocator) {
      return readErrorMessage(driver.findSmartElement(inputFieldLocator));
   }

   private SmartWebElement findInput(SmartWebElement container, String label) {
      List<SmartWebElement> inputGroups = Objects.nonNull(container)
            ? container.findSmartElements(INPUT_GROUP_LOCATOR)
            : driver.findSmartElements(INPUT_GROUP_LOCATOR);

      SmartWebElement inputGroup = inputGroups.stream()
            .filter(group -> Objects.isNull(label) || label.trim().equalsIgnoreCase(readLabel(group)))
            .filter(group -> !group.findSmartElements(INPUT_LOCATOR).isEmpty())
            .findFirst()
            .orElseThrow(() -> new NotFoundException("There is no input field with label: " + label));
      return inputGroup.findSmartElement(INPUT_LOCATOR);
   }

   private String readLabel(SmartWebElement inputGroup) {
      List<SmartWebElement> labels = inputGroup.findSmartElements(LABEL_LOCATOR);
      return labels.isEmpty() ? "" : labels.get(0).getText().trim();
   }

   private void typeInto(SmartWebElement input, String value) {
      if (isInputEnabled(input)) {
         clearInput(input);
         input.sendKeys(value);
      }
   }

   private void clearInput(SmartWebElement input) {
      if (isInputEnabled(input)) {
         input.sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
      }
   }

   private String readErrorMessage(SmartWebElement input) {
      SmartWebElement inputGroup = input.findSmartElement(PARENT_INPUT_GROUP_LOCATOR);
      return inputGroup.findSmartElement(ERROR_MESSAGE_LOCATOR).getText().trim();
   }

   private boolean isInputEnabled(SmartWebElement input) {
      return input.getDomAttribute(DISABLED_ATTRIBUTE) == null;
   }

}
