package io.cyborgcode.roa.usage.ui.components.select;

import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.select.Select;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import io.cyborgcode.roa.ui.util.strategy.Strategy;
import io.cyborgcode.roa.usage.ui.components.OxdElements;
import io.cyborgcode.roa.usage.ui.types.SelectFieldTypes;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.openqa.selenium.By;

/** Drives the OXD single-select control and reads the visible selection. */
@ImplementationOfType(SelectFieldTypes.Data.OXD_SELECT)
public final class SelectOxdImpl extends OxdElements implements Select {
   private static final By CONTROL = By.cssSelector(".oxd-select-text");
   private static final By OPTIONS = By.cssSelector("[role=option]");

   /** Creates the select component with the current driver. */
   public SelectOxdImpl(SmartWebDriver driver) {
      super(driver);
   }

   private SmartWebElement control(SmartWebElement container) {
      return container.findSmartElement(CONTROL);
   }

   private List<SmartWebElement> open(SmartWebElement container) {
      control(container).click();
      return driver.getWait().until(ignored -> {
         var options = container.findSmartElements(OPTIONS);
         return options.isEmpty() ? null : options;
      });
   }

   @Override
   public void selectOptions(SmartWebElement container, String... values) {
      if (values.length != 1) {
         throw new IllegalArgumentException("OXD single select requires one option");
      }
      open(container).stream().filter(option -> option.getText().equals(values[0])).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Option unavailable: " + values[0])).click();
   }

   @Override
   public void selectOptions(By locator, String... values) {
      selectOptions(find(null, locator), values);
   }

   @Override
   public List<String> selectOptions(SmartWebElement container, Strategy strategy) {
      var values = getAvailableOptions(container);
      String value = switch (strategy) {
         case FIRST -> values.get(0);
         case LAST -> values.get(values.size() - 1);
         case RANDOM -> values.get(ThreadLocalRandom.current().nextInt(values.size()));
         case ALL -> throw new IllegalArgumentException("OXD single select cannot select all options");
      };
      selectOptions(container, value);
      return List.of(value);
   }

   @Override
   public List<String> selectOptions(By locator, Strategy strategy) {
      return selectOptions(find(null, locator), strategy);
   }

   @Override
   public List<String> getAvailableOptions(SmartWebElement container) {
      var values = open(container).stream().map(SmartWebElement::getText).toList();
      control(container).click();
      return values;
   }

   @Override
   public List<String> getAvailableOptions(By locator) {
      return getAvailableOptions(find(null, locator));
   }

   @Override
   public List<String> getSelectedOptions(SmartWebElement container) {
      String selected = control(container).getText();
      return List.of("general.select".equals(selected) ? "-- Select --" : selected);
   }

   @Override
   public List<String> getSelectedOptions(By locator) {
      return getSelectedOptions(find(null, locator));
   }

   @Override
   public boolean isOptionVisible(SmartWebElement container, String value) {
      return getAvailableOptions(container).contains(value);
   }

   @Override
   public boolean isOptionVisible(By locator, String value) {
      return isOptionVisible(find(null, locator), value);
   }

   @Override
   public boolean isOptionEnabled(SmartWebElement container, String value) {
      boolean enabled = open(container).stream().anyMatch(option -> option.getText().equals(value)
            && option.isEnabled() && !"true".equals(option.getDomAttribute("aria-disabled")));
      control(container).click();
      return enabled;
   }

   @Override
   public boolean isOptionEnabled(By locator, String value) {
      return isOptionEnabled(find(null, locator), value);
   }
}
