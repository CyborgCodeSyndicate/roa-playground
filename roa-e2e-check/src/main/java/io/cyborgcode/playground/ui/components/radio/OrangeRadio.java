package io.cyborgcode.playground.ui.components.radio;

import io.cyborgcode.playground.ui.components.OrangeChoices;
import io.cyborgcode.playground.ui.types.RadioType;
import io.cyborgcode.roa.ui.annotations.ImplementationOfType;
import io.cyborgcode.roa.ui.components.radio.Radio;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import io.cyborgcode.roa.ui.util.strategy.Strategy;
import java.util.List;
import org.openqa.selenium.By;

@ImplementationOfType(RadioType.Data.OXD_RADIO)
public final class OrangeRadio extends OrangeChoices implements Radio {
   public OrangeRadio(SmartWebDriver driver) {
      super(driver, "input[type=radio]");
   }

   @Override
   public void select(SmartWebElement parent, String text) {
      set(labeledInput(parent, text), true);
   }

   @Override
   public void select(String text) {
      select(null, text);
   }

   @Override
   public void select(By locator) {
      set(choice(locator), true);
   }

   @Override
   public String select(SmartWebElement parent, Strategy strategy) {
      SmartWebElement selected = choose(inputs(parent), strategy);
      set(selected, true);
      return label(selected);
   }

   @Override
   public boolean isEnabled(SmartWebElement parent, String text) {
      return labeledInput(parent, text).isEnabled();
   }

   @Override
   public boolean isEnabled(String text) {
      return isEnabled(null, text);
   }

   @Override
   public boolean isEnabled(By locator) {
      return choice(locator).isEnabled();
   }

   @Override
   public boolean isSelected(SmartWebElement parent, String text) {
      return labeledInput(parent, text).isSelected();
   }

   @Override
   public boolean isSelected(String text) {
      return isSelected(null, text);
   }

   @Override
   public boolean isSelected(By locator) {
      return choice(locator).isSelected();
   }

   @Override
   public boolean isVisible(SmartWebElement parent, String text) {
      return visible(labeledInput(parent, text));
   }

   @Override
   public boolean isVisible(String text) {
      return isVisible(null, text);
   }

   @Override
   public boolean isVisible(By locator) {
      return visible(choice(locator));
   }

   @Override
   public String getSelected(SmartWebElement parent) {
      return inputs(parent).stream()
            .filter(SmartWebElement::isSelected)
            .map(OrangeChoices::label)
            .findFirst()
            .orElse("");
   }

   @Override
   public String getSelected(By locator) {
      return getSelected(find(null, locator));
   }

   @Override
   public List<String> getAll(SmartWebElement parent) {
      return inputs(parent).stream().map(OrangeChoices::label).toList();
   }

   @Override
   public List<String> getAll(By locator) {
      return getAll(find(null, locator));
   }

   private static boolean visible(SmartWebElement input) {
      return input.findSmartElement(By.xpath("parent::*")).isDisplayed();
   }
}
