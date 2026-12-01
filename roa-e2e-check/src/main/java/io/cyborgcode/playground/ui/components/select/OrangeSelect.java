package io.cyborgcode.playground.ui.components.select;

import io.cyborgcode.playground.ui.components.OrangeChoices;
import io.cyborgcode.playground.ui.components.OxdElements;
import io.cyborgcode.playground.ui.types.SelectType;
import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.select.Select;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import io.cyborgcode.roa.ui.util.strategy.Strategy;
import java.util.Arrays;
import java.util.List;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;

@ImplementationOfType(SelectType.Data.OXD_SELECT)
public final class OrangeSelect extends OxdElements implements Select {
   private static final By CONTROL = By.cssSelector(".oxd-select-text");
   private static final By OPTION = By.cssSelector("[role=option]");

   public OrangeSelect(SmartWebDriver driver) {
      super(driver);
   }

   private SmartWebElement control(SmartWebElement container) {
      return find(container, CONTROL);
   }

   private List<SmartWebElement> options(SmartWebElement container) {
      if (findAll(container, OPTION).isEmpty()) {
         control(container).click();
      }
      return driver
            .getWait()
            .until(ignored -> {
               List<SmartWebElement> options = findAll(container, OPTION);
               return options.isEmpty() ? null : options;
            });
   }

   private SmartWebElement option(SmartWebElement container, String value) {
      return options(container).stream()
            .filter(entry -> entry.getText().strip().equals(value))
            .findFirst()
            .orElseThrow(() -> new NoSuchElementException("No select option " + value));
   }

   @Override
   public void selectOptions(SmartWebElement container, String... values) {
      Arrays.stream(values).forEach(value -> option(container, value).click());
   }

   @Override
   public void selectOptions(By locator, String... values) {
      selectOptions(find(null, locator), values);
   }

   @Override
   public List<String> selectOptions(SmartWebElement container, Strategy strategy) {
      List<SmartWebElement> available =
            options(container).stream()
                  .filter(
                        entry -> !entry.getText().strip().isEmpty() && !entry.getText().startsWith("--"))
                  .toList();
      var selected = OrangeChoices.choose(available, strategy);
      String text = selected.getText().strip();
      selected.click();
      return List.of(text);
   }

   @Override
   public List<String> selectOptions(By locator, Strategy strategy) {
      return selectOptions(find(null, locator), strategy);
   }

   @Override
   public List<String> getAvailableOptions(SmartWebElement container) {
      List<String> values =
            options(container).stream().map(entry -> entry.getText().strip()).toList();
      control(container).click();
      return values;
   }

   @Override
   public List<String> getAvailableOptions(By locator) {
      return getAvailableOptions(find(null, locator));
   }

   @Override
   public List<String> getSelectedOptions(SmartWebElement container) {
      return List.of(
            find(control(container), By.cssSelector(".oxd-select-text-input")).getText().strip());
   }

   @Override
   public List<String> getSelectedOptions(By locator) {
      return getSelectedOptions(find(null, locator));
   }

   @Override
   public boolean isOptionVisible(SmartWebElement container, String value) {
      boolean present =
            options(container).stream()
                  .anyMatch(entry -> entry.isDisplayed() && entry.getText().strip().equals(value));
      control(container).click();
      return present;
   }

   @Override
   public boolean isOptionVisible(By locator, String value) {
      return isOptionVisible(find(null, locator), value);
   }

   @Override
   public boolean isOptionEnabled(SmartWebElement container, String value) {
      SmartWebElement element = option(container, value);
      boolean enabled =
            element.isEnabled() && !"true".equals(element.getDomAttribute("aria-disabled"));
      control(container).click();
      return enabled;
   }

   @Override
   public boolean isOptionEnabled(By locator, String value) {
      return isOptionEnabled(find(null, locator), value);
   }
}
