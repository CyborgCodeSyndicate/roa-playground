package io.cyborgcode.playground.ui.components.select;

import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.base.BaseComponent;
import io.cyborgcode.roa.ui.components.select.Select;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import io.cyborgcode.roa.ui.util.strategy.Strategy;
import io.cyborgcode.roa.ui.util.strategy.StrategyGenerator;
import io.cyborgcode.playground.ui.types.SelectFieldTypes;
import org.openqa.selenium.By;
import org.openqa.selenium.NotFoundException;

import java.util.List;
import java.util.Optional;

/**
 * OrangeHRM "oxd" implementation of the {@link Select} component interface.
 *
 * <p>An oxd select is a {@code div.oxd-select-wrapper}: clicking its {@code div.oxd-select-text}
 * opens a dropdown ({@code role=listbox}) inside the wrapper whose options ({@code role=option})
 * hold the values in a {@code span}. The first option is the empty choice
 * ("-- Select --"), which has no {@code span} and is never returned as a value. Element locators
 * point at the wrapper.
 *
 * <p>The control holds a single value, so {@link Strategy#ALL} is not supported. The selected
 * value is the text the control shows when it is closed.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@ImplementationOfType(SelectFieldTypes.Data.OXD_SELECT)
public class SelectOxdImpl extends BaseComponent implements Select {

   private static final By SELECT_TEXT = By.cssSelector("div.oxd-select-text");
   private static final By SELECTED_TEXT = By.cssSelector("div.oxd-select-text-input");
   private static final By DROPDOWN = By.cssSelector("[role=listbox]");
   private static final By VALUE_OPTIONS = By.cssSelector("[role=listbox] [role=option] > span");
   private static final By OPTION_OF_VALUE = By.xpath("..");
   private static final String CLASS_ATTRIBUTE = "class";
   private static final String DISABLED_STATE = "--disabled";

   public SelectOxdImpl(SmartWebDriver driver) {
      super(driver);
   }

   @Override
   public void selectOptions(final SmartWebElement container, final String... values) {
      for (String value : values) {
         openDropdown(container);
         findOption(container, value).click();
      }
   }

   @Override
   public void selectOptions(final By containerLocator, final String... values) {
      selectOptions(driver.findSmartElement(containerLocator), values);
   }

   @Override
   public List<String> selectOptions(final SmartWebElement container, final Strategy strategy) {
      openDropdown(container);
      SmartWebElement option = pickByStrategy(valueOptions(container), strategy);
      String text = option.getText().trim();
      option.click();
      return List.of(text);
   }

   @Override
   public List<String> selectOptions(final By containerLocator, final Strategy strategy) {
      return selectOptions(driver.findSmartElement(containerLocator), strategy);
   }

   @Override
   public List<String> getAvailableOptions(final SmartWebElement container) {
      openDropdown(container);
      List<String> options = valueOptions(container).stream()
            .map(option -> option.getText().trim())
            .toList();
      closeDropdown(container);
      return options;
   }

   @Override
   public List<String> getAvailableOptions(final By containerLocator) {
      return getAvailableOptions(driver.findSmartElement(containerLocator));
   }

   @Override
   public List<String> getSelectedOptions(final SmartWebElement container) {
      return List.of(container.findSmartElement(SELECTED_TEXT).getText().trim());
   }

   @Override
   public List<String> getSelectedOptions(final By containerLocator) {
      return getSelectedOptions(driver.findSmartElement(containerLocator));
   }

   @Override
   public boolean isOptionVisible(final SmartWebElement container, final String value) {
      openDropdown(container);
      boolean visible = optionWithText(container, value).isPresent();
      closeDropdown(container);
      return visible;
   }

   @Override
   public boolean isOptionVisible(final By containerLocator, final String value) {
      return isOptionVisible(driver.findSmartElement(containerLocator), value);
   }

   @Override
   public boolean isOptionEnabled(final SmartWebElement container, final String value) {
      openDropdown(container);
      String optionClass = findOption(container, value).findSmartElement(OPTION_OF_VALUE)
            .getDomAttribute(CLASS_ATTRIBUTE);
      closeDropdown(container);
      return optionClass == null || !optionClass.contains(DISABLED_STATE);
   }

   @Override
   public boolean isOptionEnabled(final By containerLocator, final String value) {
      return isOptionEnabled(driver.findSmartElement(containerLocator), value);
   }

   private void openDropdown(SmartWebElement container) {
      if (!isOpen(container)) {
         container.findSmartElement(SELECT_TEXT).click();
      }
      driver.getWait().until(ignored -> !container.getOriginal().findElements(VALUE_OPTIONS).isEmpty());
   }

   private void closeDropdown(SmartWebElement container) {
      if (isOpen(container)) {
         container.findSmartElement(SELECT_TEXT).click();
      }
   }

   private boolean isOpen(SmartWebElement container) {
      return !container.getOriginal().findElements(DROPDOWN).isEmpty();
   }

   private List<SmartWebElement> valueOptions(SmartWebElement container) {
      return container.findSmartElements(VALUE_OPTIONS);
   }

   private SmartWebElement findOption(SmartWebElement container, String value) {
      return optionWithText(container, value)
            .orElseThrow(() -> new NotFoundException("Select option '" + value + "' not found"));
   }

   private Optional<SmartWebElement> optionWithText(SmartWebElement container, String value) {
      return valueOptions(container).stream()
            .filter(option -> option.getText().trim().equals(value))
            .findFirst();
   }

   private SmartWebElement pickByStrategy(List<SmartWebElement> options, Strategy strategy) {
      return switch (strategy) {
         case FIRST -> StrategyGenerator.getFirstElementFromElements(options);
         case LAST -> StrategyGenerator.getLastElementFromElements(options);
         case RANDOM -> StrategyGenerator.getRandomElementFromElements(options);
         case ALL -> throw new IllegalArgumentException("An oxd select holds one value; Strategy.ALL is not supported");
      };
   }

}
