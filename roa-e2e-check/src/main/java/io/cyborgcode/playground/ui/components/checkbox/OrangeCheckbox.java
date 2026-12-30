package io.cyborgcode.playground.ui.components.checkbox;

import io.cyborgcode.playground.ui.components.OrangeChoices;
import io.cyborgcode.playground.ui.types.CheckboxType;
import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.checkbox.Checkbox;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import io.cyborgcode.roa.ui.util.strategy.Strategy;
import java.util.Arrays;
import java.util.List;
import org.openqa.selenium.By;

@ImplementationOfType(CheckboxType.Data.OXD_CHECKBOX)
public final class OrangeCheckbox extends OrangeChoices implements Checkbox {
   public OrangeCheckbox(SmartWebDriver driver) {
      super(driver, "input[type=checkbox]");
   }

   private List<SmartWebElement> labeled(SmartWebElement parent, String... texts) {
      return Arrays.stream(texts).map(text -> labeledInput(parent, text)).toList();
   }

   @Override
   public void select(SmartWebElement container, String... labels) {
      labeled(container, labels).forEach(input -> set(input, true));
   }

   @Override
   public String select(SmartWebElement container, Strategy strategy) {
      SmartWebElement input = choose(inputs(container), strategy);
      set(input, true);
      return label(input);
   }

   @Override
   public void select(String... labels) {
      select(null, labels);
   }

   @Override
   public void select(By... locators) {
      Arrays.stream(locators).map(this::choice).forEach(input -> set(input, true));
   }

   @Override
   public void deSelect(SmartWebElement container, String... labels) {
      labeled(container, labels).forEach(input -> set(input, false));
   }

   @Override
   public String deSelect(SmartWebElement container, Strategy strategy) {
      SmartWebElement input = choose(inputs(container), strategy);
      set(input, false);
      return label(input);
   }

   @Override
   public void deSelect(String... labels) {
      deSelect(null, labels);
   }

   @Override
   public void deSelect(By... locators) {
      Arrays.stream(locators).map(this::choice).forEach(input -> set(input, false));
   }

   @Override
   public boolean areSelected(SmartWebElement container, String... labels) {
      return labeled(container, labels).stream().allMatch(SmartWebElement::isSelected);
   }

   @Override
   public boolean areSelected(String... labels) {
      return areSelected(null, labels);
   }

   @Override
   public boolean areSelected(By... locators) {
      return Arrays.stream(locators).map(this::choice).allMatch(SmartWebElement::isSelected);
   }

   @Override
   public boolean areEnabled(SmartWebElement container, String... labels) {
      return labeled(container, labels).stream().allMatch(SmartWebElement::isEnabled);
   }

   @Override
   public boolean areEnabled(String... labels) {
      return areEnabled(null, labels);
   }

   @Override
   public boolean areEnabled(By... locators) {
      return Arrays.stream(locators).map(this::choice).allMatch(SmartWebElement::isEnabled);
   }

   @Override
   public List<String> getSelected(SmartWebElement container) {
      return inputs(container).stream()
            .filter(SmartWebElement::isSelected)
            .map(OrangeChoices::label)
            .toList();
   }

   @Override
   public List<String> getSelected(By locator) {
      return getSelected(find(null, locator));
   }

   @Override
   public List<String> getAll(SmartWebElement container) {
      return inputs(container).stream().map(OrangeChoices::label).toList();
   }

   @Override
   public List<String> getAll(By locator) {
      return getAll(find(null, locator));
   }
}
