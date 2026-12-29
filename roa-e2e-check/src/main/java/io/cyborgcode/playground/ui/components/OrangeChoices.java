package io.cyborgcode.playground.ui.components;

import io.cyborgcode.roa.ui.selenium.smart.SmartWebDriver;
import io.cyborgcode.roa.ui.selenium.smart.SmartWebElement;
import io.cyborgcode.roa.ui.util.strategy.Strategy;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import org.openqa.selenium.By;

public abstract class OrangeChoices extends OxdElements {
   private final By controls;

   protected OrangeChoices(SmartWebDriver driver, String selector) {
      super(driver);
      controls = By.cssSelector(selector);
   }

   protected SmartWebElement labeledInput(SmartWebElement parent, String text) {
      return inputs(parent).stream()
            .filter(input -> text.equals(label(input)))
            .findFirst()
            .orElseThrow(
                  () -> new org.openqa.selenium.NoSuchElementException("No choice labeled " + text));
   }

   protected List<SmartWebElement> inputs(SmartWebElement parent) {
      return findAll(parent, controls);
   }

   protected SmartWebElement choice(By locator) {
      SmartWebElement element = find(null, locator);
      return "input".equalsIgnoreCase(element.getTagName())
            ? element
            : element.findSmartElement(controls);
   }

   protected void set(SmartWebElement input, boolean checked) {
      if (input.isSelected() != checked) {
         input.findSmartElement(By.xpath("parent::*")).click();
      }
   }

   protected static String label(SmartWebElement input) {
      return input.findSmartElement(By.xpath("parent::*")).getText().strip();
   }

   public static <T> T choose(List<T> choices, Strategy strategy) {
      if (choices.isEmpty()) {
         throw new org.openqa.selenium.NoSuchElementException("No options were available.");
      }
      return switch (strategy) {
         case FIRST, ALL -> choices.get(0);
         case LAST -> choices.get(choices.size() - 1);
         case RANDOM -> choices.get(ThreadLocalRandom.current().nextInt(choices.size()));
      };
   }
}
