package io.cyborgcode.playground.ui.components.select;

import io.cyborgcode.playground.ui.types.SelectFieldTypes;
import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.base.BaseComponent;
import io.cyborgcode.roa.ui.components.select.Select;
import io.cyborgcode.roa.ui.log.LogUi;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import io.cyborgcode.roa.ui.util.strategy.Strategy;
import io.cyborgcode.roa.ui.util.strategy.StrategyGenerator;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;

import java.util.List;
import java.util.Optional;

/**
 * OrangeHRM "oxd" implementation of the {@link Select} component interface for a multi-value
 * employee autocomplete, such as Assigned Employees on the Work Shift form.
 *
 * <p>The control has no fixed option list: typing into its {@code input} starts a server lookup, after
 * which matching employees are listed as options ({@code role=option}) in a dropdown
 * ({@code role=listbox}). Choosing an option adds the employee as a chip ({@code .oxd-chip}) and empties
 * the input, so several employees can be chosen one after another. Element locators point at the
 * {@code .oxd-input-group} holding the input, the dropdown and the chips.
 *
 * <p>Each value is both the text typed and the option chosen, so values are employees' names as the
 * control lists them ("first last"). Option and chip texts are compared with runs of spaces collapsed,
 * because an empty middle name leaves a double space. {@link #getAvailableOptions} and the strategy
 * choice see only the options of the current lookup; {@link Strategy#ALL} is not supported, as
 * choosing an option closes the list.
 *
 * @author Cyborg Code Syndicate 💍👨💻
 */
@ImplementationOfType(SelectFieldTypes.Data.OXD_AUTOCOMPLETE)
public class AutocompleteOxdImpl extends BaseComponent implements Select {

   private static final By SEARCH_INPUT = By.cssSelector(".oxd-autocomplete-text-input input");
   private static final By OPTIONS = By.cssSelector("[role=listbox] [role=option]");
   private static final By CHIPS = By.cssSelector(".oxd-chip");
   private static final String SPACES = "\\s+";
   private static final String SPACE = " ";

   public AutocompleteOxdImpl(SmartWebDriver driver) {
      super(driver);
   }

   @Override
   public void selectOptions(final SmartWebElement container, final String... values) {
      for (String value : values) {
         search(container, value);
         waitForOption(container, value).click();
      }
   }

   @Override
   public void selectOptions(final By containerLocator, final String... values) {
      selectOptions(driver.findSmartElement(containerLocator), values);
   }

   @Override
   public List<String> selectOptions(final SmartWebElement container, final Strategy strategy) {
      SmartWebElement option = pickByStrategy(container.findSmartElements(OPTIONS), strategy);
      String label = label(option);
      option.click();
      return List.of(label);
   }

   @Override
   public List<String> selectOptions(final By containerLocator, final Strategy strategy) {
      return selectOptions(driver.findSmartElement(containerLocator), strategy);
   }

   @Override
   public List<String> getAvailableOptions(final SmartWebElement container) {
      return container.findSmartElements(OPTIONS).stream()
            .map(AutocompleteOxdImpl::label)
            .toList();
   }

   @Override
   public List<String> getAvailableOptions(final By containerLocator) {
      return getAvailableOptions(driver.findSmartElement(containerLocator));
   }

   @Override
   public List<String> getSelectedOptions(final SmartWebElement container) {
      return container.findSmartElements(CHIPS).stream()
            .map(AutocompleteOxdImpl::label)
            .toList();
   }

   @Override
   public List<String> getSelectedOptions(final By containerLocator) {
      return getSelectedOptions(driver.findSmartElement(containerLocator));
   }

   @Override
   public boolean isOptionVisible(final SmartWebElement container, final String value) {
      search(container, value);
      boolean visible = findOption(container, value).isPresent();
      clearSearch(container);
      return visible;
   }

   @Override
   public boolean isOptionVisible(final By containerLocator, final String value) {
      return isOptionVisible(driver.findSmartElement(containerLocator), value);
   }

   @Override
   public boolean isOptionEnabled(final SmartWebElement container, final String value) {
      search(container, value);
      boolean enabled = findOption(container, value).map(SmartWebElement::isEnabled).orElse(false);
      clearSearch(container);
      return enabled;
   }

   @Override
   public boolean isOptionEnabled(final By containerLocator, final String value) {
      return isOptionEnabled(driver.findSmartElement(containerLocator), value);
   }

   private void search(SmartWebElement container, String value) {
      container.findSmartElement(SEARCH_INPUT).sendKeys(Keys.chord(Keys.CONTROL, "a"), value);
   }

   private void clearSearch(SmartWebElement container) {
      container.findSmartElement(SEARCH_INPUT).sendKeys(Keys.chord(Keys.CONTROL, "a"), Keys.DELETE);
   }

   private SmartWebElement waitForOption(SmartWebElement container, String value) {
      return driver.getWait().until(ignored -> optionWithLabel(container, value).orElse(null));
   }

   private Optional<SmartWebElement> findOption(SmartWebElement container, String value) {
      try {
         return Optional.of(waitForOption(container, value));
      } catch (TimeoutException e) {
         LogUi.debug("Autocomplete option '{}' was not listed after the lookup.", value);
         return Optional.empty();
      }
   }

   private Optional<SmartWebElement> optionWithLabel(SmartWebElement container, String value) {
      String expected = normalized(value);
      try {
         return container.findSmartElements(OPTIONS).stream()
               .filter(option -> expected.equals(label(option)))
               .findFirst();
      } catch (StaleElementReferenceException e) {
         LogUi.debug("Autocomplete options changed while reading them for '{}'; reading them again.", value);
         return Optional.empty();
      }
   }

   private SmartWebElement pickByStrategy(List<SmartWebElement> options, Strategy strategy) {
      return switch (strategy) {
         case FIRST -> StrategyGenerator.getFirstElementFromElements(options);
         case LAST -> StrategyGenerator.getLastElementFromElements(options);
         case RANDOM -> StrategyGenerator.getRandomElementFromElements(options);
         case ALL -> throw new IllegalArgumentException(
               "Choosing an autocomplete option closes the list; Strategy.ALL is not supported");
      };
   }

   private static String label(SmartWebElement element) {
      return normalized(element.getText());
   }

   private static String normalized(String text) {
      return text.strip().replaceAll(SPACES, SPACE);
   }

}
